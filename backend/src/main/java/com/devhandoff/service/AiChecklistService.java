package com.devhandoff.service;
import com.devhandoff.model.*;import com.devhandoff.repo.HandoverRepository;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service public class AiChecklistService {
 private final HandoverService handovers;private final HandoverRepository repo;private final GroqClient groq;
 public AiChecklistService(HandoverService h,HandoverRepository r,GroqClient g){handovers=h;repo=r;groq=g;}
 @Transactional public List<ChecklistItem> generate(long id){
  Handover h=handovers.get(id);
  String prompt="Project: "+h.projectName+"; Task: "+h.title+"; Description: "+h.description+"; Pending: "+h.pendingWork+"; Issues: "+h.knownIssues;
  List<String> generated=groq.generate(prompt);h.checklist.clear();for(String text:generated)h.checklist.add(new ChecklistItem(text,h));repo.save(h);return h.checklist;
 }
}
