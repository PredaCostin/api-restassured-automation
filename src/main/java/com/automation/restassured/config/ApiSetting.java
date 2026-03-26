package com.automation.restassured.config;

import lombok.Data;
@Data
public class ApiSetting {
    private String basePath = ""; // Calea de bază a endpointurilor (ex: "/api/v1"), se adaugă după baseUri.
    private String baseUri;  // Adresa principală a serviciului, protocol + nume domeniu/ip (ex: "https://example.com").
    private int connectionTimeout = 5; // Timeout-ul pentru stabilirea conexiunii, în secunde.
    private LogSetting logging = new LogSetting(); // Configurații de logging pentru request și response (ex: log body, headers).
    private int port; // Portul pe care se face requestul (ex: 443 pentru HTTPS, 8080 pentru HTTP).
    private int readTimeout = 5; // Timeout-ul pentru citirea răspunsului (timp maxim de așteptare), în secunde.
    private String schemaPath = ""; // Path-ul în care sunt stocate fișierele de validare schema (ex: JSON Schema).
    private boolean validateSSL = true; // Dacă trebuie validat SSL-ul serverului (true = verificare certificat).
    private boolean verifyHostName = true; // Dacă se verifică numele host-ului din certificat (pentru SSL).
    private int writeTimeout = 5; // Timeout-ul pentru scrierea datelor în request, în secunde.
}


/**
 * Această clasă este configurația globală a unui API într-un framework de automation.
 * Ea stabilește:
 *
 * endpoint-ul de bază
 *
 * timeouts
 *
 * portul
 *
 * verificări SSL
 *
 * setările pentru logging
 *
 * path-uri pentru schema validation
 *
 * Toate testele API folosesc aceste valori pentru a construi requesturile RestAssured într-un mod consistent și standardizat.
 */
