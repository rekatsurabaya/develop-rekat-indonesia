package com.dure.imonitor.master.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MasterCommunityTypeDTO extends BaseDTO{


	private Long id;

	private String communityType;

	private Boolean isactive;


	public MasterCommunityTypeDTO(Long id, @NotNull String contentType, Boolean isactive, Date createdDate,
			Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.communityType = contentType;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;

	}
	
	public MasterCommunityTypeDTO() {
		
	}
}



