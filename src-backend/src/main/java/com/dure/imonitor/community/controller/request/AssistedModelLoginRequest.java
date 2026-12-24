package com.dure.imonitor.community.controller.request;

import java.util.List;

import com.dure.imonitor.user.pojo.UserRegQuestionOptionData;

import lombok.Data;

@Data
public class AssistedModelLoginRequest {
	 	
		private Long userId;
	    private String communityId;
	    private List<UserRegQuestionOptionData> registrationQuestions;

}
