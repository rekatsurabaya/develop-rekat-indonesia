package com.dure.imonitor.community.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "master_medicine")
@NoArgsConstructor
public class MasterMedicine extends BaseDocument{

	@Transient
    public static final String SEQUENCE_NAME = "medicine_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	private String medicineName;
	
	private String technicalName;
	
	private String companyName;
	
	private String medicineType;
	
	private String unit;
	
	private Long quantity;
	
	private Boolean isactive = Boolean.TRUE;

	public MasterMedicine(Long id, String medicineName, String technicalName, String companyName, String medicineType,
			String unit, Long quantity) {
		super();
		this.id = id;
		this.medicineName = medicineName;
		this.technicalName = technicalName;
		this.companyName = companyName;
		this.medicineType = medicineType;
		this.unit = unit;
		this.quantity = quantity;
	}	
	
	

}