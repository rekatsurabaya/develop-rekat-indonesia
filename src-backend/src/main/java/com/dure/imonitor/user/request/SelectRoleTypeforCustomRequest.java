package com.dure.imonitor.user.request;

import java.util.List;

import lombok.Data;

@Data
public class SelectRoleTypeforCustomRequest {

	private String communityId;
	private List<String> roleType;
}
