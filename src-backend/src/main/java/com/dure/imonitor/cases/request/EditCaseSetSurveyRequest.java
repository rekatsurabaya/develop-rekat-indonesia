package com.dure.imonitor.cases.request;

import java.util.LinkedList;

import com.dure.imonitor.cases.pojo.QuestionResponse;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EditCaseSetSurveyRequest {
	
	@NotNull(message = "Id cannot be blank")
	private Long id;

	@NotNull(message = "CommunityId cannot be blank")
	private String communityId;

	@NotNull(message = "LanguageId cannot be blank")
	private Long languageId;

	@NotNull(message = "UserId cannot be blank")
	private Long userId;

	@NotNull(message = "SurveyId cannot be blank")
	private Long surveyId;

	@NotNull(message = "SectionId cannot be blank")
	private Long sectionId;

	@NotNull(message = "QuestionResponse cannot be blank")
	private LinkedList<QuestionResponse> questionResponse;
	
	private Boolean isEditted;
	
}
