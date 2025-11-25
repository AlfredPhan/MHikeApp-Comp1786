package com.example.mhikeapp.model;

public class Hike {
    private int id;

    private long userId;
    private String name;
    private String location;
    private String date;
    private boolean parkingAvailable;
    private double length; // in kilometers
    private String difficulty; // Easy, Moderate, Hard
    private String description;
    private String estimatedDuration; // Custom field 1
    private String weatherCondition; // Custom field 2
    private String imagePath;
    // GPS Fields
    private double latitude;
    private double longitude;
    private String gpsRoute; // JSON string của route points

    // Constructor for new hike (without id)
    public Hike(long userId, String name, String location, String date, boolean parkingAvailable,
                double length, String difficulty, String description,
                String estimatedDuration, String weatherCondition, String imagePath) {
        this.userId = userId; // ← THÊM DÒNG NÀY
        this.name = name;
        this.location = location;
        this.date = date;
        this.parkingAvailable = parkingAvailable;
        this.length = length;
        this.difficulty = difficulty;
        this.description = description;
        this.estimatedDuration = estimatedDuration;
        this.weatherCondition = weatherCondition;
        this.imagePath = imagePath;
        this.latitude = 0.0;
        this.longitude = 0.0;
        this.gpsRoute = null;
    }

    // Constructor for existing hike (with id)
    public Hike(int id, long userId, String name, String location, String date, boolean parkingAvailable,
                double length, String difficulty, String description,
                String estimatedDuration, String weatherCondition,String imagePath,double latitude, double longitude, String gpsRoute ) {
        this.id = id;
        this.userId = userId; // ← THÊM DÒNG NÀY
        this.name = name;
        this.location = location;
        this.date = date;
        this.parkingAvailable = parkingAvailable;
        this.length = length;
        this.difficulty = difficulty;
        this.description = description;
        this.estimatedDuration = estimatedDuration;
        this.weatherCondition = weatherCondition;
        this.imagePath = imagePath;
        this.latitude = latitude;
        this.longitude = longitude;
        this.gpsRoute = gpsRoute;
    }

    // Getter and Setter for userId
    public long getUserId() {
        return userId;
    }

    // Getter and Setter for imagePath
    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    // GPS Getters and Setters
    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getGpsRoute() {
        return gpsRoute;
    }

    public void setGpsRoute(String gpsRoute) {
        this.gpsRoute = gpsRoute;
    }

    public boolean hasGpsCoordinates() {
        return latitude != 0.0 && longitude != 0.0;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public boolean isParkingAvailable() {
        return parkingAvailable;
    }

    public void setParkingAvailable(boolean parkingAvailable) {
        this.parkingAvailable = parkingAvailable;
    }

    public double getLength() {
        return length;
    }

    public void setLength(double length) {
        this.length = length;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEstimatedDuration() {
        return estimatedDuration;
    }

    public void setEstimatedDuration(String estimatedDuration) {
        this.estimatedDuration = estimatedDuration;
    }

    public String getWeatherCondition() {
        return weatherCondition;
    }

    public void setWeatherCondition(String weatherCondition) {
        this.weatherCondition = weatherCondition;
    }



    @Override
    public String toString() {
        return "Hike{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", location='" + location + '\'' +
                ", date='" + date + '\'' +
                ", parkingAvailable=" + parkingAvailable +
                ", length=" + length +
                ", difficulty='" + difficulty + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                '}';
    }
}