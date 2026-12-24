package com.dure.imonitor.project.response;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.project.pojo.AssignedItem;
import com.dure.imonitor.project.pojo.ProjectGeography;

import lombok.Data;

@Data
public class ProjectDetailResponse {

	private Long id;
	private String communityId;
	private String projectCode;
	private String name;
	private Date startDate;
	private Date endDate;
	private String fundingOrganisation;
	private Double fundingAmount;
	private String status;
	private Boolean isArchived;
	private Boolean isLegacy;
	private Boolean eligibleForLiveTagging;
	private List<ProjectGeography> geographies;
	private List<AssignedItem> assignedItems;
	private String createdBy;
	private Date createdDate;
	private String lastModifiedBy;
	private Date lastModifiedDate;
}
