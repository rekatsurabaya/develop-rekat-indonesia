package com.dure.imonitor.master.pojo;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@AllArgsConstructor
@NoArgsConstructor

@Data
public class ChartName {
	@Transient
	public static final String SEQUENCE_NAME = "chartname_sequence";
	
	private  long chartid;
	private String chartname;
	private String description;
	private Boolean isactive;

	
}
