package com.civicsignal.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.Instant;

@org.hibernate.annotations.SQLRestriction("reporter_email is not null or id not between 1 and 6 or image_url is null or image_url not like '/uploads/cd4bd340-2fea-42a9-86d6-af09770ae00%'")
@Entity @Table(name="issues")
public class Issue {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=140) private String title;
 @Column(nullable=false,length=3000) private String description;
 @Column(nullable=false,length=80) private String category;
 @Column(nullable=false,length=180) private String location;
 @Column(length=500) private String imageUrl;
 @Column private Double latitude;
 @Column private Double longitude;
 @Column(nullable=false,length=80) private String reporterName;
 @Column(length=190) private String reporterEmail;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private IssueStatus status=IssueStatus.REPORTED;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 @Column(nullable=false) private Instant updatedAt=Instant.now();
 @Column private Instant pmcSubmittedAt;
 @PreUpdate void beforeUpdate(){updatedAt=Instant.now();}
 public Long getId(){return id;} public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getCategory(){return category;} public void setCategory(String v){category=v;}
 public String getLocation(){return location;} public void setLocation(String v){location=v;}
 public String getImageUrl(){return imageUrl;} public void setImageUrl(String v){imageUrl=v;}
 public Double getLatitude(){return latitude;} public void setLatitude(Double v){latitude=v;}
 public Double getLongitude(){return longitude;} public void setLongitude(Double v){longitude=v;}
 public String getReporterName(){return reporterName;} public void setReporterName(String v){reporterName=v;}
 @JsonIgnore public String getReporterEmail(){return reporterEmail;} public void setReporterEmail(String v){reporterEmail=v;}
 public IssueStatus getStatus(){return status;} public void setStatus(IssueStatus v){status=v;}
 public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
 public Instant getPmcSubmittedAt(){return pmcSubmittedAt;} public void setPmcSubmittedAt(Instant v){pmcSubmittedAt=v;}
}
