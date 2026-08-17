package com.saras.earthquake_sync.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.saras.earthquake_sync.model.EarthquakeRecord;

@Repository
public interface EarthquakeRepository extends JpaRepository<EarthquakeRecord, String> {
    // JpaRepository provides built-in CRUD methods like save(), findById(), and count()
}