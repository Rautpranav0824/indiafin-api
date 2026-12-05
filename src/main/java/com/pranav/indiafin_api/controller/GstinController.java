package com.pranav.indiafin_api.controller;

import com.pranav.indiafin_api.dto.ErrorResponse;
import com.pranav.indiafin_api.dto.GstinResponse;
import com.pranav.indiafin_api.service.GstinChecksum;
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

@Tag(name = "GSTIN", description = "Validate a GSTIN and read its state code and PAN")
@RestController
public class GstinController {

    @Operation(
            summary = "Validate a GSTIN",
            description = "Checks the format and the checksum character of a GSTIN, and returns the state code "
                    + "and the PAN it contains. It does not check that the GSTIN is registered to a business.")
    @ApiResponse(responseCode = "200", description = "The GSTIN is correctly formed and its checksum matches")
    @ApiResponse(responseCode = "400", description = "Invalid format, or the checksum character does not match",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/gstin/{number}")
    public GstinResponse getGst(
            @Parameter(description = "15-character GSTIN, case-insensitive", example = "27AAPFU0939F1ZV")
            @PathVariable String number) {

        String gst = number.toUpperCase();

        if (!gst.matches("^[0-9]{2}[A-Z]{3}[PCHFATBLJG][A-Z][0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid GSTIN format");
        }

        if (!GstinChecksum.isValid(gst)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid GSTIN checksum");
        }

        String stateCode = gst.substring(0, 2);
        String pan = gst.substring(2, 12);

        return new GstinResponse(gst, true, stateCode, pan);
    }
}