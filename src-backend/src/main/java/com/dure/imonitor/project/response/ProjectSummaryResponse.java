package com.dure.imonitor.project.response;

import java.util.Date;
import java.util.List;

import lombok.Data;

@Data
public class ProjectSummaryResponse {

	private Long id;
	private String communityId;
	private String projectCode;
	private String name;
	private Date startDate;
	private Date endDate;
	private String status;
	private Boolean isArchived;
	private Boolean isLegacy;
	private List<String> stateNames;
	private Integer stateCount;
	private Integer serviceCount;
	private Integer surveyCount;
	private Date createdDate;
	private Date lastModifiedDate;
}
