package com.dure.imonitor.master.dto;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class MasterConfiguarationTimeDTO extends BaseDTO{

	private Long id;
	private String unit;
	
	public MasterConfiguarationTimeDTO(Long id, String unit) {
		
		this.id = id;
		this.unit = unit;
		
		
	}
	
	
}
