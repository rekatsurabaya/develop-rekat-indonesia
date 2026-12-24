package com.dure.imonitor.user.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetRoleDetailsRequest {
	private Long roleId;
	private String communityId;
	private Long componentId;
	private String latitude;
	private String longitude;
	private Long userId;
	
}
