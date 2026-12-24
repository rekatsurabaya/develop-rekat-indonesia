package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document("master_category")
@AllArgsConstructor
@NoArgsConstructor
public class MasterCategory {

	private Long id;
	
	private String categoryName;
	
	private String categoryDescription;
	
	private Boolean isactive;
	
}
