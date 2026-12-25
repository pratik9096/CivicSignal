package com.civicsignal.service;

import com.civicsignal.dto.*;
import com.civicsignal.model.*;
import com.civicsignal.repository.AppUserRepository;
import com.civicsignal.repository.IssueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class IssueService {
    private static final Logger log = LoggerFactory.getLogger(IssueService.class);
    @org.springframework.beans.factory.annotation.Autowired private org.springframework.jdbc.core.JdbcTemplate db;
    private final IssueRepository repo;
    private final AppUserRepository users;
    private final JavaMailSender mail;
    private final String from;
    private final String pmcEmail;

    public IssueService(IssueRepository repo, AppUserRepository users, JavaMailSender mail,
                        @Value("${app.mail.from:}") String from,
                        @Value("${app.pmc.email:feedback@punecorporation.org}") String pmcEmail) {
        this.repo = repo;
        this.users = users;
        this.mail = mail;
        this.from = from;
        this.pmcEmail = pmcEmail;
    }

    public List<Issue> all() { return repo.findAllByOrderByCreatedAtDesc(); }
    public List<Issue> byStatus(IssueStatus status) { return repo.findByStatusOrderByCreatedAtDesc(status); }
    public Issue get(Long id) { return repo.findById(id).orElseThrow(() -> new IssueNotFoundException(id)); }

    public Issue create(IssueRequest r, String email) {
        Issue issue = new Issue();
        issue.setTitle(r.title().trim());
        issue.setDescription(r.description().trim());
        issue.setCategory(r.category());
        issue.setLocation(r.location().trim());
        if (r.imageUrl()!=null && (!r.imageUrl().matches("/uploads/[0-9a-f-]{36}") ||
            !Boolean.TRUE.equals(db.queryForObject("select exists(select 1 from civic_images where id=? and owner_email=?)",Boolean.class,r.imageUrl().substring(9),email))))
            throw new IllegalArgumentException("Choose a photo you uploaded.");
        issue.setImageUrl(r.imageUrl());
        issue.setReporterName(r.reporterName().trim());
        issue.setReporterEmail(email);
        issue.setLatitude(r.latitude());
        issue.setLongitude(r.longitude());
        Issue saved = repo.save(issue);
        sendSubmissionConfirmation(saved, email);
        if (r.sendToPmc()) submitIssueToPmc(saved);
        return saved;
    }

    public Issue sendToPmc(Long id, String email, boolean admin) {
        Issue issue = get(id);
        if (!admin && (email == null || issue.getReporterEmail() == null
                || !issue.getReporterEmail().equalsIgnoreCase(email))) {
            throw new AccessDeniedException("Only the issue reporter or an administrator can send this report to PMC.");
        }
        submitIssueToPmc(issue);
        return issue;
    }

    public boolean canSendToPmc(Long id, String email, boolean admin) {
        Issue issue = get(id);
        return admin || (email != null && issue.getReporterEmail() != null
                && issue.getReporterEmail().equalsIgnoreCase(email));
    }

    private boolean submitIssueToPmc(Issue issue) {
        if (issue.getPmcSubmittedAt() != null) return true;
        if (from == null || from.isBlank() || pmcEmail == null || pmcEmail.isBlank()) {
            log.warn("PMC email was not sent for issue {} because the sender or PMC address is not configured.", issue.getId());
            return false;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(pmcEmail);
            message.setReplyTo(issue.getReporterEmail() == null ? from : issue.getReporterEmail());
            message.setSubject("CivicSignal civic issue report: " + issue.getTitle());
            StringBuilder body = new StringBuilder("A resident has submitted this civic issue report through CivicSignal.\n\n")
                    .append("Title: ").append(issue.getTitle()).append('\n')
                    .append("Category: ").append(issue.getCategory()).append('\n')
                    .append("Description: ").append(issue.getDescription()).append('\n')
                    .append("Location: ").append(issue.getLocation()).append('\n')
                    .append("Reporter: ").append(issue.getReporterName()).append('\n');
            if (issue.getReporterEmail() != null) body.append("Reporter email: ").append(issue.getReporterEmail()).append('\n');
            if (issue.getLatitude() != null && issue.getLongitude() != null) {
                body.append("Map location: https://www.google.com/maps/search/?api=1&query=")
                        .append(issue.getLatitude()).append(',').append(issue.getLongitude()).append('\n');
            }
            if (issue.getImageUrl() != null && !issue.getImageUrl().isBlank()) body.append("Issue photo: https://civicsignal-pune.onrender.com").append(issue.getImageUrl()).append('\n');
            body.append("\nCivicSignal report ID: ").append(issue.getId())
                    .append("\nPlease note: this email is a resident-submitted report and does not itself create a PMC ticket or reference number.");
            message.setText(body.toString());
            mail.send(message);
            issue.setPmcSubmittedAt(java.time.Instant.now());
            repo.save(issue);
            return true;
        } catch (MailException ex) {
            log.warn("Could not email issue {} to PMC CARE.", issue.getId(), ex);
            return false;
        }
    }

    private void sendSubmissionConfirmation(Issue issue, String email) {
        if (email == null || email.isBlank() || from == null || from.isBlank()) return;
        users.findByEmailIgnoreCase(email).filter(AppUser::isEmailVerified).ifPresent(user -> {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(from);
                message.setTo(user.getEmail());
                message.setSubject("CivicSignal received your report: " + issue.getTitle());
                message.setText("Hello " + user.getName() + ",\n\n"
                        + "Your issue report has been submitted to CivicSignal.\n\n"
                        + "Title: " + issue.getTitle() + "\n"
                        + "Location: " + issue.getLocation() + "\n"
                        + "Status: " + issue.getStatus() + "\n\n"
                        + "You can follow its progress from your CivicSignal profile.\n\n"
                        + "Thank you for helping improve your community.");
                mail.send(message);
            } catch (MailException ex) {
                log.warn("Issue {} was saved, but its confirmation email could not be sent.", issue.getId(), ex);
            }
        });
    }

    public List<Issue> mine(String email) { return repo.findByReporterEmailIgnoreCaseOrderByCreatedAtDesc(email); }
    @Transactional public Issue update(Long id, IssueUpdateRequest r) { Issue i=get(id); i.setTitle(r.title().trim()); i.setDescription(r.description().trim()); i.setCategory(r.category()); i.setLocation(r.location().trim());  i.setStatus(r.status()); return i; }
    public void delete(Long id) { repo.delete(get(id)); }
    public static class IssueNotFoundException extends RuntimeException { public IssueNotFoundException(Long id) { super("Issue " + id + " was not found"); } }
}
