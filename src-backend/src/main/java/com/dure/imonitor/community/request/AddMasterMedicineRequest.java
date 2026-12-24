package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class AddMasterMedicineRequest {

	private String medicineName;
	
	private String technicalName;
	
	private String companyName;
	
	private String medicineType;
	
	private String unit;
	
	private Long quantity;	
}
