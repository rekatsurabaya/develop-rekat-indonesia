package com.dure.imonitor.community.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ProgramDTO extends BaseDTO{
	
	private Long id;

	private String programName;
	
	private Object communityList;
	
	private Boolean isactive;
	
	public ProgramDTO(Long id, String programName,Boolean isactive,  Object communityList ,
			Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.programName = programName;
		this.isactive = isactive;
		this.communityList = communityList;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}

	
	
}
