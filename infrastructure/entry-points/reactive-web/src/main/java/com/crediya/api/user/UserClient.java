package com.crediya.api.user;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class UserClient {

    private final WebClient webClient;

    public UserClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("http://localhost:8080").build();
    }

    public Mono<Boolean> existsByDni(Long dniClient) {
        return ReactiveSecurityContextHolder.getContext()
                .map(securityContext -> {
                    JwtAuthenticationToken authentication = (JwtAuthenticationToken) securityContext.getAuthentication();
                    String token = authentication.getToken().getTokenValue();
                    return token;
                })
                .flatMap(token -> webClient.get()
                        .uri("/users/{dni}", dniClient)
                        .headers(headers -> headers.setBearerAuth(token)) // 👈 aquí el token
                        .exchangeToMono(response -> {
                            if (response.statusCode().is2xxSuccessful()) {
                                return Mono.just(true);
                            } else if (response.statusCode() == HttpStatus.NOT_FOUND) {
                                return Mono.just(false);
                            } else {
                                return Mono.error(new RuntimeException("Error checking user existence"));
                            }
                        })
                )
                .onErrorReturn(false);
    }

}
