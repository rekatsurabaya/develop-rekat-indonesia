package com.dure.imonitor.user.request;

import java.util.List;

import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.core.constants.Constants;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class GetUsersByCommunityIdWithRegistrationFilterRequest {
	
	@NotEmpty(message = "CommunityId cannot be blank")
    private String communityId;
    
    private List<String> roleType = Constants.APPLICANT_ROLE_TYPE;
    
    private List<String> gender;
    
    private Long userId;
    
    private Long searchUserId;
    
    private Integer limitFrom;
    
    private Integer limitTo;
    
    private String chatType = Constants.Chat_Type;
    
    private List<RegistrationInfoFilter> registrationInfoFilter;
    
    private Boolean newFilter = Boolean.FALSE;
    
    private UserRegistrationQuestionOptionData userRegistrationFilterData;

}
