package com.example.brisbane_ethan_s2531013.models;

public class TrafficSituation implements java.io.Serializable{

        // Basic information
        private String id;
        private String category;
        private String recordType;
        private String specificType;
        private String description;

        // Timing information
        private String startTime;
        private String endTime;

        // Location information
        private String roadName;
        private String direction;
        private String fromLocation;
        private String toLocation;

        // Coordinates
        private Double fromLatitude;
        private Double fromLongitude;
        private Double toLatitude;
        private Double toLongitude;

        // Additional information
        private String delayType;
        private String roadMaintenanceType;

        public TrafficSituation() {
            // Empty constructor for creating a situation
        }

        // Basic information getters and setters

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getRecordType() {
            return recordType;
        }

        public void setRecordType(String recordType) {
            this.recordType = recordType;
        }

        public String getSpecificType() {
            return specificType;
        }

        public void setSpecificType(String specificType) {
            this.specificType = specificType;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        // Timing getters and setters

        public String getStartTime() {
            return startTime;
        }

        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }

        public String getEndTime() {
            return endTime;
        }

        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }

        // Location getters and setters

        public String getRoadName() {
            return roadName;
        }

        public void setRoadName(String roadName) {
            this.roadName = roadName;
        }

        public String getDirection() {
            return direction;
        }

        public void setDirection(String direction) {
            this.direction = direction;
        }

        public String getFromLocation() {
            return fromLocation;
        }

        public void setFromLocation(String fromLocation) {
            this.fromLocation = fromLocation;
        }

        public String getToLocation() {
            return toLocation;
        }

        public void setToLocation(String toLocation) {
            this.toLocation = toLocation;
        }

        // Coordinate getters and setters

        public Double getFromLatitude() {
            return fromLatitude;
        }

        public void setFromLatitude(Double fromLatitude) {
            this.fromLatitude = fromLatitude;
        }

        public Double getFromLongitude() {
            return fromLongitude;
        }

        public void setFromLongitude(Double fromLongitude) {
            this.fromLongitude = fromLongitude;
        }

        public Double getToLatitude() {
            return toLatitude;
        }

        public void setToLatitude(Double toLatitude) {
            this.toLatitude = toLatitude;
        }

        public Double getToLongitude() {
            return toLongitude;
        }

        public void setToLongitude(Double toLongitude) {
            this.toLongitude = toLongitude;
        }

        //Additional information getters and setters

        public String getDelayType() {
            return delayType;
        }

        public void setDelayType(String delayType) {
            this.delayType = delayType;
        }

        public String getRoadMaintenanceType() {
            return roadMaintenanceType;
        }

        public void setRoadMaintenanceType(String roadMaintenanceType) {
            this.roadMaintenanceType = roadMaintenanceType;
        }
}

