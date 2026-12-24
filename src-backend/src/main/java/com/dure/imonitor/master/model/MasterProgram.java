package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "master_program")
public class MasterProgram {
	
	@Transient
    public static final String SEQUENCE_NAME = "masterprogram_sequence";
	
	@Id
	private Long id;
	
	private String programName;
	
	private Boolean isActive = Boolean.TRUE;

}
