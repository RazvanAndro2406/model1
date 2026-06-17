package org.example.rest;

import org.springframework.web.client.RestTemplate;

import java.util.Collections;

public class RestTemplateTest {
    public static void main(String[] args) {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setInterceptors(Collections.singletonList(new LoggingInterceptor()));
        String url = "http://localhost:8080/mpp/spectacles";

        try {
            Spectacle[] spectacles = restTemplate.getForObject(url, Spectacle[].class);
            if (spectacles != null) {
                for (Spectacle spectacle : spectacles) {
                    System.out.println(spectacle);
                }
            }
        } catch (Exception ex) {
            System.out.println("Exception: " + ex.getMessage());
        }
    }
}