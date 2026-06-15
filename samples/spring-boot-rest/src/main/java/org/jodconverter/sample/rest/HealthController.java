package org.jodconverter.sample.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.jodconverter.core.office.OfficeManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/** Controller that provides health check for the service and LibreOffice connectivity. */
@RestController
@RequestMapping("/healthCheck")
public class HealthController {

    private final OfficeManager officeManager;

    /**
     * Creates a new controller.
     *
     * @param officeManager The manager used to manage LibreOffice processes.
     */
    public HealthController(final OfficeManager officeManager) {
        super();

        this.officeManager = officeManager;
    }

    @Operation(summary = "Health check endpoint for service and LibreOffice availability.")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Service is healthy."),
                    @ApiResponse(
                            responseCode = "503",
                            description = "Service is unavailable - LibreOffice is not running.")
            })
    @GetMapping(
            value = "/health",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> health() {

        final boolean isRunning = officeManager.isRunning();

        final Map<String, Object> libreOffice = new LinkedHashMap<>();
        libreOffice.put("status", isRunning ? "UP" : "DOWN");
        libreOffice.put("officeManagerRunning", isRunning);

        final Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", isRunning ? "UP" : "DOWN");
        body.put("service", "JODConverter REST API");
        body.put("libreOffice", libreOffice);
        body.put("timestamp", Instant.now().toString());

        final HttpStatus status = isRunning ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status).body(body);
    }
}
