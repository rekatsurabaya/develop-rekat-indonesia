package com.dure.imonitor.dynamicdashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.dynamicdashboard.dto.MasterOperationsDTO;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "master_operations")
public class MasterOperations extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "master_operations_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	private String name;

	private Boolean isActive = Boolean.TRUE;

	public MasterOperationsDTO getMasterOperationsDTO() {
		return new MasterOperationsDTO(id, name, isActive, createdDate, lastModifiedDate, createdBy,
				lastModifiedBy);
	}

}
