package com.dure.imonitor.opendashboard.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DistrictSurveyResponse {
	
	    private String districtName;
	    private Long surveyCount;
	    private List<Double> coordinates;

}
