package com.dure.imonitor.getconnected.request;

import java.util.List;

import com.dure.imonitor.core.constants.Constants;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class GetUsersForForumGroupByCommunityIdRequest {
	@NotEmpty(message = "CommunityId cannot be blank")
    private String communityId;
    
    private List<String> roleType = Constants.APPLICANT_ROLE_TYPE;
    
    private Long groupId;
    
    
}
