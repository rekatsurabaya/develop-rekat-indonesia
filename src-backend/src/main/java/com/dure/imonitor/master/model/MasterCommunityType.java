package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.master.dto.MasterCommunityTypeDTO;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "master_communityType")
public class MasterCommunityType extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "masterCommunityType_sequence";
	@Id
	private Long id;
	
	@NotNull
	private String communityType;

	private Boolean isactive;

	public MasterCommunityTypeDTO getCommunityTypeDTO() {
		return new MasterCommunityTypeDTO(id, communityType, isactive, createdDate, lastModifiedDate, createdBy,
				lastModifiedBy);
	}

	public MasterCommunityType(long id, String communityType, Boolean isactive) {

		this.id = id;
		this.communityType = communityType;
		this.isactive = isactive;

	}
}

