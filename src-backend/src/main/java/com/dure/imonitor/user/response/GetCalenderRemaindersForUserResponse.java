package com.dure.imonitor.user.response;

import java.util.List;

import com.dure.imonitor.user.pojo.CalenderQuestionRegistrationInfo;
import com.dure.imonitor.user.pojo.UserCalenderRemainderInfoList;

import lombok.Data;

@Data

public class GetCalenderRemaindersForUserResponse {

	private Long id;
	private String communityId;
    private String remainderType;
    private String remainderOption;
    private String remainderOptionResponse;
    private String remainderFor;
	private String remainderIcon;
	private String remainderColor;
	private List<CalenderQuestionRegistrationInfo> calenderQuestionRegistrationInfo; 
	private UserCalenderRemainderInfoList userCalenderRemainderInfoList;
	
	public GetCalenderRemaindersForUserResponse(Long id, String communityId, String remainderType,String remainderOption,String remainderOptionResponse,
			String remainderFor,String remainderIcon,String remainderColor,List<CalenderQuestionRegistrationInfo> calenderQuestionRegistrationInfo,
    		UserCalenderRemainderInfoList userCalenderRemainderInfoList) {
		this.id = id;
		this.communityId = communityId;
		this.remainderType = remainderType;
		this.remainderOption = remainderOption;
		this.remainderOptionResponse = remainderOptionResponse;
		this.remainderFor = remainderFor;
		this.remainderIcon = remainderIcon;
		this.remainderColor = remainderColor;
		this.calenderQuestionRegistrationInfo = calenderQuestionRegistrationInfo;
		this.userCalenderRemainderInfoList = userCalenderRemainderInfoList;
	}
	
}
