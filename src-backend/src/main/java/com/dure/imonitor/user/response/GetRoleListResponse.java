package com.dure.imonitor.user.response;

import com.dure.imonitor.user.pojo.MasterRoleType;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetRoleListResponse {

	private Long roleId;

	private String communityId;
	
	private String roleName;

	private MasterRoleType masterRoleType;
	
	private Boolean isactive;
	
}
