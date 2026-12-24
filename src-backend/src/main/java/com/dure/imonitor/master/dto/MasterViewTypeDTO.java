package com.dure.imonitor.master.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class MasterViewTypeDTO extends BaseDTO{


	private Long id;
	
	private String viewType;

	private Boolean isactive;


	public MasterViewTypeDTO(Long id, String viewType, Boolean isactive, Date createdDate,
			Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.viewType = viewType;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;

	}
	
	public MasterViewTypeDTO() {
		
	}
}


