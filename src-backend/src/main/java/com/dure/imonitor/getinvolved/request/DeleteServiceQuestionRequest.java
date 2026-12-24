package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeleteServiceQuestionRequest {

	@NotNull(message = "ServiceId cannot be blank")
    private Long serviceId;
    
   // @NotNull(message = "LanguageId cannot be blank")
    private Long languageId;
    
    @NotNull(message = "QuestionId cannot be blank")
    private Long questionId;
    
    private Boolean isActive;
    
}
