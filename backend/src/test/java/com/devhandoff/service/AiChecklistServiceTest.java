package com.devhandoff.service;
import com.devhandoff.repo.*;import com.devhandoff.model.*;import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;import java.util.*;
class AiChecklistServiceTest {
 @Test void generatePersistsItems(){HandoverService hs=mock(HandoverService.class);HandoverRepository repo=mock(HandoverRepository.class);GroqClient ai=mock(GroqClient.class);Handover h=new Handover();h.title="Task";h.projectName="Project";h.description="Desc";when(hs.get(1)).thenReturn(h);when(ai.generate(anyString())).thenReturn(List.of("Test API","Update docs"));List<ChecklistItem> result=new AiChecklistService(hs,repo,ai).generate(1);assertEquals(2,result.size());assertSame(h,result.get(0).handover);verify(repo).save(h);}
 @Test void failureDoesNotSave(){HandoverService hs=mock(HandoverService.class);HandoverRepository repo=mock(HandoverRepository.class);GroqClient ai=mock(GroqClient.class);when(hs.get(1)).thenReturn(new Handover());when(ai.generate(anyString())).thenThrow(new IllegalStateException());assertThrows(IllegalStateException.class,()->new AiChecklistService(hs,repo,ai).generate(1));verifyNoInteractions(repo);}
}
