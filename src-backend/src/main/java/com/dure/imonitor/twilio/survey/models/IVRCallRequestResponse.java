package com.dure.imonitor.twilio.survey.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

@Data
public class IVRCallRequestResponse {
	@JsonInclude(Include.NON_NULL)
	private String communityId;
	@JsonInclude(Include.NON_NULL)
	private List<String> phoneNumbers;
	@JsonInclude(Include.NON_NULL)
	private String SurveyFrom;
	@JsonInclude(Include.NON_NULL)
	private Long userId;
	@JsonInclude(Include.NON_NULL)
	private Long caseSurveyId;
	@JsonInclude(Include.NON_NULL)
	private Long sectionId;
}
