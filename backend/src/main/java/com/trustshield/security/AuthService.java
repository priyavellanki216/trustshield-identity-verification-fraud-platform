package com.trustshield.security;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Locale;

@Service
public class AuthService {
    private final AppUserRepository users;
    private final PasswordEncoder passwords;
    private final JwtService jwt;

    public AuthService(AppUserRepository users, PasswordEncoder passwords, JwtService jwt) {
        this.users = users;
        this.passwords = passwords;
        this.jwt = jwt;
    }

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmailIgnoreCase(email)) throw conflict();
        AppUser user = new AppUser(email, passwords.encode(request.password()), "OPERATIONS_USER");
        try {
            return response(users.saveAndFlush(user));
        } catch (DataIntegrityViolationException duplicate) {
            throw conflict();
        }
    }

    @Transactional(readOnly = true)
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        AppUser user = users.findByEmailIgnoreCase(normalize(request.email()))
                .orElseThrow(AuthService::unauthorized);
        if (!user.isEnabled() || !passwords.matches(request.password(), user.getPasswordHash())) {
            throw unauthorized();
        }
        return response(user);
    }

    private AuthDtos.AuthResponse response(AppUser user) {
        JwtService.IssuedToken token = jwt.issue(user);
        return new AuthDtos.AuthResponse(token.value(), "Bearer", token.expiresAt(), user.getEmail(), user.getRole());
    }

    private static String normalize(String email) { return email.trim().toLowerCase(Locale.ROOT); }
    private static ResponseStatusException conflict() { return new ResponseStatusException(HttpStatus.CONFLICT, "Account already exists"); }
    private static ResponseStatusException unauthorized() { return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"); }
}
