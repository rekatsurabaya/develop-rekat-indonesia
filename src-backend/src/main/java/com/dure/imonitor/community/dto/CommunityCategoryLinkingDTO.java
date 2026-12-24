package com.dure.imonitor.community.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CommunityCategoryLinkingDTO {

	private Long id;
	
	private String communityId;
	
	private Long categoryId;
	
	private String categoryName;
	
	private String categoryDescription;
	
}
