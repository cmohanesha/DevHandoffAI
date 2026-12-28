package com.devhandoff.service;
import com.fasterxml.jackson.databind.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.net.*;import java.net.http.*;import java.time.Duration;import java.util.*;
@Component public class GroqClient {
 private final HttpClient http;
 private final ObjectMapper mapper;
 @Autowired public GroqClient(HttpClient http,ObjectMapper mapper){this.http=http;this.mapper=mapper;}
 GroqClient(HttpClient http){this.http=http;this.mapper=new ObjectMapper();}
 protected String getEnv(String key){return System.getenv(key);}
 public List<String> generate(String prompt){
  String key=getEnv("GROQ_API_KEY");if(key==null||key.isBlank())throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Set GROQ_API_KEY in backend environment");
  String model=getEnv("GROQ_MODEL");if(model==null||model.isBlank())model="openai/gpt-oss-20b";
  try {
   String payload=mapper.writeValueAsString(Map.of("model",model,"temperature",0.2,"messages",List.of(Map.of("role","system","content","Return only a JSON object with a checklist array of 3 to 7 short actionable strings. No markdown."),Map.of("role","user","content",prompt))));
   HttpRequest req=HttpRequest.newBuilder(URI.create("https://api.groq.com/openai/v1/chat/completions")).timeout(Duration.ofSeconds(25)).header("Authorization","Bearer "+key).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(payload)).build();
   HttpResponse<String> res=http.send(req,HttpResponse.BodyHandlers.ofString());
   if(res.statusCode()==429)throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Groq free-tier quota reached");
   if(res.statusCode()<200||res.statusCode()>=300)throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"AI provider returned "+res.statusCode());
   String text=mapper.readTree(res.body()).path("choices").path(0).path("message").path("content").asText();
   JsonNode list=mapper.readTree(text).path("checklist");if(!list.isArray()||list.size()<1||list.size()>10)throw new IllegalArgumentException("Invalid checklist");
   List<String> out=new ArrayList<>();for(JsonNode n:list){if(!n.isTextual()||n.asText().isBlank())throw new IllegalArgumentException("Invalid item");out.add(n.asText().trim());}return out;
  } catch(ResponseStatusException e){throw e;}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"AI response unavailable or invalid",e);}
 }
}
