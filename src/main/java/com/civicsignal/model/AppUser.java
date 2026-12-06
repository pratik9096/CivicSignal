package com.civicsignal.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="app_users")
public class AppUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=80) private String name;
    @Column(nullable=false,unique=true,length=190) private String email;
    @Column(nullable=false,length=100) private String password;
    @Column(nullable=false,length=20) private String role;
    @Column(length=24) private String phoneNumber="";
    @Column(nullable=false) private boolean emailVerified=true;
    @Column(length=500) private String profileImageUrl="";
    @Column(nullable=false) private Instant createdAt=Instant.now();
    protected AppUser() {}
    public AppUser(String name,String email,String password,String role){this.name=name;this.email=email.toLowerCase();this.password=password;this.role=role;}
    public AppUser(String name,String email,String password,String role,String phoneNumber){this(name,email,password,role);this.phoneNumber=phoneNumber;this.emailVerified=true;}
    public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
    public String getEmail(){return email;} public String getPassword(){return password;} public String getRole(){return role;} public Instant getCreatedAt(){return createdAt;}
    public String getProfileImageUrl(){return profileImageUrl;} public void setProfileImageUrl(String v){profileImageUrl=v;}
    public String getPhoneNumber(){return phoneNumber;} public boolean isEmailVerified(){return emailVerified;}
}
