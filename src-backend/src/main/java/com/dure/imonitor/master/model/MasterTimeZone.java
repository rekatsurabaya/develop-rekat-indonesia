package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@AllArgsConstructor
@Document(collection = "master_timezone")
public class MasterTimeZone {
	
	@Id
	private Integer id;
	
	private String name;
	
	private String description;
	
    private String GMT_relative;
	
	private Boolean isactive;
	
	

}
