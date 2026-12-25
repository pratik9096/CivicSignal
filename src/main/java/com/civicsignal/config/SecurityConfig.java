package com.civicsignal.config;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {
    @Bean SecurityFilterChain security(HttpSecurity h)throws Exception {
        return h.exceptionHandling(e->e.authenticationEntryPoint((req,res,x)->res.sendError(401))).authorizeHttpRequests(a->a
            .requestMatchers("/","/*.html","/*.js","/api/auth/**").permitAll()
            .requestMatchers("/api/issues/mine").authenticated()
            .requestMatchers(HttpMethod.POST,"/api/issues/*/send-to-pmc").authenticated()
            .requestMatchers(HttpMethod.GET,"/api/issues/**").permitAll()
            .requestMatchers(HttpMethod.POST,"/api/issues","/api/uploads").authenticated()
            .requestMatchers("/api/users/me").authenticated()
            .requestMatchers(HttpMethod.PUT,"/api/issues/**").hasRole("ADMIN")
            .requestMatchers(HttpMethod.DELETE,"/api/issues/**").hasRole("ADMIN")
            .anyRequest().permitAll())
            .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)).build();
    }
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration c)throws Exception{return c.getAuthenticationManager();}
    @Bean SecurityContextRepository securityContextRepository(){return new HttpSessionSecurityContextRepository();}
}
