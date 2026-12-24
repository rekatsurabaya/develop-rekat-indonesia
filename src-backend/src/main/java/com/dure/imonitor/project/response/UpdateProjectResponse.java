package com.dure.imonitor.project.response;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class UpdateProjectResponse {

	private ProjectDetailResponse project;
	private List<ProjectWarning> warnings = new ArrayList<>();
}
