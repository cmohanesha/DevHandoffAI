package com.devhandoff.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.*;
@Entity public class Handover {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @NotBlank public String projectName;
 @NotBlank public String title;
 @NotBlank @Column(length=5000) public String description;
 public String status="IN_PROGRESS";
 @Column(length=2000) public String pendingWork;
 @Column(length=2000) public String knownIssues;
 @OneToMany(mappedBy="handover",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.EAGER) public List<ChecklistItem> checklist=new ArrayList<>();
}
