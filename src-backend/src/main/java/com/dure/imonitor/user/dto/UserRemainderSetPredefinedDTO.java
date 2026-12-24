package com.dure.imonitor.user.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.user.pojo.UserCalenderRemainderInfoList;

import lombok.Data;

@Data
public class UserRemainderSetPredefinedDTO extends BaseDTO {

    private Long id;
    private String communityId;
    private String remainderType;
    private String remainderOption;
    private String remainderOptionResponse;
    private UserCalenderRemainderInfoList userCalenderRemainderInfoList;
    
	public UserRemainderSetPredefinedDTO(Long id, String communityId, String remainderType, String remainderOption,
			String remainderOptionResponse, UserCalenderRemainderInfoList userCalenderRemainderInfoList,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.remainderType = remainderType;
		this.remainderOption = remainderOption;
		this.remainderOptionResponse = remainderOptionResponse;
		this.userCalenderRemainderInfoList = userCalenderRemainderInfoList;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
   
    

}

