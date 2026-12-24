package com.dure.imonitor.cases.response;

import java.util.LinkedList;
import java.util.List;

import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetCaseSetSurveyDetailsResponse {

	private Long id;
	private String communityId;
	private Long languageId;
	private Long userId;
	private Long surveyId;
	private Long sectionId;
	private UserDetails userDetails;
	private List<QuestionResponse> questionnaire;
	private String offlineDate;
	private LinkedList<Long> sectionIds;
	private List<LinkedList<QuestionResponse>> questionnaires;
	private LinkedList<String> sectionIdNameMap;
	private LinkedList<Long>surveyPrimaryIds;

}
