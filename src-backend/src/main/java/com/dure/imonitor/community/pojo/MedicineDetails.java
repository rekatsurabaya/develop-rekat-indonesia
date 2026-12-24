package com.dure.imonitor.community.pojo;

import lombok.Data;

@Data
public class MedicineDetails {

	private Long medicineId;
	
	private String medicineName;
	
	private String medicineType;

	private String unit;
	
	private Long quantity;
	
	private Integer optionId;
	
	private String optionValue;
	
	private String comment;
}
