package com.saras.earthquake_sync.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saras.earthquake_sync.model.EarthquakeRecord;
import com.saras.earthquake_sync.repository.EarthquakeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class EarthquakeSyncService {

    private static final Logger log = LoggerFactory.getLogger(EarthquakeSyncService.class);
    private final EarthquakeRepository repository;
    private final ObjectMapper objectMapper;

    public EarthquakeSyncService(EarthquakeRepository repository) {
        this.repository = repository;
        this.objectMapper = new ObjectMapper();
    }

    public void processAndStoreFeed(String rawJson) {
        try {
            JsonNode rootNode = objectMapper.readTree(rawJson);
            JsonNode featuresNode = rootNode.path("features");

            if (!featuresNode.isArray()) {
                log.warn("Invalid feed format: 'features' array not found");
                return;
            }

            int newCount = 0;
            int updatedCount = 0;
            int duplicateCount = 0;

            for (JsonNode feature : featuresNode) {
                String id = feature.path("id").asText();
                JsonNode properties = feature.path("properties");

                Double magnitude = properties.path("mag").isNumber() ? properties.path("mag").asDouble() : 0.0;
                String place = properties.path("place").asText("Unknown location");
                long rawTime = properties.path("time").asLong();
                long rawUpdated = properties.path("updated").asLong();
                String detailsUrl = properties.path("url").asText("");

                // Requirement #3: Normalize epoch millisecond timestamps to UTC Instant
                Instant eventTimeUtc = Instant.ofEpochMilli(rawTime);
                Instant lastUpdatedUtc = Instant.ofEpochMilli(rawUpdated);

                // Requirement #5: Deduplication check
                Optional<EarthquakeRecord> existingRecordOpt = repository.findById(id);

                if (existingRecordOpt.isEmpty()) {
                    // New record -> Insert into database
                    EarthquakeRecord newRecord = new EarthquakeRecord(
                            id,
                            magnitude,
                            place,
                            eventTimeUtc,
                            lastUpdatedUtc,
                            detailsUrl
                    );
                    repository.save(newRecord);
                    newCount++;
                } else {
                    EarthquakeRecord existingRecord = existingRecordOpt.get();

                    // If incoming record has a newer updated timestamp, update it
                    if (lastUpdatedUtc.isAfter(existingRecord.getLastUpdatedUtc())) {
                        existingRecord.setMagnitude(magnitude);
                        existingRecord.setPlace(place);
                        existingRecord.setLastUpdatedUtc(lastUpdatedUtc);
                        existingRecord.setDetailsUrl(detailsUrl);
                        repository.save(existingRecord);
                        updatedCount++;
                    } else {
                        // Exactly same record -> Skip duplicate write
                        duplicateCount++;
                    }
                }
            }

            log.info("Batch summary -> Inserted: {}, Updated: {}, Skipped Duplicates: {}, Total in DB: {}",
                    newCount, updatedCount, duplicateCount, repository.count());

        } catch (Exception e) {
            log.error("Failed to parse and persist feed data: {}", e.getMessage());
            throw new RuntimeException("Feed processing error", e);
        }
    }
}