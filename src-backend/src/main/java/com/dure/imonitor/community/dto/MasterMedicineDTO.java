package com.dure.imonitor.community.dto;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MasterMedicineDTO extends BaseDTO{

	private Long id;

	private String medicineName;
	
	private String technicalName;
	
	private String companyName;
	
	private String medicineType;
	
	private String unit;
	
	private Long quantity;	
	
	private Boolean isactive;

	public MasterMedicineDTO(Long id, String medicineName, String technicalName, String companyName,
			String medicineType, String unit, Long quantity, Boolean isactive) {
		super();
		this.id = id;
		this.medicineName = medicineName;
		this.technicalName = technicalName;
		this.companyName = companyName;
		this.medicineType = medicineType;
		this.unit = unit;
		this.quantity = quantity;
		this.isactive = isactive;
	}
	
	

}