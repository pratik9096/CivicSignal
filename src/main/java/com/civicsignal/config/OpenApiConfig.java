package com.civicsignal.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.*;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.*;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI civicApi() {
        return new OpenAPI().info(new Info().title("CivicSignal API").version("1.0.0")
            .description("Explore Pune community reports. Try GET requests here. For writes, use a client with a cookie jar. Fetch GET /api/auth/csrf and send its token in X-CSRF-TOKEN with the same session. Refresh after login."))
            .servers(List.of(new Server().url("/")))
            .components(new Components()
                .addSecuritySchemes("session",new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                    .in(SecurityScheme.In.COOKIE).name("JSESSIONID"))
                .addSecuritySchemes("csrf",new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                    .in(SecurityScheme.In.HEADER).name("X-CSRF-TOKEN")));
    }

    @Bean
    OpenApiCustomizer describeOperations() {
        return api -> api.getPaths().forEach((path,item) -> item.readOperationsMap().forEach((method,op) -> {
            String key = method.name()+" "+path;
            boolean write = method != PathItem.HttpMethod.GET;
            boolean admin = key.equals("PUT /api/issues/{id}") || key.equals("DELETE /api/issues/{id}");
            boolean login = admin || path.equals("/api/auth/me") || path.equals("/api/users/me")
                || path.endsWith("/mine") || (write && !path.startsWith("/api/auth/"));
            String group = path.startsWith("/api/auth/") ? "Authentication" :
                path.contains("/uploads") ? "Photos" : path.startsWith("/api/users/") ? "Profile" :
                path.contains("pmc") ? "PMC CARE" : admin ? "Administration" : "Reports";
            op.setTags(List.of(group));
            op.setSummary(switch(key) {
                case "GET /api/auth/csrf" -> "Get a CSRF token for the current session";
                case "POST /api/auth/send-signup-otp" -> "Request a signup code from Neon Auth";
                case "POST /api/auth/verify-signup-otp" -> "Verify the six-digit code in the same browser";
                case "POST /api/auth/register" -> "Register the verified email within ten minutes";
                case "POST /api/auth/login" -> "Sign in with email and password";
                case "POST /api/auth/logout" -> "Invalidate the session";
                case "GET /api/auth/me" -> "Read the signed-in account and role";
                case "PUT /api/users/me" -> "Update display name and profile photo";
                case "GET /api/issues" -> "List reports newest first, optionally filtered by status";
                case "GET /api/issues/{id}" -> "Read a public report";
                case "GET /api/issues/mine" -> "List reports linked to the signed-in email";
                case "POST /api/issues" -> "Publish a report with optional coordinates and photo";
                case "PUT /api/issues/{id}" -> "Edit a report and its status (admin)";
                case "DELETE /api/issues/{id}" -> "Delete a report (admin)";
                case "GET /api/issues/{id}/pmc-access" -> "Check whether the caller may contact PMC";
                case "POST /api/issues/{id}/send-to-pmc" -> "Attempt email delivery as reporter or administrator";
                case "POST /api/uploads" -> "Upload a photo and return its relative URL";
                case "GET /uploads/{id}" -> "Read a published photo or your own upload";
                default -> op.getOperationId();
            });
            if (login || write) {
                SecurityRequirement auth = new SecurityRequirement();
                if (login) auth.addList("session");
                if (write) auth.addList("csrf");
                op.setSecurity(List.of(auth));
            }
            if (write) {
                error(op,"400","Invalid input or verification state");
                error(op,"403","Missing or invalid CSRF token, or insufficient permissions");
            }
            if (login) error(op,"401","Sign in first");
            if (path.contains("{id}")) error(op,"404","Resource unavailable");
            if (path.equals("/api/uploads")) {
                op.setDescription("Send file as multipart/form-data. JPEG, PNG, GIF or WebP. Maximum 5 MB per image and 25 MB per account.");
                ObjectSchema upload = new ObjectSchema();
                upload.addProperty("file",new BinarySchema());
                upload.setRequired(List.of("file"));
                op.setParameters(null);
                op.setRequestBody(new io.swagger.v3.oas.models.parameters.RequestBody()
                    .required(true).content(new Content().addMediaType("multipart/form-data",new MediaType().schema(upload))));
                error(op,"413","Upload limit exceeded");
            }
            if (path.startsWith("/uploads/")) {
                Content types = new Content();
                for (String type : List.of("image/jpeg","image/png","image/webp","image/gif"))
                    types.addMediaType(type,new MediaType().schema(new BinarySchema()));
                op.getResponses().addApiResponse("200",new ApiResponse().description("Image bytes").content(types));
            }
            if (key.equals("POST /api/issues") || path.endsWith("/send-to-pmc"))
                op.setDescription("Keep sendToPmc false for dashboard-only posts. Server email requires SMTP configuration. A null pmcSubmittedAt means no confirmed send. An email is not a PMC ticket.");
            if (key.equals("POST /api/auth/logout")) {
                op.getResponses().remove("200");
                op.getResponses().addApiResponse("204",new ApiResponse().description("Session invalidated"));
            }
            if (key.equals("POST /api/auth/login")) error(op,"401","Invalid credentials");
            if (key.equals("GET /api/auth/csrf")) {
                op.setParameters(null);
                ObjectSchema csrf = new ObjectSchema();
                csrf.addProperty("token",new StringSchema());
                op.getResponses().addApiResponse("200",new ApiResponse().description("Token for this session")
                    .content(new Content().addMediaType("application/json",new MediaType().schema(csrf))));
            }
        }));
    }

    private static void error(Operation op,String code,String message) {
        op.getResponses().addApiResponse(code,new ApiResponse().description(message));
    }
}
