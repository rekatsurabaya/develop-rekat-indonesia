package com.dure.imonitor.user.response;

import java.util.List;

import com.dure.imonitor.user.pojo.CalenderQuestionRegistrationInfo;
import com.dure.imonitor.user.pojo.UserCalenderRemainderInfoList;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UpdateCalenderRemainderForUserResponse {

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
}
