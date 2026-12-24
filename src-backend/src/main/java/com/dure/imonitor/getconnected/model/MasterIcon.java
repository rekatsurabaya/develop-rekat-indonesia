package com.dure.imonitor.getconnected.model;

import java.util.Date;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getconnected.dto.MasterIconDTO;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "master_icon")
public class MasterIcon extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "master_icon_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;
	
	@NotNull
	private String iconUrl;
	
	@NotNull
	private String iconName;
	
	private Boolean isactive = Boolean.TRUE;

	
	public MasterIconDTO getMasterIconDTO() {
		return new MasterIconDTO(id, communityId,iconUrl,iconName, isactive, createdDate, lastModifiedDate,
				createdBy, lastModifiedBy);
	}

	public MasterIcon(Long id, String communityId, String iconUrl,String iconName ,Boolean isactive,Date createdDate,Date lastModifiedDate) {
		
		this.id = id;
		this.communityId = communityId;
		this.iconUrl = iconUrl;
		this.iconName = iconName;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}

}

