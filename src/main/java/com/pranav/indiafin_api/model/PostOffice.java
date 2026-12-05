package com.pranav.indiafin_api.model;

import io.swagger.v3.oas.annotations.media.Schema;

public record PostOffice(
        @Schema(example = "Kothimir B.O") String officeName,
        @Schema(example = "504273") String pincode,
        @Schema(example = "BO") String officeType,
        @Schema(description = "False for offices that do not deliver mail", example = "true") boolean delivery,
        @Schema(example = "KUMURAM BHEEM ASIFABAD") String district,
        @Schema(example = "TELANGANA") String state,
        @Schema(description = "Approximate; can be null", example = "19.3638689") Double latitude,
        @Schema(description = "Approximate; can be null", example = "79.5376658") Double longitude) {
}