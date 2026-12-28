package com.devhandoff;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import java.net.http.HttpClient;
import java.time.Duration;
@SpringBootApplication public class DevHandoffApplication { public static void main(String[] args){ SpringApplication.run(DevHandoffApplication.class,args); } @Bean HttpClient groqHttpClient(){return HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();} }
