package com.dure.imonitor.cases.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SurveyBasicDetailsResponseDTO {

	private String countryfromSurvey;
	private String name;
	private String organizationName;
	private String isocode;

}
