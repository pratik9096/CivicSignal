package com.civicsignal.service;
import com.civicsignal.dto.RegisterRequest;
import com.civicsignal.model.AppUser;
import com.civicsignal.repository.AppUserRepository;
import com.civicsignal.service.SignupEmailOtpService;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService implements UserDetailsService {
    @org.springframework.beans.factory.annotation.Value("${CIVIC_OWNER_EMAIL:}") private String owner;
    private final AppUserRepository users; private final PasswordEncoder encoder; private final SignupEmailOtpService emailOtps;
    public AccountService(AppUserRepository users,PasswordEncoder encoder,SignupEmailOtpService emailOtps){this.users=users;this.encoder=encoder;this.emailOtps=emailOtps;}
    public UserDetails loadUserByUsername(String email){
        AppUser u=users.findByEmailIgnoreCase(email).orElseThrow(()->new UsernameNotFoundException("Account not found"));
        return User.withUsername(u.getEmail()).password(u.getPassword()).disabled(!u.isEmailVerified()).roles(u.getRole()).build();
    }
    @Transactional public AppUser register(RegisterRequest r){
        String email=r.email().trim().toLowerCase();
        if(users.existsByEmailIgnoreCase(email))throw new IllegalArgumentException("An account with this email already exists");
        emailOtps.consumeVerified(email);
        return users.save(new AppUser(r.name().trim(),email,encoder.encode(r.password()),email.equalsIgnoreCase(owner)?"ADMIN":"USER",r.phoneNumber().trim()));
    }
    public AppUser byEmail(String email){return users.findByEmailIgnoreCase(email).orElseThrow(()->new UsernameNotFoundException("Account not found"));}
    @Transactional public AppUser updateProfile(String email,String name,String profileImageUrl){AppUser u=byEmail(email);u.setName(name.trim());if(profileImageUrl!=null&&profileImageUrl.startsWith("/uploads/"))u.setProfileImageUrl(profileImageUrl);return u;}
}
