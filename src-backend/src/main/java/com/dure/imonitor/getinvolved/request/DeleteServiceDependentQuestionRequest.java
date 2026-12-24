package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeleteServiceDependentQuestionRequest {

	@NotNull(message = "QuestionId cannot be blank")
    private Long questionId;
    
   // @NotNull(message = "LanguageId cannot be blank")
    private Long languageId;
    
    @NotNull(message = "DependentQuestionId cannot be blank")
    private Long subQuestionId;
    
    private Boolean isActive;
    
    private String communityId;
    
    private Long serviceId;
    
}
