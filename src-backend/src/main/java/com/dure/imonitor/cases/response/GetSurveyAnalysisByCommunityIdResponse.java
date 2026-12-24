package com.dure.imonitor.cases.response;

import java.util.Date;
import java.util.LinkedList;
import java.util.List;

import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetSurveyAnalysisByCommunityIdResponse {
	
	
	
	private Long caseId;
	private Long userId;
	private String communityId;
	private String userName;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date createdDate;
	private Long surveyId;
	private Long sectionId;
	private String surveyName;
	private Integer surveyScore;
	private List<QuestionResponse> questionResponseAnalysis;
	private Long languageId;
	private String channelType;
	private LinkedList<Long> sectionIds;
	private List<LinkedList<QuestionResponse>> questionResponses;
	private Long sectionRefid;
	private Long healthWorkerId;
	private String healthWorkerUserName;
	
	
	
	public GetSurveyAnalysisByCommunityIdResponse(Long caseId, Long userId, String communityId, String userName,
			Date createdDate, Long surveyId,Long sectionId, String surveyName, List<QuestionResponse> questionResponseAnalysis,
			Long languageId, String channelType, LinkedList<Long> sectionIds,
			List<LinkedList<QuestionResponse>> questionResponses,Long sectionRefid,Long healthWorkerId,String healthWorkerUserName ) {
	
		this.caseId = caseId;
		this.userId = userId;
		this.communityId = communityId;
		this.userName = userName;
		this.createdDate = createdDate;
		this.surveyId = surveyId;
		this.sectionId=sectionId;
		this.surveyName = surveyName;
		this.questionResponseAnalysis = questionResponseAnalysis;
		this.languageId = languageId;
		this.channelType = channelType;
		this.sectionIds = sectionIds;
		this.questionResponses = questionResponses;
		this.sectionRefid=sectionRefid;
		this.healthWorkerId=healthWorkerId;
		this.healthWorkerUserName=healthWorkerUserName;
	}
	
}
