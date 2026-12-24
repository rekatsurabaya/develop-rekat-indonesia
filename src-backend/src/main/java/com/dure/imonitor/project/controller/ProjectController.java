package com.dure.imonitor.project.controller;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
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
import com.dure.imonitor.project.service.ProjectService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1.0/projects")
public class ProjectController {

	private static final Logger logger = LogManager.getLogger(ProjectController.class);

	@Autowired
	private ProjectService projectService;

	@PostMapping("/addProject")
	public ResponseDTO<ProjectDetailResponse> addProject(@RequestBody @Valid AddProjectRequest request,
			HttpServletResponse httpServletResponse) {
		logger.info("ProjectController - addProject");
		ResponseDTO<ProjectDetailResponse> responseDTO = new ResponseDTO<>();
		UserDTO userDTO = new UserDTO();
		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(projectService.addProject(request, userDTO));
			responseDTO.setMessage("Project created successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		return responseDTO;
	}

	@PostMapping("/getProjects")
	public ResponseDTO<List<ProjectSummaryResponse>> getProjects(@RequestBody @Valid GetProjectsRequest request,
			HttpServletResponse httpServletResponse) {
		logger.info("ProjectController - getProjects");
		ResponseDTO<List<ProjectSummaryResponse>> responseDTO = new ResponseDTO<>();
		UserDTO userDTO = new UserDTO();
		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			List<ProjectSummaryResponse> data = projectService.getProjects(request, userDTO);
			responseDTO.setData(data);
			responseDTO.setDataSize(projectService.getProjectsCount(request));
			responseDTO.setMessage("Projects fetched successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		return responseDTO;
	}

	@PostMapping("/getProjectById")
	public ResponseDTO<ProjectDetailResponse> getProjectById(@RequestBody @Valid GetProjectByIdRequest request,
			HttpServletResponse httpServletResponse) {
		logger.info("ProjectController - getProjectById");
		ResponseDTO<ProjectDetailResponse> responseDTO = new ResponseDTO<>();
		UserDTO userDTO = new UserDTO();
		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(projectService.getProjectById(request, userDTO));
			responseDTO.setMessage("Project fetched successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		return responseDTO;
	}

	@PostMapping("/updateProject")
	public ResponseDTO<UpdateProjectResponse> updateProject(@RequestBody @Valid UpdateProjectRequest request,
			HttpServletResponse httpServletResponse) {
		logger.info("ProjectController - updateProject");
		ResponseDTO<UpdateProjectResponse> responseDTO = new ResponseDTO<>();
		UserDTO userDTO = new UserDTO();
		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(projectService.updateProject(request, userDTO));
			responseDTO.setMessage("Project updated successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		return responseDTO;
	}

	@PostMapping("/archiveProject")
	public ResponseDTO<ProjectDetailResponse> archiveProject(@RequestBody @Valid ArchiveProjectRequest request,
			HttpServletResponse httpServletResponse) {
		logger.info("ProjectController - archiveProject");
		ResponseDTO<ProjectDetailResponse> responseDTO = new ResponseDTO<>();
		UserDTO userDTO = new UserDTO();
		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(projectService.archiveProject(request, userDTO));
			responseDTO.setMessage(Boolean.TRUE.equals(request.getIsArchived()) ? "Project archived successfully"
					: "Project restored successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		return responseDTO;
	}

	@PostMapping("/deleteProject")
	public ResponseDTO<String> deleteProject(@RequestBody @Valid DeleteProjectRequest request,
			HttpServletResponse httpServletResponse) {
		logger.info("ProjectController - deleteProject");
		ResponseDTO<String> responseDTO = new ResponseDTO<>();
		UserDTO userDTO = new UserDTO();
		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(projectService.deleteProject(request, userDTO));
			responseDTO.setMessage("Project deleted successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		return responseDTO;
	}

	@PostMapping("/getNextProjectCode")
	public ResponseDTO<Map<String, String>> getNextProjectCode(@RequestBody @Valid GetNextProjectCodeRequest request,
			HttpServletResponse httpServletResponse) {
		logger.info("ProjectController - getNextProjectCode");
		ResponseDTO<Map<String, String>> responseDTO = new ResponseDTO<>();
		UserDTO userDTO = new UserDTO();
		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(projectService.getNextProjectCode(request, userDTO));
			responseDTO.setMessage("Next project code generated");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		return responseDTO;
	}

	@PostMapping("/getProjectScopeSummary")
	public ResponseDTO<ProjectScopeSummaryResponse> getProjectScopeSummary(
			@RequestBody @Valid GetProjectScopeSummaryRequest request, HttpServletResponse httpServletResponse) {
		logger.info("ProjectController - getProjectScopeSummary");
		ResponseDTO<ProjectScopeSummaryResponse> responseDTO = new ResponseDTO<>();
		UserDTO userDTO = new UserDTO();
		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(projectService.getProjectScopeSummary(request, userDTO));
			responseDTO.setMessage("Project scope summary fetched");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		return responseDTO;
	}

	@PostMapping("/getAssignableItems")
	public ResponseDTO<AssignableItemsResponse> getAssignableItems(
			@RequestBody @Valid GetAssignableItemsRequest request, HttpServletResponse httpServletResponse) {
		logger.info("ProjectController - getAssignableItems");
		ResponseDTO<AssignableItemsResponse> responseDTO = new ResponseDTO<>();
		UserDTO userDTO = new UserDTO();
		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(projectService.getAssignableItems(request, userDTO));
			responseDTO.setMessage("Assignable items fetched");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		return responseDTO;
	}

	@PostMapping("/migrateProjects")
	public ResponseDTO<MigrateProjectsResponse> migrateProjects(@RequestBody MigrateProjectsRequest request,
			HttpServletResponse httpServletResponse) {
		logger.info("ProjectController - migrateProjects");
		ResponseDTO<MigrateProjectsResponse> responseDTO = new ResponseDTO<>();
		UserDTO userDTO = new UserDTO();
		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			if (request == null) {
				request = new MigrateProjectsRequest();
			}
			responseDTO.setData(projectService.migrateProjects(request, userDTO));
			responseDTO.setMessage("Project migration completed");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		return responseDTO;
	}

	@PostMapping("/backfillProjectIds")
	public ResponseDTO<BackfillProjectIdsResponse> backfillProjectIds(
			@RequestBody @Valid BackfillProjectIdsRequest request, HttpServletResponse httpServletResponse) {
		logger.info("ProjectController - backfillProjectIds");
		ResponseDTO<BackfillProjectIdsResponse> responseDTO = new ResponseDTO<>();
		UserDTO userDTO = new UserDTO();
		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(projectService.backfillProjectIds(request, userDTO));
			responseDTO.setMessage("Project backfill completed");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		return responseDTO;
	}
}
