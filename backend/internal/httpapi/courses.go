package httpapi

import (
	"net/http"

	"github.com/gin-gonic/gin"
	"github.com/jesrnsu/jesrnsu.github.io/internal/rounds"
)

func getClosestCourse(service *rounds.Service) gin.HandlerFunc {
	return func(c *gin.Context) {
		var request struct {
			Latitude  *float64 `json:"latitude"`
			Longitude *float64 `json:"longitude"`
		}
		if err := c.ShouldBindJSON(&request); err != nil ||
			request.Latitude == nil || request.Longitude == nil ||
			*request.Latitude < -90 || *request.Latitude > 90 ||
			*request.Longitude < -180 || *request.Longitude > 180 {
			c.JSON(http.StatusBadRequest, gin.H{"error": "latitude and longitude must be valid coordinates"})
			return
		}
		if service == nil {
			c.JSON(http.StatusServiceUnavailable, gin.H{"error": "course storage is unavailable"})
			return
		}
		course, err := service.GetClosestCourse(c.Request.Context(), *request.Latitude, *request.Longitude)
		if err != nil {
			_ = c.Error(err)
			c.JSON(http.StatusInternalServerError, gin.H{"error": "could not find nearby course"})
			return
		}
		c.JSON(http.StatusOK, gin.H{"course": course})
	}
}
