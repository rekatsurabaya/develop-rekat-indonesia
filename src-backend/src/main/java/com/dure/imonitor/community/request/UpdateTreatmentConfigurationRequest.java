package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.community.model.TreatmentConfiguration;

import lombok.Data;

@Data
public class UpdateTreatmentConfigurationRequest {

	private Long treatmentId;
	
	private String treatmentName;
	
	private String disease;
	
   //private String startDate;
	
	//private String endDate;
	
	private String treatmentPlan;
	
	private Long numberOfDays;
	
	private List<TreatmentConfiguration> configurationList;
	
	private String cronExpression;

	private Boolean isactive = Boolean.TRUE;

}
