package com.dure.imonitor.user.request;

import java.util.List;

import com.dure.imonitor.core.constants.Constants;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class GetApplicantByCommunityIdRequest {

    @NotEmpty(message = "CommunityId cannot be blank")
    private String communityId;
    
    private List<String> roleType = Constants.APPLICANT_ROLE_TYPE;
    
    private List<String> gender;
    
    private Long userId;
    
    private Boolean networkFlag = Boolean.FALSE;
    
    private Boolean registrationInfoFlag = Boolean.FALSE; 
    
	private Boolean limitToApply = false;
	
	private Integer limitFrom;
	
	private Integer limitTo;
    
	private Boolean showAllUser=Boolean.FALSE;
	
	private UserRegistrationQuestionOptionData userRegistrationFilterData;
   
 }
