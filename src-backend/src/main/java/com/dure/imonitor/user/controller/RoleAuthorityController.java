package com.dure.imonitor.user.controller;

import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.user.dto.MasterCommunityComponentDTO;
import com.dure.imonitor.user.dto.MasterCommunityRoleDTO;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.request.AddRoleComponentRequest;
import com.dure.imonitor.user.request.ChangeComponentSequenceRequest;
import com.dure.imonitor.user.request.DeleteComponentRequest;
import com.dure.imonitor.user.request.GetAdminRegRolesRequest;
import com.dure.imonitor.user.request.GetComponentListRequest;
import com.dure.imonitor.user.request.GetRoleDetailsRequest;
import com.dure.imonitor.user.request.GetRoleListRequest;
import com.dure.imonitor.user.request.UpdateComponentRequest;
import com.dure.imonitor.user.response.GetAdminRegRolesResponse;
import com.dure.imonitor.user.response.GetRoleDetailsResponse;
import com.dure.imonitor.user.response.GetRoleListResponse;
import com.dure.imonitor.user.service.RoleAuthorityService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/v1.0/roleAuth")
public class RoleAuthorityController {

	private static final Logger logger = LogManager.getLogger(RoleAuthorityController.class);
	
	@Autowired
	RoleAuthorityService roleAuthorityService;
	
	@PostMapping("/getComponentList")
	public ResponseDTO<MasterCommunityComponentDTO> getComponentList( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody  GetComponentListRequest getComponentListRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("RoleAuthorityController - Inside getComponentList method");

		ResponseDTO<MasterCommunityComponentDTO> responseDTO = new ResponseDTO<MasterCommunityComponentDTO>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated //tokenManager.getUser(accessToken);
		UserDTO userDTO = new UserDTO(); 

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(roleAuthorityService.getComponentList(getComponentListRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_COMPONENT_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}


	@PostMapping("/addRole")
	public ResponseDTO<MasterCommunityRoleDTO> addRole( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody  MasterCommunityRoleDTO masterCommunityRoleDTO,
																						   HttpServletResponse httpServletResponse) {

		logger.info("RoleAuthorityController - Inside addRole method");

		ResponseDTO<MasterCommunityRoleDTO> responseDTO = new ResponseDTO<MasterCommunityRoleDTO>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated //tokenManager.getUser(accessToken);
		UserDTO userDTO = new UserDTO(); 

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(roleAuthorityService.addRole(masterCommunityRoleDTO,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_ADD_ROLE);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PutMapping("/updateRole")
	public ResponseDTO<MasterCommunityRoleDTO> updateRole( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody  MasterCommunityRoleDTO masterCommunityRoleDTO,
																						   HttpServletResponse httpServletResponse) {

		logger.info("RoleAuthorityController - Inside updateRole method");

		ResponseDTO<MasterCommunityRoleDTO> responseDTO = new ResponseDTO<MasterCommunityRoleDTO>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated //tokenManager.getUser(accessToken);
		UserDTO userDTO = new UserDTO(); 

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(roleAuthorityService.updateRole(masterCommunityRoleDTO,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_UPDATE_ROLE);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getRoleDetails")
	public ResponseDTO<GetRoleDetailsResponse> getRoleDetails( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody  GetRoleDetailsRequest getRoleDetailsRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("RoleAuthorityController - Inside getRoleDetails method");

		ResponseDTO<GetRoleDetailsResponse> responseDTO = new ResponseDTO<GetRoleDetailsResponse>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated //tokenManager.getUser(accessToken);
		UserDTO userDTO = new UserDTO(); 

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(roleAuthorityService.getRoleDetails(getRoleDetailsRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_ROLE_DETAILS);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getCommunitywiseRoleList")
	public ResponseDTO<List<GetRoleListResponse>> getCommunitywiseRoleList( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody  GetRoleListRequest getRoleListRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("RoleAuthorityController - Inside getCommunitywiseRoleList method");

		ResponseDTO<List<GetRoleListResponse>> responseDTO = new ResponseDTO<List<GetRoleListResponse>>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated //tokenManager.getUser(accessToken);
		UserDTO userDTO = new UserDTO(); 

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(roleAuthorityService.getCommunitywiseRoleList(getRoleListRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_ROLE_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getComponentWiseRoleDetails")
	public ResponseDTO<GetRoleDetailsResponse> getComponentWiseRoleDetails( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody  GetRoleDetailsRequest getRoleDetailsRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("RoleAuthorityController - Inside getComponentWiseRoleDetails method");

		ResponseDTO<GetRoleDetailsResponse> responseDTO = new ResponseDTO<GetRoleDetailsResponse>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated //tokenManager.getUser(accessToken);
		UserDTO userDTO = new UserDTO(); 

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(roleAuthorityService.getComponentWiseRoleDetails(getRoleDetailsRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_ROLE_DETAILS);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PutMapping("/updateComponent")
	public ResponseDTO<String> updateComponent( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody  UpdateComponentRequest updateComponentRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("RoleAuthorityController - Inside updateComponent method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated //tokenManager.getUser(accessToken);
		UserDTO userDTO = new UserDTO(); 

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(roleAuthorityService.updateComponent(updateComponentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_COMPONENT_UPDATE);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
		
	

	@PostMapping("/deleteComponent")
	public ResponseDTO<String> deleteComponent( //@RequestHeader(value = "accessToken") String accessToken,
			@RequestBody DeleteComponentRequest deleteComponentRequest,HttpServletResponse httpServletResponse) {


		logger.info("RoleAuthorityController - Inside deleteComponent method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated //tokenManager.getUser(accessToken);
		UserDTO userDTO = new UserDTO(); 

		if(Objects.nonNull(userDTO)) {


			responseDTO.setData(roleAuthorityService.deleteComponent(deleteComponentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_COMPONENT_DELETE);

			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	@PostMapping("/addComponent")
	public ResponseDTO<String> addComponent( //@RequestHeader(value = "accessToken") String accessToken,
			@RequestBody AddRoleComponentRequest addRoleComponentRequest,HttpServletResponse httpServletResponse) {

		logger.info("RoleAuthorityController - Inside addComponent method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated //tokenManager.getUser(accessToken);
		UserDTO userDTO = new UserDTO(); 

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(roleAuthorityService.addComponent(addRoleComponentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_COMPONENT_ADD);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/changeComponentSequence")
	public ResponseDTO<String> changeComponentSequence( //@RequestHeader(value = "accessToken") String accessToken,
			@RequestBody ChangeComponentSequenceRequest changeComponentSequenceRequest,HttpServletResponse httpServletResponse) {

		logger.info("RoleAuthorityController - Inside changeComponentSequence method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated //tokenManager.getUser(accessToken);
		UserDTO userDTO = new UserDTO(); 

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(roleAuthorityService.changeComponentSequence(changeComponentSequenceRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_COMPONENT_SEQUENCE_CHANGE);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	

	
	
	@PostMapping("/getAdminRegistrationRoles")
	public ResponseDTO<GetAdminRegRolesResponse> getAdminRegistrationRoles(
			@RequestBody GetAdminRegRolesRequest getAdminRegRolesRequest, HttpServletResponse httpServletResponse) {

		logger.info("RoleAuthorityController - Inside getAdminRegistrationRoles method");

		ResponseDTO<GetAdminRegRolesResponse> responseDTO = new ResponseDTO<GetAdminRegRolesResponse>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(roleAuthorityService.getAdminRegistrationRoles(getAdminRegRolesRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_ROLE_DETAILS);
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