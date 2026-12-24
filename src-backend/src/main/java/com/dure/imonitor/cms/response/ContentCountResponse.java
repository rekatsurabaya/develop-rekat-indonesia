package com.dure.imonitor.cms.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ContentCountResponse {

	private Long totalViews;
	private Long totalLikes;
	private Long totalComments; 
}
