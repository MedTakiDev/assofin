package com.association.assofin.shared.error;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import java.util.Arrays;
import java.util.List;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Documents the error format in the OpenAPI spec: a {@code ProblemDetail} schema (with every {@code
 * code} of {@link BusinessErrorCodes} listed) and {@code 4XX}/{@code 5XX} responses on every
 * operation. springdoc doesn't infer them from {@link GlobalExceptionHandler}.
 */
@Configuration
class ProblemDetailsOpenApi {

    static final String SCHEMA = "ProblemDetail";
    private static final String REF = "#/components/schemas/" + SCHEMA;

    @Bean
    OpenApiCustomizer problemDetailsCustomizer() {
        return openApi -> {
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }
            openApi.getComponents()
                    .addSchemas(SCHEMA, problemDetailSchema())
                    .addSchemas("FieldViolation", fieldViolationSchema());

            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths()
                    .values()
                    .forEach(path -> path.readOperations().forEach(operation -> {
                        operation.getResponses().putIfAbsent("4XX", errorResponse("Client error. Branch on `code`."));
                        operation
                                .getResponses()
                                .putIfAbsent("5XX", errorResponse("Server error. Quote `errorId` to support."));
                    }));
        };
    }

    private static ApiResponse errorResponse(String description) {
        return new ApiResponse()
                .description(description)
                .content(new Content()
                        .addMediaType(
                                org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                new MediaType().schema(new Schema<>().$ref(REF))));
    }

    private static Schema<?> problemDetailSchema() {
        List<String> codes =
                Arrays.stream(BusinessErrorCodes.values()).map(Enum::name).toList();
        return new ObjectSchema()
                .description("RFC 9457 Problem Details, the body of every error response")
                .addProperty("type", new StringSchema().example("about:blank"))
                .addProperty("title", new StringSchema().description("Fixed title of the code"))
                .addProperty("status", new IntegerSchema().description("HTTP status"))
                .addProperty("detail", new StringSchema().description("Client-safe explanation of this occurrence"))
                .addProperty("instance", new StringSchema().description("Request path"))
                .addProperty(
                        ProblemDetails.CODE,
                        new StringSchema()
                                ._enum(codes)
                                .description("Stable error code: branch and translate on it, never on the text"))
                .addProperty(ProblemDetails.TIMESTAMP, new StringSchema().format("date-time"))
                .addProperty(
                        ProblemDetails.REQUEST_ID,
                        new StringSchema().description("The request's X-Request-Id: quote it to support"))
                .addProperty(
                        ProblemDetails.ERROR_ID,
                        new StringSchema().description("5xx only: the same value as requestId"))
                .addProperty(
                        ProblemDetails.ERRORS,
                        new ArraySchema()
                                .items(new Schema<>().$ref("#/components/schemas/FieldViolation"))
                                .description("Validation failures (code VALIDATION_FAILED) only"))
                .required(List.of("type", "title", "status", "detail", ProblemDetails.CODE, ProblemDetails.TIMESTAMP));
    }

    private static Schema<?> fieldViolationSchema() {
        return new ObjectSchema()
                .addProperty("field", new StringSchema().description("Absent for a rule on the whole object"))
                .addProperty("message", new StringSchema())
                .required(List.of("message"));
    }
}
