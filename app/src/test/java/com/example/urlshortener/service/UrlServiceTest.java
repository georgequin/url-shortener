package com.example.urlshortener.service;

import com.example.urlshortener.model.UrlMapping;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.service.impl.UrlServiceImpl;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock
    private UrlMappingRepository repository;

    private MeterRegistry meterRegistry;
    private UrlServiceImpl urlService;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        urlService = new UrlServiceImpl(repository, meterRegistry);
    }

    @Test
    void shouldShortenNewUrl() {
        String longUrl = "https://example.com";
        when(repository.findByLongUrl(longUrl)).thenReturn(Optional.empty());
        when(repository.findByCode(anyString())).thenReturn(Optional.empty());
        when(repository.save(any(UrlMapping.class))).thenAnswer(i -> i.getArguments()[0]);

        UrlMapping result = urlService.shortenUrl(longUrl);

        assertNotNull(result);
        assertEquals(longUrl, result.getLongUrl());
        verify(repository).save(any(UrlMapping.class));
    }

    @Test
    void shouldReturnExistingMappingForSameUrl() {
        String longUrl = "https://example.com";
        UrlMapping existing = UrlMapping.builder().code("abc123").longUrl(longUrl).build();
        when(repository.findByLongUrl(longUrl)).thenReturn(Optional.of(existing));

        UrlMapping result = urlService.shortenUrl(longUrl);

        assertEquals(existing, result);
        verify(repository, never()).save(any());
    }

    @Test
    void shouldIncrementHitCountOnResolve() {
        String code = "abc123";
        UrlMapping mapping = UrlMapping.builder().code(code).longUrl("https://example.com").hitCount(0).build();
        when(repository.findByCode(code)).thenReturn(Optional.of(mapping));
        when(repository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        Optional<UrlMapping> result = urlService.resolveAndIncrement(code);

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getHitCount());
        verify(repository).save(mapping);
    }
}
