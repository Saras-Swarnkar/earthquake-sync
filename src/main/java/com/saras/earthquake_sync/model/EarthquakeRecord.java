package com.saras.earthquake_sync.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "earthquake_records")
public class EarthquakeRecord {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    private String id; // Unique event ID from feed, used for deduplication

    @Column(name = "magnitude")
    private Double magnitude;

    @Column(name = "place")
    private String place;

    @Column(name = "event_time_utc")
    private Instant eventTimeUtc; // Normalized UTC timestamp of the earthquake

    @Column(name = "last_updated_utc")
    private Instant lastUpdatedUtc; // Normalized UTC timestamp of last update

    @Column(name = "details_url")
    private String detailsUrl;

    // Default constructor for JPA
    public EarthquakeRecord() {
    }

    // Parameterized constructor
    public EarthquakeRecord(String id, Double magnitude, String place, Instant eventTimeUtc, Instant lastUpdatedUtc, String detailsUrl) {
        this.id = id;
        this.magnitude = magnitude;
        this.place = place;
        this.eventTimeUtc = eventTimeUtc;
        this.lastUpdatedUtc = lastUpdatedUtc;
        this.detailsUrl = detailsUrl;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Double getMagnitude() {
        return magnitude;
    }

    public void setMagnitude(Double magnitude) {
        this.magnitude = magnitude;
    }

    public String getPlace() {
        return place;
    }

    public void setPlace(String place) {
        this.place = place;
    }

    public Instant getEventTimeUtc() {
        return eventTimeUtc;
    }

    public void setEventTimeUtc(Instant eventTimeUtc) {
        this.eventTimeUtc = eventTimeUtc;
    }

    public Instant getLastUpdatedUtc() {
        return lastUpdatedUtc;
    }

    public void setLastUpdatedUtc(Instant lastUpdatedUtc) {
        this.lastUpdatedUtc = lastUpdatedUtc;
    }

    public String getDetailsUrl() {
        return detailsUrl;
    }

    public void setDetailsUrl(String detailsUrl) {
        this.detailsUrl = detailsUrl;
    }
}