package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InactiveRegistrationQuestionRequest {

    @NotNull(message = "LanguageId cannot be blank")
    private Long languageId;
    
    @NotNull(message = "questionId cannot be blank")
    private Long questionId;

    private String communityId;
    
    private Boolean isActive =Boolean.TRUE;
    
}
