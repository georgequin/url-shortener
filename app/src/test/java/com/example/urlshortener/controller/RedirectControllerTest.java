package com.example.urlshortener.controller;

import com.example.urlshortener.model.UrlMapping;
import com.example.urlshortener.service.UrlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RedirectController.class)
class RedirectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UrlService urlService;

    @Test
    void shouldRedirectOnValidCode() throws Exception {
        UrlMapping mapping = UrlMapping.builder().code("abc123").longUrl("https://example.com").build();
        when(urlService.resolveAndIncrement("abc123")).thenReturn(Optional.of(mapping));

        mockMvc.perform(get("/r/abc123"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com"));
    }

    @Test
    void shouldReturn404OnInvalidCode() throws Exception {
        when(urlService.resolveAndIncrement("unknown")).thenReturn(Optional.empty());

        mockMvc.perform(get("/r/unknown"))
                .andExpect(status().isNotFound());
    }
}
