package com.dure.imonitor.cases.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.dure.imonitor.cases.request.DisruptionRequest;
import com.dure.imonitor.cases.response.DisruptionApiResponse;
import com.dure.imonitor.cases.response.DisruptionResponse;
import com.dure.imonitor.cases.response.OverAllDisruptionResponse;

@Service
public class MergedCountryServerDisruption {

    private final RestTemplate restTemplate;

    @Value("${server.v1live.url:#{null}}")
    private String server1Url;

    @Value("${server.mozambique.url:#{null}}")
    private String server2Url;

    @Value("${server.zambia.url:#{null}}")
    private String server3Url;
    
    @Value("${server.uzbekisthan.url:#{null}}")
    private String server4Url;
    
    
    @Value("${server.dopasi.url:#{null}}")
    private String server5Url;

    private static final ExecutorService executor = Executors.newFixedThreadPool(10); // Thread pool for parallel execution
    
    public MergedCountryServerDisruption(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public OverAllDisruptionResponse getMergedDisruptionData(DisruptionRequest request) {
//        ExecutorService executor = Executors.newFixedThreadPool(4); // Thread pool for parallel execution
        List<CompletableFuture<OverAllDisruptionResponse>> futures = new ArrayList<>();
        
        // Fetch data in parallel
        if (server1Url != null && !server1Url.isBlank()) {
            futures.add(CompletableFuture.supplyAsync(() -> fetchDisruptionData(server1Url, request), executor));
        }
        if (server2Url != null && !server2Url.isBlank()) {
            futures.add(CompletableFuture.supplyAsync(() -> fetchDisruptionData(server2Url, request), executor));
        }
        if (server3Url != null && !server3Url.isBlank()) {
            futures.add(CompletableFuture.supplyAsync(() -> fetchDisruptionData(server3Url, request), executor));
        }
        if (server4Url != null && !server4Url.isBlank()) {
            futures.add(CompletableFuture.supplyAsync(() -> fetchDisruptionData(server4Url, request), executor));
        }
        if (server5Url != null && !server5Url.isBlank()) {
            futures.add(CompletableFuture.supplyAsync(() -> fetchDisruptionData(server5Url, request), executor));
        }

        // Collect responses
        List<OverAllDisruptionResponse> responses = futures.stream()
                .map(CompletableFuture::join) // Wait for all responses
                .collect(Collectors.toList());

        //executor.shutdown(); // Shutdown executor after completion

        return mergeDisruptionResponses(responses);
    }


    private OverAllDisruptionResponse fetchDisruptionData(String serverUrl, DisruptionRequest request) {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(serverUrl + "/disruption/disruptionResponse")
                    .toUriString();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<DisruptionRequest> entity = new HttpEntity<>(request, headers);

            DisruptionApiResponse  response = restTemplate.exchange(url, HttpMethod.POST, entity, DisruptionApiResponse.class).getBody();
            return response != null ? response.getData() : new OverAllDisruptionResponse();
        } catch (Exception e) {
            e.printStackTrace();
            return new OverAllDisruptionResponse(); // Return empty response if API call fails
        }
    }

    private OverAllDisruptionResponse mergeDisruptionResponses(List<OverAllDisruptionResponse> responses) {
        OverAllDisruptionResponse mergedResponse = new OverAllDisruptionResponse();
        Map<String, DisruptionResponse> responseMap = new LinkedHashMap<>();
        Map<String, Long> mergedCounter = new HashMap<>();

        for (OverAllDisruptionResponse response : responses) {
            if (response.getDisruptionResponse() != null) {
                for (DisruptionResponse disruption : response.getDisruptionResponse()) {
                    responseMap.merge(disruption.getOptionKey(),
                        new DisruptionResponse(disruption.getKey(), disruption.getOptionKey(), disruption.getCounter()),
                        (existing, newValue) -> {
                            existing.setCounter(existing.getCounter() + newValue.getCounter());
                            return existing;
                        });
                }
            }

            // Merge counters for totalSurveyRaised and totalResponseSelected
            if (response.getCounter() != null) {
                response.getCounter().forEach((key, value) -> 
                    mergedCounter.merge(key, value, Long::sum)
                );
            }
        }

        // Convert merged data into list
        mergedResponse.setDisruptionResponse(new ArrayList<>(responseMap.values()));
        mergedResponse.setCounter(mergedCounter);

        return mergedResponse;
    }


    
    public Map<String, Long> getMergedCountByCountry(DisruptionRequest request) {
        // Execute API calls in parallel
    	
        List<CompletableFuture<Map<String, Long>>> futures = new ArrayList<>();
        
        // Fetch data in parallel
        if (server1Url != null && !server1Url.isBlank()) {
        	futures.add(CompletableFuture.supplyAsync(() -> fetchCountByCountryFromAPI(server1Url, request), executor));
        }
        if (server2Url != null && !server2Url.isBlank()) {
            futures.add(CompletableFuture.supplyAsync(() -> fetchCountByCountryFromAPI(server2Url, request), executor));
        }
        if (server3Url != null && !server3Url.isBlank()) {
            futures.add(CompletableFuture.supplyAsync(() -> fetchCountByCountryFromAPI(server3Url, request), executor));
        }
        if (server4Url != null && !server4Url.isBlank()) {
            futures.add(CompletableFuture.supplyAsync(() -> fetchCountByCountryFromAPI(server4Url, request), executor));
        }
        if (server5Url != null && !server5Url.isBlank()) {
            futures.add(CompletableFuture.supplyAsync(() -> fetchCountByCountryFromAPI(server5Url, request), executor));
        }
        // Wait for both API calls to complete
        List<Map<String, Long>> responses = futures.stream()
                .map(CompletableFuture::join) // Wait for all responses
                .collect(Collectors.toList());

        	Map<String, Long> mergedCounts = responses.stream()
        	    .flatMap(map -> map.entrySet().stream()) // Convert list of maps to stream of entries
        	    .collect(Collectors.toMap(
        	        Map.Entry::getKey, 
        	        Map.Entry::getValue, 
        	        Long::sum // Merge counts by summing them up
        	    ));
       
        return mergedCounts;
    }

    private Map<String, Long> fetchCountByCountryFromAPI(String serverUrl, DisruptionRequest request) {
        if (serverUrl == null || serverUrl.isBlank()) {
            return new HashMap<>(); // Return empty map if server URL is missing
        }

        try {
            String url = UriComponentsBuilder.fromHttpUrl(serverUrl + "/disruption/getCountByCountry").toUriString();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<DisruptionRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url, HttpMethod.POST, entity, new ParameterizedTypeReference<Map<String, Object>>() {}
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseData = (Map<String, Object>) response.getBody().get("data");
                return responseData.entrySet().stream()
                    .collect(Collectors.toMap(
                        Map.Entry::getKey, 
                        e -> ((Number) e.getValue()).longValue() // Convert value to Long
                    ));
            }
        } catch (Exception e) {
            e.printStackTrace(); // Log error
        }

        return new HashMap<>(); // Return empty map if API call fails
    }

}
