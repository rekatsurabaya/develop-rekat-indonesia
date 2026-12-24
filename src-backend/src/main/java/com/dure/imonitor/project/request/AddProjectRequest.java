package com.dure.imonitor.project.request;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.project.pojo.AssignedItem;
import com.dure.imonitor.project.pojo.ProjectGeography;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddProjectRequest {

	@NotBlank
	private String communityId;

	@NotBlank
	private String projectCode;

	@NotBlank
	private String name;

	@NotNull
	private Date startDate;

	@NotNull
	private Date endDate;

	private String fundingOrganisation;

	private Double fundingAmount;

	@NotEmpty
	private List<ProjectGeography> geographies;

	@NotEmpty
	private List<AssignedItem> assignedItems;
}
