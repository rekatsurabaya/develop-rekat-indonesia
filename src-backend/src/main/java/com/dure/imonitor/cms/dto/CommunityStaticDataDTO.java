package com.dure.imonitor.cms.dto;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.master.model.MasterContentType;

import lombok.Data;


@Data
public class CommunityStaticDataDTO extends BaseDocument{

	private static final long serialVersionUID = 1L;

	private Long id;
	private String communityId;
	private MasterContentType masterContentType;
	private Boolean isactive;
	private Object content;
	private Long languageid;
	private String locale;
	
	
	public CommunityStaticDataDTO() {
		
	}

}
