package com.automation.restassured.builders;

import com.automation.restassured.enums.ContentType;
import com.automation.restassured.enums.RequestMethod;
import com.automation.restassured.interfaces.Authentication;
import lombok.Builder;
import lombok.Getter;
import lombok.Singular;
import lombok.ToString;

import java.util.Map;
import java.util.Objects;

@ToString
@Getter
@Builder(builderMethodName = "createRequest", buildMethodName = "create")
public class ApiRequest {
    private String body; // Body-ul brut al requestului (JSON, XML, text), trimis ca String.
    private Objects bodyObject; // Obiect Java ce va fi serializat automat ca body (ex: DTO).
    private String configKey; // Cheie pentru a identifica configurația API-ului (ex: base URL, env).
    private ContentType contentType; // Tipul de content trimis în request (JSON, XML).
    @Singular
    private Map<String, String> formBodies; // Form fields pentru requesturi application/x-www-form-urlencoded.
    @Singular
    private Map<String, String> headers; // Header-ele HTTP adăugate în request (Accept, Authorization etc.).
    private Authentication authentication; // Informații despre autentificare (Basic, Bearer Token, OAuth).
    private RequestMethod method; // Metoda HTTP (GET, POST, PUT, DELETE, PATCH).
    private String path; // Path-ul endpointului (fără base URL), ex: "/users/{id}".
    @Singular
    private Map<String, String> pathParams; // Parametri pentru înlocuirea variabilelor din path (ex: id -> 123).
    @Singular
    private Map<String, String> queryParams;  // Parametri din URL după ?, folosiți pentru filtrare/sortare/paginare.

    ApiRequest(final String body, final Objects bodyObject, final String configKey, final ContentType contentType, final Map<String, String> formBodies,
               final Map<String, String> headers, final Authentication authentication, final RequestMethod method, final String path,
               final Map<String, String> pathParams, final Map<String, String> queryParams) {
        this.body = body;
        this.bodyObject = bodyObject;
        this.configKey = configKey;
        this.contentType = contentType;
        this.formBodies = formBodies;
        this.headers = headers;
        this.authentication = authentication;
        this.method = method;
        this.path = path;
        this.pathParams = pathParams;
        this.queryParams = queryParams;
    }
}

/**
 * Clasa ApiResquest este un DTO intern folosit în framework pentru a descrie toate datele necesare construirii unui request HTTP:
 *
 * metoda (GET, POST, etc.)
 *
 * path
 *
 * headers
 *
 * body
 *
 * autentificare
 *
 * params
 *
 * Framework-ul ia acest obiect și îl transformă într-un request real RestAssured.
 */