package com.dure.imonitor.master.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MasterCaseStatusDTO extends BaseDTO {
	
	private Long id;
	private String status;
	private Boolean isactive;


	public MasterCaseStatusDTO(Long id, @NotNull String status, Boolean isactive, Date createdDate,
			Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.status = status;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;

	}

	public MasterCaseStatusDTO() {
		
	}
}
