package com.dure.imonitor.social.response;

import java.io.Serializable;
import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;

@Data
@SuppressWarnings("serial")
@JsonIgnoreProperties(ignoreUnknown = true, value = { "hibernateLazyInitializer", "handler" })
@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class ChatSurveyRequest implements Serializable {

	private String uuid;
	private String phone;
	private String surveyId;
	private ArrayList<ChatSurveyQuestionAnswer> questionnaire = new ArrayList<ChatSurveyQuestionAnswer>();
	private String type;

}
