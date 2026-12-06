package com.civicsignal.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="signup_email_otps")
public class SignupEmailOtp {
    @Id @Column(length=190) private String email;
    @Column(nullable=false,length=100) private String codeHash;
    @Column(nullable=false) private Instant createdAt;
    @Column(nullable=false) private Instant expiresAt;
    @Column(nullable=false) private Instant lastSentAt;
    @Column(nullable=false) private int sendCount;
    @Column(nullable=false) private int attempts;
    private Instant verifiedAt;

    protected SignupEmailOtp() {}
    public SignupEmailOtp(String email){this.email=email;}
    public String getEmail(){return email;} public String getCodeHash(){return codeHash;}
    public void setCodeHash(String value){codeHash=value;} public Instant getCreatedAt(){return createdAt;}
    public void setCreatedAt(Instant value){createdAt=value;} public Instant getExpiresAt(){return expiresAt;}
    public void setExpiresAt(Instant value){expiresAt=value;} public Instant getLastSentAt(){return lastSentAt;}
    public void setLastSentAt(Instant value){lastSentAt=value;} public int getSendCount(){return sendCount;}
    public void setSendCount(int value){sendCount=value;} public int getAttempts(){return attempts;}
    public void setAttempts(int value){attempts=value;} public Instant getVerifiedAt(){return verifiedAt;}
    public void setVerifiedAt(Instant value){verifiedAt=value;}
}
