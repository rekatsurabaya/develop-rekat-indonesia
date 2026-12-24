package com.dure.imonitor.cms.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetContentWiseLikesResponse {
	
	private Long userId;
	
	private String userName;
		
	private String profileLink;
	
}
