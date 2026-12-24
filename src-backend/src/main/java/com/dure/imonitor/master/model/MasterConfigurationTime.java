package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.master.dto.MasterConfiguarationTimeDTO;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;


@Data
@ToString
@Document(collection = "master_configurationTime")
public class MasterConfigurationTime extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "masterconfigurationTime_sequence";
	@Id
	private Long id;
	
	@NotNull
	private String unit;
	
	
	public MasterConfiguarationTimeDTO getConfiguarationTimeDTO() {
		return new MasterConfiguarationTimeDTO(id, unit);
	}

	public MasterConfigurationTime(long id, String unit ) {

		this.id = id;
		
		this.unit = unit;
		
		

	}
}
