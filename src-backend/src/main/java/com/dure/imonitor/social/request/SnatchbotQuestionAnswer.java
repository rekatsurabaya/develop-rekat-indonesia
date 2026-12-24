package com.dure.imonitor.social.request;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@SuppressWarnings("serial")
@JsonIgnoreProperties(ignoreUnknown = true, value = { "hibernateLazyInitializer", "handler" })
@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class SnatchbotQuestionAnswer implements Serializable {

	private String questionID;
	private String question;
	private String answerValue;
	private String serviceQuestionId;

	public String getQuestionID() {
		return questionID;
	}

	public void setQuestionID(String questionID) {
		this.questionID = questionID;
	}

	public String getQuestion() {
		return question;
	}

	public void setQuestion(String question) {
		this.question = question;
	}

	public String getAnswerValue() {
		return answerValue;
	}

	public void setAnswerValue(String answerValue) {
		this.answerValue = answerValue;
	}

	public String getServiceQuestionId() {
		return serviceQuestionId;
	}

	public void setServiceQuestionId(String serviceQuestionId) {
		this.serviceQuestionId = serviceQuestionId;
	}

}