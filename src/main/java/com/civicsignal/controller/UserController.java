package com.civicsignal.controller;
import com.civicsignal.dto.ProfileRequest;
import com.civicsignal.model.AppUser;
import com.civicsignal.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/users")
public class UserController {
    private final AccountService accounts; public UserController(AccountService a){accounts=a;}
    @PutMapping("/me") public Map<String,Object> update(@Valid @RequestBody ProfileRequest r,Authentication auth){
        AppUser u=accounts.updateProfile(auth.getName(),r.name(),r.profileImageUrl());
        return Map.of("id",u.getId(),"name",u.getName(),"email",u.getEmail(),"phoneNumber",u.getPhoneNumber()==null?"":u.getPhoneNumber(),"emailVerified",u.isEmailVerified(),"role",u.getRole(),"profileImageUrl",u.getProfileImageUrl()==null?"":u.getProfileImageUrl(),"createdAt",u.getCreatedAt());
    }
}
