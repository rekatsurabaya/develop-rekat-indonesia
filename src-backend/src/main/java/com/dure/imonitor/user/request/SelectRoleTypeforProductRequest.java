package com.dure.imonitor.user.request;

import java.util.List;

import lombok.Data;

@Data
public class SelectRoleTypeforProductRequest {

	private String communityId;
	private List<String> roleType;
	
}
