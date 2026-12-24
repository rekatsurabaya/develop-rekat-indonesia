package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.master.dto.MasterCaseStatusDTO;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "master_caseStatus")
public class MasterCaseStatus extends BaseDocument {
	@Transient
	public static final String SEQUENCE_NAME = "masterCaseStatus_sequence";
	@Id
	private Long id;
	@NotNull
	private String status;

	private Boolean isactive;

	public MasterCaseStatusDTO getMasterStatusDTO() {
		return new MasterCaseStatusDTO(id, status, isactive, createdDate, lastModifiedDate, createdBy, lastModifiedBy);
	}

	public MasterCaseStatus(long id, String status, Boolean isactive) {

		this.id = id;
		this.status = status;
		this.isactive = isactive;

	}

	public MasterCaseStatus() {
		
	}
}
