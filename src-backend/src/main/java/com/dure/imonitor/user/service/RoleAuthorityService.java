package com.dure.imonitor.user.service;

import java.util.List;

import com.dure.imonitor.cms.pojo.CmsRoleSpecificFilters;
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

public interface RoleAuthorityService {

	MasterCommunityComponentDTO getComponentList(GetComponentListRequest getComponentListRequest, UserDTO userDTO);

	MasterCommunityRoleDTO addRole(MasterCommunityRoleDTO masterCommunityRoleDTO, UserDTO userDTO);

	GetRoleDetailsResponse getRoleDetails(GetRoleDetailsRequest getRoleDetailsRequest, UserDTO userDTO);

	MasterCommunityRoleDTO updateRole(MasterCommunityRoleDTO masterCommunityRoleDTO, UserDTO userDTO);

	List<GetRoleListResponse> getCommunitywiseRoleList(GetRoleListRequest getRoleListRequest, UserDTO userDTO);

	GetRoleDetailsResponse getComponentWiseRoleDetails(GetRoleDetailsRequest getRoleDetailsRequest, UserDTO userDTO);

	String updateComponent(UpdateComponentRequest updateComponentRequest, UserDTO userDTO);

	String deleteComponent(DeleteComponentRequest deleteComponentRequest, UserDTO userDTO);

	String addComponent(AddRoleComponentRequest addRoleComponentRequest, UserDTO userDTO);

	String changeComponentSequence(ChangeComponentSequenceRequest changeComponentSequenceRequest, UserDTO userDTO);

	GetAdminRegRolesResponse getAdminRegistrationRoles(GetAdminRegRolesRequest getAdminRegRolesRequest,
			UserDTO userDTO);

	CmsRoleSpecificFilters setCmsRoleSpecificFiltersData(Long roleId, String communityId);



}
