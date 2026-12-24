package com.dure.imonitor.master.dto;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor

public class MasterTimeZoneDTO {
	
	@Id
	private Integer id;
	
	private String name;
	
	private String description;
	
	private String GMT_relative;
	
	private Boolean isactive;

}
