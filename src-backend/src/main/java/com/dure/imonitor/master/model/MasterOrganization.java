package com.dure.imonitor.master.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "masterOrganization")
public class MasterOrganization extends BaseDocument {

	@Transient
    public static final String SEQUENCE_NAME = "organization_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;

	@NotNull
	private String name;

	@NotNull
	private String logo;
	
	@NotNull
	private String website;
	
	private Boolean isActive = Boolean.TRUE;

	public MasterOrganization(Long id, @NotBlank @Size(max = 20) String communityId, @NotNull String name,
			@NotNull String logo, @NotNull String website, Boolean isActive,Date createdDate,Date lastModifiedDate,String createdBy,String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.name = name;
		this.logo = logo;
		this.website = website;
		this.isActive = isActive;
		this.createdDate = createdDate;
        this.lastModifiedDate = lastModifiedDate;
        this.createdBy = createdBy;
        this.lastModifiedBy = lastModifiedBy;
	}
	
	public MasterOrganization() {
		
	}
	
	
	

	
	

}
