package com.dure.imonitor.community.response;

import java.util.List;

import com.dure.imonitor.user.pojo.RegistrationInfoAnalysis;

import lombok.Data;

@Data
public class GetDemographicProfileContentResponse {
	
	private List<RegistrationInfoAnalysis> registrationInfoAnalysis;

}
