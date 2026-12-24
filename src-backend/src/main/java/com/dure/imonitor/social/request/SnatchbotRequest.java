package com.dure.imonitor.social.request;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@SuppressWarnings("serial")
@JsonIgnoreProperties(ignoreUnknown = true, value = {"hibernateLazyInitializer", "handler"})
@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class SnatchbotRequest {

	private String communityId;
	private String serviceId;
	private ArrayList<SnatchbotQuestionAnswer> questionnaire = new ArrayList<SnatchbotQuestionAnswer>();
	private String type;

	public String getCommunityId() {
		return communityId;
	}

	public void setCommunityId(String communityId) {
		this.communityId = communityId;
	}

	public String getsServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public ArrayList<SnatchbotQuestionAnswer> getQuestionnaire() {
		return questionnaire;
	}

	public void setQuestionnaire(ArrayList<SnatchbotQuestionAnswer> questionnaire) {
		this.questionnaire = questionnaire;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

}
