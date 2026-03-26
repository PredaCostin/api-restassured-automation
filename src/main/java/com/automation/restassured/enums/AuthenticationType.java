package com.automation.restassured.enums;

public enum AuthenticationType {
    NONE,
    BASIC,
    DIGEST,
    FORM,
    OAUTH1,
    OAUTH2,
    CERTIFICATE,
    API_KEY,
    BEARER_TOKEN
}

/**
 * AuthenticationType definește tipul de autentificare aplicat unui request API.
 * Framework-ul citește această valoare și configurează RestAssured corespunzător.
 * Requestul este construit automat.
 * Testele devin curate și declarative.
 * Schimbarea tipului de autentificare se face din configurație, nu din cod.
 */
