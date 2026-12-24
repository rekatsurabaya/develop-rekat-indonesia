package com.dure.imonitor.getconnected.controller;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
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
import com.dure.imonitor.getconnected.service.GetConnectedService;
import com.dure.imonitor.user.dto.UserDTO;
import com.mongodb.lang.NonNull;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;



@RestController
@RequestMapping("/v1.0/getConnected")
public class GetConnectedController {
	private static final Logger logger = LogManager.getLogger(GetConnectedController.class);
	
	//TODO: Need to uncomment once Token is Generated
		/*@Autowired
		private TokenManager tokenManager;*/

	    @Autowired
	    private GetConnectedService getConnectedService;

	    @PostMapping("/addForumChatGroup")
	    public ResponseDTO<String> addForumChatGroup(//@RequestHeader(value = "accessToken") String accessToken,
	                                             @RequestBody @Valid AddForumChatGroupRequest addForumChatGroupRequest,
	                                             HttpServletResponse httpServletResponse) {

	        logger.info("GetConnectedController - Inside addForumChatGroup method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.addForumChatGroup(addForumChatGroupRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.ADD_FORUM_CHAT_GROUP);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	    
	    @PutMapping("/updateForumChatGroup")
	    public ResponseDTO<String> updateForumChatGroup(//@RequestHeader(value = "accessToken") String accessToken,
	                                             @RequestBody @Valid UpdateForumChatGroupRequest updateForumChatGroupRequest,
	                                             HttpServletResponse httpServletResponse) {

	        logger.info("GetConnectedController - Inside updateForumChatGroup method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.updateForumChatGroup(updateForumChatGroupRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.UPDATE_FORUM_CHAT_GROUP);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	    
	    @PostMapping("/getForumChatGroupByCommunityId")
		public ResponseDTO<List<GetForumChatGroupByCommunityIdResponse>> getForumChatGroupByCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid GetForumChatGroupByCommunityIdRequest getForumChatGroupByCommunityIdRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("GetConnectedController - Inside getForumChatGroupByCommunityId method");

			ResponseDTO<List<GetForumChatGroupByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetForumChatGroupByCommunityIdResponse>>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(getConnectedService.getForumChatGroupByCommunityId(getForumChatGroupByCommunityIdRequest, userDTO));
				responseDTO.setMessage(DashboardMessages.MSG_FORUM_CHAT_BY_COMMUNITY_ID);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	    
	    
	    @PostMapping("/getForumChatGroupUsersByForumChatId")
		public ResponseDTO<GetForumChatGroupUsersByForumChatIdResponse> getForumChatGroupUsersByForumChatId( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid GetForumChatGroupByForumChatIdRequest getForumChatGroupByForumChatIdRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("GetConnectedController - Inside getForumChatGroupUsersByForumChatId method");

			ResponseDTO<GetForumChatGroupUsersByForumChatIdResponse> responseDTO = new ResponseDTO<GetForumChatGroupUsersByForumChatIdResponse>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(getConnectedService.getForumChatGroupUsersByForumChatId(getForumChatGroupByForumChatIdRequest, userDTO));
				responseDTO.setMessage(DashboardMessages.MSG_FORUM_CHAT_USER_BY_COMMUNITY_ID);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	    
	    
	    @PostMapping("/addIconByCommunityId")
	    public ResponseDTO<String> addIconByCommunityId(//@RequestHeader(value = "accessToken") String accessToken,
	                                             @RequestBody @Valid AddIconByCommunityRequest addIconByCommunityRequest,
	                                             HttpServletResponse httpServletResponse) {

	        logger.info("GetConnectedController - Inside addIconByCommunityId method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.addIconByCommunityId(addIconByCommunityRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.ADD_ICONS);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	    
	    @PutMapping("/updateIconByCommunity")
	    public ResponseDTO<String> updateIconByCommunity(//@RequestHeader(value = "accessToken") String accessToken,
	                                             @RequestBody @Valid UpdateIconByCommunityRequest updateIconByCommunityRequest,
	                                             HttpServletResponse httpServletResponse) {

	        logger.info("GetConnectedController - Inside updateIconByCommunity method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.updateIconByCommunityId(updateIconByCommunityRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.UPDATE_ICONS);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	    
	    @PostMapping("/getIconByCommunityId")
		public ResponseDTO<List<GetIconByCommunityIdResponse>> getIconByCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid GetIconByCommunityIdRequest getIconByCommunityIdRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("GetConnectedController - Inside getIconByCommunityId method");

			ResponseDTO<List<GetIconByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetIconByCommunityIdResponse>>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(getConnectedService.getIconByCommunityId(getIconByCommunityIdRequest, userDTO));
				responseDTO.setMessage(DashboardMessages.MSG_ICONS_BY_COMMUNITY_ID);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	    
	    @PostMapping("/addAppPagesByCommunityId")
	    public ResponseDTO<String> addAppPagesByCommunityId(//@RequestHeader(value = "accessToken") String accessToken,
	                                             @RequestBody @Valid AddAppPagesByCommunityRequest addAppPagesByCommunityRequest,
	                                             HttpServletResponse httpServletResponse) {

	        logger.info("GetConnectedController - Inside addAppPagesByCommunityId method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.addAppPagesByCommunityId(addAppPagesByCommunityRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.ADD_APP_PAGES);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	    
	    @PutMapping("/updateAppPagesByCommunityId")
	    public ResponseDTO<String> updateAppPagesByCommunityId(//@RequestHeader(value = "accessToken") String accessToken,
	                                             @RequestBody @Valid UpdateAppPagesByCommunityRequest updateAppPagesByCommunityRequest,
	                                             HttpServletResponse httpServletResponse) {

	        logger.info("GetConnectedController - Inside updateAppPagesByCommunityId method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.updateAppPagesByCommunityId(updateAppPagesByCommunityRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.UPDATE_APP_PAGES);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	    
	    @PostMapping("/getAppPagesByCommunityId")
		public ResponseDTO<List<GetAppPagesByCommunityIdResponse>> getAppPagesByCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid GetAppPagesByCommunityIdRequest getAppPagesByCommunityIdRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("GetConnectedController - Inside getAppPagesByCommunityId method");

			ResponseDTO<List<GetAppPagesByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetAppPagesByCommunityIdResponse>>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(getConnectedService.getAppPagesByCommunityId(getAppPagesByCommunityIdRequest, userDTO));
				responseDTO.setMessage(DashboardMessages.MSG_APP_PAGES_COMMUNITY_ID);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	    
	    
	    @PostMapping("/addAvatarByCommunityId")
	    public ResponseDTO<String> addAvatarByCommunityId(//@RequestHeader(value = "accessToken") String accessToken,
	                                             @RequestBody @Valid AddAvatarByCommunityIdRequest addAvatarByCommunityIdRequest,
	                                             HttpServletResponse httpServletResponse) {

	        logger.info("GetConnectedController - Inside addAvatarByCommunityId method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.addAvatarByCommunityId(addAvatarByCommunityIdRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.ADD_AVATAR);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	    
	    @PutMapping("/updateAvatarByCommunityId")
	    public ResponseDTO<String> updateAvatarByCommunityId(//@RequestHeader(value = "accessToken") String accessToken,
	                                             @RequestBody @Valid UpdateAvatarByCommunityRequest updateAvatarByCommunityRequest,
	                                             HttpServletResponse httpServletResponse) {

	        logger.info("GetConnectedController - Inside updateAvatarByCommunityId method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.updateAvatarByCommunityId(updateAvatarByCommunityRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.UPDATE_AVATAR);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	    
	    @PostMapping("/getAvatarByCommunityId")
		public ResponseDTO<List<GetAvatarByCommunityIdResponse>> getAvatarByCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid GetAvatarByCommunityIdRequest getAvatarByCommunityIdRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("GetConnectedController - Inside getAvatarByCommunityId method");

			ResponseDTO<List<GetAvatarByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetAvatarByCommunityIdResponse>>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(getConnectedService.getAvatarByCommunityId(getAvatarByCommunityIdRequest, userDTO));
				responseDTO.setMessage(DashboardMessages.MSG_AVATAR_BY_COMMUNITY_ID);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	    
	    @PostMapping("/getUsersForForumChatByCommunityId")
		public ResponseDTO<List<GetUsersForForumChatByCommunityIdResponse>> getUsersForForumChatByCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid GetUsersForForumChatByCommunityIdRequest getUsersForForumChatByCommunityIdRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("GetConnectedController - Inside getUsersForForumChatByCommunityId method");

			ResponseDTO<List<GetUsersForForumChatByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetUsersForForumChatByCommunityIdResponse>>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(getConnectedService.getUsersForForumChatByCommunityId(getUsersForForumChatByCommunityIdRequest, userDTO));
				responseDTO.setMessage(DashboardMessages.MSG_FORUM_CHAT_USER_BY_COMMUNITY_ID);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	    
	    
	    @PostMapping("/getAuditingLogsUsingCommunityId")
		public ResponseDTO<GetAuditingLogsUsingCommunityIdResponse> getAuditingLogsUsingCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid GetAuditingLogsUsingCommunityIdRequest getAuditingLogsUsingCommunityIdRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("GetConnectedController - Inside getAuditingLogsUsingCommunityId method");

			ResponseDTO<GetAuditingLogsUsingCommunityIdResponse> responseDTO = new ResponseDTO<GetAuditingLogsUsingCommunityIdResponse>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(getConnectedService.getAuditingLogsUsingCommunityId(getAuditingLogsUsingCommunityIdRequest, userDTO));
				responseDTO.setMessage(DashboardMessages.MSG_GET_AUDITING_LOGS);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	    
	    
	    @PostMapping("/cloneForumGroupDataUsingCommunityId")
	  	public ResponseDTO<String> cloneForumGroupDataUsingCommunityId(
	  																						   @RequestBody @Valid CloneForumGroupDataUsingCommunityIdRequest cloneForumGroupDataUsingCommunityIdRequest,
	  																						   HttpServletResponse httpServletResponse) {

	  		logger.info("GetConnectedController - Inside cloneForumGroupDataUsingCommunityId method");

	  		ResponseDTO<String> responseDTO = new ResponseDTO <String> ();
	  		int httpStatusCode;

	  		
	  		UserDTO userDTO = new UserDTO(); 

	  		if(Objects.nonNull(userDTO)) {

	  			responseDTO.setData(getConnectedService.cloneForumGroupDataUsingCommunityId(cloneForumGroupDataUsingCommunityIdRequest, userDTO));
	  			responseDTO.setMessage(DashboardMessages.MSG_CLONE_GLOBAL_DATA);
	  			httpStatusCode = HttpStatus.OK.value();

	  		} else {
	  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	  		}

	  		httpServletResponse.setStatus(httpStatusCode);
	  		responseDTO.setStatus(httpStatusCode);

	  		return responseDTO;
	  	}
	    
	    
	    @PostMapping("/cloneAvatarDataUsingCommunityId")
	  	public ResponseDTO<String> cloneAvatarDataUsingCommunityId(
	  																						   @RequestBody @Valid CloneAvatarDataUsingCommunityIdRequest cloneAvatarDataUsingCommunityIdRequest,
	  																						   HttpServletResponse httpServletResponse) {

	  		logger.info("GetConnectedController - Inside cloneAvatarDataUsingCommunityId method");

	  		ResponseDTO<String> responseDTO = new ResponseDTO <String> ();
	  		int httpStatusCode;

	  		
	  		UserDTO userDTO = new UserDTO(); 

	  		if(Objects.nonNull(userDTO)) {

	  			responseDTO.setData(getConnectedService.cloneAvatarDataUsingCommunityId(cloneAvatarDataUsingCommunityIdRequest, userDTO));
	  			responseDTO.setMessage(DashboardMessages.MSG_CLONE_GLOBAL_DATA);
	  			httpStatusCode = HttpStatus.OK.value();

	  		} else {
	  			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	  			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	  		}

	  		httpServletResponse.setStatus(httpStatusCode);
	  		responseDTO.setStatus(httpStatusCode);

	  		return responseDTO;
	  	}
	    
	    
	    
	    /// AZURE CHANGES SAVE BLOB FILE
	    
	    @PostMapping(value="/uploadBlobFile", consumes = {"multipart/form-data"})
		public ResponseDTO<UploadBlobFileResponse> uploadBlobFile(@RequestParam MultipartFile[] file,
																		HttpServletResponse httpServletResponse) throws Exception {
			logger.info("GetConnectedController - Inside uploadBlobFile method");

			ResponseDTO<UploadBlobFileResponse> responseDTO = new ResponseDTO<UploadBlobFileResponse>();
			int httpStatusCode;

			
			UserDTO userDTO = new UserDTO();

			if (Objects.nonNull(userDTO)) {
				
				responseDTO.setData(getConnectedService.uploadBlobFile(file));
				responseDTO.setMessage(DashboardMessages.MSG_FILE_UPLOAD);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	    
	    @PostMapping("/disableModeratorForAllForums")
		public ResponseDTO<String> disableModeratorForAllForumsByCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid GetForumChatGroupByCommunityIdRequest getForumChatGroupByCommunityIdRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("GetConnectedController - Inside disableModeratorForAllForumsByCommunityId method");

			ResponseDTO<String> responseDTO = new ResponseDTO<String>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(getConnectedService.disableModeratorForAllForumsByCommunityId(getForumChatGroupByCommunityIdRequest, userDTO));
				responseDTO.setMessage(DashboardMessages.DISABLE_MODERATOR_FORALL_FORUMS);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	    

	    
	/*
	 * @PostMapping("/retrieveBlobFile") public ResponseDTO<String>
	 * retrieveBlobFile(
	 * 
	 * @RequestBody @Valid RetrieveBlobFileRequest retrieveBlobFileRequest,
	 * HttpServletResponse httpServletResponse) {
	 * 
	 * logger.info("GetConnectedController - Inside Retrieve Blob File method");
	 * 
	 * ResponseDTO<String> responseDTO = new ResponseDTO <String> (); int
	 * httpStatusCode;
	 * 
	 * 
	 * UserDTO userDTO = new UserDTO();
	 * 
	 * if(Objects.nonNull(userDTO)) {
	 * 
	 * responseDTO.setData(getConnectedService.retrieveBlobFile(
	 * retrieveBlobFileRequest, userDTO));
	 * responseDTO.setMessage(DashboardMessages.MSG_RETRIEVE_FILE); httpStatusCode =
	 * HttpStatus.OK.value();
	 * 
	 * } else { httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	 * responseDTO.setMessage(ErrorMessages.UNAUTHORIZED); }
	 * 
	 * httpServletResponse.setStatus(httpStatusCode);
	 * responseDTO.setStatus(httpStatusCode);
	 * 
	 * return responseDTO; }
	 */
	    
	    
	    @PostMapping("/retrieveFilesFromAzure")
	    public List<String> blobitemst() {
	        return getConnectedService.listFiles();
	    }
	    
	    
	/*
	 * @PostMapping("/deleteBlobFile") public ResponseDTO<String> deleteBlobFile(
	 * 
	 * @RequestBody @Valid DeleteBlobFileRequest deleteBlobFileRequest,
	 * HttpServletResponse httpServletResponse) {
	 * 
	 * logger.info("GetConnectedController - Inside Delete Blob File method");
	 * 
	 * ResponseDTO<String> responseDTO = new ResponseDTO <String> (); int
	 * httpStatusCode;
	 * 
	 * 
	 * UserDTO userDTO = new UserDTO();
	 * 
	 * if(Objects.nonNull(userDTO)) {
	 * 
	 * responseDTO.setData(getConnectedService.deleteBlobFile(deleteBlobFileRequest,
	 * userDTO)); responseDTO.setMessage(DashboardMessages.MSG_DELETE_FILE);
	 * httpStatusCode = HttpStatus.OK.value();
	 * 
	 * } else { httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	 * responseDTO.setMessage(ErrorMessages.UNAUTHORIZED); }
	 * 
	 * httpServletResponse.setStatus(httpStatusCode);
	 * responseDTO.setStatus(httpStatusCode);
	 * 
	 * return responseDTO; }
	 */
	    
	    @PostMapping("/getUsersForForumGroupByCommunityId")
		public ResponseDTO<List<GetUsersForForumGroupByCommunityIdResponse>> getUsersForForumGroupByCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid GetUsersForForumGroupByCommunityIdRequest getUsersForForumGroupByCommunityIdRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getUsersForForumGroupByCommunityId method");

			ResponseDTO<List<GetUsersForForumGroupByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetUsersForForumGroupByCommunityIdResponse>>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(getConnectedService.getUsersForForumGroupByCommunityId(getUsersForForumGroupByCommunityIdRequest, userDTO));
				responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
				httpStatusCode = HttpStatus.OK.value();
	      } else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	    @PostMapping("/getModeratorCount")
	    public ResponseDTO<GetModeratorCountResponse> getModeratorCount(@RequestBody GetModeratorCountRequest getModeratorCountRequest,
	                                                                          HttpServletResponse httpServletResponse) {

	        logger.info("GetInvolvedController - Inside getOptionLabelList method");

	        ResponseDTO<GetModeratorCountResponse> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.getModeratorCount(getModeratorCountRequest, userDTO));
	            responseDTO.setMessage(AppMessages.MSG_GET_QUESTIONS_BY_SERVICE_ID);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }

	    @PostMapping("/addLiveChatDetails")
	    public ResponseDTO<String> addLiveChatDetails(//@RequestHeader(value = "accessToken") String accessToken,
	                                             @RequestBody AddLiveChatDetailsRequest addLiveChatDetailsRequest,
	                                             HttpServletResponse httpServletResponse) {

	        logger.info("GetConnectedController - Inside addLiveChatDetails method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.addLiveChatDetails(addLiveChatDetailsRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.ADD_ICONS);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	    
	    
	    @PostMapping("/getLiveChatDetails")
	    public ResponseDTO<List<LiveChatDetails>> getLiveChatDetails(@RequestBody GetLiveChatDetailsRequest getLiveChatDetailsRequest,
	                                                                          HttpServletResponse httpServletResponse) {

	        logger.info("GetInvolvedController - Inside getOptionLabelList method");

	        ResponseDTO<List<LiveChatDetails>> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.getLiveChatDetails(getLiveChatDetailsRequest, userDTO));
	            responseDTO.setMessage(AppMessages.MSG_GET_QUESTIONS_BY_SERVICE_ID);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	    
	    
	    @PostMapping("/chatSessionAssignment")
	    public ResponseDTO<String> chatSessionAssignment(@RequestBody @NonNull ChatSessionAssignmentRequest chatSessionAssignmentRequest,
	                                                                          HttpServletResponse httpServletResponse) {

	        logger.info("GetInvolvedController - Inside chatSessionAssignment method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.chatSessionAssignment(chatSessionAssignmentRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.MSG_LIVECHAT_ASSIGNED);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	    
	    @PostMapping("/chatSessionClose")
	    public ResponseDTO<String> chatSessionClose(@RequestBody @NonNull chatSessionCloseRequest chatSessionCloseRequest,
	                                                                          HttpServletResponse httpServletResponse) {

	        logger.info("GetInvolvedController - Inside chatSessionCloseList method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.chatSessionClose(chatSessionCloseRequest, userDTO));
	            responseDTO.setMessage(DashboardMessages.MSG_LIVECHAT_CLOSED);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	    
	    @PostMapping("/reportUserForCommunity")
	    public ResponseDTO<String> reportUserForCommunity(@RequestBody ReportUserForCommunityRequest reportUserForCommunitRequest,
	                                                                          HttpServletResponse httpServletResponse) {

	        logger.info("GetInvolvedController - Inside chatSessionCloseList method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.reportUserForCommunity(reportUserForCommunitRequest, userDTO));
	            responseDTO.setMessage("User reported successfully");
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }

	    @PostMapping("/updatePinById")
	    public ResponseDTO<String> updatePinById(@RequestBody UpdatePinForumChatRequest updatePinForumChatRequest,
	                                                                          HttpServletResponse httpServletResponse) {

	        logger.info("GetInvolvedController - Inside updatePinById method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(getConnectedService.updatePinById(updatePinForumChatRequest, userDTO));
	            responseDTO.setMessage("");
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