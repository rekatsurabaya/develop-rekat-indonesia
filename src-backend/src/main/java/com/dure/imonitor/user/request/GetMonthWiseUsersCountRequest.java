package com.dure.imonitor.user.request;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class GetMonthWiseUsersCountRequest {
	private String communityId;
    private GlobalFilters globalfilters;
}
