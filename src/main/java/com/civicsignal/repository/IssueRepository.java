package com.civicsignal.repository;
import com.civicsignal.model.Issue;
import com.civicsignal.model.IssueStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface IssueRepository extends JpaRepository<Issue,Long> { List<Issue> findAllByOrderByCreatedAtDesc(); List<Issue> findByStatusOrderByCreatedAtDesc(IssueStatus status); List<Issue> findByReporterEmailIgnoreCaseOrderByCreatedAtDesc(String email); }
