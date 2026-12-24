package com.dure.imonitor.getinvolved.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetQuestionsByServiceResponse {

	private String communityId;
	private Long serviceId;
	private Long languageId;
	private Long sectionId;
	private List<ServiceQuestionnaireResponse> questionnaire;
	private String serviceName;


public GetQuestionsByServiceResponse(String communityId,Long serviceId,Long languageId,Long sectionId,List<ServiceQuestionnaireResponse> questionnaire) {
	
	this.communityId = communityId;
	this.serviceId = serviceId;
	this.languageId = languageId;
	this.sectionId = sectionId;
	this.questionnaire = questionnaire;
}
}
