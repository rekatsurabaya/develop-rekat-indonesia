package com.dure.imonitor.cms.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.dure.imonitor.cms.controller.GetLatestContentResponse;
import com.dure.imonitor.cms.model.CmsPinnedData;
import com.dure.imonitor.cms.model.CommunityContentList;
import com.dure.imonitor.cms.model.ContentActions;
import com.dure.imonitor.cms.model.ContentBeforeEdit;
import com.dure.imonitor.cms.model.ContentComments;
import com.dure.imonitor.cms.model.ContentData;
import com.dure.imonitor.cms.model.ContentLikes;
import com.dure.imonitor.cms.pojo.ChildContent;
import com.dure.imonitor.cms.pojo.CmsRoleSpecificFilters;
import com.dure.imonitor.cms.pojo.Content;
import com.dure.imonitor.cms.pojo.ContentType;
import com.dure.imonitor.cms.pojo.FormQuestions;
import com.dure.imonitor.cms.repos.CommunityContentListRepository;
import com.dure.imonitor.cms.repos.ContentActionsRepository;
import com.dure.imonitor.cms.repos.ContentBeforeEditRepository;
import com.dure.imonitor.cms.repos.ContentCommentsRepository;
import com.dure.imonitor.cms.repos.ContentDataRepository;
import com.dure.imonitor.cms.repos.ContentLikesRepository;
import com.dure.imonitor.cms.repos.ContentPinnedDataRepository;
import com.dure.imonitor.cms.request.ActiveContentRequest;
import com.dure.imonitor.cms.request.AddCommentToContentRequest;
import com.dure.imonitor.cms.request.AddContentFromDashboardRequest;
import com.dure.imonitor.cms.request.AddUpdatePinnedCmsDataRequest;
import com.dure.imonitor.cms.request.AdditionalCloneContentDetails;
import com.dure.imonitor.cms.request.CMSNotificationsviaSocialMediaChannelsRequest;
import com.dure.imonitor.cms.request.ChangeSequenceForContentRequest;
import com.dure.imonitor.cms.request.CloneAdditionalContentsRequest;
import com.dure.imonitor.cms.request.CloneContentDetails;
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
import com.dure.imonitor.cms.response.ChildContentResponse;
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
import com.dure.imonitor.cms.service.CMSService;
import com.dure.imonitor.community.dto.CacheDTO;
import com.dure.imonitor.community.dto.CommunityContentListDTO;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.repos.TranslationsRepository;
import com.dure.imonitor.community.request.ContentListByCommunityIdRequest;
import com.dure.imonitor.community.request.UpdateContentListByContentIdRequest;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.constants.MongoDBUtils;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.NotificationsViaSocialChannelsUtility;
import com.dure.imonitor.core.utils.ResponseUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.master.model.MasterContentType;
import com.dure.imonitor.master.repos.MasterContentTypeRepository;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.MasterCommunityComponent;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.RoleSpecificContent;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.ComponentVariables;
import com.dure.imonitor.user.repos.CommunityComponentRepository;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.service.impl.RoleAuthorityServiceImpl;

import jakarta.transaction.Transactional;
@Service
@Transactional
public class CMSServiceImpl implements CMSService {

	private static final Logger logger = LogManager.getLogger(CMSServiceImpl.class);

	@Autowired
	private ContentDataRepository contentDataRepository;

	@Autowired
	MasterCommunityRoleRepository masterCommunityRoleRepository;

	@Autowired
	ContentActionsRepository contentActionRepository;

	@Autowired
	ContentLikesRepository contentLikeRepository;

	@Autowired
	ContentCommentsRepository contentCommentsRepository;

	@Autowired
	ContentBeforeEditRepository contentBeforeEditRepository;

	@Autowired
	CommunityRepository communityRepository;

	@Autowired
	CommunityComponentRepository communityComponentRepository;


	@Autowired
	ModelMapper modelMapper;

	@Autowired
	TranslationsRepository translationsRepository;

	@Autowired
	MasterContentTypeRepository masterContentTypeRepository;

	@Autowired
	private CommunityServiceImpl communityServiceImpl;

	private static Long childContentId = null;


	@Autowired
	private CommunityContentListRepository communityContentListRepository;


	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private RoleAuthorityServiceImpl roleAuthorityServiceImpl;

	@Autowired
	private NotificationsViaSocialChannelsUtility notificationsViaSocialChannelsUtility;
	
	@Autowired
	private ContentPinnedDataRepository contentPinnedDataRepository;
	
	@Autowired
	MasterCommunityRoleRepository masterCommunityRoleRepo;
	
	@Autowired
	MongoTemplate mongoTemplate;

    @Autowired
    private RedisKeyUtils redisKeyUtils;
    @Autowired
    private MongoDBUtils mongoDBUtils;
    @Autowired
    private CommunityCacheDataRepository communityCacheDataRepository;
    
    @Value("${server.name}")
	String serverName;

	@Override
	public GetStaticContentResponse getStaticContent(GetStaticContentRequest getStaticContentRequest, UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside getStaticContent method");
		try {

			if(contentDataRepository.existsByContentId(getStaticContentRequest.getContentId())) {

				final String key = String.format("key_%s_%d_%d", getStaticContentRequest.getCommunityId(), getStaticContentRequest.getLanguageId(),
						getStaticContentRequest.getContentId());

					ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(
					getStaticContentRequest.getCommunityId(), getStaticContentRequest.getLanguageId(),
					getStaticContentRequest.getContentId());

					if (!Objects.isNull(contentData)) {


						return new GetStaticContentResponse(contentData.getId(), contentData.getCommunityId(),contentData.getContentId(),contentData.getContentName(),
								contentData.getContentList(), contentData.getLanguageId(),contentData.getIsactive(),contentData.getLikeEnable(),contentData.getCommentEnable()
								 	);
					}
					throw new BadRequestException(ErrorMessages.NO_CONTENT_PRESENT);
					/*}else {
					
					logger.info("getStaticContent - Retrieved Data from Cache");
					
					ContentData contentData = (ContentData) cacheUtils.get(key, CacheMap.MAP_GET_CONTENT_DATA.getMapName());
					
					return new GetStaticContentResponse(contentData.getId(), contentData.getCommunityId(),contentData.getContentId(),contentData.getContentName(),
							contentData.getContentList(), contentData.getLanguageId(),contentData.getIsactive());
				}*/
			}
			throw new BadRequestException(ErrorMessages.NO_CONTENT_PRESENT);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetRoleWiseContentResponse getRoleWiseContent(GetRoleWiseContentRequest getRoleWiseContentRequest, UserDTO userDTO) {
	    logger.info("CommunityServiceImpl - Inside getRoleWiseContent method for Community ID: {}, Content ID: {}, Role ID: {}",
	        getRoleWiseContentRequest.getCommunityId(), getRoleWiseContentRequest.getContentId(), getRoleWiseContentRequest.getRoleId());

	    try {
	        // Validate if content exists
	        if (!contentDataRepository.existsByContentId(getRoleWiseContentRequest.getContentId())) {
	            throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);
	        }

	        // Fetch the main content data
	        ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndIsactive(
	            getRoleWiseContentRequest.getCommunityId(),
	            getRoleWiseContentRequest.getLanguageId(),
	            getRoleWiseContentRequest.getContentId(),
	            Boolean.TRUE);

	        if (contentData == null) {
	            throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	        }

	        // Fetch parent content for hierarchical relationships
	        Query parentQuery = new Query(Criteria.where("communityId").is(getRoleWiseContentRequest.getCommunityId()))
	            .addCriteria(Criteria.where("isactive").is(true))
	            .addCriteria(Criteria.where("languageId").is(getRoleWiseContentRequest.getLanguageId()))
	            .addCriteria(Criteria.where("contentId").is(contentData.getParentId()));
	        ContentData parentContentData = mongoTemplate.findOne(parentQuery, ContentData.class);

	        // Initialize role-based filtering variables
	        Set<Long> allowedContentIds = new HashSet<>();
	        boolean cmsRoleEnable = false;

	        // Apply role-based filtering if roleId is provided
	        if (getRoleWiseContentRequest.getRoleId() != null && 
	        		masterCommunityRoleRepo.existsByCommunityIdAndId(
	        		getRoleWiseContentRequest.getCommunityId(),getRoleWiseContentRequest.getRoleId())) {

	            CmsRoleSpecificFilters roleFilters = roleAuthorityServiceImpl.setCmsRoleSpecificFiltersData(
	                getRoleWiseContentRequest.getRoleId(),
	                getRoleWiseContentRequest.getCommunityId());

	            if (roleFilters != null) {
	                allowedContentIds = new HashSet<>();
	                if (roleFilters.getFullCheckedContentID() != null) {
	                    allowedContentIds.addAll(roleFilters.getFullCheckedContentID());
	                }
	                if (roleFilters.getHalfChckedParentId() != null) {
	                    allowedContentIds.addAll(roleFilters.getHalfChckedParentId());
	                }
	                cmsRoleEnable = !allowedContentIds.isEmpty();
	            } else {
	                allowedContentIds = Collections.emptySet();
	            }
	        }

	        // Check if the main content is accessible when cmsRoleEnable is true
	        if (cmsRoleEnable && !allowedContentIds.contains(contentData.getContentId())) {
	            return null;
	        }

	        // Filter child content based on role permissions
	        if (contentData.getChild() != null && !contentData.getChild().isEmpty()) {
	            List<ChildContent> filteredChildContent = new ArrayList<>();
	            for (ChildContent childContent : contentData.getChild()) {
	                if (childContent.getIsactive() && (!cmsRoleEnable || allowedContentIds.contains(childContent.getContentId()))) {
	                    filteredChildContent.add(childContent);
	                }
	            }
	            contentData.setChild(filteredChildContent);
	        }

	        // Apply date-based filtering if requested
	        if (getRoleWiseContentRequest.getDateWiseData()) {
	            // Apply the date-wise filter from the provided method
	            List<ChildContent> dateFilteredContent = dateWiseFilter(contentData.getChild());
	            contentData.setChild(dateFilteredContent);
	        }

	        // Generate content maps and view counts
	        Map<Long, String> contentMap = findingContentIds(getRoleWiseContentRequest, contentData);
	        Map<Long, ContentActions> contentActionsMap = incrementingViewCountForContent(getRoleWiseContentRequest, contentMap);
	        Map<Long, ContentActions> likeCommentActionsMap = likeCommentCountForContent(getRoleWiseContentRequest, contentMap);

	        // Check if the user has liked the main content
	        Query likeQuery = new Query()
	            .addCriteria(Criteria.where("communityId").is(getRoleWiseContentRequest.getCommunityId()))
	            .addCriteria(Criteria.where("contentId").is(getRoleWiseContentRequest.getContentId()))
	            .addCriteria(Criteria.where("languageId").is(getRoleWiseContentRequest.getLanguageId()))
	            .addCriteria(Criteria.where("userId").is(getRoleWiseContentRequest.getUserId()));
	        boolean isContentLiked = mongoTemplate.findOne(likeQuery, ContentLikes.class) != null;

	        // Add view counts and likes to child content
	        List<ChildContentResponse> childContentResponseList = addingViewCountToResponse(
	            likeCommentActionsMap, contentData.getChild(), getRoleWiseContentRequest);

	        // Prepare final response
	        ContentActions mainContentActions = likeCommentActionsMap.getOrDefault(contentData.getContentId(), new ContentActions());

	        return new GetRoleWiseContentResponse(
	            contentData.getId(),
	            contentData.getCommunityId(),
	            contentData.getContentId(),
	            contentData.getContentName(),
	            contentData.getContentList(),
	            childContentResponseList,
	            contentData.getLanguageId(),
	            mainContentActions.getTotalViews(),
	            mainContentActions.getTotalLikes(),
	            mainContentActions.getTotalComments(),
	            parentContentData != null ? parentContentData.getContentName() : null,
	            isContentLiked,
	            contentData.getLikeEnable() != null ? contentData.getLikeEnable() : Boolean.TRUE,
	            contentData.getCommentEnable() != null ? contentData.getCommentEnable() : Boolean.TRUE,
	            contentData.getEnableAdminElearning() != null ? contentData.getEnableAdminElearning() : Boolean.FALSE
	        );

	    } catch (BaseException e) {
	        logger.error("Error in getRoleWiseContent: {}", e.getMessage(), e);
	        throw e;
	    } catch (Exception e) {
	        logger.error("Unexpected error in getRoleWiseContent", e);
	        throw new InternalServerException();
	    }
	}





    private Map<Long, ContentActions> likeCommentCountForContent(GetRoleWiseContentRequest getRoleWiseContentRequest,
                                                                 Map<Long, String> contentMap) {
        logger.info("CommunityServiceImpl - Inside likeCommentCountForContent method");

        ContentActions contentActions = new ContentActions();

        Map<Long, ContentActions> conntentActionsMap = new HashMap<>();
        Integer like = 0;
        Integer comment = 0;
        Integer totallike = 0;
        Integer totalcomment = 0;
        for (Map.Entry<Long, String> map : contentMap.entrySet()) {
            totallike = 0;
            totalcomment = 0;
            if (contentActionRepository.existsByContentIdAndLanguageIdAndCommunityId(map.getKey(), getRoleWiseContentRequest.getLanguageId(), getRoleWiseContentRequest.getCommunityId())) {
                
            	List<ContentActions> contentActionsList = contentActionRepository.findByCommunityIdAndContentIdAndLanguageId( getRoleWiseContentRequest.getCommunityId(),map.getKey(), getRoleWiseContentRequest.getLanguageId());
            	
            	if(contentActionsList.size()>0) {
            		int index = contentActionsList.size();
            		for(ContentActions contentActionsData : contentActionsList) {
            			if(index==1) {
            				break;
            			}
            			else {
            				contentActionRepository.deleteById(contentActionsData.getId());
            			}
            			index--;
            		}
            	}
            	
            	contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(map.getKey(), getRoleWiseContentRequest.getLanguageId(), getRoleWiseContentRequest.getCommunityId());
                List<ContentActions> contentActionList = contentActionRepository.findByContentIdAndCommunityIdAndLanguageIdNotIn(map.getKey(), getRoleWiseContentRequest.getCommunityId(), getRoleWiseContentRequest.getLanguageId());
                for (ContentActions contentAction : contentActionList) {
                    like = 0;
                    comment = 0;

                    if (Objects.isNull(contentAction.getTotalLikes()))
                        like += like;
                    else
                        like += Integer.parseInt(String.valueOf(contentAction.getTotalLikes()));


                    if (Objects.isNull(contentAction.getTotalComments()))
                        comment += comment;
                    else
                        comment += Integer.parseInt(String.valueOf(contentAction.getTotalComments()));

                    totallike += like;
                    totalcomment += comment;
                }
                contentActions.setTotalLikes((contentActions.getTotalLikes() != null ? contentActions.getTotalLikes() : 0) + Long.valueOf(String.valueOf(totallike)));
                contentActions.setTotalComments((contentActions.getTotalComments() != null ? contentActions.getTotalComments() : 0) + Long.valueOf(String.valueOf(totalcomment)));
            }
            conntentActionsMap.put(map.getKey(), contentActions);
        }
        return conntentActionsMap;
    }

    @Override
    public List<GetContentWiseLikesResponse> getContentWiseLikes(GetContentActionRequest getContentActionRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside getContentWiseLikes method");

        try {
            List<ContentLikes> contentLikeList = new ArrayList<ContentLikes>();
            if (contentLikeRepository.existsByContentIdAndCommunityId(getContentActionRequest.getContentId(), getContentActionRequest.getCommunityId())) {
                if (getContentActionRequest.getLanguageId() != null)
                    contentLikeList = contentLikeRepository.findByContentIdAndLanguageIdAndCommunityId(getContentActionRequest.getContentId(), getContentActionRequest.getLanguageId(), getContentActionRequest.getCommunityId());
                else
                    contentLikeList = contentLikeRepository.findByContentIdAndCommunityId(getContentActionRequest.getContentId(), getContentActionRequest.getCommunityId());
                if (Objects.nonNull(contentLikeList))
                    return ResponseUtils.getContentWiseLikeList(contentLikeList);
            }
            throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);


        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }

    }

    @Override
    public List<GetContentWiseCommentsResponse> getContentWiseComments(GetContentActionRequest getContentActionRequest,
                                                                       UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside getContentWiseComments method");

        try {
            List<ContentComments> ContentCommentsList = new ArrayList<ContentComments>();
            if (contentCommentsRepository.existsByContentIdAndCommunityId(getContentActionRequest.getContentId(), getContentActionRequest.getCommunityId())) {
                if (getContentActionRequest.getLanguageId() != null)
                    ContentCommentsList = contentCommentsRepository.findByContentIdAndLanguageIdAndCommunityId(getContentActionRequest.getContentId(), getContentActionRequest.getLanguageId(), getContentActionRequest.getCommunityId());
                else
                    ContentCommentsList = contentCommentsRepository.findByContentIdAndCommunityId(getContentActionRequest.getContentId(), getContentActionRequest.getCommunityId());
                if (Objects.nonNull(ContentCommentsList))
                    return ResponseUtils.getContentWiseCommentList(ContentCommentsList);
            }
            throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);


        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }

    }


    @Override
    public ContentCountResponse likeContent(LikeContentRequest likeContentRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside likeContent method");

        try {

            ContentActions contentActions = new ContentActions();

            if (!contentLikeRepository.existsByContentIdAndLanguageIdAndCommunityIdAndUserId(likeContentRequest.getContentId(), likeContentRequest.getLanguageId(),
                    likeContentRequest.getCommunityId(), likeContentRequest.getUserId())) {

                ContentLikes contentLikes = new ContentLikes(SequenceGenerator.generateSequence(ContentLikes.SEQUENCE_NAME),
                        likeContentRequest.getCommunityId(), likeContentRequest.getContentId(), likeContentRequest.getContentName(), likeContentRequest.getUserId(), likeContentRequest.getUserName(),
                        likeContentRequest.getProfileLink(), likeContentRequest.getLanguageId(), new Date(), Boolean.TRUE);

                contentLikeRepository.save(contentLikes);

                contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(likeContentRequest.getContentId(), likeContentRequest.getLanguageId(), likeContentRequest.getCommunityId());
                if (Objects.isNull(contentActions.getTotalLikes()))
                    contentActions.setTotalLikes(1l);
                else
                    contentActions.setTotalLikes(contentActions.getTotalLikes() + 1l);

                contentActions = contentActionRepository.save(contentActions);

                List<ContentActions> contentActionList = contentActionRepository.findByContentIdAndCommunityIdOrderById(likeContentRequest.getContentId(), likeContentRequest.getCommunityId());
                for (ContentActions contentLikedData : contentActionList) {
                    contentLikedData.setIsLiked(likeContentRequest.getIsLiked());
                    contentActionRepository.save(contentLikedData);
                }

            }
            else {
            	if (contentLikeRepository.existsByContentIdAndLanguageIdAndCommunityIdAndUserId(likeContentRequest.getContentId(), likeContentRequest.getLanguageId(), likeContentRequest.getCommunityId(), likeContentRequest.getUserId())) {

                    ContentLikes contentLikes = contentLikeRepository.findByContentIdAndLanguageIdAndCommunityIdAndUserId(likeContentRequest.getContentId(), likeContentRequest.getLanguageId(), likeContentRequest.getCommunityId(), likeContentRequest.getUserId());

                    contentLikeRepository.delete(contentLikes);
                    
                    if (!contentLikeRepository.existsByContentIdAndLanguageIdAndCommunityIdAndUserId(likeContentRequest.getContentId(), likeContentRequest.getLanguageId(),
                            likeContentRequest.getCommunityId(), likeContentRequest.getUserId())) {

                        ContentLikes contentLikesData = new ContentLikes(SequenceGenerator.generateSequence(ContentLikes.SEQUENCE_NAME),
                                likeContentRequest.getCommunityId(), likeContentRequest.getContentId(), likeContentRequest.getContentName(), likeContentRequest.getUserId(), likeContentRequest.getUserName(),
                                likeContentRequest.getProfileLink(), likeContentRequest.getLanguageId(), new Date(), Boolean.TRUE);

                        contentLikeRepository.save(contentLikesData);

                        contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(likeContentRequest.getContentId(), likeContentRequest.getLanguageId(), likeContentRequest.getCommunityId());
                        if (Objects.isNull(contentActions.getTotalLikes()))
                            contentActions.setTotalLikes(1l);
                        else
                            contentActions.setTotalLikes(contentActions.getTotalLikes() + 1l);

                        contentActions = contentActionRepository.save(contentActions);

                        List<ContentActions> contentActionList = contentActionRepository.findByContentIdAndCommunityIdOrderById(likeContentRequest.getContentId(), likeContentRequest.getCommunityId());
                        for (ContentActions contentLikedData : contentActionList) {
                            contentLikedData.setIsLiked(likeContentRequest.getIsLiked());
                            contentActionRepository.save(contentLikedData);
                        }

                    }
                    
                    
            	}
            }

            return new ContentCountResponse(contentActions.getTotalViews(), contentActions.getTotalLikes(), contentActions.getTotalComments());

        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }

    @Override
    public ContentCountResponse unlikeContent(LikeContentRequest likeContentRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside unlikeContent method");

        try {

            ContentActions contentActions = new ContentActions();
            if (contentLikeRepository.existsByContentIdAndLanguageIdAndCommunityId(likeContentRequest.getContentId(), likeContentRequest.getLanguageId(),
                    likeContentRequest.getCommunityId())) {

                if (contentLikeRepository.existsByContentIdAndLanguageIdAndCommunityIdAndUserId(likeContentRequest.getContentId(), likeContentRequest.getLanguageId(), likeContentRequest.getCommunityId(), likeContentRequest.getUserId())) {

                    ContentLikes contentLikes = contentLikeRepository.findByContentIdAndLanguageIdAndCommunityIdAndUserId(likeContentRequest.getContentId(), likeContentRequest.getLanguageId(), likeContentRequest.getCommunityId(), likeContentRequest.getUserId());

                    contentLikeRepository.delete(contentLikes);

                    contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(likeContentRequest.getContentId(), likeContentRequest.getLanguageId(), likeContentRequest.getCommunityId());

                    contentActions.setTotalLikes(contentActions.getTotalLikes() - 1l);

                    contentActions = contentActionRepository.save(contentActions);
                } else if (contentLikeRepository.existsByContentIdAndCommunityIdAndUserId(likeContentRequest.getContentId(), likeContentRequest.getCommunityId(), likeContentRequest.getUserId())) {

                    ContentLikes contentLikes = contentLikeRepository.findByContentIdAndCommunityIdAndUserId(likeContentRequest.getContentId(), likeContentRequest.getCommunityId(), likeContentRequest.getUserId());

                    contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(likeContentRequest.getContentId(), contentLikes.getLanguageId(), likeContentRequest.getCommunityId());

                    contentLikeRepository.delete(contentLikes);

                    contentActions.setTotalLikes(contentActions.getTotalLikes() - 1l);

                    contentActions = contentActionRepository.save(contentActions);


                }
                // set is liked for all language content
                List<ContentActions> contentActionList = contentActionRepository.findByContentIdAndCommunityIdOrderById(likeContentRequest.getContentId(), likeContentRequest.getCommunityId());
                for (ContentActions contentLikedData : contentActionList) {
                    contentLikedData.setIsLiked(likeContentRequest.getIsLiked());
                    contentActionRepository.save(contentLikedData);
                }

                return new ContentCountResponse(contentActions.getTotalViews(), contentActions.getTotalLikes(),
                        contentActions.getTotalComments());
            } else if (contentLikeRepository.existsByContentIdAndCommunityId(likeContentRequest.getContentId(),
                    likeContentRequest.getCommunityId())) {

                if (contentLikeRepository.existsByContentIdAndLanguageIdAndCommunityIdAndUserId(likeContentRequest.getContentId(), likeContentRequest.getLanguageId(), likeContentRequest.getCommunityId(), likeContentRequest.getUserId())) {

                    ContentLikes contentLikes = contentLikeRepository.findByContentIdAndLanguageIdAndCommunityIdAndUserId(likeContentRequest.getContentId(), likeContentRequest.getLanguageId(), likeContentRequest.getCommunityId(), likeContentRequest.getUserId());

                    contentLikeRepository.delete(contentLikes);

                    contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(likeContentRequest.getContentId(), likeContentRequest.getLanguageId(), likeContentRequest.getCommunityId());

                    contentActions.setTotalLikes(contentActions.getTotalLikes() - 1l);

                    contentActions = contentActionRepository.save(contentActions);
                } else if (contentLikeRepository.existsByContentIdAndCommunityIdAndUserId(likeContentRequest.getContentId(), likeContentRequest.getCommunityId(), likeContentRequest.getUserId())) {

                    ContentLikes contentLikes = contentLikeRepository.findByContentIdAndCommunityIdAndUserId(likeContentRequest.getContentId(), likeContentRequest.getCommunityId(), likeContentRequest.getUserId());

                    contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(likeContentRequest.getContentId(), contentLikes.getLanguageId(), likeContentRequest.getCommunityId());

                    contentLikeRepository.delete(contentLikes);

					contentActions.setTotalLikes(contentActions.getTotalLikes() - 1l);

					contentActions = contentActionRepository.save(contentActions);



				}
				// set is liked for all language content
				List<ContentActions> contentActionList = contentActionRepository.findByContentIdAndCommunityIdOrderById(likeContentRequest.getContentId(),likeContentRequest.getCommunityId());
				for(ContentActions contentLikedData : contentActionList) {
					contentLikedData.setIsLiked(likeContentRequest.getIsLiked());
					contentActionRepository.save(contentLikedData);
				}

				return new ContentCountResponse(contentActions.getTotalViews(), contentActions.getTotalLikes(),
						contentActions.getTotalComments());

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
    public ContentCountResponse addCommentToContent(AddCommentToContentRequest addCommentToContentRequest,
                                                    UserDTO userDTO) {
        logger.info("CommunityServiceImpl - Inside addCommentToContent method");

        try {

            ContentActions contentActions = new ContentActions();

            ContentComments contentComments = new ContentComments(SequenceGenerator.generateSequence(ContentComments.SEQUENCE_NAME),
                    addCommentToContentRequest.getCommunityId(), addCommentToContentRequest.getContentId(), addCommentToContentRequest.getContentName(), addCommentToContentRequest.getUserId(), addCommentToContentRequest.getUserName(),
                    addCommentToContentRequest.getComment(), addCommentToContentRequest.getProfileLink(), addCommentToContentRequest.getLanguageId(), new Date());

            contentCommentsRepository.save(contentComments);

            contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(addCommentToContentRequest.getContentId(), addCommentToContentRequest.getLanguageId(), addCommentToContentRequest.getCommunityId());
            if (Objects.isNull(contentActions.getTotalComments()))
                contentActions.setTotalComments(1l);
            else
                contentActions.setTotalComments(contentActions.getTotalComments() + 1l);

            contentActions = contentActionRepository.save(contentActions);

            return new ContentCountResponse(contentActions.getTotalViews(), contentActions.getTotalLikes(), contentActions.getTotalComments());

        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }

    @Override
    public ContentCountResponse deleteCommentForComponent(DeleteCommentForComponentRequest deleteCommentForComponent,
                                                          UserDTO userDTO) {
        logger.info("CommunityServiceImpl - Inside deleteCommentForComponent method");

        try {

            ContentActions contentActions = new ContentActions();
            if (contentCommentsRepository.existsByContentIdAndLanguageIdAndCommunityId(deleteCommentForComponent.getContentId(), deleteCommentForComponent.getLanguageId(), deleteCommentForComponent.getCommunityId())) {

                ContentComments contentComments = contentCommentsRepository.findById(deleteCommentForComponent.getCommentId()).get();

                contentComments.setIsactive(false);

                contentCommentsRepository.save(contentComments);

                contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(deleteCommentForComponent.getContentId(), deleteCommentForComponent.getLanguageId(), deleteCommentForComponent.getCommunityId());
                contentActions.setTotalComments(contentActions.getTotalComments() - 1l);
                contentActions = contentActionRepository.save(contentActions);

                return new ContentCountResponse(contentActions.getTotalViews(), contentActions.getTotalLikes(), contentActions.getTotalComments());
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
    public GetContentForDashboardResponse getContentForDashboard(
        GetContentForDashboardRequest getContentForDashboardRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside getContentForDashboard method");

        try {
            // Check if content exists
            if (!contentDataRepository.existsByContentIdAndLanguageId(
                    getContentForDashboardRequest.getContentId(),
                    getContentForDashboardRequest.getLanguageId())) {
                throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);
            }

            // Initialize role-based filtering variables
            Set<Long> allowedContentIds = new HashSet<>();
            boolean cmsRoleEnable = false;
            
            // Check for role-based content
            if (getContentForDashboardRequest.getRoleId() != null && masterCommunityRoleRepo.existsByCommunityIdAndId(getContentForDashboardRequest.getCommunityId(), getContentForDashboardRequest.getRoleId())) {
                CmsRoleSpecificFilters roleFilters = roleAuthorityServiceImpl.setCmsRoleSpecificFiltersData(
                		getContentForDashboardRequest.getRoleId(), getContentForDashboardRequest.getCommunityId()
                );
                
                if (roleFilters != null) {
	                allowedContentIds = new HashSet<>();
	                if (roleFilters.getFullCheckedContentID() != null) {
	                    allowedContentIds.addAll(roleFilters.getFullCheckedContentID());
	                }
	                if (roleFilters.getHalfChckedParentId() != null) {
	                    allowedContentIds.addAll(roleFilters.getHalfChckedParentId());
	                }
	                cmsRoleEnable = !allowedContentIds.isEmpty();
	            } else {
	                allowedContentIds = Collections.emptySet();
	            }
            }
            

            // Fetch content data
            ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(
                getContentForDashboardRequest.getCommunityId(),
                getContentForDashboardRequest.getLanguageId(),
                getContentForDashboardRequest.getContentId()
            );

            // Check if the parent content is allowed when cmsRoleEnable is true
            if (cmsRoleEnable && !allowedContentIds.contains(contentData.getContentId())) {
                throw new NotFoundException("Access denied for this content");
            }

            // Filter child contents based on role permissions
            List<ChildContent> filteredChildContents = filterChildContents(
                contentData.getChild(), allowedContentIds, cmsRoleEnable
            );

            // Return response based on date-wise flag
            if (!getContentForDashboardRequest.getDateWiseData()) {
                return new GetContentForDashboardResponse(
                    contentData.getId(),
                    contentData.getCommunityId(),
                    contentData.getContentId(),
                    contentData.getParentId(),
                    contentData.getContentName(),
                    contentData.getContentList(),
                    filteredChildContents, // Return filtered child contents
                    contentData.getLanguageId(),
                    contentData.getIsactive(),
                    contentData.getSocialEnable(),
                    contentData.getIsPinData(),
                    contentData.getLikeEnable(),
                    contentData.getCommentEnable()
                );
            } else {
                return new GetContentForDashboardResponse(
                    contentData.getId(),
                    contentData.getCommunityId(),
                    contentData.getContentId(),
                    contentData.getParentId(),
                    contentData.getContentName(),
                    contentData.getContentList(),
                    dateWiseFilter(filteredChildContents), // Apply date-wise filter to filtered child contents
                    contentData.getLanguageId(),
                    contentData.getIsactive(),
                    contentData.getSocialEnable(),
                    contentData.getIsPinData(),
                    contentData.getLikeEnable(),
                    contentData.getCommentEnable()
                );
            }

        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }

    private List<ChildContent> filterChildContents(List<ChildContent> childContents, Set<Long> allowedContentIds, boolean cmsRoleEnable) {
        if (CollectionUtils.isEmpty(childContents)) {
            return Collections.emptyList();
        }

        return childContents.stream()
            .filter(childContent -> childContent.getIsactive() && (!cmsRoleEnable || allowedContentIds.contains(childContent.getContentId())))
            .collect(Collectors.toList());
    }

    @Override
    public AddContentResponse addContentFromDashboard(AddContentFromDashboardRequest addContentFromDashboardRequest,
                                                      UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside addContentFromDashboard method");

        try {

            ContentData contentData = contentAdditionForDefaultLanguage(addContentFromDashboardRequest);

            if (addContentFromDashboardRequest.getCopyToOtherLanguages())
                contentAdditionForOtherLanguages(addContentFromDashboardRequest, userDTO);

            addComponentToMenuList(addContentFromDashboardRequest, contentData);


			if (!addContentFromDashboardRequest.getDateWiseData()) {
				AddContentResponse addContentResponse = new AddContentResponse(contentData.getId(),
						contentData.getCommunityId(), contentData.getContentId(), contentData.getParentId(),
						contentData.getParentName() != null ? contentData.getParentName() : null,
						contentData.getContentName(), contentData.getContentList(), contentData.getChild(),
						contentData.getLanguageId(), contentData.getHasChild(), contentData.getIsactive(),
						contentData.getSocialEnable() != null ?  contentData.getSocialEnable() : Boolean.FALSE,	
						contentData.getIsPinData() != null ? contentData.getIsPinData() : Boolean.FALSE,
						contentData.getLikeEnable() !=null ? contentData.getLikeEnable() : Boolean.TRUE,
					    contentData.getCommentEnable()!=null ?  contentData.getCommentEnable(): Boolean.TRUE,
					    contentData.getEnableAdminElearning() !=null ?  contentData.getEnableAdminElearning(): Boolean.FALSE
								);
				
				return addContentResponse;

			}
			else {
				AddContentResponse addContentResponse = new AddContentResponse(contentData.getId(),
						contentData.getCommunityId(), contentData.getContentId(), contentData.getParentId(),
						contentData.getParentName() != null ? contentData.getParentName() : null,
						contentData.getContentName(), contentData.getContentList(),
						dateWiseFilter(contentData.getChild()), contentData.getLanguageId(), contentData.getHasChild(),
						contentData.getIsactive(),
						contentData.getSocialEnable() != null ? contentData.getSocialEnable() : Boolean.FALSE,
						contentData.getIsPinData() != null ? contentData.getIsPinData() : Boolean.FALSE,
						contentData.getLikeEnable() != null ? contentData.getLikeEnable() : Boolean.TRUE,
						contentData.getCommentEnable() != null ? contentData.getCommentEnable() : Boolean.TRUE,
					    contentData.getEnableAdminElearning() !=null ?  contentData.getEnableAdminElearning(): Boolean.FALSE
	
						);
				
				return addContentResponse;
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
    public AddContentResponse updateContentFromDashboard(UpdateContentRequest updateContentRequest, UserDTO userDTO) {
        logger.info("CommunityServiceImpl - Inside updateContentFromDashboard method");

        try {
            ContentData contentData = new ContentData();

            if (updateContentRequest.getParentId().intValue() == 0 || contentDataRepository.existsByCommunityIdAndLanguageIdAndContentId(updateContentRequest.getCommunityId(),
                    updateContentRequest.getLanguageId(), updateContentRequest.getParentId())) {

                if (updateContentRequest.getParentId().intValue() != 0) {
                    contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(
                            updateContentRequest.getCommunityId(), updateContentRequest.getLanguageId(),
                            updateContentRequest.getParentId());

                    if (updateContentRequest.getParentName() != null)
                        contentData.setParentName(updateContentRequest.getParentName());
                    
//                    if (updateContentRequest.getContentName() != null)
//                        contentData.setContentName(updateContentRequest.getContentName());

//                    contentData.setLikeEnable(updateContentRequest.getLikeEnable() != null ? updateContentRequest.getLikeEnable() : true);
//                    contentData.setCommentEnable(updateContentRequest.getCommentEnable() != null ? updateContentRequest.getCommentEnable() : true);
                    contentBeforeEditRepository.save(modelMapper.map(contentData, ContentBeforeEdit.class));

                    contentData = updateChildContent(updateContentRequest, contentData);

                    contentData = save(contentData);
                }

                if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentId(updateContentRequest.getCommunityId(),
                        updateContentRequest.getLanguageId(), updateContentRequest.getContentId())) {
                    ContentData childData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(updateContentRequest.getCommunityId(),
                            updateContentRequest.getLanguageId(), updateContentRequest.getContentId());

                    if (updateContentRequest.getParentName() != null)
                        childData.setParentName(updateContentRequest.getParentName());

                  if (updateContentRequest.getContentName() != null)
                	  childData.setContentName(updateContentRequest.getContentName());
                    
                    childData.setLikeEnable(updateContentRequest.getLikeEnable() != null ? updateContentRequest.getLikeEnable() : true);
                    childData.setCommentEnable(updateContentRequest.getCommentEnable() != null ? updateContentRequest.getCommentEnable() : true);
                    childData.setContentList(updateContentRequest.getContentList()!=null?updateContentRequest.getContentList():contentData.getContentList());
                    contentBeforeEditRepository.save(modelMapper.map(childData, ContentBeforeEdit.class));

                    if (updateContentRequest.getParentName() != null && !updateContentRequest.getParentName().isEmpty())
                        childData.setParentName(updateContentRequest.getParentName());

                    childData = save(childData);

                    if (updateContentRequest.getParentId().intValue() == 0)
                        contentData = childData;
                }

                updateComponentMenuListLabel(updateContentRequest);

				if (!updateContentRequest.getDateWiseData()) {
					return new AddContentResponse(contentData.getId(), contentData.getCommunityId(),
							contentData.getContentId(), contentData.getParentId(),
							contentData.getParentName() != null ? contentData.getParentName() : null,
							contentData.getContentName(), contentData.getContentList(), contentData.getChild(),
							contentData.getLanguageId(), contentData.getHasChild(), contentData.getIsactive(),
							contentData.getSocialEnable(), contentData.getIsPinData(), contentData.getLikeEnable(),
							contentData.getCommentEnable(),contentData.getEnableAdminElearning());

				} else {
					return new AddContentResponse(contentData.getId(), contentData.getCommunityId(),
							contentData.getContentId(), contentData.getParentId(),
							contentData.getParentName() != null ? contentData.getParentName() : null,
							contentData.getContentName(), contentData.getContentList(),
							dateWiseFilter(contentData.getChild()), contentData.getLanguageId(),
							contentData.getHasChild(), contentData.getIsactive(), contentData.getSocialEnable(),
							contentData.getIsPinData(), contentData.getLikeEnable(), contentData.getCommentEnable(),contentData.getEnableAdminElearning());

				}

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
	public AddContentResponse changeSequenceForContent(ChangeSequenceForContentRequest changeSequenceForContentRequest,
			UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside changeSequenceForContent method");

		try {

			ContentData contentData = new ContentData();
			if(changeSequenceForContentRequest.getId() != null) {

			if(contentDataRepository.existsByCommunityIdAndLanguageIdAndContentIdAndParentId(changeSequenceForContentRequest.getCommunityId(),
					changeSequenceForContentRequest.getLanguageId(), changeSequenceForContentRequest.getContentId(),changeSequenceForContentRequest.getParentId())) {

				 contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndParentId(changeSequenceForContentRequest.getCommunityId(),
						 changeSequenceForContentRequest.getLanguageId(), changeSequenceForContentRequest.getContentId(),changeSequenceForContentRequest.getParentId());

				contentBeforeEditRepository.save(modelMapper.map(contentData, ContentBeforeEdit.class));

				contentData = changeSequenceForChild(changeSequenceForContentRequest,contentData);

				if(changeSequenceForContentRequest.getChangeSequenceForOtherLang())
					changeSequenceForOtherLanguages(changeSequenceForContentRequest,userDTO);

				contentData = save(contentData);

				cacheContentData(changeSequenceForContentRequest.getCommunityId(), changeSequenceForContentRequest.getLanguageId(), changeSequenceForContentRequest.getContentId(), changeSequenceForContentRequest.getParentId());
				cacheRoleWiseContent(changeSequenceForContentRequest.getCommunityId(), changeSequenceForContentRequest.getLanguageId(), changeSequenceForContentRequest.getContentId(), changeSequenceForContentRequest.getParentId());
			}
			else
				throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

			}

			return new AddContentResponse(
					contentData.getId(),contentData.getCommunityId(),
					contentData.getContentId(),contentData.getParentId(),contentData.getParentName() != null ? contentData.getParentName() : null,
					contentData.getContentName(),contentData.getContentList(),
					contentData.getChild(),contentData.getLanguageId(),contentData.getHasChild(),contentData.getIsactive(),contentData.getSocialEnable(),contentData.getIsPinData(),
					contentData.getLikeEnable(),contentData.getCommentEnable(),contentData.getEnableAdminElearning());

        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }

    }


    @Override
    public AddContentResponse deleteContentFromDashboard(DeleteContentRequest deleteContentRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside deleteContentFromDashboard method");

        try {

            ContentData contentData = new ContentData();

            if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentId(deleteContentRequest.getCommunityId(),
                    deleteContentRequest.getLanguageId(), deleteContentRequest.getParentId())) {

                contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(deleteContentRequest.getCommunityId(),
                        deleteContentRequest.getLanguageId(), deleteContentRequest.getParentId());

                contentBeforeEditRepository.save(modelMapper.map(contentData, ContentBeforeEdit.class));

                contentData = deleteChildContent(deleteContentRequest, contentData);

				contentData = save(contentData);

                cacheContentData(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());
                cacheRoleWiseContent(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());

                //update menu list based on delete function


                updateMenuListBasedOnActions(deleteContentRequest.getCommunityId(), deleteContentRequest.getContentId(), deleteContentRequest.getParentId(), false, "delete");

                
                if(!deleteContentRequest.getDateWiseData()) {
                	return new AddContentResponse(
                            contentData.getId(), contentData.getCommunityId(),
                            contentData.getContentId(), contentData.getParentId(),contentData.getParentName() != null ? contentData.getParentName() : null,
                            contentData.getContentName(), contentData.getContentList(),
                            contentData.getChild(), contentData.getLanguageId(), contentData.getHasChild(), contentData.getIsactive(), contentData.getSocialEnable(),contentData.getIsPinData()
                            ,contentData.getLikeEnable(),contentData.getCommentEnable(),contentData.getEnableAdminElearning());
                }
                else {
                	return new AddContentResponse(
                            contentData.getId(), contentData.getCommunityId(),
                            contentData.getContentId(), contentData.getParentId(),contentData.getParentName() != null ? contentData.getParentName() : null,
                            contentData.getContentName(), contentData.getContentList(),
                            dateWiseFilter(contentData.getChild()), contentData.getLanguageId(), contentData.getHasChild(), contentData.getIsactive(),contentData.getSocialEnable(),contentData.getIsPinData(),
                            contentData.getLikeEnable(),contentData.getCommentEnable(),contentData.getEnableAdminElearning());
                }
                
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
    public Integer checkIfChildPresent(DeleteContentRequest deleteContentRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside deleteContentFromDashboard method");

        try {

            Integer id = 0;
            if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentId(deleteContentRequest.getCommunityId(),
                    deleteContentRequest.getLanguageId(), deleteContentRequest.getContentId())) {

                ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(deleteContentRequest.getCommunityId(),
                        deleteContentRequest.getLanguageId(), deleteContentRequest.getContentId());

                id = contentData.getId().intValue();
            }
            return id;


        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }

    }

    @Override
    public String copyContentToAnotherLanguage(CopyContentRequest copyContentRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside copyContentToAnotherLanguage method");

        try {

            if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentIdAndParentId(
                    copyContentRequest.getCommunityId(), copyContentRequest.getDefaultLanguageId(), 1l, 0l)) {

                if (copyContentRequest.getContentType() == null)
                    copyContentRequest.setContentType("cms");

                List<ContentData> targetOldContentList = contentDataRepository.findByCommunityIdAndLanguageIdAndContentType(copyContentRequest.getCommunityId(), copyContentRequest.getTargetLanguageId(), copyContentRequest.getContentType());


                if (targetOldContentList != null && targetOldContentList.size() > 0) {

                    List<ContentBeforeEdit> contentBkpList = new ArrayList<ContentBeforeEdit>();
                    for (ContentData contentData : targetOldContentList) {
                        ContentBeforeEdit contentBkp = modelMapper.map(contentData, ContentBeforeEdit.class);
                        contentBkpList.add(contentBkp);
                    }
                    contentBeforeEditRepository.saveAll(contentBkpList);

                    contentDataRepository.deleteAll(targetOldContentList);
                    for (ContentData contentData : targetOldContentList) {
                        cacheContentData(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());
                        cacheRoleWiseContent(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());
                    }
                }

                List<ContentData> defaultLangContentList = contentDataRepository.findByCommunityIdAndLanguageIdAndContentType(copyContentRequest.getCommunityId(), copyContentRequest.getDefaultLanguageId(), copyContentRequest.getContentType());

                List<ContentData> targetContentList = new ArrayList<ContentData>();

                for (ContentData contentData : defaultLangContentList) {

                    ContentData targetContent = new ContentData(
                            SequenceGenerator.generateSequence(ContentData.SEQUENCE_NAME),
                            contentData.getCommunityId(), contentData.getContentId(), contentData.getParentId(),contentData.getParentName() != null ? contentData.getParentName() : null,
                            contentData.getContentType(), contentData.getContentName(),
                            contentData.getContentList(), contentData.getChild(), contentData.getHasChild(),
                            copyContentRequest.getTargetLanguageId().intValue(), contentData.getIsPinData(),contentData.getSocialEnable(),contentData.getEnableAdminElearning(),
                            contentData.getLikeEnable(),contentData.getCommentEnable());
                    // Delete data from redis
                    redisKeyUtils.deleteDataFromCache(targetContent.getCommunityId(),RedisKeyUtils.CONTENT_HIERARCHY_KEY,MongoDBUtils.CLEAR_GET_CONTENT_HIERARCHY);
                    targetContentList.add(targetContent);
                }
                saveAll(targetContentList);

                for (ContentData contentData : targetContentList) {
                    cacheContentData(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());
                    cacheRoleWiseContent(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());
                }

                return DashboardMessages.MSG_DASHBOARD_CONTENT_COPY;

            }
            throw new BadRequestException(ErrorMessages.DEFAULT_LANGUAGE_DATA_NOT_FOUND);


        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }

    @Override
    public String cloneContentToAnotherCommunity(CopyContentRequest copyContentRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside copyContentToAnotherLanguage method");

        try {

            String result = null;

            if (copyContentRequest.getContentType() == null) {

                result = cloneAllContentTypeData(copyContentRequest);

            } else if (copyContentRequest.getContentType() != null && !copyContentRequest.getContentType().isEmpty()) {

                result = cloneSpecificContentType(copyContentRequest);

            }

            if (!result.equalsIgnoreCase("Failure"))
                return DashboardMessages.MSG_DASHBOARD_CLONE_CONTENT.concat(result);
            else
                throw new BadRequestException(ErrorMessages.CLONE_CONTENT_FAILED);

        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }

    @Override
    public AddContentResponse activeInactiveContent(ActiveContentRequest activeContentRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside activeInactiveContent method");

        try {

            if (activeContentRequest.getParentId().intValue() == 0 || contentDataRepository.existsByCommunityIdAndLanguageIdAndContentId(activeContentRequest.getCommunityId(),
                    activeContentRequest.getLanguageId(), activeContentRequest.getParentId())) {
                ContentData contentData = new ContentData();

                if (activeContentRequest.getParentId().intValue() == 0)
                    activeContentRequest.setParentId(activeContentRequest.getContentId());

                contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(activeContentRequest.getCommunityId(),
                        activeContentRequest.getLanguageId(), activeContentRequest.getParentId());

                contentBeforeEditRepository.save(modelMapper.map(contentData, ContentBeforeEdit.class));

                // Active inactive content

                contentData = activeInactiveChildContent(activeContentRequest, contentData);

				contentData = save(contentData);

                cacheContentData(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());
                cacheRoleWiseContent(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());

                // active inactive the hierarchy
                activeInactiveHierarchicalContent(activeContentRequest.getContentId(), activeContentRequest.getCommunityId(), activeContentRequest.getLanguageId(), activeContentRequest.getIsActive());

                //update menu list based on active function
                updateMenuListBasedOnActions(activeContentRequest.getCommunityId(), activeContentRequest.getContentId(), activeContentRequest.getParentId(), activeContentRequest.getIsActive(), "");

                if(!activeContentRequest.getDateWiseData()) {
                	return new AddContentResponse(
                            contentData.getId(), contentData.getCommunityId(),
                            contentData.getContentId(), contentData.getParentId(),contentData.getParentName() != null ? contentData.getParentName() : null,
                            contentData.getContentName(), contentData.getContentList(),
                            contentData.getChild(), contentData.getLanguageId(), contentData.getHasChild(), contentData.getIsactive(),contentData.getSocialEnable(),
                            contentData.getIsPinData(),contentData.getLikeEnable(),contentData.getCommentEnable(),contentData.getEnableAdminElearning()
                           );
                }
                else {
                	return new AddContentResponse(
                            contentData.getId(), contentData.getCommunityId(),
                            contentData.getContentId(), contentData.getParentId(),contentData.getParentName() != null ? contentData.getParentName() : null,
                            contentData.getContentName(), contentData.getContentList(),
                            dateWiseFilter(contentData.getChild()), contentData.getLanguageId(),
                            contentData.getHasChild(), contentData.getIsactive(),contentData.getSocialEnable(),contentData.getIsPinData(),contentData.getLikeEnable(),contentData.getCommentEnable(),contentData.getEnableAdminElearning()
                          );
                }
                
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
    public String updateContentListByContentId(UpdateContentListByContentIdRequest updateContentListByContentIdRequest,
                                               UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside updateContentListByContentId method");

        try {
        	Boolean existingData = false;
        	
            if (communityContentListRepository.existsByCommunityId(updateContentListByContentIdRequest.getCommunityId())) {
                CommunityContentList communityContentList = communityContentListRepository.findByCommunityId(updateContentListByContentIdRequest.getCommunityId());
                List<ContentType> typeList = new ArrayList<ContentType>();
                for (ContentType contentType : communityContentList.getContentTypeList()) {
                    if (contentType.getContentId().intValue() == updateContentListByContentIdRequest.getContentId().intValue()) {
                        contentType.setIsactive(updateContentListByContentIdRequest.getIsactive());
                        existingData = true;
                    }
                    typeList.add(contentType);
                }


                List<ContentData> contentDataList = contentDataRepository.findByCommunityIdAndContentIdAndParentId(
                        updateContentListByContentIdRequest.getCommunityId(), updateContentListByContentIdRequest.getContentId(), 0l);

                for (ContentData contentData : contentDataList) {
                	if(contentData.getLanguageId().equals(updateContentListByContentIdRequest.getLanguageId())) {
                		if(!existingData) {
                			ContentType contentTypeData = new ContentType(
                					contentData.getContentId(),
                					contentData.getContentType(),
                					contentData.getContentName(),
                					null,null,true);
                			typeList.add(contentTypeData);
                		}
                	}
                    contentData.setIsactive(updateContentListByContentIdRequest.getIsactive());

				    save(contentData);

                }

                communityContentList.setContentTypeList(typeList);
                communityContentListRepository.save(communityContentList);

                return DashboardMessages.MSG_DASHBOARD_UPDATE_CONTENT_LIST;
            }

            throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);


        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }

    @Override
    public String cloneMultipleCommunityContent(
            CloneMultipleCommunityContentRequest cloneMultipleCommunityContentRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside copyContentToAnotherLanguage method");

        try {

            for (CloneContentDetails cloneDetails : cloneMultipleCommunityContentRequest.getCloneContentList()) {

                // getting content node of target community from root node and cloning it into target communityId

                Long cloneContentId = findContentFromSelectedCommunity(cloneDetails.getCommunityId(), cloneMultipleCommunityContentRequest.getLanguageId(), cloneMultipleCommunityContentRequest.getTargetCommunityId(), cloneDetails.getContentId());

                // cloning child nodes

                if (cloneContentId.intValue() != 0)
                    cloningChildNodes(cloneDetails.getCommunityId(), cloneMultipleCommunityContentRequest.getLanguageId(),
                            cloneMultipleCommunityContentRequest.getTargetCommunityId(), cloneDetails.getContentId(), 1l, cloneContentId,
                            1l);

            }

            return null;
        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }


    @Override
    public String cloneAdditionalContents(CloneAdditionalContentsRequest cloneAdditionalContentsRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside cloneAdditionalContents method");

        try {

            List<String> missingContentType = new ArrayList<String>();
            List<String> successfulContentType = new ArrayList<String>();

            for (AdditionalCloneContentDetails additionalCloneDetails : cloneAdditionalContentsRequest.getAddictionalCloneContentList()) {

                if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentType(
                        additionalCloneDetails.getCommunityId(), cloneAdditionalContentsRequest.getLanguageId(), additionalCloneDetails.getContentType())) {
                    List<ContentData> defaultCommunityContent = contentDataRepository.findByCommunityIdAndLanguageIdAndContentType(
                            additionalCloneDetails.getCommunityId(), cloneAdditionalContentsRequest.getLanguageId(), additionalCloneDetails.getContentType());

                    if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentType(cloneAdditionalContentsRequest.getTargetCommunityId(),
                            cloneAdditionalContentsRequest.getLanguageId(), additionalCloneDetails.getContentType())) {

                        List<ContentData> targetExistingData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentType(cloneAdditionalContentsRequest.getTargetCommunityId(),
                                cloneAdditionalContentsRequest.getLanguageId(), additionalCloneDetails.getContentType());

                        contentDataRepository.deleteAll(targetExistingData);
                    }

                    if (defaultCommunityContent != null && defaultCommunityContent.size() > 0) {

                        List<ContentData> targetCommunityContent = new ArrayList<ContentData>();

                        for (ContentData contentData : defaultCommunityContent) {

                            ContentData targetContent = new ContentData(
                                    SequenceGenerator.generateSequence(ContentData.SEQUENCE_NAME),
                                    cloneAdditionalContentsRequest.getTargetCommunityId(), contentData.getContentId(),
                                    contentData.getParentId(),contentData.getParentName() != null ? contentData.getParentName() : null, contentData.getContentType(), contentData.getContentName(),
                                    contentData.getContentList(), contentData.getChild(), contentData.getHasChild(),
                                    cloneAdditionalContentsRequest.getLanguageId(),contentData.getIsPinData(),contentData.getSocialEnable(),contentData.getLikeEnable(),contentData.getCommentEnable(),contentData.getEnableAdminElearning());
                            targetCommunityContent.add(targetContent);
                            // Delete data from redis
                            redisKeyUtils.deleteDataFromCache(targetContent.getCommunityId(),RedisKeyUtils.CONTENT_HIERARCHY_KEY,MongoDBUtils.CLEAR_GET_CONTENT_HIERARCHY);
                        }
                        saveAll(targetCommunityContent);
                    }

                    successfulContentType.add(additionalCloneDetails.getContentType());
                } else {
                    missingContentType.add(additionalCloneDetails.getContentType());
                }
            }
            String result = null;
            if (successfulContentType.size() > 0 && missingContentType.size() > 0)
                result = "Data is cloned successfully except for " + String.join(", ", missingContentType);
            else if (successfulContentType.size() > 0 && missingContentType.size() == 0)
                result = "Data is cloned successfully";
            else
                result = "Data cloning failed as master data not available";
            return result;
        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }

    }

    private void updateMenuListBasedOnActions(String communityId, Long contentId, Long parentId, Boolean isActive, String action) {

        if (parentId.intValue() == 1) {

            MasterCommunityComponent masterCommunityComponent = communityComponentRepository.findByCommunityId(communityId);

            addingComponentToMasterComponent(contentId, isActive, action, masterCommunityComponent);

            addingComponentToCommunityRole(communityId, contentId, isActive, action);

        }
    }

    private void addingComponentToCommunityRole(String communityId, Long contentId, Boolean isActive, String action) {

        List<MasterCommunityRole> masterCommunityRoleList = masterCommunityRoleRepository
                .findByCommunityId(communityId);

        List<MasterCommunityRole> finalCommunityRoleList = new ArrayList<MasterCommunityRole>();

        for (MasterCommunityRole masterCommunityRole : masterCommunityRoleList) {

            if (masterCommunityRole.getComponentList() != null
                    && masterCommunityRole.getComponentList().getMobileSections() != null) {

                List<ComponentVariables> variableList = new ArrayList<ComponentVariables>();
                List<ComponentVariables> editedVariableList = new LinkedList<ComponentVariables>();

                if (masterCommunityRole.getComponentList().getMobileSections().get(0).getChilds() != null)
                    variableList = masterCommunityRole.getComponentList().getMobileSections().get(0).getChilds();

                if (action != null && action.equalsIgnoreCase("Delete")) {

                    for (ComponentVariables componentVariable : variableList) {

                        if (componentVariable.getComponentId().intValue() != contentId.intValue())
                            editedVariableList.add(componentVariable);
                    }
                } else {
                    for (ComponentVariables componentVariable : variableList) {

                        if (componentVariable.getComponentId().intValue() == contentId.intValue()) {
                            componentVariable.setVisible(isActive);
                            componentVariable.setIsactive(isActive);
                        }

                        editedVariableList.add(componentVariable);
                    }
                }

                masterCommunityRole.getComponentList().getMobileSections().get(0).setChilds(editedVariableList);

                finalCommunityRoleList.add(masterCommunityRole);
            }
        }

        masterCommunityRoleRepository.saveAll(finalCommunityRoleList);
    }

    private void addingComponentToMasterComponent(Long contentId, Boolean isActive, String action,
                                                  MasterCommunityComponent masterCommunityComponent) {
        if (masterCommunityComponent.getComponentList() != null
                && masterCommunityComponent.getComponentList().getMobileSections() != null) {

            List<ComponentVariables> variableList = new LinkedList<ComponentVariables>();
            List<ComponentVariables> editedVariableList = new LinkedList<ComponentVariables>();

            if (masterCommunityComponent.getComponentList().getMobileSections().get(0).getChilds() != null)
                variableList = masterCommunityComponent.getComponentList().getMobileSections().get(0).getChilds();

            if (action != null && action.equalsIgnoreCase("delete")) {

                for (ComponentVariables componentVariable : variableList) {

                    if (componentVariable.getComponentId().intValue() != contentId.intValue())
                        editedVariableList.add(componentVariable);
                }
            } else {
                for (ComponentVariables componentVariable : variableList) {

                    if (componentVariable.getComponentId().intValue() == contentId.intValue()) {
                        componentVariable.setVisible(isActive);
                        componentVariable.setIsactive(isActive);
                    }

                    editedVariableList.add(componentVariable);
                }
            }
            masterCommunityComponent.getComponentList().getMobileSections().get(0).setChilds(editedVariableList);

            communityComponentRepository.save(masterCommunityComponent);
        }
    }

    private ContentData updateChildContent(UpdateContentRequest updateContentRequest, ContentData contentData) {

        for (int i = 0; i < contentData.getChild().size(); i++) {

            ChildContent childContent = contentData.getChild().get(i);

            if (childContent.getContentId().intValue() == updateContentRequest.getContentId().intValue()) {

                if (updateContentRequest.getContentName() != null && !updateContentRequest.getContentName().isEmpty())
                    childContent.setContentName(updateContentRequest.getContentName());
                if (updateContentRequest.getParentName() != null && !updateContentRequest.getParentName().isEmpty())
                    childContent.setParentName(updateContentRequest.getParentName());
                if (updateContentRequest.getContentList() != null && !updateContentRequest.getContentList().isEmpty())
                    childContent.setContentList(updateContentRequest.getContentList());
                if (updateContentRequest.getHasChild() != null)
                    childContent.setHasChild(updateContentRequest.getHasChild());
                if (updateContentRequest.getParentId() != null)
                    childContent.setParentId(updateContentRequest.getParentId());
                if (updateContentRequest.getSocialEnable() != null)
                    childContent.setSocialEnable(updateContentRequest.getSocialEnable());
                if(Objects.isNull(childContent.getCreatedDate()))
                	childContent.setCreatedDate(new Date());
//                if (updateContentRequest.getOrganisationName() != null && !updateContentRequest.getOrganisationName().isEmpty())
//                    childContent.setOrganisationName(updateContentRequest.getOrganisationName());
//                if (updateContentRequest.getCountry() != null && !updateContentRequest.getCountry().isEmpty())
//                    childContent.setCountry(updateContentRequest.getCountry());
                
                childContent.setLastModifiedDate(new Date());
                
                childContent.setIsPinData(updateContentRequest.getIsPinData() != null ? updateContentRequest.getIsPinData() : Boolean.FALSE);
                childContent.setLikeEnable(updateContentRequest.getLikeEnable() != null ? updateContentRequest.getLikeEnable() : childContent.getLikeEnable());
                childContent.setCommentEnable(updateContentRequest.getCommentEnable() != null ? updateContentRequest.getCommentEnable() : childContent.getCommentEnable());

                contentData.getChild().set(i, childContent);
                break;
            }
        }

        return contentData;
    }

    private ContentData changeSequenceForChild(ChangeSequenceForContentRequest changeSequenceForContentRequest,
                                               ContentData contentData) {

        List<ChildContent> childList = new LinkedList<ChildContent>();

        for (Long childComponentIds : changeSequenceForContentRequest.getChildIds()) {

            for (ChildContent childContent : contentData.getChild()) {

                if (childContent.getContentId().intValue() == childComponentIds.intValue()) {
                    childList.add(childContent);
                    break;

                }

            }
        }

        if (childList != null && childList.size() > 0 && childList.size() == contentData.getChild().size())
            contentData.setChild(childList);

        return contentData;
    }

    private Map<Long, String> findingContentIds(GetRoleWiseContentRequest getRoleWiseContentRequest, ContentData contentData) {

        logger.info("CommunityServiceImpl - Inside findingContentIds method");

        Map<Long, String> contentMap = new HashMap<Long, String>();
        contentMap.put(contentData.getContentId(), contentData.getContentName());
        for (ChildContent childContent : contentData.getChild())
            contentMap.put(childContent.getContentId(), childContent.getContentName());

        return contentMap;
    }

    private Map<Long, ContentActions> incrementingViewCountForContent(GetRoleWiseContentRequest getRoleWiseContentRequest,
                                                                      Map<Long, String> contentMap) {
        logger.info("CommunityServiceImpl - Inside incrementingViewCountForContent method");

        List<ContentActions> contentActionList = new ArrayList<ContentActions>();
        ContentActions contentActions = new ContentActions();

        Map<Long, ContentActions> conntentActionsMap = new HashMap<>();

        for (Map.Entry<Long, String> map : contentMap.entrySet()) {

            if (contentActionRepository.existsByContentIdAndLanguageIdAndCommunityId(map.getKey(), getRoleWiseContentRequest.getLanguageId(), getRoleWiseContentRequest.getCommunityId())) {
                
            	List<ContentActions> contentActionsList = contentActionRepository.findByCommunityIdAndContentIdAndLanguageId( getRoleWiseContentRequest.getCommunityId(),map.getKey(), getRoleWiseContentRequest.getLanguageId());
            	
            	if(contentActionsList.size()>0) {
            		int index = contentActionsList.size();
            		for(ContentActions contentActionsData : contentActionsList) {
            			if(index==1) {
            				break;
            			}
            			else {
            				contentActionRepository.deleteById(contentActionsData.getId());
            			}
            			index--;
            		}
            	}
            	
            	contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(map.getKey(), getRoleWiseContentRequest.getLanguageId(), getRoleWiseContentRequest.getCommunityId());

                if (Objects.isNull(contentActions.getTotalViews()))
                    contentActions.setTotalViews(1l);
                else
                    contentActions.setTotalViews(contentActions.getTotalViews() + 1l);
            } else {
                contentActions = new ContentActions(SequenceGenerator.generateSequence(ContentActions.SEQUENCE_NAME),
                        map.getKey(), map.getValue(), getRoleWiseContentRequest.getCommunityId(), 1l, getRoleWiseContentRequest.getLanguageId());
            }


            contentActionList.add(contentActions);
            conntentActionsMap.put(map.getKey(), contentActions);

        }
        contentActionRepository.saveAll(contentActionList);

        return conntentActionsMap;
    }

	private ContentData updateHasChildForComponent(AddContentFromDashboardRequest request, ContentData parentContent) {

		if (parentContent == null || parentContent.getChild() == null) {
			return parentContent;
		}

		Long requestContentId = request.getContentId();

		for (int i = 0; i < parentContent.getChild().size(); i++) {

			ChildContent contentChild = parentContent.getChild().get(i);

			// 🔥 NULL-SAFE CHECK
			if (contentChild.getContentId() == null) {
				continue;
			}

			if (contentChild.getContentId().equals(requestContentId)) {

				contentChild.setHasChild(true);
				contentChild.setIsPinData(contentChild.getIsPinData());

				parentContent.getChild().set(i, contentChild);
				break;
			}
		}

		return parentContent;
	}

    private ContentData saveChildContent(AddContentFromDashboardRequest addContentFromDashboardRequest,
                                         ContentData contentData) {

        List<ChildContent> childList = new ArrayList<ChildContent>();

        childContentId = null;
        if (addContentFromDashboardRequest.getChilds() != null) {
            for (ChildContent inputChild : addContentFromDashboardRequest.getChilds()) {

                ChildContent childContent = new ChildContent(
                        SequenceGenerator.generateSequence(ContentData.CONTENTID_SEQUENCE_NAME),
                        inputChild.getParentId(),inputChild.getParentName() != null ? inputChild.getParentName() : null, inputChild.getContentName(), inputChild.getContentList(),
                        inputChild.getHasChild(), true, true,addContentFromDashboardRequest.getIsPinData() != null ? addContentFromDashboardRequest.getIsPinData() : Boolean.FALSE,addContentFromDashboardRequest.getLikeEnable(),addContentFromDashboardRequest.getCommentEnable(),new Date(),new Date());

                childContentId = childContent.getContentId();

                if (contentData.getChild() != null)
                    contentData.getChild().add(childContent);
                else {
                    childList.add(childContent);
                    contentData.setChild(childList);
                }

            }
        }
        return contentData;
    }

    private List<Long> findingComponentsMappedToRole(GetRoleWiseContentRequest getRoleWiseContentRequest, List<ComponentVariables> componentVariables) {

        logger.info("CommunityServiceImpl - Inside findingComponentsMappedToRole method");

        List<Long> componentIds = new ArrayList<Long>();
        for (ComponentVariables componentVariable : componentVariables) {

            if (getRoleWiseContentRequest.getContentId().equals(componentVariable.getComponentId())) {
                componentVariable.getChilds().stream().forEach(i -> componentIds.add(i.getComponentId()));
                return componentIds;
            } else {
                List<Long> childComponentIds = findingComponentsMappedToRole(getRoleWiseContentRequest,
                        componentVariable.getChilds());
                if (Objects.nonNull(childComponentIds))
                    return childComponentIds;
            }
        }
        return null;

    }

    private List<ChildContentResponse> addingViewCountToResponse(Map<Long, ContentActions> conntentActionsMap,
                                                                 List<ChildContent> childcontents, GetRoleWiseContentRequest getRoleWiseContentRequest) {

        logger.info("CommunityServiceImpl - Inside addingViewCountToResponse method");

        List<ChildContentResponse> childContentResponseList = new ArrayList<ChildContentResponse>();
        for (ChildContent childContent : childcontents) {
        	
			
			Query query = new Query(Criteria.where("communityId").is(getRoleWiseContentRequest.getCommunityId())).
					addCriteria(Criteria.where("contentId").is(childContent.getContentId()))
					.addCriteria(Criteria.where("languageId").is(getRoleWiseContentRequest.getLanguageId()))
					.addCriteria(Criteria.where("userId").is(getRoleWiseContentRequest.getUserId()));
			ContentLikes contentLike = mongoTemplate.findOne(query,ContentLikes.class);
            ContentActions contentActionsForComponent = conntentActionsMap.get(childContent.getContentId());

            ChildContentResponse childContentResponse = new ChildContentResponse(
                    childContent.getContentId(), childContent.getContentName(), childContent.getContentList(), childContent.getHasChild(),
                    contentActionsForComponent.getTotalViews(), contentActionsForComponent.getTotalLikes(), contentActionsForComponent.getTotalComments(), null!= contentLike ? true:false);

            childContentResponseList.add(childContentResponse);

        }
        return childContentResponseList;
    }


    private ContentData deleteChildContent(DeleteContentRequest deleteContentRequest, ContentData contentData) {

    	List<Long> contentIds= new ArrayList<>();
        for (int i = 0; i < contentData.getChild().size(); i++) {

            ChildContent childContent = contentData.getChild().get(i);

            if (childContent.getContentId().intValue() == deleteContentRequest.getContentId().intValue()) {
            	contentIds.add(childContent.getContentId());
                contentData.getChild().remove(i);
                break;
            }
        }
        Query query = new Query(Criteria.where("communityId").is(deleteContentRequest.getCommunityId()))
        		.addCriteria(Criteria.where("isActive").is(true))
        		.addCriteria(Criteria.where("contentId").in(contentIds));
        logger.info("Content Id to be Removed {} ",contentIds);
        mongoTemplate.remove(query,CmsPinnedData.class);

        return contentData;
    }

    private void addComponentToMenuList(AddContentFromDashboardRequest addContentFromDashboardRequest,
                                        ContentData contentData) {

        if (addContentFromDashboardRequest.getContentId().intValue() == 1 && addContentFromDashboardRequest.getParentId().intValue() == 0) {

            MasterCommunityComponent masterCommunityComponent = communityComponentRepository.findByCommunityId(addContentFromDashboardRequest.getCommunityId());

            ComponentVariables componentVariables = new ComponentVariables(childContentId, addContentFromDashboardRequest.getChilds().get(0).getContentName(),
                    addContentFromDashboardRequest.getChilds().get(0).getContentName(), addContentFromDashboardRequest.getChilds().get(0).getContentName(),
                    "List", "", true, "label", true,true);


            Translations translations = translationsRepository.findByCommunityIdAndLanguageIdAndLabelType(addContentFromDashboardRequest.getCommunityId(),
                    addContentFromDashboardRequest.getLanguageId(), "Mobile");


            if (translations != null && translations.getLabel() != null) {

                Map<String, String> labelMap = translations.getLabel();

                if (!labelMap.containsKey(addContentFromDashboardRequest.getChilds().get(0).getContentName())) {
                    labelMap.put(addContentFromDashboardRequest.getChilds().get(0).getContentName(), addContentFromDashboardRequest.getChilds().get(0).getContentName());
                    translations.setLabel(labelMap);
                    translations.setLabelType("Mobile");
                }

                redisKeyUtils.delete(RedisKeyUtils.TRANSLATIONS_KEY, translations.getCommunityId());
                translationsRepository.save(translations);

            }


            if (masterCommunityComponent.getComponentList() != null && masterCommunityComponent.getComponentList().getMobileSections() != null) {

                List<ComponentVariables> variableList = new ArrayList<ComponentVariables>();

                if (masterCommunityComponent.getComponentList().getMobileSections().get(0).getChilds() != null)
                    variableList = masterCommunityComponent.getComponentList().getMobileSections().get(0).getChilds();

                variableList.add(componentVariables);

                masterCommunityComponent.getComponentList().getMobileSections().get(0).setChilds(variableList);

                communityComponentRepository.save(masterCommunityComponent);
            }


            List<MasterCommunityRole> masterCommunityRoleList = masterCommunityRoleRepository.findByCommunityId(addContentFromDashboardRequest.getCommunityId());

            List<MasterCommunityRole> finalCommunityRoleList = new ArrayList<MasterCommunityRole>();

            for (MasterCommunityRole masterCommunityRole : masterCommunityRoleList) {

                if (masterCommunityRole.getComponentList() != null && masterCommunityRole.getComponentList().getMobileSections() != null) {

                    List<ComponentVariables> variableList = new ArrayList<ComponentVariables>();

                    if (masterCommunityRole.getComponentList().getMobileSections().get(0).getChilds() != null)
                        variableList = masterCommunityRole.getComponentList().getMobileSections().get(0).getChilds();

                    variableList.add(componentVariables);

                    masterCommunityRole.getComponentList().getMobileSections().get(0).setChilds(variableList);

                    finalCommunityRoleList.add(masterCommunityRole);
                }
            }

            masterCommunityRoleRepository.saveAll(finalCommunityRoleList);
        }
    }

    private void contentAdditionForOtherLanguages(AddContentFromDashboardRequest addContentFromDashboardRequest,
                                                  UserDTO userDTO) {

        Community community = communityRepository.findById(addContentFromDashboardRequest.getCommunityId()).get();

        Set<Integer> languageIdList = new HashSet<Integer>();

        community.getCommunityLanguageLinking().stream().forEach(i -> languageIdList.add(i.getLanguageId().intValue()));

        languageIdList.remove(addContentFromDashboardRequest.getLanguageId());


        for (Integer languageId : languageIdList) {

            Long contentId = 1l;
            List<MasterContentType> masterContentTypeList = masterContentTypeRepository.findAll();

            for (MasterContentType masterContentType : masterContentTypeList) {
                if (addContentFromDashboardRequest.getContentType() != null && addContentFromDashboardRequest
                        .getContentType().equalsIgnoreCase(masterContentType.getContentType())) {
                    contentId = masterContentType.getContentId();
                    break;
                }
            }

            DeleteContentRequest deleteContentRequest = new DeleteContentRequest(addContentFromDashboardRequest.getCommunityId(), contentId, 0l,
                    languageId);

            Integer i = checkIfChildPresent(deleteContentRequest, userDTO);

            if (i != 0)
                copyChildContentForTargetLanuage(addContentFromDashboardRequest, languageId.intValue());

        }
    }

    private void copyChildContentForTargetLanuage(AddContentFromDashboardRequest addContentFromDashboardRequest, Integer targetLanguageId) {

        ContentData defaultContentData = new ContentData();

        ContentData targetContentData = new ContentData();
        if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentIdAndParentId(addContentFromDashboardRequest.getCommunityId(),
                addContentFromDashboardRequest.getLanguageId(), addContentFromDashboardRequest.getContentId(), addContentFromDashboardRequest.getParentId())) {

            defaultContentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndParentId(addContentFromDashboardRequest.getCommunityId(),
                    addContentFromDashboardRequest.getLanguageId(), addContentFromDashboardRequest.getContentId(), addContentFromDashboardRequest.getParentId());


            if (addContentFromDashboardRequest.getId() != null)
                targetContentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndParentId(addContentFromDashboardRequest.getCommunityId(),
                        targetLanguageId, addContentFromDashboardRequest.getContentId(), addContentFromDashboardRequest.getParentId());
            else
                targetContentData = new ContentData(SequenceGenerator.generateSequence(ContentData.SEQUENCE_NAME),
                        addContentFromDashboardRequest.getCommunityId(), addContentFromDashboardRequest.getContentId(), addContentFromDashboardRequest.getParentId(),
                        addContentFromDashboardRequest.getParentName() != null ? addContentFromDashboardRequest.getParentName() : null ,addContentFromDashboardRequest.getContentType() != null ? addContentFromDashboardRequest.getContentType() : "cms", addContentFromDashboardRequest.getContentName(), addContentFromDashboardRequest.getContentList(),
                        null, addContentFromDashboardRequest.getHasChild(), targetLanguageId.intValue(), addContentFromDashboardRequest.getIsPinData() != null ? addContentFromDashboardRequest.getIsPinData() : Boolean.FALSE,addContentFromDashboardRequest.getSocialEnable(),addContentFromDashboardRequest.getLikeEnable(),addContentFromDashboardRequest.getCommentEnable(),addContentFromDashboardRequest.getEnableAdminElearning());


            if (addContentFromDashboardRequest.getContentType() != null && addContentFromDashboardRequest.getContentType().equalsIgnoreCase("form")) {

                Map<Integer, FormQuestions> differentLangQuestionMap = new HashMap<Integer, FormQuestions>();
                targetContentData.getContentList().get(0).getQuestionList().stream().forEach(i -> differentLangQuestionMap.put(i.getQuestionId(), i));

                for (FormQuestions formQuestions : defaultContentData.getContentList().get(0).getQuestionList()) {

                    if (!differentLangQuestionMap.containsKey(formQuestions.getQuestionId()))
                        targetContentData.getContentList().get(0).getQuestionList().add(formQuestions);
                }

            }

            if (targetContentData != null) {
                if (targetContentData.getChild() != null && targetContentData.getChild().size() > 0)
                    targetContentData.getChild().add(getNewlyAddedChildContent(defaultContentData));
                else {
                    List<ChildContent> childContents = new ArrayList<ChildContent>();
                    childContents.add(getNewlyAddedChildContent(defaultContentData));
                    targetContentData.setChild(childContents);
                }
				save(targetContentData);

                cacheContentData(targetContentData.getCommunityId(), targetContentData.getLanguageId(), targetContentData.getContentId(), targetContentData.getParentId());
                cacheRoleWiseContent(targetContentData.getCommunityId(), targetContentData.getLanguageId(), targetContentData.getContentId(), targetContentData.getParentId());

            }

            if (addContentFromDashboardRequest.getParentId() != null && addContentFromDashboardRequest.getParentId() != 0) {

                ContentData parentContent = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(addContentFromDashboardRequest.getCommunityId(), targetLanguageId,
                        addContentFromDashboardRequest.getParentId());

                if (parentContent != null) {
                    contentBeforeEditRepository.save(modelMapper.map(parentContent, ContentBeforeEdit.class));

                    parentContent = updateHasChildForComponent(addContentFromDashboardRequest, parentContent);

			        save(parentContent);

                    cacheContentData(parentContent.getCommunityId(), parentContent.getLanguageId(), parentContent.getContentId(), parentContent.getParentId());
                    cacheRoleWiseContent(parentContent.getCommunityId(), parentContent.getLanguageId(), parentContent.getContentId(), parentContent.getParentId());

                }
            }
        }
    }

    private ChildContent getNewlyAddedChildContent(ContentData defaultContentData) {

        if (defaultContentData.getChild() != null) {
            for (ChildContent childContent : defaultContentData.getChild()) {

                if (childContent.getContentId().intValue() == childContentId.intValue())
                    return childContent;


            }
        }
        return null;
    }

    private ContentData contentAdditionForDefaultLanguage(AddContentFromDashboardRequest addContentFromDashboardRequest) {

        ContentData contentData = new ContentData();
        if (addContentFromDashboardRequest.getId() != null) {

            if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentIdAndParentId(addContentFromDashboardRequest.getCommunityId(),
                    addContentFromDashboardRequest.getLanguageId(), addContentFromDashboardRequest.getContentId(), addContentFromDashboardRequest.getParentId())) {

                contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndParentId(addContentFromDashboardRequest.getCommunityId(),
                        addContentFromDashboardRequest.getLanguageId(), addContentFromDashboardRequest.getContentId(), addContentFromDashboardRequest.getParentId());

                if (addContentFromDashboardRequest.getParentName() != null && !addContentFromDashboardRequest.getParentName().isEmpty())
                    contentData.setParentName(addContentFromDashboardRequest.getParentName());
                
                contentBeforeEditRepository.save(modelMapper.map(contentData, ContentBeforeEdit.class));
                
                if (addContentFromDashboardRequest.getParentName() != null && !addContentFromDashboardRequest.getParentName().isEmpty())
                    contentData.setParentName(addContentFromDashboardRequest.getParentName());

                if (addContentFromDashboardRequest.getContentName() != null && !addContentFromDashboardRequest.getContentName().isEmpty())
                    contentData.setContentName(addContentFromDashboardRequest.getContentName());

                if (addContentFromDashboardRequest.getContentList() != null && !addContentFromDashboardRequest.getContentList().isEmpty())
                    contentData.setContentList(addContentFromDashboardRequest.getContentList());
                
                contentData.setIsPinData(addContentFromDashboardRequest.getIsPinData() !=null ? addContentFromDashboardRequest.getIsPinData() : Boolean.FALSE);
                
                contentData.setHasChild(true);

                contentData = saveChildContent(addContentFromDashboardRequest, contentData);

                if (contentData.getContentList() != null && contentData.getContentList().size() > 0 && contentData.getContentList().get(0) != null && contentData.getContentList().get(0).getQuestionList() != null) {


                    for (int i = 0; i < contentData.getContentList().get(0).getQuestionList().size(); i++) {

                        if (contentData.getContentList().get(0).getQuestionList().get(i).getQuestionId() == null)
                            contentData.getContentList().get(0).getQuestionList().get(i).setQuestionId((int) SequenceGenerator.generateSequence(FormQuestions.SEQUENCE_NAME));

                        contentData.getContentList().get(0).getQuestionList().set(i, contentData.getContentList().get(0).getQuestionList().get(i));
                    }
                }
			    contentData = save(contentData);
                cacheContentData(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());
                cacheRoleWiseContent(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());


            } else
                throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

        } else {

            if (addContentFromDashboardRequest.getContentType() != null) {
                contentData = new ContentData(SequenceGenerator.generateSequence(ContentData.SEQUENCE_NAME),
                        addContentFromDashboardRequest.getCommunityId(), addContentFromDashboardRequest.getContentId(), addContentFromDashboardRequest.getParentId(),
                        addContentFromDashboardRequest.getParentName() != null ? addContentFromDashboardRequest.getParentName() : null,addContentFromDashboardRequest.getContentType() != null ? addContentFromDashboardRequest.getContentType() : "cms", addContentFromDashboardRequest.getContentName(), addContentFromDashboardRequest.getContentList(),
                        saveChildContent(addContentFromDashboardRequest, new ContentData()).getChild(),
                        addContentFromDashboardRequest.getHasChild(), addContentFromDashboardRequest.getLanguageId().intValue(),addContentFromDashboardRequest.getIsPinData(),addContentFromDashboardRequest.getSocialEnable(),addContentFromDashboardRequest.getLikeEnable(),addContentFromDashboardRequest.getCommentEnable(),addContentFromDashboardRequest.getEnableAdminElearning());
            }
            
            if (contentData.getContentList() != null && contentData.getContentList().size() > 0 && contentData.getContentList().get(0) != null && contentData.getContentList().get(0).getQuestionList() != null) {

                if (contentData.getContentList().get(0).getQuestionList() != null) {

                    for (int i = 0; i < contentData.getContentList().get(0).getQuestionList().size(); i++) {

                        if (contentData.getContentList().get(0).getQuestionList().get(i).getQuestionId() == null)
                            contentData.getContentList().get(0).getQuestionList().get(i).setQuestionId((int) SequenceGenerator.generateSequence(FormQuestions.SEQUENCE_NAME));

                        contentData.getContentList().get(0).getQuestionList().set(i, contentData.getContentList().get(0).getQuestionList().get(i));
                    }
                }
            }
			contentData = save(contentData);
            cacheContentData(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());
            cacheRoleWiseContent(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());

        }

        if (addContentFromDashboardRequest.getParentId() != null && addContentFromDashboardRequest.getParentId() != 0) {

            ContentData parentContent = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(addContentFromDashboardRequest.getCommunityId(), addContentFromDashboardRequest.getLanguageId(),
                    addContentFromDashboardRequest.getParentId());

            contentBeforeEditRepository.save(modelMapper.map(parentContent, ContentBeforeEdit.class));

            parentContent = updateHasChildForComponent(addContentFromDashboardRequest, parentContent);
			save(parentContent);
            cacheContentData(parentContent.getCommunityId(), parentContent.getLanguageId(), parentContent.getContentId(), parentContent.getParentId());
            cacheRoleWiseContent(parentContent.getCommunityId(), parentContent.getLanguageId(), parentContent.getContentId(), parentContent.getParentId());


        }
        return contentData;
    }

    private void changeSequenceForOtherLanguages(ChangeSequenceForContentRequest changeSequenceForContentRequest,
                                                 UserDTO userDTO) {

        Community community = communityRepository.findById(changeSequenceForContentRequest.getCommunityId()).get();

        Set<Integer> languageIdList = new HashSet<Integer>();

        community.getCommunityLanguageLinking().stream().forEach(i -> languageIdList.add(i.getLanguageId().intValue()));

        languageIdList.remove(changeSequenceForContentRequest.getLanguageId());

        for (Integer languageId : languageIdList) {

            DeleteContentRequest deleteContentRequest = new DeleteContentRequest(
                    changeSequenceForContentRequest.getCommunityId(), 1l, 0l, languageId);

            Integer i = checkIfChildPresent(deleteContentRequest, userDTO);

            if (i != 0) {

                ContentData targetContent = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndParentId(
                        changeSequenceForContentRequest.getCommunityId(), languageId.intValue(),
                        changeSequenceForContentRequest.getContentId(), changeSequenceForContentRequest.getParentId());

                contentBeforeEditRepository.save(modelMapper.map(targetContent, ContentBeforeEdit.class));
                targetContent = changeSequenceForChild(changeSequenceForContentRequest, targetContent);
				save(targetContent);
                cacheContentData(targetContent.getCommunityId(), targetContent.getLanguageId(), targetContent.getContentId(), targetContent.getParentId());
                cacheRoleWiseContent(targetContent.getCommunityId(), targetContent.getLanguageId(), targetContent.getContentId(), targetContent.getParentId());

            }

        }
    }


    private void activeInactiveHierarchicalContent(Long contentId, String communityId, Integer languageId, Boolean isActive) {

        if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentId(communityId,
                languageId, contentId)) {

            ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(communityId,
                    languageId, contentId);

            contentBeforeEditRepository.save(modelMapper.map(contentData, ContentBeforeEdit.class));

            contentData.setIsactive(isActive);
            contentData.setIsPinData(false);
            List<Long> contentIds = new ArrayList<>();
            // Active inactive content
            for (int i = 0; i < contentData.getChild().size(); i++) {

                ChildContent childContent = contentData.getChild().get(i);

                childContent.setIsactive(isActive);
                childContent.setIsPinData(false);
                contentIds.add(childContent.getContentId());
                contentData.getChild().set(i, childContent);

                activeInactiveHierarchicalContent(childContent.getContentId(), communityId, languageId, isActive);

            }
            Query query = new Query(Criteria.where("communityId").is(communityId))
            		.addCriteria(Criteria.where("isActive").is(true))
            		.addCriteria(Criteria.where("contentId").in(contentIds));
            Update update = new Update().set("isActive", isActive).set("isPinData",false);
            logger.info("Content Id to be Removed - Inactive Flow  {} ",contentIds);
            mongoTemplate.updateMulti(query,update,CmsPinnedData.class);
			contentData = save(contentData);
            cacheContentData(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());
            cacheRoleWiseContent(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());

        }
    }

    private ContentData activeInactiveChildContent(ActiveContentRequest activeContentRequest, ContentData contentData) {

    	List<Long> contentIds = new ArrayList<>();
        for (int i = 0; i < contentData.getChild().size(); i++) {

            ChildContent childContent = contentData.getChild().get(i);

            if (childContent.getContentId().intValue() == activeContentRequest.getContentId().intValue()) {

                childContent.setIsactive(activeContentRequest.getIsActive());
                childContent.setIsPinData(false);
                contentIds.add(childContent.getContentId());
                if(childContent.getCreatedDate() != null)
                	childContent.setCreatedDate(new Date());
                
                if(childContent.getLastModifiedDate() != null)
                	childContent.setLastModifiedDate(new Date());
                

                contentData.getChild().set(i, childContent);

                break;
            }
        }
        Query query = new Query(Criteria.where("communityId").is(activeContentRequest.getCommunityId()))
        		.addCriteria(Criteria.where("isActive").is(true))
        		.addCriteria(Criteria.where("contentId").in(contentIds));
        logger.info("Content Id to be Removed {} ",contentIds);
        Update update = new Update().set("isActive", activeContentRequest.getIsActive()).set("isPinData",false);
        mongoTemplate.updateMulti(query,update,CmsPinnedData.class);

        return contentData;
    }


    private String cloneSpecificContentType(CopyContentRequest copyContentRequest) {
        String result;
        if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentType(
                copyContentRequest.getCommunityId(), copyContentRequest.getDefaultLanguageId(),
                copyContentRequest.getContentType())) {

            backupBeforeCloningContent(copyContentRequest, copyContentRequest.getContentType());

            cloningToTargetCommunity(copyContentRequest, copyContentRequest.getContentType());

            result = copyContentRequest.getContentType();

            if (copyContentRequest.getContentType().equalsIgnoreCase("cms"))
                cloneInformationTabMenuList(copyContentRequest);

        } else
            result = "Failure";
        return result;
    }

    private String cloneAllContentTypeData(CopyContentRequest copyContentRequest) {
        String result;
        List<MasterContentType> masterContentTypeList = masterContentTypeRepository.findAll();
        List<String> contentType = new ArrayList<String>();

        for (MasterContentType masterContentType : masterContentTypeList) {

            if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentType(
                    copyContentRequest.getCommunityId(), copyContentRequest.getDefaultLanguageId(),
                    masterContentType.getContentType())) {

                backupBeforeCloningContent(copyContentRequest, masterContentType.getContentType());

                cloningToTargetCommunity(copyContentRequest, masterContentType.getContentType());
                contentType.add(masterContentType.getContentType());

                if (masterContentType.getContentType().equalsIgnoreCase("cms"))
                    cloneInformationTabMenuList(copyContentRequest);
            }
        }

        if (contentType != null && contentType.size() > 0) {
            result = contentType.toString();
        } else {
            result = "Failure";
        }
        return result;
    }

    private void cloneInformationTabMenuList(CopyContentRequest copyContentRequest) {
        MasterCommunityComponent masterCommunityComponent = communityComponentRepository.findByCommunityId(copyContentRequest.getCommunityId());


        if (masterCommunityComponent.getComponentList() != null && masterCommunityComponent.getComponentList().getMobileSections() != null) {


            ComponentVariables informationSection = masterCommunityComponent.getComponentList().getMobileSections().get(0);


            MasterCommunityComponent targetCommunityComponent = communityComponentRepository.findByCommunityId(copyContentRequest.getTargetCommunityId());

            if (targetCommunityComponent != null && targetCommunityComponent.getComponentList() != null && targetCommunityComponent.getComponentList().getMobileSections() != null) {

                targetCommunityComponent.getComponentList().getMobileSections().set(0, informationSection);

                communityComponentRepository.save(targetCommunityComponent);
            }


            Translations translations = translationsRepository.findByCommunityIdAndLanguageIdAndLabelType(copyContentRequest.getTargetCommunityId(),
                    copyContentRequest.getDefaultLanguageId(), "Mobile");


            if (translations != null && translations.getLabel() != null) {

                Map<String, String> labelMap = translations.getLabel();

                if (informationSection != null && informationSection.getChilds() != null) {

                    for (ComponentVariables componentVariables : informationSection.getChilds()) {

                        if (!labelMap.containsKey(componentVariables.getName())) {
                            labelMap.put(componentVariables.getName(), componentVariables.getName());
                            translations.setLabel(labelMap);
                            translations.setLabelType("Mobile");
                        }

                        redisKeyUtils.delete(RedisKeyUtils.TRANSLATIONS_KEY, translations.getCommunityId());
                        translationsRepository.save(translations);
                    }
                }


            }

            List<MasterCommunityRole> masterCommunityRoleList = masterCommunityRoleRepository.findByCommunityId(copyContentRequest.getTargetCommunityId());

            List<MasterCommunityRole> finalCommunityRoleList = new ArrayList<MasterCommunityRole>();

            for (MasterCommunityRole masterCommunityRole : masterCommunityRoleList) {

                if (masterCommunityRole.getComponentList() != null && masterCommunityRole.getComponentList().getMobileSections() != null)
                    masterCommunityRole.getComponentList().getMobileSections().set(0, informationSection);


                finalCommunityRoleList.add(masterCommunityRole);
            }
            masterCommunityRoleRepository.saveAll(finalCommunityRoleList);
        }


    }

    private void cloningToTargetCommunity(CopyContentRequest copyContentRequest, String contentType) {

        List<ContentData> defaultCommunityContent = contentDataRepository.findByCommunityIdAndLanguageIdAndContentType(
                copyContentRequest.getCommunityId(), copyContentRequest.getDefaultLanguageId(), contentType);

        if (defaultCommunityContent != null && defaultCommunityContent.size() > 0) {
            List<ContentData> targetCommunityContent = new ArrayList<ContentData>();

            for (ContentData contentData : defaultCommunityContent) {

                ContentData targetContent = new ContentData(
                        SequenceGenerator.generateSequence(ContentData.SEQUENCE_NAME),
                        copyContentRequest.getTargetCommunityId(), contentData.getContentId(),
                        contentData.getParentId(), contentData.getParentName() != null ? contentData.getParentName() : null,contentData.getContentType(), contentData.getContentName(),
                        contentData.getContentList(), contentData.getChild(), contentData.getHasChild(),
                        copyContentRequest.getTargetLanguageId().intValue(), contentData.getIsPinData(),contentData.getSocialEnable(),contentData.getLikeEnable(),contentData.getCommentEnable(),contentData.getEnableAdminElearning());

                // Delete data from redis
                redisKeyUtils.deleteDataFromCache(targetContent.getCommunityId(),RedisKeyUtils.CONTENT_HIERARCHY_KEY,MongoDBUtils.CLEAR_GET_CONTENT_HIERARCHY);

                targetCommunityContent.add(targetContent);
            }
            saveAll(targetCommunityContent);

            for (ContentData contentData : targetCommunityContent) {
                cacheContentData(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());
                cacheRoleWiseContent(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());
            }

        }
    }

    private void backupBeforeCloningContent(CopyContentRequest copyContentRequest,
                                            String contentType) {

        List<ContentData> targetOldContentList = contentDataRepository
                .findByCommunityIdAndLanguageIdAndContentType(copyContentRequest.getTargetCommunityId(),
                        copyContentRequest.getTargetLanguageId(), contentType);

        if (targetOldContentList != null && targetOldContentList.size() > 0) {

            List<ContentBeforeEdit> contentBkpList = new ArrayList<ContentBeforeEdit>();

            for (ContentData contentData : targetOldContentList) {
                ContentBeforeEdit contentBkp = modelMapper.map(contentData, ContentBeforeEdit.class);
                contentBkpList.add(contentBkp);
            }
            contentBeforeEditRepository.saveAll(contentBkpList);

            contentDataRepository.deleteAll(targetOldContentList);
            for (ContentData contentData : targetOldContentList) {
                cacheContentData(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());
                cacheRoleWiseContent(contentData.getCommunityId(), contentData.getLanguageId(), contentData.getContentId(), contentData.getParentId());
            }
        }
    }

    @Override
    public CommunityContentListDTO contentListByCommunityId(ContentListByCommunityIdRequest contentListByCommunityIdRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside contentListByCommunityId method");

        try {

            CommunityContentList communityContentList = new CommunityContentList();
            if (communityContentListRepository.existsByCommunityId(contentListByCommunityIdRequest.getCommunityId())) {
                communityContentList = communityContentListRepository.findByCommunityId(contentListByCommunityIdRequest.getCommunityId());

            } else {
                communityContentList = communityServiceImpl.defaultContentList(contentListByCommunityIdRequest.getCommunityId());
            }

            return modelMapper.map(communityContentList, CommunityContentListDTO.class);


        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }


    private void cloningChildNodes(String communityId, Integer languageId, String targetCommunityId, Long contentId, Long parentId,
                                   Long cloneContentId, Long clonedParentId) {

        if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentIdAndParentId(
                communityId, languageId, contentId, parentId)) {

            ContentData contentDataToClone = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndParentId(
                    communityId, languageId, contentId, parentId);

            List<ChildContent> childContentsToClone = new ArrayList<ChildContent>();

            for (ChildContent childContents : contentDataToClone.getChild()) {

                Long childContentId = SequenceGenerator.generateSequence(ContentData.CONTENTID_SEQUENCE_NAME);

                ChildContent childContent = new ChildContent(childContentId,
                        cloneContentId,childContents.getParentName() != null ? childContents.getParentName() : null, childContents.getContentName(), childContents.getContentList(), childContents.getHasChild(),
                        childContents.getIsactive(), true,childContents.getIsPinData(),childContents.getLikeEnable(),childContents.getCommentEnable(),new Date(),new Date());
                childContentsToClone.add(childContent);

                cloningChildNodes(communityId, languageId, targetCommunityId, childContents.getContentId(),
                        childContents.getParentId(), childContentId, cloneContentId);

            }
            ContentData cloneData = new ContentData(
                    SequenceGenerator.generateSequence(ContentData.SEQUENCE_NAME),
                    targetCommunityId, cloneContentId, clonedParentId,contentDataToClone.getParentName() != null ? contentDataToClone.getParentName() : null,
                    contentDataToClone.getContentType(), contentDataToClone.getContentName(), contentDataToClone.getContentList(),
                    childContentsToClone, contentDataToClone.getHasChild(), contentDataToClone.getLanguageId(), contentDataToClone.getIsPinData(),contentDataToClone.getSocialEnable(),contentDataToClone.getLikeEnable(),contentDataToClone.getCommentEnable(),contentDataToClone.getEnableAdminElearning()
            );
            // saving as a seperate node in cms_data
			save(cloneData);

        }
    }

    private Long findContentFromSelectedCommunity(String communityId, Integer languageId, String targetCommunityId, Long contentId) {

        Long cloneContentId = 0l;

        if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentIdAndParentId(
                communityId, languageId, 1l, 0l)) {

            ContentData contentDataToClone = contentDataRepository
                    .findByCommunityIdAndLanguageIdAndContentIdAndParentId(
                            communityId, languageId, 1l, 0l);

            ChildContent childContentToClone = new ChildContent();

            cloneContentId = SequenceGenerator.generateSequence(ContentData.CONTENTID_SEQUENCE_NAME);

            for (ChildContent childContent : contentDataToClone.getChild()) {

                if (childContent.getContentId().intValue() == contentId.intValue()) {
                    childContentToClone = new ChildContent(
                            cloneContentId,  1l,childContent.getParentName() != null ? childContent.getParentName() : null,
                            childContent.getContentName(), childContent.getContentList(), childContent.getHasChild(), childContent.getIsactive(), true,childContent.getIsPinData(),childContent.getLikeEnable(),childContent.getCommentEnable(),new Date(),new Date());
                    break;
                }
            }
            // cloning the data to target communityId
            if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentIdAndParentId(
                    targetCommunityId, languageId, 1l, 0l)) {

                cloneNodeToTargetCommunity(communityId, languageId, targetCommunityId, childContentToClone);

            } else {
                throw new NotFoundException(ErrorMessages.TARGET_NODE_NOT_FOUND);
            }

        }
        return cloneContentId;

    }

    private void cloneNodeToTargetCommunity(String communityId, Integer languageId, String targetCommunityId,
                                            ChildContent childContentToClone) {

        ContentData targetContentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndParentId(
                targetCommunityId, languageId, 1l, 0l);

        targetContentData.getChild().add(childContentToClone);

        targetContentData.setHasChild(Boolean.TRUE);
		save(targetContentData);


        // adding parent node to menu list

        addingNodeToMenuList(communityId, languageId, targetCommunityId, childContentToClone);
    }

    private void addingNodeToMenuList(String communityId, Integer languageId, String targetCommunityId,
                                      ChildContent childContentToClone) {

        MasterCommunityComponent masterCommunityComponent = communityComponentRepository.findByCommunityId(targetCommunityId);

        if (masterCommunityComponent.getComponentList() != null && masterCommunityComponent.getComponentList().getMobileSections() != null) {

            ComponentVariables informationSection = masterCommunityComponent.getComponentList().getMobileSections().get(0);

            ComponentVariables componentVariable = new ComponentVariables(
                    childContentToClone.getContentId(), childContentToClone.getContentName(),
                    childContentToClone.getContentName(), childContentToClone.getContentName(), "List", "", true, "label", true,true);

            informationSection.getChilds().add(componentVariable);

            masterCommunityComponent.getComponentList().getMobileSections().set(0, informationSection);

            communityComponentRepository.save(masterCommunityComponent);

            addingLabel(languageId, targetCommunityId, informationSection, componentVariable);

            updatingRole(targetCommunityId, informationSection);
        }
    }

    private void updatingRole(String targetCommunityId, ComponentVariables informationSection) {
        List<MasterCommunityRole> masterCommunityRoleList = masterCommunityRoleRepository.findByCommunityId(targetCommunityId);

        List<MasterCommunityRole> finalCommunityRoleList = new ArrayList<MasterCommunityRole>();

        for (MasterCommunityRole masterCommunityRole : masterCommunityRoleList) {

            if (masterCommunityRole.getComponentList() != null && masterCommunityRole.getComponentList().getMobileSections() != null)
                masterCommunityRole.getComponentList().getMobileSections().set(0, informationSection);


            finalCommunityRoleList.add(masterCommunityRole);
        }
        masterCommunityRoleRepository.saveAll(finalCommunityRoleList);
    }

    private void addingLabel(Integer languageId, String targetCommunityId, ComponentVariables informationSection,
                             ComponentVariables componentVariable) {

        Translations translations = translationsRepository.findByCommunityIdAndLanguageIdAndLabelType(targetCommunityId, languageId, "Mobile");

        if (translations != null && translations.getLabel() != null) {

            Map<String, String> labelMap = translations.getLabel();

            if (informationSection != null && informationSection.getChilds() != null) {

                if (!labelMap.containsKey(componentVariable.getName())) {
                    labelMap.put(componentVariable.getName(), componentVariable.getName());
                    translations.setLabel(labelMap);
                    translations.setLabelType("Mobile");
                }

                redisKeyUtils.delete(RedisKeyUtils.TRANSLATIONS_KEY, translations.getCommunityId());
                translationsRepository.save(translations);
            }
        }
    }


    private void cacheContentData(String communityId, Integer languageId, Long contentId, Long parentId) {/*
		
		logger.info("CMSServiceImpl - Inside cacheContentData method - caching Content");

		ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(
				communityId, languageId, contentId);

		if (Objects.nonNull(contentData)) {

			final String key = String.format("key_%s_%d_%d", communityId, languageId, contentId, parentId);

			if (cacheUtils.containsKey(key, CacheMap.MAP_GET_CONTENT_DATA.getMapName())) {
				logger.info("CMSServiceImpl - Inside cacheContentData method - Old Key deleted from Cache : " + key);
				cacheUtils.delete(key, CacheMap.MAP_GET_CONTENT_DATA.getMapName());
			}

			logger.info("CMSServiceImpl - Inside cacheContentData method - Key added in Cache : " + key);

			cacheUtils.put(key, contentData, CacheMap.MAP_GET_CONTENT_DATA.getMapName());
		}
		else {
			final String key = String.format("key_%s_%d_%d", communityId, languageId, contentId, parentId);

			if (cacheUtils.containsKey(key, CacheMap.MAP_GET_CONTENT_DATA.getMapName())) {
				logger.info("CMSServiceImpl - Inside cacheContentData method - Old Key deleted from Cache : " + key);
				cacheUtils.delete(key, CacheMap.MAP_GET_CONTENT_DATA.getMapName());
			}
		}
	*/
    }

    private void cacheRoleWiseContent(String communityId, Integer languageId, Long contentId, Long parentId) {/*
		
		logger.info("CMSServiceImpl - Inside cacheRoleWiseContent method - caching Content");

		ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndIsactive(
				communityId, languageId, contentId, Boolean.TRUE);

		if (Objects.nonNull(contentData)) {

			final String key = String.format("key_%s_%d_%d", communityId, languageId, contentId, parentId);

			if (cacheUtils.containsKey(key, CacheMap.MAP_GET_ROLE_WISE_CONTENT.getMapName())) {
				logger.info("CMSServiceImpl - Inside cacheRoleWiseContent method - Old Key deleted from Cache : " + key);
				cacheUtils.delete(key, CacheMap.MAP_GET_ROLE_WISE_CONTENT.getMapName());
			}

			logger.info("CMSServiceImpl - Inside cacheRoleWiseContent method - Key added in Cache : " + key);

			cacheUtils.put(key, contentData, CacheMap.MAP_GET_ROLE_WISE_CONTENT.getMapName());
		}
		else {
			final String key = String.format("key_%s_%d_%d", communityId, languageId, contentId, parentId);

			if (cacheUtils.containsKey(key, CacheMap.MAP_GET_ROLE_WISE_CONTENT.getMapName())) {
				logger.info("CMSServiceImpl - Inside cacheRoleWiseContent method - Old Key deleted from Cache : " + key);
				cacheUtils.delete(key, CacheMap.MAP_GET_ROLE_WISE_CONTENT.getMapName());
			}
		}
	*/
    }

    private void updateComponentMenuListLabel(UpdateContentRequest updateContentRequest) {

        if (updateContentRequest.getContentId().intValue() == 1 || updateContentRequest.getParentId().intValue() == 1) {

            MasterCommunityComponent masterCommunityComponent = communityComponentRepository.findByCommunityId(updateContentRequest.getCommunityId());

            if (masterCommunityComponent.getComponentList() != null && masterCommunityComponent.getComponentList().getMobileSections() != null) {

                List<ComponentVariables> variableList = new LinkedList<ComponentVariables>();

                if (updateContentRequest.getParentId().intValue() == 1) {

                    variableList = masterCommunityComponent.getComponentList().getMobileSections().get(0).getChilds();

                } else if (updateContentRequest.getContentId().intValue() == 1) {

                    ComponentVariables componentVariables = masterCommunityComponent.getComponentList().getMobileSections().get(0);
                    variableList.add(componentVariables);

                }


                for (ComponentVariables componentVariable : variableList) {

                    if (componentVariable.getComponentId().intValue() == updateContentRequest.getContentId().intValue()) {

                        Translations translations = translationsRepository.findByCommunityIdAndLanguageIdAndLabelType(updateContentRequest.getCommunityId(), updateContentRequest.getLanguageId(), "Mobile");

                        if (translations != null && translations.getLabel() != null) {

                            Map<String, String> labelMap = translations.getLabel();

                            labelMap.put(componentVariable.getLabel(), updateContentRequest.getContentName());
                            translations.setLabel(labelMap);
                            translations.setLabelType("Mobile");

                            redisKeyUtils.delete(RedisKeyUtils.TRANSLATIONS_KEY,translations.getCommunityId());
                            translationsRepository.save(translations);

                        }
                    }
                }
            }
        }
    }

    @Override
    public String updateContentTypeList(UpdateContentListByContentIdRequest updateContentListByContentIdRequest,
                                        UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside updateContentTypeList method");
        try {
            CommunityContentList communityContentList = communityContentListRepository
                    .findByCommunityId(updateContentListByContentIdRequest.getCommunityId());
            List<ContentType> contentTypes = new ArrayList<ContentType>();
            if (communityContentList != null) {
                if (updateContentListByContentIdRequest.getIsactive() && !(communityContentList.getContentTypeList()
                        .stream().filter(p -> p.getContentType().equals("form")).findAny().isPresent())) {

                    List<MasterContentType> masterContentTypes = masterContentTypeRepository.findByContentType("form");
                    MasterContentType masterContentType = masterContentTypes != null && masterContentTypes.size() > 0
                            ? masterContentTypes.get(0)
                            : null;
                    if (masterContentType != null)
                        contentTypes.add(
                                new ContentType(masterContentType.getContentId(), masterContentType.getContentType(),
                                        masterContentType.getContentName(), null, null, true));
                } else if (updateContentListByContentIdRequest.getIsactive()
                        && (communityContentList.getContentTypeList().stream()
                        .filter(p -> p.getContentType().equals("form")).findAny().isPresent())) {
                    ContentType type = communityContentList.getContentTypeList().stream()
                            .filter(p -> p.getContentType().equals("form")).findAny().get();
                    type.setIsactive(true);
                    contentTypes.add(type);
                } else if (!updateContentListByContentIdRequest.getIsactive()
                        && (communityContentList.getContentTypeList().stream()
                        .filter(p -> p.getContentType().equals("form")).findAny().isPresent())) {
                    ContentType type = communityContentList.getContentTypeList().stream()
                            .filter(p -> p.getContentType().equals("form")).findAny().get();
                    type.setIsactive(false);
                    contentTypes.add(type);
                }
                for (ContentType contentType : communityContentList.getContentTypeList()) {
                    if (!"form".equalsIgnoreCase(contentType.getContentType())) {
                        contentTypes.add(contentType);
                    }
                }

                communityContentList.setContentTypeList(contentTypes);
                communityContentListRepository.save(communityContentList);
                return DashboardMessages.MSG_DASHBOARD_UPDATE_CONTENT_LIST;
            }
            throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }


    @Override
    public ContentHierarchyResponse getContentHierarchy(ContentHierearchyRequest getStaticContentRequest, UserDTO userDTO) {
        try {
            logger.info("CommunityServiceImpl - Get data from DB for getContentHierarchy()");
            Set<Long> allowedContentIds = new HashSet<>();
            boolean cmsRoleEnable = false;
            ContentHierarchyResponse contentHierarchyResponse = new ContentHierarchyResponse();

            // Check for role-based content
            if (getStaticContentRequest.getRoleId() != null && masterCommunityRoleRepo.existsByCommunityIdAndId(getStaticContentRequest.getCommunityId(), getStaticContentRequest.getRoleId())) {
                CmsRoleSpecificFilters roleFilters = roleAuthorityServiceImpl.setCmsRoleSpecificFiltersData(
                    getStaticContentRequest.getRoleId(), getStaticContentRequest.getCommunityId()
                );
                
                if (roleFilters != null) {
	                allowedContentIds = new HashSet<>();
	                if (roleFilters.getFullCheckedContentID() != null) {
	                    allowedContentIds.addAll(roleFilters.getFullCheckedContentID());
	                }
	                if (roleFilters.getHalfChckedParentId() != null) {
	                    allowedContentIds.addAll(roleFilters.getHalfChckedParentId());
	                }
	                cmsRoleEnable = !allowedContentIds.isEmpty();
	            } else {
	                allowedContentIds = Collections.emptySet();
	            }
            }

            ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndIsactiveTrue(
                getStaticContentRequest.getCommunityId(),
                getStaticContentRequest.getLanguageId(),
                getStaticContentRequest.getContentId()
            );

            contentHierarchyResponse.setContentId(contentData.getContentId());
            contentHierarchyResponse.setParentId(contentData.getParentId());
            contentHierarchyResponse.setContentName(contentData.getContentName());
            contentHierarchyResponse.setHaschild(contentData.getHasChild() != null ? contentData.getHasChild() : false);
            contentHierarchyResponse.setContentList(contentData.getContentList());

            ContentActions contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(
                contentData.getContentId(),
                contentData.getLanguageId(),
                contentData.getCommunityId()
            );

            contentHierarchyResponse.setTotalComments(
                (contentActions != null && contentActions.getTotalComments() != null)
                    ? contentActions.getTotalComments() : 0);
            contentHierarchyResponse.setTotalLikes(
                (contentActions != null && contentActions.getTotalLikes() != null)
                    ? contentActions.getTotalLikes() : 0);
            contentHierarchyResponse.setTotalViews(
                (contentActions != null && contentActions.getTotalViews() != null)
                    ? contentActions.getTotalViews() : 0);

            List<ContentHierarchyResponse> contentHierarchyResponseList = new ArrayList<>();

            List<ChildContent> contentList = contentData.getChild();
            if (!CollectionUtils.isEmpty(contentList)) {
                for (ChildContent childContent : contentData.getChild()) {
                    if (childContent.getIsactive()) {
                        if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentIdAndParentIdAndIsactiveTrue(
                            getStaticContentRequest.getCommunityId(),
                            getStaticContentRequest.getLanguageId(),
                            childContent.getContentId(),
                            childContent.getParentId()
                        )) {
                            ContentHierarchyResponse childHierarchyResponse = childHierarchy(
                                getStaticContentRequest, childContent, allowedContentIds, cmsRoleEnable);
                            if (childHierarchyResponse != null) {
                                contentHierarchyResponseList.add(childHierarchyResponse);
                            }
                        }
                    }
                }
            }

            if (Objects.nonNull(contentHierarchyResponse)) {
            	if(contentHierarchyResponseList.isEmpty()) {
            		contentHierarchyResponse.setHaschild(false);
            	}
                contentHierarchyResponse.setChildContents(contentHierarchyResponseList);
                return contentHierarchyResponse;
            }

            throw new NotFoundException(ErrorMessages.CONTENT_HIERARCHY_NOT_FOUNT);

        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }


    @Override
    public ContentHierarchyResponseTheme2 getContentHierearchyTheme2(ContentHierearchyRequest getStaticContentRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside getContentHierarchy method");

        try{
//            CacheDTO cache = communityServiceImpl.cacheValidate(getStaticContentRequest.getCommunityId());
//            ObjectMapper objectMapper = new ObjectMapper();
//            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//            objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
//            String jsonString = objectMapper.writeValueAsString(getStaticContentRequest);
//            String redisKey = RedisKeyUtils.createRedisKey(RedisKeyUtils.CONTENT_HIERARCHY_KEY,getStaticContentRequest).concat(serverName);
//
//            ContentHierarchyResponseTheme2 dataFromRedis = redisKeyUtils.getDataFromRedis(cache.isFromCache(), cache.getCacheProvider(), redisKey, ContentHierarchyResponseTheme2.class);
//            if (Objects.nonNull(dataFromRedis)){
//                return dataFromRedis;
//            }

//            if (cache.isFromCache() && Constants.MONGODB.equalsIgnoreCase(cache.getCacheProvider()) && communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, MongoDBUtils.CLEAR_GET_CONTENT_HIERARCHY)){
//                logger.info("CommunityServiceImpl - Get data from DB for getContentHierarchy() from Cache");
//                CommunityCacheData cleargetContentHierarchy = communityCacheDataRepository.findByKeyAndKeyIdentifier(jsonString, MongoDBUtils.CLEAR_GET_CONTENT_HIERARCHY);
//                return (ContentHierarchyResponseTheme2) cleargetContentHierarchy.getResponseData();
//            }

            logger.info("CommunityServiceImpl - Get data from DB for getContentHierarchy()");

            Set<Long> allowedContentIds = new HashSet<>();
            boolean cmsRoleEnable = false;
            ContentHierarchyResponseTheme2 contentHierarchyResponse = new ContentHierarchyResponseTheme2();

            // Check for role-based content
            if (getStaticContentRequest.getRoleId() != null && masterCommunityRoleRepo.existsByCommunityIdAndId(getStaticContentRequest.getCommunityId(), getStaticContentRequest.getRoleId())) {
                CmsRoleSpecificFilters roleFilters = roleAuthorityServiceImpl.setCmsRoleSpecificFiltersData(
                    getStaticContentRequest.getRoleId(), getStaticContentRequest.getCommunityId()
                );
                
                if (roleFilters != null) {
	                allowedContentIds = new HashSet<>();
	                if (roleFilters.getFullCheckedContentID() != null) {
	                    allowedContentIds.addAll(roleFilters.getFullCheckedContentID());
	                }
	                if (roleFilters.getHalfChckedParentId() != null) {
	                    allowedContentIds.addAll(roleFilters.getHalfChckedParentId());
	                }
	                cmsRoleEnable = !allowedContentIds.isEmpty();
	            } else {
	                allowedContentIds = Collections.emptySet();
	            }
            }

            ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndIsactiveTrue(
                    getStaticContentRequest.getCommunityId(), getStaticContentRequest.getLanguageId(),
                    getStaticContentRequest.getContentId());

            contentHierarchyResponse.setContentId(contentData.getContentId());
            contentHierarchyResponse.setParentId(contentData.getParentId());
            contentHierarchyResponse.setContentName(contentData.getContentName());
            contentHierarchyResponse.setHasChild(contentData.getHasChild()!=null?contentData.getHasChild():false);
            contentHierarchyResponse.setContentList(contentData.getContentList());

            ContentActions contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(contentData.getContentId(),contentData.getLanguageId(),contentData.getCommunityId());
            contentHierarchyResponse.setTotalComments(
                    (contentActions != null && contentActions.getTotalComments() != null)
                        ? contentActions.getTotalComments() : 0);
                contentHierarchyResponse.setTotalLikes(
                    (contentActions != null && contentActions.getTotalLikes() != null)
                        ? contentActions.getTotalLikes() : 0);
                contentHierarchyResponse.setTotalViews(
                    (contentActions != null && contentActions.getTotalViews() != null)
                        ? contentActions.getTotalViews() : 0);
                
            List<ContentHierarchyResponseTheme2> contentHierarchyResponseList = new ArrayList<ContentHierarchyResponseTheme2>();

            List<ChildContent> contentList = contentData.getChild();
            if (!CollectionUtils.isEmpty(contentList)) {
                for (ChildContent childContent : contentData.getChild()) {


                    if (childContent.getIsactive()) {
                        if (contentDataRepository.existsByCommunityIdAndLanguageIdAndContentIdAndParentIdAndIsactiveTrue(
                            getStaticContentRequest.getCommunityId(),
                            getStaticContentRequest.getLanguageId(),
                            childContent.getContentId(),
                            childContent.getParentId()
                        )) {
                        	ContentHierarchyResponseTheme2 childHierarchyResponse = childHierarchy2(
                                getStaticContentRequest, childContent, allowedContentIds, cmsRoleEnable);
                            if (childHierarchyResponse != null) {
                                contentHierarchyResponseList.add(childHierarchyResponse);
                            }
                        }
                    }
                }
            }

//            if (Objects.nonNull(contentHierarchyResponse)){
//                contentHierarchyResponse.setChilds(contentHierarchyResponseList);
////                redisKeyUtils.saveDataInRedis(cache.isFromCache(),cache.getCacheProvider(),redisKey, contentHierarchyResponse);
////                mongoDBUtils.save(jsonString,MongoDBUtils.CLEAR_GET_CONTENT_HIERARCHY, cache.getCacheProvider(), cache.isFromCache(),contentHierarchyResponse);
//                return contentHierarchyResponse;
//            }
            
            if (Objects.nonNull(contentHierarchyResponse)) {
            	if(contentHierarchyResponseList.isEmpty())
            		contentHierarchyResponse.setHasChild(false);
                contentHierarchyResponse.setChilds(contentHierarchyResponseList);
                return contentHierarchyResponse;
            }
            throw new NotFoundException(ErrorMessages.CONTENT_HIERARCHY_NOT_FOUNT);
        }
        catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }
    
    
    private ContentHierarchyResponse childHierarchy(ContentHierearchyRequest getStaticContentRequest,ChildContent childContent,Set<Long> allowedContentIds,boolean cmsRoleEnable) {

    	    ContentData childContentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndParentIdAndIsactiveTrue(
    	        getStaticContentRequest.getCommunityId(),
    	        getStaticContentRequest.getLanguageId(),
    	        childContent.getContentId(),
    	        childContent.getParentId()
    	    );
    	 
    	    // Role-based content filtering only if cmsRoleEnable is true
    	    if (childContentData != null && (cmsRoleEnable && !allowedContentIds.contains(childContentData.getContentId()))) {
    	        return null;
    	    }
    	    if(childContentData ==null)
    	    {
    	    	childContentData = new ContentData( getStaticContentRequest.getCommunityId(),childContent.getContentId(),childContent.getParentId(), childContent.getContentName(),
    	    			childContent.getContentList(), childContent.getHasChild(), getStaticContentRequest.getLanguageId());
    	    }
    	    ContentHierarchyResponse childContentHierarchy = new ContentHierarchyResponse();
    	    ContentActions contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(
    	        childContentData.getContentId(),
    	        childContentData.getLanguageId(),
    	        childContentData.getCommunityId()
    	    );
    	    List<ContentActions> contentActionsDifflang = contentActionRepository.findByCommunityIdAndContentIdAndLanguageIdNotIn(
    	        getStaticContentRequest.getCommunityId(),
    	        childContentData.getContentId(),
    	        getStaticContentRequest.getLanguageId()
    	    );

    	    Integer totallike = 0;
    	    Integer totalcomment = 0;
    	    Integer totalViews = 0;

    	    childContentHierarchy.setContentId(childContentData.getContentId());
    	    childContentHierarchy.setParentId(childContentData.getParentId());
    	    childContentHierarchy.setContentName(childContentData.getContentName());
    	    childContentHierarchy.setHaschild(childContentData.getHasChild() != null ? childContentData.getHasChild() : false);
    	    childContentHierarchy.setContentList(childContentData.getContentList());

    	    if (contentActionsDifflang != null && contentActions != null) {
    	        calculateContentStatistics(contentActions, contentActionsDifflang, totallike, totalcomment,totalViews,childContentHierarchy);
    	    } else {
    	        childContentHierarchy.setTotalLikes(0L);
    	        childContentHierarchy.setTotalComments(0L);
    	        childContentHierarchy.setTotalViews(0L);
    	    }

    	    List<ContentHierarchyResponse> contentHierarchyResponseList = new ArrayList<>();

    	    if(null!=childContentData.getChild()) {
    	    for (ChildContent hierarchicalChildContent : childContentData.getChild()) {
    	        if (cmsRoleEnable && !allowedContentIds.contains(hierarchicalChildContent.getContentId())) {
    	            continue;
    	        }

    	        ContentHierarchyResponse contentHierarchyResponse = childHierarchy(
    	            getStaticContentRequest, hierarchicalChildContent, allowedContentIds, cmsRoleEnable
    	        );
    	        if (contentHierarchyResponse != null) {
    	            contentHierarchyResponseList.add(contentHierarchyResponse);
    	        }
    	    }
    	    }
    
    	    if (!contentHierarchyResponseList.isEmpty()) {
    	        childContentHierarchy.setChildContents(contentHierarchyResponseList);
    	    }

    	    return childContentHierarchy;
    	}
    
    
	private void calculateContentStatistics(ContentActions contentActions, List<ContentActions> contentActionsDifflang,
			int totalLikes, int totalComments,int totalViews, ContentHierarchyResponse contentHierarchyResponse) {

		if (contentActionsDifflang != null) {
			for (ContentActions contentAction : contentActionsDifflang) {
				totalLikes += Optional.ofNullable(contentAction.getTotalLikes()).orElse((long) 0);
				totalComments += Optional.ofNullable(contentAction.getTotalComments()).orElse((long) 0);
				totalViews += Optional.ofNullable(contentAction.getTotalViews()).orElse((long) 0);  
			}
		}
		contentHierarchyResponse.setTotalLikes(Optional.ofNullable(contentActions.getTotalLikes()).orElse(0L) + totalLikes);
		contentHierarchyResponse.setTotalComments(Optional.ofNullable(contentActions.getTotalComments()).orElse(0L) + totalComments);
		contentHierarchyResponse.setTotalViews(Optional.ofNullable(contentActions.getTotalViews()).orElse(0L) + totalViews);
	}

	private ContentHierarchyResponseTheme2 childHierarchy2(ContentHierearchyRequest getStaticContentRequest, ChildContent childContent, Set<Long> allowedContentIds, boolean cmsRoleEnable) {

	    ContentData childContentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndParentIdAndIsactiveTrue(getStaticContentRequest.getCommunityId(),
	            getStaticContentRequest.getLanguageId(), childContent.getContentId(), childContent.getParentId());

	    // Role-based content filtering only if cmsRoleEnable is true
	    if ((cmsRoleEnable && !allowedContentIds.contains(childContentData.getContentId()))) {
	        return null;
	    }
	    if(childContentData ==null)
	    {
	    	childContentData = new ContentData( getStaticContentRequest.getCommunityId(),childContent.getContentId(),childContent.getParentId(), childContent.getContentName(),
	    			childContent.getContentList(), childContent.getHasChild(),getStaticContentRequest.getLanguageId());
	    }

	    ContentHierarchyResponseTheme2 childContentHierarchy = new ContentHierarchyResponseTheme2();

	    ContentActions contentActions = contentActionRepository.findByContentIdAndLanguageIdAndCommunityId(childContentData.getContentId(), childContentData.getLanguageId(), childContentData.getCommunityId());

	    childContentHierarchy.setContentId(childContentData.getContentId());
	    childContentHierarchy.setParentId(childContentData.getParentId());
	    childContentHierarchy.setContentName(childContentData.getContentName());
	    childContentHierarchy.setHasChild(childContentData.getHasChild() != null ? childContentData.getHasChild() : false);
	    childContentHierarchy.setContentList(childContentData.getContentList());

	    if (contentActions != null) {
	        childContentHierarchy.setTotalComments(contentActions.getTotalComments() != null ? contentActions.getTotalComments() : 0);       
	        childContentHierarchy.setTotalLikes(contentActions.getTotalLikes() != null ? contentActions.getTotalLikes() : 0);
	        childContentHierarchy.setTotalViews(contentActions.getTotalViews() != null ? contentActions.getTotalViews() : 0);
	    }

	    List<ContentHierarchyResponseTheme2> contentHierarchyResponseList = new ArrayList<ContentHierarchyResponseTheme2>();
	    if(null!=childContentData.getChild()) {
		    for (ChildContent hierarchicalChildContent : childContentData.getChild()) {
		        // Apply role-based filtering logic here
		        if (cmsRoleEnable && !allowedContentIds.contains(hierarchicalChildContent.getContentId())) {
		            continue;  // Skip this child content if it's not allowed by the role
		        }
	
		        ContentHierarchyResponseTheme2 contentHierarchyResponse = childHierarchy2(getStaticContentRequest, hierarchicalChildContent, allowedContentIds, cmsRoleEnable);
		        if (contentHierarchyResponse != null) {
		            contentHierarchyResponseList.add(contentHierarchyResponse);
		        }
		    }
	    }
	    if (!contentHierarchyResponseList.isEmpty()) {
	        childContentHierarchy.setChilds(contentHierarchyResponseList);
	    }

	    return childContentHierarchy;
	}
	
	
    @Override
    public String cmsNotificationsviaSocialMediaChannels(CMSNotificationsviaSocialMediaChannelsRequest cmsNotificationsviaSocialMediaChannelsRequest, UserDTO userDTO) {

        logger.info("CommunityServiceImpl - Inside broadcastNotificationsviaSocialMediaChannels method");
        try {

            if (cmsNotificationsviaSocialMediaChannelsRequest.getCommunityId() != null && cmsNotificationsviaSocialMediaChannelsRequest.getChannel() != null) {


                List<User> userList = new ArrayList<User>();

                userList = userRepository.findByCommunityId(cmsNotificationsviaSocialMediaChannelsRequest.getCommunityId());

                if (userList != null) {

                    for (User user : userList) {

                        if (user != null && user.getCommunicationDetails() != null && user.getCommunicationDetails().getChannel() != null) {

                            String userChannel = user.getCommunicationDetails().getChannel();


                            String facebookmessage = "CMS Content has been updated";


                            if ((userChannel.equalsIgnoreCase("facebook") && user.getSocialUID() != null && cmsNotificationsviaSocialMediaChannelsRequest.getChannel().equalsIgnoreCase("facebook"))
                                    || (userChannel.equalsIgnoreCase("facebook") && user.getSocialUID() != null && cmsNotificationsviaSocialMediaChannelsRequest.getChannel().equalsIgnoreCase("all"))) {

                                notificationsViaSocialChannelsUtility.sendNotificationUpdateViaFacebook(cmsNotificationsviaSocialMediaChannelsRequest.getCommunityId(), user.getSocialUID(), facebookmessage);
                            }
                        }

                    }
                }


                return DashboardMessages.MSG_SEND_NOTIFICATION_VIA_SOCIAL_MEDIA;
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
    public GetLatestContentResponse getLatestContent(GetLatestContentRequest getLatestContentRequest, UserDTO userDTO) {
        // TODO Auto-generated method stub
        try {
            List<ContentData> contentList = contentDataRepository.findByCommunityIdAndLanguageIdAndIsactiveTrueOrderByLastModifiedDateDesc(getLatestContentRequest.getCommuityId(), getLatestContentRequest.getLanguageId() != null ? getLatestContentRequest.getLanguageId() : 1);

            ContentData cmsData = new ContentData();
            if (contentList != null && contentList.size() > 0)
                cmsData = contentList.get(0);
            GetLatestContentResponse getLatestContentResponse = new GetLatestContentResponse();
            getLatestContentResponse.setContentData(cmsData);

            return getLatestContentResponse;

        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }

    @Override
    public GetKnowledgableStatsResponse getKnowledgableStats(GetKnowledgableStatsRequest getKnowledgableStatsRequest, UserDTO userDTO) {
        // TODO Auto-generated method stub
        try {
            if (getKnowledgableStatsRequest.getCommunityId() != null) {
                GetKnowledgableStatsResponse getKnowledgableStatsResponse = new GetKnowledgableStatsResponse();

                Query query = new Query();
				query.addCriteria(Criteria.where("communityId").is(getKnowledgableStatsRequest.getCommunityId()));
				query.addCriteria(Criteria.where("isactive").is(true));			
				long caseCount = mongoTemplate.count(query, ContentData.class);
				
                getKnowledgableStatsResponse.setTotalContent((int)caseCount);

                LocalDateTime endOfWeek = LocalDateTime.now();
                LocalDateTime startOfWeek = endOfWeek.minusDays(7);

                //System.out.println(endOfWeek);

                //System.out.println(startOfWeek);
                Long cmsCountForWeek = contentPinnedDataRepository.countByCommunityIdAndIsActiveTrueAndLastModifiedDateBetween(
                        getKnowledgableStatsRequest.getCommunityId(),

                        Date.from(startOfWeek.atZone(ZoneId.systemDefault()).toInstant()),
                        Date.from(endOfWeek.atZone(ZoneId.systemDefault()).toInstant()));

                getKnowledgableStatsResponse.setLastWeekContent(cmsCountForWeek);
                
                
                query = new Query();
				query.addCriteria(Criteria.where("communityId").is(getKnowledgableStatsRequest.getCommunityId()));
				query.addCriteria(Criteria.where("isActive").is(true));			
				long userCount = mongoTemplate.count(query, User.class);

                getKnowledgableStatsResponse.setTotalUsers((int)userCount);
                return getKnowledgableStatsResponse;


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
    public GetContentLikeDataByUserIdResponse getContentLikeDataByUserId(
            GetContentLikeDataByUserIdRequest getContentLikeDataByUserIdRequest, UserDTO userDTO) {
        // TODO Auto-generated method stub
        try {
            GetContentLikeDataByUserIdResponse responseData = new GetContentLikeDataByUserIdResponse();
            if (getContentLikeDataByUserIdRequest.getCommunityId() != null && getContentLikeDataByUserIdRequest.getUserId() != null) {
                List<CommunityLanguageLinking> communitylanguageIdsList = communityRepository.findById(getContentLikeDataByUserIdRequest.getCommunityId()).get().getCommunityLanguageLinking();
                List<Integer> languageIds = new ArrayList<>();
                for (CommunityLanguageLinking languageId : communitylanguageIdsList) {
                    languageIds.add(Integer.valueOf(String.valueOf(languageId.getLanguageId())));
                }
                Map<Long, Map<Long, Boolean>> uniqueContentLikeData = new HashMap<>();
                for (Integer languageId : languageIds) {
                    List<ContentData> contentDataList = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdInOrderByContentId(getContentLikeDataByUserIdRequest.getCommunityId(), Long.valueOf(String.valueOf(languageId)), getContentLikeDataByUserIdRequest.getContentIds());
                    Map<Long, Boolean> responseMapData = new HashMap<>();
                    if (contentDataList != null && contentDataList.size() > 0) {
                        for (ContentData cmsData : contentDataList) {
                            if (cmsData.getIsactive()) {
                                responseMapData.put(cmsData.getContentId(), Boolean.FALSE);
                                if (cmsData.getChild() != null && cmsData.getChild().size() > 0) {
                                    for (ChildContent childCmsData : cmsData.getChild()) {
                                        if (childCmsData.getIsactive())
                                            responseMapData.put(childCmsData.getContentId(), Boolean.FALSE);
                                    }
                                }
                            }
                        }
                    }
                    uniqueContentLikeData.put(Long.valueOf(String.valueOf(languageId)), responseMapData);
                }

                List<ContentLikes> contentLikeDataList = contentLikeRepository.findByCommunityIdAndUserIdAndLanguageIdInOrderByLanguageId
                        (getContentLikeDataByUserIdRequest.getCommunityId(), getContentLikeDataByUserIdRequest.getUserId(), languageIds);
                Set<Long> contentIds = new HashSet<>();
                for (ContentLikes contentLikeId : contentLikeDataList) {
                    contentIds.add(contentLikeId.getContentId());
                }
                List<Long> uniqueContentIds = new ArrayList<>();
                uniqueContentIds.addAll(contentIds);

                Map<Long, Map<Long, Boolean>> responseLanguageSpecificData = new HashMap<>();
                Map<Long, Boolean> contentIdWiseMapData = new HashMap<>();

                for (Map.Entry<Long, Map<Long, Boolean>> entry : uniqueContentLikeData.entrySet()) {
                    for (Map.Entry<Long, Boolean> entry2 : entry.getValue().entrySet()) {
                        if (contentIds.contains(entry2.getKey()))
                            contentIdWiseMapData.put(entry2.getKey(), Boolean.TRUE);
                        else
                            contentIdWiseMapData.put(entry2.getKey(), Boolean.FALSE);
                    }
                    responseLanguageSpecificData.put(entry.getKey(), contentIdWiseMapData);
                }

                responseData.setContentLikeData(responseLanguageSpecificData);

                return responseData;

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
    public Long sendNotificationForContentUpdate(
            SendNotificationForContentUpdateRequest sendNotificationForContentUpdateRequest, UserDTO userDTO) {
        try {

            if (sendNotificationForContentUpdateRequest.getCommunityId() != null) {


                List<User> userList = userRepository.findByCommunityIdAndIsActiveIsTrue(sendNotificationForContentUpdateRequest.getCommunityId());


                if (userList != null) {

                    for (User user : userList) {

                        if (user != null && user.getCommunicationDetails() != null && user.getCommunicationDetails().getChannel() != null) {

                            String channel = user.getCommunicationDetails().getChannel();


                            String message = "CMS content has been updated";

                            if (sendNotificationForContentUpdateRequest.getMessage() != null) {
                                message = sendNotificationForContentUpdateRequest.getMessage();
                            }

                            if (channel.equalsIgnoreCase("facebook") && user.getSocialUID() != null) {
                            try {
                                notificationsViaSocialChannelsUtility.sendNotificationUpdateViaFacebook(sendNotificationForContentUpdateRequest.getCommunityId(), user.getSocialUID(), message);
                            } catch (Exception e) {
                                logger.error(e);

                            }
                            }

                            if (channel.equalsIgnoreCase("telegram") && user.getSocialUID() != null) {

                            	try {
                                notificationsViaSocialChannelsUtility.sendNotificationViaTelegram(sendNotificationForContentUpdateRequest.getCommunityId(), user.getSocialUID(), message);
                            	} catch (Exception e) {
                                    logger.error(e);

                                }
                            	
                            }

                            if (channel.equalsIgnoreCase("whatsapp") && user.getSocialUID() != null) {

                                try {

                                    notificationsViaSocialChannelsUtility.sendNotificationViaDialogue360(message, user.getSocialUID(), sendNotificationForContentUpdateRequest.getCommunityId());
                                } catch (Exception e) {
                                    logger.error(e);

                                }

                            }
                        }

                    }
                }

                return sendNotificationForContentUpdateRequest.getContentId();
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
	public List<ContentSearchResponse> contentSearch(ContentSearchRequest contentSearchRequest, UserDTO userDTO) {
		List<ContentSearchResponse> contentSearchResponseList = new ArrayList<>();
		Map<Long,Long> contentIdAndparentId=new HashMap();
		try {
			if (contentSearchRequest.getCommunityId() != null && contentSearchRequest.getLanguageId() != null) {
				ContentSearchResponse contentSearchResponse = new ContentSearchResponse();
				List<ContentData> contentDataList = contentDataRepository.findByCommunityIdAndLanguageIdAndIsactiveTrue(
						contentSearchRequest.getCommunityId(), contentSearchRequest.getLanguageId());
				if (contentDataList != null && contentDataList.size() > 0) {
					for (ContentData contentData : contentDataList) {
						if (contentData.getContentName() != null 
								&& contentData.getContentName().toLowerCase().contains(contentSearchRequest.getTerm().toLowerCase())) {
							contentSearchResponse = new ContentSearchResponse();
							contentSearchResponse.setContentId(contentData.getContentId());
							contentSearchResponse.setContentName(contentData.getContentName() != null ? contentData.getContentName() : null);
							contentSearchResponse.setParentId(contentData.getParentId() != null ? contentData.getParentId() : null);
							if (contentData.getContentList() != null && contentData.getContentList().size() > 0) {
								for (Content content : contentData.getContentList()) {
									if (content.getLongDesc() != null && 
											content.getLongDesc().toLowerCase().contains(contentSearchRequest.getTerm().toLowerCase())) {
										contentSearchResponse.setContentList(contentData.getContentList());
									} else if (content.getShortDesc() != null 
											&& content.getShortDesc().toLowerCase().contains(contentSearchRequest.getTerm().toLowerCase())) {
										contentSearchResponse.setContentList(contentData.getContentList());
									}
								}
								//contentSearchResponseList.add(contentSearchResponse);
								if(contentIdAndparentId.containsKey(contentSearchResponse.getContentId())&&contentIdAndparentId.containsValue(contentSearchResponse.getParentId()))
								{
									
								}
								else
								{
									contentIdAndparentId.put(contentSearchResponse.getContentId(), contentSearchResponse.getParentId());
									contentSearchResponseList.add(contentSearchResponse);
								}
							}
						}
						else if (contentData.getChild() != null && contentData.getChild().size() > 0) {
								for (ChildContent childContent : contentData.getChild()) {
									if (childContent.getContentName() != null && 
											childContent.getContentName().toLowerCase().contains(contentSearchRequest.getTerm().toLowerCase())) {
										contentSearchResponse = new ContentSearchResponse();
										contentSearchResponse.setContentId(childContent.getContentId());
										contentSearchResponse.setContentName(childContent.getContentName() != null ? childContent.getContentName(): null);
										contentSearchResponse.setParentId(childContent.getParentId() != null ? childContent.getParentId() : null);
										if (childContent.getContentList() != null
												&& childContent.getContentList().size() > 0) {
											for (Content content : childContent.getContentList()) {
												if (content.getLongDesc() != null
														&& content.getLongDesc().toLowerCase().contains(contentSearchRequest.getTerm().toLowerCase())) {
													contentSearchResponse.setContentList(childContent.getContentList());
												} else if (content.getShortDesc() != null && 
														content.getShortDesc().toLowerCase().contains(contentSearchRequest.getTerm().toLowerCase())) {
													contentSearchResponse.setContentList(childContent.getContentList());
												}
											}
										//contentSearchResponseList.add(contentSearchResponse);
											if(contentIdAndparentId.containsKey(contentSearchResponse.getContentId())&&contentIdAndparentId.containsValue(contentSearchResponse.getParentId()))
											{
											//checks whether contentId and ParentId Already Visited or not...	
											}
											else
											{
												//if firstly visited then put
												contentIdAndparentId.put(contentSearchResponse.getContentId(), contentSearchResponse.getParentId());
												contentSearchResponseList.add(contentSearchResponse);
											}
									}
								}
							}
						}

					}
				}
				if(contentSearchResponseList.size()>=contentSearchRequest.getLimit())
					return contentSearchResponseList.subList(0, contentSearchRequest.getLimit());
				else
					return contentSearchResponseList.subList(0, contentSearchResponseList.size());
				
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
	public String addUpdatePinnedCmsData(AddUpdatePinnedCmsDataRequest addUpdatePinnedCmsDataRequest, UserDTO userDTO) {
	    try {
	    	if (!addUpdatePinnedCmsDataRequest.getEnableAdminElearning()) {
	        Query query = new Query(Criteria.where("communityId").is(addUpdatePinnedCmsDataRequest.getCommunityId()))
	                .addCriteria(Criteria.where("isactive").is(true))
	                .addCriteria(Criteria.where("languageId").is(addUpdatePinnedCmsDataRequest.getLanguageId()))
	                .addCriteria(Criteria.where("contentId").is(addUpdatePinnedCmsDataRequest.getParentId()));
	        ContentData contentData = mongoTemplate.findOne(query, ContentData.class);

	        if (addUpdatePinnedCmsDataRequest.getCommunityId() != null && addUpdatePinnedCmsDataRequest.getContentId() != null) {
	            CmsPinnedData addUpdateCmsPinnedData = new CmsPinnedData();

	            if (contentPinnedDataRepository.existsByCommunityIdAndContentIdAndLanguageId(
	                    addUpdatePinnedCmsDataRequest.getCommunityId(),
	                    addUpdatePinnedCmsDataRequest.getContentId(),
	                    addUpdatePinnedCmsDataRequest.getLanguageId())) {
	                CmsPinnedData cmsPinnedData = contentPinnedDataRepository.findByCommunityIdAndContentIdAndLanguageId(
	                        addUpdatePinnedCmsDataRequest.getCommunityId(),
	                        addUpdatePinnedCmsDataRequest.getContentId(),
	                        addUpdatePinnedCmsDataRequest.getLanguageId());

	                addUpdateCmsPinnedData = new CmsPinnedData(cmsPinnedData.getId(),
	                        addUpdatePinnedCmsDataRequest.getCommunityId(), addUpdatePinnedCmsDataRequest.getContentId(),
	                        addUpdatePinnedCmsDataRequest.getContentName(), addUpdatePinnedCmsDataRequest.getLanguageId(),
	                        addUpdatePinnedCmsDataRequest.getIsPin(), addUpdatePinnedCmsDataRequest.getContentList(),
	                        addUpdatePinnedCmsDataRequest.getHasChild(), addUpdatePinnedCmsDataRequest.getParentId(),
	                        addUpdatePinnedCmsDataRequest.getIsActive(),
	                        (null != contentData && null != contentData.getContentName()) ? contentData.getContentName() : null,
	    	                addUpdatePinnedCmsDataRequest.getLikeEnable(),addUpdatePinnedCmsDataRequest.getCommentEnable(),

	                        cmsPinnedData.getCreatedDate(),
	                        new Date());

	                addUpdateCmsPinnedData.setLikeEnable(addUpdatePinnedCmsDataRequest.getLikeEnable());
	                addUpdateCmsPinnedData.setCommentEnable(addUpdatePinnedCmsDataRequest.getCommentEnable());

	                contentPinnedDataRepository.save(addUpdateCmsPinnedData);

	                if (contentPinnedDataRepository.existsByCommunityIdAndParentId(
	                        addUpdatePinnedCmsDataRequest.getCommunityId(),
	                        addUpdatePinnedCmsDataRequest.getParentId())) {
	                    List<CmsPinnedData> cmsPinnedDataList = contentPinnedDataRepository.findByCommunityIdAndParentId(
	                            addUpdatePinnedCmsDataRequest.getCommunityId(),
	                            addUpdatePinnedCmsDataRequest.getContentId());
	                    List<CmsPinnedData> childCmsPinnedDataList = new ArrayList<>();
	                    for (CmsPinnedData cmsPinData : cmsPinnedDataList) {
	                        addUpdateCmsPinnedData = new CmsPinnedData(cmsPinData.getId(),
	                                addUpdatePinnedCmsDataRequest.getCommunityId(), cmsPinData.getContentId(),
	                                cmsPinData.getContentName(), cmsPinData.getLanguageId(), cmsPinData.getIsPin(),
	                                addUpdatePinnedCmsDataRequest.getContentList(), cmsPinData.getHasChild(),
	                                cmsPinData.getParentId(), addUpdatePinnedCmsDataRequest.getIsActive(),
	                                (null != cmsPinnedData && null != cmsPinnedData.getContentName())
	                                        ? cmsPinnedData.getContentName()
	                                        : null,
	            	    	         addUpdatePinnedCmsDataRequest.getLikeEnable(),addUpdatePinnedCmsDataRequest.getCommentEnable(),
	                                cmsPinData.getCreatedDate(),
	                                new Date());
	                        childCmsPinnedDataList.add(addUpdateCmsPinnedData);
	                    }
	                    if (childCmsPinnedDataList.size() > 0)
	                        contentPinnedDataRepository.saveAll(childCmsPinnedDataList);
	                }
	            } else {
	                addUpdateCmsPinnedData = new CmsPinnedData(
	                        SequenceGenerator.generateSequence(CmsPinnedData.SEQUENCE_NAME),
	                        addUpdatePinnedCmsDataRequest.getCommunityId(),
	                        addUpdatePinnedCmsDataRequest.getContentId(),
	                        addUpdatePinnedCmsDataRequest.getContentName(),
	                        addUpdatePinnedCmsDataRequest.getLanguageId(), addUpdatePinnedCmsDataRequest.getIsPin(),
	                        addUpdatePinnedCmsDataRequest.getContentList(),
	                        addUpdatePinnedCmsDataRequest.getHasChild(), addUpdatePinnedCmsDataRequest.getParentId(),
	                        addUpdatePinnedCmsDataRequest.getIsActive(),
	                        (null != contentData && null != contentData.getContentName())
	                                ? contentData.getContentName()
	                                : null,
	    	    	        addUpdatePinnedCmsDataRequest.getLikeEnable(),addUpdatePinnedCmsDataRequest.getCommentEnable(),
	                        new Date(), new Date());

	                addUpdateCmsPinnedData.setLikeEnable(addUpdatePinnedCmsDataRequest.getLikeEnable());
	                addUpdateCmsPinnedData.setCommentEnable(addUpdatePinnedCmsDataRequest.getCommentEnable());

	                contentPinnedDataRepository.save(addUpdateCmsPinnedData);
	            }
	        }
	            return DashboardMessages.CONTENT_PINNED;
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
	public List<CmsPinnedDataResponse> getPinnedCmsData(GetPinnedCmsDataRequest getPinnedCmsDataRequest, UserDTO userDTO) {
		try {
			Set<Long> allowedContentIds = new HashSet<>();
			// Check for role-based content
            boolean cmsRoleEnable = false;            
            if (getPinnedCmsDataRequest.getRoleId() != null && masterCommunityRoleRepo.existsByCommunityIdAndId(getPinnedCmsDataRequest.getCommunityId(), getPinnedCmsDataRequest.getRoleId())) {
                CmsRoleSpecificFilters roleFilters = roleAuthorityServiceImpl.setCmsRoleSpecificFiltersData(
                		getPinnedCmsDataRequest.getRoleId(), getPinnedCmsDataRequest.getCommunityId()
                );
                
                if (roleFilters != null) {
	                allowedContentIds = new HashSet<>();
	                if (roleFilters.getFullCheckedContentID() != null) {
	                    allowedContentIds.addAll(roleFilters.getFullCheckedContentID());
	                }
	                if (roleFilters.getHalfChckedParentId() != null) {
	                    allowedContentIds.addAll(roleFilters.getHalfChckedParentId());
	                }
	                cmsRoleEnable = !allowedContentIds.isEmpty();
	            } else {
	                allowedContentIds = Collections.emptySet();
	            }
            }

		Query query;
		List<CmsPinnedDataResponse> cmsPinnedDataResponse = new LinkedList<>();
			if(Boolean.TRUE.equals(getPinnedCmsDataRequest.getGetIsPinned()))
			{
				query = new Query(Criteria.where("communityId").is(getPinnedCmsDataRequest.getCommunityId())).
						addCriteria(Criteria.where("languageId").is(getPinnedCmsDataRequest.getLanguageId()!=null ? getPinnedCmsDataRequest.getLanguageId():1)).
						addCriteria(Criteria.where("isPin").is(true)).
						addCriteria(Criteria.where("isActive").is(true)).with(Sort.by(Sort.Direction.DESC, "lastModifiedDate")).limit(getPinnedCmsDataRequest.getLimit()!=null? getPinnedCmsDataRequest.getLimit() : 3);
						
			}
			else {
			query = new Query(Criteria.where("communityId").is(getPinnedCmsDataRequest.getCommunityId())).
					addCriteria(Criteria.where("languageId").is(getPinnedCmsDataRequest.getLanguageId()!=null ? getPinnedCmsDataRequest.getLanguageId():1)).
					addCriteria(Criteria.where("isActive").is(true)).with(Sort.by(Sort.Direction.DESC, "lastModifiedDate")).limit(getPinnedCmsDataRequest.getLimit()!=null? getPinnedCmsDataRequest.getLimit() : 3);
			}
			
			if(cmsRoleEnable) {
				query.addCriteria(Criteria.where("contentId").in(allowedContentIds));
			}

				
			List<CmsPinnedData> cmsDataList = mongoTemplate.find(query,CmsPinnedData.class);
			query =  new Query(Criteria.where("communityId").is(getPinnedCmsDataRequest.getCommunityId())).
					addCriteria(Criteria.where("languageId").is(getPinnedCmsDataRequest.getLanguageId()!=null ? getPinnedCmsDataRequest.getLanguageId():1)).
					addCriteria(Criteria.where("contentId").in(cmsDataList.stream().map(content->content.getContentId()).collect(Collectors.toSet())));
			
			List<ContentActions> contentAction = mongoTemplate.find(query,ContentActions.class);
			Map<Long,Long> totalViews = new HashMap<>();
			Map<Long,Long> totalLikes = new HashMap<>();
			Map<Long,Long> totalComments = new HashMap<>();
			for(ContentActions content:contentAction)
			{
				totalViews.put(content.getContentId(),content.getTotalViews());
				totalLikes.put(content.getContentId(),content.getTotalLikes());
				totalComments.put(content.getContentId(),content.getTotalComments());
			}
			cmsPinnedDataResponse = cmsDataList.stream().map(cms -> new CmsPinnedDataResponse(cms.getId(), cms.getCommunityId(),cms.getContentId(),cms.getContentName(),cms.getLanguageId(),
            		cms.getIsPin(),cms.getContentList(),cms.getHasChild(),cms.getParentId(),cms.getIsActive(),cms.getParentName(),cms.getCreatedDate(),cms.getLastModifiedDate(),
            		cms.getCreatedBy(),cms.getLastModifiedBy(),
            		totalViews.get(cms.getContentId())!=null?totalViews.get(cms.getContentId()) : 0L,
            		totalLikes.get(cms.getContentId())!=null?totalLikes.get(cms.getContentId()) : 0L,
            		totalComments.get(cms.getContentId())!=null?totalComments.get(cms.getContentId()) : 0L
            			
            		)).collect(Collectors.toList());
			return cmsPinnedDataResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		
		
		
		
	}


	@Override
	public List<CmsPinnedDataResponse> getPinnedCmsDatawithlimit(GetPinnedCmsDataRequest getPinnedCmsDataRequest, UserDTO userDTO) {
	    try {
	        // Validate if the communityId is present
	        if (getPinnedCmsDataRequest.getCommunityId() == null) {
	            throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	        }

	        List<CmsPinnedDataResponse> cmsPinnedDataResponse = new LinkedList<>();
	        Query query1;
	        Query query2;
	        List<CmsPinnedData> cmsPinnedDatas = new ArrayList<>();
	        List<CmsPinnedData> lastModifiedlist = new ArrayList<>();
	        
	        // Initialize role-specific content IDs
	        Set<Long> roleSpecificContentIds = new HashSet<>();
	        
	        // Check for role-based content
            boolean cmsRoleEnable = false;            
            if (getPinnedCmsDataRequest.getRoleId() != null && masterCommunityRoleRepo.existsByCommunityIdAndId(getPinnedCmsDataRequest.getCommunityId(), getPinnedCmsDataRequest.getRoleId())) {
                CmsRoleSpecificFilters roleFilters = roleAuthorityServiceImpl.setCmsRoleSpecificFiltersData(
                		getPinnedCmsDataRequest.getRoleId(), getPinnedCmsDataRequest.getCommunityId()
                );
                
                
                if (roleFilters != null) {
                	roleSpecificContentIds = new HashSet<>();
	                if (roleFilters.getFullCheckedContentID() != null) {
	                	roleSpecificContentIds.addAll(roleFilters.getFullCheckedContentID());
	                }
	                if (roleFilters.getHalfChckedParentId() != null) {
	                	roleSpecificContentIds.addAll(roleFilters.getHalfChckedParentId());
	                }
	                cmsRoleEnable = !roleSpecificContentIds.isEmpty();
	            } else {
	            	roleSpecificContentIds = Collections.emptySet();
	            }
               
            }

	        // Fetch pinned CMS data if isPinned flag is true
	        if (Boolean.TRUE.equals(getPinnedCmsDataRequest.getGetIsPinned())) {
	            query1 = new Query(Criteria.where("communityId").is(getPinnedCmsDataRequest.getCommunityId()))
	                .addCriteria(Criteria.where("languageId").is(getPinnedCmsDataRequest.getLanguageId() != null 
	                    ? getPinnedCmsDataRequest.getLanguageId() 
	                    : 1))
	                .addCriteria(Criteria.where("isPin").is(true))
	                .addCriteria(Criteria.where("isActive").is(true))
	                .with(Sort.by(Sort.Direction.DESC, "lastModifiedDate"))
	                .limit(getPinnedCmsDataRequest.getLimit() != null ? getPinnedCmsDataRequest.getLimit() : 3);
	            
	            // Apply role-based content ID filter if applicable
	            if (!roleSpecificContentIds.isEmpty() && cmsRoleEnable) {
	                query1.addCriteria(Criteria.where("contentId").in(roleSpecificContentIds));
	            }

	            cmsPinnedDatas = mongoTemplate.find(query1, CmsPinnedData.class);
	        }

	        // If pinned data size is less than the limit, fetch additional non-pinned data
	        if (getPinnedCmsDataRequest.getLimit() > cmsPinnedDatas.size()) {
	            int falselimit = getPinnedCmsDataRequest.getLimit() - cmsPinnedDatas.size();
	            query2 = new Query(Criteria.where("communityId").is(getPinnedCmsDataRequest.getCommunityId()))
	                .addCriteria(Criteria.where("languageId").is(getPinnedCmsDataRequest.getLanguageId() != null? getPinnedCmsDataRequest.getLanguageId(): 1))
	                .addCriteria(Criteria.where("isPin").is(false))
	                .addCriteria(Criteria.where("isActive").is(true))
	                .with(Sort.by(Sort.Direction.DESC, "lastModifiedDate"))
	                .limit(falselimit);
	            
	            // Apply role-based content ID filter if applicable
	            if (!roleSpecificContentIds.isEmpty() && cmsRoleEnable) {
	            	query2.addCriteria(Criteria.where("contentId").in(roleSpecificContentIds));
	            }

	            lastModifiedlist = mongoTemplate.find(query2, CmsPinnedData.class);
	        }

	        // Combine pinned data and non-pinned data
	        cmsPinnedDatas.addAll(lastModifiedlist);

	        // Fetch additional metadata (views, likes, comments) for the fetched content
	        Query query = new Query(Criteria.where("communityId").is(getPinnedCmsDataRequest.getCommunityId()))
	            .addCriteria(Criteria.where("contentId").in(cmsPinnedDatas.stream()
	                .map(content -> content.getContentId())
	                .collect(Collectors.toSet())));

	        List<ContentActions> contentAction = mongoTemplate.find(query, ContentActions.class);
	        Map<Long, Long> totalViews = new HashMap<>();
	        Map<Long, Long> totalLikes = new HashMap<>();
	        Map<Long, Long> totalComments = new HashMap<>();
	        
	        // Populate views, likes, and comments data
	        for (ContentActions content : contentAction) {
	            totalViews.merge(content.getContentId(), content.getTotalViews() != null ? content.getTotalViews() : 0L, Long::sum);
	            totalLikes.merge(content.getContentId(), content.getTotalLikes() != null ? content.getTotalLikes() : 0L, Long::sum);
	            totalComments.merge(content.getContentId(), content.getTotalComments() != null ? content.getTotalComments() : 0L, Long::sum);
	        }

	        // Map the CmsPinnedData to CmsPinnedDataResponse
	        cmsPinnedDataResponse = cmsPinnedDatas.stream()
	            .map(cms -> new CmsPinnedDataResponse(
	                cms.getId(),
	                cms.getCommunityId(),
	                cms.getContentId(),
	                cms.getContentName(),
	                cms.getLanguageId(),
	                cms.getIsPin(),
	                cms.getContentList(),
	                cms.getHasChild(),
	                cms.getParentId(),
	                cms.getIsActive(),
	                cms.getParentName(),
	                cms.getCreatedDate(),
	                cms.getLastModifiedDate(),
	                cms.getCreatedBy(),
	                cms.getLastModifiedBy(),
	                totalViews.getOrDefault(cms.getContentId(), 0L),
	                totalLikes.getOrDefault(cms.getContentId(), 0L),
	                totalComments.getOrDefault(cms.getContentId(), 0L)))
	            .collect(Collectors.toList());

	        return cmsPinnedDataResponse;
	    } catch (Exception e) {
	        logger.error("Error in getPinnedCmsDatawithlimit: {}", e.getMessage(), e);
	        throw new InternalServerException();
	    }
	}

  
	 private List<ChildContent> dateWiseFilter(List<ChildContent> child) {
		 List<ChildContent> mainContentDataList = new LinkedList<>();
		 List<ChildContent> dateWiseChildContent = new LinkedList<>();
		 List<ChildContent> withOutDateWiseChildContent = new LinkedList<>();
		 try {
			for(ChildContent childContentData : child) {
				if(Objects.nonNull(childContentData.getLastModifiedDate())) {
					dateWiseChildContent.add(childContentData);
				}
				else {
					withOutDateWiseChildContent.add(childContentData);
				}
			}
			Collections.sort(dateWiseChildContent, (o1, o2) -> o2.getLastModifiedDate().compareTo(o1.getLastModifiedDate()));
			for(ChildContent dateWiseChildContentData : dateWiseChildContent) {
				mainContentDataList.add(dateWiseChildContentData);
			}
			for(ChildContent withoutDateChildContentData : withOutDateWiseChildContent) {
				mainContentDataList.add(withoutDateChildContentData);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		 return mainContentDataList;
	 }
    @Override
    public ContentData save(ContentData contentData) {
        // Delete data from redis
        redisKeyUtils.deleteDataFromCache(contentData.getCommunityId(),RedisKeyUtils.CONTENT_HIERARCHY_KEY,MongoDBUtils.CLEAR_GET_CONTENT_HIERARCHY);
        return contentDataRepository.save(contentData);
    //	return contentData;
    }

    @Override
    public List<ContentData> saveAll(List<ContentData> contentDataList) {
        return contentDataRepository.saveAll(contentDataList);
    }
    
 
    
    @Override
    public ContentHierarchyFilerListResponse getContentHierarchyForFilterList(ContentHierearchyRequest getStaticContentRequest, UserDTO userDTO) {
        try {
            logger.info("CommunityServiceImpl - Fetching content from DB");

            ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndIsactiveTrue(
                getStaticContentRequest.getCommunityId(),
                getStaticContentRequest.getLanguageId(),
                getStaticContentRequest.getContentId()
            );

            if (contentData == null) {
                throw new NotFoundException("Content not found");
            }

            return buildContentHierarchy(contentData, getStaticContentRequest);

        } catch (BaseException e) {
            logger.error("Error occurred: ", e);
            throw e;

        } catch (Exception e) {
            logger.error("Unexpected error occurred: ", e);
            throw new InternalServerException();
        }
    }

    private ContentHierarchyFilerListResponse buildContentHierarchy(ContentData contentData, ContentHierearchyRequest getStaticContentRequest) {
    	ContentHierarchyFilerListResponse contentHierarchyResponse = new ContentHierarchyFilerListResponse();

        // Set properties for the current content
        contentHierarchyResponse.setContentId(contentData.getContentId());
        contentHierarchyResponse.setParentId(contentData.getParentId());
        contentHierarchyResponse.setContentName(contentData.getContentName());
        contentHierarchyResponse.setHaschild(contentData.getHasChild() != null ? contentData.getHasChild() : false);

        List<ContentHierarchyFilerListResponse> childResponses = new ArrayList<>();

        // Process child contents
        if (!CollectionUtils.isEmpty(contentData.getChild())) {
            for (ChildContent childContent : contentData.getChild()) {
                if (childContent.getIsactive()) {
                    ContentData childContentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentIdAndParentIdAndIsactiveTrue(
                        getStaticContentRequest.getCommunityId(),
                        getStaticContentRequest.getLanguageId(),
                        childContent.getContentId(),
                        childContent.getParentId()
                    );

                    if (childContentData != null) {
                        // Recursive call for valid child data
                        childResponses.add(buildContentHierarchy(childContentData, getStaticContentRequest));
                    } else {
                        // If child is not present in CMS data, mark hasChild as false and add it
                        ContentHierarchyFilerListResponse childResponse = new ContentHierarchyFilerListResponse();
                        childResponse.setContentId(childContent.getContentId());
                        childResponse.setParentId(childContent.getParentId());
                        childResponse.setContentName(childContent.getContentName());
                        childResponse.setHaschild(false);
                        childResponse.setChildContents(new ArrayList<>());
                        childResponses.add(childResponse);
                    }
                }
            }
        }
        contentHierarchyResponse.setChildContents(childResponses);

        return contentHierarchyResponse;
    }

    
    
    
}   