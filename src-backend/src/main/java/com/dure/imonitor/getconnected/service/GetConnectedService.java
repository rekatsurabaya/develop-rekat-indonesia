package com.dure.imonitor.getconnected.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.getconnected.model.LiveChatDetails;
import com.dure.imonitor.getconnected.request.AddAppPagesByCommunityRequest;
import com.dure.imonitor.getconnected.request.AddAvatarByCommunityIdRequest;
import com.dure.imonitor.getconnected.request.AddForumChatGroupRequest;
import com.dure.imonitor.getconnected.request.AddIconByCommunityRequest;
import com.dure.imonitor.getconnected.request.AddLiveChatDetailsRequest;
import com.dure.imonitor.getconnected.request.ChatSessionAssignmentRequest;
import com.dure.imonitor.getconnected.request.CloneAvatarDataUsingCommunityIdRequest;
import com.dure.imonitor.getconnected.request.CloneForumGroupDataUsingCommunityIdRequest;
import com.dure.imonitor.getconnected.request.GetAppPagesByCommunityIdRequest;
import com.dure.imonitor.getconnected.request.GetAuditingLogsUsingCommunityIdRequest;
import com.dure.imonitor.getconnected.request.GetAvatarByCommunityIdRequest;
import com.dure.imonitor.getconnected.request.GetForumChatGroupByCommunityIdRequest;
import com.dure.imonitor.getconnected.request.GetForumChatGroupByForumChatIdRequest;
import com.dure.imonitor.getconnected.request.GetIconByCommunityIdRequest;
import com.dure.imonitor.getconnected.request.GetLiveChatDetailsRequest;
import com.dure.imonitor.getconnected.request.GetModeratorCountRequest;
import com.dure.imonitor.getconnected.request.GetUsersForForumChatByCommunityIdRequest;
import com.dure.imonitor.getconnected.request.GetUsersForForumGroupByCommunityIdRequest;
import com.dure.imonitor.getconnected.request.ReportUserForCommunityRequest;
import com.dure.imonitor.getconnected.request.UpdateAppPagesByCommunityRequest;
import com.dure.imonitor.getconnected.request.UpdateAvatarByCommunityRequest;
import com.dure.imonitor.getconnected.request.UpdateForumChatGroupRequest;
import com.dure.imonitor.getconnected.request.UpdateIconByCommunityRequest;
import com.dure.imonitor.getconnected.request.UpdatePinForumChatRequest;
import com.dure.imonitor.getconnected.request.chatSessionCloseRequest;
import com.dure.imonitor.getconnected.response.GetAppPagesByCommunityIdResponse;
import com.dure.imonitor.getconnected.response.GetAuditingLogsUsingCommunityIdResponse;
import com.dure.imonitor.getconnected.response.GetAvatarByCommunityIdResponse;
import com.dure.imonitor.getconnected.response.GetForumChatGroupByCommunityIdResponse;
import com.dure.imonitor.getconnected.response.GetForumChatGroupUsersByForumChatIdResponse;
import com.dure.imonitor.getconnected.response.GetIconByCommunityIdResponse;
import com.dure.imonitor.getconnected.response.GetModeratorCountResponse;
import com.dure.imonitor.getconnected.response.GetUsersForForumChatByCommunityIdResponse;
import com.dure.imonitor.getconnected.response.GetUsersForForumGroupByCommunityIdResponse;
import com.dure.imonitor.getconnected.response.UploadBlobFileResponse;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.validation.Valid;

public interface GetConnectedService {

	String addForumChatGroup(AddForumChatGroupRequest addForumChatGroupRequest, UserDTO userDTO);

	String updateForumChatGroup(UpdateForumChatGroupRequest updateForumChatGroupRequest, UserDTO userDTO);

	List<GetForumChatGroupByCommunityIdResponse> getForumChatGroupByCommunityId(
			GetForumChatGroupByCommunityIdRequest getForumChatGroupByCommunityIdRequest, UserDTO userDTO);

	String addIconByCommunityId(AddIconByCommunityRequest addIconByCommunityRequest, UserDTO userDTO);

	String updateIconByCommunityId(UpdateIconByCommunityRequest updateIconByCommunityRequest, UserDTO userDTO);

	List<GetIconByCommunityIdResponse> getIconByCommunityId(
			GetIconByCommunityIdRequest getIconByCommunityIdRequest, UserDTO userDTO);

	String addAppPagesByCommunityId(AddAppPagesByCommunityRequest addAppPagesByCommunityRequest,
			UserDTO userDTO);

	String updateAppPagesByCommunityId(UpdateAppPagesByCommunityRequest updateAppPagesByCommunityRequest,
			UserDTO userDTO);

	List<GetAppPagesByCommunityIdResponse> getAppPagesByCommunityId(
			 GetAppPagesByCommunityIdRequest getAppPagesByCommunityIdRequest, UserDTO userDTO);

	String addAvatarByCommunityId(AddAvatarByCommunityIdRequest addAvatarByCommunityIdRequest, UserDTO userDTO);

	String updateAvatarByCommunityId(UpdateAvatarByCommunityRequest updateAvatarByCommunityRequest,
			UserDTO userDTO);

	List<GetAvatarByCommunityIdResponse> getAvatarByCommunityId(
			GetAvatarByCommunityIdRequest getAvatarByCommunityIdRequest, UserDTO userDTO);

	GetForumChatGroupUsersByForumChatIdResponse getForumChatGroupUsersByForumChatId(
			GetForumChatGroupByForumChatIdRequest getForumChatGroupByForumChatIdRequest, UserDTO userDTO);

	List<GetUsersForForumChatByCommunityIdResponse> getUsersForForumChatByCommunityId(
			GetUsersForForumChatByCommunityIdRequest getUsersForForumChatByCommunityIdRequest, UserDTO userDTO);

	GetAuditingLogsUsingCommunityIdResponse getAuditingLogsUsingCommunityId(
			GetAuditingLogsUsingCommunityIdRequest getAuditingLogsUsingCommunityIdRequest, UserDTO userDTO);

	String cloneForumGroupDataUsingCommunityId(@Valid CloneForumGroupDataUsingCommunityIdRequest cloneForumGroupDataUsingCommunityIdRequest,
			UserDTO userDTO);

	String cloneAvatarDataUsingCommunityId(@Valid CloneAvatarDataUsingCommunityIdRequest cloneAvatarDataUsingCommunityIdRequest, UserDTO userDTO);
	
	UploadBlobFileResponse uploadBlobFile(MultipartFile[] file);
	
//	String retrieveBlobFile(@Valid RetrieveBlobFileRequest retrieveBlobFileRequest, UserDTO userDTO);
//
//	String deleteBlobFile(@Valid DeleteBlobFileRequest deleteBlobFileRequest, UserDTO userDTO);

	List<String> listFiles();

	String disableModeratorForAllForumsByCommunityId(
			@Valid GetForumChatGroupByCommunityIdRequest getForumChatGroupByCommunityIdRequest, UserDTO userDTO);

	List<GetUsersForForumGroupByCommunityIdResponse> getUsersForForumGroupByCommunityId(
			@Valid GetUsersForForumGroupByCommunityIdRequest getUsersForForumGroupByCommunityIdRequest,
			UserDTO userDTO);

	GetModeratorCountResponse getModeratorCount(GetModeratorCountRequest getModeratorCountRequest, UserDTO userDTO);

	String addLiveChatDetails(AddLiveChatDetailsRequest addLiveChatDetailsRequest, UserDTO userDTO);

	List<LiveChatDetails> getLiveChatDetails(GetLiveChatDetailsRequest getLiveChatDetailsRequest, UserDTO userDTO);

	String chatSessionAssignment(ChatSessionAssignmentRequest chatSessionAssignmentRequest, UserDTO userDTO);

	String chatSessionClose(chatSessionCloseRequest chatSessionCloseRequest, UserDTO userDTO);

	String reportUserForCommunity(ReportUserForCommunityRequest reportUserForCommunitRequest, UserDTO userDTO);

	String updatePinById(UpdatePinForumChatRequest UpdatePinForumChat, UserDTO userDTO);

}
