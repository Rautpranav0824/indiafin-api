package com.pranav.indiafin_api.controller;

import com.pranav.indiafin_api.dto.ErrorResponse;
import com.pranav.indiafin_api.dto.PincodeResponse;
import com.pranav.indiafin_api.model.PostOffice;
import com.pranav.indiafin_api.service.PincodeService;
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

import java.util.List;
import java.util.Optional;

@Tag(name = "Pincode", description = "List the post offices under a pincode")
@RestController
public class PincodeController {

    private final PincodeService pincodeService;

    public PincodeController(PincodeService pincodeService) {
        this.pincodeService = pincodeService;
    }

    @Operation(
            summary = "Look up a pincode",
            description = "Returns every post office under a pincode. One pincode can cover many offices and "
                    + "sometimes more than one district. Coordinates are approximate and can be null.")
    @ApiResponse(responseCode = "200", description = "The pincode was found")
    @ApiResponse(responseCode = "400", description = "Invalid pincode format (6 digits, not starting with 0)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Valid format, but no such pincode in the dataset",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/pincode/{code}")
    public PincodeResponse getOffice(
            @Parameter(description = "6-digit pincode, not starting with 0", example = "504273")
            @PathVariable String code) {

        String pincode = code;

        if (!pincode.matches("^[1-9][0-9]{5}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pincode format");
        }

        Optional<List<PostOffice>> result = pincodeService.find(pincode);

        if (result.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pincode not found");
        }

        List<PostOffice> offices = result.get();
        return new PincodeResponse(pincode, offices.size(), offices);
    }
}