package com.trustshield.application;
import jakarta.validation.constraints.*;
public record OnboardingRequest(@NotBlank @Size(max=120) String fullName,@NotBlank @Email @Size(max=200) String email,@NotBlank @Pattern(regexp="[+0-9 ()-]{7,32}") String phone,@NotBlank @Size(max=240) String address,@NotBlank @Size(max=100) String deviceId,boolean emailVerified,boolean phoneVerified,boolean identityMatch,@Min(0) @Max(20) int verificationFailures) {}
