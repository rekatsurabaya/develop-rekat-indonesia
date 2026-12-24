package com.dure.imonitor.twilio.survey.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

@Data	
public class USSDRequestResponse {
	private String sessionId;
	private String phoneNumber;
	private String serviceCode;
	private String text;
	@JsonInclude(Include.NON_NULL)
	private String SurveyFrom;
	@JsonInclude(Include.NON_NULL)
	private Long userId;
	@JsonInclude(Include.NON_NULL)
	private Long caseSurveyId;
	@JsonInclude(Include.NON_NULL)
	private String communityId;
	@JsonInclude(Include.NON_NULL)
	private Long sectionId;
	@JsonInclude(Include.NON_NULL)
	private Long languageId;
	@JsonInclude(Include.NON_NULL)
	private Long serviceId;
	

 }
