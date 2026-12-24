package com.dure.imonitor.dynamicdashboard.pojo;

import lombok.Data;

@Data
public class CaseStatusResultDetails {

	private String communityId;
	private Long serviceId;
	private Integer id;
	private String status;
	private Long count;
}
