package com.dure.imonitor.cases.request;


import com.dure.imonitor.core.dto.BaseDTO;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeleteCaseSetServiceRequest extends BaseDTO{

    @NotEmpty(message = "CommunityId cannot be blank")
    private String communityId;
    
    @NotNull(message = "CasesetId cannot be Null")
    private Long caseSetId;
	
}
