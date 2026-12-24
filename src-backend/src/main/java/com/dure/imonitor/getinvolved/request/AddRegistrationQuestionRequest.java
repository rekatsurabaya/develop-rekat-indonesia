package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class AddRegistrationQuestionRequest {

	private String communityId;
	private List<RegistrationQuestionnaireRequest> registrationQuestionnaireList;
}
