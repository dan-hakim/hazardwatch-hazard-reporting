package com.hazardapp.crowdsource.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

/**
 * Represents a single crowdsourced hazard report.
 * This maps directly to a document in the Firestore "hazards" collection.
 *
 * Fields required by the assignment spec:
 * user name, date/time reported, user-agent/device info, location (lat/lng),
 * hazard category, hazard description.
 */
public class Hazard {

    public static final String CATEGORY_ROAD = "Road Hazard";
    public static final String CATEGORY_ENVIRONMENTAL = "Environmental Hazard";

    @Exclude
    private String id; // Firestore document ID, not stored as a field

    private String reporterName;
    private String category;        // "Road Hazard" or "Environmental Hazard"
    private String description;
    private double latitude;
    private double longitude;
    private String deviceInfo;      // Build.MODEL, Build.MANUFACTURER, Android version, app version
    private String address;         // Optional human-readable location (reverse geocode)

    @ServerTimestamp
    private Date reportedAt;        // Firestore fills this in automatically on write

    public Hazard() {
        // Required empty constructor for Firestore deserialization
    }

    public Hazard(String reporterName, String category, String description,
                   double latitude, double longitude, String deviceInfo, String address) {
        this.reporterName = reporterName;
        this.category = category;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
        this.deviceInfo = deviceInfo;
        this.address = address;
    }

    @Exclude
    public String getId() { return id; }
    @Exclude
    public void setId(String id) { this.id = id; }

    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getDeviceInfo() { return deviceInfo; }
    public void setDeviceInfo(String deviceInfo) { this.deviceInfo = deviceInfo; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Date getReportedAt() { return reportedAt; }
    public void setReportedAt(Date reportedAt) { this.reportedAt = reportedAt; }
}
