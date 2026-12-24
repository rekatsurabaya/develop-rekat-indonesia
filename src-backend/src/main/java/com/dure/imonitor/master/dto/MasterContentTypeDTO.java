package com.dure.imonitor.master.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MasterContentTypeDTO extends BaseDTO{


	private Long id;

	private String contentType;
	
	private Long contentId;
	
	private String contentName;

	private Boolean isactive;


	public MasterContentTypeDTO(Long id, @NotNull String contentType,Long contentId,String contentName, Boolean isactive, Date createdDate,
			Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.contentType = contentType;
		this.contentId = contentId;
		this.contentName = contentName;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;

	}
	
	public MasterContentTypeDTO() {
		
	}
}


