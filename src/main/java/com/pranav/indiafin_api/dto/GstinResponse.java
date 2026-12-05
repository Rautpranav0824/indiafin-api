package com.pranav.indiafin_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record GstinResponse(
        @Schema(description = "The GSTIN, upper-cased", example = "27AAPFU0939F1ZV") String gstin,
        @Schema(description = "True when the format and checksum are valid", example = "true") boolean valid,
        @Schema(description = "First two digits of the GSTIN", example = "27") String stateCode,
        @Schema(description = "The PAN contained in the GSTIN", example = "AAPFU0939F") String pan) {
}