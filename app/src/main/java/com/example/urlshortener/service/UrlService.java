package com.example.urlshortener.service;

import com.example.urlshortener.model.UrlMapping;
import java.time.Instant;
import java.util.Optional;

public interface UrlService {
    UrlMapping shortenUrl(String longUrl);

    UrlMapping shortenUrl(String longUrl, Instant expiresAt);

    Optional<UrlMapping> getUrlByCode(String code);

    Optional<UrlMapping> resolveAndIncrement(String code);
}
