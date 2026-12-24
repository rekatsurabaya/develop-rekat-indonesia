package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.community.pojo.Province;

import lombok.Data;

@Data
public class AddCommunityProvinceRequest {
	
	private Long id;

	private String communityId;
	
	private Long languageId;
	
	private List<Province> provinceList;
	
	Boolean isActive = Boolean.TRUE;

}
