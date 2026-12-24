package com.dure.imonitor.getconnected.model;

import java.util.Date;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getconnected.dto.MasterAppPagesDTO;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "master_appPage")
public class MasterAppPages extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "master_app_page_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;

	@NotNull
	private String appPageName;

	private Boolean isactive = Boolean.TRUE;

	public MasterAppPagesDTO getMasterAppPagesDTO() {
		return new MasterAppPagesDTO(id, communityId, appPageName, isactive, createdDate, lastModifiedDate,
				createdBy, lastModifiedBy);
	}

	public MasterAppPages(Long id, String communityId, String appPageName, Boolean isactive,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.appPageName = appPageName;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		
	}

}

