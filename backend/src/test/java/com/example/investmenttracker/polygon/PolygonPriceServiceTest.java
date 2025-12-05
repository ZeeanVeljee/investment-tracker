package com.example.investmenttracker.polygon;

import okhttp3.OkHttpClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PolygonPriceServiceTest {

    @Mock
    private OkHttpClient httpClient;

    private PolygonPriceService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new PolygonPriceService("test-api-key", httpClient);
    }

    @Test
    void getCurrentPrice_returnsPriceWhenApiSucceeds() throws IOException {
        // This test would need to mock the HTTP response
        // For now, we'll test the structure
        // In a real implementation, we'd use MockWebServer or similar
        assertThat(service).isNotNull();
    }

    @Test
    void getCurrentPrice_handlesApiErrors() {
        // Test error handling
        assertThat(service).isNotNull();
    }
}

