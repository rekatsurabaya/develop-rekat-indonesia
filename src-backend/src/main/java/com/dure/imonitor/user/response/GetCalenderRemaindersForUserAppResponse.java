package com.dure.imonitor.user.response;

import java.util.List;

import com.dure.imonitor.getinvolved.response.CommunityQuestionDetails;
import com.dure.imonitor.user.pojo.UserCalenderRemainderInfoList;

import lombok.Data;

@Data
public class GetCalenderRemaindersForUserAppResponse {

	private Long id;
	private String communityId;
    private String remainderType;
    private String remainderOption;
    private String remainderOptionResponse;
    private String remainderFor;
	private String remainderIcon;
	private String remainderColor;
	private List<CommunityQuestionDetails> questionList;
	private UserCalenderRemainderInfoList userCalenderRemainderInfoList;
	
	public GetCalenderRemaindersForUserAppResponse(Long id, String communityId, String remainderType,String remainderOption,String remainderOptionResponse,
			String remainderFor,String remainderIcon,String remainderColor,List<CommunityQuestionDetails> questionList,
    		UserCalenderRemainderInfoList userCalenderRemainderInfoList) {
		this.id = id;
		this.communityId = communityId;
		this.remainderType = remainderType;
		this.remainderOption = remainderOption;
		this.remainderOptionResponse = remainderOptionResponse;
		this.remainderFor = remainderFor;
		this.remainderIcon = remainderIcon;
		this.remainderColor = remainderColor;
		this.questionList = questionList;
		this.userCalenderRemainderInfoList = userCalenderRemainderInfoList;
	}
}
