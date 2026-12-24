package com.dure.imonitor.cms.request;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class LikeContentRequest {
	
 
	private String communityId;
	
	private Long contentId;
	
	private String contentName;
	
	private Long userId;
	
	private String userName;
		
	private String profileLink;
	
	private Integer languageId = Constants.DEFAULT_LANGUAGE_ID.intValue();
	
	private Boolean isLiked = Boolean.FALSE;
	
}
