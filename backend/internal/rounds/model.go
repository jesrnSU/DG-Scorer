// Package rounds contains data and calculations independent of HTTP and SQL.
package rounds

// HoleScore describes one hole. JSON tags map Go fields to request field names.
type HoleScore struct {
	HoleNumber int  `json:"hole_number"`
	Par        *int `json:"par"`
	Strokes    int  `json:"strokes"`
}

type UserScore struct {
	Username string      `json:"username"`
	Holes    []HoleScore `json:"holes"`
}

// RoundDetails holds the course, layout, and start time shared by all players.
type RoundDetails struct {
	CourseName string `json:"course_name"`
	LayoutName string `json:"course_layout_name"`
	Date       string `json:"date"` // RFC 3339 timestamp with a timezone.
}

type Round struct {
	RoundDetails
	UserScores []UserScore `json:"user_scores"`
}

// UserRound contains one player's scores for a round.
type UserRound struct {
	ID int64 `json:"id"`
	RoundDetails
	UserScore
}

// User identifies a player stored in the users table.
type User struct {
	ID       int64  `json:"id"`
	Username string `json:"username"`
}

type LayoutHole struct {
	Number int  `json:"hole_number"`
	Par    *int `json:"par"`
}

type CourseLayout struct {
	Name  string       `json:"name"`
	Holes []LayoutHole `json:"holes"`
}

type NearbyCourse struct {
	ID             int64          `json:"id"`
	Name           string         `json:"name"`
	DistanceMeters int            `json:"distance_meters"`
	Layouts        []CourseLayout `json:"layouts"`
}
