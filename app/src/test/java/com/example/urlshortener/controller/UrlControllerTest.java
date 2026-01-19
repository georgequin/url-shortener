package com.example.urlshortener.controller;

import com.example.urlshortener.dto.UrlRequest;
import com.example.urlshortener.model.UrlMapping;
import com.example.urlshortener.service.RateLimitService;
import com.example.urlshortener.service.UrlService;
import io.github.bucket4j.Bucket;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UrlController.class)
class UrlControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private UrlService urlService;

        @MockBean
        private RateLimitService rateLimitService;

        @Autowired
        private ObjectMapper objectMapper;

        @BeforeEach
        void setUp() {
                Bucket bucket = Bucket.builder()
                                .addLimit(io.github.bucket4j.Bandwidth.classic(10,
                                                io.github.bucket4j.Refill.intervally(10,
                                                                java.time.Duration.ofMinutes(1))))
                                .build();
                org.mockito.Mockito.when(rateLimitService.resolveBucket(org.mockito.ArgumentMatchers.anyString()))
                                .thenReturn(bucket);
        }

        @Test
        @SuppressWarnings("null")
        void shouldReturn200AndShortUrlOnValidRequest() throws Exception {
                UrlMapping mapping = UrlMapping.builder().code("abc123").longUrl("https://example.com").build();
                when(urlService.shortenUrl(anyString(), any())).thenReturn(mapping);

                UrlRequest request = new UrlRequest("https://example.com", null);

                mockMvc.perform(post("/api/urls")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.code").value("abc123"))
                                .andExpect(jsonPath("$.shortUrl")
                                                .value(org.hamcrest.Matchers.containsString("/r/abc123")));
        }

        @Test
        @SuppressWarnings("null")
        void shouldReturn400OnInvalidUrl() throws Exception {
                UrlRequest request = new UrlRequest("invalid-url", null);

                mockMvc.perform(post("/api/urls")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.title").value("Validation Failed"));
        }

        @Test
        void shouldReturnMetadataOnValidCode() throws Exception {
                UrlMapping mapping = UrlMapping.builder().code("abc123").longUrl("https://example.com").hitCount(5)
                                .build();
                when(urlService.getUrlByCode("abc123")).thenReturn(Optional.of(mapping));

                mockMvc.perform(get("/api/urls/abc123"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.code").value("abc123"))
                                .andExpect(jsonPath("$.hitCount").value(5));
        }

        @Test
        void shouldReturn404OnUnknownCode() throws Exception {
                when(urlService.getUrlByCode("unknown")).thenReturn(Optional.empty());

                mockMvc.perform(get("/api/urls/unknown"))
                                .andExpect(status().isNotFound());
        }
}
