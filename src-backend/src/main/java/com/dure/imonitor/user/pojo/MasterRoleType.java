package com.dure.imonitor.user.pojo;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class MasterRoleType {

	private Integer id = Constants.DEFAULT_ROLE_ID;
	
	private String roleType = Constants.DEFAULT_ROLE_SUPERADMIN;

}
