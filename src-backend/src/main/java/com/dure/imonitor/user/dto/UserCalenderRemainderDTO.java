package com.dure.imonitor.user.dto;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.user.pojo.CalenderQuestionRegistrationInfo;
import com.dure.imonitor.user.pojo.UserCalenderRemainderInfoList;

import lombok.Data;

@Data
public class UserCalenderRemainderDTO extends BaseDTO {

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
   
    public UserCalenderRemainderDTO(Long id, String communityId, 
    		String remainderType,String remainderOption,String remainderOptionResponse,
    		String remainderFor,String remainderIcon,String remainderColor,List<CalenderQuestionRegistrationInfo> calenderQuestionRegistrationInfo,
    		UserCalenderRemainderInfoList userCalenderRemainderInfoList,Date createdDate, Date lastModifiedDate) {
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
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	public UserCalenderRemainderDTO(){
	}
	
	

}
