package com.civicsignal.dto;
import com.civicsignal.model.IssueStatus;
import jakarta.validation.constraints.*;
public record IssueUpdateRequest(@NotBlank @Size(max=140) String title, @NotBlank @Size(max=3000) String description, @NotBlank @Size(max=80) String category, @NotBlank @Size(max=180) String location, @Size(max=500) String imageUrl, @NotNull IssueStatus status) {}
