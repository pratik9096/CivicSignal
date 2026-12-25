package com.civicsignal.controller;
import com.civicsignal.dto.*;
import com.civicsignal.model.AppUser;
import com.civicsignal.repository.AppUserRepository;
import com.civicsignal.service.AccountService;
import com.civicsignal.service.SignupEmailOtpService;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.*;
import org.springframework.security.core.context.*;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AccountService accounts; private final AppUserRepository users;
    private final AuthenticationManager manager; private final SecurityContextRepository contexts;
    private final SignupEmailOtpService emailOtps;
    public AuthController(AccountService a,AppUserRepository u,AuthenticationManager m,SecurityContextRepository c,SignupEmailOtpService emailOtps){accounts=a;users=u;manager=m;contexts=c;this.emailOtps=emailOtps;}
    @GetMapping("/csrf") public Map<String,String> csrf(org.springframework.security.web.csrf.CsrfToken token){
        return Map.of("token",token.getToken());
    }
    @PostMapping("/send-signup-otp") public ResponseEntity<Map<String,String>> sendSignupOtp(@Valid @RequestBody EmailOtpRequest r){emailOtps.send(r.email());return ResponseEntity.ok(Map.of("message","Verification code sent. Check your inbox."));}
    @PostMapping("/verify-signup-otp") public ResponseEntity<Map<String,String>> verifySignupOtp(@Valid @RequestBody EmailOtpVerifyRequest r){emailOtps.verify(r.email(),r.code());return ResponseEntity.ok(Map.of("message","Email verified."));}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> register(@Valid @RequestBody RegisterRequest r){return view(accounts.register(r));}
    @PostMapping("/login")
    public Map<String,Object> login(@Valid @RequestBody LoginRequest r,HttpServletRequest req,HttpServletResponse res){
        Authentication auth=manager.authenticate(new UsernamePasswordAuthenticationToken(r.email().trim().toLowerCase(),r.password()));
        if(req.getSession(false)!=null)req.changeSessionId();
        SecurityContext ctx=SecurityContextHolder.createEmptyContext();ctx.setAuthentication(auth);SecurityContextHolder.setContext(ctx);contexts.saveContext(ctx,req,res);
        return view(accounts.byEmail(auth.getName()));
    }
    @PostMapping("/logout") public ResponseEntity<Void> logout(HttpServletRequest req){SecurityContextHolder.clearContext();if(req.getSession(false)!=null)req.getSession(false).invalidate();return ResponseEntity.noContent().build();}
    @GetMapping("/me") public ResponseEntity<?> me(Authentication auth){
        if(auth==null||auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken)return ResponseEntity.status(401).body(Map.of("error","Not signed in"));
        return ResponseEntity.ok(view(accounts.byEmail(auth.getName())));
    }
    private Map<String,Object> view(AppUser u){return Map.of("id",u.getId(),"name",u.getName(),"email",u.getEmail(),"phoneNumber",u.getPhoneNumber()==null?"":u.getPhoneNumber(),"emailVerified",u.isEmailVerified(),"role",u.getRole(),"profileImageUrl",u.getProfileImageUrl()==null?"":u.getProfileImageUrl(),"createdAt",u.getCreatedAt());}
}
