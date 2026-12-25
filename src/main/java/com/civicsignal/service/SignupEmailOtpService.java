package com.civicsignal.service;

import com.civicsignal.repository.AppUserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpSession;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;

@Service
public class SignupEmailOtpService {
    private record Proof(String email, Instant expires) {}
    private static final String PROOF="signup.proof";
    private final AppUserRepository users;
    private final HttpSession session;
    private final RestClient auth;

    public SignupEmailOtpService(AppUserRepository users, HttpSession session,
            @Value("${NEON_AUTH_URL}") String url,
            @Value("${PUBLIC_URL:https://civicsignal-pune.onrender.com}") String origin) {
        this.users=users;
        this.session=session;
        auth=RestClient.builder().baseUrl(url).defaultHeader("Origin",origin).build();
    }

    private JsonNode post(String path, Map<String,String> body) {
        try {
            return auth.post().uri(path).body(body).retrieve().body(JsonNode.class);
        } catch(RestClientResponseException ex) {
            if(ex.getStatusCode().value()==429)
                throw new IllegalArgumentException("Too many requests. Please wait before trying again.");
            throw new IllegalArgumentException("Verification failed. Check your code or request a new one.");
        } catch(RestClientException ex) {
            throw new IllegalArgumentException("Email verification is temporarily unavailable.");
        }
    }

    public void send(String address) {
        String email=address.trim().toLowerCase(Locale.ROOT);
        if(users.existsByEmailIgnoreCase(email)) throw new IllegalArgumentException("Account already registered. Please log in.");
        session.removeAttribute(PROOF);
        JsonNode result=post("/email-otp/send-verification-otp",Map.of("email",email,"type","sign-in"));
        if(result==null || !result.path("success").asBoolean())
            throw new IllegalArgumentException("Unable to send the code. Try again later.");
        session.setAttribute("signup.email",email);
    }

    public void verify(String address,String code) {
        String email=address.trim().toLowerCase(Locale.ROOT);
        if(!email.equals(session.getAttribute("signup.email"))) throw new IllegalArgumentException("Request a code in this browser first.");
        JsonNode result=post("/sign-in/email-otp",Map.of("email",email,"otp",code));
        if(result==null || !result.path("user").path("emailVerified").asBoolean()
                || !email.equalsIgnoreCase(result.path("user").path("email").asText()))
            throw new IllegalArgumentException("Email could not be verified.");
        session.removeAttribute("signup.email");
        session.setAttribute(PROOF,new Proof(email,Instant.now().plusSeconds(600)));
    }

    public void consumeVerified(String email) {
        Object value=session.getAttribute(PROOF);
        session.removeAttribute(PROOF);
        if(!(value instanceof Proof proof) || !proof.email().equalsIgnoreCase(email) || !proof.expires().isAfter(Instant.now()))
            throw new IllegalArgumentException("Verify this email in this browser before registering.");
    }
}
