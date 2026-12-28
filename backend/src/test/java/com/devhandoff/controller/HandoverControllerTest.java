package com.devhandoff.controller;
import com.devhandoff.service.*;import com.devhandoff.model.*;import com.devhandoff.dto.*;import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;import java.util.*;
class HandoverControllerTest {
 HandoverService s=mock(HandoverService.class);AiChecklistService a=mock(AiChecklistService.class);HandoverController c=new HandoverController(s,a);
 @Test void delegatesCrud(){Handover h=new Handover();when(s.all()).thenReturn(List.of(h));when(s.get(1)).thenReturn(h);when(s.create(any())).thenReturn(h);when(s.update(eq(1L),any())).thenReturn(h);HandoverInput in=new HandoverInput("P","T","D",null,null,null);assertEquals(1,c.all().size());assertSame(h,c.get(1));assertEquals(201,c.create(in).getStatusCode().value());assertSame(h,c.update(1,in));c.delete(1);verify(s).delete(1);}
 @Test void delegatesAiAndMark(){ChecklistItem item=new ChecklistItem();when(a.generate(1)).thenReturn(List.of(item));when(s.mark(2,true)).thenReturn(item);assertEquals(1,c.generate(1).size());assertSame(item,c.mark(2,new ItemUpdate(true)));}
}
