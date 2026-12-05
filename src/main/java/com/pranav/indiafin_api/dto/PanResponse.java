package com.pranav.indiafin_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record PanResponse(
        @Schema(description = "The PAN, upper-cased", example = "ABCPE1234F") String pan,
        @Schema(description = "True when the format is valid", example = "true") boolean valid,
        @Schema(description = "Holder type from the 4th character", example = "Individual") String entityType) {
}