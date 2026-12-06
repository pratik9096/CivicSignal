package com.civicsignal.dto;
import jakarta.validation.constraints.*;
public record RegisterRequest(@NotBlank @Size(max=80) String name,@NotBlank @Email @Size(max=190) String email,@NotBlank @Pattern(regexp="^\\+?[0-9() -]{8,24}$",message="Enter a valid phone number") String phoneNumber,@NotBlank @Size(min=8,max=72) String password){}
