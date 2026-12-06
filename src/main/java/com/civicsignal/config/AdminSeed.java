package com.civicsignal.config;
import com.civicsignal.model.AppUser;
import com.civicsignal.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration public class AdminSeed {
    @Bean ApplicationRunner seed(AppUserRepository users,PasswordEncoder encoder,
      @Value("${app.admin.username:}") String username,
      @Value("${app.admin.password:}") String password){
        return args->{if(username!=null&&!username.isBlank()&&password!=null&&!password.isBlank()&&!users.existsByEmailIgnoreCase(username))users.save(new AppUser("CivicSignal Admin",username,encoder.encode(password),"ADMIN"));};
    }
}
