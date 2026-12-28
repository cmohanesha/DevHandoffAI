package com.devhandoff.service;
import com.devhandoff.repo.*;import com.devhandoff.model.*;import com.devhandoff.dto.*;
import org.junit.jupiter.api.*;import org.mockito.*;import org.springframework.web.server.ResponseStatusException;
import java.util.*;import static org.mockito.Mockito.*;import static org.junit.jupiter.api.Assertions.*;
class HandoverServiceTest {
 HandoverRepository h=mock(HandoverRepository.class);ChecklistRepository i=mock(ChecklistRepository.class);HandoverService s=new HandoverService(h,i);
 HandoverInput input=new HandoverInput(" P "," T "," D ",null,"pending","issues");
 @Test void createAndDefaults(){when(h.save(any())).thenAnswer(x->x.getArgument(0));Handover result=s.create(input);assertEquals("P",result.projectName);assertEquals("IN_PROGRESS",result.status);assertEquals("T",result.title);}
 @Test void all(){when(h.findAll()).thenReturn(List.of(new Handover()));assertEquals(1,s.all().size());}
 @Test void getAndMissing(){Handover a=new Handover();when(h.findById(1L)).thenReturn(Optional.of(a));assertSame(a,s.get(1));assertThrows(ResponseStatusException.class,()->s.get(2));}
 @Test void update(){Handover a=new Handover();when(h.findById(1L)).thenReturn(Optional.of(a));when(h.save(any())).thenAnswer(x->x.getArgument(0));assertEquals("DONE",s.update(1,new HandoverInput("A","B","C","DONE",null,null)).status);}
 @Test void delete(){when(h.findById(1L)).thenReturn(Optional.of(new Handover()));s.delete(1);verify(h).deleteById(1L);}
 @Test void markAndMissing(){ChecklistItem c=new ChecklistItem();when(i.findById(3L)).thenReturn(Optional.of(c));when(i.save(any())).thenAnswer(x->x.getArgument(0));assertTrue(s.mark(3,true).done);assertThrows(ResponseStatusException.class,()->s.mark(4,false));}
}
