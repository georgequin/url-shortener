package com.example.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UrlRequest {

    @NotBlank(message = "URL must not be blank")
    @URL(message = "Invalid URL format")
    @jakarta.validation.constraints.Size(max = 2048, message = "URL is too long")
    private String longUrl;

    private java.time.Instant expiresAt;
}
