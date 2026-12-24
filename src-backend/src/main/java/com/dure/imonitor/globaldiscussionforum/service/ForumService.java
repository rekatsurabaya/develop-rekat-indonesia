package com.dure.imonitor.globaldiscussionforum.service;

import java.util.List;

import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.globaldiscussionforum.model.CommentStructure;
import com.dure.imonitor.globaldiscussionforum.model.PostStructure;
import com.dure.imonitor.globaldiscussionforum.model.TagStructure;
import com.dure.imonitor.globaldiscussionforum.request.AddGlobalForumCommentRequest;
import com.dure.imonitor.globaldiscussionforum.request.AddGlobalForumPostRequest;
import com.dure.imonitor.globaldiscussionforum.request.AddGlobalForumRequest;
import com.dure.imonitor.globaldiscussionforum.request.AddGlobalForumTagRequest;
import com.dure.imonitor.globaldiscussionforum.request.DeleteCommentRequest;
import com.dure.imonitor.globaldiscussionforum.request.DeleteTopicRequest;
import com.dure.imonitor.globaldiscussionforum.request.GetGlobalForumCommentsRequest;
import com.dure.imonitor.globaldiscussionforum.request.GetGlobalForumPostRequest;
import com.dure.imonitor.globaldiscussionforum.request.GetGlobalForumRequest;
import com.dure.imonitor.globaldiscussionforum.request.GetGlobalForumTagsRequest;
import com.dure.imonitor.globaldiscussionforum.request.LikeDisLikeCommentRequest;
import com.dure.imonitor.globaldiscussionforum.request.LikeDisLikeRequest;
import com.dure.imonitor.globaldiscussionforum.request.ReportContentRequest;
import com.dure.imonitor.globaldiscussionforum.response.GetForumResponse;
import com.dure.imonitor.globaldiscussionforum.response.GetGlobalForumCommentsResponse;
import com.dure.imonitor.globaldiscussionforum.response.GetGlobalForumPostResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.request.GetUserDatafromFirebaseRequest;

import jakarta.validation.Valid;

public interface ForumService {

	public String addUpdateGlobalForum(AddGlobalForumRequest addUpdateGlobalForumRequest, UserDTO userDTO);

//	public String updateForum(UpdateForumRequest updateForumRequest, UserDTO userDTO);

	public List<GetForumResponse> getGlobalForum(GetGlobalForumRequest getGlobalForumRequest, UserDTO userDTO);

	public PostStructure addGlobalForumPost(AddGlobalForumPostRequest addGlobalForumPostRequest, UserDTO userDTO);

	public List<GetGlobalForumPostResponse> getGlobalForumPost(GetGlobalForumPostRequest getGlobalForumPostRequest,
			UserDTO userDTO, ResponseDTO responseDTO);

	public CommentStructure addGlobalForumComment(AddGlobalForumCommentRequest addGlobalForumCommentRequest,
			UserDTO userDTO);

	public List<GetGlobalForumCommentsResponse> getGlobalForumComments(
			GetGlobalForumCommentsRequest getGlobalForumCommentsRequest, UserDTO userDTO, ResponseDTO responseDTO);

	public String addUpdateGlobalForumTag(AddGlobalForumTagRequest addGlobalForumTagRequest, UserDTO userDTO);

	public List<TagStructure> getGlobalForumTags(GetGlobalForumTagsRequest getGlobalForumTagsRequest, UserDTO userDTO);

	public String likeDislikePost(LikeDisLikeRequest likeDisLikeRequest);

	public String reportedContent(ReportContentRequest reportedContentRequest);

	public String getReportedUserDatafromFirebase(GetUserDatafromFirebaseRequest getUserDatafromFirebaseRequest);

	public String deleteGlobalForumComment(@Valid DeleteCommentRequest deleteCommentRequest, UserDTO userDTO,
			ResponseDTO<String> responseDTO);

	public String deleteGlobalForumTopic(@Valid DeleteTopicRequest deleteTopicRequest, UserDTO userDTO,
			ResponseDTO<String> responseDTO);
	
	public String likeDislikeComment(LikeDisLikeCommentRequest likeDisLikeRequest);

}
