package com.pranav.indiafin_api.dto;

import com.pranav.indiafin_api.model.PostOffice;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record PincodeResponse(
        @Schema(example = "504273") String pincode,
        @Schema(description = "Number of post offices under this pincode", example = "14") int count,
        List<PostOffice> postOffices) {
}