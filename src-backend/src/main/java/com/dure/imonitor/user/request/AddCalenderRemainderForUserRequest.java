package com.dure.imonitor.user.request;

import java.util.List;

import com.dure.imonitor.user.pojo.CalenderQuestionRegistrationInfo;
import com.dure.imonitor.user.pojo.UserCalenderRemainderInfoList;

import lombok.Data;

@Data
public class AddCalenderRemainderForUserRequest {
	private String communityId;
    private Long userId;
    private String remainderType;
    private String remainderOption;
    private String remainderOptionResponse;
    private String remainderFor;
	private String remainderIcon;
	private String remainderColor;
	private List<CalenderQuestionRegistrationInfo> calenderQuestionRegistrationInfo;
	private UserCalenderRemainderInfoList userCalenderRemainderInfoList;
}
