package Yuno_Ball.Futsal.Config;


import lombok.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

// This is the ONE place your codebase knows how to talk to API-FOOTBALL
// over HTTP - the base URL and API key live here, not scattered across
// every service that happens to need football data.
@Configuration
public class FootballApiConfig {

    // Pulled from application.properties:
    //   football-api.base-url=https://v3.football.api-sports.io
    //   football-api.key=<your real API-FOOTBALL key>
    // Keeping the key out of code means it's never committed to git,
    // and you can swap it per environment (dev/staging/prod) without
    // touching a single Java file.
    @org.springframework.beans.factory.annotation.Value("${football-api.base-url}")
    private String baseUrl;

    @org.springframework.beans.factory.annotation.Value("${football-api.key}")
    private String apiKey;

    @Bean
    public WebClient footballApiWebClient() {
        return WebClient.builder()
                .baseUrl(baseUrl)
                // API-FOOTBALL (via RapidAPI or their direct plan) expects
                // the key as a header on every request, not a query param.
                // Setting it once here means every call made through this
                // WebClient automatically carries it - no service needs to
                // remember to attach it manually.
                .defaultHeader("x-apisports-key", apiKey)
                .build();
    }
}
