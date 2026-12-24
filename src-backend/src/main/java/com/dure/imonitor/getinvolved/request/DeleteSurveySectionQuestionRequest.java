package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeleteSurveySectionQuestionRequest {

	@NotNull(message = "SectionId cannot be blank")
    private Long sectionId;

    //@NotNull(message = "LanguageId cannot be blank")
    private Long languageId;
    
    @NotNull(message = "questionId cannot be blank")
    private Long questionId;
    
    private Boolean isActive;
    
    
}
