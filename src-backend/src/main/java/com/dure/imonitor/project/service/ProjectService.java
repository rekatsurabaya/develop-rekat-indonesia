package com.dure.imonitor.project.service;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.project.request.AddProjectRequest;
import com.dure.imonitor.project.request.ArchiveProjectRequest;
import com.dure.imonitor.project.request.BackfillProjectIdsRequest;
import com.dure.imonitor.project.request.DeleteProjectRequest;
import com.dure.imonitor.project.request.GetAssignableItemsRequest;
import com.dure.imonitor.project.request.GetNextProjectCodeRequest;
import com.dure.imonitor.project.request.GetProjectByIdRequest;
import com.dure.imonitor.project.request.GetProjectScopeSummaryRequest;
import com.dure.imonitor.project.request.GetProjectsRequest;
import com.dure.imonitor.project.request.MigrateProjectsRequest;
import com.dure.imonitor.project.request.UpdateProjectRequest;
import com.dure.imonitor.project.response.AssignableItemsResponse;
import com.dure.imonitor.project.response.BackfillProjectIdsResponse;
import com.dure.imonitor.project.response.MigrateProjectsResponse;
import com.dure.imonitor.project.response.ProjectDetailResponse;
import com.dure.imonitor.project.response.ProjectScopeSummaryResponse;
import com.dure.imonitor.project.response.ProjectSummaryResponse;
import com.dure.imonitor.project.response.UpdateProjectResponse;
import com.dure.imonitor.user.dto.UserDTO;

public interface ProjectService {

	ProjectDetailResponse addProject(AddProjectRequest request, UserDTO userDTO);

	List<ProjectSummaryResponse> getProjects(GetProjectsRequest request, UserDTO userDTO);

	Integer getProjectsCount(GetProjectsRequest request);

	ProjectDetailResponse getProjectById(GetProjectByIdRequest request, UserDTO userDTO);

	UpdateProjectResponse updateProject(UpdateProjectRequest request, UserDTO userDTO);

	ProjectDetailResponse archiveProject(ArchiveProjectRequest request, UserDTO userDTO);

	String deleteProject(DeleteProjectRequest request, UserDTO userDTO);

	Map<String, String> getNextProjectCode(GetNextProjectCodeRequest request, UserDTO userDTO);

	ProjectScopeSummaryResponse getProjectScopeSummary(GetProjectScopeSummaryRequest request, UserDTO userDTO);

	AssignableItemsResponse getAssignableItems(GetAssignableItemsRequest request, UserDTO userDTO);

	MigrateProjectsResponse migrateProjects(MigrateProjectsRequest request, UserDTO userDTO);

	/** Retag/backfill historical responses for an existing Project (dynamic projectId). */
	BackfillProjectIdsResponse backfillProjectIds(BackfillProjectIdsRequest request, UserDTO userDTO);
}
