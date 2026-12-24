package com.dure.imonitor.master.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MasterSupportDTO {

	private Long id;
	
	private String supportName;
	
	private String supportDescription;
	
	private Boolean isactive;
}
