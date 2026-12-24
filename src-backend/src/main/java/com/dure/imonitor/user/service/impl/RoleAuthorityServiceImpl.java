package com.dure.imonitor.user.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.cms.pojo.CmsRoleSpecificFilters;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.model.ServerConfiguration;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.repos.TranslationsRepository;
import com.dure.imonitor.community.service.CommunityService;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.ResponseUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.nearme.model.GeoCodeParser;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.user.dto.MasterCommunityComponentDTO;
import com.dure.imonitor.user.dto.MasterCommunityRoleDTO;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.MasterCommunityComponent;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.RoleSpecificContent;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.ComponentList;
import com.dure.imonitor.user.pojo.ComponentVariables;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.repos.CommunityComponentRepository;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.repos.RoleSpecificContentRepository;
import com.dure.imonitor.user.repos.UserRepository;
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
import com.dure.imonitor.user.service.RoleAuthorityService;
import com.fasterxml.jackson.databind.ObjectMapper;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
public class RoleAuthorityServiceImpl implements RoleAuthorityService {

	private static final Logger logger = LogManager.getLogger(RoleAuthorityServiceImpl.class);

	@Autowired
	CommunityComponentRepository componentRepository;
	
	@Autowired
	MasterCommunityRoleRepository masterCommunityRoleRepository;
	
	@Autowired
	TranslationsRepository translationsRepository;
	
	 @Autowired
	 UserRepository userRepository;
	 
	 @Autowired
	 CommunityRepository communityRepository;
	
	@Autowired
	ModelMapper modelMapper;
	
	@Autowired
	RoleSpecificContentRepository roleSpecificContentRepository;
	
	@Value("${dure.reversegeocode.apikey}")
	private String apikey;

	@Autowired
	private CommunityService communityService;

	@Autowired
	private RedisKeyUtils redisKeyUtils;

	
	@Lazy
	@Autowired
	private PDFAsyncServiceImpl asyncImpl;
	
	@Autowired
	private CommunityCacheDataRepository communityCacheDataRepository;
	
	@Autowired
	private MongoTemplate mongoTemplate;
	
	  
	@Value("${spring.data.mongodb.authentication-database}")
	String dbIdentifier;

	@Value("${server.name}")
	String serverName;
	
	@Override
	public MasterCommunityComponentDTO getComponentList(GetComponentListRequest getComponentListRequest, UserDTO userDTO) {

		logger.info("RoleAuthorityServiceImpl - Inside getComponentList method");

		try {
			MasterCommunityComponent masterComponent = new MasterCommunityComponent();
			if (getComponentListRequest.getCommunityId() != null)
				masterComponent = componentRepository.findByCommunityId(getComponentListRequest.getCommunityId());

			if (Objects.nonNull(masterComponent))
				return modelMapper.map(masterComponent, MasterCommunityComponentDTO.class);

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
	public MasterCommunityRoleDTO addRole(MasterCommunityRoleDTO masterCommunityRoleDTO, UserDTO userDTO) {

		logger.info("RoleAuthorityServiceImpl - Inside addRole method");
		try {
			if(masterCommunityRoleDTO.getCommunityId() != null && masterCommunityRoleDTO.getComponentList() != null
					&& masterCommunityRoleDTO.getRoleName() != null && masterCommunityRoleDTO.getRoleType() != null) {
				if (!masterCommunityRoleRepository.existsByCommunityIdAndRoleNameAndMasterRoleType_RoleType(
						masterCommunityRoleDTO.getCommunityId(),
						masterCommunityRoleDTO.getRoleName() ,masterCommunityRoleDTO.getRoleType().getRoleType())) {
					MasterCommunityRole masterCommunityRole = new MasterCommunityRole();
					masterCommunityRole.setId(SequenceGenerator.generateSequence(MasterCommunityRole.SEQUENCE_NAME));
					masterCommunityRole.setCommunityId(masterCommunityRoleDTO.getCommunityId());
					masterCommunityRole.setComponentList(masterCommunityRoleDTO.getComponentList());
					masterCommunityRole.setRoleName(masterCommunityRoleDTO.getRoleName());
					masterCommunityRole.setMasterRoleType(masterCommunityRoleDTO.getRoleType());
					masterCommunityRole.setApplicantRegistrationRole(masterCommunityRoleDTO.getApplicantRegistrationRole());
					// Set the adminRegRole flag for ATM kenya 
	                masterCommunityRole.setAdminRegRole(masterCommunityRoleDTO.getAdminRegRole());
	                masterCommunityRole.setLevelBased(masterCommunityRoleDTO.getLevelBased());
	                masterCommunityRole.setCaseStatusFiltersforadmins(masterCommunityRoleDTO.getCaseStatusFiltersforadmins());
					masterCommunityRole = masterCommunityRoleRepository.save(masterCommunityRole);

					if(masterCommunityRoleDTO.getRoleSpecificFilters() != null) {
	                    masterCommunityRoleDTO.getRoleSpecificFilters().setLevelBased(masterCommunityRoleDTO.getLevelBased());
	                    //New code 
	                    Optional.ofNullable(masterCommunityRoleDTO.getRoleSpecificFilters())
	                    .map(GlobalFilters::getServiceFilterforFacility)
	                    .ifPresent(map -> map.values().forEach(request -> request.setFromRegistration(Boolean.FALSE)));
	                    
	                    
						RoleSpecificContent roleSpecificContent = new RoleSpecificContent(
								SequenceGenerator.generateSequence(RoleSpecificContent.SEQUENCE_NAME),
								masterCommunityRoleDTO.getCommunityId(),masterCommunityRoleDTO.getRoleName(),masterCommunityRoleDTO.getRoleType().getRoleType(),masterCommunityRole.getId(),masterCommunityRoleDTO.getRoleSpecificFilters(),
								masterCommunityRoleDTO.getGeoLocationFilter() != null ? masterCommunityRoleDTO.getGeoLocationFilter() : null,
								masterCommunityRoleDTO.getCmsRoleSpecificFilters(),masterCommunityRoleDTO.getAdminRegRole(),masterCommunityRoleDTO.getLevelBased(),masterCommunityRoleDTO.getApplicantRegistrationRole());
	
						roleSpecificContentRepository.save(roleSpecificContent);
						
					}
					redisKeyUtils.delete(RedisKeyUtils.ROLE_DETAILS_KEY,masterCommunityRoleDTO.getCommunityId());
					redisKeyUtils.deleteDataFromCache(masterCommunityRoleDTO.getCommunityId(), RedisKeyUtils.ROLE_DETAILS_KEY, RedisKeyUtils.ROLE_DETAILS_KEY);
					return modelMapper.map(masterCommunityRole, MasterCommunityRoleDTO.class);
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
	public GetRoleDetailsResponse getRoleDetails(GetRoleDetailsRequest getRoleDetailsRequest, UserDTO userDTO) {

		logger.info("RoleAuthorityServiceImpl - Inside getRoleDetails method");

		String key = "";

		try {
			Community community = communityRepository.findByIsactiveTrueAndId(getRoleDetailsRequest.getCommunityId());
			if (Objects.nonNull(community)){

				ObjectMapper objectMapper = new ObjectMapper();
				String jsonString = objectMapper.writeValueAsString(getRoleDetailsRequest).concat(serverName);
				if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
					logger.info("RoleAuthorityServiceImpl - Get data from redis for getRoleDetails()");
					key = RedisKeyUtils.createRedisKey(RedisKeyUtils.ROLE_DETAILS_KEY,getRoleDetailsRequest);
					// Get the Data from Redis
					GetRoleDetailsResponse response = redisKeyUtils.getDataFromRedis(key.concat(serverName),GetRoleDetailsResponse.class);
					if (Objects.nonNull(response)) {
						return response;
					}
				}
				if(communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString,RedisKeyUtils.ROLE_DETAILS_KEY) && 
						!Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache())
				{
					logger.info("Get data from MongoDB for getRoleDetails()");
					Query cacheQuery= new Query(Criteria.where("keyIdentifier").regex(RedisKeyUtils.ROLE_DETAILS_KEY))
							.addCriteria(Criteria.where("key").is(jsonString));
					logger.error("Fetching Cache data from database getRoleDetails - CommunityCacheData ");
					CommunityCacheData retrivedData = mongoTemplate.findOne(cacheQuery,CommunityCacheData.class);
					
					if (Objects.nonNull(retrivedData)){
						return retrivedData.getGetRoleDetailsResponse();
					}
				}
				logger.info("RoleAuthorityServiceImpl - Get data from DB for getRoleDetails()");
				MasterCommunityRole masterCommunityRole = masterCommunityRoleRepository.findByIdAndCommunityId(getRoleDetailsRequest.getRoleId(),getRoleDetailsRequest.getCommunityId());
				RoleSpecificContent roleSpecificContent = roleSpecificContentRepository.findByRoleIdAndCommunityId(getRoleDetailsRequest.getRoleId(),getRoleDetailsRequest.getCommunityId());
				if (Objects.nonNull(masterCommunityRole)) {
					GetRoleDetailsResponse roleDetailsResponse = new GetRoleDetailsResponse(masterCommunityRole.getId(),
							masterCommunityRole.getCommunityId(), masterCommunityRole.getRoleName(),
							masterCommunityRole.getMasterRoleType(), 
							masterCommunityRole.getComponentList(), 
							(null != roleSpecificContent && null != roleSpecificContent.getRoleSpecificFilters()) ? roleSpecificContent.getRoleSpecificFilters() : null,
							(null != roleSpecificContent && null != roleSpecificContent.getCmsRoleSpecificFilters()) ? roleSpecificContent.getCmsRoleSpecificFilters() : null,
							masterCommunityRole.getAdminRegRole(),
							masterCommunityRole.getLevelBased(),
							masterCommunityRole.getApplicantRegistrationRole() );
					if (Objects.nonNull(roleDetailsResponse) && Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
						String data = redisKeyUtils.objectToString(roleDetailsResponse);
						redisKeyUtils.save(key.concat(serverName),data);
						logger.info("RoleAuthorityServiceImpl - Save data to redis for getRoleDetails()");
					}else{
						asyncImpl.saveDataInCommunityCachingData(jsonString,
								roleDetailsResponse, RedisKeyUtils.ROLE_DETAILS_KEY);
					}
					redisKeyUtils.delete(RedisKeyUtils.ROLE_DETAILS_KEY,getRoleDetailsRequest.getCommunityId());
					redisKeyUtils.deleteDataFromCache(getRoleDetailsRequest.getCommunityId(), RedisKeyUtils.ROLE_DETAILS_KEY, RedisKeyUtils.ROLE_DETAILS_KEY);
					return roleDetailsResponse;
				}

				throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}else {
				throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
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
	public MasterCommunityRoleDTO updateRole(MasterCommunityRoleDTO masterCommunityRoleDTO, UserDTO userDTO) {

		logger.info("RoleAuthorityServiceImpl - Inside updateRole method");

		try {
				MasterCommunityRole masterCommunityRole = masterCommunityRoleRepository.findById(masterCommunityRoleDTO.getId()).get();
		if( ((masterCommunityRoleDTO.getCommunityId() != null && !masterCommunityRole.getCommunityId().equalsIgnoreCase(masterCommunityRoleDTO.getCommunityId()))
				|| masterCommunityRoleDTO.getComponentList() == null || masterCommunityRoleDTO.getRoleName() == null || masterCommunityRoleDTO.getRoleName().isEmpty()
				|| (!masterCommunityRole.getMasterRoleType().getRoleType().equalsIgnoreCase(masterCommunityRoleDTO.getRoleType().getRoleType()))))
				throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			
			masterCommunityRole.setCommunityId(masterCommunityRoleDTO.getCommunityId());
			masterCommunityRole.setComponentList(masterCommunityRoleDTO.getComponentList());
			masterCommunityRole.setRoleName(masterCommunityRoleDTO.getRoleName());
			masterCommunityRole.setMasterRoleType(masterCommunityRoleDTO.getRoleType());
			masterCommunityRole.setAdminRegRole(masterCommunityRoleDTO.getAdminRegRole());
			masterCommunityRole.setLevelBased(masterCommunityRoleDTO.getLevelBased());
			masterCommunityRole.setApplicantRegistrationRole(masterCommunityRoleDTO.getApplicantRegistrationRole());
            masterCommunityRole.setCaseStatusFiltersforadmins(masterCommunityRoleDTO.getCaseStatusFiltersforadmins());
			masterCommunityRole = masterCommunityRoleRepository.save(masterCommunityRole);

			if(masterCommunityRoleDTO.getRoleSpecificFilters() != null) {
				RoleSpecificContent roleSpecificContent = roleSpecificContentRepository.findByRoleIdAndCommunityId(masterCommunityRoleDTO.getId(), masterCommunityRoleDTO.getCommunityId());

//				if(null!= roleSpecificContent)
//				{
//				roleSpecificContent.setRoleSpecificFilters(masterCommunityRoleDTO.getRoleSpecificFilters());
//				roleSpecificContent.setCmsRoleSpecificFilters(masterCommunityRoleDTO.getCmsRoleSpecificFilters());
//				roleSpecificContent.setAdminRegRole(masterCommunityRoleDTO.getAdminRegRole());
//				roleSpecificContent.setLevelBased(masterCommunityRoleDTO.getLevelBased());
//				roleSpecificContent.setApplicantRegistrationRole(masterCommunityRoleDTO.getApplicantRegistrationRole());
//				roleSpecificContent.getCmsRoleSpecificFilters().setFullCheckedContentID(masterCommunityRoleDTO.getCmsRoleSpecificFilters().getFullCheckedContentID());
//				roleSpecificContent.getCmsRoleSpecificFilters().setHalfChckedParentId(masterCommunityRoleDTO.getCmsRoleSpecificFilters().getHalfChckedParentId());
//				roleSpecificContentRepository.save(roleSpecificContent);
//				}
//				else
//				{
//					roleSpecificContent = new RoleSpecificContent(
//							SequenceGenerator.generateSequence(RoleSpecificContent.SEQUENCE_NAME),
//							masterCommunityRoleDTO.getCommunityId(),masterCommunityRoleDTO.getRoleName(),masterCommunityRoleDTO.getRoleType().getRoleType(),masterCommunityRole.getId(),masterCommunityRoleDTO.getRoleSpecificFilters(),
//							masterCommunityRoleDTO.getGeoLocationFilter() != null ? masterCommunityRoleDTO.getGeoLocationFilter() : null,
//							masterCommunityRoleDTO.getCmsRoleSpecificFilters(),masterCommunityRoleDTO.getAdminRegRole(),masterCommunityRoleDTO.getLevelBased(),masterCommunityRoleDTO.getApplicantRegistrationRole());
//					roleSpecificContentRepository.save(roleSpecificContent);
//				}
				
				if (null != roleSpecificContent) {

				    // ALWAYS update these fields
				    roleSpecificContent.setAdminRegRole(masterCommunityRoleDTO.getAdminRegRole());
				    roleSpecificContent.setLevelBased(masterCommunityRoleDTO.getLevelBased());
				    roleSpecificContent.setApplicantRegistrationRole(
				        masterCommunityRoleDTO.getApplicantRegistrationRole());

				    // Only update filters when provided
				    if (masterCommunityRoleDTO.getRoleSpecificFilters() != null) {
				        roleSpecificContent.setRoleSpecificFilters(
				            masterCommunityRoleDTO.getRoleSpecificFilters());
				        roleSpecificContent.setCmsRoleSpecificFilters(
				            masterCommunityRoleDTO.getCmsRoleSpecificFilters());
				        roleSpecificContent.getCmsRoleSpecificFilters()
				            .setFullCheckedContentID(
				                masterCommunityRoleDTO.getCmsRoleSpecificFilters()
				                    .getFullCheckedContentID());
				        roleSpecificContent.getCmsRoleSpecificFilters()
				            .setHalfChckedParentId(
				                masterCommunityRoleDTO.getCmsRoleSpecificFilters()
				                    .getHalfChckedParentId());
				    }

				    roleSpecificContentRepository.save(roleSpecificContent);

				} else {
				    roleSpecificContent = new RoleSpecificContent(
				        SequenceGenerator.generateSequence(RoleSpecificContent.SEQUENCE_NAME),
				        masterCommunityRoleDTO.getCommunityId(),
				        masterCommunityRoleDTO.getRoleName(),
				        masterCommunityRoleDTO.getRoleType().getRoleType(),
				        masterCommunityRole.getId(),
				        masterCommunityRoleDTO.getRoleSpecificFilters(),
				        masterCommunityRoleDTO.getGeoLocationFilter() != null
				            ? masterCommunityRoleDTO.getGeoLocationFilter() : null,
				        masterCommunityRoleDTO.getCmsRoleSpecificFilters(),
				        masterCommunityRoleDTO.getAdminRegRole(),
				        masterCommunityRoleDTO.getLevelBased(),
				        masterCommunityRoleDTO.getApplicantRegistrationRole()
				    );
				    roleSpecificContentRepository.save(roleSpecificContent);
				}
			}
			redisKeyUtils.delete(RedisKeyUtils.ROLE_DETAILS_KEY,masterCommunityRoleDTO.getCommunityId());
			redisKeyUtils.delete("getGlobalFiltersForCommunity",masterCommunityRoleDTO.getCommunityId());
			
			redisKeyUtils.deleteDataFromCache(masterCommunityRoleDTO.getCommunityId(), RedisKeyUtils.ROLE_DETAILS_KEY, RedisKeyUtils.ROLE_DETAILS_KEY);
			redisKeyUtils.deleteDataFromCache(masterCommunityRoleDTO.getCommunityId(), "getGlobalFiltersForCommunity", "getGlobalFiltersForCommunity");
			return modelMapper.map(masterCommunityRole, MasterCommunityRoleDTO.class);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetRoleListResponse> getCommunitywiseRoleList(GetRoleListRequest req, UserDTO userDTO) {

		long start = System.currentTimeMillis();

		logger.info("Fetching roles for communityId: {}", req.getCommunityId());

		try {
			List<MasterCommunityRole> roles = masterCommunityRoleRepository.findByCommunityId(req.getCommunityId());

			if (roles == null || roles.isEmpty()) {
				return Collections.emptyList();
			}

			List<GetRoleListResponse> response = ResponseUtils.getCommunitywiseRoleList(roles);

			long total = System.currentTimeMillis() - start;

			if (total > 2000) {
				logger.warn("Slow API getCommunitywiseRoleList took {} ms", total);
			}

			return response;

		} catch (Exception e) {
			logger.error("Error fetching role list", e);
			throw new InternalServerException();
		}
	}

	
	@Override
	public GetRoleDetailsResponse getComponentWiseRoleDetails(GetRoleDetailsRequest getRoleDetailsRequest, UserDTO userDTO) {

		logger.info("RoleAuthorityServiceImpl - Inside getComponentWiseRoleDetails method");

		try {
			
			Boolean locationMappedCommunityFlag = Boolean.FALSE;
			
			Boolean showComponentsToUser = Boolean.FALSE;
			
			MasterCommunityRole masterCommunityRole = masterCommunityRoleRepository.findByIdAndCommunityId(getRoleDetailsRequest.getRoleId(),getRoleDetailsRequest.getCommunityId());
			User userLocationDetails = userRepository.findByIdAndIsActiveTrue(getRoleDetailsRequest.getUserId());
			if(Objects.nonNull(masterCommunityRole)) {
				Community communityDetails = communityRepository.findById(getRoleDetailsRequest.getCommunityId()).get();
				if(communityDetails.getLocationMappedCommunity() != null && communityDetails.getLocationMappedCommunity().size()>0 
						&& getRoleDetailsRequest.getLatitude() != null && getRoleDetailsRequest.getLongitude() != null) {
					Query querynew = new Query(Criteria.where("_id").is(getRoleDetailsRequest.getCommunityId()));
					ServerConfiguration serverConfiguration = mongoTemplate.findOne(querynew, ServerConfiguration.class);
					
					LocationDetails locationDetails = new GeoCodeParser().getLocationInfo(
							getRoleDetailsRequest.getLatitude(),
							getRoleDetailsRequest.getLongitude(),
							apikey, serverConfiguration);
					logger.info("GeoCodeLocation with Lat Long locationDetails {}",locationDetails);
					
					List<String> districtList = getDistrictDataUsingCurrentProvinceLatLong(locationDetails,communityDetails.getLocationMappedCommunity());
						if(districtList.size()>0) {
							if(districtList.contains(locationDetails.getDistrict())) {
								locationMappedCommunityFlag = Boolean.TRUE;
								showComponentsToUser = Boolean.TRUE;
								logger.info("If GeoCodeParser District Match Community Location  :-  CommunityMapped Location {} locationDetails {} user Location {} RequestLat,Long {}"
										,communityDetails.getLocationMappedCommunity() ,locationDetails, userLocationDetails.getLocationDetails(),
										getRoleDetailsRequest.getLatitude()+","+getRoleDetailsRequest.getLongitude());
								return customizedComponentList(getRoleDetailsRequest, masterCommunityRole,locationMappedCommunityFlag,showComponentsToUser);
							}
							else {
								locationMappedCommunityFlag = Boolean.TRUE;
								showComponentsToUser = Boolean.FALSE;

								logger.info("Else GeoCodeParser District Does Not Match Community Location :-  CommunityMapped Location {} locationDetails {} user Location {} RequestLat,Long {}"
										,communityDetails.getLocationMappedCommunity() ,locationDetails, userLocationDetails.getLocationDetails(),
										getRoleDetailsRequest.getLatitude()+","+getRoleDetailsRequest.getLongitude());
								return customizedComponentList(getRoleDetailsRequest, masterCommunityRole,locationMappedCommunityFlag,showComponentsToUser);
							}
						}
						else {
							locationMappedCommunityFlag = Boolean.TRUE;
							showComponentsToUser = Boolean.FALSE;
							logger.info("District does'nt Match UserLocation :-  CommunityMapped Location {} locationDetails {} user Location {} RequestLat,Long {}"
									,communityDetails.getLocationMappedCommunity() ,locationDetails, userLocationDetails.getLocationDetails(),
									getRoleDetailsRequest.getLatitude()+","+getRoleDetailsRequest.getLongitude());
							return customizedComponentList(getRoleDetailsRequest, masterCommunityRole,locationMappedCommunityFlag,showComponentsToUser);
						}
				}
				if(null != userLocationDetails && userLocationDetails.getLocationDetails() != null && !ObjectUtils.isEmpty(userLocationDetails.getLocationDetails())&& null != userLocationDetails.getLocationDetails().getDistrict()
									 && communityDetails.getLocationMappedCommunity() != null) {
					List<String> districtList = getDistrictDataUsingCurrentProvinceLatLong(userLocationDetails.getLocationDetails(),communityDetails.getLocationMappedCommunity());
					if(districtList.size()>0) {
						if(districtList.contains(userLocationDetails.getLocationDetails().getDistrict())) {
							locationMappedCommunityFlag = Boolean.TRUE;
							showComponentsToUser = Boolean.TRUE;
							logger.info("If Community Location Match User Registered Location  :-  CommunityMapped Location {} user Location {} "
									,communityDetails.getLocationMappedCommunity() ,userLocationDetails.getLocationDetails());
							return customizedComponentList(getRoleDetailsRequest, masterCommunityRole,locationMappedCommunityFlag,showComponentsToUser);
						}
						else {
							locationMappedCommunityFlag = Boolean.TRUE;
							showComponentsToUser = Boolean.FALSE;

							logger.info("Else Community Location does'nt Match User Registered Location :-  CommunityMapped Location {} user Location {}"
									,communityDetails.getLocationMappedCommunity(), userLocationDetails.getLocationDetails());
							return customizedComponentList(getRoleDetailsRequest, masterCommunityRole,locationMappedCommunityFlag,showComponentsToUser);
						}
					}
					else {
						locationMappedCommunityFlag = Boolean.TRUE;
						showComponentsToUser = Boolean.FALSE;
						logger.info(" Community District does'nt Match UserLocation :-  CommunityMapped Location {} locationDetails {} user Location {} RequestLat,Long {}"
								,communityDetails.getLocationMappedCommunity() ,userLocationDetails.getLocationDetails(), userLocationDetails.getLocationDetails(),
								getRoleDetailsRequest.getLatitude()+","+getRoleDetailsRequest.getLongitude());
						return customizedComponentList(getRoleDetailsRequest, masterCommunityRole,locationMappedCommunityFlag,showComponentsToUser);
					}
				}

				logger.info("CommunityMapped Location {} RequestLat,Long {}",communityDetails.getLocationMappedCommunity(),
						getRoleDetailsRequest.getLatitude()+","+getRoleDetailsRequest.getLongitude());
				return customizedComponentList(getRoleDetailsRequest, masterCommunityRole,locationMappedCommunityFlag,showComponentsToUser);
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

	

	public GetRoleDetailsResponse customizedComponentList(GetRoleDetailsRequest getRoleDetailsRequest,MasterCommunityRole masterCommunityRole,Boolean flag,Boolean showComponentsToUser) {
		/*if(masterCommunityRole.getComponentList().getDashboardSections() != null) 
				masterCommunityRole.getComponentList().setDashboardSections(componentHirearchy(getRoleDetailsRequest.getComponentId(),masterCommunityRole.getComponentList().getDashboardSections()));
		*/
		if(masterCommunityRole.getComponentList().getDashboardSections() != null) 
			masterCommunityRole.getComponentList().setDashboardSections(null);
		
		if(masterCommunityRole.getComponentList().getMobileSections() != null) {
			if(!flag) {
				masterCommunityRole.getComponentList().setMobileSections(masterCommunityRole.getComponentList().getMobileSections());
			}
			else {
				if(!showComponentsToUser) {
					List<ComponentVariables> mobileComponentVariablesList = new ArrayList<>();
					for(ComponentVariables componentVariablesData : masterCommunityRole.getComponentList().getMobileSections()) {
						if(!componentVariablesData.getLabel().equalsIgnoreCase("Get Involved")) {
							mobileComponentVariablesList.add(componentVariablesData);
						}
					}
					masterCommunityRole.getComponentList().setMobileSections(mobileComponentVariablesList);
					masterCommunityRole.getComponentList().setMobileSections(masterCommunityRole.getComponentList().getMobileSections());	
				}
				else {
					masterCommunityRole.getComponentList().setMobileSections(masterCommunityRole.getComponentList().getMobileSections());
				}
				
			}
		}
				
	
			return new GetRoleDetailsResponse(masterCommunityRole.getId(),
					masterCommunityRole.getCommunityId(),masterCommunityRole.getRoleName(),
					masterCommunityRole.getMasterRoleType(),masterCommunityRole.getComponentList(),null,null,masterCommunityRole.getAdminRegRole(),masterCommunityRole.getLevelBased(),
					masterCommunityRole.getApplicantRegistrationRole());
	}


	@Override
	public String updateComponent(UpdateComponentRequest updateComponentRequest, UserDTO userDTO) {
		
		logger.info("RoleAuthorityServiceImpl - Inside updateComponent method");
		try {
			if(updateComponentRequest.getCommunityId() != null) {
				
				Optional<Community> community = communityRepository.findById(updateComponentRequest.getCommunityId());
				Community community1 = community.get();
				
				community1.setEnableTwofactorAuthentcation(updateComponentRequest.getEnableTwoFactorAuthentication());
				
				community1.setLoginPinResetTime(updateComponentRequest.getLoginPinResetTime());
				
				community1.setOtpBySMS(updateComponentRequest.getAuthenticationBySMS());
				
				//community1.setCommunityPin(updateComponentRequest.getCommunityPin());
				communityService.save(community1);
				
				
				
			}
			
		
		if(updateComponentRequest.getSection() != null && updateComponentRequest.getComponentId() != null) {
			
			MasterCommunityComponent communityComponent = componentRepository.findByCommunityId(updateComponentRequest.getCommunityId());
			
			if (communityComponent != null && communityComponent.getComponentList() != null) {

				communityComponent.setComponentList(findComponentIdBasedOnList(updateComponentRequest, communityComponent.getComponentList()));
				
				for(ComponentVariables  componentVariables : communityComponent.getComponentList().getMobileSections()) {
					if(componentVariables.getChilds() != null) {
						for(ComponentVariables componentVariables1 : componentVariables.getChilds()) {
							if(componentVariables1.getComponentId() == updateComponentRequest.getComponentId()) {
								componentVariables1.setEnableTwoFactorAuthentication(updateComponentRequest.getEnableTwoFactorAuthentication());
								componentVariables1.setLoginPinResetTime((updateComponentRequest.getLoginPinResetTime()));
							}
						}
					}
					
				}
				componentRepository.save(communityComponent);

				List<MasterCommunityRole> masterCommunityRoleList = masterCommunityRoleRepository.findByCommunityId(updateComponentRequest.getCommunityId());

				for (MasterCommunityRole masterCommunityRole : masterCommunityRoleList) {

					if (masterCommunityRole.getComponentList() != null) {

						masterCommunityRole.setComponentList(findComponentIdBasedOnList(updateComponentRequest,masterCommunityRole.getComponentList()));
						
						masterCommunityRoleRepository.save(masterCommunityRole);
					}
				}

				return DashboardMessages.MSG_DASHBOARD_COMPONENT_UPDATE;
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

	@Override
	public String deleteComponent(DeleteComponentRequest deleteComponentRequest, UserDTO userDTO) {
		
		logger.info("RoleAuthorityServiceImpl - Inside deleteComponent method");

		try {
		
		if(deleteComponentRequest.getSection() != null && deleteComponentRequest.getComponentId() != null) {
			
			MasterCommunityComponent communityComponent = componentRepository.findByCommunityId(deleteComponentRequest.getCommunityId());
			
			if (communityComponent != null && communityComponent.getComponentList() != null) {

				communityComponent.setComponentList(deleteComponentBasedOnId(deleteComponentRequest, communityComponent.getComponentList()));

				componentRepository.save(communityComponent);

				List<MasterCommunityRole> masterCommunityRoleList = masterCommunityRoleRepository.findByCommunityId(deleteComponentRequest.getCommunityId());

				for (MasterCommunityRole masterCommunityRole : masterCommunityRoleList) {

					if (masterCommunityRole.getComponentList() != null) {

						masterCommunityRole.setComponentList(deleteComponentBasedOnId(deleteComponentRequest,masterCommunityRole.getComponentList()));
						
						masterCommunityRoleRepository.save(masterCommunityRole);
					}
				}

				return DashboardMessages.MSG_DASHBOARD_COMPONENT_DELETE;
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

	@Override
	public String addComponent(AddRoleComponentRequest addRoleComponentRequest, UserDTO userDTO) {
		
		logger.info("RoleAuthorityServiceImpl - Inside addComponent method");

		try {
		
		if(addRoleComponentRequest.getSection() != null && addRoleComponentRequest.getParentComponentId() != null) {
			
			MasterCommunityComponent communityComponent = componentRepository.findByCommunityId(addRoleComponentRequest.getCommunityId());

			Long componentId = SequenceGenerator.generateSequence(ComponentVariables.SEQUENCE_NAME);

			if (communityComponent != null && communityComponent.getComponentList() != null) {

				communityComponent.setComponentList(addComponentBasedOnId(componentId, addRoleComponentRequest, communityComponent.getComponentList()));

				componentRepository.save(communityComponent);

				List<MasterCommunityRole> masterCommunityRoleList = masterCommunityRoleRepository.findByCommunityId(addRoleComponentRequest.getCommunityId());

				for (MasterCommunityRole masterCommunityRole : masterCommunityRoleList) {

					if (masterCommunityRole.getComponentList() != null) {

						masterCommunityRole.setComponentList(addComponentBasedOnId(componentId, addRoleComponentRequest,masterCommunityRole.getComponentList()));
						
						masterCommunityRoleRepository.save(masterCommunityRole);
					}
				}

				return DashboardMessages.MSG_DASHBOARD_COMPONENT_ADD;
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

	
	@Override
	public String changeComponentSequence(ChangeComponentSequenceRequest changeComponentSequenceRequest,
			UserDTO userDTO) {

		logger.info("RoleAuthorityServiceImpl - Inside changeComponentSequence method");
		try {

			if (changeComponentSequenceRequest.getSection() != null
					&& changeComponentSequenceRequest.getParentComponentId() != null) {

				MasterCommunityComponent communityComponent = componentRepository
						.findByCommunityId(changeComponentSequenceRequest.getCommunityId());

				if (communityComponent != null && communityComponent.getComponentList() != null) {

					communityComponent.setComponentList(changeSequenceBasedOnComponentId(changeComponentSequenceRequest,
							communityComponent.getComponentList()));

					componentRepository.save(communityComponent);

					List<MasterCommunityRole> masterCommunityRoleList = masterCommunityRoleRepository
							.findByCommunityId(changeComponentSequenceRequest.getCommunityId());

					for (MasterCommunityRole masterCommunityRole : masterCommunityRoleList) {

						if (masterCommunityRole.getComponentList() != null) {

							masterCommunityRole.setComponentList(changeSequenceBasedOnComponentId(
									changeComponentSequenceRequest, masterCommunityRole.getComponentList()));

							masterCommunityRoleRepository.save(masterCommunityRole);
						}
					}

					return DashboardMessages.MSG_DASHBOARD_COMPONENT_SEQUENCE_CHANGE;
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
	
	private ComponentList addComponentBasedOnId(Long componentId, AddRoleComponentRequest addRoleComponentRequest,
			ComponentList componentList) {

		List<ComponentVariables> componentVariableList = new ArrayList<ComponentVariables>();
		
		if(addRoleComponentRequest.getSection().equalsIgnoreCase("mobileSections")) 
			componentVariableList = componentList.getMobileSections();
		else if(addRoleComponentRequest.getSection().equalsIgnoreCase("dashboardSections")) 
			componentVariableList = componentList.getDashboardSections();

		hirearchyManagementForAddition(componentId, addRoleComponentRequest, componentVariableList);
		
		return componentList;
	}

	private void hirearchyManagementForAddition(Long componentId, AddRoleComponentRequest addRoleComponentRequest,
			List<ComponentVariables> componentVariableList) {

		ComponentVariables addComponent = new ComponentVariables();
		List<ComponentVariables> newComponentVariableList = new ArrayList<ComponentVariables>();

		for (int i = 0; i < componentVariableList.size(); i++) {

			if(addRoleComponentRequest.getParentComponentId().intValue() == 0) {

				addComponent = addComponentDetails(addRoleComponentRequest, componentId);

				componentVariableList.add(addComponent);
				
				break;
				
			}else if (addRoleComponentRequest.getParentComponentId().intValue() == componentVariableList.get(i)
					.getComponentId().intValue()) {

				addComponent = addComponentDetails(addRoleComponentRequest, componentId);

				if (componentVariableList.get(i).getChilds() != null) {
					componentVariableList.get(i).getChilds().add(addComponent);
					break;
				}else {
					newComponentVariableList.add(addComponent);
					componentVariableList.get(i).setChilds(newComponentVariableList);
					break;
				}
				

			} else if (componentVariableList.get(i).getChilds() != null) {

				for (int j = 0; j < componentVariableList.get(i).getChilds().size(); j++) {

					if (addRoleComponentRequest.getParentComponentId().intValue() == componentVariableList.get(i)
							.getChilds().get(j).getComponentId().intValue()) {

						addComponent = addComponentDetails(addRoleComponentRequest, componentId);

						if (componentVariableList.get(i).getChilds().get(j).getChilds() != null) {
							componentVariableList.get(i).getChilds().get(j).getChilds().add(addComponent);
							break;
						}else {
							newComponentVariableList.add(addComponent);
							componentVariableList.get(i).getChilds().get(j).setChilds(newComponentVariableList);
							break;
						}
					} else {

						if (componentVariableList.get(i).getChilds().get(j).getChilds() != null)
							hirearchyManagementForAddition(componentId, addRoleComponentRequest,
									componentVariableList.get(i).getChilds().get(j).getChilds());

					}
				}
			}
		}
	}

	private ComponentVariables addComponentDetails(AddRoleComponentRequest addRoleComponentRequest, Long componentId) {
		
		ComponentVariables newComponent = new ComponentVariables(componentId, addRoleComponentRequest.getName(),
				addRoleComponentRequest.getDescription() != null ? addRoleComponentRequest.getDescription() : null,
				addRoleComponentRequest.getBackgroundImage() != null ? addRoleComponentRequest.getBackgroundImage()
						: null,
				addRoleComponentRequest.getName(), addRoleComponentRequest.getPath(),
				addRoleComponentRequest.getComponentType(), addRoleComponentRequest.getComponentStyle(),
				addRoleComponentRequest.getVisible(),
				addRoleComponentRequest.getIcon() != null ? addRoleComponentRequest.getIcon() : null,
				addRoleComponentRequest.getClassName() != null ? addRoleComponentRequest.getClassName() : null,
				addRoleComponentRequest.getIconColor() != null ? addRoleComponentRequest.getIconColor() : null,
				addRoleComponentRequest.getLayout() != null ? addRoleComponentRequest.getLayout() : null,
				addRoleComponentRequest.getPlayStoreLink() != null ? addRoleComponentRequest.getPlayStoreLink() : null,
				addRoleComponentRequest.getAppStoreLink() != null ? addRoleComponentRequest.getAppStoreLink() : null,
				Boolean.TRUE,addRoleComponentRequest.getVisibleForBot());

		addiingNameToTranslations(addRoleComponentRequest);
		
		return newComponent;
	}

	private void addiingNameToTranslations(AddRoleComponentRequest addRoleComponentRequest) {
		String translationType = null;

		if(addRoleComponentRequest.getSection().equalsIgnoreCase("mobileSections")) 
			translationType = "Mobile";
		else if(addRoleComponentRequest.getSection().equalsIgnoreCase("dashboardSections")) 
			translationType = "Dashboard";
		
		Translations translations = translationsRepository.findByCommunityIdAndLanguageIdAndLabelType(addRoleComponentRequest.getCommunityId(), 
				1,translationType);
		
		
		if (translations != null && translations.getLabel() != null) {

			Map<String, String> labelMap = translations.getLabel();

			if (!labelMap.containsKey(addRoleComponentRequest.getName())) {
				labelMap.put(addRoleComponentRequest.getName(),addRoleComponentRequest.getName());
				translations.setLabel(labelMap);
				translations.setLabelType(translationType);
			}

			redisKeyUtils.delete(RedisKeyUtils.TRANSLATIONS_KEY,translations.getCommunityId());
			translationsRepository.save(translations);

		}
	}

	private ComponentList findComponentIdBasedOnList(UpdateComponentRequest updateComponentRequest, ComponentList componentList) {

		List<ComponentVariables> componentVariableList = new ArrayList<ComponentVariables>();
		
		if(updateComponentRequest.getSection().equalsIgnoreCase("mobileSections")) 
			componentVariableList = componentList.getMobileSections();
		else if(updateComponentRequest.getSection().equalsIgnoreCase("dashboardSections")) 
			componentVariableList = componentList.getDashboardSections();

		hirearchyManagement(updateComponentRequest, componentVariableList);
		
		return componentList;
	}

	private void hirearchyManagement(UpdateComponentRequest updateComponentRequest,
			List<ComponentVariables> componentVariableList) {
		for(int i = 0; i < componentVariableList.size(); i++) {

				
				if (updateComponentRequest.getComponentId().intValue() == componentVariableList.get(i).getComponentId().intValue()) {
					ComponentVariables componentVariable = updateComponentDetails(updateComponentRequest, componentVariableList.get(i));
					componentVariableList.set(i, componentVariable);
					break;
				}else if(componentVariableList.get(i).getChilds() != null) {
					
					for (int j = 0; j < componentVariableList.get(i).getChilds().size(); j++) {

						if (updateComponentRequest.getComponentId().intValue() == componentVariableList.get(i).getChilds().get(j).getComponentId().intValue()) {
							ComponentVariables updatedChildComponent = updateComponentDetails(updateComponentRequest, componentVariableList.get(i).getChilds().get(j));
							componentVariableList.get(i).getChilds().set(j, updatedChildComponent);
							break;
					}else {
						if(componentVariableList.get(i).getChilds().get(j).getChilds() != null)
							hirearchyManagement(updateComponentRequest, componentVariableList.get(i).getChilds().get(j).getChilds());
					}
					}
			}
		}
	}

	private ComponentVariables updateComponentDetails(UpdateComponentRequest updateComponentRequest, ComponentVariables childComponent) {
		
		if (updateComponentRequest.getBackgroundImage() != null)
			childComponent.setBackgroundImage(updateComponentRequest.getBackgroundImage());
		
		if (updateComponentRequest.getIcon() != null)
			childComponent.setIcon(updateComponentRequest.getIcon());
		
		if (updateComponentRequest.getVisible() != null)
			childComponent.setVisible(updateComponentRequest.getVisible());
		
		if (updateComponentRequest.getLayout() != null)
			childComponent.setLayout(updateComponentRequest.getLayout());
		
		if (updateComponentRequest.getName() != null)
			childComponent.setName(updateComponentRequest.getName());
		
		if(updateComponentRequest.getDescription() != null)
			childComponent.setDescription(updateComponentRequest.getDescription());
		
		if(updateComponentRequest.getIconColor() != null)
			childComponent.setIconColor(updateComponentRequest.getIconColor());
		
		if(updateComponentRequest.getClassName() != null)
			childComponent.setClassName(updateComponentRequest.getClassName());
		
		if(updateComponentRequest.getPlayStoreLink() != null)
			childComponent.setPlayStoreLink(updateComponentRequest.getPlayStoreLink());
		
		if(updateComponentRequest.getAppStoreLink() != null)
			childComponent.setAppStoreLink(updateComponentRequest.getAppStoreLink());
		
		if (updateComponentRequest.getVisibleForBot() != null)
			childComponent.setVisibleForBot(updateComponentRequest.getVisibleForBot());
		
		if(updateComponentRequest.getInfographics()!=null)
			childComponent.setInfographics(updateComponentRequest.getInfographics());
		
		return childComponent;
	}

	

	private ComponentList deleteComponentBasedOnId(DeleteComponentRequest deleteComponentRequest,
			ComponentList componentList) {
		
		List<ComponentVariables> componentVariableList = new ArrayList<ComponentVariables>();
		
		if(deleteComponentRequest.getSection().equalsIgnoreCase("mobileSections")) 
			componentVariableList = componentList.getMobileSections();
		else if(deleteComponentRequest.getSection().equalsIgnoreCase("dashboardSections")) 
			componentVariableList = componentList.getDashboardSections();

		hirearchyManagementForDelete(deleteComponentRequest, componentVariableList);
		
		return componentList;
	}

	private void hirearchyManagementForDelete(DeleteComponentRequest deleteComponentRequest,
			List<ComponentVariables> componentVariableList) {

		for (int i = 0; i < componentVariableList.size(); i++) {

			if (deleteComponentRequest.getComponentId().intValue() == componentVariableList.get(i).getComponentId()
					.intValue()) {
				componentVariableList.remove(i);
				break;
			} else if (componentVariableList.get(i).getChilds() != null) {

				for (int j = 0; j < componentVariableList.get(i).getChilds().size(); j++) {

					if (deleteComponentRequest.getComponentId().intValue() == componentVariableList.get(i).getChilds()
							.get(j).getComponentId().intValue()) {
						
						componentVariableList.get(i).getChilds().remove(j);
						break;
					} else {
						if (componentVariableList.get(i).getChilds().get(j).getChilds() != null)
							hirearchyManagementForDelete(deleteComponentRequest,
									componentVariableList.get(i).getChilds().get(j).getChilds());
					}
				}
			}
		}
	}

	
	@SuppressWarnings("unused")
	private List<ComponentVariables> componentHirearchy(Long componentId, List<ComponentVariables> componentVariables) {
		
		List<ComponentVariables> parentComponentList = new ArrayList<ComponentVariables>();
		List<ComponentVariables> childComponentList = new ArrayList<ComponentVariables>();
		
		for (ComponentVariables parentVariable : componentVariables) {
				childComponentList = new ArrayList<ComponentVariables>();

				if (Objects.nonNull(parentVariable.getChilds())) {

					for (ComponentVariables childVariables : parentVariable.getChilds()) {
						childVariables.setChilds(null);
						childComponentList.add(childVariables);
					}
				}
				parentVariable.setChilds(childComponentList);
				parentComponentList.add(parentVariable);

			}
		return parentComponentList; 
		
	}


	private ComponentList changeSequenceBasedOnComponentId(
			ChangeComponentSequenceRequest changeComponentSequenceRequest, ComponentList componentList) {

		List<ComponentVariables> componentVariableList = new ArrayList<ComponentVariables>();
		
		if(changeComponentSequenceRequest.getSection().equalsIgnoreCase("mobileSections")) 
			componentVariableList = componentList.getMobileSections();
		else if(changeComponentSequenceRequest.getSection().equalsIgnoreCase("dashboardSections")) 
			componentVariableList = componentList.getDashboardSections();

		hirearchyManagementForSequenceChange(changeComponentSequenceRequest, componentVariableList);
		
		return componentList;
	}

	private void hirearchyManagementForSequenceChange(ChangeComponentSequenceRequest changeComponentSequenceRequest,
			List<ComponentVariables> componentVariableList) {

		if(changeComponentSequenceRequest.getParentComponentId().intValue() == 0) {

			
			componentVariableList.sort(Comparator.comparingLong(child -> {
		        int index = changeComponentSequenceRequest.getChildComponentIdList().indexOf(child.getComponentId());
		        return index == -1 ? Integer.MAX_VALUE : index;
		    }));
		}else {
		for (int i = 0; i < componentVariableList.size(); i++) {
			

			if (changeComponentSequenceRequest.getParentComponentId().intValue() == componentVariableList.get(i)
					.getComponentId().intValue()) {

				componentVariableList.get(i).setChilds(changeComponentSequenceById(changeComponentSequenceRequest.getChildComponentIdList(),componentVariableList.get(i).getChilds()));

				break;

			} else if (componentVariableList.get(i).getChilds() != null) {

				for (int j = 0; j < componentVariableList.get(i).getChilds().size(); j++) {

					if (changeComponentSequenceRequest.getParentComponentId().intValue() == componentVariableList.get(i)
							.getChilds().get(j).getComponentId().intValue()) {

						componentVariableList.get(i).getChilds().get(j).setChilds(changeComponentSequenceById(changeComponentSequenceRequest.getChildComponentIdList(),componentVariableList.get(i).getChilds()));
					
						break;

					} else {

						if (componentVariableList.get(i).getChilds().get(j).getChilds() != null)
							hirearchyManagementForSequenceChange(changeComponentSequenceRequest,
									componentVariableList.get(i).getChilds().get(j).getChilds());

					}
				}
			}
		}
	}
	}

	private List<ComponentVariables> changeComponentSequenceById(List<Long> childComponentIdList,
			List<ComponentVariables> childs) {

		List<ComponentVariables> newComponentVariableList = new ArrayList<ComponentVariables>();
		for (Long componentId : childComponentIdList) {

			
			for (ComponentVariables component : childs) {

				if (component.getComponentId().intValue() == componentId.intValue()) {
					
					newComponentVariableList.add(component);
					break;

				}

			}
		}
		return newComponentVariableList;
	}
	
	public CmsRoleSpecificFilters setCmsRoleSpecificFiltersData(Long roleId, String communityId) {
		
		CmsRoleSpecificFilters cmsRoleSpecificFilters = new CmsRoleSpecificFilters();
		RoleSpecificContent roleSpecificContent = roleSpecificContentRepository.findByRoleIdAndCommunityId(roleId, communityId);
		
		if(roleSpecificContent!=null && roleSpecificContent.getCmsRoleSpecificFilters() != null) {
			cmsRoleSpecificFilters = roleSpecificContent.getCmsRoleSpecificFilters();
		}
		
		return cmsRoleSpecificFilters;
	}
	
	
public GlobalFilters setRoleSpecificFiltersData(Long roleId, String communityId) {
		
		GlobalFilters roleSpecificFilters = new GlobalFilters();
		
		RoleSpecificContent roleSpecificContent = roleSpecificContentRepository.findByRoleIdAndCommunityId(roleId, communityId);
		
		if(roleSpecificContent!=null && roleSpecificContent.getRoleSpecificFilters() != null) {
			roleSpecificFilters = roleSpecificContent.getRoleSpecificFilters();
		}
		
		return roleSpecificFilters;
		
	}
	
	private List<String> getDistrictDataUsingCurrentProvinceLatLong(LocationDetails locationDetails,JSONArray locationMappedCommunityList) {
		List<String> districtList = new ArrayList<>();
		try {
			if((locationMappedCommunityList != null && locationMappedCommunityList.size()>0) && locationDetails != null) {
				for(int d=0;d<locationMappedCommunityList.size();d++) {
					if(locationMappedCommunityList.getJSONObject(d).getString("country").equalsIgnoreCase(locationDetails.getCountry())) {
						if(Objects.nonNull(locationMappedCommunityList.getJSONObject(d).getJSONObject("province")) && locationMappedCommunityList.getJSONObject(d).getJSONObject("province").size()>0) {
							Iterator<String> keys = locationMappedCommunityList.getJSONObject(d).getJSONObject("province").keys();
							while(keys.hasNext()) {
							    if(keys.next().equalsIgnoreCase(locationDetails.getProvince())) {
							    	JSONArray districtData = getIgnoreCase(locationMappedCommunityList.getJSONObject(d).getJSONObject("province"),locationDetails.getProvince());
							    	if(Objects.nonNull(districtData) && districtData.size()>0) {
							    		for(int v=0;v<districtData.size();v++) {
							    			//if(locationDetails.getDistrict().equalsIgnoreCase(districtData.getString(v))) {
							    				districtList.add(districtData.getString(v));						    			
							    			//}
							    		}
							    	}
							   }
							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return districtList;
	}

	public JSONArray getIgnoreCase(JSONObject jobj, String key) {

	    Iterator<String> iter = jobj.keySet().iterator();
	    while (iter.hasNext()) {
	        String key1 = iter.next();
	        if (key1.equalsIgnoreCase(key)) {
	            return jobj.getJSONArray(key1);
	        }
	    }

	    return null;

	}

	@Override
	public GetAdminRegRolesResponse getAdminRegistrationRoles(GetAdminRegRolesRequest getAdminRegRolesRequest,
			UserDTO userDTO) {

		long start = System.currentTimeMillis();

		try {

			Query query = new Query();

			query.addCriteria(Criteria.where("communityId").is(getAdminRegRolesRequest.getCommunityId()));

			if (Boolean.TRUE.equals(getAdminRegRolesRequest.getLevelBased())) {
				query.addCriteria(Criteria.where("levelBased").is(true));
			} else {
				query.addCriteria(Criteria.where("adminRegRole").is(true));
			}

			// Fetch only required fields
			query.fields().include("id").include("roleName");

			List<MasterCommunityRole> rolesList = mongoTemplate.find(query, MasterCommunityRole.class);

			Map<Long, String> adminRegRoles = new LinkedHashMap<>(rolesList.size());

			for (MasterCommunityRole role : rolesList) {
				adminRegRoles.put(role.getId(), role.getRoleName());
			}

			GetAdminRegRolesResponse response = new GetAdminRegRolesResponse();

			response.setAdminRegRoles(adminRegRoles);

			long total = System.currentTimeMillis() - start;

			logger.info("getAdminRegistrationRoles completed in {} ms, records={}", total, rolesList.size());

			return response;

		} catch (Exception e) {
			logger.error("Error in getAdminRegistrationRoles", e);
			throw new InternalServerException();
		}
	}
	
	
	
}

