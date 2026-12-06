package com.civicsignal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmailOtpRequest(@NotBlank @Email @Size(max=190) String email) {}
