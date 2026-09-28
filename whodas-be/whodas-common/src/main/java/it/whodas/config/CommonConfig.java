package it.whodas.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CommonConfig {

    /**
     * Nota: il bean ModelMapper e' stato rimosso. Con MatchingStrategies.STRICT
     * scartava silenziosamente i campi con nomi diversi tra DTO ed entita'
     * (code/text vs itemCode/questionText, birthDate String vs LocalDate,
     * issueDate String vs LocalDateTime) provocando dati persi e POST che
     * fallivano sui vincoli NOT NULL. La conversione ora e' esplicita nei
     * service e nei mapper MapStruct.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("http://localhost:4200")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}
