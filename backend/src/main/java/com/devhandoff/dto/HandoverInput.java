package com.devhandoff.dto;
import jakarta.validation.constraints.NotBlank;
public record HandoverInput(@NotBlank String projectName,@NotBlank String title,@NotBlank String description,String status,String pendingWork,String knownIssues) {}
