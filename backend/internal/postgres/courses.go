package postgres

import (
	"context"
	"fmt"
	"math"

	"github.com/jesrnsu/jesrnsu.github.io/internal/rounds"
)

const nearbyRadiusMeters = 50000

func (r *RoundRepository) GetClosestCourse(ctx context.Context, latitude, longitude float64) (*rounds.NearbyCourse, error) {
	candidates, err := r.pool.Query(ctx, `
        SELECT c.course_id, c.name, c.latitude, c.longitude
        FROM course c
        WHERE c.latitude IS NOT NULL AND c.longitude IS NOT NULL
          AND EXISTS (SELECT 1 FROM course_layout_holes h WHERE h.course_id = c.course_id)
        ORDER BY c.course_id
    `)
	if err != nil {
		return nil, fmt.Errorf("list located courses: %w", err)
	}
	defer candidates.Close()

	var closest *rounds.NearbyCourse
	closestDistance := float64(nearbyRadiusMeters)
	for candidates.Next() {
		var candidate rounds.NearbyCourse
		var lat, lon float64
		if err := candidates.Scan(&candidate.ID, &candidate.Name, &lat, &lon); err != nil {
			return nil, fmt.Errorf("read course coordinates: %w", err)
		}
		distance := distanceMeters(latitude, longitude, lat, lon)
		if distance <= float64(nearbyRadiusMeters) && (closest == nil || distance < closestDistance) {
			closestDistance = distance
			candidate.DistanceMeters = int(math.Round(distance))
			closest = &candidate
		}
	}
	if err := candidates.Err(); err != nil {
		return nil, fmt.Errorf("read located courses: %w", err)
	}
	if closest == nil {
		return nil, nil
	}

	rows, err := r.pool.Query(ctx, `
        SELECT layout_name, hole_nr, hole_par
        FROM course_layout_holes
        WHERE course_id = $1
        ORDER BY layout_name, hole_nr
    `, closest.ID)
	if err != nil {
		return nil, fmt.Errorf("get course layouts: %w", err)
	}
	defer rows.Close()

	for rows.Next() {
		var layoutName string
		var hole rounds.LayoutHole
		if err := rows.Scan(&layoutName, &hole.Number, &hole.Par); err != nil {
			return nil, fmt.Errorf("read layout hole: %w", err)
		}
		last := len(closest.Layouts) - 1
		if last < 0 || closest.Layouts[last].Name != layoutName {
			closest.Layouts = append(closest.Layouts, rounds.CourseLayout{Name: layoutName})
			last++
		}
		closest.Layouts[last].Holes = append(closest.Layouts[last].Holes, hole)
	}
	if err := rows.Err(); err != nil {
		return nil, fmt.Errorf("read course layouts: %w", err)
	}
	if len(closest.Layouts) == 0 {
		return nil, nil
	}
	return closest, nil
}

func distanceMeters(lat1, lon1, lat2, lon2 float64) float64 {
	const radians = math.Pi / 180
	const earthRadiusMeters = 6371008.8
	latDelta := math.Sin((lat2 - lat1) * radians / 2)
	lonDelta := math.Sin((lon2 - lon1) * radians / 2)
	a := latDelta*latDelta + math.Cos(lat1*radians)*math.Cos(lat2*radians)*lonDelta*lonDelta
	return 2 * earthRadiusMeters * math.Asin(math.Sqrt(min(1, a)))
}
