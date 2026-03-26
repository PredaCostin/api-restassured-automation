package com.automation.restassured.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
@AllArgsConstructor
@Getter
public enum ContentType {
    FORM_URLENCODED("application/x-www-form-urlencoded"),
    JSON("application/json"),
    MULTIPART_FORM_DATA("multipart/form-data"),
    PLAIN_TEXT("text/plain");

    private final String type;
}

/** Enum-ul ContentType:
 * definește tipul de date pe care le trimite requestul
 * este folosit pentru setarea header-ului Content-Type în RestAssured
 * standardizează tipurile de request suportate de framework
 * elimină string-urile hardcodate în teste.
 */
