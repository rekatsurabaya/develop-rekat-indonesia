package com.dure.imonitor.getconnected.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetIconByCommunityIdResponse {

	private Long id;
	private String communityId;
	private String urlOfIcon;
	private String nameOfIcon;
	
}
