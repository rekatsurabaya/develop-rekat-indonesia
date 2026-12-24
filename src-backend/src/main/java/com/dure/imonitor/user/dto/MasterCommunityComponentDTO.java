package com.dure.imonitor.user.dto;

import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.user.pojo.ComponentList;

import lombok.Data;

@Data
public class MasterCommunityComponentDTO extends BaseDTO{

	private static final long serialVersionUID = 1L;

	private Long id;

	private String version;
	
	private String communityId;
	
	private ComponentList componentList;


}

