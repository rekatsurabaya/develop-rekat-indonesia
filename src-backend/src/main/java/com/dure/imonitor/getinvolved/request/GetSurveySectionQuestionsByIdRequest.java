package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetSurveySectionQuestionsByIdRequest {

	 @NotNull(message = "SurveyId cannot be blank")
    private Long surveyId;
    
    @NotNull(message = "SectionId cannot be blank")
    private Long sectionId;

    @NotNull(message = "QuestionId cannot be blank")
    private Long questionId;

}
