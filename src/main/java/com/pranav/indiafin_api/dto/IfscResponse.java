package com.pranav.indiafin_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record IfscResponse(
        @Schema(example = "SBIN0000001") String ifsc,
        @Schema(description = "Can be null for some small co-operative banks", example = "State Bank of India") String bank,
        @Schema(example = "KOLKATA MAIN") String branch,
        @Schema(example = "SAMRIDDHI BHAWAN, 1 STRAND ROAD, KOLKATA 700 001") String address,
        @Schema(example = "KOLKATA") String city,
        @Schema(example = "KOLKATA") String district,
        @Schema(example = "WEST BENGAL") String state,
        @Schema(description = "Can be null", example = "700002021") String micr,
        @Schema(description = "Can be null") String contact,
        @Schema(example = "true") boolean neft,
        @Schema(example = "true") boolean rtgs,
        @Schema(example = "true") boolean imps,
        @Schema(example = "true") boolean upi) {
}