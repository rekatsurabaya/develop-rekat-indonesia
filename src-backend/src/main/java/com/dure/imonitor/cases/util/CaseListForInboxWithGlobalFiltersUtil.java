package com.dure.imonitor.cases.util;

import com.dure.imonitor.async.service.impl.CaseServiceAggeratedAsyncImpl;
import com.dure.imonitor.async.service.impl.CaseServiceAsyncImpl;
import com.dure.imonitor.async.service.impl.CaseSurveyAsyncImpl;
import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.repos.*;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cases.request.GetCaseListForServiceRequest;
import com.dure.imonitor.cases.request.GetCaseListForServiceWithGlobalFiltersRequest;
import com.dure.imonitor.cases.response.CaseListDetailsForService;
import com.dure.imonitor.cases.response.GetCaseListForInboxResponse;
import com.dure.imonitor.cms.repos.ContentDataRepository;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.repos.TranslationsRepository;
import com.dure.imonitor.community.service.CommunityService;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.config.FileToByteArray;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.requestGenerator.FacebookRequest;
import com.dure.imonitor.core.utils.NotificationsViaSocialChannelsUtility;
import com.dure.imonitor.core.utils.SendGridMailUtility;
import com.dure.imonitor.core.utils.analytics.CaseSetServiceAnalyticsUtils;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.repos.*;
import com.dure.imonitor.getinvolved.service.GetInvolvedService;
import com.dure.imonitor.getinvolved.service.RegistrationService;
import com.dure.imonitor.getinvolved.service.impl.GetInvolvedServiceImpl;
import com.dure.imonitor.getinvolved.service.impl.RegistrationServiceImpl;
import com.dure.imonitor.master.model.MasterChannelType;
import com.dure.imonitor.master.model.MasterSource;
import com.dure.imonitor.master.repos.*;
import com.dure.imonitor.master.service.MasterDataService;
import com.dure.imonitor.nearme.repos.NearmeRepository;
import com.dure.imonitor.nearme.service.NearMeService;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.repos.*;
import com.dure.imonitor.user.service.impl.RoleAuthorityServiceImpl;
import com.dure.imonitor.user.service.impl.UserServiceImpl;
import com.dure.imonitor.userserviceindicator.service.impl.UserServiceIndicatorServiceImpl;
import net.sf.json.JSONArray;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class CaseListForInboxWithGlobalFiltersUtil {

    private static final Logger logger = LogManager.getLogger(CaseListForInboxWithGlobalFiltersUtil.class);
    @Autowired
    CaseSetServiceUtil  caseSetServiceUtil;
    @Value("${dure.reversegeocode.apikey}")
    private String apikey;

    @Value("${dure.case.pdf.path}")
    private String casePdfPath;

    @Autowired
    private MasterDataService masterDataService;
    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    CaseSetServiceRepository caseSetServiceRepository;

    @Autowired
    MasterServiceRepository masterServiceRepository;

    @Autowired
    MongoTemplate mongoTemplate;

    @Autowired
    UserRepository userRepository;

    @Autowired
    UserIndicatorQuestionLinkingRepository userIndicatorQuestionLinkingRepository;

    @Autowired
    UserRegistrationInfoRepository userRegistrationInfoRepository;

    @Autowired
    private ServiceQuestionsRepository serviceQuestionsRepository;

    @Autowired
    private ContentDataRepository contentDataRepository;

    @Autowired
    private MasterCaseStatusRepository masterCaseStatusRepository;

    @Autowired
    private MasterChannelTypeRepository masterChannelTypeRepository;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private UserQuestionLinkingRepository userQuestionLinkingRepository;

    @Autowired
    private ServiceQuestionsLinkingRepository serviceQuestionLinkingRepository;

    @Autowired
    private UserServiceImpl userServiceImpl;

    @Autowired
    private RegistrationQuestionsRepository registrationQuestionsRepository;

    @Autowired
    private MasterCommunityRoleRepository communityRoleRepository;

    @Autowired
    private AICaseRaisedTransferDetailsRepository aiCaseRaisedTransferDetailsRepository;

    @Autowired
    private MasterCityRepository masterCityRepository;

    @Autowired
    private MasterProvinceRepository masterProvinceRepository;

    @Autowired
    private MasterCountryRepository masterCountryRepository;

    @Autowired
    private MigratedCaseSetForServiceRepository migratedCaseSetForServiceRepository;

    @Autowired
    private SendGridMailUtility sendgridMailUtility;

    @Autowired
    private FacebookRequest facebookRequest;

    @Autowired
    private NotificationsViaSocialChannelsUtility notificationsViaSocialChannelsUtility;

    @Autowired
    private ResponderCaseIdLinkingRepository responderCaseIdLinkingRepository;

    @Autowired
    private CommunityCaseStatusRepository communityCaseStatusRepository;

    @Autowired
    private NearmeRepository nearmeRepository;

    @Autowired
    RegistrationDependentQuestionsRepository registrationDependentQuestionsRepository;

    @Autowired
    private RoleAuthorityServiceImpl roleAuthorityServiceImpl;

    @Autowired
    CommunityService communityService;

    @Autowired
    CommunityServiceImpl communityServiceImpl;

    @Autowired
    CasesAggregatedDataRepository casesAggregatedDataRepository;

    @Autowired
    RegistrationServiceImpl registrationServiceImpl;

    @Value("${email.caseraised.subject}")
    private String caseRaisedSubject;

    @Value("${email.caseraised.from}")
    private String mailFrom;

    @Value("${email.caseraised.body}")
    private String mailBody;

    @Value("${twilio.sid}")
    private String sid;

    @Value("${twilio.pwd}")
    private String pwd;

    @Value("${twilio.whasappnumber}")
    private String whatsappnumber;

    @Value("${dure.user.case.pdf.path}")
    private String userCasePdfPath;

    @Value("${dure.facility.case.pdf.path}")
    private String facilityCasePdfPath;


    @Value("${dure.community.linelist.excel.path}")
    private String communitylinelistpath;

    @Value("${dure.survey.analytics.excel.path}")
    private String surveyAnalyticsExcelPath;

    @Value("${dure.isScheduled:true}")
    private boolean isScheduled;

    @Autowired
    private OverviewProgramDashboardDataRepository overviewProgramDashboardDataRepository;

    @Autowired
    private FileToByteArray fileToByteArray;

    @Autowired
    private ServiceIndicatorDataRepository serviceIndicatorDataRepository;

    @Autowired
    private RoleSpecificContentRepository roleSpecificContentRepository;

    @Autowired
    private UserServiceIndicatorRepository userServiceIndicatorRepository;

    @Autowired
    private UserServiceIndicatorServiceImpl userServiceIndicatorServiceImpl;

    @Autowired
    private NearMeService nearmeService;

    @Value("${dure.bulk.cases.download.path}")
    private String downloadBulkCasesPath;

    @Value("${dure.bulk.cases.upload.path}")
    private String downloadBulkCasesUploadPath;

    @Value("${dure.survey.cases.upload.path}")
    private String surveyCasesUploadPath;

    @Autowired
    private MasterCountryCommunitywiseRepository masterCountryCommunitywiseRepository;

    @Autowired
    private MasterProvinceCommunitywiseRepository masterProvinceCommunitywiseRepository;

    @Autowired
    private MasterDistrictCommunitywiseRepository masterDistrictCommunitywiseRepository;

    @Autowired
    private IndicatorQuestionLinkingRepository indicatorQuestionLinkingRepository;

    @Autowired
    private MasterIndicatorMappingRepository masterIndicatorMappingRepository;

    @Autowired
    private ChangeCaseStatusCommunityWiseRepository changeCaseStatusCommunityWiseRepository;


    @Autowired
    private CaseServiceAsyncImpl caseServiceAsyncImpl;

    @Autowired
    private CaseServiceAggeratedAsyncImpl caseServiceAggeratedAsyncImpl;

    @Autowired
    private GetInvolvedServiceImpl getInvolvedServiceImpl;

    @Value("${dure.report.linelist.excel.path}")
    private String reportlinelistpath;

    @Lazy
    @Autowired
    private PDFAsyncServiceImpl asyncImpl;

    @Autowired
    CommunityCacheDataRepository communityCacheDataRepository;

    @Autowired
    private MasterSourceRepository masterSourceRepository;

    @Autowired
    private GetInvolvedService getInvolvedService;

    @Lazy
    @Autowired
    private CaseSurveyAsyncImpl caseSurveyAsync;

    @Autowired
    TranslationsRepository translationsRepository;

    @Autowired
    private RedisKeyUtils redisKeyUtils;

    @Autowired
    MasterCommunityRoleRepository masterCommunityRoleRepo;

    @Value("${server.name}")
    String serverName;

    @Value("${missmatchalert.email.to}")
    private String missmatchAlertEmailTo;

    @Autowired
    private SendGridMailUtility sendGridMailUtility;

    @Autowired
    private ReportLineListDataUtil reportLineListDataUtil;

    @Autowired
    private AnalyticsExcelGenerationUtil analyticsExcelGenerationUtil;
    public GetCaseListForInboxResponse getCaseListForInboxWithGlobalFilters(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest,
                                                                            UserDTO userDTO) {

        logger.info("CaseServiceImpl - Inside getCaseListForInboxWithGlobalFilters method");
        String feedbackType = getCaseListForServiceWithGlobalFiltersRequest.getFeedbackType();
        try {
            boolean searchBox = Boolean.FALSE;
            boolean levelBased = Boolean.FALSE;
            List<CaseSetForService> caseSetList = new ArrayList<CaseSetForService>();
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            GetCaseListForServiceRequest getCaseListForServiceRequest = new GetCaseListForServiceRequest();
            getCaseListForServiceRequest.setCommunityId(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId() != null ? getCaseListForServiceWithGlobalFiltersRequest.getCommunityId() : null);
            getCaseListForServiceRequest.setLanguageId(getCaseListForServiceWithGlobalFiltersRequest.getLanguageId() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLanguageId() : null);
            getCaseListForServiceRequest.setSelectedLanguage(getCaseListForServiceWithGlobalFiltersRequest.getSelectedLanguage() != null ? getCaseListForServiceWithGlobalFiltersRequest.getSelectedLanguage() : null);
            getCaseListForServiceRequest.setUserId(getCaseListForServiceWithGlobalFiltersRequest.getUserId() != null ? getCaseListForServiceWithGlobalFiltersRequest.getUserId() : null);
            getCaseListForServiceRequest.setSocialUID(getCaseListForServiceWithGlobalFiltersRequest.getSocialUID() != null ? getCaseListForServiceWithGlobalFiltersRequest.getSocialUID() : null);
            getCaseListForServiceRequest.setFilterList(getCaseListForServiceWithGlobalFiltersRequest.getFilterList() != null ? getCaseListForServiceWithGlobalFiltersRequest.getFilterList() : null);
            getCaseListForServiceRequest.setLocationWiseFilterList(getCaseListForServiceWithGlobalFiltersRequest.getLocationWiseFilterList() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLocationWiseFilterList() : null);
            getCaseListForServiceRequest.setLocationFlag(getCaseListForServiceWithGlobalFiltersRequest.getLocationFlag() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLocationFlag() : false);
            getCaseListForServiceRequest.setNetworkFlag(getCaseListForServiceWithGlobalFiltersRequest.getNetworkFlag() != null ? getCaseListForServiceWithGlobalFiltersRequest.getNetworkFlag() : false);
            getCaseListForServiceRequest.setCommunityService(getCaseListForServiceWithGlobalFiltersRequest.getCommunityService() != null ? getCaseListForServiceWithGlobalFiltersRequest.getCommunityService() : false);
            getCaseListForServiceRequest.setLoadAllData(getCaseListForServiceWithGlobalFiltersRequest.getLoadAllData() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLoadAllData() : false);
            getCaseListForServiceRequest.setCaseStatus(getCaseListForServiceWithGlobalFiltersRequest.getCaseStatus() != null ? getCaseListForServiceWithGlobalFiltersRequest.getCaseStatus() : null);
            getCaseListForServiceRequest.setLimitDataFlag(getCaseListForServiceWithGlobalFiltersRequest.getLimitDataFlag() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLimitDataFlag() : false);
            getCaseListForServiceRequest.setLimitFrom(getCaseListForServiceWithGlobalFiltersRequest.getLimitFrom() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLimitFrom() : null);
            getCaseListForServiceRequest.setLimitTo(getCaseListForServiceWithGlobalFiltersRequest.getLimitTo() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLimitTo() : null);
            getCaseListForServiceRequest.setCaseStatusList(getCaseListForServiceWithGlobalFiltersRequest.getCaseStatusList() != null ? getCaseListForServiceWithGlobalFiltersRequest.getCaseStatusList() : null);
            getCaseListForServiceRequest.setSearchCaseId(getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseId());
            getCaseListForServiceRequest.setSearchUserId(getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId());
            getCaseListForServiceRequest.setSearchCaseName(getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseName());
            getCaseListForServiceRequest.setSearchServiceId(getCaseListForServiceWithGlobalFiltersRequest.getSearchServiceId());
            getCaseListForServiceRequest.setGlobalFilters(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters());
            if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter() != null && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().getService() != null && !getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().getService().isEmpty())
                getCaseListForServiceRequest.setDataSourceFilter(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter());

            Set<Long> existingFilteredUser = new HashSet<>();
            if(getCaseListForServiceWithGlobalFiltersRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId(),getCaseListForServiceWithGlobalFiltersRequest.getRoleId()) && getCaseListForServiceWithGlobalFiltersRequest.getIsDefaultFilters()) {
                GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getCaseListForServiceWithGlobalFiltersRequest.getRoleId(),getCaseListForServiceWithGlobalFiltersRequest.getCommunityId());
                levelBased = globalFilters.getLevelBased();
                FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
                JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
                if(globalFilters.getLevelBased()) {
                    getCaseListForServiceRequest.setCaseStatusList(globalFilters.getCaseStatusFiltersforadmins() );
                }
                if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
                    filterCriteriaBasedOnLocations= caseSetServiceUtil.setLocationBasedData(geoLocationFilterData,getCaseListForServiceWithGlobalFiltersRequest.getCommunityId());
                    if(filterCriteriaBasedOnLocations != null) {
                        globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
                    }
                    else {
                        globalFilters.setLocationFilters(null);
                    }
                }

                if(globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData()))
                {
                    globalFilters.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
                }
                getCaseListForServiceWithGlobalFiltersRequest.setGlobalFilters(globalFilters);
                logger.info("Location Filter {} ",globalFilters.getLocationFilters());
                getCaseListForServiceRequest.setGlobalFilters(globalFilters);

            }


            if(getCaseListForServiceWithGlobalFiltersRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId(),getCaseListForServiceWithGlobalFiltersRequest.getRoleId()) && !getCaseListForServiceWithGlobalFiltersRequest.getIsDefaultFilters()) {
                GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getCaseListForServiceWithGlobalFiltersRequest.getRoleId(),getCaseListForServiceWithGlobalFiltersRequest.getCommunityId());
                levelBased = globalFilters.getLevelBased();
                GlobalFilters aggregatedGlobalFilter = globalFiltersAggregation(globalFilters,getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters());
                boolean condition = getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters()!=null && Objects.isNull(getCaseListForServiceWithGlobalFiltersRequest.
                        getGlobalFilters().getUserRegistrationFilterData()) && globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData());
			/*FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
			JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
			if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
				filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData);
				if(filterCriteriaBasedOnLocations != null) {
					aggregatedGlobalFilter.setLocationFilters(filterCriteriaBasedOnLocations);
				}
				else {
					aggregatedGlobalFilter.setLocationFilters(null);
				}
			}*/
                if(condition) {

                    Query query = new Query();
                    //getPDFDataByCommunityIdRequest.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());

                    if (caseSetServiceUtil.nullCheckUserRegistrationQuestions(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData())) {
                        caseSetServiceUtil.createCriteria(globalFilters.getUserRegistrationFilterData().getUserRegQuestionOptionData(),query);
                        query.addCriteria(
                                Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()));
                        query.fields().include("userId");
                        existingFilteredUser = mongoTemplate.find(query,
                                UserAggregatedData.class).stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet());
                    }

                }
                getCaseListForServiceWithGlobalFiltersRequest.setGlobalFilters(aggregatedGlobalFilter);
                getCaseListForServiceRequest.setGlobalFilters(aggregatedGlobalFilter);

            }

            if(getCaseListForServiceWithGlobalFiltersRequest.getDashboardV2())
            {
                StopWatch newCodestopWatch = new StopWatch();
                newCodestopWatch.start();
                GetCaseListForInboxResponse response = new GetCaseListForInboxResponse();
                Query query= new Query();
                Set<Long> userIds = new HashSet<>();

                if ( getCaseListForServiceWithGlobalFiltersRequest != null &&  null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() && caseSetServiceUtil.nullCheckUserRegistrationQuestions(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData())) {
                    //createUserCriteria(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData().getUserRegQuestionOptionData(),query);
                    caseSetServiceUtil.createCriteria(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData().getUserRegQuestionOptionData(),query);
                    query.addCriteria(
                            Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()));
                    if(existingFilteredUser!=null && !existingFilteredUser.isEmpty())
                    {
                        query.addCriteria(
                                Criteria.where("userId").in(existingFilteredUser));

                    }
                    query.fields().include("userId");
                    userIds = mongoTemplate.find(query,
                            UserAggregatedData.class).stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet());

                }
                Query aggregatedQuery = new Query();
                Criteria overAllCriteria = new Criteria();
                List<Criteria> criteriaList = new ArrayList<>();

                if(null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() && !ObjectUtils.isEmpty(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters()))
                {
                    caseSetServiceUtil.criteriawithFilters(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters(), userIds, criteriaList,getCaseListForServiceWithGlobalFiltersRequest.getCommunityId());
                }
                boolean serviceCheck = Boolean.TRUE;
                if (null != getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId()) {
                    Criteria userIdCriteria = Criteria.where("userId").is(getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId());
                    //overAllCriteria = overAllCriteria.andOperator(userIdCriteria);
                    criteriaList.add(userIdCriteria);
                }
                if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter() && null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().getService()) {
                    if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().getService().size()>0) {
                        Criteria dataSourceCriteria = Criteria.where("dataSourceId").in(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().getService());
                        //overAllCriteria = overAllCriteria.andOperator(userIdCriteria);
                        criteriaList.add(dataSourceCriteria);
                    }else {
                        List<MasterSource> masterSourceList = masterSourceRepository.findByCommunityIdAndMasterSourceAndIsActiveTrue(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId(),"Service");
                        List<String> dataSourceIds = new ArrayList<>();
                        for(MasterSource masterSource : masterSourceList) {
                            dataSourceIds.add(masterSource.getId());
                        }
                        getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().setService(dataSourceIds);
                        Criteria dataSourceCriteria = Criteria.where("dataSourceId").in(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().getService());
                        //overAllCriteria = overAllCriteria.andOperator(userIdCriteria);
                        criteriaList.add(dataSourceCriteria);
                    }

                }
                if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getAssistedModelFlag()) {
                    if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getAssistedModelFlag()) {
                        Criteria assistedModelCriteria = Criteria.where("healthWorkerId").ne(null);
                        //overAllCriteria = overAllCriteria.andOperator(userIdCriteria);
                        criteriaList.add(assistedModelCriteria);
                    }else {
                        Criteria assistedModelCriteria = Criteria.where("healthWorkerId").is(null);
                        //overAllCriteria = overAllCriteria.andOperator(userIdCriteria);
                        criteriaList.add(assistedModelCriteria);
                    }
                    if (getCaseListForServiceWithGlobalFiltersRequest.getCommunityId() != null && getCaseListForServiceWithGlobalFiltersRequest.getCommunityId().equalsIgnoreCase("fee5c0c217af285485abb2e583cb806c")) {
                        if (feedbackType == null || feedbackType.equals("Complaint")) {
                            Criteria complaintCriteria = new Criteria().orOperator(
                                    Criteria.where("feedbackType").is("Complaint"),
                                    Criteria.where("feedbackType").is(null),
                                    Criteria.where("feedbackType").exists(false)
                            );

                            criteriaList.add(complaintCriteria);
                        } else if (feedbackType.equals("Compliment")) {
                            Criteria complimentCriteria = Criteria.where("feedbackType").is("Compliment");
                            criteriaList.add(complimentCriteria);
                        }
                    }
                }
                else if (null != getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseId()) {
                    Criteria caseIdCriteria = Criteria.where("_id").is(getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseId());
                    //overAllCriteria = overAllCriteria.andOperator(caseIdCriteria);
                    criteriaList.add(caseIdCriteria);
                    //	aggregatedQuery.addCriteria(Criteria.where("_id").is(getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId()));
                }
                else if (null != getCaseListForServiceWithGlobalFiltersRequest.getSearchServiceId()) {
                    Criteria serviceNameCriteria =Criteria.where("serviceId").is(getCaseListForServiceWithGlobalFiltersRequest.getSearchServiceId());
                    criteriaList.add(serviceNameCriteria);
                    //overAllCriteria = overAllCriteria.andOperator(serviceNameCriteria);
                    serviceCheck = Boolean.FALSE;
                }
                else if (getCaseListForServiceRequest.getUserId() != null) {
                    Criteria userIdCriteria =Criteria.where("userId").is(getCaseListForServiceRequest.getUserId());
                    criteriaList.add(userIdCriteria);
                    //	overAllCriteria = overAllCriteria.andOperator(userIdCriteria);
                }
                else if (getCaseListForServiceRequest.getSocialUID() != null) {
                    Criteria socialUIDCriteria =Criteria.where("socialUID").is(getCaseListForServiceRequest.getSocialUID());
                    criteriaList.add(socialUIDCriteria);
                    //overAllCriteria = overAllCriteria.andOperator(socialUIDCriteria);
                }

                if (levelBased) {
                    Criteria escalatedCriteria = new Criteria().orOperator(
                            Criteria.where("caseStatus.escalateTo").is(getCaseListForServiceWithGlobalFiltersRequest.getRoleId()),
                            Criteria.where("caseStatus.caseResponderRoleId").is(getCaseListForServiceWithGlobalFiltersRequest.getRoleId())
                    );
                    criteriaList.add(escalatedCriteria);
                }


                if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null
                        && null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter()
                        && null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getQuestionIds()
                        &&!getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getQuestionIds().isEmpty()
                        && null!= getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getOptionSelected()
                        && !getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getOptionSelected().isEmpty()) {
//					List<Criteria> mainCriteria = new ArrayList<>();
//					for(ServiceInfoFilter filter : getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters()
//							.getServiceFilters())
//					{
//						mainCriteria.add(Criteria.where("questionResponse")
//								.elemMatch(Criteria.where("_id").in(filter.getQuestionId())
//										.and("response.value").in(filter.getOptionSelected())));
//					}
//
//
//					Criteria questionFilter = new Criteria();
//					questionFilter.orOperator(mainCriteria.toArray(new Criteria[mainCriteria.size()]));
                    //overAllCriteria = overAllCriteria.andOperator(caseIdCriteria);
                    Criteria questionFilter = Criteria.where("questionResponse").elemMatch(Criteria.where("_id")
                            .in(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getQuestionIds())
                            .and("response.value").in(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getOptionSelected()));
                    criteriaList.add(questionFilter);
                    //	aggregatedQuery.addCriteria(Criteria.where("_id").is(getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId()));
                }

                List<MasterService> masterServiceList = new ArrayList<>();
                if (!getCaseListForServiceRequest.getCommunityService()) {
                    Query masterServiceQuery = new Query(Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()))
                            .addCriteria(Criteria.where("languageId").is(getCaseListForServiceRequest.getSelectedLanguage() != null
                                    ? getCaseListForServiceRequest.getSelectedLanguage()
                                    : 1))
                            .addCriteria(new Criteria().orOperator(Criteria.where("communityService").is(null),
                                    Criteria.where("communityService").is(false)));
                    masterServiceList = mongoTemplate.find(masterServiceQuery,MasterService.class);

                } else {
                    Query masterServiceQuery = new Query(Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()))
                            .addCriteria(Criteria.where("languageId").is(getCaseListForServiceRequest.getSelectedLanguage() != null
                                    ? getCaseListForServiceRequest.getSelectedLanguage()
                                    : 1)).addCriteria(Criteria.where("communityService").is(true));
                    masterServiceList = mongoTemplate.find(masterServiceQuery,MasterService.class);
                }

                Map<Long, String> serviceNameMapping = new HashMap<Long, String>();

                List<Long> serviceIdsList = new ArrayList<>();
                masterServiceList.stream().forEach(masterService ->{ serviceNameMapping.put(masterService.getServiceId(), masterService.getName());
                    serviceIdsList.add(masterService.getServiceId());});

                if(getCaseListForServiceRequest.getGlobalFilters() != null && getCaseListForServiceRequest.getGlobalFilters().getServiceIds() != null && getCaseListForServiceRequest.getGlobalFilters().getServiceIds().size()>0) {
                    serviceIdsList.retainAll(getCaseListForServiceRequest.getGlobalFilters().getServiceIds());
                }


                if(serviceCheck== true && null!= serviceIdsList && !serviceIdsList.isEmpty())
                {
                    Criteria serviceIdCriteria =Criteria.where("serviceId").in(serviceIdsList);
                    criteriaList.add(serviceIdCriteria);
                }

                if (getCaseListForServiceWithGlobalFiltersRequest.getCaseIdStatusFlag()) {
                    Criteria draftCriteria = Criteria.where("caseIdStatus").ne("Draft");
                    criteriaList.add(draftCriteria);
                }
                if (getCaseListForServiceWithGlobalFiltersRequest.getRoleFilterId() != null) {
                    Criteria roleCriteria = Criteria.where("caseStatus.caseResponderRoleId").is(getCaseListForServiceWithGlobalFiltersRequest.getRoleFilterId())
                            .and("caseStatus.status").is(getCaseListForServiceWithGlobalFiltersRequest.getCaseStatus());
                    criteriaList.add(roleCriteria);
                }


                Criteria countStatusCriteria = new Criteria();
                if (!criteriaList.isEmpty()) {
                    countStatusCriteria.andOperator(criteriaList.toArray(new Criteria[criteriaList.size()]));
                }

                if(!getCaseListForServiceRequest.getLoadAllData() && getCaseListForServiceRequest.getCaseStatusList() != null && getCaseListForServiceRequest.getCaseStatusList().size()>0) {
                    Map<String, Integer> caseStatusCount = new HashMap<>();
                    List<String> masterCaseStatusList = getCaseListForServiceRequest.getCaseStatusList();
                    for(String caseStatus : masterCaseStatusList) {
                        //Criteria caseStatusCriteria = Criteria.where("caseStatus.status").is(caseStatus);
                        Criteria caseStatusCriteria = new Criteria();

                        caseStatusCriteria.and("caseStatus.status").is(caseStatus);
                        if(null != countStatusCriteria)
                        {
                            caseStatusCriteria = new Criteria().andOperator(countStatusCriteria, caseStatusCriteria);
                        }
                        else {
                            caseStatusCriteria = countStatusCriteria;
                        }
                        Query caseCountQuery = new Query();
                        caseCountQuery.addCriteria(caseStatusCriteria);

                        caseCountQuery.addCriteria(Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()))
                                .addCriteria(Criteria.where("isActive").is(true));

                        caseStatusCount.put(caseStatus,(int)(long)mongoTemplate.count(caseCountQuery,CaseSetForService.class));
                    }
                    response.setCaseStatusCount(caseStatusCount);
                }


                if(null != getCaseListForServiceRequest.getCaseStatus()){
                    Criteria actualCaseListCriteria =Criteria.where("caseStatus.status").is(getCaseListForServiceRequest.getCaseStatus());
                    criteriaList.add(actualCaseListCriteria);
                    //overAllCriteria = overAllCriteria.andOperator(actualCaseListCriteria);
                    if (!criteriaList.isEmpty()) {
                        overAllCriteria.andOperator(criteriaList.toArray(new Criteria[criteriaList.size()]));
                    }
                    aggregatedQuery.addCriteria(overAllCriteria);
                }
                if(getCaseListForServiceRequest.getLimitDataFlag())
                    aggregatedQuery.limit(getCaseListForServiceRequest.getLimitTo()-getCaseListForServiceRequest.getLimitFrom()).skip(getCaseListForServiceRequest.getLimitFrom());
                aggregatedQuery.with(Sort.by(Sort.Direction.DESC, "createdDate"));
                aggregatedQuery.addCriteria(Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()))
                        .addCriteria(Criteria.where("isActive").is(true));



                List<CaseSetForService> filteredCaseList = mongoTemplate.find(aggregatedQuery,CaseSetForService.class);
                logger.info ("filteredcaseList {}---",filteredCaseList);
                Map<String, List<CaseListDetailsForService>> caseStatusMap = new HashMap<String, List<CaseListDetailsForService>>();
                List<CaseListDetailsForService> caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();
                Map<Long, Map<String, List<CaseListDetailsForService>>> serviceCaseMap = new HashMap<Long, Map<String, List<CaseListDetailsForService>>>();
                Set<Long> caseUsers = new HashSet<>();
                filteredCaseList.stream().forEach(i ->{caseUsers.add(i.getUserId());});
                logger.info ("caseUsers {}---",caseUsers);


                Map<Long, User> userDetails = new HashMap<>();
                Query userQuery = new Query(Criteria.where("_id").in(caseUsers));
                List<User> retrievedUserList = mongoTemplate.find(userQuery,User.class);
                logger.info ("retrievedUserList {}---",retrievedUserList);

                retrievedUserList.stream().forEach(user ->userDetails.put(user.getId(),user));

                Map<Long, UserRegistrationInfo> userRegDetails = new HashMap<>();
                Query userRegQuery = new Query(Criteria.where("userId").in(caseUsers));
                List<UserRegistrationInfo> retrievedUserRegList = mongoTemplate.find(userRegQuery,UserRegistrationInfo.class);
                retrievedUserRegList.stream().forEach(userReg ->userRegDetails.put(userReg.getId(),userReg));

                for (CaseSetForService caseSet : filteredCaseList) {


                    if (serviceCaseMap.containsKey(caseSet.getServiceId()))
                        caseStatusMap = serviceCaseMap.get(caseSet.getServiceId());
                    else
                        caseStatusMap = new HashMap<String, List<CaseListDetailsForService>>();

                    if (caseStatusMap.containsKey(caseSet.getCaseStatus().getStatus()))

                        caseListDetailsForServiceList = caseStatusMap.get(caseSet.getCaseStatus().getStatus());
                    else
                        caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();


                    if(getCaseListForServiceRequest.getCaseStatus() != null) {
                        CaseListDetailsForService caseListDetailsForService = new CaseListDetailsForService();
                        caseListDetailsForService.setCaseId(caseSet.getId());
                        caseListDetailsForService.setCreatedDate(caseSet.getCaseStatus().getCreatedDate());
                        caseListDetailsForService.setUserId(caseSet.getUserId());
                        caseListDetailsForService.setServiceId(caseSet.getServiceId());
                        caseListDetailsForService.setCaseResponderEmail(null !=caseSet.getCaseStatus().getCaseResponderEmail() ?
                                caseSet.getCaseStatus().getCaseResponderEmail():null);
                        // caseListDetailsForService.setServiceName(caseSet.getServiceName());
                        // Pattern.compile("-").splitAsStream("004-034556").collect(Collectors.toList())
                        caseListDetailsForService.setServiceName(serviceNameMapping.get(caseSet.getServiceId()));

                        //To be optimize the Multiple MongoDB Query

                        //User user = userRepository.findByIdAndCommunityId(caseSet.getUserId(), caseSet.getCommunityId());
                        User user = userDetails.get(caseSet.getUserId());
                        logger.info ("user {} ---",user);
                        //UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByCommunityIdAndUserId(caseSet.getCommunityId(), caseSet.getUserId());
                        UserRegistrationInfo userRegistrationInfo = userRegDetails.get(caseSet.getUserId());


                        if (user != null && user.getCommunicationDetails() != null
                                && user.getCommunicationDetails().getFcmId() != null)
                            caseListDetailsForService.setFcmId(user.getCommunicationDetails().getFcmId());
                        else
                            caseListDetailsForService.setFcmId(null);

                        if (user != null && user.getProfile() != null && user.getProfile().getNickName() != null)
                            caseListDetailsForService.setUserName(user.getProfile().getNickName());
                        else {
                            caseListDetailsForService.setUserName(
                                    (user != null && user.getProfile() != null && user.getProfile().getFirstName() != null)
                                            ? user.getProfile().getFirstName()
                                            : "");
                        }
                        // Channel specific details

                        //To be optimize the Multiple MongoDB Query

                        if (caseSet.getCommunicationDetails() != null
                                && caseSet.getCommunicationDetails().getChannel() != null) {
                            MasterChannelType masterChannelType = masterChannelTypeRepository
                                    .findByChannelShortName(caseSet.getCommunicationDetails().getChannel());
                            caseListDetailsForService
                                    .setChannel(masterChannelType != null ? masterChannelType.getChannelName() : null);
                        }
                        if (caseSet.getCommunicationDetails() != null && caseSet.getCommunicationDetails().getChannel() != null
                                && caseListDetailsForService.getChannel() == null) {
                            MasterChannelType masterChannelType = masterChannelTypeRepository
                                    .findByChannelNameIgnoreCase(caseSet.getCommunicationDetails().getChannel());
                            caseListDetailsForService
                                    .setChannel(masterChannelType != null ? masterChannelType.getChannelName() : null);
                        }

                        if (caseSet.getCommunicationDetails() != null
                                && caseSet.getCommunicationDetails().getSnatchbotUserId() != null)
                            caseListDetailsForService.setSnatchbotuser(caseSet.getCommunicationDetails().getSnatchbotUserId());
                        else
                            caseListDetailsForService.setSnatchbotuser(null);

                        if (caseSet.getUserDetails() != null && caseSet.getUserDetails().getLocation() != null)
                            caseListDetailsForService.setCoordinates(caseSet.getUserDetails().getLocation().getCoordinates());
                        caseListDetailsForService.setCaseReadByAdmin(caseSet.getCaseReadByAdmin());
                        caseListDetailsForService.setLanguageId(caseSet.getLanguageId());
                        caseListDetailsForService.setNearmeCaseIdDetails(
                                caseSet.getNearmeCaseIdDetails() != null ? caseSet.getNearmeCaseIdDetails() : null);
                        caseListDetailsForService
                                .setNearmeDetails(caseSet.getNearmeDetails() != null ? caseSet.getNearmeDetails() : null);
                        caseListDetailsForService
                                .setHealthWorkerId(caseSet.getHealthWorkerId() != null ? caseSet.getHealthWorkerId() : null);
                        caseListDetailsForService.setHealthWorkerUsername(
                                caseSet.getHealthWorkerUsername() != null ? caseSet.getHealthWorkerUsername() : null);
                        caseListDetailsForService.setIsRead(Objects.nonNull(caseSet.getIsRead()) ? caseSet.getIsRead():Boolean.FALSE);
                        caseListDetailsForService.setRegistrationInfoList((userRegistrationInfo != null && userRegistrationInfo.getRegistrationInfoList() != null)  ? userRegistrationInfo.getRegistrationInfoList() : null);
                        caseListDetailsForService.setPostValidateStatus(caseSet.getPostValidateStatus());
                        caseListDetailsForService.setFeedbackType(caseSet.getFeedbackType());
                        caseListDetailsForServiceList.add(caseListDetailsForService);
                    }
                    else {
                        caseListDetailsForServiceList.add(new CaseListDetailsForService());
                    }

                    caseStatusMap.put(caseSet.getCaseStatus().getStatus(), caseListDetailsForServiceList);

                    serviceCaseMap.put(caseSet.getServiceId(), caseStatusMap);


                }

                // keeping default service name
                Map<String, Map<String, List<CaseListDetailsForService>>> responseCaseMap = new HashMap<String, Map<String, List<CaseListDetailsForService>>>();

                for (Map.Entry<Long, Map<String, List<CaseListDetailsForService>>> serviceMap : serviceCaseMap.entrySet()) {
                    if (serviceNameMapping.containsKey(serviceMap.getKey()))
                        responseCaseMap.put(serviceNameMapping.get(serviceMap.getKey()), serviceMap.getValue());
                }
                newCodestopWatch.stop();
                logger.error("Total Time Taken with New Code  " + newCodestopWatch.getTotalTimeMillis());
                response.setServiceCaseList(responseCaseMap);
                return response;
            }
            else {

                List<MasterService> masterServiceList = new ArrayList<>();

                if (!getCaseListForServiceRequest.getCommunityService()) {
                    masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageId(
                            getCaseListForServiceRequest.getCommunityId(),
                            getCaseListForServiceRequest.getSelectedLanguage() != null
                                    ? getCaseListForServiceRequest.getSelectedLanguage()
                                    : 1);
                    masterServiceList = masterServiceList.stream()
                            .filter(p -> !p.getCommunityService() || Objects.isNull(p.getCommunityService()))
                            .collect(Collectors.toList());

                } else {
                    masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndCommunityService(
                            getCaseListForServiceRequest.getCommunityId(),
                            getCaseListForServiceRequest.getSelectedLanguage() != null
                                    ? getCaseListForServiceRequest.getSelectedLanguage()
                                    : 1,
                            Boolean.TRUE);
                }

                Map<Long, String> serviceNameMapping = new HashMap<Long, String>();

                List<Long> serviceIdsList = new ArrayList<>();

                for (MasterService masterService : masterServiceList) {
                    serviceNameMapping.put(masterService.getServiceId(), masterService.getName());
                    serviceIdsList.add(masterService.getServiceId());
                }


                if (null != getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId()) {

                    if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null
                            && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
                        caseSetList = caseSetServiceRepository
                                .findByCommunityIdAndUserIdAndServiceIdInAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
                                        getCaseListForServiceRequest.getCommunityId(),getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId(),serviceIdsList,
                                        getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()
                                                .getFrom(),
                                        getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()
                                                .getTo());
                    } else {

                        caseSetList = caseSetServiceRepository
                                .findByCommunityIdAndServiceIdInAndUserIdAndIsActiveIsTrueOrderByCreatedDateDesc(
                                        getCaseListForServiceRequest.getCommunityId(),serviceIdsList, getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId());
                    }
                }

                else if (null != getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseId()) {
                    if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null
                            && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
                        caseSetList = caseSetServiceRepository.findByIdAndServiceIdInAndCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
                                getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseId(),serviceIdsList,
                                getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()
                                        .getFrom(),getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()
                                        .getTo());
                    }
                    else {
                        caseSetList = caseSetServiceRepository.findByIdAndServiceIdInAndCommunityIdAndIsActiveIsTrueOrderByCreatedDateDesc(
                                getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseId(),serviceIdsList,
                                getCaseListForServiceRequest.getCommunityId());
                    }
                }
                else if (null != getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseName()) {
                    if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null
                            && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
                        caseSetList = caseSetServiceRepository.findByCommunityIdAndServiceIdInAndCreatedDateBetweenAndServiceNameRegexIgnoreCaseAndIsActiveIsTrueOrderByCreatedDateDesc(
                                getCaseListForServiceRequest.getCommunityId(),serviceIdsList, getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()
                                        .getFrom(),getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()
                                        .getTo(), getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseName());
                    }
                    else {
                        caseSetList = caseSetServiceRepository.findByCommunityIdAndServiceIdInAndServiceNameRegexIgnoreCaseAndIsActiveIsTrueOrderByCreatedDateDesc(
                                getCaseListForServiceRequest.getCommunityId(),serviceIdsList,getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseName());
                    }
                }
                else if (getCaseListForServiceRequest.getLanguageId() == null) {
                    if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
                        caseSetList = caseSetServiceRepository
                                .findByCommunityIdAndServiceIdInAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(getCaseListForServiceRequest.getCommunityId(),serviceIdsList,getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(),getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());

                    }
                    else {
                        caseSetList = caseSetServiceRepository
                                .findByCommunityIdAndServiceIdInAndIsActiveIsTrueOrderByCreatedDateDesc(getCaseListForServiceRequest.getCommunityId(),serviceIdsList);
                    }
                }
                else if (getCaseListForServiceRequest.getUserId() != null) {

                    if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null){
                        caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndServiceIdInAndUserIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
                                getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(),serviceIdsList,
                                getCaseListForServiceRequest.getUserId(),getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(),getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());
                    }
                    else {

                        caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndServiceIdInAndUserIdAndIsActiveIsTrueOrderByCreatedDateDesc(
                                getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(),serviceIdsList,
                                getCaseListForServiceRequest.getUserId());
                    }
                }
                else if (getCaseListForServiceRequest.getSocialUID() != null) {
                    if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
                        caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndServiceIdInAndSocialUIDAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
                                getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(),serviceIdsList,
                                getCaseListForServiceRequest.getSocialUID(),getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(),getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());
                    }
                    else {
                        caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndServiceIdInAndSocialUIDAndIsActiveIsTrueOrderByCreatedDateDesc(
                                getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(),serviceIdsList,
                                getCaseListForServiceRequest.getSocialUID());
                    }
                }
                else {
                    if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {

                        caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndServiceIdInAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
                                getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(),serviceIdsList,getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(),getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());

                    }
                    else {
                        caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndServiceIdInAndIsActiveIsTrueOrderByCreatedDateDesc(
                                getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(),serviceIdsList);
                    }
                }
                stopWatch.stop();
                logger.error("Query Time taken " + stopWatch.getTotalTimeMillis());


                // global filters addition

                stopWatch.start();
                List<CaseSetForService> caseSetListForCount = new ArrayList<CaseSetForService>();
                if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null) {
                    caseSetList = caseSetServiceUtil.getCaseListAfterGlobalFilters(caseSetList,getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters(),getCaseListForServiceWithGlobalFiltersRequest.getCommunityId());
                    caseSetListForCount = caseSetList.subList(0, caseSetList.size());
                }


                List<CaseSetForService> tempListForCount = caseSetList;
                if(getCaseListForServiceRequest.getCaseStatus() != null) {
                    if(!getCaseListForServiceRequest.getLimitDataFlag()) {
                        caseSetList = caseSetList.stream()
                                .filter(caseData->caseData.getCaseStatus().getStatus().equalsIgnoreCase(getCaseListForServiceRequest.getCaseStatus()))
                                .collect( Collectors.toList());
                    }
                    else {
                        caseSetList = caseSetList.stream()
                                .filter(caseData -> caseData.getCaseStatus() != null && caseData.getCaseStatus().getStatus() != null)
                                .filter(caseData-> caseData.getCaseStatus().getStatus().equalsIgnoreCase(getCaseListForServiceRequest.getCaseStatus()))
                                .collect(Collectors.toList());
                        if(caseSetList != null && caseSetList.size()>0) {
                            if(getCaseListForServiceRequest.getLimitTo()>caseSetList.size())
                                caseSetList = caseSetList.subList(getCaseListForServiceRequest.getLimitFrom(), getCaseListForServiceRequest.getLimitTo()-(getCaseListForServiceRequest.getLimitTo()-caseSetList.size()));
                            else
                                caseSetList = caseSetList.subList(getCaseListForServiceRequest.getLimitFrom(),getCaseListForServiceRequest.getLimitTo());
                        }
                    }

                }


                // Filter cases list based on location Criteria


			/*FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
			if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getGeoLocationFilter() != null) {
				JSONArray geoLocationFilterData = getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getGeoLocationFilter();
				if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
					filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData);
					if(filterCriteriaBasedOnLocations != null) {
						getCaseListForServiceRequest.setLocationWiseFilterList(filterCriteriaBasedOnLocations);
					}
					else {
						getCaseListForServiceRequest.setLocationWiseFilterList(null);
					}
				}
			}*/

                if (getCaseListForServiceRequest.getLocationWiseFilterList() != null)
                    caseSetList = caseSetServiceUtil.filteredCaseSetListByLocations(getCaseListForServiceRequest.getCommunityId(),
                            getCaseListForServiceRequest.getLocationWiseFilterList(), caseSetList);

                // Filter cases list based on registration Criteria
                if (getCaseListForServiceRequest.getFilterList() != null)
                    caseSetList = caseSetServiceUtil.filteredCaseSetList(getCaseListForServiceRequest, caseSetList);

                // Myrights specific development on location based cases

                // if (getCaseListForServiceRequest.getLocationFlag())
                // caseSetList =
                // filteredCaseSetListBasedOnLocationFlag(getCaseListForServiceRequest,
                // caseSetList);
                if (getCaseListForServiceRequest.getNetworkFlag())
                    caseSetList = caseSetServiceUtil.filteredCaseSetListBasedOnNetworkFlag(getCaseListForServiceRequest, caseSetList);


                // Seperate cases based on the case status


                if (Objects.nonNull(caseSetList))
                    return caseSetServiceUtil.sortingCasesBasedOnStatus(caseSetList, getCaseListForServiceRequest,caseSetListForCount,tempListForCount,serviceNameMapping);
                else
                    throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
            }

        } catch (BaseException e) {
            logger.error(e);
            throw e;
        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }

    public GlobalFilters globalFiltersAggregation(GlobalFilters globalFiltersAssignedForRole, GlobalFilters selectedGlobalFilters) {
        GlobalFilters globalFilters = new GlobalFilters();
        try {
            if(selectedGlobalFilters != null && globalFiltersAssignedForRole != null) {
                if(selectedGlobalFilters.getDateFilter() != null)  {
                    globalFilters.setDateFilter(selectedGlobalFilters.getDateFilter());
                }
                else if(Objects.isNull(selectedGlobalFilters.getDateFilter())) {
                    globalFilters.setDateFilter(globalFiltersAssignedForRole.getDateFilter() != null ? globalFiltersAssignedForRole.getDateFilter() : null);
                }
                if(selectedGlobalFilters.getRegistrationInfoFilter() != null){
                    List<RegistrationInfoFilter> registrationInfoFilterList = getFilterRegistrationList(globalFiltersAssignedForRole,selectedGlobalFilters.getRegistrationInfoFilter());
                    globalFilters.setRegistrationInfoFilter(registrationInfoFilterList);
                }
                else if(Objects.isNull(selectedGlobalFilters.getRegistrationInfoFilter())) {
                    globalFilters.setRegistrationInfoFilter(globalFiltersAssignedForRole.getRegistrationInfoFilter() != null ? globalFiltersAssignedForRole.getRegistrationInfoFilter() : null);
                }
                if(selectedGlobalFilters.getServiceFilters() != null){
                    globalFilters.setServiceFilters(selectedGlobalFilters.getServiceFilters());
                }
                else if(Objects.isNull(selectedGlobalFilters.getServiceFilters())) {
                    globalFilters.setServiceFilters(globalFiltersAssignedForRole.getServiceFilters() != null ? globalFiltersAssignedForRole.getServiceFilters() : null);
                }
                if(selectedGlobalFilters.getSurveyFilters() != null){
                    globalFilters.setSurveyFilters(selectedGlobalFilters.getSurveyFilters());
                }
                else if(Objects.isNull(selectedGlobalFilters.getSurveyFilters())) {
                    globalFilters.setSurveyFilters(globalFiltersAssignedForRole.getSurveyFilters() != null ? globalFiltersAssignedForRole.getSurveyFilters() : null);
                }
                if(selectedGlobalFilters.getCaseStatusFilter() != null){
                    globalFilters.setCaseStatusFilter(selectedGlobalFilters.getCaseStatusFilter());
                }
                else if(Objects.isNull(selectedGlobalFilters.getCaseStatusFilter())) {
                    globalFilters.setCaseStatusFilter(globalFiltersAssignedForRole.getCaseStatusFilter() != null ? globalFiltersAssignedForRole.getCaseStatusFilter() : null);
                }
                if(selectedGlobalFilters.getNearmeFilters() != null){
                    globalFilters.setNearmeFilters(selectedGlobalFilters.getNearmeFilters());
                }
                else if(Objects.isNull(selectedGlobalFilters.getNearmeFilters())) {
                    globalFilters.setNearmeFilters(globalFiltersAssignedForRole.getNearmeFilters() != null ? globalFiltersAssignedForRole.getNearmeFilters() : null);
                }
                if(selectedGlobalFilters.getLocationFilters() != null){
                    globalFilters.setLocationFilters(selectedGlobalFilters.getLocationFilters());
                }
                else if(Objects.isNull(selectedGlobalFilters.getLocationFilters())) {
                    globalFilters.setLocationFilters(globalFiltersAssignedForRole.getLocationFilters() != null ? globalFiltersAssignedForRole.getLocationFilters() : null);
                }
                globalFilters.setCommonQuestionFliter(selectedGlobalFilters.getCommonQuestionFliter());
                globalFilters.setServiceIds(selectedGlobalFilters.getServiceIds() != null ? selectedGlobalFilters.getServiceIds() : null);
                globalFilters.setSurveyIds(selectedGlobalFilters.getSurveyIds() != null ? selectedGlobalFilters.getSurveyIds() : null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return globalFilters;
    }

    private List<RegistrationInfoFilter> getFilterRegistrationList(GlobalFilters globalFiltersAssignedForRole,
                                                                   List<RegistrationInfoFilter> selectedRegistrationInfoFilter) {
        List<RegistrationInfoFilter> mainRegistrationInfoList = new ArrayList<>();
        Set<String> globalFiltersAssignedForRoleQuestionIdsData = new HashSet<>();
        Set<String> selectedRegistrationInfoFilterForRoleQuestionIdsData = new HashSet<>();
        Set<Long> globalFiltersAssignedForRoleQuestionIds = new HashSet<>();
        Set<Long> selectedRegistrationInfoFilterForRoleQuestionIds = new HashSet<>();
        try {
            if (globalFiltersAssignedForRole != null && globalFiltersAssignedForRole.getRegistrationInfoFilter() != null && selectedRegistrationInfoFilter != null) {

                for(RegistrationInfoFilter registrationData : globalFiltersAssignedForRole.getRegistrationInfoFilter()) {
                    globalFiltersAssignedForRoleQuestionIds.add(Long.valueOf(Integer.valueOf(registrationData.getQuestionId())));
                    globalFiltersAssignedForRoleQuestionIdsData.add(String.valueOf(Integer.valueOf(registrationData.getQuestionId())+"@#%"+registrationData.getOption()));
                }
                for(RegistrationInfoFilter selectedRegistrationInfoFilterData : selectedRegistrationInfoFilter) {
                    selectedRegistrationInfoFilterForRoleQuestionIds.add(Long.valueOf(Integer.valueOf(selectedRegistrationInfoFilterData.getQuestionId())));
                    selectedRegistrationInfoFilterForRoleQuestionIdsData.add(String.valueOf(Integer.valueOf(selectedRegistrationInfoFilterData.getQuestionId())+"@#%"+selectedRegistrationInfoFilterData.getOption()));
                }

                if(globalFiltersAssignedForRoleQuestionIds.containsAll(selectedRegistrationInfoFilterForRoleQuestionIds)) {
                    Set<String> getCommonData = getCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData,selectedRegistrationInfoFilterForRoleQuestionIdsData);
                    Set<String> getUnCommonData = getUnCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData,selectedRegistrationInfoFilterForRoleQuestionIdsData);
                    for (String commonElement : getCommonData) {
                        RegistrationInfoFilter registrationInfoFilterData = new RegistrationInfoFilter();
                        String[] elementArray = commonElement.split("@#%");
                        registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
                        registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
                        mainRegistrationInfoList.add(registrationInfoFilterData);
                    }
                    for (String unCommonElement : getUnCommonData) {
                        RegistrationInfoFilter registrationInfoFilterData = new RegistrationInfoFilter();
                        String[] elementArray = unCommonElement.split("@#%");
                        Boolean flagDataContains = checkData(selectedRegistrationInfoFilterForRoleQuestionIds,Integer.valueOf(String.valueOf(elementArray[0])));
                        if(!flagDataContains) {
                            registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
                            registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
                            mainRegistrationInfoList.add(registrationInfoFilterData);
                        }
                        if(selectedRegistrationInfoFilterForRoleQuestionIdsData.contains(unCommonElement)){
                            registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
                            registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
                            mainRegistrationInfoList.add(registrationInfoFilterData);
                        }

                    }
                }
                else{
                    Set<String> getCommonData = getCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData,selectedRegistrationInfoFilterForRoleQuestionIdsData);
                    Set<String> getUnCommonData = getUnCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData,selectedRegistrationInfoFilterForRoleQuestionIdsData);
                    for (String commonElement : getCommonData) {
                        RegistrationInfoFilter registrationInfoFilterData = new RegistrationInfoFilter();
                        String[] elementArray = commonElement.split("@#%");
                        registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
                        registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
                        mainRegistrationInfoList.add(registrationInfoFilterData);
                    }
                    for (String unCommonElement : getUnCommonData) {
                        RegistrationInfoFilter registrationInfoFilterData = new RegistrationInfoFilter();
                        String[] elementArray = unCommonElement.split("@#%");
                        registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
                        registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
                        mainRegistrationInfoList.add(registrationInfoFilterData);
                    }
                }
            }
            //System.out.println(mainRegistrationInfoList);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mainRegistrationInfoList;
    }

    private Set<String> getUnCommonDataSet(Set<String> globalFiltersAssignedForRoleQuestionIdsData,
                                           Set<String> selectedRegistrationInfoFilterForRoleQuestionIdsData) {
        Set<String> unCommonDataSet = new HashSet<>();
        try {
            for (String el: globalFiltersAssignedForRoleQuestionIdsData) {
                if (!selectedRegistrationInfoFilterForRoleQuestionIdsData.contains(el)) {
                    unCommonDataSet.add(el);
                }
            }
            for (String el: selectedRegistrationInfoFilterForRoleQuestionIdsData) {
                if (!globalFiltersAssignedForRoleQuestionIdsData.contains(el)) {
                    unCommonDataSet.add(el);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return unCommonDataSet;
    }

    private Set<String> getCommonDataSet(Set<String> globalFiltersAssignedForRoleQuestionIdsData,
                                         Set<String> selectedRegistrationInfoFilterForRoleQuestionIdsData) {
        Set<String> commonDataSet = new HashSet<>();
        try {

            for (String el: globalFiltersAssignedForRoleQuestionIdsData) {
                if (selectedRegistrationInfoFilterForRoleQuestionIdsData.contains(el)) {
                    commonDataSet.add(el);
                }
            }
            for (String el: selectedRegistrationInfoFilterForRoleQuestionIdsData) {
                if (globalFiltersAssignedForRoleQuestionIdsData.contains(el)) {
                    commonDataSet.add(el);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return commonDataSet;

    }

    private Boolean checkData(Set<Long> selectedRegistrationInfoFilterForRoleQuestionIds, Integer questionId) {
        Boolean flag = Boolean.FALSE;
        try {
            for(Long selectedQuestionId : selectedRegistrationInfoFilterForRoleQuestionIds) {
                if(Long.valueOf(String.valueOf(questionId)).equals(selectedQuestionId)){
                    flag = Boolean.TRUE;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return flag;
    }
}
