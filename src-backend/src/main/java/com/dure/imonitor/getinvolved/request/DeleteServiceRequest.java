package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeleteServiceRequest {

    @NotEmpty(message = "CommunityId cannot be blank")
    private String communityId;

   // @NotNull(message = "LanguageId cannot be blank")
    private Long languageId;
    
    @NotNull(message = "ServiceId cannot be blank")
    private Long serviceId;
    
    private Boolean isActive;
}
