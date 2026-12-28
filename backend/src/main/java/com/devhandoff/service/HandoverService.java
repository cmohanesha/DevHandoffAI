package com.devhandoff.service;
import com.devhandoff.repo.*;
import com.devhandoff.model.*;
import com.devhandoff.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
@Service public class HandoverService {
 private final HandoverRepository handovers; private final ChecklistRepository items;
 public HandoverService(HandoverRepository h,ChecklistRepository i){handovers=h;items=i;}
 public List<Handover> all(){return handovers.findAll();}
 public Handover get(long id){return handovers.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Handover not found"));}
 public Handover create(HandoverInput input){return handovers.save(copy(new Handover(),input));}
 public Handover update(long id,HandoverInput input){return handovers.save(copy(get(id),input));}
 public void delete(long id){get(id);handovers.deleteById(id);}
 public ChecklistItem mark(long id,boolean done){ChecklistItem item=items.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Checklist item not found"));item.done=done;return items.save(item);}
 private Handover copy(Handover h,HandoverInput i){h.projectName=i.projectName().trim();h.title=i.title().trim();h.description=i.description().trim();h.status=i.status()==null||i.status().isBlank()?"IN_PROGRESS":i.status();h.pendingWork=i.pendingWork();h.knownIssues=i.knownIssues();return h;}
}
