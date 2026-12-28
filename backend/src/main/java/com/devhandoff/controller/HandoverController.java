package com.devhandoff.controller;
import com.devhandoff.service.*;import com.devhandoff.dto.*;import com.devhandoff.model.*;
import jakarta.validation.Valid;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api") public class HandoverController {
 private final HandoverService service;private final AiChecklistService ai;
 public HandoverController(HandoverService s,AiChecklistService a){service=s;ai=a;}
 @GetMapping("/handovers") public List<Handover> all(){return service.all();}
 @GetMapping("/handovers/{id}") public Handover get(@PathVariable long id){return service.get(id);}
 @PostMapping("/handovers") public ResponseEntity<Handover> create(@Valid @RequestBody HandoverInput input){return ResponseEntity.status(201).body(service.create(input));}
 @PutMapping("/handovers/{id}") public Handover update(@PathVariable long id,@Valid @RequestBody HandoverInput input){return service.update(id,input);}
 @DeleteMapping("/handovers/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable long id){service.delete(id);}
 @PostMapping("/handovers/{id}/generate-checklist") public List<ChecklistItem> generate(@PathVariable long id){return ai.generate(id);}
 @PatchMapping("/checklist-items/{id}") public ChecklistItem mark(@PathVariable long id,@Valid @RequestBody ItemUpdate input){return service.mark(id,input.done());}
}
