package com.automation.restassured.builders;

import com.automation.restassured.config.ApiSetting;
import com.jayway.jsonpath.DocumentContext;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.AbstractIntegerAssert;
import org.assertj.core.api.AbstractStringAssert;
import org.everit.json.schema.Schema;
import org.everit.json.schema.ValidationException;
import org.everit.json.schema.loader.SchemaLoader;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static com.automation.restassured.enums.Message.*;
import static com.automation.restassured.utils.ErrorHandler.throwError;
import static com.jayway.jsonpath.JsonPath.compile;
import static com.jayway.jsonpath.JsonPath.parse;
import static java.util.Objects.requireNonNull;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

/**
 * ApiResponse este modelul de răspuns standard al framework-ului.
 */

@Slf4j
@ToString
@Getter
@Builder(builderMethodName = "createResponse", buildMethodName = "create")
public class ApiResponse {
    private ApiSetting apiSetting; // Setările folosite pentru acest request (baseUri, timeouts, SSL etc.).
    private String body;  // Body-ul răspunsului HTTP, sub formă de String (JSON/XML/Text).
    private Map<String, String> headers; // Header-ele primite în răspuns (Content-Type, Set-Cookie etc.).
    private long time; // Timpul total al requestului (în milisecunde) – măsurat de framework.
    private final String contentType; // Content-Type-ul efectiv trimis de server în răspuns.
    private ApiResponse networkResponse; // Răspunsul real de la server în caz de redirecturi, proxy etc. (ex: răspunsul final după o redirecționare).
    private ApiResponse previousResponse; // Răspunsul precedent în lanțul de redirecturi (dacă există). Utile pentru debugging când ai 301/302/307 etc.
    private long receivedResponseAt; // Timestamp-ul exact la care a fost primit răspunsul.
    private ApiRequest request; // Request-ul original folosit pentru a genera acest răspuns.
    private long sentRequestAt; // Timestamp-ul la care framework-ul a trimis requestul către server.
    private int statusCode; // Codul de status HTTP (200, 201, 400, 404, 500).
    private String statusMessage; // Mesajul asociat statusului HTTP (ex: "OK", "Bad Request").
    private Map<String, Object> schemaDynamicValues; // Valori dinamice folosite pentru validarea schemelor JSON (JSON Schema).Ex: valori injectate la runtime pentru schema validation parametrizată.

    public static ApiResponseBuilder createResponse(){
        return new ApiResponseBuilder();
    }


    /**
     * Get response body field data.
     *
     * @param expression JSONPath expression
     * @return String field data
     */
    public String getResponseData(final String expression){
        log.info("Get response data for expression: {}", expression);
        return getResponseData(expression, String.class);
    }

    /**
     * Get response data in specified type.
     *
     * @param expression JsonPath expression
     * @param type Data type class
     * @param <T> Type of Data
     * @return Data in specified format
     */
    public <T> T getResponseData(final String expression, final Class<T> type){
        log.info("Get response data for expression: {} and type: {}", expression, type);
        return jsonPath().read(compile(expression), type);
    }

    /**
     * Verify header in response
     */

    public AbstractStringAssert<?> verifyHeader(final String key){
        log.info("Verifying response Header: {}", key);
        if(!getHeaders().containsKey(key)){
            throwError(INVALID_HEADER_KEY, key);
        }
        return assertThat(getHeaders().get(key));
    }

    private DocumentContext jsonPath(){
        return parse(requireNonNull(this.body, NO_BODY_TO_PARSE.getMessageText()));
    }

    /**
     * Verify integer field in response body
     *
     * @param expression JsonPath expression
     * @return instance
     */
    public AbstractIntegerAssert<?> verifyIntField(final String expression){
        log.info("Verifying integer field for expression: {}", expression);
        return assertThat(getResponseData(expression, Integer.class));
    }

    /**
     * Verify schema of response.
     *
     * @param schemaName String expression
     */

    public void verifySchema(final String schemaName){
        log.info("Verifying Response Schema against: {}", schemaName);

        int maxRetries = 5;
        int attempt = 0;
        final long retryWaitMillis = 2000; // 2 second wait between retries

        while (attempt < maxRetries){
            try {
                String relativePath = this.apiSetting.getSchemaPath() + schemaName;
                log.info("Loading schema from: {0}", relativePath);

                // Load schema from resources
                InputStream schemaStream = getClass().getClassLoader().getResourceAsStream(relativePath);
                if(schemaStream == null){
                    throw new IllegalArgumentException("Schema file not found: " + relativePath);
                }

                // Read schema content
                String schemaContent = new String(schemaStream.readAllBytes(), StandardCharsets.UTF_8);

                Map<String, Object> dynamicValues = getSchemaValues();
                log.debug("Dynamic values to replace: {}", dynamicValues);

                if(!dynamicValues.isEmpty()){
                    for(Map.Entry<String, Object> entry : dynamicValues.entrySet()){
                        String placeholder = "\"const: \"{" + entry.getKey() + "}\"";
                        String replacement = "\"const: \"{" + entry.getValue().toString() + "\"";

                        log.debug("Looking for placeholder: {}", placeholder);
                        log.debug("Replacing with: {}", replacement);

                        schemaContent = schemaContent.replace(placeholder, replacement);
                        log.debug("Schema content after replacement: {}", schemaContent);
                    }
                }

                JSONObject rawSchema = new JSONObject(new JSONObject(new JSONTokener(schemaContent)));

                // Check for malformed schema FIRST
                checkMalformedSchema(rawSchema);

                Schema schema = SchemaLoader.load(rawSchema);

                String responseBody = getBody().trim();
                log.debug("Response body: {0}", responseBody);

                // Handle both JSON objects and arrays
                if(responseBody.startsWith("{")){
                    JSONObject jsonObject = new JSONObject(new JSONTokener(responseBody));
                    validateResponse(schema, jsonObject, rawSchema);

                } else if (responseBody.startsWith("[")) {
                    JSONArray jsonArray = new JSONArray(new JSONTokener(responseBody));
                    validateResponse(schema, jsonArray, rawSchema);

                }else {
                    throw  new IllegalArgumentException("Expected JSON object or array but got: " + responseBody.substring(0, Math.min(50, responseBody.length())) + "...");
                }

                log.info("Api response schema validation successfully verified");
                return;

            }catch (final ValidationException e){
                attempt++;
                log.error("Schema validation failed (attept {}): {}", attempt, e.getMessage());
                log.error("Violation path: {}", e.getPointerToViolation());
                log.error("Violation keyword: {}", e.getKeyword());

                try {
                    String responseBody = getBody().trim();
                    log.error("Response that failed validation: {}", responseBody);
                }catch (Exception ex){
                    log.error("Could not log response body: {}", ex.getMessage());
                }

                if(attempt >= maxRetries){
                    handleAndThrow(RESPONSE_SCHEMA_NOT_MATCHING, e);
                }else {
                    log.info("Retrying schema validation (attempt {}) after waiting {} ms...", attempt + 1, retryWaitMillis);
                    try {
                        Thread.sleep(retryWaitMillis);
                    }catch (InterruptedException ie){
                        Thread.currentThread().interrupt();
                    }
                }
            }catch (Exception e){
                log.error("Unexpected error during schema validation: {}", e.getMessage(), e);
                throw new RuntimeException("Schema validation error", e);
            }
        }
    }

    /**
     * Helper method to validate response
     */
    private void validateResponse(Schema schema, Object responseData, JSONObject rawSchema) throws ValidationException{
        try {
            if(responseData instanceof JSONObject){
                schema.validate((JSONObject) responseData);
            }else if(responseData instanceof JSONArray){
                schema.validate((JSONArray) responseData);
            }
            log.info("Basic schema validation passed");
        }catch (ValidationException e){
            log.warn("Basic schema validation failed, attempting analysis...");
            logDetailedValidationErrors(e, responseData, rawSchema);
            throw e;
        }

        // Additional manual validation
        if(responseData instanceof JSONObject){
            validateConstValues((JSONObject) responseData, rawSchema);
        } else if (responseData instanceof JSONArray) {
            validateConstValues((JSONArray) responseData, rawSchema);
        }
    }

    /**
     * Verify status code in response
     */
    public AbstractIntegerAssert<?> verifyStatusCode(){
        log.info("Verifyng status code");
        return assertThat(getStatusCode());
    }

    /**
     * Verify status message in response
     */
    public AbstractStringAssert<?> verifyStatusMessage(){
        log.info("Verifying Status Message");
        return assertThat(getStatusMessage());
    }

    /**
     * Check for common schema malformations
     */
    private void checkMalformedSchema(JSONObject schema){
        // Check for array items malformation (common mistake)
        if(schema.has("items")){
            Object items = schema.get("items");
            if(items instanceof JSONArray){
                throw new IllegalArgumentException("Malformed schema: 'items' should be an object, not an array. " +
                        "Use \"items\": {...} instead of \"items\": [{...}]");
            }
        }

        // Recursively check nested objects
        checkNestedObjects(schema, "properties");
        checkNestedObjects(schema, "items");
        checkNestedObjects(schema, "definitions");
    }

    /**
     * Recursively check nester JSON objects for malformations
     */
    private void checkNestedObjects(JSONObject schema, String key){
        if(schema.has(key) && schema.get(key) instanceof JSONObject){
            JSONObject nested = schema.getJSONObject(key);
            for(String nestedKey: nested.keySet()){
                Object value = nested.get(nestedKey);
                if(value instanceof JSONObject){
                    checkMalformedSchema((JSONObject) value);
                }
            }
        }
    }

    public Map<String, Object> getSchemaValues(){
        if(schemaDynamicValues == null){
            schemaDynamicValues = new HashMap<>();
        }
        return schemaDynamicValues;
    }
}
