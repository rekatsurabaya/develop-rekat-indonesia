package com.dure.imonitor.getinvolved.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetRegistrationQuestionsResponse {

	private String communityId;
	private Long languageId;
	private List<RegistrationQuestionResponse> questionList;

}
