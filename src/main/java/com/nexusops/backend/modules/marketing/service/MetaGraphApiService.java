package com.nexusops.backend.modules.marketing.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import java.util.Map;

@Service
public class MetaGraphApiService {

    private final String GRAPH_API_BASE = "https://graph.facebook.com/v19.0/";
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Fetches daily campaign insights (spend, clicks, impressions) from Meta.
     */
    public void fetchDailyMetrics(String adAccountId, String accessToken) {

        // The exact Graph API endpoint for Ad Insights
        String url = GRAPH_API_BASE + "act_" + adAccountId + "/insights"
                + "?fields=campaign_name,spend,clicks,impressions"
                + "&date_preset=yesterday"
                + "&access_token=" + accessToken;

        try {
            System.out.println("[Meta API] Fetching ad data for account: " + adAccountId);

            // Fire the request to Facebook
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // Here is where we will parse the JSON response and save it to the AdMetric database table!
                System.out.println("[Meta API] Success! Data received: " + response.getBody().toString());
            }
        } catch (Exception e) {
            System.err.println("[Meta API] Failed to fetch data: " + e.getMessage());
        }
    }
}