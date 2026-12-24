package com.dure.imonitor.globaldiscussionforum.controller;

import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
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
import com.dure.imonitor.globaldiscussionforum.service.ForumService;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.request.GetUserDatafromFirebaseRequest;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1.0/globalforum")
public class ForumController {

	private static final Logger logger = LogManager.getLogger(ForumController.class);

	@Autowired
	ForumService forumService;

	@PostMapping("/addUpdateGlobalForum")
	public ResponseDTO<String> addUpdateGlobalForum(@RequestBody @Valid AddGlobalForumRequest getGlobalForumRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside addForum method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(forumService.addUpdateGlobalForum(getGlobalForumRequest, userDTO));
			responseDTO.setMessage("Success");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getGlobalForums")
	public ResponseDTO<List<GetForumResponse>> getGlobalForum(
			@RequestBody @Valid GetGlobalForumRequest getGlobalForumRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside getGlobalForum method");

		ResponseDTO<List<GetForumResponse>> responseDTO = new ResponseDTO<List<GetForumResponse>>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(forumService.getGlobalForum(getGlobalForumRequest, userDTO));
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

	@PostMapping("/addUpdateGlobalForumPost")
	public ResponseDTO<PostStructure> addUpdateGlobalForumPost(@RequestBody @Valid AddGlobalForumPostRequest addGlobalForumPostRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside addPost method");

		ResponseDTO<PostStructure> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(forumService.addGlobalForumPost(addGlobalForumPostRequest, userDTO));
			responseDTO.setMessage("Added Successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getGlobalForumPost")
	public ResponseDTO<List<GetGlobalForumPostResponse>> getGlobalForumPost(
			@RequestBody @Valid GetGlobalForumPostRequest getThreadByRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside getDiscussionBy method");

		ResponseDTO<List<GetGlobalForumPostResponse>> responseDTO = new ResponseDTO<List<GetGlobalForumPostResponse>>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(forumService.getGlobalForumPost(getThreadByRequest, userDTO, responseDTO));
			responseDTO.setMessage("Posts Retrieved");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/addUpdateGlobalForumTag")
	public ResponseDTO<String> addUpdateGlobalForumTag(@RequestBody @Valid AddGlobalForumTagRequest getGlobalForumTagRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside addForum method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(forumService.addUpdateGlobalForumTag(getGlobalForumTagRequest, userDTO));
			responseDTO.setMessage("Success");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getGlobalForumTags")
	public ResponseDTO<List<TagStructure>> getGlobalForumTags(
			@RequestBody @Valid GetGlobalForumTagsRequest getGlobalForumTagsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside getGlobalForum method");

		ResponseDTO<List<TagStructure>> responseDTO = new ResponseDTO<List<TagStructure>>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(forumService.getGlobalForumTags(getGlobalForumTagsRequest, userDTO));
			responseDTO.setMessage("Tags Retrieved");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/addGlobalForumComment")
	public ResponseDTO<CommentStructure> addGlobalForumComment(@RequestBody @Valid AddGlobalForumCommentRequest getGlobalForumCommentRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside addPost method");

		ResponseDTO<CommentStructure> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(forumService.addGlobalForumComment(getGlobalForumCommentRequest, userDTO));
			responseDTO.setMessage("Comment Added");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getGlobalForumComments")
	public ResponseDTO<List<GetGlobalForumCommentsResponse>> getGlobalForumComments(
			@RequestBody @Valid GetGlobalForumCommentsRequest getGlobalForumCommentsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside getGlobalForumComments method");

		ResponseDTO<List<GetGlobalForumCommentsResponse>> responseDTO = new ResponseDTO<List<GetGlobalForumCommentsResponse>>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(forumService.getGlobalForumComments(getGlobalForumCommentsRequest, userDTO, responseDTO));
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
	
	
	@PostMapping("/likeDisLikePost")
	public ResponseDTO<String> likeDislikePost(
			@RequestBody @Valid LikeDisLikeRequest likeDisLikeRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside likeDislikePost method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(forumService.likeDislikePost(likeDisLikeRequest));
			responseDTO.setMessage("Liked-Disliked Post");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/report")
	public ResponseDTO<String> reportContent(
			@RequestBody @Valid ReportContentRequest reportContentRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside reportContent method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(forumService.reportedContent(reportContentRequest));
			responseDTO.setMessage("Reported Successfully!");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	

	
	@PostMapping("/getReportedUserDatafromFirebase")
	public ResponseDTO<String> getReportedUserDatafromFirebase(
			@RequestBody @Valid GetUserDatafromFirebaseRequest getUserDatafromFirebaseRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside getReportedUserDatafromFirebase method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;
			responseDTO.setData(forumService.getReportedUserDatafromFirebase(getUserDatafromFirebaseRequest));
			responseDTO.setMessage("getReportedUserDatafromFirebase ");
			httpStatusCode = HttpStatus.OK.value();

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/deleteGlobalForumComment")
	public ResponseDTO<String> deleteGlobalForumComment(
			@RequestBody @Valid DeleteCommentRequest deleteCommentRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside deleteGlobalForumTopic method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(forumService.deleteGlobalForumComment(deleteCommentRequest, userDTO, responseDTO));
			responseDTO.setMessage("deleteGlobalForumComment");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/deleteGlobalForumTopic")
	public ResponseDTO<String> deleteGlobalForumTopic(@RequestBody @Valid DeleteTopicRequest deleteTopicRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside deleteGlobalForumTopic method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(forumService.deleteGlobalForumTopic(deleteTopicRequest, userDTO, responseDTO));
			responseDTO.setMessage("deleteGlobalForumTopic");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/likeDislikeComment")
	public ResponseDTO<String> likeDislikeComment(
			@RequestBody @Valid LikeDisLikeCommentRequest likeDisLikeCommentRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("ForumController - Inside likeDislikePost method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(forumService.likeDislikeComment(likeDisLikeCommentRequest));
			responseDTO.setMessage("Liked-Disliked Comment");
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
