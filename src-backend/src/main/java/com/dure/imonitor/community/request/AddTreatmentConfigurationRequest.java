package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.community.model.TreatmentConfiguration;
import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class AddTreatmentConfigurationRequest {

	private String treatmentName;
	
	private String disease;
	
	//private String startDate;
	
	//private String endDate;
	
	private String treatmentPlan = Constants.DEFAULT_TREATMENT_PLAN;

	private Long numberOfDays;
	
	private List<TreatmentConfiguration> configurationList;
	
	private String cronExpression;

	private Boolean isactive = Boolean.TRUE;

}
