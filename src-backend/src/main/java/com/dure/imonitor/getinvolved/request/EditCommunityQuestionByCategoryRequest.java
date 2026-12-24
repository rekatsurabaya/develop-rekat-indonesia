package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class EditCommunityQuestionByCategoryRequest {

	 private String communityId;
	 private List<EditCommunityQuestionList> questionList;
}
