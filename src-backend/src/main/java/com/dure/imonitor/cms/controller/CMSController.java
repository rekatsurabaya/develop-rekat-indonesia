package com.dure.imonitor.cms.controller;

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

import com.dure.imonitor.cms.request.ActiveContentRequest;
import com.dure.imonitor.cms.request.AddCommentToContentRequest;
import com.dure.imonitor.cms.request.AddContentFromDashboardRequest;
import com.dure.imonitor.cms.request.AddUpdatePinnedCmsDataRequest;
import com.dure.imonitor.cms.request.CMSNotificationsviaSocialMediaChannelsRequest;
import com.dure.imonitor.cms.request.ChangeSequenceForContentRequest;
import com.dure.imonitor.cms.request.CloneAdditionalContentsRequest;
import com.dure.imonitor.cms.request.CloneMultipleCommunityContentRequest;
import com.dure.imonitor.cms.request.ContentHierearchyRequest;
import com.dure.imonitor.cms.request.ContentSearchRequest;
import com.dure.imonitor.cms.request.CopyContentRequest;
import com.dure.imonitor.cms.request.DeleteCommentForComponentRequest;
import com.dure.imonitor.cms.request.DeleteContentRequest;
import com.dure.imonitor.cms.request.GetContentActionRequest;
import com.dure.imonitor.cms.request.GetContentForDashboardRequest;
import com.dure.imonitor.cms.request.GetContentLikeDataByUserIdRequest;
import com.dure.imonitor.cms.request.GetKnowledgableStatsRequest;
import com.dure.imonitor.cms.request.GetLatestContentRequest;
import com.dure.imonitor.cms.request.GetPinnedCmsDataRequest;
import com.dure.imonitor.cms.request.GetRoleWiseContentRequest;
import com.dure.imonitor.cms.request.GetStaticContentRequest;
import com.dure.imonitor.cms.request.LikeContentRequest;
import com.dure.imonitor.cms.request.SendNotificationForContentUpdateRequest;
import com.dure.imonitor.cms.request.UpdateContentRequest;
import com.dure.imonitor.cms.response.AddContentResponse;
import com.dure.imonitor.cms.response.CmsPinnedDataResponse;
import com.dure.imonitor.cms.response.ContentCountResponse;
import com.dure.imonitor.cms.response.ContentHierarchyResponse;
import com.dure.imonitor.cms.response.ContentHierarchyResponseTheme2;
import com.dure.imonitor.cms.response.ContentSearchResponse;
import com.dure.imonitor.cms.response.GetContentForDashboardResponse;
import com.dure.imonitor.cms.response.GetContentLikeDataByUserIdResponse;
import com.dure.imonitor.cms.response.GetContentWiseCommentsResponse;
import com.dure.imonitor.cms.response.GetContentWiseLikesResponse;
import com.dure.imonitor.cms.response.GetKnowledgableStatsResponse;
import com.dure.imonitor.cms.response.GetRoleWiseContentResponse;
import com.dure.imonitor.cms.response.GetStaticContentResponse;
import com.dure.imonitor.cms.service.CMSService;
import com.dure.imonitor.community.dto.CommunityContentListDTO;
import com.dure.imonitor.community.request.ContentListByCommunityIdRequest;
import com.dure.imonitor.community.request.UpdateContentListByContentIdRequest;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.user.dto.UserDTO;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;


/**
 * CMS Controller to handle all CMS API's
 * @author iMonitor Development Team
 * @version 1.0
 *
 */
@RestController
@RequestMapping("/v1.0/cms/")
@Tag(name="CMSController")
public class CMSController {

	private static final Logger logger = LogManager.getLogger(CMSController.class);

		
	@Autowired
	CMSService cmsService;
	
		
	@PostMapping("/getStaticContent")
	public ResponseDTO<GetStaticContentResponse> getStaticContent(@RequestBody GetStaticContentRequest getStaticContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getStaticContent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<GetStaticContentResponse> responseDTO = new ResponseDTO<GetStaticContentResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.getStaticContent(getStaticContentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_STATIC_CONTENT_DETAILS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getRoleWiseContent")
	public ResponseDTO<GetRoleWiseContentResponse> getRoleWiseContent(@RequestBody GetRoleWiseContentRequest getRoleWiseContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getRoleWiseContent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<GetRoleWiseContentResponse> responseDTO = new ResponseDTO<GetRoleWiseContentResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.getRoleWiseContent(getRoleWiseContentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_STATIC_CONTENT_DETAILS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getContentWiseLikes")
	public ResponseDTO<List<GetContentWiseLikesResponse>> getContentWiseLikes(@RequestBody GetContentActionRequest getContentActionRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getContentWiseLikes method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<GetContentWiseLikesResponse>> responseDTO = new ResponseDTO<List<GetContentWiseLikesResponse>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.getContentWiseLikes(getContentActionRequest,userDTO));
			responseDTO.setMessage(AppMessages.MSG_CMS_LIKE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getContentWiseComments")
	public ResponseDTO<List<GetContentWiseCommentsResponse>> getContentWiseComments(@RequestBody GetContentActionRequest getContentActionRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getContentWiseComments method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<GetContentWiseCommentsResponse>> responseDTO = new ResponseDTO<List<GetContentWiseCommentsResponse>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.getContentWiseComments(getContentActionRequest,userDTO));
			responseDTO.setMessage(AppMessages.MSG_CMS_LIKE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/likeContent")
	public ResponseDTO<ContentCountResponse> likeContent(@RequestBody LikeContentRequest likeContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside likeContent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<ContentCountResponse> responseDTO = new ResponseDTO<ContentCountResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.likeContent(likeContentRequest,userDTO));
			responseDTO.setMessage(AppMessages.MSG_CMS_LIKE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/unlikeContent")
	public ResponseDTO<ContentCountResponse> unlikeContent(@RequestBody LikeContentRequest likeContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside unlikeContent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<ContentCountResponse> responseDTO = new ResponseDTO<ContentCountResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.unlikeContent(likeContentRequest,userDTO));
			responseDTO.setMessage(AppMessages.MSG_CMS_LIKE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/addCommentToContent")
	public ResponseDTO<ContentCountResponse> addCommentToContent(@RequestBody AddCommentToContentRequest addCommentToContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside addCommentToContent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<ContentCountResponse> responseDTO = new ResponseDTO<ContentCountResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.addCommentToContent(addCommentToContentRequest,userDTO));
			responseDTO.setMessage(AppMessages.MSG_CMS_LIKE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/deleteCommentForComponent")
	public ResponseDTO<ContentCountResponse> deleteCommentForComponent(@RequestBody DeleteCommentForComponentRequest deleteCommentForComponent,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside deleteCommentForComponent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<ContentCountResponse> responseDTO = new ResponseDTO<ContentCountResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.deleteCommentForComponent(deleteCommentForComponent,userDTO));
			responseDTO.setMessage(AppMessages.MSG_CMS_LIKE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getContentForDashboard")
	public ResponseDTO<GetContentForDashboardResponse> getContentForDashboard(@RequestBody GetContentForDashboardRequest getContentForDashboardRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getContentForDashboard method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<GetContentForDashboardResponse> responseDTO = new ResponseDTO<GetContentForDashboardResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.getContentForDashboard(getContentForDashboardRequest,userDTO));
			responseDTO.setMessage(AppMessages.MSG_CMS_CONTENT_DASHBOARD);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/addContentFromDashboard")
	public ResponseDTO<AddContentResponse> addContentFromDashboard(@RequestBody AddContentFromDashboardRequest addContentFromDashboardRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside addContentFromDashboard method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<AddContentResponse> responseDTO = new ResponseDTO<AddContentResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.addContentFromDashboard(addContentFromDashboardRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_STATIC_CONTENT_ADDITION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PutMapping("/updateContentFromDashboard")
	public ResponseDTO<AddContentResponse> updateContentFromDashboard(@RequestBody UpdateContentRequest updateContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside updateContentFromDashboard method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<AddContentResponse> responseDTO = new ResponseDTO<AddContentResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.updateContentFromDashboard(updateContentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_STATIC_CONTENT_UPDATE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PutMapping("/changeSequenceForContent")
	public ResponseDTO<AddContentResponse> changeSequenceForContent(@RequestBody ChangeSequenceForContentRequest changeSequenceForContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside changeSequenceForContent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<AddContentResponse> responseDTO = new ResponseDTO<AddContentResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.changeSequenceForContent(changeSequenceForContentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CMS_SEQUENCE_CHANGE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PutMapping("/deleteContentFromDashboard")
	public ResponseDTO<AddContentResponse> deleteContentFromDashboard(@RequestBody DeleteContentRequest deleteContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside deleteContentFromDashboard method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<AddContentResponse> responseDTO = new ResponseDTO<AddContentResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.deleteContentFromDashboard(deleteContentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_STATIC_CONTENT_UPDATE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PutMapping("/checkIfChildPresent")
	public ResponseDTO<Integer> checkIfChildPresent(@RequestBody DeleteContentRequest deleteContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside checkIfChildPresent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<Integer> responseDTO = new ResponseDTO<Integer>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.checkIfChildPresent(deleteContentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_STATIC_CONTENT_UPDATE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/copyContentToAnotherLanguage")
	public ResponseDTO<String> copyContentToAnotherLanguage(@RequestBody CopyContentRequest copyContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside copyContentToAnotherLanguage method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.copyContentToAnotherLanguage(copyContentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CONTENT_COPY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/activeInactiveContent")
	public ResponseDTO<AddContentResponse> activeInactiveContent(@RequestBody ActiveContentRequest activeContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside activeInactiveContent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<AddContentResponse> responseDTO = new ResponseDTO<AddContentResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.activeInactiveContent(activeContentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CONTENT_COPY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/cloneContentToAnotherCommunity")
	public ResponseDTO<String> cloneContentToAnotherCommunity(@RequestBody CopyContentRequest copyContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside cloneContentToAnotherCommunity method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.cloneContentToAnotherCommunity(copyContentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CONTENT_COPY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/contentListByCommunityId")
	public ResponseDTO<CommunityContentListDTO> contentListByCommunityId(
			@RequestBody  ContentListByCommunityIdRequest contentListByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CMSController - Inside contentListByCommunityId method");

		ResponseDTO<CommunityContentListDTO> responseDTO = new ResponseDTO<CommunityContentListDTO>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(cmsService.contentListByCommunityId(contentListByCommunityIdRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_GET_CONTENT_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PutMapping("/updateContentListByContentId")
	public ResponseDTO<String> updateContentListByContentId(
			@RequestBody  UpdateContentListByContentIdRequest updateContentListByContentIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CMSController - Inside updateContentListByContentId method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(cmsService.updateContentListByContentId(updateContentListByContentIdRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_UPDATE_CONTENT_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/cloneMultipleCommunityContent")
	public ResponseDTO<String> cloneMultipleCommunityContent(@RequestBody CloneMultipleCommunityContentRequest cloneMultipleCommunityContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside cloneMultipleCommunityContent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.cloneMultipleCommunityContent(cloneMultipleCommunityContentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CONTENT_COPY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/cloneAdditionalContents")
	public ResponseDTO<String> cloneAdditionalContents(@RequestBody CloneAdditionalContentsRequest cloneAdditionalContentsRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside cloneAdditionalContents method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.cloneAdditionalContents(cloneAdditionalContentsRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CONTENT_COPY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	@PutMapping("/showRegistrationContentList")
	public ResponseDTO<String> showRegistrationContentList(
			@RequestBody  UpdateContentListByContentIdRequest contentListByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CMSController - Inside contentListByCommunityId method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(cmsService.updateContentTypeList(contentListByCommunityIdRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_UPDATE_CONTENT_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getContentHierearchyTheme2")
	public ResponseDTO<ContentHierarchyResponseTheme2> getContentHierearchyTheme2(@RequestBody ContentHierearchyRequest contentHierearchyRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside cloneAdditionalContents method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<ContentHierarchyResponseTheme2> responseDTO = new ResponseDTO<ContentHierarchyResponseTheme2>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.getContentHierearchyTheme2(contentHierearchyRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.GET_CONTENT_HEIRARCHY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getContentHierearchy")
	public ResponseDTO<ContentHierarchyResponse> getContentHierearchy(@RequestBody ContentHierearchyRequest contentHierearchyRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside cloneAdditionalContents method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<ContentHierarchyResponse> responseDTO = new ResponseDTO<ContentHierarchyResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.getContentHierarchy(contentHierearchyRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.GET_CONTENT_HEIRARCHY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/cmsNotificationsviaSocialMediaChannels")
	public ResponseDTO<String> cmsNotificationsviaSocialMediaChannels(@RequestBody CMSNotificationsviaSocialMediaChannelsRequest cmsNotificationsviaSocialMediaChannelsRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside broacastNotificationsviaSocialMediaChannels method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.cmsNotificationsviaSocialMediaChannels(cmsNotificationsviaSocialMediaChannelsRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_SEND_NOTIFICATION_VIA_SOCIAL_MEDIA);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/getLatestContent")
	public ResponseDTO<GetLatestContentResponse> getLatestContent(@RequestBody GetLatestContentRequest getLatestContentRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getLatestContent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<GetLatestContentResponse> responseDTO = new ResponseDTO<GetLatestContentResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.getLatestContent(getLatestContentRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_STATIC_CONTENT_DETAILS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getKnowledgableStats")
	public ResponseDTO<GetKnowledgableStatsResponse> getKnowledgableStats(@RequestBody GetKnowledgableStatsRequest getKnowledgableStatsRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getKnowledgableStats method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<GetKnowledgableStatsResponse> responseDTO = new ResponseDTO<GetKnowledgableStatsResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.getKnowledgableStats(getKnowledgableStatsRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_STATIC_CONTENT_DETAILS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getContentLikeDataByUserId")
	public ResponseDTO<GetContentLikeDataByUserIdResponse> getContentLikeDataByUserId(@RequestBody GetContentLikeDataByUserIdRequest getContentLikeDataByUserIdRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getKnowledgableStats method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<GetContentLikeDataByUserIdResponse> responseDTO = new ResponseDTO<GetContentLikeDataByUserIdResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.getContentLikeDataByUserId(getContentLikeDataByUserIdRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_STATIC_CONTENT_DETAILS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/sendNotificationForContentUpdate")
	public ResponseDTO<Long> sendNotificationForContentUpdate(@RequestBody SendNotificationForContentUpdateRequest sendNotificationForContentUpdateRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getKnowledgableStats method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<Long> responseDTO = new ResponseDTO<Long>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.sendNotificationForContentUpdate(sendNotificationForContentUpdateRequest,userDTO));
			responseDTO.setMessage("Notification sent successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/contentSearch")
	public ResponseDTO<List<ContentSearchResponse>> contentSearch(@RequestBody ContentSearchRequest contentSearchRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getKnowledgableStats method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<ContentSearchResponse>> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.contentSearch(contentSearchRequest,userDTO));
			responseDTO.setMessage("Content Search Data Retrieved Successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/addUpdatePinnedCmsData")
	public ResponseDTO<String> addUpdatePinnedCmsData(@RequestBody AddUpdatePinnedCmsDataRequest addUpdatePinnedCmsDataRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside addUpdatePinnedCmsData method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.addUpdatePinnedCmsData(addUpdatePinnedCmsDataRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.CONTENT_PINNED);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getPinnedCmsData")
	public ResponseDTO<List<CmsPinnedDataResponse>> getPinnedCmsData(@RequestBody GetPinnedCmsDataRequest getPinnedCmsDataRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getPinnedCmsData method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<CmsPinnedDataResponse>> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.getPinnedCmsData(getPinnedCmsDataRequest,userDTO));
			responseDTO.setMessage("CONTENT RETRIVED");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getPinnedCmsDatabylimit")
	public ResponseDTO<List<CmsPinnedDataResponse> > getPinnedCmsDatabylimit(@RequestBody GetPinnedCmsDataRequest getPinnedCmsDataRequest,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getPinnedCmsDatabylimit method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<CmsPinnedDataResponse> > responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(cmsService.getPinnedCmsDatawithlimit(getPinnedCmsDataRequest,userDTO));
			responseDTO.setMessage("CONTENT RETRIVED");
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