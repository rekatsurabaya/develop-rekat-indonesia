package com.dure.imonitor.getconnected.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class MasterIconDTO extends BaseDTO{
	
	private Long id;

    private String communityId;

    private String iconUrl;
    
    private String iconName;
    
    private Boolean isactive;
    
    public MasterIconDTO(Long id, String communityId, String iconUrl, String iconName,Boolean isactive, Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.iconUrl = iconUrl;
		this.iconName = iconName;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}

	public MasterIconDTO(Long id, String communityId, String iconUrl,String iconName) {
		this.id = id;
		this.communityId = communityId;
		this.iconUrl = iconUrl;
		this.iconName = iconName;
	}


}
