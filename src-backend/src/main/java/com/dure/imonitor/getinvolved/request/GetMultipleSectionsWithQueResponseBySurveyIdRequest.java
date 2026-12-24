package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetMultipleSectionsWithQueResponseBySurveyIdRequest {
	@NotEmpty(message = "CommunityId cannot be blank")
    private String communityId;

    @NotNull(message = "SurveyId cannot be blank")
    private Long surveyId;
    
    @NotNull(message = "LanguageId cannot be blank")
    private Long languageId;
    
    private String type;
}
