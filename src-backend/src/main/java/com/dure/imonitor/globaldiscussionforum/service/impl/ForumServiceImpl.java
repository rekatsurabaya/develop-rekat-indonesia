package com.dure.imonitor.globaldiscussionforum.service.impl;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.dure.imonitor.community.repos.ServerConfigurationRepo;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.security.jwt.FCMCredentials;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.globaldiscussionforum.model.CommentStructure;
import com.dure.imonitor.globaldiscussionforum.model.ForumStructure;
import com.dure.imonitor.globaldiscussionforum.model.PostStructure;
import com.dure.imonitor.globaldiscussionforum.model.TagStructure;
import com.dure.imonitor.globaldiscussionforum.repository.CommentRepository;
import com.dure.imonitor.globaldiscussionforum.repository.ForumRepository;
import com.dure.imonitor.globaldiscussionforum.repository.PostRepository;
import com.dure.imonitor.globaldiscussionforum.repository.TagRepository;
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
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.request.GetUserDatafromFirebaseRequest;
import com.dure.imonitor.user.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.auth.oauth2.GoogleCredentials;

import jakarta.validation.Valid;
import net.sf.json.JSONObject;

@Service
public class ForumServiceImpl implements ForumService {

	private static final Logger logger = LogManager.getLogger(ForumServiceImpl.class);

	@Autowired
	private ForumRepository forumRepository;

	@Autowired
	private PostRepository postRepository;

	@Autowired
	private TagRepository tagRepository;

	@Autowired
	private CommentRepository commentRepository;

	@Autowired
	private MongoTemplate mongoTemplate;

	@Autowired
	@Lazy
	private UserService userService;
	
	@Autowired
	ServerConfigurationRepo serverconfigurationRepo;
	
	private final RestTemplate restTemplate;
	
	public ForumServiceImpl(RestTemplateBuilder restTemplateBuilder) {
		this.restTemplate = restTemplateBuilder.build();
	}

	private static final List<String> SCOPES = Arrays.asList("https://www.googleapis.com/auth/cloud-platform","https://www.googleapis.com/auth/firebase.messaging");

	@Override
	public String addUpdateGlobalForum(AddGlobalForumRequest addUpdateGlobalForumRequest, UserDTO userDTO) {
		logger.info("ForumServiceImpl - Inside addUpdateGlobalForum method");

		try {

			if (addUpdateGlobalForumRequest.getId() != null && addUpdateGlobalForumRequest.getId() != 0L
					&& addUpdateGlobalForumRequest.getCommunityId() != null
					&& addUpdateGlobalForumRequest.getForumName() != null) {
				if (forumRepository.existsByIdAndCommunityId(addUpdateGlobalForumRequest.getId(),
						addUpdateGlobalForumRequest.getCommunityId())) {

					ForumStructure forumStructure = forumRepository.findById(addUpdateGlobalForumRequest.getId()).get();

					forumStructure = new ForumStructure(addUpdateGlobalForumRequest.getId(),
							addUpdateGlobalForumRequest.getCommunityId(),
							addUpdateGlobalForumRequest.getForumName() != null
									? addUpdateGlobalForumRequest.getForumName()
									: forumStructure.getForumName(),
							addUpdateGlobalForumRequest.getLabel() != null ? addUpdateGlobalForumRequest.getLabel()
									: forumStructure.getLabel(),
							addUpdateGlobalForumRequest.getLanguageId() != null
									? addUpdateGlobalForumRequest.getLanguageId()
									: forumStructure.getLanguageId(),
							addUpdateGlobalForumRequest.getIsactive(),
							addUpdateGlobalForumRequest.getForumDescription(), forumStructure.getCreatedDate(),
							new Date());

					forumRepository.save(forumStructure);

					return "Forum Discussion Updated";
				}
				throw new BadRequestException(ErrorMessages.NO_DATA_FOUND);
			} else if (!forumRepository.existsByCommunityIdAndForumName(
					addUpdateGlobalForumRequest.getCommunityId(), addUpdateGlobalForumRequest.getForumName())) {
				ForumStructure forumStucture = new ForumStructure(
						SequenceGenerator.generateSequence(ForumStructure.SEQUENCE_NAME),
						addUpdateGlobalForumRequest.getCommunityId(), addUpdateGlobalForumRequest.getForumName(),
						addUpdateGlobalForumRequest.getLabel(), addUpdateGlobalForumRequest.getLanguageId(),
						addUpdateGlobalForumRequest.getIsactive(), addUpdateGlobalForumRequest.getForumDescription(),
						new Date(), new Date());

				forumRepository.save(forumStucture);

				// forumDiscussionUsersRepository.save(forumDiscussionGroupUsers);

				return "Forum Topic Added";
			}
			throw new BadRequestException(ErrorMessages.DUPLICATE_ENTRY);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetForumResponse> getGlobalForum(GetGlobalForumRequest getGlobalForumRequest, UserDTO userDTO) {
		logger.info("ForumServiceImpl - Inside getGlobalForum method");

		try {
			List<GetForumResponse> responseList = new LinkedList<>();
			if (getGlobalForumRequest.getCommunityId() != null) {
				List<ForumStructure> listofForums = new ArrayList<>();

				listofForums = forumRepository
						.findByCommunityIdAndIsactiveIsTrue(getGlobalForumRequest.getCommunityId());
				for (ForumStructure forum : listofForums) {
					Query query = new Query();
					GetForumResponse response = new GetForumResponse(forum.getId(), forum.getCommunityId(),
							forum.getForumName(), forum.getLabel(), forum.getLanguageId(), forum.getIsactive(),
							forum.getForumDescription(),
							mongoTemplate.count(query.addCriteria(Criteria.where("globalForumId").is(forum.getId())),
									PostStructure.class));

					responseList.add(response);
				}
				return responseList;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public PostStructure addGlobalForumPost(AddGlobalForumPostRequest addGlobalForumPostRequest, UserDTO userDTO) {
		logger.info("ForumServiceImpl - Inside addUpdateGlobalForum method");

		try {

			if (addGlobalForumPostRequest.getId() != null && addGlobalForumPostRequest.getId() != 0L
					&& addGlobalForumPostRequest.getCommunityId() != null
					&& addGlobalForumPostRequest.getUserId() != null) {
				if (postRepository.existsByIdAndCommunityId(addGlobalForumPostRequest.getId(),
						addGlobalForumPostRequest.getCommunityId())) {

					PostStructure postStructure = postRepository.findById(addGlobalForumPostRequest.getId()).get();

					postStructure = new PostStructure(addGlobalForumPostRequest.getId(),
							addGlobalForumPostRequest.getGlobalForumId(), addGlobalForumPostRequest.getCommunityId(),
							addGlobalForumPostRequest.getUserId() != null ? addGlobalForumPostRequest.getUserId()
									: postStructure.getUserId(),
							addGlobalForumPostRequest.getUserName() != null ? addGlobalForumPostRequest.getUserName()
									: postStructure.getUserName(),
							addGlobalForumPostRequest.getLanguageId()!= null ? addGlobalForumPostRequest.getLanguageId()
									: postStructure.getLanguageId()
									, addGlobalForumPostRequest.getIsactive()!= null ? addGlobalForumPostRequest.getIsactive()
											: postStructure.getIsactive(),
							addGlobalForumPostRequest.getContent()!= null ? addGlobalForumPostRequest.getContent()
									: postStructure.getContent(), addGlobalForumPostRequest.getTitle()!= null ? addGlobalForumPostRequest.getTitle()
											: postStructure.getTitle(),
							addGlobalForumPostRequest.getTags()!= null ? addGlobalForumPostRequest.getTags()
									: postStructure.getTags(),
									addGlobalForumPostRequest.getAvatar()!= null ? addGlobalForumPostRequest.getAvatar()
											: addGlobalForumPostRequest.getAvatar(),addGlobalForumPostRequest.getCountry()!= null ? addGlobalForumPostRequest.getCountry()
													: addGlobalForumPostRequest.getCountry(),
													addGlobalForumPostRequest.getImageVideo()!= null ? addGlobalForumPostRequest.getImageVideo()
															: addGlobalForumPostRequest.getImageVideo(),postStructure.getCreatedDate());

					postRepository.save(postStructure);

					return postStructure;
				}
				throw new BadRequestException(ErrorMessages.NO_DATA_FOUND);

			} else {
				Query query = new Query(Criteria.where("communityId").ne(null));
				
				if(addGlobalForumPostRequest.getPushNotification())
				{
					//String redirectURL,String notificationForeground,String additionalInfoId,String additionalInfoType
				sendNotificationWithAccessToken(mongoTemplate.find(query,FCMCredentials.class), addGlobalForumPostRequest.getTitle(), addGlobalForumPostRequest.getContent(),addGlobalForumPostRequest.getRedirectURL(),addGlobalForumPostRequest.getNotificationForeground(),addGlobalForumPostRequest.getAdditionalInfoId(),
												addGlobalForumPostRequest.getAdditionalInfoType());
				}
				PostStructure postStucture = new PostStructure(
						SequenceGenerator.generateSequence(PostStructure.SEQUENCE_NAME),
						addGlobalForumPostRequest.getGlobalForumId(), addGlobalForumPostRequest.getCommunityId(),
						addGlobalForumPostRequest.getUserId(), addGlobalForumPostRequest.getUserName(),
						addGlobalForumPostRequest.getLanguageId(), addGlobalForumPostRequest.getIsactive(),
						addGlobalForumPostRequest.getContent(), addGlobalForumPostRequest.getTitle(),
						addGlobalForumPostRequest.getTags(),addGlobalForumPostRequest.getAvatar(),addGlobalForumPostRequest.getCountry(),
						addGlobalForumPostRequest.getImageVideo(),new Date());

				postRepository.save(postStucture);

				return postStucture;
			}

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}
	
		public  void sendNotificationWithAccessToken(List<FCMCredentials> fcmCredentialsList,String title ,String messageBody,
						String redirectURL,String notificationForeground,String additionalInfoId,String additionalInfoType) throws IOException {
		Map<String,String> communityWiseAccessToken = new HashMap<>();
//			Query query = new Query();
//			query.addCriteria(Criteria.where("communityId").is(communityId));
//			query.fields().exclude("id").exclude("communityId").exclude("url");
//			FCMCredentials fcmCredentials = mongoTemplate.findOne(query,FCMCredentials.class);
		for(FCMCredentials fcmCredentials:fcmCredentialsList)
		{
		
		String credentialsJson = convertFCMCredentialsToJson(fcmCredentials);    
		ByteArrayInputStream credentialsStream = new ByteArrayInputStream(credentialsJson.getBytes());

		try {
	            GoogleCredentials googleCredentials = GoogleCredentials
	                    .fromStream(credentialsStream)
	                    .createScoped(SCOPES);

	            googleCredentials.refresh();
	            sendFcmMessage(googleCredentials.getAccessToken().getTokenValue(), title,messageBody,fcmCredentials.getProject_id(),fcmCredentials.getCommunityId(),
	            		redirectURL,notificationForeground,additionalInfoId,additionalInfoType);
	        } catch (IOException e) {
	            throw new IOException("Error retrieving access token from Google Credentials", e);
	        }
	}
	       
	    }

	private String convertFCMCredentialsToJson(FCMCredentials fcm) {
	        
	        ObjectMapper objectMapper = new ObjectMapper();
	        try {
	            return objectMapper.writeValueAsString(fcm);
	        } catch (JsonProcessingException e) {
	            throw new RuntimeException("Error converting FCM object to JSON", e);
	        }
	    }

	public void sendFcmMessage(String accessToken, String title,String messageBody, String projectId,String communityId,String redirectURL,String notificationForeground,String additionalInfoId,String additionalInfoType) {
		String url = "https://fcm.googleapis.com/v1/projects/"+projectId+"/messages:send";
		
		Map<String, Object> requestBody = new HashMap<>();
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.setBearerAuth(accessToken);
		
		//Map<String, Object> outerMessage = new HashMap<>();
		Map<String, Object> message = new HashMap<>();
//		message.put("token", fcmToken);
		Map<String, Object> notification = new HashMap<>();
		
		notification.put("title", title);
		notification.put("body",messageBody);
		message.put("notification", notification);
		
		Map<String, Object> data = new HashMap<>();
		data.put("title", title);
		data.put("body",messageBody);
		data.put("page",redirectURL);
		data.put("notification_foreground",notificationForeground);
		data.put("additionalInfo_id",additionalInfoId);
		data.put("additionalInfo_type",additionalInfoType);
		message.put("data", data);
		message.put("topic",communityId);
		
		//outerMessage.put("message", message);
		requestBody.put("message",message);
	 
		HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
	 
		ResponseEntity<String> response = this.restTemplate.postForEntity(url, entity, String.class);
	 
		if (response.getStatusCode() == HttpStatus.OK) {
			System.out.println("Message sent successfully: " + response.getBody());
		} else {
			System.out.println("Failed to send message: " + response.getStatusCode() + " " + response.getBody());
		}
	}

	@Override
	public List<GetGlobalForumPostResponse> getGlobalForumPost(GetGlobalForumPostRequest getGlobalForumPostRequest,
			UserDTO userDTO, ResponseDTO responseDTO) {
		logger.info("ForumServiceImpl - Inside getGlobalForumPost method");
		try {
			String communityUser = getGlobalForumPostRequest.getCommunityId()+"_"+getGlobalForumPostRequest.getUserId();
			if (getGlobalForumPostRequest.getCommunityId() != null && getGlobalForumPostRequest.getUserId() != null) {
				Query userQuery = new Query(
						Criteria.where("communityId").is(getGlobalForumPostRequest.getCommunityId()))
						.addCriteria(Criteria.where("_id").is(getGlobalForumPostRequest.getUserId()));
				userQuery.fields().include("reportedUsers");
				User user = mongoTemplate.findOne(userQuery, User.class);
				if (user != null) {
					getGlobalForumPostRequest.setReportedUser(user.getReportedUsers());
				}
			}
			List<GetGlobalForumPostResponse> responseList = new LinkedList<>();
			List<PostStructure> listofPosts = new ArrayList<>();
			Query query = new Query();
			query.addCriteria(Criteria.where("reportedUsers").ne(communityUser));
			if (getGlobalForumPostRequest.getSearchKeyword() != null && !getGlobalForumPostRequest.getSearchKeyword().isEmpty()) {
				
				query.addCriteria(new Criteria().orOperator(
						Criteria.where("title").regex(getGlobalForumPostRequest.getSearchKeyword(), "i"),
						Criteria.where("content").regex(getGlobalForumPostRequest.getSearchKeyword(), "i")));
			
			}
			if(getGlobalForumPostRequest.getMyFeed())
			{
				query.addCriteria(Criteria.where("communityId").is(getGlobalForumPostRequest.getCommunityId()))
				.addCriteria(Criteria.where("userId").in(getGlobalForumPostRequest.getUserId()));
			}
			
			if (getGlobalForumPostRequest.getGlobalForumId() != null) {
				query.addCriteria(Criteria.where("globalForumId").is(getGlobalForumPostRequest.getGlobalForumId()));
			}
			
			if (getGlobalForumPostRequest.getTagsToSearch() != null) {
				
				query.addCriteria(Criteria.where("tags").in(getGlobalForumPostRequest.getTagsToSearch()));
				
			}
			if(getGlobalForumPostRequest.getReportedUser() != null && !getGlobalForumPostRequest.getReportedUser().isEmpty())
			{
				query.addCriteria(Criteria.where("userId").nin(getGlobalForumPostRequest.getReportedUser()));
			}
			query.addCriteria(Criteria.where("isactive").is(true));
			query.with(Sort.by(Sort.Direction.DESC, "createdDate"));
			responseDTO.setDataSize((int)mongoTemplate.count(query,PostStructure.class));
			
			if (getGlobalForumPostRequest.getLimitFrom() != null
					&& getGlobalForumPostRequest.getLimitTo() != null) {

				query.skip(getGlobalForumPostRequest.getLimitFrom());
				query.limit(getGlobalForumPostRequest.getLimitTo() - getGlobalForumPostRequest.getLimitFrom());

			} else {
				query.limit(10);
			}
			listofPosts = mongoTemplate.find(query, PostStructure.class);
			for (PostStructure post : listofPosts) {
				Query commentQuery = new Query();
				commentQuery.addCriteria(Criteria.where("globalForumPostId").is(post.getId()));
				commentQuery.addCriteria(Criteria.where("isactive").is(true));
				commentQuery.addCriteria(Criteria.where("reportedUsers").ne(communityUser));
				if(getGlobalForumPostRequest.getReportedUser() != null && !getGlobalForumPostRequest.getReportedUser().isEmpty())
				{
					commentQuery.addCriteria(Criteria.where("userId").nin(getGlobalForumPostRequest.getReportedUser()));
				}
				commentQuery.addCriteria(new Criteria().orOperator(Criteria.where("dependentCommentId").exists(false),
						Criteria.where("dependentCommentId").is(0)));
				
				GetGlobalForumPostResponse response = new GetGlobalForumPostResponse(post.getId(),
						post.getGlobalForumId(), post.getCommunityId(), post.getUserId(), post.getUserName(),
						post.getLanguageId(), post.getIsactive(), post.getContent(), post.getTitle(),
						mongoTemplate.count(commentQuery, CommentStructure.class), post.getTags(), post.getCreatedDate(),
						(null!= post.getCommunityUserLiked() && !post.getCommunityUserLiked().isEmpty() &&
						post.getCommunityUserLiked().contains(getGlobalForumPostRequest.getCommunityId()+"_"+getGlobalForumPostRequest.getUserId())) ? true : false,
								null!= post.getCommunityUserLiked() ?post.getCommunityUserLiked().size():0,
										post.getAvatar(),post.getCountry(),post.getImageVideo());
//										,count);

				responseList.add(response);
			}
			return responseList;

		} catch (BaseException e) {
			logger.error(e);	
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addUpdateGlobalForumTag(AddGlobalForumTagRequest addGlobalForumTagRequest, UserDTO userDTO) {
		logger.info("ForumServiceImpl - Inside addUpdateGlobalForumTag method");

		try {

			if (addGlobalForumTagRequest.getId() != null && addGlobalForumTagRequest.getId() != 0L
					&& addGlobalForumTagRequest.getCommunityId() != null
					&& addGlobalForumTagRequest.getTitle() != null) {
				if (tagRepository.existsById(addGlobalForumTagRequest.getId())) {

					TagStructure tagStructure = tagRepository.findById(addGlobalForumTagRequest.getId()).get();

					tagStructure = new TagStructure(addGlobalForumTagRequest.getId(),
							addGlobalForumTagRequest.getCommunityId(),
							addGlobalForumTagRequest.getTitle() != null ? addGlobalForumTagRequest.getTitle()
									: tagStructure.getTitle(),
							tagStructure.getCreatedDate(), new Date());

					tagRepository.save(tagStructure);

					return "Forum Discussion Updated";
				}
				throw new BadRequestException(ErrorMessages.NO_DATA_FOUND);
			} else {
				TagStructure tagStucture = new TagStructure(
						SequenceGenerator.generateSequence(TagStructure.SEQUENCE_NAME),
						addGlobalForumTagRequest.getCommunityId(), addGlobalForumTagRequest.getTitle(), new Date(),
						new Date());

				tagRepository.save(tagStucture);

				return "Global Forum Tag Added";
			}
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<TagStructure> getGlobalForumTags(GetGlobalForumTagsRequest getGlobalForumTagsRequest, UserDTO userDTO) {
		logger.info("ForumServiceImpl - Inside getGlobalForum method");

		try {
			if (getGlobalForumTagsRequest.getCommunityId() != null) {
				List<TagStructure> listofTags = new ArrayList<>();

				listofTags = tagRepository.findByCommunityId(getGlobalForumTagsRequest.getCommunityId());

				return listofTags;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public CommentStructure addGlobalForumComment(AddGlobalForumCommentRequest addGlobalForumCommentRequest, UserDTO userDTO) {
		logger.info("ForumServiceImpl - Inside addGlobalForumComment method");

		try {
			if (addGlobalForumCommentRequest.getGlobalForumPostId() != null
					&& addGlobalForumCommentRequest.getCommunityId() != null
					&& addGlobalForumCommentRequest.getUserId() != null
					&& addGlobalForumCommentRequest.getLanguageId() != null) {
				CommentStructure commentStructure = new CommentStructure(
						SequenceGenerator.generateSequence(CommentStructure.SEQUENCE_NAME),
						addGlobalForumCommentRequest.getGlobalForumPostId(),
						addGlobalForumCommentRequest.getCommunityId(), addGlobalForumCommentRequest.getUserId(),
						addGlobalForumCommentRequest.getUserName(), addGlobalForumCommentRequest.getLanguageId(),
						addGlobalForumCommentRequest.getIsactive(), addGlobalForumCommentRequest.getComment(),
						addGlobalForumCommentRequest.getDependentCommentId(),addGlobalForumCommentRequest.getAvatar() ,addGlobalForumCommentRequest.getCountry() ,
						new Date());

				commentRepository.save(commentStructure);

				return commentStructure;

			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetGlobalForumCommentsResponse> getGlobalForumComments(
			GetGlobalForumCommentsRequest getGlobalForumCommentsRequest, UserDTO userDTO, ResponseDTO responseDTO) {

		String communityUser = getGlobalForumCommentsRequest.getCommunityId()+"_"+getGlobalForumCommentsRequest.getUserId();
		if (getGlobalForumCommentsRequest.getCommunityId() != null && getGlobalForumCommentsRequest.getUserId() != null) {
			Query userQuery = new Query(
					Criteria.where("communityId").is(getGlobalForumCommentsRequest.getCommunityId()))
					.addCriteria(Criteria.where("_id").is(getGlobalForumCommentsRequest.getUserId()));
			userQuery.fields().include("reportedUsers");
			User user = mongoTemplate.findOne(userQuery, User.class);
			if (user != null) {
				getGlobalForumCommentsRequest.setReportedUser(user.getReportedUsers());
			}
		}
		List<GetGlobalForumCommentsResponse> golbalForumCommentsResponse = new ArrayList<>();
		Query query = new Query();
		query.addCriteria(Criteria.where("isactive").is(true));
		query.addCriteria(Criteria.where("reportedUsers").ne(communityUser));
		query.with(Sort.by(Sort.Direction.DESC, "createdDate"));
		if (null != getGlobalForumCommentsRequest.getGlobalForumCommentId()) {
			query.addCriteria(
					Criteria.where("dependentCommentId").is(getGlobalForumCommentsRequest.getGlobalForumCommentId()));
		} else {
			query.addCriteria(
					Criteria.where("globalForumPostId").is(getGlobalForumCommentsRequest.getGlobalForumPostId()))
					.addCriteria(new Criteria().orOperator(Criteria.where("dependentCommentId").exists(false),
							Criteria.where("dependentCommentId").is(0)));
		}
		
		if(getGlobalForumCommentsRequest.getReportedUser() != null && !getGlobalForumCommentsRequest.getReportedUser().isEmpty())
		{
			query.addCriteria(Criteria.where("userId").nin(getGlobalForumCommentsRequest.getReportedUser()));
		}
		responseDTO.setDataSize((int)mongoTemplate.count(query,CommentStructure.class));
		
		if (getGlobalForumCommentsRequest.getLimitFrom() != null
				&& getGlobalForumCommentsRequest.getLimitTo() != null) {

			query.skip(getGlobalForumCommentsRequest.getLimitFrom());
			query.limit(getGlobalForumCommentsRequest.getLimitTo() - getGlobalForumCommentsRequest.getLimitFrom());

		} else {
			query.limit(10);

		}
		
		List<CommentStructure> comments = mongoTemplate.find(query, CommentStructure.class);

		Set<Long> commentIds = comments.stream().map(CommentStructure::getId).collect(Collectors.toSet());

		Query dependentComments = new Query(Criteria.where("dependentCommentId").in(commentIds));
		dependentComments.addCriteria(Criteria.where("isactive").is(true));
		if(getGlobalForumCommentsRequest.getReportedUser() != null && !getGlobalForumCommentsRequest.getReportedUser().isEmpty())
		{
			dependentComments.addCriteria(Criteria.where("userId").nin(getGlobalForumCommentsRequest.getReportedUser()));
		}
		dependentComments.addCriteria(Criteria.where("reportedUsers").ne(communityUser));
		Set<Long> dependentComment = mongoTemplate.find(dependentComments, CommentStructure.class).stream()
				.map(CommentStructure::getDependentCommentId).collect(Collectors.toSet());

		for (CommentStructure comment : comments) {
			Query countQuery = new Query();
			countQuery.addCriteria(Criteria.where("dependentCommentId").is(comment.getId()));
			if(getGlobalForumCommentsRequest.getReportedUser() != null && !getGlobalForumCommentsRequest.getReportedUser().isEmpty())
			{
				countQuery.addCriteria(Criteria.where("userId").nin(getGlobalForumCommentsRequest.getReportedUser()));
			}
			countQuery.addCriteria(Criteria.where("reportedUsers").ne(communityUser));
			countQuery.addCriteria(Criteria.where("isactive").is(true));
			GetGlobalForumCommentsResponse golbalForumComments = new GetGlobalForumCommentsResponse(comment.getId(),
					comment.getGlobalForumPostId(), comment.getCommunityId(), comment.getUserId(),
					comment.getUserName(), comment.getLanguageId(), comment.getIsactive(), comment.getComment(),
					comment.getDependentCommentId(), dependentComment.contains(comment.getId()) ? true : false,
					mongoTemplate.count(countQuery, CommentStructure.class),
					(null != comment.getCommunityCommentLiked() && !comment.getCommunityCommentLiked().isEmpty()
							&& comment.getCommunityCommentLiked()
									.contains(getGlobalForumCommentsRequest.getCommunityId() + "_"
											+ getGlobalForumCommentsRequest.getUserId())) ? true : false,
					null != comment.getCommunityCommentLiked() ? comment.getCommunityCommentLiked().size() : 0,
					comment.getAvatar(), comment.getCountry());
			golbalForumCommentsResponse.add(golbalForumComments);
		}
		return golbalForumCommentsResponse;
	}

//	public int getIndex(List<ForumApprovalDetails> forumDetails, Long updateForumRequestId) {
//		int index = 0;
//		for (int d = 0; d < forumDetails.size(); d++) {
//			if (forumDetails.get(d).getForumId().equals(updateForumRequestId)) {
//				index = d;
//			}
//		}
//		return index;
//	}
	
	@Override
	public String likeDislikePost(LikeDisLikeRequest likeDisLikeRequest)
	{
		Query query = new Query(Criteria.where("_id").is(likeDisLikeRequest.getForumPostId()));
		//abc_123
		String userCommunity = likeDisLikeRequest.getCommunityId()+ "_"+ likeDisLikeRequest.getUserId();
		PostStructure post = mongoTemplate.findOne(query,PostStructure.class);
		if(!likeDisLikeRequest.getIsLike() && likeDisLikeRequest.getUserId()!=null && likeDisLikeRequest.getCommunityId()!=null)
		{
			
			Set<String> usersLiked = post.getCommunityUserLiked();
			
			if(usersLiked!=null)
			{
			
				usersLiked.remove(userCommunity);
				mongoTemplate.save(post);
			}
			return "Post DisLiked";
		}
		else
		{
			Set<String> usersLiked = post.getCommunityUserLiked();
			if(usersLiked!=null)
			{
				usersLiked.add(userCommunity);
				post.setCommunityUserLiked(usersLiked);
				mongoTemplate.save(post);
			}
			else
			{
				usersLiked = new HashSet<>();
				usersLiked.add(userCommunity);
				post.setCommunityUserLiked(usersLiked);
				mongoTemplate.save(post);
			}
			return "Post Liked";
		}
		
		
	}
	
	@Override
	public String reportedContent(ReportContentRequest reportContentRequest) {

		if (reportContentRequest.getReportedUserId() != null &&  reportContentRequest.getUserId() != null)
		{
			Query query = new Query(Criteria.where("_id").is(reportContentRequest.getUserId()));
			Long reportedUser = reportContentRequest.getReportedUserId();
			User user = mongoTemplate.findOne(query, User.class);
			Set<Long> reportedUsers = user.getReportedUsers();

			if(reportedUsers!=null)
			{
				reportedUsers.add(reportedUser);
				user.setReportedUsers(reportedUsers);
				
			}
			else
			{
				reportedUsers = new HashSet<>();
				reportedUsers.add(reportedUser);
				user.setReportedUsers(reportedUsers);
				
			}
			mongoTemplate.save(user);
			return "User Reported";
		}

		else if (reportContentRequest.getGlobalForumPostId() != null
				&& reportContentRequest.getCommunityId() != null && reportContentRequest.getUserId() != null) {
			Query query = new Query(Criteria.where("_id").is(reportContentRequest.getGlobalForumPostId()));
			String reportedUser = reportContentRequest.getCommunityId() + "_" + reportContentRequest.getUserId();
			PostStructure post = mongoTemplate.findOne(query, PostStructure.class);
			Set<String> reportedUsers = post.getReportedUsers();

			if(reportedUsers!=null)
			{
				reportedUsers.add(reportedUser);
				post.setReportedUsers(reportedUsers);
				
			}
			else
			{
				reportedUsers = new HashSet<>();
				reportedUsers.add(reportedUser);
				post.setReportedUsers(reportedUsers);
				
			}
			mongoTemplate.save(post);
			return "Post Reported";
		}

		else if (reportContentRequest.getGlobalForumCommentId() != null
				&& reportContentRequest.getCommunityId() != null && reportContentRequest.getUserId() != null) {
			Query query = new Query(Criteria.where("_id").is(reportContentRequest.getGlobalForumCommentId()));
			String reportedUser = reportContentRequest.getCommunityId() + "_" + reportContentRequest.getUserId();
			CommentStructure comment = mongoTemplate.findOne(query, CommentStructure.class);
			Set<String> reportedUsers = comment.getReportedUsers();

			if(reportedUsers!=null)
			{
				reportedUsers.add(reportedUser);
				comment.setReportedUsers(reportedUsers);
				

			}
			else
			{
				reportedUsers = new HashSet<>();
				reportedUsers.add(reportedUser);
				comment.setReportedUsers(reportedUsers);
				
			}
			mongoTemplate.save(comment);
			
			return "Comment Reported";
		}

		return null;
	}
	
	
	@Override
	public String getReportedUserDatafromFirebase(
	        GetUserDatafromFirebaseRequest getReportedUserDatafromFirebase) {
	    logger.info("Forum Service IMPL - Inside getReportedUserDatafromFirebase method");

	    try {

	        boolean condition = getReportedUserDatafromFirebase.getCommunityId() != null && true;
			// ServerConfiguration serverConfig = serverconfigurationRepo.findById(getReportedUserDatafromFirebase.getCommunityId()).get(0);
			if (condition) {
			    URL url = new URL("https://oneimpactfamilly-default-rtdb.asia-southeast1.firebasedatabase.app" + "/" + getReportedUserDatafromFirebase.getCommunityId() + "/reported.json");
			    HttpURLConnection connection = (HttpURLConnection) url.openConnection();

			    try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
			        StringBuilder sb = new StringBuilder();
			        int c;
			        while ((c = reader.read()) != -1) {
			            sb.append((char) c);
			        }
			        String response = sb.toString();
			        Map<Long,List<String>> reportedValue = new HashMap<>();
			       
			        if (response != null && !"null".equalsIgnoreCase(response)) {
			            JSONObject json = JSONObject.fromObject(response);
			            for(Object keyObj : json.keySet())
			            {
			            	 String userId = (String) keyObj;
			            	 logger.info("response {}",userId);
			            	 JSONObject userComponents = json.getJSONObject(userId);
			            	 for(Object innerObject:userComponents.keySet())
			            	 {
			            		 String component = (String) innerObject;
			                	 logger.info("response {}",userId);
			            	 }
			            }
//
//	                        ZonedDateTime userStartTime = getUserDatafromFirebaseRequest.getDateFilter() != null ? getUserDatafromFirebaseRequest.getDateFilter().getFrom().toInstant().atZone(ZoneId.systemDefault()) : null;
//	                        ZonedDateTime userEndTime = getUserDatafromFirebaseRequest.getDateFilter() != null ? getUserDatafromFirebaseRequest.getDateFilter().getTo().toInstant().atZone(ZoneId.systemDefault()) : null;

//	                        for (Object keyObj : json.keySet()) {
//	                            String userId = (String) keyObj;
//	                            JSONObject userComponents = json.getJSONObject(userId);
//
//	                            Map<String, Map<String, Object>> componentsMap = new HashMap<>();
//
//	                            for (Object componentKeyObj : userComponents.keySet()) {
//	                                String componentId = (String) componentKeyObj;
//	                                JSONObject componentDetails = userComponents.getJSONObject(componentId);
//
//	                                if (isWithinTimeFrame(componentDetails, userStartTime, userEndTime)) {
//	                                    componentsMap.put(componentId, convertToMap(componentDetails));
//	                                }
//	                            }
//
//	                            userDataMap.put(userId, componentsMap);
//	                        }

//	                        return "Data Updated";
			    }
			    } finally {
			        connection.disconnect();
			    }
			}

	        return "Data Updated";
	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}
	
	@Override
	public String deleteGlobalForumComment(@Valid DeleteCommentRequest deleteCommentRequest, UserDTO userDTO,
			ResponseDTO<String> responseDTO) {
		boolean exists = commentRepository.existsByIdAndCommunityIdAndUserId(deleteCommentRequest.getCommentId(),deleteCommentRequest.getCommunityId(),
				deleteCommentRequest.getUserId());
		if (exists) {
			try {
				commentRepository.deleteById(deleteCommentRequest.getCommentId());
				return "Comment deleted successfully";
			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
		} else
			return "Comment deletion failed";
	}

	@Override
	public String deleteGlobalForumTopic(@Valid DeleteTopicRequest deleteTopicRequest, UserDTO userDTO,
			ResponseDTO<String> responseDTO) {
		boolean exists = postRepository.existsByIdAndCommunityIdAndUserIdAndIsactiveIsTrue(deleteTopicRequest.getId(),
				deleteTopicRequest.getCommunityId(), deleteTopicRequest.getUserId());
		if (exists) {
			try {
				postRepository.deleteById(deleteTopicRequest.getId());
				commentRepository.deleteByGlobalForumPostId(deleteTopicRequest.getId());
				return "Topic deleted successfully";
			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
		} else
			return "Topic deletion failed";
	}
	
	@Override
	public String likeDislikeComment(LikeDisLikeCommentRequest likeDisLikeRequest)
	{
		Query query = new Query(Criteria.where("_id").is(likeDisLikeRequest.getCommentId()));

		String userCommunity = likeDisLikeRequest.getCommunityId()+"_"+likeDisLikeRequest.getUserId();
		CommentStructure comment = mongoTemplate.findOne(query,CommentStructure.class);
		if(!likeDisLikeRequest.getIsLike() && likeDisLikeRequest.getUserId()!=null && likeDisLikeRequest.getCommunityId()!=null)
		{
			
			Set<String> usersLiked = comment.getCommunityCommentLiked();
			
			if(usersLiked!=null)
			{
			
				usersLiked.remove(userCommunity);
				mongoTemplate.save(comment);
			}
			return "Comment DisLiked";
		}
		else
		{
			Set<String> usersLiked = comment.getCommunityCommentLiked();
			if(usersLiked!=null)
			{
				usersLiked.add(userCommunity);
				comment.setCommunityCommentLiked(usersLiked);
				mongoTemplate.save(comment);
			}
			else
			{
				usersLiked = new HashSet<>();
				usersLiked.add(userCommunity);
				comment.setCommunityCommentLiked(usersLiked);
				mongoTemplate.save(comment);
			}
			return "Comment Liked";
		}
	}
 
}
