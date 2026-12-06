package com.civicsignal.dto;
import jakarta.validation.constraints.*;
public record ProfileRequest(@NotBlank @Size(max=80) String name,@Size(max=500) String profileImageUrl){}
