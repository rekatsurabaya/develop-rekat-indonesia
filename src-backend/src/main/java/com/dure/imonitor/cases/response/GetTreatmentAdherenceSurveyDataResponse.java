package com.dure.imonitor.cases.response;

import java.util.Date;
import java.util.Map;

import lombok.Data;

@Data
public class GetTreatmentAdherenceSurveyDataResponse {
	
	private Long userId;
	private String District;
	private String RHC;
	private Map<Date,String> datewiseData;
	private String fcmId;
}
