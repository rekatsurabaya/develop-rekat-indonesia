package com.dure.imonitor.getconnected.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.collections.map.HashedMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsOperations;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.community.model.CommunitySectionLinking;
import com.dure.imonitor.community.repos.CommunitySectionLinkingRepository;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.MailUtilityDTO;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.ResponseUtils;
import com.dure.imonitor.core.utils.SendGridMailUtility;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getconnected.model.ForumChat;
import com.dure.imonitor.getconnected.model.ForumChatGroupUsers;
import com.dure.imonitor.getconnected.model.LiveChatDetails;
import com.dure.imonitor.getconnected.model.MasterAppPages;
import com.dure.imonitor.getconnected.model.MasterAvatar;
import com.dure.imonitor.getconnected.model.MasterIcon;
import com.dure.imonitor.getconnected.model.ReportedUsers;
import com.dure.imonitor.getconnected.repos.ForumChatGroupUsersRepository;
import com.dure.imonitor.getconnected.repos.ForumChatRepository;
import com.dure.imonitor.getconnected.repos.LiveChatDetailsRepository;
import com.dure.imonitor.getconnected.repos.MasterAppPagesRepository;
import com.dure.imonitor.getconnected.repos.MasterAvatarRepository;
import com.dure.imonitor.getconnected.repos.MasterIconRepository;
import com.dure.imonitor.getconnected.repos.ReportedUsersRepository;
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
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserForLiveChat;
import com.dure.imonitor.user.pojo.ForumApprovalDetails;
import com.dure.imonitor.user.pojo.LiveUserDetails;
import com.dure.imonitor.user.repos.UserForLiveChatRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.service.UserService;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;

import jakarta.validation.Valid;


@Service
public class GetConnectedServiceImpl implements GetConnectedService {
	private static final Logger logger = LogManager.getLogger(GetConnectedServiceImpl.class);
/*
	@Value("${azure.myblob.connectionstring}")
	private String connectionstring;

	@Value("${azure.myblob.container}")
	private String blobcontainer;
	
	@Value("${azure.myblob.url}")
	private String bloburl;
	
	@Value("${image.file.uploadpath}")
	private String imageUploadPath;

	@Value("${text.file.uploadpath}")
	private String textFileUploadPath;
	
	@Value("${image.file.downloadpath}")
	private String imageDownloadPath;

	@Value("${text.file.downloadpath}")
	private String textFileDownloadPath;
	
	@Value("${blob.file.uploadpath}")
	private String blobFileUploadPath;
	
	@Value("${azure.myblob.sastoken}")
	private String sasToken;*/
	
	@Value("${twilio.sid}")
	private String sid;

	@Value("${twilio.pwd}")
	private String pwd;

	@Value("${twilio.whasappnumber}")
	private String whatsappnumber;
	
	@Value("${email.caseraised.from}")
	private String mailFrom;
	
	
	@Autowired
	private ForumChatRepository forumChatRepository;
	
	@Autowired
	private MasterIconRepository masterIconRepository;
	
	@Autowired
	private MasterAvatarRepository masterAvatarRepository;
	
	@Autowired
	private MasterAppPagesRepository masterAppPagesRepository;
	
	@Autowired
	private ForumChatGroupUsersRepository forumChatGroupUsersRepository;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private MongoTemplate mongoTemplate;
	
	@Autowired
	private GridFsOperations gridFsOperations;
	
	@Autowired
	private SendGridMailUtility sendgridMailUtility;
	
	@Autowired
	private LiveChatDetailsRepository liveChatDetailsRepository;
	
	@Autowired
	private UserForLiveChatRepository userForLiveChatRepository;
	
	@Autowired
	private ReportedUsersRepository reportedUsersRepository;
	
	@Autowired
	private CommunitySectionLinkingRepository communitySectionLinkingRepository;

	@Autowired
	@Lazy
	private UserService userService;
	
	@Override
	public String addForumChatGroup(AddForumChatGroupRequest addForumChatGroupRequest, UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside addForumChatGroup method");

		try {
			if (addForumChatGroupRequest.getCommunityId() != null && addForumChatGroupRequest.getGroupName() != null && addForumChatGroupRequest.getLanguageId() != null) {
				if (!forumChatRepository.existsByCommunityIdAndGroupNameAndLanguageId(addForumChatGroupRequest.getCommunityId(), addForumChatGroupRequest.getGroupName(), addForumChatGroupRequest.getLanguageId())) {
							ForumChat forumChat = new ForumChat(SequenceGenerator.generateSequence(ForumChat.SEQUENCE_NAME),
									addForumChatGroupRequest.getCommunityId(), addForumChatGroupRequest.getGroupName(),addForumChatGroupRequest.getLabel(),
									addForumChatGroupRequest.getIconUrl() != null ? addForumChatGroupRequest.getIconUrl() : null,
									addForumChatGroupRequest.getLanguageId(),addForumChatGroupRequest.getIsModeratorRequired(),
									addForumChatGroupRequest.getIsactive(),addForumChatGroupRequest.getIsForumOpen(),
									addForumChatGroupRequest.getForumDescription(),
									addForumChatGroupRequest.getOrganisation(),
									new Date(), new Date(),
									addForumChatGroupRequest.getIsPinned(),addForumChatGroupRequest.getIsVoiceNoteEnabled()
									,addForumChatGroupRequest.getPollEnable());
							
							
							ForumChatGroupUsers forumChatGroupUsers = new ForumChatGroupUsers(SequenceGenerator.generateSequence(ForumChatGroupUsers.SEQUENCE_NAME),
									addForumChatGroupRequest.getCommunityId(), forumChat.getId(),
									addForumChatGroupRequest.getGroupCreatedBy() != null ? addForumChatGroupRequest.getGroupCreatedBy() : null,
									addForumChatGroupRequest.getForumChatGroupUsers() != null ? addForumChatGroupRequest.getForumChatGroupUsers() : null,
											
									new Date(), new Date());
							
							if(forumChat.getIsModeratorRequired()) {
								forumChat.setModeratorRoleId(addForumChatGroupRequest.getModeratorRoleId() != null ? addForumChatGroupRequest.getModeratorRoleId() : null);
								forumChat.setModeratorRoleType(addForumChatGroupRequest.getModeratorRoleType() != null ? addForumChatGroupRequest.getModeratorRoleType() : null);
								forumChat.setModeratorName(addForumChatGroupRequest.getModeratorName() != null ? addForumChatGroupRequest.getModeratorName() : null);
								forumChat.setModeratorUserId(addForumChatGroupRequest.getModeratorUserId() != null ? addForumChatGroupRequest.getModeratorUserId() : null);
							}
							
							if(addForumChatGroupRequest.getForumChatGroupUsers().size()>0) {
								List<ForumApprovalDetails> forumDetails = new ArrayList<ForumApprovalDetails>();
								Set<Long> forumGroupIds = new HashSet<Long>();
								for(User user : addForumChatGroupRequest.getForumChatGroupUsers()) {
									forumDetails = new ArrayList<ForumApprovalDetails>();
									if(userRepository.existsByIdAndCommunityId(user.getId(), addForumChatGroupRequest.getCommunityId())) {
										User updateUser = userRepository.findByIdAndCommunityId(user.getId(), addForumChatGroupRequest.getCommunityId());
										if(updateUser.getForumDetails() == null) {
											ForumApprovalDetails forumApproved = new ForumApprovalDetails();
											forumApproved.setForumId(forumChat.getId());
											forumApproved.setForumLabel(forumChat.getLabel());
											if(forumChat.getIsModeratorRequired())
												forumApproved.setForumChatApproval(true);
											else
												forumApproved.setForumChatApproval(false);
											forumApproved.setApprovedBy(forumChat.getModeratorUserId());
											forumDetails.add(forumApproved);
											updateUser.setForumDetails(forumDetails);
										}
										else {
											forumDetails = updateUser.getForumDetails();
											for(ForumApprovalDetails forumApprovedForUser : forumDetails) {
												forumGroupIds.add(forumApprovedForUser.getForumId());
											}
											if(forumGroupIds.contains(forumChat.getId())) {
												ForumApprovalDetails updateForumForUser = new ForumApprovalDetails();
												updateForumForUser.setForumId(forumChat.getId());
												updateForumForUser.setForumLabel(forumChat.getLabel());
												if(forumChat.getIsModeratorRequired()) {
													updateForumForUser.setForumChatApproval(true);
													updateForumForUser.setApprovedBy(forumChat.getModeratorUserId());
												}
												else {
													updateForumForUser.setForumChatApproval(false);
													updateForumForUser.setApprovedBy(null);
												}
												
												int index = getIndex(forumDetails,forumChat.getId());
												forumDetails.set(index,updateForumForUser);
												updateUser.setForumDetails(forumDetails);
											}
											else {
												ForumApprovalDetails updateForumForUser = new ForumApprovalDetails();
												updateForumForUser.setForumId(forumChat.getId());
												updateForumForUser.setForumLabel(forumChat.getLabel());
												if(forumChat.getIsModeratorRequired()) {
													updateForumForUser.setForumChatApproval(true);
													updateForumForUser.setApprovedBy(forumChat.getModeratorUserId());
												}
												else {
													updateForumForUser.setForumChatApproval(false);
													updateForumForUser.setApprovedBy(null);
												}
												forumDetails.add(updateForumForUser);
												updateUser.setForumDetails(forumDetails);
											}
										}
										userService.save(updateUser);
									}
								}
							}
							
							forumChatRepository.save(forumChat);
							
							forumChatGroupUsersRepository.save(forumChatGroupUsers);
							
					return DashboardMessages.ADD_FORUM_CHAT_GROUP;
				}
				throw new BadRequestException(ErrorMessages.DUPLICATE_ENTRY);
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
	public String updateForumChatGroup(UpdateForumChatGroupRequest updateForumChatGroupRequest, UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside updateForumChatGroup method");

		try {
			if (updateForumChatGroupRequest.getId() != 0L && updateForumChatGroupRequest.getCommunityId() != null && updateForumChatGroupRequest.getGroupName() != null && updateForumChatGroupRequest.getLanguageId() != null) {
				if (forumChatRepository.existsByIdAndCommunityId(updateForumChatGroupRequest.getId(), updateForumChatGroupRequest.getCommunityId())) {
					
							ForumChat forumChat = forumChatRepository.findById(updateForumChatGroupRequest.getId()).get();
							
							ForumChatGroupUsers forumChatGroupUsers = forumChatGroupUsersRepository.findByCommunityIdAndForumchatid(updateForumChatGroupRequest.getCommunityId(), updateForumChatGroupRequest.getId());

							List<Long> selectedUserIdsForForum = new ArrayList<Long>();
							List<Long> nonSelectedUserIdsForForum = new ArrayList<Long>();
							List<Long> existingUserIdsForForum = new ArrayList<Long>();
							List<Long> requestedUserIdsForForum = new ArrayList<Long>();
							
							List<User> updateUsersForApproval = new ArrayList<User>();
							List<User> rejectedUsersForApproval = new ArrayList<User>();
							
						
							if(updateForumChatGroupRequest.getForumChatGroupUsers().size()>0) {
								if(forumChatGroupUsers.getForumChatGroupUsers() != null) {
									if(forumChatGroupUsers.getForumChatGroupUsers().size()>0) {
										for(int i=0;i<forumChatGroupUsers.getForumChatGroupUsers().size();i++) {
											existingUserIdsForForum.add(forumChatGroupUsers.getForumChatGroupUsers().get(i).getId());
										}
										for(int j=0;j<updateForumChatGroupRequest.getForumChatGroupUsers().size();j++) {
											requestedUserIdsForForum.add(updateForumChatGroupRequest.getForumChatGroupUsers().get(j).getId());
										}
										selectedUserIdsForForum = new ArrayList<>(requestedUserIdsForForum);
										selectedUserIdsForForum.containsAll(existingUserIdsForForum);
										
										for(Long l: selectedUserIdsForForum) {
											User users = new User();
											users.setId(l);
											updateUsersForApproval.add(users);
										}
										
										nonSelectedUserIdsForForum = new ArrayList<>(existingUserIdsForForum);
										nonSelectedUserIdsForForum.removeAll(requestedUserIdsForForum);
										
										for(Long l: nonSelectedUserIdsForForum) {
											User users = new User();
											users.setId(l);
											rejectedUsersForApproval.add(users);
										}
									}
									else {
										for(int j=0;j<updateForumChatGroupRequest.getForumChatGroupUsers().size();j++) {
											requestedUserIdsForForum.add(updateForumChatGroupRequest.getForumChatGroupUsers().get(j).getId());
										}
										selectedUserIdsForForum = new ArrayList<>(requestedUserIdsForForum);
										for(Long l: selectedUserIdsForForum) {
											User users = new User();
											users.setId(l);
											updateUsersForApproval.add(users);
										}
									}
								}
								else {
									for(int j=0;j<updateForumChatGroupRequest.getForumChatGroupUsers().size();j++) {
										requestedUserIdsForForum.add(updateForumChatGroupRequest.getForumChatGroupUsers().get(j).getId());
									}
									selectedUserIdsForForum = new ArrayList<>(requestedUserIdsForForum);
									for(Long l: selectedUserIdsForForum) {
										User users = new User();
										users.setId(l);
										updateUsersForApproval.add(users);
									}
								}
							}
							
							//ispinnedadded
							forumChat = new ForumChat(updateForumChatGroupRequest.getId(),updateForumChatGroupRequest.getCommunityId(),
									updateForumChatGroupRequest.getGroupName() != null ? updateForumChatGroupRequest.getGroupName() : forumChat.getGroupName(),
									updateForumChatGroupRequest.getLabel() != null ? updateForumChatGroupRequest.getLabel() : forumChat.getLabel(),		
									updateForumChatGroupRequest.getIconUrl() != null ? updateForumChatGroupRequest.getIconUrl() : forumChat.getIconUrl(),
									updateForumChatGroupRequest.getLanguageId() != null ? updateForumChatGroupRequest.getLanguageId() : forumChat.getLanguageId(),
									updateForumChatGroupRequest.getIsModeratorRequired() != null ? updateForumChatGroupRequest.getIsModeratorRequired() : forumChat.getIsModeratorRequired(),
								    updateForumChatGroupRequest.getIsactive(),updateForumChatGroupRequest.getIsForumOpen(),
								    updateForumChatGroupRequest.getForumDescription(),
									updateForumChatGroupRequest.getOrganisation(), forumChat.getCreatedDate(), new Date(),forumChat.getIsPinned()!=null?forumChat.getIsPinned():Boolean.FALSE,
									updateForumChatGroupRequest.getIsVoiceNoteEnabled() != null ? updateForumChatGroupRequest.getIsVoiceNoteEnabled() : Boolean.FALSE,
											updateForumChatGroupRequest.getPollEnable());
							
							forumChatGroupUsers = new ForumChatGroupUsers(forumChatGroupUsers.getId(),
									updateForumChatGroupRequest.getCommunityId(), updateForumChatGroupRequest.getId(),
									updateForumChatGroupRequest.getGroupCreatedBy() != null ? updateForumChatGroupRequest.getGroupCreatedBy() : forumChatGroupUsers.getGroupCreatedBy(),
									updateUsersForApproval != null ? updateUsersForApproval : forumChatGroupUsers.getForumChatGroupUsers(),
									forumChatGroupUsers.getCreatedDate(), new Date());
							
							
							if(forumChat.getIsModeratorRequired()) {
								forumChat.setModeratorRoleId(updateForumChatGroupRequest.getModeratorRoleId() != null ? updateForumChatGroupRequest.getModeratorRoleId() : null);
								forumChat.setModeratorRoleType(updateForumChatGroupRequest.getModeratorRoleType() != null ? updateForumChatGroupRequest.getModeratorRoleType() : null);
								forumChat.setModeratorName(updateForumChatGroupRequest.getModeratorName() != null ? updateForumChatGroupRequest.getModeratorName() : null);
								forumChat.setModeratorUserId(updateForumChatGroupRequest.getModeratorUserId() != null ? updateForumChatGroupRequest.getModeratorUserId() : null);
							}
							
							
							if(updateUsersForApproval.size()>0) {
								List<ForumApprovalDetails> forumDetails = new ArrayList<ForumApprovalDetails>();
								Set<Long> forumGroupIds = new HashSet<Long>();
								for(User user : updateUsersForApproval) {
									forumDetails = new ArrayList<ForumApprovalDetails>();
									if(userRepository.existsByIdAndCommunityId(user.getId(), updateForumChatGroupRequest.getCommunityId())) {
										User updateUser = userRepository.findByIdAndCommunityId(user.getId(), updateForumChatGroupRequest.getCommunityId());
										if(updateUser.getForumDetails() == null) {
											ForumApprovalDetails forumApproved = new ForumApprovalDetails();
											forumApproved.setForumId(forumChat.getId());
											forumApproved.setForumLabel(forumChat.getLabel());
											if(forumChat.getIsModeratorRequired())
												forumApproved.setForumChatApproval(true);
											else
												forumApproved.setForumChatApproval(false);
											forumApproved.setApprovedBy(forumChat.getModeratorUserId());
											forumDetails.add(forumApproved);
											updateUser.setForumDetails(forumDetails);
										}
										else {
											forumDetails = updateUser.getForumDetails();
											for(ForumApprovalDetails forumApprovedForUser : forumDetails) {
												forumGroupIds.add(forumApprovedForUser.getForumId());
											}
											if(forumGroupIds.contains(updateForumChatGroupRequest.getId())) {
												ForumApprovalDetails updateForumForUser = new ForumApprovalDetails();
												updateForumForUser.setForumId(forumChat.getId());
												updateForumForUser.setForumLabel(forumChat.getLabel());
												if(forumChat.getIsModeratorRequired()) {
													updateForumForUser.setForumChatApproval(true);
													updateForumForUser.setApprovedBy(forumChat.getModeratorUserId());
												}
												else {
													updateForumForUser.setForumChatApproval(false);
													updateForumForUser.setApprovedBy(null);
												}
												
												int index = getIndex(forumDetails,updateForumChatGroupRequest.getId());
												forumDetails.set(index,updateForumForUser);
												updateUser.setForumDetails(forumDetails);
											}
											else {
												ForumApprovalDetails updateForumForUser = new ForumApprovalDetails();
												updateForumForUser.setForumId(forumChat.getId());
												updateForumForUser.setForumLabel(forumChat.getLabel());
												if(forumChat.getIsModeratorRequired()) {
													updateForumForUser.setForumChatApproval(true);
													updateForumForUser.setApprovedBy(forumChat.getModeratorUserId());
												}
												else {
													updateForumForUser.setForumChatApproval(false);
													updateForumForUser.setApprovedBy(null);
												}
												forumDetails.add(updateForumForUser);
												updateUser.setForumDetails(forumDetails);
											}
										}
										userService.save(updateUser);
									}
								}
							}
							if(rejectedUsersForApproval.size()>0) {
								List<ForumApprovalDetails> forumDetails = new ArrayList<ForumApprovalDetails>();
								Set<Long> forumGroupIds = new HashSet<Long>();
								for(User user : rejectedUsersForApproval) {
									forumDetails = new ArrayList<ForumApprovalDetails>();
									if(userRepository.existsByIdAndCommunityId(user.getId(), updateForumChatGroupRequest.getCommunityId())) {
										User updateUser = userRepository.findByIdAndCommunityId(user.getId(), updateForumChatGroupRequest.getCommunityId());
										if(updateUser.getForumDetails() == null) {
											ForumApprovalDetails forumApproved = new ForumApprovalDetails();
											forumApproved.setForumId(forumChat.getId());
											forumApproved.setForumLabel(forumChat.getLabel());
											forumApproved.setForumChatApproval(false);
											forumApproved.setApprovedBy(forumChat.getModeratorUserId());
											forumDetails.add(forumApproved);
											updateUser.setForumDetails(forumDetails);
										}
										else {
											forumDetails = updateUser.getForumDetails();
											for(ForumApprovalDetails forumApprovedForUser : forumDetails) {
												forumGroupIds.add(forumApprovedForUser.getForumId());
											}
											if(forumGroupIds.contains(updateForumChatGroupRequest.getId())) {
												ForumApprovalDetails updateForumForUser = new ForumApprovalDetails();
												updateForumForUser.setForumId(forumChat.getId());
												updateForumForUser.setForumLabel(forumChat.getLabel());
												if(forumChat.getIsModeratorRequired()) {
													updateForumForUser.setForumChatApproval(false);
													updateForumForUser.setApprovedBy(forumChat.getModeratorUserId());
												}
												else {
													updateForumForUser.setForumChatApproval(false);
													updateForumForUser.setApprovedBy(null);
												}
												int index = getIndex(forumDetails,updateForumChatGroupRequest.getId());
												forumDetails.set(index,updateForumForUser);
												updateUser.setForumDetails(forumDetails);
											}
											else {
												ForumApprovalDetails updateForumForUser = new ForumApprovalDetails();
												updateForumForUser.setForumId(forumChat.getId());
												updateForumForUser.setForumLabel(forumChat.getLabel());
												if(forumChat.getIsModeratorRequired()) {
													updateForumForUser.setForumChatApproval(false);
													updateForumForUser.setApprovedBy(forumChat.getModeratorUserId());
												}
												else {
													updateForumForUser.setForumChatApproval(false);
													updateForumForUser.setApprovedBy(null);
												}
												forumDetails.add(updateForumForUser);
												updateUser.setForumDetails(forumDetails);
											}
										}
										userService.save(updateUser);
									}
								}
							}
							
							forumChatRepository.save(forumChat);
							
							forumChatGroupUsersRepository.save(forumChatGroupUsers);
							
							return DashboardMessages.UPDATE_FORUM_CHAT_GROUP;
				}
				throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
			}
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetForumChatGroupByCommunityIdResponse> getForumChatGroupByCommunityId(
			GetForumChatGroupByCommunityIdRequest getForumChatGroupByCommunityIdRequest, UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside getForumChatGroupByCommunityId method");
		List<ForumChat> listOfForumChatGroup = new ArrayList<ForumChat>();

		try {
			if (getForumChatGroupByCommunityIdRequest.getCommunityId() != null) {
				if(getForumChatGroupByCommunityIdRequest.getIsactive() != null)
					listOfForumChatGroup = forumChatRepository.findByCommunityIdAndLanguageIdAndIsactive(getForumChatGroupByCommunityIdRequest.getCommunityId(),getForumChatGroupByCommunityIdRequest.getLanguageId(), getForumChatGroupByCommunityIdRequest.getIsactive());	
				else if(getForumChatGroupByCommunityIdRequest.getIsactive() == null)
					listOfForumChatGroup = forumChatRepository.findByCommunityIdAndLanguageId(getForumChatGroupByCommunityIdRequest.getCommunityId(),getForumChatGroupByCommunityIdRequest.getLanguageId());
				
				if(getForumChatGroupByCommunityIdRequest.getUserId()!=null) {
					List<ForumChat> listOfForumChatGrouptemp = new ArrayList<ForumChat>();
					
					for(ForumChat chat : listOfForumChatGroup) {
						
						if(chat!=null && chat.getOrganisation()==null) {
							listOfForumChatGrouptemp.add(chat);
						}
						
						else {
						ForumChatGroupUsers forumChatGroupUsers = forumChatGroupUsersRepository.findByCommunityIdAndForumchatid(chat.getCommunityId(),chat.getId());
						if(forumChatGroupUsers!=null && forumChatGroupUsers.getForumChatGroupUsers()!=null && !forumChatGroupUsers.getForumChatGroupUsers().isEmpty()) {
							for(User user : forumChatGroupUsers.getForumChatGroupUsers()) {
								if(user!=null && user.getId()!=null && (long)user.getId()==(long)getForumChatGroupByCommunityIdRequest.getUserId()) {
									listOfForumChatGrouptemp.add(chat);
							}
						}
					/*	User user = userRepository.findByIdAndCommunityId(getForumChatGroupByCommunityIdRequest.getUserId(), chat.getCommunityId());
						if(user!=null && forumChatGroupUsers.getForumChatGroupUsers().contains(user)){
							listOfForumChatGrouptemp.add(chat);*/
							}
					}}
					
					listOfForumChatGroup = listOfForumChatGrouptemp;
				}
				if (Objects.nonNull(listOfForumChatGroup) && listOfForumChatGroup.size() > 0)
	                return ResponseUtils.getForumChatGroupByCommunityIdResponse(listOfForumChatGroup.stream().map(ForumChat::getForumChatDTO).collect(Collectors.toList()));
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
	public GetForumChatGroupUsersByForumChatIdResponse getForumChatGroupUsersByForumChatId(
			GetForumChatGroupByForumChatIdRequest getForumChatGroupByForumChatIdRequest, UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside getForumChatGroupUsersByForumChatId method");
		try {
			if (getForumChatGroupByForumChatIdRequest.getForumchatid() != 0L) {

				GetForumChatGroupUsersByForumChatIdResponse getForumChatGroupUsersByForumChatIdResponse = new GetForumChatGroupUsersByForumChatIdResponse();

				ForumChatGroupUsers forumChatGroupUsers = forumChatGroupUsersRepository.findByCommunityIdAndForumchatid(
						getForumChatGroupByForumChatIdRequest.getCommunityId(),
						getForumChatGroupByForumChatIdRequest.getForumchatid());

				if (Objects.nonNull(forumChatGroupUsers))
					getForumChatGroupUsersByForumChatIdResponse.setForumChatGroupUsers(forumChatGroupUsers);

				return getForumChatGroupUsersByForumChatIdResponse;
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
	public String addIconByCommunityId(AddIconByCommunityRequest addIconByCommunityRequest, UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside addIconByCommunityId method");

		try {
			if (addIconByCommunityRequest.getCommunityId() != null && addIconByCommunityRequest.getIconUrl() != null && addIconByCommunityRequest.getIconName() != null) {
				if (!masterIconRepository.existsByCommunityIdAndIconName(addIconByCommunityRequest.getCommunityId(), addIconByCommunityRequest.getIconName())) {
					MasterIcon masterIcon = new MasterIcon(SequenceGenerator.generateSequence(MasterIcon.SEQUENCE_NAME),
							addIconByCommunityRequest.getCommunityId(), 
							addIconByCommunityRequest.getIconUrl() != null ? addIconByCommunityRequest.getIconUrl() : null,
							addIconByCommunityRequest.getIconName() != null ? addIconByCommunityRequest.getIconName() : null,
							addIconByCommunityRequest.getIsactive(),
							new Date(), new Date());
					masterIconRepository.save(masterIcon);

					return DashboardMessages.ADD_ICONS;
				}
				throw new NotFoundException(ErrorMessages.DUPLICATE_ENTRY);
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
	public String updateIconByCommunityId(UpdateIconByCommunityRequest updateIconByCommunityRequest,
			UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside updateIconByCommunityId method");

		try {
			if (updateIconByCommunityRequest.getId() != 0L && updateIconByCommunityRequest.getCommunityId() != null && updateIconByCommunityRequest.getIconUrl() != null && updateIconByCommunityRequest.getIconName() != null) {
				if (masterIconRepository.existsByIdAndCommunityId(updateIconByCommunityRequest.getId(), updateIconByCommunityRequest.getCommunityId())) {
					MasterIcon masterIcon = masterIconRepository.findById(updateIconByCommunityRequest.getId()).get();

					masterIcon = new MasterIcon(updateIconByCommunityRequest.getId(),updateIconByCommunityRequest.getCommunityId(),
							updateIconByCommunityRequest.getIconUrl() != null ? updateIconByCommunityRequest.getIconUrl() : masterIcon.getIconUrl(),
							updateIconByCommunityRequest.getIconName() != null ? updateIconByCommunityRequest.getIconName() : masterIcon.getIconName(),
							updateIconByCommunityRequest.getIsactive() != null ? updateIconByCommunityRequest.getIsactive() : masterIcon.getIsactive(),
							masterIcon.getCreatedDate(), new Date());
					masterIconRepository.save(masterIcon);

					return DashboardMessages.UPDATE_ICONS;
				}
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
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
	public List<GetIconByCommunityIdResponse> getIconByCommunityId(
			GetIconByCommunityIdRequest getIconByCommunityIdRequest, UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside getIconByCommunityId method");

		try {
			if (getIconByCommunityIdRequest.getCommunityId() != null && getIconByCommunityIdRequest.getIsactive() != null ) {
				List<MasterIcon> listOfIcon = masterIconRepository.findByCommunityIdAndIsactive(getIconByCommunityIdRequest.getCommunityId(),getIconByCommunityIdRequest.getIsactive());
				
				if (Objects.nonNull(listOfIcon) && listOfIcon.size() > 0)
	                return ResponseUtils.getIconByCommunityIdResponse(listOfIcon.stream().map(MasterIcon::getMasterIconDTO).collect(Collectors.toList()));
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
	public String addAppPagesByCommunityId(AddAppPagesByCommunityRequest addAppPagesByCommunityRequest,
			UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside addAvatarByCommunityId method");

		try {
			if (addAppPagesByCommunityRequest.getCommunityId() != null && addAppPagesByCommunityRequest.getAppPageName() != null) {
				if (!masterAppPagesRepository.existsByCommunityIdAndAppPageName(addAppPagesByCommunityRequest.getCommunityId(), addAppPagesByCommunityRequest.getAppPageName())) {
					MasterAppPages masterAppPages = new MasterAppPages(SequenceGenerator.generateSequence(MasterAppPages.SEQUENCE_NAME),
							addAppPagesByCommunityRequest.getCommunityId(), 
							addAppPagesByCommunityRequest.getAppPageName(),
							addAppPagesByCommunityRequest.getIsactive() != null ? addAppPagesByCommunityRequest.getIsactive() : false, 
							new Date(), new Date());
					masterAppPagesRepository.save(masterAppPages);

					return DashboardMessages.ADD_APP_PAGES;
				}

				throw new BadRequestException(ErrorMessages.DUPLICATE_ENTRY);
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
	public String updateAppPagesByCommunityId(UpdateAppPagesByCommunityRequest updateAppPagesByCommunityRequest,
			UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside updateAppPagesByCommunityId method");

		try {
			if (updateAppPagesByCommunityRequest.getId() != 0L && updateAppPagesByCommunityRequest.getCommunityId() != null && updateAppPagesByCommunityRequest.getAppPageName() != null) {
				if (masterAppPagesRepository.existsByIdAndCommunityId(updateAppPagesByCommunityRequest.getId(), updateAppPagesByCommunityRequest.getCommunityId())) {
					MasterAppPages masterAppPages = masterAppPagesRepository.findById(updateAppPagesByCommunityRequest.getId()).get();

					masterAppPages = new MasterAppPages(updateAppPagesByCommunityRequest.getId(),updateAppPagesByCommunityRequest.getCommunityId(),
							updateAppPagesByCommunityRequest.getAppPageName() != null ? updateAppPagesByCommunityRequest.getAppPageName() : masterAppPages.getAppPageName(),
							updateAppPagesByCommunityRequest.getIsactive() != null ? updateAppPagesByCommunityRequest.getIsactive() : false,
							masterAppPages.getCreatedDate(), new Date());
					masterAppPagesRepository.save(masterAppPages);

					return DashboardMessages.UPDATE_APP_PAGES;
				}
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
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
	public List<GetAppPagesByCommunityIdResponse> getAppPagesByCommunityId(
			@Valid GetAppPagesByCommunityIdRequest getAppPagesByCommunityIdRequest, UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside getAppPagesByCommunityId method");

		try {
			if (getAppPagesByCommunityIdRequest.getCommunityId() != null ) {
				List<MasterAppPages> listOfAppPages = masterAppPagesRepository.findByCommunityId(getAppPagesByCommunityIdRequest.getCommunityId());
				
				if (Objects.nonNull(listOfAppPages) && listOfAppPages.size() > 0)
	                return ResponseUtils.getAppPagesByCommunityIdResponse(listOfAppPages.stream().map(MasterAppPages::getMasterAppPagesDTO).collect(Collectors.toList()));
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
	public String addAvatarByCommunityId(AddAvatarByCommunityIdRequest addAvatarByCommunityIdRequest, UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside addAvatarByCommunityId method");

		try {
			if (addAvatarByCommunityIdRequest.getCommunityId() != null && addAvatarByCommunityIdRequest.getUrlOfImage() != null && addAvatarByCommunityIdRequest.getNameOfAvatar() != null) {
				if (!masterAvatarRepository.existsByCommunityIdAndNameOfAvatar(addAvatarByCommunityIdRequest.getCommunityId(), addAvatarByCommunityIdRequest.getNameOfAvatar())) {
					MasterAvatar masterAvatar = new MasterAvatar(SequenceGenerator.generateSequence(MasterAvatar.SEQUENCE_NAME),
							addAvatarByCommunityIdRequest.getCommunityId(), 
							addAvatarByCommunityIdRequest.getNameOfAvatar() != null ? addAvatarByCommunityIdRequest.getNameOfAvatar() : null,
							addAvatarByCommunityIdRequest.getUrlOfImage() != null ? addAvatarByCommunityIdRequest.getUrlOfImage() : null,		
							addAvatarByCommunityIdRequest.getIsactive() != null ? addAvatarByCommunityIdRequest.getIsactive() : null,
							new Date(), new Date());
					masterAvatarRepository.save(masterAvatar);

					return DashboardMessages.ADD_AVATAR;
				}
				throw new BadRequestException(ErrorMessages.DUPLICATE_ENTRY);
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
	public String updateAvatarByCommunityId(UpdateAvatarByCommunityRequest updateAvatarByCommunityRequest,
			UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside updateAvatarByCommunityId method");

		try {
			if (updateAvatarByCommunityRequest.getId() != 0L && updateAvatarByCommunityRequest.getCommunityId() != null && updateAvatarByCommunityRequest.getUrlOfImage() != null && updateAvatarByCommunityRequest.getNameOfAvatar() != null) {
				if (masterAvatarRepository.existsByIdAndCommunityId(updateAvatarByCommunityRequest.getId(), updateAvatarByCommunityRequest.getCommunityId())) {
					MasterAvatar masterAvatar = masterAvatarRepository.findById(updateAvatarByCommunityRequest.getId()).get();

					masterAvatar = new MasterAvatar(updateAvatarByCommunityRequest.getId(),updateAvatarByCommunityRequest.getCommunityId(),
							updateAvatarByCommunityRequest.getNameOfAvatar() != null ? updateAvatarByCommunityRequest.getNameOfAvatar() : masterAvatar.getNameOfAvatar(),
							updateAvatarByCommunityRequest.getUrlOfImage() != null ? updateAvatarByCommunityRequest.getUrlOfImage() : masterAvatar.getUrlOfImage(),
							updateAvatarByCommunityRequest.getIsactive() != null ? updateAvatarByCommunityRequest.getIsactive() : true,
							masterAvatar.getCreatedDate(), new Date());
					masterAvatarRepository.save(masterAvatar);

					return DashboardMessages.UPDATE_AVATAR;
				}
				throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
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
	public List<GetAvatarByCommunityIdResponse> getAvatarByCommunityId(
			GetAvatarByCommunityIdRequest getAvatarByCommunityIdRequest, UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside getAvatarByCommunityId method");

		try {
			if (getAvatarByCommunityIdRequest.getCommunityId() != null) {
				List<MasterAvatar> listOfAvatar= masterAvatarRepository.findByCommunityIdAndIsactive(getAvatarByCommunityIdRequest.getCommunityId(), getAvatarByCommunityIdRequest.getIsactive());
				
				if (Objects.nonNull(listOfAvatar) && listOfAvatar.size() > 0)
	                return ResponseUtils.getAvatarByCommunityIdResponse(listOfAvatar.stream().map(MasterAvatar::getMasterAvatarDTO).collect(Collectors.toList()));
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
	public List<GetUsersForForumChatByCommunityIdResponse> getUsersForForumChatByCommunityId(
			GetUsersForForumChatByCommunityIdRequest getUsersForForumChatByCommunityIdRequest, UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside getUsersForForumChatByCommunityId method");

		try {
			if (getUsersForForumChatByCommunityIdRequest.getCommunityId() != null) {
				List<String> roleType = Constants.APPLICANT_ROLE_TYPE;
				List<User> listOfUser = new ArrayList<User>();
				
				if(getUsersForForumChatByCommunityIdRequest.getForumChatApproval() != null)
					listOfUser= userRepository.findByCommunityIdAndRoleTypeInAndForumDetails_ForumChatApproval(getUsersForForumChatByCommunityIdRequest.getCommunityId(),roleType,getUsersForForumChatByCommunityIdRequest.getForumChatApproval() != null ? getUsersForForumChatByCommunityIdRequest.getForumChatApproval() : false);
				else
					listOfUser= userRepository.findByCommunityIdAndRoleTypeIn(getUsersForForumChatByCommunityIdRequest.getCommunityId(), roleType);
				
				if (Objects.nonNull(listOfUser) && listOfUser.size() > 0)
	                return ResponseUtils.getUsersForForumChatByCommunityIdResponse(listOfUser.stream().map(User::getUserDTO).collect(Collectors.toList()));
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
	public GetAuditingLogsUsingCommunityIdResponse getAuditingLogsUsingCommunityId(
			@Valid GetAuditingLogsUsingCommunityIdRequest getAuditingLogsUsingCommunityIdRequest, UserDTO userDTO) {
		
		return null;
		/*
		logger.info("GetConnectedServiceImpl - Inside getAuditingLogsUsingCommunityId method");
		GetAuditingLogsUsingCommunityIdResponse getAuditingLogsUsingCommunityIdResponse = new GetAuditingLogsUsingCommunityIdResponse();
		JSONObject responseObject = new JSONObject();
		try {
			List<JSONObject> responseArray = new ArrayList<JSONObject>();
			JSONObject valuesObject = new JSONObject();
			Set<String> values = new HashSet<String>();
			List <Object> valuesList = new ArrayList <Object> ();
			List<String> typesOfSnapshots = new ArrayList<String>();
			typesOfSnapshots.add("INITIAL");
			typesOfSnapshots.add("UPDATE");
			typesOfSnapshots.add("TERMINAL");
			for (int i = 0; i < typesOfSnapshots.size(); i++) {
				responseArray = new ArrayList<JSONObject>();
				QueryBuilder queryBuilder = QueryBuilder.byClass(ForumChat.class).withSnapshotType(SnapshotType.valueOf(typesOfSnapshots.get(i)));
				List<CdoSnapshot> changes = javers.findSnapshots(queryBuilder.build());
				for (CdoSnapshot change : changes) {
					if(change.getState().getPropertyValue("communityId").toString().equalsIgnoreCase(getAuditingLogsUsingCommunityIdRequest.getCommunityId())) {
						CdoSnapshotState object  = change.getState();
						values = object.getPropertyNames();
						valuesList = Arrays.asList(values.toArray());
						valuesObject = new JSONObject();
						for(int j = 0; j < valuesList.size(); j++){
							valuesObject.put(valuesList.get(j).toString(),object.getPropertyValue(valuesList.get(j).toString()));
						}
						responseArray.add(valuesObject);
					}
				}
				responseObject.put(typesOfSnapshots.get(i), responseArray);
				getAuditingLogsUsingCommunityIdResponse.setResponseObject(responseObject);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return getAuditingLogsUsingCommunityIdResponse;
	*/}

	@Override
	public String cloneForumGroupDataUsingCommunityId(@Valid CloneForumGroupDataUsingCommunityIdRequest cloneForumGroupDataUsingCommunityIdRequest,
			UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside cloneForumGroupDataUsingCommunityIdRequest method");

		try {
			if (cloneForumGroupDataUsingCommunityIdRequest.getCommunityId() != null && cloneForumGroupDataUsingCommunityIdRequest.getTargetCommunityId() != null ) {
				if (forumChatRepository.existsByCommunityIdAndLanguageId(cloneForumGroupDataUsingCommunityIdRequest.getCommunityId(),cloneForumGroupDataUsingCommunityIdRequest.getDefaultLanguageId()) && !forumChatRepository.existsByCommunityIdAndLanguageId(cloneForumGroupDataUsingCommunityIdRequest.getTargetCommunityId(),cloneForumGroupDataUsingCommunityIdRequest.getTargetLanguageId())){
					List<ForumChat> forumChatOfGlobalCommunity = forumChatRepository.findByCommunityIdAndLanguageIdAndIsactive(cloneForumGroupDataUsingCommunityIdRequest.getCommunityId(), cloneForumGroupDataUsingCommunityIdRequest.getDefaultLanguageId(),true);
					
					for(ForumChat fc :forumChatOfGlobalCommunity)
					{
						ForumChat forumChat = new ForumChat(SequenceGenerator.generateSequence(ForumChat.SEQUENCE_NAME),
								cloneForumGroupDataUsingCommunityIdRequest.getTargetCommunityId(), fc.getGroupName(),fc.getLabel(),
								fc.getIconUrl() != null ? fc.getIconUrl() : null,
								cloneForumGroupDataUsingCommunityIdRequest.getTargetLanguageId(),fc.getIsModeratorRequired(),
								fc.getIsactive(), Boolean.TRUE,
								fc.getForumDescription(),null,
								new Date(), new Date(),Boolean.FALSE,Boolean.FALSE,Boolean.FALSE);
						//ispinnedadded
						ForumChatGroupUsers forumChatGroupUsers = new ForumChatGroupUsers(SequenceGenerator.generateSequence(ForumChatGroupUsers.SEQUENCE_NAME),
								cloneForumGroupDataUsingCommunityIdRequest.getTargetCommunityId(), forumChat.getId(),
								null,null,
								new Date(), new Date());
						
						forumChatRepository.save(forumChat);
						
						forumChatGroupUsersRepository.save(forumChatGroupUsers);
					}

					return DashboardMessages.MSG_CLONE_GLOBAL_DATA;
				}
				throw new NotFoundException(ErrorMessages.DUPLICATE_ENTRY);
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
	public String cloneAvatarDataUsingCommunityId(@Valid CloneAvatarDataUsingCommunityIdRequest cloneAvatarDataUsingCommunityIdRequest,
			UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside cloneAvatarDataUsingCommunityId method");

		try {
			boolean condition = cloneAvatarDataUsingCommunityIdRequest.getCommunityId() != null && cloneAvatarDataUsingCommunityIdRequest.getTargetCommunityId() != null && masterAvatarRepository.existsByCommunityId(cloneAvatarDataUsingCommunityIdRequest.getCommunityId()) && !masterAvatarRepository.existsByCommunityId(cloneAvatarDataUsingCommunityIdRequest.getTargetCommunityId());
			if (condition ) {
				List<MasterAvatar> avatarOfGlobalCommunity = masterAvatarRepository.findByCommunityIdAndIsactive(cloneAvatarDataUsingCommunityIdRequest.getCommunityId(),true);
				
				for(MasterAvatar avatar : avatarOfGlobalCommunity)
				{
					MasterAvatar masterAvatar = new MasterAvatar(SequenceGenerator.generateSequence(MasterAvatar.SEQUENCE_NAME),
					cloneAvatarDataUsingCommunityIdRequest.getTargetCommunityId(), 
					avatar.getNameOfAvatar() != null ? avatar.getNameOfAvatar() : null,
					avatar.getUrlOfImage() != null ? avatar.getUrlOfImage() : null,		
					avatar.getIsactive() != null ? avatar.getIsactive() : null,
					new Date(), new Date());
					masterAvatarRepository.save(masterAvatar);
				}
				
			}
			return DashboardMessages.MSG_CLONE_GLOBAL_DATA;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	/*
	private BlobContainerClient containerClient() {
        BlobServiceClient serviceClient = new BlobServiceClientBuilder().
                connectionString(connectionstring).sasToken(sasToken).buildClient();
        BlobContainerClient container = serviceClient.getBlobContainerClient(blobcontainer);
        return container;
    }

    public List<String> listFiles() {
    	logger.info("List blobs BEGIN");
        BlobContainerClient container = containerClient();
        List <String> list = new ArrayList<String>();
        for (BlobItem blobItem : container.listBlobs()) {
        	list.add(bloburl.concat(blobItem.getName()));
        }
        logger.info("List blobs END");
        return list;
    }

    public ByteArrayOutputStream downloadFile(String blobitem) {
    	logger.info("Download BEGIN {}", blobitem);
        BlobContainerClient containerClient = containerClient();
        BlobClient blobClient = containerClient.getBlobClient(blobitem);
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        blobClient.download(os);
        logger.info("Download END");
        return os;
    }

    public String storeFile(String filename, InputStream content, long length) {
    	logger.info("Azure store file BEGIN {}", filename);
        BlobClient client = containerClient().getBlobClient(filename);
        if (client.exists()) {
        	logger.warn("The file was already located on azure");
        } else {
            client.uploadFromFile(filename);
        }

        logger.info("Azure store file END");
        return "File uploaded with success!";
    }
*/
	@Override
	public UploadBlobFileResponse uploadBlobFile(MultipartFile[] file) {
		UploadBlobFileResponse uploadBlobFileResponse = new UploadBlobFileResponse();
		List<String> blobUrls = new ArrayList<String>();
		try {/*
			if(file.length>0)
			{
				for(int i=0;i<file.length;i++)
				{
					BlobClient client = containerClient().getBlobClient(FilenameUtils.getBaseName(file[i].getOriginalFilename())+"_"+java.util.UUID.randomUUID()+"."+ FilenameUtils.getExtension(file[i].getOriginalFilename()));
			        if (client.exists()) {
			        	logger.warn("The file was already located on azure");
			        } else {
			        	String fileUploadPath = blobFileUploadPath.concat(FilenameUtils.getBaseName(file[i].getOriginalFilename())+"_"+java.util.UUID.randomUUID()+"."+ FilenameUtils.getExtension(file[i].getOriginalFilename()));
			        	file[i].transferTo(new File(fileUploadPath));
						client.uploadFromFile(fileUploadPath);
						new File(fileUploadPath).delete();
						blobUrls.add(client.getBlobUrl());
			         }	
				}
				uploadBlobFileResponse.setFilePath(blobUrls);
		        return uploadBlobFileResponse;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		*/} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		return uploadBlobFileResponse;
		
	}

	@Override
	public String disableModeratorForAllForumsByCommunityId(
			@Valid GetForumChatGroupByCommunityIdRequest getForumChatGroupByCommunityIdRequest, UserDTO userDTO) {
		
		logger.info("GetConnectedServiceImpl - Inside updateForumChatGroup method");

		try {
				if (forumChatRepository.existsByCommunityId(getForumChatGroupByCommunityIdRequest.getCommunityId())) {
					
					List<ForumChat> forumChatList = forumChatRepository.findByCommunityId(getForumChatGroupByCommunityIdRequest.getCommunityId());
					List<ForumChat> responseForumChatList = new ArrayList<ForumChat>();
					
					for(ForumChat forumChat : forumChatList) {
						forumChat.setIsModeratorRequired(getForumChatGroupByCommunityIdRequest.getIsactive());
						responseForumChatList.add(forumChat);
					}
					forumChatRepository.saveAll(responseForumChatList);
					
					return DashboardMessages.DISABLE_MODERATOR_FORALL_FORUMS;
				} 
				throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

			}catch (BaseException e) {
					logger.error(e);
					throw e;

				} catch (Exception e) {
					logger.error(e);
					throw new InternalServerException();
				}

	}

	@Override
	public List<GetUsersForForumGroupByCommunityIdResponse> getUsersForForumGroupByCommunityId(
			@Valid GetUsersForForumGroupByCommunityIdRequest getUsersForForumGroupByCommunityIdRequest,
			UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside getUsersForForumGroupByCommunityId method");
		List<GetUsersForForumGroupByCommunityIdResponse> userDataForForumGroup = new ArrayList<GetUsersForForumGroupByCommunityIdResponse>();

		try {
			if (getUsersForForumGroupByCommunityIdRequest.getCommunityId() != null && getUsersForForumGroupByCommunityIdRequest.getRoleType().size() > 0) {
				if (forumChatRepository.existsByCommunityIdAndIdAndIsactiveTrue(
						getUsersForForumGroupByCommunityIdRequest.getCommunityId(),
						getUsersForForumGroupByCommunityIdRequest.getGroupId())) {
					List<User> userList = userRepository.findByCommunityIdAndRoleTypeInAndIsActiveTrue(
							getUsersForForumGroupByCommunityIdRequest.getCommunityId(),
							getUsersForForumGroupByCommunityIdRequest.getRoleType());
					if (userList != null) {
						for (User user : userList) {
							boolean flagUserGroup = false;
							GetUsersForForumGroupByCommunityIdResponse responseData = new GetUsersForForumGroupByCommunityIdResponse();
							boolean condition = user.getForumDetails() != null && user.getForumDetails().size() > 0;
							if (condition) {
								for (ForumApprovalDetails forumApprovedUser : user.getForumDetails()) {
									if (forumApprovedUser.getForumId().equals(getUsersForForumGroupByCommunityIdRequest.getGroupId())) {
										if (forumApprovedUser.getForumChatApproval())
											flagUserGroup = true;
										else
											flagUserGroup = false;
									}
								}
							}
							if (flagUserGroup)
								responseData.setForumGroupApproved(true);
							else
								responseData.setForumGroupApproved(false);
							
							responseData.setId(user.getId());
							responseData.setUserName(user.getUserName() != null ? user.getUserName() : null);
							responseData.setNickName(user.getProfile() != null ? (user.getProfile().getNickName() != null ? user.getProfile().getNickName() : null) : null);
							responseData.setFcmId(user.getCommunicationDetails() != null ? (user.getCommunicationDetails().getFcmId() != null ? user.getCommunicationDetails().getFcmId() : null) : null);
							responseData.setCommunityId(getUsersForForumGroupByCommunityIdRequest.getCommunityId());
							responseData.setIsactive(user.getIsActive());
							userDataForForumGroup.add(responseData);
						}
						return userDataForForumGroup;
					}
				} else {
					List<User> userList = userRepository.findByCommunityIdAndRoleTypeInAndIsActiveTrue(
							getUsersForForumGroupByCommunityIdRequest.getCommunityId(),
							getUsersForForumGroupByCommunityIdRequest.getRoleType());
					if (userList != null) {
						for (User user : userList) {
							boolean flagUserGroup = false;
							GetUsersForForumGroupByCommunityIdResponse responseData = new GetUsersForForumGroupByCommunityIdResponse();
							boolean condition1 = user.getForumDetails() != null && user.getForumDetails().size() > 0;
							if (condition1) {
								for (ForumApprovalDetails forumApprovedUser : user.getForumDetails()) {
									if (forumApprovedUser.getForumId().equals(getUsersForForumGroupByCommunityIdRequest.getGroupId())) {
										if (forumApprovedUser.getForumChatApproval())
											flagUserGroup = true;
										else
											flagUserGroup = false;
									}
								}
							}
							if (flagUserGroup)
								responseData.setForumGroupApproved(true);
							else
								responseData.setForumGroupApproved(false);
							responseData.setId(user.getId());
							responseData.setUserName(user.getUserName() != null ? user.getUserName() : null);
							responseData.setNickName(user.getProfile() != null ? (user.getProfile().getNickName() != null ? user.getProfile().getNickName() : null) : null);
							responseData.setFcmId(user.getCommunicationDetails() != null ? (user.getCommunicationDetails().getFcmId() != null ? user.getCommunicationDetails().getFcmId() : null) : null);
							responseData.setCommunityId(getUsersForForumGroupByCommunityIdRequest.getCommunityId());
							responseData.setIsactive(user.getIsActive());
							responseData.setRoleId(user.getRoleId() != null ? user.getRoleId() : null);
							responseData.setRoleType(user.getRoleType() != null ? user.getRoleType() : null);
							userDataForForumGroup.add(responseData);
						}
						return userDataForForumGroup;
					}
				}
				throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);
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

//	@Override
//	public String retrieveBlobFile(@Valid RetrieveBlobFileRequest retrieveBlobFileRequest, UserDTO userDTO) {
//		try {
//			String fileDownloadPath = imageDownloadPath;
//			GridFSBucket gridFSBucket = GridFSBuckets.create(mongoTemplate.getDb());
//			GridFSFile imageFile = gridFsOperations.findOne(new Query(Criteria.where("_id").is(retrieveBlobFileRequest.getBlobFileId())));
//			if (!imageFile.getFilename().isEmpty()) {
//				GridFSDownloadStream gridFSDownloadStream = gridFSBucket.openDownloadStream(imageFile.getObjectId());
//				GridFsResource gridFsResource = new GridFsResource(imageFile, gridFSDownloadStream);
//				File downloadFileObj = new File(fileDownloadPath + imageFile.getFilename());
//				InputStream fileInputStreamObj = gridFsResource.getInputStream();
//				OutputStream fileoutputStreamObj = new FileOutputStream(downloadFileObj);
//				IOUtils.copy(fileInputStreamObj, fileoutputStreamObj);
//				return downloadFileObj.getName();
//			}
//			throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);
//		}  catch (BaseException e) {
//			logger.error(e);
//			throw e;
//
//		} catch (Exception e) {
//			logger.error(e);
//			throw new InternalServerException();
//		}
//	}
//
//	@Override
//	public String deleteBlobFile(@Valid DeleteBlobFileRequest deleteBlobFileRequest, UserDTO userDTO) {
//		try {
//			if(!deleteBlobFileRequest.getBlobFileId().isEmpty())
//				gridFsOperations.delete(new Query(Criteria.where("_id").is(deleteBlobFileRequest.getBlobFileId())));
//			throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);
//		}  catch (BaseException e) {
//			logger.error(e);
//			throw e;
//		} catch (Exception e) {
//			logger.error(e);
//			throw new InternalServerException();
//		}
//	}
 
	
	public int getIndex(List<ForumApprovalDetails> forumDetails,Long updateForumChatGroupRequestId) {
		int index = 0;
		for(int d = 0;d<forumDetails.size();d++) {
			if(forumDetails.get(d).getForumId().equals(updateForumChatGroupRequestId)) {
				index  = d;
			}
		}
		return index;
	}

	@Override
	public List<String> listFiles() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public GetModeratorCountResponse getModeratorCount(GetModeratorCountRequest getModeratorCountRequest,
			UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside getModeratorCount method");
		try {
			Set<Long> countSet=new LinkedHashSet<>();
		List<ForumChat> moderator=forumChatRepository.findByCommunityIdAndIsModeratorRequiredAndIsactiveTrue(getModeratorCountRequest.getCommunityId(), getModeratorCountRequest.getIsModeratorRequired());
		for(ForumChat fc:moderator) {
			
			countSet.add(fc.getModeratorUserId()); 
		}
		Integer count=countSet.size();
		GetModeratorCountResponse getModeratorCountResponse=new GetModeratorCountResponse();
		getModeratorCountResponse.setCount(count);
		return getModeratorCountResponse;
		
		}catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		
	}

	@Override
	public String addLiveChatDetails(AddLiveChatDetailsRequest addLiveChatDetailsRequest, UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside addLiveChatDetails method");
		try {
			
			if(addLiveChatDetailsRequest.getCommunityId()!=null) {
			
				
				LiveChatDetails liveChatDetails=new LiveChatDetails();
				
				
				liveChatDetails.setCommunityId(addLiveChatDetailsRequest.getCommunityId());
				liveChatDetails.setId(SequenceGenerator.generateSequence(LiveChatDetails.SEQUENCE_NAME));	
				liveChatDetails.setIsActive(addLiveChatDetailsRequest.getIsActive());
				liveChatDetails.setStatus("open");
				liveChatDetails.setUserId(addLiveChatDetailsRequest.getUserId());
				liveChatDetails.setChannelId(addLiveChatDetailsRequest.getChannelId()!=null?addLiveChatDetailsRequest.getChannelId():null);
				liveChatDetails.setChannelName(addLiveChatDetailsRequest.getChannelName());
				liveChatDetails.setChannelType(addLiveChatDetailsRequest.getChannelType());
				liveChatDetails.setUserName(addLiveChatDetailsRequest.getUserName()!=null?addLiveChatDetailsRequest.getUserName():"");
				liveChatDetails.setCreatedDate(new Date());
				liveChatDetails.setLastModifiedDate(new Date());
				
				
				
				liveChatDetailsRepository.save(liveChatDetails);
				
			
				return DashboardMessages.MSG_ADD_LIVECHAT_DETAILS;
				
			
		}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	}
		
		catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<LiveChatDetails> getLiveChatDetails(GetLiveChatDetailsRequest getLiveChatDetailsRequest, UserDTO userDTO) {
		
		logger.info("GetConnectedServiceImpl - Inside addLiveChatDetails method");
		try {
			if(getLiveChatDetailsRequest.getCommunityId()!=null && getLiveChatDetailsRequest.getUserId()==null) {
				
			List<LiveChatDetails> liveChatDetailsList=new ArrayList<>();
			
				
			 liveChatDetailsList=liveChatDetailsRepository.findByCommunityId(getLiveChatDetailsRequest.getCommunityId());
				
				return liveChatDetailsList;
			}
			if(getLiveChatDetailsRequest.getCommunityId()!=null && getLiveChatDetailsRequest.getUserId()!=null) {
				
				List<LiveChatDetails> liveChatDetailsList=new ArrayList<>();
				
					
				 liveChatDetailsList=liveChatDetailsRepository.findByCommunityIdAndUserIdAndStatus(getLiveChatDetailsRequest.getCommunityId(), getLiveChatDetailsRequest.getUserId(), getLiveChatDetailsRequest.getStatus());
					
					return liveChatDetailsList;
				}
			
			
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		}
		catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	
	}

	@Override
	public String chatSessionAssignment(ChatSessionAssignmentRequest chatSessionAssignmentRequest, UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside chatSessionAssignment method");
		
		try {
			LiveChatDetails existingLiveChatDetails=liveChatDetailsRepository.findByCommunityIdAndId(chatSessionAssignmentRequest.getCommunityId(),chatSessionAssignmentRequest.getChatId());
			
			existingLiveChatDetails.setAssignedTo(chatSessionAssignmentRequest.getAssignedToUserId());
			liveChatDetailsRepository.save(existingLiveChatDetails);
	
			UserForLiveChat	 userForLiveChat=userForLiveChatRepository.findByCommunityId(chatSessionAssignmentRequest.getCommunityId());
			List<LiveUserDetails> existinglud=userForLiveChat.getUsersList();
			for(LiveUserDetails lud:existinglud) {
				if(lud.getUserId().equals(chatSessionAssignmentRequest.getAssignedToUserId())) {
					if(existingLiveChatDetails.getUserName()!=null) {
					if(lud.getEmailFlag().equals(Boolean.TRUE) && lud.getEmail()!=null) {
						String subject="Live Chat Request from "+existingLiveChatDetails.getChannelName()+".";
						String body="Hi support team,"
								+ "<br>"+"<br>"
								+ "The "+existingLiveChatDetails.getChannelName()+" social media user has requested for a live chat with you."+"<br>"
								+"<br>"
								+ "Please connect with the user ASAP."+"<br>"+ "<br>"
								+"Thankyou";
						MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(mailFrom, lud.getEmail(),
								null, subject, body);

						sendgridMailUtility.sendEmail(mailUtilityDTO);
						
					}
					if(lud.getSmsFlag().equals(Boolean.TRUE && lud.getPhoneNo()!=null)) {
						String message="Hi support team,\r\n"
								+ "The "+existingLiveChatDetails.getChannelName()+" social media user has requested for a live chat with you.\r\n"
								+ "Please connect with the user ASAP.\r\n"+"Thankyou";
						try {
							sendTwillioMsg(lud.getPhoneNo(), message);
						} catch (Exception e) {

						}
						
					}
					}
					else {
						if(lud.getEmailFlag().equals(Boolean.TRUE) && lud.getEmail()!=null) {
							String subject="Live Chat Request from "+existingLiveChatDetails.getChannelName()+" user-"+existingLiveChatDetails.getUserName()+".";
							String body="Hi support team,"
									+ "<br>"+"<br>"
									+ "The "+existingLiveChatDetails.getChannelName()+" social media user -"+existingLiveChatDetails.getUserName()+", has requested for a live chat with you."+"<br>"
									+"<br>"
									+ "Please connect with the user ASAP."+"<br>"+ "<br>"
									+"Thankyou";
							MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(mailFrom, lud.getEmail(),
									null, subject, body);

							sendgridMailUtility.sendEmail(mailUtilityDTO);
							
						}
						if(lud.getSmsFlag().equals(Boolean.TRUE && lud.getPhoneNo()!=null)) {
							String message="Hi support team,\r\n"
									+ "The "+existingLiveChatDetails.getChannelName()+" social media user -"+existingLiveChatDetails.getUserName()+", has requested for a live chat with you.\r\n"
									+ "Please connect with the user ASAP.\r\n"+"Thankyou";
							try {
								sendTwillioMsg(lud.getPhoneNo(), message);
							} catch (Exception e) {

							}
							
						}
					}
					
					
				}
				
			} 

			
			
		 return DashboardMessages.MSG_LIVECHAT_ASSIGNED;
			
			
			
		}
		catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		
		
	}
	public void sendTwillioMsg(String phoneNo, String message) {
				Twilio.init(sid, pwd);
					Message.creator(new com.twilio.type.PhoneNumber(phoneNo),
							new com.twilio.type.PhoneNumber("+41798073277"), message).create();
				
			}

	@Override
	public String chatSessionClose(chatSessionCloseRequest chatSessionCloseRequest, UserDTO userDTO) {
		logger.info("GetConnectedServiceImpl - Inside chatSessionClose method");
		try {
			if(chatSessionCloseRequest.getChatId()!=null && chatSessionCloseRequest.getCommunityId()!=null) {
			LiveChatDetails existingLiveChatDetails=liveChatDetailsRepository.findByCommunityIdAndId(chatSessionCloseRequest.getCommunityId(),chatSessionCloseRequest.getChatId());
			existingLiveChatDetails.setStatus("closed");
			existingLiveChatDetails.setLastModifiedDate(new Date());
			liveChatDetailsRepository.save(existingLiveChatDetails);
			return DashboardMessages.MSG_LIVECHAT_CLOSED;
			}
			else 
			{
				throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}
			
		}
		
		
		catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String reportUserForCommunity(ReportUserForCommunityRequest reportUserForCommunitRequest, UserDTO userDTO) {
		
		try {
		if(reportUserForCommunitRequest.getCommunityId() != null && reportUserForCommunitRequest.getUserId() != null && reportUserForCommunitRequest.getUserReporterId() != null){
				
			User user = userRepository.findByIdAndCommunityId( reportUserForCommunitRequest.getUserId(),reportUserForCommunitRequest.getCommunityId());
			
			ReportedUsers reportedUsers = new ReportedUsers();
			
			reportedUsers = reportedUsersRepository.findByCommunityIdAndUserId(reportUserForCommunitRequest.getCommunityId() , reportUserForCommunitRequest.getUserId());
			
			Map<String,Map<String,Set<Long>>> userReporterIdsWithMessages=new HashedMap();
			
			Set<Long> userIds=new HashSet<>();
			Map<String,Set<Long>> reportedDetails=new HashMap<>();
			
			if(reportedUsers != null) {
				
				List<Long> reporters = reportedUsers.getUserReporterIds();
				
				if(!reporters.contains(reportUserForCommunitRequest.getUserReporterId())) {
					
					reportedUsers.setNoOfReports(reportedUsers.getNoOfReports() +1);
					
					reporters.add(reportUserForCommunitRequest.getUserReporterId());	
					
					reportedUsers.setUserReporterIds(reporters);
				}	
				
			
				if(reportedUsers.getUserReporterIdsWithMessages()!=null && reportUserForCommunitRequest.getReportedMessage()!=null
						&& reportUserForCommunitRequest.getGroupName()!=null) {
				
					userReporterIdsWithMessages=reportedUsers.getUserReporterIdsWithMessages();
					
					if(userReporterIdsWithMessages.containsKey(reportUserForCommunitRequest.getReportedMessage())  
							&& userReporterIdsWithMessages.get(reportUserForCommunitRequest.getReportedMessage()).containsKey(reportUserForCommunitRequest.getGroupName())){
						 userIds=userReporterIdsWithMessages.get(reportUserForCommunitRequest.getReportedMessage()).get(reportUserForCommunitRequest.getGroupName());
						userIds.add(reportUserForCommunitRequest.getUserReporterId());
						reportedDetails.put(reportUserForCommunitRequest.getGroupName(), userIds);
						userReporterIdsWithMessages.put(reportUserForCommunitRequest.getReportedMessage(),reportedDetails);
					}
					else {
						userIds.add(reportUserForCommunitRequest.getUserReporterId());
						reportedDetails.put(reportUserForCommunitRequest.getGroupName(), userIds);
						userReporterIdsWithMessages.put(reportUserForCommunitRequest.getReportedMessage(),reportedDetails);
					}
				}
				
				if(communitySectionLinkingRepository.existsByCommunityId(reportUserForCommunitRequest.getCommunityId())) {
					List<CommunitySectionLinking> communitySectionLinking = communitySectionLinkingRepository.findByCommunityIdAndIsActive(reportUserForCommunitRequest.getCommunityId(), Boolean.TRUE);
					if(communitySectionLinking.get(0).getUserReportingThreshold()!=null) {
						long threshold = communitySectionLinking.get(0).getUserReportingThreshold();
						
						if(reportedUsers.getNoOfReports()>=threshold) {
							
							user.setIsUserBlocked(Boolean.TRUE);	
							
							userService.save(user);
						}
					}
				}
			
			}
			
			else {
				
				List<Long> reporters = new ArrayList<>();
				
				reporters.add(reportUserForCommunitRequest.getUserReporterId());
				
				reportedUsers = new ReportedUsers(SequenceGenerator.generateSequence(ReportedUsers.SEQUENCE_NAME),reportUserForCommunitRequest.getCommunityId(),reportUserForCommunitRequest.getUserId(),1l,reporters);
				if(reportUserForCommunitRequest.getReportedMessage()!=null) {
					userIds.add(reportUserForCommunitRequest.getUserReporterId());
					reportedDetails.put(reportUserForCommunitRequest.getGroupName(), userIds);
					
					userReporterIdsWithMessages.put(reportUserForCommunitRequest.getReportedMessage(),reportedDetails);
					}
			}
			reportedUsers.setUserReporterIdsWithMessages(userReporterIdsWithMessages);
			reportedUsersRepository.save(reportedUsers);
			
			return "User reported successfully";
			
		}
		
		throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		}
		catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	
	public Long getNoOfReports(String communityId,Long userId) {
		
	if(communityId != null && userId !=null) {
		
		ReportedUsers reportedUsers = new ReportedUsers();
		
		reportedUsers = reportedUsersRepository.findByCommunityIdAndUserId(communityId , userId);
		
		if(reportedUsers != null && reportedUsers.getNoOfReports() != null) {
			return reportedUsers.getNoOfReports();
		}
		else {
			return 0l;
		}
	}
	
	else {
		return 0l;
	}
		
	}
@Override
public String updatePinById(UpdatePinForumChatRequest UpdatePinForumChat,UserDTO userdto)
{if(Objects.nonNull(UpdatePinForumChat.getId()))
{
	Query query=new Query(Criteria.where("_id").is(UpdatePinForumChat.getId()));
	ForumChat forumChat=new ForumChat();
	forumChat=mongoTemplate.findOne(query, ForumChat.class);
	forumChat.setIsPinned(UpdatePinForumChat.getIsPinned());
	mongoTemplate.save(forumChat, "forum_chat");
	return "pinned Update SuccesFully";
}
else
{
	throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	
}
}


}
	
	
	
	
	
	
	


