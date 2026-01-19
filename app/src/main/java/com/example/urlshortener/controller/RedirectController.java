package com.example.urlshortener.controller;

import com.example.urlshortener.service.UrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.net.URI;

@Controller
@RequiredArgsConstructor
@Tag(name = "Redirect", description = "Endpoint for handling URL redirections")
public class RedirectController {

    private final UrlService urlService;

    @GetMapping("/r/{code}")
    @Operation(summary = "Redirect to long URL", description = "Redirects to the original long URL associated with the short code.")
    @ApiResponse(responseCode = "302", description = "Redirected successfully")
    @ApiResponse(responseCode = "404", description = "Code not found or expired")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        return urlService.resolveAndIncrement(code)
                .map(mapping -> ResponseEntity.status(HttpStatus.FOUND)
                        .location(URI.create(mapping.getLongUrl()))
                        .<Void>build())
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
