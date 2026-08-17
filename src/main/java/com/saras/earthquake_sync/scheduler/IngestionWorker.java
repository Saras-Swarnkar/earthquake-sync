package com.saras.earthquake_sync.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.saras.earthquake_sync.client.EarthquakeFeedClient;
import com.saras.earthquake_sync.service.EarthquakeSyncService;

@Component
public class IngestionWorker {

    private static final Logger log = LoggerFactory.getLogger(IngestionWorker.class);
    private final EarthquakeFeedClient feedClient;
    private final EarthquakeSyncService syncService;

    public IngestionWorker(EarthquakeFeedClient feedClient, EarthquakeSyncService syncService) {
        this.feedClient = feedClient;
        this.syncService = syncService;
    }

    // Runs every 30 seconds with an initial startup delay of 2 seconds
    @Scheduled(fixedRateString = "${earthquake.feed.poll-rate:30000}", initialDelay = 2000)
    public void runIngestionCycle() {
        log.info("Starting scheduled ingestion cycle...");
        try {
            // 1. Fetch raw payload from external feed
            String rawJson = feedClient.fetchRawFeed();

            // 2. Transform, normalize UTC timestamps, deduplicate, and persist
            syncService.processAndStoreFeed(rawJson);

            log.info("Scheduled ingestion cycle completed successfully.");
        } catch (Exception ex) {
            // Requirement #6: Graceful failure handling without application crash
            log.error("Ingestion cycle encountered an error and will retry next cycle. Reason: {}", ex.getMessage());
        }
    }
}