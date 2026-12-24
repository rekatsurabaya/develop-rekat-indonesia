package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetSectionByIdRequest {

    @NotEmpty(message = "CommunityId cannot be blank")
    private String communityId;

    @NotNull(message = "SurveyId cannot be blank")
    private Long surveyId;
    
    @NotNull(message = "SectionId cannot be blank")
    private Long sectionId;
}
