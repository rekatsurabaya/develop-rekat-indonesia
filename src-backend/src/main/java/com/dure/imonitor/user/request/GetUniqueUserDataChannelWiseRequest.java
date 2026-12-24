package com.dure.imonitor.user.request;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class GetUniqueUserDataChannelWiseRequest {
	private String communityId;
	private GlobalFilters globalFilters;
	private Long roleId;
	private Boolean isDefaultFilters = Boolean.TRUE;
}
