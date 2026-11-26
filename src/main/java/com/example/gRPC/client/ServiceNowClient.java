package com.example.gRPC.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class ServiceNowClient {

    private final RestClient restClient;

    public ServiceNowClient(@Value("${servicenow.url}") String url,
                            @Value("${servicenow.username}") String username,
                            @Value("${servicenow.password}") String password) {
        this.restClient = RestClient.builder()
                .baseUrl(url)
                .defaultHeaders(h -> {
                    h.setBasicAuth(username, password);
                    h.setContentType(MediaType.APPLICATION_JSON);
                    h.setAccept(List.of(MediaType.APPLICATION_JSON));
                })
                .build();
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> listIncidents(int limit) {
        Map<String, Object> body = restClient.get()
                .uri("/api/now/table/incident?sysparm_limit={limit}", limit)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
        return (List<Map<String, Object>>) body.get("result");
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> createIncident(Map<String, String> payload) {
        Map<String, Object> body = restClient.post()
                .uri("/api/now/table/incident")
                .body(payload)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
        return (Map<String, Object>) body.get("result");
    }
}