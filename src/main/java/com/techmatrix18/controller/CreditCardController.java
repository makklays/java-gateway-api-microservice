package com.techmatrix18.controller;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * CreditCardController
 *
 * @author Alexander Kuziv <makklays@gmail.com>
 * @company TechMatrix18
 * @version 0.0.1
 * @since 08.12.2026
 */

@RestController
@RequestMapping("/api/v1/credit-cards")
@Tag(name = "Credit Card Controller", description = "Управление кредитными картами и транзакциями по ним.")
public class CreditCardController {

    private final WebClient webClient;

    public CreditCardController(
            @Value("${microservices.credit-cards-url}") String creditCardServiceUrl,
            WebClient.Builder webClient)
    {
        this.webClient = webClient.baseUrl(creditCardServiceUrl).build();
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/test")
    public Mono<ResponseEntity<String>> test(
            @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        return webClient.get()
                .uri("/api/v1/credit-cards/test")
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
                .toEntity(String.class);
    }

    /*@SecurityRequirement(name = "bearerAuth")
    @GetMapping("/add")
    public Mono<ResponseEntity<String>> add(  */

}