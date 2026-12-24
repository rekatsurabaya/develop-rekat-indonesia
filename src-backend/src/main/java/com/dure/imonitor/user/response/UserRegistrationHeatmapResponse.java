package com.dure.imonitor.user.response;

import java.util.List;

import lombok.Data;

@Data
public class UserRegistrationHeatmapResponse {
	
	
	    private Long userId;
	    private String userType;
	    private String location;
	    private List<Double> coordinates;

}
