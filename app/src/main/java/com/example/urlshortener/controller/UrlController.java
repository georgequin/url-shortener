package com.example.urlshortener.controller;

import com.example.urlshortener.dto.UrlRequest;
import com.example.urlshortener.dto.UrlResponse;
import com.example.urlshortener.model.UrlMapping;
import com.example.urlshortener.service.RateLimitService;
import com.example.urlshortener.service.UrlService;
import io.github.bucket4j.Bucket;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/urls")
@RequiredArgsConstructor
@Tag(name = "URL Shortener", description = "Endpoints for creating and managing short URLs")
public class UrlController {

    private final UrlService urlService;
    private final RateLimitService rateLimitService;

    @PostMapping
    @Operation(summary = "Shorten a long URL", description = "Converts a long URL into a short code and returns the short URL.")
    @ApiResponse(responseCode = "200", description = "Successfully shortened")
    @ApiResponse(responseCode = "400", description = "Invalid URL")
    @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    public ResponseEntity<Object> shortenUrl(@Valid @RequestBody UrlRequest request,
            HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        Bucket bucket = rateLimitService.resolveBucket(clientIp);

        if (!bucket.tryConsume(1)) {
            ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS,
                    "Rate limit exceeded. Try again later.");
            problemDetail.setTitle("Too Many Requests");
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(problemDetail);
        }

        UrlMapping mapping = urlService.shortenUrl(request.getLongUrl(), request.getExpiresAt());

        String baseUrl = ServletUriComponentsBuilder.fromContextPath(httpRequest)
                .replacePath(null)
                .build()
                .toUriString();

        String shortUrl = baseUrl + "/r/" + mapping.getCode();

        return ResponseEntity.ok(new UrlResponse(mapping.getCode(), shortUrl));
    }

    @GetMapping("/{code}")
    @Operation(summary = "Get URL metadata", description = "Returns metadata for a given short code, including hit count and creation time.")
    @ApiResponse(responseCode = "200", description = "Metadata found")
    @ApiResponse(responseCode = "404", description = "Code not found or expired")
    public ResponseEntity<UrlMapping> getUrlMetadata(@PathVariable String code) {
        return urlService.getUrlByCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
