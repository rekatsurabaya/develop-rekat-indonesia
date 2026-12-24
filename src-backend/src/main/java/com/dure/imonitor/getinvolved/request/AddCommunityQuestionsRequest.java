package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class AddCommunityQuestionsRequest {

	private String communityId;
	private List<AddCommunityQuestionList> questionList;
}
