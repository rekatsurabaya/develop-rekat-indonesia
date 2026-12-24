package com.dure.imonitor.cms.request;

import java.util.List;

import lombok.Data;

@Data
public class ChangeSequenceForContentRequest {

	private Long id;
	private String communityId;
	private Long contentId;
	private Long parentId;
	private List<Long> childIds;
	private Integer languageId;
	private Boolean changeSequenceForOtherLang = Boolean.FALSE;
	
}
