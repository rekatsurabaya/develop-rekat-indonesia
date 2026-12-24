package com.dure.imonitor.cases.request;

import java.util.Arrays;
import java.util.List;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class HealthWorkerUserCountRequest {
	private String communityId;
	private List<String> roleType = Arrays.asList("Admin","Health Worker","SuperAdmin","Responder");
	private Integer limitFrom;
	private Integer limitTo;
	private GlobalFilters globalFilters;
}
