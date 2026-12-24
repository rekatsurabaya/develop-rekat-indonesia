package com.dure.imonitor.master.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MasterCategoryDTO {

	private Long id;
	
	private String categoryName;
	
	private String categoryDescription;
	
	private Boolean isactive;
}
