package com.dure.imonitor.nearme.service.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.apache.commons.collections.CollectionUtils;
//import org.apache.commons.lang.StringUtils;
import org.springframework.util.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.bson.conversions.Bson;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.IndicatorQuestionLinking;
import com.dure.imonitor.cases.model.MasterIndicatorMapping;
import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cases.request.GetDistrictLineListDataRequest;
import com.dure.imonitor.cases.response.GetDistrictLineListDataResponse;
import com.dure.imonitor.cases.service.impl.CaseSetServiceImpl;
import com.dure.imonitor.cases.util.GlobalFiltersUtil;
import com.dure.imonitor.cases.util.LocationBaseDataUtil;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.request.GetDistrictWiseIndicatorRequest;
import com.dure.imonitor.community.request.GetFacilityWiseCounterRequest;
import com.dure.imonitor.community.request.GetIndicatorCountQuestionWiseRequest;
import com.dure.imonitor.community.response.GetFacilityWiseCounterResponse;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.config.FileToByteArray;
import com.dure.imonitor.core.config.PermissionConfig;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.ResponseUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.master.model.MasterCountry;
import com.dure.imonitor.master.model.MasterDistrict;
import com.dure.imonitor.master.model.MasterFacilitySurveyLinking;
import com.dure.imonitor.master.model.MasterProvince;
import com.dure.imonitor.master.pojo.NearmeWiseIndicator;
import com.dure.imonitor.master.repos.MasterCountryCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterCountryRepository;
import com.dure.imonitor.master.repos.MasterDistrictRepo;
import com.dure.imonitor.master.repos.MasterFacilitySurveyLinkingRepository;
import com.dure.imonitor.master.repos.MasterProvinceCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterProvinceRepository;
import com.dure.imonitor.nearme.dto.NearmeDTO;
import com.dure.imonitor.nearme.dto.NearmeRatingDTO;
import com.dure.imonitor.nearme.model.BookmarkedResource;
import com.dure.imonitor.nearme.model.CommunityNearmeConfiguration;
import com.dure.imonitor.nearme.model.Nearme;
import com.dure.imonitor.nearme.model.NearmeBarangayMapping;
import com.dure.imonitor.nearme.model.NearmeExtensionCategoryData;
import com.dure.imonitor.nearme.model.NearmeRating;
import com.dure.imonitor.nearme.model.NearmeType;
import com.dure.imonitor.nearme.model.Province_GeoJson;
import com.dure.imonitor.nearme.model.RejectedListOfNearme;
import com.dure.imonitor.nearme.model.Resources;
import com.dure.imonitor.nearme.pojo.NearmeWiseIndicatorWithKeyObservations;
import com.dure.imonitor.nearme.pojo.ResourceButton;
import com.dure.imonitor.nearme.pojo.SubFacility;
import com.dure.imonitor.nearme.repos.BookmarkedResourceRepository;
import com.dure.imonitor.nearme.repos.CommunityNearmeConfigurationRepository;
import com.dure.imonitor.nearme.repos.NearmeBarangayMappingRepository;
import com.dure.imonitor.nearme.repos.NearmeRatingRepository;
import com.dure.imonitor.nearme.repos.NearmeRepository;
import com.dure.imonitor.nearme.repos.NearmeTypeRepository;
import com.dure.imonitor.nearme.repos.Province_GeoJSonRepository;
import com.dure.imonitor.nearme.request.AddContactDetailsUsingCommunityIdRequest;
import com.dure.imonitor.nearme.request.AddNearmeRatingRequest;
import com.dure.imonitor.nearme.request.AddNearmeRequest;
import com.dure.imonitor.nearme.request.AddNearmeTypeRequest;
import com.dure.imonitor.nearme.request.AddResourceButtonRequest;
import com.dure.imonitor.nearme.request.AddUpdateResourcesDataRequest;
import com.dure.imonitor.nearme.request.CloneNearmeDataForMultipleCommunityIdRequest;
import com.dure.imonitor.nearme.request.CloneNearmeDataUsingCommunityId;
import com.dure.imonitor.nearme.request.CommunityNearmeConfiguartionRequest;
import com.dure.imonitor.nearme.request.DeleteNearmeByCommunityIdRequest;
import com.dure.imonitor.nearme.request.DeleteResourceButtonRequest;
import com.dure.imonitor.nearme.request.DownloadExcelRequest;
import com.dure.imonitor.nearme.request.DownloadFileRequest;
import com.dure.imonitor.nearme.request.FacilityExcelGenerationRequest;
import com.dure.imonitor.nearme.request.GetCohortDetailsNearmeWiseRequest;
import com.dure.imonitor.nearme.request.GetCommunityNearmeFlagRequest;
import com.dure.imonitor.nearme.request.GetCountOfServiceByNearmeIdRequest;
import com.dure.imonitor.nearme.request.GetCountOfServiceByNearmeIdWithGlobalFiltersRequest;
import com.dure.imonitor.nearme.request.GetFacilityStatsRequest;
import com.dure.imonitor.nearme.request.GetNearmeByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetNearmeByIdRequest;
import com.dure.imonitor.nearme.request.GetNearmeByLiteralRequest;
import com.dure.imonitor.nearme.request.GetNearmeByNameRequest;
import com.dure.imonitor.nearme.request.GetNearmeFilterDataByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetNearmeForCloneByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetNearmeListByIndicatorRequest;
import com.dure.imonitor.nearme.request.GetNearmeListByServiceQuestionIdRequest;
import com.dure.imonitor.nearme.request.GetNearmeListByServiceQuestionIdWithGlobalFiltersRequest;
import com.dure.imonitor.nearme.request.GetNearmeLocationFilterForCloneByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetNearmeWiseCasesCountRequest;
import com.dure.imonitor.nearme.request.GetNearmeWiseCasesCountWithGlobalFiltersRequest;
import com.dure.imonitor.nearme.request.GetNearmeWiseIndicatorCasesCountRequest;
import com.dure.imonitor.nearme.request.GetRegionListForNearmeByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetReportDataUNAIDSRequest;
import com.dure.imonitor.nearme.request.GetResourceDataRequest;
import com.dure.imonitor.nearme.request.GetStateListForNearmeByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetTypesByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetUploadDetailsRequest;
import com.dure.imonitor.nearme.request.GetUserLocationByServiceQuestionIdRequest;
import com.dure.imonitor.nearme.request.ReorderResourceButtonRequest;
import com.dure.imonitor.nearme.request.SearchNearmeByCommunityIdRequest;
import com.dure.imonitor.nearme.request.SearchNearmeByNameRequest;
import com.dure.imonitor.nearme.request.SearchNearmeRequest;
import com.dure.imonitor.nearme.request.SwapResourceSequenceRequest;
import com.dure.imonitor.nearme.request.ToggleResourceButtonRequest;
import com.dure.imonitor.nearme.request.UpdateContactDetailsUsingCommunityIdRequest;
import com.dure.imonitor.nearme.request.UpdateNearmeRequest;
import com.dure.imonitor.nearme.request.UpdateNearmeTypeRequest;
import com.dure.imonitor.nearme.request.UpdateResourceButtonRequest;
import com.dure.imonitor.nearme.request.WeatherRequest;
import com.dure.imonitor.nearme.response.CaseRaisedUserDetails;
import com.dure.imonitor.nearme.response.CommunityNearmeFlagResponse;
import com.dure.imonitor.nearme.response.CountOfServiceByNearmeIdResponse;
import com.dure.imonitor.nearme.response.DownloadExcelResponse;
import com.dure.imonitor.nearme.response.DownloadFileResponse;
import com.dure.imonitor.nearme.response.FacilityExcelGenerationResponse;
import com.dure.imonitor.nearme.response.GetFacilityStatsResponse;
import com.dure.imonitor.nearme.response.GetNearmeByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeByIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeByNameResponse;
import com.dure.imonitor.nearme.response.GetNearmeExtensionDataResponse;
import com.dure.imonitor.nearme.response.GetNearmeFilterDataByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeForCloneByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeListByServiceQuestionIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeLocationFilterForCloneByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeWiseCasesCountResponse;
import com.dure.imonitor.nearme.response.GetReportDataUNAIDSResponse;
import com.dure.imonitor.nearme.response.GetStateListForNearmeByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetTypesByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetUserLocationByServiceQuestionIdResponse;
import com.dure.imonitor.nearme.response.NearmeMapData;
import com.dure.imonitor.nearme.response.ResourceResponse;
import com.dure.imonitor.nearme.response.SearchNearmeByCommunityIdResponse;
import com.dure.imonitor.nearme.response.SearchNearmeByNameResponse;
import com.dure.imonitor.nearme.response.SearchNearmeResponse;
import com.dure.imonitor.nearme.response.UploadExcelResponse;
import com.dure.imonitor.nearme.response.UploadFileResponse;
import com.dure.imonitor.nearme.response.WeatherResponse;
import com.dure.imonitor.nearme.service.NearMeService;
import com.dure.imonitor.nearme.service.pojo.CaseServiceDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.Location;
import com.dure.imonitor.user.repos.RoleSpecificContentRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.service.impl.RoleAuthorityServiceImpl;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.mongodb.BasicDBObject;
import com.mongodb.client.DistinctIterable;
import com.mongodb.client.model.Filters;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
public class NearMeServiceImpl implements NearMeService {

	@Value("${dure.nearme.upload.path}")
	private String uploadPath;

	@Value("${dure.nearme.download.path}")
	private String downloadPath;

	@Value("${dure.nearme.default.path}")
	private String defaultPath;

	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	private NearmeRepository nearmeRepository;

	@Autowired
	private NearmeRatingRepository nearmeRatingRepository;

	@Autowired
	private MongoTemplate mongoTemplate;

	@Autowired
	private NearmeTypeRepository nearmeTypeRepository;

	@Autowired
	private NearmeBarangayMappingRepository nearmeBarangayMappingRepository;

	@Autowired
	private CommunityNearmeConfigurationRepository communityNearmeConfigurationRepository;

	@Autowired
	private CaseSetServiceRepository caseSetServiceRepository;

	@Autowired
	private CommunityServiceImpl communityServiceImpl;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private MasterServiceRepository masterServiceRepository;

	@Autowired
	private Province_GeoJSonRepository province_GeoJsonReposirtory;

	@Autowired
	private CaseSetServiceImpl caseSetServiceImpl;

	@Autowired
	private MasterFacilitySurveyLinkingRepository masterFacilitySurveyLinkingRepository;

	@Value("${dure.facility.linelist.excel.path}")
	private String facilitylinelistpath;

	@Value("${dure.nearme.upload.geojson.path}")
	private String uploadjsonpathglobal;

	@Value("${dure.nearme.upload.geojson2.path}")
	private String uploadjsonpathcountry;

	@Autowired
	private FileToByteArray fileToByteArray;

	@Autowired
	private RoleAuthorityServiceImpl roleAuthorityServiceImpl;

	@Autowired
	private RoleSpecificContentRepository roleSpecificContentRepository;

	@Autowired
	private MasterCountryRepository masterCountryRepository;

	@Autowired
	private MasterProvinceRepository masterProvinceRepository;

	@Autowired
	private MasterDistrictRepo masterDistrictRepository;

	@Autowired
	private MasterCountryCommunitywiseRepository masterCountryCommunitywiseRepository;

	@Autowired
	private MasterProvinceCommunitywiseRepository masterProvinceCommunitywiseRepository;

	@Autowired
	private CaseSetSurveyRepository caseSetSurveyRepository;

	@Autowired
	CacheManager cacheManager;

	@Autowired
	CommunityRepository communityRepository;

	@Autowired
	private RedisKeyUtils redisKeyUtils;

	@Autowired
	CommunityCacheDataRepository communityCacheDataRepository;

	@Lazy
	@Autowired
	private PDFAsyncServiceImpl asyncServiceImpl;

	@Value("${dure.isScheduled:true}")
	private boolean isScheduled;

	@Value("${spring.data.mongodb.authentication-database}")
	String dbIdentifier;

	@Value("${server.name}")
	String serverName;

	@Autowired
	private NearmeServiceImplHelper helper;

	@Autowired
	private LocationBaseDataUtil locationBaseDataUtil;

	@Autowired
	private GlobalFiltersUtil globalFiltersUtil;

	@Autowired
	private BookmarkedResourceRepository bookmarkedResourceRepository;

	private static final Logger logger = LogManager.getLogger(NearMeServiceImpl.class);

	@Value("${weather.api.key:null}")
	private String apiKey;

	@Override
	public NearmeDTO addNearme(AddNearmeRequest addNearmeRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside addNearme method");
		try {
			Location location = new Location();

			if ((addNearmeRequest.getLatitude() != null && !addNearmeRequest.getLatitude().isEmpty())
					&& (addNearmeRequest.getLongitude() != null && !addNearmeRequest.getLongitude().isEmpty())) {
				location.setType("Point");
				List<Double> coordinates = new ArrayList<Double>();
				coordinates.add(Double.parseDouble(addNearmeRequest.getLongitude()));
				coordinates.add(Double.parseDouble(addNearmeRequest.getLatitude()));
				location.setCoordinates(coordinates);
			}
			Nearme nearme = new Nearme(SequenceGenerator.generateSequence(Nearme.SEQUENCE_NAME),
					addNearmeRequest.getCommunityId(), addNearmeRequest.getName(), addNearmeRequest.getDescription(),
					addNearmeRequest.getCode(), addNearmeRequest.getEmail(), addNearmeRequest.getPhone(),
					addNearmeRequest.getLatitude(), addNearmeRequest.getLongitude(), addNearmeRequest.getCountry(),
					addNearmeRequest.getState(), addNearmeRequest.getDistrict(), addNearmeRequest.getCity(),
					addNearmeRequest.getArea(), addNearmeRequest.getPostalCode(), addNearmeRequest.getType(),
					addNearmeRequest.getSubtype(), addNearmeRequest.getTags(), addNearmeRequest.getScope(),
					addNearmeRequest.getApplicantsCount(), addNearmeRequest.getAvgRatings(),
					addNearmeRequest.getAddress(), addNearmeRequest.getAdditionalInfo(),
					addNearmeRequest.getOtherRemarks(), addNearmeRequest.getIsactive(),
					addNearmeRequest.getLanguageId(), location, "admin", addNearmeRequest.getCategory());

			nearme = nearmeRepository.save(nearme);
			return modelMapper.map(nearme, NearmeDTO.class);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public NearmeDTO updateNearme(UpdateNearmeRequest updateNearmeRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside updateNearme method");
		try {

			if (updateNearmeRequest.getId() != 0L) {

				Nearme getNearmeById = nearmeRepository.findById(updateNearmeRequest.getId());

				if (updateNearmeRequest.getCommunityId().equalsIgnoreCase(getNearmeById.getCommunityId())) {

					Location location = new Location();

					getNearmeById.setName(updateNearmeRequest.getName() != null ? updateNearmeRequest.getName()
							: getNearmeById.getName());

					getNearmeById.setCode(updateNearmeRequest.getCode() != null ? updateNearmeRequest.getCode()
							: getNearmeById.getCode());

					getNearmeById.setDescription(
							updateNearmeRequest.getDescription() != null ? updateNearmeRequest.getDescription()
									: getNearmeById.getDescription());

					getNearmeById.setEmail(updateNearmeRequest.getEmail() != null ? updateNearmeRequest.getEmail()
							: getNearmeById.getEmail());

					getNearmeById.setPhone(updateNearmeRequest.getPhone() != null ? updateNearmeRequest.getPhone()
							: getNearmeById.getPhone());

					getNearmeById
							.setLatitude(updateNearmeRequest.getLatitude() != null ? updateNearmeRequest.getLatitude()
									: getNearmeById.getLatitude());

					getNearmeById.setLongitude(
							updateNearmeRequest.getLongitude() != null ? updateNearmeRequest.getLongitude()
									: getNearmeById.getLongitude());

					getNearmeById.setCountry(updateNearmeRequest.getCountry() != null ? updateNearmeRequest.getCountry()
							: getNearmeById.getCountry());

					getNearmeById.setState(updateNearmeRequest.getState() != null ? updateNearmeRequest.getState()
							: getNearmeById.getState());

					getNearmeById
							.setDistrict(updateNearmeRequest.getDistrict() != null ? updateNearmeRequest.getDistrict()
									: getNearmeById.getDistrict());

					getNearmeById.setCity(updateNearmeRequest.getCity() != null ? updateNearmeRequest.getCity()
							: getNearmeById.getCity());

					getNearmeById.setArea(updateNearmeRequest.getArea() != null ? updateNearmeRequest.getArea()
							: getNearmeById.getArea());

					getNearmeById.setPostalCode(
							updateNearmeRequest.getPostalCode() != null ? updateNearmeRequest.getPostalCode()
									: getNearmeById.getPostalCode());

					getNearmeById.setType(updateNearmeRequest.getType() != null ? updateNearmeRequest.getType()
							: getNearmeById.getType());

					getNearmeById.setSubtype(updateNearmeRequest.getSubtype() != null ? updateNearmeRequest.getSubtype()
							: getNearmeById.getSubtype());

					getNearmeById.setTags(updateNearmeRequest.getTags() != null ? updateNearmeRequest.getTags()
							: getNearmeById.getTags());

					getNearmeById.setScope(updateNearmeRequest.getScope() != null ? updateNearmeRequest.getScope()
							: getNearmeById.getScope());

					getNearmeById.setApplicantsCount(
							updateNearmeRequest.getApplicantsCount() != null ? updateNearmeRequest.getApplicantsCount()
									: getNearmeById.getApplicantsCount());

					getNearmeById.setAvgRatings(
							updateNearmeRequest.getAvgRatings() != null ? updateNearmeRequest.getAvgRatings()
									: getNearmeById.getAvgRatings());

					getNearmeById.setAddress(updateNearmeRequest.getAddress() != null ? updateNearmeRequest.getAddress()
							: getNearmeById.getAddress());

					getNearmeById.setAdditionalInfo(
							updateNearmeRequest.getAdditionalInfo() != null ? updateNearmeRequest.getAdditionalInfo()
									: getNearmeById.getAdditionalInfo());

					getNearmeById.setOtherRemarks(
							updateNearmeRequest.getOtherRemarks() != null ? updateNearmeRequest.getOtherRemarks()
									: getNearmeById.getOtherRemarks());

					getNearmeById
							.setIsactive(updateNearmeRequest.getIsactive() != null ? updateNearmeRequest.getIsactive()
									: getNearmeById.getIsactive());

					getNearmeById.setLanguageId(
							updateNearmeRequest.getLanguageId() != null ? updateNearmeRequest.getLanguageId()
									: getNearmeById.getLanguageId());

					location.setType("Point");

					List<Double> coordinates = new ArrayList<Double>();

					coordinates.add(Double.parseDouble(getNearmeById.getLongitude()));

					coordinates.add(Double.parseDouble(getNearmeById.getLatitude()));

					location.setCoordinates(coordinates);

					getNearmeById.setLocation(location);

					getNearmeById.setCreatedBy("admin"); // userDTO.getProfile().getFirstName() + " " +
															// userDTO.getProfile().getLastName());

					getNearmeById
							.setCategory(updateNearmeRequest.getCategory() != null ? updateNearmeRequest.getCategory()
									: getNearmeById.getCategory());

					getNearmeById = nearmeRepository.save(getNearmeById);

					return modelMapper.map(getNearmeById, NearmeDTO.class);
				}
			}
			throw new NotFoundException(ErrorMessages.NEARME_NOT_FOUND);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetNearmeByCommunityIdResponse> getNearmeByCommunityId(
			GetNearmeByCommunityIdRequest getNearmeByCommunityIdRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getNearmeByCommunityId method");
		List<Nearme> nearmeList = new ArrayList<Nearme>();
		try {
			logger.info("Querying with category: [{}], communityId: [{}]", getNearmeByCommunityIdRequest.getCategory(),
					getNearmeByCommunityIdRequest.getCommunityId());

			// ✅ ADD THIS LINE HERE
			logger.info("MongoDB database in use: {}", mongoTemplate.getDb().getName());

			Query query = new Query();
			Criteria criteria = new Criteria();
			List<Criteria> addCriterias = new ArrayList<>();
			if (getNearmeByCommunityIdRequest.getCountry() != null) {
				addCriterias.add(Criteria.where("country").is(getNearmeByCommunityIdRequest.getCountry()));
			}
			if (getNearmeByCommunityIdRequest.getState() != null) {
				addCriterias.add(Criteria.where("state").is(getNearmeByCommunityIdRequest.getState()));
			}
			if (getNearmeByCommunityIdRequest.getDistrict() != null) {
				addCriterias.add(Criteria.where("district").is(getNearmeByCommunityIdRequest.getDistrict()));
			}
			if (getNearmeByCommunityIdRequest.getCity() != null) {
				addCriterias.add(Criteria.where("city").is(getNearmeByCommunityIdRequest.getCity()));
			}
			if (getNearmeByCommunityIdRequest.getCategory() != null) {
				addCriterias.add(Criteria.where("category").is(getNearmeByCommunityIdRequest.getCategory().trim()));
			}
			addCriterias.add(Criteria.where("communityId").is(getNearmeByCommunityIdRequest.getCommunityId()));
			addCriterias.add(Criteria.where("isactive")
					.is(null != getNearmeByCommunityIdRequest.getIsactive()
							? getNearmeByCommunityIdRequest.getIsactive()
							: 1));
			addCriterias.add(Criteria.where("languageId")
					.is(null != getNearmeByCommunityIdRequest.getLanguageId()
							? getNearmeByCommunityIdRequest.getLanguageId()
							: 1));
			criteria.andOperator(addCriterias.toArray(new Criteria[addCriterias.size()]));
			query.addCriteria(criteria);
			nearmeList = mongoTemplate.find(query, Nearme.class);

//			logger.info("nearmeList {}", nearmeList);

			if (getNearmeByCommunityIdRequest.getRegion() != null
					&& getNearmeByCommunityIdRequest.getBarangay() != null) {
				nearmeList = filterByRegionAndBarangay(nearmeList, getNearmeByCommunityIdRequest.getRegion(),
						getNearmeByCommunityIdRequest.getBarangay());
			} else if (getNearmeByCommunityIdRequest.getRegion() != null
					&& getNearmeByCommunityIdRequest.getBarangay() == null) {
				nearmeList = filterByRegion(nearmeList, getNearmeByCommunityIdRequest.getRegion());
			} else if (getNearmeByCommunityIdRequest.getRegion() == null
					&& getNearmeByCommunityIdRequest.getBarangay() != null) {
				nearmeList = filterByBarangay(nearmeList, getNearmeByCommunityIdRequest.getBarangay());
			}

			List<NearmeType> nearmeTypeList = nearmeTypeRepository.findByIsactive(Boolean.TRUE);

			if (Objects.nonNull(nearmeList) && !nearmeList.isEmpty())
				return ResponseUtils.getNearmeByCommunityIdResponse(
						nearmeList.stream().map(Nearme::getNearmeDTOWithExtensionData).collect(Collectors.toList()),
						nearmeTypeList.stream().map(NearmeType::getNearmeTypeDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.NEARME_NOT_FOUND);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<Nearme> filterByBarangay(List<Nearme> nearmeList, String barangay) {
		List<Nearme> filterNearmeList = new ArrayList<Nearme>();
		try {
			if (nearmeList != null && nearmeList.size() > 0) {
				for (Nearme nearme : nearmeList) {
					if (nearme.getExtensionData() != null && nearme.getExtensionData().size() > 0) {
						for (int j = 0; j < nearme.getExtensionData().size(); j++) {
							if (nearme.getExtensionData().getJSONObject(j).containsKey("Barangay")
									&& nearme.getExtensionData().getJSONObject(j).getString("Barangay")
											.equalsIgnoreCase(barangay)) {
								filterNearmeList.add(nearme);
							}
						}
					}
				}
			}

		} catch (Exception e) {
			logger.error("Error occurred while getting index", e);
		}
		return filterNearmeList;
	}

	private List<Nearme> filterByRegion(List<Nearme> nearmeList, String region) {
		List<Nearme> filterNearmeList = new ArrayList<Nearme>();
		try {
			if (nearmeList != null && nearmeList.size() > 0) {
				for (Nearme nearme : nearmeList) {
					if (nearme.getExtensionData() != null && nearme.getExtensionData().size() > 0) {
						for (int j = 0; j < nearme.getExtensionData().size(); j++) {
							if (nearme.getExtensionData().getJSONObject(j).containsKey("Region") && nearme
									.getExtensionData().getJSONObject(j).getString("Region").equalsIgnoreCase(region)) {
								filterNearmeList.add(nearme);
							}
						}
					}
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return filterNearmeList;
	}

	private List<Nearme> filterByRegionAndBarangay(List<Nearme> nearmeList, String region, String barangay) {
		List<Nearme> filterNearmeList = new ArrayList<Nearme>();
		boolean regionFlag = false;
		boolean barangayFlag = false;
		try {
			if (nearmeList != null && nearmeList.size() > 0) {
				for (Nearme nearme : nearmeList) {
					if (nearme.getExtensionData() != null && nearme.getExtensionData().size() > 0) {
						for (int j = 0; j < nearme.getExtensionData().size(); j++) {
							if (nearme.getExtensionData().getJSONObject(j).containsKey("Region") && nearme
									.getExtensionData().getJSONObject(j).getString("Region").equalsIgnoreCase(region)) {
								regionFlag = true;
							}
							if (nearme.getExtensionData().getJSONObject(j).containsKey("Barangay")
									&& nearme.getExtensionData().getJSONObject(j).getString("Barangay")
											.equalsIgnoreCase(barangay)) {
								barangayFlag = true;
							}

							if (regionFlag && barangayFlag) {
								filterNearmeList.add(nearme);
							}
						}
					}
					regionFlag = false;
					barangayFlag = false;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return filterNearmeList;
	}

	@Override
	public NearmeRatingDTO addNearmeRating(AddNearmeRatingRequest addNearmeRatingRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside addNearmeRting method");
		Double avg = 0.0;
		Integer applicant_count = 0;
		Set<Integer> applicantSet = new HashSet<Integer>();
		try {

			// TODO: Need to Update the ApplicantId and LastModified Fields
			NearmeRating nearmeRating = new NearmeRating(SequenceGenerator.generateSequence(Nearme.SEQUENCE_NAME),
					addNearmeRatingRequest.getCommunityId(), addNearmeRatingRequest.getApplicantId(),
					addNearmeRatingRequest.getRate(), addNearmeRatingRequest.getNearmeId(),
					addNearmeRatingRequest.getScope());

			nearmeRating = nearmeRatingRepository.save(nearmeRating);

			List<NearmeRating> nearmeratingList = nearmeRatingRepository.findByNearmeIdAndCommunityId(
					addNearmeRatingRequest.getNearmeId(), addNearmeRatingRequest.getCommunityId());

			for (NearmeRating aNearmeratingList : nearmeratingList) {
				if (!applicantSet.contains(aNearmeratingList.getApplicantId()))
					applicantSet.add(aNearmeratingList.getApplicantId());

				applicant_count = applicantSet.size();

				if (aNearmeratingList.getRate() == null) {
					avg += 0;
				}

				else {

					avg += (double) aNearmeratingList.getRate();
				}
			}

			double average = avg / nearmeratingList.size();

			Integer averageRatings = (int) Math.round(average);

			Nearme nearme = nearmeRepository.findById(addNearmeRatingRequest.getNearmeId());

			nearme.setApplicantsCount(applicant_count);

			nearme.setAvgRatings(averageRatings);

			nearmeRepository.save(nearme);

			return modelMapper.map(nearmeRating, NearmeRatingDTO.class);

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<SearchNearmeByCommunityIdResponse> searchNearmeByCommunityId(
			SearchNearmeByCommunityIdRequest searchNearmeByCommunityIdRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside searchNearmeByCommunityId method");
		try {
			List<Nearme> nearmeList = new ArrayList<Nearme>();
			List<Nearme> searchNearmeList = new ArrayList<Nearme>();
			double distance = 0.0;
			logger.info("latitude - " + searchNearmeByCommunityIdRequest.getLatitude());
			logger.info("longitude - " + searchNearmeByCommunityIdRequest.getLongitude());
			logger.info("distance - " + searchNearmeByCommunityIdRequest.getDistance());

			if (searchNearmeByCommunityIdRequest.getTags() != null
					&& searchNearmeByCommunityIdRequest.getTags().size() > 0) {
				Query query = new Query();
				query.addCriteria(Criteria.where("tags").in(searchNearmeByCommunityIdRequest.getTags())
						.andOperator(Criteria.where("communityId").is(searchNearmeByCommunityIdRequest.getCommunityId())
								.andOperator(Criteria.where("languageId")
										.is(searchNearmeByCommunityIdRequest.getLanguageId() != null
												? searchNearmeByCommunityIdRequest.getLanguageId()
												: 1)
										.andOperator(Criteria.where("isactive").is(1)))));
				nearmeList = mongoTemplate.find(query, Nearme.class);
			} else {
				if (searchNearmeByCommunityIdRequest.getLanguageId() != null) {
					nearmeList = nearmeRepository.findByCommunityIdAndLanguageIdAndIsactive(
							searchNearmeByCommunityIdRequest.getCommunityId(),
							searchNearmeByCommunityIdRequest.getLanguageId(), 1);
				}

				else {
					nearmeList = nearmeRepository
							.findByCommunityIdAndIsactive(searchNearmeByCommunityIdRequest.getCommunityId(), 1);
				}
			}

			for (Nearme aNearmeList : nearmeList) {
				Nearme nm = new Nearme();
				distance = distance(Double.parseDouble(searchNearmeByCommunityIdRequest.getLatitude()),
						Double.parseDouble(searchNearmeByCommunityIdRequest.getLongitude()),
						Double.parseDouble(aNearmeList.getLatitude()), Double.parseDouble(aNearmeList.getLongitude()),
						"K");

				if (distance < Double.valueOf(searchNearmeByCommunityIdRequest.getDistance())) {
					nm = aNearmeList;
					nm.setDistance("%.2f".formatted(distance));
					searchNearmeList.add(nm);
				}
			}

			if (Objects.nonNull(searchNearmeList) && searchNearmeList.size() > 0)
				return ResponseUtils.searchNearmeByCommunityIdResponse(
						searchNearmeList.stream().map(Nearme::getNearmeDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.NEARME_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetTypesByCommunityIdResponse> getTypesByCommunityId(
			GetTypesByCommunityIdRequest getTypesByCommunityIdRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getTypesByCommunityId method");

		try {
			List<NearmeType> responseNearmeTypeList = new ArrayList<>();
			List<NearmeType> nearmeExistingType = new ArrayList<>();
			List<NearmeType> nearmeAllType = nearmeTypeRepository
					.findByIsactiveOrderByIdAsc(getTypesByCommunityIdRequest.getIsactive());

			// Fetch distinct types from MongoDB
			Bson bson = Filters.and(Filters.eq("communityId", getTypesByCommunityIdRequest.getCommunityId()),
					Filters.eq("isactive", getTypesByCommunityIdRequest.getIsactive() ? 1 : 0));
			DistinctIterable<String> iterable = mongoTemplate.getDb().getCollection("nearme").distinct("type", bson,
					String.class);
			List<String> typeNameList = StreamSupport.stream(iterable.spliterator(), false)
					.collect(Collectors.toList());

			if (getTypesByCommunityIdRequest.getAlltypes()) {
				// If 'alltypes' is true, fetch and compare existing types
				if (!typeNameList.isEmpty()) {
					List<NearmeType> nearmeTypeList = nearmeTypeRepository
							.findByIsactiveOrderByIdAsc(getTypesByCommunityIdRequest.getIsactive());
					for (NearmeType type : nearmeTypeList) {
						if (typeNameList.contains(type.getType())) {
							nearmeExistingType.add(type);
						}
					}
				}

				// Loop through all types and populate the response list
				int count = 0;
				boolean flag;
				for (NearmeType aNearmeAllType : nearmeAllType) {
					flag = false;
					for (int g = count; g < nearmeExistingType.size(); g++) {
						if (String.valueOf(aNearmeAllType.getId())
								.equalsIgnoreCase(String.valueOf(nearmeExistingType.get(g).getId()))) {
							NearmeType existData = createNearmeType(aNearmeAllType, Boolean.TRUE);
							responseNearmeTypeList.add(existData);
							count++;
							flag = true;
						}
						break;
					}
					if (!flag) {
						NearmeType nt = createNearmeType(aNearmeAllType, aNearmeAllType.getIsExist());
						responseNearmeTypeList.add(nt);
					}
				}

			} else {
				// If 'alltypes' is false, fetch only relevant types
				if (!typeNameList.isEmpty()) {
					List<NearmeType> nearmeTypeList = nearmeTypeRepository
							.findByIsactive(getTypesByCommunityIdRequest.getIsactive());
					for (NearmeType type : nearmeTypeList) {
						if (typeNameList.contains(type.getType())) {
							responseNearmeTypeList.add(type);
						}
					}
				}
			}

			// Return response if data is found, else throw NotFoundException
			if (!responseNearmeTypeList.isEmpty()) {
				return ResponseUtils.getNearmeTypeResponse(
						responseNearmeTypeList.stream().map(NearmeType::getNearmeTypeDTO).collect(Collectors.toList()));
			}

			throw new NotFoundException(ErrorMessages.NEARME_TYPE_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private NearmeType createNearmeType(NearmeType source, Boolean isExist) {
		NearmeType nt = new NearmeType();
		nt.setId(source.getId());
		nt.setType(source.getType());
		nt.setLabel(source.getLabel());
		nt.setIconUrl(source.getIconUrl());
		nt.setIsactive(source.getIsactive());
		nt.setIsExist(isExist);
		return nt;
	}

	@Override
	public List<GetNearmeByIdResponse> getNearmeById(GetNearmeByIdRequest getNearmeByIdRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getNearmeById method");
		try {
			List<Nearme> nearmeList = nearmeRepository.findByCommunityIdAndId(getNearmeByIdRequest.getCommunityId(),
					getNearmeByIdRequest.getId());

			if (Objects.nonNull(nearmeList) && nearmeList.size() > 0)
				return ResponseUtils.getNearmeByIdResponse(
						nearmeList.stream().map(Nearme::getNearmeDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.NEARME_NOT_FOUND);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String uploadExcel(String communityId, Integer languageId, MultipartFile nearmeFile, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside uploadExcel method");
		UploadExcelResponse uploadExcelRespo = new UploadExcelResponse();
		JSONObject responseJSON = new JSONObject();

		try {
			File uploadedFile = saveUploadedFile(nearmeFile); // Step 1: Save File
			List<String> extensionHeaders = extractExtensionHeaders(uploadedFile); // Step 2: Extract Extension Headers
			List<Nearme> nearMeDataList = parseExcelRows(uploadedFile, extensionHeaders, communityId, languageId); // Step
																													// 3:
																													// Parse
																													// Excel
			Map<String, Object> processedData = verifyExistingRecords(nearMeDataList, communityId, languageId); // Step
																												// 4:
																												// Verify
																												// Data

			handleProcessedData(processedData, extensionHeaders); // Step 5: Handle Accepted/Rejected Data
			buildResponse(responseJSON, processedData, nearMeDataList); // Step 6: Build Response

			uploadExcelRespo.setResponseObj(responseJSON);

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error("Unexpected Error: ", e);
			throw new InternalServerException();
		}

		return "Near me service excel added";
	}

	public File saveUploadedFile(MultipartFile nearmeFile) throws IOException {
		String filePath = uploadPath + nearmeFile.getOriginalFilename();
		File file = new File(filePath);
		nearmeFile.transferTo(file);
		new PermissionConfig(filePath);
		return file;
	}

	public List<String> extractExtensionHeaders(File file) throws IOException {
		List<String> headers = new ArrayList<>();
		try (FileInputStream fis = new FileInputStream(file); XSSFWorkbook workbook = new XSSFWorkbook(fis)) {
			Sheet sheet = workbook.getSheetAt(0);
			Row headerRow = sheet.getRow(0);

			for (int i = 16; i < headerRow.getLastCellNum(); i++) {
				Cell cell = headerRow.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
				cell.setCellType(CellType.STRING);
				headers.add(cell.toString());
			}
		}
		return headers;
	}

	public List<Nearme> parseExcelRows(File file, List<String> extensionHeaders, String communityId, Integer languageId)
			throws IOException {
		List<Nearme> nearMeDataList = new ArrayList<>();
		try (FileInputStream fis = new FileInputStream(file); XSSFWorkbook workbook = new XSSFWorkbook(fis)) {
			Sheet sheet = workbook.getSheetAt(0);

			for (Row row : sheet) {
				if (row.getRowNum() == 0)
					continue; // Skip header row

				Nearme nm = mapRowToNearme(row, extensionHeaders, communityId, languageId);
				if (nm != null) {
					nearMeDataList.add(nm);
				}
			}
		}
		return nearMeDataList;
	}

	public Nearme mapRowToNearme(Row row, List<String> extensionHeaders, String communityId, Integer languageId) {
		try {
			Nearme nm = new Nearme();
			nm.setCommunityId(communityId);
			nm.setLanguageId(languageId);
			nm.setIsactive(1);
			JSONArray extensionData = new JSONArray();

			for (int cn = 0; cn < row.getLastCellNum(); cn++) {
				Cell cell = row.getCell(cn, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
				cell.setCellType(CellType.STRING);

				if (cn <= 15) {
					mapStandardFields(nm, cell, cn);
				} else {
					addExtensionData(extensionData, extensionHeaders, cell, cn - 16);
				}
			}
			nm.setExtensionData(extensionData);

			if (!nm.getLongitude().isEmpty() && !nm.getLatitude().isEmpty()) {
				nm.setLocation(createLocation(nm.getLongitude(), nm.getLatitude()));
			}
			return nm;
		} catch (Exception ex) {
			return null;
		}
	}

	public void mapStandardFields(Nearme nm, Cell cell, int columnIndex) {
		switch (columnIndex) {
		case 0:
			nm.setId(generateId(cell));
			break;
		case 1:
			nm.setName(cell.toString());
			break;
		case 2:
			nm.setCode(cell.toString());
			break;
		case 3:
			nm.setDescription(cell.toString());
			break;
		case 4:
			nm.setEmail(cell.toString());
			break;
		case 5:
			nm.setPhone(cell.toString());
			break;
		case 6:
			nm.setLatitude(cell.toString());
			break;
		case 7:
			nm.setLongitude(cell.toString());
			break;
		case 8:
			nm.setCountry(cell.toString());
			break;
		case 9:
			nm.setState(cell.toString());
			break;
		case 10:
			nm.setDistrict(cell.toString());
			break;
		case 11:
			nm.setCity(cell.toString());
			break;
		case 12:
			nm.setAddress(cell.toString());
			break;
		case 13:
			nm.setType(cell.toString());
			break;
		case 14:
			nm.setCategory(cell.toString());
			break;
		case 15:
			nm.setTags(parseTags(cell.toString()));
			break;
		}
	}

	public void addExtensionData(JSONArray extensionData, List<String> headers, Cell cell, int headerIndex) {
		if (headerIndex < headers.size()) {
			JSONObject obj = new JSONObject();
			obj.put(headers.get(headerIndex), cell.toString());
			extensionData.add(obj);
		}
	}

	private JSONArray parseTags(String tagsStr) {
		JSONArray tagsArray = new JSONArray();
		if (tagsStr.contains(",")) {
			for (String tag : tagsStr.split(",")) {
				tagsArray.add(tag.trim());
			}
		} else {
			tagsArray.add(tagsStr);
		}
		return tagsArray;
	}

	private Long generateId(Cell cell) {
		if (cell == null || cell.toString().trim().isEmpty()) {
			return SequenceGenerator.generateSequence(Nearme.SEQUENCE_NAME);
		}

		try {
			if (cell.getCellType() == CellType.NUMERIC) {
				long id = (long) cell.getNumericCellValue();
				return id;
			} else {
				String value = cell.toString().trim();
				if (value.contains(".")) {
					value = value.substring(0, value.indexOf("."));
				}
				long id = Long.parseLong(value);
				return id;
			}
		} catch (Exception e) {
			throw new IllegalArgumentException("Invalid ID format at cell " + cell.getAddress(), e);
		}
	}

	public Location createLocation(String longitude, String latitude) {
		Location location = new Location();
		location.setType("Point");
		List<Double> coordinates = Arrays.asList(Double.parseDouble(longitude), Double.parseDouble(latitude));
		location.setCoordinates(coordinates);
		return location;
	}

	private void handleProcessedData(Map<String, Object> processedData, List<String> extensionHeaders) {
		if (processedData.containsKey("acceptedList")) {
			List<Nearme> acceptedList = (List<Nearme>) processedData.get("acceptedList");
			nearmeRepository.saveAll(acceptedList);

			if (extensionHeaders.contains("Barangay")) {
				nearmeBarangayMapping(acceptedList);
			}
		}
	}

	private void buildResponse(JSONObject responseJSON, Map<String, Object> processedData,
			List<Nearme> nearMeDataList) {
		if (!nearMeDataList.isEmpty()) {
			responseJSON.put("success", "File has been uploaded successfully.");
		} else {
			responseJSON.put("failed", "No valid records were found.");
		}
	}

	private void nearmeBarangayMapping(List<Nearme> acceptedObj) {
		List<NearmeBarangayMapping> nearmeBarangayList = new ArrayList<NearmeBarangayMapping>();
		for (Nearme nearmeBarangay : acceptedObj) {
			for (int u = 0; u < nearmeBarangay.getExtensionData().size(); u++) {
				if (nearmeBarangay.getExtensionData().getJSONObject(u).containsKey("Barangay")) {
					if (nearmeBarangayMappingRepository.existsByCommunityIdAndNearmeId(nearmeBarangay.getCommunityId(),
							nearmeBarangay.getId())) {
						NearmeBarangayMapping existingNearmeBarangay = nearmeBarangayMappingRepository
								.findByCommunityIdAndNearmeId(nearmeBarangay.getCommunityId(), nearmeBarangay.getId());
						JSONObject nearmeBarangays = nearmeBarangay.getExtensionData().getJSONObject(u);
						NearmeBarangayMapping nearmeBarangayMapping = new NearmeBarangayMapping();
						JSONArray nearmebarangaysarray = new JSONArray();
						if (String.valueOf(nearmeBarangays.get("Barangay")).contains(",")) {
							String nearmeBarangaysArray[] = String.valueOf(nearmeBarangays.get("Barangay")).split(",");
							nearmebarangaysarray = new JSONArray();
							for (String aNearmeBarangaysArray : nearmeBarangaysArray) {
								nearmebarangaysarray.add(aNearmeBarangaysArray);
							}
							nearmeBarangayMapping = new NearmeBarangayMapping(existingNearmeBarangay.getId(),
									nearmeBarangay.getCommunityId(), nearmeBarangay.getId(), nearmebarangaysarray,
									new Date(), new Date(), "admin", "admin");

						} else {
							nearmebarangaysarray = new JSONArray();
							nearmebarangaysarray.add(String.valueOf(nearmeBarangays.get("Barangay")));
							nearmeBarangayMapping = new NearmeBarangayMapping(existingNearmeBarangay.getId(),
									nearmeBarangay.getCommunityId(), nearmeBarangay.getId(), nearmebarangaysarray,
									new Date(), new Date(), "admin", "admin");
						}
						nearmeBarangayList.add(nearmeBarangayMapping);
					} else {
						JSONObject nearmeBarangays = nearmeBarangay.getExtensionData().getJSONObject(u);
						NearmeBarangayMapping nearmeBarangayMapping = new NearmeBarangayMapping();
						JSONArray nearmebarangaysarray = new JSONArray();
						if (String.valueOf(nearmeBarangays.get("Barangay")).contains(",")) {
							String nearmeBarangaysArray[] = String.valueOf(nearmeBarangays.get("Barangay")).split(",");
							nearmebarangaysarray = new JSONArray();
							for (String aNearmeBarangaysArray : nearmeBarangaysArray) {
								nearmebarangaysarray.add(aNearmeBarangaysArray);
							}
							nearmeBarangayMapping = new NearmeBarangayMapping(
									SequenceGenerator.generateSequence(NearmeBarangayMapping.SEQUENCE_NAME),
									nearmeBarangay.getCommunityId(), nearmeBarangay.getId(), nearmebarangaysarray,
									new Date(), new Date(), "admin", "admin");

						} else {
							nearmebarangaysarray = new JSONArray();
							nearmebarangaysarray.add(String.valueOf(nearmeBarangays.get("Barangay")));
							nearmeBarangayMapping = new NearmeBarangayMapping(
									SequenceGenerator.generateSequence(NearmeBarangayMapping.SEQUENCE_NAME),
									nearmeBarangay.getCommunityId(), nearmeBarangay.getId(), nearmebarangaysarray,
									new Date(), new Date(), "admin", "admin");
						}
						nearmeBarangayList.add(nearmeBarangayMapping);
					}

				}
			}
		}
		nearmeBarangayMappingRepository.saveAll(nearmeBarangayList);

	}

//	public Map<String, Object> verifyExistingRecords(List<Nearme> nearMeDataList, String communityId,
//			Integer languageId) {
//		Map<String, Object> resultMap = new HashMap<String, Object>();
//
//		List<Nearme> finalListOfRecords = new ArrayList<Nearme>();
//
//		List<Nearme> MissingListOfNearmeData = new ArrayList<Nearme>();
//
//		try {
//
//			List<RejectedListOfNearme> getRejectedListNearMeData = new ArrayList<RejectedListOfNearme>();
//
//			List<Nearme> nmexistingrecordlist = nearmeRepository.findByCommunityIdAndLanguageIdAndIsactive(communityId,
//					languageId, 1);
//
//			Map<String, Nearme> existingNearMeMap = new LinkedHashMap<String, Nearme>();
//
//			for (Nearme existingRecord : nmexistingrecordlist)
//				existingNearMeMap.put(existingRecord.getCommunityId() + "_" + existingRecord.getLanguageId() + "_"
//						+ existingRecord.getName() + "_" + existingRecord.getLatitude() + "_"
//						+ existingRecord.getLongitude(), existingRecord);
//
//			for (Nearme excelRecords : nearMeDataList) {
//				if (existingNearMeMap.containsKey(excelRecords.getCommunityId() + "_" + excelRecords.getLanguageId()
//						+ "_" + excelRecords.getName() + "_" + excelRecords.getLatitude() + "_"
//						+ excelRecords.getLongitude())) {
//					Nearme existingNearMeData = existingNearMeMap.get(excelRecords.getCommunityId() + "_"
//							+ excelRecords.getLanguageId() + "_" + excelRecords.getName() + "_"
//							+ excelRecords.getLatitude() + "_" + excelRecords.getLongitude());
//
//					if (existingNearMeData.getId() != 0L && (excelRecords.getId() == (existingNearMeData.getId()))) {
//						finalListOfRecords.add(excelRecords);
//					} else {
//						RejectedListOfNearme rlnmd = new RejectedListOfNearme();
//						rlnmd.setId(excelRecords.getId());
//						rlnmd.setLatitude(excelRecords.getLatitude());
//						rlnmd.setLongitude(excelRecords.getLongitude());
//						rlnmd.setName(excelRecords.getName());
//
//						if ((Long) excelRecords.getId() != null)
//							rlnmd.setReason(
//									"Data Is Already Present For This Name : " + rlnmd.getName() + " and Latitude : "
//											+ rlnmd.getLatitude() + " and Longitude : " + rlnmd.getLongitude());
//						else
//							rlnmd.setReason("Id Missing For This Name : " + rlnmd.getName() + " and Latitude : "
//									+ rlnmd.getLatitude() + " and Longitude : " + rlnmd.getLongitude());
//
//						getRejectedListNearMeData.add(rlnmd);
//					}
//				} else {
//					if ("".equalsIgnoreCase(excelRecords.getName()) || "".equalsIgnoreCase(excelRecords.getLatitude())
//							|| "".equalsIgnoreCase(excelRecords.getLongitude()))
//						MissingListOfNearmeData.add(excelRecords);
//					else
//						finalListOfRecords.add(excelRecords);
//				}
//
//				resultMap.put("acceptedList", finalListOfRecords);
//				resultMap.put("RejectedList", getRejectedListNearMeData);
//				resultMap.put("MissingRecordsList", MissingListOfNearmeData);
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return resultMap;
//	}

	public Map<String, Object> verifyExistingRecords(List<Nearme> nearMeDataList, String communityId,
			Integer languageId) {
		Map<String, Object> resultMap = new HashMap<>();

		List<Nearme> finalListOfRecords = new ArrayList<>();
		List<Nearme> MissingListOfNearmeData = new ArrayList<>();
		List<RejectedListOfNearme> getRejectedListNearMeData = new ArrayList<>();

		try {
// Fetch all existing records for this community + language
			List<Nearme> nmexistingrecordlist = nearmeRepository.findByCommunityIdAndLanguageIdAndIsactive(communityId,
					languageId, 1);

// Create lookup map for existing records
			Map<String, Nearme> existingNearMeMap = new LinkedHashMap<>();
			for (Nearme existingRecord : nmexistingrecordlist) {
				String key = existingRecord.getCommunityId() + "_" + existingRecord.getLanguageId() + "_"
						+ existingRecord.getName() + "_" + existingRecord.getLatitude() + "_"
						+ existingRecord.getLongitude();
				existingNearMeMap.put(key, existingRecord);
			}

			for (Nearme excelRecords : nearMeDataList) {
				String key = excelRecords.getCommunityId() + "_" + excelRecords.getLanguageId() + "_"
						+ excelRecords.getName() + "_" + excelRecords.getLatitude() + "_" + excelRecords.getLongitude();

				if (existingNearMeMap.containsKey(key)) {
					Nearme existingNearMeData = existingNearMeMap.get(key);

					if (existingNearMeData.getId() != null && excelRecords.getId() != null
							&& excelRecords.getId().equals(existingNearMeData.getId())) {

// ✅ Check if category or other fields changed → update record
						boolean isDifferent = false;
						if (!safeEquals(existingNearMeData.getCategory(), excelRecords.getCategory())) {
							existingNearMeData.setCategory(excelRecords.getCategory());
							isDifferent = true;
						}
						if (!safeEquals(existingNearMeData.getDescription(), excelRecords.getDescription())) {
							existingNearMeData.setDescription(excelRecords.getDescription());
							isDifferent = true;
						}
						if (!safeEquals(existingNearMeData.getType(), excelRecords.getType())) {
							existingNearMeData.setType(excelRecords.getType());
							isDifferent = true;
						}
// 👉 You can extend this check for other fields you want to sync

						if (isDifferent) {
							finalListOfRecords.add(existingNearMeData); // updated record → save later
						} else {
// Exact duplicate → reject
							RejectedListOfNearme rlnmd = new RejectedListOfNearme();
							rlnmd.setId(excelRecords.getId());
							rlnmd.setLatitude(excelRecords.getLatitude());
							rlnmd.setLongitude(excelRecords.getLongitude());
							rlnmd.setName(excelRecords.getName());
							rlnmd.setReason("Duplicate data (no changes) for Name: " + rlnmd.getName());
							getRejectedListNearMeData.add(rlnmd);
						}

					} else {
// Same key but mismatched ID → reject
						RejectedListOfNearme rlnmd = new RejectedListOfNearme();
						rlnmd.setId(excelRecords.getId());
						rlnmd.setLatitude(excelRecords.getLatitude());
						rlnmd.setLongitude(excelRecords.getLongitude());
						rlnmd.setName(excelRecords.getName());
						rlnmd.setReason("Data already exists for this Name/Lat/Lng with different ID.");
						getRejectedListNearMeData.add(rlnmd);
					}

				} else {
// New record case
					if ("".equalsIgnoreCase(excelRecords.getName()) || "".equalsIgnoreCase(excelRecords.getLatitude())
							|| "".equalsIgnoreCase(excelRecords.getLongitude())) {
						MissingListOfNearmeData.add(excelRecords);
					} else {
						finalListOfRecords.add(excelRecords);
					}
				}
			}

			resultMap.put("acceptedList", finalListOfRecords);
			resultMap.put("RejectedList", getRejectedListNearMeData);
			resultMap.put("MissingRecordsList", MissingListOfNearmeData);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return resultMap;
	}

//Helper to safely compare values (null-safe)
	private boolean safeEquals(Object a, Object b) {
		if (a == null && b == null)
			return true;
		if (a == null || b == null)
			return false;
		return a.equals(b);
	}

	public String getMissingData(List<Nearme> missingNearmeList) {
		String response = "";
		try {
			Object[] objMissingNearmeNamesArray = (Object[]) missingNearmeList.toArray();
			String responseget = "";

			for (Object tp : objMissingNearmeNamesArray) {
				Object id = ((Nearme) tp).getId();
				if (id != null)
					responseget += (id.toString()) + " , ";
			}
			if (!"".equalsIgnoreCase(responseget)) {
				response = responseget.substring(0, responseget.length() - 2);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return response;
	}

	public double distance(double lat1, double lon1, double lat2, double lon2, String sr) {

		double theta = lon1 - lon2;
		double dist = Math.sin(deg2rad(lat1)) * Math.sin(deg2rad(lat2))
				+ Math.cos(deg2rad(lat1)) * Math.cos(deg2rad(lat2)) * Math.cos(deg2rad(theta));
		dist = Math.acos(dist);
		dist = rad2deg(dist);
		dist = dist * 60 * 1.1515;
		if ("K".equals(sr)) {
			dist = dist * 1.609344;
		}
		return (dist);
	}

	public double deg2rad(double deg) {
		return (deg * Math.PI / 180.0);
	}

	public double rad2deg(double rad) {
		return (rad * 180.0 / Math.PI);

	}

	@Override
	public DownloadExcelResponse downloadExcel(DownloadExcelRequest downloadExcelRequest, UserDTO userDTO) {
		DownloadExcelResponse response = new DownloadExcelResponse();
		JSONObject responseObj = new JSONObject();
		File file = new File("");
		String filePathForStore = "";
		String filePathForDisplay = "";
		Long l1 = System.currentTimeMillis();
		Set<String> uniqueExtensionHeaders = new LinkedHashSet<>();
		Object[] objColumnNamesArray = {};
		Object[] objExistingColumnArray = {};
		List<String> extensionValues = new ArrayList<>();
		List<Object> extensionHeaders = new ArrayList<>();
		List<Object> extensionDataValues = new ArrayList<>();

		try (XSSFWorkbook workbook = new XSSFWorkbook()) {

			List<Nearme> nmrecordlist = nearmeRepository.findByCommunityIdAndLanguageIdAndIsactive(
					downloadExcelRequest.getCommunityId(), downloadExcelRequest.getLanguageId(), 1);
			if (!nmrecordlist.isEmpty()) {
				if (downloadPath != null) {
					filePathForStore = downloadPath;
					filePathForDisplay = downloadPath;
				}

				for (Nearme aNmrecordlist : nmrecordlist) {
					if (aNmrecordlist.getExtensionData() != null && !aNmrecordlist.getExtensionData().isEmpty()) {
						for (int r = 0; r < aNmrecordlist.getExtensionData().size(); r++) {
							JSONObject headerData = aNmrecordlist.getExtensionData().getJSONObject(r);
							uniqueExtensionHeaders.add(String.valueOf(headerData.keys().next()));
						}
					}
				}

				XSSFSheet sheet = workbook.createSheet("Nearme List");

				Iterator<String> value = uniqueExtensionHeaders.iterator();

				if (!uniqueExtensionHeaders.isEmpty()) {
					objExistingColumnArray = new Object[] { "id", "name", "code", "description", "email", "phone",
							"latitude", "longitude", "country", "state", "district", "city", "address", "type",
							"category", "tags" };
					extensionHeaders = new ArrayList<>(Arrays.asList(objExistingColumnArray));
					while (value.hasNext())
						extensionHeaders.add(value.next());

					objColumnNamesArray = extensionHeaders.toArray();
				} else {
					objColumnNamesArray = new Object[] { "id", "name", "code", "description", "email", "phone",
							"latitude", "longitude", "country", "state", "district", "city", "address", "type",
							"category", "tags" };
				}

				Map<String, Object[]> data = new LinkedHashMap<>();

				data.put("1", objColumnNamesArray);

				Integer count = 2;

				for (Nearme aNmrecordlist : nmrecordlist) {
					long id = aNmrecordlist.getId();
					List<Object> tags = new ArrayList<>();
					extensionValues = new ArrayList<>();
					StringBuilder tagvalue = new StringBuilder();
					tags = (List<Object>) aNmrecordlist.getTags();
					if (tags != null) {
						for (Object tag : tags) {
							tagvalue.append(tag.toString()).append(",");
						}

						if (tagvalue.length() > 0)
							tagvalue.setLength(tagvalue.length() - 1);
					}

					if (aNmrecordlist.getExtensionData() != null && !aNmrecordlist.getExtensionData().isEmpty()) {
						for (int t = 0; t < aNmrecordlist.getExtensionData().size(); t++) {
							JSONObject extensionDataObject = aNmrecordlist.getExtensionData().getJSONObject(t);
							extensionValues.add(
									extensionDataObject.getString(String.valueOf(extensionDataObject.keys().next())));
						}
					}

					Object[] getData;

					if (!extensionValues.isEmpty()) {
						getData = new Object[] { id, aNmrecordlist.getName(), aNmrecordlist.getCode(),
								aNmrecordlist.getDescription(), aNmrecordlist.getEmail(), aNmrecordlist.getPhone(),
								aNmrecordlist.getLatitude(), aNmrecordlist.getLongitude(), aNmrecordlist.getCountry(),
								aNmrecordlist.getState(), aNmrecordlist.getDistrict(), aNmrecordlist.getCity(),
								aNmrecordlist.getAddress(), aNmrecordlist.getType(), aNmrecordlist.getCategory(),
								tagvalue.toString() };
						extensionDataValues = new ArrayList<>(Arrays.asList(getData));
						extensionDataValues.addAll(extensionValues);
						getData = extensionDataValues.toArray();
					} else {
						getData = new Object[] { id, aNmrecordlist.getName(), aNmrecordlist.getCode(),
								aNmrecordlist.getDescription(), aNmrecordlist.getEmail(), aNmrecordlist.getPhone(),
								aNmrecordlist.getLatitude(), aNmrecordlist.getLongitude(), aNmrecordlist.getCountry(),
								aNmrecordlist.getState(), aNmrecordlist.getDistrict(), aNmrecordlist.getCity(),
								aNmrecordlist.getAddress(), aNmrecordlist.getType(), aNmrecordlist.getCategory(),
								tagvalue.toString() };
					}

					data.put(count.toString(), getData);
					count++;
				}

				Set<String> keyset = data.keySet();
				int rownum = 0;
				for (String key : keyset) {
					Row row = sheet.createRow(rownum++);
					Object[] objArr = data.get(key);
					int cellnum = 0;
					for (Object obj : objArr) {
						org.apache.poi.ss.usermodel.Cell cell = row.createCell(cellnum++);
						if (obj instanceof String) {
							cell.setCellValue((String) obj);
						} else if (obj instanceof Integer) {
							cell.setCellValue((Integer) obj);
						} else if (obj instanceof Long) {
							cell.setCellValue((Long) obj);
						}
					}
				}
				try (FileOutputStream out = new FileOutputStream(filePathForStore + "/" + "Nearme" + l1 + ".xlsx")) {
					workbook.write(out);
					file = new File(filePathForStore + "Nearme" + l1 + ".xlsx");
					file.getParentFile().mkdir();
					new PermissionConfig(file.getPath());
				} catch (Exception e) {
					e.printStackTrace();
				}
				responseObj.put("success", filePathForDisplay + "Nearme" + l1 + ".xlsx");

				responseObj.put("fileData",
						responseObj.getString("success") != null
								? fileToByteArray.encoder(responseObj.getString("success"))
								: null);

				response.setResponseObject(responseObj);
			} else {
				filePathForStore = defaultPath;
				file = new File(filePathForStore);
				new PermissionConfig(file.getPath());
				responseObj.put("success", filePathForStore);
				responseObj.put("fileData",
						responseObj.getString("success") != null
								? fileToByteArray.encoder(responseObj.getString("success"))
								: null);
				response.setResponseObject(responseObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
			responseObj.put("error", "An error occurred while processing the request.");
			responseObj.put("details", e.getMessage() != null ? e.getMessage() : "No details available.");
			response.setResponseObject(responseObj);
		}
		return response;
	}

	@Override
	public String addNearmeType(AddNearmeTypeRequest addNearmeTypeRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside addNearmeType method");

		try {
			if (addNearmeTypeRequest.getType() != null && !addNearmeTypeRequest.getType().isEmpty()
					&& addNearmeTypeRequest.getLabel() != null && !addNearmeTypeRequest.getLabel().isEmpty()) {
				if (!nearmeTypeRepository.existsByLabel(addNearmeTypeRequest.getLabel())) {
					if (!nearmeTypeRepository.existsByType(addNearmeTypeRequest.getType())) {
						NearmeType nearmeType = new NearmeType(
								SequenceGenerator.generateSequence(NearmeType.SEQUENCE_NAME),
								addNearmeTypeRequest.getType(), addNearmeTypeRequest.getLabel(),
								addNearmeTypeRequest.getCode() != null ? addNearmeTypeRequest.getCode() : null,
								addNearmeTypeRequest.getIconUrl() != null ? addNearmeTypeRequest.getIconUrl() : null,
								addNearmeTypeRequest.getIsactive(), new Date(), new Date());
						nearmeTypeRepository.save(nearmeType);

						return DashboardMessages.ADD_NEARMETYPE;
					}
					throw new NotFoundException(ErrorMessages.DUPLICATE_ENTRY);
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
	public String updateNearmeType(UpdateNearmeTypeRequest updateNearmeTypeRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside updateNearmeType method");

		try {
			if (updateNearmeTypeRequest.getId() != 0L && updateNearmeTypeRequest.getType() != null
					&& !updateNearmeTypeRequest.getType().isEmpty() && updateNearmeTypeRequest.getLabel() != null
					&& !updateNearmeTypeRequest.getLabel().isEmpty()) {
				if (nearmeTypeRepository.existsByLabelAndId(updateNearmeTypeRequest.getLabel(),
						updateNearmeTypeRequest.getId())) {
					NearmeType nearmeType = nearmeTypeRepository.findById(updateNearmeTypeRequest.getId()).get();

					nearmeType = new NearmeType(updateNearmeTypeRequest.getId(),
							updateNearmeTypeRequest.getType() != null ? updateNearmeTypeRequest.getType()
									: nearmeType.getType(),
							updateNearmeTypeRequest.getLabel() != null ? updateNearmeTypeRequest.getLabel()
									: nearmeType.getLabel(),
							updateNearmeTypeRequest.getCode() != null ? updateNearmeTypeRequest.getCode()
									: nearmeType.getCode(),
							updateNearmeTypeRequest.getIconUrl() != null ? updateNearmeTypeRequest.getIconUrl()
									: nearmeType.getIconUrl(),
							updateNearmeTypeRequest.getIsactive() != null ? updateNearmeTypeRequest.getIsactive()
									: nearmeType.getIsactive(),
							nearmeType.getCreatedDate(), new Date());
					nearmeTypeRepository.save(nearmeType);

					return DashboardMessages.UPDATE_NEARMETYPE;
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
	public String cloneNearmeDataUsingCommunityId(
			@Valid CloneNearmeDataUsingCommunityId cloneNearmeDataUsingCommunityId, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside cloneNearmeDataUsingCommunityId method");

		try {
			if (cloneNearmeDataUsingCommunityId.getCommunityId() != null
					&& cloneNearmeDataUsingCommunityId.getTargetCommunityId() != null) {
				if (nearmeRepository.existsByCommunityIdAndLanguageId(cloneNearmeDataUsingCommunityId.getCommunityId(),
						cloneNearmeDataUsingCommunityId.getDefaultLanguageId())
						&& !nearmeRepository.existsByCommunityIdAndLanguageId(
								cloneNearmeDataUsingCommunityId.getTargetCommunityId(),
								cloneNearmeDataUsingCommunityId.getTargetLanguageId())) {
					List<Nearme> nearmeOfGlobalCommunity = nearmeRepository.findByCommunityIdAndLanguageIdAndIsactive(
							cloneNearmeDataUsingCommunityId.getCommunityId(),
							cloneNearmeDataUsingCommunityId.getDefaultLanguageId(), 1);

					for (Nearme nm : nearmeOfGlobalCommunity) {
						Nearme nearme = new Nearme(SequenceGenerator.generateSequence(Nearme.SEQUENCE_NAME),
								cloneNearmeDataUsingCommunityId.getTargetCommunityId(), nm.getName(),
								nm.getDescription(), nm.getCode(), nm.getEmail(), nm.getPhone(), nm.getLatitude(),
								nm.getLongitude(), nm.getCountry(), nm.getState(), nm.getDistrict(), nm.getCity(),
								nm.getArea(), nm.getPostalCode(), nm.getType(), nm.getSubtype(), nm.getTags(),
								nm.getScope(), nm.getApplicantsCount(), nm.getAvgRatings(), nm.getAddress(),
								nm.getAdditionalInfo(), nm.getOtherRemarks(), nm.getIsactive(),
								cloneNearmeDataUsingCommunityId.getTargetLanguageId(), nm.getLocation(), "admin");

						nearmeRepository.save(nearme);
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
	public GetNearmeForCloneByCommunityIdResponse getNearmeForCloneByCommunityId(
			@Valid GetNearmeForCloneByCommunityIdRequest getNearmeByCommunityIdRequest, UserDTO userDTO) {
		GetNearmeForCloneByCommunityIdResponse getNearmeForCloneByCommunityIdResponse = new GetNearmeForCloneByCommunityIdResponse();
		try {
			List<Nearme> nearmeList = new ArrayList<Nearme>();

			if (getNearmeByCommunityIdRequest.getCommunityId() != null) {
				if (getNearmeByCommunityIdRequest.getCommunityId() != null
						&& getNearmeByCommunityIdRequest.getCountryName() != null
						&& getNearmeByCommunityIdRequest.getStateName() != null
						&& getNearmeByCommunityIdRequest.getDistrictName() != null
						&& getNearmeByCommunityIdRequest.getCityName() != null
						&& getNearmeByCommunityIdRequest.getTypes() != null) {
					nearmeList = nearmeRepository
							.findByCommunityIdAndCountryAndStateInAndDistrictInAndCityInAndIsactiveAndTypeIn(
									getNearmeByCommunityIdRequest.getCommunityId(),
									getNearmeByCommunityIdRequest.getCountryName(),
									getNearmeByCommunityIdRequest.getStateName(),
									getNearmeByCommunityIdRequest.getDistrictName(),
									getNearmeByCommunityIdRequest.getCityName(), 1,
									getNearmeByCommunityIdRequest.getTypes());
				} else if (getNearmeByCommunityIdRequest.getCommunityId() != null
						&& getNearmeByCommunityIdRequest.getCountryName() != null
						&& getNearmeByCommunityIdRequest.getStateName() != null
						&& getNearmeByCommunityIdRequest.getDistrictName() != null
						&& getNearmeByCommunityIdRequest.getTypes() != null) {
					nearmeList = nearmeRepository
							.findByCommunityIdAndCountryAndStateInAndDistrictInAndIsactiveAndTypeIn(
									getNearmeByCommunityIdRequest.getCommunityId(),
									getNearmeByCommunityIdRequest.getCountryName(),
									getNearmeByCommunityIdRequest.getStateName(),
									getNearmeByCommunityIdRequest.getDistrictName(), 1,
									getNearmeByCommunityIdRequest.getTypes());
				} else if (getNearmeByCommunityIdRequest.getCommunityId() != null
						&& getNearmeByCommunityIdRequest.getCountryName() != null
						&& getNearmeByCommunityIdRequest.getStateName() != null
						&& getNearmeByCommunityIdRequest.getTypes() != null) {
					nearmeList = nearmeRepository.findByCommunityIdAndCountryAndStateInAndIsactiveAndTypeIn(
							getNearmeByCommunityIdRequest.getCommunityId(),
							getNearmeByCommunityIdRequest.getCountryName(),
							getNearmeByCommunityIdRequest.getStateName(), 1, getNearmeByCommunityIdRequest.getTypes());
				} else if (getNearmeByCommunityIdRequest.getCommunityId() != null
						&& getNearmeByCommunityIdRequest.getCountryName() != null
						&& getNearmeByCommunityIdRequest.getTypes() != null) {
					nearmeList = nearmeRepository.findByCommunityIdAndCountryInAndIsactiveAndTypeIn(
							getNearmeByCommunityIdRequest.getCommunityId(),
							getNearmeByCommunityIdRequest.getCountryName(), 1,
							getNearmeByCommunityIdRequest.getTypes());
				}

				else if (getNearmeByCommunityIdRequest.getCommunityId() != null
						&& getNearmeByCommunityIdRequest.getTypes() != null
						&& getNearmeByCommunityIdRequest.getCountryName() == null
						&& getNearmeByCommunityIdRequest.getStateName() == null
						&& getNearmeByCommunityIdRequest.getDistrictName() == null
						&& getNearmeByCommunityIdRequest.getCityName() == null) {
					nearmeList = nearmeRepository.findByCommunityIdAndIsactiveAndTypeIn(
							getNearmeByCommunityIdRequest.getCommunityId(), 1,
							getNearmeByCommunityIdRequest.getTypes());
				}

				getNearmeForCloneByCommunityIdResponse.setNearmeList(nearmeList);

				return getNearmeForCloneByCommunityIdResponse;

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
	public GetNearmeLocationFilterForCloneByCommunityIdResponse getNearmeLocationFilterForCloneByCommunityId(
			@Valid GetNearmeLocationFilterForCloneByCommunityIdRequest getNearmeLocationFilterForCloneByCommunityIdRequest,
			UserDTO userDTO) {
		GetNearmeLocationFilterForCloneByCommunityIdResponse getNearmeLocationFilterForCloneByCommunityIdResponse = new GetNearmeLocationFilterForCloneByCommunityIdResponse();
		try {
			List<Nearme> nearmeList = new ArrayList<Nearme>();

			if (getNearmeLocationFilterForCloneByCommunityIdRequest.getCommunityId() != null) {
				nearmeList = nearmeRepository.findByCommunityIdAndIsactiveOrderByCountryAsc(
						getNearmeLocationFilterForCloneByCommunityIdRequest.getCommunityId(), 1);
				JSONObject countryobj = new JSONObject();
				JSONObject stateobj = new JSONObject();
				JSONObject distobj = new JSONObject();
				JSONArray cityarr = new JSONArray();

				for (Nearme nm : nearmeList) {

					stateobj = new JSONObject();
					distobj = new JSONObject();
					cityarr = new JSONArray();

					if ((nm.getCountry() != null && nm.getState() != null && nm.getDistrict() != null
							&& nm.getCity() != null)
							&& (!"NULL".equalsIgnoreCase(nm.getCountry()) && !"NULL".equalsIgnoreCase(nm.getState())
									&& !"NULL".equalsIgnoreCase(nm.getDistrict())
									&& !"NULL".equalsIgnoreCase(nm.getCity()))
							&& (!"".equalsIgnoreCase(nm.getCountry()) && !"".equalsIgnoreCase(nm.getState())
									&& !"".equalsIgnoreCase(nm.getDistrict()) && !"".equalsIgnoreCase(nm.getCity()))) {

						if (countryobj.containsKey(nm.getCountry())) {

							stateobj = countryobj.getJSONObject(nm.getCountry());

							if (stateobj.containsKey(nm.getState())) {

								distobj = stateobj.getJSONObject(nm.getState());

								if (distobj.containsKey(nm.getDistrict())) {

									cityarr = distobj.getJSONArray(nm.getDistrict());

									if (cityarr.contains(nm.getCity())) {
										continue;
									}

								}

							}

						}

						cityarr.add(nm.getCity());
						distobj.put(nm.getDistrict(), cityarr);
						stateobj.put(nm.getState(), distobj);
						countryobj.put(nm.getCountry(), stateobj);
					}

//						if (countryobj.containsKey(nm.getCountry())) {
//
//							stateobj = countryobj.getJSONObject(nm.getCountry());
//							
//							if (stateobj.containsKey(nm.getState())) {
//
//								distobj = stateobj.getJSONObject(nm.getState());
//								
//								if (distobj.containsKey(nm.getDistrict())) {
//
//									cityarr = distobj.getJSONArray(nm.getDistrict());
//									
//									if (!cityarr.contains(nm.getCity())) {
//										cityarr.add(nm.getCity());
//										distobj.put(nm.getDistrict(), cityarr);
//										stateobj.put(nm.getState(), distobj);
//										countryobj.put(nm.getCountry(), stateobj);
//									}else {
//										continue;
//									}
//
//								} else {
//									cityarr.add(nm.getCity());
//									distobj.put(nm.getDistrict(), cityarr);
//									stateobj.put(nm.getState(), distobj);
//									countryobj.put(nm.getCountry(), stateobj);
//								}
//
//							} else {
//								cityarr.add(nm.getCity());
//								distobj.put(nm.getDistrict(), cityarr);
//								stateobj.put(nm.getState(), distobj);
//								countryobj.put(nm.getCountry(), stateobj);
//							}
//
//						} else {
//
//							cityarr.add(nm.getCity());
//							distobj.put(nm.getDistrict(), cityarr);
//							stateobj.put(nm.getState(), distobj);
//							countryobj.put(nm.getCountry(), stateobj);
//						}
//					}

				}

				getNearmeLocationFilterForCloneByCommunityIdResponse.setNearmeLocationFilter(countryobj);

				return getNearmeLocationFilterForCloneByCommunityIdResponse;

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
	public String cloneNearmeDataForMultipleCommunityId(
			@Valid CloneNearmeDataForMultipleCommunityIdRequest cloneNearmeDataForMultipleCommunityIdRequest,
			UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside cloneNearmeDataForMultipleCommunityId method");

		try {
			if (cloneNearmeDataForMultipleCommunityIdRequest.getTargetCommunityId() != null
					&& cloneNearmeDataForMultipleCommunityIdRequest.getTargetLanguageId() != null) {
				if (cloneNearmeDataForMultipleCommunityIdRequest.getNearmeList().size() > 0) {

					for (Nearme nm : cloneNearmeDataForMultipleCommunityIdRequest.getNearmeList()) {
						Nearme nearme = new Nearme(SequenceGenerator.generateSequence(Nearme.SEQUENCE_NAME),
								cloneNearmeDataForMultipleCommunityIdRequest.getTargetCommunityId(), nm.getName(),
								nm.getDescription(), nm.getCode(), nm.getEmail(), nm.getPhone(), nm.getLatitude(),
								nm.getLongitude(), nm.getCountry(), nm.getState(), nm.getDistrict(), nm.getCity(),
								nm.getArea(), nm.getPostalCode(), nm.getType(), nm.getSubtype(), nm.getTags(),
								nm.getScope(), nm.getApplicantsCount(), nm.getAvgRatings(), nm.getAddress(),
								nm.getAdditionalInfo(), nm.getOtherRemarks(), nm.getIsactive(),
								cloneNearmeDataForMultipleCommunityIdRequest.getTargetLanguageId(), nm.getLocation(),
								"admin");

						nearmeRepository.save(nearme);
					}

					return DashboardMessages.MSG_CLONE_GLOBAL_DATA;
				}
				throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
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
	public GetNearmeFilterDataByCommunityIdResponse getNearmeFilterDataByCommunityId(
			@Valid GetNearmeFilterDataByCommunityIdRequest getNearmeFilterDataByCommunityIdRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getNearmeFilterDataByCommunityId method");
		JSONObject responseObject = new JSONObject();
		List<Nearme> nearmeList = new ArrayList<Nearme>();
		GetNearmeFilterDataByCommunityIdResponse getNearmeFilterDataByCommunityIdResponse = new GetNearmeFilterDataByCommunityIdResponse();
		try {
			if (getNearmeFilterDataByCommunityIdRequest.getCommunityId() != null
					&& getNearmeFilterDataByCommunityIdRequest.getLanguageId() != null) {
				if (getNearmeFilterDataByCommunityIdRequest.getState() == null
						&& getNearmeFilterDataByCommunityIdRequest.getTownship() == null
						&& getNearmeFilterDataByCommunityIdRequest.getCategory() == null) {
					nearmeList = nearmeRepository.findByCommunityIdAndLanguageIdAndIsactiveOrderByStateAsc(
							getNearmeFilterDataByCommunityIdRequest.getCommunityId(),
							getNearmeFilterDataByCommunityIdRequest.getLanguageId(), 1);
					responseObject = getNearmeData(nearmeList, getNearmeFilterDataByCommunityIdRequest.getCategory());
				}
				if (getNearmeFilterDataByCommunityIdRequest.getState() != null
						&& getNearmeFilterDataByCommunityIdRequest.getTownship() == null
						&& getNearmeFilterDataByCommunityIdRequest.getCategory() == null) {
					nearmeList = nearmeRepository.findByCommunityIdAndLanguageIdAndStateAndIsactiveOrderByStateAsc(
							getNearmeFilterDataByCommunityIdRequest.getCommunityId(),
							getNearmeFilterDataByCommunityIdRequest.getLanguageId(),
							getNearmeFilterDataByCommunityIdRequest.getState(), 1);
					responseObject = getNearmeData(nearmeList, getNearmeFilterDataByCommunityIdRequest.getCategory());
				}
				if (getNearmeFilterDataByCommunityIdRequest.getState() != null
						&& getNearmeFilterDataByCommunityIdRequest.getTownship() != null
						&& getNearmeFilterDataByCommunityIdRequest.getCategory() == null) {
					nearmeList = nearmeRepository
							.findByCommunityIdAndLanguageIdAndStateAndCodeAndIsactiveOrderByStateAsc(
									getNearmeFilterDataByCommunityIdRequest.getCommunityId(),
									getNearmeFilterDataByCommunityIdRequest.getLanguageId(),
									getNearmeFilterDataByCommunityIdRequest.getState(),
									getNearmeFilterDataByCommunityIdRequest.getTownship(), 1);
					responseObject = getNearmeData(nearmeList, getNearmeFilterDataByCommunityIdRequest.getCategory());
				}
				if (getNearmeFilterDataByCommunityIdRequest.getState() != null
						&& getNearmeFilterDataByCommunityIdRequest.getTownship() != null
						&& getNearmeFilterDataByCommunityIdRequest.getCategory() != null) {
					nearmeList = nearmeRepository
							.findByCommunityIdAndLanguageIdAndStateAndCodeAndIsactiveOrderByStateAsc(
									getNearmeFilterDataByCommunityIdRequest.getCommunityId(),
									getNearmeFilterDataByCommunityIdRequest.getLanguageId(),
									getNearmeFilterDataByCommunityIdRequest.getState(),
									getNearmeFilterDataByCommunityIdRequest.getTownship(), 1);
					responseObject = getNearmeData(nearmeList, getNearmeFilterDataByCommunityIdRequest.getCategory());
				}
				getNearmeFilterDataByCommunityIdResponse.setResponse(responseObject);

				return getNearmeFilterDataByCommunityIdResponse;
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

	public JSONObject getNearmeData(List<Nearme> nearmeList, String category) {
		JSONObject responseObj = new JSONObject();
		try {
			if (nearmeList != null && nearmeList.size() > 0 && category == null) {
				JSONArray dataArray = new JSONArray();
				for (Nearme aNearmeList : nearmeList) {
					dataArray = new JSONArray();
					if (aNearmeList.getExtensionData() != null && aNearmeList.getExtensionData().size() > 0) {
						for (int j = 0; j < aNearmeList.getExtensionData().size(); j++) {
							JSONObject extensionData = (JSONObject) aNearmeList.getExtensionData().get(j);
							boolean condition = String.valueOf(extensionData.keys().next()) != null
									&& !"".equalsIgnoreCase(String.valueOf(extensionData.keys().next()))
									&& extensionData.getString(String.valueOf(extensionData.keys().next())) != null
									&& !"".equalsIgnoreCase(
											extensionData.getString(String.valueOf(extensionData.keys().next())));
							if (condition) {
								dataArray.add(extensionData.getString(String.valueOf(extensionData.keys().next())));
							}

						}
						responseObj.put(aNearmeList.getState(), dataArray);
					}

				}
				return responseObj;
			} else if (nearmeList != null && nearmeList.size() > 0 && category != null) {
				JSONArray dataArray = new JSONArray();
				for (Nearme aNearmeList : nearmeList) {
					if (aNearmeList.getExtensionData().size() > 0) {
						for (int j = 0; j < aNearmeList.getExtensionData().size(); j++) {
							JSONObject extensionData = (JSONObject) aNearmeList.getExtensionData().get(j);
							if (category.equalsIgnoreCase(String.valueOf(extensionData.keys().next()))) {
								dataArray.add(extensionData.getString(String.valueOf(extensionData.keys().next())));
							}
						}
						responseObj.put(aNearmeList.getState(), dataArray);
					}

				}
				return responseObj;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseObj;
	}

	@Override
	public GetStateListForNearmeByCommunityIdResponse getStateListForNearmeByCommunityId(
			@Valid GetStateListForNearmeByCommunityIdRequest getStateListForNearmeByCommunityIdRequest,
			UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getStateListForNearmeByCommunityId method");
		List<Nearme> stateNearmeList = new ArrayList<Nearme>();
		List<Nearme> townshipNearmeList = new ArrayList<Nearme>();
		JSONObject dataObject = new JSONObject();
		JSONArray townshipArray = new JSONArray();
		GetStateListForNearmeByCommunityIdResponse getStateListForNearmeByCommunityIdResponse = new GetStateListForNearmeByCommunityIdResponse();
		try {
			if (getStateListForNearmeByCommunityIdRequest.getCommunityId() != null) {
				stateNearmeList = nearmeRepository.findByCommunityIdAndLanguageIdAndIsactiveOrderByStateAsc(
						getStateListForNearmeByCommunityIdRequest.getCommunityId(),
						getStateListForNearmeByCommunityIdRequest.getLanguageId() != null
								? getStateListForNearmeByCommunityIdRequest.getLanguageId()
								: 1,
						1);
				for (Nearme aStateNearmeList : stateNearmeList) {
					if (aStateNearmeList.getState() != null && !"".equalsIgnoreCase(aStateNearmeList.getState())) {
						townshipArray = new JSONArray();
						townshipNearmeList = nearmeRepository
								.findByCommunityIdAndLanguageIdAndStateAndIsactiveOrderByStateAsc(
										getStateListForNearmeByCommunityIdRequest.getCommunityId(),
										getStateListForNearmeByCommunityIdRequest.getLanguageId() != null
												? getStateListForNearmeByCommunityIdRequest.getLanguageId()
												: 1,
										aStateNearmeList.getState(), 1);
						for (Nearme aTownshipNearmeList : townshipNearmeList) {
							JSONObject townshipObject = new JSONObject();
							townshipObject.put(aTownshipNearmeList.getCode(), aTownshipNearmeList.getExtensionData());
							townshipArray.add(townshipObject);
						}
						dataObject.put(aStateNearmeList.getState(), townshipArray);
					}
				}
				getStateListForNearmeByCommunityIdResponse.setStateList(dataObject);

				return getStateListForNearmeByCommunityIdResponse;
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
	public String updateContactDetailsUsingCommunityId(
			UpdateContactDetailsUsingCommunityIdRequest updateContactDetailsUsingCommunityIdRequest, UserDTO userDTO) {
		try {
			if (updateContactDetailsUsingCommunityIdRequest.getCommunityId() != null
					&& updateContactDetailsUsingCommunityIdRequest.getState() != null
					&& updateContactDetailsUsingCommunityIdRequest.getCode() != null
					&& updateContactDetailsUsingCommunityIdRequest.getCategory() != null
					&& updateContactDetailsUsingCommunityIdRequest.getPersonName() != null
					&& updateContactDetailsUsingCommunityIdRequest.getPersonContactNumber() != null) {
				List<Nearme> townshipNearmeList = nearmeRepository
						.findByCommunityIdAndLanguageIdAndStateAndCodeAndIsactive(
								updateContactDetailsUsingCommunityIdRequest.getCommunityId(),
								updateContactDetailsUsingCommunityIdRequest.getLanguageId() != null
										? updateContactDetailsUsingCommunityIdRequest.getLanguageId()
										: 1,
								updateContactDetailsUsingCommunityIdRequest.getState(),
								updateContactDetailsUsingCommunityIdRequest.getCode(), 1);
				if (townshipNearmeList != null) {
					for (Nearme nearmeData : townshipNearmeList) {
						if (nearmeData.getExtensionData() != null) {
							for (int k = 0; k < nearmeData.getExtensionData().size(); k++) {
								JSONObject obj = nearmeData.getExtensionData().getJSONObject(k);
								if (obj.containsKey(updateContactDetailsUsingCommunityIdRequest.getCategory())) {
									String existingValue = obj
											.getString(updateContactDetailsUsingCommunityIdRequest.getCategory());
									String[] personDetails = existingValue.split("-");
									personDetails[0] = updateContactDetailsUsingCommunityIdRequest.getPersonName();
									personDetails[1] = updateContactDetailsUsingCommunityIdRequest
											.getPersonContactNumber();
									String updatedValue = String.valueOf(personDetails[0]) + "-"
											+ String.valueOf(personDetails[1]);
									obj.put(updateContactDetailsUsingCommunityIdRequest.getCategory(), updatedValue);
								}
							}
							nearmeData.setExtensionData(nearmeData.getExtensionData());
						}
						nearmeRepository.save(nearmeData);
					}
					return DashboardMessages.UPDATE_NEARME;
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
	public String addContactDetailsUsingCommunityId(
			AddContactDetailsUsingCommunityIdRequest addContactDetailsUsingCommunityIdRequest, UserDTO userDTO) {
		try {
			validateRequest(addContactDetailsUsingCommunityIdRequest);

			List<Nearme> townshipNearmeList = nearmeRepository.findByCommunityIdAndLanguageIdAndStateAndCodeAndIsactive(
					addContactDetailsUsingCommunityIdRequest.getCommunityId(),
					addContactDetailsUsingCommunityIdRequest.getLanguageId() != null
							? addContactDetailsUsingCommunityIdRequest.getLanguageId()
							: 1,
					addContactDetailsUsingCommunityIdRequest.getState(),
					addContactDetailsUsingCommunityIdRequest.getCode(), 1);

			if (townshipNearmeList != null && !townshipNearmeList.isEmpty()) {
				return processExistingNearme(townshipNearmeList, addContactDetailsUsingCommunityIdRequest);
			} else {
				return createNewNearme(addContactDetailsUsingCommunityIdRequest);
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void validateRequest(AddContactDetailsUsingCommunityIdRequest request) {
		if (request.getCommunityId() == null || request.getState() == null || request.getCode() == null
				//|| request.getCategory() == null 
				|| request.getPersonName() == null
				|| request.getPersonContactNumber() == null) {
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		}
	}

	private String processExistingNearme(List<Nearme> townshipNearmeList,
			AddContactDetailsUsingCommunityIdRequest request) {
		for (Nearme nearme : townshipNearmeList) {
			if (nearme.getExtensionData() != null && !nearme.getExtensionData().isEmpty()) {
//				if (isDuplicateEntry(nearme, request.getCategory())) {
//					throw new NotFoundException(ErrorMessages.DUPLICATE_ENTRY);
//				}
				addContactDetails(nearme, request);
			} else {
				addContactDetails(nearme, request);
			}
		}
		return AppMessages.MSG_ADD_NEARME;
	}
	

	private boolean isDuplicateEntry(Nearme nearme, String category) {
		for (int k = 0; k < nearme.getExtensionData().size(); k++) {
			JSONObject obj = nearme.getExtensionData().getJSONObject(k);
			if (obj.containsKey(category)) {
				return true;
			}
		}
		return false;
	}

	private void addContactDetails(Nearme nearme, AddContactDetailsUsingCommunityIdRequest request) {
		JSONArray contactDetailsArray = new JSONArray();
		JSONObject contactDetailsObject = new JSONObject();
//		contactDetailsObject.put(request.getCategory(),
//				request.getPersonName() + "-" + request.getPersonContactNumber());
		String category = request.getCategory() != null ? request.getCategory() : "Uncategorized";
		contactDetailsObject.put(category, request.getPersonName() + "-" + request.getPersonContactNumber());
		if (nearme.getExtensionData() != null && !nearme.getExtensionData().isEmpty()) {
			for (int a = 0; a < nearme.getExtensionData().size(); a++) {
				contactDetailsArray.add(nearme.getExtensionData().getJSONObject(a));
			}
		}
		contactDetailsArray.add(contactDetailsObject);
		nearme.setExtensionData(contactDetailsArray);
		

		nearmeRepository.save(nearme);
		
	}

	private String createNewNearme(AddContactDetailsUsingCommunityIdRequest request) {
		JSONObject contactDetailsObject = new JSONObject();
		contactDetailsObject.put(request.getCategory(),
				request.getPersonName() + "-" + request.getPersonContactNumber());
		JSONArray contactDetailsArray = new JSONArray();
		contactDetailsArray.add(contactDetailsObject);
		JSONArray tags = new JSONArray();
		tags.add("Case Facility Center");
		Nearme nearme = new Nearme(SequenceGenerator.generateSequence(Nearme.SEQUENCE_NAME), request.getCommunityId(),
				request.getCode(), "", request.getCode(), "", "", "", "", "", request.getState(), "", "", "", "",
				"Case Facility Center", "", tags, "", 0, 0, "", "", "", 1, request.getLanguageId(), new Location(),
				contactDetailsArray, "admin");
		nearmeRepository.save(nearme);
		return AppMessages.MSG_ADD_NEARME;
	}

	@Override
	public GetNearmeExtensionDataResponse getNearmeExtensionData(UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getNearmeExtensionData method");
		List<NearmeExtensionCategoryData> getNearmeExtensionData = new ArrayList<NearmeExtensionCategoryData>();
		try {
			GetNearmeExtensionDataResponse getNearmeExtensionDataResponse = new GetNearmeExtensionDataResponse();
			Query query = new Query();
			query.addCriteria(Criteria.where("isactive").is(Boolean.TRUE));
			getNearmeExtensionData = mongoTemplate.find(query, NearmeExtensionCategoryData.class);
			getNearmeExtensionDataResponse.setGetNearmeExtensionDataList(getNearmeExtensionData);
			return getNearmeExtensionDataResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<SearchNearmeByNameResponse> searchNearmeByName(SearchNearmeByNameRequest searchNearmeByNameRequest,
			UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside searchNearmeByCommunityId method");
		try {

			if (searchNearmeByNameRequest.getName() != null && searchNearmeByNameRequest.getCommunityId() != null) {
				List<Nearme> nearmeList = new ArrayList<Nearme>();
				List<Nearme> searchNearmeList = new ArrayList<Nearme>();
				double distance = 0.0;

				if (searchNearmeByNameRequest.getTags() != null && searchNearmeByNameRequest.getTags().size() > 0) {
					Query query = new Query();
					query.addCriteria(Criteria.where("tags").in(searchNearmeByNameRequest.getTags())
							.andOperator(Criteria.where("communityId").is(searchNearmeByNameRequest.getCommunityId())
									.andOperator(Criteria.where("name").is(searchNearmeByNameRequest.getName())
											.andOperator(Criteria.where("languageId")
													.is(searchNearmeByNameRequest.getLanguageId() != null
															? searchNearmeByNameRequest.getLanguageId()
															: 1)
													.andOperator(Criteria.where("isactive").is(1))))));
					nearmeList = mongoTemplate.find(query, Nearme.class);
				} else {
					nearmeList = nearmeRepository.findByNameAndCommunityIdAndLanguageIdAndIsactive(
							searchNearmeByNameRequest.getName(), searchNearmeByNameRequest.getCommunityId(),
							searchNearmeByNameRequest.getLanguageId() != null
									? searchNearmeByNameRequest.getLanguageId()
									: 1,
							1);
				}

				if (searchNearmeByNameRequest.getDistance() != null && searchNearmeByNameRequest.getLatitude() != null
						&& searchNearmeByNameRequest.getLongitude() != null) {

					for (Nearme aNearmeList : nearmeList) {
						Nearme nm = new Nearme();
						distance = distance(Double.parseDouble(searchNearmeByNameRequest.getLatitude()),
								Double.parseDouble(searchNearmeByNameRequest.getLongitude()),
								Double.parseDouble(aNearmeList.getLatitude()),
								Double.parseDouble(aNearmeList.getLongitude()), "K");

						if (distance < Double.valueOf(searchNearmeByNameRequest.getDistance())) {
							nm = aNearmeList;
							nm.setDistance("%.2f".formatted(distance));
							searchNearmeList.add(nm);
						}
					}
					if (Objects.nonNull(searchNearmeList) && searchNearmeList.size() > 0)
						return ResponseUtils.searchNearmeByNameResponse(
								searchNearmeList.stream().map(Nearme::getNearmeDTO).collect(Collectors.toList()));
				}

				if (Objects.nonNull(nearmeList) && nearmeList.size() > 0)
					return ResponseUtils.searchNearmeByNameResponse(
							nearmeList.stream().map(Nearme::getNearmeDTO).collect(Collectors.toList()));

				throw new NotFoundException(ErrorMessages.NEARME_NOT_FOUND);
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
	public List<GetNearmeByNameResponse> getNearmeByName(@Valid GetNearmeByNameRequest getNearmeByNameRequest,
			UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getNearmeByName method");
		List<Nearme> nearmeList = new ArrayList<Nearme>();
		List<Nearme> barRegNearmeList = new ArrayList<Nearme>();
		try {
			if (getNearmeByNameRequest.getCommunityId() != null) {

				if (getNearmeByNameRequest.getCountry() != null && getNearmeByNameRequest.getState() != null
						&& getNearmeByNameRequest.getDistrict() != null) {
					nearmeList = nearmeRepository
							.findByCommunityIdAndLanguageIdAndAndNameRegexAndIsactiveAndCountryAndStateAndDistrict(
									getNearmeByNameRequest.getCommunityId(),
									getNearmeByNameRequest.getLanguageId() != null
											? getNearmeByNameRequest.getLanguageId()
											: 1,
									getNearmeByNameRequest.getFacilityName(),
									getNearmeByNameRequest.getIsactive() != null ? getNearmeByNameRequest.getIsactive()
											: 1,
									getNearmeByNameRequest.getCountry(), getNearmeByNameRequest.getState(),
									getNearmeByNameRequest.getDistrict());
					barRegNearmeList = getBarangayRegionName(nearmeList);
					if (barRegNearmeList != null && barRegNearmeList.size() > 0)
						nearmeList = barRegNearmeList;

				} else if (getNearmeByNameRequest.getCountry() != null && getNearmeByNameRequest.getState() != null
						&& getNearmeByNameRequest.getDistrict() == null) {
					nearmeList = nearmeRepository
							.findByCommunityIdAndLanguageIdAndAndNameRegexAndIsactiveAndCountryAndState(
									getNearmeByNameRequest.getCommunityId(),
									getNearmeByNameRequest.getLanguageId() != null
											? getNearmeByNameRequest.getLanguageId()
											: 1,
									getNearmeByNameRequest.getFacilityName(),
									getNearmeByNameRequest.getIsactive() != null ? getNearmeByNameRequest.getIsactive()
											: 1,
									getNearmeByNameRequest.getCountry(), getNearmeByNameRequest.getState());
					barRegNearmeList = getBarangayRegionName(nearmeList);
					if (barRegNearmeList != null && barRegNearmeList.size() > 0)
						nearmeList = barRegNearmeList;
				} else if (getNearmeByNameRequest.getCountry() != null && getNearmeByNameRequest.getState() == null
						&& getNearmeByNameRequest.getDistrict() == null) {
					nearmeList = nearmeRepository.findByCommunityIdAndLanguageIdAndAndNameRegexAndIsactiveAndCountry(
							getNearmeByNameRequest.getCommunityId(),
							getNearmeByNameRequest.getLanguageId() != null ? getNearmeByNameRequest.getLanguageId() : 1,
							getNearmeByNameRequest.getFacilityName(),
							getNearmeByNameRequest.getIsactive() != null ? getNearmeByNameRequest.getIsactive() : 1,
							getNearmeByNameRequest.getCountry());
					barRegNearmeList = getBarangayRegionName(nearmeList);
					if (barRegNearmeList != null && barRegNearmeList.size() > 0)
						nearmeList = barRegNearmeList;
				} else {
					nearmeList = nearmeRepository.findByCommunityIdAndLanguageIdAndNameRegexAndAndIsactive(
							getNearmeByNameRequest.getCommunityId(),
							getNearmeByNameRequest.getLanguageId() != null ? getNearmeByNameRequest.getLanguageId() : 1,
							getNearmeByNameRequest.getFacilityName(),
							getNearmeByNameRequest.getIsactive() != null ? getNearmeByNameRequest.getIsactive() : 1);
					barRegNearmeList = getBarangayRegionName(nearmeList);
					if (barRegNearmeList != null && barRegNearmeList.size() > 0)
						nearmeList = barRegNearmeList;
				}

			}
			if (Objects.nonNull(nearmeList) && nearmeList.size() > 0)
				return ResponseUtils.getNearmeByNameResponse(
						nearmeList.stream().map(Nearme::getNearmeDTOWithExtensionData).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.NEARME_NOT_FOUND);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	private List<Nearme> getBarangayRegionName(List<Nearme> nearmeList) {
		List<Nearme> filterNearmeList = new ArrayList<Nearme>();
		boolean regionFlag = false;
		boolean barangayFlag = false;
		try {
			if (nearmeList != null && nearmeList.size() > 0) {
				for (Nearme nearme : nearmeList) {
					if (nearme.getExtensionData() != null && nearme.getExtensionData().size() > 0) {
						for (int j = 0; j < nearme.getExtensionData().size(); j++) {
							boolean condition = nearme.getExtensionData().getJSONObject(j).containsKey("Region")
									&& nearme.getExtensionData().getJSONObject(j).getString("Region") != null;
							if (condition) {
								regionFlag = true;
							}
							boolean condition1 = nearme.getExtensionData().getJSONObject(j).containsKey("Barangay")
									&& nearme.getExtensionData().getJSONObject(j).getString("Barangay") != null;
							if (condition1) {
								barangayFlag = true;
							}

							if (regionFlag && barangayFlag) {
								filterNearmeList.add(nearme);
							}
						}
					}
					regionFlag = false;
					barangayFlag = false;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return filterNearmeList;
	}

	@Override
	public String communityNearmeConfiguartion(
			@Valid CommunityNearmeConfiguartionRequest communityNearmeConfiguartionRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside communityNearmeFlag method");
		try {
			if (communityNearmeConfiguartionRequest.getCommunityId() != null) {
				if (communityNearmeConfigurationRepository
						.existsByCommunityId(communityNearmeConfiguartionRequest.getCommunityId())) {
					CommunityNearmeConfiguration communityNearmeConfiguration = communityNearmeConfigurationRepository
							.findByCommunityId(communityNearmeConfiguartionRequest.getCommunityId());
					communityNearmeConfiguration = new CommunityNearmeConfiguration(
							communityNearmeConfiguration.getId(), communityNearmeConfiguartionRequest.getCommunityId(),
							communityNearmeConfiguartionRequest.getCommunityNearmeConfig(),
							communityNearmeConfiguartionRequest.getDistance(),
							communityNearmeConfiguration.getCreatedDate(), new Date());
					communityNearmeConfigurationRepository.save(communityNearmeConfiguration);
				} else {
					CommunityNearmeConfiguration communityNearmeConfiguration = new CommunityNearmeConfiguration(
							SequenceGenerator.generateSequence(CommunityNearmeConfiguration.SEQUENCE_NAME),
							communityNearmeConfiguartionRequest.getCommunityId(),
							communityNearmeConfiguartionRequest.getCommunityNearmeConfig(),
							communityNearmeConfiguartionRequest.getDistance(), new Date(), new Date());
					communityNearmeConfigurationRepository.save(communityNearmeConfiguration);
				}

				return AppMessages.MSG_COMMUNITY_NEARME_FLAG;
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
	public CommunityNearmeFlagResponse getCommunityNearmeFlag(
			@Valid GetCommunityNearmeFlagRequest getCommunityNearmeFlagRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside communityNearmeFlag method");
		try {
			if (getCommunityNearmeFlagRequest.getCommunityId() != null) {
				CommunityNearmeFlagResponse communityNearmeFlagResponse = new CommunityNearmeFlagResponse();
				if (communityNearmeConfigurationRepository
						.existsByCommunityId(getCommunityNearmeFlagRequest.getCommunityId())) {
					CommunityNearmeConfiguration communityNearmeConfiguration = communityNearmeConfigurationRepository
							.findByCommunityId(getCommunityNearmeFlagRequest.getCommunityId());
					communityNearmeFlagResponse.setCommunityNearmeConfiguration(communityNearmeConfiguration);
				}
				return communityNearmeFlagResponse;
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
	public CountOfServiceByNearmeIdResponse getCountOfServiceByNearmeId(
			@Valid GetCountOfServiceByNearmeIdRequest getCountOfServiceByNearmeIdRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getCountOfServiceByNearmeId method");
		try {
			if (getCountOfServiceByNearmeIdRequest.getId() != null) {
				Set<Long> uniqueServiceIdCount = new HashSet<Long>();
				Integer count = 0;
				Integer countOfService = 0;
				Set<Long> caseIds = new HashSet<Long>();
				CountOfServiceByNearmeIdResponse countOfServiceByNearmeIdResponse = new CountOfServiceByNearmeIdResponse();
				List<CaseServiceDetails> caseServiceDetailsList = new ArrayList<CaseServiceDetails>();
				if (nearmeRepository.existsById(getCountOfServiceByNearmeIdRequest.getId())) {
					List<CaseSetForService> nearmeDetailCaseIdList = caseSetServiceRepository
							.findByNearmeDetails_IdAndIsActiveIsTrue(getCountOfServiceByNearmeIdRequest.getId());
					List<CaseSetForService> nearmeCaseIdDetailsList = caseSetServiceRepository
							.findByNearmeCaseIdDetails_IdAndIsActiveIsTrue(getCountOfServiceByNearmeIdRequest.getId());

					// getCommonIds
					for (CaseSetForService nearmeDetailCaseId : nearmeDetailCaseIdList) {
						caseIds.add(nearmeDetailCaseId.getId());
					}
					for (CaseSetForService nearmeCaseIdDetails : nearmeCaseIdDetailsList) {
						caseIds.add(nearmeCaseIdDetails.getId());
					}

					List<Long> caseIdList = caseIds.stream().collect(Collectors.toList());

					List<CaseSetForService> caseSetForServiceList = caseSetServiceRepository
							.findByIdInAndIsActiveIsTrueOrderByServiceIdAsc(caseIdList);

					if (caseSetForServiceList != null && caseSetForServiceList.size() > 0) {
						for (CaseSetForService aCaseSetForServiceList : caseSetForServiceList) {
							CaseServiceDetails caseServiceDetails = new CaseServiceDetails();
							if (uniqueServiceIdCount.contains(aCaseSetForServiceList.getServiceId())) {
								countOfService = countOfService + 1;
								caseServiceDetails.setId(aCaseSetForServiceList.getServiceId());
								caseServiceDetails.setServiceName(aCaseSetForServiceList.getServiceName());
								caseServiceDetails.setCount(countOfService);
								caseServiceDetailsList.set(caseServiceDetailsList.size() - 1, caseServiceDetails);
							} else {
								countOfService = count + 1;
								uniqueServiceIdCount.add(aCaseSetForServiceList.getServiceId());
								caseServiceDetails = new CaseServiceDetails();
								caseServiceDetails.setId(aCaseSetForServiceList.getServiceId());
								caseServiceDetails.setServiceName(aCaseSetForServiceList.getServiceName());
								caseServiceDetails.setCount(countOfService);
								caseServiceDetailsList.add(caseServiceDetails);
							}
						}
					}
					countOfServiceByNearmeIdResponse.setId(getCountOfServiceByNearmeIdRequest.getId());
					countOfServiceByNearmeIdResponse.setCountOfCaseServiceList(caseServiceDetailsList);
					return countOfServiceByNearmeIdResponse;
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
	public String deleteNearmeByCommunityId(@Valid DeleteNearmeByCommunityIdRequest deleteNearmeByCommunityIdRequest,
			UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside deleteNearmeByCommunityId method");
		try {
			if (deleteNearmeByCommunityIdRequest.getCommunityId() != null) {
				if (nearmeRepository.existsByCommunityId(deleteNearmeByCommunityIdRequest.getCommunityId())) {

					if (caseSetServiceRepository
							.existsByCommunityId(deleteNearmeByCommunityIdRequest.getCommunityId())) {
						List<CaseSetForService> extractedList = new ArrayList<CaseSetForService>();
						List<CaseSetForService> casesList = caseSetServiceRepository
								.findByCommunityId(deleteNearmeByCommunityIdRequest.getCommunityId());
						for (CaseSetForService caseService : casesList) {
							caseService.setNearmeCaseIdDetails(null);
							caseService.setNearmeDetails(null);
							extractedList.add(caseService);
						}
						logger.info("Records has to set nearme data null in caseset_service collection : "
								+ extractedList.size());
						caseSetServiceImpl.saveAll(extractedList);
					}

					if (userRepository.existsByCommunityId(deleteNearmeByCommunityIdRequest.getCommunityId())) {
						List<User> extractedUserList = new ArrayList<User>();
						List<User> userList = userRepository
								.findByCommunityId(deleteNearmeByCommunityIdRequest.getCommunityId());
						for (User user : userList) {
							user.setNearmeDetails(null);
							// Delete data from Redis
							redisKeyUtils.delete(RedisKeyUtils.USER_KEY, user.getId().toString());
							extractedUserList.add(user);
						}
						logger.info(
								"Records has to set nearme data null in user collection : " + extractedUserList.size());
						userRepository.saveAll(extractedUserList);
					}

					List<Nearme> nearmeList = nearmeRepository
							.findByCommunityId(deleteNearmeByCommunityIdRequest.getCommunityId());
					logger.info("Records has to deleted from nearme collection : " + nearmeList.size());
					nearmeRepository.deleteAll(nearmeList);

					return "Nearme Deleted For Community";
				}
				throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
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
	public GetNearmeListByServiceQuestionIdResponse getNearmeListByServiceQuestionId(
			@Valid GetNearmeListByServiceQuestionIdRequest request, UserDTO userDTO) {

		logger.info("NearmeServiceImpl - Inside getNearmeListByServiceQuestionId method");

		if (request.getCommunityId() == null) {
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		}

		try {
			GetNearmeListByServiceQuestionIdResponse response = new GetNearmeListByServiceQuestionIdResponse();
			Map<Long, List<NearmeMapData>> nearmeMap = new HashMap<>();

			if (request.getServiceId() != null) {
				processServiceId(request, nearmeMap);
			} else {
				helper.processAllServiceIds(request, nearmeMap);
			}

			response.setNearmeMapList(nearmeMap);
			return response;

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void processServiceId(GetNearmeListByServiceQuestionIdRequest request,
			Map<Long, List<NearmeMapData>> nearmeMap) {
		List<NearmeDetails> nearmeDetailsList = new ArrayList<>();
		List<NearmeCaseIdDetails> nearmeCaseIdDetails = new ArrayList<>();

		List<CaseSetForService> caseSetList = caseSetServiceRepository
				.findByCommunityIdAndServiceIdAndIsActiveIsTrueOrderByServiceIdAsc(request.getCommunityId(),
						request.getServiceId());

		helper.populateNearmeLists(caseSetList, request.getQuestionId(), nearmeDetailsList, nearmeCaseIdDetails);

		List<NearmeMapData> responseList = getResponseNearmeList(nearmeDetailsList, nearmeCaseIdDetails);
		nearmeMap.put(request.getServiceId(), responseList);
	}

	public List<NearmeMapData> getResponseNearmeList(List<NearmeDetails> nearmeDetailsList,
			List<NearmeCaseIdDetails> nearmeCaseIdDetails) {
		List<NearmeMapData> responseList = new ArrayList<>();
		Set<Long> uniqueNearmeIds = new LinkedHashSet<Long>();
		Integer count = 0;
		Integer countOfNearme = 0;
		Integer index = 0;
		try {

			for (NearmeCaseIdDetails nearmeDetails : nearmeCaseIdDetails) {
				Optional<Nearme> nearmeOptional = Optional.ofNullable(nearmeRepository.findById(nearmeDetails.getId()));
				if (!nearmeOptional.isPresent()) {
					continue;
				}
				Nearme nearme = nearmeOptional.get();
				NearmeMapData nearmeMapData = new NearmeMapData();
				if (nearme != null && nearme.getIsactive() != null && nearme.getIsactive() == 1) {

					if (uniqueNearmeIds.contains(nearme.getId())) {
						index = getIndex(uniqueNearmeIds, nearme.getId());
						countOfNearme = responseList.get(index).getCountOfCasesRaised() + 1;
						nearme.setCountOfCasesRaised(countOfNearme);
						nearmeMapData = new NearmeMapData(nearme.getId(),
								nearme.getAddress() != null ? nearme.getAddress() : "", nearme.getCommunityId(),
								nearme.getName(), nearme.getCode(), nearme.getLatitude(), nearme.getLongitude(),
								nearme.getType(), nearme.getCountOfCasesRaised());
						responseList.set(index, nearmeMapData);
					} else {
						countOfNearme = count + 1;
						uniqueNearmeIds.add(nearme.getId());
						nearme.setCountOfCasesRaised(countOfNearme);
						nearmeMapData = new NearmeMapData(nearme.getId(),
								nearme.getAddress() != null ? nearme.getAddress() : "", nearme.getCommunityId(),
								nearme.getName(), nearme.getCode(), nearme.getLatitude(), nearme.getLongitude(),
								nearme.getType(), nearme.getCountOfCasesRaised());
						responseList.add(nearmeMapData);
					}

				}
			}
			return responseList;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseList;
	}

	private List<Long> getCommonNearmeList(List<NearmeDetails> nearmeDetailsList,
			List<NearmeCaseIdDetails> nearmeCaseIdDetailsList) {
		List<Long> nearmeIds = new ArrayList<Long>();
		Set<Long> uniqueNearmeIds = new HashSet<Long>();
		try {
			if (nearmeDetailsList != null && nearmeDetailsList.size() > 0) {
				for (NearmeDetails nearmeDetails : nearmeDetailsList) {
					if (Objects.nonNull(nearmeDetails.getId()) && nearmeDetails.getId() != 0L) {
						uniqueNearmeIds.add(nearmeDetails.getId());
					}
				}
			}
			if (nearmeCaseIdDetailsList != null && nearmeCaseIdDetailsList.size() > 0) {
				for (NearmeCaseIdDetails nearmeCaseIdDetails : nearmeCaseIdDetailsList) {
					if (Objects.nonNull(nearmeCaseIdDetails.getId()) && nearmeCaseIdDetails.getId() != 0L) {
						uniqueNearmeIds.add(nearmeCaseIdDetails.getId());
					}
				}
			}

			if (uniqueNearmeIds.size() > 0) {
				Iterator value = uniqueNearmeIds.iterator();
				while (value.hasNext()) {
					nearmeIds.add(Long.valueOf(String.valueOf(value.next())));
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return nearmeIds;
	}

	private Integer getIndex(Set<Long> uniqueNearmeIds, long id) {
		Integer index = -1;
		try {
			for (Long nearmeId : uniqueNearmeIds) {
				if (nearmeId.equals(id)) {
					index++;
					return index;
				} else {
					index++;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return index;
	}

	private Integer getIndexByList(List<NearmeMapData> list, long id) {
		Integer index = 0;
		try {
			for (NearmeMapData data : list) {
				if (data.getId() == id) {
					return index;
				} else {
					index++;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return -1;
	}

	@Override
	public List<GetNearmeWiseCasesCountResponse> getNearmeWiseCasesCount(
			@Valid GetNearmeWiseCasesCountRequest getNearmeWiseCasesCountRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getNearmeWiseCasesCount method");
		logger.info("NearmeServiceImpl - Inside getNearmeWiseCasesCountWithGlobalFilters method");
		try {
			if (getNearmeWiseCasesCountRequest.getCommunityId() != null) {
				List<GetNearmeWiseCasesCountResponse> getNearmeWiseCasesCountResponseList = new ArrayList<>();
				List<CaseSetForService> caseIdDetailsList = new ArrayList<>();
				Query query = new Query(
						Criteria.where("communityId").is(getNearmeWiseCasesCountRequest.getCommunityId()))
						.addCriteria(Criteria.where("nearmeCaseIdDetails").ne(null))
						.addCriteria(Criteria.where("isActive").is(true));

				caseIdDetailsList = mongoTemplate.find(query, CaseSetForService.class);
				// System.out.println("_____________________"+caseIdDetailsList);

				logger.info("count of Retrieved List {} ", caseIdDetailsList.size());
				Map<Long, Integer> nearmeCount = new HashMap<>();

				Map<Long, Map<Long, List<Long>>> nearmeWiseBarrierCount = new HashMap<>();
				for (CaseSetForService casesServiceData : caseIdDetailsList) {
					if (nearmeCount.containsKey(Long.valueOf(casesServiceData.getNearmeCaseIdDetails().getId()))
							&& nearmeWiseBarrierCount.containsKey(casesServiceData.getNearmeCaseIdDetails().getId())) {
						nearmeCount.put(Long.valueOf(casesServiceData.getNearmeCaseIdDetails().getId()),
								nearmeCount.get(Long.valueOf(casesServiceData.getNearmeCaseIdDetails().getId())) + 1);
						Map<Long, List<Long>> barrierwiseCount = nearmeWiseBarrierCount
								.get(casesServiceData.getNearmeCaseIdDetails().getId());
						List<Long> userList = barrierwiseCount.getOrDefault(casesServiceData.getServiceId(),
								new ArrayList<>());
						userList.add(casesServiceData.getUserId());
						barrierwiseCount.put(casesServiceData.getServiceId(), userList);
						nearmeWiseBarrierCount.put(casesServiceData.getNearmeCaseIdDetails().getId(), barrierwiseCount);
					} else {
						nearmeCount.put(Long.valueOf(casesServiceData.getNearmeCaseIdDetails().getId()), 1);
						Map<Long, List<Long>> barrierwiseCount = new HashMap<>();
						List<Long> userList = new ArrayList<>();
						userList.add(casesServiceData.getUserId());
						barrierwiseCount.put(casesServiceData.getServiceId(), userList);
						nearmeWiseBarrierCount.put(casesServiceData.getNearmeCaseIdDetails().getId(), barrierwiseCount);
					}
				}

				List<Nearme> nearmeList = nearmeRepository.findByCommunityIdAndIdIn(
						getNearmeWiseCasesCountRequest.getCommunityId(), nearmeCount.keySet());

				for (Nearme nearme : nearmeList) {
					query = new Query(Criteria.where("communityId").is(getNearmeWiseCasesCountRequest.getCommunityId()))
							.addCriteria(Criteria.where("nearmeCaseIdDetails._id").is(nearme.getId()))
							.addCriteria(Criteria.where("isActive").is(true));
					query.with(Sort.by(Sort.Direction.DESC, "lastModifiedDate"));
					query.fields().include("lastModifiedDate");

					CaseSetForService lastCaseRaised = mongoTemplate.findOne(query, CaseSetForService.class);

					GetNearmeWiseCasesCountResponse getNearmeWiseCasesCountResponse = new GetNearmeWiseCasesCountResponse(
							nearme.getId(), nearme.getName(), nearme.getDistrict(), nearme.getState(),
							nearme.getPhone(), nearmeCount.get(nearme.getId()),
							getDistinctUserCount(nearmeWiseBarrierCount.get(nearme.getId())),
							nearmeWiseBarrierCount.get(nearme.getId()), lastCaseRaised.getLastModifiedDate());
					getNearmeWiseCasesCountResponseList.add(getNearmeWiseCasesCountResponse);
				}
				return getNearmeWiseCasesCountResponseList;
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
	public GetFacilityStatsResponse getNearmeFacilityStats(@Valid GetFacilityStatsRequest getFacilityStatsRequest,
			UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getNearmeFacilityStats method");
		try {
			if (getFacilityStatsRequest.getCommunityId() != null) {
				GetFacilityStatsResponse getFacilityStatsResponse = new GetFacilityStatsResponse();
				List<Nearme> facilities = nearmeRepository
						.findByCommunityIdAndIsactive(getFacilityStatsRequest.getCommunityId(), 1);
				getFacilityStatsResponse.setFacilityCount(facilities.size());

				List<NearmeType> subfacilitytypes = nearmeTypeRepository.findByIsactive(Boolean.TRUE);

				List<SubFacility> subfacilityList = new ArrayList<SubFacility>();

				for (NearmeType nearmetype : subfacilitytypes) {
					List<Nearme> subfacilities = nearmeRepository.findByCommunityIdAndIsactiveAndType(
							getFacilityStatsRequest.getCommunityId(), 1, nearmetype.getType());
					if (subfacilities.size() != 0) {
						SubFacility subfacility = new SubFacility(nearmetype.getType(), subfacilities.size());

						subfacilityList.add(subfacility);
					}

				}

				getFacilityStatsResponse.setSubFacility(subfacilityList);
				return getFacilityStatsResponse;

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
	public FacilityExcelGenerationResponse facilityExcelGeneraltion(
			FacilityExcelGenerationRequest facilityExcelGenerationRequest, UserDTO userDTO) {

		logger.info("RasabotServiceImpl - Inside facilityExcelGeneraltion method");
		FacilityExcelGenerationResponse facilityExcelGenerationResponse = new FacilityExcelGenerationResponse();

		try {

			if (!facilityExcelGenerationRequest.getScheduledFlag()) {
				GetNearmeWiseCasesCountWithGlobalFiltersRequest getNearmeWiseCasesCountWithGlobalFiltersRequest = new GetNearmeWiseCasesCountWithGlobalFiltersRequest();
				getNearmeWiseCasesCountWithGlobalFiltersRequest
						.setCommunityId(facilityExcelGenerationRequest.getCommunityId());
				List<GetNearmeWiseCasesCountResponse> list = getNearmeWiseCasesCountWithGlobalFilters(
						getNearmeWiseCasesCountWithGlobalFiltersRequest, userDTO);

				List<MasterService> serviceList = masterServiceRepository
						.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
								facilityExcelGenerationRequest.getCommunityId(),
								facilityExcelGenerationRequest.getLanguageId() != null
										? facilityExcelGenerationRequest.getLanguageId()
										: 1l);
				String filePath = excelGeneration(list, serviceList, facilityExcelGenerationRequest.getCommunityId(),
						facilityExcelGenerationRequest.getLanguageId());

				new PermissionConfig(filePath);

				facilityExcelGenerationResponse.setFilePath(filePath);
				facilityExcelGenerationResponse
						.setFileData(filePath != null ? fileToByteArray.encoder(filePath) : null);

				return facilityExcelGenerationResponse;
			} else {
				String fileData = null;
				// File file =new
				// File(surveyAnalyticsExcelPath+"survey"+"-"+surveyExcelGenerationRequest.getCommunityId()+"-"+String.valueOf(surveyExcelGenerationRequest.getLanguageId())+
				// ".xlsx");
				String filePath = facilitylinelistpath + facilityExcelGenerationRequest.getCommunityId() + "-"
						+ String.valueOf(facilityExcelGenerationRequest.getLanguageId()) + ".xlsx";
				if (filePath != null) {
					File file = new File(filePath);
					if (file.exists() && file.isFile()) {

						fileData = fileToByteArray.encoder(filePath);
						logger.debug("After fileData assignment: {}", fileData);

					} else {
						throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
					}
				}
				facilityExcelGenerationResponse.setFilePath(filePath);

				if (fileData != null && !fileData.isEmpty()) {
					facilityExcelGenerationResponse.setFileData(filePath != null ? fileData : null);
				} else {
					throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
				}

				return facilityExcelGenerationResponse;
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	public String excelGeneration(List<GetNearmeWiseCasesCountResponse> excelReportDataList,
			List<MasterService> serviceList, String communityId, Long languageId) throws IOException {

		sortReportDataByIssueReported(excelReportDataList);

		Map<String, String> translations = fetchTranslations(communityId, languageId);

		String fileName = generateFileName(communityId, languageId);
		SXSSFWorkbook workbook = new SXSSFWorkbook();
		Sheet sheet = workbook.createSheet("Report");

		Map<Long, Integer> serviceColumnMapping = populateHeaderRow(sheet, translations, serviceList);

		populateDataRows(sheet, excelReportDataList, serviceColumnMapping, communityId);

		return writeToFile(workbook, fileName);
	}

	private void sortReportDataByIssueReported(List<GetNearmeWiseCasesCountResponse> reportDataList) {
		reportDataList.sort((data1, data2) -> {
			if (data1.getLastIssueReported() == null && data2.getLastIssueReported() == null)
				return 0;
			if (data1.getLastIssueReported() == null)
				return 1;
			if (data2.getLastIssueReported() == null)
				return -1;
			return data2.getLastIssueReported().compareTo(data1.getLastIssueReported());
		});
	}

	private Map<String, String> fetchTranslations(String communityId, Long languageId) {
		Map<String, String> translations = new HashMap<>();
		Query query = new Query(Criteria.where("communityId").is(communityId))
				.addCriteria(Criteria.where("languageId").is(languageId))
				.addCriteria(Criteria.where("labelType").is("Dashboard"))
				.addCriteria(Criteria.where("isactive").is(true));
		query.fields().include("label");

		try {
			Translations translationDoc = mongoTemplate.findOne(query, Translations.class);
			if (translationDoc != null) {
				translations = translationDoc.getLabel();
			}
		} catch (Exception e) {
			logger.info("Translation Not found");
		}
		return translations;
	}

	private String generateFileName(String communityId, Long languageId) {
		return communityId + "-" + languageId + ".xlsx";
	}

	private Map<Long, Integer> populateHeaderRow(Sheet sheet, Map<String, String> translations,
			List<MasterService> serviceList) {
		Row rowhead = sheet.createRow(0);

		String[] defaultHeaders = { "FacilityName", "District", "IssuesReported", "NoOfPeoplereported", "Contact",
				"Last Case Raised", "Top Challenge Reported" };
		for (int i = 0; i < defaultHeaders.length; i++) {
			rowhead.createCell(i).setCellValue(translations.getOrDefault(defaultHeaders[i], defaultHeaders[i]));
		}

		Map<Long, Integer> serviceColumnMapping = new HashMap<>();
		int count = defaultHeaders.length - 1;
		for (MasterService service : serviceList) {
			count++;
			rowhead.createCell(count).setCellValue(service.getName());
			serviceColumnMapping.put(service.getServiceId(), count);
		}

		return serviceColumnMapping;
	}

	private void populateDataRows(Sheet sheet, List<GetNearmeWiseCasesCountResponse> excelReportDataList,
			Map<Long, Integer> serviceColumnMapping, String communityId) {

		CellStyle dateStyle = createDateCellStyle(sheet.getWorkbook());

		for (int i = 0; i < excelReportDataList.size(); i++) {
			GetNearmeWiseCasesCountResponse data = excelReportDataList.get(i);
			Row row = sheet.createRow(i + 1);

			row.createCell(0).setCellValue(data.getFacilityName());
			row.createCell(1).setCellValue(data.getDistrict());
			row.createCell(2).setCellValue(data.getCountOfCasesRaised());
			row.createCell(3).setCellValue(data.getCountofPeopleReported());
			row.createCell(4).setCellValue(data.getPhone());

			createDateCell(row, 5, data.getLastIssueReported(), dateStyle);

			populateServiceWiseCounts(row, data.getBarrierwiseCount(), serviceColumnMapping);
			populateTopChallengeReported(row, 6, communityId, data.getFacilityName());
		}
	}

	private CellStyle createDateCellStyle(Workbook workbook) {
		CellStyle dateStyle = workbook.createCellStyle();
		CreationHelper createHelper = workbook.getCreationHelper();
		dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd-MMM-yy"));
		return dateStyle;
	}

	private void createDateCell(Row row, int column, Date date, CellStyle dateStyle) {
		Cell cell = row.createCell(column);
		cell.setCellStyle(dateStyle);
		if (date != null) {
			cell.setCellValue(date);
		}
	}

	private void populateServiceWiseCounts(Row row, Map<Long, List<Long>> barrierwiseCount,
			Map<Long, Integer> serviceColumnMapping) {
		barrierwiseCount.forEach((serviceId, counts) -> {
			if (serviceColumnMapping.containsKey(serviceId)) {
				row.createCell(serviceColumnMapping.get(serviceId)).setCellValue(counts.size());
			}
		});
	}

	private void populateTopChallengeReported(Row row, int column, String communityId, String facilityName) {
		GetFacilityWiseCounterRequest request = new GetFacilityWiseCounterRequest();
		request.setCommunityId(communityId);

		GetFacilityWiseCounterResponse response = communityServiceImpl.getFaciltyWiseCounter(request);
		if (response != null) {
			Map<String, List<Map<String, Long>>> facilityWiseCounter = response.getGetFacilityWiseCounterResponse();
			if (facilityWiseCounter != null && facilityWiseCounter.containsKey(facilityName)) {
				String key = facilityWiseCounter.get(facilityName).get(0).entrySet().stream()
						.max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("");
				row.createCell(column).setCellValue(key);
			}
		}
	}

	private String writeToFile(SXSSFWorkbook workbook, String fileName) throws IOException {
		File directory = new File(facilitylinelistpath);
		if (!directory.exists())
			directory.mkdir();

		String fullPath = facilitylinelistpath.concat(fileName);
		try (FileOutputStream fileOut = new FileOutputStream(fullPath)) {
			workbook.write(fileOut);
		} finally {
			workbook.close();
		}
		return fullPath;
	}

	@Override
	public List<String> getRegionListForNearmeByCommunityId(
			@Valid GetRegionListForNearmeByCommunityIdRequest getRegionListForNearmeByCommunityIdRequest,
			UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getRegionListForNearmeByCommunityId method");

		GetStateListForNearmeByCommunityIdResponse getStateListForNearmeByCommunityIdResponse = new GetStateListForNearmeByCommunityIdResponse();
		try {
			if (getRegionListForNearmeByCommunityIdRequest.getCommunityId() != null) {
				List<String> response = new ArrayList<String>();

				List<Nearme> nearmeList = nearmeRepository
						.findByCommunityId(getRegionListForNearmeByCommunityIdRequest.getCommunityId());

				for (Nearme nearme : nearmeList) {
					boolean condition = nearme.getExtensionData() != null && nearme.getExtensionData() != null;
					if (condition) {
						for (int j = 0; j < nearme.getExtensionData().size(); j++) {
							boolean condition1 = nearme.getExtensionData().getJSONObject(j).containsKey("Region")
									&& !response
											.contains(nearme.getExtensionData().getJSONObject(j).getString("Region"));
							if (condition1) {
								response.add(nearme.getExtensionData().getJSONObject(j).getString("Region"));
							}
						}
					}

				}
				return response;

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
	public List<Nearme> getNearmeByLiteral(@Valid GetNearmeByLiteralRequest getNearmeByLiteralRequest,
			UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getNearmeByLiteral method");
		List<Nearme> nearmeLiteralList = new ArrayList<Nearme>();
		List<Long> nearmeIds = new ArrayList<Long>();
		try {
			if (getNearmeByLiteralRequest.getCommunityId() != null) {
				List<Nearme> nearmeData = nearmeRepository
						.findByCommunityIdAndIsactive(getNearmeByLiteralRequest.getCommunityId(), 1);
				if (nearmeData != null && nearmeData.size() > 0) {
					List<String> listOfData = new ArrayList<String>();
					for (Nearme nm : nearmeData) {
						listOfData.add(nm.toString());
					}
					if (listOfData != null && listOfData.size() > 0) {
						for (String data : listOfData) {
							List<String> listData = Arrays.asList(data.split(","));
							/*
							 * if (listData.contains(getNearmeByLiteralRequest.getLiteral())) {
							 * nearmeIds.add(Long.valueOf(listData.get(0))); }
							 */

							if (hasMatchingSubstring(getNearmeByLiteralRequest.getLiteral(), listData)) {
								nearmeIds.add(Long.valueOf(listData.get(0)));
							}
						}
					}
					if (nearmeIds != null && nearmeIds.size() > 0) {
						nearmeLiteralList = nearmeRepository.findByIdIn(nearmeIds);
					}
					return nearmeLiteralList;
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

	private static boolean hasMatchingSubstring(String string, List<String> substrings) {
		List<String> matchingElements = substrings.stream()
				.filter(str -> str.toLowerCase().trim().contains(string.toLowerCase())).collect(Collectors.toList());

		if (matchingElements.size() > 0)
			return true;
		else
			return false;
	}

	@Override
	public UploadFileResponse uploadFile(// UploadFileRequest uploadFileRequest,
			String communityId, String country, String district, MultipartFile file, UserDTO userDTO) {
		logger.info("NearmeServiceIMpl-Inside uploadFile method");
		UploadFileResponse uploadFileRespo = new UploadFileResponse();
		Province_GeoJson obj = new Province_GeoJson();

		final String UPLOAD_DIR = uploadjsonpathglobal;
		// final String
		// UPLOAD_DIR1=uploadjsonpathcountry.concat(uploadFileRequest.getCountry().toLowerCase());
		final String UPLOAD_DIR1 = uploadjsonpathcountry.concat(country.toLowerCase());

		try {

			System.out.println(uploadjsonpathglobal);
			System.out.println(uploadjsonpathcountry);
			String n = "null";

			Province_GeoJson obj2 = new Province_GeoJson();
			// if(uploadFileRequest.getCommunityId() !=null &&
			// uploadFileRequest.getCommunityId() !=null &&
			// uploadFileRequest.getDistrict().equals(n) )
			if (communityId != null && country != null && district.equals(n)) {
				// obj2=province_GeoJsonReposirtory.findByCommunityIdAndCountryAndDistrictIsNull(uploadFileRequest.getCommunityId(),uploadFileRequest.getCountry());
				obj2 = province_GeoJsonReposirtory.findByCommunityIdAndCountryAndDistrictIsNull(communityId, country);
				if (obj2 == null) {
					obj.setId(SequenceGenerator.generateSequence(Province_GeoJson.SEQUENCE_NAME));
					obj.setCommunityId(communityId);
					obj.setCountry(country);
					obj.setGeojsonpath(UPLOAD_DIR + "/" + file.getOriginalFilename());
					province_GeoJsonReposirtory.save(obj);
				}

				if (!file.isEmpty())
					Files.copy(file.getInputStream(), Path.of(UPLOAD_DIR + File.separator + file.getOriginalFilename()),
							StandardCopyOption.REPLACE_EXISTING);
				new PermissionConfig(UPLOAD_DIR + File.separator + file.getOriginalFilename());
			}

			// if(uploadFileRequest.getCommunityId() !=null &&
			// uploadFileRequest.getCountry() !=null &&
			// uploadFileRequest.getDistrict()!=null &&
			// !uploadFileRequest.getDistrict().equals(n))
			if (communityId != null && country != null && !district.equals(n)) {
				{
					// obj2=province_GeoJsonReposirtory.findByCommunityIdAndCountryAndDistrict(uploadFileRequest.getCommunityId(),uploadFileRequest.getCountry(),uploadFileRequest.getDistrict());
					obj2 = province_GeoJsonReposirtory.findByCommunityIdAndCountryAndDistrict(communityId, country,
							district);
					if (obj2 == null) {
						obj.setId(SequenceGenerator.generateSequence(Province_GeoJson.SEQUENCE_NAME));
//						obj.setCommunityId(uploadFileRequest.getCommunityId());
//						obj.setCountry(uploadFileRequest.getCountry());
//						obj.setDistrict(uploadFileRequest.getDistrict());
						obj.setCommunityId(communityId);
						obj.setCountry(country);
						obj.setDistrict(district);

						obj.setGeojsonpath(UPLOAD_DIR1 + "/" + file.getOriginalFilename());
						province_GeoJsonReposirtory.save(obj);
					}

					File directory = new File(UPLOAD_DIR1);
					if (!directory.exists()) {
						directory.mkdir();

					}
					if (!file.isEmpty()) {

						Files.copy(file.getInputStream(),
								Path.of(directory + File.separator + file.getOriginalFilename()),
								StandardCopyOption.REPLACE_EXISTING);
						new PermissionConfig(directory + File.separator + file.getOriginalFilename());
					}
				}

			}
			return uploadFileRespo;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public DownloadFileResponse downloadFile(DownloadFileRequest downloadFileRequest, UserDTO userDTO) {
		logger.info("NearmeServiceIMpl-Inside downloadFile method");
		DownloadFileResponse downloadFileResponse = new DownloadFileResponse();
		Province_GeoJson obj = new Province_GeoJson();
		String n = "null";

		try {
			if (downloadFileRequest.getCommunityId() != null && downloadFileRequest.getCountry() != null
					&& downloadFileRequest.getDistrict() == null) {
				obj = province_GeoJsonReposirtory.findByCommunityIdAndCountryAndDistrictIsNull(
						downloadFileRequest.getCommunityId(), downloadFileRequest.getCountry());
				if (obj == null) {
					throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
				}
				downloadFileResponse.setPath(obj.getGeojsonpath());
			}
			if (downloadFileRequest.getCommunityId() != null && downloadFileRequest.getCountry() != null
					&& downloadFileRequest.getDistrict() != null && downloadFileRequest.getDistrict() != null) {

				obj = province_GeoJsonReposirtory.findByCommunityIdAndCountryAndDistrict(
						downloadFileRequest.getCommunityId(), downloadFileRequest.getCountry(),
						downloadFileRequest.getDistrict());
				if (obj == null) {
					throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
				}

				downloadFileResponse.setPath(obj.getGeojsonpath());
			}

			return downloadFileResponse;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<Province_GeoJson> getUploadDetails(GetUploadDetailsRequest getUploadDetailsRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getUploadDetails method");
		try {

			List<Province_GeoJson> uploadlist = new ArrayList<>();

			if (getUploadDetailsRequest.getCommunityId() != null) {

				uploadlist = province_GeoJsonReposirtory.findByCommunityId(getUploadDetailsRequest.getCommunityId());

			}

			else {
				throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
			}

			return uploadlist;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	/**
	 * Optimized Method: getNearmeListByServiceQuestionIdWithGlobalFilters
	 */
	public GetNearmeListByServiceQuestionIdResponse getNearmeListByServiceQuestionIdWithGlobalFilters(
			@Valid GetNearmeListByServiceQuestionIdWithGlobalFiltersRequest request, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getNearmeListByServiceQuestionIdWithGlobalFilters method");

		try {
			if (request.getCommunityId() == null) {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

			GetNearmeListByServiceQuestionIdResponse response = new GetNearmeListByServiceQuestionIdResponse();

			// Handle Global Filters for Role-Specific Content
			if (request.getRoleId() != null && roleSpecificContentRepository
					.existsByCommunityIdAndRoleId(request.getCommunityId(), request.getRoleId())) {

				if (request.getIsDefaultFilters()) {
					applyDefaultGlobalFilters(request);
				} else {
					applyAggregatedGlobalFilters(request);
				}
			}

			// Fetch Nearme Details based on Service ID or all Services
			Map<Long, List<NearmeMapData>> nearmeMap = fetchNearmeDetails(request);
			response.setNearmeMapList(nearmeMap);

			// Include Legend Info if Service ID is not provided
			if (request.getServiceId() == null) {
				List<Map<Long, Map<String, Integer>>> legendInfo = fetchLegendInfo(request.getCommunityId());
				response.setLegendinfo(legendInfo);
			}

			return response;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void applyDefaultGlobalFilters(GetNearmeListByServiceQuestionIdWithGlobalFiltersRequest request) {
		GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(request.getRoleId(),
				request.getCommunityId());

		if (globalFilters.getGeoLocationFilter() != null && !globalFilters.getGeoLocationFilter().isEmpty()) {
			FilterCriteriaBasedOnLocations locationFilters = locationBaseDataUtil
					.setLocationBasedData(globalFilters.getGeoLocationFilter(), request.getCommunityId());
			globalFilters.setLocationFilters(locationFilters != null ? locationFilters : null);
		}

		request.setGlobalFilters(globalFilters);
	}

	private void applyAggregatedGlobalFilters(GetNearmeListByServiceQuestionIdWithGlobalFiltersRequest request) {
		GlobalFilters roleSpecificFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(request.getRoleId(),
				request.getCommunityId());

		GlobalFilters aggregatedFilters = globalFiltersUtil.globalFiltersAggregation(roleSpecificFilters,
				request.getGlobalFilters());

		request.setGlobalFilters(aggregatedFilters);
	}

	private Map<Long, List<NearmeMapData>> fetchNearmeDetails(
			GetNearmeListByServiceQuestionIdWithGlobalFiltersRequest request) {
		Map<Long, List<NearmeMapData>> nearmeMap = new HashMap<>();

		List<Long> serviceIds = request.getServiceId() != null ? List.of(request.getServiceId())
				: fetchServiceIds(request.getCommunityId());

		for (Long serviceId : serviceIds) {
			List<CaseSetForService> caseSetList = fetchCaseSetList(request, serviceId);

			if (caseSetList != null && !caseSetList.isEmpty()) {
				List<NearmeDetails> nearmeDetails = new ArrayList<>();
				List<NearmeCaseIdDetails> nearmeCaseDetails = new ArrayList<>();

				for (CaseSetForService caseSet : caseSetList) {
					addNearmeDetailsAndCaseIds(caseSet, request.getQuestionId(), nearmeDetails, nearmeCaseDetails);
				}

				List<NearmeMapData> responseList = getResponseNearmeList(nearmeDetails, nearmeCaseDetails);
				nearmeMap.put(serviceId, responseList);
			}
		}

		return nearmeMap;
	}

	private List<Long> fetchServiceIds(String communityId) {
		return masterServiceRepository.findByCommunityIdAndIsActiveIsTrueOrderByServiceIdAsc(communityId).stream()
				.map(MasterService::getServiceId).collect(Collectors.toList());
	}

	private List<CaseSetForService> fetchCaseSetList(GetNearmeListByServiceQuestionIdWithGlobalFiltersRequest request,
			Long serviceId) {
		if (request.getGlobalFilters() != null && request.getGlobalFilters().getDateFilter() != null) {
			return caseSetServiceRepository
					.findByCommunityIdAndServiceIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByServiceIdAsc(
							request.getCommunityId(), serviceId, request.getGlobalFilters().getDateFilter().getFrom(),
							request.getGlobalFilters().getDateFilter().getTo());
		}
		return caseSetServiceRepository
				.findByCommunityIdAndServiceIdAndIsActiveIsTrueOrderByServiceIdAsc(request.getCommunityId(), serviceId);
	}

	private void addNearmeDetailsAndCaseIds(CaseSetForService caseSet, Long questionId,
			List<NearmeDetails> nearmeDetails, List<NearmeCaseIdDetails> nearmeCaseDetails) {
		if (questionId != null) {
			caseSet.getQuestionResponse().stream().filter(q -> q.getId().equals(questionId)).findFirst()
					.ifPresent(q -> {
						if (caseSet.getNearmeDetails() != null) {
							nearmeDetails.add(caseSet.getNearmeDetails());
						}
						if (caseSet.getNearmeCaseIdDetails() != null && caseSet.getNearmeCaseIdDetails().getId() != 0L
								&& checkNearmeIdExists(caseSet.getNearmeCaseIdDetails().getId())) {
							nearmeCaseDetails.add(caseSet.getNearmeCaseIdDetails());
						}
					});
		} else {
			if (caseSet.getNearmeDetails() != null) {
				nearmeDetails.add(caseSet.getNearmeDetails());
			}
			if (caseSet.getNearmeCaseIdDetails() != null && caseSet.getNearmeCaseIdDetails().getId() != 0L
					&& checkNearmeIdExists(caseSet.getNearmeCaseIdDetails().getId())) {
				nearmeCaseDetails.add(caseSet.getNearmeCaseIdDetails());
			}
		}
	}

	private List<Map<Long, Map<String, Integer>>> fetchLegendInfo(String communityId) {
		return masterServiceRepository.findByCommunityIdAndIsActiveIsTrueOrderByServiceIdAsc(communityId).stream()
				.filter(MasterService::getIsMapLegendsDynamic)
				.map(service -> Map.of(service.getServiceId(), service.getMapLegendInfo()))
				.collect(Collectors.toList());
	}

//	@Cacheable("getFacilityLineListData")
	@Override
	public List<GetNearmeWiseCasesCountResponse> getNearmeWiseCasesCountWithGlobalFilters(
			@Valid GetNearmeWiseCasesCountWithGlobalFiltersRequest getNearmeWiseCasesCountRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getNearmeWiseCasesCountWithGlobalFilters method");
		String redisKey = "";
		try {
			List<Long> requestProjectIds = getNearmeWiseCasesCountRequest.getProjectIds();
			if ((requestProjectIds == null || requestProjectIds.isEmpty())
					&& getNearmeWiseCasesCountRequest.getGlobalFilters() != null) {
				requestProjectIds = getNearmeWiseCasesCountRequest.getGlobalFilters().getProjectIds();
			}
			if (requestProjectIds != null && !requestProjectIds.isEmpty()) {
				if (getNearmeWiseCasesCountRequest.getGlobalFilters() == null) {
					getNearmeWiseCasesCountRequest.setGlobalFilters(new GlobalFilters());
				}
				getNearmeWiseCasesCountRequest.getGlobalFilters().setProjectIds(requestProjectIds);
			}

			List<GetNearmeWiseCasesCountResponse> getNearmeWiseCasesCountResponseList = new ArrayList<GetNearmeWiseCasesCountResponse>();

			if (!StringUtils.isEmpty(getNearmeWiseCasesCountRequest.getCommunityId())) {
				Community community = communityRepository
						.findByIsactiveTrueAndId(getNearmeWiseCasesCountRequest.getCommunityId());
				if (Objects.nonNull(community)) {

					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
					String jsonString = objectMapper.writeValueAsString(getNearmeWiseCasesCountRequest)
							.concat(serverName);
					redisKey = RedisKeyUtils.NEARME_CASE_COUNT_WISE_DATA_KEY + jsonString;

					if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
						// Get Data from Redis
						GetNearmeWiseCasesCountResponse cacheData = redisKeyUtils.getDataFromRedis(redisKey,
								GetNearmeWiseCasesCountResponse.class);
						if (Objects.nonNull(cacheData)) {
							List<GetNearmeWiseCasesCountResponse> cacheresponseList = new ArrayList<>();
							cacheresponseList.add(cacheData);
							return cacheresponseList;
						}
					}

					if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString,
							RedisKeyUtils.NEARME_CASE_COUNT_WISE_DATA_KEY)
							&& !Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())
							&& community.getFromCache()) {
						logger.error("Fetching Cache data from database getFacilityLineListData");
						CommunityCacheData communityCacheData = communityCacheDataRepository
								.findByKeyAndKeyIdentifier(jsonString, RedisKeyUtils.NEARME_CASE_COUNT_WISE_DATA_KEY);

						return communityCacheData.getGetNearmeWiseCasesCountResponse();
					} else {
						if (getNearmeWiseCasesCountRequest.getRoleId() != null
								&& roleSpecificContentRepository.existsByCommunityIdAndRoleId(
										getNearmeWiseCasesCountRequest.getCommunityId(),
										getNearmeWiseCasesCountRequest.getRoleId())
								&& getNearmeWiseCasesCountRequest.getIsDefaultFilters()) {
							GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(
									getNearmeWiseCasesCountRequest.getRoleId(),
									getNearmeWiseCasesCountRequest.getCommunityId());
							FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
							if (globalFilters.getGeoLocationFilter() != null) {
								JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
								if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
									filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(
											geoLocationFilterData, getNearmeWiseCasesCountRequest.getCommunityId());
									if (filterCriteriaBasedOnLocations != null) {
										globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
									} else {
										globalFilters.setLocationFilters(null);
									}
								}
							}
							getNearmeWiseCasesCountRequest.setGlobalFilters(globalFilters);
						}
						if (getNearmeWiseCasesCountRequest.getRoleId() != null
								&& roleSpecificContentRepository.existsByCommunityIdAndRoleId(
										getNearmeWiseCasesCountRequest.getCommunityId(),
										getNearmeWiseCasesCountRequest.getRoleId())
								&& !getNearmeWiseCasesCountRequest.getIsDefaultFilters()) {
							GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(
									getNearmeWiseCasesCountRequest.getRoleId(),
									getNearmeWiseCasesCountRequest.getCommunityId());
							GlobalFilters aggregatedGlobalFilter = globalFiltersUtil.globalFiltersAggregation(
									globalFilters, getNearmeWiseCasesCountRequest.getGlobalFilters());

							getNearmeWiseCasesCountRequest.setGlobalFilters(aggregatedGlobalFilter);
						}
						// Keep CLM top-level / pre-role projectIds after role filter rewrite
						if (requestProjectIds != null && !requestProjectIds.isEmpty()) {
							if (getNearmeWiseCasesCountRequest.getGlobalFilters() == null) {
								getNearmeWiseCasesCountRequest.setGlobalFilters(new GlobalFilters());
							}
							getNearmeWiseCasesCountRequest.getGlobalFilters().setProjectIds(requestProjectIds);
						}
//				Set<Long> nearmeIds = new HashSet<>();
						List<CaseSetForService> caseIdDetailsList = new ArrayList<CaseSetForService>();
						Query query = new Query();
						Criteria criteria = new Criteria();
						List<Criteria> allCriteria = new ArrayList<>();
						allCriteria
								.add(Criteria.where("communityId").is(getNearmeWiseCasesCountRequest.getCommunityId())
										.andOperator(Criteria.where("nearmeCaseIdDetails").ne(null)
												.andOperator(Criteria.where("isActive").is(true))));
						if (getNearmeWiseCasesCountRequest.getGlobalFilters() != null
								&& getNearmeWiseCasesCountRequest.getGlobalFilters().getDateFilter() != null) {
							allCriteria.add(Criteria.where("createdDate")
									.gte(getNearmeWiseCasesCountRequest.getGlobalFilters().getDateFilter().getFrom())
									.lte(getNearmeWiseCasesCountRequest.getGlobalFilters().getDateFilter().getTo()));
						}
						if (getNearmeWiseCasesCountRequest.getGlobalFilters() != null
								&& getNearmeWiseCasesCountRequest.getGlobalFilters().getDataSourceFilter() != null
								&& getNearmeWiseCasesCountRequest.getGlobalFilters().getDataSourceFilter()
										.getService() != null
								&& !getNearmeWiseCasesCountRequest.getGlobalFilters().getDataSourceFilter().getService()
										.isEmpty()) {
							allCriteria.add(Criteria.where("dataSourceId").in(getNearmeWiseCasesCountRequest
									.getGlobalFilters().getDataSourceFilter().getService()));
						}
						criteria.andOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
						query.addCriteria(criteria).with(Sort.by(Sort.Direction.ASC, "lastModifiedDate"));
						caseIdDetailsList = mongoTemplate.find(query, CaseSetForService.class);

						if (getNearmeWiseCasesCountRequest.getGlobalFilters() != null) {
							caseIdDetailsList = caseSetServiceImpl.getCaseListAfterGlobalFilters(caseIdDetailsList,
									getNearmeWiseCasesCountRequest.getGlobalFilters(),
									getNearmeWiseCasesCountRequest.getCommunityId());
						}

						Map<Long, Integer> nearmeCount = new HashMap<>();
						Map<Long, Map<Long, List<Long>>> nearmeWiseBarrierCount = new HashMap<>();
						Map<Long, Date> nearmeLatestCase = new HashMap<>();

						for (CaseSetForService casesServiceData : caseIdDetailsList) {
							List<Long> userList = new ArrayList<>(); // Change to List<Long>
							Map<Long, List<Long>> barrierwiseCount = new HashMap<>(); // Change to Map<Long, List<Long>>
							Map<Long, List<Long>> tempBarrierwiseCount = new HashMap<>(); // Change to Map<Long,
																							// List<Long>>

							if (casesServiceData.getNearmeCaseIdDetails().getId() != 0L
									&& checkNearmeIdExists(casesServiceData.getNearmeCaseIdDetails().getId())
									&& nearmeCount.containsKey(
											Long.valueOf(casesServiceData.getNearmeCaseIdDetails().getId()))
									&& nearmeWiseBarrierCount
											.containsKey(casesServiceData.getNearmeCaseIdDetails().getId())
									&& nearmeLatestCase
											.containsKey(casesServiceData.getNearmeCaseIdDetails().getId())) {

								nearmeCount.put(Long.valueOf(casesServiceData.getNearmeCaseIdDetails().getId()),
										nearmeCount.get(Long.valueOf(casesServiceData.getNearmeCaseIdDetails().getId()))
												+ 1);

								nearmeLatestCase.put(Long.valueOf(casesServiceData.getNearmeCaseIdDetails().getId()),
										casesServiceData.getLastModifiedDate());

								tempBarrierwiseCount = nearmeWiseBarrierCount
										.get(casesServiceData.getNearmeCaseIdDetails().getId());
								barrierwiseCount = tempBarrierwiseCount;

								if (tempBarrierwiseCount.containsKey(casesServiceData.getServiceId())) {
									userList = tempBarrierwiseCount.get(casesServiceData.getServiceId());
									userList.add(casesServiceData.getUserId());
									barrierwiseCount.put(casesServiceData.getServiceId(), userList);
									nearmeWiseBarrierCount.put(casesServiceData.getNearmeCaseIdDetails().getId(),
											barrierwiseCount);
								} else {
									userList.add(casesServiceData.getUserId());
									barrierwiseCount.put(casesServiceData.getServiceId(), userList);
									nearmeWiseBarrierCount.put(casesServiceData.getNearmeCaseIdDetails().getId(),
											barrierwiseCount);
								}
							} else {
								if (casesServiceData.getNearmeCaseIdDetails().getId() != 0L
										&& checkNearmeIdExists(casesServiceData.getNearmeCaseIdDetails().getId())) {
									nearmeCount.put(Long.valueOf(casesServiceData.getNearmeCaseIdDetails().getId()), 1);
									userList.add(casesServiceData.getUserId());
									barrierwiseCount.put(casesServiceData.getServiceId(), userList);
									nearmeWiseBarrierCount.put(casesServiceData.getNearmeCaseIdDetails().getId(),
											barrierwiseCount);
									nearmeLatestCase.put(
											Long.valueOf(casesServiceData.getNearmeCaseIdDetails().getId()),
											casesServiceData.getLastModifiedDate());
								}
							}
							// }

							/*
							 * users.add(casesServiceData.getUserId());
							 * 
							 * if(userCount.containsKey(Long.valueOf(casesServiceData.getUserId())))
							 * userCount.put(Long.valueOf(casesServiceData.getUserId()),nearmeCount.get(Long
							 * .valueOf(casesServiceData.getUserId()))+1); else
							 * userCount.put(Long.valueOf(casesServiceData.getUserId()), 1);
							 */

						}
						List<Nearme> nearmeList = nearmeRepository.findByCommunityIdAndIdIn(
								getNearmeWiseCasesCountRequest.getCommunityId(), nearmeCount.keySet());
						if (Objects.nonNull(nearmeList) && !getNearmeWiseCasesCountRequest.getLoadAllData()) {
							if (getNearmeWiseCasesCountRequest.getLimitTo() > nearmeList.size()
									|| getNearmeWiseCasesCountRequest.getLimitTo() == nearmeList.size())
								nearmeList = nearmeList.subList(getNearmeWiseCasesCountRequest.getLimitFrom(),
										nearmeList.size());
							else
								nearmeList = nearmeList.subList(getNearmeWiseCasesCountRequest.getLimitFrom(),
										getNearmeWiseCasesCountRequest.getLimitTo());

						}
						Map<Long, Long> nearmeWiseSurveyCount = new HashMap<>();
						List<CaseSetSurvey> surveyList = caseSetSurveyRepository
								.findByCommunityIdAndIsActiveTrueAndNearmeCaseIdDetails_IdIn(
										getNearmeWiseCasesCountRequest.getCommunityId(), nearmeCount.keySet());
						for (CaseSetSurvey survey : surveyList) {
							if (nearmeWiseSurveyCount.containsKey(survey.getNearmeCaseIdDetails().getId())) {
								nearmeWiseSurveyCount.put(survey.getNearmeCaseIdDetails().getId(),
										nearmeWiseSurveyCount.get(survey.getNearmeCaseIdDetails().getId()) + 1);
							} else {
								nearmeWiseSurveyCount.put(survey.getNearmeCaseIdDetails().getId(), 1l);
							}
						}
						for (Nearme nearme : nearmeList) {
							/*
							 * query = new
							 * Query(Criteria.where("communityId").is(getNearmeWiseCasesCountRequest.
							 * getCommunityId()))
							 * .addCriteria(Criteria.where("nearmeCaseIdDetails._id").is(nearme.getId())).
							 * addCriteria(Criteria.where("isActive").is(true));
							 * query.with(Sort.by(Sort.Direction.DESC, "lastModifiedDate"));
							 * query.fields().include("lastModifiedDate");
							 * 
							 * CaseSetForService lastCaseRaised = mongoTemplate.findOne(query,
							 * CaseSetForService.class);
							 */
							GetNearmeWiseCasesCountResponse getNearmeWiseCasesCountResponse = new GetNearmeWiseCasesCountResponse(
									nearme.getId(), nearme.getName(), nearme.getDistrict(), nearme.getState(),
									nearme.getPhone(), nearmeCount.get(nearme.getId()),
									getDistinctUserCount(nearmeWiseBarrierCount.get(nearme.getId())),
									nearmeWiseBarrierCount.get(nearme.getId()), nearmeLatestCase.get(nearme.getId()));
							getNearmeWiseCasesCountResponse
									.setSurveyCount(nearmeWiseSurveyCount.containsKey(nearme.getId())
											? nearmeWiseSurveyCount.get(nearme.getId())
											: 0L);
							getNearmeWiseCasesCountResponseList.add(getNearmeWiseCasesCountResponse);

							// List <GetNearmeWiseCasesCountResponse> getNearmeWiseCasesCountResponseList =
							// new GetNearmeWiseCasesCountResponse();

						}
						if (community.getFromCache()) {
							if (Objects.nonNull(getNearmeWiseCasesCountResponseList)
									&& Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())) {
								String data = redisKeyUtils.objectToString(getNearmeWiseCasesCountResponseList);
								redisKeyUtils.save(redisKey, data);
							} else {
								asyncServiceImpl.saveIngetFacilityLineListData(jsonString,
										getNearmeWiseCasesCountResponseList,
										RedisKeyUtils.NEARME_CASE_COUNT_WISE_DATA_KEY);
							}
						}
						return getNearmeWiseCasesCountResponseList;

					}
				} else {
					throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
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

	private Integer getDistinctUserCount(Map<Long, List<Long>> nearmeWiseUniqueUserMap) {
		Integer count = 0;
		Set<Long> userIds = new HashSet<>();
		try {
			for (Map.Entry<Long, List<Long>> entry : nearmeWiseUniqueUserMap.entrySet()) {
				userIds.addAll(entry.getValue());
			}
			count = userIds.size();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return count;
	}

	private Integer getDistinctUserCountIndicator(Map<String, Set<Long>> nearmeWiseUniqueUserMap) {
		Integer count = 0;
		Set<Long> userIds = new HashSet<>();
		try {
			for (Entry<String, Set<Long>> entry : nearmeWiseUniqueUserMap.entrySet()) {
				for (Long uniqueUsers : entry.getValue()) {
					userIds.add(uniqueUsers);
				}
			}
			count = userIds.size();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return count;
	}

	private Integer getOverAllDistinctUserCountIndicator(Map<String, Set<Long>> nearmeWiseUniqueUserMap) {
		Integer count = 0;
		List<Long> userIds = new ArrayList<>();
		try {
			for (Entry<String, Set<Long>> entry : nearmeWiseUniqueUserMap.entrySet()) {
				for (Long uniqueUsers : entry.getValue()) {
					userIds.add(uniqueUsers);
				}
			}
			count = userIds.size();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return count;
	}

	private Integer getCasesCountIndicator(Map<String, List<Long>> nearmeWiseCaseMap) {
		Integer count = 0;
		List<Long> caseIds = new ArrayList<>();
		try {
			for (Entry<String, List<Long>> entry : nearmeWiseCaseMap.entrySet()) {
				for (Long casesRaised : entry.getValue()) {
					caseIds.add(casesRaised);
				}
			}
			count = caseIds.size();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return count;
	}

	@Override
	public GetUserLocationByServiceQuestionIdResponse getUserLocationByServiceQuestionId(
			@Valid GetUserLocationByServiceQuestionIdRequest request, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getUserLocationByServiceQuestionId method");

		try {
			if (request.getCommunityId() != null) {
				GetUserLocationByServiceQuestionIdResponse response = new GetUserLocationByServiceQuestionIdResponse();

				if (request.getServiceId() != null) {
					List<CaseSetForService> caseSetForServiceList = caseSetServiceRepository
							.findByCommunityIdAndServiceIdAndLastModifiedDateBetweenAndIsActiveIsTrueOrderByServiceIdAsc(
									request.getCommunityId(), request.getServiceId(), request.getDateFrom(),
									request.getDateTo());

					List<NearmeCaseIdDetails> nearmeCaseIdDetails = helper
							.processCaseSetForServiceList(caseSetForServiceList, request.getQuestionId());

					if (!request.getUserSpecificData()) {
						nearmeCaseIdDetails = getRegionWiseData(nearmeCaseIdDetails, request, false);
					}

					Map<Long, List<NearmeCaseIdDetails>> nearmeMap = new HashMap<>();
					nearmeMap.put(request.getServiceId(), nearmeCaseIdDetails);
					response.setNearmeMapList(nearmeMap);

					return response;
				} else {
					List<MasterService> serviceIdList = masterServiceRepository
							.findByCommunityIdAndIsActiveIsTrueOrderByServiceIdAsc(request.getCommunityId());

					Map<Long, List<NearmeCaseIdDetails>> nearmeMap = helper.buildNearmeMapForServices(serviceIdList,
							request, caseSetServiceRepository);

					response.setNearmeMapList(nearmeMap);
					return response;
				}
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

	public List<NearmeCaseIdDetails> getRegionWiseData(List<NearmeCaseIdDetails> nearmeCaseIdDetails,
			GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest,
			boolean indicatorWise) {
		List<NearmeCaseIdDetails> regionWiseData = new ArrayList<>();
		JSONObject responseData = new JSONObject();
		JSONObject countryData = new JSONObject();
		Set<Long> uniqueUserId = new HashSet<>();

		try {
			if (Boolean.TRUE.equals(getUserLocationByServiceQuestionIdRequest.getDrillDownDataFlag())) {
				if (Boolean.TRUE.equals(getUserLocationByServiceQuestionIdRequest.getCountryLevelDrilldown())) {
					responseData = getCountryLevelDrillDownData(nearmeCaseIdDetails,
							getUserLocationByServiceQuestionIdRequest);
				}
				if (Boolean.TRUE.equals(getUserLocationByServiceQuestionIdRequest.getProvinceLevelDrilldown())) {
					responseData = getProvinceLevelDrillDownData(nearmeCaseIdDetails,
							getUserLocationByServiceQuestionIdRequest.getCountryISOCode(),
							getUserLocationByServiceQuestionIdRequest);
				}
				if (Boolean.TRUE.equals(getUserLocationByServiceQuestionIdRequest.getDistrictLevelDrilldown())) {
					responseData = getDistrictLevelDrillDownData(nearmeCaseIdDetails,
							getUserLocationByServiceQuestionIdRequest.getCountryISOCode(),
							getUserLocationByServiceQuestionIdRequest.getProvinceISOCode(),
							getUserLocationByServiceQuestionIdRequest);
				}
			} else {
				processNearmeCaseIdDetails(nearmeCaseIdDetails, getUserLocationByServiceQuestionIdRequest, countryData,
						uniqueUserId);
				responseData = countryData;
			}

			responseData.put("indicatorId", getUserLocationByServiceQuestionIdRequest.getServiceId());
			if (!indicatorWise) {
				MasterService masterService = masterServiceRepository.findByCommunityIdAndLanguageIdAndServiceId(
						getUserLocationByServiceQuestionIdRequest.getCommunityId(),
						Optional.ofNullable(getUserLocationByServiceQuestionIdRequest.getLanguageId()).orElse(1L),
						getUserLocationByServiceQuestionIdRequest.getServiceId());
				String indicatorName = masterService != null ? masterService.getName() : "";
				responseData.put("indicatorName", indicatorName);
			} else {
				Query query = new Query(
						Criteria.where("_id").is(getUserLocationByServiceQuestionIdRequest.getServiceId()));
				MasterIndicatorMapping masterIndicator = mongoTemplate.findOne(query, MasterIndicatorMapping.class);
				String indicatorLabel = masterIndicator != null ? masterIndicator.getIndicatorLabel() : "";
				responseData.put("indicatorName", indicatorLabel);
			}

			NearmeCaseIdDetails nearmeCaseId = new NearmeCaseIdDetails();
			nearmeCaseId.setRegionNearmeList(responseData);
			regionWiseData.add(nearmeCaseId);
		} catch (Exception e) {
			logger.error("Error in getRegionWiseData", e);
		}
		return regionWiseData;
	}

	private void processNearmeCaseIdDetails(List<NearmeCaseIdDetails> nearmeCaseIdDetails,
			GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest, JSONObject countryData,
			Set<Long> uniqueUserId) {
		for (NearmeCaseIdDetails nearmeCaseIdDetail : nearmeCaseIdDetails) {
			if (nearmeCaseIdDetail != null && nearmeCaseIdDetail.getCaseRaisedUserDetails() != null
					&& nearmeCaseIdDetail.getCaseRaisedUserDetails().getLocationDetails() != null
					&& nearmeCaseIdDetail.getCaseRaisedUserDetails().getLocationDetails().getCountry() != null
					&& nearmeCaseIdDetail.getCaseRaisedUserDetails().getLocationDetails().getProvince() != null) {

				String country = getCountryCode(getUserLocationByServiceQuestionIdRequest, nearmeCaseIdDetail);
				String province = getProvinceCode(getUserLocationByServiceQuestionIdRequest, nearmeCaseIdDetail);

				if (country != null && province != null) {
					updateCountryData(getUserLocationByServiceQuestionIdRequest, countryData, uniqueUserId,
							nearmeCaseIdDetail, country, province);
				}
			}
		}
	}

	public String getCountryCode(GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest,
			NearmeCaseIdDetails nearmeCaseIdDetail) {
		return masterCountryCommunitywiseRepository.findByCommunityIdAndCountryaliasnameInAndIsActiveTrue(
				getUserLocationByServiceQuestionIdRequest.getCommunityId(),
				nearmeCaseIdDetail.getCaseRaisedUserDetails().getLocationDetails().getCountry()) != null
						? masterCountryCommunitywiseRepository
								.findByCommunityIdAndCountryaliasnameInAndIsActiveTrue(
										getUserLocationByServiceQuestionIdRequest.getCommunityId(),
										nearmeCaseIdDetail.getCaseRaisedUserDetails().getLocationDetails().getCountry())
								.getCountryisocode()
						: masterCountryCommunitywiseRepository.findByCommunityIdAndCountrynameAndIsActiveTrue(
								getUserLocationByServiceQuestionIdRequest.getCommunityId(),
								nearmeCaseIdDetail.getCaseRaisedUserDetails().getLocationDetails().getCountry()) != null
										? masterCountryCommunitywiseRepository
												.findByCommunityIdAndCountrynameAndIsActiveTrue(
														getUserLocationByServiceQuestionIdRequest.getCommunityId(),
														nearmeCaseIdDetail.getCaseRaisedUserDetails()
																.getLocationDetails().getCountry())
												.getCountryisocode()
										: null;
	}

	public String getProvinceCode(GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest,
			NearmeCaseIdDetails nearmeCaseIdDetail) {
		return masterProvinceCommunitywiseRepository.findByCommunityIdAndProvincealiasnameInAndIsActiveTrue(
				getUserLocationByServiceQuestionIdRequest.getCommunityId(),
				nearmeCaseIdDetail.getCaseRaisedUserDetails().getLocationDetails().getProvince()) != null
						? masterProvinceCommunitywiseRepository.findByCommunityIdAndProvincealiasnameInAndIsActiveTrue(
								getUserLocationByServiceQuestionIdRequest.getCommunityId(),
								nearmeCaseIdDetail.getCaseRaisedUserDetails().getLocationDetails().getProvince())
								.getProvinceisocode()
						: masterProvinceCommunitywiseRepository.findByCommunityIdAndProvincenameAndIsActiveTrue(
								getUserLocationByServiceQuestionIdRequest.getCommunityId(),
								nearmeCaseIdDetail.getCaseRaisedUserDetails().getLocationDetails()
										.getProvince()) != null ? masterProvinceCommunitywiseRepository
												.findByCommunityIdAndProvincenameAndIsActiveTrue(
														getUserLocationByServiceQuestionIdRequest.getCommunityId(),
														nearmeCaseIdDetail.getCaseRaisedUserDetails()
																.getLocationDetails().getProvince())
												.getProvinceisocode() : null;
	}

	public void updateCountryData(GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest,
			JSONObject countryData, Set<Long> uniqueUserId, NearmeCaseIdDetails nearmeCaseIdDetail, String country,
			String province) {
		JSONObject stateData = new JSONObject();
		int provinceCount = 1;

		if (Boolean.TRUE.equals(getUserLocationByServiceQuestionIdRequest.getUserSpecificData())) {
			if (uniqueUserId.contains(nearmeCaseIdDetail.getCaseRaisedUserDetails().getUserId())) {
				if (countryData.containsKey(country)) {
					stateData = countryData.getJSONObject(country);
					if (stateData.containsKey(province)) {
						provinceCount = stateData.getInt(province);
						provinceCount++;
					}
				}
				stateData.put(province, provinceCount);
				stateData.put("totalCount", 0);
				countryData.put(country, stateData);
			} else {
				if (countryData.containsKey(country)) {
					stateData = countryData.getJSONObject(country);
					if (stateData.containsKey(province)) {
						provinceCount = stateData.getInt(province);
						provinceCount++;
					}
				}
				stateData.put(province, provinceCount);
				stateData.put("totalCount", 0);
				countryData.put(country, stateData);
				uniqueUserId.add(nearmeCaseIdDetail.getCaseRaisedUserDetails().getUserId());
			}
		} else {
			if (countryData.containsKey(country)) {
				stateData = countryData.getJSONObject(country);
				if (stateData.containsKey(province)) {
					provinceCount = stateData.getInt(province);
					provinceCount++;
				}
			}
			stateData.put(province, provinceCount);
			stateData.put("totalCount", 0);
			countryData.put(country, stateData);
		}
	}

	@Override
	public CountOfServiceByNearmeIdResponse getCountOfServiceByNearmeIdWithGlobalFilters(
			@Valid GetCountOfServiceByNearmeIdWithGlobalFiltersRequest getCountOfServiceByNearmeIdRequest,
			UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getCountOfServiceByNearmeId method");
		try {
			if (getCountOfServiceByNearmeIdRequest.getId() != null) {
				Set<Long> uniqueServiceIdCount = new HashSet<Long>();
				Integer count = 0;
				Integer countOfService = 0;
				Set<Long> caseIds = new HashSet<Long>();
				CountOfServiceByNearmeIdResponse countOfServiceByNearmeIdResponse = new CountOfServiceByNearmeIdResponse();
				List<CaseServiceDetails> caseServiceDetailsList = new ArrayList<CaseServiceDetails>();
				Set<Long> userIds = new HashSet<>();
				if (nearmeRepository.existsById(getCountOfServiceByNearmeIdRequest.getId())) {
					List<CaseSetForService> nearmeDetailCaseIdList = caseSetServiceRepository
							.findByNearmeDetails_IdAndIsActiveIsTrue(getCountOfServiceByNearmeIdRequest.getId());
					List<CaseSetForService> nearmeCaseIdDetailsList = caseSetServiceRepository
							.findByNearmeCaseIdDetails_IdAndIsActiveIsTrue(getCountOfServiceByNearmeIdRequest.getId());

					// getCommonIds
					for (CaseSetForService nearmeDetailCaseId : nearmeDetailCaseIdList) {
						caseIds.add(nearmeDetailCaseId.getId());
					}
					for (CaseSetForService nearmeCaseIdDetails : nearmeCaseIdDetailsList) {
						caseIds.add(nearmeCaseIdDetails.getId());
					}

					List<Long> caseIdList = caseIds.stream().collect(Collectors.toList());

					List<CaseSetForService> caseSetForServiceList = new ArrayList<CaseSetForService>();

					if (getCountOfServiceByNearmeIdRequest.getGlobalFilters() != null
							&& getCountOfServiceByNearmeIdRequest.getGlobalFilters().getDateFilter() != null) {
						caseSetForServiceList = caseSetServiceRepository
								.findByIdInAndIsActiveIsTrueAndCreatedDateBetweenOrderByServiceIdAsc(caseIdList,
										getCountOfServiceByNearmeIdRequest.getGlobalFilters().getDateFilter().getFrom(),
										getCountOfServiceByNearmeIdRequest.getGlobalFilters().getDateFilter().getTo());
					} else {
						caseSetForServiceList = caseSetServiceRepository
								.findByIdInAndIsActiveIsTrueOrderByServiceIdAsc(caseIdList);
					}

					if (caseSetForServiceList.size() > 0
							&& getCountOfServiceByNearmeIdRequest.getGlobalFilters() != null) {
						caseSetForServiceList = caseSetServiceImpl.getCaseListAfterGlobalFilters(caseSetForServiceList,
								getCountOfServiceByNearmeIdRequest.getGlobalFilters(),
								caseSetForServiceList.get(0).getCommunityId());
					}

					if (caseSetForServiceList != null && caseSetForServiceList.size() > 0) {
						for (CaseSetForService aCaseSetForServiceList : caseSetForServiceList) {

							CaseServiceDetails caseServiceDetails = new CaseServiceDetails();
							if (uniqueServiceIdCount.contains(aCaseSetForServiceList.getServiceId())) {
								userIds.add(aCaseSetForServiceList.getUserId());
								countOfService = countOfService + 1;
								caseServiceDetails.setId(aCaseSetForServiceList.getServiceId());
								caseServiceDetails.setServiceName(aCaseSetForServiceList.getServiceName());
								caseServiceDetails.setCount(countOfService);
								caseServiceDetails.setUserCount(userIds.size());
								caseServiceDetailsList.set(caseServiceDetailsList.size() - 1, caseServiceDetails);
							} else {
								userIds = new HashSet<>();
								countOfService = count + 1;
								userIds.add(aCaseSetForServiceList.getUserId());
								uniqueServiceIdCount.add(aCaseSetForServiceList.getServiceId());
								caseServiceDetails = new CaseServiceDetails();
								caseServiceDetails.setId(aCaseSetForServiceList.getServiceId());
								caseServiceDetails.setServiceName(aCaseSetForServiceList.getServiceName());
								caseServiceDetails.setUserCount(userIds.size());
								caseServiceDetails.setCount(countOfService);
								caseServiceDetailsList.add(caseServiceDetails);
							}
						}
					}
					countOfServiceByNearmeIdResponse.setId(getCountOfServiceByNearmeIdRequest.getId());
					countOfServiceByNearmeIdResponse.setCountOfCaseServiceList(caseServiceDetailsList);
					return countOfServiceByNearmeIdResponse;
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
	public GetUserLocationByServiceQuestionIdResponse getUserLocationByServiceQuestionIdWithGlobalFilters(
			@Valid GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest,
			UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getUserLocationByServiceQuestionIdWithGlobalFilters method");
		try {
			validateRequest(getUserLocationByServiceQuestionIdRequest);

			GetUserLocationByServiceQuestionIdResponse response = new GetUserLocationByServiceQuestionIdResponse();

			GlobalFilters globalFilters = handleGlobalFilters(getUserLocationByServiceQuestionIdRequest);

			getUserLocationByServiceQuestionIdRequest.setGlobalFilters(globalFilters);

			List<MasterService> serviceIdList = fetchActiveServices(
					getUserLocationByServiceQuestionIdRequest.getCommunityId());
			Set<Long> serviceIds = extractServiceIds(serviceIdList);

			Map<Long, List<NearmeCaseIdDetails>> nearmeMap = processServiceIds(serviceIds,
					getUserLocationByServiceQuestionIdRequest);

			response.setNearmeMapList(nearmeMap);
			return response;

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void validateRequest(GetUserLocationByServiceQuestionIdRequest request) {
		if (request.getCommunityId() == null) {
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		}
	}

	private GlobalFilters handleGlobalFilters(GetUserLocationByServiceQuestionIdRequest request) {
		GlobalFilters globalFilters = null;

		if (request.getRoleId() != null && roleSpecificContentRepository
				.existsByCommunityIdAndRoleId(request.getCommunityId(), request.getRoleId())) {

			globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(request.getRoleId(),
					request.getCommunityId());

			if (request.getIsDefaultFilters()) {
				applyLocationFilters(request, globalFilters);
			} else {
				aggregatedGlobalFilters(request, globalFilters);
			}
		}
		return globalFilters;
	}

	private void applyLocationFilters(GetUserLocationByServiceQuestionIdRequest request, GlobalFilters globalFilters) {
		if (globalFilters.getGeoLocationFilter() != null && !globalFilters.getGeoLocationFilter().isEmpty()) {
			JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
			FilterCriteriaBasedOnLocations locationFilters = communityServiceImpl
					.setLocationBasedData(geoLocationFilterData, request.getCommunityId());
			globalFilters.setLocationFilters(locationFilters != null ? locationFilters : null);
		}
	}

	private void aggregatedGlobalFilters(GetUserLocationByServiceQuestionIdRequest request,
			GlobalFilters globalFilters) {
		GlobalFilters aggregatedGlobalFilter = communityServiceImpl.globalFiltersAggregation(globalFilters,
				request.getGlobalFilters());
		request.setGlobalFilters(aggregatedGlobalFilter);
	}

	private List<MasterService> fetchActiveServices(String communityId) {
		return masterServiceRepository.findByCommunityIdAndIsActiveIsTrueOrderByServiceIdAsc(communityId);
	}

	private Set<Long> extractServiceIds(List<MasterService> serviceIdList) {
		Set<Long> serviceIds = new HashSet<>();
		for (MasterService masterService : serviceIdList) {
			serviceIds.add(masterService.getServiceId());
		}
		return serviceIds;
	}

	private Map<Long, List<NearmeCaseIdDetails>> processServiceIds(Set<Long> serviceIds,
			GetUserLocationByServiceQuestionIdRequest request) {
		Map<Long, List<NearmeCaseIdDetails>> nearmeMap = new HashMap<>();

		for (Long serviceId : serviceIds) {
			List<NearmeCaseIdDetails> nearmeCaseIdDetails = processServiceCaseDetails(serviceId, request);
			request.setServiceId(serviceId);
			nearmeCaseIdDetails = getRegionWiseData(nearmeCaseIdDetails, request, false);
			nearmeMap.put(serviceId, nearmeCaseIdDetails);
		}

		return nearmeMap;
	}

	private List<NearmeCaseIdDetails> processServiceCaseDetails(Long serviceId,
			GetUserLocationByServiceQuestionIdRequest request) {
		List<NearmeCaseIdDetails> nearmeCaseIdDetails = new ArrayList<>();
		List<CaseSetForService> caseSetForServiceList = fetchServiceCaseSetList(serviceId, request);

		if (!caseSetForServiceList.isEmpty() && request.getGlobalFilters() != null) {
			caseSetForServiceList = caseSetServiceImpl.getCaseListAfterGlobalFilters(caseSetForServiceList,
					request.getGlobalFilters(), request.getCommunityId());
		}

		if (caseSetForServiceList != null) {
			for (CaseSetForService caseSetForService : caseSetForServiceList) {
				NearmeCaseIdDetails caseDetails = populateNearmeCaseIdDetails(caseSetForService);
				if (caseDetails != null) {
					nearmeCaseIdDetails.add(caseDetails);
				}
			}
		}
		return nearmeCaseIdDetails;
	}

	private List<CaseSetForService> fetchServiceCaseSetList(Long serviceId,
			GetUserLocationByServiceQuestionIdRequest request) {
		if (request.getGlobalFilters() != null && request.getGlobalFilters().getDateFilter() != null) {
			return caseSetServiceRepository
					.findByCommunityIdAndServiceIdAndLastModifiedDateBetweenAndIsActiveIsTrueOrderByServiceIdAsc(
							request.getCommunityId(), serviceId, request.getGlobalFilters().getDateFilter().getFrom(),
							request.getGlobalFilters().getDateFilter().getTo());
		} else {
			if (request.getShowAllData()) {
				return caseSetServiceRepository.findByCommunityIdAndServiceIdAndIsActiveIsTrueOrderByServiceIdAsc(
						request.getCommunityId(), serviceId);
			} else {
				return caseSetServiceRepository
						.findByCommunityIdAndServiceIdAndLastModifiedDateBetweenAndIsActiveIsTrueOrderByServiceIdAsc(
								request.getCommunityId(), serviceId, request.getDateFrom(), request.getDateTo());
			}
		}
	}

	private NearmeCaseIdDetails populateNearmeCaseIdDetails(CaseSetForService caseSetForService) {
		if (caseSetForService != null && caseSetForService.getNearmeCaseIdDetails() != null) {
			NearmeCaseIdDetails caseDetails = caseSetForService.getNearmeCaseIdDetails();
			if (caseDetails.getId() != 0L) {
				if (caseDetails.getCaseRaisedUserDetails() == null) {
					caseDetails.setCaseRaisedUserDetails(createCaseRaisedUserDetails(caseSetForService));
				}
				return caseDetails;
			}
		}
		return null;
	}

	private CaseRaisedUserDetails createCaseRaisedUserDetails(CaseSetForService caseSetForService) {
		CaseRaisedUserDetails caseUserDetails = new CaseRaisedUserDetails();
		caseUserDetails.setCaseId(caseSetForService.getId());
		caseUserDetails.setUserId(caseSetForService.getUserId());
		caseUserDetails.setLocationDetails(caseSetForService.getLocationDetails());
		return caseUserDetails;
	}

	@Override
	public List<NearmeWiseIndicatorWithKeyObservations> getCohortDetailsNearmeWise(
			@Valid GetCohortDetailsNearmeWiseRequest request, UserDTO userDTO) {

		// Step 1: Fetch Nearme list
		Query query = new Query();
		List<Criteria> criteriaList = new ArrayList<>();
		criteriaList.add(Criteria.where("communityId").is(request.getCommunityId()));
		criteriaList.add(Criteria.where("isactive").is(1));

		if (request.getState() != null) {
			criteriaList.add(Criteria.where("state").in(request.getState()));
		}
		if (request.getDistrict() != null) {
			criteriaList.add(Criteria.where("district").in(request.getDistrict()));
		}

		query.addCriteria(new Criteria().andOperator(criteriaList.toArray(new Criteria[0])));
		List<Nearme> nearmeList = mongoTemplate.find(query, Nearme.class);

		// Step 2: Build UserId-Facility mapping
		Set<String> nearmeNames = nearmeList.stream().map(Nearme::getName).collect(Collectors.toSet());
		query = new Query();
		query.addCriteria(Criteria.where("communityId").is(request.getCommunityId())
				.and("registrationInfoList.registrationInfo.response.0").in(nearmeNames).and("isActive").is(true));

		List<UserRegistrationInfo> userList = mongoTemplate.find(query, UserRegistrationInfo.class);
		Map<Long, String> userIdFacilityMap = new HashMap<>();
		userList.forEach(userInfo -> userInfo.getRegistrationInfoList().getRegistrationInfo().stream()
				.filter(reg -> "Name and address of the center".equalsIgnoreCase(reg.getName())).findFirst()
				.ifPresent(reg -> userIdFacilityMap.put(userInfo.getUserId(), reg.getResponse().get(0))));

		// Step 3: Fetch Key Observations
		Map<String, List<String>> facilityKeyObservations = new HashMap<>();
		List<CaseSetSurvey> surveys = caseSetSurveyRepository
				.findByCommunityIdAndUserIdInAndIsActiveTrue(request.getCommunityId(), userIdFacilityMap.keySet());

		surveys.forEach(survey -> survey.getQuestionResponse().stream()
				.filter(qr -> "text".equalsIgnoreCase(qr.getType()) && qr.getResponse().getValue().get(0) != null)
				.forEach(qr -> facilityKeyObservations
						.computeIfAbsent(userIdFacilityMap.get(survey.getUserId()), k -> new ArrayList<>())
						.add(qr.getResponse().getValue().get(0).toString())));

		// Step 4: Fetch Master Facility-Survey Linking Data
		List<MasterFacilitySurveyLinking> masterList = (request.getCohortName() != null)
				? Collections.singletonList(masterFacilitySurveyLinkingRepository
						.findByCommunityIdAndCohortName(request.getCommunityId(), request.getCohortName()))
				: masterFacilitySurveyLinkingRepository.findAll();

		List<NearmeWiseIndicator> indicators = masterList.stream()
				.flatMap(master -> master.getNearmeCaseCount().stream()).collect(Collectors.toList());

		// Step 5: Build Final Response
		List<NearmeWiseIndicatorWithKeyObservations> responseList = new ArrayList<>();
		indicators.forEach(indicator -> nearmeList.stream()
				.filter(nearme -> indicator.getNearmeName().equalsIgnoreCase(nearme.getName())).findFirst()
				.ifPresent(nearme -> {
					NearmeWiseIndicatorWithKeyObservations obs = new NearmeWiseIndicatorWithKeyObservations();
					obs.setIndicatorCountFacilityWise(indicator.getIndicatorCountFacilityWise());
					obs.setNearmeName(indicator.getNearmeName());
					obs.setSurveySubmiitedCount(indicator.getSurveySubmiitedCount());
					obs.setKeyObservations(facilityKeyObservations.get(indicator.getNearmeName()));
					obs.setDistrict(nearme.getDistrict());
					obs.setFacilityType(nearme.getType());
					responseList.add(obs);
				}));

		return responseList;
	}

	public JSONObject getDistrictLevelDrillDownData(List<NearmeCaseIdDetails> nearmeCaseIdDetails,
			String countryISOCode, String provinceISOCode,
			GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest) {
		JSONObject districtLevelData = new JSONObject();
		Map<String, Long> userDistrictData = new LinkedHashMap<>();

		try {
			for (NearmeCaseIdDetails nearmeCaseDetails : nearmeCaseIdDetails) {
				if (isValidLocation(nearmeCaseDetails)) {
					String country = getCountryISO(nearmeCaseDetails);
					String province = getProvinceISO(nearmeCaseDetails);

					if (countryISOCode.equalsIgnoreCase(country) && provinceISOCode.equalsIgnoreCase(province)) {
						String district = getDistrictISO(nearmeCaseDetails);

						if (district != null) {
							String key = nearmeCaseDetails.getCaseRaisedUserDetails().getUserId() + "_" + country + "_"
									+ province + "_" + district;
							if (getUserLocationByServiceQuestionIdRequest.getUserSpecificData()) {
								if (!userDistrictData.containsKey(key)) {
									updateDistrictData(districtLevelData, district);
									userDistrictData.put(key, nearmeCaseDetails.getCaseRaisedUserDetails().getCaseId());
								}
							} else {
								updateDistrictData(districtLevelData, district);
							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return districtLevelData;
	}

	public JSONObject getProvinceLevelDrillDownData(List<NearmeCaseIdDetails> nearmeCaseIdDetails,
			String countryISOCode,
			GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest) {
		JSONObject provinceLevelData = new JSONObject();
		Map<String, Long> userProvinceData = new LinkedHashMap<>();

		try {
			for (NearmeCaseIdDetails nearmeCaseDetails : nearmeCaseIdDetails) {
				if (isValidLocation(nearmeCaseDetails)) {
					String country = getCountryISO(nearmeCaseDetails);

					if (countryISOCode.equalsIgnoreCase(country)) {
						String province = getProvinceISO(nearmeCaseDetails);

						if (province != null) {
							String key = nearmeCaseDetails.getCaseRaisedUserDetails().getUserId() + "_" + country + "_"
									+ province;
							if (getUserLocationByServiceQuestionIdRequest.getUserSpecificData()) {
								if (!userProvinceData.containsKey(key)) {
									updateProvinceData(provinceLevelData, province);
									userProvinceData.put(key, nearmeCaseDetails.getCaseRaisedUserDetails().getCaseId());
								}
							} else {
								updateProvinceData(provinceLevelData, province);
							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return provinceLevelData;
	}

	public JSONObject getCountryLevelDrillDownData(List<NearmeCaseIdDetails> nearmeCaseIdDetails,
			GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest) {
		JSONObject countryLevelData = new JSONObject();
		Map<String, Long> userCountryData = new LinkedHashMap<>();

		try {
			for (NearmeCaseIdDetails nearmeCaseDetails : nearmeCaseIdDetails) {
				if (isValidLocation(nearmeCaseDetails)) {
					String country = getCountryISO(nearmeCaseDetails);

					if (getUserLocationByServiceQuestionIdRequest.getUserSpecificData()) {
						String key = nearmeCaseDetails.getCaseRaisedUserDetails().getUserId() + "_" + country;
						if (!userCountryData.containsKey(key)) {
							updateCountryData(countryLevelData, country);
							userCountryData.put(key, nearmeCaseDetails.getCaseRaisedUserDetails().getCaseId());
						}
					} else {
						updateCountryData(countryLevelData, country);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return countryLevelData;
	}

	// Helper Methods

	private boolean isValidLocation(NearmeCaseIdDetails nearmeCaseDetails) {
		return nearmeCaseDetails != null && nearmeCaseDetails.getCaseRaisedUserDetails() != null
				&& nearmeCaseDetails.getCaseRaisedUserDetails().getLocationDetails() != null
				&& nearmeCaseDetails.getCaseRaisedUserDetails().getLocationDetails().getCountry() != null;
	}

	private String getCountryISO(NearmeCaseIdDetails nearmeCaseDetails) {
		return getISOCode(nearmeCaseDetails.getCaseRaisedUserDetails().getLocationDetails().getCountry(), "country");
	}

	private String getProvinceISO(NearmeCaseIdDetails nearmeCaseDetails) {
		return getISOCode(nearmeCaseDetails.getCaseRaisedUserDetails().getLocationDetails().getProvince(), "province");
	}

	private String getDistrictISO(NearmeCaseIdDetails nearmeCaseDetails) {
		return getISOCode(nearmeCaseDetails.getCaseRaisedUserDetails().getLocationDetails().getDistrict(), "district");
	}

	private String getISOCode(String name, String type) {
		switch (type) {
		case "country":
			MasterCountry country = masterCountryRepository.findByCountryaliasnameIn(name);
			if (country != null)
				return country.getCountryisocode();
			country = masterCountryRepository.findByCountryname(name);
			if (country != null)
				return country.getCountryisocode();
			break;
		case "province":
			MasterProvince province = masterProvinceRepository.findByProvincealiasnameIn(name);
			if (province != null)
				return province.getProvinceisocode();
			province = masterProvinceRepository.findByProvincename(name);
			if (province != null)
				return province.getProvinceisocode();
			break;
		case "district":
			MasterDistrict district = masterDistrictRepository.findByDistrictaliasnameIn(name);
			if (district != null)
				return district.getDistrictisocode();
			district = masterDistrictRepository.findByDistrictname(name);
			if (district != null)
				return district.getDistrictisocode();
			break;
		}
		return null;
	}

	private void updateDistrictData(JSONObject districtLevelData, String district) {
		districtLevelData.put(district, districtLevelData.optInt(district, 0) + 1);
	}

	private void updateProvinceData(JSONObject provinceLevelData, String province) {
		provinceLevelData.put(province, provinceLevelData.optInt(province, 0) + 1);
	}

	private void updateCountryData(JSONObject countryLevelData, String country) {
		countryLevelData.put(country, countryLevelData.optInt(country, 0) + 1);
	}

	public boolean checkNearmeIdExists(long id) {
		boolean flag = false;
		try {
			if (nearmeRepository.existsById(id))
				flag = true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return flag;
	}

	@Override
	public GetReportDataUNAIDSResponse getReportDataUNAIDS(@Valid GetReportDataUNAIDSRequest getReportDataUNAIDSRequest,
			UserDTO userDTO) {
		try {
			GetReportDataUNAIDSResponse response = new GetReportDataUNAIDSResponse();
			Query query = new Query();
			Criteria criteria = new Criteria();
			List<Criteria> allCriteria = new ArrayList<>();
			allCriteria.add(Criteria.where("communityId").is(getReportDataUNAIDSRequest.getCommunityId()));
			allCriteria.add(Criteria.where("isactive").is(1));
			if (null != getReportDataUNAIDSRequest.getState()) {
				allCriteria.add(Criteria.where("state").in(getReportDataUNAIDSRequest.getState()));
			}
			if (null != getReportDataUNAIDSRequest.getDistrict()) {
				allCriteria.add(Criteria.where("district").in(getReportDataUNAIDSRequest.getDistrict()));
			}
			criteria.andOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
			query.addCriteria(criteria);
			List<Nearme> nearmeList = mongoTemplate.find(query, Nearme.class);
			Map<String, Nearme> nearmeMap = new HashMap<String, Nearme>();
			for (Nearme nearme : nearmeList) {
				nearmeMap.put(nearme.getName(), nearme);
			}
			List<MasterFacilitySurveyLinking> masterList = masterFacilitySurveyLinkingRepository
					.findByCommunityId(getReportDataUNAIDSRequest.getCommunityId());

			for (MasterFacilitySurveyLinking master : masterList) {
				List<NearmeWiseIndicator> indicatorList = new ArrayList<NearmeWiseIndicator>();
				for (NearmeWiseIndicator nearmeIndicator : master.getNearmeCaseCount()) {
					if (nearmeMap.containsKey(nearmeIndicator.getNearmeName())) {
						indicatorList.add(nearmeIndicator);
					}
				}
				master.setNearmeCaseCount(indicatorList);
			}
			response.setFilteredMaster(masterList);
			return response;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<BasicDBObject> getDistrictLineList(
			@Valid GetUserLocationByServiceQuestionIdRequest getDistrictLineListRequest, UserDTO userDTO) {

		try {
			List<BasicDBObject> responseList = caseSetServiceRepository
					.getDistrictWiseCountAndLastModifiedDate(getDistrictLineListRequest.getCommunityId());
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
	public GetNearmeListByServiceQuestionIdResponse getNearmeListByIndicator(
			@Valid GetNearmeListByIndicatorRequest getNearmeListByIndicatorRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getNearmeListByIndicator method");
		try {
			if (getNearmeListByIndicatorRequest.getCommunityId() != null) {

				IndicatorQuestionLinking indicatorQuestionLinking = new IndicatorQuestionLinking();
				if (getNearmeListByIndicatorRequest.getIndicatorQuestionsMapping() == null
						|| getNearmeListByIndicatorRequest.getIndicatorQuestionsMapping().isEmpty()) {
					Query query = new Query(
							Criteria.where("communityId").is(getNearmeListByIndicatorRequest.getCommunityId()));
					indicatorQuestionLinking = mongoTemplate.findOne(query, IndicatorQuestionLinking.class);
				} else {
					indicatorQuestionLinking.setIndicatorQuestionMapping(
							getNearmeListByIndicatorRequest.getIndicatorQuestionsMapping());

				}

				GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
				getIndicatorCountQuestionWiseRequest.setCommunityId(getNearmeListByIndicatorRequest.getCommunityId());
				getIndicatorCountQuestionWiseRequest.setDateFilter(getNearmeListByIndicatorRequest.getDateFilter());
				getIndicatorCountQuestionWiseRequest
						.setLocationFilters(getNearmeListByIndicatorRequest.getLocationFilters());
				GetNearmeListByServiceQuestionIdResponse getNearmeListByServiceQuestionIdResponse = new GetNearmeListByServiceQuestionIdResponse();
				List<NearmeDetails> nearmeDetailsList = new ArrayList<NearmeDetails>();
				List<NearmeCaseIdDetails> nearmeCaseIdDetails = new ArrayList<NearmeCaseIdDetails>();
				Map<Long, List<NearmeMapData>> nearmeMap = new HashMap<Long, List<NearmeMapData>>();
				if (null != indicatorQuestionLinking) {

					for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking
							.getIndicatorQuestionMapping()) {
//						nearmeDetailsList = new ArrayList<NearmeDetails>();
//						nearmeCaseIdDetails = new ArrayList<NearmeCaseIdDetails>();
						Query query = new Query(Criteria.where("nearmeCaseIdDetails").ne(null));
						query.fields().include("nearmeCaseIdDetails");
						query = communityServiceImpl.guerywithFiltersforCase(getIndicatorCountQuestionWiseRequest, null,
								query);
						List<CaseSetForService> caseSetForServiceList = communityServiceImpl
								.getCaseListByIndicators(getIndicatorCountQuestionWiseRequest, indicatorMap, query);

//					if (caseSetForServiceList != null && caseSetForServiceList.size() > 0) {
//						for (CaseSetForService caseRaiseService : caseSetForServiceList) {
//								if (caseRaiseService.getNearmeDetails() != null) {
//									nearmeDetailsList.add(caseRaiseService.getNearmeDetails());
//								}
//								if (caseRaiseService.getNearmeCaseIdDetails() != null
//										&& caseRaiseService.getNearmeCaseIdDetails().getId() != 0L) {
//									nearmeCaseIdDetails.add(caseRaiseService.getNearmeCaseIdDetails());
//								}
//						}
//					}
//					List<NearmeMapData> responseList = getResponseNearmeList(nearmeDetailsList, nearmeCaseIdDetails);
//					nearmeMap.put(indicatorMap.getIndicatorId(), responseList);

						nearmeDetailsList = new ArrayList<NearmeDetails>();
						nearmeCaseIdDetails = new ArrayList<NearmeCaseIdDetails>();
						if (caseSetForServiceList != null && caseSetForServiceList.size() > 0) {

							for (CaseSetForService caseRaiseService : caseSetForServiceList) {

								if (caseRaiseService.getNearmeDetails() != null) {
									nearmeDetailsList.add(caseRaiseService.getNearmeDetails());
								}
								if (caseRaiseService.getNearmeCaseIdDetails() != null
										&& caseRaiseService.getNearmeCaseIdDetails().getId() != 0L) {
									nearmeCaseIdDetails.add(caseRaiseService.getNearmeCaseIdDetails());
								}
							}
						}
						List<NearmeMapData> responseList = getResponseNearmeList(nearmeDetailsList,
								nearmeCaseIdDetails);
						nearmeMap.put(indicatorMap.getIndicatorId(), responseList);

					}
				}
				getNearmeListByServiceQuestionIdResponse.setNearmeMapList(nearmeMap);
				return getNearmeListByServiceQuestionIdResponse;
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
	public List<GetNearmeWiseCasesCountResponse> getNearmeWiseCasesCountforIndicators(
			@Valid GetNearmeWiseIndicatorCasesCountRequest getNearmeWiseCasesCountRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getNearmeWiseCasesCountWithGlobalFilters method");
		String redisKey = "";
		try {

			if (getNearmeWiseCasesCountRequest.getCommunityId() != null) {
				Set<Long> filteredUserList = new HashSet<>();

				if (!StringUtils.isEmpty(getNearmeWiseCasesCountRequest.getCommunityId())) {
					Community community = communityRepository
							.findByIsactiveTrueAndId(getNearmeWiseCasesCountRequest.getCommunityId());
					if (Objects.nonNull(community)) {

						ObjectMapper objectMapper = new ObjectMapper();
						objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
						String jsonString = objectMapper.writeValueAsString(getNearmeWiseCasesCountRequest)
								.concat(serverName);

						if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())
								&& community.getFromCache()) {
							logger.info(
									"NearMeServiceImpl - Get data from redis for getNearmeWiseCasesCountforIndicators()");
							redisKey = RedisKeyUtils.NEAR_ME_WISE_CASES_COUNT_FOR_INDICATORS_KEY + jsonString;

							// Get the data from Redis
							List<GetNearmeWiseCasesCountResponse> catchData = redisKeyUtils
									.getListOfDataFromRedis(redisKey, GetNearmeWiseCasesCountResponse.class);
							if (!CollectionUtils.isEmpty(catchData)) {
								return catchData;
							}
						}

						if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString,
								RedisKeyUtils.NEAR_ME_WISE_CASES_COUNT_FOR_INDICATORS_KEY)
								&& !Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())
								&& community.getFromCache()) {
							logger.info("Get data from MongoDB for getIndicatorQuestionMapping()");
							Query cacheQuery = new Query(Criteria.where("keyIdentifier")
									.regex(RedisKeyUtils.NEAR_ME_WISE_CASES_COUNT_FOR_INDICATORS_KEY))
									.addCriteria(Criteria.where("key").is(jsonString));
							logger.error(
									"Fetching Cache data from database getReportLineListDataRequest - CommunityCacheData ");
							CommunityCacheData retrivedData = mongoTemplate.findOne(cacheQuery,
									CommunityCacheData.class);
							if (Objects.nonNull(retrivedData)) {
								return retrivedData.getNearmeWiseCasesCountResponse();
							}
						}
						if (getNearmeWiseCasesCountRequest.getRoleId() != null
								&& roleSpecificContentRepository.existsByCommunityIdAndRoleId(
										getNearmeWiseCasesCountRequest.getCommunityId(),
										getNearmeWiseCasesCountRequest.getRoleId())
								&& getNearmeWiseCasesCountRequest.getIsDefaultFilters()) {
							logger.info(
									"NearMeServiceImpl - Get data from DB for getNearmeWiseCasesCountforIndicators()");
							GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(
									getNearmeWiseCasesCountRequest.getRoleId(),
									getNearmeWiseCasesCountRequest.getCommunityId());
							FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
							JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
							if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
								filterCriteriaBasedOnLocations = communityServiceImpl.setLocationBasedData(
										geoLocationFilterData, getNearmeWiseCasesCountRequest.getCommunityId());
								if (filterCriteriaBasedOnLocations != null) {
									getNearmeWiseCasesCountRequest.setLocationFilters(filterCriteriaBasedOnLocations);
								} else {
									getNearmeWiseCasesCountRequest.setLocationFilters(null);
								}
							}
							if (Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getDateFilter())) {
								getNearmeWiseCasesCountRequest.setDateFilter(globalFilters.getDateFilter());
							}
							if (Objects.nonNull(globalFilters)
									&& Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
								getNearmeWiseCasesCountRequest
										.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
							}
						} else if (getNearmeWiseCasesCountRequest.getRoleId() != null
								&& roleSpecificContentRepository.existsByCommunityIdAndRoleId(
										getNearmeWiseCasesCountRequest.getCommunityId(),
										getNearmeWiseCasesCountRequest.getRoleId())
								&& !getNearmeWiseCasesCountRequest.getIsDefaultFilters()) {
							GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(
									getNearmeWiseCasesCountRequest.getRoleId(),
									getNearmeWiseCasesCountRequest.getCommunityId());
							if (!Objects.nonNull(getNearmeWiseCasesCountRequest.getLocationFilters())) {
								FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
								JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
								if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
									filterCriteriaBasedOnLocations = communityServiceImpl.setLocationBasedData(
											geoLocationFilterData, getNearmeWiseCasesCountRequest.getCommunityId());
									if (filterCriteriaBasedOnLocations != null) {
										getNearmeWiseCasesCountRequest
												.setLocationFilters(filterCriteriaBasedOnLocations);
									} else {
										getNearmeWiseCasesCountRequest.setLocationFilters(null);
									}
								}
							}
							boolean condition = !Objects.nonNull(getNearmeWiseCasesCountRequest.getDateFilter())
									&& globalFilters != null && Objects.nonNull(globalFilters)
									&& Objects.nonNull(globalFilters.getDateFilter());
							if (condition) {
								getNearmeWiseCasesCountRequest.setDateFilter(globalFilters.getDateFilter());
							}
							if (globalFilters != null && Objects.nonNull(globalFilters)
									&& Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
								getNearmeWiseCasesCountRequest
										.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
								Query query = new Query();

								communityServiceImpl.createCriteria(getNearmeWiseCasesCountRequest
										.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
								query.addCriteria(Criteria.where("communityId")
										.is(getNearmeWiseCasesCountRequest.getCommunityId()));
								query.fields().include("userId");
								filteredUserList = mongoTemplate.find(query, UserAggregatedData.class).stream()
										.map(UserAggregatedData::getUserId).collect(Collectors.toSet());

							}
						}

						Query query = new Query();
						Set<Long> userIds = new HashSet<>();
						if (communityServiceImpl.nullCheckUserRegQuestions(
								getNearmeWiseCasesCountRequest.getUserRegistrationFilterData())) {
							communityServiceImpl.createCriteria(getNearmeWiseCasesCountRequest
									.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
							query.addCriteria(
									Criteria.where("communityId").is(getNearmeWiseCasesCountRequest.getCommunityId()));
							if (filteredUserList != null && !filteredUserList.isEmpty()) {
								query.addCriteria(Criteria.where("userId").in(filteredUserList));
							}
							query.fields().include("userId");
							userIds = mongoTemplate.find(query, UserAggregatedData.class).stream()
									.map(UserAggregatedData::getUserId).collect(Collectors.toSet());
						}
						List<GetNearmeWiseCasesCountResponse> getNearmeWiseCasesCountResponseList = new ArrayList<GetNearmeWiseCasesCountResponse>();

//
						Set<Long> nearMeIds = new HashSet<>();
						// Map<Long,Integer> nearmeCount = new HashMap<>();
						Map<Long, Map<String, Set<Long>>> nearmeWiseUserCount = new HashMap<>();
						Map<Long, Map<String, List<Long>>> nearmeWiseCaseCount = new HashMap<>();
						// Map<Long,Map<String,Set<Long>>> nearmeWiseBarrierCount=new HashMap<>();
						IndicatorQuestionLinking indicatorQuestionLinking = new IndicatorQuestionLinking();
						if (getNearmeWiseCasesCountRequest.getIndicatorQuestionsMapping() == null
								|| getNearmeWiseCasesCountRequest.getIndicatorQuestionsMapping().isEmpty()) {
							query = new Query(
									Criteria.where("communityId").is(getNearmeWiseCasesCountRequest.getCommunityId()));
							indicatorQuestionLinking = mongoTemplate.findOne(query, IndicatorQuestionLinking.class);
						} else {
							indicatorQuestionLinking.setIndicatorQuestionMapping(
									getNearmeWiseCasesCountRequest.getIndicatorQuestionsMapping());

						}

						GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
						getIndicatorCountQuestionWiseRequest
								.setCommunityId(getNearmeWiseCasesCountRequest.getCommunityId());
						getIndicatorCountQuestionWiseRequest
								.setDateFilter(getNearmeWiseCasesCountRequest.getDateFilter());
						getIndicatorCountQuestionWiseRequest
								.setLocationFilters(getNearmeWiseCasesCountRequest.getLocationFilters());
						getIndicatorCountQuestionWiseRequest
								.setNearmeFilters(getNearmeWiseCasesCountRequest.getNearmeFilters());
						if (getNearmeWiseCasesCountRequest.getDataSourceFilter() != null
								&& getNearmeWiseCasesCountRequest.getDataSourceFilter().getService() != null
								&& !getNearmeWiseCasesCountRequest.getDataSourceFilter().getService().isEmpty())
							getIndicatorCountQuestionWiseRequest
									.setDataSourceFilter(getNearmeWiseCasesCountRequest.getDataSourceFilter());
						Map<String, Set<Long>> mapForUserCount = new HashMap<>();
						Map<String, List<Long>> mapForCasesCount = new HashMap<>();
						if (null != indicatorQuestionLinking) {

							for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking
									.getIndicatorQuestionMapping()) {
								query = new Query(Criteria.where("nearmeCaseIdDetails").ne(null));
								query.fields().include("nearmeCaseIdDetails").include("userId").include("_id");
								query = communityServiceImpl
										.guerywithFiltersforCase(getIndicatorCountQuestionWiseRequest, userIds, query);
								List<CaseSetForService> caseSetForServiceList = communityServiceImpl
										.getCaseListByIndicators(getIndicatorCountQuestionWiseRequest, indicatorMap,
												query);
								for (CaseSetForService casesServiceData : caseSetForServiceList) {

									if (casesServiceData.getNearmeCaseIdDetails().getId() != 0L
											&& checkNearmeIdExists(casesServiceData.getNearmeCaseIdDetails().getId())
											&& mapForUserCount
													.containsKey(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
															+ indicatorMap.getIndicatorId() + "_"
															+ indicatorMap.getIndicatorName())) {
										Set<Long> userList = mapForUserCount
												.get(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
														+ indicatorMap.getIndicatorId() + "_"
														+ indicatorMap.getIndicatorName());
										userList.add(casesServiceData.getUserId());
										nearMeIds.add(casesServiceData.getNearmeCaseIdDetails().getId());
										mapForUserCount.put(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
												+ indicatorMap.getIndicatorId() + "_" + indicatorMap.getIndicatorName(),
												userList);
									} else if (casesServiceData.getNearmeCaseIdDetails().getId() != 0L
											&& checkNearmeIdExists(casesServiceData.getNearmeCaseIdDetails().getId())
											&& !mapForUserCount
													.containsKey(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
															+ indicatorMap.getIndicatorId() + "_"
															+ indicatorMap.getIndicatorName())) {
										Set<Long> userList = new HashSet<>();
										userList.add(casesServiceData.getUserId());
										nearMeIds.add(casesServiceData.getNearmeCaseIdDetails().getId());
										mapForUserCount.put(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
												+ indicatorMap.getIndicatorId() + "_" + indicatorMap.getIndicatorName(),
												userList);
									}

									if (casesServiceData.getNearmeCaseIdDetails().getId() != 0L
											&& checkNearmeIdExists(casesServiceData.getNearmeCaseIdDetails().getId())
											&& mapForCasesCount
													.containsKey(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
															+ indicatorMap.getIndicatorId() + "_"
															+ indicatorMap.getIndicatorName())) {
										List<Long> caseList = mapForCasesCount
												.get(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
														+ indicatorMap.getIndicatorId() + "_"
														+ indicatorMap.getIndicatorName());
										caseList.add(casesServiceData.getId());
										mapForCasesCount.put(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
												+ indicatorMap.getIndicatorId() + "_" + indicatorMap.getIndicatorName(),
												caseList);
									} else if (casesServiceData.getNearmeCaseIdDetails().getId() != 0L
											&& checkNearmeIdExists(casesServiceData.getNearmeCaseIdDetails().getId())
											&& !mapForCasesCount
													.containsKey(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
															+ indicatorMap.getIndicatorId() + "_"
															+ indicatorMap.getIndicatorName())) {
										List<Long> caseList = new ArrayList<>();
										caseList.add(casesServiceData.getId());
										mapForCasesCount.put(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
												+ indicatorMap.getIndicatorId() + "_" + indicatorMap.getIndicatorName(),
												caseList);
									}

								}
							}
							for (String keyData : mapForUserCount.keySet()) {
								String[] nearMeIdIndicatorid = keyData.split("_", 2);
								Map<String, Set<Long>> indicatorWiseCount = new HashMap<>();
								indicatorWiseCount.put(nearMeIdIndicatorid[1], mapForUserCount.get(keyData));
								if (nearmeWiseUserCount.containsKey(Long.parseLong(nearMeIdIndicatorid[0]))) {

									Map<String, Set<Long>> existingindicatorWiseCount = new HashMap<>();
									existingindicatorWiseCount = nearmeWiseUserCount
											.get(Long.parseLong(nearMeIdIndicatorid[0]));
									existingindicatorWiseCount.putAll(indicatorWiseCount);
									nearmeWiseUserCount.put(Long.parseLong(nearMeIdIndicatorid[0]),
											existingindicatorWiseCount);
								} else {
									nearmeWiseUserCount.put(Long.parseLong(nearMeIdIndicatorid[0]), indicatorWiseCount);
								}
							}
							for (String keyData : mapForCasesCount.keySet()) {
								String[] nearMeIdIndicatorid = keyData.split("_", 2);
								Map<String, List<Long>> indicatorWiseCount = new HashMap<>();
								indicatorWiseCount.put(nearMeIdIndicatorid[1], mapForCasesCount.get(keyData));
								if (nearmeWiseCaseCount.containsKey(Long.parseLong(nearMeIdIndicatorid[0]))) {

									Map<String, List<Long>> existingindicatorWiseCount = new HashMap<>();
									existingindicatorWiseCount = nearmeWiseCaseCount
											.get(Long.parseLong(nearMeIdIndicatorid[0]));
									existingindicatorWiseCount.putAll(indicatorWiseCount);
									nearmeWiseCaseCount.put(Long.parseLong(nearMeIdIndicatorid[0]),
											existingindicatorWiseCount);
								} else {
									nearmeWiseCaseCount.put(Long.parseLong(nearMeIdIndicatorid[0]), indicatorWiseCount);
								}
							}
						}
						List<Nearme> nearmeList = nearmeRepository
								.findByCommunityIdAndIdIn(getNearmeWiseCasesCountRequest.getCommunityId(), nearMeIds);
						for (Nearme nearme : nearmeList) {
							logger.info("CaseList {}", nearmeWiseCaseCount.get(nearme.getId()));
							// GetNearmeWiseCasesCountResponse(Long facilityId, String facilityName, Integer
							// countOfCasesRaised,Integer countofPeopleReported, String code, String
							// latitude, String longitude, String type)
							GetNearmeWiseCasesCountResponse getNearmeWiseCasesCountResponse = new GetNearmeWiseCasesCountResponse(
									nearme.getId(), nearme.getName(),
									getCasesCountIndicator(nearmeWiseCaseCount.get(nearme.getId())),
									getDistinctUserCountIndicator(nearmeWiseUserCount.get(nearme.getId())),
									getOverAllDistinctUserCountIndicator(nearmeWiseUserCount.get(nearme.getId())),
									nearme.getCode(), nearme.getLatitude(), nearme.getLongitude(), nearme.getType(),
									nearmeWiseUserCount.get(nearme.getId()));
							getNearmeWiseCasesCountResponseList.add(getNearmeWiseCasesCountResponse);
						}
						if (!CollectionUtils.isEmpty(getNearmeWiseCasesCountResponseList)
								&& Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())
								&& community.getFromCache()) {
							String data = redisKeyUtils.objectToString(getNearmeWiseCasesCountResponseList);
							redisKeyUtils.save(redisKey, data);
							logger.info(
									"NearMeServiceImpl - Save data to redis for getNearmeWiseCasesCountforIndicators()");
						} else {
							asyncServiceImpl.saveDataInnearCaseCount(jsonString, getNearmeWiseCasesCountResponseList,
									RedisKeyUtils.NEAR_ME_WISE_CASES_COUNT_FOR_INDICATORS_KEY);

						}
						return getNearmeWiseCasesCountResponseList;
					} else {
						throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
					}
				}
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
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

//	@Override
//	public List<GetNearmeWiseCasesCountResponse> getNearmeWiseCasesCountforFacilityMap(
//			@Valid GetNearmeWiseIndicatorCasesCountRequest getNearmeWiseIndicatorCasesCountRequest, UserDTO userDTO) {
//		logger.info("NearmeServiceImpl - Inside getNearmeWiseCasesCountforFacilityMap method");
//		try {
//			if (getNearmeWiseIndicatorCasesCountRequest.getCommunityId() != null) {
//				
//				IndicatorQuestionLinking indicatorQuestionLinking = new IndicatorQuestionLinking();
//				BasicDBObject ids = caseSetServiceRepository.getNearMeIdsForCasesRaised(getNearmeWiseIndicatorCasesCountRequest.getCommunityId());
//				//ids.get(0)
//				List<Long> nearMeIds = (List<Long>) ids.get("NearmecaseIds");
//				List<Nearme> nearmeList = nearmeRepository.findByCommunityIdAndIdIn(getNearmeWiseIndicatorCasesCountRequest.getCommunityId(),nearMeIds);
//				logger.info("Nearme List {} ",nearmeList);
//				List<GetNearmeWiseCasesCountResponse> getNearmeWiseCasesCountResponseList = new ArrayList<GetNearmeWiseCasesCountResponse>();
//				if(getNearmeWiseIndicatorCasesCountRequest.getIndicatorQuestionsMapping()==null || getNearmeWiseIndicatorCasesCountRequest.getIndicatorQuestionsMapping().isEmpty())
//				{
//				Query query = new Query(Criteria.where("communityId").is(getNearmeWiseIndicatorCasesCountRequest.getCommunityId()));
//				indicatorQuestionLinking = mongoTemplate.findOne(query, IndicatorQuestionLinking.class);
//				}
//				else
//				{
//					indicatorQuestionLinking.setIndicatorQuestionMapping(getNearmeWiseIndicatorCasesCountRequest.getIndicatorQuestionsMapping());
//					
//				}
//				
//				GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
//				getIndicatorCountQuestionWiseRequest.setCommunityId(getNearmeWiseIndicatorCasesCountRequest.getCommunityId());
//				getIndicatorCountQuestionWiseRequest.setDateFilter(getNearmeWiseIndicatorCasesCountRequest.getDateFilter());
//				getIndicatorCountQuestionWiseRequest.setLocationFilters(getNearmeWiseIndicatorCasesCountRequest.getLocationFilters());
//				if(null != indicatorQuestionLinking){
//					IndicatorCounters indicatorCounters = new IndicatorCounters();
//					
//			for(Nearme nearme : nearmeList) {
//				
//				Map<Long , IndicatorCounters> indicatorCounter = new HashMap<>();
//				for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
//					Query query = new Query(Criteria.where("nearmeCaseIdDetails").ne(null));
//					query.fields().include("nearmeCaseIdDetails").include("userId");
//					query = communityServiceImpl.guerywithFilters(getIndicatorCountQuestionWiseRequest, null, query);
//					query.addCriteria(Criteria.where("nearmeCaseIdDetails._id").is(nearme.getId()));
//					indicatorCounters = new IndicatorCounters();
//					indicatorCounters = communityServiceImpl.getCaseCountByIndicators(getIndicatorCountQuestionWiseRequest,
//							indicatorMap,query);
//					indicatorCounter.put(indicatorMap.getIndicatorId(),indicatorCounters);
//					}
//					GetNearmeWiseCasesCountResponse getNearmeWiseCasesCountResponse = new GetNearmeWiseCasesCountResponse(
//							nearme.getId(), nearme.getName(),nearme.getCode(),nearme.getLatitude(),nearme.getLongitude(),nearme.getType(),indicatorCounter);
//							getNearmeWiseCasesCountResponseList.add(getNearmeWiseCasesCountResponse);
//				}
//				return getNearmeWiseCasesCountResponseList;
//				}
//				
//			}
//			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
//			} catch (BaseException e) {
//			logger.error(e);
//			throw e;
//
//		} catch (Exception e) {
//			logger.error(e);
//			throw new InternalServerException();
//		}
//	}

	@Override
	public FacilityExcelGenerationResponse districtExcelGeneraltion(
			FacilityExcelGenerationRequest facilityExcelGenerationRequest, UserDTO userDTO) {

		logger.info("NearmeServiceImpl - Inside districtExcelGeneration method");
		FacilityExcelGenerationResponse facilityExcelGenerationResponse = new FacilityExcelGenerationResponse();

		try {
			GetDistrictLineListDataRequest getDistrictLineListDataRequest = new GetDistrictLineListDataRequest();
			getDistrictLineListDataRequest.setCommunityId(facilityExcelGenerationRequest.getCommunityId());
			List<GetDistrictLineListDataResponse> getDistrictLineList = caseSetServiceImpl
					.getDistrictLineListData(getDistrictLineListDataRequest, userDTO);

			GetDistrictWiseIndicatorRequest getDistrictWiseIndicatorRequest = new GetDistrictWiseIndicatorRequest();
			getDistrictWiseIndicatorRequest.setCommunityId(facilityExcelGenerationRequest.getCommunityId());

			Map<String, List<Map<String, Long>>> distictData = communityServiceImpl
					.getDistrictWiseIndicator(getDistrictWiseIndicatorRequest);
			String filePath = excelGenerationforDistrictlineList(getDistrictLineList, distictData,
					facilityExcelGenerationRequest);

			new PermissionConfig(filePath);

			facilityExcelGenerationResponse.setFilePath(filePath);
			facilityExcelGenerationResponse.setFileData(filePath != null ? fileToByteArray.encoder(filePath) : null);

			return facilityExcelGenerationResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private String excelGenerationforDistrictlineList(List<GetDistrictLineListDataResponse> excelReportDataList,
			Map<String, List<Map<String, Long>>> distictData,
			FacilityExcelGenerationRequest facilityExcelGenerationRequest) throws IOException {

		// System.out.println("++++++++++"+distictData);
		logger.info("distrtict {}", new Gson().toJson(distictData));
		Collections.sort(excelReportDataList,
				Comparator.comparing(GetDistrictLineListDataResponse::getLastReportedDate).reversed());

		SXSSFWorkbook workbook = new SXSSFWorkbook();
		Sheet sheet = null;
		CellStyle dateStyle = workbook.createCellStyle();
		CreationHelper createHelper = workbook.getCreationHelper();
		SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yyyy-HH-mm-ss");
		String fileName = "District-Report-" + formatter.format(new Date()) + ".xlsx";
		sheet = workbook.createSheet("Report");
		dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd-MMM-yy"));

		Query query = new Query(Criteria.where("communityId").is(facilityExcelGenerationRequest.getCommunityId()))
				.addCriteria(Criteria.where("languageId")
						.is(facilityExcelGenerationRequest.getLanguageId() != null
								? facilityExcelGenerationRequest.getLanguageId()
								: 1L))
				.addCriteria(Criteria.where("labelType").is("Dashboard"))
				.addCriteria(Criteria.where("isactive").is(true));
		query.fields().include("label");
		Map<String, String> translations = new HashMap<String, String>();
		try {
			translations = mongoTemplate.findOne(query, Translations.class).getLabel();
		} catch (Exception e) {
			logger.info("Translation Not found");
		}

		Row rowhead = sheet.createRow(0);
		rowhead.createCell(0)
				.setCellValue(translations.containsKey("District") ? translations.get("District") : "District");
		rowhead.createCell(1).setCellValue(
				translations.containsKey("IssuesReported") ? translations.get("IssuesReported") : "IssuesReported");
		rowhead.createCell(2)
				.setCellValue(translations.containsKey("NoOfPeoplereported") ? translations.get("NoOfPeoplereported")
						: "NoOfPeoplereported");
		rowhead.createCell(3)
				.setCellValue(translations.containsKey("Last Case Raised") ? translations.get("Last Case Raised")
						: "Last Case Raised");
		rowhead.createCell(4).setCellValue(
				translations.containsKey("Top Challenge Reported") ? translations.get("Top Challenge Reported")
						: "Top Challenge Reported");

		for (int i = 0; i < excelReportDataList.size(); i++) {
			Row rows = sheet.createRow(i + 1);
			rows.createCell(0).setCellValue(excelReportDataList.get(i).getDistrict());
			rows.createCell(1).setCellValue(excelReportDataList.get(i).getNoOfissuesReported());
			rows.createCell(2).setCellValue(excelReportDataList.get(i).getNoOfPeopleReported());

			Cell cell = rows.createCell(3);
			cell.setCellStyle(dateStyle);
			cell.setCellValue(excelReportDataList.get(i).getLastReportedDate());
			try {
				rows.createCell(4).setCellValue(distictData.get(distictData.keySet().toArray()[i]).get(0).entrySet()
						.iterator().next().getKey());
			} catch (Exception ex) {
				logger.error("No Data Available for District {}", excelReportDataList.get(i).getDistrict());
			}
		}

		File file = new File(facilitylinelistpath.concat(fileName));
		File directory = new File(facilitylinelistpath);
		if (!directory.exists())
			directory.mkdir();

		FileOutputStream fileOut = new FileOutputStream(facilitylinelistpath.concat(fileName));
		workbook.write(fileOut);
		fileOut.close();
		workbook.dispose();
		workbook.close();
		return facilitylinelistpath.concat(fileName);
	}

	@Scheduled(cron = "0 0/45 * * * *")
	@Override
	public String removeFacilityLineListDataFromCache() {
		if (isScheduled) {
			logger.error("cache evict for removeFacilityLineListDataFromCache api call");
			cacheManager.getCache("getFacilityLineListData").clear();
		}
		return "FacilityLineListData From Cache Removal Done";
	}

	// @Scheduled(cron = "0 55 23 * * *")
	@Scheduled(cron = "${cron.facilityExcel:0 55 23 * * *}")
	public void scheduledExcelgeneration() {
		try {
			if (isScheduled) {
				UserDTO userDTO = new UserDTO();
				// Boolean scheduledFlag=Boolean.TRUE;
				logger.error("Started Schedulor for Facility LineList {} ", System.currentTimeMillis());
				List<Community> communityList = communityRepository.findAllBySchedulerFlagIsTrue();
				for (Community com : communityList) {
					logger.error("Facility LineList Excel Started for communityId {} , Time Started {} ", com.getId(),
							System.currentTimeMillis());
					GetNearmeWiseCasesCountWithGlobalFiltersRequest getNearmeWiseCasesCountWithGlobalFiltersRequest = new GetNearmeWiseCasesCountWithGlobalFiltersRequest();

					getNearmeWiseCasesCountWithGlobalFiltersRequest.setCommunityId(com.getId());
					List<GetNearmeWiseCasesCountResponse> list = getNearmeWiseCasesCountWithGlobalFilters(
							getNearmeWiseCasesCountWithGlobalFiltersRequest, userDTO);
					List<Long> filteredLanguageIds = com.getCommunityLanguageLinking().stream()
							.map(CommunityLanguageLinking::getLanguageId).filter(languageId -> languageId != null)
							.collect(Collectors.toList());

					for (Long langId : filteredLanguageIds) {
						List<MasterService> serviceList = masterServiceRepository
								.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(com.getId(),
										langId);

						try {
							String filePath = excelGeneration(list, serviceList, com.getId(), langId);
							logger.error("Facility Excel Generated for:" + com.getId() + "langUage" + langId);
						}

						catch (Exception e) {
							logger.error(e);
							logger.error("Facility Excel Not Generated for:" + com.getId());
						}
					}
					logger.error("Facility LineList Excel Ended for communityId {} , Time Started {} ", com.getId(),
							System.currentTimeMillis());
				}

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
	public List<SearchNearmeResponse> searchNearme(@Valid SearchNearmeRequest searchNearmeRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside searchNearme method");
		try {
			if (searchNearmeRequest.getCommunityId() != null) {
				Query query = new Query(Criteria.where("communityId").is(searchNearmeRequest.getCommunityId()));
				List<SearchNearmeResponse> searchNearmeResponseList = new ArrayList<SearchNearmeResponse>();

				if (searchNearmeRequest.getLimitFrom() != null && searchNearmeRequest.getLimitTo() != null) {

					query.skip(searchNearmeRequest.getLimitFrom());
					query.limit(searchNearmeRequest.getLimitTo() - searchNearmeRequest.getLimitFrom());

				} else {
					query.limit(10);
				}

				if (searchNearmeRequest.getName() != null) {
					query.addCriteria(new Criteria().orOperator(
							Criteria.where("name").regex(Pattern.quote(searchNearmeRequest.getName()), "i"),
							Criteria.where("municipality").regex(Pattern.quote(searchNearmeRequest.getName()), "i")));
				}

				if (searchNearmeRequest.getRegion() != null) {
					String escapedRegion = Pattern.quote(searchNearmeRequest.getRegion());
					query.addCriteria(Criteria.where("region").regex(escapedRegion, "i"));
				}

				List<Nearme> nearmeList = mongoTemplate.find(query, Nearme.class);
				for (Nearme nearme : nearmeList) {
					SearchNearmeResponse searchNearmeResponse = new SearchNearmeResponse();
					searchNearmeResponse.setId(nearme.getId());
					searchNearmeResponse.setCommunityId(nearme.getCommunityId());
					searchNearmeResponse.setFacilityCode(nearme.getFacilityCode());
					searchNearmeResponse.setRegion(nearme.getRegion());
					searchNearmeResponse.setProvince(nearme.getProvince());
					searchNearmeResponse.setMunicipality(nearme.getMunicipality());
					searchNearmeResponse.setName(nearme.getName());
					searchNearmeResponse.setOldCode(nearme.getOldCode());
					searchNearmeResponse.setNewCode(nearme.getNewCode());
					searchNearmeResponse.setAddress(nearme.getAddress());
					searchNearmeResponse.setOwnership(nearme.getOwnership());
					searchNearmeResponse.setType(nearme.getType());
					searchNearmeResponse.setFunctionalStatus(nearme.getFunctionalStatus());
					searchNearmeResponse.setServices(nearme.getServices());
					searchNearmeResponse.setItis(nearme.getItis());
					searchNearmeResponse.setPpmd(nearme.getPpmd());
					searchNearmeResponse.setHivCategory(nearme.getHivCategory());
					searchNearmeResponse.setPostalCode(nearme.getPostalCode());
					searchNearmeResponse.setLandline(nearme.getLandline());
					searchNearmeResponse.setMobile(nearme.getMobile());
					searchNearmeResponse.setFax(nearme.getFax());
					searchNearmeResponse.setEmail(nearme.getEmail());
					searchNearmeResponse.setEngager(nearme.getEngager());
					searchNearmeResponse.setLevel(nearme.getLevel());
					searchNearmeResponse.setStartOperational(nearme.getStartOperational());
					searchNearmeResponse.setStopOperational(nearme.getStopOperational());
					searchNearmeResponse.setLastCertified(nearme.getLastCertified());
					searchNearmeResponse.setLastAccredited(nearme.getLastAccredited());
					searchNearmeResponse.setLatitude(nearme.getLatitude());
					searchNearmeResponse.setLongitude(nearme.getLongitude());
					searchNearmeResponse.setOtherRemarks(nearme.getOtherRemarks());

					searchNearmeResponseList.add(searchNearmeResponse);
				}
				return searchNearmeResponseList;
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
	public List<String> getRegionList(@Valid SearchNearmeRequest searchNearmeRequest, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - Inside getRegionList method");
		try {
			if (searchNearmeRequest.getCommunityId() != null) {

				Query query = new Query(Criteria.where("communityId").is(searchNearmeRequest.getCommunityId()));
				List<String> distinctNearmeList = mongoTemplate.findDistinct(query, "region", "nearme", String.class);

				return distinctNearmeList;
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
	public WeatherResponse getWeatgetWeatherDetails(WeatherRequest request) {
		String url = "https://api.openweathermap.org/data/2.5/weather?q=" + request.getCity() + "&appid=" + apiKey
				+ "&units=metric";

		RestTemplate restTemplate = new RestTemplate();
		return restTemplate.getForObject(url, WeatherResponse.class);
	}

//	@Override
//	public List<String> addUpdateResourcesData(
//			@Valid AddUpdateResourcesDataRequest addUpdateResourcesDataRequest,
//			UserDTO userDTO) {
//	    logger.info("NearmeServiceImpl - Inside addUpdateResourcesData method");
//
//	    List<String> response = new ArrayList<>();
//
//	    try {
//	        Long id = addUpdateResourcesDataRequest.getId();
//
//	        Resources resource;
//
//	        if (id != null) {
//	            // Check if resource exists for update
//	            Query query = new Query(Criteria.where("id").is(id));
//	            Resources existingResource = mongoTemplate.findOne(query, Resources.class);
//
//	            if (existingResource != null) {
//	                // Update existing
//	                resource = existingResource;
//	                response.add("Updating existing resource with ID: " + id);
//	            } else {
//	                // Create new with provided ID
//	                resource = new Resources();
//	                resource.setId(id);
//	                response.add("No existing resource found for ID. Creating new resource with provided ID: " + id);
//	            }
//	            
//	        } else {
//	            // Generate new ID
//	            id = System.currentTimeMillis();
//	            resource = new Resources();
//	            resource.setId(id);
//	            resource.setCreatedDate(new Date());
//	            response.add("No ID provided. Creating new resource with generated ID: " + id);
//	        }
//
//	        // Common set fields from request
//	        resource.setTitle(addUpdateResourcesDataRequest.getTitle());
//	        resource.setUrl(addUpdateResourcesDataRequest.getUrl());
//	        resource.setType(addUpdateResourcesDataRequest.getType());
//	        resource.setCategory(addUpdateResourcesDataRequest.getCategory());
//	        resource.setDesc(addUpdateResourcesDataRequest.getDesc());
//	        resource.setCommunityId(addUpdateResourcesDataRequest.getCommunityId());
//	        resource.setIsActive(addUpdateResourcesDataRequest.getIsActive());
//	        resource.setInfographics(addUpdateResourcesDataRequest.getInfographics());
//	        resource.setIsPinned(addUpdateResourcesDataRequest.getIsPinned());
//	        resource.setLastModifiedDate(new Date());
//	        // Save or update resource
//	        mongoTemplate.save(resource);
//
//	        response.add("Resource saved successfully.");
//
//	    } catch (Exception ex) {
//	        logger.error("Error saving resource: ", ex);
//	        response.add("Failed to save resource: " + ex.getMessage());
//	    }
//
//	    return response;
//	}

	@Override
	public List<String> addUpdateResourcesData(@Valid AddUpdateResourcesDataRequest addUpdateResourcesDataRequest,
			UserDTO userDTO) {

		logger.info("NearmeServiceImpl - Inside addUpdateResourcesData method");

		List<String> response = new ArrayList<>();

		try {
			Long id = addUpdateResourcesDataRequest.getId();
			Resources resource;

			if (id != null) {
				// Check if resource exists for update
				Query query = new Query(Criteria.where("id").is(id));
				Resources existingResource = mongoTemplate.findOne(query, Resources.class);

				if (existingResource != null) {
					resource = existingResource;
					response.add("Updating existing resource with ID: " + id);
				} else {
					resource = new Resources();
					resource.setId(id);
					response.add("No existing resource found for ID. Creating new resource with provided ID: " + id);
				}

			} else {
				id = System.currentTimeMillis();
				resource = new Resources();
				resource.setId(id);
				resource.setCreatedDate(new Date());
				resource.setSequence(SequenceGenerator.generateSequence(Resources.RESOURCE_SEQUENCE_GENERATOR));
				response.add("No ID provided. Creating new resource with generated ID: " + id);
			}

			if (Boolean.TRUE.equals(addUpdateResourcesDataRequest.getIsPinned())) {
				Query pinQuery = new Query(Criteria.where("category").is(addUpdateResourcesDataRequest.getCategory())
						.and("isPinned").is(true));

				if (id != null) {
					pinQuery.addCriteria(Criteria.where("id").ne(id));
				}

				long pinnedCount = mongoTemplate.count(pinQuery, Resources.class);

				if (pinnedCount >= 3) {
					response.add("Failed: 3 resources already pinned for category: "
							+ addUpdateResourcesDataRequest.getCategory());
					return response;
				}
			}

			resource.setTitle(addUpdateResourcesDataRequest.getTitle());
			resource.setUrl(addUpdateResourcesDataRequest.getUrl());
			resource.setType(addUpdateResourcesDataRequest.getType());
			resource.setCategory(addUpdateResourcesDataRequest.getCategory());
			resource.setDesc(addUpdateResourcesDataRequest.getDesc());
			resource.setCommunityId(addUpdateResourcesDataRequest.getCommunityId());
			resource.setIsActive(addUpdateResourcesDataRequest.getIsActive());
			resource.setShortDesc(addUpdateResourcesDataRequest.getShortDesc());
			if (addUpdateResourcesDataRequest.getType() != null
					&& !"Maps".equalsIgnoreCase(addUpdateResourcesDataRequest.getType()))
				resource.setInfographics(addUpdateResourcesDataRequest.getInfographics());
			resource.setIsPinned(addUpdateResourcesDataRequest.getIsPinned());

			resource.setPhoneNumber(addUpdateResourcesDataRequest.getPhoneNumber());
			resource.setWhatsappUrl(addUpdateResourcesDataRequest.getWhatsappUrl());

			if (addUpdateResourcesDataRequest.getButtons() != null
					&& !addUpdateResourcesDataRequest.getButtons().isEmpty()) {

				List<ResourceButton> updatedButtons = new ArrayList<>();
				int nextButtonId = 1;

				for (ResourceButton button : addUpdateResourcesDataRequest.getButtons()) {

					// Auto generate buttonId per resource
					if (!StringUtils.hasText(button.getButtonId())) {

						button.setButtonId(String.valueOf(nextButtonId++));
						button.setCreatedAt(new Date());
					}

					// Default active status
					if (button.getIsActive() == null) {
						button.setIsActive(Boolean.TRUE);
					}

					// Updated time
					button.setUpdatedAt(new Date());

					updatedButtons.add(button);
				}

				resource.setButtons(updatedButtons);
			}
			resource.setLastModifiedDate(new Date());

			mongoTemplate.save(resource);

			response.add("Resource saved successfully.");

		} catch (Exception ex) {
			logger.error("Error saving resource: ", ex);
			response.add("Failed to save resource: " + ex.getMessage());
		}

		return response;
	}

//	@Override
//	public List<Resources> getResourceData(@Valid GetResourceDataRequest getResourceDataRequest, UserDTO userDTO) {
//	    Query query = new Query();
//	    query.addCriteria(Criteria.where("communityId").is(getResourceDataRequest.getCommunityId()));
//	    
//	    if(null!=getResourceDataRequest.getType())
//	    	query.addCriteria(Criteria.where("isActive").is(true));
//	    
//	    
//
//	    // Add criteria for id only if it’s not null
//	    if (getResourceDataRequest.getId() != null) {
//	        query.addCriteria(Criteria.where("id").is(getResourceDataRequest.getId()));
//	    }
//
//	    return mongoTemplate.find(query, Resources.class);
//	}

	@Override
	public List<ResourceResponse> getResourceData(@Valid GetResourceDataRequest getResourceDataRequest,
			UserDTO userDTO) {

		Query query = new Query();
		query.addCriteria(Criteria.where("communityId").is(getResourceDataRequest.getCommunityId()));

		if (getResourceDataRequest.getType() != null) {
			query.addCriteria(Criteria.where("isActive").is(true));
		}

		if (getResourceDataRequest.getId() != null) {
			query.addCriteria(Criteria.where("id").is(getResourceDataRequest.getId()));
		}

		query.with(Sort.by(Sort.Direction.DESC, "sequence"));
		List<Resources> resources = mongoTemplate.find(query, Resources.class);

		List<BookmarkedResource> bookmarks = bookmarkedResourceRepository
				.findByUserId(getResourceDataRequest.getUserId());
		Set<Long> bookmarkedIds = bookmarks.stream().map(BookmarkedResource::getResourceId).collect(Collectors.toSet());
//	    return resources.stream()
//	            .map(r -> new ResourceResponse(r, bookmarkedIds.contains(r.getId())))
//	            .toList();
		
		return resources.stream().peek(r -> {
			if (r.getButtons() != null) {
				r.setButtons(r.getButtons().stream().sorted(
						Comparator.comparing(ResourceButton::getSortOrder, Comparator.nullsLast(Integer::compareTo)))
						.collect(Collectors.toList()));
			}
		}).map(r -> new ResourceResponse(r, bookmarkedIds.contains(r.getId()))).toList();

	}

	// @Override
	@Transactional
	public List<String> swapResourceSequence(SwapResourceSequenceRequest request, UserDTO userDTO) {

		List<String> response = new ArrayList<>();

		Resources source = mongoTemplate.findOne(new Query(Criteria.where("_id").is(request.getSourceResourceId())),
				Resources.class);

		Resources target = mongoTemplate.findOne(new Query(Criteria.where("_id").is(request.getTargetResourceId())),
				Resources.class);

		if (source == null || target == null) {
			response.add(0, "Invalid resource id(s)");
			return response;
		}

		// 🔒 Safety checks (recommended)
		if (!source.getCommunityId().equals(target.getCommunityId())) {
			response.add(0, "Swap allowed only within same community");
			return response;
		}

		Long sourceSeq = source.getSequence();
		Long targetSeq = target.getSequence();

		if (sourceSeq == null || targetSeq == null) {
			response.add(0, "Cannot swap resources without sequence");
			return response;
		}

		// 🔁 SWAP
		source.setSequence(targetSeq);
		target.setSequence(sourceSeq);

		mongoTemplate.save(source);
		mongoTemplate.save(target);

		response.add(0, "Resource sequence swapped successfully");
		response.add("Source ID " + source.getId() + " → sequence " + source.getSequence());
		response.add("Target ID " + target.getId() + " → sequence " + target.getSequence());

		return response;
	}

	@Override
	public BookmarkedResource bookmarkResource(Long userId, Long resourceId) {
		// check if already bookmarked
		Optional<BookmarkedResource> existing = bookmarkedResourceRepository.findByUserIdAndResourceId(userId,
				resourceId);

		if (existing.isPresent()) {
			return existing.get();
		}

		BookmarkedResource bookmark = new BookmarkedResource();
		bookmark.setId(System.currentTimeMillis());
		bookmark.setUserId(userId);
		bookmark.setResourceId(resourceId);
		return bookmarkedResourceRepository.save(bookmark);
	}

	@Override
	public void unbookmarkResource(Long userId, Long resourceId) {
		bookmarkedResourceRepository.deleteByUserIdAndResourceId(userId, resourceId);
	}

	@Override
	public List<Resources> getBookmarkedResources(Long userId) {
		List<BookmarkedResource> bookmarks = bookmarkedResourceRepository.findByUserId(userId);

		List<Long> resourceIds = bookmarks.stream().map(BookmarkedResource::getResourceId).toList();

		Query query = new Query(Criteria.where("_id").in(resourceIds).and("isActive").is(true));
		return mongoTemplate.find(query, Resources.class);
	}

	// ── Allowed MIME types for FILE_DOWNLOAD ─────────────────────────────────
	private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList("application/pdf", "application/msword",
			"application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/vnd.ms-excel",
			"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-powerpoint",
			"application/vnd.openxmlformats-officedocument.presentationml.presentation", "image/jpeg", "image/png");

	private static final long MAX_FILE_SIZE_BYTES = 20L * 1024L * 1024L; // 20 MB

	// ─────────────────────────────────────────────────────────────────────────
	// 1. ADD SINGLE BUTTON
	// ─────────────────────────────────────────────────────────────────────────
	@Override
	public String addResourceButton(AddResourceButtonRequest request, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - addResourceButton resourceId: {}", request.getResourceId());

		// ── Mandatory field validation ────────────────────────────────────────
		if (request.getResourceId() == null)
			throw new IllegalArgumentException("resourceId is required");
		if (!StringUtils.hasText(request.getCommunityId()))
			throw new IllegalArgumentException("communityId is required");
		if (!StringUtils.hasText(request.getButtonLabel()))
			throw new IllegalArgumentException("buttonLabel is required");
		if (!StringUtils.hasText(request.getButtonType()))
			throw new IllegalArgumentException("buttonType is required");

		String type = request.getButtonType().toUpperCase();

		// ── Load resource ─────────────────────────────────────────────────────
		Query query = new Query(
				Criteria.where("id").is(request.getResourceId()).and("communityId").is(request.getCommunityId()));
		Resources resource = mongoTemplate.findOne(query, Resources.class);
		if (resource == null)
			throw new RuntimeException("Resource not found with id: " + request.getResourceId());

		if (resource.getButtons() == null)
			resource.setButtons(new ArrayList<ResourceButton>());

		// ── Build button ──────────────────────────────────────────────────────
		ResourceButton button = new ResourceButton();
//		int nextButtonId = resource.getButtons().size() + 1;
//
//		button.setButtonId(String.valueOf(nextButtonId))

		int maxButtonId = resource.getButtons().stream().map(ResourceButton::getButtonId).filter(Objects::nonNull)
				.mapToInt(Integer::parseInt).max().orElse(0);

		button.setButtonId(String.valueOf(maxButtonId + 1));

		button.setButtonLabel(request.getButtonLabel().trim());
		button.setButtonType(type);
		button.setIsActive(request.getIsActive() != null ? request.getIsActive() : Boolean.TRUE);
		button.setCreatedAt(new Date());
		button.setUpdatedAt(new Date());

		// sortOrder: append at end if not supplied
		// button.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() :
		// resource.getButtons().size());

		int nextSortOrder = resource.getButtons().stream().map(ResourceButton::getSortOrder).filter(Objects::nonNull)
				.max(Integer::compareTo).orElse(0);

		button.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : nextSortOrder + 1);

		// ── Map type-specific fields ──────────────────────────────────────────

		button.setDestinationValue(request.getDestinationValue());

		button.setCountryCode(request.getCountryCode());

		button.setPreFilledMessage(request.getPreFilledMessage());

		button.setFileUrl(request.getFileUrl());

		button.setFileName(request.getFileName());

		button.setFileMimeType(request.getFileMimeType());

		button.setFileSizeBytes(request.getFileSizeBytes());
		resource.getButtons().add(button);
		mongoTemplate.save(resource);

		logger.info("NearmeServiceImpl - button added: {}", button.getButtonId());
		return "Button added successfully. buttonId: " + button.getButtonId();
	}

	// ─────────────────────────────────────────────────────────────────────────
	// 2. UPDATE SINGLE BUTTON (partial update)
	// ─────────────────────────────────────────────────────────────────────────
	@Override
	public String updateResourceButton(UpdateResourceButtonRequest request, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - updateResourceButton buttonId: {}", request.getButtonId());

		if (request.getResourceId() == null)
			throw new IllegalArgumentException("resourceId is required");
		if (!StringUtils.hasText(request.getCommunityId()))
			throw new IllegalArgumentException("communityId is required");
		if (!StringUtils.hasText(request.getButtonId()))
			throw new IllegalArgumentException("buttonId is required");

		Query query = new Query(
				Criteria.where("id").is(request.getResourceId()).and("communityId").is(request.getCommunityId()));
		Resources resource = mongoTemplate.findOne(query, Resources.class);
		if (resource == null)
			throw new RuntimeException("Resource not found with id: " + request.getResourceId());
		if (resource.getButtons() == null || resource.getButtons().isEmpty())
			throw new RuntimeException("No buttons found for this resource");

		// Find the target button
		ResourceButton target = null;
		for (ResourceButton btn : resource.getButtons()) {
			if (request.getButtonId().equals(btn.getButtonId())) {
				target = btn;
				break;
			}
		}
		if (target == null)
			throw new RuntimeException("Button not found with buttonId: " + request.getButtonId());

		// ── Dynamic button type validation ─────────────────────────────
		String type = StringUtils.hasText(request.getButtonType()) ? request.getButtonType().toUpperCase()
				: target.getButtonType();

//		ResourceButtonTypeMaster buttonTypeMaster =
//		        resourceButtonTypeMasterRepository
//		                .findByButtonTypeAndIsActive(type, true);
//
//		if (buttonTypeMaster == null) {
//		    throw new IllegalArgumentException("Invalid buttonType: " + type);
//		}

//		// Dynamic regex validation
//		if (StringUtils.hasText(buttonTypeMaster.getValidationRegex())
//		        && StringUtils.hasText(request.getDestinationValue())) {
//
//		    boolean valid = request.getDestinationValue()
//		            .matches(buttonTypeMaster.getValidationRegex());
//
//		    if (!valid) {
//		        throw new IllegalArgumentException(
//		                "Invalid destinationValue format for buttonType: " + type
//		        );
//		    }
//		}

		// Apply only non-null fields (partial update)
		if (StringUtils.hasText(request.getButtonLabel()))
			target.setButtonLabel(request.getButtonLabel().trim());
		if (StringUtils.hasText(request.getButtonType()))
			target.setButtonType(request.getButtonType().toUpperCase());
		if (StringUtils.hasText(request.getDestinationValue()))
			target.setDestinationValue(request.getDestinationValue());
		if (StringUtils.hasText(request.getCountryCode()))
			target.setCountryCode(request.getCountryCode());
		if (StringUtils.hasText(request.getPreFilledMessage()))
			target.setPreFilledMessage(request.getPreFilledMessage());
		if (StringUtils.hasText(request.getFileUrl())) {
			target.setFileUrl(request.getFileUrl());
			target.setDestinationValue(request.getFileUrl());
		}
		if (StringUtils.hasText(request.getFileName()))
			target.setFileName(request.getFileName());
		if (StringUtils.hasText(request.getFileMimeType()))
			target.setFileMimeType(request.getFileMimeType());
		if (request.getFileSizeBytes() != null)
			target.setFileSizeBytes(request.getFileSizeBytes());
		if (request.getSortOrder() != null)
			target.setSortOrder(request.getSortOrder());
		if (request.getIsActive() != null)
			target.setIsActive(request.getIsActive());

		// Re-derive phone destination if phone fields updated
		if (StringUtils.hasText(request.getPhoneNumber())) {
			String cc = StringUtils.hasText(request.getCountryCode()) ? request.getCountryCode()
					: target.getCountryCode();
			target.setDestinationValue(
					StringUtils.hasText(cc) ? cc + request.getPhoneNumber() : request.getPhoneNumber());
		}
		// Re-derive WhatsApp destination if updated
		if (StringUtils.hasText(request.getWhatsappNumber()))
			target.setDestinationValue(request.getWhatsappNumber());

		target.setUpdatedAt(new Date());
		mongoTemplate.save(resource);

		logger.info("NearmeServiceImpl - button updated: {}", request.getButtonId());
		return "Button updated successfully";
	}

	// ─────────────────────────────────────────────────────────────────────────
	// 3. DELETE SINGLE BUTTON
	// ─────────────────────────────────────────────────────────────────────────
	@Override
	public String deleteResourceButton(DeleteResourceButtonRequest request, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - deleteResourceButton buttonId: {}", request.getButtonId());

		if (request.getResourceId() == null)
			throw new IllegalArgumentException("resourceId is required");
		if (!StringUtils.hasText(request.getCommunityId()))
			throw new IllegalArgumentException("communityId is required");
		if (!StringUtils.hasText(request.getButtonId()))
			throw new IllegalArgumentException("buttonId is required");

		Query query = new Query(
				Criteria.where("id").is(request.getResourceId()).and("communityId").is(request.getCommunityId()));
		Resources resource = mongoTemplate.findOne(query, Resources.class);
		if (resource == null)
			throw new RuntimeException("Resource not found with id: " + request.getResourceId());
		if (resource.getButtons() == null || resource.getButtons().isEmpty())
			throw new RuntimeException("No buttons found for this resource");

		boolean removed = false;
		List<ResourceButton> updated = new ArrayList<ResourceButton>();
		for (ResourceButton btn : resource.getButtons()) {
			if (request.getButtonId().equals(btn.getButtonId())) {
				removed = true; // skip = delete
			} else {
				updated.add(btn);
			}
		}
		if (!removed)
			throw new RuntimeException("Button not found with buttonId: " + request.getButtonId());

		resource.setButtons(updated);
		mongoTemplate.save(resource);

		logger.info("NearmeServiceImpl - button deleted: {}", request.getButtonId());
		return "Button deleted successfully";
	}

	// ─────────────────────────────────────────────────────────────────────────
	// 4. REORDER BUTTONS
	// ─────────────────────────────────────────────────────────────────────────
	@Override
	public String reorderResourceButtons(ReorderResourceButtonRequest request, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - reorderResourceButtons resourceId: {}", request.getResourceId());

		if (request.getResourceId() == null)
			throw new IllegalArgumentException("resourceId is required");
		if (!StringUtils.hasText(request.getCommunityId()))
			throw new IllegalArgumentException("communityId is required");
		if (request.getOrderedButtonIds() == null || request.getOrderedButtonIds().isEmpty())
			throw new IllegalArgumentException("orderedButtonIds must not be empty");

		Query query = new Query(
				Criteria.where("id").is(request.getResourceId()).and("communityId").is(request.getCommunityId()));
		Resources resource = mongoTemplate.findOne(query, Resources.class);
		if (resource == null)
			throw new RuntimeException("Resource not found with id: " + request.getResourceId());
		if (resource.getButtons() == null || resource.getButtons().isEmpty())
			throw new RuntimeException("No buttons found for this resource");

		// Assign sortOrder based on position in orderedButtonIds list
		for (int i = 0; i < request.getOrderedButtonIds().size(); i++) {
			String buttonId = request.getOrderedButtonIds().get(i);
			for (ResourceButton btn : resource.getButtons()) {
				if (buttonId.equals(btn.getButtonId())) {
					btn.setSortOrder(i + 1);
					btn.setUpdatedAt(new Date());
					break;
				}
			}
		}

		mongoTemplate.save(resource);
		logger.info("NearmeServiceImpl - buttons reordered for resourceId: {}", request.getResourceId());
		return "Buttons reordered successfully";
	}

	// ─────────────────────────────────────────────────────────────────────────
	// 5. TOGGLE BUTTON STATUS (enable / disable)
	// BRD: Inactive button → hidden from frontend
	// ─────────────────────────────────────────────────────────────────────────
	@Override
	public String toggleResourceButton(ToggleResourceButtonRequest request, UserDTO userDTO) {
		logger.info("NearmeServiceImpl - toggleResourceButton buttonId: {} isActive: {}", request.getButtonId(),
				request.getIsActive());

		if (request.getResourceId() == null)
			throw new IllegalArgumentException("resourceId is required");
		if (!StringUtils.hasText(request.getCommunityId()))
			throw new IllegalArgumentException("communityId is required");
		if (!StringUtils.hasText(request.getButtonId()))
			throw new IllegalArgumentException("buttonId is required");
//		if (request.getIsActive() == null)
//			throw new IllegalArgumentException("isActive is required");

		Query query = new Query(
				Criteria.where("id").is(request.getResourceId()).and("communityId").is(request.getCommunityId()));
		Resources resource = mongoTemplate.findOne(query, Resources.class);
		if (resource == null)
			throw new RuntimeException("Resource not found with id: " + request.getResourceId());

		boolean found = false;
		if (resource.getButtons() != null) {
			for (ResourceButton btn : resource.getButtons()) {
				if (request.getButtonId().equals(btn.getButtonId())) {
					btn.setIsActive(request.getIsActive());
					btn.setUpdatedAt(new Date());
					found = true;
					break;
				}
			}
		}
		if (!found)
			throw new RuntimeException("Button not found with buttonId: " + request.getButtonId());

		mongoTemplate.save(resource);
		String status = Boolean.TRUE.equals(request.getIsActive()) ? "enabled" : "disabled";
		logger.info("NearmeServiceImpl - button {} {}", request.getButtonId(), status);
		return "Button " + status + " successfully";
	}

}