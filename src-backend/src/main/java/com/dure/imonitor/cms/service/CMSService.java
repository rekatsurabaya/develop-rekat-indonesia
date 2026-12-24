package com.dure.imonitor.cms.service;

import java.util.List;

import com.dure.imonitor.cms.controller.GetLatestContentResponse;
import com.dure.imonitor.cms.model.ContentData;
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
import com.dure.imonitor.cms.response.ContentHierarchyFilerListResponse;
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
import com.dure.imonitor.community.dto.CommunityContentListDTO;
import com.dure.imonitor.community.request.ContentListByCommunityIdRequest;
import com.dure.imonitor.community.request.UpdateContentListByContentIdRequest;
import com.dure.imonitor.user.dto.UserDTO;

public interface CMSService {

	GetStaticContentResponse getStaticContent(GetStaticContentRequest getStaticContentRequest, UserDTO userDTO);

	GetRoleWiseContentResponse getRoleWiseContent(GetRoleWiseContentRequest getRoleWiseContentRequest, UserDTO userDTO);

	List<GetContentWiseLikesResponse> getContentWiseLikes(GetContentActionRequest getContentActionRequest,
			UserDTO userDTO);

	List<GetContentWiseCommentsResponse> getContentWiseComments(GetContentActionRequest getContentActionRequest,
			UserDTO userDTO);

	ContentCountResponse likeContent(LikeContentRequest likeContentRequest, UserDTO userDTO);

	ContentCountResponse unlikeContent(LikeContentRequest likeContentRequest, UserDTO userDTO);

	ContentCountResponse addCommentToContent(AddCommentToContentRequest addCommentToContentRequest, UserDTO userDTO);

	ContentCountResponse deleteCommentForComponent(DeleteCommentForComponentRequest deleteCommentForComponent,
			UserDTO userDTO);

	GetContentForDashboardResponse getContentForDashboard(GetContentForDashboardRequest getContentForDashboardRequest,
			UserDTO userDTO);

	AddContentResponse addContentFromDashboard(AddContentFromDashboardRequest addContentFromDashboardRequest,
			UserDTO userDTO);

	AddContentResponse updateContentFromDashboard(UpdateContentRequest updateContentRequest, UserDTO userDTO);

	AddContentResponse changeSequenceForContent(ChangeSequenceForContentRequest changeSequenceForContentRequest,
			UserDTO userDTO);

	AddContentResponse deleteContentFromDashboard(DeleteContentRequest deleteContentRequest, UserDTO userDTO);

	Integer checkIfChildPresent(DeleteContentRequest deleteContentRequest, UserDTO userDTO);

	String copyContentToAnotherLanguage(CopyContentRequest copyContentRequest, UserDTO userDTO);

	AddContentResponse activeInactiveContent(ActiveContentRequest activeContentRequest, UserDTO userDTO);

	String cloneContentToAnotherCommunity(CopyContentRequest copyContentRequest, UserDTO userDTO);

	CommunityContentListDTO contentListByCommunityId(ContentListByCommunityIdRequest contentListByCommunityIdRequest,
			UserDTO userDTO);

	String updateContentListByContentId(UpdateContentListByContentIdRequest updateContentListByContentIdRequest,
			UserDTO userDTO);

	String cloneMultipleCommunityContent(CloneMultipleCommunityContentRequest cloneMultipleCommunityContentRequest,
			UserDTO userDTO);

	String cloneAdditionalContents(CloneAdditionalContentsRequest cloneAdditionalContentsRequest, UserDTO userDTO);
	String updateContentTypeList(UpdateContentListByContentIdRequest updateContentListByContentIdRequest,
			UserDTO userDTO);
	
	ContentHierarchyResponse getContentHierarchy(ContentHierearchyRequest contentHierearchyRequest,UserDTO userDTO);
	ContentHierarchyResponseTheme2 getContentHierearchyTheme2(ContentHierearchyRequest contentHierearchyRequest,UserDTO userDTO);
	
	String cmsNotificationsviaSocialMediaChannels(CMSNotificationsviaSocialMediaChannelsRequest cmsNotificationsviaSocialMediaChannelsRequest,UserDTO userDTO);

	GetLatestContentResponse getLatestContent(GetLatestContentRequest getLatestContentRequest, UserDTO userDTO);
	
	GetKnowledgableStatsResponse getKnowledgableStats(GetKnowledgableStatsRequest getKnowledgableStatsRequest, UserDTO userDTO);

	GetContentLikeDataByUserIdResponse getContentLikeDataByUserId(
			GetContentLikeDataByUserIdRequest getContentLikeDataByUserIdRequest, UserDTO userDTO);

	Long sendNotificationForContentUpdate(SendNotificationForContentUpdateRequest sendNotificationForContentUpdateRequest,
			UserDTO userDTO);

	List<ContentSearchResponse> contentSearch(ContentSearchRequest contentSearchRequest, UserDTO userDTO);

	String addUpdatePinnedCmsData(AddUpdatePinnedCmsDataRequest addUpdatePinnedCmsDataRequest, UserDTO userDTO);

	List<CmsPinnedDataResponse> getPinnedCmsData(GetPinnedCmsDataRequest getPinnedCmsDataRequest, UserDTO userDTO);

	List<CmsPinnedDataResponse> getPinnedCmsDatawithlimit(GetPinnedCmsDataRequest getPinnedCmsDataRequest, UserDTO userDTO);

	ContentData save(ContentData contentData);

	List<ContentData> saveAll(List<ContentData> contentDataList);

	ContentHierarchyFilerListResponse getContentHierarchyForFilterList(ContentHierearchyRequest getStaticContentRequest,
			UserDTO userDTO);
}