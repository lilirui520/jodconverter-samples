package org.jodconverter.sample.rest;

import org.jodconverter.core.office.OfficeManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HealthControllerTest {

    private OfficeManager officeManager;
    private HealthController healthController;

    @BeforeEach
    void setUp() {
        officeManager = mock(OfficeManager.class);
        healthController = new HealthController(officeManager);
    }

    @Test
    void health_whenOfficeManagerRunning_returnsOkWithUpStatus() {
        when(officeManager.isRunning()).thenReturn(true);

        final ResponseEntity<Map<String, Object>> response = healthController.health();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("UP", response.getBody().get("status"));
        @SuppressWarnings("unchecked")
        final Map<String, Object> libreOffice = (Map<String, Object>) response.getBody().get("libreOffice");
        assertEquals("UP", libreOffice.get("status"));
        assertEquals(true, libreOffice.get("officeManagerRunning"));
    }

    @Test
    void health_whenOfficeManagerNotRunning_returnsServiceUnavailableWithDownStatus() {
        when(officeManager.isRunning()).thenReturn(false);

        final ResponseEntity<Map<String, Object>> response = healthController.health();

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("DOWN", response.getBody().get("status"));
        @SuppressWarnings("unchecked")
        final Map<String, Object> libreOffice = (Map<String, Object>) response.getBody().get("libreOffice");
        assertEquals("DOWN", libreOffice.get("status"));
        assertEquals(false, libreOffice.get("officeManagerRunning"));
    }
}
