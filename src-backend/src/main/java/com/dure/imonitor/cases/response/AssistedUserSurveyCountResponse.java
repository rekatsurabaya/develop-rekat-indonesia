package com.dure.imonitor.cases.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssistedUserSurveyCountResponse {

	private Long userId;
	private String userName;
	private Long noOfReportsRaised;
	
}
