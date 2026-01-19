package com.example.urlshortener.service.impl;

import com.example.urlshortener.model.UrlMapping;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.service.UrlService;
import com.example.urlshortener.util.Base62Generator;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class UrlServiceImpl implements UrlService {

    private final UrlMappingRepository repository;
    private final Counter redirectCounter;

    public UrlServiceImpl(UrlMappingRepository repository, MeterRegistry meterRegistry) {
        this.repository = repository;
        this.redirectCounter = Counter.builder("shortener_redirect_total")
                .description("Total number of redirections")
                .register(meterRegistry);
    }

    @Override
    @Transactional
    public UrlMapping shortenUrl(String longUrl) {
        return shortenUrl(longUrl, null);
    }

    @Override
    @Transactional
    public UrlMapping shortenUrl(String longUrl, Instant expiresAt) {
        // Idempotency: return existing mapping if longUrl is already shortened
        return repository.findByLongUrl(longUrl)
                .map(mapping -> {
                    return mapping;
                })
                .orElseGet(() -> {
                    String code;
                    int attempts = 0;
                    do {
                        code = Base62Generator.generateCode();
                        attempts++;
                        if (attempts > 5) {
                            throw new RuntimeException("Failed to generate unique code after 5 attempts");
                        }
                    } while (repository.findByCode(code).isPresent());

                    UrlMapping mapping = UrlMapping.builder()
                            .code(code)
                            .longUrl(longUrl)
                            .expiresAt(expiresAt)
                            .build();
                    return repository.save(mapping);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UrlMapping> getUrlByCode(String code) {
        return repository.findByCode(code)
                .filter(mapping -> mapping.getExpiresAt() == null || mapping.getExpiresAt().isAfter(Instant.now()));
    }

    @Override
    @Transactional
    public Optional<UrlMapping> resolveAndIncrement(String code) {
        return repository.findByCode(code)
                .filter(mapping -> mapping.getExpiresAt() == null || mapping.getExpiresAt().isAfter(Instant.now()))
                .map(mapping -> {
                    mapping.setHitCount(mapping.getHitCount() + 1);
                    redirectCounter.increment();
                    return repository.save(mapping);
                });
    }
}
