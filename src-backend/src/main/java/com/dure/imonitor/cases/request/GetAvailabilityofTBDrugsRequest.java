package com.dure.imonitor.cases.request;

import com.dure.imonitor.community.pojo.DateFilter;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetAvailabilityofTBDrugsRequest {

    @NotEmpty(message = "CommunityId cannot be blank")
    private String communityId;

    @NotNull
    private Long languageId;
    
    private DateFilter dateFilter;
}
