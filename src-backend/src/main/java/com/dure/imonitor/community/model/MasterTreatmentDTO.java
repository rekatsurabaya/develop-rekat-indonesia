package com.dure.imonitor.community.model;

import java.util.List;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MasterTreatmentDTO extends BaseDTO{

	private Long id;
	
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
