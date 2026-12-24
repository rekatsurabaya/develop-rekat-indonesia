package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.master.dto.MasterViewTypeDTO;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "master_viewType")
public class MasterViewType extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "masterViewType_sequence";
	
	@Id
	private Long id;

	@NotNull
	private String viewType;
	
	private Boolean isactive;

	public MasterViewTypeDTO getMasterViewTypeDTO() {
		return new MasterViewTypeDTO(id, viewType, isactive, createdDate, lastModifiedDate, createdBy,
				lastModifiedBy);
	}

	public MasterViewType(long id, String viewType, Boolean isactive) {

		this.id = id;
		this.viewType = viewType;
		this.isactive = isactive;

	}
}
