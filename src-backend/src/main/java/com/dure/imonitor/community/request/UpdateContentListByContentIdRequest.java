package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class UpdateContentListByContentIdRequest {

	private Long contentId;
	private String communityId;
	private Boolean isactive;
	private Integer languageId;

}
