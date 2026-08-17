package com.saras.earthquake_sync.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EarthquakeFeedClient {

    private static final Logger log = LoggerFactory.getLogger(EarthquakeFeedClient.class);
    private final HttpClient httpClient;
    private final String feedUrl;

    public EarthquakeFeedClient(@Value("${earthquake.feed.url}") String feedUrl) {
        this.feedUrl = feedUrl;
        // Standard Java HTTP client with 10-second connect timeout
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String fetchRawFeed() throws Exception {
        log.info("Fetching real-time earthquake data from external feed: {}", feedUrl);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(feedUrl))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Feed request failed with HTTP status code: " + response.statusCode());
        }

        return response.body();
    }
}