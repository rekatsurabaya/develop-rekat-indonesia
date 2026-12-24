package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.user.pojo.RegistrationInfo;

import lombok.Data;

@Data
public class AdherenceResponseRequest {


	private String communityId;
	
	private Long userId;
	
	private Long childUserId;
	
	private Boolean isSelfEnrollment = Boolean.TRUE;
	
	private List<RegistrationInfo> questionList;

	private Long languageId;

}
