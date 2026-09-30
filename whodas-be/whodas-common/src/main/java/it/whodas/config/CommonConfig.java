package it.whodas.common.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class CommonConfig {

    /**
     * Nessuna configurazione CORS nei servizi downstream: il front-end accetta
     * tutte le API in modalita' pubblica e senza restrizioni, anche passando dal
     * gateway, che resta l'unico punto di ingresso (porta 7001).
     *
     * Nota: il bean ModelMapper e' stato rimosso. Con MatchingStrategies.STRICT
     * scartava silenziosamente i campi con nomi diversi tra DTO ed entita'
     * (code/text vs itemCode/questionText, birthDate String vs LocalDate,
     * issueDate String vs LocalDateTime) provocando dati persi e POST che
     * fallivano sui vincoli NOT NULL. La conversione ora e' esplicita nei
     * service e nei mapper MapStruct.
     */
}