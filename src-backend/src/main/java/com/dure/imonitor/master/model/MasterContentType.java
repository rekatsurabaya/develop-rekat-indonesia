package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.master.dto.MasterContentTypeDTO;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "master_contentType")
public class MasterContentType extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "masterContentType_sequence";
	
	@Id
	private Long id;

	@NotNull
	private String contentType;
	
	private Long contentId;
	
	private String contentName;

	private Boolean isactive;

	public MasterContentTypeDTO getContentTypeDTO() {
		return new MasterContentTypeDTO(id, contentType,contentId,contentName, isactive, createdDate, lastModifiedDate, createdBy,
				lastModifiedBy);
	}

	public MasterContentType(long id, String contentType, Boolean isactive) {

		this.id = id;
		this.contentType = contentType;
		this.isactive = isactive;

	}
}
