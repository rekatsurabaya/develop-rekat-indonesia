package com.dure.imonitor.user.request;

import java.util.List;

import com.dure.imonitor.user.pojo.BulkRegistrationData;

import lombok.Data;

@Data
public class BulkApplicantRegistrationRequest {

	private List<BulkRegistrationData> registrationData;
	private String communityId;

}
