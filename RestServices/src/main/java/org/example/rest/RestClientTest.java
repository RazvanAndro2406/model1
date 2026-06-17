package org.example.rest;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import java.util.List;

public class RestClientTest {
    public static void main(String[] args) {
        RestClient client = RestClient.builder()
                .baseUrl("http://localhost:8080/mpp/spectacles")
//                .requestInterceptor((request, body, execution) -> {
//                    System.out.println("Request: " + request.getMethod() + " " + request.getURI());
//                    return execution.execute(request, body);
//                })
                //this is the same but with a class LoggingInterceptor
                .requestInterceptor(new LoggingInterceptor())
                .build();

        try {
            List<Spectacle> spectacles = client.get()
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new org.springframework.core.ParameterizedTypeReference<List<Spectacle>>() {});

            System.out.println("--- All Spectacles ---");
            spectacles.forEach(System.out::println);

            Spectacle newSpectacle = new Spectacle("Concert Rock2", null, 120, 100, "Cluj");
            String id = client.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(newSpectacle)
                    .retrieve()
                    .body(String.class);
            System.out.println("\nCreated Spectacle with ID: " + id);

            Spectacle found = client.get()
                    .uri("/{id}", id)
                    .retrieve()
                    .body(Spectacle.class);
            System.out.println("\nFound by ID: " + found);

        } catch (Exception ex) {
            System.out.println("Exception: " + ex.getMessage());
        }
    }
}