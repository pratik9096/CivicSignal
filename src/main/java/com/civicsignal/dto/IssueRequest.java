package com.civicsignal.dto;
import jakarta.validation.constraints.*;
public record IssueRequest(@NotBlank @Size(max=140) String title, @NotBlank @Size(max=3000) String description, @NotBlank @Size(max=80) String category, @NotBlank @Size(max=180) String location, @Size(max=500) String imageUrl, @NotBlank @Size(max=80) String reporterName, @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude, @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude, boolean sendToPmc) {}
