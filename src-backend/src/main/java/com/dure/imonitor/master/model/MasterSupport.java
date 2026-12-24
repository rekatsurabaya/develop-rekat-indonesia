package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document("master_support")
@AllArgsConstructor
@NoArgsConstructor
public class MasterSupport {

	private Long id;
	
	private String supportName;
	
	private String supportDescription;
	
	private Boolean isactive;
		
}
