package com.dure.imonitor.cms.request;

import lombok.Data;

@Data
public class GetPinnedCmsDataRequest {
	private String communityId;
	private Integer languageId;
	private Integer limit;
	private Boolean getIsPinned = Boolean.FALSE;
	private Long roleId;
}
