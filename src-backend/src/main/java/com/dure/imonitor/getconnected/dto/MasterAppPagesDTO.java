package com.dure.imonitor.getconnected.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class MasterAppPagesDTO extends BaseDTO{
	
	private Long id;

    private String communityId;

    private String appPageName;
    
    private Boolean isactive;

	public MasterAppPagesDTO(Long id, String communityId, String appPageName,Boolean isactive ,Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.appPageName = appPageName;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
