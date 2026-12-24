package com.dure.imonitor.community.dto;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;

import com.dure.imonitor.cms.pojo.ContentType;
import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class CommunityContentListDTO extends BaseDTO{
	@Id
	@Indexed(unique = true)
	private Long id;
	
	private String communityId;
	
	private List<ContentType> contentTypeList;

	public CommunityContentListDTO(Long id, String communityId, List<ContentType> contentTypeList) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.contentTypeList = contentTypeList;
	}

	public CommunityContentListDTO() {}
	

}