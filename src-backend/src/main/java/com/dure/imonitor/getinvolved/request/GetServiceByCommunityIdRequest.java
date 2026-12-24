package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetServiceByCommunityIdRequest {

    @NotEmpty(message = "CommunityId cannot be blank")
    private String communityId;

    @NotNull(message = "LanguageId cannot be null")
    private Long languageId;
    
//    @NotNull(message = "UserId cannot be blank")
    private Long userId;
    
    private String type;
    
    private Boolean communityService = Boolean.FALSE;
    
    private Integer limitFrom;
    
    private Integer limitTo;
}
