package com.dure.imonitor.community.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TreatmentConfiguration {

	private Long medicineId;
	
	private String medicineName;
	
	private String medicineType;
	
	private String cronExpression;
	
	private List<String> timeDuration;
	
	private String frequency;
	
	private List<String> days;

	private String unit;
	
	private Long quantity;
	
	private Long numberOfDays;
	
}