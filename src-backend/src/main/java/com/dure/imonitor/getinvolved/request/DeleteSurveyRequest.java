package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeleteSurveyRequest {

    @NotEmpty(message = "CommunityId cannot be blank")
    private String communityId;

    private Long languageId;
    
    @NotNull(message = "SurveyId cannot be blank")
    private Long surveyId;

    private Boolean isActive;
}

