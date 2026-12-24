package com.dure.imonitor.user.request;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.user.pojo.UserLocationDetails;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddUserForCommunityRequest {

	@NotNull
	private String userName;
	
	@NotNull
	private String communityId;
	
	@NotNull
	private Long roleId;

	@NotNull
	private String roleType;
	
	private String name;
	
	private String phoneNumber;
	
	private String fcmId;
	
	private Boolean locationFlag = Boolean.FALSE;
	
    private UserLocationDetails userLocationDetails;
    
    private Boolean networkFlag = Boolean.FALSE;
    
    private String networkId;
    
    private Long questionId;
    
    private Long languageId;
    
    private Map<String,String> socialChannelDetails;
    
    private List<Long> communityRegionIdList;
    
    private Boolean regionFlag = Boolean.FALSE;
    
    private Boolean socialMediaFlag = Boolean.FALSE;
    
    private NearmeDetails nearmeDetails;
    
    private Boolean userFromWebApp;
    
    private String redirectionLink;
	
}
