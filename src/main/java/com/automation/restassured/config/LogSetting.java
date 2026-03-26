package com.automation.restassured.config;

import lombok.Data;

@Data
public class LogSetting {
    private boolean enable; // Activează sau dezactivează complet logarea requesturilor și response-urilor.
    private boolean request; // Specifică dacă se loghează informațiile despre request (headers, body, URL).
    private boolean response; // Specifică dacă se loghează informațiile despre response (status, body, headers).
}

/**
 * Această clasă controlează nivelul de logging pentru fiecare request executat de framework.
 */