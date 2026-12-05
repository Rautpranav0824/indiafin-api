package com.pranav.indiafin_api.controller;

import com.pranav.indiafin_api.dto.ErrorResponse;                        // NEW
import com.pranav.indiafin_api.dto.IfscResponse;
import com.pranav.indiafin_api.model.Branch;
import com.pranav.indiafin_api.service.IfscService;
import io.swagger.v3.oas.annotations.Operation;                          // NEW
import io.swagger.v3.oas.annotations.Parameter;                          // NEW
import io.swagger.v3.oas.annotations.media.Content;                      // NEW
import io.swagger.v3.oas.annotations.media.Schema;                       // NEW
import io.swagger.v3.oas.annotations.responses.ApiResponse;              // NEW
import io.swagger.v3.oas.annotations.tags.Tag;                           // NEW
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Tag(name = "IFSC", description = "Look up a bank branch by IFSC code")
@RestController
public class IfscController {

    private final IfscService ifscService;

    public IfscController(IfscService ifscService) {
        this.ifscService = ifscService;
    }

    @Operation(
            summary = "Look up an IFSC code",
            description = "Returns the bank, branch, address and supported payment methods for an IFSC code.")
    @ApiResponse(responseCode = "200", description = "The branch was found")
    @ApiResponse(responseCode = "400", description = "Invalid IFSC format",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Valid format, but no such branch in the dataset",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/ifsc/{code}")
    public IfscResponse getIfsc(
            @Parameter(description = "11-character IFSC code, case-insensitive", example = "SBIN0000001")
            @PathVariable String code) {
        String ifsc = code.toUpperCase();

        if (!ifsc.matches("^[A-Z]{4}0[A-Z0-9]{6}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid IFSC Code Format");
        }

        Optional<Branch> result = ifscService.find(ifsc);

        if (result.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "IFSC code not found");
        }

        Branch b = result.get();
        return new IfscResponse(b.ifsc(), b.bank(), b.branch(), b.address(), b.city(),
                b.district(), b.state(), b.micr(), b.contact(),
                b.neft(), b.rtgs(), b.imps(), b.upi());
    }
}
