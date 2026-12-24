package com.dure.imonitor.nearme.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetTypesByCommunityIdResponse {
	private long id;
	private String type;
	private String label;
	private String iconUrl;
	private Boolean isActive;
	private Boolean isExist = Boolean.FALSE;
}
