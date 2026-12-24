package com.dure.imonitor.social.response;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;

@Data
@SuppressWarnings("serial")
@JsonIgnoreProperties(ignoreUnknown = true, value = { "hibernateLazyInitializer", "handler" })
@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class ChatSurveyQuestionAnswer implements Serializable {

	private String questionID;
	private String question;
	private String answerValue;

	
}
