package com.pranav.indiafin_api.controller;

import com.pranav.indiafin_api.dto.ErrorResponse;
import com.pranav.indiafin_api.dto.PanResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "PAN", description = "Validate a PAN and read its holder type")
@RestController
public class PanController {

    @Operation(
            summary = "Validate a PAN",
            description = "Checks the format of a PAN and returns the holder type taken from its 4th character. "
                    + "It does not check that the PAN is registered to anyone.")
    @ApiResponse(responseCode = "200", description = "The PAN is correctly formed")
    @ApiResponse(responseCode = "400", description = "Invalid PAN format",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/pan/{number}")
    public PanResponse getPan(
            @Parameter(description = "10-character PAN, case-insensitive", example = "ABCPE1234F")
            @PathVariable String number) {
        String pan = number.toUpperCase();

        if (!pan.matches("^[A-Z]{3}[PCHFATBLJG][A-Z][0-9]{4}[A-Z]$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid PAN format");
        }
        char type = pan.charAt(3);

        String entityType = switch (type) {
            case 'P' -> "Individual";
            case 'C' -> "Company";
            case 'H' -> "Hindu Undivided Family";
            case 'F' -> "Firm";
            case 'A' -> "Association of Persons";
            case 'T' -> "Trust";
            case 'B' -> "Body of Individuals";
            case 'L' -> "Local Authority";
            case 'J' -> "Artificial Juridical Person";
            case 'G' -> "Government";

            default -> "Unknown";
        };

        return new PanResponse(pan, true, entityType);
    }
}