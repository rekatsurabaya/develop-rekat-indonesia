package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetServiceByIdRequest {

    @NotEmpty(message = "CommunityId cannot be blank")
    private String communityId;

    @NotNull(message = "ServiceId cannot be blank")
    private Long serviceId;
    
}
