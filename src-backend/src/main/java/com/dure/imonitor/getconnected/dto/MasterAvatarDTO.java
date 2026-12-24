package com.dure.imonitor.getconnected.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class MasterAvatarDTO extends BaseDTO{
	private Long id;

    private String communityId;

    private String nameOfAvatar;
    
    private String urlOfImage;
    
    private Boolean  isactive;
    
    public MasterAvatarDTO(Long id, String communityId, String nameOfAvatar,String urlOfImage, Boolean isactive, Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.nameOfAvatar = nameOfAvatar;
		this.urlOfImage = urlOfImage;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}

	public MasterAvatarDTO(Long id, String communityId, String nameOfAvatar, String urlOfImage, Boolean isactive) {
		
		this.id = id;
		this.communityId = communityId;
		this.nameOfAvatar = nameOfAvatar;
		this.urlOfImage = urlOfImage;
		
	}
    
    

}
