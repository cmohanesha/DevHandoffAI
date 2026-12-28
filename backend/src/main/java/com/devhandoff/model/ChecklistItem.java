package com.devhandoff.model;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity public class ChecklistItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(length=1000) public String text;
 public boolean done;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="handover_id") @JsonIgnore public Handover handover;
 public ChecklistItem(){} public ChecklistItem(String text,Handover h){this.text=text;this.handover=h;}
}
