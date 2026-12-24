package com.dure.imonitor.community.response;

import java.util.List;

import com.dure.imonitor.community.model.TreatmentConfiguration;

import lombok.Data;

@Data
public class TreatmentPlanDetails {

	private Long treatmentId;
	
	private String treatmentName;
	
	private Long numberOfDays;
	
	private String disease;

	private List<TreatmentConfiguration> medicineList;

}
