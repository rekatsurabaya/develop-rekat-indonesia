package com.dure.imonitor.master.service.impl;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.community.dto.MasterLanguageDTO;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.model.MasterDataSet;
import com.dure.imonitor.community.model.MasterLanguage;
import com.dure.imonitor.community.model.ServerConfiguration;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.repos.MasterDataSetRepository;
import com.dure.imonitor.community.repos.MasterLanguageRepository;
import com.dure.imonitor.community.repos.ServerConfigurationRepo;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.config.FileToByteArray;
import com.dure.imonitor.core.config.PermissionConfig;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.constants.MongoDBUtils;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.ResponseUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.repos.ServiceDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.ServiceQuestionsRepository;
import com.dure.imonitor.getinvolved.response.GetServiceByCommunityIdResponse;
import com.dure.imonitor.master.dto.MasterCaseStatusDTO;
import com.dure.imonitor.master.dto.MasterCategoryDTO;
import com.dure.imonitor.master.dto.MasterChannelTypeDTO;
import com.dure.imonitor.master.dto.MasterCommunityTypeDTO;
import com.dure.imonitor.master.dto.MasterConfiguarationTimeDTO;
import com.dure.imonitor.master.dto.MasterContentTypeDTO;
import com.dure.imonitor.master.dto.MasterCountryCommunityWiseDTO;
import com.dure.imonitor.master.dto.MasterDistrictCommunityWiseDTO;
import com.dure.imonitor.master.dto.MasterPageDTO;
import com.dure.imonitor.master.dto.MasterProviderDTO;
import com.dure.imonitor.master.dto.MasterProvinceCommunityWiseDTO;
import com.dure.imonitor.master.dto.MasterRoleTypeDTO;
import com.dure.imonitor.master.dto.MasterSupportDTO;
import com.dure.imonitor.master.dto.MasterTemplateDTO;
import com.dure.imonitor.master.dto.MasterTimeZoneDTO;
import com.dure.imonitor.master.model.CategoryType;
import com.dure.imonitor.master.model.CountryISOMapping;
import com.dure.imonitor.master.model.MasterCaseStatus;
import com.dure.imonitor.master.model.MasterCategory;
import com.dure.imonitor.master.model.MasterChannelType;
import com.dure.imonitor.master.model.MasterCommunityType;
import com.dure.imonitor.master.model.MasterConfigurationTime;
import com.dure.imonitor.master.model.MasterContentType;
import com.dure.imonitor.master.model.MasterCountry;
import com.dure.imonitor.master.model.MasterCountryCommunitywise;
import com.dure.imonitor.master.model.MasterDistrict;
import com.dure.imonitor.master.model.MasterDistrictCommunitywise;
import com.dure.imonitor.master.model.MasterFacilitySurveyLinking;
import com.dure.imonitor.master.model.MasterOrganization;
import com.dure.imonitor.master.model.MasterPage;
import com.dure.imonitor.master.model.MasterPages;
import com.dure.imonitor.master.model.MasterProgram;
import com.dure.imonitor.master.model.MasterProvider;
import com.dure.imonitor.master.model.MasterProvince;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.master.model.MasterRoleType;
import com.dure.imonitor.master.model.MasterSupport;
import com.dure.imonitor.master.model.MasterTemplate;
import com.dure.imonitor.master.model.MasterTimeZone;
import com.dure.imonitor.master.model.MasterTriggerWordsForBot;
import com.dure.imonitor.master.model.MasterViewType;
import com.dure.imonitor.master.model.ProvinceISOMapping;
import com.dure.imonitor.master.pojo.ChartName;
import com.dure.imonitor.master.pojo.Section;
import com.dure.imonitor.master.repos.CountryISOMappingRepository;
import com.dure.imonitor.master.repos.MasterCaseStatusRepository;
import com.dure.imonitor.master.repos.MasterCategoryRepository;
import com.dure.imonitor.master.repos.MasterChannelTypeRepository;
import com.dure.imonitor.master.repos.MasterCommunityTypeRepository;
import com.dure.imonitor.master.repos.MasterConfigurationTimeRepository;
import com.dure.imonitor.master.repos.MasterContentTypeRepository;
import com.dure.imonitor.master.repos.MasterCountryCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterCountryRepository;
import com.dure.imonitor.master.repos.MasterDistrictCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterDistrictRepo;
import com.dure.imonitor.master.repos.MasterFacilitySurveyLinkingRepository;
import com.dure.imonitor.master.repos.MasterOrganizationRepository;
import com.dure.imonitor.master.repos.MasterPageRepository;
import com.dure.imonitor.master.repos.MasterPagesRepository;
import com.dure.imonitor.master.repos.MasterProgramRepository;
import com.dure.imonitor.master.repos.MasterProviderRepository;
import com.dure.imonitor.master.repos.MasterProvinceCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterProvinceRepository;
import com.dure.imonitor.master.repos.MasterRoleTypeRepository;
import com.dure.imonitor.master.repos.MasterSupportRepository;
import com.dure.imonitor.master.repos.MasterTemplateRepository;
import com.dure.imonitor.master.repos.MasterTimeZoneRepository;
import com.dure.imonitor.master.repos.MasterTriggerWordsForBotRepository;
import com.dure.imonitor.master.repos.MasterViewTypeRepository;
import com.dure.imonitor.master.repos.ProvinceISOMappingRepository;
import com.dure.imonitor.master.request.AddMasterCountryRequest;
import com.dure.imonitor.master.request.AddMasterDistrictRequest;
import com.dure.imonitor.master.request.AddMasterFacilitySurveyMappingRequest;
import com.dure.imonitor.master.request.AddMasterISOCountryMappingRequest;
import com.dure.imonitor.master.request.AddMasterLanguageRequest;
import com.dure.imonitor.master.request.AddMasterPagesRequest;
import com.dure.imonitor.master.request.AddMasterProgramRequest;
import com.dure.imonitor.master.request.AddMasterProvinceRequest;
import com.dure.imonitor.master.request.AddOrganizationForCommunityRequest;
import com.dure.imonitor.master.request.CheckServiceBasedOnRegistration;
import com.dure.imonitor.master.request.GetCategoryTypeRequest;
import com.dure.imonitor.master.request.GetMasterFacilitySurveyMappingtRequest;
import com.dure.imonitor.master.request.GetMasterISOCountryListRequest;
import com.dure.imonitor.master.request.GetMasterISOProvinceListRequest;
import com.dure.imonitor.master.request.GetMasterLocationDataUsingCommunityIdRequest;
import com.dure.imonitor.master.request.GetOrganizationForCommunityRequest;
import com.dure.imonitor.master.request.GetProgarmFirebaseCounterRequest;
import com.dure.imonitor.master.request.GetTopUsersWithPointsRequest;
import com.dure.imonitor.master.request.MasterCountryCommunitywiseRequest;
import com.dure.imonitor.master.request.MasterDistrictCommunitywiseRequest;
import com.dure.imonitor.master.request.MasterDistrictrequest;
import com.dure.imonitor.master.request.MasterLocationDataByCountryIdRequest;
import com.dure.imonitor.master.request.MasterProvinceCommunitywiseRequest;
import com.dure.imonitor.master.request.MasterProvincerequest;
import com.dure.imonitor.master.request.UpdateMasterLanguageRequest;
import com.dure.imonitor.master.request.UpdateOrganizationForCommunityRequest;
import com.dure.imonitor.master.request.UpdateProgramForCommunityRequest;
import com.dure.imonitor.master.response.GetLangAndMstCommunityTypeList;
import com.dure.imonitor.master.response.GetMasterCaseStatusList;
import com.dure.imonitor.master.response.GetMasterCommunityTypeList;
import com.dure.imonitor.master.response.GetMasterContentTypeList;
import com.dure.imonitor.master.response.GetMasterViewTypeList;
import com.dure.imonitor.master.response.GetOrganizationForCommunityResponse;
import com.dure.imonitor.master.response.GetUserDataFromFirebaseResponse;
import com.dure.imonitor.master.response.MasterPagesListResponse;
import com.dure.imonitor.master.response.ServiceBasedOnRegistrationResponse;
import com.dure.imonitor.master.response.UserRewardsExcelGenerationResponse;
import com.dure.imonitor.master.service.MasterDataService;
import com.dure.imonitor.rasabot.dto.BotDatabaseDetailsDTO;
import com.dure.imonitor.rasabot.model.BotDatabaseDetails;
import com.dure.imonitor.rasabot.repos.BotDatabaseDetailsRepository;
import com.dure.imonitor.rasabot.request.GetBotDatabaseDetailsRequest;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.repos.RoleSpecificContentRepository;
import com.dure.imonitor.user.request.GetUserDatafromFirebaseRequest;
import com.dure.imonitor.user.request.UserRewardExcelGenerationRequest;
import com.dure.imonitor.user.service.impl.RoleAuthorityServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import jakarta.transaction.Transactional;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
@Transactional
public class MasterDataServiceImpl implements MasterDataService {

	private static final Logger logger = LogManager.getLogger(MasterDataServiceImpl.class);
	@Autowired
	MongoTemplate mp;
	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	MasterContentTypeRepository masterContentTypeRepoistory;

	@Autowired
	MasterCaseStatusRepository masterCaseStatusRepository;

	@Autowired
	MasterCommunityTypeRepository masterCommunityTypeRepoistory;

	@Autowired
	private MasterLanguageRepository masterLanguageRepository;

	@Autowired
	MasterTemplateRepository masterTemplateRepository;

	@Autowired
	MasterRoleTypeRepository masterRoleTypeRepository;

	@Autowired
	MasterChannelTypeRepository masterChannelTypeRepository;

	@Autowired
	MasterConfigurationTimeRepository masterConfigurationTimeRepository;

	@Autowired
	MasterViewTypeRepository masterViewTypeRepository;

	@Autowired
	MasterTriggerWordsForBotRepository masterTriggerWordsForBotRepository;

	@Autowired
	MasterServiceRepository masterServiceRepository;

	@Autowired
	ServiceQuestionsRepository serviceQuestionRepository;
	@Autowired
	ServiceDependentQuestionsRepository serviceDependentQuestionsRepository;

	@Autowired
	MasterSupportRepository masterSupportRepository;

	@Autowired
	MasterCategoryRepository masterCategoryRepository;

	@Autowired
	MasterDataSetRepository masterDataSetRepository;

	@Autowired
	BotDatabaseDetailsRepository botDatabaseDetailsRepository;

	@Autowired
	MasterTimeZoneRepository masterTimeZoneRepository;

	@Autowired
	MasterPageRepository masterPageRepository;

	@Autowired
	MasterProviderRepository masterProviderRepository;

	@Autowired
	MasterProgramRepository masterProgramRepository;

	@Autowired
	MasterPagesRepository masterPagesRepository;

	@Autowired
	CountryISOMappingRepository countryISOMappingRepository;
	@Autowired
	ProvinceISOMappingRepository provinceISOMappingRepository;

	@Autowired
	MasterFacilitySurveyLinkingRepository masterFacilitySurveyLinkingRepository;
	@Autowired
	MasterCountryRepository masterCountryRepo;
	@Autowired
	MasterProvinceRepository masterProvinceRepository;
	@Autowired
	MasterDistrictRepo masterDistrictRepo;
	@Autowired
	MasterCountryCommunitywiseRepository masterCountryCommunitywiseRepo;
	@Autowired
	MasterProvinceCommunitywiseRepository masterProvinceCommunitywiseRepo;
	@Autowired
	MasterDistrictCommunitywiseRepository masterDistrictCommunitywiseRepo;
	

	@Autowired
	MongoTemplate mongoTemplate;

	@Autowired
	MasterOrganizationRepository masterOrganizationRepository;

	@Autowired
	ServerConfigurationRepo serverconfigurationRepo;
	
	@Value("${firebase.rasabot.serviceURLUserUsage}")
	private String firebaseBotServiceURL;
	
	@Autowired
	private RoleAuthorityServiceImpl roleAuthorityServiceImpl;
	
	@Autowired
	private RoleSpecificContentRepository roleSpecificContentRepository;

	@Autowired
	private CommunityRepository communityRepository;

	@Autowired
	private RedisKeyUtils redisKeyUtils;
	
	@Lazy
	@Autowired
	private PDFAsyncServiceImpl asyncImpl;
	
	@Autowired
	private CommunityCacheDataRepository communityCacheDataRepository;

	@Autowired
	private MongoDBUtils mongoDBUtils;
	
	@Autowired
	private FileToByteArray fileToByteArray;
	
	@Value("${dure.report.rewards.excel.path:null}")
	private String userRewardpath;
	
	@Value("${server.name}")
	String serverName;
	
	@Autowired
	private MasterCountryCommunitywiseRepository masterCountryCommunitywiseRepository;
	
	@Autowired
	private MasterProvinceCommunitywiseRepository masterProvinceCommunitywiseRepository;
	
	@Autowired
	private MasterDistrictCommunitywiseRepository masterDistrictCommunitywiseRepository;
	
	@Autowired
	CommunityServiceImpl communityServiceImpl;

	@Override
	public MasterContentTypeDTO addMasterContentType(MasterContentTypeDTO masterContentTypeDTO, UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside AddMasterContentType method");
		try {

			if (!masterContentTypeRepoistory.existsByContentType(masterContentTypeDTO.getContentType())) {
				MasterContentType masterContentType = new MasterContentType(
						SequenceGenerator.generateSequence(MasterContentType.SEQUENCE_NAME),
						masterContentTypeDTO.getContentType(), masterContentTypeDTO.getIsactive());

				masterContentTypeRepoistory.save(masterContentType);
				return modelMapper.map(masterContentType, MasterContentTypeDTO.class);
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
	public MasterContentTypeDTO updateMasterContentType(MasterContentTypeDTO masterContentTypeDTO, UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside UpdateMasterContentType method");
		try {

			if (masterContentTypeRepoistory.existsById(masterContentTypeDTO.getId().intValue())) {
				MasterContentType masterContentType = new MasterContentType(masterContentTypeDTO.getId(),
						masterContentTypeDTO.getContentType(), masterContentTypeDTO.getIsactive());

				masterContentTypeRepoistory.save(masterContentType);
				return modelMapper.map(masterContentType, MasterContentTypeDTO.class);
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
	public List<GetMasterContentTypeList> getMasterContentTypeList(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getMasterContentTypeList method");

		try {
			List<MasterContentType> masterContentTypeList = masterContentTypeRepoistory.findByIsactive(true);
			if (masterContentTypeList != null)
				return ResponseUtils.getMasterContentTypeList(masterContentTypeList.stream()
						.map(MasterContentType::getContentTypeDTO).collect(Collectors.toList()));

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
	public MasterCaseStatusDTO addMasterCaseStatus(MasterCaseStatusDTO masterCaseStatusDTO, UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside addMasterCaseStatus method");
		try {

			if (!masterCaseStatusRepository.existsByStatus(masterCaseStatusDTO.getStatus())) {
				MasterCaseStatus masterCaseStatus = new MasterCaseStatus(
						SequenceGenerator.generateSequence(MasterCaseStatus.SEQUENCE_NAME),
						masterCaseStatusDTO.getStatus(), masterCaseStatusDTO.getIsactive());

				masterCaseStatusRepository.save(masterCaseStatus);
				return modelMapper.map(masterCaseStatus, MasterCaseStatusDTO.class);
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
	public MasterCaseStatusDTO updateMasterCaseStatus(MasterCaseStatusDTO masterCaseStatusDTO, UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside updateMasterCaseStatus method");
		try {

			if (masterCaseStatusRepository.existsById(masterCaseStatusDTO.getId().intValue())) {
				MasterCaseStatus masterCaseStatus = new MasterCaseStatus(masterCaseStatusDTO.getId(),
						masterCaseStatusDTO.getStatus(), masterCaseStatusDTO.getIsactive());

				masterCaseStatusRepository.save(masterCaseStatus);
				return modelMapper.map(masterCaseStatus, MasterCaseStatusDTO.class);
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
	public List<GetMasterCaseStatusList> getMasterCaseStatusList(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getMasterCaseStatusList method");

		try {
			List<MasterCaseStatus> masterCaseStatusList = masterCaseStatusRepository.findAll();
			if (masterCaseStatusList != null)
				return ResponseUtils.getMastercaseStatusList(masterCaseStatusList.stream()
						.map(MasterCaseStatus::getMasterStatusDTO).collect(Collectors.toList()));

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
	public MasterCommunityTypeDTO addMasterCommunityType(MasterCommunityTypeDTO masterCommunityTypeDTO,
			UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside addMasterCommunityType method");
		try {

			if (!masterCommunityTypeRepoistory.existsByCommunityType(masterCommunityTypeDTO.getCommunityType())) {
				MasterCommunityType masterCommunityType = new MasterCommunityType(
						SequenceGenerator.generateSequence(MasterCommunityType.SEQUENCE_NAME),
						masterCommunityTypeDTO.getCommunityType(), masterCommunityTypeDTO.getIsactive());

				masterCommunityTypeRepoistory.save(masterCommunityType);
				return modelMapper.map(masterCommunityType, MasterCommunityTypeDTO.class);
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
	public MasterCommunityTypeDTO updateMasterCommunityType(MasterCommunityTypeDTO masterCommunityTypeDTO,
			UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside UpdateMasterCommunityType method");
		try {

			if (masterCommunityTypeRepoistory.existsById(masterCommunityTypeDTO.getId().intValue())) {
				MasterCommunityType masterCommunityType = new MasterCommunityType(masterCommunityTypeDTO.getId(),
						masterCommunityTypeDTO.getCommunityType(), masterCommunityTypeDTO.getIsactive());

				masterCommunityTypeRepoistory.save(masterCommunityType);
				return modelMapper.map(masterCommunityType, MasterCommunityTypeDTO.class);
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
	public List<GetMasterCommunityTypeList> getMasterCommunityTypeList(UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside getMasterCommunityTypeList method");

		try {
			List<MasterCommunityType> masterCommunityTypeList = masterCommunityTypeRepoistory.findAll();
			if (masterCommunityTypeList != null)
				return ResponseUtils.getMasterCommunityTypeList(masterCommunityTypeList.stream()
						.map(MasterCommunityType::getCommunityTypeDTO).collect(Collectors.toList()));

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
	public GetLangAndMstCommunityTypeList getLanguageAndMasterCommunityTypeList(UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside getMasterCommunityTypeList method");

		try {
			List<MasterCommunityType> masterCommunityTypeList = masterCommunityTypeRepoistory.findAll();
			List<GetMasterCommunityTypeList> list = new ArrayList<GetMasterCommunityTypeList>();
			if (masterCommunityTypeList != null) {
				list = ResponseUtils.getMasterCommunityTypeList(masterCommunityTypeList.stream()
						.map(MasterCommunityType::getCommunityTypeDTO).collect(Collectors.toList()));

			}
			return new GetLangAndMstCommunityTypeList(list, masterLanguageRepository.findAll());

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<MasterTemplateDTO> getMasterTemplateList(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getMasterTemplateList method");

		try {

			List<MasterTemplate> masterTemplateList = masterTemplateRepository.findAll();

			List<MasterTemplateDTO> responseList = new ArrayList<MasterTemplateDTO>();
			if (masterTemplateList != null) {

				for (MasterTemplate masterTemplate : masterTemplateList) {

					MasterTemplateDTO masterTemplateDTO = new MasterTemplateDTO(masterTemplate.getId(),
							masterTemplate.getTemplateName(), masterTemplate.getLabel(),
							masterTemplate.getDescription(), masterTemplate.getLogo(), masterTemplate.getImages(),
							masterTemplate.getIsactive());

					responseList.add(masterTemplateDTO);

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
	public List<MasterRoleTypeDTO> getMasterRoleTypeList(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getMasterRoleTypeList method");

		try {

			List<MasterRoleType> masterRoleList = masterRoleTypeRepository.findAll();

			List<MasterRoleTypeDTO> responseList = new ArrayList<MasterRoleTypeDTO>();
			if (masterRoleList != null) {

				for (MasterRoleType masterRoleType : masterRoleList) {

					MasterRoleTypeDTO masterRoleTypeDTO = new MasterRoleTypeDTO(masterRoleType.getId(),
							masterRoleType.getRoleType(), masterRoleType.getIsactive());

					responseList.add(masterRoleTypeDTO);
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
	public List<MasterChannelTypeDTO> getMasterChannelTypeList(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getMasterChannelTypeList method");

		try {
			List<MasterChannelType> masterChannelList = masterChannelTypeRepository.findByIsactive(Boolean.TRUE);

			List<MasterChannelTypeDTO> responseList = new ArrayList<MasterChannelTypeDTO>();
			if (masterChannelList != null) {

				for (MasterChannelType masterChannelType : masterChannelList) {

					MasterChannelTypeDTO masterChannelTypeDTO = new MasterChannelTypeDTO(masterChannelType.getId(),
							masterChannelType.getChannelType(), masterChannelType.getChannelName(),
							masterChannelType.getChannelShortName(), masterChannelType.getIsactive());

					responseList.add(masterChannelTypeDTO);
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
	public List<MasterConfiguarationTimeDTO> getMasterConfiguarationTimeList(UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside getMasterConfiguarationTimeList method");

		try {

			List<MasterConfigurationTime> masterConfiguarationTimeList = masterConfigurationTimeRepository.findAll();

			List<MasterConfiguarationTimeDTO> responseList = new ArrayList<MasterConfiguarationTimeDTO>();
			if (masterConfiguarationTimeList != null) {

				for (MasterConfigurationTime masterConfigurationTime : masterConfiguarationTimeList) {

					MasterConfiguarationTimeDTO masterConfiguarationTimeDTO = new MasterConfiguarationTimeDTO(
							masterConfigurationTime.getId(), masterConfigurationTime.getUnit());

					responseList.add(masterConfiguarationTimeDTO);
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
	public List<GetMasterViewTypeList> getMasterViewTypeList(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getMasterViewTypeList method");

		try {
			List<MasterViewType> masterViewTypeList = masterViewTypeRepository.findByIsactive(true);
			if (masterViewTypeList != null)
				return ResponseUtils.getViewTypeList(masterViewTypeList.stream()
						.map(MasterViewType::getMasterViewTypeDTO).collect(Collectors.toList()));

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
	public MasterTriggerWordsForBot getMasterTriggerWords(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getMasterTriggerWords method");

		try {
			MasterTriggerWordsForBot masterTriggerWords = masterTriggerWordsForBotRepository
					.findByIsActive(Boolean.TRUE);

			return masterTriggerWords;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<MasterService> getMasterServiceListByCommunityId(String communityId, Long languageId) {

		return masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveTrue(communityId, languageId);
	}

	@Override
	public List<ServiceQuestions> getServiceQuestionsByCommunityAndServiceId(String communityId, Long serviceId,
			Long languageId) {

		return serviceQuestionRepository.findByCommunityIdAndServiceIdAndLanguageIdAndIsActiveIsTrue(communityId,
				serviceId, languageId);
	}

	@Override
	public List<ServiceDependentQuestions> getByQuestionIdAndLanguageIdAndSelectedOption(Long serviceQuestionId,
			Long languageId, JSONArray selectedOption) {

		return serviceDependentQuestionsRepository.findByQuestionIdAndLanguageIdAndSelectedOptionAndIsActiveIsTrue(
				serviceQuestionId, languageId, selectedOption);

	}

	@Override
	public List<ServiceQuestions> getServiceQuestionsByServiceQuestionId(String communityId, Long serviceId,
			Long serviceQuestionId) {

		logger.info("SurveyServiceImpl - Inside getSurveySectionQuestionsById method");

		return serviceQuestionRepository.findByCommunityIdAndServiceIdAndServiceQuestionIdAndIsActiveIsTrue(communityId,
				serviceId, serviceQuestionId);

	}

	@Override
	public List<ServiceDependentQuestions> getServiceDependentQuestionsByQuestionId(Long questionId) {

		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyById method");

		try {
			return serviceDependentQuestionsRepository.findByQuestionIdAndIsActiveIsTrue(questionId);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<MasterSupportDTO> getMasterSupportList(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getMasterSupportList method");

		try {
			List<MasterSupport> masterSupportList = masterSupportRepository.findByIsactive(Boolean.TRUE);

			List<MasterSupportDTO> responseList = new ArrayList<MasterSupportDTO>();
			if (masterSupportList != null) {

				for (MasterSupport masterSupport : masterSupportList) {

					MasterSupportDTO masterSupportDTO = new MasterSupportDTO(masterSupport.getId(),
							masterSupport.getSupportName(), masterSupport.getSupportDescription(),
							masterSupport.getIsactive());

					responseList.add(masterSupportDTO);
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
	public List<MasterCategoryDTO> getMasterCategoryList(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getMasterCategoryList method");

		try {
			List<MasterCategory> masterCategoryList = masterCategoryRepository.findByIsactive(Boolean.TRUE);

			List<MasterCategoryDTO> responseList = new ArrayList<MasterCategoryDTO>();
			if (masterCategoryList != null) {

				for (MasterCategory masterCategory : masterCategoryList) {

					MasterCategoryDTO masterCategoryDTO = new MasterCategoryDTO(masterCategory.getId(),
							masterCategory.getCategoryName(), masterCategory.getCategoryDescription(),
							masterCategory.getIsactive());

					responseList.add(masterCategoryDTO);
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
	public String addMasterLanguage(AddMasterLanguageRequest addMasterLanguageRequest, UserDTO userDTO) {
		logger.info("MasterDataServiceImpl - Inside addMasterLanguage method");
		try {
			if (addMasterLanguageRequest.getName() != null && addMasterLanguageRequest.getLocale() != null) {
				if (!masterLanguageRepository.existsByNameAndLocale(addMasterLanguageRequest.getName(),
						addMasterLanguageRequest.getLocale())) {
					MasterLanguage masterLangauge = new MasterLanguage(
							SequenceGenerator.generateSequence(MasterLanguage.SEQUENCE_NAME),
							addMasterLanguageRequest.getName(),
							addMasterLanguageRequest.getLocale() != null ? addMasterLanguageRequest.getLocale() : null,
							addMasterLanguageRequest.getIconUrl() != null ? addMasterLanguageRequest.getIconUrl()
									: null,
							addMasterLanguageRequest.getIsactive() != null ? addMasterLanguageRequest.getIsactive()
									: null,
							new Date(), new Date());
					masterLanguageRepository.save(masterLangauge);

					return DashboardMessages.ADD_LANGUAGE;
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
	public String updateMasterLanguage(UpdateMasterLanguageRequest updateMasterLanguageRequest, UserDTO userDTO) {
		logger.info("MasterDataServiceImpl - Inside updateMasterLanguage method");
		try {
			if (!updateMasterLanguageRequest.getId().equals(0L) && updateMasterLanguageRequest.getName() != null
					&& updateMasterLanguageRequest.getLocale() != null) {
				if (masterLanguageRepository.existsById(updateMasterLanguageRequest.getId())) {
					MasterLanguage masterLangauge = new MasterLanguage(updateMasterLanguageRequest.getId(),
							updateMasterLanguageRequest.getName(),
							updateMasterLanguageRequest.getLocale() != null ? updateMasterLanguageRequest.getLocale()
									: null,
							updateMasterLanguageRequest.getIconUrl() != null ? updateMasterLanguageRequest.getIconUrl()
									: null,
							updateMasterLanguageRequest.getIsactive() != null
									? updateMasterLanguageRequest.getIsactive()
									: null,
							new Date(), new Date());
					masterLanguageRepository.save(masterLangauge);

					return DashboardMessages.UPDATE_LANGUAGE;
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
	public List<MasterLanguageDTO> getMasterLanguageList(UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside getMasterLanguageList method");

		try {
			List<MasterLanguage> masterLanguageList = masterLanguageRepository.findByIsactive(Boolean.TRUE);

			List<MasterLanguageDTO> responseList = new ArrayList<MasterLanguageDTO>();
			if (masterLanguageList != null) {

				for (MasterLanguage masterLanguage : masterLanguageList) {

					MasterLanguageDTO masterLanguageDTO = new MasterLanguageDTO(masterLanguage.getId(),
							masterLanguage.getName(), masterLanguage.getLocale(), masterLanguage.getIconUrl(),
							masterLanguage.getIsactive());

					responseList.add(masterLanguageDTO);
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
	public List<CategoryType> getCategoryTypeList(GetCategoryTypeRequest getCategoryTypeRequest, UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getCategoryTypeList method");

		try {

			MasterDataSet masterData = masterDataSetRepository
					.findBydefaultDataType(getCategoryTypeRequest.getCategoryType());

			return masterData.getTypeList();

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public BotDatabaseDetailsDTO addBotDatabaseDetails(BotDatabaseDetailsDTO botDatabaseDetailsDTO, UserDTO userDTO) {
		// TODO Auto-generated method stub
		logger.info("MasterServiceImpl - Inside addBotDatabaseDetails method");
		try {
			if (botDatabaseDetailsDTO.getCommunityId() != null && botDatabaseDetailsDTO.getBotType() != null) {
				BotDatabaseDetails botDatabaseDetails = new BotDatabaseDetails(
						SequenceGenerator.generateSequence(BotDatabaseDetails.SEQUENCE_NAME),
						botDatabaseDetailsDTO.getCommunityId(), botDatabaseDetailsDTO.getBotType(),
						botDatabaseDetailsDTO.getDatabaseURL(), botDatabaseDetailsDTO.getDatabaseName(),
						botDatabaseDetailsDTO.getCollectionName(), Boolean.TRUE);

				botDatabaseDetailsRepository.save(botDatabaseDetails);

				return modelMapper.map(botDatabaseDetails, BotDatabaseDetailsDTO.class);
			}
			throw new BadRequestException(ErrorMessages.DUPLICATE_ENTRY);

// new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public BotDatabaseDetailsDTO updateBotDatabaseDetails(BotDatabaseDetailsDTO botDatabaseDetailsDTO,
			UserDTO userDTO) {
		// TODO Auto-generated method stub
		logger.info("MasterServiceImpl - Inside UpdateMasterCommunityType method");
		try {

			if (botDatabaseDetailsRepository.existsById(botDatabaseDetailsDTO.getId().intValue())) {
				BotDatabaseDetails botDatabaseDetails = new BotDatabaseDetails(botDatabaseDetailsDTO.getId(),
						botDatabaseDetailsDTO.getCommunityId(), botDatabaseDetailsDTO.getBotType(),
						botDatabaseDetailsDTO.getDatabaseURL(), botDatabaseDetailsDTO.getDatabaseName(),
						botDatabaseDetailsDTO.getCollectionName(), botDatabaseDetailsDTO.getIsactive());

				botDatabaseDetailsRepository.save(botDatabaseDetails);
				return modelMapper.map(botDatabaseDetails, BotDatabaseDetailsDTO.class);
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
	public List<BotDatabaseDetails> getBotDetailsList(GetBotDatabaseDetailsRequest getBotDatabaseDetailsRequest,
			UserDTO userDTO) {
		// TODO Auto-generated method stub
		try {

			List<BotDatabaseDetails> botDatabaseDetailsList;
			List<BotDatabaseDetails> responseList = new ArrayList<BotDatabaseDetails>();

			if (getBotDatabaseDetailsRequest.getCommunityId() != null) {

				botDatabaseDetailsList = botDatabaseDetailsRepository
						.findByCommunityIdAndIsactiveIsTrue(getBotDatabaseDetailsRequest.getCommunityId());

			} else if (getBotDatabaseDetailsRequest.getBotType() != null) {

				botDatabaseDetailsList = botDatabaseDetailsRepository
						.findByBotTypeAndIsactiveIsTrue(getBotDatabaseDetailsRequest.getBotType());

			} else {
				botDatabaseDetailsList = botDatabaseDetailsRepository.findAll();
			}

			if (botDatabaseDetailsList != null) {

				for (BotDatabaseDetails botDatabaseDetails : botDatabaseDetailsList) {

					BotDatabaseDetails botDatabaseDetailsDTO = new BotDatabaseDetails(botDatabaseDetails.getId(),
							botDatabaseDetails.getCommunityId(), botDatabaseDetails.getBotType(),
							botDatabaseDetails.getDatabaseURL(), botDatabaseDetails.getDatabaseName(),
							botDatabaseDetails.getCollectionName(), botDatabaseDetails.getIsactive());

					responseList.add(botDatabaseDetailsDTO);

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
	public List<MasterTimeZoneDTO> getMasterTimeZone(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getTimeZone method");

		try {

			List<MasterTimeZone> mastertimezoneList = masterTimeZoneRepository.findByIsactive(Boolean.TRUE);

			List<MasterTimeZoneDTO> responseList = new ArrayList<MasterTimeZoneDTO>();
			if (mastertimezoneList != null) {

				for (MasterTimeZone masterTimeZone : mastertimezoneList) {

					MasterTimeZoneDTO masterTimeZoneDTO = new MasterTimeZoneDTO(masterTimeZone.getId(),
							masterTimeZone.getName(), masterTimeZone.getDescription(), masterTimeZone.getGMT_relative(),
							masterTimeZone.getIsactive());

					responseList.add(masterTimeZoneDTO);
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
	public List<MasterPageDTO> getMasterPageList(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getMasterPageList method");

		try {

			List<MasterPage> masterpageList = masterPageRepository.findByIsactive(Boolean.TRUE);

			List<MasterPageDTO> responseList = new ArrayList<MasterPageDTO>();
			if (masterpageList != null) {

				for (MasterPage masterPage : masterpageList) {

					MasterPageDTO masterPageDTO = new MasterPageDTO(masterPage.getId(), masterPage.getPagename(),
							masterPage.getCharts(), masterPage.getIsactive());

					responseList.add(masterPageDTO);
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
	public List<MasterProviderDTO> getMasterProviderList(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside MasterProvider method");

		try {

			List<MasterProvider> masterProviderList = masterProviderRepository.findByIsactive(Boolean.TRUE);

			List<MasterProviderDTO> responseList = new ArrayList<MasterProviderDTO>();
			if (masterProviderList != null) {

				for (MasterProvider masterProvider : masterProviderList) {

					MasterProviderDTO masterProviderDTO = new MasterProviderDTO(masterProvider.getId(),
							masterProvider.getChannelname(), masterProvider.getProvidername(),
							masterProvider.getSetupkeys(), masterProvider.getIsactive());

					responseList.add(masterProviderDTO);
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
	public String addMasterProgram(AddMasterProgramRequest addMasterProgramRequest, UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside addMasterProgram method");

		try {

			if (addMasterProgramRequest.getProgramName() != null) {

				MasterProgram masterprogram = new MasterProgram(
						SequenceGenerator.generateSequence(MasterProgram.SEQUENCE_NAME),
						addMasterProgramRequest.getProgramName(), Boolean.TRUE);
				masterProgramRepository.save(masterprogram);

				return "program added";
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
	public List<MasterProgram> getMasterProgram(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getMasterProgram method");

		try {

			List<MasterProgram> masterProgramList = masterProgramRepository.findAll();

			return masterProgramList;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addMasterPages(AddMasterPagesRequest addMasterPagesRequest, UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside addMasterPages method");
		try {

			if (addMasterPagesRequest.getPagename() != null && addMasterPagesRequest.getSectiondetails() != null) {
				MasterPages check = masterPagesRepository.findByPagenameAndIsactive(addMasterPagesRequest.getPagename(),
						addMasterPagesRequest.getIsactive());

				if (check == null) {

					MasterPages masterpages = new MasterPages();
					List<Section> sectiondetails = new ArrayList<>();
					ChartName obj = new ChartName();
					Section sobj = new Section();
					List<ChartName> chart = new ArrayList();

					for (Section s : addMasterPagesRequest.getSectiondetails()) {
						sobj.setSectionid(SequenceGenerator.generateSequence(Section.SEQUENCE_NAME));
						sobj.setIsactive(s.getIsactive());
						sobj.setSectionname(s.getSectionname());

						for (ChartName c : s.getChartname()) {

							obj.setChartname(c.getChartname());
							obj.setDescription(c.getDescription());
							obj.setIsactive(c.getIsactive());
							obj.setChartid(SequenceGenerator.generateSequence(ChartName.SEQUENCE_NAME));
							chart.add(obj);
						}
						sobj.setChartname(chart);

					}
					sectiondetails.add(sobj);

					masterpages.setSectiondetails(sectiondetails);
					masterpages.setId(SequenceGenerator.generateSequence(MasterPages.SEQUENCE_NAME));
					masterpages.setPagename(addMasterPagesRequest.getPagename());
					masterpages.setIsactive(addMasterPagesRequest.getIsactive());

					masterPagesRepository.save(masterpages);

					return "page added";
				} else {
					ChartName cobj = new ChartName();
					Section sobj = new Section();

					for (Section s : check.getSectiondetails()) {

						List<Section> sectiondetails = new ArrayList<>();
						sectiondetails = check.getSectiondetails();
						List<ChartName> chart = new ArrayList();
						chart = s.getChartname();
						for (Section s1 : addMasterPagesRequest.getSectiondetails()) {

							String sectionName = s1.getSectionname();
							String sectionNamecheck = s.getSectionname();

							if (sectionNamecheck.equalsIgnoreCase(sectionName)) {

								for (ChartName c : s1.getChartname()) {

									cobj.setChartname(c.getChartname());
									cobj.setDescription(c.getDescription());
									cobj.setIsactive(c.getIsactive());
									cobj.setChartid(SequenceGenerator.generateSequence(ChartName.SEQUENCE_NAME));

								}

								chart.add(cobj);
								sobj.setChartname(chart);

								// sectiondetails.add(sobj);

								check.setSectiondetails(sectiondetails);

								masterPagesRepository.save(check);

								return "page added";
							}
						}
					}

					for (Section s : check.getSectiondetails()) {
						List<Section> sectiondetails = new ArrayList<>();
						sectiondetails = check.getSectiondetails();
						List<ChartName> chart = new ArrayList();
						chart = s.getChartname();

						for (Section s1 : addMasterPagesRequest.getSectiondetails()) {

							String sectionName = s1.getSectionname();
							String sectionNamecheck = s.getSectionname();
							if (!sectionNamecheck.equalsIgnoreCase(sectionName)) {

								List<Section> sectiondetails1 = new ArrayList<>();

								List<ChartName> chart1 = new ArrayList();

								sobj.setIsactive(s1.getIsactive());
								sobj.setSectionname(s1.getSectionname());
								sobj.setSectionid(SequenceGenerator.generateSequence(Section.SEQUENCE_NAME));
								for (ChartName c : s1.getChartname()) {
									cobj.setChartname(c.getChartname());
									cobj.setDescription(c.getDescription());
									cobj.setIsactive(c.getIsactive());
									cobj.setChartid(SequenceGenerator.generateSequence(ChartName.SEQUENCE_NAME));
									chart1.add(cobj);
								}
								// chart.addAll(chart1);

								sobj.setChartname(chart1);
								sectiondetails1.add(sobj);
								sectiondetails.addAll(sectiondetails1);
								check.setSectiondetails(sectiondetails);
								masterPagesRepository.save(check);

								return "page added";

							}

						}

					}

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
	public MasterPagesListResponse getMasterPagesList(UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getMasterPagesList method");

		try {

			MasterPagesListResponse masterPagesListResponse = new MasterPagesListResponse();

			List<MasterPages> masterPagesList = masterPagesRepository.findAll();

			JSONObject pageName = new JSONObject();
			JSONObject sectionData = new JSONObject();
			JSONObject chartData = new JSONObject();
			for (MasterPages masterpages : masterPagesList) {

				String pagename = masterpages.getPagename();

				long pageId = masterpages.getId();
				long value = pageId;
				pageName.put(pagename, value);

				for (Section s : masterpages.getSectiondetails()) {
					String sectionname = s.getSectionname();
					long sectionId = s.getSectionid();
					sectionData.put(sectionname, sectionId);
					for (ChartName c : s.getChartname()) {
						String chartname = c.getChartname();
						long chartId = c.getChartid();
						chartData.put(chartname, chartId);

					}
				}
			}

			masterPagesListResponse.setPage(pageName);
			masterPagesListResponse.setSection(sectionData);
			masterPagesListResponse.setChart(chartData);
			return masterPagesListResponse;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addMasterISOCountryMapping(AddMasterISOCountryMappingRequest addMasterISOCountryMappingRequest,
			UserDTO userDTO) {
		logger.info("MasterDataServiceImpl - Inside addMasterISOCountryMapping method");

		try {
			if (addMasterISOCountryMappingRequest.getCommunityId() != null) {
				if (addMasterISOCountryMappingRequest.isCountryFlag() == true) {
					if (addMasterISOCountryMappingRequest.getCountryId() != null) {
						CountryISOMapping cim = countryISOMappingRepository.findByCommunityIdAndId(
								addMasterISOCountryMappingRequest.getCommunityId(),
								addMasterISOCountryMappingRequest.getCountryId());
						Map<String, String> country = new HashMap<String, String>();
						country.put(addMasterISOCountryMappingRequest.getCountryName(),
								addMasterISOCountryMappingRequest.getCountryISOName());
						cim.setCountryLevel(country);
						countryISOMappingRepository.save(cim);

					} else {
						CountryISOMapping cim = new CountryISOMapping();
						cim.setCommunityId(addMasterISOCountryMappingRequest.getCommunityId());
						cim.setId(SequenceGenerator.generateSequence(CountryISOMapping.SEQUENCE_NAME));
						Map<String, String> country = new HashMap<String, String>();
						country.put(addMasterISOCountryMappingRequest.getCountryName(),
								addMasterISOCountryMappingRequest.getCountryISOName());
						cim.setCountryLevel(country);
						countryISOMappingRepository.save(cim);
					}

				}

				if (addMasterISOCountryMappingRequest.isProvinceFlag() == true) {
					if (addMasterISOCountryMappingRequest.getProvinceId() != null) {
						ProvinceISOMapping pim = provinceISOMappingRepository.findByCommunityIdAndProvinceId(
								addMasterISOCountryMappingRequest.getCommunityId(),
								addMasterISOCountryMappingRequest.getCountryId());
						Map<String, String> province = new HashMap<String, String>();
						province.put(addMasterISOCountryMappingRequest.getProvinceName(),
								addMasterISOCountryMappingRequest.getProvinceISOName());
						pim.setProvinceLevel(province);
						provinceISOMappingRepository.save(pim);
					} else {
						ProvinceISOMapping pim = new ProvinceISOMapping();
						pim.setCommunityId(addMasterISOCountryMappingRequest.getCommunityId());
						pim.setProvinceId(SequenceGenerator.generateSequence(ProvinceISOMapping.SEQUENCE_NAME));
						Map<String, String> province = new HashMap<String, String>();
						province.put(addMasterISOCountryMappingRequest.getProvinceName(),
								addMasterISOCountryMappingRequest.getProvinceISOName());
						pim.setCountryName(addMasterISOCountryMappingRequest.getCountryName());
						pim.setProvinceLevel(province);
						provinceISOMappingRepository.save(pim);
					}
				}

			}

			return "mapping added";
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<CountryISOMapping> getMasterISOCountryList(
			GetMasterISOCountryListRequest getMasterISOCountryListRequest, UserDTO userDTO) {
		try {

			List<CountryISOMapping> cim = countryISOMappingRepository
					.findByCommunityId(getMasterISOCountryListRequest.getCommunityId());

			return cim;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<ProvinceISOMapping> getMasterISOProvinceList(
			GetMasterISOProvinceListRequest getMasterISOProvinceListRequest, UserDTO userDTO) {
		try {

			List<ProvinceISOMapping> pim = provinceISOMappingRepository.findByCommunityIdAndCountryName(
					getMasterISOProvinceListRequest.getCommunityId(), getMasterISOProvinceListRequest.getCountryName());

			return pim;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String addMasterFacilitySurveyMapping(
			AddMasterFacilitySurveyMappingRequest addMasterFacilitySurveyMappingRequest, UserDTO userDTO) {
		try {
			MasterFacilitySurveyLinking masterFacilitySurveyLinking = new MasterFacilitySurveyLinking();
			if (masterFacilitySurveyLinkingRepository.existsByCommunityIdAndCohortNameAndIsActiveTrue(
					addMasterFacilitySurveyMappingRequest.getCommunityId(),
					addMasterFacilitySurveyMappingRequest.getCohortName())) {

				MasterFacilitySurveyLinking masterFacility = masterFacilitySurveyLinkingRepository
						.findByCommunityIdAndCohortName(addMasterFacilitySurveyMappingRequest.getCommunityId(),
								addMasterFacilitySurveyMappingRequest.getCohortName());
				masterFacility.setNearmeCaseCount(null);
				masterFacility.setSurveyId(addMasterFacilitySurveyMappingRequest.getSurveyId());
				masterFacilitySurveyLinkingRepository.save(masterFacility);
			} else {

				masterFacilitySurveyLinking.setCohortName(addMasterFacilitySurveyMappingRequest.getCohortName());
				masterFacilitySurveyLinking.setCommunityId(addMasterFacilitySurveyMappingRequest.getCommunityId());

				masterFacilitySurveyLinking
						.setId(SequenceGenerator.generateSequence(MasterFacilitySurveyLinking.SEQUENCE_NAME));
				masterFacilitySurveyLinking.setIsActive(Boolean.TRUE);
				masterFacilitySurveyLinking.setSurveyId(addMasterFacilitySurveyMappingRequest.getSurveyId() != null
						? addMasterFacilitySurveyMappingRequest.getSurveyId()
						: null);

				masterFacilitySurveyLinkingRepository.save(masterFacilitySurveyLinking);

			}

			return "Cohort Added";

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<MasterFacilitySurveyLinking> getMasterFacilitySurveyMapping(
			GetMasterFacilitySurveyMappingtRequest getMasterFacilitySurveyMappingRequest, UserDTO userDTO) {

		List<MasterFacilitySurveyLinking> mappingList = masterFacilitySurveyLinkingRepository
				.findByCommunityId(getMasterFacilitySurveyMappingRequest.getCommunityId());

		return mappingList;
	}

	@Override
	public List<MasterDistrict> getMasterDistrictsByCountryIdAndProvinceId(MasterDistrictrequest districtrequest,
			UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside getMasterDistrictsByCountryIdAndProvinceId method");

		try {
			if ((districtrequest.getCountryid() != null) && (districtrequest.getProvinceid() != null)) {

				List<MasterDistrict> districts = masterDistrictRepo
						.findByCountryidAndProvinceid(districtrequest.getCountryid(), districtrequest.getProvinceid());

				if (Objects.nonNull(districts) && districts.size() > 0) {

					return districts;
				} else {
					throw new NotFoundException("No Data Found in Master District for above Request");
				}
			} else {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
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
	public List<MasterProvince> getMasterProvinceByCountryId(MasterProvincerequest masterProvincerequest,
			UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside getMasterProvinceByCountryId method");

		try {
			if (masterProvincerequest.getCountryid() != null) {

				List<MasterProvince> masterProvinces = masterProvinceRepository
						.findByCountryid(masterProvincerequest.getCountryid());

				if (Objects.nonNull(masterProvinces) && masterProvinces.size() > 0) {

					return masterProvinces;
				} else {
					throw new NotFoundException("No Data Found in Master province for Above Request");
				}
			} else {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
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
	public List<MasterCountry> getAllMasterCountry(UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside getMasterProvinceByCountryId method");

		try {

			List<MasterCountry> countries = masterCountryRepo.findAll();
			if (Objects.nonNull(countries) && countries.size() > 0) {

				return countries;
			} else {
				throw new NotFoundException("No Data Found in Master Country");
			}

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

//	@Cacheable(value = "getMasterLocationDataByCountryIds")
	@Override
	public JSONArray getMasterLocationDataByCountryIds(
			MasterLocationDataByCountryIdRequest masterLocationDataByCountryIdRequest, UserDTO userDTO) {
		try {
			JSONObject countryObject = new JSONObject();
			JSONObject provinceObject = new JSONObject();
			JSONArray districtArray = new JSONArray();
			JSONArray countryArray = new JSONArray();
			List<Long> countryIds = new LinkedList<>();

			if (Objects.isNull(masterLocationDataByCountryIdRequest.getCountryIds())
					|| masterLocationDataByCountryIdRequest.getCountryIds().size() == 0)
				countryIds = getCountryIds();
			else
				countryIds = masterLocationDataByCountryIdRequest.getCountryIds();

			if (countryIds != null && countryIds.size() > 0) {
				for (Long countryId : countryIds) {
					MasterCountry masterCountryData = masterCountryRepo.findByCountryid(countryId).get(0);
					List<MasterProvince> masterProvinceList = masterProvinceRepository
							.findByCountryidAndIsActive(countryId, true);
					provinceObject = new JSONObject();
					for (MasterProvince provinceData : masterProvinceList) {
						List<MasterDistrict> masterDistrictList = masterDistrictRepo
								.findByCountryidAndProvinceidAndIsActive(countryId, provinceData.getProvinceid(), true);
						districtArray = new JSONArray();
						for (MasterDistrict masterDistrict : masterDistrictList) {
							if (masterDistrict.getDistrictname() != null) {
								if (masterDistrict.getDistrictaliasname() != null
										&& masterDistrict.getDistrictaliasname().size() > 0) {
									String aliasName = "";
									for (int a = 0; a < masterDistrict.getDistrictaliasname().size(); a++) {
										if (!masterDistrict.getDistrictaliasname().get(a).equals(""))
											aliasName += masterDistrict.getDistrictaliasname().get(a) + ",";
									}
									if (aliasName != null && !"".equalsIgnoreCase(aliasName)
											&& aliasName.length() > 0) {
										aliasName = aliasName.substring(0, aliasName.length() - 1);
										districtArray.add(masterDistrict.getDistrictname() + "@#"
												+ masterDistrict.getDistrictisocode() + "@#" + aliasName);
									} else {
										districtArray.add(masterDistrict.getDistrictname() + "@#"
												+ masterDistrict.getDistrictisocode() + "@#"
												+ masterDistrict.getDistrictname());
									}
								} else {
									districtArray.add(masterDistrict.getDistrictname() + "@#"
											+ masterDistrict.getDistrictisocode() + "@#"
											+ masterDistrict.getDistrictname());
								}
							}
						}
						if (provinceData.getProvincealiasname() != null
								&& provinceData.getProvincealiasname().size() > 0) {
							String aliasName = "";
							for (int a = 0; a < provinceData.getProvincealiasname().size(); a++) {
								if (!provinceData.getProvincealiasname().get(a).equals(""))
									aliasName += provinceData.getProvincealiasname().get(a) + ",";
							}
							if (aliasName != null && !"".equalsIgnoreCase(aliasName) && aliasName.length() > 0) {
								aliasName = aliasName.substring(0, aliasName.length() - 1);
								provinceObject.put(provinceData.getProvincename() + "@#"
										+ provinceData.getProvinceisocode() + "@#" + aliasName, districtArray);
							} else {
								provinceObject.put(provinceData.getProvincename() + "@#"
										+ provinceData.getProvinceisocode() + "@#" + provinceData.getProvincename(),
										districtArray);
							}
						} else {
							provinceObject.put(provinceData.getProvincename() + "@#" + provinceData.getProvinceisocode()
									+ "@#" + provinceData.getProvincename(), districtArray);
						}

					}
					if (masterCountryData.getCountryaliasname() != null
							&& masterCountryData.getCountryaliasname().size() > 0) {
						String aliasName = "";
						for (int a = 0; a < masterCountryData.getCountryaliasname().size(); a++) {
							if (!masterCountryData.getCountryaliasname().get(a).equals(""))
								aliasName += masterCountryData.getCountryaliasname().get(a) + ",";
						}
						if (aliasName != null && !"".equalsIgnoreCase(aliasName) && aliasName.length() > 0) {
							aliasName = aliasName.substring(0, aliasName.length() - 1);
							countryObject.put(masterCountryData.getCountryname() + "@#"
									+ masterCountryData.getCountryisocode() + "@#" + aliasName, provinceObject);
						} else {
							countryObject.put(masterCountryData.getCountryname() + "@#"
									+ masterCountryData.getCountryisocode() + "@#" + masterCountryData.getCountryname(),
									provinceObject);
						}
					} else {
						countryObject.put(masterCountryData.getCountryname() + "@#"
								+ masterCountryData.getCountryisocode() + "@#" + masterCountryData.getCountryname(),
								provinceObject);
					}
				}
				countryArray.add(countryObject);
			}
			return countryArray;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<Long> getCountryIds() {
		List<Long> countryIdList = new LinkedList<>();
		try {
			List<MasterCountry> masterCountryDataList = masterCountryRepo.findByIsActive(true);
			for (MasterCountry masterCountry : masterCountryDataList) {
				countryIdList.add(masterCountry.getCountryid());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return countryIdList;
	}

//	@CacheEvict(value = { "getMasterLocationDataByCountryIds" }, allEntries = true)
	@Override
	public String removeMasterDataCache() {
		logger.error("cache evict for getMasterLocationDataByCountryIds api call");
		return "Master Data Cache Removal Done";
	}

	@Override
	public List<MasterCountryCommunitywise> getMasterCountryCommunitywise(
			MasterCountryCommunitywiseRequest masterCountryCommunitywiseRequest, UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside getMasterCountryCommunitywise method");

		String key = "";
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			String jsonString = objectMapper.writeValueAsString(masterCountryCommunitywiseRequest);
			if (!StringUtils.isEmpty(masterCountryCommunitywiseRequest.getCommunityId())){
				Community community = communityRepository.findByIsactiveTrueAndId(masterCountryCommunitywiseRequest.getCommunityId());
				if (Objects.nonNull(community)){
					if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()){
						logger.info("MasterServiceImpl - Get data from redis for getMasterCountryCommunitywise()");
						key = RedisKeyUtils.createRedisKey(RedisKeyUtils.MASTER_COUNTRY_COMMUNITY_WISE_DATA_KEY,masterCountryCommunitywiseRequest).concat(serverName);
						// Get the Data from Redis
						List<MasterCountryCommunitywise> responseList = redisKeyUtils.getListOfDataFromRedis(key,MasterCountryCommunitywise.class);
						if (!CollectionUtils.isEmpty(responseList)){
							return responseList;
						}
					}
					
					if(communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, RedisKeyUtils.MASTER_COUNTRY_COMMUNITY_WISE_DATA_KEY) && 
							!Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache())
					{
						logger.info("Get data from MongoDB for getMasterCountryCommunitywise()");
						Query cacheQuery= new Query(Criteria.where("keyIdentifier").regex(RedisKeyUtils.MASTER_COUNTRY_COMMUNITY_WISE_DATA_KEY))
								.addCriteria(Criteria.where("key").is(jsonString));
						logger.error("Fetching Cache data from database getMasterCountryCommunitywise - CommunityCacheData ");
						CommunityCacheData retrivedData = mongoTemplate.findOne(cacheQuery,CommunityCacheData.class);
						
						if (Objects.nonNull(retrivedData)){
							return retrivedData.getMasterCountryCommunitywise();
						}
					}
					
					logger.info("MasterServiceImpl - Get data from DB for getMasterCountryCommunitywise()");
					List<MasterCountryCommunitywise> country = new ArrayList<>();
					if(masterCountryCommunitywiseRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(masterCountryCommunitywiseRequest.getCommunityId(),masterCountryCommunitywiseRequest.getRoleId()) && masterCountryCommunitywiseRequest.getIsDefaultFilters()) {
						GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(masterCountryCommunitywiseRequest.getRoleId(),masterCountryCommunitywiseRequest.getCommunityId());
						JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
						Set<String> keys = new HashSet<>();
						if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
							for (int i = 0; i < geoLocationFilterData.size(); i++) {
								JSONObject countryObject = geoLocationFilterData.getJSONObject(i);
								keys.addAll(countryObject.keySet());
							}
						}
						if(!keys.isEmpty()) {
							Query query= new Query(Criteria.where("communityId").is(masterCountryCommunitywiseRequest.getCommunityId()))
									.addCriteria(Criteria.where("countryname").in(keys))
									.addCriteria(Criteria.where("levelId").is(masterCountryCommunitywiseRequest.getLevelId()))
									.addCriteria(Criteria.where("isActive").is(true));
							country = mongoTemplate.find(query,MasterCountryCommunitywise.class);
						}
						else
						{
							Query query= new Query(Criteria.where("communityId").is(masterCountryCommunitywiseRequest.getCommunityId()))
									.addCriteria(Criteria.where("levelId").is(masterCountryCommunitywiseRequest.getLevelId()))
									.addCriteria(Criteria.where("isActive").is(true));
							country = mongoTemplate.find(query,MasterCountryCommunitywise.class);
						}
						if (!CollectionUtils.isEmpty(country) && Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()){
							String data = redisKeyUtils.objectToString(country);
							redisKeyUtils.save(key,data);
							logger.info("MasterServiceImpl - Save data to redis for getMasterCountryCommunitywise()");
						}
						else{
							asyncImpl.saveDataInCommunityCachingData(jsonString,
									country, RedisKeyUtils.MASTER_COUNTRY_COMMUNITY_WISE_DATA_KEY);
						}
						return country;
					}
					else {
						country = masterCountryCommunitywiseRepo.findByCommunityIdAndLevelIdAndIsActive(
																masterCountryCommunitywiseRequest.getCommunityId(),
																masterCountryCommunitywiseRequest.getLevelId(), true,
																Sort.by(Sort.Direction.ASC, "id"));
						if (!CollectionUtils.isEmpty(country) && Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()){
							String data = redisKeyUtils.objectToString(country);
							redisKeyUtils.save(key,data);
							logger.info("MasterServiceImpl - Save data to redis for getMasterCountryCommunitywise()");
						}
						else{
							asyncImpl.saveDataInCommunityCachingData(jsonString,
									country, RedisKeyUtils.MASTER_COUNTRY_COMMUNITY_WISE_DATA_KEY);
						}
						return country;
					}
				}else {
					throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
				}
			}else {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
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
	public List<MasterProvinceCommunitywise> getMasterProvinceCommunitywise(
			MasterProvinceCommunitywiseRequest masterProvinceCommunitywiseRequest, UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside getMasterProvinceCommunitywise method");

		String key = "";
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			String jsonString = objectMapper.writeValueAsString(masterProvinceCommunitywiseRequest);
			if (!StringUtils.isEmpty(masterProvinceCommunitywiseRequest.getCommunityId())){
				Community community = communityRepository.findByIsactiveTrueAndId(masterProvinceCommunitywiseRequest.getCommunityId());
				if (Objects.nonNull(community)){
					if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()){
						logger.info("MasterServiceImpl - Get data from redis for getMasterProvinceCommunitywise()");
						key = RedisKeyUtils.createRedisKey(RedisKeyUtils.MASTER_PROVINCE_COMMUNITY_WISE_DATA_KEY,masterProvinceCommunitywiseRequest).concat(serverName);
						// Get the Data from Redis
						List<MasterProvinceCommunitywise> responseList = redisKeyUtils.getListOfDataFromRedis(key,MasterProvinceCommunitywise.class);
						if (!CollectionUtils.isEmpty(responseList)){
							return responseList;
						}
					}

					List<MasterProvinceCommunitywise> fromMongoDBCacheList = mongoDBUtils.getListOfDataFromMongoDBCache(jsonString, RedisKeyUtils.MASTER_PROVINCE_COMMUNITY_WISE_DATA_KEY, community.getCacheProvider(), community.getFromCache(), MasterProvinceCommunitywise.class);
					if (!org.springframework.util.CollectionUtils.isEmpty(fromMongoDBCacheList)){
						logger.info("Get data from MongoDB Cache for getMasterProvinceCommunitywise()");
						return fromMongoDBCacheList;
					}
					logger.info("MasterServiceImpl - Get data from DB for getMasterProvinceCommunitywise()");
					List<MasterProvinceCommunitywise> province = new ArrayList<>();
					if(masterProvinceCommunitywiseRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(masterProvinceCommunitywiseRequest.getCommunityId(),masterProvinceCommunitywiseRequest.getRoleId()) && masterProvinceCommunitywiseRequest.getIsDefaultFilters()) {
						GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(masterProvinceCommunitywiseRequest.getRoleId(),masterProvinceCommunitywiseRequest.getCommunityId());
						JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
						Set<String> provincekeys = new HashSet<>();
						if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
							for (int i = 0; i < geoLocationFilterData.size(); i++) {
								JSONObject countryObject = geoLocationFilterData.getJSONObject(i);
								Set<String> keys = countryObject.keySet();
								for (String countryDataKeys : keys) {
									//countryData.add(masterCountryCommunitywiseRepository.findByCountrynameAndCommunityId(masterCcountryDataKeys);
									JSONObject provinceObject = countryObject.getJSONObject(countryDataKeys);
									provincekeys.addAll(provinceObject.keySet());

								}
							}
						}
						if(!provincekeys.isEmpty())
						{
							Query query= new Query(Criteria.where("communityId").is(masterProvinceCommunitywiseRequest.getCommunityId()))
									.addCriteria(Criteria.where("provincename").in(provincekeys))
									.addCriteria(Criteria.where("levelId").is(masterProvinceCommunitywiseRequest.getLevelId()))
									.addCriteria(Criteria.where("isActive").is(true));
							query.with(Sort.by(Direction.ASC, "provincename"));
							province = mongoTemplate.find(query,MasterProvinceCommunitywise.class);
						}
						else
						{
							Query query= new Query(Criteria.where("communityId").is(masterProvinceCommunitywiseRequest.getCommunityId()))
									.addCriteria(Criteria.where("levelId").is(masterProvinceCommunitywiseRequest.getLevelId()))
									.addCriteria(Criteria.where("isActive").is(true));
							query.with(Sort.by(Direction.ASC, "provincename"));

							province = mongoTemplate.find(query,MasterProvinceCommunitywise.class);
						}
						if (!CollectionUtils.isEmpty(province) && Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()){
							String data = redisKeyUtils.objectToString(province);
							redisKeyUtils.save(key,data);
							logger.info("MasterServiceImpl - Save data in redis for getMasterProvinceCommunitywise()");
						}
						return province;
					}
					else
					{
					if(masterProvinceCommunitywiseRequest.getCountryId() != null) {
						Sort sort = Sort.by(Sort.Direction.ASC, "provincename");
						province = masterProvinceCommunitywiseRepo
								.findByCommunityIdAndCountryidAndLevelIdAndIsActive(
										masterProvinceCommunitywiseRequest.getCommunityId(),
										masterProvinceCommunitywiseRequest.getCountryId(),
										masterProvinceCommunitywiseRequest.getLevelId(), true,sort);

						if (!CollectionUtils.isEmpty(province) && Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()){
							String data = redisKeyUtils.objectToString(province);
							redisKeyUtils.save(key,data);
							logger.info("MasterServiceImpl - Save data in redis for getMasterProvinceCommunitywise()");
						}
						else{
							asyncImpl.saveDataInCommunityCachingData(jsonString,
									province, RedisKeyUtils.MASTER_PROVINCE_COMMUNITY_WISE_DATA_KEY);
						}
						return province;
					}else {
						Sort sort = Sort.by(Sort.Direction.ASC, "provincename");
						province = masterProvinceCommunitywiseRepo
								.findByCommunityIdAndLevelIdAndIsActive(
										masterProvinceCommunitywiseRequest.getCommunityId(),
										masterProvinceCommunitywiseRequest.getLevelId(), true,sort);

						if (!CollectionUtils.isEmpty(province) && Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()){
							String data = redisKeyUtils.objectToString(province);
							redisKeyUtils.save(key,data);
							logger.info("MasterServiceImpl - Save data in redis for getMasterProvinceCommunitywise()");
						}
						else{
							asyncImpl.saveDataInCommunityCachingData(jsonString,
									province,RedisKeyUtils.MASTER_PROVINCE_COMMUNITY_WISE_DATA_KEY);
						}
						return province;
					}

			}
				}else {
					throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
				}
			}
			else {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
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
	public String updateAndAddMasterCountryCommunityWise(MasterCountryCommunityWiseDTO masterCountryCommunityWiseDTO,
			UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside updateMasterCountryCommunityWise method");
		try {

			if (masterCountryCommunitywiseRepo.existsByCommunityIdAndCountryid(masterCountryCommunityWiseDTO.getCommunityId(),masterCountryCommunityWiseDTO.getCountryid())) {
				// MasterCountryCommunitywise masterCountryCommunitywise = new
				// MasterCountryCommunitywise(masterCountryCommunityWiseDTO.getId(),
				// masterCountryCommunityWiseDTO.getCountryname(),masterCountryCommunityWiseDTO.getCountryisocode(),
				// masterCountryCommunityWiseDTO.getCommunityId(),
				// masterCountryCommunityWiseDTO.getCountryid(),masterCountryCommunityWiseDTO.getLevelId(),
				// masterCountryCommunityWiseDTO.getIsactive(),
				// masterCountryCommunityWiseDTO.getCountryaliasname());
				MasterCountryCommunitywise masterCountryCommunitywise = mongoTemplate
						.findById(masterCountryCommunityWiseDTO.getId(), MasterCountryCommunitywise.class);
				MasterCountryCommunitywise updateCountryCommunitywise = new MasterCountryCommunitywise();
				updateCountryCommunitywise
						.setId(null != masterCountryCommunityWiseDTO.getId() ? masterCountryCommunityWiseDTO.getId()
								: masterCountryCommunitywise.getId());
				updateCountryCommunitywise.setCommunityId(null != masterCountryCommunityWiseDTO.getCommunityId()
						? masterCountryCommunityWiseDTO.getCommunityId()
						: masterCountryCommunitywise.getCommunityId());
				updateCountryCommunitywise
						.setCountryaliasname(null != masterCountryCommunityWiseDTO.getCountryaliasname()
								? masterCountryCommunityWiseDTO.getCountryaliasname()
								: masterCountryCommunitywise.getCountryaliasname());
				updateCountryCommunitywise.setCountryid(null != masterCountryCommunityWiseDTO.getCountryid()
						? masterCountryCommunityWiseDTO.getCountryid()
						: masterCountryCommunitywise.getCountryid());
				updateCountryCommunitywise.setCountryisocode(null != masterCountryCommunityWiseDTO.getCountryisocode()
						? masterCountryCommunityWiseDTO.getCountryisocode()
						: masterCountryCommunitywise.getCountryisocode());
				updateCountryCommunitywise.setCountryname(null != masterCountryCommunityWiseDTO.getCountryname()
						? masterCountryCommunityWiseDTO.getCountryname()
						: masterCountryCommunitywise.getCountryname());
				updateCountryCommunitywise.setIsActive(null != masterCountryCommunityWiseDTO.getIsactive()
						? masterCountryCommunityWiseDTO.getIsactive()
						: masterCountryCommunitywise.getIsActive());
				updateCountryCommunitywise.setLevelId(
						null != masterCountryCommunityWiseDTO.getLevelId() ? masterCountryCommunityWiseDTO.getLevelId()
								: masterCountryCommunitywise.getLevelId());
				updateCountryCommunitywise.setCountryisocode2(null != masterCountryCommunityWiseDTO.getCountryisocode2()
						? masterCountryCommunityWiseDTO.getCountryisocode2()
						: masterCountryCommunitywise.getCountryisocode2());
				updateCountryCommunitywise.setUserName(masterCountryCommunityWiseDTO.getUserName() != null ? masterCountryCommunityWiseDTO.getUserName() : null);
				updateCountryCommunitywise.setCreatedDate(masterCountryCommunityWiseDTO.getCreatedDate() != null ? masterCountryCommunityWiseDTO.getCreatedDate() : new Date());
				updateCountryCommunitywise.setLastModifiedDate(new Date());
				masterCountryCommunitywiseRepo.save(updateCountryCommunitywise);
				redisKeyUtils.deleteDataFromCache(masterCountryCommunityWiseDTO.getCommunityId(), RedisKeyUtils.MASTER_COUNTRY_COMMUNITY_WISE_DATA_KEY, RedisKeyUtils.MASTER_COUNTRY_COMMUNITY_WISE_DATA_KEY);
				return "Country Successfully Update";
			}

			// throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

			else {
				MasterCountryCommunitywise masterCountryCommunitywise = new MasterCountryCommunitywise(
						SequenceGenerator.generateSequence(MasterCountryCommunitywise.SEQUENCE_NAME),
						masterCountryCommunityWiseDTO.getCountryname(),
						masterCountryCommunityWiseDTO.getCountryisocode(),
						masterCountryCommunityWiseDTO.getCommunityId(), masterCountryCommunityWiseDTO.getCountryid(),
						masterCountryCommunityWiseDTO.getLevelId(), masterCountryCommunityWiseDTO.getIsactive(),
						masterCountryCommunityWiseDTO.getCountryaliasname(),
						masterCountryCommunityWiseDTO.getCountryisocode2(),
						masterCountryCommunityWiseDTO.getUserName() != null ? masterCountryCommunityWiseDTO.getUserName() : null,
								new Date(),new Date());

				masterCountryCommunitywiseRepo.save(masterCountryCommunitywise);
				redisKeyUtils.deleteDataFromCache(masterCountryCommunityWiseDTO.getCommunityId(), RedisKeyUtils.MASTER_COUNTRY_COMMUNITY_WISE_DATA_KEY, RedisKeyUtils.MASTER_COUNTRY_COMMUNITY_WISE_DATA_KEY);

				return "Country Successfully Added";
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
	public String updateAndAddMasterProvinceCommunityWise(MasterProvinceCommunityWiseDTO masterProvinceCommunityWiseDTO,
			UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside updateMasterProvinceCommunityWise method");
		try {

			if (masterProvinceCommunitywiseRepo.existsByCommunityIdAndCountryidAndProvinceid(masterProvinceCommunityWiseDTO.getCommunityId(),masterProvinceCommunityWiseDTO.getCountryid(),masterProvinceCommunityWiseDTO.getProvinceid())) {
				// MasterCountryCommunitywise masterCountryCommunitywise = new
				// MasterCountryCommunitywise(masterCountryCommunityWiseDTO.getId(),
				// masterCountryCommunityWiseDTO.getCountryname(),masterCountryCommunityWiseDTO.getCountryisocode(),
				// masterCountryCommunityWiseDTO.getCommunityId(),
				// masterCountryCommunityWiseDTO.getCountryid(),masterCountryCommunityWiseDTO.getLevelId(),
				// masterCountryCommunityWiseDTO.getIsactive(),
				// masterCountryCommunityWiseDTO.getCountryaliasname());
				MasterProvinceCommunitywise masterCountryCommunitywise = mongoTemplate
						.findById(masterProvinceCommunityWiseDTO.getId(), MasterProvinceCommunitywise.class);
				MasterProvinceCommunitywise updateCountryCommunitywise = new MasterProvinceCommunitywise();
				updateCountryCommunitywise
						.setId(null != masterProvinceCommunityWiseDTO.getId() ? masterProvinceCommunityWiseDTO.getId()
								: masterCountryCommunitywise.getId());
				updateCountryCommunitywise.setCommunityId(null != masterProvinceCommunityWiseDTO.getCommunityId()
						? masterProvinceCommunityWiseDTO.getCommunityId()
						: masterCountryCommunitywise.getCommunityId());
				updateCountryCommunitywise
						.setProvincealiasname(null != masterProvinceCommunityWiseDTO.getProvincealiasname()
								? masterProvinceCommunityWiseDTO.getProvincealiasname()
								: masterCountryCommunitywise.getProvincealiasname());
				updateCountryCommunitywise.setCountryid(null != masterProvinceCommunityWiseDTO.getCountryid()
						? masterProvinceCommunityWiseDTO.getCountryid()
						: masterCountryCommunitywise.getCountryid());
				updateCountryCommunitywise.setCountryName(masterProvinceCommunityWiseDTO.getCountryName() != null ? masterProvinceCommunityWiseDTO.getCountryName() : null);
				updateCountryCommunitywise
						.setProvinceisocode(null != masterProvinceCommunityWiseDTO.getProvinceisocode()
								? masterProvinceCommunityWiseDTO.getProvinceisocode()
								: masterCountryCommunitywise.getProvinceisocode());
				updateCountryCommunitywise.setProvincename(null != masterProvinceCommunityWiseDTO.getProvincename()
						? masterProvinceCommunityWiseDTO.getProvincename()
						: masterCountryCommunitywise.getProvincename());
				updateCountryCommunitywise.setIsActive(null != masterProvinceCommunityWiseDTO.getIsActive()
						? masterProvinceCommunityWiseDTO.getIsActive()
						: masterCountryCommunitywise.getIsActive());
				updateCountryCommunitywise.setLevelId(null != masterProvinceCommunityWiseDTO.getLevelId()
						? masterProvinceCommunityWiseDTO.getLevelId()
						: masterCountryCommunitywise.getLevelId());
				updateCountryCommunitywise
				.setProvinceisocode2(null != masterProvinceCommunityWiseDTO.getProvinceisocode2()
						? masterProvinceCommunityWiseDTO.getProvinceisocode2()
						: masterCountryCommunitywise.getProvinceisocode2());
				updateCountryCommunitywise.setUserName(masterProvinceCommunityWiseDTO.getUserName() != null ?  masterProvinceCommunityWiseDTO.getUserName() : null);
				updateCountryCommunitywise.setCreatedDate(masterProvinceCommunityWiseDTO.getCreatedDate() != null ? masterProvinceCommunityWiseDTO.getCreatedDate() : new Date());
				updateCountryCommunitywise.setLastModifiedDate(new Date());
				masterProvinceCommunitywiseRepo.save(updateCountryCommunitywise);
				redisKeyUtils.deleteDataFromCache(masterProvinceCommunityWiseDTO.getCommunityId(), RedisKeyUtils.MASTER_PROVINCE_COMMUNITY_WISE_DATA_KEY, RedisKeyUtils.MASTER_PROVINCE_COMMUNITY_WISE_DATA_KEY);

				return "Province Successfully Update";
			}

			// throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			else {
				MasterProvinceCommunitywise masterProvinceCommunitywise = new MasterProvinceCommunitywise(
						SequenceGenerator.generateSequence(MasterProvinceCommunitywise.SEQUENCE_NAME),
						masterProvinceCommunityWiseDTO.getProvincename(),
						masterProvinceCommunityWiseDTO.getProvinceid(),
						masterProvinceCommunityWiseDTO.getProvinceisocode(),
						masterProvinceCommunityWiseDTO.getCommunityId(), masterProvinceCommunityWiseDTO.getCountryid(),
						masterProvinceCommunityWiseDTO.getCountryName() != null ? masterProvinceCommunityWiseDTO.getCountryName() : null,
						masterProvinceCommunityWiseDTO.getLevelId(), masterProvinceCommunityWiseDTO.getIsActive(),
						masterProvinceCommunityWiseDTO.getProvincealiasname(),
						masterProvinceCommunityWiseDTO.getProvinceisocode2(),
						masterProvinceCommunityWiseDTO.getUserName() != null ? masterProvinceCommunityWiseDTO.getUserName() : null ,
								new Date(), new Date());

				masterProvinceCommunitywiseRepo.save(masterProvinceCommunitywise);
				redisKeyUtils.deleteDataFromCache(masterProvinceCommunityWiseDTO.getCommunityId(), RedisKeyUtils.MASTER_PROVINCE_COMMUNITY_WISE_DATA_KEY, RedisKeyUtils.MASTER_PROVINCE_COMMUNITY_WISE_DATA_KEY);

				return "Province Successfully Added";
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
	public JSONArray getMasterLocationDataUsingCommunityId(
			GetMasterLocationDataUsingCommunityIdRequest getMasterLocationDataUsingCommunityIdRequest,
			UserDTO userDTO) {
		try {
			JSONObject countryObject = new JSONObject();
			JSONObject provinceObject = new JSONObject();
			JSONArray districtArray = new JSONArray();
			JSONArray countryArray = new JSONArray();
			List<Long> countryIds = new LinkedList<>();

			if (Objects.nonNull(getMasterLocationDataUsingCommunityIdRequest.getCommunityId())) {
				if (Objects.isNull(getMasterLocationDataUsingCommunityIdRequest.getCountryIds())
						|| getMasterLocationDataUsingCommunityIdRequest.getCountryIds().size() == 0)
					countryIds = getAllCountryIdsMappedToCommunityId(getMasterLocationDataUsingCommunityIdRequest);
				else
					countryIds = getSpecificCountryIdsMappedToCommunityId(getMasterLocationDataUsingCommunityIdRequest);

				if (countryIds != null && countryIds.size() > 0) {
					for (Long countryPrimaryId : countryIds) {
						MasterCountryCommunitywise masterCountryData = masterCountryCommunitywiseRepo
								.findById(countryPrimaryId).get();
						List<MasterProvinceCommunitywise> masterProvinceList = masterProvinceCommunitywiseRepo
								.findByCommunityIdAndCountryidAndIsActive(
										getMasterLocationDataUsingCommunityIdRequest.getCommunityId(),
										masterCountryData.getCountryid(), true);
						provinceObject = new JSONObject();
						for (MasterProvinceCommunitywise provinceData : masterProvinceList) {
							List<MasterDistrictCommunitywise> masterDistrictList = masterDistrictCommunitywiseRepo
									.findByCommunityIdAndCountryidAndProvinceidAndIsActive(
											getMasterLocationDataUsingCommunityIdRequest.getCommunityId(),
											masterCountryData.getCountryid(), provinceData.getProvinceid(), true);
							districtArray = new JSONArray();
							for (MasterDistrictCommunitywise masterDistrict : masterDistrictList) {
								if (masterDistrict.getDistrictname() != null) {
									if (masterDistrict.getDistrictaliasname() != null
											&& masterDistrict.getDistrictaliasname().size() > 0) {
										String aliasName = "";
										for (int a = 0; a < masterDistrict.getDistrictaliasname().size(); a++) {
											if (!masterDistrict.getDistrictaliasname().get(a).equals(""))
												aliasName += masterDistrict.getDistrictaliasname().get(a) + ",";
										}
										if (aliasName != null && !"".equalsIgnoreCase(aliasName)
												&& aliasName.length() > 0) {
											aliasName = aliasName.substring(0, aliasName.length() - 1);
											districtArray.add(masterDistrict.getDistrictname() + "@#"
													+ masterDistrict.getDistrictisocode() + "@#" + aliasName);
										} else {
											districtArray.add(masterDistrict.getDistrictname() + "@#"
													+ masterDistrict.getDistrictisocode() + "@#"
													+ masterDistrict.getDistrictname());
										}
									} else {
										districtArray.add(masterDistrict.getDistrictname() + "@#"
												+ masterDistrict.getDistrictisocode() + "@#"
												+ masterDistrict.getDistrictname());
									}
								}
							}
							if (provinceData.getProvincealiasname() != null
									&& provinceData.getProvincealiasname().size() > 0) {
								String aliasName = "";
								for (int a = 0; a < provinceData.getProvincealiasname().size(); a++) {
									if (!provinceData.getProvincealiasname().get(a).equals(""))
										aliasName += provinceData.getProvincealiasname().get(a) + ",";
								}
								if (aliasName != null && !"".equalsIgnoreCase(aliasName) && aliasName.length() > 0) {
									aliasName = aliasName.substring(0, aliasName.length() - 1);
									provinceObject.put(provinceData.getProvincename() + "@#"
											+ provinceData.getProvinceisocode() + "@#" + aliasName, districtArray);
								} else {
									provinceObject.put(provinceData.getProvincename() + "@#"
											+ provinceData.getProvinceisocode() + "@#" + provinceData.getProvincename(),
											districtArray);
								}
							} else {
								provinceObject.put(provinceData.getProvincename() + "@#"
										+ provinceData.getProvinceisocode() + "@#" + provinceData.getProvincename(),
										districtArray);
							}

						}
						if (masterCountryData.getCountryaliasname() != null
								&& masterCountryData.getCountryaliasname().size() > 0) {
							String aliasName = "";
							for (int a = 0; a < masterCountryData.getCountryaliasname().size(); a++) {
								if (!masterCountryData.getCountryaliasname().get(a).equals(""))
									aliasName += masterCountryData.getCountryaliasname().get(a) + ",";
							}
							if (aliasName != null && !"".equalsIgnoreCase(aliasName) && aliasName.length() > 0) {
								aliasName = aliasName.substring(0, aliasName.length() - 1);
								countryObject.put(
										masterCountryData.getCountryname() + "@#"
												+ masterCountryData.getCountryisocode() + "@#" + aliasName,
										provinceObject);
							} else {
								countryObject.put(masterCountryData.getCountryname() + "@#"
										+ masterCountryData.getCountryisocode() + "@#"
										+ masterCountryData.getCountryname(), provinceObject);
							}
						} else {
							countryObject.put(masterCountryData.getCountryname() + "@#"
									+ masterCountryData.getCountryisocode() + "@#" + masterCountryData.getCountryname(),
									provinceObject);
						}
					}
					countryArray.add(countryObject);
				}
				return countryArray;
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

	private List<Long> getSpecificCountryIdsMappedToCommunityId(
			GetMasterLocationDataUsingCommunityIdRequest getMasterLocationDataUsingCommunityIdRequest) {
		List<Long> countryIdsMappedToCommunityId = new ArrayList<>();
		try {
			List<MasterCountryCommunitywise> masterCountryCommunityWiseList = masterCountryCommunitywiseRepo
					.findByCommunityIdAndLevelIdAndIsActiveAndCountryidIn(
							getMasterLocationDataUsingCommunityIdRequest.getCommunityId(), 1, true,
							getMasterLocationDataUsingCommunityIdRequest.getCountryIds());
			for (MasterCountryCommunitywise masterCountryCommunitywise : masterCountryCommunityWiseList) {
				countryIdsMappedToCommunityId.add(masterCountryCommunitywise.getId());
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return countryIdsMappedToCommunityId;
	}

	private List<Long> getAllCountryIdsMappedToCommunityId(
			GetMasterLocationDataUsingCommunityIdRequest getMasterLocationDataUsingCommunityIdRequest) {
		List<Long> countryIdsMappedToCommunityId = new ArrayList<>();
		try {
			List<MasterCountryCommunitywise> masterCountryCommunityWiseList = masterCountryCommunitywiseRepo
					.findByCommunityIdAndLevelIdAndIsActive(
							getMasterLocationDataUsingCommunityIdRequest.getCommunityId(), 1, true);
			for (MasterCountryCommunitywise masterCountryCommunitywise : masterCountryCommunityWiseList) {
				countryIdsMappedToCommunityId.add(masterCountryCommunitywise.getId());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return countryIdsMappedToCommunityId;
	}

	@Override
	public String updateAndAddMasterDistrictCommunityWise(MasterDistrictCommunityWiseDTO masterDistrictCommunityWiseDTO,
			UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside updateMasterDistrictCommunityWise method");
		try {

			if (masterDistrictCommunitywiseRepo.existsByCommunityIdAndCountryidAndProvinceidAndDistrictid(masterDistrictCommunityWiseDTO.getCommunityId(),
					masterDistrictCommunityWiseDTO.getCountryid(),masterDistrictCommunityWiseDTO.getProvinceid(),masterDistrictCommunityWiseDTO.getDistrictid())) {
				// MasterCountryCommunitywise masterCountryCommunitywise = new
				// MasterCountryCommunitywise(masterCountryCommunityWiseDTO.getId(),
				// masterCountryCommunityWiseDTO.getCountryname(),masterCountryCommunityWiseDTO.getCountryisocode(),
				// masterCountryCommunityWiseDTO.getCommunityId(),
				// masterCountryCommunityWiseDTO.getCountryid(),masterCountryCommunityWiseDTO.getLevelId(),
				// masterCountryCommunityWiseDTO.getIsactive(),
				// masterCountryCommunityWiseDTO.getCountryaliasname());
				MasterDistrictCommunitywise masterDistrictCommunitywise = mongoTemplate
						.findById(masterDistrictCommunityWiseDTO.getId(), MasterDistrictCommunitywise.class);
				MasterDistrictCommunitywise updateDistrictCommunitywise = new MasterDistrictCommunitywise();
				updateDistrictCommunitywise
						.setId(null != masterDistrictCommunityWiseDTO.getId() ? masterDistrictCommunityWiseDTO.getId()
								: masterDistrictCommunitywise.getId());
				updateDistrictCommunitywise.setCommunityId(null != masterDistrictCommunityWiseDTO.getCommunityId()
						? masterDistrictCommunityWiseDTO.getCommunityId()
						: masterDistrictCommunitywise.getCommunityId());
				updateDistrictCommunitywise
						.setDistrictaliasname(null != masterDistrictCommunityWiseDTO.getDistrictaliasname()
								? masterDistrictCommunityWiseDTO.getDistrictaliasname()
								: masterDistrictCommunitywise.getDistrictaliasname());
				updateDistrictCommunitywise.setCountryid(null != masterDistrictCommunityWiseDTO.getCountryid()
						? masterDistrictCommunityWiseDTO.getCountryid()
						: masterDistrictCommunitywise.getCountryid());
				updateDistrictCommunitywise.setCountryName(masterDistrictCommunityWiseDTO.getCountryName() != null ? masterDistrictCommunityWiseDTO.getCountryName() : null);
				updateDistrictCommunitywise.setProvinceid(null != masterDistrictCommunityWiseDTO.getProvinceid()
						? masterDistrictCommunityWiseDTO.getProvinceid()
						: masterDistrictCommunitywise.getProvinceid());
				updateDistrictCommunitywise.setProvinceName(masterDistrictCommunityWiseDTO.getProvinceName() != null ? masterDistrictCommunityWiseDTO.getProvinceName() : null);
				updateDistrictCommunitywise.setDistrictid(null != masterDistrictCommunityWiseDTO.getDistrictid()
						? masterDistrictCommunityWiseDTO.getDistrictid()
						: masterDistrictCommunitywise.getDistrictid());
				updateDistrictCommunitywise
						.setDistrictisocode(null != masterDistrictCommunityWiseDTO.getDistrictisocode()
								? masterDistrictCommunityWiseDTO.getDistrictisocode()
								: masterDistrictCommunitywise.getDistrictisocode());
				updateDistrictCommunitywise.setDistrictname(null != masterDistrictCommunityWiseDTO.getDistrictname()
						? masterDistrictCommunityWiseDTO.getDistrictname()
						: masterDistrictCommunitywise.getDistrictname());
				updateDistrictCommunitywise.setIsActive(null != masterDistrictCommunityWiseDTO.getIsActive()
						? masterDistrictCommunityWiseDTO.getIsActive()
						: masterDistrictCommunitywise.getIsActive());
				updateDistrictCommunitywise.setLevelId(null != masterDistrictCommunityWiseDTO.getLevelId()
						? masterDistrictCommunityWiseDTO.getLevelId()
						: masterDistrictCommunitywise.getLevelId());
				updateDistrictCommunitywise
				.setDistrictisocode2(null != masterDistrictCommunityWiseDTO.getDistrictisocode2()
						? masterDistrictCommunityWiseDTO.getDistrictisocode2()
						: masterDistrictCommunitywise.getDistrictisocode2());
				updateDistrictCommunitywise.setUserName(masterDistrictCommunityWiseDTO.getUserName() != null ? masterDistrictCommunityWiseDTO.getUserName() : null);
				updateDistrictCommunitywise.setCreatedDate(masterDistrictCommunityWiseDTO.getCreatedDate() != null ? masterDistrictCommunityWiseDTO.getCreatedDate() : null);
				updateDistrictCommunitywise.setLastModifiedDate(new Date());
				masterDistrictCommunitywiseRepo.save(updateDistrictCommunitywise);
				return "District Successfully Update";
			}

			// throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			else {
				MasterDistrictCommunitywise masterDistrictCommunitywise = new MasterDistrictCommunitywise(
						SequenceGenerator.generateSequence(MasterDistrictCommunitywise.SEQUENCE_NAME),
						masterDistrictCommunityWiseDTO.getDistrictname(),
						masterDistrictCommunityWiseDTO.getDistrictid(),
						masterDistrictCommunityWiseDTO.getDistrictisocode(),
						masterDistrictCommunityWiseDTO.getCommunityId(),
						masterDistrictCommunityWiseDTO.getCountryid(),
						masterDistrictCommunityWiseDTO.getCountryName() != null ? masterDistrictCommunityWiseDTO.getCountryName() : null,
						masterDistrictCommunityWiseDTO.getProvinceid(),
						masterDistrictCommunityWiseDTO.getProvinceName() != null ? masterDistrictCommunityWiseDTO.getProvinceName() : null,
						masterDistrictCommunityWiseDTO.getLevelId(),
						masterDistrictCommunityWiseDTO.getIsActive(),
						masterDistrictCommunityWiseDTO.getDistrictaliasname(),
						masterDistrictCommunityWiseDTO.getDistrictisocode2(),
						masterDistrictCommunityWiseDTO.getUserName() != null ? masterDistrictCommunityWiseDTO.getUserName() : null,
						new Date(),new Date()		);

				masterDistrictCommunitywiseRepo.save(masterDistrictCommunitywise);
				return "District Successfully Added";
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
	public List<MasterDistrictCommunitywise> getMasterDistrictCommunitywise(
			MasterDistrictCommunitywiseRequest masterDistrictCommunitywiseRequest, UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside getMasterDistrictCommunitywise method");

		try {
			if (masterDistrictCommunitywiseRequest.getCommunityId() != null) {
				List<MasterDistrictCommunitywise> district = new ArrayList<>();
				if(masterDistrictCommunitywiseRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(masterDistrictCommunitywiseRequest.getCommunityId(),masterDistrictCommunitywiseRequest.getRoleId()) && masterDistrictCommunitywiseRequest.getIsDefaultFilters()) {
					GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(masterDistrictCommunitywiseRequest.getRoleId(),masterDistrictCommunitywiseRequest.getCommunityId());
					JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
					Set<String> districtKeys = new HashSet<>();
					if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
						for (int i = 0; i < geoLocationFilterData.size(); i++) {
							JSONObject countryObject = geoLocationFilterData.getJSONObject(i);
							Set<String> keys = countryObject.keySet();
							for (String countryDataKeys : keys) {
								//countryData.add(masterCountryCommunitywiseRepository.findByCountrynameAndCommunityId(masterCcountryDataKeys);
								JSONObject provinceObject = countryObject.getJSONObject(countryDataKeys);
								if(Objects.nonNull(provinceObject) && provinceObject.size()>0)
								{
								JSONArray districtArray = provinceObject.getJSONArray(masterDistrictCommunitywiseRequest.getProvincename());
								for (int k = 0; k < districtArray.size(); k++) {
									districtKeys.add(districtArray.getString(k));
									
								}
								if(districtKeys!=null && !districtKeys.isEmpty()) {
									Query query= new Query(Criteria.where("communityId").is(masterDistrictCommunitywiseRequest.getCommunityId()))
											.addCriteria(Criteria.where("districtname").in(districtKeys))
											.addCriteria(Criteria.where("isActive").is(true));
									district = mongoTemplate.find(query,MasterDistrictCommunitywise.class);
									return district;
									}
									else {
										district = masterDistrictCommunitywiseRepo
												.findByCommunityIdAndCountryidAndProvinceidAndIsActive(
														masterDistrictCommunitywiseRequest.getCommunityId(),
														masterDistrictCommunitywiseRequest.getCountryId(),
														masterDistrictCommunitywiseRequest.getProvinceId(), true);
										return district;
									}
							}
								else
									{
									district = masterDistrictCommunitywiseRepo
											.findByCommunityIdAndCountryidAndProvinceidAndIsActive(
													masterDistrictCommunitywiseRequest.getCommunityId(),
													masterDistrictCommunitywiseRequest.getCountryId(),
													masterDistrictCommunitywiseRequest.getProvinceId(), true);
									return district;
									}
									}
						}
					}

					district = masterDistrictCommunitywiseRepo
							.findByCommunityIdAndCountryidAndProvinceidAndIsActive(
									masterDistrictCommunitywiseRequest.getCommunityId(),
									masterDistrictCommunitywiseRequest.getCountryId(),
									masterDistrictCommunitywiseRequest.getProvinceId(), true);
				
					return district;
		        }
			else{
				if(masterDistrictCommunitywiseRequest.getCountryId() != null && masterDistrictCommunitywiseRequest.getProvinceId() != null) {
					district = masterDistrictCommunitywiseRepo
							.findByCommunityIdAndCountryidAndProvinceidAndIsActive(
									masterDistrictCommunitywiseRequest.getCommunityId(),
									masterDistrictCommunitywiseRequest.getCountryId(),
									masterDistrictCommunitywiseRequest.getProvinceId(), true);

						return district;
				}else {
					district = masterDistrictCommunitywiseRepo
							.findByCommunityIdAndLevelIdAndIsActive(
									masterDistrictCommunitywiseRequest.getCommunityId(),
									masterDistrictCommunitywiseRequest.getLevelId(), true);

						return district;
				}
			}
			} else {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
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
	public String addOrganizationForCommunity(AddOrganizationForCommunityRequest addOrganizationForCommunityRequest,
			UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside addOrganizationForCommunity method");

		try {
			if (addOrganizationForCommunityRequest.getCommunityId() != null
					&& addOrganizationForCommunityRequest.getName() != null) {
				if (!masterOrganizationRepository.existsByCommunityIdAndName(
						addOrganizationForCommunityRequest.getCommunityId(),
						addOrganizationForCommunityRequest.getName())) {
					MasterOrganization masterOrganization = new MasterOrganization(
							SequenceGenerator.generateSequence(MasterOrganization.SEQUENCE_NAME),
							addOrganizationForCommunityRequest.getCommunityId(),
							addOrganizationForCommunityRequest.getName(),
							addOrganizationForCommunityRequest.getLogoURL(),
							addOrganizationForCommunityRequest.getWebsite(),
							addOrganizationForCommunityRequest.getIsActive(), new Date(), new Date(), "Admin", "Admin");
					masterOrganizationRepository.save(masterOrganization);
					return "Organization Added Successfully";
				}
				throw new BadRequestException(ErrorMessages.DUPLICATE_ENTRY);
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
	public String updateOrganizationForCommunity(
			UpdateOrganizationForCommunityRequest updateOrganizationForCommunityRequest, UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside updateOrganizationForCommunity method");

		try {
			if (updateOrganizationForCommunityRequest.getId() != null
					&& updateOrganizationForCommunityRequest.getCommunityId() != null
					&& updateOrganizationForCommunityRequest.getName() != null) {
				MasterOrganization masterOrganization = masterOrganizationRepository
						.findById(updateOrganizationForCommunityRequest.getId()).get();

				List<Long> organizationIds = new ArrayList<>();

				List<MasterOrganization> masterOrganizationList = masterOrganizationRepository
						.findByCommunityIdAndNameAndIsActiveTrue(updateOrganizationForCommunityRequest.getCommunityId(),
								updateOrganizationForCommunityRequest.getName());

				for (MasterOrganization masterOrganizations : masterOrganizationList) {
					organizationIds.add(masterOrganizations.getId());
				}

				if ((Objects.nonNull(organizationIds) && organizationIds.size() == 0)
						|| organizationIds.contains(masterOrganization.getId())) {
					masterOrganization.setName(updateOrganizationForCommunityRequest.getName());
					masterOrganization.setLogo(updateOrganizationForCommunityRequest.getLogoURL());
					masterOrganization.setWebsite(updateOrganizationForCommunityRequest.getWebsite());
					masterOrganizationRepository.save(masterOrganization);
					return "Organization Updated Successfully";
				}
				throw new BadRequestException(ErrorMessages.DUPLICATE_ENTRY);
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
	public GetOrganizationForCommunityResponse getOrganizationForCommunity(
			GetOrganizationForCommunityRequest getOrganizationForCommunityRequest, UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside getOrganizationForCommunity method");
		GetOrganizationForCommunityResponse getOrganizationForCommunityResponse = new GetOrganizationForCommunityResponse();
		try {
			if (getOrganizationForCommunityRequest.getCommunityId() != null) {
				List<MasterOrganization> masterOrganizationList = masterOrganizationRepository
						.findByCommunityId(getOrganizationForCommunityRequest.getCommunityId());
				getOrganizationForCommunityResponse.setMasterOrganizationList(masterOrganizationList);
				return getOrganizationForCommunityResponse;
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
	public String updateProgramForCommunity(UpdateProgramForCommunityRequest updateProgramForCommunityRequest,
			UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside updateProgramForCommunity method");

		try {
			if (updateProgramForCommunityRequest.getId() != null
					&& updateProgramForCommunityRequest.getProgramName() != null
					&& updateProgramForCommunityRequest.getIsActive() != null) {

				if (masterProgramRepository.existsById(updateProgramForCommunityRequest.getId()))

				{
					MasterProgram masterProgram = masterProgramRepository
							.findById(updateProgramForCommunityRequest.getId()).get();

					masterProgram.setProgramName(updateProgramForCommunityRequest.getProgramName());
					masterProgram.setIsActive(updateProgramForCommunityRequest.getIsActive());
					masterProgramRepository.save(masterProgram);
					return "Successfully updated";
				} else {
					return "Data Not Found for given id";
				}
			}
			return "Not updated";
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
//    @Cacheable("getProgarmFirebaseCounter")
	@Override
	public Map<String, Long> getProgarmFirebaseCounter(
			GetProgarmFirebaseCounterRequest getProgarmFirebaseCounterRequest, UserDTO userDTO) {
		logger.info("MasterServiceImpl - Inside getProgarmFirebaseCounter method");
		try {
			Map<String, Long> counterMap = new HashMap<String, Long>();
			if (getProgarmFirebaseCounterRequest.getCommunityId() != null) {
				
				ServerConfiguration serverConfig = serverconfigurationRepo.findById(getProgarmFirebaseCounterRequest.getCommunityId()).get(0);
				if(serverConfig!=null) {
				JSONObject json = null;
				BufferedReader reader = null;
				//BufferedReader secondReader = null;
				try {
					reader = new BufferedReader(
							new InputStreamReader(((HttpURLConnection) (new URL(serverConfig.getDatabaseURL() +"/"
									+ getProgarmFirebaseCounterRequest.getCommunityId() + "/user_usage.json"))
									.openConnection()).getInputStream(), Charset.forName("UTF-8")));

				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
//				try {
//					secondReader = new BufferedReader(
//							new InputStreamReader(((HttpURLConnection) (new URL(serverConfig.getDatabaseURL()
//									+ getProgarmFirebaseCounterRequest.getCommunityId() + "/peer.json"))
//									.openConnection()).getInputStream(), Charset.forName("UTF-8")));
//
//				} catch (IOException e) {
//					// TODO Auto-generated catch block
//					e.printStackTrace();
//				}

				StringBuilder sb = new StringBuilder();
				try {
					for (int c; (c = reader.read()) >= 0;)
						sb.append((char) c);

				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
//				StringBuilder sbb = new StringBuilder();
//				try {
//					for (int c; (c = secondReader.read()) >= 0;)
//						sbb.append((char) c);
//
//				} catch (IOException e) {
//					// TODO Auto-generated catch block
//					e.printStackTrace();
//				}
				String response = sb.toString();
			//	String secondResponse = sbb.toString();
				String chatString;
				ZonedDateTime userStartTime = null;
				ZonedDateTime userEndTime = null;

				Long overallinformationCount = (long) 0;
				Long overallChatCount = (long) 0;
				Long nearMeCount = (long) 0;
				boolean chatFlag = false;
				boolean infoFlag = false;
				boolean nearMeFlag = false;
				boolean timeFlag = false;
				long epoch;
				String epochString = null;
				//Set<String> chatCounter=new HashSet<>();
				//String innkey2=null;

				if (getProgarmFirebaseCounterRequest.getDateFilter()!=null &&(getProgarmFirebaseCounterRequest.getDateFilter().getFrom() != null
						&& getProgarmFirebaseCounterRequest.getDateFilter().getTo() != null)) {

					userStartTime = Instant
							.ofEpochMilli(getProgarmFirebaseCounterRequest.getDateFilter().getFrom().getTime())
							.atZone(ZoneId.systemDefault());
					userEndTime = Instant
							.ofEpochMilli(getProgarmFirebaseCounterRequest.getDateFilter().getTo().getTime())
							.atZone(ZoneId.systemDefault());

					timeFlag = true;
				}

				if (Objects.nonNull(response) && !"null".equalsIgnoreCase(response)) {
					json = JSONObject.fromObject(response);

					for (Object key : json.keySet()) {

						JSONObject obj1 = json.getJSONObject((String) key);

						for (Object inkey : obj1.keySet()) {
							
							
//							if (infoFlag == true && nearMeFlag == true) {
//								break;
//							}
							
							if (chatFlag == true && infoFlag == true && nearMeFlag == true) {
								break;
							}

							JSONObject innkey = obj1.getJSONObject((String) inkey);

							if (chatFlag == false && "chat".equalsIgnoreCase(innkey.getString("module"))) {

								if (timeFlag == true) {
									epochString = innkey.get("timestamp").toString();
									epoch = Long.valueOf(epochString);
									ZonedDateTime firebaseTime = Instant.ofEpochMilli(epoch)
											.atZone(ZoneId.systemDefault());
									if (firebaseTime.isAfter(userStartTime) && firebaseTime.isBefore(userEndTime)) {
										overallChatCount++;
										chatFlag = true;
									}
								} else {
									overallChatCount++;
									chatFlag = true;
								}

							}

							if (infoFlag == false && ("Information".equalsIgnoreCase(innkey.getString("module")) || "Get To Know Your Rights".equalsIgnoreCase(innkey.getString("module"))
									)) {

								if (timeFlag == true) {
									epochString = innkey.get("timestamp").toString();
									epoch = Long.valueOf(epochString);
									ZonedDateTime firebaseTime = Instant.ofEpochMilli(epoch)
											.atZone(ZoneId.systemDefault());
									if (firebaseTime.isAfter(userStartTime) && firebaseTime.isBefore(userEndTime)) {
										overallinformationCount++;
										infoFlag = true;
									}
								} else {
									overallinformationCount++;
									infoFlag = true;
								}
							}

					
					
					if (nearMeFlag == false && "Nearme".equalsIgnoreCase(innkey.getString("module")))
						{

						if (timeFlag == true) {
							epochString = innkey.get("timestamp").toString();
							epoch = Long.valueOf(epochString);
							ZonedDateTime firebaseTime = Instant.ofEpochMilli(epoch)
									.atZone(ZoneId.systemDefault());
							if (firebaseTime.isAfter(userStartTime) && firebaseTime.isBefore(userEndTime)) {
								nearMeCount++;
								nearMeFlag = true;
							}
						} else {
							nearMeCount++;
							nearMeFlag = true;
						}
					}

					
				}
				chatFlag = false;
				infoFlag = false;
				nearMeFlag = false;

			}
				}
				
//				if (Objects.nonNull(secondResponse) && !secondResponse.equalsIgnoreCase("null")) {
//					
//					JSONObject secondJson = JSONObject.fromObject(secondResponse);
//					if (timeFlag == true) {
//					
//					for (Object key : secondJson.keySet()) {
//
//						JSONObject obj2 = secondJson.getJSONObject((String) key);
//
//						for (Object inkey2 : obj2.keySet()) {
//							JSONObject innkey3 = obj2.getJSONObject((String) inkey2);
//							
//							 
//								epochString = innkey3.get("timestamp").toString();
//								System.out.println(epochString);
//								epoch = Long.valueOf(epochString);
//								ZonedDateTime firebaseTime = Instant.ofEpochMilli(epoch)
//										.atZone(ZoneId.systemDefault());
//								if (firebaseTime.isAfter(userStartTime) && firebaseTime.isBefore(userEndTime)) {
//									
//									//chatString = secondJson.getJSONObject((String) key).toString();
//									
//									//secondJson.g
//									//overallinformationCount++;
//									//infoFlag = true;
//									//for (Object key2 : secondJson.keySet()) {
//
//										chatString = key.toString();
//										//System.out.println(chatString);										
//										String[] words = chatString.split("-");
//									
//									    for (String str : words) {
//									      //System.out.println(str);
//									      chatCounter.add(str);
//									     
//									      
//									    }
//									    break;
//								//}
//							} 
//						}
//					}
//					}
//							else {
//								//chatString = secondJson.getJSONObject((String) key).toString();
//								//for (Object key2 : secondJson.keySet()) {
//
//									//chatString = secondJson.getJSONObject((String) key).toString();
//								for(Object obj : secondJson.keySet())	{
//								chatString = obj.toString();
//									//System.out.println(chatString);										
//									String[] words = chatString.split("-");
//								
//								    for (String str : words) {
//								      System.out.println(str);
//								      chatCounter.add(str);
//								      
//								    }
//							//}
//							}
//							}
//							
//						}
					
				
			
				
						
					
					//System.out.println(chatCounter);
				
				counterMap.put("uniqueInfoCount", overallinformationCount);
				counterMap.put("uniqueChatCount", overallChatCount);
				counterMap.put("uniqueNearMeCount", nearMeCount);
				//counterMap.put("uniqueChatCount", Long.valueOf(chatCounter.size()));

				return counterMap;
			
				}else {
				
				counterMap.put("CommunityId = null", (long) 0);
				return counterMap;
			}
				
				
			}else {
				
				counterMap.put("CommunityId = null", (long) 0);
				return counterMap;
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
    
    //@Scheduled(cron = "0 0 0/1 * * *")
//    @CacheEvict(value = { "getProgarmFirebaseCounter"},allEntries = true)
	@Override
	public String removegetProgarmFirebaseCounterFromCache() {
		logger.error("cache evict for getProgarmFirebaseCounter api call");
		return "getProgarmFirebaseCounter Removal Done";
	}

	@Override
	public MasterService save(MasterService masterService) {
		redisKeyUtils.delete(RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY,masterService.getCommunityId());
		return masterServiceRepository.save(masterService);
	}

	@Override
	public Map<String, Map<String, Map<String, Object>>> getUserDatafromFirebase(
	        GetUserDatafromFirebaseRequest getUserDatafromFirebaseRequest, UserDTO userDTO) {
	    logger.info("UserServiceImpl - Inside getUserDatafromFirebase method");

	    try {
	        Map<String, Map<String, Map<String, Object>>> userDataMap = new HashMap<>();

	        if (getUserDatafromFirebaseRequest.getCommunityId() != null) {
	            ServerConfiguration serverConfig = serverconfigurationRepo.findById(getUserDatafromFirebaseRequest.getCommunityId()).get(0);

	            if (serverConfig != null) {
	                URL url = new URL(serverConfig.getDatabaseURL() + "/" + getUserDatafromFirebaseRequest.getCommunityId() + "/rewards/points.json");
	                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

	                try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
	                    StringBuilder sb = new StringBuilder();
	                    int c;
	                    while ((c = reader.read()) != -1) {
	                        sb.append((char) c);
	                    }
	                    String response = sb.toString();

	                    if (response != null && !"null".equalsIgnoreCase(response)) {
	                        JSONObject json = JSONObject.fromObject(response);

	                        ZonedDateTime userStartTime = getUserDatafromFirebaseRequest.getDateFilter() != null ? getUserDatafromFirebaseRequest.getDateFilter().getFrom().toInstant().atZone(ZoneId.systemDefault()) : null;
	                        ZonedDateTime userEndTime = getUserDatafromFirebaseRequest.getDateFilter() != null ? getUserDatafromFirebaseRequest.getDateFilter().getTo().toInstant().atZone(ZoneId.systemDefault()) : null;

	                        for (Object keyObj : json.keySet()) {
	                            String userId = (String) keyObj;
	                            JSONObject userComponents = json.getJSONObject(userId);

	                            Map<String, Map<String, Object>> componentsMap = new HashMap<>();

	                            for (Object componentKeyObj : userComponents.keySet()) {
	                                String componentId = (String) componentKeyObj;
	                                JSONObject componentDetails = userComponents.getJSONObject(componentId);

	                                if (isWithinTimeFrame(componentDetails, userStartTime, userEndTime)) {
	                                    componentsMap.put(componentId, convertToMap(componentDetails));
	                                }
	                            }

	                            userDataMap.put(userId, componentsMap);
	                        }

	                        return userDataMap;
	                    }
	                } finally {
	                    connection.disconnect();
	                }
	            }
	        }

	        return userDataMap;
	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	private boolean isWithinTimeFrame(JSONObject innkey, ZonedDateTime userStartTime, ZonedDateTime userEndTime) {
	    if (userStartTime != null && userEndTime != null) {
	        long timestamp = innkey.getLong("timestamp");
	        ZonedDateTime firebaseTime = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault());
	        return firebaseTime.isAfter(userStartTime) && firebaseTime.isBefore(userEndTime);
	    }
	    return true;
	}

	private Map<String, Object> convertToMap(JSONObject innkey) {
	    Map<String, Object> map = new HashMap<>();
	    for (Object subKey : innkey.keySet()) {
	        String subKeyString = subKey.toString();
	        Object subValue = innkey.get(subKeyString);

	        if ("timestamp".equals(subKeyString) && subValue instanceof Number number) {
	            long timestamp = number.longValue();
	            ZonedDateTime dateTime = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault());
	            String formattedTimestamp = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
	            map.put(subKeyString, formattedTimestamp);
	        } else {
	            map.put(subKeyString, subValue);
	        }
	    }
	    return map;
	}
	
	@Override
	public Map<String, Map<String, Map<String, Object>>> getUserDataGsonfromFirebase(
	        GetUserDatafromFirebaseRequest getUserDatafromFirebaseRequest, UserDTO userDTO) {

	        logger.info("UserServiceImpl - Inside getUserDatafromFirebase method");

	        try {
	            Map<String, Map<String, Map<String, Object>>> userDataMap = new HashMap<>();

	            if (getUserDatafromFirebaseRequest.getCommunityId() != null) {
	                ServerConfiguration serverConfig = serverconfigurationRepo.findById(getUserDatafromFirebaseRequest.getCommunityId()).get(0);

	                if (serverConfig != null) {
	                    URL url = new URL(serverConfig.getDatabaseURL() + "/" + getUserDatafromFirebaseRequest.getCommunityId() + "/rewards/points.json");
	                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();

	                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
	                        StringBuilder sb = new StringBuilder();
	                        int c;
	                        while ((c = reader.read()) != -1) {
	                            sb.append((char) c);
	                        }
	                        String response = sb.toString();

	                        if (response != null && !"null".equalsIgnoreCase(response)) {
	                            JsonObject json = JsonParser.parseString(response).getAsJsonObject();

	                            ZonedDateTime userStartTime = getUserDatafromFirebaseRequest.getDateFilter() != null ? getUserDatafromFirebaseRequest.getDateFilter().getFrom().toInstant().atZone(ZoneId.systemDefault()) : null;
	                            ZonedDateTime userEndTime = getUserDatafromFirebaseRequest.getDateFilter() != null ? getUserDatafromFirebaseRequest.getDateFilter().getTo().toInstant().atZone(ZoneId.systemDefault()) : null;

	                            for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
	                                String userId = entry.getKey();
	                                JsonObject userComponents = entry.getValue().getAsJsonObject();

	                                Map<String, Map<String, Object>> componentsMap = new HashMap<>();

	                                for (Map.Entry<String, JsonElement> componentEntry : userComponents.entrySet()) {
	                                    String componentId = componentEntry.getKey();
	                                    JsonObject componentDetails = componentEntry.getValue().getAsJsonObject();

	                                    if (isWithinTimeFrameGson(componentDetails, userStartTime, userEndTime)) {
	                                        componentsMap.put(componentId, convertToMapGson(componentDetails));
	                                    }
	                                }

	                                userDataMap.put(userId, componentsMap);
	                            }

	                            return userDataMap;
	                        }
	                    } finally {
	                        connection.disconnect();
	                    }
	                }
	            }

	            return userDataMap;
	        } catch (BaseException e) {
	            logger.error(e);
	            throw e;
	        } catch (Exception e) {
	            logger.error(e);
	            throw new InternalServerException();
	        }
}

	private boolean isWithinTimeFrameGson(JsonObject innkey, ZonedDateTime userStartTime, ZonedDateTime userEndTime) {
	    if (userStartTime != null && userEndTime != null && innkey.has("timestamp")) {
	        JsonElement timestampElement = innkey.get("timestamp");
	        if (timestampElement.isJsonPrimitive() && timestampElement.getAsJsonPrimitive().isNumber()) {
	            long timestamp = timestampElement.getAsLong();
	            ZonedDateTime firebaseTime = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault());
	            return firebaseTime.isAfter(userStartTime) && firebaseTime.isBefore(userEndTime);
	        } else {
	            System.err.println("Value for 'timestamp' is not a valid number: " + timestampElement);
	            return false; // Or handle the error as appropriate for your use case
	        }
	    }
	    return true;
	}

	private Map<String, Object> convertToMapGson(JsonObject innkey) {
	    Map<String, Object> map = new HashMap<>();
	    for (Map.Entry<String, JsonElement> entry : innkey.entrySet()) {
	        String subKeyString = entry.getKey();
	        JsonElement subValue = entry.getValue();

	        if ("timestamp".equals(subKeyString) && subValue.isJsonPrimitive() && subValue.getAsJsonPrimitive().isNumber()) {
	            long timestamp = subValue.getAsLong();
	            ZonedDateTime dateTime = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault());
	            String formattedTimestamp = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
	            map.put(subKeyString, formattedTimestamp);
	        } else {
	            map.put(subKeyString, subValue);
	        }
	    }
	    return map;
	}	
	
	@Override
	public UserRewardsExcelGenerationResponse userRewardExcelGenerationFromFirebase(
			UserRewardExcelGenerationRequest userRewardExcelGenerationRequest, UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside userActivityExcelGenerationFromFirebase method");
		UserRewardsExcelGenerationResponse userRewardsExcelGenerationResponse = new UserRewardsExcelGenerationResponse();

		try {

			if (!userRewardExcelGenerationRequest.getScheduledFlag()) {
				GetUserDatafromFirebaseRequest request = new GetUserDatafromFirebaseRequest();

				request.setCommunityId(userRewardExcelGenerationRequest.getCommunityId());

				Map<String, Map<String, Map<String, Object>>> userDataMap = getUserDatafromFirebase(request, userDTO);

				String filePath = UserRewardExcelGenerationFromFirebase(userDataMap,
						userRewardExcelGenerationRequest.getCommunityId());

				new PermissionConfig(filePath);

				userRewardsExcelGenerationResponse.setFilePath(filePath);
				userRewardsExcelGenerationResponse.setFileData(filePath != null ? fileToByteArray.encoder(filePath) : null);


				return userRewardsExcelGenerationResponse;
			} else {
				String fileData = null;

				String filePath = userRewardpath + "UserRewardReport.xlsx";
				if (filePath != null) {
				    fileData = fileToByteArray.encoder(filePath);
				}

				userRewardsExcelGenerationResponse.setFilePath(filePath);

				if (fileData != null && !fileData.isEmpty()) {
					userRewardsExcelGenerationResponse.setFileData(filePath != null ? fileData : null);
				} else {
					throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
				}

				return userRewardsExcelGenerationResponse;
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}


	private String UserRewardExcelGenerationFromFirebase(Map<String, Map<String, Map<String, Object>>> userDataMap, String communityId) throws IOException {
	    Workbook workbook = new SXSSFWorkbook();
	    Sheet sheet = workbook.createSheet("UserRewardsReport");

	    Row rowhead = sheet.createRow(0);
	    rowhead.createCell(0).setCellValue("UserId");
	    rowhead.createCell(1).setCellValue("Registration");
	    rowhead.createCell(2).setCellValue("Information");
	    rowhead.createCell(3).setCellValue("Chat");
	    rowhead.createCell(4).setCellValue("Survey");
	    rowhead.createCell(5).setCellValue("Service");
	    rowhead.createCell(6).setCellValue("Nearme");
	    rowhead.createCell(7).setCellValue("Share");
	    rowhead.createCell(8).setCellValue("Total Points");
	    rowhead.createCell(9).setCellValue("Redeem Points");
	    rowhead.createCell(10).setCellValue("current Points");

	    Map<String, Map<String, Integer>> userComponentPoints = new HashMap<>();

	    int rowIndex = 1;
	    for (Map.Entry<String, Map<String, Map<String, Object>>> userEntry : userDataMap.entrySet()) {
	        String userId = userEntry.getKey();
	        Map<String, Map<String, Object>> userData = userEntry.getValue();

	        Map<String, Integer> userPoints = userComponentPoints.computeIfAbsent(userId, k -> new HashMap<>());

	        for (Map.Entry<String, Map<String, Object>> componentEntry : userData.entrySet()) {
	            String componentId = componentEntry.getValue().get("component").toString();  

	            int points = (int) componentEntry.getValue().get("points");

	            userPoints.merge(componentId, points, Integer::sum);
	        }

	        Row row = sheet.createRow(rowIndex++);
	        row.createCell(0).setCellValue(userId);

	        int cellIndex = 1;
	        for (String componentName : Arrays.asList("Registration", "Information", "Chat", "Survery", "Nearme", "Share", "Service")) {
	            int componentPoints = userPoints.getOrDefault(componentName, 0);
	            row.createCell(cellIndex++).setCellValue(componentPoints);
	        }

	        int totalPoints = 0;
	        int redeemPoints = 0;

	        for (int points : userPoints.values()) {
	            if (points > 0) {
	                totalPoints += points;  
	            } else {
	                redeemPoints += points; 
	            }
	        }

	        row.createCell(cellIndex++).setCellValue(totalPoints);
	        row.createCell(cellIndex++).setCellValue(redeemPoints);
	        Integer currentPoints = totalPoints - Math.abs(redeemPoints);
	        row.createCell(cellIndex).setCellValue(currentPoints);
	    }

	    String fileName = "/UserRewardReport.xlsx";
	    String filePath = userRewardpath.concat(fileName);

	    try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
	        workbook.write(fileOut);
	    }

	    return filePath;
	}

	@Override
	public List<GetUserDataFromFirebaseResponse> userRewardJsonGenerationFromFirebase(UserRewardExcelGenerationRequest userRewardExcelGenerationRequest, UserDTO userDTO) {

	logger.info("UserServiceImpl - Inside userRewardJsonGenerationFromFirebase method");

	try {
	    GetUserDatafromFirebaseRequest request = new GetUserDatafromFirebaseRequest();
	    request.setCommunityId(userRewardExcelGenerationRequest.getCommunityId());
	    Map<String, Map<String, Map<String, Object>>> userDataMap = getUserDataGsonfromFirebase(request, userDTO);

	    List<GetUserDataFromFirebaseResponse> getUserDataFromFirebaseResponseList = new ArrayList<>();

	    for (Map.Entry<String, Map<String, Map<String, Object>>> userEntry : userDataMap.entrySet()) {
	        String userId = userEntry.getKey();
	        Map<String, Map<String, Object>> userData = userEntry.getValue();

	        Map<String, Integer> userPoints = new HashMap<>();
	        int totalPoints = 0;
	        int redeemPoints = 0;

	        for (Map.Entry<String, Map<String, Object>> componentEntry : userData.entrySet()) {
	            Integer points = Integer.parseInt(componentEntry.getValue().get("points").toString());// Cast to Number and then to int
	            userPoints.merge(componentEntry.getValue().get("component").toString(), points, Integer::sum);
	        }
	        
	        GetUserDataFromFirebaseResponse getUserDataFromFirebaseResponse = new GetUserDataFromFirebaseResponse();
			getUserDataFromFirebaseResponse.setUserId(userId);
			
			Map<String, Integer> components = new HashMap<>();
			String[] componentNames = { "Registration", "Information", "Chat", "Survery", "Nearme", "Share", "Service" };
			for (String componentName : componentNames) {
				Integer points = userPoints.getOrDefault("\"" +componentName+"\"", 0);
				components.put(componentName, points);
			
		    getUserDataFromFirebaseResponse.setRegistration(components.get("Registration"));
		    getUserDataFromFirebaseResponse.setInformation(components.get("Information"));
	        getUserDataFromFirebaseResponse.setChat(components.get("Chat"));
	        getUserDataFromFirebaseResponse.setSurvey(components.get("Survery"));
	        getUserDataFromFirebaseResponse.setNearme(components.get("Nearme"));
	        getUserDataFromFirebaseResponse.setShare(components.get("Share"));
	        getUserDataFromFirebaseResponse.setService(components.get("Service"));
			}
	        
	        for (int points : userPoints.values()) {
	            if (points > 0) {
	                totalPoints += points;
	            } else {
	                redeemPoints += points;
	            }
	        }

	        getUserDataFromFirebaseResponse.setTotalPoints(totalPoints);
	        getUserDataFromFirebaseResponse.setRedeemPoints(redeemPoints);
	        int currentPoints = totalPoints - Math.abs(redeemPoints);
	        getUserDataFromFirebaseResponse.setCurrentPoints(currentPoints);

	        getUserDataFromFirebaseResponseList.add(getUserDataFromFirebaseResponse);
	    }

	    return getUserDataFromFirebaseResponseList;
	} catch (BaseException e) {
	    logger.error(e);
	    throw e;
	} catch (Exception e) {
	    logger.error(e);
	    throw new InternalServerException();
	}
}


	
	  @Override
	  public List<Map<String, Object>> getTopUsersWithPoints(GetTopUsersWithPointsRequest getTopUsersWithPointsRequest, UserDTO userDTO) {
		  GetUserDatafromFirebaseRequest getUserDatafromFirebaseRequest = new GetUserDatafromFirebaseRequest();
		 getUserDatafromFirebaseRequest.setCommunityId(getTopUsersWithPointsRequest.getCommunityId()); 
			Map<String, Map<String, Map<String, Object>>> userDataMap = getUserDatafromFirebase(
					getUserDatafromFirebaseRequest, userDTO);

			Map<String, Long> userPointsMap = new HashMap<>();
			for (Map.Entry<String, Map<String, Map<String, Object>>> entry : userDataMap.entrySet()) {
				Long totalPoints = entry.getValue().values().stream()
						.mapToLong(componentDetails -> ((Number) componentDetails.get("points")).longValue()).sum();
				userPointsMap.put(entry.getKey(), totalPoints);
			}

	        List<Map.Entry<String, Long>> sortedUserPoints = userPointsMap.entrySet().stream()
	                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
	                .collect(Collectors.toList());

	        List<Map<String, Object>> topUsersList = sortedUserPoints.stream()
	                .limit(10)
	                .map(entry -> {
	                    Map<String, Object> userPoints = new HashMap<>();
	                    userPoints.put("userId", entry.getKey());
	                    userPoints.put("points", entry.getValue());
	                    return userPoints;
	                })
	                .collect(Collectors.toList());

	        return topUsersList;
	    }

	
	
	  
	  @Override
	  public List<String> performLuckyDraw(GetTopUsersWithPointsRequest getTopUsersWithPointsRequest, UserDTO userDTO) {
	      List<Map<String, Object>> topUsers = getTopUsersWithPoints(getTopUsersWithPointsRequest, userDTO);

	      List<String> luckyDrawWinnerUserIds = performLuckyDrawForUsers(topUsers, 3);

	      return luckyDrawWinnerUserIds;
	  }

	  private List<String> performLuckyDrawForUsers(List<Map<String, Object>> topUsers, int numberOfWinners) {
	      numberOfWinners = Math.min(numberOfWinners, topUsers.size());

	      Collections.shuffle(topUsers);

	      List<String> luckyDrawWinnerUserIds = topUsers.subList(0, numberOfWinners)
	              .stream()
	              .map(user -> (String) user.get("userId"))
	              .collect(Collectors.toList());

	      return luckyDrawWinnerUserIds;
	  }

	
	  @Override
	  public MasterCountryCommunitywise addOrUpdateMasterCountry(AddMasterCountryRequest addMasterCountryRequest) {
	      MasterCountryCommunitywise existingCountry = masterCountryCommunitywiseRepository.findByCountryidAndCommunityId(addMasterCountryRequest.getCountryid(),addMasterCountryRequest.getCommunityId()  );

	      if (existingCountry != null) {
	          existingCountry.setCountryname(addMasterCountryRequest.getCountryname());
	          existingCountry.setCountryisocode(addMasterCountryRequest.getCountryisocode());
	          existingCountry.setLevelId(addMasterCountryRequest.getLevelId());

	          JSONArray existingAliases = existingCountry.getCountryaliasname();
	          List<String> newAliases = addMasterCountryRequest.getCountryaliasname();

	          for (String newAlias : newAliases) {
	              boolean isPresent = false;
	              for (int i = 0; i < existingAliases.size(); i++) {
	                  if (existingAliases.getString(i).equals(newAlias)) {
	                      isPresent = true;
	                      break;
	                  }
	              }
	              if (!isPresent) {
	                  existingAliases.add(newAlias);  
	              }
	          }
	          existingCountry.setCountryaliasname(existingAliases);

	          existingCountry.setIsActive(addMasterCountryRequest.getIsActive());
	          existingCountry.setCountryisocode2(addMasterCountryRequest.getCountryisocode2());
	      } else {
	          existingCountry = new MasterCountryCommunitywise();
	          existingCountry.setId(SequenceGenerator.generateSequence(MasterCountryCommunitywise.SEQUENCE_NAME));
	          existingCountry.setCommunityId(addMasterCountryRequest.getCommunityId());
	          existingCountry.setCountryid(addMasterCountryRequest.getCountryid());
	          existingCountry.setCountryisocode(addMasterCountryRequest.getCountryisocode());
	          existingCountry.setCountryname(addMasterCountryRequest.getCountryname());
	          existingCountry.setLevelId(addMasterCountryRequest.getLevelId());
	          existingCountry.setCountryaliasname(addMasterCountryRequest.getCountryaliasname());
	          existingCountry.setIsActive(addMasterCountryRequest.getIsActive());
	          existingCountry.setCountryisocode2(addMasterCountryRequest.getCountryisocode2());
	      }
	      addMasterCountryRequest.setId(existingCountry.getId());
	      		redisKeyUtils.deleteMasterLocByCommunityId(addMasterCountryRequest.getCommunityId());

	      return masterCountryCommunitywiseRepository.save(existingCountry);
	  }



	  
	  @Override
	  public MasterProvinceCommunitywise addOrUpdateMasterProvince(AddMasterProvinceRequest addMasterProvinceRequest) {
	      MasterProvinceCommunitywise existingProvince = masterProvinceCommunitywiseRepository
	              .findByIdAndProvinceisocodeAndCommunityId(addMasterProvinceRequest.getId(),addMasterProvinceRequest.getProvinceisocode(), addMasterProvinceRequest.getCommunityId() );

	      if (existingProvince != null) {
	          existingProvince.setProvincename(addMasterProvinceRequest.getProvincename() );
	          existingProvince.setProvinceisocode(addMasterProvinceRequest.getProvinceisocode());
	          existingProvince.setLevelId(addMasterProvinceRequest.getLevelId());

	          JSONArray existingAliases = existingProvince.getProvincealiasname();
	          List<String> newAliases = addMasterProvinceRequest.getProvincealiasname();

	          for (String newAlias : newAliases) {
	              boolean isPresent = false;
	              for (int i = 0; i < existingAliases.size(); i++) {
	                  if (existingAliases.getString(i).equals(newAlias)) {
	                      isPresent = true;
	                      break;
	                  }
	              }
	              if (!isPresent) {
	                  existingAliases.add(newAlias);  
	              }
	          }
	          existingProvince.setProvincealiasname(existingAliases);

	          existingProvince.setIsActive(addMasterProvinceRequest.getIsActive() );
	      } else {
	          existingProvince = new MasterProvinceCommunitywise();
	          existingProvince.setId(SequenceGenerator.generateSequence(MasterProvinceCommunitywise.SEQUENCE_NAME));
	          existingProvince.setCommunityId(addMasterProvinceRequest.getCommunityId() );
	          existingProvince.setCountryid(addMasterProvinceRequest.getCountryid() );
	          existingProvince.setProvinceid(addMasterProvinceRequest.getProvinceid() );
	          existingProvince.setProvinceisocode(addMasterProvinceRequest.getProvinceisocode());
	          existingProvince.setProvincename(addMasterProvinceRequest.getProvincename());
	          existingProvince.setLevelId(addMasterProvinceRequest.getLevelId());
	          existingProvince.setProvincealiasname(addMasterProvinceRequest.getProvincealiasname() ); 
	          existingProvince.setIsActive(addMasterProvinceRequest.getIsActive());
	      }
	      addMasterProvinceRequest.setId(existingProvince.getId());
	      redisKeyUtils.deleteMasterLocByCommunityId(addMasterProvinceRequest.getCommunityId());

	      return masterProvinceCommunitywiseRepository.save(existingProvince);
	  }

	
	  
	  @Override
	  public MasterDistrictCommunitywise addOrUpdateMasterDistrict(AddMasterDistrictRequest addMasterDistrictRequest) {
	      MasterDistrictCommunitywise existingDistrict = masterDistrictCommunitywiseRepository
	              .findByIdAndDistrictisocodeAndCommunityId(addMasterDistrictRequest.getId(),addMasterDistrictRequest.getDistrictisocode(), addMasterDistrictRequest.getCommunityId());

	      if (existingDistrict != null) {
	          existingDistrict.setDistrictname(addMasterDistrictRequest.getDistrictname());
	          existingDistrict.setDistrictisocode(addMasterDistrictRequest.getDistrictisocode());
	          existingDistrict.setLevelId(addMasterDistrictRequest.getLevelId());

	          JSONArray existingAliases = existingDistrict.getDistrictaliasname();
	          List<String> newAliases = addMasterDistrictRequest.getDistrictaliasname();

	          for (String newAlias : newAliases) {
	              boolean isPresent = false;
	              for (int i = 0; i < existingAliases.size(); i++) {
	                  if (existingAliases.getString(i).equals(newAlias)) {
	                      isPresent = true;
	                      break;
	                  }
	              }
	              if (!isPresent) {
	                  existingAliases.add(newAlias);
	              }
	          }
	          existingDistrict.setDistrictaliasname(existingAliases);

	          existingDistrict.setIsActive(addMasterDistrictRequest.getIsActive());
	      } else {
	          existingDistrict = new MasterDistrictCommunitywise();
	          existingDistrict.setId(SequenceGenerator.generateSequence(MasterDistrictCommunitywise.SEQUENCE_NAME));
	          existingDistrict.setCommunityId(addMasterDistrictRequest.getCommunityId());
	          existingDistrict.setCountryid(addMasterDistrictRequest.getCountryid());
	          existingDistrict.setProvinceid(addMasterDistrictRequest.getProvinceid());
	          existingDistrict.setDistrictid(addMasterDistrictRequest.getDistrictid());
	          existingDistrict.setDistrictisocode(addMasterDistrictRequest.getDistrictisocode());
	          existingDistrict.setDistrictname(addMasterDistrictRequest.getDistrictname());
	          existingDistrict.setLevelId(addMasterDistrictRequest.getLevelId());
	          existingDistrict.setDistrictaliasname(addMasterDistrictRequest.getDistrictaliasname());
	          existingDistrict.setIsActive(addMasterDistrictRequest.getIsActive());
	      }

	      return masterDistrictCommunitywiseRepository.save(existingDistrict);
	  }

	  

//	  public Map<String, Map<String, Object>> getUserPointsDatafromFirebase(
//		        GetUserPointsDatafromFirebaseRequest getUserPointsDatafromFirebaseRequest, UserDTO userDTO) {
//		    logger.info("UserServiceImpl - Inside getUserDataFromFirebaseForUsers method");
//
//		    try {
//		        Map<String, Map<String, Object>> userPointsDataMap = new HashMap<>();
//
//		        if (getUserPointsDatafromFirebaseRequest.getCommunityId() != null) {
//		            ServerConfiguration serverConfig = serverconfigurationRepo.findById(getUserPointsDatafromFirebaseRequest.getCommunityId()).get(0);
//
//		            if (serverConfig != null) {
//		                URL url = new URL(serverConfig.getDatabaseURL() + "/" + getUserPointsDatafromFirebaseRequest.getCommunityId() + "/rewards/points.json");
//		                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
//
//		                try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
//		                    StringBuilder sb = new StringBuilder();
//		                    int c;
//		                    while ((c = reader.read()) != -1) {
//		                        sb.append((char) c);
//		                    }
//		                    String response = sb.toString();
//
//		                    if (response != null && !response.equalsIgnoreCase("null")) {
//		                        JSONObject json = JSONObject.fromObject(response);
//
//		                        for (Object keyObj : json.keySet()) {
//		                            String userId = (String) keyObj;
//		                            JSONObject userDetails = json.getJSONObject(userId);
//
//		                            Map<String, Object> userMap = new HashMap<>();
//		                            if (userDetails.has("points") && userDetails.get("points") instanceof Number) {
//		                                userMap.put("points", userDetails.getLong("points"));
//		                            } else {
//		                                userMap.put("points", 0L); 
//		                            }
//		                            userMap.put("username", userDetails.getString("username"));
//		                            userPointsDataMap.put(userId, userMap);
//		                        }
//		                        return userPointsDataMap;
//		                    }
//		                } finally {
//		                    connection.disconnect();
//		                }
//		            }
//		        }
//		        return userPointsDataMap;
//		    } catch (BaseException e) {
//		        logger.error(e);
//		        throw e;
//		    } catch (Exception e) {
//		        logger.error(e);
//		        throw new InternalServerException();
//		    }
//		}
//
//	
	  
	  
	  @Override
	    public List<Map<String, Object>> fetchUserwiseUsageFromFirebase(String communityId) {
	        logger.info("UserServiceImpl - fetchUserwiseUsageFromFirebase, communityId={}", communityId);

	        if (communityId == null || communityId.isBlank()) {
	            throw new InternalServerException("communityId is required");
	        }

	        // match your existing pattern: findById(...).get(0)
	        List<ServerConfiguration> cfgList = serverconfigurationRepo.findById(communityId);
	        if (cfgList == null || cfgList.isEmpty() || cfgList.get(0) == null) {
	            throw new InternalServerException("No server configuration for communityId: " + communityId);
	        }
	        ServerConfiguration cfg = cfgList.get(0);

	        // Build the Firebase URL exactly like your sample (keep the same path + spelling)
	        // <databaseURL>/<communityId>/sturctured_data/userwiseusage.json
	        String firebaseUrl = cfg.getDatabaseURL()
	                + "/" + communityId
	                + "/sturctured_data/userwiseusage.json";

	        HttpURLConnection conn = null;
	        try {
	            URL url = new URL(firebaseUrl);
	            conn = (HttpURLConnection) url.openConnection();
	            conn.setRequestMethod("GET");
	            conn.setConnectTimeout(15_000);
	            conn.setReadTimeout(30_000);
	            conn.setRequestProperty("Accept-Charset", StandardCharsets.UTF_8.name());
	            conn.setRequestProperty("Accept", "application/json");

	            int code = conn.getResponseCode();
	            if (code != HttpURLConnection.HTTP_OK) {
	                logger.error("Firebase call failed. HTTP {}", code);
	                throw new InternalServerException("Firebase HTTP status: " + code);
	            }

	            try (InputStream is = conn.getInputStream()) {
	                ObjectMapper mapper = new ObjectMapper();
	                // Top-level array -> List<Map<String,Object>>
	                List<Map<String, Object>> list =
	                        mapper.readValue(is, new TypeReference<List<Map<String, Object>>>() {});
	                return (list != null) ? list : Collections.emptyList();
	            }
	        } catch (InternalServerException e) {
	            throw e;
	        } catch (Exception e) {
	            logger.error("Error fetching Firebase JSON", e);
	            throw new InternalServerException("Error fetching Firebase JSON");
	        } finally {
	            if (conn != null) conn.disconnect();
	        }
	    }
	  
	  
	  @Override
	  public Map<String, Long> getActiveUserCountFromFirebase(String communityId) {
	      logger.info("UserServiceImpl - fetchActiveUserCountFromFirebase, communityId={}", communityId);

	      if (communityId == null || communityId.isBlank()) {
	          throw new InternalServerException("communityId is required");
	      }

	      List<ServerConfiguration> cfgList = serverconfigurationRepo.findById(communityId);
	      if (cfgList == null || cfgList.isEmpty() || cfgList.get(0) == null) {
	          throw new InternalServerException("No server configuration for communityId: " + communityId);
	      }
	      ServerConfiguration cfg = cfgList.get(0);

	      String firebaseUrl = cfg.getDatabaseURL()
	              + "/" + communityId
	              + "/sturctured_data/userwiseusage.json";

	      HttpURLConnection conn = null;
	      try {
	          URL url = new URL(firebaseUrl);
	          conn = (HttpURLConnection) url.openConnection();
	          conn.setRequestMethod("GET");
	          conn.setConnectTimeout(15_000);
	          conn.setReadTimeout(30_000);
	          conn.setRequestProperty("Accept-Charset", StandardCharsets.UTF_8.name());
	          conn.setRequestProperty("Accept", "application/json");

	          int code = conn.getResponseCode();
	          if (code != HttpURLConnection.HTTP_OK) {
	              logger.error("Firebase call failed. HTTP {}", code);
	              throw new InternalServerException("Firebase HTTP status: " + code);
	          }

	          try (InputStream is = conn.getInputStream()) {
	              ObjectMapper mapper = new ObjectMapper();
	              // parse to generic Object so we can handle both List and Map shapes
	              JsonNode root = mapper.readTree(is);
	              List<JsonNode> userNodes = new ArrayList<>();

	              if (root == null || root.isNull()) {
	                  // empty
	              } else if (root.isArray()) {
	                  root.forEach(userNodes::add);
	              } else if (root.isObject()) {
	                  // could be map of id -> userObject
	                  root.fields().forEachRemaining(entry -> {
	                      JsonNode value = entry.getValue();
	                      // if value is object representing user -> add, else skip
	                      if (!value.isNull()) userNodes.add(value);
	                  });
	              } else {
	                  // unexpected shape, try to coerce if possible
	                  logger.warn("Unexpected firebase JSON shape for communityId={}", communityId);
	              }

	              long total = userNodes.size();
	              long activeCount = userNodes.stream()
	                      .filter(this::nodeIsActive)
	                      .count();

	              Map<String, Long> result = new HashMap<>();
	              result.put("activeUserCount", activeCount);
	              result.put("totalUsers", total);
	              return result;
	          }
	      } catch (InternalServerException e) {
	          throw e;
	      } catch (Exception e) {
	          logger.error("Error fetching Firebase JSON", e);
	          throw new InternalServerException("Error fetching Firebase JSON");
	      } finally {
	          if (conn != null) conn.disconnect();
	      }
	  }

	  /**
	   * Determine whether JsonNode represents an "active" user.
	   * Checks common fields: isActive / active (boolean or string), or status == "active".
	   * Adjust logic here if you have a different criterion.
	   */
	  private boolean nodeIsActive(JsonNode node) {
	      if (node == null || node.isNull()) return false;

	      // 1) boolean fields: isActive, active
	      JsonNode isActiveNode = firstNonNull(node, "isActive", "active");
	      if (isActiveNode != null && !isActiveNode.isNull()) {
	          if (isActiveNode.isBoolean()) {
	              return isActiveNode.asBoolean(false);
	          } else if (isActiveNode.isTextual()) {
	              String txt = isActiveNode.asText("").trim().toLowerCase(Locale.ROOT);
	              if ("true".equals(txt) || "1".equals(txt) || "yes".equals(txt) || "active".equals(txt)) return true;
	              return false;
	          } else if (isActiveNode.isNumber()) {
	              return isActiveNode.asInt(0) != 0;
	          }
	      }

	      // 2) status textual field
	      JsonNode statusNode = node.get("status");
	      if (statusNode != null && statusNode.isTextual()) {
	          String status = statusNode.asText("").trim().toLowerCase(Locale.ROOT);
	          return "active".equals(status) || "enabled".equals(status) || "true".equals(status);
	      }

	      // fallback: no field matched -> consider inactive
	      return false;
	  }

	  private JsonNode firstNonNull(JsonNode node, String... names) {
	      for (String n : names) {
	          JsonNode v = node.get(n);
	          if (v != null && !v.isNull()) return v;
	      }
	      return null;
	  }

	  
	  
	  
		@Override
		public ServiceBasedOnRegistrationResponse checkServiceBasedOnRegistration(
				CheckServiceBasedOnRegistration request) {

			if (request == null || request.getCommunityId() == null || request.getUserId() == null) {
				throw new BadRequestException(ErrorMessages.BAD_REQUEST);
			}

			ServiceBasedOnRegistrationResponse response = new ServiceBasedOnRegistrationResponse();

			Query query = new Query(Criteria.where("communityId").is(request.getCommunityId()))
					.addCriteria(Criteria.where("specialService").is(true))
					.addCriteria(Criteria.where("isActive").is(true));

			query.fields().include("serviceId").include("userRegistrationFilterData").include("isPopUpEnableForQues");

			List<MasterService> services = mongoTemplate.find(query, MasterService.class);

			Set<Long> matchedServiceIds = new HashSet<>();

			Set<Long> popupServiceIds = new HashSet<>();

			for (MasterService service : services) {

				if (communityServiceImpl.nullCheckUserRegQuestions(service.getUserRegistrationFilterData())) {

					Query userQuery = new Query();
					communityServiceImpl.createCriteria(
							service.getUserRegistrationFilterData().getUserRegQuestionOptionData(), userQuery);

					userQuery.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
					userQuery.addCriteria(Criteria.where("userId").is(request.getUserId()));

					if (mongoTemplate.exists(userQuery, UserAggregatedData.class)) {

						matchedServiceIds.add(service.getServiceId());

						if (Boolean.TRUE.equals(service.getIsPopUpEnableForQues())) {
							popupServiceIds.add(service.getServiceId());
						}
					}
				}
			}

			if (matchedServiceIds.isEmpty()) {
				response.setShowPopup(false);
				response.setPopupServices(Collections.emptySet());
				response.setNonPopUpServices(Collections.emptySet());
				return response;
			}

			Query raisedQuery = new Query(Criteria.where("communityId").is(request.getCommunityId()))
					.addCriteria(Criteria.where("userId").is(request.getUserId()))
					.addCriteria(Criteria.where("serviceId").in(matchedServiceIds));

			List<CaseSetForService> raisedServices = mongoTemplate.find(raisedQuery, CaseSetForService.class);

			Set<Long> alreadyRaisedServiceIds = raisedServices.stream().map(CaseSetForService::getServiceId)
					.collect(Collectors.toSet());

			Set<Long> pendingPopupServiceIds = new HashSet<>(popupServiceIds);
			pendingPopupServiceIds.removeAll(alreadyRaisedServiceIds);

			response.setPopupServices(pendingPopupServiceIds);

			Set<Long> nonPopupServiceIds = matchedServiceIds.stream().filter(id -> !pendingPopupServiceIds.contains(id))
					.collect(Collectors.toSet());

			response.setNonPopUpServices(nonPopupServiceIds);

			response.setShowPopup(!pendingPopupServiceIds.isEmpty());

			if (!pendingPopupServiceIds.isEmpty()) {
				response.setPopupServiceDetailsList(
						fetchServiceDetails(request.getCommunityId(), request.getLanguageId(), pendingPopupServiceIds));
			}


			return response;
		}

		private List<GetServiceByCommunityIdResponse> fetchServiceDetails(String communityId, Long languageId,
				Set<Long> serviceIds) {

			Query query = new Query(Criteria.where("communityId").is(communityId))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria.where("languageId").is(languageId != null ? languageId : 1))
					.addCriteria(Criteria.where("serviceId").in(serviceIds));

			return ResponseUtils.getServiceByCommunityIdResponse(mongoTemplate.find(query, MasterService.class).stream()
					.map(MasterService::getMasterServiceDTO).collect(Collectors.toList()));
		}
	  

}	