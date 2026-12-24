package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeleteSurveySectionRequest {

	@NotNull(message = "SurveyId cannot be blank")
    private Long surveyId;

    //@NotNull(message = "LanguageId cannot be blank")
    private Long languageId;
    
    @NotNull(message = "SectionId cannot be blank")
    private Long sectionId;
    
    private Boolean isActive;
}
