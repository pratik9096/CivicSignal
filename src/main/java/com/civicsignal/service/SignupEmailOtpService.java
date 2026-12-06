package com.civicsignal.service;

import com.civicsignal.model.SignupEmailOtp;
import com.civicsignal.repository.AppUserRepository;
import com.civicsignal.repository.SignupEmailOtpRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Optional;

@Service
public class SignupEmailOtpService {
    private static final SecureRandom RANDOM=new SecureRandom();
    private final SignupEmailOtpRepository otps;
    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final JavaMailSender mail;
    private final String from;

    public SignupEmailOtpService(SignupEmailOtpRepository otps,AppUserRepository users,PasswordEncoder encoder,JavaMailSender mail,@Value("${app.mail.from:}") String from){
        this.otps=otps;this.users=users;this.encoder=encoder;this.mail=mail;this.from=from;
    }

    @Transactional
    public void send(String rawEmail){
        String email=normalize(rawEmail);if(users.existsByEmailIgnoreCase(email))throw new IllegalArgumentException("An account with this email already exists.");
        if(from.isBlank())throw new IllegalArgumentException("Email sender is not configured. Set BREVO_FROM_EMAIL in the Eclipse run configuration.");
        Instant now=Instant.now();SignupEmailOtp record=otps.findById(email).orElseGet(()->new SignupEmailOtp(email));
        if(record.getLastSentAt()!=null&&record.getLastSentAt().isAfter(now.minusSeconds(60)))throw new IllegalArgumentException("Wait one minute before requesting another code.");
        if(record.getCreatedAt()!=null&&record.getCreatedAt().isAfter(now.minus(1,ChronoUnit.HOURS))&&record.getSendCount()>=5)throw new IllegalArgumentException("Too many codes requested. Try again in an hour.");
        int count=record.getCreatedAt()!=null&&record.getCreatedAt().isAfter(now.minus(1,ChronoUnit.HOURS))?record.getSendCount():0;
        String code=String.format(Locale.ROOT,"%06d",RANDOM.nextInt(1_000_000));
        record.setCodeHash(encoder.encode(code));record.setCreatedAt(now);record.setExpiresAt(now.plus(10,ChronoUnit.MINUTES));record.setLastSentAt(now);record.setSendCount(count+1);record.setAttempts(0);record.setVerifiedAt(null);
        otps.save(record);
        try{
            SimpleMailMessage message=new SimpleMailMessage();message.setFrom(from);message.setTo(email);message.setSubject("Your CivicSignal verification code");message.setText("Your CivicSignal signup code is "+code+". It expires in 10 minutes. If you did not request this code, you can ignore this message.");mail.send(message);
        }catch(MailException e){throw new IllegalArgumentException("Brevo could not send the email. Check your SMTP login, SMTP key, and verified sender.");}
    }

    @Transactional(noRollbackFor=IllegalArgumentException.class)
    public void verify(String rawEmail,String code){
        String email=normalize(rawEmail);Optional<SignupEmailOtp> found=otps.findById(email);if(found.isEmpty())throw new IllegalArgumentException("Request a verification code first.");
        SignupEmailOtp record=found.get();Instant now=Instant.now();
        if(!record.getExpiresAt().isAfter(now)){otps.delete(record);throw new IllegalArgumentException("That code expired. Request a new one.");}
        if(record.getAttempts()>=5){otps.delete(record);throw new IllegalArgumentException("Too many incorrect attempts. Request a new code.");}
        record.setAttempts(record.getAttempts()+1);
        if(!encoder.matches(code,record.getCodeHash())){otps.save(record);throw new IllegalArgumentException("That code is incorrect.");}
        record.setVerifiedAt(now);otps.save(record);
    }

    @Transactional
    public void consumeVerified(String rawEmail){
        String email=normalize(rawEmail);SignupEmailOtp record=otps.findById(email).orElseThrow(()->new IllegalArgumentException("Verify your email before creating the account."));
        if(record.getVerifiedAt()==null||!record.getExpiresAt().isAfter(Instant.now()))throw new IllegalArgumentException("Email verification expired. Request and verify a new code.");
        otps.delete(record);
    }

    private String normalize(String email){return email.trim().toLowerCase(Locale.ROOT);}
}
