package com.dure.imonitor.cases.service.impl;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.TimeZone;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.UnwindOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.async.service.impl.CaseServiceAggeratedAsyncImpl;
import com.dure.imonitor.async.service.impl.CaseServiceAsyncImpl;
import com.dure.imonitor.async.service.impl.CaseSurveyAsyncImpl;
import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.async.service.impl.UserServiceAsyncImpl;
import com.dure.imonitor.cases.constants.CaseSetConstants;
import com.dure.imonitor.cases.dto.AnalyticCaseSetServiceDateWiseDTO;
import com.dure.imonitor.cases.dto.CaseSetForServiceDTO;
import com.dure.imonitor.cases.dto.ExcelDataFieldsDTO;
import com.dure.imonitor.cases.dto.PrepareCaseListDTO;
import com.dure.imonitor.cases.model.AICaseRaisedTransferDetails;
import com.dure.imonitor.cases.model.AnalyticCaseSetServiceDateWise;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CasesAggregatedData;
import com.dure.imonitor.cases.model.ChangeCaseStatusCommunityWise;
import com.dure.imonitor.cases.model.ChannelCount;
import com.dure.imonitor.cases.model.CommunityCaseStatus;
import com.dure.imonitor.cases.model.CommunityCaseSupport;
import com.dure.imonitor.cases.model.IndicatorQuestionLinking;
import com.dure.imonitor.cases.model.MasterIndicatorMapping;
import com.dure.imonitor.cases.model.MigratedCaseSetServiceDetails;
import com.dure.imonitor.cases.model.OverviewProgramDashboardData;
import com.dure.imonitor.cases.model.ResponderCaseIdLinking;
import com.dure.imonitor.cases.model.ServiceIndicatorData;
import com.dure.imonitor.cases.model.ServiceIndicatorQuestionData;
import com.dure.imonitor.cases.model.TempServiceIndicatorQuestionData;
import com.dure.imonitor.cases.pojo.AdminUserChat;
import com.dure.imonitor.cases.pojo.BulkCaseForServiceData;
import com.dure.imonitor.cases.pojo.CaseSetServiceCaseStatus;
import com.dure.imonitor.cases.pojo.CaseSetStatsForService;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.CaseSummary;
import com.dure.imonitor.cases.pojo.CasesQuestionDependentDetails;
import com.dure.imonitor.cases.pojo.CasesQuestionDetails;
import com.dure.imonitor.cases.pojo.CasesQuestionOption;
import com.dure.imonitor.cases.pojo.DependentQuestionData;
import com.dure.imonitor.cases.pojo.FacilityCasesData;
import com.dure.imonitor.cases.pojo.FormQuestionForFilter;
import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;
import com.dure.imonitor.cases.pojo.LocationDetailsData;
import com.dure.imonitor.cases.pojo.MasterServiceParentChildQuestionData;
import com.dure.imonitor.cases.pojo.QuestionIdOptionMapServiceWise;
import com.dure.imonitor.cases.pojo.QuestionIdOptionMapUserWise;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.QuestionResponseAnalysis;
import com.dure.imonitor.cases.pojo.Response;
import com.dure.imonitor.cases.pojo.ResponseExtension;
import com.dure.imonitor.cases.pojo.ServiceData;
import com.dure.imonitor.cases.pojo.ServiceParentChildQuestionData;
import com.dure.imonitor.cases.pojo.ServiceParentChildQuestions;
import com.dure.imonitor.cases.pojo.ServiceQuestionOptionResponseData;
import com.dure.imonitor.cases.pojo.ServiceQuestionResponseData;
import com.dure.imonitor.cases.pojo.TopTenUsersCasesRaiseData;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.cases.pojo.UserRegistrationQuestions;
import com.dure.imonitor.cases.repos.AICaseRaisedTransferDetailsRepository;
import com.dure.imonitor.cases.repos.AnalyticCaseSetServiceDateWiseRepository;
import com.dure.imonitor.cases.repos.AnalyticCaseSetServiceQuestionAnswersRepostiory;
import com.dure.imonitor.cases.repos.AnalyticCaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CasesAggregatedDataRepository;
import com.dure.imonitor.cases.repos.ChangeCaseStatusCommunityWiseRepository;
import com.dure.imonitor.cases.repos.CommunityCaseStatusRepository;
import com.dure.imonitor.cases.repos.IndicatorQuestionLinkingRepository;
import com.dure.imonitor.cases.repos.MasterIndicatorMappingRepository;
import com.dure.imonitor.cases.repos.MigratedCaseSetForServiceRepository;
import com.dure.imonitor.cases.repos.OverviewProgramDashboardDataRepository;
import com.dure.imonitor.cases.repos.ResponderCaseIdLinkingRepository;
import com.dure.imonitor.cases.repos.ServiceIndicatorDataRepository;
import com.dure.imonitor.cases.repos.UserServiceIndicatorRepository;
import com.dure.imonitor.cases.request.AddCaseForServiceRequest;
import com.dure.imonitor.cases.request.AddCaseStatusForCommunityRequest;
import com.dure.imonitor.cases.request.AddCommunityCaseSupportRequest;
import com.dure.imonitor.cases.request.AddUpdateIndicatorMappingRequest;
import com.dure.imonitor.cases.request.AddUpdateIndicatorQuestionMappingRequest;
import com.dure.imonitor.cases.request.AssignResponderToCaseIdRequest;
import com.dure.imonitor.cases.request.BulkCaseForServiceRequest;
import com.dure.imonitor.cases.request.CaseChatDataExcelRequest;
import com.dure.imonitor.cases.request.CasesAndUserResposeForMap;
import com.dure.imonitor.cases.request.ChangeCaseStatusForServiceRequest;
import com.dure.imonitor.cases.request.DataAggregationForCasesRequest;
import com.dure.imonitor.cases.request.DeleteCaseSetServiceRequest;
import com.dure.imonitor.cases.request.DownloadCasePdfReportByFacilityIdRequest;
import com.dure.imonitor.cases.request.DownloadExcelForBulkUploadRequest;
import com.dure.imonitor.cases.request.DownloadPdfReportByUserIdRequest;
import com.dure.imonitor.cases.request.DownloadPdfReportRequest;
import com.dure.imonitor.cases.request.DumpServiceIndicatorDataUsingCommunityIdRequest;
import com.dure.imonitor.cases.request.ExcelGenerationRequest;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnRegistration;
import com.dure.imonitor.cases.request.GetApplicantByServiceRequest;
import com.dure.imonitor.cases.request.GetCaseDatafromFirebaseRequest;
import com.dure.imonitor.cases.request.GetCaseDetailsForServiceRequest;
import com.dure.imonitor.cases.request.GetCaseListForDashboardRequest;
import com.dure.imonitor.cases.request.GetCaseListForServiceRequest;
import com.dure.imonitor.cases.request.GetCaseListForServiceWithGlobalFiltersRequest;
import com.dure.imonitor.cases.request.GetCaseMultimediaDetailsForService;
import com.dure.imonitor.cases.request.GetCaseStatusesForCommunityRequest;
import com.dure.imonitor.cases.request.GetCasesInfoByUserRegistrationRequest;
import com.dure.imonitor.cases.request.GetCasesInfoByUserRegistrationWithGlobalFiltersRequest;
import com.dure.imonitor.cases.request.GetCommunityCaseReportRequest;
import com.dure.imonitor.cases.request.GetDashboardChartInfoForServiceUsingCommunityIdRequest;
import com.dure.imonitor.cases.request.GetDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest;
import com.dure.imonitor.cases.request.GetDashboardStatsForServiceRequest;
import com.dure.imonitor.cases.request.GetDistrictLineListDataRequest;
import com.dure.imonitor.cases.request.GetFilterByLocationForCommunityRequest;
import com.dure.imonitor.cases.request.GetGraphStatsCountUserWiseRequest;
import com.dure.imonitor.cases.request.GetIndicatorQuestionMappingRequest;
import com.dure.imonitor.cases.request.GetMappingIndicatorRequest;
import com.dure.imonitor.cases.request.GetPDFOneImpact;
import com.dure.imonitor.cases.request.GetParentChildQuestionDataRequest;
import com.dure.imonitor.cases.request.GetPathwayChartDataForServiceRequest;
import com.dure.imonitor.cases.request.GetReportLineListDataRequest;
import com.dure.imonitor.cases.request.GetServiceAnalysisByChannelTypeRequest;
import com.dure.imonitor.cases.request.GetServiceAnalysisByCommunityIdRequest;
import com.dure.imonitor.cases.request.GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest;
import com.dure.imonitor.cases.request.GetServiceDataByUserRegistrationQuestionRequest;
import com.dure.imonitor.cases.request.GetServiceExcelGenerationRequest;
import com.dure.imonitor.cases.request.GetServiceInfoForDashboardUsingCommunityIdRequest;
import com.dure.imonitor.cases.request.GetServiceQuestionsForAllLangugageRequest;
import com.dure.imonitor.cases.request.GetServiceUserDataChannelWiseRequest;
import com.dure.imonitor.cases.request.GraphStatsForCaseSetServiceRequest;
import com.dure.imonitor.cases.request.HealthWorkerCaseStatusCountRequest;
import com.dure.imonitor.cases.request.HealthWorkerUserCountRequest;
import com.dure.imonitor.cases.request.MigrateUserServiceDataForOverViewProgramDashboardDataRequest;
import com.dure.imonitor.cases.request.MigrateUserServiceDataToOverViewProgramDashboardDataRequest;
import com.dure.imonitor.cases.request.RegistrationQuestionFilterRequest;
import com.dure.imonitor.cases.request.ReportLineListExcelGenerationRequest;
import com.dure.imonitor.cases.request.ServiceAnalyticsDataRequest;
import com.dure.imonitor.cases.request.ServiceForCascadeOfCareRequest;
import com.dure.imonitor.cases.request.ServiceIndicatorDataRequest;
import com.dure.imonitor.cases.request.ShowDropdownFlagRequest;
import com.dure.imonitor.cases.request.TopTenUsersWhoRaisedCaseRequest;
import com.dure.imonitor.cases.request.UpdateAnalyticsDataAsPerStatusRequest;
import com.dure.imonitor.cases.request.UpdateCaseSetForServiceRequest;
import com.dure.imonitor.cases.request.UpdateDependentQuestionResponseRequest;
import com.dure.imonitor.cases.request.UpdateLocationDetailsRequest;
import com.dure.imonitor.cases.request.UpdateUserDetailsRequest;
import com.dure.imonitor.cases.response.BulkUploadUserServiceDataByExcelResponse;
import com.dure.imonitor.cases.response.CaseListDetailsForService;
import com.dure.imonitor.cases.response.CaseMutliMediaDetailsForServiceResponse;
import com.dure.imonitor.cases.response.DownloadCasePdfReportByFacilityIdResponse;
import com.dure.imonitor.cases.response.DownloadExcelForBulkUploadResponse;
import com.dure.imonitor.cases.response.DownloadPdfReportByUserIdResponse;
import com.dure.imonitor.cases.response.DownloadPdfReportResponse;
import com.dure.imonitor.cases.response.GetApplicantDetailsByServiceId;
import com.dure.imonitor.cases.response.GetCaseListForDashboardResponse;
import com.dure.imonitor.cases.response.GetCaseListForInboxResponse;
import com.dure.imonitor.cases.response.GetCaseListForServiceResponse;
import com.dure.imonitor.cases.response.GetCasesInfoByUserRegistrationResponse;
import com.dure.imonitor.cases.response.GetDashboardStatsForServiceResponse;
import com.dure.imonitor.cases.response.GetDistrictLineListDataResponse;
import com.dure.imonitor.cases.response.GetGraphStatsCountUserWiseResponse;
import com.dure.imonitor.cases.response.GetIndicatorQuestionMappingResponse;
import com.dure.imonitor.cases.response.GetMasterIndicatorMappingResponse;
import com.dure.imonitor.cases.response.GetParentChildQuestionDataResponse;
import com.dure.imonitor.cases.response.GetPathwayChartDataForServiceResponse;
import com.dure.imonitor.cases.response.GetReportLineListDataResponse;
import com.dure.imonitor.cases.response.GetServiceAnalysisByChannelTypeResponse;
import com.dure.imonitor.cases.response.GetServiceAnalysisByCommunityIdResponse;
import com.dure.imonitor.cases.response.GetServiceDataByUserRegistrationQuestionResponse;
import com.dure.imonitor.cases.response.GetServiceIndicatorDataWithGlobalFiltersResponse;
import com.dure.imonitor.cases.response.GetServiceInfoForDashboardUsingCommunityIdResponse;
import com.dure.imonitor.cases.response.GetServiceQuestionsForAllLangugageResponse;
import com.dure.imonitor.cases.response.GetServiceSupportAnalysisByCommunityIdResponse;
import com.dure.imonitor.cases.response.GetServiceUserDataChannelWiseResponse;
import com.dure.imonitor.cases.response.GetSupportAnalysisByCommunityIdResponse;
import com.dure.imonitor.cases.response.GraphStatsForCaseSetServiceResponse;
import com.dure.imonitor.cases.response.HealthWorkerCaseStatusCountResponse;
import com.dure.imonitor.cases.response.HealthWorkerUserStatusCountResponse;
import com.dure.imonitor.cases.response.IndicatorResponse;
import com.dure.imonitor.cases.response.MapStatsDashboardResponse;
import com.dure.imonitor.cases.response.OverviewProgramDashboardDataResponse;
import com.dure.imonitor.cases.response.QuestionResponseCount;
import com.dure.imonitor.cases.response.QuestionResponseData;
import com.dure.imonitor.cases.response.RegionMapStatsDashboardResponse;
import com.dure.imonitor.cases.response.RegistrationQuestionFilterResponse;
import com.dure.imonitor.cases.response.ReportLineListExcelGenerationResponse;
import com.dure.imonitor.cases.response.ServiceAnalyticsDataResponse;
import com.dure.imonitor.cases.response.ServiceExcelGenerationResponse;
import com.dure.imonitor.cases.response.ServiceForCascadeOfCareResponse;
import com.dure.imonitor.cases.response.ServiceIndicatorDataResponse;
import com.dure.imonitor.cases.response.ShowDropdownFlagResponse;
import com.dure.imonitor.cases.response.TopTenUsersWhoRaisedCaseResponse;
import com.dure.imonitor.cases.response.UploadExcelForBulkUploadResponse;
import com.dure.imonitor.cases.service.CaseSetService;
import com.dure.imonitor.cases.service.response.CaseDetailsForServiceResponse;
import com.dure.imonitor.cases.util.CaseListForInboxResponseUtil;
import com.dure.imonitor.cases.util.CaseListUtil;
import com.dure.imonitor.cases.util.CaseSetResponseUtil;
import com.dure.imonitor.cases.util.CaseSetUtil;
import com.dure.imonitor.cases.util.CaseStatusUtil;
import com.dure.imonitor.cases.util.CellStyleUtil;
import com.dure.imonitor.cases.util.CriteriaUtil;
import com.dure.imonitor.cases.util.ExcelGenerationUtil;
import com.dure.imonitor.cases.util.FilterUtil;
import com.dure.imonitor.cases.util.GlobalFiltersUtil;
import com.dure.imonitor.cases.util.IndicatorCountQuestionWiseRequestUtil;
import com.dure.imonitor.cases.util.LocationBaseDataUtil;
import com.dure.imonitor.cases.util.MasterServiceUtil;
import com.dure.imonitor.cases.util.QuestionProcessingUtil;
import com.dure.imonitor.cases.util.RegistrationUtil;
import com.dure.imonitor.cases.util.ServiceCaseUtil;
import com.dure.imonitor.cases.util.ServiceDataUtil;
import com.dure.imonitor.cases.util.TranslationUtil;
import com.dure.imonitor.cases.util.UploadUserDataByExcelUtil;
import com.dure.imonitor.cases.util.UserRegistrationInfoUtil;
import com.dure.imonitor.cases.util.UserRegistrationQuestionsUtil;
import com.dure.imonitor.cases.util.UserUtil;
import com.dure.imonitor.cms.repos.ContentDataRepository;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.model.ServerConfiguration;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.pojo.DateFilter;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.community.pojo.ServiceInfoFilter;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.repos.TranslationsRepository;
import com.dure.imonitor.community.request.GetDemographicProfileContentRequest;
import com.dure.imonitor.community.request.GetIndicatorCountQuestionWiseRequest;
import com.dure.imonitor.community.request.GetOverviewContentWithGlobalFiltersRequest;
import com.dure.imonitor.community.request.GlobalFiltersRequest;
import com.dure.imonitor.community.response.GetDemographicProfileContentResponse;
import com.dure.imonitor.community.response.OverviewResponseWithGlobalFilters;
import com.dure.imonitor.community.service.CommunityService;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.config.FileToByteArray;
import com.dure.imonitor.core.config.PermissionConfig;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.MailUtilityDTO;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.exceptions.UnauthorizedException;
import com.dure.imonitor.core.requestGenerator.FacebookRequest;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.ExcelToJSONConverterLaporTB;
import com.dure.imonitor.core.utils.NotificationsViaSocialChannelsUtility;
import com.dure.imonitor.core.utils.SendGridMailUtility;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.core.utils.analytics.CaseSetServiceAnalyticsUtils;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestionsLinking;
import com.dure.imonitor.getinvolved.pojo.ServiceQuestionIndicatorData;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.ServiceDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.ServiceQuestionsLinkingRepository;
import com.dure.imonitor.getinvolved.repos.ServiceQuestionsRepository;
import com.dure.imonitor.getinvolved.request.GetQuestionsByServiceRequest;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.request.GetSurveySectionQuestionsBySectionIdRequest;
import com.dure.imonitor.getinvolved.response.DependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.GetQuestionsByServiceResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationDependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionResponse;
import com.dure.imonitor.getinvolved.response.ServiceQuestionnaireResponse;
import com.dure.imonitor.getinvolved.service.GetInvolvedService;
import com.dure.imonitor.getinvolved.service.RegistrationService;
import com.dure.imonitor.getinvolved.service.impl.GetInvolvedServiceImpl;
import com.dure.imonitor.getinvolved.service.impl.RegistrationServiceImpl;
import com.dure.imonitor.master.model.MasterCaseStatus;
import com.dure.imonitor.master.model.MasterChannelType;
import com.dure.imonitor.master.model.MasterCity;
import com.dure.imonitor.master.model.MasterCountry;
import com.dure.imonitor.master.model.MasterCountryCommunitywise;
import com.dure.imonitor.master.model.MasterDistrictCommunitywise;
import com.dure.imonitor.master.model.MasterProvince;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.master.model.MasterSource;
import com.dure.imonitor.master.repos.MasterCaseStatusRepository;
import com.dure.imonitor.master.repos.MasterChannelTypeRepository;
import com.dure.imonitor.master.repos.MasterCityRepository;
import com.dure.imonitor.master.repos.MasterCountryCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterCountryRepository;
import com.dure.imonitor.master.repos.MasterDistrictCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterProvinceCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterProvinceRepository;
import com.dure.imonitor.master.repos.MasterSourceRepository;
import com.dure.imonitor.master.service.MasterDataService;
import com.dure.imonitor.nearme.comparator.NearMeUserCountComparator;
import com.dure.imonitor.nearme.model.GeoCodeParser;
import com.dure.imonitor.nearme.model.Nearme;
import com.dure.imonitor.nearme.repos.NearmeRepository;
import com.dure.imonitor.nearme.request.GetNearmeWiseCasesCountWithGlobalFiltersRequest;
import com.dure.imonitor.nearme.response.CaseRaisedUserDetails;
import com.dure.imonitor.nearme.response.GetNearmeWiseCasesCountResponse;
import com.dure.imonitor.nearme.service.NearMeService;
import com.dure.imonitor.nearme.service.pojo.CaseServiceDetails;
import com.dure.imonitor.nearme.service.pojo.ServiceDependentQuestion;
import com.dure.imonitor.nearme.service.pojo.ServiceQuestion;
import com.dure.imonitor.opendashboard.request.CountyOptionRequest;
import com.dure.imonitor.opendashboard.request.OpenDashboardRequest;
import com.dure.imonitor.opendashboard.request.QuestionOptionPair;
import com.dure.imonitor.opendashboard.service.impl.OpenDashboardServiceImpl;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserIndicatorQuestionLinking;
import com.dure.imonitor.user.model.UserQuestionLinking;
import com.dure.imonitor.user.model.UserRegistrationData;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.Location;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.RegistrationFilter;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfoAnalysis;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.dure.imonitor.user.pojo.RoleSpecificFilters;
import com.dure.imonitor.user.pojo.UserIndicatorQuestionMapping;
import com.dure.imonitor.user.pojo.UserLocationDetails;
import com.dure.imonitor.user.pojo.UserRegQuestionOptionData;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.repos.RoleSpecificContentRepository;
import com.dure.imonitor.user.repos.UserIndicatorQuestionLinkingRepository;
import com.dure.imonitor.user.repos.UserQuestionLinkingRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.request.AddApplicantRequest;
import com.dure.imonitor.user.request.GetApplicantByFilterRequest;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;
import com.dure.imonitor.user.response.AddApplicantResponse;
import com.dure.imonitor.user.response.GetApplicantByFilterResponse;
import com.dure.imonitor.user.response.UserRegistrationHeatmapResponse;
import com.dure.imonitor.user.service.impl.RoleAuthorityServiceImpl;
import com.dure.imonitor.user.service.impl.UserServiceImpl;
import com.dure.imonitor.user.service.impl.UserServiecImplHelper;
import com.dure.imonitor.userserviceindicator.service.impl.UserServiceIndicatorServiceImpl;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mongodb.BasicDBObject;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import net.sf.json.JSONArray;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;


import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators;


@Service
@Transactional
public class CaseSetServiceImpl implements CaseSetService {

	private static final Logger logger = LogManager.getLogger(CaseSetServiceImpl.class);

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
	AnalyticCaseSetServiceRepository analyticCaseSetServiceRepository;

	@Autowired
	AnalyticCaseSetServiceDateWiseRepository analyticCaseSetServiceDateWiseRepository;

	@Autowired
	AnalyticCaseSetServiceQuestionAnswersRepostiory analyticCaseSetServiceQuestionAnswersRepostiory;

	@Autowired
	private ServiceDependentQuestionsRepository serviceDependentQuestionsRepository;

	@Autowired
	CaseSetServiceAnalyticsUtils caseSetServiceAnalyticsUtils;

	@Autowired
	CommunityRepository communityRepository;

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
	private com.dure.imonitor.project.service.ProjectTaggingService projectTaggingService;

	@Autowired
	RegistrationServiceImpl registrationServiceImpl;
	
    @Autowired
    private UserServiecImplHelper userServiecImplHelper;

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
	private UserServiceAsyncImpl userServiceAsyncImpl;

	@Autowired
	private GlobalFiltersUtil globalFiltersUtil;
	@Autowired
	private LocationBaseDataUtil locationBaseDataUtil;

	@Autowired
	private FilterUtil filterUtil;

	@Autowired
	private UserUtil userUtil;

	@Autowired
	private CriteriaUtil criteriaUtil;

	@Autowired
	private CaseListUtil caseListUtil;

	@Autowired
	private CaseSetResponseUtil caseSetResponseUtil;

	@Autowired
	private TranslationUtil translationUtil;

	@Autowired
	private QuestionProcessingUtil questionProcessingUtil;

	@Autowired
	private CellStyleUtil cellStyleUtil;

	@Autowired
	private ExcelGenerationUtil excelGenerationUtil;

	@Autowired
	private MasterServiceUtil masterServiceUtil;

	@Autowired
	private CaseListForInboxResponseUtil caseListForInboxResponseUtil;

	@Autowired
	private ServiceCaseUtil serviceCaseUtil;

	@Autowired
	private ServiceDataUtil serviceDataUtil;

	@Autowired
	private UploadUserDataByExcelUtil uploadUserDataByExcelUtil;

	@Autowired
	private UserRegistrationInfoUtil userRegistrationInfoUtil;

	@Autowired
	private CaseSetUtil caseSetUtil;
	
	@Autowired
	RoleSpecificContentRepository roleSpecificContent;
	
	@Autowired
	private OpenDashboardServiceImpl openDashboardServiceImpl;

	@Override
	public CaseSetForService updateCaseSetForService(UpdateCaseSetForServiceRequest updateCaseSetForServiceRequest) {
		CaseSetForService caseSetForService = new CaseSetForService();
		try {


			if (updateCaseSetForServiceRequest.getId() != 0) {
				Query query = new Query();

				query.addCriteria(Criteria.where("_id").is(updateCaseSetForServiceRequest.getId()));
				caseSetForService = mongoTemplate.find(query, CaseSetForService.class).get(0);
			} else {
				throw new BadRequestException("Input Id Cannot be Null");
			}

			if (caseSetForService.getId() != 0) {
				if (updateCaseSetForServiceRequest.getCaseReadByAdmin() != null) {

					caseSetForService.setCaseReadByAdmin(updateCaseSetForServiceRequest.getCaseReadByAdmin());
				}

				if (updateCaseSetForServiceRequest.getIsRead() != null) {
					caseSetForService.setIsRead(updateCaseSetForServiceRequest.getIsRead());
				}
				mongoTemplate.save(caseSetForService);
			} else {
				throw new NotFoundException("Invalid Input Id");
			}
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		return caseSetForService;
	}

	@Override
	public CaseSetForService addCaseForService(AddCaseForServiceRequest addCaseForServiceRequest, UserDTO userDTO) {

		logger.info("CaseServiceImpl - Inside addCaseForService method");
		try {

			if (addCaseForServiceRequest.getUserId() == null && addCaseForServiceRequest.getSocialUID() == null) {
				throw new NotFoundException("User Id And Social UID can't be null");
			}
			User userData = null;
			if (addCaseForServiceRequest.getUserId() != null) {
				Optional<User> userdata = userRepository.findById(addCaseForServiceRequest.getUserId());
				if (userdata.isPresent()) {
					User user = userdata.get();
					userData = userdata.get();
					String roleType = user.getRoleType();
					if ("Admin".equalsIgnoreCase(roleType) || "SuperAdmin".equalsIgnoreCase(roleType)) {
						throw new UnauthorizedException("Admins and SuperAdmins are not allowed to raise cases.");
					}
				}
			}


			// creating user by socialUID if doesnot exists
			Long caseId = 0l;
			if (addCaseForServiceRequest.getCaseId() != null)
				caseId = addCaseForServiceRequest.getCaseId();
			else
				caseId = SequenceGenerator.generateSequence(CaseSetForService.SEQUENCE_NAME);

			if ((addCaseForServiceRequest.getUserId() == null || (addCaseForServiceRequest.getUserId() != null
					&& addCaseForServiceRequest.getUserId().intValue() == 0))
					&& !userRepository.existsByCommunityIdAndSocialUIDAndIsActiveTrue(
					addCaseForServiceRequest.getCommunityId(), addCaseForServiceRequest.getSocialUID())) {

				List<MasterCommunityRole> roleList = communityRoleRepository
						.findByCommunityIdAndMasterRoleType_RoleType(addCaseForServiceRequest.getCommunityId(),
								Constants.APPLICANT_ROLE);

				MasterCommunityRole masterCommunityRole = roleList.get(0);

				User newUser = new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME), null,
						Constants.APPLICANT_ROLE, addCaseForServiceRequest.getCommunityId(), null,
						masterCommunityRole.getId(), masterCommunityRole.getMasterRoleType().getRoleType(), null, null,
						null,
						addCaseForServiceRequest.getLanguageId() != null ? addCaseForServiceRequest.getLanguageId()
								: Constants.DEFAULT_LANGUAGE_ID,
						null, null, null, "admin", false);

				if (addCaseForServiceRequest.getSocialUID() != null)
					newUser.setSocialUID(addCaseForServiceRequest.getSocialUID());

				if (addCaseForServiceRequest.getCommunicationDetails() != null
						&& addCaseForServiceRequest.getCommunicationDetails().getChannel() != null) {
					newUser.setServiceType(addCaseForServiceRequest.getCommunicationDetails().getChannel());
					newUser.setCommunicationDetails(addCaseForServiceRequest.getCommunicationDetails());
				}
				newUser = userServiceImpl.save(newUser);
				addCaseForServiceRequest.setUserId(newUser.getId());

			} else if (addCaseForServiceRequest.getSocialUID() != null
					&& userRepository.existsByCommunityIdAndSocialUIDAndIsActiveTrue(
					addCaseForServiceRequest.getCommunityId(), addCaseForServiceRequest.getSocialUID())) {
				User user = userRepository.findByCommunityIdAndSocialUIDAndIsActiveTrue(
						addCaseForServiceRequest.getCommunityId(), addCaseForServiceRequest.getSocialUID());
				addCaseForServiceRequest.setUserId(user.getId());
			}

			if (addCaseForServiceRequest.getCaseStatus() != null && addCaseForServiceRequest.getCommunityId() != null
					&& addCaseForServiceRequest.getLanguageId() != null
					&& addCaseForServiceRequest.getQuestionResponse() != null
					&& addCaseForServiceRequest.getServiceId() != null) {

				addCaseForServiceRequest.getCaseStatus()
						.setCreatedDate(addCaseForServiceRequest.getReqCreatedDate() != null
								? addCaseForServiceRequest.getReqCreatedDate()
								: new Date());
				addCaseForServiceRequest.getCaseStatus()
						.setLastModifiedDate(addCaseForServiceRequest.getReqLastModifiedDate() != null
								? addCaseForServiceRequest.getReqLastModifiedDate()
								: new Date());
				addCaseForServiceRequest.getCaseStatus().setCaseResponderId(
						addCaseForServiceRequest.getUserId() != null ? addCaseForServiceRequest.getUserId() : null);

				if (addCaseForServiceRequest.getRoleType() != null)
					addCaseForServiceRequest.getCaseStatus()
							.setCaseResponderRoleType(addCaseForServiceRequest.getRoleType());

				if (addCaseForServiceRequest.getEmail() != null)
					addCaseForServiceRequest.getCaseStatus().setCaseResponderEmail(addCaseForServiceRequest.getEmail());

				if (addCaseForServiceRequest.getCommunicationDetails() != null
						&& addCaseForServiceRequest.getCommunicationDetails().getChannel() != null
						&& addCaseForServiceRequest.getServiceType() != null
						&& addCaseForServiceRequest.getCommunicationDetails().getChannel().equalsIgnoreCase("bot")) {
					addCaseForServiceRequest.getCommunicationDetails()
							.setChannel("bot_".concat(addCaseForServiceRequest.getServiceType()));
				}

				if (masterServiceRepository.existsByServiceId(addCaseForServiceRequest.getServiceId())) {

					MasterService masterService = masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(
							addCaseForServiceRequest.getCommunityId(), addCaseForServiceRequest.getServiceId(),
							addCaseForServiceRequest.getLanguageId());

					addCaseForServiceRequest.setServiceName(masterService.getName());

					if (masterService.getIsTransferEnabled() != null && masterService.getIsTransferEnabled()) {

						addCaseForServiceRequest = transferCaseToAnotherService(addCaseForServiceRequest, masterService,
								caseId);
					}

					LocationDetails locationDetails = new LocationDetails();
					if (addCaseForServiceRequest.getUserDetails() != null
							&& addCaseForServiceRequest.getUserDetails().getLocation() != null
							&& addCaseForServiceRequest.getUserDetails().getLocation().getCoordinates() != null
							&& !addCaseForServiceRequest.getUserDetails().getLocation().getCoordinates().isEmpty()
							&& addCaseForServiceRequest.getUserDetails().getLocation().getCoordinates().get(0) != null
							&& !addCaseForServiceRequest.getUserDetails().getLocation().getCoordinates().get(0)
							.toString().isEmpty()
							&& addCaseForServiceRequest.getUserDetails().getLocation().getCoordinates().get(1) != null
							&& !addCaseForServiceRequest.getUserDetails().getLocation().getCoordinates().get(1)
							.toString().isEmpty()) {
						try {
							Query querynew = new Query(Criteria.where("_id").is(addCaseForServiceRequest.getCommunityId()));
							ServerConfiguration serverConfiguration = mongoTemplate.findOne(querynew, ServerConfiguration.class);

							locationDetails = new GeoCodeParser().getLocationInfo(
									addCaseForServiceRequest.getUserDetails().getLocation().getCoordinates().get(0)
											.toString(),
									addCaseForServiceRequest.getUserDetails().getLocation().getCoordinates().get(1)
											.toString(),
									apikey, serverConfiguration);
						} catch (Exception e) {
							locationDetails = new LocationDetails();
						}
					} else {
						locationDetails = new LocationDetails();
					}

					Date offlineDate = null;
					if (Objects.nonNull(addCaseForServiceRequest.getOfflineDate())
							&& !addCaseForServiceRequest.getOfflineDate().isEmpty()) {
						offlineDate = CommonUtils.getDate(addCaseForServiceRequest.getOfflineDate());
					}

					CaseSetForService caseSetForService = new CaseSetForService(caseId,
							addCaseForServiceRequest.getCommunityId(),
							addCaseForServiceRequest.getUserId() != null ? addCaseForServiceRequest.getUserId() : null,
							addCaseForServiceRequest.getCommunicationDetails(), addCaseForServiceRequest.getServiceId(),
							addCaseForServiceRequest.getServiceName() != null
									? addCaseForServiceRequest.getServiceName()
									: masterService.getName(),
							addCaseForServiceRequest.getLanguageId(), addCaseForServiceRequest.getUserDetails(),
							addCaseForServiceRequest.getCaseStatus(), addCaseForServiceRequest.getQuestionResponse(),
							offlineDate);


					if (userData != null && userData.isIndexUser()) {
						caseSetForService.setIsIndexUser(userData.isIndexUser());
					} else if (userData != null && userData.getIndexUserId() != null) {
						caseSetForService.setIsIndexUser(userData.isIndexUser());
						caseSetForService.setIndexUserId(userData.getIndexUserId());
					}


					if (addCaseForServiceRequest.getCaseIdStatus() != null)
						caseSetForService.setCaseIdStatus(addCaseForServiceRequest.getCaseIdStatus());
					else
						caseSetForService.setCaseIdStatus(null);

					if (addCaseForServiceRequest.getReqCreatedDate() == null)
						caseSetForService.setCreatedDate(CommonUtils.getCurrentDate());
					else
						caseSetForService.setCreatedDate(addCaseForServiceRequest.getReqCreatedDate());

					if (addCaseForServiceRequest.getReqLastModifiedDate() == null)
						caseSetForService.setLastModifiedDate(CommonUtils.getCurrentDate());
					else
						caseSetForService.setLastModifiedDate(addCaseForServiceRequest.getReqLastModifiedDate());

					caseSetForService.setLocationDetails(locationDetails);

					addCaseForServiceRequest.setCommunityService(masterService.getCommunityService() != null ? masterService.getCommunityService() : Boolean.FALSE);

					addCaseForServiceRequest.setServiceInfo(masterService.getServiceInfo() != null ? masterService.getServiceInfo() : null);

					// social Integration
					if (addCaseForServiceRequest.getSocialUID() != null)
						caseSetForService.setSocialUID(addCaseForServiceRequest.getSocialUID());

					if (addCaseForServiceRequest.getServiceType() != null)
						caseSetForService.setServiceType(addCaseForServiceRequest.getServiceType());

					// Nearme Community Integration

					if (addCaseForServiceRequest.getNearmeCaseIdDetails() != null) {
						if (addCaseForServiceRequest.getNearmeCaseIdDetails().getId() != 0L) {
							CaseRaisedUserDetails caseRaisedUserDetails = new CaseRaisedUserDetails();
							try {
								if (addCaseForServiceRequest.getNearmeCaseIdDetails().getLatitude() != null && !addCaseForServiceRequest.getNearmeCaseIdDetails().getLatitude().isEmpty()
										&& addCaseForServiceRequest.getNearmeCaseIdDetails().getLongitude() != null && !addCaseForServiceRequest.getNearmeCaseIdDetails().getLongitude().isEmpty()) {
									Query querynew = new Query(Criteria.where("_id").is(addCaseForServiceRequest.getCommunityId()));
									ServerConfiguration serverConfiguration = mongoTemplate.findOne(querynew, ServerConfiguration.class);

									locationDetails = new GeoCodeParser().getLocationInfo(
											String.valueOf(addCaseForServiceRequest.getNearmeCaseIdDetails().getLatitude()),
											String.valueOf(addCaseForServiceRequest.getNearmeCaseIdDetails().getLongitude()),
											apikey, serverConfiguration);
								}
								caseRaisedUserDetails.setUserAddress(locationDetails.getFormattedAddress());
								caseRaisedUserDetails.setLocationDetails(locationDetails);

							} catch (Exception ex) {
								logger.error("Error while geocode parser {}", ex);
							}
							caseRaisedUserDetails.setCaseId(caseId);
							caseRaisedUserDetails.setUserId(addCaseForServiceRequest.getUserId() != null ? addCaseForServiceRequest.getUserId() : null);

							addCaseForServiceRequest.getNearmeCaseIdDetails().setCaseRaisedUserDetails(caseRaisedUserDetails);
							caseSetForService.setNearmeCaseIdDetails(addCaseForServiceRequest.getNearmeCaseIdDetails());
						}

					}
					if (addCaseForServiceRequest.getNearmeDetails() != null)
						caseSetForService.setNearmeDetails(addCaseForServiceRequest.getNearmeDetails());

					if (addCaseForServiceRequest.getHealthWorkerId() != null)
						caseSetForService.setHealthWorkerId(addCaseForServiceRequest.getHealthWorkerId());

					if (addCaseForServiceRequest.getHealthWorkerUsername() != null)
						caseSetForService.setHealthWorkerUsername(addCaseForServiceRequest.getHealthWorkerUsername());

					if (masterService.getServiceInfo() != null)
						caseSetForService.setServiceInfo(masterService.getServiceInfo() != null ? masterService.getServiceInfo() : null);

					if (masterService.getCommunityService() != null)
						caseSetForService.setCommunityService(masterService.getCommunityService() != null ? masterService.getCommunityService() : Boolean.FALSE);

					if (addCaseForServiceRequest.getDataSourceId() != null)
						caseSetForService.setDataSourceId(addCaseForServiceRequest.getDataSourceId());

					if (addCaseForServiceRequest.getCurrentAppVersion() != null)
						caseSetForService.setCurrentAppVersion(addCaseForServiceRequest.getCurrentAppVersion());

					if (addCaseForServiceRequest.getFeedbackType() != null)
						caseSetForService.setFeedbackType(addCaseForServiceRequest.getFeedbackType());

					try {
						caseSetForService.setProjectIds(projectTaggingService.resolveProjectIds(
								caseSetForService.getCommunityId(), caseSetForService.getServiceId(),
								com.dure.imonitor.project.service.impl.ProjectTaggingServiceImpl.ITEM_TYPE_SERVICE,
								caseSetForService.getCreatedDate(), caseSetForService.getUserRegLocationDetails(),
								caseSetForService.getLocationDetails()));
					} catch (Exception projectTagEx) {
						logger.error("Project tagging failed for service case", projectTagEx);
					}

					caseSetForService = save(caseSetForService);

					try {
						caseSetServiceAnalyticsUtils.addCaseSetServiceAnalytics(addCaseForServiceRequest,
								masterService.getName());

						caseSetServiceAnalyticsUtils
								.addCaseSetServiceQuestionAnswerAnalytics(caseSetForService.getCaseSetForServiceDTO());
					} catch (Exception e) {
					}

					try {
						caseServiceAsyncImpl.addOperationalOverviewProgramData(addCaseForServiceRequest);
					} catch (Exception e) {
					}
					try {
						caseServiceAsyncImpl.addServiceIndicatorData(addCaseForServiceRequest);
					} catch (Exception e) {
					}
					try {
						caseServiceAsyncImpl.addUserServiceIndicatorData(addCaseForServiceRequest, caseSetForService);
					} catch (Exception e) {
					}
					try {
						caseServiceAsyncImpl.addCasesAggregatedData(caseSetForService);
					} catch (Exception e) {
					}
					try {
					} catch (Exception e) {

					}
					/// mail sending code to responders
					Community community = communityRepository.findById(addCaseForServiceRequest.getCommunityId()).get();

					if (community.getIsEnableResponderNotification()) {

						List<User> responderUserList = userRepository.findByCommunityIdAndRoleTypeAndIsActiveTrue(
								addCaseForServiceRequest.getCommunityId(), "Responder");

						String message = "Dear Responder , New Case has been registered with case id: "
								+ caseSetForService.getId() + " ,in system " + community.getId() + ".";

						try {
							sendTwillioMsg(responderUserList, message);
						} catch (Exception e) {

						}

						StringBuilder responderUser = new StringBuilder();

						String body = mailBody.replace("{0}", String.valueOf(caseSetForService.getId())).replace("{1}",
								community.getId());

						for (User user : responderUserList) {

							responderUser.append(user.getUserName() + ",");
						}
						if (responderUser.length() > 0) {
							responderUser.deleteCharAt(responderUser.length() - 1);
						}

						MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(mailFrom, String.valueOf(responderUser),
								null, caseRaisedSubject, body);

						sendgridMailUtility.sendEmail(mailUtilityDTO);

					}

					return caseSetForService;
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


	private AddCaseForServiceRequest transferCaseToAnotherService(AddCaseForServiceRequest addCaseForServiceRequest,
																  MasterService masterService, Long caseId) throws ParseException {

		// taking bkp of case raised from AI
		Date offlineDate = null;
		if (Objects.nonNull(addCaseForServiceRequest.getOfflineDate())
				&& !addCaseForServiceRequest.getOfflineDate().isEmpty()) {
			offlineDate = CommonUtils.getDate(addCaseForServiceRequest.getOfflineDate());
		}
		AICaseRaisedTransferDetails aiCaseRaisedTransferDetails = new AICaseRaisedTransferDetails(
				SequenceGenerator.generateSequence(AICaseRaisedTransferDetails.SEQUENCE_NAME), caseId,
				addCaseForServiceRequest.getCommunityId(), addCaseForServiceRequest.getUserId(),
				addCaseForServiceRequest.getSocialUID(),
				addCaseForServiceRequest.getCommunicationDetails() != null
						? addCaseForServiceRequest.getCommunicationDetails()
						: null,
				addCaseForServiceRequest.getServiceId(), addCaseForServiceRequest.getServiceName(),
				addCaseForServiceRequest.getLanguageId(), addCaseForServiceRequest.getQuestionResponse(), offlineDate);

		aiCaseRaisedTransferDetailsRepository.save(aiCaseRaisedTransferDetails);

		for (QuestionResponse questionResponse : addCaseForServiceRequest.getQuestionResponse()) {

			if (serviceQuestionLinkingRepository.existsByServiceIdAndQuestionIdAndIsactiveIsTrue(
					masterService.getServiceId(), questionResponse.getId())) {

				ServiceQuestionsLinking serviceQuestionLinking = serviceQuestionLinkingRepository
						.findByServiceIdAndQuestionIdAndIsactiveIsTrue(masterService.getServiceId(),
								questionResponse.getId());

				ServiceQuestions serviceQuestions = serviceQuestionsRepository
						.findByCommunityIdAndServiceIdAndServiceQuestionIdAndLanguageId(
								addCaseForServiceRequest.getCommunityId(), serviceQuestionLinking.getTargetServiceId(),
								serviceQuestionLinking.getTargetQuestionId(), addCaseForServiceRequest.getLanguageId());

				questionResponse.setId(serviceQuestions.getServiceQuestionId());
				questionResponse.setTitle(serviceQuestions.getTitle());
				questionResponse.setDescription(serviceQuestions.getDescription());
				questionResponse.setQuestion(serviceQuestions.getQuestion());
				questionResponse.setType(serviceQuestions.getType());
				questionResponse.setOptionMap(serviceQuestions.getOptionMap());

				if (serviceQuestions.getType() != null && !serviceQuestions.getType().equalsIgnoreCase("text")) {
					ResponseExtension responseExtension = new ResponseExtension();
					responseExtension.setComments(questionResponse.getResponse().getValue().getString(0));
					questionResponse.setResponseExtension(responseExtension);
				}
				Response response = new Response();
				JSONArray value = new JSONArray();

				if (serviceQuestionLinking.getTargetOptionId() != null
						&& serviceQuestionLinking.getTargetOptionId().size() > 0) {
					for (String options : serviceQuestionLinking.getTargetOptionId())
						value.add(options);

					response.setValue(value);

					questionResponse.setResponse(response);
				}
				if (serviceQuestionLinking.getTargetSubQuestionId() != null) {
					ServiceDependentQuestions serviceDependentQuestion = serviceDependentQuestionsRepository
							.findByQuestionIdAndLanguageIdAndDependentSubQuestionId(
									serviceQuestionLinking.getTargetQuestionId(),
									addCaseForServiceRequest.getLanguageId(),
									serviceQuestionLinking.getTargetSubQuestionId());

					List<QuestionResponse> subQuestionResponseList = new ArrayList<QuestionResponse>();
					QuestionResponse subQuestionResponse = new QuestionResponse();
					subQuestionResponse.setId(serviceDependentQuestion.getSubQuestionId() != null
							? serviceDependentQuestion.getSubQuestionId()
							: serviceDependentQuestion.getId());
					subQuestionResponse.setTitle(serviceDependentQuestion.getTitle());
					subQuestionResponse.setQuestion(serviceDependentQuestion.getQuestion());
					subQuestionResponse.setType(serviceDependentQuestion.getType());
					subQuestionResponse.setOptionMap(serviceDependentQuestion.getOptionMap());

					Response subResponse = new Response();
					JSONArray subValue = new JSONArray();

					if (serviceDependentQuestion.getType() != null
							&& !serviceDependentQuestion.getType().equalsIgnoreCase("text")) {
						ResponseExtension subResponseExtension = new ResponseExtension();
						subResponseExtension.setComments(questionResponse.getResponse().getValue().getString(0));
						subQuestionResponse.setResponseExtension(subResponseExtension);
					}
					if (serviceQuestionLinking.getTargetSubQuestionOptionId() != null
							&& serviceQuestionLinking.getTargetSubQuestionOptionId().size() > 0) {

						for (String options : serviceQuestionLinking.getTargetSubQuestionOptionId())
							subValue.add(options);

						subResponse.setValue(subValue);

						subQuestionResponse.setResponse(subResponse);
					}
					subQuestionResponseList.add(subQuestionResponse);
					questionResponse.setDependentQuestionResponse(subQuestionResponseList);
				}
				MasterService targetService = masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(
						addCaseForServiceRequest.getCommunityId(), serviceQuestionLinking.getTargetServiceId(),
						addCaseForServiceRequest.getLanguageId());
				addCaseForServiceRequest.setServiceId(serviceQuestionLinking.getTargetServiceId());
				addCaseForServiceRequest.setServiceName(targetService.getName());
			}
		}
		return addCaseForServiceRequest;
	}

	@Override
	public GetCaseListForServiceResponse getCaseListForService(
			GetCaseListForServiceRequest getCaseListForServiceRequest, UserDTO userDTO) {
		logger.info("CaseServiceImpl - Inside getCaseListForService method");

		try {

			List<CaseSetForService> caseSetList = new ArrayList<CaseSetForService>();

			if (getCaseListForServiceRequest.getLanguageId() == null)
				caseSetList = caseSetServiceRepository.findByCommunityId(getCaseListForServiceRequest.getCommunityId());
			else if (getCaseListForServiceRequest.getUserId() != null
					&& getCaseListForServiceRequest.getLanguageId() != null)
				caseSetList = caseSetServiceRepository.findByCommunityIdAndUserId(
						getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getUserId());
			else if (getCaseListForServiceRequest.getSocialUID() != null)
				caseSetList = caseSetServiceRepository.findByCommunityIdAndSocialUID(
						getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getSocialUID());
			else
				caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageId(
						getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId());

			if (Objects.nonNull(caseSetList)) {
				GetCaseListForServiceResponse getCaseListResponse = new GetCaseListForServiceResponse();
				Map<String, List<CaseListDetailsForService>> caseStatusMap = new HashMap<String, List<CaseListDetailsForService>>();

				List<CaseListDetailsForService> caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();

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
									: 1, Boolean.TRUE);
				}


				Map<Long, String> serviceNameMapping = new HashMap<Long, String>();

				List<Long> serviceIdsList = new ArrayList<>();

				for (MasterService masterService : masterServiceList) {
					serviceNameMapping.put(masterService.getServiceId(), masterService.getName());
					serviceIdsList.add(masterService.getServiceId());
				}

				for (CaseSetForService caseSet : caseSetList) {

					if (serviceIdsList.contains(caseSet.getServiceId())) {
						if (caseStatusMap.containsKey(caseSet.getCaseStatus().getStatus()))
							caseListDetailsForServiceList = caseStatusMap.get(caseSet.getCaseStatus().getStatus());
						else
							caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();

						CaseListDetailsForService caseListDetailsForService = new CaseListDetailsForService();
						caseListDetailsForService.setCaseId(caseSet.getId());
						caseListDetailsForService.setCreatedDate(caseSet.getCaseStatus().getCreatedDate());
						caseListDetailsForService.setUserId(caseSet.getUserId());
						caseListDetailsForService.setServiceId(caseSet.getServiceId());
						caseListDetailsForService.setServiceName(serviceNameMapping.get(caseSet.getServiceId()));
						caseListDetailsForService.setUserName(caseSet.getUserDetails().getUserName());

						User user = userRepository.findByIdAndCommunityId(caseSet.getUserId(), caseSet.getCommunityId());

						if (user != null && user.getCommunicationDetails() != null
								&& user.getCommunicationDetails().getFcmId() != null)
							caseListDetailsForService.setFcmId(user.getCommunicationDetails().getFcmId());
						else
							caseListDetailsForService.setFcmId(null);

						if (caseSet.getUserDetails().getLocation() != null) {
							caseListDetailsForService.setCoordinates(caseSet.getUserDetails().getLocation().getCoordinates() != null ? caseSet.getUserDetails().getLocation().getCoordinates() : null);
						}
						caseListDetailsForService.setCaseReadByAdmin(caseSet.getCaseReadByAdmin());

						caseListDetailsForService.setLanguageId(caseSet.getLanguageId());
						caseListDetailsForService.setLastModifiedDate(caseSet.getCaseStatus().getLastModifiedDate());
						caseListDetailsForService.setNearmeCaseIdDetails(
								caseSet.getNearmeCaseIdDetails() != null ? caseSet.getNearmeCaseIdDetails() : null);
						caseListDetailsForService
								.setNearmeDetails(caseSet.getNearmeDetails() != null ? caseSet.getNearmeDetails() : null);
						caseListDetailsForService.setHealthWorkerId(
								caseSet.getHealthWorkerId() != null ? caseSet.getHealthWorkerId() : null);
						caseListDetailsForService.setHealthWorkerUsername(
								caseSet.getHealthWorkerUsername() != null ? caseSet.getHealthWorkerUsername() : null);
						caseListDetailsForService.setCaseIdStatus(caseSet.getCaseIdStatus());
						caseListDetailsForServiceList.add(caseListDetailsForService);
						caseStatusMap.put(caseSet.getCaseStatus().getStatus(), caseListDetailsForServiceList);
					}
				}
				getCaseListResponse.setCaseList(caseStatusMap);
				return getCaseListResponse;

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
	public CaseDetailsForServiceResponse getCaseDetailsForService(
			GetCaseDetailsForServiceRequest getCaseDetailsForServiceRequest, UserDTO userDTO) {
		logger.info("CaseServiceImpl - Inside getCaseDetailsForService method");

		try {
			if (getCaseDetailsForServiceRequest.getCaseId() != null
					&& getCaseDetailsForServiceRequest.getLanguageId() != null) {

				CaseSetForService caseSet = caseSetServiceRepository.findByIdAndLanguageId(
						getCaseDetailsForServiceRequest.getCaseId(), getCaseDetailsForServiceRequest.getLanguageId());

				if (Objects.nonNull(caseSet)) {
					caseSet.setCaseReadByAdmin(true);
					caseSet = save(caseSet);
					// logic to translate
					List<ServiceQuestions> serviceQuestionList = new ArrayList<>();
					List<ServiceDependentQuestions> serviceDependantQuestionList = new ArrayList<>();
					caseSet = translationUtil.translateToSelectedLanguage(getCaseDetailsForServiceRequest, caseSet, serviceQuestionList, serviceDependantQuestionList);


					User user = userRepository.findByIdAndCommunityId(caseSet.getUserId(), caseSet.getCommunityId());

					RegistrationInfoList registrationInfoList = null;

					if (user != null && user.getId() != null) {
						UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository
								.findByUserId(user.getId());

						List<RegistrationQuestions> registrationQuestionList = registrationQuestionsRepository
								.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
										caseSet.getCommunityId(),
										getCaseDetailsForServiceRequest.getSelectedLanguage());

						Map<Integer, RegistrationQuestions> registrationQuestionMap = new HashMap<Integer, RegistrationQuestions>();

						for (RegistrationQuestions registrationQuestions : registrationQuestionList)
							registrationQuestionMap.put(registrationQuestions.getQuestionId().intValue(),
									registrationQuestions);

						if (userRegistrationInfo != null && userRegistrationInfo.getRegistrationInfoList() != null)

							registrationInfoList = userServiecImplHelper.sortingResponsesList(
									userRegistrationInfo.getRegistrationInfoList(), registrationQuestionMap, registrationDependentQuestionsRepository
											.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(caseSet.getCommunityId(), getCaseDetailsForServiceRequest.getSelectedLanguage()));

					}

					ResponderCaseIdLinking responderCaseIdLinking = null;

					Community community = communityRepository.findById(caseSet.getCommunityId()).get();

					if (community.getIsEnableResponderNotification()) {
						responderCaseIdLinking = responderCaseIdLinkingRepository
								.findByCommunityIdAndCaseId(caseSet.getCommunityId(), caseSet.getId());
					}

					String fcmId = null;

					if (user != null && user.getCommunicationDetails() != null
							&& user.getCommunicationDetails().getFcmId() != null)
						fcmId = user.getCommunicationDetails().getFcmId();
					else
						fcmId = null;

					String currentCaseLoc = null;
					if (caseSet.getCaseStatus() != null && caseSet.getCaseStatus().getEscalateTo() != null) {
						Long roleId = caseSet.getCaseStatus().getEscalateTo();
						MasterCommunityRole role = masterCommunityRoleRepo.findById(roleId).orElse(null);
						if (role != null) {
							currentCaseLoc = role.getRoleName();
						}
					}

					String healthWorkerNickName = "";
					String healthWorkerUserName = caseSet.getHealthWorkerUsername();

					if (caseSet.getHealthWorkerId() != null) {
						User healthWorkerUser = userRepository.findByIdAndCommunityId(caseSet.getHealthWorkerId(), caseSet.getCommunityId());
						if (null != healthWorkerUser && null != healthWorkerUser.getProfile()) {
							if (null != healthWorkerUser.getProfile().getNickName())
								healthWorkerNickName = healthWorkerUser.getProfile().getNickName();
							if (null == healthWorkerUserName && null != healthWorkerUser.getUserName())
								healthWorkerUserName = healthWorkerUser.getUserName();
						}
					}

					CaseDetailsForServiceResponse caseDetailsForServiceResponse = new CaseDetailsForServiceResponse(
							caseSet.getId(), caseSet.getCommunityId(), caseSet.getUserId(), fcmId,
							caseSet.getCommunicationDetails(), caseSet.getServiceId(), caseSet.getServiceName(),
							caseSet.getLanguageId(), caseSet.getUserDetails(), caseSet.getCaseStatus(), caseSet.getCaseHistory(),
							caseSet.getQuestionResponse(),
							caseSet.getCaseCategory() != null ? caseSet.getCaseCategory() : null,
							caseSet.getCaseReport() != null ? caseSet.getCaseReport() : null,
							caseSet.getLocationDetails(), caseSet.getCaseReadByAdmin(),
							(registrationInfoList != null && registrationInfoList.getQuestionAnswerList() != null)
									? registrationInfoList.getQuestionAnswerList() : null,
							(Objects.nonNull(caseSet.getOfflineDate()))
									? CommonUtils.getDateString(caseSet.getOfflineDate()) : null,
							caseSet.getCreatedDate(), caseSet.getLastModifiedDate(),
							Objects.nonNull(responderCaseIdLinking) ? responderCaseIdLinking : null,
							caseSet.getNearmeCaseIdDetails() != null ? caseSet.getNearmeCaseIdDetails() : null,
							caseSet.getNearmeDetails() != null ? caseSet.getNearmeDetails() : null,
							caseSet.getHealthWorkerId() != null ? caseSet.getHealthWorkerId() : null,
							healthWorkerUserName != null ? healthWorkerUserName : null,
							!healthWorkerNickName.equals("") ? healthWorkerNickName : null,
							(null != caseSet.getCaseStatus() && null != caseSet.getCaseStatus().getCaseResponderEmail())
									? caseSet.getCaseStatus().getCaseResponderEmail() : null);

					caseSet.getCaseStatus().setCurrentCaseLoc(currentCaseLoc);
					caseDetailsForServiceResponse.setPostValidateStatus(caseSet.getPostValidateStatus());

					return caseDetailsForServiceResponse;
				}

				throw new NotFoundException(ErrorMessages.CASE_NOT_FOUND);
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
	public GetCaseListForInboxResponse getCaseListForInbox(GetCaseListForServiceRequest getCaseListForServiceRequest,
														   UserDTO userDTO) {

		logger.info("CaseServiceImpl - Inside getCaseListForInbox method");

		try {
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

			List<CaseSetForService> caseSetList = new ArrayList<CaseSetForService>();

			if (getCaseListForServiceRequest.getLanguageId() == null)
				caseSetList = caseSetServiceRepository
						.findByCommunityIdAndServiceIdInAndIsActiveIsTrue(getCaseListForServiceRequest.getCommunityId(), serviceIdsList);
			else if (getCaseListForServiceRequest.getUserId() != null)
				caseSetList = caseSetServiceRepository.findByCommunityIdAndServiceIdInAndLanguageIdAndUserIdAndIsActiveIsTrue(
						getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(), serviceIdsList,
						getCaseListForServiceRequest.getUserId());
			else if (getCaseListForServiceRequest.getSocialUID() != null)
				caseSetList = caseSetServiceRepository.findByCommunityIdAndServiceIdInAndLanguageIdAndSocialUIDAndIsActiveIsTrue(
						getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(), serviceIdsList,
						getCaseListForServiceRequest.getSocialUID());
			else
				caseSetList = caseSetServiceRepository.findByCommunityIdAndServiceIdInAndLanguageIdAndIsActiveIsTrue(
						getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(), serviceIdsList);
			List<CaseSetForService> tempCaseSetList = caseSetList;
			if (getCaseListForServiceRequest.getCaseStatus() != null) {
				if (!getCaseListForServiceRequest.getLimitDataFlag()) {
					caseSetList = caseSetList.stream()
							.filter(caseData -> caseData.getCaseStatus().getStatus().equalsIgnoreCase(getCaseListForServiceRequest.getCaseStatus()))
							.collect(Collectors.toList());
				} else {
					if (getCaseListForServiceRequest.getLimitTo() > caseSetList.size()) {
						caseSetList = caseSetList.stream()
								.filter(caseData -> caseData.getCaseStatus().getStatus().equalsIgnoreCase(getCaseListForServiceRequest.getCaseStatus()))
								.collect(Collectors.toList()).subList(getCaseListForServiceRequest.getLimitFrom(), getCaseListForServiceRequest.getLimitTo() - (getCaseListForServiceRequest.getLimitTo() - caseSetList.size()));
					} else {
						caseSetList = caseSetList.stream()
								.filter(caseData -> caseData.getCaseStatus().getStatus().equalsIgnoreCase(getCaseListForServiceRequest.getCaseStatus()))
								.collect(Collectors.toList()).subList(getCaseListForServiceRequest.getLimitFrom(), getCaseListForServiceRequest.getLimitTo());
					}
				}
			}

			List<CaseSetForService> caseSetListForCount = new ArrayList<CaseSetForService>();

			// Filter cases list based on location Criteria
			if (getCaseListForServiceRequest.getLocationWiseFilterList() != null)
				caseSetList = filteredCaseSetListByLocations(getCaseListForServiceRequest.getCommunityId(),
						getCaseListForServiceRequest.getLocationWiseFilterList(), caseSetList);

			// Filter cases list based on registration Criteria
			if (getCaseListForServiceRequest.getFilterList() != null)
				caseSetList = filteredCaseSetList(getCaseListForServiceRequest, caseSetList);

			// Myrights specific development on location based cases

			if (getCaseListForServiceRequest.getNetworkFlag())
				caseSetList = filteredCaseSetListBasedOnNetworkFlag(getCaseListForServiceRequest, caseSetList);

			// Seperate cases based on the case status
			if (Objects.nonNull(caseSetList))
				return sortingCasesBasedOnStatus(caseSetList, getCaseListForServiceRequest, caseSetListForCount, tempCaseSetList, serviceNameMapping);
			else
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
	public List<GraphStatsForCaseSetServiceResponse> getGraphStatsForCaseSetServiceResponse(
			GraphStatsForCaseSetServiceRequest graphStatsForCaseSetServiceRequest, UserDTO userDTO) {

		logger.info("CaseSetServiceImpl - Inside getGraphStatsForCaseSetServiceResponse method");

		try {

			List<AnalyticCaseSetServiceDateWise> analyticCaseSetServiceDateWiseList = analyticCaseSetServiceDateWiseRepository
					.findByCommunityIdAndCreatedDateGreaterThanEqual(
							graphStatsForCaseSetServiceRequest.getCommunityId(), CommonUtils
									.getStartDateForLastGivenDays(graphStatsForCaseSetServiceRequest.getGivenDays()));

			if (Objects.nonNull(analyticCaseSetServiceDateWiseList) && analyticCaseSetServiceDateWiseList.size() > 0) {
				return getGraphDetailsForCaseSetService(analyticCaseSetServiceDateWiseList.stream()
						.map(AnalyticCaseSetServiceDateWise::getAnalyticCaseSetServiceDateWiseDTO)
						.collect(Collectors.toList()));
			}
			throw new NotFoundException(ErrorMessages.GRAPH_STATS_SERVICE_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GraphStatsForCaseSetServiceResponse> getGraphDetailsForCaseSetService(
			List<AnalyticCaseSetServiceDateWiseDTO> analyticCaseSetServiceDateWiseDTOList) {

		List<GraphStatsForCaseSetServiceResponse> newGraphStatsForCaseSetServiceResponseList = new LinkedList<GraphStatsForCaseSetServiceResponse>();

		for (AnalyticCaseSetServiceDateWiseDTO analyticCaseSetServiceDateWiseDTO : analyticCaseSetServiceDateWiseDTOList) {

			SimpleDateFormat format = new SimpleDateFormat("yyyy-MMM-dd");
			String submissionDate = format.format(analyticCaseSetServiceDateWiseDTO.getCreatedDate());

			GraphStatsForCaseSetServiceResponse graphStatsForCaseSetServiceResponse = new GraphStatsForCaseSetServiceResponse(
					submissionDate, analyticCaseSetServiceDateWiseDTO.getCaseStatus(),
					analyticCaseSetServiceDateWiseDTO.getTotalCount());
			newGraphStatsForCaseSetServiceResponseList.add(graphStatsForCaseSetServiceResponse);
		}

		return newGraphStatsForCaseSetServiceResponseList;
	}

	@Override
	public String changeCaseStatusForService(ChangeCaseStatusForServiceRequest changeCaseStatusForServiceRequest,
											 UserDTO userDTO) {

		logger.info("CaseServiceImpl - Inside changeCaseStatusForService method");

		try {
			Long caseSetId = changeCaseStatusForServiceRequest.getCaseSetId();
			String communityId = changeCaseStatusForServiceRequest.getCommunityId();

			if (caseSetId != 0L && caseSetServiceRepository.existsByIdAndCommunityId(caseSetId, communityId)) {

				CaseSetForService caseSetForService = caseSetServiceRepository.findByIdAndCommunityId(caseSetId, communityId);

				// adding previous case status to case history
				if (changeCaseStatusForServiceRequest.getPreviousCaseStatusId() == null) {
					changeCaseStatusForServiceRequest.setPreviousCaseStatusId(caseSetForService.getCaseStatus().getId());
				}

				CaseStatus previousCaseStatus = new CaseStatus();
				previousCaseStatus.setId(caseSetForService.getCaseStatus().getId());
				previousCaseStatus.setStatus(caseSetForService.getCaseStatus().getStatus());
				previousCaseStatus.setCreatedDate(caseSetForService.getCaseStatus().getCreatedDate());
				previousCaseStatus.setLastModifiedDate(new Date());
				previousCaseStatus.setEscalateTo(changeCaseStatusForServiceRequest.getCaseStatus().getEscalateTo());

				if (Objects.nonNull(caseSetForService.getCaseHistory())) {
					caseSetForService.getCaseHistory().get(caseSetForService.getCaseHistory().size() - 1)
							.setLastModifiedDate(new Date());
					caseSetForService.getCaseHistory().add(previousCaseStatus);
				} else {
					List<CaseStatus> caseHistory = new ArrayList<CaseStatus>();
					caseHistory.add(previousCaseStatus);
					caseSetForService.setCaseHistory(caseHistory);
				}

				// changing case status
				caseSetForService.setCaseStatus(changeCaseStatusForServiceRequest.getCaseStatus());
				caseSetForService.getCaseStatus().setCreatedDate(new Date());
				caseSetForService.getCaseStatus().setLastModifiedDate(new Date());
				caseSetForService.getCaseStatus().setEscalateTo(changeCaseStatusForServiceRequest.getCaseStatus().getEscalateTo());
				caseSetForService.getCaseStatus().setCaseResponderRoleId(changeCaseStatusForServiceRequest.getCaseStatus().getCaseResponderRoleId());

				LocationDetails locationDetails = caseSetForService.getLocationDetails();

				caseSetForService = new CaseSetForService(caseSetForService.getId(), caseSetForService.getCommunityId(),
						caseSetForService.getUserId(), caseSetForService.getCommunicationDetails(),
						caseSetForService.getServiceId(), caseSetForService.getServiceName(),
						caseSetForService.getLanguageId(), caseSetForService.getUserDetails(),
						caseSetForService.getCaseStatus(), caseSetForService.getCaseHistory(),
						caseSetForService.getQuestionResponse(),
						caseSetForService.getCaseReport() != null ? caseSetForService.getCaseReport() : null,
						caseSetForService.getCaseReadByAdmin(),
						caseSetForService.getCreatedBy() != null ? caseSetForService.getCreatedBy() : null,
						caseSetForService.getCreatedDate(),
						caseSetForService.getNearmeCaseIdDetails() != null ? caseSetForService.getNearmeCaseIdDetails() : null,
						caseSetForService.getNearmeDetails() != null ? caseSetForService.getNearmeDetails() : null,
						caseSetForService.getHealthWorkerId() != null ? caseSetForService.getHealthWorkerId() : null,
						caseSetForService.getHealthWorkerUsername() != null ? caseSetForService.getHealthWorkerUsername() : null,
						caseSetForService.getFeedbackType()!=null ? caseSetForService.getFeedbackType():null);


				caseSetForService.setLocationDetails(locationDetails);
				caseSetForService.setPostValidateStatus(changeCaseStatusForServiceRequest.getPostValidateStatus());

				// myright specific change
				if (changeCaseStatusForServiceRequest.getCommunityCaseCategoryList() != null
						&& !changeCaseStatusForServiceRequest.getCommunityCaseCategoryList().isEmpty()) {
					caseSetForService.setCaseCategory(changeCaseStatusForServiceRequest.getCommunityCaseCategoryList());
				}

				caseSetForService = save(caseSetForService);

				caseSetServiceAnalyticsUtils.updateCaseSetServiceAnalytics(
						modelMapper.map(caseSetForService, CaseSetForServiceDTO.class),
						changeCaseStatusForServiceRequest.getPreviousCaseStatusId());

				caseSetServiceAnalyticsUtils.updateCaseSetServiceQuestionAnswers(
						modelMapper.map(caseSetForService, CaseSetForServiceDTO.class),
						caseSetForService.getCaseStatus().getStatus());

				// to send notification to respective social media channel
				if (caseSetForService.getUserId() != null) {
					User user = userRepository.findByIdAndCommunityId(caseSetForService.getUserId(), communityId);

					if (user != null && user.getCommunicationDetails() != null
							&& user.getCommunicationDetails().getChannel() != null) {

						String channel = user.getCommunicationDetails().getChannel();

						String comments = "No Comments";

						if (changeCaseStatusForServiceRequest.getCaseStatus().getCaseStatusResponse() != null
								&& changeCaseStatusForServiceRequest.getCaseStatus().getCaseStatusResponse()
								.getComments() != null) {
							comments = changeCaseStatusForServiceRequest.getCaseStatus().getCaseStatusResponse()
									.getComments();
						}

						String facebookmessage = "The Administrator has "
								+ changeCaseStatusForServiceRequest.getCaseStatus().getStatus()
								+ " your issue reported on " + caseSetForService.getServiceName() + " by commenting "
								+ "\"" + comments + "\"";

						if (changeCaseStatusForServiceRequest.getNotificationMessage() != null) {
							facebookmessage = changeCaseStatusForServiceRequest.getNotificationMessage();
						}

						String whatsappmessage = "It seems that your issue with CaseId "
								+ changeCaseStatusForServiceRequest.getCaseSetId() + " has been "
								+ changeCaseStatusForServiceRequest.getCaseStatus().getStatus()
								+ ". The administrator has provided the following comments around the same. \r\n"
								+ comments + ".";

						if (changeCaseStatusForServiceRequest.getNotificationMessage() != null) {
							whatsappmessage = changeCaseStatusForServiceRequest.getNotificationMessage();
						}

						if (channel.equalsIgnoreCase("facebook") && user.getSocialUID() != null) {
							notificationsViaSocialChannelsUtility.sendNotificationUpdateViaFacebook(communityId, user.getSocialUID(),
									facebookmessage);
						}

						if (channel.equalsIgnoreCase("Whatsapp") && user.getSocialUID() != null) {
							notificationsViaSocialChannelsUtility.sendNotificationViaDialogue360(facebookmessage, user.getSocialUID(), user.getCommunityId());
						}

						if (channel.equalsIgnoreCase("telegram") && user.getSocialUID() != null) {
							notificationsViaSocialChannelsUtility.sendNotificationViaTelegram(communityId, user.getSocialUID(),
									facebookmessage);
						}
					}
				}

				return AppMessages.MSG_CHANGED_CASE_STATUS;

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

	public DownloadPdfReportResponse downloadPdfReportByCaseId(DownloadPdfReportRequest downloadPdfReportRequest,
															   UserDTO userDTO) {
		logger.info("CaseServiceImpl - Inside downloadPdfReportByCaseId method");
		try {

			logger.info("filePath " + casePdfPath);

			Community community = communityRepository.findById(downloadPdfReportRequest.getCommunityId()).get();
			String outputFilePdfPath = casePdfPath.concat(File.separator).concat("case_") + downloadPdfReportRequest.getCaseId() + "."
					+ community.getReportFormat();
			CaseSetForService caseSetForService = caseSetServiceRepository
					.findById(downloadPdfReportRequest.getCaseId()).get();

			if (Objects.nonNull(community) && Objects.nonNull(caseSetForService)) {
				Map<String, Object> variables = new HashMap<String, Object>();

				String templateFile = "pdf.html";
				if (downloadPdfReportRequest.getCommunityId().equalsIgnoreCase("fee5c0c217af285485abb2e583cb806c")) {
					templateFile = "updatedpdf.html";
				}
				SimpleDateFormat ft = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss aa");

				ft.setTimeZone(TimeZone.getTimeZone("GMT"));

				variables.put("communityName", community.getName());
				variables.put("communityEmail", community.getEmail());
				User user = userRepository.findByIdAndCommunityId(caseSetForService.getUserId(), caseSetForService.getCommunityId());
				if (user != null) {

					if (user.getProfile().getNickName() != null)
						variables.put("userName", user.getProfile().getNickName());
					else if (user.getUserName() != null)
						variables.put("userName", user.getUserName());
					else
						variables.put("userName", "Anonymous");
				}


				variables.put("caseId", String.valueOf(caseSetForService.getId()));
				if (!downloadPdfReportRequest.getAllInfo()) {
					if (downloadPdfReportRequest.getNickName() != null
							&& !downloadPdfReportRequest.getNickName().isEmpty())
						variables.put("raisedBy", downloadPdfReportRequest.getNickName());
					else
						variables.put("raisedBy", " ");
				} else {
					variables.put("raisedBy",
							caseSetForService.getUserId() != null ? caseSetForService.getUserId() : " ");
				}

				variables.put("createdAt",
						caseSetForService.getCreatedDate() != null ? ft.format(caseSetForService.getCreatedDate())
								: "");

				if (caseSetForService.getUserDetails() != null && caseSetForService.getUserDetails().getAddress() != null)
					variables.put("raisedAt", caseSetForService.getUserDetails().getAddress());
				else
					variables.put("raisedAt", "");

				if (downloadPdfReportRequest.getAllInfo())
					variables.put("allInfo", 1);
				else
					variables.put("allInfo", 0);

				variables.put("serviceName",
						caseSetForService.getServiceName() != null ? caseSetForService.getServiceName() : " ");

				variables.put("userId", String.valueOf(caseSetForService.getUserId()));

				variables.put("status", caseSetForService.getCaseStatus().getStatus());
				variables.put("address", caseSetForService.getLocationDetails().getAddress());

				variables.put("channel", caseSetForService.getCommunicationDetails() != null ? caseSetForService.getCommunicationDetails().getChannel() : "App");
				variables.put("facility", caseSetForService.getNearmeCaseIdDetails() != null ? caseSetForService.getNearmeCaseIdDetails().getName() : "");

				variables.put("caseSummary", getCaseSummary(caseSetForService));

				variables.put("caseSummarySize", getCaseSummary(caseSetForService).size());

				variables.put("caseComments",
						(caseSetForService.getCaseStatus().getCaseStatusResponse() != null
								&& caseSetForService.getCaseStatus().getCaseStatusResponse().getComments() != null)
								? caseSetForService.getCaseStatus().getCaseStatusResponse().getComments()
								: "");

				variables.put("questionResponsesListSize",
						caseSetForService.getQuestionResponse() != null ? caseSetForService.getQuestionResponse().size()
								: 0);
				if (caseSetForService.getQuestionResponse() != null
						&& caseSetForService.getQuestionResponse().size() > 0)
					variables.put("questionResponsesList",
							getQuestionResponseListResponses(caseSetForService.getQuestionResponse()));
				// code for chat messages
				ServerConfiguration serverConf = mongoTemplate.findById(downloadPdfReportRequest.getCommunityId(), ServerConfiguration.class, "server_configuration");

				if (serverConf != null) {
					String url = serverConf.getDatabaseURL() + "/";        // URL url = new
					BufferedReader reader = new BufferedReader(new InputStreamReader(((HttpURLConnection) (new URL(
							url + downloadPdfReportRequest.getCommunityId()
									+ "/discussionboard/" + String.valueOf(downloadPdfReportRequest.getCaseId()) + ".json"))
							.openConnection()).getInputStream(),
							Charset.forName("UTF-8")));
					StringBuilder sb = new StringBuilder();
					for (int c; (c = reader.read()) >= 0; )
						sb.append((char) c);
					String response = sb.toString();

					JSONObject json = JSONObject.fromObject(response);

					List<AdminUserChat> chatDetails = caseSetUtil.getChatMessagesList(json);

					variables.put("adminUserChatSize", chatDetails.size());

					variables.put("adminUserChat", chatDetails);
				}

				String htmlStr = HtmlGenerator.generate(casePdfPath, templateFile, variables);

				if ("pdf".equalsIgnoreCase(community.getReportFormat()))
					PdfGenerator.generate(htmlStr, outputFilePdfPath, casePdfPath, downloadPdfReportRequest.getCaseId());
				else
					DocGenerator.generate(htmlStr, outputFilePdfPath, casePdfPath, downloadPdfReportRequest.getCaseId());
				DownloadPdfReportResponse downloadPdfReportResponse = new DownloadPdfReportResponse();

				downloadPdfReportResponse.setMessage(outputFilePdfPath);
				downloadPdfReportResponse.setFileData(outputFilePdfPath != null ? fileToByteArray.encoder(outputFilePdfPath) : null);

				return downloadPdfReportResponse;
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


	private List<CasesQuestionDetails> getQuestionResponseListResponses(List<QuestionResponse> questionResponse) {
		List<CasesQuestionDetails> getQuestionResponseList = new ArrayList<CasesQuestionDetails>();
		for (QuestionResponse question : questionResponse) {
			CasesQuestionDetails casesQuestionDetails = new CasesQuestionDetails();
			casesQuestionDetails.setQuestionName(question.getQuestion());
			casesQuestionDetails.setInputType(question.getType());
			casesQuestionDetails.setOptions(question.getOptionMap());
			casesQuestionDetails.setSelectedResponse(question.getResponse().getValue());
			if (question.getDependentQuestionResponse() != null) {
				List<CasesQuestionDependentDetails> dependentDetailsList = new ArrayList<>();
				for (QuestionResponse dependent : question.getDependentQuestionResponse()) {
					CasesQuestionDependentDetails casesQuestionDependentDetails = new CasesQuestionDependentDetails();
					casesQuestionDependentDetails.setQuestionName(dependent.getQuestion());
					casesQuestionDependentDetails.setInputType(dependent.getType());
					casesQuestionDependentDetails.setOptions(dependent.getOptionMap());
					casesQuestionDependentDetails.setSelectedResponse(dependent.getResponse().getValue());
					if (dependent.getDependentQuestionResponse() != null) {
						List<CasesQuestionDependentDetails> secondLevelDependentDetailsList = new ArrayList<>();
						for (QuestionResponse secondLevelDependentQuestion : dependent.getDependentQuestionResponse()) {
							CasesQuestionDependentDetails secondLevelDependentDetails = new CasesQuestionDependentDetails();
							secondLevelDependentDetails.setQuestionName(secondLevelDependentQuestion.getQuestion());
							secondLevelDependentDetails.setInputType(secondLevelDependentQuestion.getType());
							secondLevelDependentDetails.setOptions(secondLevelDependentQuestion.getOptionMap());
							secondLevelDependentDetails.setSelectedResponse(secondLevelDependentQuestion.getResponse().getValue());
							secondLevelDependentDetailsList.add(secondLevelDependentDetails);
						}

						casesQuestionDependentDetails.setCasesQuestionDependentDetails(secondLevelDependentDetailsList);
					}
					dependentDetailsList.add(casesQuestionDependentDetails);
				}
				casesQuestionDetails.setCasesQuestionDependentDetails(dependentDetailsList);
			}

			getQuestionResponseList.add(casesQuestionDetails);
		}
		return getQuestionResponseList;

	}

	
	public CasesAndUserResposeForMap getCaseListForMap(GetCaseListForServiceRequest getCaseListForServiceRequest, UserDTO userDTO) {
	    logger.info("CaseServiceImpl - Inside getCaseListForMap method");

	    try {
	        List<BasicDBObject> caseList = new ArrayList<>();
	        Date fromDate = getCaseListForServiceRequest.getFrom();
	        Date toDate = getCaseListForServiceRequest.getTo();
	        Long languageId = getCaseListForServiceRequest.getLanguageId() == null ? 1 : getCaseListForServiceRequest.getLanguageId();

	        if (getCaseListForServiceRequest.getUserId() != null) {
	            caseList = (fromDate == null && toDate == null) ?
	                    caseSetServiceRepository.getCaseListForMapByUserIdAggregation(getCaseListForServiceRequest.getCommunityId(),
	                            getCaseListForServiceRequest.getUserId(), languageId) :
	                    caseSetServiceRepository.getCaseListForMapByUserIdAggregationWIthFilter(getCaseListForServiceRequest.getCommunityId(),
	                            getCaseListForServiceRequest.getUserId(), languageId, fromDate, toDate);
	        } else {
	            caseList = (fromDate == null && toDate == null) ?
	                    caseSetServiceRepository.getCaseListForMapByAggrgation(getCaseListForServiceRequest.getCommunityId()) :
	                    caseSetServiceRepository.getCaseListForMapByAggregationWithFilter(getCaseListForServiceRequest.getCommunityId(), fromDate, toDate);
	        }

	        CasesAndUserResposeForMap responseDTO = new CasesAndUserResposeForMap();
	        responseDTO.setCaseListForMap(caseList);
	        if (getCaseListForServiceRequest.getCommunityId().equals("6b35af9c8d47f9beebc5d0535dc09cd5")) {
	        	List<UserRegistrationHeatmapResponse> userList = new ArrayList<>();
	            userList = getUserRegistrationHeatmap(getCaseListForServiceRequest);
	            responseDTO.setUserListForMap(userList);
	        }

	        return responseDTO;
	    } catch (BaseException e) {
	        logger.error("Error occurred while fetching case list or user registration data: {}", e.getMessage());
	        throw e;
	    } catch (Exception e) {
	        logger.error("Unexpected error occurred: {}", e.getMessage());
	        throw new InternalServerException("Internal server error while fetching map data");
	    }
	}

	
	private List<UserRegistrationHeatmapResponse> getUserRegistrationHeatmap(GetCaseListForServiceRequest request) {
	    Query questionQuery = new Query();
	    questionQuery.addCriteria(Criteria.where("commonIdentifier").is("District")
	            .and("communityId").is(request.getCommunityId()));
	    RegistrationDependentQuestions questionData = mongoTemplate.findOne(questionQuery, RegistrationDependentQuestions.class);

	    if (questionData == null) {
	        throw new RuntimeException("District question not found for communityId: " + request.getCommunityId());
	    }

	    Long questionId = questionData.getSubQuestionId();

	    Query userQuery = new Query();
	    userQuery.addCriteria(Criteria.where("registrationInfoList.registrationInfo.dependentQuestionsList.questionId").is(questionId) );
	    List<UserRegistrationInfo> userRegistrationInfos = mongoTemplate.find(userQuery, UserRegistrationInfo.class);

	    Query translationQuery = new Query();
	    translationQuery.addCriteria(Criteria.where("communityId").is(request.getCommunityId())
	            .and("labelType").is("Dashboard"));
	    Translations translationData = mongoTemplate.findOne(translationQuery, Translations.class);

	    final Map<String, String> districtCoordinates = new HashMap<>();
	    if (translationData != null && translationData.getLabel() != null) {
	        Map<String, String> labels = translationData.getLabel();
	        for (Map.Entry<String, String> entry : labels.entrySet()) {
	            String cleanKey = entry.getKey().replaceAll("_$", "");
	            districtCoordinates.put(cleanKey, entry.getValue());
	        }
	    }

	    List<UserRegistrationHeatmapResponse> responseList = new ArrayList<>();

	    for (UserRegistrationInfo userInfo : userRegistrationInfos) {
	        if (userInfo.getRegistrationInfoList() != null) {
	            for (RegistrationInfo registrationInfo : userInfo.getRegistrationInfoList().getRegistrationInfo()) {
	                for (RegistrationInfo dependentQuestion : registrationInfo.getDependentQuestionsList()) {
	                    if (dependentQuestion.getQuestionId().equals(questionId.intValue())) {
	                        for (String selectedOption : dependentQuestion.getResponse()) {
	                                int selectedOptionId = Integer.parseInt(selectedOption);

	                                String districtName = dependentQuestion.getOptionMap().get(selectedOptionId);

	                                List<Double> coordinates = null;
	                                if (districtCoordinates.containsKey(districtName)) {
	                                    String coord = districtCoordinates.get(districtName);
	                                    String[] coordParts = coord.split(",");
	                                    coordinates = Arrays.asList(
	                                        Double.parseDouble(coordParts[0]),
	                                        Double.parseDouble(coordParts[1])
	                                    );
	                                }

	                                if (coordinates == null) {
	                                    coordinates = Arrays.asList(0.0, 0.0);
	                                }

	                                UserRegistrationHeatmapResponse response = new UserRegistrationHeatmapResponse();
	                                response.setUserId(userInfo.getUserId());
	                                response.setUserType(userInfo.getUserType());
	                                response.setLocation(districtName);
	                                response.setCoordinates(coordinates);

	                                responseList.add(response);

	                          
	                        }
	                    }
	                }
	            }
	        }
	    }

	    

	    return responseList;
	}
	
	
	public List<CasesQuestionOption> getQuestionResponseList(List<QuestionResponse> questionResponseList) {
		List<CasesQuestionOption> getQuestionResponseList = new ArrayList<CasesQuestionOption>();
		try {
			for (int i = 0; i < questionResponseList.size(); i++) {
				CasesQuestionOption casesQuestionOption = new CasesQuestionOption();

				List<String> values = new ArrayList<String>();

				String question = questionResponseList.get(i).getQuestion();
				if (question != null) {
					casesQuestionOption.setQuestionName(new String(question.getBytes("UTF-8")));
				} else {
					casesQuestionOption.setQuestionName(null);
				}

				if (questionResponseList.get(i).getType().equalsIgnoreCase("text")
						|| questionResponseList.get(i).getType().equalsIgnoreCase("number")) {
					if (questionResponseList.get(i).getResponse().getValue().size() > 0) {
						values.add(new String(
								questionResponseList.get(i).getResponse().getValue().getString(0).getBytes("UTF-8")));
					} else {
						values.add("");
					}
				} else {
					for (Entry<String, String> entry : questionResponseList.get(i).getOptionMap().entrySet()) {
						for (int k = 0; k < questionResponseList.get(i).getResponse().getValue().size(); k++) {
							if (entry.getKey()
									.equals(questionResponseList.get(i).getResponse().getValue().get(k).toString())) {
								values.add(new String(entry.getValue().getBytes("UTF-8")));
							}
						}

					}
				}
				casesQuestionOption.setOptions(values);

				getQuestionResponseList.add(casesQuestionOption);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return getQuestionResponseList;

	}

	@Override
	public List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityId(
			GetServiceAnalysisByCommunityIdRequest getServiceAnalysisByCommunityIdRequest, UserDTO userDTO) {

		logger.info("CaseServiceImpl - Inside getServiceAnalysisByCommunityId method");

		try {
			UserQuestionLinking userQuestionLinking = null;
			if (userQuestionLinkingRepository.existsById(1l))
				userQuestionLinking = userQuestionLinkingRepository.findById(1l).get();

			List<User> userList = userRepository
					.findByCommunityIdAndIsActiveTrue(getServiceAnalysisByCommunityIdRequest.getCommunityId());
			Map<Long, User> userMap = new HashMap<Long, User>();
			List<Long> userIdRoleTypeWise = new ArrayList<>();   //pakistan specific change
			for (User user : userList) {
				userMap.put(user.getId(), user);
				if (getServiceAnalysisByCommunityIdRequest.getRoleType() != null && getServiceAnalysisByCommunityIdRequest.getRoleType().size() > 0) {
					if (getServiceAnalysisByCommunityIdRequest.getRoleType().contains(user.getRoleType())) {
						userIdRoleTypeWise.add(user.getId());
					}
				}
			}
			List<GetServiceAnalysisByCommunityIdResponse> serviceAnalysisList = new ArrayList<GetServiceAnalysisByCommunityIdResponse>();
			List<CaseSetForService> caseList = new ArrayList<>();
			if (getServiceAnalysisByCommunityIdRequest.getServiceId() != null && userIdRoleTypeWise != null && !userIdRoleTypeWise.isEmpty()) {
				caseList = caseSetServiceRepository.findByCommunityIdAndServiceIdAndIsActiveIsTrueAndUserIdInOrderByIdDesc(getServiceAnalysisByCommunityIdRequest.getCommunityId(), getServiceAnalysisByCommunityIdRequest.getServiceId(), userIdRoleTypeWise);

			} else if (getServiceAnalysisByCommunityIdRequest.getServiceId() != null) {
				caseList = caseSetServiceRepository.findByCommunityIdAndServiceIdAndIsActiveIsTrueOrderByIdDesc(getServiceAnalysisByCommunityIdRequest.getCommunityId(), getServiceAnalysisByCommunityIdRequest.getServiceId());
			} else if (userIdRoleTypeWise != null && !userIdRoleTypeWise.isEmpty()) {
				caseList = caseSetServiceRepository.findByCommunityIdAndIsActiveIsTrueAndUserIdInOrderByIdDesc(getServiceAnalysisByCommunityIdRequest.getCommunityId(), userIdRoleTypeWise);
			} else {
				caseList = caseSetServiceRepository.findByCommunityIdAndIsActiveIsTrueOrderByIdDesc(getServiceAnalysisByCommunityIdRequest.getCommunityId());
			}
			List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(getServiceAnalysisByCommunityIdRequest.getCommunityId(), getServiceAnalysisByCommunityIdRequest.getLanguageId());

			Map<String, Map<String, List<ServiceQuestions>>> questionsMap = new HashMap<>();
			Map<String, Map<String, List<ServiceQuestions>>> tempQuestionsMap = new HashMap<>();
			Set<Long> serviceQuesIds = new HashSet<>();

			for (ServiceQuestions sq : serviceQuestionsList) {
				serviceQuesIds.add(sq.getServiceQuestionId());
			}
			List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository.findByQuestionIdInAndLanguageIdAndIsActiveIsTrue(serviceQuesIds, getServiceAnalysisByCommunityIdRequest.getLanguageId());
			logger.info("List for Dependent Question size {}", serviceDependentQuestionsList.size());
			createServiceQuestionMap(serviceQuestionsList, questionsMap, tempQuestionsMap);
			GetCaseDetailsForServiceRequest getCaseDetailsForServiceRequest = new GetCaseDetailsForServiceRequest();
			getCaseDetailsForServiceRequest.setSelectedLanguage(getServiceAnalysisByCommunityIdRequest.getLanguageId());
			getCaseDetailsForServiceRequest.setParentQuestionResponseFlag(getServiceAnalysisByCommunityIdRequest.getParentQuestionResponseFlag());
			getCaseDetailsForServiceRequest.setDependentQuestionResponseFlag(getServiceAnalysisByCommunityIdRequest.getDependentQuestionResponseFlag());
			getCaseDetailsForServiceRequest.setServiceId(getServiceAnalysisByCommunityIdRequest.getServiceId());
			Query healthWorkerQuery = new Query(
					Criteria.where("communityId").is(getServiceAnalysisByCommunityIdRequest.getCommunityId())
							.and("userName").ne(null)
			);

			List<User> healthWorkers = mongoTemplate.find(healthWorkerQuery, User.class);

			Map<Long, String> healthWorkerIdUsernameMap = healthWorkers.stream()
					.collect(Collectors.toMap(User::getId, User::getUserName));

			for (CaseSetForService caseSetForService : caseList) {
				GetServiceAnalysisByCommunityIdResponse getServiceAnalysis = new GetServiceAnalysisByCommunityIdResponse();
				getCaseDetailsForServiceRequest.setLanguageId(caseSetForService.getLanguageId());


				List<ServiceQuestions> serviceQuestionList = new ArrayList<>();
				for (Entry<String, Map<String, List<ServiceQuestions>>> entry : questionsMap.entrySet()) {
					if (entry.getKey().equalsIgnoreCase(String.valueOf(caseSetForService.getServiceId()))) {
						serviceQuestionList = entry.getValue().get(String.valueOf(getServiceAnalysisByCommunityIdRequest.getLanguageId()));
					}
				}

				CaseSetForService caseSet1 = translationUtil.translateToSelectedLanguage(getCaseDetailsForServiceRequest,
						caseSetForService, serviceQuestionList, serviceDependentQuestionsList);
				if (getServiceAnalysisByCommunityIdRequest.getQuestionResponseAnalysisFlag()) {
					//4.2 setQuestionResponse using caseset created
					getServiceAnalysis.setQuestionResponseAnalysis(questionResponseAnalysis(caseSet1.getQuestionResponse()));
				}
				if (userQuestionLinking != null && getServiceAnalysisByCommunityIdRequest.getNetworkDataFlag())
					getServiceAnalysis.setNetworkCode(getNetworkCode(caseSetForService.getCommunityId(),
							caseSetForService.getUserId(), userQuestionLinking.getQuestionId(),
							getServiceAnalysisByCommunityIdRequest.getLanguageId()));
				User userDetails = userMap.get(caseSetForService.getUserId());
				getServiceAnalysis.setNickName((userDetails != null && userDetails.getProfile() != null)
						? (userDetails.getProfile().getNickName() != null ? userDetails.getProfile().getNickName()
						: null)
						: null);
				if (getServiceAnalysisByCommunityIdRequest.getTownshipDataFlag())
					getServiceAnalysis.setTownship((userDetails != null && userDetails.getUserLocationDetails() != null)
							? getTownship(userDetails.getUserLocationDetails())
							: null);
				getServiceAnalysis.setCaseId(caseSetForService.getId());
				getServiceAnalysis.setUserId(caseSetForService.getUserId());
				getServiceAnalysis.setCommunityId(caseSetForService.getCommunityId());
				getServiceAnalysis.setUserName((caseSetForService.getUserDetails() != null
						&& caseSetForService.getUserDetails().getUserName() != null)
						? caseSetForService.getUserDetails().getUserName()
						: null);
				getServiceAnalysis.setCreatedDate(caseSetForService.getCreatedDate());
				getServiceAnalysis.setServiceId(caseSetForService.getServiceId());
				getServiceAnalysis.setServiceName(caseSet1.getServiceName());
				getServiceAnalysis.setCaseStatus((caseSetForService.getCaseStatus() != null && caseSetForService.getCaseStatus().getStatus() != null) ? caseSetForService.getCaseStatus().getStatus() : null);

				getServiceAnalysis.setLanguageId(caseSetForService.getLanguageId());
				getServiceAnalysis.setChannelType(
						(caseSetForService.getCommunicationDetails() != null && caseSetForService.getCommunicationDetails().getChannel() != null) ? caseSetForService.getCommunicationDetails().getChannel() : null);
				getServiceAnalysis.setCaseCategory(
						caseSetForService.getCaseCategory() != null ? caseSetForService.getCaseCategory() : null);
				if (getServiceAnalysisByCommunityIdRequest.getLocationDetailsFlag())
					getServiceAnalysis.setLocationDetails(
							caseSetForService.getLocationDetails() != null ? caseSetForService.getLocationDetails() : null);
				if (getServiceAnalysisByCommunityIdRequest.getCaseHistoryFlag())
					getServiceAnalysis.setCaseHistory(
							caseSetForService.getCaseHistory() != null ? caseSetForService.getCaseHistory() : null);
				getServiceAnalysis.setCaseReport(
						caseSetForService.getCaseReport() != null ? caseSetForService.getCaseReport() : null);

				getServiceAnalysis.setLastModifiedDate(
						caseSetForService.getLastModifiedDate() != null ? caseSetForService.getLastModifiedDate()
								: new Date());
				getServiceAnalysis.setCompleteCaseStatus(caseSetForService.getCaseStatus() != null ? caseSetForService.getCaseStatus() : null);
				getServiceAnalysis.setHealthWorkerId(caseSetForService.getHealthWorkerId() != null ? caseSetForService.getHealthWorkerId() : null);
				getServiceAnalysis.setHealthWorkerUsername(healthWorkerIdUsernameMap.get(caseSetForService.getHealthWorkerId()) != null ?
						healthWorkerIdUsernameMap.get(caseSetForService.getHealthWorkerId()) : null);
				//4.2 get userdetails from userMap(from 2.1) and set nicknameField in serviceAnalyistList
				serviceAnalysisList.add(getServiceAnalysis);

			}
			// Filter based on location list
			if (getServiceAnalysisByCommunityIdRequest.getLocationWiseFilterList() != null) {
				serviceAnalysisList = filterLocationWiseForServiceAnalysis(getServiceAnalysisByCommunityIdRequest,
						serviceAnalysisList, caseList);
			}
			// Filters based on user registration info
			if (getServiceAnalysisByCommunityIdRequest.getFilterList() != null) {

				serviceAnalysisList = filterRegistrationWiseForServiceAnalysis(getServiceAnalysisByCommunityIdRequest,
						serviceAnalysisList);
			}
			return serviceAnalysisList;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void createServiceQuestionMap(List<ServiceQuestions> serviceQuestionsList,
										  Map<String, Map<String, List<ServiceQuestions>>> questionsMap,
										  Map<String, Map<String, List<ServiceQuestions>>> tempQuestionsMap) {
		for (ServiceQuestions sq : serviceQuestionsList) {
			String serviceId = String.valueOf(sq.getServiceId());
			String languageId = String.valueOf(sq.getLanguageId());

// Retrieve or initialize the language-wise question map
			Map<String, List<ServiceQuestions>> langWiseQues = tempQuestionsMap.getOrDefault(serviceId,
					new HashMap<>());

			List<ServiceQuestions> questionsForLanguage = langWiseQues.getOrDefault(languageId, new ArrayList<>());

			questionsForLanguage.add(sq);
			langWiseQues.put(languageId, questionsForLanguage);

			questionsMap.put(serviceId, langWiseQues);
		}

		tempQuestionsMap.putAll(questionsMap);
	}

	private String getTownship(UserLocationDetails userLocationDetails) {
		StringBuilder response = new StringBuilder();
		try {
			if (userLocationDetails.getCityId() != null && !userLocationDetails.getCityId().isEmpty()) {
				List<MasterCity> cityNames = masterCityRepository.findByIdInAndIsactiveTrue(userLocationDetails.getCityId());
				if (cityNames != null && !cityNames.isEmpty()) {
					response.append(cityNames.stream().map(MasterCity::getName).collect(Collectors.joining(",")));
				}
			} else if (userLocationDetails.getProvinceId() != null && !userLocationDetails.getProvinceId().isEmpty()) {
				List<MasterProvince> provinceNames = masterProvinceRepository.findByProvinceidIn(userLocationDetails.getProvinceId());
				if (provinceNames != null && !provinceNames.isEmpty()) {
					response.append(provinceNames.stream().map(MasterProvince::getProvincename).collect(Collectors.joining(",")));
				}
			} else if (userLocationDetails.getCountryId() != null) {
				List<MasterCountry> countryNames = masterCountryRepository.findByCountryid(userLocationDetails.getCountryId());
				if (countryNames != null && !countryNames.isEmpty()) {
					response.append(countryNames.stream().map(MasterCountry::getCountryname).collect(Collectors.joining(",")));
				}
			}
		} catch (Exception e) {
			logger.error("Error fetching township details", e);
		}
		return response.toString();
	}
	@Override
	public List<GetServiceInfoForDashboardUsingCommunityIdResponse> getServiceInfoForDashboardUsingCommunityId(
			GetServiceInfoForDashboardUsingCommunityIdRequest getServiceInfoForDashboardUsingCommunityIdRequest,
			UserDTO userDTO) {

		logger.info("CaseServiceImpl - Inside getServiceInfoForDashboardUsingCommunityId method");

		try {

			if (getServiceInfoForDashboardUsingCommunityIdRequest.getCommunityId() != null) {

				List<CaseSetForService> listOfCaseSetForService = caseSetServiceRepository
						.findByCommunityIdOrderByServiceId(
								getServiceInfoForDashboardUsingCommunityIdRequest.getCommunityId());

				Set<Long> serviceId = new HashSet<Long>();

				Set<Long> userId = new HashSet<Long>();

				List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageId(
						getServiceInfoForDashboardUsingCommunityIdRequest.getCommunityId(),
						getServiceInfoForDashboardUsingCommunityIdRequest.getLanguageId() != null
								? getServiceInfoForDashboardUsingCommunityIdRequest.getLanguageId()
								: 1);

				Map<Long, String> serviceNameMapping = new HashMap<Long, String>();

				for (MasterService masterService : masterServiceList) {
					serviceNameMapping.put(masterService.getServiceId(), masterService.getName());
				}

				List<MasterService> masterServices = masterServiceRepository
						.findByCommunityIdAndLanguageIdAndIsActiveTrue(
								getServiceInfoForDashboardUsingCommunityIdRequest.getCommunityId(),
								getServiceInfoForDashboardUsingCommunityIdRequest.getLanguageId());

				Map<String, GetServiceInfoForDashboardUsingCommunityIdResponse> countMap = new HashMap<String, GetServiceInfoForDashboardUsingCommunityIdResponse>();

				listOfCaseSetForService.forEach(service -> {
					if (service.getServiceId() != null && service.getUserId() != null)
						if (countMap.containsKey(service.getServiceId() + "_" + service.getUserId())) {
							GetServiceInfoForDashboardUsingCommunityIdResponse getServiceInfoForDashboardUsingCommunityIdResponse = countMap
									.get(service.getServiceId() + "_" + service.getUserId());
							getServiceInfoForDashboardUsingCommunityIdResponse.setNumberOfUsers(
									getServiceInfoForDashboardUsingCommunityIdResponse.getNumberOfUsers() + 1);
							countMap.put(service.getServiceId() + "_" + service.getUserId(),
									getServiceInfoForDashboardUsingCommunityIdResponse);
						} else {
							MasterService masterService = masterServices.stream()
									.filter(ms -> ms.getServiceId().equals(service.getServiceId())).findFirst()
									.orElse(null);
							if (masterService != null) {
								GetServiceInfoForDashboardUsingCommunityIdResponse getServiceInfoForDashboardUsingCommunityIdResponse = new GetServiceInfoForDashboardUsingCommunityIdResponse();
								getServiceInfoForDashboardUsingCommunityIdResponse
										.setServiceId(masterService.getServiceId());
								getServiceInfoForDashboardUsingCommunityIdResponse
										.setServiceName(masterService.getName());
								getServiceInfoForDashboardUsingCommunityIdResponse.setNumberOfUsers(1L);
								countMap.put(service.getServiceId() + "_" + service.getUserId(),
										getServiceInfoForDashboardUsingCommunityIdResponse);
							}
						}
				});
				return countMap.values().stream().collect(Collectors.toList());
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
	public List<GetApplicantDetailsByServiceId> getApplicantDetailsByServiceId(
			GetApplicantByServiceRequest getApplicantByServiceRequest, UserDTO userDTO) {

		logger.info("CaseServiceImpl - Inside getApplicantDetailsByServiceId method");

		try {

			if (Objects.nonNull(getApplicantByServiceRequest)) {

				List<CaseSetForService> caseList = caseSetServiceRepository.findByCommunityIdAndServiceId(
						getApplicantByServiceRequest.getCommunityId(), getApplicantByServiceRequest.getServiceId());

				List<GetApplicantDetailsByServiceId> applicantDetailsList = new ArrayList<GetApplicantDetailsByServiceId>();

				Set<Integer> userSet = new HashSet<Integer>();

				for (CaseSetForService caseSet : caseList) {
					if (!userSet.contains(caseSet.getUserId().intValue())) {
						User user = userRepository.findById(caseSet.getUserId()).get();

						GetApplicantDetailsByServiceId getApplicantDetailsByServiceId = new GetApplicantDetailsByServiceId();

						getApplicantDetailsByServiceId.setServiceId(caseSet.getServiceId());
						getApplicantDetailsByServiceId.setServiceName(caseSet.getServiceName());
						getApplicantDetailsByServiceId.setCaseId(caseSet.getId());
						getApplicantDetailsByServiceId.setUserId(user.getId());
						getApplicantDetailsByServiceId.setUserName(user.getUserName());
						getApplicantDetailsByServiceId.setUserType(user.getUserType());
						getApplicantDetailsByServiceId.setRoleId(user.getRoleId());
						getApplicantDetailsByServiceId.setRoleType(user.getRoleType());
						getApplicantDetailsByServiceId.setSerialNumber(
								user.getDeviceDetails() != null ? user.getDeviceDetails().getSerialNumber() : null);
						getApplicantDetailsByServiceId.setFcmId(
								user.getCommunicationDetails() != null ? user.getCommunicationDetails().getFcmId()
										: null);

						getApplicantDetailsByServiceId.setCountry(
								user.getLocationDetails() != null ? user.getLocationDetails().getCountry() : null);
						getApplicantDetailsByServiceId.setProfile(user.getProfile());
						getApplicantDetailsByServiceId.setLocationDetails(user.getLocationDetails());

						if (userRegistrationInfoRepository.findByUserId(user.getId()) != null)
							getApplicantDetailsByServiceId
									.setRegistrationDetails(sortingRegistrationResponse(userRegistrationInfoRepository
											.findByUserId(user.getId()).getRegistrationInfoList()));
						else
							getApplicantDetailsByServiceId.setRegistrationDetails(null);

						if (analyticCaseSetServiceQuestionAnswersRepostiory.findByCaseId(caseSet.getId()) != null)
							getApplicantDetailsByServiceId
									.setCaseResponse(analyticCaseSetServiceQuestionAnswersRepostiory
											.findByCaseId(caseSet.getId()).getQuestionResponseAnalysis());
						else
							getApplicantDetailsByServiceId.setCaseResponse(null);

						getApplicantDetailsByServiceId.setOnboardingDate(user.getCreatedDate());

						applicantDetailsList.add(getApplicantDetailsByServiceId);

						userSet.add(caseSet.getUserId().intValue());

					}
				}
				return applicantDetailsList;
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
	public JSONArray getFilerByLocationForCommunityId(
			GetFilterByLocationForCommunityRequest getFilterByLocationForCommunityRequest, UserDTO userDTO) {

		logger.info("CaseServiceImpl - Inside getFilerByLocationForCommunityId method");

		try {
			Map<String, Map<String, Set<String>>> countryMap = new HashMap<String, Map<String, Set<String>>>();
			Map<String, Set<String>> provinceMap = new HashMap<String, Set<String>>();
			Set<String> districtList = new HashSet<String>();
			List<BasicDBObject> listLocation = caseSetServiceRepository.getLocationFilter(getFilterByLocationForCommunityRequest.getCommunityId());
			for (BasicDBObject obj : listLocation) {
				if (countryMap.containsKey(obj.get("country")))
					provinceMap = countryMap.get(obj.get("country"));
				else
					provinceMap = new HashMap<String, Set<String>>();

				if (provinceMap.containsKey(obj.get("province")))
					districtList = provinceMap.get(obj.get("province"));
				else
					districtList = new HashSet<String>();

				if (obj.get("district") != null)
					districtList.add((obj.get("district").toString()));

				if (obj.get("province") != null)
					provinceMap.put((obj.get("province").toString()), districtList);
				if (obj.get("country") != null)
					countryMap.put(obj.get("country").toString(), provinceMap);


			}

			JSONArray locationList = new JSONArray();

			if (getFilterByLocationForCommunityRequest.getLevelId() != null) {

				if (getFilterByLocationForCommunityRequest.getLevelId() == 2)
					locationList.add(countryMap);
				else if (getFilterByLocationForCommunityRequest.getLevelId() == 4) {
					for (Entry<String, Map<String, Set<String>>> entry : countryMap.entrySet())
						locationList.add(entry.getValue());
				}
			} else
				locationList.add(countryMap);

			return locationList;

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}


	private List<QuestionResponseAnalysis> sortingRegistrationResponse(RegistrationInfoList registrationInfoList) {

		List<QuestionResponseAnalysis> questionResponseAnalysisList = new ArrayList<QuestionResponseAnalysis>();
		for (RegistrationInfo registrationInfo : registrationInfoList.getRegistrationInfo()) {

			QuestionResponseAnalysis questionResponseAnalysis = new QuestionResponseAnalysis();
			questionResponseAnalysis.setQuestionId((long) registrationInfo.getQuestionId());
			questionResponseAnalysis.setQuestionName(registrationInfo.getName());

			List<String> responseValues = new ArrayList<String>();
			for (Integer i = 0; i < registrationInfo.getResponse().size(); i++) {

				if (isInteger(registrationInfo.getResponse().get(i).toString())) {
					if (registrationInfo.getOptionMap() != null && registrationInfo.getOptionMap()
							.containsKey(Integer.valueOf(registrationInfo.getResponse().get(i).toString())))
						responseValues.add(registrationInfo.getOptionMap()
								.get(Integer.valueOf(registrationInfo.getResponse().get(i).toString())));
					else
						responseValues.add((String) registrationInfo.getResponse().get(i));
				} else
					responseValues.add((String) registrationInfo.getResponse().get(i));

			}

			questionResponseAnalysis.setResponse(responseValues);
			questionResponseAnalysisList.add(questionResponseAnalysis);
		}

		return questionResponseAnalysisList;

	}

	private Set<Long> userListBasedOnFilters(List<FilterCriteriaBasedOnRegistration> filterList,
											 Map<Integer, Map<Object, Set<Long>>> filteredQuestionsAndUserList) {

		Set<Long> distinctUsers = new HashSet<Long>();

		Set<Long> optionWiseUsers = new HashSet<Long>();

		Boolean firstTime = true;
		for (FilterCriteriaBasedOnRegistration filterCriteriaBasedOnRegistration : filterList) {

			Map<Object, Set<Long>> optionsAndUserList = new HashMap<Object, Set<Long>>();

			optionWiseUsers = new HashSet<Long>();

			if (filteredQuestionsAndUserList.containsKey(filterCriteriaBasedOnRegistration.getQuestionId()))
				optionsAndUserList = filteredQuestionsAndUserList
						.get(filterCriteriaBasedOnRegistration.getQuestionId());

			if (filterCriteriaBasedOnRegistration.getOptions() != null
					&& filterCriteriaBasedOnRegistration.getOptions().size() > 0) {

				for (Integer i : filterCriteriaBasedOnRegistration.getOptions()) {

					if (optionsAndUserList.containsKey(i))
						optionWiseUsers = optionsAndUserList.get(i);
				}
			} else if (filterCriteriaBasedOnRegistration.getResponseOptions() != null
					&& filterCriteriaBasedOnRegistration.getResponseOptions().size() > 0) {
				for (Object obj : filterCriteriaBasedOnRegistration.getResponseOptions()) {
					if (optionsAndUserList.containsKey(obj))
						optionWiseUsers = optionsAndUserList.get(obj);
				}
			}

			if (!firstTime && distinctUsers != null && distinctUsers.size() > 0) {
				Set<Long> tempSet = distinctUsers;
				distinctUsers = new HashSet<Long>();
				for (Long l : optionWiseUsers)
					if (tempSet.contains(l))
						distinctUsers.add(l);
			} else if (firstTime)
				distinctUsers.addAll(optionWiseUsers);

			firstTime = false;
		}

		return distinctUsers;
	}

	private Map<Integer, Map<Object, Set<Long>>> filterQuestionsOptionsAndUsers(
			List<UserRegistrationInfo> registrationInfoList) {

		Map<Integer, Map<Object, Set<Long>>> questionOptions = new LinkedHashMap<>();

		for (UserRegistrationInfo userRegistrationInfo : registrationInfoList) {

			if (userRegistrationInfo.getRegistrationInfoList() != null
					&& userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo() != null
					&& userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo().size() > 0) {

				for (RegistrationInfo registrationInfo : userRegistrationInfo.getRegistrationInfoList()
						.getRegistrationInfo()) {

					questionOptions = questionOptionHirerachy(questionOptions, userRegistrationInfo, registrationInfo);

				}
			}
		}

		return questionOptions;
	}

	private Map<Integer, Map<Object, Set<Long>>> questionOptionHirerachy(
			Map<Integer, Map<Object, Set<Long>>> questionOptions, UserRegistrationInfo userRegistrationInfo,
			RegistrationInfo registrationInfo) {

		Set<Long> responseUserList = new HashSet<Long>();
		Map<Object, Set<Long>> usersListBasedOnOptions = new HashMap<Object, Set<Long>>();

		if (questionOptions.containsKey(registrationInfo.getQuestionId()))
			usersListBasedOnOptions = questionOptions.get(registrationInfo.getQuestionId());
		else
			usersListBasedOnOptions = new LinkedHashMap<Object, Set<Long>>();

		for (Integer i = 0; i < registrationInfo.getResponse().size(); i++) {

			responseUserList = new HashSet<Long>();

			if (registrationInfo.getQuestionType() != null
					&& registrationInfo.getQuestionType().equalsIgnoreCase("text")) {

				if (usersListBasedOnOptions.containsKey(registrationInfo.getResponse().get(i)))
					responseUserList = usersListBasedOnOptions.get(registrationInfo.getResponse().get(i));

				responseUserList.add(userRegistrationInfo.getUserId());
				usersListBasedOnOptions.put(registrationInfo.getResponse().get(i), responseUserList);
			} else {
				if (registrationInfo.getResponse().get(i).toString().length() < 3) {

					if (isInteger(registrationInfo.getResponse().get(i).toString())) {

						if (usersListBasedOnOptions
								.containsKey(Integer.valueOf(registrationInfo.getResponse().get(i).toString())))
							responseUserList = usersListBasedOnOptions
									.get(Integer.valueOf(registrationInfo.getResponse().get(i).toString()));

						responseUserList.add(userRegistrationInfo.getUserId());
						usersListBasedOnOptions.put(Integer.valueOf(registrationInfo.getResponse().get(i).toString()),
								responseUserList);
					}
				}

			}
		}
		questionOptions.put(registrationInfo.getQuestionId(), usersListBasedOnOptions);

		if (registrationInfo.getDependentQuestionsList() != null
				&& registrationInfo.getDependentQuestionsList().size() > 0) {

			for (RegistrationInfo ChildRegistrationInfo : registrationInfo.getDependentQuestionsList()) {
				questionOptions = questionOptionHirerachy(questionOptions, userRegistrationInfo, ChildRegistrationInfo);
			}
		}

		return questionOptions;
	}

	private Set<Long> filterUsersByRegistrationInfo(List<FilterCriteriaBasedOnRegistration> filterList,
													Set<Long> userIds, String communityId) {

		Map<Integer, Map<Object, Set<Long>>> filteredQuestionsAndUserList = new HashMap<Integer, Map<Object, Set<Long>>>();

		Set<Long> filteredUserList = new HashSet<Long>();

		List<UserRegistrationInfo> registrationInfoList = userRegistrationInfoRepository
				.findByCommunityIdAndUserIdIn(communityId, userIds);

		filteredQuestionsAndUserList = filterQuestionsOptionsAndUsers(registrationInfoList);
		filteredUserList = userListBasedOnFilters(filterList, filteredQuestionsAndUserList);

		return filteredUserList;
	}

	private GetCaseListForInboxResponse sortingCasesBasedOnStatus(List<CaseSetForService> caseSetList,
																  GetCaseListForServiceRequest getCaseListForServiceRequest, List<CaseSetForService> caseSetListForCount, List<CaseSetForService> tempListForCount, Map<Long, String> serviceNameMapping) {
		GetCaseListForInboxResponse getCaseListForInboxResponse = new GetCaseListForInboxResponse();

		if (getCaseListForServiceRequest.getLoadAllData()) {
			getCaseListForInboxResponse = loadAllData(caseSetList, getCaseListForServiceRequest, serviceNameMapping);
		} else {
			getCaseListForInboxResponse = loadSpecificData(caseSetList, getCaseListForServiceRequest, caseSetListForCount, tempListForCount, serviceNameMapping);
		}
		return getCaseListForInboxResponse;

	}


	private List<CaseSetForService> filteredCaseSetList(GetCaseListForServiceRequest getCaseListForServiceRequest,
														List<CaseSetForService> caseSetList) {

		Set<Long> userIds = new HashSet<Long>();

		caseSetList.stream().forEach(i -> userIds.add(i.getUserId()));

		Set<Long> filteredUserSet = filterUsersByRegistrationInfo(getCaseListForServiceRequest.getFilterList(), userIds,
				getCaseListForServiceRequest.getCommunityId());

		List<CaseSetForService> removableUserList = new ArrayList<CaseSetForService>();
		for (CaseSetForService caseSetForService : caseSetList) {

			if (!filteredUserSet.contains(caseSetForService.getUserId()))
				removableUserList.add(caseSetForService);
		}
		caseSetList.removeAll(removableUserList);

		return caseSetList;
	}

	private List<GetServiceAnalysisByCommunityIdResponse> filterRegistrationWiseForServiceAnalysis(
			GetServiceAnalysisByCommunityIdRequest getServiceAnalysisByCommunityIdRequest,
			List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdResponseList) {
		Set<Long> userIds = new HashSet<Long>();

		getServiceAnalysisByCommunityIdResponseList.stream().forEach(i -> userIds.add(i.getUserId()));

		Set<Long> filteredUserIds = filterUsersByRegistrationInfo(
				getServiceAnalysisByCommunityIdRequest.getFilterList(), userIds,
				getServiceAnalysisByCommunityIdRequest.getCommunityId());

		List<GetServiceAnalysisByCommunityIdResponse> removableUserList = new ArrayList<GetServiceAnalysisByCommunityIdResponse>();
		for (GetServiceAnalysisByCommunityIdResponse getServiceAnalysisByCommunityIdResponse : getServiceAnalysisByCommunityIdResponseList) {

			if (!filteredUserIds.contains(getServiceAnalysisByCommunityIdResponse.getUserId()))
				removableUserList.add(getServiceAnalysisByCommunityIdResponse);
		}

		getServiceAnalysisByCommunityIdResponseList.removeAll(removableUserList);

		return getServiceAnalysisByCommunityIdResponseList;
	}

	private List<GetServiceAnalysisByCommunityIdResponse> filterLocationWiseForServiceAnalysis(
			GetServiceAnalysisByCommunityIdRequest getServiceAnalysisByCommunityIdRequest,
			List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdResponseList,
			List<CaseSetForService> caseList) {

		List<CaseSetForService> caseSetList = filteredCaseSetListByLocations(
				getServiceAnalysisByCommunityIdRequest.getCommunityId(),
				getServiceAnalysisByCommunityIdRequest.getLocationWiseFilterList(), caseList);

		Set<Long> caseIds = new HashSet<Long>();

		caseSetList.stream().forEach(i -> caseIds.add(i.getId()));

		List<GetServiceAnalysisByCommunityIdResponse> removableUserList = new ArrayList<GetServiceAnalysisByCommunityIdResponse>();

		for (GetServiceAnalysisByCommunityIdResponse getServiceAnalysisByCommunityIdResponse : getServiceAnalysisByCommunityIdResponseList) {

			if (!caseIds.contains(getServiceAnalysisByCommunityIdResponse.getCaseId()))
				removableUserList.add(getServiceAnalysisByCommunityIdResponse);
		}

		getServiceAnalysisByCommunityIdResponseList.removeAll(removableUserList);

		return getServiceAnalysisByCommunityIdResponseList;
	}

	private List<CaseSetForService> filteredCaseSetListByLocations(String communityId,
																   FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations, List<CaseSetForService> caseList) {

		List<CaseSetForService> caseSetList = new ArrayList<CaseSetForService>();

		if (filterCriteriaBasedOnLocations.getCountry() != null
				&& !filterCriteriaBasedOnLocations.getCountry().isEmpty()
				&& filterCriteriaBasedOnLocations.getProvince() != null
				&& !filterCriteriaBasedOnLocations.getProvince().isEmpty()
				&& filterCriteriaBasedOnLocations.getDistrict() != null
				&& !filterCriteriaBasedOnLocations.getDistrict().isEmpty()) {
			caseSetList = caseList
					.stream().filter(
							service -> service.getLocationDetails() != null
									&& service.getLocationDetails().getCountry() != null
									&& filterCriteriaBasedOnLocations.getCountry()
									.contains(service.getLocationDetails().getCountry())
									&& service.getLocationDetails().getProvince() != null
									&& filterCriteriaBasedOnLocations.getProvince()
									.contains(service.getLocationDetails().getProvince())
									&& service.getLocationDetails().getDistrict() != null
									&& filterCriteriaBasedOnLocations.getDistrict()
									.contains(service.getLocationDetails().getDistrict()))
					.collect(Collectors.toList());

		} else if (filterCriteriaBasedOnLocations.getProvince() != null
				&& !filterCriteriaBasedOnLocations.getProvince().isEmpty()
				&& filterCriteriaBasedOnLocations.getDistrict() != null
				&& !filterCriteriaBasedOnLocations.getDistrict().isEmpty()) {

			caseSetList = caseList
					.stream().filter(
							service -> service.getLocationDetails() != null
									&& service.getLocationDetails().getProvince() != null
									&& filterCriteriaBasedOnLocations.getProvince()
									.contains(service.getLocationDetails().getProvince())
									&& service.getLocationDetails().getDistrict() != null
									&& filterCriteriaBasedOnLocations.getDistrict()
									.contains(service.getLocationDetails().getDistrict()))
					.collect(Collectors.toList());
		} else if (filterCriteriaBasedOnLocations.getDistrict() != null
				&& !filterCriteriaBasedOnLocations.getDistrict().isEmpty()) {

			caseSetList = caseList
					.stream().filter(
							service -> service.getLocationDetails() != null
									&& service.getLocationDetails().getDistrict() != null
									&& filterCriteriaBasedOnLocations.getDistrict()
									.contains(service.getLocationDetails().getDistrict()))
					.collect(Collectors.toList());
		} else if (filterCriteriaBasedOnLocations.getCountry() != null
				&& !filterCriteriaBasedOnLocations.getCountry().isEmpty()
				&& filterCriteriaBasedOnLocations.getProvince() != null
				&& !filterCriteriaBasedOnLocations.getProvince().isEmpty()) {

			caseSetList = caseList
					.stream().filter(
							service -> service.getLocationDetails() != null
									&& service.getLocationDetails().getCountry() != null
									&& filterCriteriaBasedOnLocations.getCountry()
									.contains(service.getLocationDetails().getCountry())
									&& service.getLocationDetails().getProvince() != null
									&& filterCriteriaBasedOnLocations.getProvince()
									.contains(service.getLocationDetails().getProvince()))
					.collect(Collectors.toList());

		} else if (filterCriteriaBasedOnLocations.getProvince() != null
				&& !filterCriteriaBasedOnLocations.getProvince().isEmpty()) {

			caseSetList = caseList
					.stream().filter(
							service -> service.getLocationDetails() != null
									&& service.getLocationDetails().getProvince() != null
									&& filterCriteriaBasedOnLocations.getProvince()
									.contains(service.getLocationDetails().getProvince()))
					.collect(Collectors.toList());

		} else if (filterCriteriaBasedOnLocations.getCountry() != null
				&& !filterCriteriaBasedOnLocations.getCountry().isEmpty()) {

			caseSetList = caseList
					.stream().filter(
							service -> service.getLocationDetails() != null
									&& service.getLocationDetails().getCountry() != null
									&& filterCriteriaBasedOnLocations.getCountry()
									.contains(service.getLocationDetails().getCountry()))
					.collect(Collectors.toList());
		}

		return caseSetList;
	}

	@Override
	public RegistrationQuestionFilterResponse registrationQuestionFilterList(
			RegistrationQuestionFilterRequest registrationQuestionFilterRequest, UserDTO userDTO) {

		logger.info("CaseSetServiceImpl - Inside registrationQuestionFilterList method");

		try {

			List<FormQuestionForFilter> formQuestionForFilterList = new ArrayList<>();

			if (contentDataRepository.existsByCommunityIdAndContentIdAndLanguageId(
					registrationQuestionFilterRequest.getCommunityId(),
					registrationQuestionFilterRequest.getContentId(),
					registrationQuestionFilterRequest.getLanguageId())) {

				QuestionProcessingUtil.generateQuestionFilterListIfContentPresent(registrationQuestionFilterRequest,
						formQuestionForFilterList, contentDataRepository, userRegistrationInfoRepository);

			} else {

				questionProcessingUtil.generateQuestionFilterLisIfContentAbsent(registrationQuestionFilterRequest, formQuestionForFilterList,
						userRegistrationInfoRepository);
			}
			return new RegistrationQuestionFilterResponse(registrationQuestionFilterRequest.getCommunityId(),
					formQuestionForFilterList, registrationQuestionFilterRequest.getLanguageId());

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String deleteCaseSetService(DeleteCaseSetServiceRequest deleteCaseSetServiceRequest, UserDTO userDTO) {
		logger.info("CaseSetServiceImpl - Inside deleteCaseSetService method");

		try {

			if (caseSetServiceRepository.existsByCommunityIdAndId(deleteCaseSetServiceRequest.getCommunityId(),
					deleteCaseSetServiceRequest.getCaseSetId())) {

				CaseSetForService caseSetForService = caseSetServiceRepository.findByIdAndCommunityId(
						deleteCaseSetServiceRequest.getCaseSetId(), deleteCaseSetServiceRequest.getCommunityId());
				caseSetForService.setIsActive(Boolean.FALSE);
				save(caseSetForService);
				return AppMessages.MSG_SERVICE_DELETED;
			}
			throw new NotFoundException(ErrorMessages.CASE_FOR_SERVICE_NOT_FOUND);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	private static boolean isInteger(String s) {
		try {
			Integer.parseInt(s);
		} catch (NumberFormatException e) {
			return false;
		} catch (NullPointerException e) {
			return false;
		}
		return true;
	}

	public JSONObject updatequestiondata(JSONObject dependentQuestionData, JSONObject tempdata, Integer ServiceId1) {
		JSONObject mainobj = dependentQuestionData;
		JSONObject optionobj = mainobj.getJSONObject("optionMap");
		Integer questionid1 = mainobj.getInt("questionId");
		Set optionarr = optionobj.keySet();
		Iterator<String> optionarr_it = optionarr.iterator();
		while (optionarr_it.hasNext()) {
			String optionkey = optionarr_it.next();
			Integer newCount = tempdata.getInt(ServiceId1 + "_" + questionid1 + "_" + optionkey);
			optionobj.put(optionkey, newCount);
		}

		if (mainobj.containsKey("dependentQuestionResponse")) {
			JSONArray dependentQuestionResponsetemp1 = mainobj.getJSONArray("dependentQuestionResponse");
			for (int k = 0; k < dependentQuestionResponsetemp1.size(); k++) {
				JSONObject dependentQuestionData1 = dependentQuestionResponsetemp1.getJSONObject(k);
				JSONObject resd = updatequestiondata(dependentQuestionData1, tempdata, ServiceId1);
				JSONObject depQueRes = updatequestiondata(dependentQuestionData, tempdata, ServiceId1);
				dependentQuestionResponsetemp1.set(k, depQueRes);
			}
			mainobj.put("dependentQuestionResponse", dependentQuestionResponsetemp1);
		}

		mainobj.put("optionMap", optionobj);

		return mainobj;
	}

	public JSONObject sortedQuestionData(Long quId, Integer level, JSONObject dependantQuestionIndexObj,
										 JSONArray oldDependentQuestionResponse, QuestionResponse questionResponse, JSONObject questionId,
										 JSONArray mainArray, CaseSetForService caseSetForService, JSONObject tempdata, Integer index,
										 GetDashboardChartInfoForServiceUsingCommunityIdRequest getDashboardChartInfoForServiceUsingCommunityIdRequest,
										 CommunityLanguageLinking communityLangaugeId) {

		ServiceDependentQuestions getDependentQuestionsData = new ServiceDependentQuestions();
		ServiceDependentQuestions serviceDependentQuestions = new ServiceDependentQuestions();
		JSONObject resObject = new JSONObject();
		JSONObject mainObject = new JSONObject();
		JSONObject optionMapObject = new JSONObject();

		if (questionResponse.getType().equalsIgnoreCase("radio")
				|| questionResponse.getType().equalsIgnoreCase("dropdown")
				|| questionResponse.getType().equalsIgnoreCase("checkbox")) {

			getDependentQuestionsData = serviceDependentQuestionsRepository.findByQuestionIdAndIdAndIsActiveTrue(quId,
					questionResponse.getId());
			serviceDependentQuestions = serviceDependentQuestionsRepository
					.findByQuestionIdAndSubQuestionIdAndDependentSubQuestionId(quId,
							getDependentQuestionsData.getSubQuestionId(),
							getDependentQuestionsData.getDependentSubQuestionId());
			if (serviceDependentQuestions != null && serviceDependentQuestions.getQuestion() != null) {
				if (serviceDependentQuestions.getQuestion().equalsIgnoreCase(questionResponse.getQuestion())) {
					questionId.put(String.valueOf(questionResponse.getId()), index);
					index++;
					mainObject.put("questionId", serviceDependentQuestions.getId());
					mainObject.put("questionName", serviceDependentQuestions.getQuestion());
					optionMapObject = new JSONObject();

					for (Entry<String, String> entry : serviceDependentQuestions.getOptionMap().entrySet()) {
						if (!tempdata.containsKey(caseSetForService.getServiceId() + "_" + questionResponse.getId()
								+ "_" + entry.getValue())) {
							tempdata.put(caseSetForService.getServiceId() + "_" + questionResponse.getId() + "_"
									+ entry.getValue(), 0);
							optionMapObject.put(entry.getValue(), 0);
						} else {
							optionMapObject.put(entry.getValue(), tempdata.getInt(caseSetForService.getServiceId() + "_"
									+ questionResponse.getId() + "_" + entry.getValue()));
						}
					}
					for (int k = 0; k < questionResponse.getResponse().getValue().size(); k++) {
						if ((!String.valueOf(questionResponse.getResponse().getValue().get(k)).equalsIgnoreCase(""))
								&& (!String.valueOf(questionResponse.getResponse().getValue().get(k))
								.equalsIgnoreCase(null))) {
							String optionkey = questionResponse.getOptionMap()
									.get(questionResponse.getResponse().getValue().get(k));
							Integer oldCount = 0;
							if (tempdata.containsKey(caseSetForService.getServiceId() + "_" + questionResponse.getId()
									+ "_" + optionkey)) {
								oldCount = tempdata.getInt(caseSetForService.getServiceId() + "_"
										+ questionResponse.getId() + "_" + optionkey);

							}
							Integer newcount = oldCount > 0 ? oldCount + 1 : 1;
							optionMapObject.put(optionkey, newcount);
							tempdata.put(
									caseSetForService.getServiceId() + "_" + questionResponse.getId() + "_" + optionkey,
									newcount);
						}
					}

					QuestionResponse questionResponsetemp = questionResponse;

					if (questionResponsetemp.getDependentQuestionResponse() != null
							&& !questionResponsetemp.getDependentQuestionResponse().isEmpty()) {
						List<QuestionResponse> dependentQuestionResponse = new ArrayList<QuestionResponse>();
						dependentQuestionResponse = questionResponsetemp.getDependentQuestionResponse();
						level++;
						JSONArray tempDependentQuestionRes = new JSONArray();

						for (QuestionResponse questionresponsetemp1 : dependentQuestionResponse) {

							if (oldDependentQuestionResponse.size() > 0
									&& dependantQuestionIndexObj.containsKey(caseSetForService.getServiceId() + "_"
									+ questionresponsetemp1.getId() + "_" + level)) {
								JSONArray tempDependentQuestionRes2 = new JSONArray();

								JSONObject tempobj = new JSONObject();
								tempobj = oldDependentQuestionResponse
										.getJSONObject(dependantQuestionIndexObj.getInt(caseSetForService.getServiceId()
												+ "_" + questionresponsetemp1.getId() + "_" + level));
								if (tempobj.containsKey("dependentQuestionResponse")) {
									tempDependentQuestionRes2 = tempobj.getJSONArray("dependentQuestionResponse");
								}
								JSONObject questionDataRes = sortedQuestionData(
										serviceDependentQuestions.getQuestionId(), level, dependantQuestionIndexObj,
										tempDependentQuestionRes2, questionresponsetemp1, questionId, mainArray,
										caseSetForService, tempdata, index,
										getDashboardChartInfoForServiceUsingCommunityIdRequest, communityLangaugeId);
								if (!questionDataRes.getJSONObject("mainObject").isEmpty()) {
									tempDependentQuestionRes.set(
											dependantQuestionIndexObj.getInt(caseSetForService.getServiceId() + "_"
													+ questionresponsetemp1.getId() + "_" + level),
											questionDataRes.getJSONObject("mainObject"));
									tempdata = questionDataRes.getJSONObject("tempdata");
									index = questionDataRes.getInt("index");
									questionId = questionDataRes.getJSONObject("questionId");
								}
							} else {
								JSONObject questionDataRes = sortedQuestionData(
										serviceDependentQuestions.getQuestionId(), level, dependantQuestionIndexObj,
										new JSONArray(), questionresponsetemp1, questionId, mainArray,
										caseSetForService, tempdata, index,
										getDashboardChartInfoForServiceUsingCommunityIdRequest, communityLangaugeId);
								if (!questionDataRes.getJSONObject("mainObject").isEmpty()) {
									tempDependentQuestionRes.add(questionDataRes.getJSONObject("mainObject"));
									dependantQuestionIndexObj.put(caseSetForService.getServiceId() + "_"
													+ questionresponsetemp1.getId() + "_" + level,
											tempDependentQuestionRes.size() - 1);
									tempdata = questionDataRes.getJSONObject("tempdata");
									index = questionDataRes.getInt("index");
									questionId = questionDataRes.getJSONObject("questionId");
									dependantQuestionIndexObj = questionDataRes
											.getJSONObject("dependantQuestionIndexObj");
								}
							}
						}

						mainObject.put("dependentQuestionResponse", tempDependentQuestionRes);

					}

					mainObject.put("optionMap", optionMapObject);
				}
			}

		}

		resObject.put("mainObject", mainObject);
		resObject.put("tempdata", tempdata);
		resObject.put("index", index);
		resObject.put("questionId", questionId);
		resObject.put("dependantQuestionIndexObj", dependantQuestionIndexObj);

		return resObject;
	}

	@Override
	public Optional<CaseSetForService> getCaseSetServiceByFromNumber(String fromNumber, String serviceFrom,
																	 String serviceType) {

		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyById method");

		try {

			return Optional.ofNullable(caseSetServiceRepository
					.findByFromNumberAndServiceFromAndServiceTypeAndIsActiveTrue(fromNumber, serviceFrom, serviceType)
					.orElse(null));

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public CaseSetForService create(CaseSetForService service) {
		return save(service);
	}


	@Override
	public void SaveAll(List<CaseSetForService> surveys) {
		surveys.forEach(this::save);
	}


	@Override
	public JSONArray getDashboardChartInfoForServiceUsingCommunityId(
			GetDashboardChartInfoForServiceUsingCommunityIdRequest getDashboardChartInfoForServiceUsingCommunityIdRequest,
			UserDTO userDTO) {
		logger.info("CaseSetServiceImpl - Inside getDashboardChartInfoForServiceUsingCommunityId method");
		JSONArray responseArray = new JSONArray();
		try {
			Long reqLanguageId = getDashboardChartInfoForServiceUsingCommunityIdRequest.getLanguageId();
			JSONObject serviceList = new JSONObject();
			JSONObject questionList = new JSONObject();
			JSONObject optionTotalCount = new JSONObject();
			JSONObject allOptionMap = new JSONObject();
			JSONObject serviceIdName = new JSONObject();
			Map<Long, List<MasterService>> serviceData = new HashMap<>();
			JSONObject optionTotalCount_Dep = new JSONObject();
			Long serviceId = 0l;
			Long languageId = 0l;

			Community community = communityRepository
					.findById(getDashboardChartInfoForServiceUsingCommunityIdRequest.getCommunityId()).get();

			List<CommunityLanguageLinking> communityLanguageList = community.getCommunityLanguageLinking(); // Languages
			// in
			// community

			List<ServiceQuestions> masterServiceQuestions = serviceQuestionsRepository
					.findByCommunityIdAndIsActiveIsTrue(
							getDashboardChartInfoForServiceUsingCommunityIdRequest.getCommunityId()); // Get all master
			// active
			// service
			// Questions

			for (CommunityLanguageLinking communityLangaugeId : communityLanguageList) {

				List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByServiceIdAsc(getDashboardChartInfoForServiceUsingCommunityIdRequest.getCommunityId(), reqLanguageId);
				Set<Long> activeServiceIds = new HashSet<Long>();
				List<MasterService> masterServiceDataList = new ArrayList<>();
				for (MasterService masterService : masterServiceList) {
					activeServiceIds.add(masterService.getServiceId());
					masterServiceDataList.add(masterService);
				}
				serviceData.put(reqLanguageId, masterServiceDataList);
				List<Long> activeServiceIdsList = activeServiceIds.stream().collect(Collectors.toList());

				List<String> serviceStatusList = new ArrayList<>();
				serviceStatusList.add("COMPLETE");
				serviceStatusList.add("INCOMPLETE");
				List<CaseSetForService> activeAppCaseSetServiceList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveTrueAndServiceIdInAndServiceStatusNotInOrderByServiceIdAsc(getDashboardChartInfoForServiceUsingCommunityIdRequest.getCommunityId(), communityLangaugeId.getLanguageId(), activeServiceIdsList, serviceStatusList); // Service list for community id and corresponding languages
				List<CaseSetForService> activeBotCaseSetServiceList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveTrueAndServiceIdInAndServiceStatusOrderByServiceIdAsc(getDashboardChartInfoForServiceUsingCommunityIdRequest.getCommunityId(), communityLangaugeId.getLanguageId(), activeServiceIdsList, "COMPLETE"); // Service list for community id and corresponding languages
				List<CaseSetForService> caseSetServiceList = getAppBotServiceListing(activeAppCaseSetServiceList, activeBotCaseSetServiceList);


				for (int i = 0; i < caseSetServiceList.size(); i++) {

					CaseSetForService caseSetForService = caseSetServiceList.get(i);
					serviceId = caseSetForService.getServiceId();
					languageId = caseSetForService.getLanguageId();
					if (languageId.equals(reqLanguageId))
						serviceIdName.put(serviceId.toString(), caseSetForService.getServiceName());
					List<QuestionResponse> questionResponseList = caseSetForService.getQuestionResponse(); // Question
					// list for
					// service

					JSONObject data = getQuestionListData(getDashboardChartInfoForServiceUsingCommunityIdRequest.getCommunityId(), questionResponseList, masterServiceQuestions, serviceList,
							optionTotalCount, allOptionMap, serviceId, serviceId, reqLanguageId, languageId, 0);

					optionTotalCount = data.getJSONObject("optionTotalCount");
					allOptionMap = data.getJSONObject("allOptionMap");
					serviceList = data.getJSONObject("resQuestionList");

				}
			}

			JSONArray serviceArray = new JSONArray();
			JSONObject serviceObject = new JSONObject();

			Iterator<String> ServiceIdKeys = serviceList.keys();

			while (ServiceIdKeys.hasNext()) {

				serviceId = Long.valueOf(ServiceIdKeys.next());
				questionList = serviceList.getJSONObject(serviceId.toString());

				serviceObject.put("serviceId", serviceId);
				if (serviceData.containsKey(reqLanguageId)) {
					List<MasterService> serviceDataList = (List<MasterService>) serviceData.get(reqLanguageId);
					for (int k = 0; k < serviceDataList.size(); k++) {
						if (serviceDataList.get(k).getServiceId().equals(serviceObject.getLong("serviceId"))) {
							serviceObject.put("serviceName", serviceDataList.get(k).getName());
						}
					}

				}

				serviceObject.put("Data",
						getQuestionListData(getDashboardChartInfoForServiceUsingCommunityIdRequest.getCommunityId(), questionList, allOptionMap, optionTotalCount, serviceId, serviceId, optionTotalCount_Dep, 0, 0l, reqLanguageId));
				serviceArray.add(serviceObject);

			}
			responseArray.add(serviceArray);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseArray;
	}


	public JSONArray getQuestionListData(String communityId, JSONObject questionList, JSONObject allOptionMap, JSONObject optionTotalCount,
										 Long parentId, Long serviceId, JSONObject optionTotalCount_Dep, Integer depFlag, Long deptParentId, Long reqLanguageId) {

		Iterator<String> QuestionIdKeys = questionList.keys();
		JSONArray questionArray = new JSONArray();

		while (QuestionIdKeys.hasNext()) {
			Long questionId = Long.valueOf(QuestionIdKeys.next());
			JSONObject questionData = questionList.getJSONObject(questionId.toString());

			JSONObject questionResopnse = new JSONObject();

			JSONObject optionMap = allOptionMap.getJSONObject(questionId.toString());

			Iterator<String> OptionIdKeys = optionMap.keys();

			JSONObject serviceQuestionOptionObj = new JSONObject();

			try {
				ServiceQuestions serviceQuestions = serviceQuestionsRepository.findByCommunityIdAndServiceQuestionIdAndLanguageId(communityId, Long.valueOf(questionData.getString("questionId")), reqLanguageId);

				if (serviceQuestions != null && serviceQuestions.getOptionMap() != null) {
					for (String optionId : serviceQuestions.getOptionMap().keySet()) {
						serviceQuestionOptionObj.put(optionId, serviceQuestions.getOptionMap().get(optionId));
					}
				}
			} catch (Exception e) {
				Optional<ServiceDependentQuestions> serviceDependentQuestions = serviceDependentQuestionsRepository.findById(Long.valueOf(questionData.getString("questionId")));

				if (serviceDependentQuestions != null && serviceDependentQuestions.get().getOptionMap() != null) {
					for (String optionId : serviceDependentQuestions.get().getOptionMap().keySet()) {
						serviceQuestionOptionObj.put(optionId, serviceDependentQuestions.get().getOptionMap().get(optionId));
					}
				}
			}

			while (OptionIdKeys.hasNext()) {
				String optionId = OptionIdKeys.next().toString();
				int value = 0;
				if (optionTotalCount.containsKey(serviceId.toString() + "_" + questionId.toString() + "_" + optionId.toString())) {
					value = Integer.parseInt(optionTotalCount.getString(serviceId.toString() + "_" + questionId.toString() + "_" + optionId.toString()));

					if (depFlag > 0) {
						if (optionTotalCount_Dep.containsKey(deptParentId + "_" + depFlag + "_" + optionId)) {
							optionTotalCount_Dep.put(deptParentId + "_" + depFlag + "_" + optionId, optionTotalCount_Dep.getInt(deptParentId + "_" + depFlag + "_" + optionId) + value);
						}
					}
				}
				if (serviceQuestionOptionObj.containsKey(optionId))
					questionResopnse.put(serviceQuestionOptionObj.getString(optionId), value);

			}

			questionData.put("optionMap", questionResopnse);

			if (questionData.containsKey("dependentQuestionResponse") && questionData.getJSONObject("dependentQuestionResponse") != null) {
				JSONObject depQue = questionData.getJSONObject("dependentQuestionResponse");

				Long deptParentId_new = questionId;
				if (depFlag > 0) {
					deptParentId_new = parentId;
				}
				JSONObject deptOptionMap = new JSONObject();
				JSONObject depResponse = getDependentQuestionListData(depQue, allOptionMap, optionTotalCount, questionId, serviceId, optionTotalCount_Dep, 1, deptParentId_new, deptOptionMap);
				optionTotalCount_Dep = depResponse.getJSONObject("optionTotalCount_Dep");
				deptOptionMap = depResponse.getJSONObject("deptOptionMap");
				JSONArray depResponseSorted = sortDependentQuestionListData(depResponse.getJSONArray("questionArray"), optionTotalCount_Dep, reqLanguageId, deptParentId_new, 1, deptOptionMap);
				questionData.put("dependentQuestionResponse", depResponseSorted);

			}

			questionArray.add(questionData);
		}

		return questionArray;
	}

	public JSONObject getQuestionListData(String communityId, List<QuestionResponse> questionResponseList,
										  List<ServiceQuestions> masterServiceQuestions, JSONObject allQuestionList, JSONObject optionTotalCount,
										  JSONObject allOptionMap, Long serviceId, Long parentId, Long reqLanguageId, Long languageId, Integer flag) {

		JSONObject response = new JSONObject();
		JSONObject questionList = new JSONObject();
		JSONObject questionData = new JSONObject();

		for (int j = 0; j < questionResponseList.size(); j++) { // Question list

			QuestionResponse questionResponse = questionResponseList.get(j);

			Long questionId = questionResponse.getId();
			String questionName = questionResponse.getQuestion();

			if ((masterServiceQuestions.stream() // Check if Question is active in master records with // all other
					// existing checks
					.anyMatch(item -> item.getServiceQuestionId().equals(questionResponse.getId()))
					&& questionResponse.getResponse() != null && questionResponse.getType() != null && questionResponse.getResponse().getValue() != null
					&& questionResponse.getResponse().getValue().size() > 0) || flag == 1) {

				if (questionResponse.getType().equalsIgnoreCase("radio")
						|| questionResponse.getType().equalsIgnoreCase("dropdown")
						|| questionResponse.getType().equalsIgnoreCase("checkbox")) {

					for (int k = 0; k < questionResponse.getResponse().getValue().size(); k++) {

						if ((!String.valueOf(questionResponse.getResponse().getValue().get(k)).equalsIgnoreCase(""))
								&& (!String.valueOf(questionResponse.getResponse().getValue().get(k))
								.equalsIgnoreCase(null))) {

							String optionkey = (String) questionResponse.getResponse().getValue().get(k);
							Integer oldCount = 0;

							if (optionTotalCount.containsKey(
									serviceId.toString() + "_" + questionId.toString() + "_" + optionkey)) {
								oldCount = optionTotalCount
										.getInt(serviceId.toString() + "_" + questionId.toString() + "_" + optionkey);
							}
							Integer newcount = oldCount > 0 ? oldCount + 1 : 1;
							optionTotalCount.put(serviceId.toString() + "_" + questionId.toString() + "_" + optionkey,
									newcount);
						}
					}

					JSONObject optionMap = new JSONObject();

					if (allOptionMap.containsKey(questionId)) {
						optionMap = allOptionMap.getJSONObject(questionId.toString());
					}

					for (Entry<String, String> entry : questionResponse.getOptionMap().entrySet()) {
						if (!optionMap.containsKey(entry.getKey())) {
							optionMap.put(entry.getKey(), entry.getValue());
						}
					}

					allOptionMap.put(questionId.toString(), optionMap);
					if (flag == 0) {
						if (allQuestionList.containsKey(parentId.toString())) {
							questionList = allQuestionList.getJSONObject(parentId.toString());

							if (questionList.containsKey(questionId.toString())) {
								questionData = questionList.getJSONObject(questionId.toString());

							} else {
								questionData = new JSONObject();
								questionData.put("questionId", questionId);
								questionData.put("languageId", languageId);

								if (flag == 1) {
									questionData.put("questionName", serviceDependentQuestionsRepository.findById(questionId).get().getQuestion());
								} else {
									questionData.put("questionName", serviceQuestionsRepository.findByCommunityIdAndServiceQuestionIdAndLanguageId(communityId, questionId, reqLanguageId).getQuestion());
								}
							}
						} else {
							questionData = new JSONObject();
							questionData.put("questionId", questionId);
							questionData.put("languageId", languageId);
							if (flag == 1) {
								questionData.put("questionName", serviceDependentQuestionsRepository.findById(questionId).get().getQuestion());
							} else {
								questionData.put("questionName", serviceQuestionsRepository.findByCommunityIdAndServiceQuestionIdAndLanguageId(communityId, questionId, reqLanguageId).getQuestion());
							}
						}

					} else {

						if (questionList.containsKey(questionId.toString())) {
							questionData = questionList.getJSONObject(questionId.toString());

						} else {
							questionData = new JSONObject();
							questionData.put("questionId", questionId);
							questionData.put("languageId", languageId);
							if (flag == 1) {
								questionData.put("questionName", serviceDependentQuestionsRepository.findById(questionId).get().getQuestion());
							} else {
								questionData.put("questionName", serviceQuestionsRepository.findByCommunityIdAndServiceQuestionIdAndLanguageId(communityId, questionId, reqLanguageId).getQuestion());
							}
						}
					}

					List<QuestionResponse> dependentquestionList = new ArrayList<QuestionResponse>();
					dependentquestionList = questionResponse.getDependentQuestionResponse();

					if (dependentquestionList != null && !dependentquestionList.isEmpty()
							&& dependentquestionList.size() > 0) {

						JSONObject oldallQuestionList = new JSONObject();

						if (questionData.containsKey("dependentQuestionResponse")) {
							oldallQuestionList = questionData.getJSONObject("dependentQuestionResponse");
						}

						JSONObject data = getQuestionListData(communityId, dependentquestionList, masterServiceQuestions,
								oldallQuestionList, optionTotalCount, allOptionMap, serviceId, serviceId,
								reqLanguageId, languageId, 1);

						optionTotalCount = data.getJSONObject("optionTotalCount");
						allOptionMap = data.getJSONObject("allOptionMap");
						if (data.getJSONObject("resQuestionList") != null) {
							questionData.put("dependentQuestionResponse", data.getJSONObject("resQuestionList"));
						}
					}


					if (flag == 1) {
						questionData.put("subQuestionId", serviceDependentQuestionsRepository.findById(questionId).get().getSubQuestionId());
						allQuestionList.put(questionId.toString(), questionData);
					} else {
						questionData.put("subQuestionId", 0l);
						questionList.put(questionId.toString(), questionData);
						allQuestionList.put(parentId.toString(), questionList);
					}
				}
			}
		}

		response.put("optionTotalCount", optionTotalCount);
		response.put("allOptionMap", allOptionMap);
		response.put("resQuestionList", allQuestionList);

		return response;
	}

	public JSONArray getSortedDependentQuestionData(JSONObject mainDependentQuestionObject, JSONObject optionCount,
													JSONObject questionOptionObj, Long languageId, Long serviceId) {
		JSONArray response = new JSONArray();
		Iterator<String> mainQuKey = mainDependentQuestionObject.keys();

		while (mainQuKey.hasNext()) {
			JSONObject questionObject = mainDependentQuestionObject.getJSONObject(mainQuKey.next().toString());
			String LangId = languageId.toString();
			String QueId = questionObject.getString("questionId");

			JSONObject optionMapObj = new JSONObject();
			JSONObject langOptionObj = questionOptionObj.getJSONObject(QueId);
			JSONObject questionOptionMapObj = langOptionObj.getJSONObject(LangId);

			Iterator<String> OptionKeySet = questionOptionMapObj.keys();

			while (OptionKeySet.hasNext()) {
				String Optionkey = OptionKeySet.next().toString();
				String OptionValue = questionOptionMapObj.getString(Optionkey);
				int Count = 0;
				if (optionCount.containsKey(serviceId.toString() + "_" + QueId + "_" + Optionkey)) {
					Count = optionCount.getInt(serviceId.toString() + "_" + QueId + "_" + Optionkey);
				}

				optionMapObj.put(OptionValue, Count);
			}

			if (questionObject.containsKey("dependentQuestionResponse")) {
				mainDependentQuestionObject = questionObject.getJSONObject("dependentQuestionResponse");

				if (!mainDependentQuestionObject.isEmpty()) {

					JSONArray depres = getSortedDependentQuestionData(mainDependentQuestionObject, optionCount,
							questionOptionObj, languageId, serviceId);
					if (!depres.isEmpty()) {
						questionObject.put("dependentQuestionResponse", depres);
					}
				}
			}

			questionObject.put("optionMap", optionMapObj);
			response.add(questionObject);

		}

		return response;
	}

	public JSONObject getDependentQuestionData(QuestionResponse questionResponse, JSONObject oldDependentQuestionObject,
											   JSONObject optionCount, JSONObject questionOptionObj, Long languageId, Long serviceId) {
		JSONObject response = new JSONObject();

		JSONObject mainQuestionObject = new JSONObject();
		if (!oldDependentQuestionObject.isNullObject() && !oldDependentQuestionObject.isEmpty()) {
			mainQuestionObject = oldDependentQuestionObject;
		}
		JSONObject questionObject = new JSONObject();

		List<QuestionResponse> tempDependentQuestionResponse = new ArrayList<QuestionResponse>();
		tempDependentQuestionResponse = questionResponse.getDependentQuestionResponse();

		Integer level = 1;
		for (QuestionResponse depQuRes : tempDependentQuestionResponse) {

			if (depQuRes.getType().equalsIgnoreCase("radio") || depQuRes.getType().equalsIgnoreCase("dropdown")
					|| depQuRes.getType().equalsIgnoreCase("checkbox")) {

				Long questionId = depQuRes.getId();

				JSONObject mainDependentQuestionObject = new JSONObject();

				if (questionOptionObj.containsKey(questionId.toString())) {
					JSONObject langOptionObj = questionOptionObj.getJSONObject(questionId.toString());

					if (langOptionObj.containsKey(languageId.toString())) {
						JSONObject questionOptionMapObj = langOptionObj.getJSONObject(languageId.toString());

						for (Entry<String, String> entry : depQuRes.getOptionMap().entrySet()) {
							if (!questionOptionMapObj.containsKey(entry.getKey())) {
								questionOptionMapObj.put(entry.getKey(), entry.getValue());
							}
						}

						langOptionObj.put(languageId.toString(), questionOptionMapObj);
					} else {
						langOptionObj.put(languageId.toString(), depQuRes.getOptionMap());
					}

					questionOptionObj.put(questionId.toString(), langOptionObj);

				} else {
					JSONObject langOptionObj = new JSONObject();
					langOptionObj.put(languageId.toString(), depQuRes.getOptionMap());
					questionOptionObj.put(questionId, langOptionObj);
				}

				for (int k = 0; k < depQuRes.getResponse().getValue().size(); k++) {
					if ((!String.valueOf(depQuRes.getResponse().getValue().get(k)).equalsIgnoreCase(""))
							&& (!String.valueOf(depQuRes.getResponse().getValue().get(k)).equalsIgnoreCase(null))) {
						String optionkey = (String) depQuRes.getResponse().getValue().get(k);
						Integer oldCount = 0;
						if (optionCount.containsKey(serviceId + "_" + depQuRes.getId() + "_" + optionkey)) {
							oldCount = optionCount.getInt(serviceId + "_" + depQuRes.getId() + "_" + optionkey);
						}
						Integer newcount = oldCount > 0 ? oldCount + 1 : 1;

						optionCount.put(serviceId.toString() + "_" + depQuRes.getId() + "_" + optionkey, newcount);
					}
				}

				if (mainQuestionObject.containsKey(questionId.toString())) {
					questionObject = mainQuestionObject.getJSONObject(questionId.toString());
					mainDependentQuestionObject = questionObject.getJSONObject("dependentQuestionResponse");
				}

				questionObject.put("questionId", questionId);
				questionObject.put("questionName", depQuRes.getQuestion());
				questionObject.put("languageId", languageId.toString());

				if (depQuRes.getDependentQuestionResponse() != null
						&& !depQuRes.getDependentQuestionResponse().isEmpty()
						&& questionResponse.getDependentQuestionResponse().size() > 0) {

					JSONObject depres = getDependentQuestionData(depQuRes, mainDependentQuestionObject, optionCount,
							questionOptionObj, languageId, serviceId);

					mainDependentQuestionObject = depres.getJSONObject("mainDependentQuestionObject");
					optionCount = depres.getJSONObject("optionCount");
					questionOptionObj = depres.getJSONObject("questionOptionObj");

					if (!mainDependentQuestionObject.isNullObject() && !mainDependentQuestionObject.isEmpty()) {
						questionObject.put("dependentQuestionResponse", mainDependentQuestionObject);
					}

				}

				mainQuestionObject.put(questionId, questionObject);
			}
		}

		response.put("mainDependentQuestionObject", mainQuestionObject);
		response.put("optionCount", optionCount);
		response.put("questionOptionObj", questionOptionObj);

		return response;
	}

	@Override
	public Optional<CaseSetForService> getCaseSetServiceByFromNumber(String fromNumber, String serviceType) {

		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyById method");

		try {

			return Optional.ofNullable(
					caseSetServiceRepository.findByFromNumberAndServiceType(fromNumber, serviceType).orElse(null));

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public Optional<CaseSetForService> getCaseSetServiceById(long serviceId) {
		logger.info("CaseSetForServiceImpl - Inside getCaseSetServiceById method");

		try {

			return caseSetServiceRepository.findById(serviceId);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addCommunityCaseSupport(AddCommunityCaseSupportRequest addCommunityCaseSupport, UserDTO userDTO) {

		logger.info("CaseServiceImpl - Inside addCommunityCaseSupport method");

		try {

			if (caseSetServiceRepository.existsByIdAndCommunityId(addCommunityCaseSupport.getCaseId(),
					addCommunityCaseSupport.getCommunityId())) {

				CaseSetForService caseSetForService = caseSetServiceRepository.findByIdAndCommunityId(
						addCommunityCaseSupport.getCaseId(), addCommunityCaseSupport.getCommunityId());

				// myright specific change
				if (addCommunityCaseSupport.getCommunityCaseSupport() != null
						&& addCommunityCaseSupport.getCommunityCaseSupport().size() > 0) {
					addCommunityCaseSupport.getCommunityCaseSupport().forEach(caseSupport -> {
						if (caseSupport.getCreatedDate() == null)
							caseSupport.setCreatedDate(new Date());
					});
					caseSetForService.setCaseReport(addCommunityCaseSupport.getCommunityCaseSupport());
				}
				save(caseSetForService);
				// update analytics
				caseSetServiceAnalyticsUtils.updateCaseSetServiceQuestionAnswers(
						modelMapper.map(caseSetForService, CaseSetForServiceDTO.class),
						caseSetForService.getCaseStatus().getStatus());
				return AppMessages.MSG_CHANGED_CASE_STATUS;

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
	public List<CommunityCaseSupport> getCommunityCaseReport(
			GetCommunityCaseReportRequest getCommunityCaseReportRequest, UserDTO userDTO) {

		logger.info("CaseServiceImpl - Inside getCommunityCaseReport method");

		try {

			if (caseSetServiceRepository.existsByIdAndCommunityId(getCommunityCaseReportRequest.getCaseId(),
					getCommunityCaseReportRequest.getCommunityId())) {

				CaseSetForService caseSetForService = caseSetServiceRepository.findByIdAndCommunityId(
						getCommunityCaseReportRequest.getCaseId(), getCommunityCaseReportRequest.getCommunityId());

				List<CommunityCaseSupport> supportList = new ArrayList<CommunityCaseSupport>();
				if (caseSetForService.getCaseReport() != null && caseSetForService.getCaseReport().size() > 0)
					supportList = caseSetForService.getCaseReport();

				return supportList;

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
	public List<GetCaseListForDashboardResponse> getCaseListForDashboard(
			GetCaseListForDashboardRequest getCaseListForDashboardRequest, UserDTO userDTO) {

		logger.info("CaseServiceImpl - Inside getCaseListForService method");

		try {

			List<CaseSetForService> caseSetList = new ArrayList<CaseSetForService>();

			caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(
					getCaseListForDashboardRequest.getCommunityId(), getCaseListForDashboardRequest.getLanguageId());

			if (Objects.nonNull(caseSetList)) {

				List<MasterService> masterServiceList = masterServiceRepository
						.findByCommunityIdAndLanguageIdAndIsActiveTrue(getCaseListForDashboardRequest.getCommunityId(),
								getCaseListForDashboardRequest.getSelectedLanguage() != null
										? getCaseListForDashboardRequest.getSelectedLanguage()
										: 1);

				Map<Long, String> serviceNameMapping = new HashMap<Long, String>();
				List<ServiceQuestions> genderQuestions = new ArrayList<>();
				List<ServiceQuestions> keyPopQuestions = new ArrayList<>();
				for (MasterService masterService : masterServiceList) {
					serviceNameMapping.put(masterService.getServiceId(), masterService.getName());
				}

				List<GetCaseListForDashboardResponse> responseCaseList = new ArrayList<GetCaseListForDashboardResponse>();

				for (CaseSetForService caseSet : caseSetList) {
					if (genderQuestions.size() == 0 && caseSet.getQuestionResponse() != null
							&& caseSet.getQuestionResponse().size() > 0)
						genderQuestions = masterDataService.getServiceQuestionsByServiceQuestionId(
								caseSet.getCommunityId(), caseSet.getServiceId(),
								getCaseListForDashboardRequest.getGenderQuestionId());

					if (keyPopQuestions.size() == 0 && caseSet.getQuestionResponse() != null
							&& caseSet.getQuestionResponse().size() > 1)
						keyPopQuestions = masterDataService.getServiceQuestionsByServiceQuestionId(
								caseSet.getCommunityId(), caseSet.getServiceId(),
								getCaseListForDashboardRequest.getKeyPopulationQuestionId());

					int indexOfLanguage = getLanguageIndex(genderQuestions,
							getCaseListForDashboardRequest.getLanguageId());
					int indexOfGenderQuestion = getGenderQuestionIndex(caseSet.getQuestionResponse(),
							getCaseListForDashboardRequest.getGenderQuestionId());
					int indexOfKeyPopulationQuestion = getKeyPopulationIndex(caseSet.getQuestionResponse(),
							getCaseListForDashboardRequest.getKeyPopulationQuestionId());

					GetCaseListForDashboardResponse caseListForDashboardResponse = new GetCaseListForDashboardResponse();

					caseListForDashboardResponse.setCaseId(caseSet.getId());
					caseListForDashboardResponse.setUserId(caseSet.getUserId());
					caseListForDashboardResponse.setServiceId(caseSet.getServiceId());
					caseListForDashboardResponse.setServiceName(serviceNameMapping.get(caseSet.getServiceId()));
					caseListForDashboardResponse.setUserName(caseSet.getUserDetails().getUserName());
					caseListForDashboardResponse
							.setCoordinates(caseSet.getUserDetails().getLocation().getCoordinates());
					caseListForDashboardResponse.setLanguageId(caseSet.getLanguageId());
					caseListForDashboardResponse.setCaseCategory(caseSet.getCaseCategory());
					caseListForDashboardResponse.setCaseReport(caseSet.getCaseReport());
					caseListForDashboardResponse.setCaseStatus(caseSet.getCaseStatus().getStatus());
					User user = userRepository.findByIdAndCommunityId(caseSet.getUserId(), caseSet.getCommunityId());

					boolean flagGenderQuestion = checkGenderQuestion(caseSet,
							getCaseListForDashboardRequest.getGenderQuestionId());
					if (flagGenderQuestion) {
						if (caseListForDashboardResponse.getGender() == null && caseSet.getQuestionResponse() != null
								&& caseSet.getQuestionResponse().size() > 0
								&& caseSet.getQuestionResponse().get(indexOfGenderQuestion) != null
								&& caseSet.getQuestionResponse().get(indexOfGenderQuestion).getResponse() != null
								&& caseSet.getQuestionResponse().get(indexOfGenderQuestion).getResponse()
								.getValue() != null
								&& caseSet.getQuestionResponse().get(indexOfGenderQuestion).getId() != null) {

							if (genderQuestions != null && genderQuestions.size() > 0
									&& genderQuestions.get(indexOfLanguage) != null) {
								for (Entry<String, String> entry : genderQuestions.get(indexOfLanguage)
										.getOptionMap().entrySet())

									if (caseSet.getQuestionResponse().get(indexOfGenderQuestion).getResponse()
											.getValue().get(0).toString().equalsIgnoreCase(entry.getKey())) {
										caseListForDashboardResponse.setGender(entry.getValue());
									}

							}
						}
					}

					boolean flagKeyPopulationQuestion = checkKeyPopulationQuestion(caseSet,
							getCaseListForDashboardRequest.getGenderQuestionId());
					if (flagKeyPopulationQuestion) {
						if (caseListForDashboardResponse.getKeyPopulation() == null
								&& caseSet.getQuestionResponse() != null && caseSet.getQuestionResponse().size() > 1
								&& caseSet.getQuestionResponse().get(indexOfKeyPopulationQuestion) != null
								&& caseSet.getQuestionResponse().get(indexOfKeyPopulationQuestion).getResponse() != null
								&& caseSet.getQuestionResponse().get(indexOfKeyPopulationQuestion).getResponse()
								.getValue() != null
								&& caseSet.getQuestionResponse().get(indexOfKeyPopulationQuestion).getId() != null) {
							if (keyPopQuestions != null && keyPopQuestions.size() > 0
									&& keyPopQuestions.get(indexOfLanguage) != null) {
								for (Entry<String, String> entry : keyPopQuestions.get(indexOfLanguage)
										.getOptionMap().entrySet())

									if (caseSet.getQuestionResponse().get(indexOfKeyPopulationQuestion).getResponse()
											.getValue().get(0).toString().equalsIgnoreCase(entry.getKey())) {
										caseListForDashboardResponse.setKeyPopulation(entry.getValue());
									}

							}
						}
					}

					caseListForDashboardResponse.setCreatedDate(caseSet.getCreatedDate());
					caseListForDashboardResponse.setNearmeCaseIdDetails(
							caseSet.getNearmeCaseIdDetails() != null ? caseSet.getNearmeCaseIdDetails() : null);
					responseCaseList.add(caseListForDashboardResponse);
				}

				return responseCaseList;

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

	private boolean checkKeyPopulationQuestion(CaseSetForService caseSet, Long keyPopulationId) {
		boolean flag = false;
		try {
			for (QuestionResponse response : caseSet.getQuestionResponse()) {
				if (response.getId().equals(keyPopulationId)) {
					flag = true;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return flag;
	}

	private boolean checkGenderQuestion(CaseSetForService caseSet, Long genderQuestionId) {
		boolean flag = false;
		try {
			for (QuestionResponse response : caseSet.getQuestionResponse()) {
				if (response.getId().equals(genderQuestionId)) {
					flag = true;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return flag;
	}

	private int getLanguageIndex(List<ServiceQuestions> genderQuestions, Long languageId) {
		int response = 0;
		try {
			for (int i = 0; i < genderQuestions.size(); i++) {
				if (genderQuestions.get(i).getLanguageId().equals(languageId)) {
					response = i;
					return response;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return response;
	}

	private int getKeyPopulationIndex(List<QuestionResponse> questionResponse, Long keyPopulationQuestionId) {
		int response = 0;
		try {
			for (int i = 0; i < questionResponse.size(); i++) {
				if (questionResponse.get(i).getId().equals(keyPopulationQuestionId)) {
					response = i;
					return response;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return response;
	}

	private int getGenderQuestionIndex(List<QuestionResponse> questionResponse, Long genderQuestionId) {
		int response = 0;
		try {
			for (int i = 0; i < questionResponse.size(); i++) {
				if (questionResponse.get(i).getId().equals(genderQuestionId)) {
					response = i;
					return response;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return response;
	}

	private List<CaseSetForService> filteredCaseSetListBasedOnLocationFlag(
			GetCaseListForServiceRequest getCaseListForServiceRequest, List<CaseSetForService> caseSetList) {

		Set<Long> userIds = new HashSet<Long>();

		User loginUser = userRepository.findByIdAndCommunityIdAndIsActiveTrue(getCaseListForServiceRequest.getUserId(),
				getCaseListForServiceRequest.getCommunityId());

		if (loginUser != null) {
			Integer locationLevels = 0;
			if (!loginUser.getUserLocationDetails().getCountryId().equals(0L))
				locationLevels = 1;
			if (loginUser.getUserLocationDetails().getProvinceId().size() > 0)
				locationLevels = 2;
			if (loginUser.getUserLocationDetails().getCityId().size() > 0)
				locationLevels = 3;

			for (CaseSetForService caseService : caseSetList) {
				User user = userRepository.findByIdAndCommunityIdAndIsActiveTrue(caseService.getUserId(),
						getCaseListForServiceRequest.getCommunityId());
				if (user != null) {
					if (user.getLocationFlag()) {

						if (locationLevels == 1) {
							if (loginUser.getUserLocationDetails().getCountryId()
									.equals(user.getUserLocationDetails().getCountryId()))
								userIds.add(caseService.getUserId());
						} else if (locationLevels == 2) {
							if ((loginUser.getUserLocationDetails().getCountryId()
									.equals(user.getUserLocationDetails().getCountryId()))) {
								if (loginUser.getUserLocationDetails().getProvinceId().size() > 0) {
									List<Long> tempProvinceIds = new ArrayList<Long>();
									for (int q = 0; q < user.getUserLocationDetails().getProvinceId().size(); q++) {
										if (loginUser.getUserLocationDetails().getProvinceId()
												.contains(user.getUserLocationDetails().getProvinceId().get(q))) {
											tempProvinceIds.add(user.getUserLocationDetails().getProvinceId().get(q));
											if (tempProvinceIds.size() > 0) {
												userIds.add(caseService.getUserId());
											}
										}
									}
								}
							}
						} else if (locationLevels == 3) {
							if ((loginUser.getUserLocationDetails().getCountryId()
									.equals(user.getUserLocationDetails().getCountryId()))) {
								if (loginUser.getUserLocationDetails().getProvinceId().size() > 0
										&& loginUser.getUserLocationDetails().getCityId().size() > 0) {
									List<Long> tempProvinceIds = new ArrayList<Long>();
									List<Long> tempCityIds = new ArrayList<Long>();
									for (int r = 0; r < user.getUserLocationDetails().getProvinceId().size(); r++) {
										if (loginUser.getUserLocationDetails().getProvinceId()
												.contains(user.getUserLocationDetails().getProvinceId().get(r))) {
											tempProvinceIds.add(user.getUserLocationDetails().getProvinceId().get(r));
										}
									}
									for (int t = 0; t < user.getUserLocationDetails().getCityId().size(); t++) {
										if (loginUser.getUserLocationDetails().getCityId()
												.contains(user.getUserLocationDetails().getCityId().get(t))) {
											tempCityIds.add(user.getUserLocationDetails().getCityId().get(t));
										}
									}
									if (tempProvinceIds.size() > 0 && tempCityIds.size() > 0) {
										userIds.add(caseService.getUserId());
									}
								}
							}
						}
					}
				}

			}
		}

		List<CaseSetForService> responseCasesList = new ArrayList<CaseSetForService>();

		for (CaseSetForService caseSetForService : caseSetList) {
			if (userIds.contains(caseSetForService.getUserId()))
				responseCasesList.add(caseSetForService);
		}

		return responseCasesList;
	}

	@Override
	public List<IndicatorResponse> getDashboardChartInfoUsingCommunity(
			GetDashboardChartInfoForServiceUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest,
			UserDTO userDTO) {
		List<IndicatorResponse> serviceIndicatorResponses = new ArrayList<IndicatorResponse>();
		// Get all master active service Questions
		List<ServiceQuestions> masterServiceQuestions = serviceQuestionsRepository
				.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(
						getDashboardChartInfoUsingCommunityIdRequest.getCommunityId(),
						getDashboardChartInfoUsingCommunityIdRequest.getLanguageId());

		Map<Long, List<ServiceDependentQuestions>> deptQusetionListMap = new HashMap<Long, List<ServiceDependentQuestions>>();

		// Get all cases by community, language id
		List<CaseSetForService> caseSetServiceList = caseSetServiceRepository
				.findByCommunityIdAndLanguageIdAndIsActiveTrueOrderByServiceIdAsc(
						getDashboardChartInfoUsingCommunityIdRequest.getCommunityId(),
						getDashboardChartInfoUsingCommunityIdRequest.getLanguageId());

		// Create response objects
		caseSetServiceList.forEach(service -> {
			// check if service id is already present in list
			IndicatorResponse serviceIndicatorResponse = serviceIndicatorResponses.stream()
					.filter(surveyRes -> service.getServiceId().equals(surveyRes.getServiceId())).findFirst()
					.orElse(new IndicatorResponse());
			// add details to response object
			serviceIndicatorResponse.setServiceId(service.getServiceId());
			serviceIndicatorResponse.setServiceName(service.getServiceName());
			// set channel count
			if (service.getCommunicationDetails() == null || service.getCommunicationDetails().getChannel() == null)
				service.setCommunicationDetails(new CommunicationDetails("WebApp"));
			if (serviceIndicatorResponse.getChannelCount().containsKey(service.getCommunicationDetails().getChannel()))
				serviceIndicatorResponse.getChannelCount().put(service.getCommunicationDetails().getChannel(),
						serviceIndicatorResponse.getChannelCount().get(service.getCommunicationDetails().getChannel())
								+ 1);
			else
				serviceIndicatorResponse.getChannelCount().put(service.getCommunicationDetails().getChannel(), 1);

			service.getQuestionResponse().forEach(questionResponse -> {
				if (questionResponse.getType() != null) {
					if (questionResponse.getType().equalsIgnoreCase("numeric")
							|| questionResponse.getType().equalsIgnoreCase("radio")
							|| questionResponse.getType().equalsIgnoreCase("dropdown")
							|| questionResponse.getType().equalsIgnoreCase("checkbox")) {
						// check if question already exist
						QuestionResponseCount questionResponseCount = serviceIndicatorResponse.getData().stream()
								.filter(qtRes -> questionResponse.getId().equals(qtRes.getQuestionId())).findFirst()
								.orElse(new QuestionResponseCount());
						// get question count
						ServiceQuestions masterQt = masterServiceQuestions.stream()
								.filter(masterQs -> masterQs.getServiceQuestionId().equals(questionResponse.getId()))
								.findFirst().orElse(null);
						if (masterQt != null) {
							questionResponseCount.setQuestionId(questionResponse.getId());
							questionResponseCount.setQuestionName(masterQt.getQuestion());
							questionResponseCount
									.setLanguageId(getDashboardChartInfoUsingCommunityIdRequest.getLanguageId());
							// get the question from master list
							if (masterQt != null && questionResponse.getResponse() != null
									&& questionResponse.getResponse().getValue() != null
									&& questionResponse.getResponse().getValue().size() > 0
									&& questionResponse.getResponse().getValue().get(0) != null
									&& !questionResponse.getResponse().getValue().get(0).toString().isEmpty()) {
								extractedServiceQuestionResponses(getDashboardChartInfoUsingCommunityIdRequest,
										deptQusetionListMap, serviceIndicatorResponse, questionResponse,
										questionResponseCount, masterQt);
							}
						}
					}
				}
			});
			IndicatorResponse surveyRep = serviceIndicatorResponses.stream()
					.filter(surveyRes -> service.getServiceId().equals(surveyRes.getServiceId())).findFirst()
					.orElse(null);
			if (surveyRep == null)
				serviceIndicatorResponses.add(serviceIndicatorResponse);
			else
				serviceIndicatorResponses.forEach(surveys -> {
					if (serviceIndicatorResponse.getServiceId().equals(surveys.getServiceId())) {
						surveys.setChannelCount(serviceIndicatorResponse.getChannelCount());
						surveys.setData(serviceIndicatorResponse.getData());
					}
				});

		});

		return serviceIndicatorResponses;

	}

	private void extractedServiceQuestionResponses(
			GetDashboardChartInfoForServiceUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest,
			Map<Long, List<ServiceDependentQuestions>> deptQusetionListMap, IndicatorResponse serviceIndicatorResponse,
			QuestionResponse questionResponse, QuestionResponseCount questionResponseCount, ServiceQuestions masterQt) {
		// check if response is option_
		boolean flag = false;
		if (questionResponse.getResponse().getValue().get(0).toString().toLowerCase().trim().contains("option_"))
			for (Entry<String, String> entry : masterQt.getOptionMap().entrySet())

				if (questionResponse.getResponse().getValue().get(0).toString().trim().toLowerCase()
						.equalsIgnoreCase(entry.getKey().trim().toLowerCase())) {
					JSONArray array = new JSONArray();
					array.add(entry.getValue());
					questionResponse.setResponse(new Response(array));
					flag = true;
				}
		if (flag) {
			if (questionResponse.getResponse().getValue().get(0).toString().trim() != null) {
				if (questionResponseCount.getOptionMap()
						.containsKey(questionResponse.getResponse().getValue().get(0).toString().trim())) {
					questionResponseCount.getOptionMap().put(questionResponse.getResponse().getValue().get(0).toString().trim(),
							questionResponseCount.getOptionMap()
									.get(questionResponse.getResponse().getValue().get(0).toString().trim()) + 1);
				} else {
					questionResponseCount.getOptionMap().put(questionResponse.getResponse().getValue().get(0).toString().trim(), 1);
				}

			}

		} else {
			if (questionResponse.getResponse().getValue().get(0).toString().trim() != null) {
				if (questionResponseCount.getOptionMap()
						.containsKey(questionResponse.getResponse().getValue().get(0).toString().trim())) {
					questionResponseCount.getOptionMap().put(questionResponse.getOptionMap().get(questionResponse.getResponse().getValue().get(0).toString().trim()),
							questionResponseCount.getOptionMap()
									.get(questionResponse.getResponse().getValue().get(0).toString().trim()) + 1);
				} else {
					questionResponseCount.getOptionMap().put(questionResponse.getOptionMap().get(questionResponse.getResponse().getValue().get(0).toString().trim()), 1);
				}

			}

		}
		// check for subquestions
		if (questionResponse.getDependentQuestionResponse() != null
				&& questionResponse.getDependentQuestionResponse().size() > 0) {

			extractedDependentQuestions(getDashboardChartInfoUsingCommunityIdRequest, deptQusetionListMap,
					questionResponse, questionResponseCount, masterQt);
		}
		// set question count
		QuestionResponseCount questionTestCount = serviceIndicatorResponse.getData().stream()
				.filter(qtRes -> questionResponse.getId().equals(qtRes.getQuestionId())).findFirst().orElse(null);
		if (questionTestCount == null)
			serviceIndicatorResponse.getData().add(questionResponseCount);
		else
			serviceIndicatorResponse.getData().forEach(question -> {
				if (question.getQuestionId().equals(questionResponseCount.getQuestionId())) {
					question.setOptionMap(questionResponseCount.getOptionMap());
					question.setLanguageId(questionResponseCount.getLanguageId());
					question.setDependentQuestionResponse(questionResponseCount.getDependentQuestionResponse());
				}
			});
	}


	private void extractedDependentQuestions(
			GetDashboardChartInfoForServiceUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest,
			Map<Long, List<ServiceDependentQuestions>> deptQusetionListMap, QuestionResponse questionResponse,
			QuestionResponseCount questionResponseCount, ServiceQuestions masterQt) {
		questionResponse.getDependentQuestionResponse().forEach(deptResponse -> {
			if (deptResponse.getType().equalsIgnoreCase("numeric") || deptResponse.getType().equalsIgnoreCase("radio")
					|| deptResponse.getType().equalsIgnoreCase("dropdown")
					|| deptResponse.getType().equalsIgnoreCase("checkbox")) {
				List<ServiceDependentQuestions> dependentServiceQuestions = new ArrayList<ServiceDependentQuestions>();
				if (deptQusetionListMap.containsKey(masterQt.getServiceQuestionId()))
					dependentServiceQuestions = deptQusetionListMap.get(masterQt.getServiceQuestionId());
				else {// Get all dependent master active service Questions
					dependentServiceQuestions = serviceDependentQuestionsRepository
							.findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(masterQt.getServiceQuestionId(),
									getDashboardChartInfoUsingCommunityIdRequest.getLanguageId());
					deptQusetionListMap.put(masterQt.getServiceQuestionId(), dependentServiceQuestions);
				}
				// check if question already exist
				QuestionResponseCount questionDeptResponseCount = questionResponseCount.getDependentQuestionResponse()
						.stream().filter(qtRes -> deptResponse.getId().equals(qtRes.getQuestionId())).findFirst()
						.orElse(new QuestionResponseCount());
				// get question count
				ServiceDependentQuestions masterDeptQt = dependentServiceQuestions.stream()
						.filter(masterQs -> deptResponse.getId().equals(masterQs.getId()))
						.findFirst().orElse(null);
				if (masterDeptQt != null) {
					questionDeptResponseCount.setQuestionId(deptResponse.getId());
					questionDeptResponseCount.setQuestionName(masterDeptQt.getQuestion());
					// get the question from master list
					if (deptResponse.getResponse() != null && deptResponse.getResponse().getValue() != null
							&& deptResponse.getResponse().getValue().size() > 0
							&& deptResponse.getResponse().getValue().get(0) != null
							&& !deptResponse.getResponse().getValue().get(0).toString().isEmpty()) {
						// check if response is option_
						boolean flagDepQue = false;
						if (deptResponse.getResponse().getValue().get(0).toString().toLowerCase().trim().contains("option_"))
							for (Entry<String, String> entry : masterDeptQt.getOptionMap().entrySet())
								if (deptResponse.getResponse().getValue().get(0).toString().trim().toLowerCase()
										.equalsIgnoreCase(entry.getKey().trim().toLowerCase())) {
									JSONArray array = new JSONArray();
									array.add(entry.getValue());
									deptResponse.setResponse(new Response(array));
									flagDepQue = true;
								}

						if (flagDepQue) {
							if (deptResponse.getResponse().getValue().get(0).toString().trim() != null) {
								if (questionDeptResponseCount.getOptionMap()
										.containsKey(deptResponse.getResponse().getValue().get(0).toString().trim()))
									questionDeptResponseCount.getOptionMap().put(
											deptResponse.getResponse().getValue().get(0).toString().trim(),
											questionDeptResponseCount.getOptionMap()
													.get(deptResponse.getResponse().getValue().get(0).toString().trim()) + 1);
								else
									questionDeptResponseCount.getOptionMap()
											.put(deptResponse.getResponse().getValue().get(0).toString().trim(), 1);
							}

						} else {
							if (deptResponse.getResponse().getValue().get(0).toString().trim() != null) {
								if (questionDeptResponseCount.getOptionMap()
										.containsKey(deptResponse.getResponse().getValue().get(0).toString().trim()))
									questionDeptResponseCount.getOptionMap().put(
											deptResponse.getOptionMap().get(deptResponse.getResponse().getValue().get(0).toString().trim()),
											questionDeptResponseCount.getOptionMap()
													.get(deptResponse.getResponse().getValue().get(0).toString().trim()) + 1);
								else
									questionDeptResponseCount.getOptionMap()
											.put(deptResponse.getOptionMap().get(deptResponse.getResponse().getValue().get(0).toString().trim()), 1);
							}
						}
						// set dependent questions
						QuestionResponseCount questionDeptTestCount = questionResponseCount
								.getDependentQuestionResponse().stream()
								.filter(qtRes -> deptResponse.getId().equals(qtRes.getQuestionId())).findFirst()
								.orElse(null);
						if (questionDeptTestCount == null)
							questionResponseCount.getDependentQuestionResponse().add(questionDeptResponseCount);
						else
							questionResponseCount.getDependentQuestionResponse().forEach(question -> {
								if (question.getQuestionId().equals(questionDeptResponseCount.getQuestionId())) {
									question.setOptionMap(questionDeptResponseCount.getOptionMap());
									question.setLanguageId(questionDeptResponseCount.getLanguageId());
									question.setDependentQuestionResponse(
											questionDeptResponseCount.getDependentQuestionResponse());
								}
							});
					}
					// check for subquestions
					if (deptResponse.getDependentQuestionResponse() != null
							&& deptResponse.getDependentQuestionResponse().size() > 0) {

						extractedDependentQuestions(getDashboardChartInfoUsingCommunityIdRequest, deptQusetionListMap,
								deptResponse, questionResponseCount, masterDeptQt);
					}
				}

			}

		});
	}


	private void extractedDependentQuestions(
			GetDashboardChartInfoForServiceUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest,
			Map<Long, List<ServiceDependentQuestions>> deptQusetionListMap, QuestionResponse questionResponse,
			QuestionResponseCount questionResponseCount, ServiceDependentQuestions masterQt) {
		questionResponse.getDependentQuestionResponse().forEach(deptResponse -> {
			if (deptResponse.getType().equalsIgnoreCase("numeric") || deptResponse.getType().equalsIgnoreCase("radio")
					|| deptResponse.getType().equalsIgnoreCase("dropdown")
					|| deptResponse.getType().equalsIgnoreCase("checkbox")) {
				List<ServiceDependentQuestions> dependentServiceQuestions = new ArrayList<ServiceDependentQuestions>();
				if (deptQusetionListMap.containsKey(masterQt.getId()))
					dependentServiceQuestions = deptQusetionListMap.get(masterQt.getQuestionId());
				else {// Get all dependent master active survey Questions
					dependentServiceQuestions = serviceDependentQuestionsRepository
							.findByQuestionIdAndLanguageIdAndIsActiveIsTrue(masterQt.getQuestionId(),
									getDashboardChartInfoUsingCommunityIdRequest.getLanguageId());
					deptQusetionListMap.put(masterQt.getQuestionId(), dependentServiceQuestions);
				}
				// check if question already exist
				QuestionResponseCount questionDeptResponseCount = questionResponseCount.getDependentQuestionResponse()
						.stream().filter(qtRes -> deptResponse.getId().equals(qtRes.getQuestionId())).findFirst()
						.orElse(new QuestionResponseCount());
				// get question count
				ServiceDependentQuestions masterDeptQt = dependentServiceQuestions.stream()
						.filter(masterQs -> deptResponse.getId().equals(masterQs.getId()))
						.findFirst().orElse(null);
				if (masterDeptQt != null) {
					questionDeptResponseCount.setQuestionId(deptResponse.getId());
					questionDeptResponseCount.setQuestionName(masterDeptQt.getQuestion());
					// get the question from master list
					if (deptResponse.getResponse() != null && deptResponse.getResponse().getValue() != null
							&& deptResponse.getResponse().getValue().size() > 0
							&& deptResponse.getResponse().getValue().get(0) != null
							&& !deptResponse.getResponse().getValue().get(0).toString().isEmpty()) {
						// check if response is option_
						if (deptResponse.getResponse().getValue().get(0).toString().toLowerCase().contains("option_"))
							for (Entry<String, String> entry : masterDeptQt.getOptionMap().entrySet())

								if (deptResponse.getResponse().getValue().get(0).toString().toLowerCase()
										.equalsIgnoreCase(entry.getKey().toLowerCase())) {
									JSONArray array = new JSONArray();
									array.add(entry.getValue());
									deptResponse.setResponse(new Response(array));
								}

						if (questionDeptResponseCount.getOptionMap()
								.containsKey(deptResponse.getResponse().getValue().get(0).toString()))
							questionDeptResponseCount.getOptionMap().put(
									deptResponse.getResponse().getValue().get(0).toString(),
									questionDeptResponseCount.getOptionMap()
											.get(deptResponse.getResponse().getValue().get(0).toString()) + 1);
						else
							questionDeptResponseCount.getOptionMap()
									.put(deptResponse.getResponse().getValue().get(0).toString(), 1);

						// set dependent questions
						QuestionResponseCount questionDeptTestCount = questionResponseCount
								.getDependentQuestionResponse().stream()
								.filter(qtRes -> deptResponse.getId().equals(qtRes.getQuestionId())).findFirst()
								.orElse(null);
						if (questionDeptTestCount == null)
							questionResponseCount.getDependentQuestionResponse().add(questionDeptResponseCount);
						else
							questionResponseCount.getDependentQuestionResponse().forEach(question -> {
								if (question.getQuestionId().equals(questionDeptResponseCount.getQuestionId())) {
									question.setOptionMap(questionDeptResponseCount.getOptionMap());
									question.setLanguageId(questionDeptResponseCount.getLanguageId());
									question.setDependentQuestionResponse(
											questionDeptResponseCount.getDependentQuestionResponse());
								}
							});

					}
					// check for subquestions
					if (deptResponse.getDependentQuestionResponse() != null
							&& deptResponse.getDependentQuestionResponse().size() > 0) {

						extractedDependentQuestions(getDashboardChartInfoUsingCommunityIdRequest, deptQusetionListMap,
								deptResponse, questionResponseCount, masterDeptQt);
					}
				}
			}

		});

	}

	@Override
	public GetSupportAnalysisByCommunityIdResponse getServiceSupportAnalysisByCommunityId(
			GetServiceAnalysisByCommunityIdRequest getServiceAnalysisByCommunityIdRequest, UserDTO userDTO) {
		try {

			List<CaseSetForService> caseSetList = new ArrayList<CaseSetForService>();
			List<GetServiceSupportAnalysisByCommunityIdResponse> serviceAnalysisList = new ArrayList<GetServiceSupportAnalysisByCommunityIdResponse>();

			if (getServiceAnalysisByCommunityIdRequest.getCommunityId() != null)
				caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(
						getServiceAnalysisByCommunityIdRequest.getCommunityId(),
						getServiceAnalysisByCommunityIdRequest.getLanguageId());

			Map<String, List<GetServiceSupportAnalysisByCommunityIdResponse>> supportMap = new HashMap<String, List<GetServiceSupportAnalysisByCommunityIdResponse>>();
			int emergencyCounter = 0;
			int legalCounter = 0;

			for (CaseSetForService caseSet : caseSetList) {
				emergencyCounter = 0;
				legalCounter = 0;
				if (caseSet.getCaseReport() != null) {

					for (CommunityCaseSupport supportList : caseSet.getCaseReport()) {

						// for Medical Support,Hardship Support,Nutrition
						// Support,Refer
						if (supportList.getSupportId() == 1 || supportList.getSupportId() == 2
								|| supportList.getSupportId() == 4 || supportList.getSupportId() == 5) {
							emergencyCounter++;
						}
						// for Legal Support
						if (supportList.getSupportId() == 3) {
							legalCounter++;
						}
					}

				}

				if (emergencyCounter > 0) {
					if (supportMap.containsKey("emergency aid")) {
						serviceAnalysisList = supportMap.get("emergency aid");
					} else {
						serviceAnalysisList = new ArrayList<GetServiceSupportAnalysisByCommunityIdResponse>();
					}

					GetServiceSupportAnalysisByCommunityIdResponse getServiceAnalysis = new GetServiceSupportAnalysisByCommunityIdResponse();
					getServiceAnalysis.setCaseId(caseSet.getId());
					getServiceAnalysis.setUserId(caseSet.getUserId());
					getServiceAnalysis.setCommunityId(caseSet.getCommunityId());
					getServiceAnalysis.setUserName(
							(caseSet.getUserDetails() != null && caseSet.getUserDetails().getUserName() != null)
									? caseSet.getUserDetails().getUserName()
									: null);
					getServiceAnalysis.setCreatedDate(caseSet.getCreatedDate());
					getServiceAnalysis.setServiceId(caseSet.getServiceId());
					getServiceAnalysis.setServiceName(caseSet.getServiceName());
					getServiceAnalysis.setCaseStatus(caseSet.getCaseStatus().getStatus());
					getServiceAnalysis.setQuestionResponseAnalysis(
							questionResponseAnalysisForSupport(caseSet.getQuestionResponse()));
					getServiceAnalysis.setLanguageId(caseSet.getLanguageId());
					getServiceAnalysis
							.setChannelType(caseSet.getServiceType() != null ? caseSet.getServiceType() : null);
					getServiceAnalysis
							.setCaseCategory(caseSet.getCaseCategory() != null ? caseSet.getCaseCategory() : null);
					getServiceAnalysis.setLocationDetails(
							caseSet.getLocationDetails() != null ? caseSet.getLocationDetails() : null);
					getServiceAnalysis
							.setCaseHistory(caseSet.getCaseHistory() != null ? caseSet.getCaseHistory() : null);
					getServiceAnalysis.setCaseReport(caseSet.getCaseReport() != null ? caseSet.getCaseReport() : null);

					serviceAnalysisList.add(getServiceAnalysis);
					supportMap.put("emergency aid", serviceAnalysisList);

				}
				if (legalCounter > 0) {
					if (supportMap.containsKey("legal aid")) {
						serviceAnalysisList = supportMap.get("legal aid");
					} else {
						serviceAnalysisList = new ArrayList<GetServiceSupportAnalysisByCommunityIdResponse>();
					}
					GetServiceSupportAnalysisByCommunityIdResponse getServiceAnalysis = new GetServiceSupportAnalysisByCommunityIdResponse();
					getServiceAnalysis.setCaseId(caseSet.getId());
					getServiceAnalysis.setUserId(caseSet.getUserId());
					getServiceAnalysis.setCommunityId(caseSet.getCommunityId());
					getServiceAnalysis.setUserName(
							(caseSet.getUserDetails() != null && caseSet.getUserDetails().getUserName() != null)
									? caseSet.getUserDetails().getUserName()
									: null);
					getServiceAnalysis.setCreatedDate(caseSet.getCreatedDate());
					getServiceAnalysis.setServiceId(caseSet.getServiceId());
					getServiceAnalysis.setServiceName(caseSet.getServiceName());
					getServiceAnalysis.setCaseStatus(caseSet.getCaseStatus().getStatus());
					getServiceAnalysis.setQuestionResponseAnalysis(
							questionResponseAnalysisForSupport(caseSet.getQuestionResponse()));
					getServiceAnalysis.setLanguageId(caseSet.getLanguageId());
					getServiceAnalysis
							.setChannelType(caseSet.getServiceType() != null ? caseSet.getServiceType() : null);
					getServiceAnalysis
							.setCaseCategory(caseSet.getCaseCategory() != null ? caseSet.getCaseCategory() : null);
					getServiceAnalysis.setLocationDetails(
							caseSet.getLocationDetails() != null ? caseSet.getLocationDetails() : null);
					getServiceAnalysis
							.setCaseHistory(caseSet.getCaseHistory() != null ? caseSet.getCaseHistory() : null);
					getServiceAnalysis.setCaseReport(caseSet.getCaseReport() != null ? caseSet.getCaseReport() : null);

					serviceAnalysisList.add(getServiceAnalysis);
					supportMap.put("legal aid", serviceAnalysisList);
				}
			}

			return new GetSupportAnalysisByCommunityIdResponse(supportMap);

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<CaseSetForService> filteredCaseSetListBasedOnNetworkFlag(
			GetCaseListForServiceRequest getCaseListForServiceRequest, List<CaseSetForService> caseSetList) {

		Set<Long> userIds = new HashSet<Long>();
		Set<Long> networkFlagUserIds = new HashSet<Long>();
		String responseUser = "";
		String cfmUser = "";

		User loginUser = userRepository.findByIdAndCommunityIdAndIsActiveTrue(getCaseListForServiceRequest.getUserId(),
				getCaseListForServiceRequest.getCommunityId());

		if (loginUser != null) {
			UserRegistrationInfo loginUserRegistrationInfo = userRegistrationInfoRepository
					.findByUserIdAndCommunityId(loginUser.getId(), getCaseListForServiceRequest.getCommunityId());
			if (loginUserRegistrationInfo.getRegistrationInfoList() != null
					&& loginUserRegistrationInfo.getRegistrationInfoList().getRegistrationInfo().size() > 0) {
				for (RegistrationInfo registrationInfo : loginUserRegistrationInfo.getRegistrationInfoList()
						.getRegistrationInfo()) {
					if (userQuestionLinkingRepository
							.existsByQuestionId(Long.valueOf(String.valueOf(registrationInfo.getQuestionId())))) {
						Map<Integer, String> optionMap = registrationInfo.getOptionMap();
						for (Entry<Integer, String> set : optionMap.entrySet()) {
							for (int b = 0; b < registrationInfo.getResponse().size(); b++) {
								if (set.getKey().equals(
										Integer.valueOf(String.valueOf(registrationInfo.getResponse().get(b))))) {
									responseUser = set.getValue();
								}
							}
						}
					}
				}
			}
		}

		UserQuestionLinking userQuestionLinking = userQuestionLinkingRepository.findById(1l).get();

		List<UserRegistrationInfo> userRegistrationInfo = userRegistrationInfoRepository
				.findByCommunityIdAndRegistrationInfoList_LanguageId(getCaseListForServiceRequest.getCommunityId(),
						getCaseListForServiceRequest.getSelectedLanguage());

		List<UserRegistrationInfo> networkUserRegistrationInfo = new ArrayList<UserRegistrationInfo>();

		if (userRegistrationInfo != null && userRegistrationInfo.size() > 0) {
			for (UserRegistrationInfo userReg : userRegistrationInfo) {
				if (userReg.getRegistrationInfoList().getRegistrationInfo() != null
						&& userReg.getRegistrationInfoList().getRegistrationInfo().size() > 0) {
					for (RegistrationInfo regInfo : userReg.getRegistrationInfoList().getRegistrationInfo()) {
						if (regInfo.getQuestionId()
								.equals(Integer.valueOf(String.valueOf(userQuestionLinking.getQuestionId())))) {
							if (!userReg.getUserId().equals(getCaseListForServiceRequest.getUserId())) {
								networkFlagUserIds.add(userReg.getUserId());
								networkUserRegistrationInfo.add(userReg);
							}
						}
					}
				}
			}
		}

		for (CaseSetForService caseService : caseSetList) {
			if (networkFlagUserIds.contains(caseService.getUserId())) {
				if (networkUserRegistrationInfo != null && networkUserRegistrationInfo.size() > 0) {
					for (int t = 0; t < networkUserRegistrationInfo.size(); t++) {
						for (RegistrationInfo registrationInfo : networkUserRegistrationInfo.get(t)
								.getRegistrationInfoList().getRegistrationInfo()) {
							if (userQuestionLinkingRepository.existsByQuestionId(
									Long.valueOf(String.valueOf(registrationInfo.getQuestionId())))) {
								Map<Integer, String> optionMap = registrationInfo.getOptionMap();
								for (Entry<Integer, String> set : optionMap.entrySet()) {
									for (int b = 0; b < registrationInfo.getResponse().size(); b++) {
										if (set.getKey().equals(Integer
												.valueOf(String.valueOf(registrationInfo.getResponse().get(b))))) {
											cfmUser = set.getValue();
											if (responseUser.equalsIgnoreCase(cfmUser))
												if ((!caseService.getUserId()
														.equals(getCaseListForServiceRequest.getUserId()))
														&& (networkUserRegistrationInfo.get(t).getUserId()
														.equals(caseService.getUserId())))
													userIds.add(caseService.getUserId());
										}
									}
								}
							}
						}
					}
				}
			}
		}

		List<CaseSetForService> responseCasesList = new ArrayList<CaseSetForService>();

		for (CaseSetForService caseSetForService : caseSetList) {
			if (userIds.contains(caseSetForService.getUserId()))
				responseCasesList.add(caseSetForService);
		}

		return responseCasesList;
	}

	private List<QuestionResponseAnalysis> questionResponseAnalysis(List<QuestionResponse> questionResponse) {

		List<QuestionResponseAnalysis> questionResponseList = new ArrayList<QuestionResponseAnalysis>();

		for (QuestionResponse response : questionResponse) {
			QuestionResponseAnalysis questionResponseAnalysis = new QuestionResponseAnalysis();
			questionResponseAnalysis.setQuestionId(response.getId());
			questionResponseAnalysis.setQuestionName(response.getQuestion());
			List<String> responseString = new ArrayList<String>();

			if (response.getResponse() != null) {
				JSONArray arr = response.getResponse().getValue();

				if (arr != null && arr.iterator().hasNext() && response.getOptionMap().containsKey(arr.iterator().next())) {
					for (int i = 0; i < arr.size(); i++) {
						if (arr.get(i).toString().contains("option_")) {
							responseString.add(response.getOptionMap().get(String.valueOf(arr.get(i))));
						} else {
							responseString.add(response.getOptionMap().get(arr.iterator().next()));
						}
					}
				} else {
					if (arr != null && arr.size() > 0) {
						if (String.valueOf(arr.iterator().next()) != null) {
							if (String.valueOf(arr.iterator().next()).contains("option_")) {
								responseString.add(response.getOptionMap().get(String.valueOf(arr.iterator().next())));
							} else {
								responseString.add(String.valueOf(arr.iterator().next()));
							}
						} else {
							responseString.add("");
						}
					}

				}
			}
			questionResponseAnalysis.setResponse(responseString);

			if (response.getDependentQuestionResponse() != null && response.getDependentQuestionResponse().size() > 0)
				questionResponseAnalysis.setDependentQuestionResponse(
						questionResponseAnalysis(response.getDependentQuestionResponse()));

			questionResponseList.add(questionResponseAnalysis);

		}
		return questionResponseList;
	}

	private List<QuestionResponseAnalysis> questionResponseAnalysisForSupport(List<QuestionResponse> questionResponse) {

		List<QuestionResponseAnalysis> questionResponseList = new ArrayList<QuestionResponseAnalysis>();

		for (QuestionResponse response : questionResponse) {
			QuestionResponseAnalysis questionResponseAnalysis = new QuestionResponseAnalysis();
			questionResponseAnalysis.setQuestionId(response.getId());
			questionResponseAnalysis.setQuestionName(response.getQuestion());
			List<String> responseString = new ArrayList<String>();

			if (response.getResponse() != null) {

				JSONArray arr = response.getResponse().getValue();

				if (arr != null && arr.iterator().hasNext()
						&& response.getOptionMap().containsKey(arr.iterator().next()))
					responseString.add(response.getOptionMap().get(arr.iterator().next()));
				else if (arr != null && arr.iterator().hasNext())
					responseString.add(String.valueOf(arr.iterator().next() != null ? arr.iterator().next() : ""));

			}
			questionResponseAnalysis.setResponse(responseString);

			if (response.getDependentQuestionResponse() != null && response.getDependentQuestionResponse().size() > 0)
				questionResponseAnalysis.setDependentQuestionResponse(
						questionResponseAnalysisForSupport(response.getDependentQuestionResponse()));

			questionResponseList.add(questionResponseAnalysis);

		}
		return questionResponseList;
	}

	private String getNetworkCode(String communityId, Long userId, Long questionId, Long languageId) {
		String responseString = "";
		try {
			if (questionId != null) {
				UserRegistrationInfo userRegInfo = userRegistrationInfoRepository.findByUserIdAndCommunityId(userId,
						communityId);
				if (userRegInfo != null) {
					if (userRegInfo.getRegistrationInfoList() != null) {
						for (RegistrationInfo regInfoList : userRegInfo.getRegistrationInfoList()
								.getRegistrationInfo()) {
							if (regInfoList.getQuestionId().equals(Integer.valueOf(String.valueOf(questionId)))) {
								if (regInfoList.getResponse() != null) {
									List<String> response = regInfoList.getResponse();
									for (int b = 0; b < response.size(); b++) {
										if (regInfoList.getOptionMap().containsKey(Integer.valueOf(response.get(b))))
											responseString = regInfoList.getOptionMap()
													.get(Integer.valueOf(response.get(b)));
									}
								}
							}
						}
					}
				} else {
					responseString = "";
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseString;
	}

	private List<CaseSummary> getCaseSummary(CaseSetForService caseSetForService) {
		List<CaseSummary> caseResolutionSummary = new ArrayList<CaseSummary>();
		try {
			if (caseSetForService.getCaseHistory() != null && caseSetForService.getCaseHistory().size() > 0) {
				for (CaseStatus caseStatus : caseSetForService.getCaseHistory()) {
					if (caseStatus.getCaseStatusResponse() != null) {
						CaseSummary caseSummary = new CaseSummary();
						caseSummary.setCaseStatus(caseStatus.getStatus());
						caseSummary.setCaseSummary(caseStatus.getCaseStatusResponse().getComments());
						caseResolutionSummary.add(caseSummary);
					}
				}
			}
			if (caseSetForService.getCaseStatus() != null) {
				if (caseSetForService.getCaseStatus().getCaseStatusResponse() != null) {
					CaseSummary caseSummary = new CaseSummary();
					caseSummary.setCaseStatus(caseSetForService.getCaseStatus().getStatus());
					caseSummary.setCaseSummary(caseSetForService.getCaseStatus().getCaseStatusResponse() != null
							? caseSetForService.getCaseStatus().getCaseStatusResponse().getComments()
							: "");
					caseResolutionSummary.add(caseSummary);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return caseResolutionSummary;
	}

	@Override
	public String bulkCaseForService(BulkCaseForServiceRequest bulkCaseForServiceRequest, UserDTO userDTO) {
		logger.info("CaseServiceImpl - Inside bulkUserRegistration method");

		try {
			if (communityRepository.existsById(bulkCaseForServiceRequest.getCommunityId())) {

				for (BulkCaseForServiceData bulkCaseForServiceData : bulkCaseForServiceRequest
						.getCaseForServiceData()) {

					CaseSetForService caseSetForService = addCaseForService(bulkCaseForServiceData.getJson_(), userDTO);

					MigratedCaseSetServiceDetails migratedCaseSetServiceDetails = new MigratedCaseSetServiceDetails(
							SequenceGenerator.generateSequence(MigratedCaseSetServiceDetails.SEQUENCE_NAME),
							bulkCaseForServiceData.getId(), bulkCaseForServiceData.getJson_(),
							caseSetForService.getId(), bulkCaseForServiceRequest.getCommunityId());

					migratedCaseSetForServiceRepository.save(migratedCaseSetServiceDetails);
				}
				return "Bulk Cases Added";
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

	public void sendTwillioMsg(List<User> userList, String message) {
		for (User user : userList) {
			if (user.getProfile().getPhoneNumber() != null) {

				Twilio.init(sid, pwd);
				List<String> users = new ArrayList<String>();
				users.add(user.getProfile().getPhoneNumber());
				users.forEach(phoneNumber -> {
					Message.creator(new com.twilio.type.PhoneNumber(phoneNumber),
							new com.twilio.type.PhoneNumber("+41798073277"), message).create();
				});
			}

		}

	}

	@Override
	public String assignResponderToCaseId(AssignResponderToCaseIdRequest assignResponderToCaseIdRequest,
										  UserDTO userDTO) {
		logger.info("CaseServiceImpl - Inside assignResponderToCaseId method");
		try {
			if (assignResponderToCaseIdRequest.getCommunityId() != null
					&& assignResponderToCaseIdRequest.getCaseId() != null) {

				if (communityRepository.existsById(assignResponderToCaseIdRequest.getCommunityId())) {

					Community community = communityRepository.findById(assignResponderToCaseIdRequest.getCommunityId())
							.get();

					if (community.getIsEnableResponderNotification()) {

						ResponderCaseIdLinking responderCaseIdLinking = new ResponderCaseIdLinking();

						if (responderCaseIdLinkingRepository.existsByCommunityIdAndCaseId(
								assignResponderToCaseIdRequest.getCommunityId(),
								assignResponderToCaseIdRequest.getCaseId())) {
							responderCaseIdLinking = responderCaseIdLinkingRepository.findByCommunityIdAndCaseId(
									assignResponderToCaseIdRequest.getCommunityId(),
									assignResponderToCaseIdRequest.getCaseId());
							responderCaseIdLinking = new ResponderCaseIdLinking(responderCaseIdLinking.getId(),
									assignResponderToCaseIdRequest.getCommunityId(),
									assignResponderToCaseIdRequest.getCaseId(),
									assignResponderToCaseIdRequest.getResponderId(),
									assignResponderToCaseIdRequest.getAssignBy(),
									responderCaseIdLinking.getCreatedDate(), new Date());
						} else {
							responderCaseIdLinking = new ResponderCaseIdLinking(
									SequenceGenerator.generateSequence(ResponderCaseIdLinking.SEQUENCE_NAME),
									assignResponderToCaseIdRequest.getCommunityId(),
									assignResponderToCaseIdRequest.getCaseId(),
									assignResponderToCaseIdRequest.getResponderId(),
									assignResponderToCaseIdRequest.getAssignBy(), new Date(), new Date());

						}
						responderCaseIdLinkingRepository.save(responderCaseIdLinking);

						return "Case assign to responder successfully";
					}
					throw new BadRequestException(ErrorMessages.COMMUNITY_RESPONDER_FLAG_NOT_FOUND);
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
	public MapStatsDashboardResponse getMapStatsForDashboard(String communityId, Long serviceId, Long questionId) {

		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyById method");

		try {

			List<CaseSetForService> services = caseSetServiceRepository
					.findByCommunityIdAndServiceIdAndQuestionResponse_IdAndIsActiveIsTrue(communityId, serviceId,
							questionId);

			List<User> userList = userRepository.findByCommunityIdAndIsActiveTrue(communityId);

			if (services != null && services.size() > 0) {
				MapStatsDashboardResponse mapStatsDashboardResponse = new MapStatsDashboardResponse();

				services.forEach(service -> {
					service.getQuestionResponse().forEach(questionRes -> {
						if (questionRes.getId().equals(questionId)) {
							mapStatsDashboardResponse.setQuestionId(questionId);
							mapStatsDashboardResponse.setCommunityId(communityId);
							mapStatsDashboardResponse.setServiceId(serviceId);

							// get region of user
							Optional<User> user = userList.stream().filter(p -> p.getId().equals(service.getUserId()))
									.findFirst();

							if (questionRes.getResponse() != null && questionRes.getResponse().getValue() != null
									&& questionRes.getResponse().getValue().get(0) != null
									&& service.getLocationDetails() != null && user.isPresent()
									&& user.get().getCommunityRegionList() != null) {
								user.get().getCommunityRegionList().forEach(communityRegion -> {
									Optional<RegionMapStatsDashboardResponse> dashboardResonse = mapStatsDashboardResponse
											.getRegionResponses().stream()
											.filter(p -> p.getLocationName().equals(communityRegion.getRegionName()))
											.findFirst();
									if (dashboardResonse.isPresent()
											&& dashboardResonse.get().getQuestionResponses() != null
											&& dashboardResonse.get().getQuestionResponses().size() > 0) {
										int value = 1;
										for (Entry<String, Integer> entry : dashboardResonse.get()
												.getQuestionResponses().entrySet()) {

											if (entry.getKey()
													.equals(questionRes.getResponse().getValue().get(0).toString()))
												value = entry.getValue() + 1;

										}
										dashboardResonse.get().getQuestionResponses()
												.put(questionRes.getResponse().getValue().get(0).toString(), value);

									} else {
										RegionMapStatsDashboardResponse dashboardRes = new RegionMapStatsDashboardResponse();
										dashboardRes.setLocationName(communityRegion.getRegionName());
										dashboardRes.getQuestionResponses().put(
												questionRes.getResponse().getValue().get(0).toString(),1);
										mapStatsDashboardResponse.getRegionResponses().add(dashboardRes);

									}

								});
							}
						}
					});
				});
				return mapStatsDashboardResponse;
			} else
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
	public GetCasesInfoByUserRegistrationResponse getCasesInfoByUserRegistration(
			GetCasesInfoByUserRegistrationRequest getCasesInfoByUserRegistrationRequest, UserDTO userDTO) {
		logger.info("CaseServiceImpl - Inside getCasesInfoByUserRegistration method");
		try {
			List<CaseServiceDetails> responseCaseServiceDetailsList = new ArrayList<CaseServiceDetails>();
			List<CaseServiceDetails> caseServiceDetailsList = new ArrayList<CaseServiceDetails>();
			GetCasesInfoByUserRegistrationResponse getCasesInfoByUserRegistrationResponse = new GetCasesInfoByUserRegistrationResponse();
			if (getCasesInfoByUserRegistrationRequest.getCommunityId() != null) {
				List<CaseSetForService> caseSetForServiceList = caseSetServiceRepository.findByCommunityIdAndIsActiveIsTrueOrderByServiceIdAsc(getCasesInfoByUserRegistrationRequest.getCommunityId());
				if (caseSetForServiceList != null && caseSetForServiceList.size() > 0) {
					if (getCasesInfoByUserRegistrationRequest.getUserRegistrationQuestions() != null && getCasesInfoByUserRegistrationRequest.getUserRegistrationQuestions().size() > 0) {
						caseServiceDetailsList = userUtil.getUserRegistrationData(caseSetForServiceList, getCasesInfoByUserRegistrationRequest);
					} else {
						caseServiceDetailsList = getUserCaseSetData(caseSetForServiceList, getCasesInfoByUserRegistrationRequest);
					}

					responseCaseServiceDetailsList = serviceDataUtil.getServiceData(caseServiceDetailsList, getCasesInfoByUserRegistrationRequest);
					getCasesInfoByUserRegistrationResponse.setCaseServiceDetailsList(responseCaseServiceDetailsList);
					return getCasesInfoByUserRegistrationResponse;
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

	private List<CaseServiceDetails> getUserCaseSetData(List<CaseSetForService> caseSetForServiceList,
														GetCasesInfoByUserRegistrationRequest getCasesInfoByUserRegistrationRequest) {
		List<CaseServiceDetails> caseServiceDetailsList = new ArrayList<CaseServiceDetails>();
		try {
			CaseServiceDetails caseServiceDetails = new CaseServiceDetails();
			Set<Long> uniqueServiceIdCount = new HashSet<Long>();
			Integer count = 0;
			Integer countOfService = 0;

			HashMap<Long, HashSet<Long>> serviceUsers = new HashMap<>();
			HashMap<Long, Long> caseCount = new HashMap<>();
			for (CaseSetForService userCases : caseSetForServiceList) {
				if (userCases.getUserId() != null && userCases.getUserId() != 0L) {
					caseServiceDetails = new CaseServiceDetails();
					if (uniqueServiceIdCount.contains(userCases.getServiceId())) {
						if (serviceUsers.containsKey(userCases.getServiceId())) {
							serviceUsers.get(userCases.getServiceId()).add(userCases.getUserId());
						} else {
							HashSet<Long> users = new HashSet<Long>();
							users.add(userCases.getUserId());
							serviceUsers.put(userCases.getServiceId(), users);
						}
						countOfService = countOfService + 1;
						caseCount.put(userCases.getServiceId(),(caseCount.get(userCases.getServiceId()))+1L);
						caseServiceDetails.setId(userCases.getServiceId());
						caseServiceDetails.setServiceName(userCases.getServiceName());
						caseServiceDetails.setCount(serviceUsers.get(userCases.getServiceId()).size());
						caseServiceDetails.setCaseCount(caseCount.get(userCases.getServiceId()));
						List<Long> uniqueIds = new ArrayList<>(serviceUsers.get(userCases.getServiceId()));
						caseServiceDetails.setUserIds(uniqueIds);
						caseServiceDetailsList.set(caseServiceDetailsList.size() - 1, caseServiceDetails);
					} else {
						serviceUsers = new HashMap<>();
						caseCount.put(userCases.getServiceId(),1L);
						countOfService = count + 1;
						uniqueServiceIdCount.add(userCases.getServiceId());
						if (serviceUsers.containsKey(userCases.getServiceId())) {
							serviceUsers.get(userCases.getServiceId()).add(userCases.getUserId());
						} else {
							HashSet<Long> users = new HashSet<Long>();
							users.add(userCases.getUserId());
							serviceUsers.put(userCases.getServiceId(), users);
						}
						caseServiceDetails = new CaseServiceDetails();
						caseServiceDetails.setId(userCases.getServiceId());
						caseServiceDetails.setServiceName(userCases.getServiceName());
						caseServiceDetails.setCount(countOfService);
						caseServiceDetails.setCaseCount(1L);
						caseServiceDetailsList.add(caseServiceDetails);
					}
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return caseServiceDetailsList;
	}

	@Override
	public GetServiceAnalysisByChannelTypeResponse getServiceAnalysisByChannelTypeResponse(
			GetServiceAnalysisByChannelTypeRequest getServiceAnalysisByChannelTypeRequest, UserDTO userDTO) {
		logger.info("CaseSetServiceImpl - Inside getServiceAnalysisByChannelType method");
		try {
			List<MasterChannelType> masterChannelTypeList = masterChannelTypeRepository.findAll();
			int arr[] = new int[masterChannelTypeList.size() + 1];
			int broadcastArr[] = new int[masterChannelTypeList.size() + 1];
			GetServiceAnalysisByChannelTypeResponse getServiceAnalysisByChannelTypeResponse = new GetServiceAnalysisByChannelTypeResponse();

			List<CaseSetForService> serviceList = caseSetServiceRepository.findByCommunityIdAndIsActiveTrue(getServiceAnalysisByChannelTypeRequest.getCommunityId());

			Integer count = 0;
			for (CaseSetForService caseSetForService : serviceList) {

				if (caseSetForService.getCommunicationDetails() != null &&
						caseSetForService.getCommunicationDetails().getChannel() != null &&
						!caseSetForService.getCommunicationDetails().getChannel().isEmpty()) {

					if (masterChannelTypeRepository.existsByChannelName(caseSetForService.getCommunicationDetails().getChannel())) {

						MasterChannelType masterChannelType = masterChannelTypeRepository.findByChannelName(caseSetForService.getCommunicationDetails().getChannel());
						Integer i = masterChannelType.getId().intValue();
						arr[i]++;
						count++;
						if (caseSetForService.getQuestionResponse() != null && caseSetForService.getQuestionResponse().size() > 0 &&
								caseSetForService.getQuestionResponse().get(0) != null &&
								caseSetForService.getQuestionResponse().get(0).getResponse() != null &&
								caseSetForService.getQuestionResponse().get(0).getResponse().getValue() != null &&
								!caseSetForService.getQuestionResponse().get(0).getResponse().getValue().isEmpty()) {

							broadcastArr[i]++;
						}
					}
				}
			}
			for (int i = 0; i < arr.length; ++i) {

				if (masterChannelTypeRepository.existsById(i)) {

					MasterChannelType masterChannelType = masterChannelTypeRepository.findById(i).get();

					ChannelCount channelCount = new ChannelCount();
					channelCount.setChannelId(masterChannelType.getId());
					channelCount.setChannelName(masterChannelType.getChannelName());
					channelCount.setCount(arr[masterChannelType.getId().intValue()]);
					channelCount.setResponseCount(broadcastArr[masterChannelType.getId().intValue()]);
					List<ChannelCount> list = new ArrayList<>();
					list.add(channelCount);
					if (getServiceAnalysisByChannelTypeResponse.getChannelCount() == null) {
						getServiceAnalysisByChannelTypeResponse.setChannelCount(list);
					} else {

						getServiceAnalysisByChannelTypeResponse.getChannelCount().add(channelCount);
					}
				}
			}
			getServiceAnalysisByChannelTypeResponse.setTotalCount(count);
			return getServiceAnalysisByChannelTypeResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public DownloadPdfReportByUserIdResponse downloadPdfReportByUserId(
			DownloadPdfReportByUserIdRequest downloadPdfReportByUserIdRequest, UserDTO userDTO) {
		logger.info("CaseServiceImpl - Inside downloadPdfReportByUserId method");
		try {

			logger.info("filePath " + userCasePdfPath);

			Long l1 = System.currentTimeMillis();
			String address = null;
			Community community = communityRepository.findById(downloadPdfReportByUserIdRequest.getCommunityId()).get();
			community.setReportFormat(community.getReportFormat() != null ? community.getReportFormat() : "pdf");
			// CaseSetForService
			User user = userRepository.findByIdAndCommunityId(downloadPdfReportByUserIdRequest.getUserId(),
					downloadPdfReportByUserIdRequest.getCommunityId());
			UserRegistrationInfo userRegInfo = userRegistrationInfoRepository.findByUserIdAndCommunityId(
					downloadPdfReportByUserIdRequest.getUserId(), downloadPdfReportByUserIdRequest.getCommunityId());
			List<RegistrationQuestions> regQues = registrationQuestionsRepository
					.findByCommunityId(downloadPdfReportByUserIdRequest.getCommunityId());
			String outputFilePdfPath = userCasePdfPath.concat(File.separator).concat("user_case_") + l1 + "."
					+ community.getReportFormat();
			List<CaseSetForService> caseSetForServiceList = caseSetServiceRepository
					.findByCommunityIdAndUserIdAndIsActiveTrueOrderByServiceIdDesc(
							downloadPdfReportByUserIdRequest.getCommunityId(),
							downloadPdfReportByUserIdRequest.getUserId());

			if (Objects.nonNull(user) && Objects.nonNull(caseSetForServiceList)) {
				Map<String, Object> variables = new HashMap<String, Object>();

				String templateFile = "userCasePdf.html";

				SimpleDateFormat ft = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss aa");

				if (community.getTimezone() != null)
					ft.setTimeZone(TimeZone.getTimeZone(community.getTimezone()));
				else
					ft.setTimeZone(TimeZone.getTimeZone("GMT"));
				caseSetUtil.prepareVariablesIfCaseSetForServiceNotEmpty(downloadPdfReportByUserIdRequest, community, caseSetForServiceList, variables);
				variables.put("userId", String.valueOf(user.getId()));
				variables.put("userName",
						user.getProfile() != null
								? user.getProfile().getNickName() != null ? user.getProfile().getNickName()
								: user.getProfile().getFirstName() != null ? user.getProfile().getFirstName()
								: ""
								: "");
				List<UserRegistrationData> userRegDataList = new ArrayList<>();
				userRegDataList = userRegistrationInfoUtil.getUserRegistrationData(downloadPdfReportByUserIdRequest, userRegInfo, userRegDataList);
				variables.put("userRegDataList", userRegDataList);
				variables.put("userRegDataListSize", userRegDataList.size());
				variables.put("onBoardingDate", ft.format(user.getCreatedDate()));

				if (caseSetForServiceList != null && caseSetForServiceList.size() > 0) {
					for (CaseSetForService caseSetForService : caseSetForServiceList) {
						variables.put("latestCaseOfActivity", String.valueOf(ft.format(caseSetForService.getLastModifiedDate())));
						break;
					}
				} else {
					variables.put("latestCaseOfActivity", "");
				}
				String htmlStr = HtmlGenerator.generate(userCasePdfPath, templateFile, variables);
				PdfGenerator.generate(htmlStr, outputFilePdfPath, userCasePdfPath, l1);
				if ("pdf".equalsIgnoreCase(community.getReportFormat()))
					PdfGenerator.generate(htmlStr, outputFilePdfPath, userCasePdfPath, l1);
				else
					DocGenerator.generate(htmlStr, outputFilePdfPath, userCasePdfPath, l1);
				DownloadPdfReportByUserIdResponse downloadPdfReportByUserIdResponse = new DownloadPdfReportByUserIdResponse();
				downloadPdfReportByUserIdResponse.setMessage(outputFilePdfPath);
				downloadPdfReportByUserIdResponse.setFileData(outputFilePdfPath != null ? fileToByteArray.encoder(outputFilePdfPath) : null);
				return downloadPdfReportByUserIdResponse;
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
	public String addCaseStatusForCommunity(
			AddCaseStatusForCommunityRequest addCaseStatusForCommunityRequest, UserDTO userDTO) {

		logger.info("CaseSetServiceImpl - Inside addCaseStatusForCommunity method");

		try {

			if (addCaseStatusForCommunityRequest.getCommunityId() != null) {

				CommunityCaseStatus communityStatusList = communityCaseStatusRepository.findByCommunityId(addCaseStatusForCommunityRequest.getCommunityId());

				if (communityStatusList != null)
					communityStatusList = new CommunityCaseStatus(addCaseStatusForCommunityRequest.getId(), addCaseStatusForCommunityRequest.getCommunityId(),
							addCaseStatusForCommunityRequest.getCaseStatus(), addCaseStatusForCommunityRequest.getCaseStatusFeedback(), addCaseStatusForCommunityRequest.getIsActive());
				else
					communityStatusList = new CommunityCaseStatus(SequenceGenerator.generateSequence(CommunityCaseStatus.SEQUENCE_NAME), addCaseStatusForCommunityRequest.getCommunityId(), addCaseStatusForCommunityRequest.getCaseStatus(),
							addCaseStatusForCommunityRequest.getCaseStatusFeedback(), addCaseStatusForCommunityRequest.getIsActive());
				communityCaseStatusRepository.save(communityStatusList);
				return "Case Statuses Added Successfully";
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
	public CommunityCaseStatus getCaseStatusesForCommunity(
			GetCaseStatusesForCommunityRequest getCaseStatusesForCommunityRequest, UserDTO userDTO) {
		logger.info("CaseSetServiceImpl - Inside addCaseStatusForCommunity method");
		try {
			if (getCaseStatusesForCommunityRequest.getCommunityId() != null) {
				CommunityCaseStatus communityStatusList = new CommunityCaseStatus();
				communityStatusList = communityCaseStatusRepository.findByCommunityId(getCaseStatusesForCommunityRequest.getCommunityId());
				return communityStatusList;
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
	public DownloadCasePdfReportByFacilityIdResponse downloadCasePdfReportByFacilityId(
			DownloadCasePdfReportByFacilityIdRequest downloadCasePdfReportByFacilityIdRequest, UserDTO userDTO) {
		logger.info("CaseServiceImpl - Inside downloadPdfReportByUserId method");
		try {
			logger.info("filePath " + facilityCasePdfPath);
			if (downloadCasePdfReportByFacilityIdRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(downloadCasePdfReportByFacilityIdRequest.getCommunityId(), downloadCasePdfReportByFacilityIdRequest.getRoleId()) && downloadCasePdfReportByFacilityIdRequest.getIsDefaultFilters()) {
				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(downloadCasePdfReportByFacilityIdRequest.getRoleId(), downloadCasePdfReportByFacilityIdRequest.getCommunityId());
				FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
				if (globalFilters.getGeoLocationFilter() != null) {
					JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
					if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
						filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData, downloadCasePdfReportByFacilityIdRequest.getCommunityId());
						if (filterCriteriaBasedOnLocations != null) {
							globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
						} else {
							globalFilters.setLocationFilters(null);
						}
					}
				}
				downloadCasePdfReportByFacilityIdRequest.setGlobalFilters(globalFilters);
			}
			if (downloadCasePdfReportByFacilityIdRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(downloadCasePdfReportByFacilityIdRequest.getCommunityId(), downloadCasePdfReportByFacilityIdRequest.getRoleId()) && !downloadCasePdfReportByFacilityIdRequest.getIsDefaultFilters()) {
				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(downloadCasePdfReportByFacilityIdRequest.getRoleId(), downloadCasePdfReportByFacilityIdRequest.getCommunityId());
				GlobalFilters aggregatedGlobalFilter = globalFiltersUtil.globalFiltersAggregation(globalFilters, downloadCasePdfReportByFacilityIdRequest.getGlobalFilters());
				downloadCasePdfReportByFacilityIdRequest.setGlobalFilters(aggregatedGlobalFilter);
			}
			Long l1 = System.currentTimeMillis();
			Community community = communityRepository.findById(downloadCasePdfReportByFacilityIdRequest.getCommunityId()).get();
			community.setReportFormat(community.getReportFormat() != null ? community.getReportFormat() : "pdf");
			List<CaseSetForService> caseSetForService = caseSetServiceRepository.findByNearmeCaseIdDetails_IdAndCommunityId(downloadCasePdfReportByFacilityIdRequest.getNearmeId(), downloadCasePdfReportByFacilityIdRequest.getCommunityId());
			String outputFilePdfPath = facilityCasePdfPath.concat(File.separator).concat("facility_case_") + l1 + "."
					+ community.getReportFormat();
			List<CaseSetForService> nearmeCaseDetailsIdList = new ArrayList<>();
			List<CaseSetForService> nearmeDetailsIdList = new ArrayList<>();

			nearmeCaseDetailsIdList = caseSetServiceRepository
					.findByNearmeCaseIdDetails_IdAndCommunityIdAndIsActiveTrueOrderByServiceIdDesc(downloadCasePdfReportByFacilityIdRequest.getNearmeId(), downloadCasePdfReportByFacilityIdRequest.getCommunityId());

			nearmeDetailsIdList = caseSetServiceRepository
					.findByNearmeDetails_IdAndCommunityIdAndIsActiveTrueOrderByServiceIdDesc(downloadCasePdfReportByFacilityIdRequest.getNearmeId(), downloadCasePdfReportByFacilityIdRequest.getCommunityId());
			Set<Long> caseIds = new HashSet<Long>();
			if (nearmeCaseDetailsIdList != null && nearmeCaseDetailsIdList.size() > 0) {
				for (CaseSetForService casesDetails : nearmeCaseDetailsIdList) {
					caseIds.add(casesDetails.getId());
				}
			}
			if (nearmeDetailsIdList != null && nearmeDetailsIdList.size() > 0) {
				for (CaseSetForService casesDetails : nearmeDetailsIdList) {
					caseIds.add(casesDetails.getId());
				}
			}
			List<Long> reverseOrderList = new ArrayList<Long>(caseIds);
			Collections.sort(reverseOrderList, Collections.reverseOrder());
			Set<Long> reverseCaseIds = new LinkedHashSet<Long>(reverseOrderList);
			List<CaseSetForService> reverseCaseIdsList = new ArrayList<CaseSetForService>();
			if (Objects.nonNull(reverseCaseIds) && reverseCaseIds.size() > 0) {
				Map<String, Object> variables = new HashMap<String, Object>();
				String templateFile = "facilityCasePdf.html";
				SimpleDateFormat ft = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss aa");
				if (community.getTimezone() != null)
					ft.setTimeZone(TimeZone.getTimeZone(community.getTimezone()));
				else
					ft.setTimeZone(TimeZone.getTimeZone("GMT"));
				Iterator<Long> value = reverseCaseIds.iterator();
				// Displaying the values after iterating through the iterator
				List<Long> casesIdList = new ArrayList<Long>();
				while (value.hasNext()) {
					casesIdList.add(value.next());
				}
				reverseCaseIdsList = caseSetServiceRepository.findByIdIn(casesIdList);
				Collections.reverse(reverseCaseIdsList);
				if (downloadCasePdfReportByFacilityIdRequest.getGlobalFilters() != null) {
					reverseCaseIdsList = getCaseListAfterGlobalFilters(reverseCaseIdsList, downloadCasePdfReportByFacilityIdRequest.getGlobalFilters(), downloadCasePdfReportByFacilityIdRequest.getCommunityId());
				}
				for (CaseSetForService userdetails : reverseCaseIdsList) {
					try {
						BufferedReader reader = new BufferedReader(new
								InputStreamReader(((HttpURLConnection) (new URL(
								"https://oneimpact-next-generation-default-rtdb.firebaseio.com/" +
										downloadCasePdfReportByFacilityIdRequest.getCommunityId() + "/discussionboard/" +
										String.valueOf(userdetails.getId()) + ".json")).openConnection()).getInputStream(),
								Charset.forName("UTF-8")));
						StringBuilder sb = new StringBuilder();
						for (int c; (c = reader.read()) >= 0; )
							sb.append((char) c);
						String response = sb.toString();
						if (!response.equals("null")) {
							JSONObject json = JSONObject.fromObject(response);
							List<AdminUserChat> chatDetails = caseSetUtil.getChatMessagesList(json);
							variables.put("adminUserChatSize", chatDetails.size());
							variables.put("adminUserChatList", chatDetails);
						} else {
							List<AdminUserChat> chatDetails = new ArrayList<>();
							variables.put("adminUserChatSize", chatDetails.size());
							variables.put("adminUserChatList", chatDetails);
						}
					} catch (Exception e) {
						List<AdminUserChat> chatDetails = new ArrayList<>();
						variables.put("adminUserChatSize", chatDetails.size());
						variables.put("adminUserChatList", chatDetails);

					}
					variables.put("issueReportedOn", userdetails.getServiceName());
					for (QuestionResponse qr : userdetails.getQuestionResponse()) {
						variables.put("commentsProvidedByAdmin", qr.getResponseExtension() != null ? qr.getResponseExtension().getComments() != null ? qr.getResponseExtension().getComments() : "" : "");
					}
				}
				Nearme nearmeData = nearmeRepository.findById(downloadCasePdfReportByFacilityIdRequest.getNearmeId());
				variables.put("otherdetails", nearmeData.getAdditionalInfo() != null ? nearmeData.getAdditionalInfo() : "");
				variables.put("facilityName", downloadCasePdfReportByFacilityIdRequest.getNearmeName());
				variables.put("facilityType", nearmeData.getType() != null ? nearmeData.getType() : "");
				variables.put("facilityAddress", nearmeData.getAddress() != null ? nearmeData.getAddress() : "");
				variables.put("facilityId", downloadCasePdfReportByFacilityIdRequest.getNearmeId());
				variables.put("reverseCaseIdsSize", reverseCaseIdsList.size());
				variables.put("casesDetailsList", getDataOfFacilityCases(reverseCaseIdsList, community));
				variables.put("casesDetailsListSize", getDataOfFacilityCases(reverseCaseIdsList, community).size());

				if (downloadCasePdfReportByFacilityIdRequest.getLanguageId() != null) {
					Translations translationsData = translationsRepository.findByCommunityIdAndLanguageIdAndLabelType(downloadCasePdfReportByFacilityIdRequest.getCommunityId(), downloadCasePdfReportByFacilityIdRequest.getLanguageId(), "Dashboard");
					Map<String, String> getLabel = translationsData.getLabel();
					variables.put("facilitySummaryReportLabel", getLabel.get("Facility Summary Report") != null ? getLabel.get("Facility Summary Report") : "Facility Summary Report");
					variables.put("nameOfTheFacilityLabel", getLabel.get("Name of the facility") != null ? getLabel.get("Name of the facility") : "Name of the facility");
					variables.put("addressLabel", getLabel.get("Address") != null ? getLabel.get("Address") : "Address");
					variables.put("otherDetailsLabel", getLabel.get("Other details") != null ? getLabel.get("Other details") : "Other details");
					variables.put("typeOfFacilityLabel", getLabel.get("Type of facility") != null ? getLabel.get("Type of facility") : "Type of facility");
					variables.put("issueSummaryLabel", getLabel.get("Issue Summary") != null ? getLabel.get("Issue Summary") : "Issue Summary");
					variables.put("caseIDLabel", getLabel.get("Case ID") != null ? getLabel.get("Case ID") : "Case ID");
					variables.put("userIDLabel", getLabel.get("User ID") != null ? getLabel.get("User ID") : "User ID");
					variables.put("reportedOnLabel", getLabel.get("Reported On") != null ? getLabel.get("Reported On") : "Reported On");
					variables.put("addressLabel2", getLabel.get("Address2") != null ? getLabel.get("Address2") : "Address");
					variables.put("caseStatusLabel", getLabel.get("Case Status") != null ? getLabel.get("Case Status") : "Case Status");
					variables.put("issueReportedOnLabel", getLabel.get("Issue Reported On") != null ? getLabel.get("Issue Reported On") : "Issue Reported On");
					variables.put("furtherElaborationOfTheIssueLabel", getLabel.get("Further Elaboration of the issue") != null ? getLabel.get("Further Elaboration of the issue") : "Further Elaboration of the issue");
					variables.put("commentsProvidedByAdminLabel", getLabel.get("Comments provided by Admin") != null ? getLabel.get("Comments provided by Admin") : "Comments provided by Admin");
					variables.put("commentsFromTheDiscussionBoardLabel", getLabel.get("Comments from the Discussion Board") != null ? getLabel.get("Comments from the Discussion Board") : "Comments from the Discussion Board");
				}

				String htmlStr = HtmlGenerator.generate(facilityCasePdfPath, templateFile, variables);

				PdfGenerator.generate(htmlStr, outputFilePdfPath, facilityCasePdfPath, l1);

				if ("pdf".equalsIgnoreCase(community.getReportFormat()))
					PdfGenerator.generate(htmlStr, outputFilePdfPath, facilityCasePdfPath, l1);
				else
					DocGenerator.generate(htmlStr, outputFilePdfPath, facilityCasePdfPath, l1);
				DownloadCasePdfReportByFacilityIdResponse downloadCasePdfReportByFacilityIdResponse = new DownloadCasePdfReportByFacilityIdResponse();

				downloadCasePdfReportByFacilityIdResponse.setMessage(outputFilePdfPath);

				downloadCasePdfReportByFacilityIdResponse.setFileData(outputFilePdfPath != null ? fileToByteArray.encoder(outputFilePdfPath) : null);

				return downloadCasePdfReportByFacilityIdResponse;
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

	private List<FacilityCasesData> getDataOfFacilityCases(List<CaseSetForService> caseSetForServiceList, Community community) {
		List<FacilityCasesData> facilityCasesDataList = new ArrayList<FacilityCasesData>();
		try {
			SimpleDateFormat ft = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss aa");

			if (community.getTimezone() != null)
				ft.setTimeZone(TimeZone.getTimeZone(community.getTimezone()));

			else
				ft.setTimeZone(TimeZone.getTimeZone("GMT"));

			if (caseSetForServiceList != null && caseSetForServiceList.size() > 0) {
				for (CaseSetForService caseSetForService : caseSetForServiceList) {
					FacilityCasesData facilityCasesData = new FacilityCasesData();
					facilityCasesData.setCaseId(caseSetForService.getId());
					facilityCasesData.setCaseRaisedDate(ft.format(caseSetForService.getCreatedDate()));
					facilityCasesData.setCaseStatus(caseSetForService.getCaseStatus().getStatus());
					facilityCasesData.setCurrentCaseStatusModificationDate(ft.format(caseSetForService.getCaseStatus().getLastModifiedDate()));
					User user = userRepository.findById(caseSetForService.getUserId()).get();
					String address = "";
					address = caseSetForService.getLocationDetails().getAddress() != null ? caseSetForService.getLocationDetails().getAddress() : "";
					facilityCasesData.setAddress(address);
					facilityCasesData.setUserId(user.getId());
					if (caseSetForService.getQuestionResponse() != null) {
						facilityCasesData.setQuestionResponseDataList(getQuestionResponseData(caseSetForService.getQuestionResponse()));
					}
					facilityCasesDataList.add(facilityCasesData);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return facilityCasesDataList;
	}

	private List<QuestionResponseData> getQuestionResponseData(List<QuestionResponse> questionResponse) {
		List<QuestionResponseData> questionDataList = new ArrayList<QuestionResponseData>();
		try {
			QuestionResponseData questionData = new QuestionResponseData();
			if (questionResponse != null && questionResponse.size() > 0) {
				for (int i = 0; i < questionResponse.size(); i++) {
					questionData = new QuestionResponseData();
					QuestionResponse que = questionResponse.get(i);
					questionData.setQuestion(que.getQuestion());
					List<String> responseDataList = new ArrayList<>();
					if (questionResponse.get(i).getType().equalsIgnoreCase("nearme") ||
							questionResponse.get(i).getType().equalsIgnoreCase("facility") ||
							questionResponse.get(i).getType().equalsIgnoreCase("text")) {
						responseDataList = new ArrayList<>();
						responseDataList.add(String.valueOf(questionResponse.get(i).getResponse().getValue().get(0)));
					} else {
						responseDataList = new ArrayList<>();
						for (int j = 0; j < questionResponse.get(i).getResponse().getValue().size(); j++) {
							if (questionResponse.get(i).getOptionMap().containsKey(String.valueOf(questionResponse.get(i).getResponse().getValue().get(j)))) {
								responseDataList.add(questionResponse.get(i).getOptionMap().get(String.valueOf(questionResponse.get(i).getResponse().getValue().get(j))));
							}
						}
					}
					questionData.setResponse(responseDataList);
					questionDataList.add(questionData);
					if (que.getDependentQuestionResponse().size() > 0) {
						questionDataList = caseSetUtil.addDepQue(que, questionDataList);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return questionDataList;

	}


	private List<QuestionResponseData> addDependentQuestion(List<QuestionResponse> dependentQuestionResponse) {
		List<QuestionResponseData> qrd = new ArrayList<QuestionResponseData>();
		try {
			for (int r = 0; r < dependentQuestionResponse.size(); r++) {
				QuestionResponseData dependentQuestion = new QuestionResponseData();
				dependentQuestion.setQuestion(dependentQuestionResponse.get(r).getQuestion());
				List<String> dependentResponseDataList = new ArrayList<>();
				if (dependentQuestionResponse.get(r).getType().equalsIgnoreCase("nearme") ||
						dependentQuestionResponse.get(r).getType().equalsIgnoreCase("facility") ||
						dependentQuestionResponse.get(r).getType().equalsIgnoreCase("text")) {
					dependentResponseDataList = new ArrayList<>();
					dependentResponseDataList.add(String.valueOf(dependentQuestionResponse.get(r).getResponse().getValue().get(0)));
				} else {
					dependentResponseDataList = new ArrayList<>();
					for (int t = 0; t < dependentQuestionResponse.get(r).getResponse().getValue().size(); t++) {
						if (dependentQuestionResponse.get(r).getOptionMap().containsKey(String.valueOf(dependentQuestionResponse.get(r).getResponse().getValue().get(t)))) {
							dependentResponseDataList.add(String.valueOf(dependentQuestionResponse.get(r).getResponse().getValue().get(t)));
						}
					}
				}
				dependentQuestion.setResponse(dependentResponseDataList);
				qrd.add(dependentQuestion);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return qrd;

	}

	@Override
	public String updateDependentQuestionResponse(
			UpdateDependentQuestionResponseRequest updateDependentQuestionResponseRequest, UserDTO userDTO) {

		logger.info("CaseSetServiceImpl - Inside updateDependentQuestionResponse method");

		try {

			if (updateDependentQuestionResponseRequest.getCommunityId() != null && updateDependentQuestionResponseRequest.getDependentQuestionData() != null) {

				for (DependentQuestionData data : updateDependentQuestionResponseRequest.getDependentQuestionData()) {

					CaseSetForService caseset = caseSetServiceRepository.findByIdAndCommunityId(data.getCaseId(), updateDependentQuestionResponseRequest.getCommunityId());

					if (caseset != null && caseset.getQuestionResponse() != null) {
						for (QuestionResponse questionResponse : caseset.getQuestionResponse()) {
							if (questionResponse.getTitle().trim().equalsIgnoreCase(data.getParentQuestion().trim())) {
								for (QuestionResponse dependentquestionResponse : questionResponse.getDependentQuestionResponse()) {
									if (dependentquestionResponse.getTitle().trim().equalsIgnoreCase(data.getDependentQuestion().trim())) {
										JSONArray list = new JSONArray();
										list.add(data.getDependentResponse());
										dependentquestionResponse.getResponse().setValue(list);
										save(caseset);
									}
								}
							}
						}
					}
				}
				return "Dependent Responses Added";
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
	public String updateLocationDetails(
			UpdateLocationDetailsRequest updateLocationDetailsRequest, UserDTO userDTO) {


		logger.info("CaseSetServiceImpl - Inside updateLocationDetails method");

		try {

			if (updateLocationDetailsRequest.getCommunityId() != null && updateLocationDetailsRequest.getLocationData() != null) {

				for (LocationDetailsData data : updateLocationDetailsRequest.getLocationData()) {

					CaseSetForService caseset = caseSetServiceRepository.findByIdAndCommunityId(data.getId(), updateLocationDetailsRequest.getCommunityId());

					if (caseset != null) {
						LocationDetails locationdetails = caseset.getLocationDetails();

						if (data.getCountry() != null)
							locationdetails.setCountry(data.getCountry());

						if (data.getState() != null)
							locationdetails.setProvince(data.getState());

						if (data.getDistrict() != null)
							locationdetails.setDistrict(data.getDistrict());

						if (data.getCity() != null)
							locationdetails.setCity(data.getCity());

						if (data.getAddress() != null) {
							locationdetails.setAddress(data.getAddress());
							locationdetails.setFormattedAddress(data.getAddress());
						}

						save(caseset);


					}
				}
				return "LocationDetails Added";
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
	public String updateUserDetails(UpdateUserDetailsRequest updateUserDetailsRequest, UserDTO userDTO) {
		logger.info("CaseSetServiceImpl - Inside updateUserDetails method");
		try {
			if (updateUserDetailsRequest.getCommunityId() != null) {
				if (updateUserDetailsRequest.getLatLongJSONData() != null && updateUserDetailsRequest.getLatLongJSONData().size() > 0) {
					for (int i = 0; i < updateUserDetailsRequest.getLatLongJSONData().size(); i++) {
						CaseSetForService caseSetForService = caseSetServiceRepository.findByIdAndCommunityId(updateUserDetailsRequest.getLatLongJSONData().getJSONObject(i).getLong("id"), updateUserDetailsRequest.getCommunityId());
						if (caseSetForService != null) {
							UserDetails userDetails = caseSetForService.getUserDetails();
							Location location = new Location();
							List<Double> coordinates = new ArrayList<>();
							if (!updateUserDetailsRequest.getLatLongJSONData().getJSONObject(i).get("latitude").equals("") || !updateUserDetailsRequest.getLatLongJSONData().getJSONObject(i).get("longitude").equals("")) {
								coordinates.add(updateUserDetailsRequest.getLatLongJSONData().getJSONObject(i).getDouble("latitude"));
								coordinates.add(updateUserDetailsRequest.getLatLongJSONData().getJSONObject(i).getDouble("longitude"));
								location.setCoordinates(coordinates);
								userDetails.setLocation(location);
								caseSetForService.setUserDetails(userDetails);
							}
							save(caseSetForService);
						}
					}

					return "Service User Details Updated";
				}
				return "Request Data Is Empty";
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
	public String updateAnalyticsDataAsPerStatus(
			UpdateAnalyticsDataAsPerStatusRequest updateAnalyticsDataAsPerStatusRequest, UserDTO userDTO) {
		logger.info("CaseSetServiceImpl - Inside updateAnalyticsDataAsPerStatus method");
		try {
			if (updateAnalyticsDataAsPerStatusRequest.getCommunityId() != null) {
				if (updateAnalyticsDataAsPerStatusRequest.getResponseArray() != null && updateAnalyticsDataAsPerStatusRequest.getResponseArray().size() > 0) {
					List<AnalyticCaseSetServiceDateWise> analyticCaseSetServiceDateWiseList = new ArrayList<AnalyticCaseSetServiceDateWise>();
					SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					for (int i = 0; i < updateAnalyticsDataAsPerStatusRequest.getResponseArray().size(); i++) {
						AnalyticCaseSetServiceDateWise analyticCaseSetServiceDateWise = new AnalyticCaseSetServiceDateWise
								(SequenceGenerator.generateSequence(AnalyticCaseSetServiceDateWise.SEQUENCE_NAME),
										updateAnalyticsDataAsPerStatusRequest.getResponseArray().getJSONObject(i).getString("communityId"),
										updateAnalyticsDataAsPerStatusRequest.getResponseArray().getJSONObject(i).getLong("languageId"),
										updateAnalyticsDataAsPerStatusRequest.getResponseArray().getJSONObject(i).getInt("caseStatusId"),
										updateAnalyticsDataAsPerStatusRequest.getResponseArray().getJSONObject(i).getString("caseStatus"),
										updateAnalyticsDataAsPerStatusRequest.getResponseArray().getJSONObject(i).getLong("totalCount"),
										formatter.parse(updateAnalyticsDataAsPerStatusRequest.getResponseArray().getJSONObject(i).getString("createdDate")), new Date());
						analyticCaseSetServiceDateWiseList.add(analyticCaseSetServiceDateWise);
					}
					analyticCaseSetServiceDateWiseRepository.saveAll(analyticCaseSetServiceDateWiseList);

					return "Service Analytics Date Details Updated";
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

//	@Override
//	public List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdWithGlobalFilters(
//			GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest getServiceAnalysisByCommunityIdWithGlobalFiltersRequest, UserDTO userDTO, Set<Long> thematicQuestionIds,String selectedOption) {
//
//		logger.info("CaseServiceImpl - Inside getServiceAnalysisByCommunityIdWithGlobalFilters method");
//
//		try {
//			List<GetServiceAnalysisByCommunityIdResponse> serviceAnalysisList = new ArrayList<GetServiceAnalysisByCommunityIdResponse>();
//			List<CaseSetForService> caseList = new ArrayList<CaseSetForService>();
//
//			Set<Long> existingFilteredUser = new HashSet<>();
//			if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(), getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId()) && getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getIsDefaultFilters()) {
//				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId(), getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
//				FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
//				JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
//				if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
//					filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData, getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
//					if (filterCriteriaBasedOnLocations != null) {
//						globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
//					} else {
//						globalFilters.setLocationFilters(null);
//					}
//				}
//
//				if (globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
//					globalFilters.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
//				}
//				getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.setGlobalFilters(globalFilters);
//				getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.setGlobalFilters(globalFilters);
//
//			}
//
//
//			if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(), getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId()) && !getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getIsDefaultFilters()) {
//				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId(), getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
//				GlobalFilters aggregatedGlobalFilter = globalFiltersUtil.globalFiltersAggregation(globalFilters, getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters());
//
//				if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters() != null && Objects.isNull(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.
//						getGlobalFilters().getUserRegistrationFilterData())) {
//					if (globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
//						aggregatedGlobalFilter.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
//					}
//				}
//				getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.setGlobalFilters(aggregatedGlobalFilter);
//
//			}
//
//
//			if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest != null && null != getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters() && UserRegistrationQuestionsUtil.nullCheckUserRegistrationQuestions(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData())) {
//				Query userFilter = new Query();
//				criteriaUtil.createCriteria(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData().getUserRegQuestionOptionData(), userFilter);
//				userFilter.addCriteria(
//						Criteria.where("communityId").is(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId()));
//
//				userFilter.fields().include("userId");
//				existingFilteredUser = mongoTemplate.find(userFilter,
//						UserAggregatedData.class).stream().map(userList -> userList.getUserId()).collect(Collectors.toSet());
//
//			}
//			Query caseFilterQuery = new Query();
//			caseFilterQuery = queryForCaseFilters(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters(), existingFilteredUser, caseFilterQuery, getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(),thematicQuestionIds,selectedOption);
//
//			if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLimitToApply()) {
//				caseFilterQuery.skip(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLimitFrom());
//				caseFilterQuery.limit(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLimitTo() - getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLimitFrom());
//			}
//			caseFilterQuery.with(Sort.by(Sort.Direction.DESC, "_id"));
//			caseList = mongoTemplate.find(caseFilterQuery, CaseSetForService.class);
//			UserQuestionLinking userQuestionLinking = null;
//			if (userQuestionLinkingRepository.existsById(1l))
//				userQuestionLinking = userQuestionLinkingRepository.findById(1l).get();
//
//			List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(), getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId());
//
//			Map<String, Map<String, List<ServiceQuestions>>> questionsMap = new HashMap<>();
//			Map<String, Map<String, List<ServiceQuestions>>> tempQuestionsMap = new HashMap<>();
//			Set<Long> serviceQuesIds = new HashSet<>();
//
//			for (ServiceQuestions sq : serviceQuestionsList) {
//				serviceQuesIds.add(sq.getServiceQuestionId());
//			}
//
//			List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository.findByQuestionIdInAndLanguageIdAndIsActiveIsTrue(serviceQuesIds, getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId());
//
//			Query query = new Query();
//
//			query.addCriteria(Criteria.where("communityId").is(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId())
//					.and("isActive").is(true));
//
//			query.fields().include("_id").include("userName").include("profile").include("userLocationDetails");
//			List<User> userList = mongoTemplate.find(query, User.class);
//			Map<Long, User> userMap = new HashMap<Long, User>();
//
//			for (User user : userList) {
//				userMap.put(user.getId(), user);
//			}
//			createServiceQuestionMap(serviceQuestionsList, questionsMap, tempQuestionsMap);
//			for (CaseSetForService caseSetForService : caseList) {
//				GetCaseDetailsForServiceRequest getCaseDetailsForServiceRequest = new GetCaseDetailsForServiceRequest();
//				getCaseDetailsForServiceRequest.setLanguageId(caseSetForService.getLanguageId());
//				getCaseDetailsForServiceRequest
//						.setSelectedLanguage(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId());
//				List<ServiceQuestions> serviceQuestionList = new ArrayList<>();
//				for (Entry<String, Map<String, List<ServiceQuestions>>> entry : questionsMap.entrySet()) {
//					if (entry.getKey().equalsIgnoreCase(String.valueOf(caseSetForService.getServiceId()))) {
//						serviceQuestionList = entry.getValue().get(String.valueOf(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId()));
//					}
//				}
//				CaseSetForService caseSet = null;
//				if (!getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId().equals(caseSetForService.getLanguageId())) {
//					caseSet = translationUtil.translateToSelectedLanguage(getCaseDetailsForServiceRequest,
//							caseSetForService, serviceQuestionList, serviceDependentQuestionsList);
//
//				} else {
//					caseSet = caseSetForService;
//				}
//
//
//				String healthWorkerName = "";
//				if (caseSet.getHealthWorkerUsername() != null) {
//					healthWorkerName = caseSet.getHealthWorkerUsername();
//				} else if (caseSet.getHealthWorkerId() != null) {
//					User user = userMap.get(caseSet.getHealthWorkerId());
//
//					healthWorkerName = (user != null && user.getUserName() != null) ? user.getUserName() : null;
//				}
//
//
//				GetServiceAnalysisByCommunityIdResponse getServiceAnalysis = new GetServiceAnalysisByCommunityIdResponse();
//				getServiceAnalysis.setCaseId(caseSet.getId());
//				getServiceAnalysis.setUserId(caseSet.getUserId());
//				getServiceAnalysis.setHealthWorkerUsername(healthWorkerName);
//				getServiceAnalysis.setCommunityId(caseSet.getCommunityId());
//				getServiceAnalysis.setUserName((caseSet.getUserDetails() != null
//						&& caseSet.getUserDetails().getUserName() != null)
//						? caseSet.getUserDetails().getUserName()
//						: null);
//				getServiceAnalysis.setCreatedDate(caseSet.getCreatedDate());
//				getServiceAnalysis.setServiceId(caseSet.getServiceId());
//				getServiceAnalysis.setServiceName(caseSet.getServiceName());
//				getServiceAnalysis.setCaseStatus((caseSet.getCaseStatus() != null && caseSet.getCaseStatus().getStatus() != null) ? caseSet.getCaseStatus().getStatus() : null);
//				getServiceAnalysis
//						.setQuestionResponseAnalysis(caseSet.getQuestionResponse() != null ? questionResponseAnalysis(caseSet.getQuestionResponse()) : null);
//				getServiceAnalysis.setLanguageId(caseSet.getLanguageId());
//				getServiceAnalysis.setChannelType(
//						(caseSet.getCommunicationDetails() != null && caseSet.getCommunicationDetails().getChannel() != null) ? caseSet.getCommunicationDetails().getChannel() : null);
//				getServiceAnalysis.setCaseCategory(
//						caseSet.getCaseCategory() != null ? caseSet.getCaseCategory() : null);
//				getServiceAnalysis.setLocationDetails(
//						caseSet.getLocationDetails() != null ? caseSet.getLocationDetails() : null);
//				getServiceAnalysis.setCaseHistory(
//						caseSet.getCaseHistory() != null ? caseSet.getCaseHistory() : null);
//				getServiceAnalysis.setCaseReport(
//						caseSet.getCaseReport() != null ? caseSet.getCaseReport() : null);
//				if (userQuestionLinking != null)
//					getServiceAnalysis.setNetworkCode(getNetworkCode(caseSet.getCommunityId(),
//							caseSet.getUserId(), userQuestionLinking.getQuestionId(),
//							getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId()));
//				getServiceAnalysis.setLastModifiedDate(
//						caseSet.getLastModifiedDate() != null ? caseSet.getLastModifiedDate()
//								: new Date());
//				User userDetails = userMap.get(caseSetForService.getUserId());
//				getServiceAnalysis.setNickName((userDetails != null && userDetails.getProfile() != null)
//						? (userDetails.getProfile().getNickName() != null ? userDetails.getProfile().getNickName()
//						: null)
//						: null);
//				getServiceAnalysis.setTownship((userDetails != null && userDetails.getUserLocationDetails() != null)
//						? getTownship(userDetails.getUserLocationDetails())
//						: null);
//
//				getServiceAnalysis.setCompleteCaseStatus(caseSetForService.getCaseStatus() != null ? caseSetForService.getCaseStatus() : null);
//				getServiceAnalysis.setHealthWorkerId(caseSet.getHealthWorkerId());
//				serviceAnalysisList.add(getServiceAnalysis);
//			}
//			// Filter based on location list
//			if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLocationWiseFilterList() != null) {
//				serviceAnalysisList = filterLocationWiseForServiceAnalysis(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest,
//						serviceAnalysisList, caseList);
//			}
//
//			// Sort the serviceAnalysisList based on createdDate in descending order
//			Collections.sort(serviceAnalysisList, (case1, case2) -> case2.getCreatedDate().compareTo(case1.getCreatedDate()));
//
//			// Filters based on user registration info
//			if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getFilterList() != null) {
//
//				serviceAnalysisList = filterRegistrationWiseForServiceAnalysis(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest,
//						serviceAnalysisList);
//
//			}
//			return serviceAnalysisList;
//
//		} catch (BaseException e) {
//			logger.error(e);
//			throw e;
//
//		} catch (Exception e) {
//			logger.error(e);
//			throw new InternalServerException();
//		}
//	}

	
	@Override
	public List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdWithGlobalFilters(
	        GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest getServiceAnalysisByCommunityIdWithGlobalFiltersRequest,
	        UserDTO userDTO, Set<Long> thematicQuestionIds, String selectedOption) {

	    logger.info("CaseServiceImpl - Inside getServiceAnalysisByCommunityIdWithGlobalFilters method");

	    try {
	        List<GetServiceAnalysisByCommunityIdResponse> serviceAnalysisList = new ArrayList<>();
	        Set<Long> existingFilteredUser = new HashSet<>();

	        // ── Role-based global filter setup (unchanged) ───────────────────────
	        if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId() != null
	                && roleSpecificContentRepository.existsByCommunityIdAndRoleId(
	                        getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(),
	                        getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId())
	                && getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getIsDefaultFilters()) {

	            GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(
	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId(),
	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());

	            JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
	            if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
	                FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations =
	                        locationBaseDataUtil.setLocationBasedData(geoLocationFilterData,
	                                getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
	                globalFilters.setLocationFilters(
	                        filterCriteriaBasedOnLocations != null ? filterCriteriaBasedOnLocations : null);
	            }
	            if (Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
	                globalFilters.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
	            }
	            getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.setGlobalFilters(globalFilters);
	        }

	        if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId() != null
	                && roleSpecificContentRepository.existsByCommunityIdAndRoleId(
	                        getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(),
	                        getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId())
	                && !getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getIsDefaultFilters()) {

	            GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(
	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId(),
	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
	            GlobalFilters aggregatedGlobalFilter = globalFiltersUtil.globalFiltersAggregation(globalFilters,
	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters());

	            if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters() != null
	                    && Objects.isNull(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest
	                            .getGlobalFilters().getUserRegistrationFilterData())) {
	                if (Objects.nonNull(globalFilters)
	                        && Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
	                    aggregatedGlobalFilter.setUserRegistrationFilterData(
	                            globalFilters.getUserRegistrationFilterData());
	                }
	            }
	            getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.setGlobalFilters(aggregatedGlobalFilter);
	        }

	        // ── User registration filter (unchanged) ────────────────────────────
	        if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest != null
	                && null != getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters()
	                && UserRegistrationQuestionsUtil.nullCheckUserRegistrationQuestions(
	                        getServiceAnalysisByCommunityIdWithGlobalFiltersRequest
	                                .getGlobalFilters().getUserRegistrationFilterData())) {

	            Query userFilter = new Query();
	            criteriaUtil.createCriteria(
	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters()
	                            .getUserRegistrationFilterData().getUserRegQuestionOptionData(),
	                    userFilter);
	            userFilter.addCriteria(Criteria.where("communityId")
	                    .is(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId()));
	            userFilter.fields().include("userId");
	            existingFilteredUser = mongoTemplate.find(userFilter, UserAggregatedData.class)
	                    .stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet());
	        }

	        // ── FIX 1: Fetch userMap ONCE with tight projection, free list after ──
	        Query userQuery = new Query();
	        userQuery.addCriteria(Criteria.where("communityId")
	                .is(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId())
	                .and("isActive").is(true));
	        userQuery.fields()
	                .include("_id")
	                .include("userName")
	                .include("profile.nickName")
	                .include("userLocationDetails");

	        List<User> userList = mongoTemplate.find(userQuery, User.class);
	        Map<Long, User> userMap = new HashMap<>();
	        for (User user : userList) {
	            userMap.put(user.getId(), user);
	        }
	        userList = null; // ← free immediately

	        // ── FIX 2: Pre-fetch ALL registration info needed for getNetworkCode ──
	        // Instead of 1 DB call per case inside loop, fetch all upfront
	        UserQuestionLinking userQuestionLinking = null;
	        if (userQuestionLinkingRepository.existsById(1L)) {
	            userQuestionLinking = userQuestionLinkingRepository.findById(1L).get();
	        }

//	        // Build networkCode map upfront — keyed by userId
//	        Map<Long, String> networkCodeMap = new HashMap<>();
//	        if (userQuestionLinking != null) {
//	            final Long questionId = userQuestionLinking.getQuestionId();
//	            final String communityId =
//	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId();
//	            final Long languageId =
//	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId();
//
//	            // Fetch all registration info for this community in one query
//	            Query regInfoQuery = new Query();
//	            regInfoQuery.addCriteria(Criteria.where("communityId").is(communityId));
//	            regInfoQuery.fields().include("userId").include("registrationInfoList");
//
//	            List<UserRegistrationInfo> allRegInfoList =
//	                    mongoTemplate.find(regInfoQuery, UserRegistrationInfo.class);
//
//	            for (UserRegistrationInfo userRegInfo : allRegInfoList) {
//	                String responseString = "";
//	                try {
//	                    if (userRegInfo.getRegistrationInfoList() != null) {
//	                        for (RegistrationInfo regInfoList : userRegInfo.getRegistrationInfoList()
//	                                .getRegistrationInfo()) {
//	                            if (regInfoList.getQuestionId()
//	                                    .equals(Integer.valueOf(String.valueOf(questionId)))) {
//	                                if (regInfoList.getResponse() != null) {
//	                                    List<String> response = regInfoList.getResponse();
//	                                    for (int b = 0; b < response.size(); b++) {
//	                                        if (regInfoList.getOptionMap().containsKey(
//	                                                Integer.valueOf(response.get(b)))) {
//	                                            responseString = regInfoList.getOptionMap()
//	                                                    .get(Integer.valueOf(response.get(b)));
//	                                        }
//	                                    }
//	                                }
//	                            }
//	                        }
//	                    }
//	                } catch (Exception e) {
//	                    e.printStackTrace();
//	                }
//	                networkCodeMap.put(userRegInfo.getUserId(), responseString);
//	            }
//	            allRegInfoList = null; // ← free after building map
//	        }
	        
	     // Build networkCode map upfront — keyed by userId
	        // FIX: aggregation fetches only the specific question, not entire registrationInfoList
	        Map<Long, String> networkCodeMap = new HashMap<>();
	        if (userQuestionLinking != null) {
	            final Long questionId = userQuestionLinking.getQuestionId();
	            final String communityId =
	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId();
	            networkCodeMap = buildNetworkCodeMap(communityId, questionId);
	        }

	        // ── Fetch service questions + dependent questions ONCE ───────────────
	        List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
	                .findByCommunityIdAndLanguageIdAndIsActiveIsTrue(
	                        getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(),
	                        getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId());

	        Map<String, Map<String, List<ServiceQuestions>>> questionsMap = new HashMap<>();
	        Map<String, Map<String, List<ServiceQuestions>>> tempQuestionsMap = new HashMap<>();
	        Set<Long> serviceQuesIds = new HashSet<>();
	        for (ServiceQuestions sq : serviceQuestionsList) {
	            serviceQuesIds.add(sq.getServiceQuestionId());
	        }

	        List<ServiceDependentQuestions> serviceDependentQuestionsList =
	                serviceDependentQuestionsRepository
	                        .findByQuestionIdInAndLanguageIdAndIsActiveIsTrue(serviceQuesIds,
	                                getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId());

	        createServiceQuestionMap(serviceQuestionsList, questionsMap, tempQuestionsMap);

	        // ── FIX 3: Pre-compute location filter caseIds ONCE before batch loop ─
	        // filteredCaseSetListByLocations filters in-memory — we replicate as
	        // a MongoDB query so we never need the full caseList in memory
	        Set<Long> locationFilteredCaseIds = null;
	        if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLocationWiseFilterList() != null) {
	            locationFilteredCaseIds = fetchLocationFilteredCaseIds(
	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(),
	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLocationWiseFilterList());
	        }
	        final Set<Long> finalLocationFilteredCaseIds = locationFilteredCaseIds;

	        // ── FIX 4: Batch fetch cases 500 at a time ───────────────────────────
	        int batchSize = 500;
	        int skip = 0;
	        final UserQuestionLinking finalUserQuestionLinking = userQuestionLinking;

	        while (true) {
	            // Rebuild query fresh each iteration
	            Query batchCaseQuery = new Query();
	            batchCaseQuery = queryForCaseFilters(
	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters(),
	                    existingFilteredUser,
	                    batchCaseQuery,
	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(),
	                    thematicQuestionIds,
	                    selectedOption);
	            //for ATMKEnya
	            if("fee5c0c217af285485abb2e583cb806c".equals(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId())){
		            batchCaseQuery.addCriteria(
		            	    Criteria.where("caseStatus.status")
		            	        .in("Open", "Escalated", "Validated", "Resolved", "Acknowledged")
		            	);
	            }

	            // FIX 5: Projection — only fetch fields used in the loop below
	            batchCaseQuery.fields()
	                    .include("userId")
	                    .include("serviceId")
	                    .include("serviceName")
	                    .include("languageId")
	                    .include("healthWorkerId")
	                    .include("healthWorkerUsername")
	                    .include("userDetails")
	                    .include("createdDate")
	                    .include("lastModifiedDate")
	                    .include("caseStatus")
	                    .include("questionResponse")
	                    .include("communicationDetails")
	                    .include("caseCategory")
	                    .include("locationDetails")
	                    .include("caseHistory")
	                    .include("caseReport")
	                    .include("communityId");

	            batchCaseQuery.with(Sort.by(Sort.Direction.DESC, "_id"));
	            batchCaseQuery.skip(skip).limit(batchSize);

	            List<CaseSetForService> caseBatch =
	                    mongoTemplate.find(batchCaseQuery, CaseSetForService.class);
	            if (caseBatch.isEmpty()) break;

	            for (CaseSetForService caseSetForService : caseBatch) {

	                // FIX 3 continued: skip cases not matching location filter
	                if (finalLocationFilteredCaseIds != null
	                        && !finalLocationFilteredCaseIds.contains(caseSetForService.getId())) {
	                    continue;
	                }

	                GetCaseDetailsForServiceRequest getCaseDetailsForServiceRequest =
	                        new GetCaseDetailsForServiceRequest();
	                getCaseDetailsForServiceRequest.setLanguageId(caseSetForService.getLanguageId());
	                getCaseDetailsForServiceRequest.setSelectedLanguage(
	                        getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId());

	                List<ServiceQuestions> serviceQuestionList = new ArrayList<>();
	                for (Entry<String, Map<String, List<ServiceQuestions>>> entry :
	                        questionsMap.entrySet()) {
	                    if (entry.getKey().equalsIgnoreCase(
	                            String.valueOf(caseSetForService.getServiceId()))) {
	                        serviceQuestionList = entry.getValue().get(String.valueOf(
	                                getServiceAnalysisByCommunityIdWithGlobalFiltersRequest
	                                        .getLanguageId()));
	                    }
	                }

	                CaseSetForService caseSet;
	                if (!getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId()
	                        .equals(caseSetForService.getLanguageId())) {
	                    caseSet = translationUtil.translateToSelectedLanguage(
	                            getCaseDetailsForServiceRequest, caseSetForService,
	                            serviceQuestionList, serviceDependentQuestionsList);
	                } else {
	                    caseSet = caseSetForService;
	                }

	                String healthWorkerName = "";
	                if (caseSet.getHealthWorkerUsername() != null) {
	                    healthWorkerName = caseSet.getHealthWorkerUsername();
	                } else if (caseSet.getHealthWorkerId() != null) {
	                    User user = userMap.get(caseSet.getHealthWorkerId());
	                    healthWorkerName = (user != null && user.getUserName() != null)
	                            ? user.getUserName() : null;
	                }

	                GetServiceAnalysisByCommunityIdResponse getServiceAnalysis =
	                        new GetServiceAnalysisByCommunityIdResponse();
	                getServiceAnalysis.setCaseId(caseSet.getId());
	                getServiceAnalysis.setUserId(caseSet.getUserId());
	                getServiceAnalysis.setHealthWorkerUsername(healthWorkerName);
	                getServiceAnalysis.setCommunityId(caseSet.getCommunityId());
	                getServiceAnalysis.setUserName((caseSet.getUserDetails() != null
	                        && caseSet.getUserDetails().getUserName() != null)
	                        ? caseSet.getUserDetails().getUserName() : null);
	                getServiceAnalysis.setCreatedDate(caseSet.getCreatedDate());
	                getServiceAnalysis.setServiceId(caseSet.getServiceId());
	                getServiceAnalysis.setServiceName(caseSet.getServiceName());
	                getServiceAnalysis.setCaseStatus((caseSet.getCaseStatus() != null
	                        && caseSet.getCaseStatus().getStatus() != null)
	                        ? caseSet.getCaseStatus().getStatus() : null);
	                getServiceAnalysis.setQuestionResponseAnalysis(
	                        caseSet.getQuestionResponse() != null
	                                ? questionResponseAnalysis(caseSet.getQuestionResponse()) : null);
	                getServiceAnalysis.setLanguageId(caseSet.getLanguageId());
	                getServiceAnalysis.setChannelType(
	                        (caseSet.getCommunicationDetails() != null
	                                && caseSet.getCommunicationDetails().getChannel() != null)
	                                ? caseSet.getCommunicationDetails().getChannel() : null);
	                getServiceAnalysis.setCaseCategory(
	                        caseSet.getCaseCategory() != null ? caseSet.getCaseCategory() : null);
	                getServiceAnalysis.setLocationDetails(
	                        caseSet.getLocationDetails() != null ? caseSet.getLocationDetails() : null);
	                getServiceAnalysis.setCaseHistory(
	                        caseSet.getCaseHistory() != null ? caseSet.getCaseHistory() : null);
	                getServiceAnalysis.setCaseReport(
	                        caseSet.getCaseReport() != null ? caseSet.getCaseReport() : null);

	                // FIX 2: Use pre-built map instead of per-case DB call
	                if (finalUserQuestionLinking != null) {
	                    getServiceAnalysis.setNetworkCode(
	                            networkCodeMap.getOrDefault(caseSet.getUserId(), ""));
	                }

	                getServiceAnalysis.setLastModifiedDate(
	                        caseSet.getLastModifiedDate() != null
	                                ? caseSet.getLastModifiedDate() : new Date());

	                User userDetails = userMap.get(caseSetForService.getUserId());
	                getServiceAnalysis.setNickName(
	                        (userDetails != null && userDetails.getProfile() != null
	                                && userDetails.getProfile().getNickName() != null)
	                                ? userDetails.getProfile().getNickName() : null);
	                getServiceAnalysis.setTownship(
	                        (userDetails != null && userDetails.getUserLocationDetails() != null)
	                                ? getTownship(userDetails.getUserLocationDetails()) : null);
	                getServiceAnalysis.setCompleteCaseStatus(
	                        caseSetForService.getCaseStatus() != null
	                                ? caseSetForService.getCaseStatus() : null);
	                getServiceAnalysis.setHealthWorkerId(caseSet.getHealthWorkerId());

	                serviceAnalysisList.add(getServiceAnalysis);
	            }

	            // FIX 4: Clear batch before next iteration
	            caseBatch.clear();
	            caseBatch = null;

	            skip += batchSize;
	        }

	        // Sort by createdDate descending
	        Collections.sort(serviceAnalysisList,
	                (case1, case2) -> case2.getCreatedDate().compareTo(case1.getCreatedDate()));

	        // Registration-wise filter (unchanged)
	        if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getFilterList() != null) {
	            serviceAnalysisList = filterRegistrationWiseForServiceAnalysis(
	                    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest, serviceAnalysisList);
	        }

	        return serviceAnalysisList;

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}
	
	
	private Map<Long, String> buildNetworkCodeMap(String communityId, Long questionId) {
	    Map<Long, String> networkCodeMap = new HashMap<>();
	    try {
	        Aggregation aggregation = Aggregation.newAggregation(
	            Aggregation.match(
	                Criteria.where("communityId").is(communityId)
	            ),
	            Aggregation.project("userId")
	                .and(ArrayOperators.Filter.filter("registrationInfoList.registrationInfo")
	                    .as("item")
	                    .by(ComparisonOperators.Eq.valueOf("item.questionId")
	                        .equalToValue(Integer.valueOf(String.valueOf(questionId)))))
	                .as("matchedQuestion")
	        );

	        AggregationResults<org.bson.Document> results = mongoTemplate.aggregate(
	                aggregation, "userRegistrationInfo", org.bson.Document.class);

	        for (org.bson.Document doc : results.getMappedResults()) {
	            try {
	                Object userIdObj = doc.get("userId");
	                if (userIdObj == null) continue;
	                Long userId = ((Number) userIdObj).longValue();

	                String responseString = "";
	                List<?> matchedQuestions = (List<?>) doc.get("matchedQuestion");
	                if (matchedQuestions != null && !matchedQuestions.isEmpty()) {
	                    org.bson.Document questionDoc =
	                            (org.bson.Document) matchedQuestions.get(0);
	                    List<?> responses = (List<?>) questionDoc.get("response");
	                    org.bson.Document optionMap =
	                            (org.bson.Document) questionDoc.get("optionMap");

	                    if (responses != null && optionMap != null) {
	                        for (Object resp : responses) {
	                            String respStr = String.valueOf(resp);
	                            if (optionMap.containsKey(respStr)) {
	                                responseString = String.valueOf(optionMap.get(respStr));
	                            }
	                        }
	                    }
	                }
	                networkCodeMap.put(userId, responseString);
	            } catch (Exception e) {
	                e.printStackTrace();
	            }
	        }
	    } catch (Exception e) {
	        logger.error("Error building networkCodeMap", e);
	    }
	    return networkCodeMap;
	}
	// NEW METHOD — replaces filterLocationWiseForServiceAnalysis + filteredCaseSetListByLocations
	// Fetches only caseIds matching location filter directly from MongoDB
	private Set<Long> fetchLocationFilteredCaseIds(String communityId,
	        FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations) {

	    Query locationQuery = new Query();
	    locationQuery.addCriteria(Criteria.where("communityId").is(communityId));

	    if (filterCriteriaBasedOnLocations.getCountry() != null
	            && !filterCriteriaBasedOnLocations.getCountry().isEmpty()
	            && filterCriteriaBasedOnLocations.getProvince() != null
	            && !filterCriteriaBasedOnLocations.getProvince().isEmpty()
	            && filterCriteriaBasedOnLocations.getDistrict() != null
	            && !filterCriteriaBasedOnLocations.getDistrict().isEmpty()) {

	        locationQuery.addCriteria(Criteria.where("locationDetails.country")
	                .in(filterCriteriaBasedOnLocations.getCountry())
	                .and("locationDetails.province")
	                .in(filterCriteriaBasedOnLocations.getProvince())
	                .and("locationDetails.district")
	                .in(filterCriteriaBasedOnLocations.getDistrict()));

	    } else if (filterCriteriaBasedOnLocations.getProvince() != null
	            && !filterCriteriaBasedOnLocations.getProvince().isEmpty()
	            && filterCriteriaBasedOnLocations.getDistrict() != null
	            && !filterCriteriaBasedOnLocations.getDistrict().isEmpty()) {

	        locationQuery.addCriteria(Criteria.where("locationDetails.province")
	                .in(filterCriteriaBasedOnLocations.getProvince())
	                .and("locationDetails.district")
	                .in(filterCriteriaBasedOnLocations.getDistrict()));

	    } else if (filterCriteriaBasedOnLocations.getDistrict() != null
	            && !filterCriteriaBasedOnLocations.getDistrict().isEmpty()) {

	        locationQuery.addCriteria(Criteria.where("locationDetails.district")
	                .in(filterCriteriaBasedOnLocations.getDistrict()));

	    } else if (filterCriteriaBasedOnLocations.getCountry() != null
	            && !filterCriteriaBasedOnLocations.getCountry().isEmpty()
	            && filterCriteriaBasedOnLocations.getProvince() != null
	            && !filterCriteriaBasedOnLocations.getProvince().isEmpty()) {

	        locationQuery.addCriteria(Criteria.where("locationDetails.country")
	                .in(filterCriteriaBasedOnLocations.getCountry())
	                .and("locationDetails.province")
	                .in(filterCriteriaBasedOnLocations.getProvince()));

	    } else if (filterCriteriaBasedOnLocations.getProvince() != null
	            && !filterCriteriaBasedOnLocations.getProvince().isEmpty()) {

	        locationQuery.addCriteria(Criteria.where("locationDetails.province")
	                .in(filterCriteriaBasedOnLocations.getProvince()));

	    } else if (filterCriteriaBasedOnLocations.getCountry() != null
	            && !filterCriteriaBasedOnLocations.getCountry().isEmpty()) {

	        locationQuery.addCriteria(Criteria.where("locationDetails.country")
	                .in(filterCriteriaBasedOnLocations.getCountry()));
	    }

	    // Only fetch _id — no other fields needed
	    locationQuery.fields().include("_id");

	    return mongoTemplate.find(locationQuery, CaseSetForService.class)
	            .stream()
	            .map(CaseSetForService::getId)
	            .collect(Collectors.toSet());
	}
	
	@Override
	public List<CaseSetForService> getCaseSetServiceByFromNumberUsingLanguageId(String fromNumber, String channel,
																				String serviceStatus, TwilioRequestResponse twilioRequest) {
		logger.info("CaseSetServiceImpl - Inside getCaseSetServiceByFromNumberUsingLanguageId method");
		try {
			return caseSetServiceRepository
					.findByFromNumberAndServiceStatusAndLanguageIdAndCommunityIdAndServiceIdAndIsActiveIsTrue(fromNumber, serviceStatus, twilioRequest.getLanguage() != null ? twilioRequest.getLanguage() : 1l,
							twilioRequest.getCommunityId(), twilioRequest.getServiceId());
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public Optional<MasterService> getMasterServiceById(Long serviceId, Long languageId) {
		logger.info("CaseSetServiceImpl - Inside getMasterServiceById method");
		try {
			return masterServiceRepository.findByServiceIdAndLanguageIdAndIsActiveTrue(serviceId, languageId);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<ServiceQuestions> getServiceQuestionsByService(String communityId, Long serviceId, Long languageId) {
		logger.info("CaseSetServiceImpl - Inside getServiceQuestionsByService method");

		return serviceQuestionsRepository.findByCommunityIdAndServiceIdAndLanguageIdAndIsActiveTrueOrderBySequenceIdAsc(communityId,
				serviceId, languageId);
	}

	@Override
	public List<ServiceQuestions> getServiceQuestionsByServiceQuestionId(String communityId, Long serviceId,
																		 Long serviceQuestionId, Long languageId) {
		logger.info("CaseSetServiceImpl - Inside getServiceQuestionsByServiceQuestionId method");

		return serviceQuestionsRepository
				.findByCommunityIdAndServiceIdAndServiceQuestionIdAndLanguageIdAndIsActiveIsTrue(communityId,
						serviceId, serviceQuestionId, languageId
				);
	}

	@Override
	public List<ServiceDependentQuestions> getServiceDependentQuestionsByQuestionId(Long serviceQuestionId,
																					Long languageId) {
		logger.info("CaseSetServiceImpl - Inside getServiceDependentQuestionsByQuestionId method");

		try {
			return serviceDependentQuestionsRepository.findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(serviceQuestionId,
					languageId);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public CaseSetForService getExistingData(Long serviceId, TwilioRequestResponse twilioRequest) {
		CaseSetForService getExistingData = new CaseSetForService();
		try {
			getExistingData = caseSetServiceRepository.findByFromNumberAndId(twilioRequest.getFrom(), serviceId);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return getExistingData;
	}

	private List<GetServiceAnalysisByCommunityIdResponse> filterLocationWiseForServiceAnalysis(
			GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest getServiceAnalysisByCommunityIdRequest,
			List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdResponseList,
			List<CaseSetForService> caseList) {


		List<CaseSetForService> caseSetList = filteredCaseSetListByLocations(
				getServiceAnalysisByCommunityIdRequest.getCommunityId(),
				getServiceAnalysisByCommunityIdRequest.getLocationWiseFilterList(), caseList);


		Set<Long> caseIds = new HashSet<Long>();

		caseSetList.stream().forEach(i -> caseIds.add(i.getId()));

		List<GetServiceAnalysisByCommunityIdResponse> removableUserList = new ArrayList<GetServiceAnalysisByCommunityIdResponse>();

		for (GetServiceAnalysisByCommunityIdResponse getServiceAnalysisByCommunityIdResponse : getServiceAnalysisByCommunityIdResponseList) {

			if (!caseIds.contains(getServiceAnalysisByCommunityIdResponse.getCaseId()))
				removableUserList.add(getServiceAnalysisByCommunityIdResponse);
		}

		getServiceAnalysisByCommunityIdResponseList.removeAll(removableUserList);

		return getServiceAnalysisByCommunityIdResponseList;


	}

	private List<GetServiceAnalysisByCommunityIdResponse> filterRegistrationWiseForServiceAnalysis(
			GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest getServiceAnalysisByCommunityIdRequest,
			List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdResponseList) {
		Set<Long> userIds = new HashSet<Long>();

		getServiceAnalysisByCommunityIdResponseList.stream().forEach(i -> userIds.add(i.getUserId()));

		Set<Long> filteredUserIds = filterUsersByRegistrationInfo(
				getServiceAnalysisByCommunityIdRequest.getFilterList(), userIds,
				getServiceAnalysisByCommunityIdRequest.getCommunityId());

		List<GetServiceAnalysisByCommunityIdResponse> removableUserList = new ArrayList<GetServiceAnalysisByCommunityIdResponse>();
		for (GetServiceAnalysisByCommunityIdResponse getServiceAnalysisByCommunityIdResponse : getServiceAnalysisByCommunityIdResponseList) {

			if (!filteredUserIds.contains(getServiceAnalysisByCommunityIdResponse.getUserId()))
				removableUserList.add(getServiceAnalysisByCommunityIdResponse);
		}

		getServiceAnalysisByCommunityIdResponseList.removeAll(removableUserList);

		return getServiceAnalysisByCommunityIdResponseList;
	}

	
	public List<CaseSetForService> getCaseListAfterGlobalFilters(List<CaseSetForService> caseList,
			GlobalFilters globalFilters, String communityId) {

// ============================
// 1. REGISTRATION FILTERS
// ============================
		if (globalFilters.getRegistrationInfoFilter() != null) {

			Map<Long, List<String>> options = new HashMap<>();

			for (RegistrationInfoFilter currentFilter : globalFilters.getRegistrationInfoFilter()) {

				options.computeIfAbsent(currentFilter.getQuestionId().longValue(), id -> new ArrayList<>())
						.add(currentFilter.getOption());
			}

			for (Entry<Long, List<String>> currentFilter : options.entrySet()) {
				caseList = getCaseListAfterRegistrationGlobalFilter(caseList, communityId, currentFilter);
			}
		}

// ============================
// 2. SERVICE FILTERS
// ============================
		if (globalFilters.getServiceFilters() != null) {

			List<CaseSetForService> caseListAfterServiceFilter = new ArrayList<>();

			for (CaseSetForService currentCase : caseList) {
				for (ServiceInfoFilter currentFilter : globalFilters.getServiceFilters()) {

					if ((long) currentCase.getServiceId() == (long) currentFilter.getServiceId()) {

						if (currentCase.getQuestionResponse() != null) {
							for (QuestionResponse currentQuestion : currentCase.getQuestionResponse()) {

								if ((long) currentQuestion.getId() == (long) currentFilter.getQuestionId()
										&& currentQuestion.getResponse() != null
										&& currentQuestion.getResponse().getValue() != null) {

									boolean match = (currentQuestion.getOptionMap() != null
											&& !currentQuestion.getOptionMap().isEmpty()
											&& currentQuestion.getResponse() != null
											&& currentQuestion.getResponse().getValue() != null
											&& !currentQuestion.getResponse().getValue().isEmpty()
											&& currentQuestion.getOptionMap()
													.get(currentQuestion.getResponse().getValue().get(0)) != null
											&& currentQuestion.getOptionMap()
													.get(currentQuestion.getResponse().getValue().get(0))
													.equalsIgnoreCase(currentFilter.getOption()))
											|| (currentQuestion.getDependentQuestionResponse() != null
													&& !currentQuestion.getDependentQuestionResponse().isEmpty()
													&& containsServiceDependentResponse(
															currentQuestion.getDependentQuestionResponse(),
															currentFilter.getOption()));

									if (match) {
										if (!caseListAfterServiceFilter.contains(currentCase)) {
											caseListAfterServiceFilter.add(currentCase);
										}
									}
								}
							}
						}
					}
				}
			}
			caseList = caseListAfterServiceFilter;
		}

// ============================
// 3. CASE STATUS FILTERS
// ============================
		if (globalFilters.getCaseStatusFilter() != null) {

			List<CaseSetForService> caseListAfterStatus = new ArrayList<>();

			for (CaseSetForService currentCase : caseList) {
				if (currentCase.getCaseStatus() != null && currentCase.getCaseStatus().getStatus() != null
						&& globalFilters.getCaseStatusFilter().contains(currentCase.getCaseStatus().getStatus())) {

					caseListAfterStatus.add(currentCase);
				}
			}

			caseList = caseListAfterStatus;
		}

// ============================
// 4. NEARME FILTER
// ============================
		if (globalFilters.getNearmeFilters() != null) {

			List<CaseSetForService> filteredList = new ArrayList<>();

			for (CaseSetForService currentCase : caseList) {

				if (currentCase.getNearmeDetails() != null
						&& globalFilters.getNearmeFilters().contains(currentCase.getNearmeDetails().getId())) {
					filteredList.add(currentCase);
				} else if (currentCase.getNearmeCaseIdDetails() != null
						&& globalFilters.getNearmeFilters().contains(currentCase.getNearmeCaseIdDetails().getId())) {
					filteredList.add(currentCase);
				}
			}

			caseList = filteredList;
		}

// ============================
// 5. THEMATIC FILTER  (NEW)
// ============================
		if (globalFilters.getThematicQuestionFilter() != null) {

			Integer serviceQuestionId = globalFilters.getThematicQuestionFilter().getServiceQuestionId();
			String selectedOption = globalFilters.getThematicQuestionFilter().getSelectedOption();

			if (serviceQuestionId != null && selectedOption != null && !selectedOption.trim().isEmpty()) {

				List<CaseSetForService> thematicFilteredCases = new ArrayList<>();

				for (CaseSetForService currentCase : caseList) {

					if (currentCase.getQuestionResponse() == null)
						continue;

					for (QuestionResponse q : currentCase.getQuestionResponse()) {

						if (q.getId() != null && q.getId().longValue() == serviceQuestionId.longValue()) {

							if (q.getResponse() != null && q.getResponse().getValue() != null
									&& !q.getResponse().getValue().isEmpty()
									&& selectedOption.equalsIgnoreCase((String) q.getResponse().getValue().get(0))) {

								thematicFilteredCases.add(currentCase);
								break; 
							}
						}
					}
				}

				caseList = thematicFilteredCases;
			}
		}

// ============================
// 6. LOCATION FILTER PRE-PROCESSING
// ============================
		FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
		JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();

		if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {

			filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData,
					communityId);

			if (filterCriteriaBasedOnLocations != null) {
				globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
			} else {
				globalFilters.setLocationFilters(null);
			}
		}

// ============================
// 7. LOCATION FILTER
// ============================
		if (globalFilters.getLocationFilters() != null) {
			caseList = filteredCaseSetListByLocations(communityId, globalFilters.getLocationFilters(), caseList);
		}

// ============================
// 8. PROJECT FILTER
// ============================
		if (globalFilters.getProjectIds() != null && !globalFilters.getProjectIds().isEmpty()) {
			List<CaseSetForService> projectFiltered = new ArrayList<>();
			for (CaseSetForService currentCase : caseList) {
				if (currentCase.getProjectIds() != null) {
					for (Long projectId : currentCase.getProjectIds()) {
						if (globalFilters.getProjectIds().contains(projectId)) {
							projectFiltered.add(currentCase);
							break;
						}
					}
				}
			}
			caseList = projectFiltered;
		}

		return caseList;
	}


	@Override
	public GetCasesInfoByUserRegistrationResponse getCasesInfoByUserRegistrationWithGlobalFilters(
			GetCasesInfoByUserRegistrationWithGlobalFiltersRequest getCasesInfoByUserRegistrationWithGlobalFiltersRequest, UserDTO userDTO) {
		logger.info("CaseServiceImpl - Inside getCasesInfoByUserRegistrationWithGlobalFilters method");
		try {
			List<CaseServiceDetails> responseCaseServiceDetailsList = new ArrayList<CaseServiceDetails>();
			List<CaseServiceDetails> caseServiceDetailsList = new ArrayList<CaseServiceDetails>();
			GetCasesInfoByUserRegistrationResponse getCasesInfoByUserRegistrationResponse = new GetCasesInfoByUserRegistrationResponse();

			GetCasesInfoByUserRegistrationRequest getCasesInfoByUserRegistrationRequest = new GetCasesInfoByUserRegistrationRequest();

			getCasesInfoByUserRegistrationRequest.setCommunityId(getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getCommunityId() != null ? getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getCommunityId() : null);
			getCasesInfoByUserRegistrationRequest.setLanguageId(getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getLanguageId() != null ? getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getLanguageId() : null);
			getCasesInfoByUserRegistrationRequest.setRoleType(getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getRoleType() != null ? getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getRoleType() : null);
			getCasesInfoByUserRegistrationRequest.setUserRegistrationQuestions(getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getUserRegistrationQuestions() != null ? getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getUserRegistrationQuestions() : null);

			if (getCasesInfoByUserRegistrationRequest.getCommunityId() != null) {

				//Addition for Role Specific Content
				if (getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getCommunityId(), getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getRoleId()) && getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getIsDefaultFilters()) {
					GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getRoleId(), getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getCommunityId());
					FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
					if (globalFilters.getGeoLocationFilter() != null) {
						JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
						if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
							filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData, getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getCommunityId());
							if (filterCriteriaBasedOnLocations != null) {
								globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
							} else {
								globalFilters.setLocationFilters(null);
							}
						}
					}
					getCasesInfoByUserRegistrationWithGlobalFiltersRequest.setGlobalFilters(globalFilters);
				}
				if (getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getCommunityId(), getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getRoleId()) && !getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getIsDefaultFilters()) {
					GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getRoleId(), getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getCommunityId());
					GlobalFilters aggregatedGlobalFilter = globalFiltersUtil.globalFiltersAggregation(globalFilters, getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getGlobalFilters());

					getCasesInfoByUserRegistrationWithGlobalFiltersRequest.setGlobalFilters(aggregatedGlobalFilter);
				}

				//End of changes for Role Specific Content

				List<CaseSetForService> caseSetForServiceList = new ArrayList<CaseSetForService>();
				if (getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getGlobalFilters() != null && getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
					caseSetForServiceList = caseSetServiceRepository.findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByServiceIdAsc(getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getCommunityId(), getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(), getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());
				} else {

					caseSetForServiceList = caseSetServiceRepository.findByCommunityIdAndIsActiveIsTrueOrderByServiceIdAsc(getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getCommunityId());


				}

				if (getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getGlobalFilters() != null) {
					caseSetForServiceList = getCaseListAfterGlobalFilters(caseSetForServiceList, getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getGlobalFilters(), getCasesInfoByUserRegistrationWithGlobalFiltersRequest.getCommunityId());
				}

				if (caseSetForServiceList != null && caseSetForServiceList.size() > 0) {
					if (getCasesInfoByUserRegistrationRequest.getUserRegistrationQuestions() != null && getCasesInfoByUserRegistrationRequest.getUserRegistrationQuestions().size() > 0) {

						caseServiceDetailsList = userUtil.getUserRegistrationData(caseSetForServiceList, getCasesInfoByUserRegistrationRequest);


					} else {

						caseServiceDetailsList = getUserCaseSetData(caseSetForServiceList, getCasesInfoByUserRegistrationRequest);

					}

					responseCaseServiceDetailsList = serviceDataUtil.getServiceData(caseServiceDetailsList, getCasesInfoByUserRegistrationRequest);

					getCasesInfoByUserRegistrationResponse.setCaseServiceDetailsList(responseCaseServiceDetailsList);
					return getCasesInfoByUserRegistrationResponse;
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
	public GetCaseListForInboxResponse getCaseListForInboxWithGlobalFilters(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest,
																			UserDTO userDTO) {

		logger.info("CaseServiceImpl - Inside getCaseListForInboxWithGlobalFilters method");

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
					filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,getCaseListForServiceWithGlobalFiltersRequest.getCommunityId());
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
				
				if(globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getServiceFilterforFacility()))
				{
					globalFilters.setServiceFilterforFacility(globalFilters.getServiceFilterforFacility());
				}
				
				if(globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getThematicQuestionFilter()))
				{
					globalFilters.setThematicQuestionFilter(globalFilters.getThematicQuestionFilter());
				}
				
				getCaseListForServiceWithGlobalFiltersRequest.setGlobalFilters(globalFilters);
				//logger.info("Location Filter {} ",globalFilters.getLocationFilters());
				getCaseListForServiceRequest.setGlobalFilters(globalFilters);

			}


			if(getCaseListForServiceWithGlobalFiltersRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId(),getCaseListForServiceWithGlobalFiltersRequest.getRoleId()) && !getCaseListForServiceWithGlobalFiltersRequest.getIsDefaultFilters()) {
				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getCaseListForServiceWithGlobalFiltersRequest.getRoleId(),getCaseListForServiceWithGlobalFiltersRequest.getCommunityId());
				levelBased = globalFilters.getLevelBased();
				GlobalFilters aggregatedGlobalFilter = globalFiltersAggregation(globalFilters,getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters());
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
				if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters()!=null && Objects.isNull(getCaseListForServiceWithGlobalFiltersRequest.
						getGlobalFilters().getUserRegistrationFilterData())) {
					if(globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData()))
					{

						Query query = new Query();
						//getPDFDataByCommunityIdRequest.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());

						if (nullCheckUserRegistrationQuestions(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData())) {
							createCriteria(globalFilters.getUserRegistrationFilterData().getUserRegQuestionOptionData(),query);
							query.addCriteria(
									Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()));
							query.fields().include("userId");
							existingFilteredUser = mongoTemplate.find(query,
									UserAggregatedData.class).stream().map(userList->userList.getUserId()).collect(Collectors.toSet());
						}

					}
					
					
				}
				if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && Objects.nonNull(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters()) && Objects.nonNull(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getServiceFilterforFacility()))
				{
					aggregatedGlobalFilter.setServiceFilterforFacility(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getServiceFilterforFacility());
				}
				
				
				if(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && Objects.nonNull(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters()) && Objects.nonNull(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getThematicQuestionFilter()))
				{
					aggregatedGlobalFilter.setThematicQuestionFilter(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getThematicQuestionFilter());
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
				String feedbackType = getCaseListForServiceWithGlobalFiltersRequest.getFeedbackType();

				if ( getCaseListForServiceWithGlobalFiltersRequest != null &&  null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() && nullCheckUserRegistrationQuestions(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData())) {
					//createUserCriteria(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData().getUserRegQuestionOptionData(),query);
					createCriteria(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData().getUserRegQuestionOptionData(),query);
					query.addCriteria(
							Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()));
					if(existingFilteredUser!=null && !existingFilteredUser.isEmpty())
					{
						query.addCriteria(
								Criteria.where("userId").in(existingFilteredUser));

					}
					query.fields().include("userId");
					userIds = mongoTemplate.find(query,
							UserAggregatedData.class).stream().map(userList->userList.getUserId()).collect(Collectors.toSet());

				}
				Query aggregatedQuery = new Query();
				Criteria overAllCriteria = new Criteria();
				List<Criteria> criteriaList = new ArrayList<>();

				if(null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() && !ObjectUtils.isEmpty(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters()))
				{
					criteriawithFilters(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters(), userIds, criteriaList,getCaseListForServiceWithGlobalFiltersRequest.getCommunityId());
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

//				if (levelBased) {
//					Criteria escalatedCriteria = new Criteria().orOperator(
//							Criteria.where("caseStatus.escalateTo").is(getCaseListForServiceWithGlobalFiltersRequest.getRoleId()),
//							Criteria.where("caseStatus.caseResponderRoleId").is(getCaseListForServiceWithGlobalFiltersRequest.getRoleId())
//					);
//					criteriaList.add(escalatedCriteria);
//				}
				if (getCaseListForServiceWithGlobalFiltersRequest.getCommunityId() != null && getCaseListForServiceWithGlobalFiltersRequest.getCommunityId().equalsIgnoreCase("fee5c0c217af285485abb2e583cb806c")) {
					if (feedbackType == null || feedbackType.equals("Complaint")) {
						Criteria complaintCriteria = new Criteria().orOperator(
								Criteria.where("feedbackType").in(Arrays.asList("Complaint", "Grievance")),
								Criteria.where("feedbackType").is(null),
								Criteria.where("feedbackType").exists(false)
						);

						criteriaList.add(complaintCriteria);
					} else if (feedbackType.equals("Compliment")) {
						Criteria complimentCriteria = Criteria.where("feedbackType").in(Arrays.asList("Compliment", "Contentment"));
						criteriaList.add(complimentCriteria);
					}
				}

				if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null
						&& null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter()
						&& null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getQuestionIds()
						&&!getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getQuestionIds().isEmpty()
						&& null!= getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getOptionSelected()
						&& !getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getOptionSelected().isEmpty()) {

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

//				if(!getCaseListForServiceRequest.getLoadAllData() && getCaseListForServiceRequest.getCaseStatusList() != null && getCaseListForServiceRequest.getCaseStatusList().size()>0) {
//					Map<String, Integer> caseStatusCount = new HashMap<>();
//					List<String> masterCaseStatusList = getCaseListForServiceRequest.getCaseStatusList();
//					for(String caseStatus : masterCaseStatusList) {
//						//Criteria caseStatusCriteria = Criteria.where("caseStatus.status").is(caseStatus);
//						Criteria caseStatusCriteria = new Criteria();
//
//						caseStatusCriteria.and("caseStatus.status").is(caseStatus);
//						if(null != countStatusCriteria)
//						{
//							caseStatusCriteria = new Criteria().andOperator(countStatusCriteria, caseStatusCriteria);
//						}
//						else {
//							caseStatusCriteria = countStatusCriteria;
//						}
//						Query caseCountQuery = new Query();
//						caseCountQuery.addCriteria(caseStatusCriteria);
//
//					caseCountQuery.addCriteria(Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()))
//								.addCriteria(Criteria.where("isActive").is(true));
//
//						caseStatusCount.put(caseStatus,(int)(long)mongoTemplate.count(caseCountQuery,CaseSetForService.class));
//					}
//					response.setCaseStatusCount(caseStatusCount);
//				}
				
				// COUNT SECTION
				if (!getCaseListForServiceRequest.getLoadAllData()
				        && getCaseListForServiceRequest.getCaseStatusList() != null
				        && getCaseListForServiceRequest.getCaseStatusList().size() > 0) {

				    Map<String, Integer> caseStatusCount = new HashMap<>();
				    List<String> masterCaseStatusList =
				            getCaseListForServiceRequest.getCaseStatusList();

				    for (String caseStatus : masterCaseStatusList) {

				        Query caseCountQuery = new Query();

				        if (caseStatus.equals("Escalated")
				                && getCaseListForServiceWithGlobalFiltersRequest.getRoleId() != null) {

				            Criteria escalatedRoleFilter = new Criteria().orOperator(
				                Criteria.where("caseStatus.escalateTo")
				                    .is(getCaseListForServiceWithGlobalFiltersRequest.getRoleId()),
				                Criteria.where("caseStatus.caseResponderRoleId")
				                    .is(getCaseListForServiceWithGlobalFiltersRequest.getRoleId())
				            );

				            Criteria escalatedToMeCount;

				            if (getCaseListForServiceWithGlobalFiltersRequest.getIsDefaultFilters()) {
				                // DEFAULT: no county/facility filter
				                // Show ALL cases escalated TO my role
				                escalatedToMeCount = new Criteria().andOperator(
				                    Criteria.where("communityId")
				                        .is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()),
				                    Criteria.where("isActive").is(true),
				                    Criteria.where("caseStatus.status").is("Escalated"),
				                    escalatedRoleFilter
				                );
				            } else {
				                // FILTER APPLIED: apply county/facility filter too
				                // Show cases escalated TO my role AND matching filter
				                escalatedToMeCount = new Criteria().andOperator(
				                    Criteria.where("communityId")
				                        .is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()),
				                    Criteria.where("isActive").is(true),
				                    Criteria.where("caseStatus.status").is("Escalated"),
				                    escalatedRoleFilter,
				                    countStatusCriteria  // ← county/facility filter applied
				                );
				            }

				            caseCountQuery.addCriteria(escalatedToMeCount);

				        } else {
				            // All other tabs - normal flow
				            Criteria caseStatusCriteria = new Criteria();
				            caseStatusCriteria.and("caseStatus.status").is(caseStatus);

				            Criteria combinedCriteria;
				            if (null != countStatusCriteria) {
				                combinedCriteria = new Criteria()
				                    .andOperator(countStatusCriteria, caseStatusCriteria);
				            } else {
				                combinedCriteria = caseStatusCriteria;
				            }

				            caseCountQuery.addCriteria(combinedCriteria);
				            caseCountQuery.addCriteria(
				                Criteria.where("communityId")
				                    .is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()))
				                .addCriteria(Criteria.where("isActive").is(true));
				        }

				        caseStatusCount.put(caseStatus,
				            (int)(long) mongoTemplate.count(caseCountQuery, CaseSetForService.class));
				    }
				    response.setCaseStatusCount(caseStatusCount);
				}//new end

				
//				if(null != getCaseListForServiceRequest.getCaseStatus()){
//					Criteria actualCaseListCriteria =Criteria.where("caseStatus.status").is(getCaseListForServiceRequest.getCaseStatus());
//					criteriaList.add(actualCaseListCriteria);
//					//overAllCriteria = overAllCriteria.andOperator(actualCaseListCriteria);
//					if (!criteriaList.isEmpty()) {
//						overAllCriteria.andOperator(criteriaList.toArray(new Criteria[criteriaList.size()]));
//					}
//					aggregatedQuery.addCriteria(overAllCriteria);
//				}
				

				// FETCH SECTION
				if (null != getCaseListForServiceRequest.getCaseStatus()) {

				    String requestedStatus = getCaseListForServiceRequest.getCaseStatus();

				    if ("Escalated".equalsIgnoreCase(requestedStatus)) {

				        if (getCaseListForServiceWithGlobalFiltersRequest.getRoleId() != null) {

				            Criteria escalatedRoleFilter = new Criteria().orOperator(
				                Criteria.where("caseStatus.escalateTo")
				                    .is(getCaseListForServiceWithGlobalFiltersRequest.getRoleId()),
				                Criteria.where("caseStatus.caseResponderRoleId")
				                    .is(getCaseListForServiceWithGlobalFiltersRequest.getRoleId())
				            );

				            if (getCaseListForServiceWithGlobalFiltersRequest.getIsDefaultFilters()) {
				                // DEFAULT: no county/facility filter
				                // Show ALL cases escalated TO my role
				                aggregatedQuery = new Query();
				                aggregatedQuery.addCriteria(new Criteria().andOperator(
				                    Criteria.where("communityId")
				                        .is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()),
				                    Criteria.where("isActive").is(true),
				                    Criteria.where("caseStatus.status").is("Escalated"),
				                    escalatedRoleFilter
				                ));

				            } else {
				                // FILTER APPLIED: apply county/facility filter too
				                // Show cases escalated TO my role AND matching filter
				                criteriaList.add(
				                    Criteria.where("caseStatus.status").is("Escalated")
				                );
				                criteriaList.add(escalatedRoleFilter);
				                aggregatedQuery.addCriteria(
				                    new Criteria().andOperator(
				                        criteriaList.toArray(new Criteria[0])
				                    )
				                );
				            }

				        } else {
				            // SuperAdmin → normal criteria
				            criteriaList.add(
				                Criteria.where("caseStatus.status").is("Escalated")
				            );
				            aggregatedQuery.addCriteria(
				                new Criteria().andOperator(
				                    criteriaList.toArray(new Criteria[0])
				                )
				            );
				        }

				    } else {
				        // All other tabs - normal flow
				        criteriaList.add(
				            Criteria.where("caseStatus.status").is(requestedStatus)
				        );
				        aggregatedQuery.addCriteria(
				            new Criteria().andOperator(
				                criteriaList.toArray(new Criteria[0])
				            )
				        );
				    }
				} //new end
				
				if(getCaseListForServiceRequest.getLimitDataFlag())
					aggregatedQuery.limit(getCaseListForServiceRequest.getLimitTo()-getCaseListForServiceRequest.getLimitFrom()).skip(getCaseListForServiceRequest.getLimitFrom());
				aggregatedQuery.with(Sort.by(Sort.Direction.DESC, "createdDate"));
				aggregatedQuery.addCriteria(Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()))
						.addCriteria(Criteria.where("isActive").is(true));



				List<CaseSetForService> filteredCaseList = mongoTemplate.find(aggregatedQuery,CaseSetForService.class);
				//logger.info ("filteredcaseList {}---",filteredCaseList);
				Map<String, List<CaseListDetailsForService>> caseStatusMap = new HashMap<String, List<CaseListDetailsForService>>();
				List<CaseListDetailsForService> caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();
				Map<Long, Map<String, List<CaseListDetailsForService>>> serviceCaseMap = new HashMap<Long, Map<String, List<CaseListDetailsForService>>>();
				Set<Long> caseUsers = new HashSet<>();
				filteredCaseList.stream().forEach(i ->{caseUsers.add(i.getUserId());});
				//logger.info ("caseUsers {}---",caseUsers);


				Map<Long,User> userDetails = new HashMap<>();
				Query userQuery = new Query(Criteria.where("_id").in(caseUsers));
				List<User> retrievedUserList = mongoTemplate.find(userQuery,User.class);
				//logger.info ("retrievedUserList {}---",retrievedUserList);

				retrievedUserList.stream().forEach(user ->userDetails.put(user.getId(),user));

				Map<Long,UserRegistrationInfo> userRegDetails = new HashMap<>();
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
						//logger.info ("user {} ---",user);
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
					caseSetList = getCaseListAfterGlobalFilters(caseSetList,getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters(),getCaseListForServiceWithGlobalFiltersRequest.getCommunityId());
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
					caseSetList = filteredCaseSetListByLocations(getCaseListForServiceRequest.getCommunityId(),
							getCaseListForServiceRequest.getLocationWiseFilterList(), caseSetList);

				// Filter cases list based on registration Criteria
				if (getCaseListForServiceRequest.getFilterList() != null)
					caseSetList = filteredCaseSetList(getCaseListForServiceRequest, caseSetList);

				// Myrights specific development on location based cases

				// if (getCaseListForServiceRequest.getLocationFlag())
				// caseSetList =
				// filteredCaseSetListBasedOnLocationFlag(getCaseListForServiceRequest,
				// caseSetList);
				if (getCaseListForServiceRequest.getNetworkFlag())
					caseSetList = filteredCaseSetListBasedOnNetworkFlag(getCaseListForServiceRequest, caseSetList);


				// Seperate cases based on the case status


				if (Objects.nonNull(caseSetList))
					return sortingCasesBasedOnStatus(caseSetList, getCaseListForServiceRequest,caseSetListForCount,tempListForCount,serviceNameMapping);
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


/*

    @Override
	public GetCaseListForInboxResponse getCaseListForInboxWithGlobalFilters(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest,
																			UserDTO userDTO) {

		logger.info("CaseServiceImpl - Inside getCaseListForInboxWithGlobalFilters method");
		try {
			boolean levelBased = Boolean.FALSE;
			List<CaseSetForService> caseSetList = new ArrayList<>();
			StopWatch stopWatch = new StopWatch();
			stopWatch.start();
			GetCaseListForServiceRequest getCaseListForServiceRequest = CaselistForServiceRequestUtil.prepareGetCaseListForServiceRequest(getCaseListForServiceWithGlobalFiltersRequest);

			Set<Long> existingFilteredUser = new HashSet<>();
			levelBased = globalFiltersUtil.isLevelBasedBasedOnFilter(getCaseListForServiceWithGlobalFiltersRequest, levelBased, getCaseListForServiceRequest);
			GlobalFilterRecord setGlobalFilter = globalFiltersUtil.getGlobalFilterRecord(getCaseListForServiceWithGlobalFiltersRequest, levelBased, getCaseListForServiceRequest, existingFilteredUser);

			if (getCaseListForServiceWithGlobalFiltersRequest.getDashboardV2()) {
				StopWatch newCodestopWatch = new StopWatch();
				newCodestopWatch.start();
				GetCaseListForInboxResponse response = new GetCaseListForInboxResponse();
				Query query = new Query();
				Set<Long> userIds = new HashSet<>();
				String feedbackType = getCaseListForServiceWithGlobalFiltersRequest.getFeedbackType();

				userIds = userUtil.getUserIds(getCaseListForServiceWithGlobalFiltersRequest, setGlobalFilter, query, userIds);
				Query aggregatedQuery = new Query();
				Criteria overAllCriteria = new Criteria();
				List<Criteria> criteriaList = new ArrayList<>();

				if (null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() && !ObjectUtils.isEmpty(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters())) {
					CriteriaUtil.criteriaWithFilters(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters(), userIds, criteriaList);
				}
				boolean serviceCheck = Boolean.TRUE;
				criteriaUtil.prepareCriteriaList(getCaseListForServiceWithGlobalFiltersRequest, criteriaList);
				serviceCheck = CriteriaUtil.isServiceCheckAndPrepareCriteriaList(getCaseListForServiceWithGlobalFiltersRequest, getCaseListForServiceRequest, criteriaList, serviceCheck);
				if (setGlobalFilter.levelBased()) {
					Criteria escalatedCriteria = new Criteria().orOperator(
							Criteria.where("caseStatus.escalateTo").is(getCaseListForServiceWithGlobalFiltersRequest.getRoleId()),
							Criteria.where("caseStatus.caseResponderRoleId").is(getCaseListForServiceWithGlobalFiltersRequest.getRoleId())
					);
					criteriaList.add(escalatedCriteria);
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


				CriteriaUtil.addQuestionFilterInCriteriaList(getCaseListForServiceWithGlobalFiltersRequest, criteriaList);

				List<MasterService> masterServiceList =
						masterServiceUtil.getMasterServiceList(getCaseListForServiceWithGlobalFiltersRequest, getCaseListForServiceRequest);

				Map<Long, String> serviceNameMapping = new HashMap<Long, String>();
				List<Long> serviceIdsList = new ArrayList<>();
				masterServiceList.stream().forEach(masterService -> {
					serviceNameMapping.put(masterService.getServiceId(), masterService.getName());
					serviceIdsList.add(masterService.getServiceId());
				});

				if (getCaseListForServiceRequest.getGlobalFilters() != null && getCaseListForServiceRequest.getGlobalFilters().getServiceIds() != null && getCaseListForServiceRequest.getGlobalFilters().getServiceIds().size() > 0) {
					serviceIdsList.retainAll(getCaseListForServiceRequest.getGlobalFilters().getServiceIds());
				}
				CriteriaUtil.addServiceIdRoleAndDraftCriteria(getCaseListForServiceWithGlobalFiltersRequest, criteriaList, serviceCheck, serviceIdsList);
				Criteria countStatusCriteria = new Criteria();
				if (!criteriaList.isEmpty()) {
					countStatusCriteria.andOperator(criteriaList.toArray(new Criteria[criteriaList.size()]));
				}
				caseListForInboxResponseUtil.createCaseListForInboxResponse(getCaseListForServiceWithGlobalFiltersRequest, getCaseListForServiceRequest, response, countStatusCriteria);
				CriteriaUtil.addOverAllCriteriaInAggregation(getCaseListForServiceRequest, aggregatedQuery, overAllCriteria, criteriaList);
				if (getCaseListForServiceRequest.getLimitDataFlag())
					aggregatedQuery.limit(getCaseListForServiceRequest.getLimitTo() - getCaseListForServiceRequest.getLimitFrom()).skip(getCaseListForServiceRequest.getLimitFrom());
				aggregatedQuery.with(Sort.by(Sort.Direction.DESC, "createdDate"));
				aggregatedQuery.addCriteria(Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()))
						.addCriteria(Criteria.where("isActive").is(true));
				List<CaseSetForService> filteredCaseList = mongoTemplate.find(aggregatedQuery, CaseSetForService.class);
				Map<String, List<CaseListDetailsForService>> caseStatusMap = new HashMap<String, List<CaseListDetailsForService>>();
				List<CaseListDetailsForService> caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();
				Map<Long, Map<String, List<CaseListDetailsForService>>> serviceCaseMap = new HashMap<Long, Map<String, List<CaseListDetailsForService>>>();
				Set<Long> caseUsers = new HashSet<>();
				filteredCaseList.stream().forEach(i -> caseUsers.add(i.getUserId()));
				Map<Long, User> userDetails = new HashMap<>();
				Query userQuery = new Query(Criteria.where("_id").in(caseUsers));
				List<User> retrievedUserList = mongoTemplate.find(userQuery, User.class);
				retrievedUserList.stream().forEach(user -> userDetails.put(user.getId(), user));
				Map<Long, UserRegistrationInfo> userRegDetails = new HashMap<>();
				Query userRegQuery = new Query(Criteria.where("userId").in(caseUsers));
				List<UserRegistrationInfo> retrievedUserRegList = mongoTemplate.find(userRegQuery, UserRegistrationInfo.class);
				retrievedUserRegList.stream().forEach(userReg -> userRegDetails.put(userReg.getId(), userReg));

				serviceCaseUtil.prepareServiceCaseMap(getCaseListForServiceRequest, serviceNameMapping, filteredCaseList, serviceCaseMap, userDetails, userRegDetails);

				// keeping default service name
				Map<String, Map<String, List<CaseListDetailsForService>>> responseCaseMap = new HashMap<String, Map<String, List<CaseListDetailsForService>>>();

				for (Entry<Long, Map<String, List<CaseListDetailsForService>>> serviceMap : serviceCaseMap.entrySet()) {
					if (serviceNameMapping.containsKey(serviceMap.getKey()))
						responseCaseMap.put(serviceNameMapping.get(serviceMap.getKey()), serviceMap.getValue());
				}
				newCodestopWatch.stop();
				logger.error("Total Time Taken with New Code  " + newCodestopWatch.getTotalTimeMillis());
				response.setServiceCaseList(responseCaseMap);
				return response;
			} else {
				List<MasterService> masterServiceList = masterServiceUtil.prepareMasterServiceList(getCaseListForServiceRequest);
				Map<Long, String> serviceNameMapping = new HashMap<>();
				List<Long> serviceIdsList = new ArrayList<>();
				for (MasterService masterService : masterServiceList) {
					serviceNameMapping.put(masterService.getServiceId(), masterService.getName());
					serviceIdsList.add(masterService.getServiceId());
				}

				if (null != getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId()) {

					caseSetList = caseListUtil.prepareCaseSetListIFSearchUserIdPresent(getCaseListForServiceWithGlobalFiltersRequest, getCaseListForServiceRequest, serviceIdsList);
				} else if (null != getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseId()) {
					caseSetList = caseListUtil.prepareCaseSetListIfSearchCaseIdPresent(getCaseListForServiceWithGlobalFiltersRequest, getCaseListForServiceRequest, serviceIdsList);
				} else if (null != getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseName()) {
					caseSetList = caseListUtil.prepareCaseSetListIfSearchCaseNamePresent(getCaseListForServiceWithGlobalFiltersRequest, getCaseListForServiceRequest, serviceIdsList);
				} else if (getCaseListForServiceRequest.getLanguageId() == null) {
					if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
						caseSetList = caseSetServiceRepository
								.findByCommunityIdAndServiceIdInAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(getCaseListForServiceRequest.getCommunityId(), serviceIdsList, getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(), getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());
					} else {
						caseSetList = caseSetServiceRepository
								.findByCommunityIdAndServiceIdInAndIsActiveIsTrueOrderByCreatedDateDesc(getCaseListForServiceRequest.getCommunityId(), serviceIdsList);
					}
				} else if (getCaseListForServiceRequest.getUserId() != null) {
					caseSetList = caseListUtil.prepareCaseSetListIfUserIdPresent(getCaseListForServiceWithGlobalFiltersRequest, getCaseListForServiceRequest, serviceIdsList);
				} else if (getCaseListForServiceRequest.getSocialUID() != null) {
					caseSetList = caseListUtil.prepareCaseSetUtilIfSocialUIDPresent(getCaseListForServiceWithGlobalFiltersRequest, getCaseListForServiceRequest, serviceIdsList);
				} else {
					caseSetList = caseListUtil.prepareCasesSetList(getCaseListForServiceWithGlobalFiltersRequest, getCaseListForServiceRequest, serviceIdsList);
				}
				stopWatch.stop();
				logger.info("Query Time taken " + stopWatch.getTotalTimeMillis());
				// global filters addition
				stopWatch.start();
				List<CaseSetForService> caseSetListForCount = new ArrayList<CaseSetForService>();
				if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null) {
					caseSetList = getCaseListAfterGlobalFilters(caseSetList, getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters(), getCaseListForServiceWithGlobalFiltersRequest.getCommunityId());
					caseSetListForCount = caseSetList.subList(0, caseSetList.size());
				}
				List<CaseSetForService> tempListForCount = caseSetList;
				caseSetList = CaseListUtil.prepareCaseSetList(caseSetList, getCaseListForServiceRequest);
				// Filter cases list based on location Criteria
				if (getCaseListForServiceRequest.getLocationWiseFilterList() != null)
					caseSetList = filteredCaseSetListByLocations(getCaseListForServiceRequest.getCommunityId(),
							getCaseListForServiceRequest.getLocationWiseFilterList(), caseSetList);

				// Filter cases list based on registration Criteria
				if (getCaseListForServiceRequest.getFilterList() != null)
					caseSetList = filteredCaseSetList(getCaseListForServiceRequest, caseSetList);
				// Myrights specific development on location based cases
				if (getCaseListForServiceRequest.getNetworkFlag())
					caseSetList = filteredCaseSetListBasedOnNetworkFlag(getCaseListForServiceRequest, caseSetList);
				if (Objects.nonNull(caseSetList))
					return sortingCasesBasedOnStatus(caseSetList, getCaseListForServiceRequest, caseSetListForCount, tempListForCount, serviceNameMapping);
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
*/

	private List<CaseSetForService> getAppBotServiceListing(List<CaseSetForService> activeAppCaseSetServiceList, List<CaseSetForService> activeBotCaseSetServiceList) {
		List<CaseSetForService> responseList = new ArrayList<>();
		try {
			responseList.addAll(activeAppCaseSetServiceList);
			responseList.addAll(activeBotCaseSetServiceList);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseList;
	}

	@Override
	public JSONArray getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFilters(
			GetDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest,
			UserDTO userDTO) {
		logger.info("CaseSetServiceImpl - Inside getDashboardChartInfoForServiceUsingCommunityId method");
		JSONArray responseArray = new JSONArray();
		try {
			Long reqLanguageId = getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getLanguageId();
			JSONObject serviceList = new JSONObject();
			JSONObject questionList = new JSONObject();
			JSONObject optionTotalCount = new JSONObject();
			JSONObject allOptionMap = new JSONObject();
			JSONObject serviceIdName = new JSONObject();
			Map<Long, List<MasterService>> serviceData = new HashMap<>();
			JSONObject optionTotalCount_Dep = new JSONObject();
			Long serviceId = 0l;
			Long languageId = 0l;

			Community community = communityRepository
					.findById(getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getCommunityId()).get();

			List<CommunityLanguageLinking> communityLanguageList = community.getCommunityLanguageLinking(); // Languages
			// in
			// community

			List<ServiceQuestions> masterServiceQuestions = serviceQuestionsRepository
					.findByCommunityIdAndIsActiveIsTrue(
							getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getCommunityId()); // Get all master
			// active
			// service
			// Questions

			for (CommunityLanguageLinking communityLangaugeId : communityLanguageList) {

				List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByServiceIdAsc(getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(), reqLanguageId);
				Set<Long> activeServiceIds = new HashSet<Long>();
				List<MasterService> masterServiceDataList = new ArrayList<>();
				for (MasterService masterService : masterServiceList) {
					activeServiceIds.add(masterService.getServiceId());
					masterServiceDataList.add(masterService);
				}
				serviceData.put(reqLanguageId, masterServiceDataList);
				List<Long> activeServiceIdsList = activeServiceIds.stream().collect(Collectors.toList());

				List<String> serviceStatusList = new ArrayList<>();
				serviceStatusList.add("COMPLETE");
				serviceStatusList.add("INCOMPLETE");

				List<CaseSetForService> activeAppCaseSetServiceList = new ArrayList<>();
				List<CaseSetForService> activeBotCaseSetServiceList = new ArrayList<>();

				if (getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters() != null && getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {

					activeAppCaseSetServiceList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveTrueAndServiceIdInAndServiceStatusNotInAndCreatedDateBetweenOrderByServiceIdAsc(getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(), communityLangaugeId.getLanguageId(), activeServiceIdsList, serviceStatusList, getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(), getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());

					activeBotCaseSetServiceList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveTrueAndServiceIdInAndServiceStatusAndCreatedDateBetweenOrderByServiceIdAsc(getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(), communityLangaugeId.getLanguageId(), activeServiceIdsList, "COMPLETE", getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(), getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());
				} else {
					activeAppCaseSetServiceList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveTrueAndServiceIdInAndServiceStatusNotInOrderByServiceIdAsc(getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(), communityLangaugeId.getLanguageId(), activeServiceIdsList, serviceStatusList); // Service list for community id and corresponding languages

					activeBotCaseSetServiceList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveTrueAndServiceIdInAndServiceStatusOrderByServiceIdAsc(getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(), communityLangaugeId.getLanguageId(), activeServiceIdsList, "COMPLETE"); // Service list for community id and corresponding languages
				}

				if (getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters() != null) {
					activeAppCaseSetServiceList = getCaseListAfterGlobalFilters(activeAppCaseSetServiceList, getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters(), getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getCommunityId());
					activeBotCaseSetServiceList = getCaseListAfterGlobalFilters(activeBotCaseSetServiceList, getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters(), getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getCommunityId());
				}

				List<CaseSetForService> caseSetServiceList = getAppBotServiceListing(activeAppCaseSetServiceList, activeBotCaseSetServiceList);


				for (int i = 0; i < caseSetServiceList.size(); i++) {

					CaseSetForService caseSetForService = caseSetServiceList.get(i);
					serviceId = caseSetForService.getServiceId();
					languageId = caseSetForService.getLanguageId();
					if (languageId.equals(reqLanguageId))
						serviceIdName.put(serviceId.toString(), caseSetForService.getServiceName());
					List<QuestionResponse> questionResponseList = caseSetForService.getQuestionResponse(); // Question
					// list for
					// service

					JSONObject data = getQuestionListData(getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(), questionResponseList, masterServiceQuestions, serviceList,
							optionTotalCount, allOptionMap, serviceId, serviceId, reqLanguageId, languageId, 0);

					optionTotalCount = data.getJSONObject("optionTotalCount");
					allOptionMap = data.getJSONObject("allOptionMap");
					serviceList = data.getJSONObject("resQuestionList");
				}
			}

			JSONArray serviceArray = new JSONArray();
			JSONObject serviceObject = new JSONObject();

			Iterator<String> ServiceIdKeys = serviceList.keys();

			while (ServiceIdKeys.hasNext()) {

				serviceId = Long.valueOf(ServiceIdKeys.next());
				questionList = serviceList.getJSONObject(serviceId.toString());

				serviceObject.put("serviceId", serviceId);
				if (serviceData.containsKey(reqLanguageId)) {
					List<MasterService> serviceDataList = (List<MasterService>) serviceData.get(reqLanguageId);
					for (int k = 0; k < serviceDataList.size(); k++) {
						if (serviceDataList.get(k).getServiceId().equals(serviceObject.getLong("serviceId"))) {
							serviceObject.put("serviceName", serviceDataList.get(k).getName());
						}
					}

				}
				serviceObject.put("Data",
						getQuestionListData(getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(), questionList, allOptionMap, optionTotalCount, serviceId, serviceId, optionTotalCount_Dep, 0, 0l, reqLanguageId));
				serviceArray.add(serviceObject);

			}
			responseArray.add(serviceArray);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseArray;
	}


	public Boolean containsDependentResponse(List<RegistrationInfo> infoList, String optionMap) {
		for (RegistrationInfo currentInfo : infoList) {

			if (currentInfo.getOptionMap() != null && !currentInfo.getOptionMap().isEmpty() && currentInfo.getResponse() != null && !currentInfo.getResponse().isEmpty() && currentInfo.getResponse().get(0) != null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0))) != null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0))).equalsIgnoreCase(optionMap)) {
				return true;
			}

			if (currentInfo.getDependentQuestionsList() != null && !currentInfo.getDependentQuestionsList().isEmpty()) {
				return containsDependentResponse(currentInfo.getDependentQuestionsList(), optionMap);
			}


		}

		return false;


	}

	@Override
	public GetGraphStatsCountUserWiseResponse getGraphStatsCountUserWise(
			GetGraphStatsCountUserWiseRequest getGraphStatsCountUserWiseRequest, UserDTO userDTO) {
		try {
			GetGraphStatsCountUserWiseResponse response = new GetGraphStatsCountUserWiseResponse();
			List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndIsActiveIsTrueOrderByServiceIdAsc(getGraphStatsCountUserWiseRequest.getCommunityId());
			Map<String, List<Map<String, Integer>>> serviceMonthlyCases = new HashMap<>();
			for (MasterService masterService : masterServiceList) {
				List<CaseSetForService> cases = new ArrayList<>();
				if (null != getGraphStatsCountUserWiseRequest.getTo()) {

					if (getGraphStatsCountUserWiseRequest.getLocationFilters() != null) {
						if (null != getGraphStatsCountUserWiseRequest.getLocationFilters().getDistrict()) {
							cases = caseSetServiceRepository.findByCommunityIdAndServiceIdAndIsActiveIsTrueAndLocationDetails_DistrictInAndCreatedDateBetween(
									getGraphStatsCountUserWiseRequest.getCommunityId(), masterService.getServiceId(), getGraphStatsCountUserWiseRequest.getLocationFilters().getDistrict(), CommonUtils
											.getStartDateForLastGivenMonth(getGraphStatsCountUserWiseRequest.getGivenDays(), getGraphStatsCountUserWiseRequest.getTo()), getGraphStatsCountUserWiseRequest.getTo());
						} else if (null != getGraphStatsCountUserWiseRequest.getLocationFilters().getProvince()) {
							cases = caseSetServiceRepository.findByCommunityIdAndServiceIdAndIsActiveIsTrueAndLocationDetails_ProvinceInAndCreatedDateBetween(
									getGraphStatsCountUserWiseRequest.getCommunityId(), masterService.getServiceId(), getGraphStatsCountUserWiseRequest.getLocationFilters().getProvince(), CommonUtils
											.getStartDateForLastGivenMonth(getGraphStatsCountUserWiseRequest.getGivenDays(), getGraphStatsCountUserWiseRequest.getTo()), getGraphStatsCountUserWiseRequest.getTo());
						} else if (null != getGraphStatsCountUserWiseRequest.getLocationFilters().getCountry()) {
							cases = caseSetServiceRepository.findByCommunityIdAndServiceIdAndIsActiveIsTrueAndLocationDetails_CountryInAndCreatedDateBetween(
									getGraphStatsCountUserWiseRequest.getCommunityId(), masterService.getServiceId(), getGraphStatsCountUserWiseRequest.getLocationFilters().getCountry(), CommonUtils
											.getStartDateForLastGivenMonth(getGraphStatsCountUserWiseRequest.getGivenDays(), getGraphStatsCountUserWiseRequest.getTo()), getGraphStatsCountUserWiseRequest.getTo());
						}

					} else {
						cases = caseSetServiceRepository.findByCommunityIdAndServiceIdAndIsActiveIsTrueAndCreatedDateBetween(
								getGraphStatsCountUserWiseRequest.getCommunityId(), masterService.getServiceId(), CommonUtils
										.getStartDateForLastGivenMonth(getGraphStatsCountUserWiseRequest.getGivenDays(), getGraphStatsCountUserWiseRequest.getTo()), getGraphStatsCountUserWiseRequest.getTo());
					}

				} else {
					if (getGraphStatsCountUserWiseRequest.getLocationFilters() != null) {
						if (null != getGraphStatsCountUserWiseRequest.getLocationFilters().getDistrict()) {
							cases = caseSetServiceRepository
									.findByCommunityIdAndServiceIdAndIsActiveIsTrueAndLocationDetails_DistrictInAndCreatedDateGreaterThanEqual(
											getGraphStatsCountUserWiseRequest.getCommunityId(),
											masterService.getServiceId(),
											getGraphStatsCountUserWiseRequest.getLocationFilters().getDistrict(),
											CommonUtils.getStartDateForLastGivenDays(
													getGraphStatsCountUserWiseRequest.getGivenDays()));
						} else if (null != getGraphStatsCountUserWiseRequest.getLocationFilters().getProvince()) {
							cases = caseSetServiceRepository
									.findByCommunityIdAndServiceIdAndIsActiveIsTrueAndLocationDetails_ProvinceInAndCreatedDateGreaterThanEqual(
											getGraphStatsCountUserWiseRequest.getCommunityId(),
											masterService.getServiceId(),
											getGraphStatsCountUserWiseRequest.getLocationFilters().getProvince(),
											CommonUtils.getStartDateForLastGivenDays(
													getGraphStatsCountUserWiseRequest.getGivenDays()));
						} else if (null != getGraphStatsCountUserWiseRequest.getLocationFilters().getCountry()) {
							cases = caseSetServiceRepository
									.findByCommunityIdAndServiceIdAndIsActiveIsTrueAndLocationDetails_CountryInAndCreatedDateGreaterThanEqual(
											getGraphStatsCountUserWiseRequest.getCommunityId(),
											masterService.getServiceId(),
											getGraphStatsCountUserWiseRequest.getLocationFilters().getCountry(),
											CommonUtils.getStartDateForLastGivenDays(
													getGraphStatsCountUserWiseRequest.getGivenDays()));
						}

					} else {
						cases = caseSetServiceRepository
								.findByCommunityIdAndServiceIdAndIsActiveIsTrueAndCreatedDateGreaterThanEqual(
										getGraphStatsCountUserWiseRequest.getCommunityId(), masterService.getServiceId(),
										CommonUtils.getStartDateForLastGivenDays(
												getGraphStatsCountUserWiseRequest.getGivenDays()));
					}
				}

				Map<String, Integer> monthlyCases = new LinkedHashMap<>();
				List<Map<String, Integer>> monthlyCasesList = new LinkedList<>();
				Set<Long> janCount = new HashSet<>();
				Set<Long> febCount = new HashSet<>();
				Set<Long> marCount = new HashSet<>();
				Set<Long> aprCount = new HashSet<>();
				Set<Long> mayCount = new HashSet<>();
				Set<Long> junCount = new HashSet<>();
				Set<Long> julCount = new HashSet<>();
				Set<Long> augCount = new HashSet<>();
				Set<Long> sepCount = new HashSet<>();
				Set<Long> octCount = new HashSet<>();
				Set<Long> novCount = new HashSet<>();
				Set<Long> decCount = new HashSet<>();
				for (CaseSetForService caseSet : cases) {

					if (caseSet.getCreatedDate().getMonth() == 0) {
						janCount.add(caseSet.getUserId());
					} else if (caseSet.getCreatedDate().getMonth() == 1) {
						febCount.add(caseSet.getUserId());
					} else if (caseSet.getCreatedDate().getMonth() == 2) {
						marCount.add(caseSet.getUserId());
					} else if (caseSet.getCreatedDate().getMonth() == 3) {
						aprCount.add(caseSet.getUserId());
					} else if (caseSet.getCreatedDate().getMonth() == 4) {
						mayCount.add(caseSet.getUserId());
					} else if (caseSet.getCreatedDate().getMonth() == 5) {
						junCount.add(caseSet.getUserId());
					} else if (caseSet.getCreatedDate().getMonth() == 6) {
						julCount.add(caseSet.getUserId());
					} else if (caseSet.getCreatedDate().getMonth() == 7) {
						augCount.add(caseSet.getUserId());
					} else if (caseSet.getCreatedDate().getMonth() == 8) {
						sepCount.add(caseSet.getUserId());
					} else if (caseSet.getCreatedDate().getMonth() == 9) {
						octCount.add(caseSet.getUserId());
					} else if (caseSet.getCreatedDate().getMonth() == 10) {
						novCount.add(caseSet.getUserId());
					} else {
						decCount.add(caseSet.getUserId());
					}
				}
				monthlyCases.put("Jan", janCount.size());
				monthlyCases.put("Feb", febCount.size());
				monthlyCases.put("Mar", marCount.size());
				monthlyCases.put("Apr", aprCount.size());
				monthlyCases.put("May", mayCount.size());
				monthlyCases.put("Jun", junCount.size());
				monthlyCases.put("Jul", julCount.size());
				monthlyCases.put("Aug", augCount.size());
				monthlyCases.put("Sept", sepCount.size());
				monthlyCases.put("Oct", octCount.size());
				monthlyCases.put("Nov", novCount.size());
				monthlyCases.put("Dec", decCount.size());

				if (getGraphStatsCountUserWiseRequest.getTop3()) {
					monthlyCases.put("total", janCount.size() + febCount.size() + marCount.size() +
							marCount.size() + aprCount.size() + mayCount.size() +
							junCount.size() + julCount.size() + augCount.size() +
							sepCount.size() + octCount.size() + novCount.size() + decCount.size());
				}
				monthlyCasesList.add(monthlyCases);
				serviceMonthlyCases.put(masterService.getServiceId() + "_" + masterService.getLanguageId() + "_" + masterService.getName(), monthlyCasesList);
			}
			response.setCount(serviceMonthlyCases);
			return response;


		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	public JSONObject getDependentQuestionListData(JSONObject questionList, JSONObject allOptionMap, JSONObject optionTotalCount, Long parentId, Long serviceId, JSONObject optionTotalCount_Dep, Integer depFlag, Long deptParentId, JSONObject deptOptionMap) {
		JSONObject deptQuestionObject = new JSONObject();
		Iterator<String> QuestionIdKeys = questionList.keys();
		JSONArray questionArray = new JSONArray();


		while (QuestionIdKeys.hasNext()) {
			Long questionId = Long.valueOf(QuestionIdKeys.next());
			JSONObject questionData = questionList.getJSONObject(questionId.toString());

			JSONObject questionResopnse = new JSONObject();

			JSONObject optionMap = allOptionMap.getJSONObject(questionId.toString());

			Iterator<String> OptionIdKeys = optionMap.keys();

			while (OptionIdKeys.hasNext()) {

				String optionId = OptionIdKeys.next().toString();
				int value = 0;
				if (optionTotalCount.containsKey(serviceId.toString() + "_" + questionId.toString() + "_" + optionId.toString())) {
					value = Integer.parseInt(optionTotalCount.getString(serviceId.toString() + "_" + questionId.toString() + "_" + optionId.toString()));
				}

				if (depFlag > 0) {
					if (optionTotalCount_Dep.containsKey(deptParentId + "_" + questionData.getLong("subQuestionId") + "_" + depFlag + "_" + optionId)) {

						optionTotalCount_Dep.put(deptParentId + "_" + questionData.getLong("subQuestionId") + "_" + depFlag + "_" + optionId, optionTotalCount_Dep.getInt(deptParentId + "_" + questionData.getLong("subQuestionId") + "_" + depFlag + "_" + optionId) + value);
					} else {
						optionTotalCount_Dep.put(deptParentId + "_" + questionData.getLong("subQuestionId") + "_" + depFlag + "_" + optionId, value);
					}
					deptOptionMap.put(deptParentId + "_" + questionData.getLong("subQuestionId") + "_" + depFlag + "_" + optionMap.get(optionId), deptParentId + "_" + questionData.getLong("subQuestionId") + "_" + depFlag + "_" + optionId);
				}

				questionResopnse.put(optionMap.get(optionId), value);
			}

			questionData.put("optionMap", questionResopnse);

			if (questionData.containsKey("dependentQuestionResponse") && questionData.getJSONObject("dependentQuestionResponse") != null) {
				JSONObject depQue = questionData.getJSONObject("dependentQuestionResponse");

				JSONObject respData = getDependentQuestionListData(depQue, allOptionMap, optionTotalCount, questionId, serviceId, optionTotalCount_Dep, depFlag + 1, deptParentId, deptOptionMap);
				JSONArray getQuestionDependentData = respData.getJSONArray("questionArray");
				optionTotalCount_Dep = respData.getJSONObject("optionTotalCount_Dep");
				deptOptionMap = respData.getJSONObject("deptOptionMap");
				questionData.put("dependentQuestionResponse", getQuestionDependentData);

			}

			questionArray.add(questionData);
		}

		deptQuestionObject.put("optionTotalCount_Dep", optionTotalCount_Dep);
		deptQuestionObject.put("questionArray", questionArray);
		deptQuestionObject.put("deptOptionMap", deptOptionMap);
		return deptQuestionObject;
	}

	public JSONArray sortDependentQuestionListData(JSONArray depQuestionObject, JSONObject optionTotalCount_Dep, Long reqLanguageId, Long parent_id, Integer flag, JSONObject deptOptionMap) {

		JSONArray response = new JSONArray();

		for (int i = 0; i < depQuestionObject.size(); i++) {
			JSONObject questionData = depQuestionObject.getJSONObject(i);
			Long languagId = Long.valueOf(String.valueOf(questionData.get("languageId")));

			if (languagId.equals(reqLanguageId)) {
				JSONObject optionMap = questionData.getJSONObject("optionMap");
				JSONObject newOptionMap = new JSONObject();
				Iterator<String> OptionIdKeys = optionMap.keys();

				while (OptionIdKeys.hasNext()) {
					String optionId = OptionIdKeys.next().toString();
					int value = 0;
					String getkey = deptOptionMap.getString(parent_id + "_" + questionData.getLong("subQuestionId") + "_" + flag + "_" + optionId);
					if (optionTotalCount_Dep.containsKey(getkey)) {
						value = Integer.parseInt(optionTotalCount_Dep.getString(getkey));
					}
					newOptionMap.put(optionId, value);
				}
				questionData.put("optionMap", newOptionMap);
				if (questionData.has("dependentQuestionResponse")) {
					JSONArray dependentQuestionResponse = questionData.getJSONArray("dependentQuestionResponse");
					if (dependentQuestionResponse.size() > 0) {
						JSONArray dependentQuestionResponse_new = sortDependentQuestionListData(dependentQuestionResponse, optionTotalCount_Dep, reqLanguageId, parent_id, flag + 1, deptOptionMap);
						questionData.put("dependentQuestionResponse", dependentQuestionResponse_new);
					}
				}
				response.add(questionData);
			}
		}

		return response;
	}

	@Override
	public Integer getServiceAnalysisDataSize(
			GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest getServiceAnalysisByCommunityIdWithGlobalFiltersRequest,
			UserDTO userDTO) {
		Integer size = 0;
		try {

			List<CaseSetForService> caseList = new ArrayList<CaseSetForService>();
			if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters() != null && getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null)
			{
				Query q3 = new Query();
				q3.addCriteria(Criteria.where("communityId").is(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId())
								.and("isActive").is(true)
								.and("createdDate").gte(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom()).lte(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo()))
						.with(Sort.by(Sort.Direction.DESC, "_id"));

				Long size1 = mongoTemplate.count(q3, CaseSetForService.class);
				size = size1.intValue();


			} else {
				Query q4 = new Query();
				q4.addCriteria(Criteria.where("communityId").is(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId())
						.and("isActive").is(true));
				Long size2 = mongoTemplate.count(q4, CaseSetForService.class);
				size = size2.intValue();


			}

			if (getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters() != null && ObjectUtils.isEmpty(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters())) {
				caseList = getCaseListAfterGlobalFilters(caseList, getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters(), getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
				size = caseList.size();
			}
			return size;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}


	private GetCaseListForInboxResponse loadAllData(List<CaseSetForService> caseSetList,
													GetCaseListForServiceRequest getCaseListForServiceRequest, Map<Long, String> serviceNameMapping) {
		GetCaseListForInboxResponse getCaseListForInboxResponse = new GetCaseListForInboxResponse();
		Map<String, List<CaseListDetailsForService>> caseStatusMap = new HashMap<String, List<CaseListDetailsForService>>();
		List<CaseListDetailsForService> caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();
		Map<Long, Map<String, List<CaseListDetailsForService>>> serviceCaseMap = new HashMap<Long, Map<String, List<CaseListDetailsForService>>>();


		for (CaseSetForService caseSet : caseSetList) {

			if (serviceCaseMap.containsKey(caseSet.getServiceId()))
				caseStatusMap = serviceCaseMap.get(caseSet.getServiceId());
			else
				caseStatusMap = new HashMap<String, List<CaseListDetailsForService>>();

			if (caseStatusMap.containsKey(caseSet.getCaseStatus().getStatus()))

				caseListDetailsForServiceList = caseStatusMap.get(caseSet.getCaseStatus().getStatus());
			else
				caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();

			CaseListDetailsForService caseListDetailsForService = new CaseListDetailsForService();
			caseListDetailsForService.setCaseId(caseSet.getId());
			caseListDetailsForService.setCreatedDate(caseSet.getCaseStatus().getCreatedDate());
			caseListDetailsForService.setUserId(caseSet.getUserId());
			caseListDetailsForService.setServiceId(caseSet.getServiceId());
			caseListDetailsForService.setCaseResponderEmail((null != caseSet.getCaseStatus() && null != caseSet.getCaseStatus().getCaseResponderEmail()) ?
					caseSet.getCaseStatus().getCaseResponderEmail() : null);
			caseListDetailsForService.setServiceName(serviceNameMapping.get(caseSet.getServiceId()));
			User user = userRepository.findByIdAndCommunityId(caseSet.getUserId(), caseSet.getCommunityId());
			UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByCommunityIdAndUserId(caseSet.getCommunityId(), caseSet.getUserId());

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
			caseListDetailsForService.setIsRead(Objects.nonNull(caseSet.getIsRead()) ? caseSet.getIsRead() : Boolean.FALSE);
			caseListDetailsForService.setRegistrationInfoList((userRegistrationInfo != null && userRegistrationInfo.getRegistrationInfoList() != null) ? userRegistrationInfo.getRegistrationInfoList() : null);

			caseListDetailsForServiceList.add(caseListDetailsForService);
			caseStatusMap.put(caseSet.getCaseStatus().getStatus(), caseListDetailsForServiceList);

			serviceCaseMap.put(caseSet.getServiceId(), caseStatusMap);
		}

		// keeping default service name
		Map<String, Map<String, List<CaseListDetailsForService>>> responseCaseMap = new HashMap<String, Map<String, List<CaseListDetailsForService>>>();

		for (Entry<Long, Map<String, List<CaseListDetailsForService>>> serviceMap : serviceCaseMap.entrySet()) {
			if (serviceNameMapping.containsKey(serviceMap.getKey()))
				responseCaseMap.put(serviceNameMapping.get(serviceMap.getKey()), serviceMap.getValue());
		}

		getCaseListForInboxResponse.setServiceCaseList(responseCaseMap);


		return getCaseListForInboxResponse;

	}


	private GetCaseListForInboxResponse loadSpecificData(List<CaseSetForService> caseSetList,
														 GetCaseListForServiceRequest getCaseListForServiceRequest, List<CaseSetForService> caseSetListForCount, List<CaseSetForService> tempListForCount, Map<Long, String> serviceNameMapping) {
		GetCaseListForInboxResponse getCaseListForInboxResponse = new GetCaseListForInboxResponse();

		Map<String, List<CaseListDetailsForService>> caseStatusMap = new HashMap<String, List<CaseListDetailsForService>>();
		List<CaseListDetailsForService> caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();
		Map<Long, Map<String, List<CaseListDetailsForService>>> serviceCaseMap = new HashMap<Long, Map<String, List<CaseListDetailsForService>>>();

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

		Map<Long, String> serviceNameMappingForsepcific = new HashMap<Long, String>();

		List<Long> serviceIdsList = new ArrayList<>();

		for (MasterService masterService : masterServiceList) {
			serviceNameMappingForsepcific.put(masterService.getServiceId(), masterService.getName());
			serviceIdsList.add(masterService.getServiceId());
		}

		for (CaseSetForService caseSet : caseSetList) {

			if (serviceIdsList.contains(caseSet.getServiceId())) {

				if (serviceCaseMap.containsKey(caseSet.getServiceId()))
					caseStatusMap = serviceCaseMap.get(caseSet.getServiceId());
				else
					caseStatusMap = new HashMap<String, List<CaseListDetailsForService>>();

				if (caseStatusMap.containsKey(caseSet.getCaseStatus().getStatus()))

					caseListDetailsForServiceList = caseStatusMap.get(caseSet.getCaseStatus().getStatus());
				else
					caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();


				if (getCaseListForServiceRequest.getCaseStatus() != null) {
					CaseListDetailsForService caseListDetailsForService = new CaseListDetailsForService();
					caseListDetailsForService.setCaseId(caseSet.getId());
					caseListDetailsForService.setCreatedDate(caseSet.getCaseStatus().getCreatedDate());
					caseListDetailsForService.setUserId(caseSet.getUserId());
					caseListDetailsForService.setServiceId(caseSet.getServiceId());
					caseListDetailsForService.setCaseResponderEmail(null != caseSet.getCaseStatus().getCaseResponderEmail() ?
							caseSet.getCaseStatus().getCaseResponderEmail() : null);
					caseListDetailsForService.setServiceName(serviceNameMapping.get(caseSet.getServiceId()));
					User user = userRepository.findByIdAndCommunityId(caseSet.getUserId(), caseSet.getCommunityId());
					UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByCommunityIdAndUserId(caseSet.getCommunityId(), caseSet.getUserId());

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
					caseListDetailsForService.setIsRead(Objects.nonNull(caseSet.getIsRead()) ? caseSet.getIsRead() : Boolean.FALSE);
					caseListDetailsForService.setRegistrationInfoList((userRegistrationInfo != null && userRegistrationInfo.getRegistrationInfoList() != null) ? userRegistrationInfo.getRegistrationInfoList() : null);

					caseListDetailsForServiceList.add(caseListDetailsForService);
				} else {
					caseListDetailsForServiceList.add(new CaseListDetailsForService());
				}

				caseStatusMap.put(caseSet.getCaseStatus().getStatus(), caseListDetailsForServiceList);

				serviceCaseMap.put(caseSet.getServiceId(), caseStatusMap);
			}

		}

		// keeping default service name
		Map<String, Map<String, List<CaseListDetailsForService>>> responseCaseMap = new HashMap<String, Map<String, List<CaseListDetailsForService>>>();

		for (Entry<Long, Map<String, List<CaseListDetailsForService>>> serviceMap : serviceCaseMap.entrySet()) {
			if (serviceNameMapping.containsKey(serviceMap.getKey()))
				responseCaseMap.put(serviceNameMapping.get(serviceMap.getKey()), serviceMap.getValue());
		}


		if (!getCaseListForServiceRequest.getLoadAllData() && getCaseListForServiceRequest.getCaseStatusList() != null && getCaseListForServiceRequest.getCaseStatusList().size() > 0) {
			Map<String, Integer> caseStatusCount = new HashMap<>();
			List<String> masterCaseStatusList = getCaseListForServiceRequest.getCaseStatusList();
			for (String caseStatus : masterCaseStatusList) {
				if (getCaseListForServiceRequest.getCommunityService())
					caseStatusCount.put(caseStatus, caseSetServiceRepository.findByCommunityIdAndCaseStatus_StatusAndCommunityServiceTrueAndIsActiveTrueOrderById(getCaseListForServiceRequest.getCommunityId(), caseStatus).size());
				else {
					caseStatusCount.put(caseStatus, findCaseStatusCount(tempListForCount, caseStatus));
				}
			}
			getCaseListForInboxResponse.setCaseStatusCount(caseStatusCount);
		}
		getCaseListForInboxResponse.setServiceCaseList(responseCaseMap);


		return getCaseListForInboxResponse;
	}

	public static <T> Predicate<T> distinctByKey(Function<? super T, Object> keyExtractor) {
		Map<Object, Boolean> map = new ConcurrentHashMap<>();
		return t -> map.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
	}

	@Override
	public void removeDataFromCache() {
		logger.error("cache evict for getCasesInfoByUserRegistration api call");
		logger.error("cache evict for getCasesInfoByUserRegistrationWithGlobalFilters api call");
		logger.error("cache evict for getServiceAnalysisByCommunityId api call");
		logger.error("cache evict for getServiceAnalysisByCommunityIdWithGlobalFilters api call");
		logger.error("cache evict for getDashboardChartInfoForServiceUsingCommunityId api call");
		logger.error("cache evict for getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFilters api call");
	}

	@Override
	public String migrateUserServiceDataForOverViewProgramDashboardData(
			MigrateUserServiceDataForOverViewProgramDashboardDataRequest migrateUserServiceDataForOverViewProgramDashboardDataRequest,
			UserDTO userDTO) {
		try {
			List<ServiceDependentQuestion> serviceDependentQuestionDataList = new ArrayList<>();
			List<ServiceQuestion> serviceQuestionList = new ArrayList<>();
			List<ServiceData> serviceDataList = new ArrayList<>();
			ServiceDependentQuestion serviceDependentQuestion = new ServiceDependentQuestion();
			ServiceQuestion serviceQuestion = new ServiceQuestion();
			ServiceData serviceData = new ServiceData();
			if (migrateUserServiceDataForOverViewProgramDashboardDataRequest.getCommunityId() != null
					&& migrateUserServiceDataForOverViewProgramDashboardDataRequest
					.getOverViewProgramDashboardData() != null) {

				for (int j = 0; j < migrateUserServiceDataForOverViewProgramDashboardDataRequest.getOverViewProgramDashboardData().getCaseServiceDetailsList().size(); j++) {
					JSONObject serviceDataObject = migrateUserServiceDataForOverViewProgramDashboardDataRequest.getOverViewProgramDashboardData().getCaseServiceDetailsList().getJSONObject(j);
					serviceQuestionList = new ArrayList<>();
					if (serviceDataObject.containsKey("serviceQuestionList")) {
						JSONArray parentQuestionData = serviceDataObject.getJSONArray("serviceQuestionList");
						for (int m = 0; m < parentQuestionData.size(); m++) {
							serviceQuestion = new ServiceQuestion();
							serviceDependentQuestionDataList = new ArrayList<>();
							if (parentQuestionData.getJSONObject(m).containsKey("serviceDependentQuestionList")) {
								JSONArray childQuestionData = parentQuestionData.getJSONObject(m)
										.getJSONArray("serviceDependentQuestionList");
								for (int k = 0; k < childQuestionData.size(); k++) {
									serviceDependentQuestion = new ServiceDependentQuestion();
									JSONObject childQuestionDataObject = childQuestionData.getJSONObject(k);
									serviceDependentQuestion.setId(Long.valueOf(childQuestionDataObject.getLong("id")));
									serviceDependentQuestion
											.setName(String.valueOf(childQuestionDataObject.getString("name")));
									serviceDependentQuestion
											.setCount(Integer.valueOf(childQuestionDataObject.getString("count")));
									serviceDependentQuestionDataList.add(serviceDependentQuestion);
								}
							}
							serviceQuestion.setId(Long.valueOf(parentQuestionData.getJSONObject(m).getLong("id")));
							serviceQuestion
									.setName(String.valueOf(parentQuestionData.getJSONObject(m).getString("name")));
							serviceQuestion
									.setCount(Integer.valueOf(parentQuestionData.getJSONObject(m).getString("count")));
							serviceQuestion.setServiceDependentQuestionList(serviceDependentQuestionDataList);
							serviceQuestionList.add(serviceQuestion);
						}
					}
					serviceData = new ServiceData();
					serviceData.setId(Long.valueOf(serviceDataObject.getLong("id")));
					serviceData.setServiceName(String.valueOf(serviceDataObject.getString("serviceName")));
					serviceData.setCount(Integer.valueOf(serviceDataObject.getString("count")));
					serviceData.setServiceQuestionDataList(serviceQuestionList);
					serviceDataList.add(serviceData);
				}

				if (migrateUserServiceDataForOverViewProgramDashboardDataRequest.getId() != null) {
					OverviewProgramDashboardData overviewProgramDashboardData = new OverviewProgramDashboardData(migrateUserServiceDataForOverViewProgramDashboardDataRequest.getId(),
							migrateUserServiceDataForOverViewProgramDashboardDataRequest.getCommunityId(),
							migrateUserServiceDataForOverViewProgramDashboardDataRequest.getOverViewProgramDashboardData().getUserRegistrationQuestions(), serviceDataList);
					overviewProgramDashboardDataRepository.save(overviewProgramDashboardData);
				} else {
					OverviewProgramDashboardData overviewProgramDashboardData = new OverviewProgramDashboardData(SequenceGenerator.generateSequence(OverviewProgramDashboardData.SEQUENCE_NAME),
							migrateUserServiceDataForOverViewProgramDashboardDataRequest.getCommunityId(),
							migrateUserServiceDataForOverViewProgramDashboardDataRequest.getOverViewProgramDashboardData().getUserRegistrationQuestions(), serviceDataList);
					overviewProgramDashboardDataRepository.save(overviewProgramDashboardData);
				}
				return "Data Added.";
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
	public String migrateUserServiceDataToOverViewProgramDashboardData(
			MigrateUserServiceDataToOverViewProgramDashboardDataRequest migrateUserServiceDataToOverViewProgramDashboardDataRequest,
			UserDTO userDTO) {
		try {
			List<RegistrationQuestions> registrationQuestionsList = registrationQuestionsRepository.findByCommunityIdAndIsActiveIsTrueOrderByQuestionId(
					migrateUserServiceDataToOverViewProgramDashboardDataRequest.getCommunityId());
			List<RegistrationInfoFilter> userRegistrationInfoList = new ArrayList<>();
			GlobalFilters globalFilters = new GlobalFilters();
			List<ServiceDependentQuestion> serviceDependentQuestionDataList = new ArrayList<>();
			List<ServiceQuestion> serviceQuestionList = new ArrayList<>();
			List<ServiceData> serviceDataList = new ArrayList<>();
			ServiceDependentQuestion serviceDependentQuestion = new ServiceDependentQuestion();
			ServiceQuestion serviceQuestion = new ServiceQuestion();
			ServiceData serviceData = new ServiceData();
			for (RegistrationQuestions registrationQuestion : registrationQuestionsList) {
				if (MapUtils.isNotEmpty(registrationQuestion.getOptionMap())) {
					for (Entry<Integer, String> entry : registrationQuestion.getOptionMap().entrySet()) {
						serviceDataList = new ArrayList<>();
						GetCasesInfoByUserRegistrationWithGlobalFiltersRequest getCasesInfoByUserRegistrationWithGlobalFiltersRequest = new GetCasesInfoByUserRegistrationWithGlobalFiltersRequest();
						getCasesInfoByUserRegistrationWithGlobalFiltersRequest.setCommunityId(
								migrateUserServiceDataToOverViewProgramDashboardDataRequest.getCommunityId());
						userRegistrationInfoList = new ArrayList<>();
						RegistrationInfoFilter registrationInfoFilter = new RegistrationInfoFilter();
						registrationInfoFilter.setOption(entry.getValue());
						registrationInfoFilter.setQuestionId(Integer.valueOf(String.valueOf(registrationQuestion.getQuestionId())));
						userRegistrationInfoList.add(registrationInfoFilter);
						globalFilters.setRegistrationInfoFilter(userRegistrationInfoList);
						getCasesInfoByUserRegistrationWithGlobalFiltersRequest.setGlobalFilters(globalFilters);
						getCasesInfoByUserRegistrationWithGlobalFiltersRequest.setLanguageId(registrationQuestion.getLanguageId());
						try {
							GetCasesInfoByUserRegistrationResponse getCasesInfoByUserRegistrationResponse = getCasesInfoByUserRegistrationWithGlobalFilters(
									getCasesInfoByUserRegistrationWithGlobalFiltersRequest, new UserDTO());

							UserRegistrationQuestions userRegistrationQuestions = new UserRegistrationQuestions();
							userRegistrationQuestions.setQuestionId(registrationQuestion.getQuestionId());
							userRegistrationQuestions.setOptionNameLanguageWise(entry.getValue());
							userRegistrationQuestions.setQuestionOptionName(String.valueOf(entry.getKey()));
							List<CaseServiceDetails> casesServiceData = getCasesInfoByUserRegistrationResponse.getCaseServiceDetailsList();
							ObjectMapper mapper = new ObjectMapper();
							String casesServiceString = mapper.writeValueAsString(casesServiceData);
							org.codehaus.jettison.json.JSONArray jsonArray = new org.codehaus.jettison.json.JSONArray(
									casesServiceString);
							for (int j = 0; j < jsonArray.length(); j++) {
								org.codehaus.jettison.json.JSONObject serviceDataObject = jsonArray.getJSONObject(j);
								serviceQuestionList = new ArrayList<>();
								if (serviceDataObject.has("serviceQuestionList")) {
									org.codehaus.jettison.json.JSONArray parentQuestionData = serviceDataObject.getJSONArray("serviceQuestionList");
									for (int m = 0; m < parentQuestionData.length(); m++) {
										serviceQuestion = new ServiceQuestion();
										serviceDependentQuestionDataList = new ArrayList<>();
										if (parentQuestionData.getJSONObject(m).has("serviceDependentQuestionList")) {
											org.codehaus.jettison.json.JSONArray childQuestionData = parentQuestionData.getJSONObject(m)
													.getJSONArray("serviceDependentQuestionList");
											for (int k = 0; k < childQuestionData.length(); k++) {
												serviceDependentQuestion = new ServiceDependentQuestion();
												org.codehaus.jettison.json.JSONObject childQuestionDataObject = childQuestionData.getJSONObject(k);
												serviceDependentQuestion.setId(Long.valueOf(childQuestionDataObject.getLong("id")));
												serviceDependentQuestion
														.setName(String.valueOf(childQuestionDataObject.getString("name")));
												serviceDependentQuestion
														.setCount(Integer.valueOf(childQuestionDataObject.getString("count")));
												serviceDependentQuestionDataList.add(serviceDependentQuestion);
											}
										}
										serviceQuestion.setId(Long.valueOf(parentQuestionData.getJSONObject(m).getLong("id")));
										serviceQuestion
												.setName(String.valueOf(parentQuestionData.getJSONObject(m).getString("name")));
										serviceQuestion
												.setCount(Integer.valueOf(parentQuestionData.getJSONObject(m).getString("count")));
										serviceQuestion.setServiceDependentQuestionList(serviceDependentQuestionDataList);
										serviceQuestionList.add(serviceQuestion);
									}
								}
								serviceData = new ServiceData();
								serviceData.setId(Long.valueOf(serviceDataObject.getLong("id")));
								serviceData.setServiceName(String.valueOf(serviceDataObject.getString("serviceName")));
								serviceData.setCount(Integer.valueOf(serviceDataObject.getString("count")));
								serviceData.setServiceQuestionDataList(serviceQuestionList);
								serviceDataList.add(serviceData);
							}

							OverviewProgramDashboardData overviewProgramDashboardData = new OverviewProgramDashboardData(SequenceGenerator.generateSequence(OverviewProgramDashboardData.SEQUENCE_NAME),
									migrateUserServiceDataToOverViewProgramDashboardDataRequest.getCommunityId(),
									userRegistrationQuestions, serviceDataList);
							overviewProgramDashboardDataRepository.save(overviewProgramDashboardData);

						} catch (Exception e) {

							UserRegistrationQuestions userRegistrationQuestions = new UserRegistrationQuestions();
							userRegistrationQuestions.setQuestionId(registrationQuestion.getQuestionId());
							userRegistrationQuestions.setOptionNameLanguageWise(entry.getValue());
							userRegistrationQuestions.setQuestionOptionName(String.valueOf(entry.getKey()));
							OverviewProgramDashboardData overviewProgramDashboardDataOptional = overviewProgramDashboardDataRepository.
									findByCommunityId(migrateUserServiceDataToOverViewProgramDashboardDataRequest.getCommunityId()).get(0);

							List<ServiceData> casesServiceData = overviewProgramDashboardDataOptional.getServiceDataList();
							ObjectMapper mapper = new ObjectMapper();
							String casesServiceString = mapper.writeValueAsString(casesServiceData);
							org.codehaus.jettison.json.JSONArray jsonArray = new org.codehaus.jettison.json.JSONArray(
									casesServiceString);
							for (int j = 0; j < jsonArray.length(); j++) {
								org.codehaus.jettison.json.JSONObject serviceDataObject = jsonArray.getJSONObject(j);
								serviceQuestionList = new ArrayList<>();
								if (serviceDataObject.has("serviceQuestionDataList")) {
									org.codehaus.jettison.json.JSONArray parentQuestionData = serviceDataObject.getJSONArray("serviceQuestionDataList");
									for (int m = 0; m < parentQuestionData.length(); m++) {
										serviceQuestion = new ServiceQuestion();
										serviceDependentQuestionDataList = new ArrayList<>();
										if (parentQuestionData.getJSONObject(m).has("serviceDependentQuestionList")) {
											org.codehaus.jettison.json.JSONArray childQuestionData = parentQuestionData.getJSONObject(m)
													.getJSONArray("serviceDependentQuestionList");
											for (int k = 0; k < childQuestionData.length(); k++) {
												serviceDependentQuestion = new ServiceDependentQuestion();
												org.codehaus.jettison.json.JSONObject childQuestionDataObject = childQuestionData.getJSONObject(k);
												serviceDependentQuestion.setId(Long.valueOf(childQuestionDataObject.getLong("id")));
												serviceDependentQuestion
														.setName(String.valueOf(childQuestionDataObject.getString("name")));
												serviceDependentQuestion
														.setCount(0);
												serviceDependentQuestionDataList.add(serviceDependentQuestion);
											}
										}
										serviceQuestion.setId(Long.valueOf(parentQuestionData.getJSONObject(m).getLong("id")));
										serviceQuestion
												.setName(String.valueOf(parentQuestionData.getJSONObject(m).getString("name")));
										serviceQuestion
												.setCount(0);
										serviceQuestion.setServiceDependentQuestionList(serviceDependentQuestionDataList);
										serviceQuestionList.add(serviceQuestion);
									}
								}
								serviceData = new ServiceData();
								serviceData.setId(Long.valueOf(serviceDataObject.getLong("id")));
								serviceData.setServiceName(String.valueOf(serviceDataObject.getString("serviceName")));
								serviceData.setCount(0);
								serviceData.setServiceQuestionDataList(serviceQuestionList);
								serviceDataList.add(serviceData);
							}

							OverviewProgramDashboardData overviewProgramDashboardData = new OverviewProgramDashboardData(SequenceGenerator.generateSequence(OverviewProgramDashboardData.SEQUENCE_NAME),
									migrateUserServiceDataToOverViewProgramDashboardDataRequest.getCommunityId(),
									userRegistrationQuestions, serviceDataList);
							overviewProgramDashboardDataRepository.save(overviewProgramDashboardData);
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "Data Added";
	}


	@Override
	public GetServiceDataByUserRegistrationQuestionResponse getServiceDataByUserRegistrationQuestion(
			GetServiceDataByUserRegistrationQuestionRequest getServiceDataByUserRegistrationQuestionRequest,
			UserDTO userDTO) {
		GetServiceDataByUserRegistrationQuestionResponse getServiceDataByUserRegistrationQuestionResponse = new GetServiceDataByUserRegistrationQuestionResponse();
		OverviewProgramDashboardDataResponse overviewProgramDashboardDataResponse = new OverviewProgramDashboardDataResponse();
		try {
			if (getServiceDataByUserRegistrationQuestionRequest.getCommunityId() != null) {
				if (Objects.isNull(getServiceDataByUserRegistrationQuestionRequest.getUserRegistrationQuestionId()) &&
						Objects.isNull(getServiceDataByUserRegistrationQuestionRequest.getUserRegistrationQuestionIdResponse())) {
					List<OverviewProgramDashboardData> overviewProgramDashboardDataList = overviewProgramDashboardDataRepository.findByCommunityId(
							getServiceDataByUserRegistrationQuestionRequest.getCommunityId());
					if (overviewProgramDashboardDataList != null && overviewProgramDashboardDataList.size() > 0)
						overviewProgramDashboardDataResponse.setOverviewProgramDashboardData(overviewProgramDashboardDataList);
				} else if (getServiceDataByUserRegistrationQuestionRequest.getCommunityId() != null && Objects.nonNull(getServiceDataByUserRegistrationQuestionRequest.getUserRegistrationQuestionId()) &&
						Objects.isNull(getServiceDataByUserRegistrationQuestionRequest.getUserRegistrationQuestionIdResponse())) {
					List<OverviewProgramDashboardData> overviewProgramDashboardDataList = overviewProgramDashboardDataRepository.findByCommunityIdAndUserRegistrationQuestions_QuestionId(
							getServiceDataByUserRegistrationQuestionRequest.getCommunityId(), getServiceDataByUserRegistrationQuestionRequest.getUserRegistrationQuestionId());
					if (overviewProgramDashboardDataList != null && overviewProgramDashboardDataList.size() > 0)
						overviewProgramDashboardDataResponse.setOverviewProgramDashboardData(overviewProgramDashboardDataList);
				} else {
					List<OverviewProgramDashboardData> overviewProgramDashboardDataList = overviewProgramDashboardDataRepository.findByCommunityIdAndUserRegistrationQuestions_QuestionIdAndUserRegistrationQuestions_QuestionOptionName(
							getServiceDataByUserRegistrationQuestionRequest.getCommunityId(), getServiceDataByUserRegistrationQuestionRequest.getUserRegistrationQuestionId(), getServiceDataByUserRegistrationQuestionRequest.getUserRegistrationQuestionIdResponse());
					if (overviewProgramDashboardDataList != null && overviewProgramDashboardDataList.size() > 0)
						overviewProgramDashboardDataResponse.setOverviewProgramDashboardData(overviewProgramDashboardDataList);
				}
				getServiceDataByUserRegistrationQuestionResponse.setOverviewProgramDashboardDataList(overviewProgramDashboardDataResponse);

				return getServiceDataByUserRegistrationQuestionResponse;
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
	public String removeServiceCache() {
		logger.error("cache evict for getCasesInfoByUserRegistration api call");
		logger.error("cache evict for getCasesInfoByUserRegistrationWithGlobalFilters api call");
		logger.error("cache evict for getServiceAnalysisByCommunityId api call");
		logger.error("cache evict for getServiceAnalysisByCommunityIdWithGlobalFilters api call");
		logger.error("cache evict for getDashboardChartInfoForServiceUsingCommunityId api call");
		logger.error("cache evict for getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFilters api call");
		return "Service Cache Removal Done";
	}


	@Override
	public String dumpServiceIndicatorDataUsingCommunityId(
			DumpServiceIndicatorDataUsingCommunityIdRequest dumpServiceIndicatorDataUsingCommunityIdRequest,
			UserDTO userDTO) {
		try {
			List<ServiceIndicatorData> serviceIndicatorDataList = new ArrayList<>();
			List<ServiceIndicatorQuestionData> serviceIndicatorQuestionDataList = new ArrayList<>();
			Set<Long> serviceIds = new HashSet<>();
			Set<Long> apiResponseServiceIds = new HashSet<>();

			if (dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId() != null
					&& dumpServiceIndicatorDataUsingCommunityIdRequest.getLanguageId() != null) {
				if (serviceIndicatorDataRepository.existsByCommunityIdAndLanguageId(dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId(), dumpServiceIndicatorDataUsingCommunityIdRequest.getLanguageId())) {
					serviceIndicatorDataRepository.deleteByCommunityIdAndLanguageId(dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId(), dumpServiceIndicatorDataUsingCommunityIdRequest.getLanguageId());
				}
				GetDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest = new GetDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest();
				getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.setCommunityId(dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId());
				getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest.setLanguageId(dumpServiceIndicatorDataUsingCommunityIdRequest.getLanguageId());
				JSONArray serviceIndicatorDataArray = getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFilters(
						getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest, userDTO);
				List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByServiceIdAsc(dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId(),
						dumpServiceIndicatorDataUsingCommunityIdRequest.getLanguageId());
				for (MasterService masterService : masterServiceList) {
					serviceIds.add(masterService.getServiceId());
				}
				for (int i = 0; i < serviceIndicatorDataArray.size(); i++) {
					JSONArray serviceIdDataArray = serviceIndicatorDataArray.getJSONArray(i);
					for (int o = 0; o < serviceIdDataArray.size(); o++) {
						JSONObject serviceDataObj = serviceIdDataArray.getJSONObject(o);
						apiResponseServiceIds.add(Long.valueOf(String.valueOf(serviceDataObj.get("serviceId"))));
					}
				}
				Set<Long> commonServiceIds = new HashSet<>(serviceIds);
				commonServiceIds.retainAll(apiResponseServiceIds);
				List<Long> commonServiceIdsList = new ArrayList<>(commonServiceIds);
				Set<Long> removeServiceIds = new HashSet<>(serviceIds);
				removeServiceIds.removeAll(apiResponseServiceIds);
				List<Long> removeServiceIdsList = new ArrayList<>(removeServiceIds);

				for (int i = 0; i < serviceIndicatorDataArray.size(); i++) {
					JSONArray dataArray = serviceIndicatorDataArray.getJSONArray(i);
					for (int j = 0; j < dataArray.size(); j++) {
						ServiceIndicatorData serviceIndicatorData = new ServiceIndicatorData();
						serviceIndicatorQuestionDataList = new ArrayList<>();
						JSONObject serviceDataObj = dataArray.getJSONObject(j);
						if (commonServiceIdsList.contains(Long.valueOf(String.valueOf(serviceDataObj.get("serviceId"))))) {
							serviceIndicatorData.setServiceId(Long.valueOf(String.valueOf(serviceDataObj.get("serviceId"))));
							serviceIndicatorData.setServiceName(serviceDataObj.getString("serviceName"));
							serviceIndicatorData.setServiceIndicatorQuestionData(processData(serviceDataObj.getJSONArray("Data"), dumpServiceIndicatorDataUsingCommunityIdRequest));
							List<TempServiceIndicatorQuestionData> getAllServiceIdQuestions = getAllServiceIdQuestions(dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId(),
									dumpServiceIndicatorDataUsingCommunityIdRequest.getLanguageId(), serviceIndicatorData.getServiceId());
							serviceIndicatorData.setCommunityId(dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId());
							serviceIndicatorData.setLanguageId(dumpServiceIndicatorDataUsingCommunityIdRequest.getLanguageId());
							serviceIndicatorData.setId(SequenceGenerator.generateSequence(ServiceIndicatorData.SEQUENCE_NAME));
							serviceIndicatorQuestionDataList = mergeServiceIndicatorQuestionData(serviceIndicatorData.getServiceIndicatorQuestionData(), getAllServiceIdQuestions);
							serviceIndicatorData.setServiceIndicatorQuestionData(serviceIndicatorQuestionDataList);
							serviceIndicatorDataList.add(serviceIndicatorData);
						}
					}
				}

				if (Objects.nonNull(removeServiceIdsList) && removeServiceIdsList.size() > 0) {
					for (int v = 0; v < removeServiceIdsList.size(); v++) {
						ServiceIndicatorData serviceIndicatorData = new ServiceIndicatorData();
						serviceIndicatorQuestionDataList = new ArrayList<>();
						serviceIndicatorData.setServiceId(removeServiceIdsList.get(v));
						serviceIndicatorData.setServiceName(masterServiceRepository.findByServiceIdAndLanguageId(removeServiceIdsList.get(v), dumpServiceIndicatorDataUsingCommunityIdRequest.getLanguageId()).getName());
						List<TempServiceIndicatorQuestionData> getAllServiceIdQuestions = getAllServiceIdQuestions(dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId(),
								dumpServiceIndicatorDataUsingCommunityIdRequest.getLanguageId(), serviceIndicatorData.getServiceId());
						serviceIndicatorData.setCommunityId(dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId());
						serviceIndicatorData.setLanguageId(dumpServiceIndicatorDataUsingCommunityIdRequest.getLanguageId());
						serviceIndicatorData.setId(SequenceGenerator.generateSequence(ServiceIndicatorData.SEQUENCE_NAME));
						serviceIndicatorQuestionDataList = mergeServiceIndicatorQuestionData(new ArrayList<>(), getAllServiceIdQuestions);
						serviceIndicatorData.setServiceIndicatorQuestionData(serviceIndicatorQuestionDataList);
						serviceIndicatorDataList.add(serviceIndicatorData);
					}
				}

				serviceIndicatorDataRepository.saveAll(serviceIndicatorDataList);
				return "Data Migrated";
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


	private List<ServiceIndicatorQuestionData> mergeServiceIndicatorQuestionData(
			List<ServiceIndicatorQuestionData> serviceIndicatorQuestionDataList,
			List<TempServiceIndicatorQuestionData> getAllServiceIdQuestions) {
		List<ServiceIndicatorQuestionData> mergeServiceIndicatorQuestionDataList = new LinkedList<>();
		ServiceIndicatorQuestionData serviceIndicatorQuestData = new ServiceIndicatorQuestionData();
		try {
			for (int i = 0; i < getAllServiceIdQuestions.size(); i++) {
				if (checkDataPresent(getAllServiceIdQuestions.get(i).getQuestionId(), serviceIndicatorQuestionDataList)) {
					Integer index = getIndexServiceIndicatorData(getAllServiceIdQuestions.get(i).getQuestionId(), serviceIndicatorQuestionDataList);
					serviceIndicatorQuestData = serviceIndicatorQuestionDataList.get(index);
					mergeServiceIndicatorQuestionDataList.add(serviceIndicatorQuestData);
				} else {
					serviceIndicatorQuestData = new ServiceIndicatorQuestionData();
					serviceIndicatorQuestData.setQuestionId(getAllServiceIdQuestions.get(i).getQuestionId());
					serviceIndicatorQuestData.setLanguageId(getAllServiceIdQuestions.get(i).getLanguageId());
					serviceIndicatorQuestData.setQuestionName(getAllServiceIdQuestions.get(i).getQuestionName() != null ? getAllServiceIdQuestions.get(i).getQuestionName() : null);
					serviceIndicatorQuestData.setSubQuestionId(getAllServiceIdQuestions.get(i).getSubQuestionId());
					serviceIndicatorQuestData.setOptionMap(getAllServiceIdQuestions.get(i).getOptionMap());
					serviceIndicatorQuestData.setOptionLabelMap(getAllServiceIdQuestions.get(i).getOptionLabelMap() != null ? getAllServiceIdQuestions.get(i).getOptionLabelMap() : null);
					serviceIndicatorQuestData.setIsActive(Boolean.TRUE);
					mergeServiceIndicatorQuestionDataList.add(serviceIndicatorQuestData);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return mergeServiceIndicatorQuestionDataList;
	}

	private boolean checkDataPresent(Long questionId,
									 List<ServiceIndicatorQuestionData> serviceIndicatorQuestionDataList) {
		boolean flag = false;
		Set<Long> questionIds = new HashSet<>();
		try {
			for (ServiceIndicatorQuestionData serviceIndicatorQuestionData : serviceIndicatorQuestionDataList) {
				questionIds.add(serviceIndicatorQuestionData.getQuestionId());
			}

			if (questionIds.contains(questionId)) {
				flag = true;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return flag;
	}

	private List<TempServiceIndicatorQuestionData> getAllServiceIdQuestions(String communityId, Long languageId, Long serviceId) {
		List<TempServiceIndicatorQuestionData> tempServiceIndicatorQuestionDataList = new LinkedList<>();
		try {
			TempServiceIndicatorQuestionData tempServiceIndicatorQuestionData = new TempServiceIndicatorQuestionData();
			LinkedHashMap<String, Integer> questionOptionMap = new LinkedHashMap<>();

			List<ServiceQuestions> serviceQuestionList = serviceQuestionsRepository.findByCommunityIdAndServiceIdAndLanguageIdAndIsActiveTrueOrderByServiceQuestionId(communityId, serviceId, languageId);
			for (ServiceQuestions serviceQuestion : serviceQuestionList) {
				tempServiceIndicatorQuestionData = new TempServiceIndicatorQuestionData();
				tempServiceIndicatorQuestionData.setQuestionId(serviceQuestion.getServiceQuestionId());
				tempServiceIndicatorQuestionData.setLanguageId(languageId);
				tempServiceIndicatorQuestionData.setSubQuestionId(serviceQuestion.getServiceQuestionId());
				tempServiceIndicatorQuestionData.setQuestionName(serviceQuestion.getQuestion() != null ? serviceQuestion.getQuestion() : null);
				questionOptionMap = new LinkedHashMap<>();
				for (Entry<String, String> mapElement : serviceQuestion.getOptionMap().entrySet()) {
					questionOptionMap.put(mapElement.getValue().contains(".") ? mapElement.getValue().replace(".", "") : mapElement.getValue(), 0);
				}
				tempServiceIndicatorQuestionData.setOptionMap(questionOptionMap);
				tempServiceIndicatorQuestionData.setOptionLabelMap(serviceQuestion.getOptionLabelMap() != null ? serviceQuestion.getOptionLabelMap() : null);
				tempServiceIndicatorQuestionData.setIsActive(Boolean.TRUE);
				tempServiceIndicatorQuestionDataList.add(tempServiceIndicatorQuestionData);
				tempServiceIndicatorQuestionDataList = addDependentServiceQuestions(tempServiceIndicatorQuestionDataList, tempServiceIndicatorQuestionData.getQuestionId(), languageId);
			}


		} catch (Exception e) {
			e.printStackTrace();
		}
		return tempServiceIndicatorQuestionDataList;
	}

	private List<TempServiceIndicatorQuestionData> addDependentServiceQuestions(
			List<TempServiceIndicatorQuestionData> tempServiceIndicatorQuestionDataList, Long questionId, Long languageId) {
		try {
			if (tempServiceIndicatorQuestionDataList != null && tempServiceIndicatorQuestionDataList.size() > 0
					&& Objects.nonNull(questionId)) {
				List<String> questionTypeList = new ArrayList<>();
				LinkedHashMap<String, Integer> depQuestionOptionMap = new LinkedHashMap<>();
				questionTypeList.add("radio");
				questionTypeList.add("checkbox");
				questionTypeList.add("dropdown");
				List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository.findByQuestionIdAndLanguageIdAndTypeInAndIsActiveTrue(questionId, languageId, questionTypeList);
				for (ServiceDependentQuestions serviceDependentQuestion : serviceDependentQuestionsList) {
					if (serviceDependentQuestion.getSubQuestionId() > 0L && (Objects.isNull(serviceDependentQuestion.getDependentSubQuestionId()) || serviceDependentQuestion.getDependentSubQuestionId().equals(0L))) {
						TempServiceIndicatorQuestionData tempServiceIndicatorQuestionData = new TempServiceIndicatorQuestionData();
						tempServiceIndicatorQuestionData.setQuestionId(serviceDependentQuestion.getId());
						tempServiceIndicatorQuestionData.setLanguageId(languageId);
						tempServiceIndicatorQuestionData.setQuestionName(serviceDependentQuestion.getQuestion() != null ? serviceDependentQuestion.getQuestion() : null);
						tempServiceIndicatorQuestionData.setSubQuestionId(Objects.nonNull(serviceDependentQuestion.getSubQuestionId()) ? serviceDependentQuestion.getSubQuestionId() : null);
						depQuestionOptionMap = new LinkedHashMap<>();
						for (Entry<String, String> mapElement : serviceDependentQuestion.getOptionMap().entrySet()) {
							depQuestionOptionMap.put(mapElement.getValue().contains(".") ? mapElement.getValue().replace(".", "") : mapElement.getValue(), 0);
						}
						tempServiceIndicatorQuestionData.setOptionMap(depQuestionOptionMap);
						tempServiceIndicatorQuestionData.setOptionLabelMap(serviceDependentQuestion.getOptionLabelMap() != null ? serviceDependentQuestion.getOptionLabelMap() : null);
						tempServiceIndicatorQuestionData.setIsActive(Boolean.TRUE);
						tempServiceIndicatorQuestionDataList.add(tempServiceIndicatorQuestionData);
						List<ServiceDependentQuestions> subQuestionDependentQuestionsList = getSubDependentQuestionIdDataList(new ArrayList<ServiceDependentQuestions>(), serviceDependentQuestion.getSubQuestionId(), languageId, questionTypeList);
						for (ServiceDependentQuestions serviceDependentQues : subQuestionDependentQuestionsList) {
							TempServiceIndicatorQuestionData tempServiceIndicatorDependentQuestionData = new TempServiceIndicatorQuestionData();
							tempServiceIndicatorDependentQuestionData.setQuestionId(serviceDependentQues.getId());
							tempServiceIndicatorDependentQuestionData.setLanguageId(languageId);
							tempServiceIndicatorDependentQuestionData.setQuestionName(serviceDependentQues.getQuestion() != null ? serviceDependentQues.getQuestion() : null);
							tempServiceIndicatorDependentQuestionData.setSubQuestionId(Objects.nonNull(serviceDependentQues.getSubQuestionId()) ? serviceDependentQues.getSubQuestionId() : null);
							depQuestionOptionMap = new LinkedHashMap<>();
							for (Entry<String, String> mapElement : serviceDependentQues.getOptionMap().entrySet()) {
								depQuestionOptionMap.put(mapElement.getValue().contains(".") ? mapElement.getValue().replace(".", "") : mapElement.getValue(), 0);
							}
							tempServiceIndicatorDependentQuestionData.setOptionMap(depQuestionOptionMap);
							tempServiceIndicatorDependentQuestionData.setOptionLabelMap(serviceDependentQues.getOptionLabelMap() != null ? serviceDependentQues.getOptionLabelMap() : null);
							tempServiceIndicatorDependentQuestionData.setIsActive(Boolean.TRUE);
							tempServiceIndicatorQuestionDataList.add(tempServiceIndicatorDependentQuestionData);
						}
					}
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return tempServiceIndicatorQuestionDataList;
	}

	private List<ServiceDependentQuestions> getSubDependentQuestionIdDataList(List<ServiceDependentQuestions> serviceDependentQuestionList, Long subQuestionId, Long languageId, List<String> questionTypeList) {
		try {
			List<ServiceDependentQuestions> innerSubQuestionDataList = serviceDependentQuestionsRepository.findByDependentSubQuestionIdAndLanguageIdAndTypeInAndIsActiveTrueOrderByIdAsc(subQuestionId, languageId, questionTypeList);
			for (ServiceDependentQuestions serviceDepQues : innerSubQuestionDataList) {
				serviceDependentQuestionList.add(serviceDepQues);
				if (serviceDepQues.getSubQuestionId() > 0L) {
					serviceDependentQuestionList = getSubDependentQuestionIdDataList(serviceDependentQuestionList, serviceDepQues.getSubQuestionId(), languageId, questionTypeList);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return serviceDependentQuestionList;
	}

	private List<ServiceIndicatorQuestionData> processData(JSONArray dataArray, DumpServiceIndicatorDataUsingCommunityIdRequest dumpServiceIndicatorDataUsingCommunityIdRequest) {
		JSONObject jsonData = new JSONObject();
		JSONObject dependentQuestionJsonData = new JSONObject();
		ServiceIndicatorQuestionData serviceIndicatorDependentQuestionData = new ServiceIndicatorQuestionData();
		List<ServiceIndicatorQuestionData> serviceIndicatorQuestionDataList = new ArrayList<>();
		ServiceIndicatorQuestionData serviceIndicatorQuestionData = new ServiceIndicatorQuestionData();
		Set<Long> parentQuestionIds = new HashSet<>();
		Set<Long> dependentQuestionIds = new HashSet<>();
		LinkedHashMap<String, Integer> questionOptionData = new LinkedHashMap<>();
		try {
			if (dataArray.size() > 0) {
				for (int i = 0; i < dataArray.size(); i++) {
					serviceIndicatorQuestionData = new ServiceIndicatorQuestionData();
					parentQuestionIds = new HashSet<>();
					if (!parentQuestionIds.contains(dataArray.getJSONObject(i).getLong("questionId"))) {
						questionOptionData = new LinkedHashMap<>();
						serviceIndicatorQuestionData.setQuestionId(dataArray.getJSONObject(i).getLong("questionId"));
						serviceIndicatorQuestionData.setLanguageId(dumpServiceIndicatorDataUsingCommunityIdRequest.getLanguageId());
						serviceIndicatorQuestionData.setQuestionName(dataArray.getJSONObject(i).containsKey("questionName") ? dataArray.getJSONObject(i).getString("questionName") != null ? dataArray.getJSONObject(i).getString("questionName") : null : null);
						serviceIndicatorQuestionData.setSubQuestionId(dataArray.getJSONObject(i).containsKey("subQuestionId") ? Objects.nonNull(dataArray.getJSONObject(i).getLong("subQuestionId")) ? dataArray.getJSONObject(i).getLong("subQuestionId") : null : null);
						if (dataArray.getJSONObject(i).containsKey("optionMap") && dataArray.getJSONObject(i).get("optionMap") != null) {
							for (Entry<String, Integer> entry : ((Map<String, Integer>) dataArray.getJSONObject(i).get("optionMap")).entrySet()) {
								questionOptionData.put(entry.getKey().replace(".", ""), entry.getValue());
							}
						}
						serviceIndicatorQuestionData.setOptionMap(questionOptionData != null ? questionOptionData : null);
						serviceIndicatorQuestionData.setIsActive(Boolean.TRUE);
						serviceIndicatorQuestionDataList.add(serviceIndicatorQuestionData);
						parentQuestionIds.add(dataArray.getJSONObject(i).getLong("questionId"));
						if (dataArray.getJSONObject(i).containsKey("dependentQuestionResponse") && dataArray.getJSONObject(i).getJSONArray("dependentQuestionResponse") != null && dataArray.getJSONObject(i).getJSONArray("dependentQuestionResponse").size() > 0) {
							dependentQuestionJsonData.put("serviceDependentQuestionResponse", getDependentQuestionDataArray(dataArray.getJSONObject(i).getJSONArray("dependentQuestionResponse"), new JSONArray()));
							for (int j = 0; j < dependentQuestionJsonData.getJSONArray("serviceDependentQuestionResponse").size(); j++) {
								serviceIndicatorDependentQuestionData = new ServiceIndicatorQuestionData();
								if (!dependentQuestionIds.contains(dependentQuestionJsonData.getJSONArray("serviceDependentQuestionResponse").getJSONObject(j).getLong("questionId"))) {
									questionOptionData = new LinkedHashMap<>();
									serviceIndicatorDependentQuestionData.setQuestionId(dependentQuestionJsonData.getJSONArray("serviceDependentQuestionResponse").getJSONObject(j).getLong("questionId"));
									serviceIndicatorDependentQuestionData.setLanguageId(dumpServiceIndicatorDataUsingCommunityIdRequest.getLanguageId());
									serviceIndicatorDependentQuestionData.setQuestionName(dependentQuestionJsonData.getJSONArray("serviceDependentQuestionResponse").getJSONObject(j).containsKey("questionName") ? dependentQuestionJsonData.getJSONArray("serviceDependentQuestionResponse").getJSONObject(j).getString("questionName") != null ? dependentQuestionJsonData.getJSONArray("serviceDependentQuestionResponse").getJSONObject(j).getString("questionName") : null : null);
									serviceIndicatorDependentQuestionData.setSubQuestionId(dependentQuestionJsonData.getJSONArray("serviceDependentQuestionResponse").getJSONObject(j).containsKey("subQuestionId") ? Objects.nonNull(dependentQuestionJsonData.getJSONArray("serviceDependentQuestionResponse").getJSONObject(j).getLong("subQuestionId")) ? dependentQuestionJsonData.getJSONArray("serviceDependentQuestionResponse").getJSONObject(j).getLong("subQuestionId") : null : null);
									if (dependentQuestionJsonData.getJSONArray("serviceDependentQuestionResponse").getJSONObject(j).containsKey("optionMap")
											&& dependentQuestionJsonData.getJSONArray("serviceDependentQuestionResponse").getJSONObject(j).get("optionMap") != null) {
										for (Entry<String, Integer> entry : ((Map<String, Integer>) dependentQuestionJsonData.getJSONArray("serviceDependentQuestionResponse").getJSONObject(j).get("optionMap")).entrySet()) {
											questionOptionData.put(entry.getKey().replace(".", ""), entry.getValue());
										}
									}
									serviceIndicatorDependentQuestionData.setOptionMap(questionOptionData != null ? questionOptionData : null);
									serviceIndicatorDependentQuestionData.setIsActive(Boolean.TRUE);
									serviceIndicatorQuestionDataList.add(serviceIndicatorDependentQuestionData);
									dependentQuestionIds.add(dependentQuestionJsonData.getJSONArray("serviceDependentQuestionResponse").getJSONObject(j).getLong("questionId"));
								}
							}
						}
					}

				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return serviceIndicatorQuestionDataList;


	}


	private JSONArray getDependentQuestionDataArray(JSONArray dependentQuestionResponse, JSONArray depQuestionIdArr) {
		JSONObject depJsonData = new JSONObject();
		LinkedHashMap<String, Integer> questionOptionData = new LinkedHashMap<>();
		try {
			if (dependentQuestionResponse != null && dependentQuestionResponse.size() > 0) {
				for (int i = 0; i < dependentQuestionResponse.size(); i++) {
					depJsonData = new JSONObject();
					questionOptionData = new LinkedHashMap<>();
					depJsonData.put("questionId", dependentQuestionResponse.getJSONObject(i).getLong("questionId"));
					depJsonData.put("languageId", dependentQuestionResponse.getJSONObject(i).getLong("languageId"));
					depJsonData.put("questionName", dependentQuestionResponse.getJSONObject(i).containsKey("questionName") ? dependentQuestionResponse.getJSONObject(i).getString("questionName") != null ? dependentQuestionResponse.getJSONObject(i).getString("questionName") : null : null);
					depJsonData.put("subQuestionId", dependentQuestionResponse.getJSONObject(i).containsKey("subQuestionId") ? Objects.nonNull(dependentQuestionResponse.getJSONObject(i).getLong("subQuestionId")) ? dependentQuestionResponse.getJSONObject(i).getLong("subQuestionId") : null : null);
					if (dependentQuestionResponse.getJSONObject(i).containsKey("optionMap") && dependentQuestionResponse.getJSONObject(i).get("optionMap") != null) {
						for (Entry<String, Integer> entry : ((Map<String, Integer>) dependentQuestionResponse.getJSONObject(i).get("optionMap")).entrySet()) {
							questionOptionData.put(entry.getKey().replace(".", ""), entry.getValue());
						}
					}
					depJsonData.put("optionMap", questionOptionData != null ? questionOptionData : null);
					depJsonData.put("isActive", Boolean.TRUE);
					depQuestionIdArr.add(depJsonData);
					if (dependentQuestionResponse.getJSONObject(i).containsKey("dependentQuestionResponse") && dependentQuestionResponse.getJSONObject(i).getJSONArray("dependentQuestionResponse") != null && dependentQuestionResponse.getJSONObject(i).getJSONArray("dependentQuestionResponse").size() > 0) {
						depQuestionIdArr = getDependentQuestionDataArray(dependentQuestionResponse.getJSONObject(i).getJSONArray("dependentQuestionResponse"), depQuestionIdArr);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return depQuestionIdArr;
	}

	@Override
	public ServiceIndicatorDataResponse getServiceIndicatorData(ServiceIndicatorDataRequest serviceIndicatorDataRequest,
																UserDTO userDTO) {
		try {
			ServiceIndicatorDataResponse serviceIndicatorDataResponse = new ServiceIndicatorDataResponse();
			if (serviceIndicatorDataRequest.getCommunityId() != null && serviceIndicatorDataRequest.getLanguageId() != null) {
				List<ServiceIndicatorData> serviceIndicatorDataList = new ArrayList<>();

				if (!serviceIndicatorDataRepository.existsByCommunityId(serviceIndicatorDataRequest.getCommunityId())) {
					serviceIndicatorDataRepository.deleteByCommunityId(serviceIndicatorDataRequest.getCommunityId());
					DumpServiceIndicatorDataUsingCommunityIdRequest dumpServiceIndicatorDataUsingCommunityIdRequest =
							new DumpServiceIndicatorDataUsingCommunityIdRequest();
					List<CommunityLanguageLinking> communityLanguageLinkingList = communityRepository.findById(serviceIndicatorDataRequest.getCommunityId()).get().getCommunityLanguageLinking();
					for (CommunityLanguageLinking communityLanguageLinking : communityLanguageLinkingList) {
						dumpServiceIndicatorDataUsingCommunityIdRequest = new DumpServiceIndicatorDataUsingCommunityIdRequest();
						dumpServiceIndicatorDataUsingCommunityIdRequest.setCommunityId(serviceIndicatorDataRequest.getCommunityId());
						dumpServiceIndicatorDataUsingCommunityIdRequest.setLanguageId(communityLanguageLinking.getLanguageId());
						dumpServiceIndicatorDataUsingCommunityId(dumpServiceIndicatorDataUsingCommunityIdRequest, new UserDTO());
					}

				}

				if (serviceIndicatorDataRequest.getServiceIds() != null)
					serviceIndicatorDataList = serviceIndicatorDataRepository.findByCommunityIdAndLanguageIdAndServiceIdIn(
							serviceIndicatorDataRequest.getCommunityId(), serviceIndicatorDataRequest.getLanguageId(), serviceIndicatorDataRequest.getServiceIds());
				else
					serviceIndicatorDataList = serviceIndicatorDataRepository.findByCommunityIdAndLanguageId(
							serviceIndicatorDataRequest.getCommunityId(), serviceIndicatorDataRequest.getLanguageId());

				serviceIndicatorDataResponse.setServiceIndicatorDataList(serviceIndicatorDataList);
				return serviceIndicatorDataResponse;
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
	public ServiceExcelGenerationResponse serviceExcelGeneration(
			GetServiceExcelGenerationRequest getServiceExcelGenerationRequest, UserDTO userDTO) {

		try {
			Set<Long> thematicQuestionIds = new HashSet<>();
			String optionDisplayName = null; // new for filename
			ServiceExcelGenerationResponse servicesResponse = new ServiceExcelGenerationResponse();

			if (!getServiceExcelGenerationRequest.getScheduledFlag()) {

				Long serviceId = null;
				if (getServiceExcelGenerationRequest.getServiceId() != null) {
					serviceId = getServiceExcelGenerationRequest.getServiceId();
				}

				if ("fee5c0c217af285485abb2e583cb806c".equals(getServiceExcelGenerationRequest.getCommunityId())
						&& getServiceExcelGenerationRequest.getSelectedOption() != null
						&& !getServiceExcelGenerationRequest.getSelectedOption().isEmpty()) {
					// fetch thematic question ids with optionMap
					Query thematicQuery = new Query();
					thematicQuery.addCriteria(Criteria.where("communityId").is("fee5c0c217af285485abb2e583cb806c")
							.and("commonIdentifier").regex("Thematic area"));
					

					List<ServiceQuestions> thematicQuestions = mongoTemplate.find(thematicQuery,
							ServiceQuestions.class);

					thematicQuestionIds = thematicQuestions.stream().map(ServiceQuestions::getServiceQuestionId)
							.collect(Collectors.toSet());
				}

				// get applicants
				GetApplicantByFilterRequest getApplicantByFilterRequest = new GetApplicantByFilterRequest();
				getApplicantByFilterRequest.setCommunityId(getServiceExcelGenerationRequest.getCommunityId());
				getApplicantByFilterRequest.setIsactive(Boolean.TRUE);
				getApplicantByFilterRequest.setLanguageId(getServiceExcelGenerationRequest.getLanguageId() != null
						? getServiceExcelGenerationRequest.getLanguageId()
						: 1L);
				getApplicantByFilterRequest.setRoleType(getServiceExcelGenerationRequest.getRoleType());
				if (getServiceExcelGenerationRequest.getRoleId() != null && masterCommunityRoleRepo
						.existsByCommunityIdAndId(getServiceExcelGenerationRequest.getCommunityId(),
								getServiceExcelGenerationRequest.getRoleId())) {
					getApplicantByFilterRequest.setRoleId(getServiceExcelGenerationRequest.getRoleId());
				}
				List<GetApplicantByFilterResponse> list = userServiceImpl
						.getApplicantByFilter(getApplicantByFilterRequest, userDTO);
				
				Map<Long, String> healthWorkerMap = 
					    userServiecImplHelper.fetchHealthWorkerData(getApplicantByFilterRequest);

				// prepare service analysis request
				GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest getServiceAnalysisByCommunityIdWithGlobalFiltersRequest = new GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest();
				if (serviceId != null) {
					getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.setServiceId(serviceId);
				}
				getServiceAnalysisByCommunityIdWithGlobalFiltersRequest
						.setCommunityId(getServiceExcelGenerationRequest.getCommunityId());
				getServiceAnalysisByCommunityIdWithGlobalFiltersRequest
						.setLanguageId(getServiceExcelGenerationRequest.getLanguageId());
				if (getServiceExcelGenerationRequest.getRoleType() != null
						&& !getServiceExcelGenerationRequest.getRoleType().isEmpty()) {
					getServiceAnalysisByCommunityIdWithGlobalFiltersRequest
							.setRoleType(getServiceExcelGenerationRequest.getRoleType());
				}
				getServiceAnalysisByCommunityIdWithGlobalFiltersRequest
						.setRoleId((getServiceExcelGenerationRequest.getRoleId() == null || !masterCommunityRoleRepo
								.existsByCommunityIdAndId(getServiceExcelGenerationRequest.getCommunityId(),
										getServiceExcelGenerationRequest.getRoleId())) ? null
												: getServiceExcelGenerationRequest.getRoleId());
				getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.setThematicQuestionIds(thematicQuestionIds);

				// get analysis responses
				List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdResponseList = getServiceAnalysisByCommunityIdWithGlobalFilters(
						getServiceAnalysisByCommunityIdWithGlobalFiltersRequest, userDTO, thematicQuestionIds, getServiceExcelGenerationRequest.getSelectedOption());

				// prepare user applications map
				Map<Long, GetApplicantByFilterResponse> userApplication = new HashMap<>();
				for (GetApplicantByFilterResponse response : list) {
					userApplication.put(response.getUserId(), response);
				}
				list = null;

				// generate excel
				String filePath = excelGenerationUtil.analyticsExcelGeneration(userApplication,
						getServiceAnalysisByCommunityIdResponseList, getServiceExcelGenerationRequest.getCommunityId(),
						getServiceExcelGenerationRequest.getLanguageId(),
						getServiceExcelGenerationRequest.getScheduledFlag(), getApplicantByFilterRequest.getRoleId(),
						thematicQuestionIds, getServiceExcelGenerationRequest.getSelectedOption(),healthWorkerMap    // pass display name like "TB"
				);

				userApplication = null;       // ← NULL OUT
				getServiceAnalysisByCommunityIdResponseList = null;
				String fileData = null;
				if (filePath != null) {
					fileData = fileToByteArray.encoder(filePath);
				}
				servicesResponse.setPath(filePath);
				servicesResponse.setFileData(filePath != null ? fileData : null);
				return servicesResponse;

			}
			else {
				String fileData = null;
				String filePath;

				// ✅ normalize option
				String option = getServiceExcelGenerationRequest.getSelectedOption();
				if (option != null && !option.isEmpty()) {
				    option = option.replaceAll("\\s+", "_");
				}

				boolean roleExists = getServiceExcelGenerationRequest.getRoleId() != null &&
				        masterCommunityRoleRepo.existsByCommunityIdAndId(
				                getServiceExcelGenerationRequest.getCommunityId(),
				                getServiceExcelGenerationRequest.getRoleId()
				        );

				// directory check
				File dir = new File(surveyAnalyticsExcelPath);
				if (!dir.exists() || !dir.isDirectory()) {
				    throw new NotFoundException("Directory not found");
				}

				//  build prefixes (WITH + WITHOUT role)
				List<String> prefixes = new ArrayList<>();

				StringBuilder withRole = new StringBuilder();
				withRole.append("service-")
				        .append(getServiceExcelGenerationRequest.getCommunityId())
				        .append("-")
				        .append(getServiceExcelGenerationRequest.getLanguageId());

				if (roleExists) {
				    withRole.append("-").append(getServiceExcelGenerationRequest.getRoleId());
				}

				if (option != null && !option.isEmpty()) {
				    withRole.append("-").append(option);
				}

				prefixes.add(withRole.toString());

				// fallback without role
				if (roleExists) {
				    StringBuilder withoutRole = new StringBuilder();
				    withoutRole.append("service-")
				            .append(getServiceExcelGenerationRequest.getCommunityId())
				            .append("-")
				            .append(getServiceExcelGenerationRequest.getLanguageId());

				    if (option != null && !option.isEmpty()) {
				        withoutRole.append("-").append(option);
				    }

				    prefixes.add(withoutRole.toString());
				}

				// find matching files
				File[] matchingFiles = dir.listFiles((d, name) ->
				        prefixes.stream().anyMatch(name::startsWith)
				                && name.endsWith(".xlsx")
				);

				if (matchingFiles == null || matchingFiles.length == 0) {
				    throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
				}

				// sort latest first
				List<File> sortedFiles = Arrays.stream(matchingFiles)
				        .filter(File::isFile)
				        .sorted((f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()))
				        .collect(Collectors.toList());

				// pick first stable file
				File selectedFile = null;

				for (File f : sortedFiles) {

				    if (f.length() == 0) continue;

				    try {
				        long size1 = f.length();
				        long time1 = f.lastModified();

				        Thread.sleep(30);

				        long size2 = f.length();
				        long time2 = f.lastModified();

				        if (size1 == size2 && time1 == time2 && f.canRead()) {
				            selectedFile = f;
				            break;
				        }

				    } catch (InterruptedException e) {
				        Thread.currentThread().interrupt();
				    }
				}

				if (selectedFile == null) {
				    throw new NotFoundException("No stable file available");
				}

				// read file
				byte[] bytes;
				try {
				    bytes = Files.readAllBytes(selectedFile.toPath());
				} catch (IOException e) {
				    throw new RuntimeException("Error reading file", e);
				}

				fileData = Base64.getEncoder().encodeToString(bytes);
				filePath = selectedFile.getAbsolutePath();

				// response
				servicesResponse.setPath(filePath);

				if (fileData != null && !fileData.isEmpty()) {
				    servicesResponse.setFileData(fileData);
				} else {
				    throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
				}

				return servicesResponse;
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
//new method
//	
//	private Map<Long, GetApplicantByFilterResponse> fetchApplicantsByUserIds(
//	        Set<Long> userIds,
//	        GetServiceExcelGenerationRequest req,
//	        UserDTO userDTO) {
//
//	    if (userIds.isEmpty()) return new HashMap<>();
//
//	    // ✅ Direct lightweight fetch — bypasses getApplicantByFilter entirely
//	    // Excel only reads: onboardingDate + registrationInfoList.questionAnswerList
//	    // It never reads healthWorkerDetails, forumDetails, caseData, etc.
//	    Map<Long, GetApplicantByFilterResponse> resultMap = new HashMap<>();
//
//	    List<UserRegistrationInfo> regInfoList =
//	        userRegistrationInfoRepository.findByUserIdIn(new ArrayList<>(userIds));
//
//	    for (UserRegistrationInfo regInfo : regInfoList) {
//	        if (regInfo == null || regInfo.getUserId() == null) continue;
//
//	        GetApplicantByFilterResponse response = new GetApplicantByFilterResponse();
//	        response.setUserId(regInfo.getUserId());
//	        response.setOnboardingDate(regInfo.getOnboardingDate());
//
//	        if (regInfo.getRegistrationInfoList() != null
//	                && regInfo.getRegistrationInfoList().getRegistrationInfo() != null) {
//
//	            RegistrationInfoList infoList = new RegistrationInfoList();
//	            List<JSONObject> questionAnswerList = buildQuestionAnswerListForExcel(regInfo);
//	            infoList.setQuestionAnswerList(questionAnswerList);
//	            infoList.setRegistrationInfo(
//	                regInfo.getRegistrationInfoList().getRegistrationInfo());
//	            response.setRegistrationInfoList(infoList);
//	        }
//
//	        resultMap.put(regInfo.getUserId(), response);
//	    }
//
//	    return resultMap;
//	}
//
//	// ✅ Builds questionAnswerList that CellStyleUtil.regestrationInfoMapping() reads
//	// Matches the format produced by sortingResponsesList/flatAnswerResponse
//	// but without loading RegistrationQuestions from DB — uses stored optionMap on RegistrationInfo
//	private List<JSONObject> buildQuestionAnswerListForExcel(UserRegistrationInfo regInfo) {
//	    List<JSONObject> result = new ArrayList<>();
//	    if (regInfo.getRegistrationInfoList() == null
//	            || regInfo.getRegistrationInfoList().getRegistrationInfo() == null) {
//	        return result;
//	    }
//	    flattenForExcel(regInfo.getRegistrationInfoList().getRegistrationInfo(), result);
//	    return result;
//	}
//
//	private void flattenForExcel(List<RegistrationInfo> infoList, List<JSONObject> result) {
//	    for (RegistrationInfo info : infoList) {
//	        if (info.getResponse() == null || info.getResponse().isEmpty()) continue;
//
//	        JSONObject qna = new JSONObject();
//	        qna.put("questionId", info.getQuestionId());
//	        qna.put("name", info.getName() != null ? info.getName() : "");
//	        qna.put("commonIdentifier",
//	            info.getCommonIdentifier() != null ? info.getCommonIdentifier() : "");
//
//	        JSONArray responseList = new JSONArray();
//	        for (Object resp : info.getResponse()) {
//	            if (resp == null || String.valueOf(resp).isEmpty()) continue;
//	            String respStr = resp.toString();
//	            if (info.getOptionMap() != null
//	                    && respStr.length() < 4
//	                    && respStr.chars().allMatch(Character::isDigit)
//	                    && info.getOptionMap().containsKey(Integer.valueOf(respStr))) {
//	                responseList.add(info.getOptionMap().get(Integer.valueOf(respStr)));
//	            } else {
//	                responseList.add(resp);
//	            }
//	        }
//	        qna.put("responseList", responseList);
//	        result.add(qna);
//
//	        // ✅ Flatten dependent questions recursively
//	        if (info.getDependentQuestionsList() != null
//	                && !info.getDependentQuestionsList().isEmpty()) {
//	            flattenForExcel(info.getDependentQuestionsList(), result);
//	        }
//	    }
//	}//new end
//	
//	
//	
	@Override
	public List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdWithGlobalFilters(
	    GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest request,
	    UserDTO userDTO
	) {
	    return getServiceAnalysisByCommunityIdWithGlobalFilters(request, userDTO, null,null);
	}


	@Scheduled(cron = "${cron.serviceExcel:0 00 23 * * *}")
	public void scheduledExcelgeneration() {
		try {
			if (isScheduled) {
				UserDTO userDTO = new UserDTO();
				Boolean scheduledFlag = Boolean.TRUE;
				StopWatch startTime = new StopWatch();
				logger.error("Started Schedulor for Service LineList {} ", System.currentTimeMillis());
				List<Community> communityList = communityRepository.findAllBySchedulerFlagIsTrue();

				List<String> roleType = Constants.APPLICANT_ROLE_TYPE;
				Map<String, List<Long>> communityWiseLang = new HashMap<String, List<Long>>();
				for (Community com : communityList) {
					List<Long> langIds = new ArrayList<>();
					for (CommunityLanguageLinking lang : com.getCommunityLanguageLinking()) {
						langIds.add(lang.getLanguageId());
					}
					communityWiseLang.put(com.getId(), langIds);
				}

				Long roleId = null;
				for (Entry<String, List<Long>> commWiseMap : communityWiseLang.entrySet()) {
					logger.error("Service LineList Excel Started for commnunityId {}", commWiseMap.getKey());
					casesetServiceExcelGeneration(userDTO, scheduledFlag, roleType, commWiseMap, roleId,null);
					logger.error("Service LineList Ended for communityId {}" + commWiseMap.getKey());
				}
				startTime.stop();
				logger.error("Ended Schedulor for Service LineList Time Take {} ", startTime.getTotalTimeMillis());
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	public void casesetServiceExcelGeneration(UserDTO userDTO, Boolean scheduledFlag, List<String> roleType,
											  Entry<String, List<Long>> commWiseMap, Long roleId, String selectedOption) {
		
		for (Long langId : commWiseMap.getValue()) {

			GetApplicantByFilterRequest getApplicantByFilterRequest = new GetApplicantByFilterRequest();

			getApplicantByFilterRequest.setCommunityId(commWiseMap.getKey());
			getApplicantByFilterRequest.setIsactive(Boolean.TRUE);
			getApplicantByFilterRequest.setLanguageId(langId != null ? langId : 1L);

			getApplicantByFilterRequest.setRoleType(roleType);
			getApplicantByFilterRequest.setRoleId((roleId == null || !roleSpecificContent.existsByCommunityIdAndRoleId(commWiseMap.getKey(), roleId)) ? null : roleId);

			List<GetApplicantByFilterResponse> list = userServiceImpl.getApplicantByFilter(getApplicantByFilterRequest, userDTO);
			GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest getServiceAnalysisByCommunityIdWithGlobalFiltersRequest = new GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest();
			getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.setCommunityId(commWiseMap.getKey());
			getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.setLanguageId(langId);
			Set<Long> thematicQuestionIds = new HashSet<>();
			getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.setRoleId((roleId == null || !roleSpecificContent.existsByCommunityIdAndRoleId(commWiseMap.getKey(), roleId)) ? null : roleId);
			if ("fee5c0c217af285485abb2e583cb806c".equals(commWiseMap.getKey())
					&& selectedOption != null
					&& !selectedOption.isEmpty()) {
				// fetch thematic question ids with optionMap
				Query thematicQuery = new Query();
				thematicQuery.addCriteria(Criteria.where("communityId").is("fee5c0c217af285485abb2e583cb806c")
						.and("commonIdentifier").regex("Thematic area"));
				

				List<ServiceQuestions> thematicQuestions = mongoTemplate.find(thematicQuery,
						ServiceQuestions.class);

				thematicQuestionIds = thematicQuestions.stream().map(ServiceQuestions::getServiceQuestionId)
						.collect(Collectors.toSet());
			}
			List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdResponseList = getServiceAnalysisByCommunityIdWithGlobalFilters(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest, userDTO,thematicQuestionIds,selectedOption);
			 Map<Long, String> healthWorkerMap = 
		                userServiecImplHelper.fetchHealthWorkerData(getApplicantByFilterRequest); 
			
			Map<Long, GetApplicantByFilterResponse> userApplication = new HashMap<>();
			for (GetApplicantByFilterResponse response : list) {
				userApplication.put(response.getUserId(), response);
			}

			Long serviceId = null;

			try {
				String filePath = excelGenerationUtil.analyticsExcelGeneration(userApplication, getServiceAnalysisByCommunityIdResponseList, commWiseMap.getKey(), langId, scheduledFlag, getApplicantByFilterRequest.getRoleId(),thematicQuestionIds,selectedOption,
	                    healthWorkerMap );
				logger.error("Service Analytics Excel Generate for:" + commWiseMap.getKey() + "-" + langId);
			} catch (Exception e) {
				logger.error(e);
				logger.error("Service Analytics Excel Not Generated for:" + commWiseMap.getKey() + "-" + langId);
			}


		}
	}

	@Override
	public ServiceDependentQuestions getServiceSubQuestionId(Long serviceQuestionId, String responseValue, Long languageId, Long dependentSubQuestionId) {
		ServiceDependentQuestions responseData = new ServiceDependentQuestions();
		try {
			responseData = serviceDependentQuestionsRepository.findByQuestionIdAndSelectedOptionAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderByIdAsc(serviceQuestionId, responseValue,
					languageId, dependentSubQuestionId);
			return responseData;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}


	public List<CaseSetForService> getCaseListAfterRegistrationGlobalFilter(List<CaseSetForService> caseList, String communityId, Entry<Long, List<String>> currentFilter) {
		List<CaseSetForService> casesAfterFilters = new ArrayList<>();
		for (CaseSetForService currentUser : caseList) {
			UserRegistrationInfo info = userRegistrationInfoRepository.findByUserIdAndCommunityId(currentUser.getUserId(), communityId);
			if (info != null && info.getRegistrationInfoList() != null && info.getRegistrationInfoList().getRegistrationInfo() != null) {
				for (RegistrationInfo currentInfo : info.getRegistrationInfoList().getRegistrationInfo()) {

					for (String currentOption : currentFilter.getValue()) {

						if ((long) currentInfo.getQuestionId() == (long) currentFilter.getKey()) {
							if ((currentInfo.getOptionMap() != null && !currentInfo.getOptionMap().isEmpty() && currentInfo.getResponse() != null && !currentInfo.getResponse().isEmpty() && currentInfo.getResponse().get(0) != null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0))) != null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0))).equalsIgnoreCase(currentOption))
									|| (currentInfo.getDependentQuestionsList() != null && !currentInfo.getDependentQuestionsList().isEmpty() && containsDependentResponse(currentInfo.getDependentQuestionsList(), currentOption))) {
								if (!casesAfterFilters.contains(currentUser)) {
									casesAfterFilters.add(currentUser);
								}
							}

						}
					}


				}

			}
		}
		caseList = casesAfterFilters;

		return caseList;
	}


	public List<CaseSetForService> getCaseListAfterRoleSpecificFilters(List<CaseSetForService> caseList, RoleSpecificFilters roleSpecificFilters, String communityId) {

		if (roleSpecificFilters.getRegistationFilter() != null) {

			Map<Long, List<String>> options = new HashMap<>();

			for (RegistrationFilter currentFilter : roleSpecificFilters.getRegistationFilter()) {
				if (options.containsKey((long) currentFilter.getQuestionId())) {
					List<String> optionMap = options.get((long) currentFilter.getQuestionId());
					optionMap.add(currentFilter.getOption());
					options.put((long) currentFilter.getQuestionId(), optionMap);
				} else {
					List<String> optionMap = new ArrayList<>();
					optionMap.add(currentFilter.getOption());
					options.put((long) currentFilter.getQuestionId(), optionMap);
				}
			}

			List<CaseSetForService> caseSetServiceListAfterRegistrationFilter = new ArrayList<CaseSetForService>();

			for (Entry<Long, List<String>> currentFilter : options.entrySet()) {
				caseSetServiceListAfterRegistrationFilter = getCaseListAfterRegistrationRoleSpecificFilter(caseList, communityId, currentFilter);
				caseList = caseSetServiceListAfterRegistrationFilter;

			}


		}
		return caseList;
	}


	public List<CaseSetForService> getCaseListAfterRegistrationRoleSpecificFilter(List<CaseSetForService> caseList, String communityId, Entry<Long, List<String>> currentFilter) {
		List<CaseSetForService> casesAfterFilters = new ArrayList<>();
		for (CaseSetForService currentUser : caseList) {
			UserRegistrationInfo info = userRegistrationInfoRepository.findByUserIdAndCommunityId(currentUser.getId(), communityId);
			if (info != null && info.getRegistrationInfoList() != null && info.getRegistrationInfoList().getRegistrationInfo() != null) {
				for (RegistrationInfo currentInfo : info.getRegistrationInfoList().getRegistrationInfo()) {
					for (String currentOption : currentFilter.getValue()) {

						if ((long) currentInfo.getQuestionId() == (long) currentFilter.getKey()) {
							if (currentInfo.getResponse() != null && !currentInfo.getResponse().isEmpty() && currentInfo.getResponse().get(0) != null && currentInfo.getResponse().get(0).equalsIgnoreCase(currentOption)) {
								if (!casesAfterFilters.contains(currentUser)) {
									casesAfterFilters.add(currentUser);
								}
							}

						}
					}


				}

			}
		}
		caseList = casesAfterFilters;

		return caseList;
	}


	private Integer getIndexServiceIndicatorData(Long questionId,
												 List<ServiceIndicatorQuestionData> serviceIndicatorQuestionDataList) {
		Integer index = null;
		Integer count = 0;
		try {
			for (ServiceIndicatorQuestionData serviceIndicatorQuestionData : serviceIndicatorQuestionDataList) {
				if (questionId.equals(Long.valueOf(serviceIndicatorQuestionData.getQuestionId()))) {
					index = count;
					break;
				}
				count++;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return index;
	}


	@Override
	public GetParentChildQuestionDataResponse getParentChildQuestionData(
			GetParentChildQuestionDataRequest getParentChildQuestionDataRequest, UserDTO userDTO) {
		try {
			if (getParentChildQuestionDataRequest.getCommunityId() != null) {
				GetParentChildQuestionDataResponse getParentChildQuestionDataResponse = new GetParentChildQuestionDataResponse();
				LinkedList<Map<Long, Map<Long, LinkedList<ServiceQuestionIndicatorData>>>> parentChildQuestionDataMapList = new LinkedList<>();
				LinkedList<ServiceQuestionIndicatorData> serviceParentChildQuestionIds = new LinkedList<>();
				List<MasterService> masterServiceList = new ArrayList<>();
				Map<Long, LinkedList<ServiceQuestionIndicatorData>> serviceLanguageWiseParentChildQuestionDataMap = new HashMap<>();
				Map<Long, Map<Long, LinkedList<ServiceQuestionIndicatorData>>> parentChildQuestionDataMap = new HashMap<>();
				Set<Long> uniqueMasterServiceIds = new HashSet<>();
				LinkedList<Map<Long, LinkedList<ServiceQuestionIndicatorData>>> serviceLanguageWiseParentChildQuestionDataMapList = new LinkedList<>();
				masterServiceList = masterServiceRepository.findByCommunityIdAndIsActiveIsTrueOrderByServiceIdAsc(getParentChildQuestionDataRequest.getCommunityId());
				for (MasterService masterService : masterServiceList)
					uniqueMasterServiceIds.add(masterService.getServiceId());


				if (uniqueMasterServiceIds != null && uniqueMasterServiceIds.size() > 0) {
					for (Long uniqueMasterService : uniqueMasterServiceIds) {
						serviceLanguageWiseParentChildQuestionDataMapList = new LinkedList<>();
						parentChildQuestionDataMap = new HashMap<>();
						serviceLanguageWiseParentChildQuestionDataMap = new HashMap<>();
						List<CommunityLanguageLinking> communityLanguageLinkingList = communityRepository.findById(getParentChildQuestionDataRequest.getCommunityId()).get().getCommunityLanguageLinking();
						if (communityLanguageLinkingList != null && communityLanguageLinkingList.size() > 0) {
							for (CommunityLanguageLinking communityLanguageLinking : communityLanguageLinkingList) {
								serviceParentChildQuestionIds = new LinkedList<>();
								parentChildQuestionDataMap = new HashMap<>();
								if (masterServiceList != null && masterServiceList.size() > 0) {
									serviceParentChildQuestionIds = getParentChildQuestionIds(getParentChildQuestionDataRequest.getCommunityId(), uniqueMasterService, communityLanguageLinking.getLanguageId());
									serviceLanguageWiseParentChildQuestionDataMap.put(communityLanguageLinking.getLanguageId(), serviceParentChildQuestionIds);
								}
							}
							serviceLanguageWiseParentChildQuestionDataMapList.add(serviceLanguageWiseParentChildQuestionDataMap);
							parentChildQuestionDataMap.put(uniqueMasterService, serviceLanguageWiseParentChildQuestionDataMap);
						}
						parentChildQuestionDataMapList.add(parentChildQuestionDataMap);
					}
					getParentChildQuestionDataResponse.setParentChildQuestionData(parentChildQuestionDataMapList);
				}
				return getParentChildQuestionDataResponse;
			}
			throw new NotFoundException((ErrorMessages.INCORRECT_INPUT_PARAMETERS));
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private LinkedList<ServiceQuestionIndicatorData> getParentChildQuestionIds(String communityId, Long serviceId, Long languageId) {
		LinkedList<ServiceQuestionIndicatorData> serviceQuestionIndicatorDataList = new LinkedList<>();
		ServiceQuestionIndicatorData serviceQuestionIndicatorData = new ServiceQuestionIndicatorData();
		try {
			List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
					.findByCommunityIdAndServiceIdAndLanguageIdAndIsActiveTrueOrderByServiceQuestionId(communityId,
							serviceId, languageId);

			for (ServiceQuestions serviceQuestions : serviceQuestionsList) {
				if (serviceQuestions.getType().equalsIgnoreCase("radio")
						|| serviceQuestions.getType().equalsIgnoreCase("checkbox")
						|| serviceQuestions.getType().equalsIgnoreCase("dropdown")) {

					serviceQuestionIndicatorData = new ServiceQuestionIndicatorData();

					serviceQuestionIndicatorData.setQuestionId(serviceQuestions.getServiceQuestionId());
					serviceQuestionIndicatorData.setOptionMap(getOptionMap(serviceQuestions.getOptionMap()));
					serviceQuestionIndicatorData.setIsActive(Boolean.TRUE);

					serviceQuestionIndicatorDataList.add(serviceQuestionIndicatorData);

					List<ServiceDependentQuestions> serviceDependentQuestionList = serviceDependentQuestionsRepository.findByQuestionIdAndLanguageIdAndIsActiveTrueOrderByIdAsc(serviceQuestions.getServiceQuestionId(), languageId);

					if (serviceDependentQuestionList != null && serviceDependentQuestionList.size() > 0) {
						for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionList) {

							if (serviceDependentQuestions.getType().equalsIgnoreCase("radio")
									|| serviceDependentQuestions.getType().equalsIgnoreCase("checkbox")
									|| serviceDependentQuestions.getType().equalsIgnoreCase("dropdown")) {

								serviceQuestionIndicatorData = new ServiceQuestionIndicatorData();

								serviceQuestionIndicatorData.setQuestionId(serviceDependentQuestions.getId());
								serviceQuestionIndicatorData.setOptionMap(getOptionMap(serviceDependentQuestions.getOptionMap()));
								serviceQuestionIndicatorData.setIsActive(Boolean.TRUE);

								serviceQuestionIndicatorDataList.add(serviceQuestionIndicatorData);

							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return serviceQuestionIndicatorDataList;
	}

	private LinkedHashMap<String, Integer> getOptionMap(Map<String, String> optionMap) {
		LinkedHashMap<String, Integer> optionHashMap = new LinkedHashMap<>();
		try {
			for (Entry<String, String> entry : optionMap.entrySet())
				optionHashMap.put(entry.getKey(), 0);
		} catch (Exception e) {
			e.printStackTrace();
			;
		}
		return optionHashMap;
	}

	private Integer findCaseStatusCount(List<CaseSetForService> caseList, String caseStatus) {
		int i = 0;
		for (CaseSetForService currentCase : caseList) {
			if (currentCase.getCaseStatus() != null && currentCase.getCaseStatus().getStatus() != null && currentCase.getCaseStatus().getStatus().equalsIgnoreCase(caseStatus)) {
				i += 1;
			}
		}

		return i;
	}

	@Override
	public ServiceAnalyticsDataResponse getServiceAnalyticsData(ServiceAnalyticsDataRequest serviceAnalyticsDataRequest,
			UserDTO userDTO) {
		ServiceAnalyticsDataResponse serviceAnalyticsDataResponse = new ServiceAnalyticsDataResponse();
		try {
			List<CaseSetForService> userCasesList = new LinkedList<>();

			Map<Long, LinkedList<ServiceParentChildQuestionData>> getParentChildQuestionIds = getParentChildQuestionIdsByCommunityId(
					serviceAnalyticsDataRequest.getCommunityId(), serviceAnalyticsDataRequest.getKeyIdentifier());

			Map<Long, String> masterServiceMap = new LinkedHashMap<>();
			LinkedList<ServiceQuestionResponseData> serviceQuestionResponseDataList = new LinkedList<>();

			if (getParentChildQuestionIds.size() > 0)
				serviceAnalyticsDataResponse.setQuestionIds(getParentChildQuestionIds);

			if (serviceAnalyticsDataRequest.getRoleId() != null
					&& roleSpecificContentRepository.existsByCommunityIdAndRoleId(
							serviceAnalyticsDataRequest.getCommunityId(), serviceAnalyticsDataRequest.getRoleId())
					&& serviceAnalyticsDataRequest.getIsDefaultFilters()) {
				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(
						serviceAnalyticsDataRequest.getRoleId(), serviceAnalyticsDataRequest.getCommunityId());
				FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
				JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
				if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
					filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData,
							serviceAnalyticsDataRequest.getCommunityId());
					if (filterCriteriaBasedOnLocations != null) {
						globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
					} else {
						globalFilters.setLocationFilters(null);
					}
				}
				serviceAnalyticsDataRequest.setGlobalFilters(globalFilters);
			}

			if (serviceAnalyticsDataRequest.getRoleId() != null
					&& roleSpecificContentRepository.existsByCommunityIdAndRoleId(
							serviceAnalyticsDataRequest.getCommunityId(), serviceAnalyticsDataRequest.getRoleId())
					&& !serviceAnalyticsDataRequest.getIsDefaultFilters()) {
				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(
						serviceAnalyticsDataRequest.getRoleId(), serviceAnalyticsDataRequest.getCommunityId());
				GlobalFilters aggregatedGlobalFilter = globalFiltersUtil.globalFiltersAggregation(globalFilters,
						serviceAnalyticsDataRequest.getGlobalFilters());
				FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
				JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
				if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
					filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData,
							serviceAnalyticsDataRequest.getCommunityId());
					if (filterCriteriaBasedOnLocations != null) {
						aggregatedGlobalFilter.setLocationFilters(filterCriteriaBasedOnLocations);
					} else {
						aggregatedGlobalFilter.setLocationFilters(null);
					}
				}
				serviceAnalyticsDataRequest.setGlobalFilters(aggregatedGlobalFilter);
			}

			Query query = new Query();
			query.addCriteria(Criteria.where("communityId")
			        .is(serviceAnalyticsDataRequest.getCommunityId()));
			query.addCriteria(Criteria.where("isActive").is(true));
			if(serviceAnalyticsDataRequest.getGlobalFilters()!=null){
				GlobalFilters globalFilters = serviceAnalyticsDataRequest.getGlobalFilters();
			if (serviceAnalyticsDataRequest.getGlobalFilters() != null
					&& serviceAnalyticsDataRequest.getGlobalFilters().getDateFilter() != null) {
				
				query.addCriteria(Criteria.where("createdDate").gte(
				        serviceAnalyticsDataRequest.getGlobalFilters().getDateFilter().getFrom())
				        .lte(serviceAnalyticsDataRequest.getGlobalFilters().getDateFilter().getTo()));
			}
			

			// 2️⃣ caseStatusFilter
			if (globalFilters.getCaseStatusFilter() != null && !globalFilters.getCaseStatusFilter().isEmpty()) {
			    query.addCriteria(Criteria.where("caseStatus.status").in(globalFilters.getCaseStatusFilter()));
			}

			// 3️⃣ nearmeFilters
			if (globalFilters.getNearmeFilters() != null && !serviceAnalyticsDataRequest.getGlobalFilters().getNearmeFilters().isEmpty()) {
			    query.addCriteria(new Criteria().orOperator(
			            Criteria.where("nearmeDetails.id").in(globalFilters.getNearmeFilters()),
			            Criteria.where("nearmeCaseIdDetails.id").in(globalFilters.getNearmeFilters())
			    ));
			}
			FilterCriteriaBasedOnLocations locationFilters =
			        serviceAnalyticsDataRequest.getGlobalFilters().getLocationFilters();

			if (locationFilters != null) {
			    List<Criteria> locationCriteria = new ArrayList<>();

			    if (locationFilters.getCountry() != null && !locationFilters.getCountry().isEmpty()) {
			        locationCriteria.add(Criteria.where("locationDetails.country")
			                .in(locationFilters.getCountry()));
			    }
			    if (locationFilters.getProvince() != null && !locationFilters.getProvince().isEmpty()) {
			        locationCriteria.add(Criteria.where("locationDetails.province")
			                .in(locationFilters.getProvince()));
			    }
			    if (locationFilters.getDistrict() != null && !locationFilters.getDistrict().isEmpty()) {
			        locationCriteria.add(Criteria.where("locationDetails.district")
			                .in(locationFilters.getDistrict()));
			    }

			    if (!locationCriteria.isEmpty()) {
			        query.addCriteria(new Criteria().andOperator(locationCriteria.toArray(new Criteria[0])));
			    }
			}

			List<Criteria> criteriaList = new ArrayList<>();
			applyServiceFilterForFacility(
					globalFilters,
			        criteriaList, true
			    );
			if (!criteriaList.isEmpty()) {
				Criteria overAllCriteria = new Criteria();
				overAllCriteria.andOperator(criteriaList.toArray(new Criteria[criteriaList.size()]));
				 query.addCriteria(overAllCriteria);
			}
			
			serviceAnalyticsDataRequest.getGlobalFilters().setLocationFilters(null);
			serviceAnalyticsDataRequest.getGlobalFilters().setNearmeFilters(null);
			serviceAnalyticsDataRequest.getGlobalFilters().setCaseStatusFilter(null);
			
		}

			// apply County/SubCounty/Facility via your existing checkforFilter
			Set<Long> filteredUsers = resolveFilteredUsersViaCheckForFilter(serviceAnalyticsDataRequest);
			if (!filteredUsers.isEmpty()) {
//				userCasesList = userCasesList.stream()
//						.filter(cs -> cs.getUserId() != null && filteredUsers.contains(cs.getUserId()))
//						.collect(Collectors.toCollection(LinkedList::new));
				query.addCriteria(Criteria.where("userId").in(filteredUsers));
			}
			query.with(Sort.by(Sort.Direction.DESC, "_id"));
			userCasesList = mongoTemplate.find(query, CaseSetForService.class);
			
			if (serviceAnalyticsDataRequest.getGlobalFilters() != null) {
				userCasesList = getCaseListAfterGlobalFilters(userCasesList,
						serviceAnalyticsDataRequest.getGlobalFilters(), serviceAnalyticsDataRequest.getCommunityId());
			}

			
			
			if (Objects.nonNull(userCasesList) && serviceAnalyticsDataRequest.getLimitFlag()) {
				if (serviceAnalyticsDataRequest.getLimitTo() > userCasesList.size()
						|| serviceAnalyticsDataRequest.getLimitTo() == userCasesList.size()) {
					userCasesList = userCasesList.subList(serviceAnalyticsDataRequest.getLimitFrom(),
							userCasesList.size());
				} else {
					userCasesList = userCasesList.subList(serviceAnalyticsDataRequest.getLimitFrom(),
							serviceAnalyticsDataRequest.getLimitTo());
				}
			}

			List<MasterService> masterServiceList = masterServiceRepository
					.findByCommunityIdAndLanguageIdAndIsActiveTrue(serviceAnalyticsDataRequest.getCommunityId(),
							serviceAnalyticsDataRequest.getSelectedLanguageId());

			for (MasterService masterService : masterServiceList) {
				if (masterService.getLanguageId().equals(serviceAnalyticsDataRequest.getSelectedLanguageId()))
					masterServiceMap.put(masterService.getServiceId(), masterService.getName());
			}

			if (userCasesList != null && userCasesList.size() > 0) {
				for (CaseSetForService caseSetForService : userCasesList) {
					ServiceQuestionResponseData serviceQuestionResponseData = new ServiceQuestionResponseData();
					serviceQuestionResponseData.setServiceId(caseSetForService.getServiceId());
					serviceQuestionResponseData.setServiceName(masterServiceMap.get(caseSetForService.getServiceId()));
					serviceQuestionResponseData.setUserId(caseSetForService.getUserId());
					serviceQuestionResponseData.setChannelType(caseSetForService.getCommunicationDetails() != null
							&& caseSetForService.getCommunicationDetails().getChannel() != null
									? caseSetForService.getCommunicationDetails().getChannel()
									: "Mobile App");
					serviceQuestionResponseData.setCreatedDate(String.valueOf(caseSetForService.getCreatedDate()));
					LinkedList<LinkedHashMap<Long, LinkedList<String>>> serviceResponses = getSingleServiceData(
							caseSetForService);
					serviceQuestionResponseData.setServiceResponses(serviceResponses);
					serviceQuestionResponseData.setHealthWorkerId(
							caseSetForService.getHealthWorkerId() != null ? caseSetForService.getHealthWorkerId()
									: null);
					serviceQuestionResponseDataList.add(serviceQuestionResponseData);
				}
			}
			serviceAnalyticsDataResponse.setServiceQuestionResponseData(serviceQuestionResponseDataList);

//			List<CaseSetForService> countOfServiceRaised = caseSetServiceRepository
//					.findByCommunityIdAndIsActiveTrueAndUserIdNotNullOrderByIdDesc(
//							serviceAnalyticsDataRequest.getCommunityId());
//			serviceAnalyticsDataResponse.setServiceQuestionResponseDataSize(countOfServiceRaised.size());
			
			long count = caseSetServiceRepository
				    .countByCommunityIdAndIsActiveTrueAndUserIdNotNull(serviceAnalyticsDataRequest.getCommunityId());
				serviceAnalyticsDataResponse.setServiceQuestionResponseDataSize((int) count);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return serviceAnalyticsDataResponse;
	}

	private Map<Long, LinkedList<ServiceParentChildQuestionData>> getParentChildQuestionIdsByCommunityId(
			String communityId, String keyIdentifier) {
		Map<Long, LinkedList<ServiceParentChildQuestionData>> languageWiseQuestionIds = new LinkedHashMap<>();
		LinkedList<ServiceParentChildQuestionData> serviceParentChildQuestionDataList = new LinkedList<>();
		ServiceParentChildQuestionData serviceParentChildQuestionData = new ServiceParentChildQuestionData();
		try {
			List<CommunityLanguageLinking> communityLanguages = communityRepository.findById(communityId).get()
					.getCommunityLanguageLinking();
			for (CommunityLanguageLinking languageId : communityLanguages) {
				serviceParentChildQuestionDataList = new LinkedList<>();
				Query parentLevelQuestionQuery = new Query(Criteria.where("communityId").is(communityId))
						.addCriteria(Criteria.where("languageId").is(languageId.getLanguageId()))
						.addCriteria(Criteria.where("isActive").is(true));

				if (keyIdentifier != null) {
					parentLevelQuestionQuery.addCriteria(Criteria.where("commonIdentifier").regex(keyIdentifier));
				}
				parentLevelQuestionQuery.with(Sort.by(Sort.Direction.ASC, "_id"));
				// List<ServiceQuestions> serviceQuestionsList =
				// serviceQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(communityId,
				// languageId.getLanguageId());
				List<ServiceQuestions> serviceQuestionsList = mongoTemplate.find(parentLevelQuestionQuery,
						ServiceQuestions.class);
				if (serviceQuestionsList != null && serviceQuestionsList.size() > 0) {
					for (ServiceQuestions serviceQuestion : serviceQuestionsList) {
						serviceParentChildQuestionData = new ServiceParentChildQuestionData();
						serviceParentChildQuestionData.setQuestionId(serviceQuestion.getServiceQuestionId());
						serviceParentChildQuestionData.setQuestionName(
								serviceQuestion.getQuestion() != null ? serviceQuestion.getQuestion() : "");
						serviceParentChildQuestionData.setOptionMap(
								serviceQuestion.getOptionMap() != null ? serviceQuestion.getOptionMap() : null);
						serviceParentChildQuestionData.setOptionLabel(
								serviceQuestion.getOptionLabelMap() != null ? serviceQuestion.getOptionLabelMap()
										: null);
						serviceParentChildQuestionData
								.setQuestionType(serviceQuestion.getType() != null ? serviceQuestion.getType() : "");
						serviceParentChildQuestionData.setCommonIdentifier(
								serviceQuestion.getCommonIdentifier() != null ? serviceQuestion.getCommonIdentifier()
										: "");
						serviceParentChildQuestionData.setChartTitle(serviceQuestion.getChartTitle());
						serviceParentChildQuestionDataList.add(serviceParentChildQuestionData);
						Query query = new Query(Criteria.where("questionId").is(serviceQuestion.getServiceQuestionId()))
								.addCriteria(Criteria.where("languageId").is(languageId.getLanguageId()))
								.addCriteria(Criteria.where("isActive").is(true))
								.addCriteria(new Criteria().orOperator(
										Criteria.where("dependentSubQuestionId").exists(false),
										Criteria.where("dependentSubQuestionId").is(0)));

						if (keyIdentifier != null)
							query.addCriteria(Criteria.where("commonIdentifier").regex(keyIdentifier));

						List<ServiceDependentQuestions> serviceDependentQuestionList = mongoTemplate.find(query,
								ServiceDependentQuestions.class);
						if (serviceDependentQuestionList != null && serviceDependentQuestionList.size() > 0) {
							LinkedList<ServiceParentChildQuestionData> dependentQuestionIds = getDependentQuestionIds(
									serviceDependentQuestionList, languageId.getLanguageId(),
									serviceParentChildQuestionData, keyIdentifier);
							serviceParentChildQuestionDataList.addAll(dependentQuestionIds);
						}
					}
				}
				languageWiseQuestionIds.put(languageId.getLanguageId(), serviceParentChildQuestionDataList);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return languageWiseQuestionIds;
	}

	private LinkedList<ServiceParentChildQuestionData> getDependentQuestionIds(
			List<ServiceDependentQuestions> serviceDependentQuestionList, Long languageId,
			ServiceParentChildQuestionData serviceParentChildQuestionData, String keyIdentifier) {
		LinkedList<ServiceParentChildQuestionData> depQuesIds = new LinkedList<>();
		LinkedList<ServiceParentChildQuestionData> childLevelDepQuesIds = new LinkedList<>();
		ServiceParentChildQuestionData depServiceParentChildQuestionData = new ServiceParentChildQuestionData();
		ServiceParentChildQuestionData depQuesServiceParentChildQuestionData = new ServiceParentChildQuestionData();
		try {
			if (serviceDependentQuestionList != null && serviceDependentQuestionList.size() > 0) {
				for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionList) {
					if (serviceDependentQuestions.getSubQuestionId() != null
							&& serviceDependentQuestions.getSubQuestionId() > 0L
							&& (serviceDependentQuestions.getType().equalsIgnoreCase("radio")
									|| serviceDependentQuestions.getType().equalsIgnoreCase("checkbox")
									|| serviceDependentQuestions.getType().equalsIgnoreCase("dropdown"))) {
						depServiceParentChildQuestionData = new ServiceParentChildQuestionData();
						depQuesServiceParentChildQuestionData = new ServiceParentChildQuestionData();
						depServiceParentChildQuestionData.setQuestionId(serviceDependentQuestions.getId());
						depServiceParentChildQuestionData
								.setQuestionName(serviceDependentQuestions.getQuestion() != null
										? serviceDependentQuestions.getQuestion()
										: "");
						depServiceParentChildQuestionData.setOptionMap(serviceDependentQuestions.getOptionMap() != null
								? serviceDependentQuestions.getOptionMap()
								: null);
						depServiceParentChildQuestionData
								.setOptionLabel(serviceDependentQuestions.getOptionLabelMap() != null
										? serviceDependentQuestions.getOptionLabelMap()
										: null);
						depServiceParentChildQuestionData.setQuestionType(
								serviceDependentQuestions.getType() != null ? serviceDependentQuestions.getType() : "");
						depServiceParentChildQuestionData
								.setParentQuestionId(serviceParentChildQuestionData.getQuestionId() != null
										? serviceParentChildQuestionData.getQuestionId()
										: null);
						depServiceParentChildQuestionData
								.setSelectedOption(serviceDependentQuestions.getSelectedOption() != null
										? serviceDependentQuestions.getSelectedOption()
										: null);
						depServiceParentChildQuestionData
								.setParentOptionLabelMap(serviceParentChildQuestionData.getOptionLabel() != null
										? serviceParentChildQuestionData.getOptionLabel()
										: null);
						depServiceParentChildQuestionData
								.setCommonIdentifier(serviceDependentQuestions.getCommonIdentifier() != null
										? serviceDependentQuestions.getCommonIdentifier()
										: null);
						depServiceParentChildQuestionData.setChartTitle(serviceDependentQuestions.getChartTitle());
						depQuesServiceParentChildQuestionData = depServiceParentChildQuestionData;
						depQuesIds.add(depServiceParentChildQuestionData);

						Query query = new Query(Criteria.where("dependentSubQuestionId")
								.is(serviceDependentQuestions.getSubQuestionId()))
								.addCriteria(Criteria.where("languageId").is(languageId))
								.addCriteria(Criteria.where("isActive").is(true));

						if (keyIdentifier != null)
							query.addCriteria(Criteria.where("commonIdentifier").regex(keyIdentifier));
						List<ServiceDependentQuestions> serviceDependentQuestionsList = mongoTemplate.find(query,
								ServiceDependentQuestions.class);
						// List<ServiceDependentQuestions> serviceDependentQuestionsList =
						// serviceDependentQuestionsRepository.findByDependentSubQuestionIdAndLanguageIdAndIsActiveIsTrue(serviceDependentQuestions.getSubQuestionId(),
						// languageId);
						if (serviceDependentQuestionsList != null && serviceDependentQuestionsList.size() > 0) {
							for (ServiceDependentQuestions serviceDepques : serviceDependentQuestionsList) {
								if (serviceDepques.getType().equalsIgnoreCase("radio")
										|| serviceDepques.getType().equalsIgnoreCase("checkbox")
										|| serviceDepques.getType().equalsIgnoreCase("dropdown")) {
									depServiceParentChildQuestionData = new ServiceParentChildQuestionData();
									depServiceParentChildQuestionData.setQuestionId(serviceDepques.getId());
									depServiceParentChildQuestionData.setQuestionName(
											serviceDepques.getQuestion() != null ? serviceDepques.getQuestion() : "");
									depServiceParentChildQuestionData.setOptionMap(
											serviceDepques.getOptionMap() != null ? serviceDepques.getOptionMap()
													: null);
									depServiceParentChildQuestionData
											.setOptionLabel(serviceDepques.getOptionLabelMap() != null
													? serviceDepques.getOptionLabelMap()
													: null);
									depServiceParentChildQuestionData.setQuestionType(
											serviceDepques.getType() != null ? serviceDepques.getType() : "");
									depServiceParentChildQuestionData.setParentQuestionId(
											depQuesServiceParentChildQuestionData.getQuestionId() != null
													? depQuesServiceParentChildQuestionData.getQuestionId()
													: null);
									depServiceParentChildQuestionData
											.setSelectedOption(serviceDepques.getSelectedOption() != null
													? serviceDepques.getSelectedOption()
													: null);
									depServiceParentChildQuestionData.setParentOptionLabelMap(
											depQuesServiceParentChildQuestionData.getOptionLabel() != null
													? depQuesServiceParentChildQuestionData.getOptionLabel()
													: null);
									depServiceParentChildQuestionData
											.setCommonIdentifier(serviceDepques.getCommonIdentifier() != null
													? serviceDepques.getCommonIdentifier()
													: null);
									depServiceParentChildQuestionData.setChartTitle(serviceDepques.getChartTitle());
									depQuesIds.add(depServiceParentChildQuestionData);
									if (serviceDepques.getSubQuestionId() != null
											&& serviceDependentQuestions.getSubQuestionId() > 0L) {
										childLevelDepQuesIds = addChildLevelData(serviceDepques.getSubQuestionId(),
												languageId, new LinkedList<>(), depServiceParentChildQuestionData,
												keyIdentifier);
										if (childLevelDepQuesIds.size() > 0)
											depQuesIds.addAll(childLevelDepQuesIds);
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
		return depQuesIds;
	}

	private LinkedList<ServiceParentChildQuestionData> addChildLevelData(Long subQuestionId, Long languageId,
			LinkedList<ServiceParentChildQuestionData> depQuesIds,
			ServiceParentChildQuestionData depquesServiceParentChildQuestionData, String keyIdentifier) {
		try {
			ServiceParentChildQuestionData depServiceParentChildQuestionData = new ServiceParentChildQuestionData();
			Query query = new Query(Criteria.where("dependentSubQuestionId").is(subQuestionId))
					.addCriteria(Criteria.where("languageId").is(languageId))
					.addCriteria(Criteria.where("isActive").is(true));

			if (keyIdentifier != null)
				query.addCriteria(Criteria.where("commonIdentifier").regex(keyIdentifier));
			List<ServiceDependentQuestions> serviceDependentQuestionsList = mongoTemplate.find(query,
					ServiceDependentQuestions.class);
			// List<ServiceDependentQuestions> serviceDependentQuestionsList =
			// serviceDependentQuestionsRepository.findByDependentSubQuestionIdAndLanguageIdAndIsActiveIsTrue(subQuestionId,
			// languageId);
			if (serviceDependentQuestionsList != null && serviceDependentQuestionsList.size() > 0) {
				for (ServiceDependentQuestions serviceDepques : serviceDependentQuestionsList) {
					if (serviceDepques.getType().equalsIgnoreCase("radio")
							|| serviceDepques.getType().equalsIgnoreCase("checkbox")
							|| serviceDepques.getType().equalsIgnoreCase("dropdown")) {
						depServiceParentChildQuestionData = new ServiceParentChildQuestionData();
						depServiceParentChildQuestionData.setQuestionId(serviceDepques.getId());
						depServiceParentChildQuestionData.setQuestionName(
								serviceDepques.getQuestion() != null ? serviceDepques.getQuestion() : "");
						depServiceParentChildQuestionData.setOptionMap(
								serviceDepques.getOptionMap() != null ? serviceDepques.getOptionMap() : null);
						depServiceParentChildQuestionData.setOptionLabel(
								serviceDepques.getOptionLabelMap() != null ? serviceDepques.getOptionLabelMap() : null);
						depServiceParentChildQuestionData
								.setQuestionType(serviceDepques.getType() != null ? serviceDepques.getType() : "");
						depServiceParentChildQuestionData
								.setParentQuestionId(depquesServiceParentChildQuestionData.getQuestionId() != null
										? depquesServiceParentChildQuestionData.getQuestionId()
										: null);
						depServiceParentChildQuestionData.setSelectedOption(
								serviceDepques.getSelectedOption() != null ? serviceDepques.getSelectedOption() : null);
						depServiceParentChildQuestionData
								.setParentOptionLabelMap(depquesServiceParentChildQuestionData.getOptionLabel() != null
										? depquesServiceParentChildQuestionData.getOptionLabel()
										: null);
						depServiceParentChildQuestionData.setCommonIdentifier(
								serviceDepques.getCommonIdentifier() != null ? serviceDepques.getCommonIdentifier()
										: null);
						depServiceParentChildQuestionData.setChartTitle(
								serviceDepques.getChartTitle() != null ? serviceDepques.getChartTitle() : null);
						depQuesIds.add(depServiceParentChildQuestionData);
						if (serviceDepques.getSubQuestionId() != null && serviceDepques.getSubQuestionId() > 0L) {
							addChildLevelData(serviceDepques.getSubQuestionId(), languageId, depQuesIds,
									depServiceParentChildQuestionData, keyIdentifier);
						}
					}
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return depQuesIds;
	}

//	private LinkedList<LinkedHashMap<Long, LinkedList<String>>> getSingleServiceData(
//			CaseSetForService caseSetForService) {
//		LinkedList<LinkedHashMap<Long, LinkedList<String>>> mainServiceData = new LinkedList<>();
//		LinkedHashMap<Long, LinkedList<String>> parentQuestionData = new LinkedHashMap<>();
//		LinkedHashMap<Long, LinkedList<String>> childQuestionData = new LinkedHashMap<>();
//		LinkedList<LinkedHashMap<Long, LinkedList<String>>> depqServiceData = new LinkedList<LinkedHashMap<Long, LinkedList<String>>>();
//		LinkedList<String> parentResponseData = new LinkedList<>();
//		try {
//			if (caseSetForService != null && caseSetForService.getServiceId() != null
//					&& caseSetForService.getQuestionResponse() != null
//					&& caseSetForService.getQuestionResponse().size() > 0) {
//				for (QuestionResponse questionResponse : caseSetForService.getQuestionResponse()) {
//					parentQuestionData = new LinkedHashMap<>();
//					parentResponseData = new LinkedList<>();
//					if (questionResponse.getResponse() != null && questionResponse.getResponse().getValue() != null
//							&& questionResponse.getResponse().getValue().size() > 0) {
//						for (int j = 0; j < questionResponse.getResponse().getValue().size(); j++) {
//							parentResponseData.add(String.valueOf(questionResponse.getResponse().getValue().get(j)));
//						}
//						if (Objects.nonNull(questionResponse.getId())) {
//							parentQuestionData.put(questionResponse.getId(), parentResponseData);
//							mainServiceData.add(parentQuestionData);
//						}
//					}
//					if (questionResponse.getDependentQuestionResponse() != null
//							&& questionResponse.getDependentQuestionResponse().size() > 0) {
//						depqServiceData = getServiceIdsDependentQuestionIdsForAnalytics(
//								questionResponse.getDependentQuestionResponse(),
//								new LinkedList<LinkedHashMap<Long, LinkedList<String>>>());
//						for (int j = 0; j < depqServiceData.size(); j++) {
//							childQuestionData = depqServiceData.get(j);
//							if (childQuestionData != null) {
//								mainServiceData.add(childQuestionData);
//							}
//						}
//					}
//				}
//			}
//
//		} catch (Exception e) {
//			e.printStackTrace();
//			;
//		}
//		return mainServiceData;
//	}
	
	private LinkedList<LinkedHashMap<Long, LinkedList<String>>> getSingleServiceData(
	        CaseSetForService caseSetForService) {
	    LinkedList<LinkedHashMap<Long, LinkedList<String>>> mainServiceData = new LinkedList<>();

	    if (caseSetForService == null || caseSetForService.getServiceId() == null
	            || caseSetForService.getQuestionResponse() == null
	            || caseSetForService.getQuestionResponse().isEmpty()) {
	        return mainServiceData;
	    }

	    for (QuestionResponse questionResponse : caseSetForService.getQuestionResponse()) {
	        if (questionResponse == null) continue;

	        Response resp = questionResponse.getResponse();
	        if (resp != null && resp.getValue() != null && !resp.getValue().isEmpty()
	                && questionResponse.getId() != null) {
	            LinkedList<String> parentResponseData = new LinkedList<>();
	            for (Object val : resp.getValue()) {
	                parentResponseData.add(String.valueOf(val));
	            }
	            LinkedHashMap<Long, LinkedList<String>> parentQuestionData = new LinkedHashMap<>();
	            parentQuestionData.put(questionResponse.getId(), parentResponseData);
	            mainServiceData.add(parentQuestionData);
	        }

	        List<QuestionResponse> children = questionResponse.getDependentQuestionResponse();
	        if (children != null && !children.isEmpty()) {
	            LinkedList<LinkedHashMap<Long, LinkedList<String>>> depqServiceData =
	                    getServiceIdsDependentQuestionIdsForAnalytics(children, new LinkedList<>());
	            depqServiceData.stream()
	                    .filter(Objects::nonNull)
	                    .forEach(mainServiceData::add);
	        }
	    }

	    return mainServiceData;
	}

//	private LinkedList<LinkedHashMap<Long, LinkedList<String>>> getServiceIdsDependentQuestionIdsForAnalytics(
//			List<QuestionResponse> dependentQuestionResponse,
//			LinkedList<LinkedHashMap<Long, LinkedList<String>>> depQuestionIdArr) {
//		LinkedHashMap<Long, LinkedList<String>> jsonData = new LinkedHashMap<>();
//		LinkedList<String> responseData = new LinkedList<>();
//		try {
//			if (dependentQuestionResponse != null && dependentQuestionResponse.size() > 0) {
//				for (QuestionResponse depQuestionResponse : dependentQuestionResponse) {
//					jsonData = new LinkedHashMap<>();
//					responseData = new LinkedList<>();
//					if (depQuestionResponse.getResponse().getValue() != null
//							&& depQuestionResponse.getResponse().getValue().size() > 0) {
//						for (int j = 0; j < depQuestionResponse.getResponse().getValue().size(); j++) {
//							responseData.add(String.valueOf(depQuestionResponse.getResponse().getValue().get(j)));
//						}
//						if (Objects.nonNull(depQuestionResponse.getId())) {
//							jsonData.put(depQuestionResponse.getId(), responseData);
//							depQuestionIdArr.add(jsonData);
//						}
//
//					}
//					if (depQuestionResponse.getDependentQuestionResponse() != null
//							&& depQuestionResponse.getDependentQuestionResponse().size() > 0) {
//						depQuestionIdArr = getServiceIdsDependentQuestionIdsForAnalytics(
//								depQuestionResponse.getDependentQuestionResponse(), depQuestionIdArr);
//					}
//				}
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return depQuestionIdArr;
//	}
	
	private LinkedList<LinkedHashMap<Long, LinkedList<String>>> getServiceIdsDependentQuestionIdsForAnalytics(
	        List<QuestionResponse> dependentQuestionResponse,
	        LinkedList<LinkedHashMap<Long, LinkedList<String>>> depQuestionIdArr) {

	    if (dependentQuestionResponse == null || dependentQuestionResponse.isEmpty()) {
	        return depQuestionIdArr;
	    }

	    for (QuestionResponse depQuestionResponse : dependentQuestionResponse) {
	        if (depQuestionResponse == null) continue;

	        Response resp = depQuestionResponse.getResponse();
	        if (resp != null && resp.getValue() != null && !resp.getValue().isEmpty()
	                && depQuestionResponse.getId() != null) {

	            LinkedList<String> responseData = new LinkedList<>();
	            for (Object val : resp.getValue()) {
	                responseData.add(String.valueOf(val));
	            }

	            LinkedHashMap<Long, LinkedList<String>> jsonData = new LinkedHashMap<>();
	            jsonData.put(depQuestionResponse.getId(), responseData);
	            depQuestionIdArr.add(jsonData);
	        }

	        List<QuestionResponse> children = depQuestionResponse.getDependentQuestionResponse();
	        if (children != null && !children.isEmpty()) {
	            getServiceIdsDependentQuestionIdsForAnalytics(children, depQuestionIdArr);
	        }
	    }

	    return depQuestionIdArr;
	}

	private Set<Long> resolveFilteredUsersViaCheckForFilter(ServiceAnalyticsDataRequest req) {
		OpenDashboardRequest odr = new OpenDashboardRequest();
		odr.setCommunityId(req.getCommunityId());
		odr.setGlobalFilters(req.getGlobalFilters());

		odr.setQuestionIds(req.getQuestionIds());
		odr.setSubQuestionIds(req.getSubQuestionIds());
		odr.setFacilityQuestionIds(req.getFacilityQuestionIds());
		odr.setSelectedOption(req.getSelectedOption());

		odr.setOldFilter(true);

		openDashboardServiceImpl.checkforFilter(odr);

		return (odr.isCheckFilter() && odr.getFilteredUser() != null) ? odr.getFilteredUser() : Collections.emptySet();
	}

	
	@Override
	public DownloadExcelForBulkUploadResponse downloadExcelForBulkUpload(
			DownloadExcelForBulkUploadRequest downloadExcelForBulkUploadRequest, UserDTO userDTO) {
		DownloadExcelForBulkUploadResponse downloadExcelForBulkUploadResponse = new DownloadExcelForBulkUploadResponse();
		JSONObject responseObj = new JSONObject();
		try {
			if (downloadExcelForBulkUploadRequest.getCommunityId() != null
					&& downloadExcelForBulkUploadRequest.getLanguageId() != null) {
				File directoryPath = new File(downloadBulkCasesPath);
				File filesList[] = directoryPath.listFiles();
				for (File file : filesList) {
					logger.info("File name: " + file.getName());
					String fileName[] = file.getName().split("_");
					if (fileName[0].equalsIgnoreCase(downloadExcelForBulkUploadRequest.getCommunityId())
							&& fileName[1].equals(String.valueOf(Long.valueOf(downloadExcelForBulkUploadRequest.getLanguageId())))) {
						String fileUploadPath = downloadBulkCasesPath;

						String originalFilePath = fileName[0] + "_" + fileName[1] + "_" + fileName[2];

						File uploadfileObj = new File(fileUploadPath + originalFilePath);

						new PermissionConfig(uploadfileObj.getPath());

						responseObj.put("success", uploadfileObj.getPath());
						responseObj.put("fileData", responseObj.getString("success") != null ? fileToByteArray.encoder(responseObj.getString("success")) : null);
						downloadExcelForBulkUploadResponse.setResponseObject(responseObj);
						return downloadExcelForBulkUploadResponse;
					}
				}
				responseObj.put("failure", "File Not Found");
				responseObj.put("fileData", null);
				downloadExcelForBulkUploadResponse.setResponseObject(responseObj);
				return downloadExcelForBulkUploadResponse;
			} else {
				responseObj.put("failure", ErrorMessages.INCORRECT_INPUT_PARAMETERS);
				responseObj.put("fileData", null);
				downloadExcelForBulkUploadResponse.setResponseObject(responseObj);
				return downloadExcelForBulkUploadResponse;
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
	public UploadExcelForBulkUploadResponse uploadExcelForBulkUpload(String communityId, Long languageId,
																	 MultipartFile bulkUploadExcelFile, UserDTO userDTO) {
		UploadExcelForBulkUploadResponse uploadExcelForBulkUploadResponse = new UploadExcelForBulkUploadResponse();
		JSONObject responseObj = new JSONObject();
		try {
			if (communityId != null) {
				String fileUploadPath = downloadBulkCasesPath;

				String originalFilePath = communityId + "_" + languageId + "_" + bulkUploadExcelFile.getOriginalFilename();

				bulkUploadExcelFile.transferTo(new File(fileUploadPath + originalFilePath));

				File uploadfileObj = new File(fileUploadPath + originalFilePath);

				logger.info(uploadfileObj.getPath());

				new PermissionConfig(uploadfileObj.getPath());

				responseObj.put("status", "Success");
				responseObj.put("filePath", uploadfileObj.getPath());
				uploadExcelForBulkUploadResponse.setResponseObject(responseObj);
			} else {
				responseObj.put("status", "Failure");
				responseObj.put("filePath", null);
				uploadExcelForBulkUploadResponse.setResponseObject(responseObj);
			}
			return uploadExcelForBulkUploadResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public BulkUploadUserServiceDataByExcelResponse bulkUploadUserServiceDataByExcel(String communityId,
																					 Long languageId, MultipartFile bulkUploadUserServiceDataExcelFile, UserDTO userDTO) {
		logger.info("CaseSetServiceImpl - Inside bulkUploadUserServiceDataByExcel method");
		BulkUploadUserServiceDataByExcelResponse uploadExcelRespo = new BulkUploadUserServiceDataByExcelResponse();
		JSONObject responseJSON = new JSONObject();
		try {
			if (communityId != null && languageId != null && bulkUploadUserServiceDataExcelFile.getOriginalFilename() != null && !bulkUploadUserServiceDataExcelFile.isEmpty()) {
				String fileUploadPath = downloadBulkCasesUploadPath;

				bulkUploadUserServiceDataExcelFile.transferTo(new File(fileUploadPath + bulkUploadUserServiceDataExcelFile.getOriginalFilename()));

				File uploadfileObj = new File(fileUploadPath + bulkUploadUserServiceDataExcelFile.getOriginalFilename());

				logger.info(uploadfileObj.getPath());

				new PermissionConfig(uploadfileObj.getPath());

				FileInputStream fis = new FileInputStream(uploadfileObj);
				XSSFWorkbook workbook = null;
				if (bulkUploadUserServiceDataExcelFile.getOriginalFilename().contains("xlsx") || bulkUploadUserServiceDataExcelFile.getOriginalFilename().contains("xls"))
					workbook = new XSSFWorkbook(fis);

				Sheet sheet = workbook.getSheetAt(0);
				Iterator<Row> rowIterator = sheet.iterator();


				User user = new User();
				UserRegistrationInfo userRegistrationInfo = new UserRegistrationInfo();
				RegistrationInfo registrationInfo = new RegistrationInfo();
				LocationDetails locationDetails = new LocationDetails();
				List<RegistrationInfo> registrationInfoList = new ArrayList<>();
				CaseSetForService caseSetForService = new CaseSetForService();
				QuestionResponse questionResponse = new QuestionResponse();
				List<QuestionResponse> questionResponseList = new ArrayList<>();
				Cell cell = null;
				Row row = null;

				MasterCommunityRole masterCommunityRole = communityRoleRepository
						.findByCommunityIdAndRoleNameAndMasterRoleType_RoleType(
								communityId, "Applicant",
								"Applicant");

				List<RegistrationQuestions> registrationQuestionsList = registrationQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(communityId, languageId);

				Map<String, RegistrationQuestions> regQuesData = new HashMap<>();

				for (RegistrationQuestions registrationQue : registrationQuestionsList) {
					regQuesData.put(registrationQue.getQuestion(), registrationQue);
				}

				List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(communityId, languageId);

				List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(communityId, languageId);

				Map<String, ServiceQuestions> serviceQuesData = new HashMap<>();

				for (ServiceQuestions serviceQue : serviceQuestionsList) {
					serviceQuesData.put(serviceQue.getQuestion(), serviceQue);
				}

				ServiceQuestionOptionResponseData serviceQuestionOptionResponseData = new ServiceQuestionOptionResponseData();
				List<ServiceQuestionOptionResponseData> serviceQuestionOptionResponseDataList = new LinkedList<>();
				while (rowIterator.hasNext()) {
					row = rowIterator.next();
					Long serviceId = null;
					String serviceName = null;
					if (row.getRowNum() != 0) {
						user = new User();
						userRegistrationInfo = new UserRegistrationInfo();
						caseSetForService = new CaseSetForService();
						locationDetails = new LocationDetails();
						registrationInfoList = new ArrayList<>();
						serviceQuestionOptionResponseDataList = new LinkedList<>();
						ExcelDataFieldsDTO excelDataFieldsDTO = ExcelDataFieldsDTO.builder()
								.communityId(communityId)
								.user(user)
								.locationDetails(locationDetails)
								.registrationInfoList(registrationInfoList)
								.row(row)
								.masterCommunityRole(masterCommunityRole)
								.regQuesData(regQuesData)
								.masterServiceList(masterServiceList)
								.serviceQuesData(serviceQuesData)
								.serviceQuestionOptionResponseDataList(serviceQuestionOptionResponseDataList)
								.build();
						if (uploadUserDataByExcelUtil.fetchDataFromExcelAndProcess(excelDataFieldsDTO))
							continue;
						User updateUserData = userUtil.saveUpdatedUserData(user, locationDetails);

						userRegistrationInfoUtil.saveUserRegistrationInfo(communityId, languageId, userRegistrationInfo, registrationInfoList, updateUserData);

						caseSetUtil.saveCaseSetForService(communityId, languageId, caseSetForService, serviceQuestionOptionResponseDataList, updateUserData);


					}

				}
				responseJSON.put("success", "File Has Been Uploaded Successfully");
				uploadExcelRespo.setResponseObj(responseJSON);
			} else {
				responseJSON.put("failure", ErrorMessages.INCORRECT_INPUT_PARAMETERS);
				uploadExcelRespo.setResponseObj(responseJSON);
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		return uploadExcelRespo;
	}

	@Override
	public List<BasicDBObject> getCasesCountService(String communityId, Long serviceId) {
		try {
			if (communityId != null && (serviceId != null && serviceId != 0)) {


				List<BasicDBObject> cases = caseSetServiceRepository.getCasesCount(communityId, serviceId);
				return cases;
			} else {
				throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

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
	public ServiceForCascadeOfCareResponse getServiceForCascadeOfCare(
			ServiceForCascadeOfCareRequest serviceForCascadeOfCareRequest, UserDTO userDTO) {
		ServiceForCascadeOfCareResponse serviceForCascadeOfCareResponse = new ServiceForCascadeOfCareResponse();
		try {
			List<CaseSetForService> userCasesList = new LinkedList<>();

			Map<Long, LinkedList<ServiceParentChildQuestionData>> getParentChildQuestionIds = getParentChildQuestionIdsForCascadeOfCareByCommunityId(serviceForCascadeOfCareRequest.getCommunityId());

			Map<Long, String> masterServiceMap = new LinkedHashMap<>();

			LinkedList<ServiceQuestionResponseData> serviceQuestionResponseDataList = new LinkedList<>();

			if (getParentChildQuestionIds.size() > 0)
				serviceForCascadeOfCareResponse.setQuestionIds(getParentChildQuestionIds);


			if (serviceForCascadeOfCareRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(serviceForCascadeOfCareRequest.getCommunityId(), serviceForCascadeOfCareRequest.getRoleId()) && serviceForCascadeOfCareRequest.getIsDefaultFilters()) {
				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(serviceForCascadeOfCareRequest.getRoleId(), serviceForCascadeOfCareRequest.getCommunityId());
				FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
				JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
				if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
					filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData, serviceForCascadeOfCareRequest.getCommunityId());
					if (filterCriteriaBasedOnLocations != null) {
						globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
					} else {
						globalFilters.setLocationFilters(null);
					}
				}

				serviceForCascadeOfCareRequest.setGlobalFilters(globalFilters);

			}

			if (serviceForCascadeOfCareRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(serviceForCascadeOfCareRequest.getCommunityId(), serviceForCascadeOfCareRequest.getRoleId()) && !serviceForCascadeOfCareRequest.getIsDefaultFilters()) {
				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(serviceForCascadeOfCareRequest.getRoleId(), serviceForCascadeOfCareRequest.getCommunityId());
				GlobalFilters aggregatedGlobalFilter = globalFiltersUtil.globalFiltersAggregation(globalFilters, serviceForCascadeOfCareRequest.getGlobalFilters());
				serviceForCascadeOfCareRequest.setGlobalFilters(aggregatedGlobalFilter);
			}

			if (serviceForCascadeOfCareRequest.getGlobalFilters() != null && serviceForCascadeOfCareRequest.getGlobalFilters().getDateFilter() != null) {
				userCasesList = caseSetServiceRepository.findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByIdDesc(serviceForCascadeOfCareRequest.getCommunityId(), serviceForCascadeOfCareRequest.getGlobalFilters().getDateFilter().getFrom(), serviceForCascadeOfCareRequest.getGlobalFilters().getDateFilter().getTo());
			} else {
				userCasesList = caseSetServiceRepository
						.findByCommunityIdAndIsActiveIsTrueOrderByIdDesc(serviceForCascadeOfCareRequest.getCommunityId());
			}

			if (serviceForCascadeOfCareRequest.getGlobalFilters() != null) {
				userCasesList = getCaseListAfterGlobalFilters(userCasesList, serviceForCascadeOfCareRequest.getGlobalFilters(), serviceForCascadeOfCareRequest.getCommunityId());
			}


			if (Objects.nonNull(userCasesList) && serviceForCascadeOfCareRequest.getLimitFlag()) {
				if (serviceForCascadeOfCareRequest.getLimitTo() > userCasesList.size() || serviceForCascadeOfCareRequest.getLimitTo() == userCasesList.size())
					userCasesList = userCasesList.subList(serviceForCascadeOfCareRequest.getLimitFrom(), userCasesList.size());
				else
					userCasesList = userCasesList.subList(serviceForCascadeOfCareRequest.getLimitFrom(), serviceForCascadeOfCareRequest.getLimitTo());

			}

			List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveTrue(serviceForCascadeOfCareRequest.getCommunityId(), serviceForCascadeOfCareRequest.getSelectedLanguageId());

			for (MasterService masterService : masterServiceList) {
				if (masterService.getLanguageId().equals(serviceForCascadeOfCareRequest.getSelectedLanguageId()))
					masterServiceMap.put(masterService.getServiceId(), masterService.getName());
			}

			if (userCasesList != null && userCasesList.size() > 0) {
				for (CaseSetForService caseSetForService : userCasesList) {
					ServiceQuestionResponseData serviceQuestionResponseData = new ServiceQuestionResponseData();
					serviceQuestionResponseData.setServiceId(caseSetForService.getServiceId());
					serviceQuestionResponseData.setServiceName(masterServiceMap.get(caseSetForService.getServiceId()));
					serviceQuestionResponseData.setUserId(caseSetForService.getUserId());
					serviceQuestionResponseData.setChannelType(caseSetForService.getCommunicationDetails() != null && caseSetForService.getCommunicationDetails().getChannel() != null ? caseSetForService.getCommunicationDetails().getChannel() : "Mobile App");
					serviceQuestionResponseData.setCreatedDate(String.valueOf(caseSetForService.getCreatedDate()));
					LinkedList<LinkedHashMap<Long, LinkedList<String>>> serviceResponses = getSingleServiceData(caseSetForService);
					serviceQuestionResponseData.setServiceResponses(serviceResponses);
					serviceQuestionResponseData.setHealthWorkerId(caseSetForService.getHealthWorkerId() != null ? caseSetForService.getHealthWorkerId() : null);
					serviceQuestionResponseDataList.add(serviceQuestionResponseData);
				}
			}
			serviceForCascadeOfCareResponse.setServiceQuestionResponseData(serviceQuestionResponseDataList);

//			List<CaseSetForService> countOfServiceRaised = caseSetServiceRepository.findByCommunityIdAndIsActiveTrueAndUserIdNotNullOrderByIdDesc(serviceForCascadeOfCareRequest.getCommunityId());
//			serviceForCascadeOfCareResponse.setServiceQuestionResponseDataSize(countOfServiceRaised.size());
			
			long count = caseSetServiceRepository
				    .countByCommunityIdAndIsActiveTrueAndUserIdNotNull(serviceForCascadeOfCareRequest.getCommunityId());
			serviceForCascadeOfCareResponse.setServiceQuestionResponseDataSize((int) count);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return serviceForCascadeOfCareResponse;
	}


	private Map<Long, LinkedList<ServiceParentChildQuestionData>> getParentChildQuestionIdsForCascadeOfCareByCommunityId(
			String communityId) {
		Map<Long, LinkedList<ServiceParentChildQuestionData>> languageWiseQuestionIds = new LinkedHashMap<>();
		LinkedList<ServiceParentChildQuestionData> serviceParentChildQuestionDataList = new LinkedList<>();
		ServiceParentChildQuestionData serviceParentChildQuestionData = new ServiceParentChildQuestionData();
		try {
			List<CommunityLanguageLinking> communityLanguages = communityRepository.findById(communityId).get().getCommunityLanguageLinking();
			for (CommunityLanguageLinking languageId : communityLanguages) {
				serviceParentChildQuestionDataList = new LinkedList<>();
				List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(communityId, languageId.getLanguageId());
				if (serviceQuestionsList != null && serviceQuestionsList.size() > 0) {
					for (ServiceQuestions serviceQuestion : serviceQuestionsList) {
						if (serviceQuestion.getType() != null && !serviceQuestion.getType().equalsIgnoreCase("nearme") &&
								!serviceQuestion.getType().equalsIgnoreCase("facility") && !serviceQuestion.getType().equalsIgnoreCase("text") &&
								!serviceQuestion.getType().equalsIgnoreCase("number")) {
							serviceParentChildQuestionData = new ServiceParentChildQuestionData();
							serviceParentChildQuestionData.setQuestionId(serviceQuestion.getServiceQuestionId());
							serviceParentChildQuestionData.setQuestionName(serviceQuestion.getQuestion() != null ? serviceQuestion.getQuestion() : "");
							serviceParentChildQuestionData.setOptionMap(serviceQuestion.getOptionMap() != null ? serviceQuestion.getOptionMap() : null);
							serviceParentChildQuestionData.setOptionLabel(serviceQuestion.getOptionLabelMap() != null ? serviceQuestion.getOptionLabelMap() : null);
							serviceParentChildQuestionData.setQuestionType(serviceQuestion.getType() != null ? serviceQuestion.getType() : "");
							serviceParentChildQuestionDataList.add(serviceParentChildQuestionData);
							Query query = new Query(Criteria.where("questionId").is(serviceQuestion.getServiceQuestionId()))
									.addCriteria(Criteria.where("languageId").is(languageId.getLanguageId()))
									.addCriteria(Criteria.where("isActive").is(true))
									.addCriteria(new Criteria().orOperator(Criteria.where("dependentSubQuestionId").exists(false),
											Criteria.where("dependentSubQuestionId").is(0)));
							List<ServiceDependentQuestions> serviceDependentQuestionList = mongoTemplate.find(query, ServiceDependentQuestions.class);
							if (serviceDependentQuestionList != null && serviceDependentQuestionList.size() > 0) {
								LinkedList<ServiceParentChildQuestionData> dependentQuestionIds =
										getDependentQuestionIdsForCascadeOfCare(serviceDependentQuestionList, languageId.getLanguageId(), serviceParentChildQuestionData);
								serviceParentChildQuestionDataList.addAll(dependentQuestionIds);
							}
						}

					}
				}
				languageWiseQuestionIds.put(languageId.getLanguageId(), serviceParentChildQuestionDataList);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return languageWiseQuestionIds;
	}


	private LinkedList<ServiceParentChildQuestionData> getDependentQuestionIdsForCascadeOfCare(List<ServiceDependentQuestions> serviceDependentQuestionList, Long languageId, ServiceParentChildQuestionData serviceParentChildQuestionData) {
		LinkedList<ServiceParentChildQuestionData> depQuesIds = new LinkedList<>();
		LinkedList<ServiceParentChildQuestionData> childLevelDepQuesIds = new LinkedList<>();
		ServiceParentChildQuestionData depServiceParentChildQuestionData = new ServiceParentChildQuestionData();
		ServiceParentChildQuestionData depQuesServiceParentChildQuestionData = new ServiceParentChildQuestionData();
		try {
			if (serviceDependentQuestionList != null && serviceDependentQuestionList.size() > 0) {
				for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionList) {
					if (serviceDependentQuestions.getType() != null && !serviceDependentQuestions.getType().equalsIgnoreCase("nearme") &&
							!serviceDependentQuestions.getType().equalsIgnoreCase("facility") && !serviceDependentQuestions.getType().equalsIgnoreCase("text") &&
							!serviceDependentQuestions.getType().equalsIgnoreCase("number")) {
						if (serviceDependentQuestions.getSubQuestionId() != null && serviceDependentQuestions.getSubQuestionId() > 0L) {
							depServiceParentChildQuestionData = new ServiceParentChildQuestionData();
							depQuesServiceParentChildQuestionData = new ServiceParentChildQuestionData();
							depServiceParentChildQuestionData.setQuestionId(serviceDependentQuestions.getId());
							depServiceParentChildQuestionData.setQuestionName(serviceDependentQuestions.getQuestion() != null ? serviceDependentQuestions.getQuestion() : "");
							depServiceParentChildQuestionData.setOptionMap(serviceDependentQuestions.getOptionMap() != null ? serviceDependentQuestions.getOptionMap() : null);
							depServiceParentChildQuestionData.setOptionLabel(serviceDependentQuestions.getOptionLabelMap() != null ? serviceDependentQuestions.getOptionLabelMap() : null);
							depServiceParentChildQuestionData.setQuestionType(serviceDependentQuestions.getType() != null ? serviceDependentQuestions.getType() : "");
							depServiceParentChildQuestionData.setParentQuestionId(serviceParentChildQuestionData.getQuestionId() != null ? serviceParentChildQuestionData.getQuestionId() : null);
							depServiceParentChildQuestionData.setSubQuestionId(serviceDependentQuestions.getSubQuestionId() != null ? serviceDependentQuestions.getSubQuestionId() : null);
							depServiceParentChildQuestionData.setSelectedOption(serviceDependentQuestions.getSelectedOption() != null ? serviceDependentQuestions.getSelectedOption() : null);
							depServiceParentChildQuestionData.setParentOptionLabelMap(serviceParentChildQuestionData.getOptionLabel() != null ? serviceParentChildQuestionData.getOptionLabel() : null);
							depQuesServiceParentChildQuestionData = depServiceParentChildQuestionData;
							depQuesIds.add(depServiceParentChildQuestionData);
							List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository.findByDependentSubQuestionIdAndLanguageIdAndIsActiveIsTrue(serviceDependentQuestions.getSubQuestionId(), languageId);
							if (serviceDependentQuestionsList != null && serviceDependentQuestionsList.size() > 0) {
								for (ServiceDependentQuestions serviceDepques : serviceDependentQuestionsList) {
									if (serviceDepques.getType() != null && !serviceDepques.getType().equalsIgnoreCase("nearme") &&
											!serviceDepques.getType().equalsIgnoreCase("facility") && !serviceDepques.getType().equalsIgnoreCase("text") &&
											!serviceDepques.getType().equalsIgnoreCase("number")) {
										depServiceParentChildQuestionData = new ServiceParentChildQuestionData();
										depServiceParentChildQuestionData.setQuestionId(serviceDepques.getId());
										depServiceParentChildQuestionData.setQuestionName(serviceDepques.getQuestion() != null ? serviceDepques.getQuestion() : "");
										depServiceParentChildQuestionData.setOptionMap(serviceDepques.getOptionMap() != null ? serviceDepques.getOptionMap() : null);
										depServiceParentChildQuestionData.setOptionLabel(serviceDepques.getOptionLabelMap() != null ? serviceDepques.getOptionLabelMap() : null);
										depServiceParentChildQuestionData.setQuestionType(serviceDepques.getType() != null ? serviceDepques.getType() : "");
										depServiceParentChildQuestionData.setParentQuestionId(depQuesServiceParentChildQuestionData.getQuestionId() != null ? depQuesServiceParentChildQuestionData.getQuestionId() : null);
										depServiceParentChildQuestionData.setSubQuestionId(serviceDepques.getSubQuestionId() != null ? serviceDepques.getSubQuestionId() : null);
										depServiceParentChildQuestionData.setSelectedOption(serviceDepques.getSelectedOption() != null ? serviceDepques.getSelectedOption() : null);
										depServiceParentChildQuestionData.setParentOptionLabelMap(depQuesServiceParentChildQuestionData.getOptionLabel() != null ? depQuesServiceParentChildQuestionData.getOptionLabel() : null);
										depQuesIds.add(depServiceParentChildQuestionData);
										if (serviceDepques.getSubQuestionId() != null && serviceDependentQuestions.getSubQuestionId() > 0L) {
											childLevelDepQuesIds = addChildLevelDataForCascadeOfCare(serviceDepques.getSubQuestionId(), languageId, new LinkedList<>(), depServiceParentChildQuestionData);
											depQuesIds.addAll(childLevelDepQuesIds);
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
		return depQuesIds;
	}

	private LinkedList<ServiceParentChildQuestionData> addChildLevelDataForCascadeOfCare(Long subQuestionId, Long languageId, LinkedList<ServiceParentChildQuestionData> depQuesIds, ServiceParentChildQuestionData depquesServiceParentChildQuestionData) {
		try {
			ServiceParentChildQuestionData depServiceParentChildQuestionData = new ServiceParentChildQuestionData();
			LinkedList<ServiceParentChildQuestionData> childLevelDepQuesIds = new LinkedList<>();
			List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository.findByDependentSubQuestionIdAndLanguageIdAndIsActiveIsTrue(subQuestionId, languageId);
			if (serviceDependentQuestionsList != null && serviceDependentQuestionsList.size() > 0) {
				for (ServiceDependentQuestions serviceDepques : serviceDependentQuestionsList) {
					if (serviceDepques.getType() != null && !serviceDepques.getType().equalsIgnoreCase("nearme") &&
							!serviceDepques.getType().equalsIgnoreCase("facility") && !serviceDepques.getType().equalsIgnoreCase("text") &&
							!serviceDepques.getType().equalsIgnoreCase("number")) {
						depServiceParentChildQuestionData = new ServiceParentChildQuestionData();
						depServiceParentChildQuestionData.setQuestionId(serviceDepques.getId());
						depServiceParentChildQuestionData.setQuestionName(serviceDepques.getQuestion() != null ? serviceDepques.getQuestion() : "");
						depServiceParentChildQuestionData.setOptionMap(serviceDepques.getOptionMap() != null ? serviceDepques.getOptionMap() : null);
						depServiceParentChildQuestionData.setOptionLabel(serviceDepques.getOptionLabelMap() != null ? serviceDepques.getOptionLabelMap() : null);
						depServiceParentChildQuestionData.setQuestionType(serviceDepques.getType() != null ? serviceDepques.getType() : "");
						depServiceParentChildQuestionData.setParentQuestionId(depquesServiceParentChildQuestionData.getQuestionId() != null ? depquesServiceParentChildQuestionData.getQuestionId() : null);
						depServiceParentChildQuestionData.setSubQuestionId(serviceDepques.getSubQuestionId() != null ? serviceDepques.getSubQuestionId() : null);
						depServiceParentChildQuestionData.setSelectedOption(serviceDepques.getSelectedOption() != null ? serviceDepques.getSelectedOption() : null);
						depServiceParentChildQuestionData.setParentOptionLabelMap(depquesServiceParentChildQuestionData.getOptionLabel() != null ? depquesServiceParentChildQuestionData.getOptionLabel() : null);
						depQuesIds.add(depServiceParentChildQuestionData);
						if (serviceDepques.getSubQuestionId() != null && serviceDepques.getSubQuestionId() > 0L) {
							childLevelDepQuesIds = addChildLevelDataForCascadeOfCare(serviceDepques.getSubQuestionId(), languageId, depQuesIds, depServiceParentChildQuestionData);
							depQuesIds.addAll(childLevelDepQuesIds);
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return depQuesIds;
	}


	@Override
	public GetPathwayChartDataForServiceResponse getPathwayChartDataForService(
			GetPathwayChartDataForServiceRequest getPathwayChartDataForServiceRequest, UserDTO userDTO) {
		try {
			GetPathwayChartDataForServiceResponse getPathwayChartDataForServiceResponse = new GetPathwayChartDataForServiceResponse();
			ServiceParentChildQuestions serviceParentChildQuestions = new ServiceParentChildQuestions();
			MasterServiceParentChildQuestionData masterServiceParentChildQuestionData = new MasterServiceParentChildQuestionData();
			List<MasterServiceParentChildQuestionData> masterServiceParentChildQuestionDataList = new LinkedList<>();
			Map<String, List<MasterServiceParentChildQuestionData>> masterServiceParentChildQuestionDataListUsingIndicator = new HashMap<>();
			List<ServiceParentChildQuestions> serviceParentChildQuestionsList = new ArrayList<>();
			Map<Long, Map<String, List<MasterServiceParentChildQuestionData>>> languageWiseParentChildQuestionData = new LinkedHashMap<>();
			List<CaseSetForService> activeCasesRaised = new ArrayList<>();

			if (getPathwayChartDataForServiceRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getPathwayChartDataForServiceRequest.getCommunityId(), getPathwayChartDataForServiceRequest.getRoleId()) && getPathwayChartDataForServiceRequest.getIsDefaultFilters()) {
				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getPathwayChartDataForServiceRequest.getRoleId(), getPathwayChartDataForServiceRequest.getCommunityId());
				FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
				JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
				if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
					filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData, getPathwayChartDataForServiceRequest.getCommunityId());
					if (filterCriteriaBasedOnLocations != null) {
						globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
					} else {
						globalFilters.setLocationFilters(null);
					}
				}

				getPathwayChartDataForServiceRequest.setGlobalFilters(globalFilters);

			}

			if (getPathwayChartDataForServiceRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getPathwayChartDataForServiceRequest.getCommunityId(), getPathwayChartDataForServiceRequest.getRoleId()) && !getPathwayChartDataForServiceRequest.getIsDefaultFilters()) {
				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getPathwayChartDataForServiceRequest.getRoleId(), getPathwayChartDataForServiceRequest.getCommunityId());
				GlobalFilters aggregatedGlobalFilter = globalFiltersUtil.globalFiltersAggregation(globalFilters, getPathwayChartDataForServiceRequest.getGlobalFilters());
				getPathwayChartDataForServiceRequest.setGlobalFilters(aggregatedGlobalFilter);
			}


			if (getPathwayChartDataForServiceRequest.getCommunityId() != null) {
				List<CommunityLanguageLinking> communityLanguageLinkingList = communityRepository.findById(getPathwayChartDataForServiceRequest.getCommunityId()).get().getCommunityLanguageLinking();
				for (CommunityLanguageLinking communityLanguageLinking : communityLanguageLinkingList) {
					masterServiceParentChildQuestionDataListUsingIndicator = new HashMap<>();
					activeCasesRaised = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByIdDesc(getPathwayChartDataForServiceRequest.getCommunityId(), communityLanguageLinking.getLanguageId());
					if (getPathwayChartDataForServiceRequest.getGlobalFilters() != null) {
						if (getPathwayChartDataForServiceRequest.getGlobalFilters() != null && getPathwayChartDataForServiceRequest.getGlobalFilters().getDateFilter() != null) {
							activeCasesRaised = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByIdDesc(getPathwayChartDataForServiceRequest.getCommunityId(), communityLanguageLinking.getLanguageId(), getPathwayChartDataForServiceRequest.getGlobalFilters().getDateFilter().getFrom(), getPathwayChartDataForServiceRequest.getGlobalFilters().getDateFilter().getTo());
						}
						if (getPathwayChartDataForServiceRequest.getGlobalFilters() != null && getPathwayChartDataForServiceRequest.getGlobalFilters().getLocationFilters() != null) {
							activeCasesRaised = getCaseListAfterGlobalFilters(activeCasesRaised, getPathwayChartDataForServiceRequest.getGlobalFilters(), getPathwayChartDataForServiceRequest.getCommunityId());
						}
					}
					for (String nationalTBIndicators : getPathwayChartDataForServiceRequest.getNationalTBIndicators()) {
						masterServiceParentChildQuestionDataList = new LinkedList<>();
						List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByServiceIdAsc(getPathwayChartDataForServiceRequest.getCommunityId(), communityLanguageLinking.getLanguageId());
						for (MasterService masterServiceData : masterServiceList) {
							masterServiceParentChildQuestionData = new MasterServiceParentChildQuestionData();
							masterServiceParentChildQuestionData.setServiceId(masterServiceData.getServiceId());
							masterServiceParentChildQuestionData.setServiceName(masterServiceData.getName());
							List<ServiceQuestions> serviceQuestionList = serviceQuestionsRepository.findByCommunityIdAndServiceIdAndLanguageIdAndIsActiveTrueOrderByServiceQuestionId(getPathwayChartDataForServiceRequest.getCommunityId(), masterServiceData.getServiceId(), communityLanguageLinking.getLanguageId());
							for (ServiceQuestions serviceQuestions : serviceQuestionList) {
								serviceParentChildQuestionsList = new ArrayList<>();
								if (serviceQuestions.getType().equalsIgnoreCase("radio") || serviceQuestions.getType().equalsIgnoreCase("checkbox") ||
										serviceQuestions.getType().equalsIgnoreCase("dropdown")) {
									List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository.findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(serviceQuestions.getServiceQuestionId(), communityLanguageLinking.getLanguageId());
									for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionsList) {
										if (serviceDependentQuestions.getType().equalsIgnoreCase("radio") || serviceDependentQuestions.getType().equalsIgnoreCase("checkbox") ||
												serviceDependentQuestions.getType().equalsIgnoreCase("dropdown")) {
											serviceParentChildQuestions = new ServiceParentChildQuestions();
											serviceParentChildQuestions.setQuestionId(serviceDependentQuestions.getId());
											serviceParentChildQuestions.setQuestionName(serviceDependentQuestions.getQuestion());
											serviceParentChildQuestions.setCountData(getLabelCountIndicatorWise(serviceQuestions.getServiceQuestionId(), serviceParentChildQuestions.getQuestionId(), serviceDependentQuestions.getOptionMap(), serviceDependentQuestions.getOptionLabelMap(), nationalTBIndicators, activeCasesRaised, getPathwayChartDataForServiceRequest.getCommunityId(), communityLanguageLinking.getLanguageId(), getPathwayChartDataForServiceRequest));
											Map<String, Long> getLabelCountAsPerIndicator = getOptionLabelCountIndicatorWise(serviceQuestions.getServiceQuestionId(), serviceParentChildQuestions.getQuestionId(), serviceDependentQuestions.getOptionMap(), serviceDependentQuestions.getOptionLabelMap(), nationalTBIndicators, activeCasesRaised, getPathwayChartDataForServiceRequest.getCommunityId(), communityLanguageLinking.getLanguageId(), getPathwayChartDataForServiceRequest);
											serviceParentChildQuestions.setOptionLabelCount(getLabelCountAsPerIndicator);
											serviceParentChildQuestionsList.add(serviceParentChildQuestions);
										}
									}
								}
							}
							masterServiceParentChildQuestionData.setServiceParentChildQuestionsList(serviceParentChildQuestionsList);
							masterServiceParentChildQuestionDataList.add(masterServiceParentChildQuestionData);
						}
						masterServiceParentChildQuestionDataListUsingIndicator.put(nationalTBIndicators, masterServiceParentChildQuestionDataList);
					}
					languageWiseParentChildQuestionData.put(communityLanguageLinking.getLanguageId(), masterServiceParentChildQuestionDataListUsingIndicator);
				}
				getPathwayChartDataForServiceResponse.setLanguageMasterServiceParentChildQuestionData(languageWiseParentChildQuestionData);
				return getPathwayChartDataForServiceResponse;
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
	public Map<String, Object> getPdfOneImpact(GetPDFOneImpact pdfRequest) {
		try {
			Map<String, Object> responseObj = new HashMap<>();
			Map<String, String> count = backGround(pdfRequest);
			// BackGround Data.
			responseObj.put("BackGround", count);

			// Top Facilities Users Reported
			facilityWiseCount(pdfRequest, responseObj);

			// Demographics Age and Gender
			demoGraphicsProfile(pdfRequest, responseObj);

			// Challenge Reported Againts Service over Year
			try {
				Map<String, Map<String, Integer>> languageWiseUserCasesCount = tbReportedOverTime(pdfRequest);
				responseObj.put("TBReportedOverTime", languageWiseUserCasesCount);
			} catch (Exception ex) {
				logger.error("Exception while TB Reported Over Time {}", ex);
			}
			// People Reporting TB Challenge
			try {
				Map<String, Long> optionCount = peopleReportingTBChallenge(pdfRequest);
				responseObj.put("PeopleReportingTBChallenge", optionCount);
			} catch (Exception ex) {
				logger.error("Exception while People Reporting TB Challenge {}", ex);
			}
			// Cascade of Care
			try {
				GetPathwayChartDataForServiceRequest getPathwayChartDataForServiceRequest = cascadeOfCare(
						pdfRequest);
				responseObj.put("CascadeOfCare",
						getPathwayChartDataForService(getPathwayChartDataForServiceRequest, null));
			} catch (Exception ex) {
				logger.error("Exception while Cascade of Care {}", ex);
			}
			// People Reporting Side Effects
			try {
				Map<String, Map<String, Long>> serviceOptionMapCount = new HashMap<>();
				peopleReportedSideEffects(pdfRequest, serviceOptionMapCount);
				responseObj.put("PeopleReportingBarriers", serviceOptionMapCount);
			} catch (Exception ex) {
				logger.error("Exception while People Reporting Barriers {}", ex);
			}
			// Drug Side Effect
			try {
				TopTenUsersWhoRaisedCaseRequest topTenUsersWhoRaisedCaseRequest = new TopTenUsersWhoRaisedCaseRequest();
				topTenUsersWhoRaisedCaseRequest.setCommunityId(pdfRequest.getCommunityId());
				GlobalFilters globalFilter = new GlobalFilters();
				if (null != pdfRequest.getLocationFilters()) {

					globalFilter.setLocationFilters(pdfRequest.getLocationFilters());
					topTenUsersWhoRaisedCaseRequest.setGlobalFilters(globalFilter);
				}
				if (null != pdfRequest.getDateFilter()) {
					globalFilter.setDateFilter(pdfRequest.getDateFilter());
					topTenUsersWhoRaisedCaseRequest.setGlobalFilters(globalFilter);
				}
				responseObj.put("Top10ReportBarriers",
						topTenUsersWhoRaisedCase(topTenUsersWhoRaisedCaseRequest, null));
			} catch (Exception ex) {
				logger.error("Exception while Top 10 ReportBarriers {}", ex);
			}

			return responseObj;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String removePdfOneImpactCache() {
		logger.error("cache evict for getPdfOneImpact api call");
		return "getPdfOneImpact Removal Done";
	}

	private GetPathwayChartDataForServiceRequest cascadeOfCare(GetPDFOneImpact pdfRequest) {
		GetPathwayChartDataForServiceRequest getPathwayChartDataForServiceRequest = new GetPathwayChartDataForServiceRequest();
		getPathwayChartDataForServiceRequest.setCommunityId(pdfRequest.getCommunityId());
		GlobalFilters globalFilter = new GlobalFilters();
		if (null != pdfRequest.getLocationFilters()) {

			globalFilter.setLocationFilters(pdfRequest.getLocationFilters());
			getPathwayChartDataForServiceRequest.setGlobalFilters(globalFilter);
		}
		if (null != pdfRequest.getDateFilter()) {
			globalFilter.setDateFilter(pdfRequest.getDateFilter());
			getPathwayChartDataForServiceRequest.setGlobalFilters(globalFilter);
		}
		List<String> nationalTBIndicator = new ArrayList<String>(Arrays.asList("Screening", "Testing", "Treatment"));
		getPathwayChartDataForServiceRequest.setNationalTBIndicators(nationalTBIndicator);
		return getPathwayChartDataForServiceRequest;
	}

	private void peopleReportedSideEffects(GetPDFOneImpact pdfRequest, Map<String, Map<String, Long>> serviceOptionMapCount) {
		Map<String, Long> optionCount = new HashMap<>();
		Query query = new Query(Criteria.where("communityId").is(pdfRequest.getCommunityId()))
				.addCriteria(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("languageId").is(1));
		List<MasterService> masterServices = mongoTemplate.find(query, MasterService.class);

		Set<Long> serviceIds = new HashSet<>();
		for (MasterService masterService : masterServices) {
			serviceIds.add(masterService.getServiceId());
		}
		Map<Long, Long> servicesCount = new HashMap<>();
		for (Long serviceId : serviceIds) {
			query = new Query(Criteria.where("communityId").is(pdfRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true));
			if (null != pdfRequest.getLocationFilters()) {
				if (null != pdfRequest.getLocationFilters().getDistrict()) {
					query.addCriteria(Criteria.where("locationDetails.district").in(pdfRequest.getLocationFilters().getDistrict()));
				} else if (null != pdfRequest.getLocationFilters().getProvince()) {
					query.addCriteria(Criteria.where("locationDetails.province").in(pdfRequest.getLocationFilters().getProvince()));
				} else if (null != pdfRequest.getLocationFilters().getCountry()) {
					query.addCriteria(Criteria.where("locationDetails.country").in(pdfRequest.getLocationFilters().getCountry()));
				}
			}
			if (null != pdfRequest.getDateFilter() && null != pdfRequest.getDateFilter().getFrom() && null != pdfRequest.getDateFilter().getTo()) {
				query.addCriteria(Criteria.where("createdDate").gte(pdfRequest.getDateFilter().getFrom()).lte(pdfRequest.getDateFilter().getTo()));
			}
			query.addCriteria(Criteria.where("serviceId").is(serviceId));
			Long serviceCount = mongoTemplate.count(query, CaseSetForService.class);
			servicesCount.put(serviceId, serviceCount);
		}
		List<Entry<Long, Long>> list = new LinkedList<Entry<Long, Long>>(servicesCount.entrySet());
		Collections.sort(list, new Comparator<Entry<Long, Long>>() {
			public int compare(Entry<Long, Long> o1,
							   Entry<Long, Long> o2) {
				return (o2.getValue()).compareTo(o1.getValue());
			}
		});

		HashMap<Long, Long> temp = new LinkedHashMap<Long, Long>();
		for (Entry<Long, Long> sorted : list) {
			temp.put(sorted.getKey(), sorted.getValue());
		}

		Long highestCount = null;
		for (Entry<Long, Long> entry : temp.entrySet()) {
			highestCount = entry.getKey();
			break;
		}
		query = new Query(Criteria.where("communityId").is(pdfRequest.getCommunityId()))
				.addCriteria(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("serviceId").is(highestCount))
				.addCriteria(Criteria.where("type").is("checkbox"));
		query.with(Sort.by(Sort.Direction.DESC, "lastModifiedDate"));
		if (pdfRequest.getLanguageId() != null) {
			query.addCriteria(Criteria.where("languageId").is(pdfRequest.getLanguageId()));
		}
		ServiceQuestions serviceQuestion = mongoTemplate.findOne(query, ServiceQuestions.class);
		Map<String, String> optionMap = serviceQuestion.getOptionMap();
		for (Entry<String, String> entry : optionMap.entrySet()) {
			query = new Query(Criteria.where("communityId").is(pdfRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria.where("serviceId").is(highestCount));
			if (null != pdfRequest.getLocationFilters()) {
				if (null != pdfRequest.getLocationFilters().getDistrict()) {
					query.addCriteria(Criteria.where("locationDetails.district").in(pdfRequest.getLocationFilters().getDistrict()));
				} else if (null != pdfRequest.getLocationFilters().getProvince()) {
					query.addCriteria(Criteria.where("locationDetails.province").in(pdfRequest.getLocationFilters().getProvince()));
				} else if (null != pdfRequest.getLocationFilters().getCountry()) {
					query.addCriteria(Criteria.where("locationDetails.country").in(pdfRequest.getLocationFilters().getCountry()));
				}
			}
			if (null != pdfRequest.getDateFilter() && null != pdfRequest.getDateFilter().getFrom() && null != pdfRequest.getDateFilter().getTo()) {
				query.addCriteria(Criteria.where("createdDate").gte(pdfRequest.getDateFilter().getFrom()).lte(pdfRequest.getDateFilter().getTo()));
			}
			Set<Long> getUniqueUserCount = new HashSet<>();
			query.addCriteria(Criteria.where("questionResponse.response.value").in(entry.getKey()));
			List<CaseSetForService> caseList = mongoTemplate.find(query, CaseSetForService.class);
			for (CaseSetForService individualCase : caseList) {
				getUniqueUserCount.add(individualCase.getUserId());
			}
			if (pdfRequest.getLanguageId() != null)
				optionCount.put(entry.getValue(), (long) getUniqueUserCount.size());
			else
				optionCount.put(entry.getKey(), (long) getUniqueUserCount.size());

		}
		if (pdfRequest.getLanguageId() != null)
			serviceOptionMapCount.put(serviceQuestion.getTitle(), optionCount);
		else
			serviceOptionMapCount.put(highestCount.toString(), optionCount);
	}

	private Map<String, Long> peopleReportingTBChallenge(GetPDFOneImpact pdfRequest) {
		Query query = new Query(Criteria.where("communityId").is(pdfRequest.getCommunityId()))
				.addCriteria(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("languageId").is(1))
				.addCriteria(Criteria.where("name").regex("Barriers to TB Health Services"));

		MasterService masterService = mongoTemplate.findOne(query, MasterService.class);
		Long serviceId = masterService.getServiceId();
		List<String> optionList = new ArrayList<String>(Arrays.asList("option_1", "option_2", "option_3", "option_4"));
		Map<String, Long> optionCount = new HashMap<>();
		for (String option : optionList) {
			query = new Query(Criteria.where("communityId").is(pdfRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria.where("serviceId").is(serviceId));
			if (null != pdfRequest.getLocationFilters()) {
				if (null != pdfRequest.getLocationFilters().getDistrict()) {
					query.addCriteria(Criteria.where("locationDetails.district").in(pdfRequest.getLocationFilters().getDistrict()));
				} else if (null != pdfRequest.getLocationFilters().getProvince()) {
					query.addCriteria(Criteria.where("locationDetails.province").in(pdfRequest.getLocationFilters().getProvince()));
				} else if (null != pdfRequest.getLocationFilters().getCountry()) {
					query.addCriteria(Criteria.where("locationDetails.country").in(pdfRequest.getLocationFilters().getCountry()));
				}
			}
			if (null != pdfRequest.getDateFilter() && null != pdfRequest.getDateFilter().getFrom() && null != pdfRequest.getDateFilter().getTo()) {
				query.addCriteria(Criteria.where("createdDate").gte(pdfRequest.getDateFilter().getFrom()).lte(pdfRequest.getDateFilter().getTo()));
			}
			Set<Long> getUniqueUserCount = new HashSet<>();
			query.addCriteria(Criteria.where("questionResponse.response.value").in(option));
			List<CaseSetForService> caseList = mongoTemplate.find(query, CaseSetForService.class);
			for (CaseSetForService individualCase : caseList) {
				getUniqueUserCount.add(individualCase.getUserId());
			}
			optionCount.put(option, (long) getUniqueUserCount.size());
		}
		return optionCount;
	}

	private Map<String, Map<String, Integer>> tbReportedOverTime(GetPDFOneImpact pdfRequest) {
		GetGraphStatsCountUserWiseRequest getGraphStatsCountUserWiseRequest = new GetGraphStatsCountUserWiseRequest();
		getGraphStatsCountUserWiseRequest.setCommunityId(pdfRequest.getCommunityId());
		getGraphStatsCountUserWiseRequest.setGivenDays(365);
		getGraphStatsCountUserWiseRequest.setLocationFilters(pdfRequest.getLocationFilters());
		GetGraphStatsCountUserWiseResponse getGraphStatsCountUserWiseResponse = getGraphStatsCountUserWise(getGraphStatsCountUserWiseRequest, null);
		Map<String, List<Map<String, Integer>>> reportedCount = getGraphStatsCountUserWiseResponse.getCount();
		Map<String, Map<String, Integer>> filteredCountLanguageWise = new HashMap<>();

		for (Entry<String, List<Map<String, Integer>>> serviceCount : reportedCount.entrySet()) {
			String serviceKey = serviceCount.getKey();
			String[] arrOfStr = serviceKey.split("_");
			String languageId = (null != pdfRequest.getLanguageId() ? pdfRequest.getLanguageId().toString() : "1");
			if (arrOfStr[1].equalsIgnoreCase(languageId)) {
				filteredCountLanguageWise.put(arrOfStr[2].toString(), serviceCount.getValue().get(0));
			}
		}
		return filteredCountLanguageWise;
	}

	private void demoGraphicsProfile(GetPDFOneImpact pdfRequest, Map<String, Object> responseObj) {
		GetDemographicProfileContentRequest getDemographicProfileContentRequest = new GetDemographicProfileContentRequest();
		getDemographicProfileContentRequest.setCommunityId(pdfRequest.getCommunityId());
		getDemographicProfileContentRequest.setLocationFilters(pdfRequest.getLocationFilters());
		getDemographicProfileContentRequest.setDateFilter(pdfRequest.getDateFilter());
		GetDemographicProfileContentResponse demographics = communityService.getDemographicProfileContent(getDemographicProfileContentRequest, null);
		List<RegistrationInfoAnalysis> registrationInfoAnalysis;
		registrationInfoAnalysis = demographics.getRegistrationInfoAnalysis().stream()
				.filter(demographicsData -> demographicsData.getQuestionName().equalsIgnoreCase("Age") || demographicsData.getQuestionName().equalsIgnoreCase("Gender"))
				.collect(Collectors.toList());
		responseObj.put("Demographics", registrationInfoAnalysis);
	}

	private void facilityWiseCount(GetPDFOneImpact pdfRequest, Map<String, Object> responseObj) {
		GetNearmeWiseCasesCountWithGlobalFiltersRequest getNearmeWiseCasesCountWithGlobalFiltersRequest = new GetNearmeWiseCasesCountWithGlobalFiltersRequest();
		getNearmeWiseCasesCountWithGlobalFiltersRequest.setCommunityId(pdfRequest.getCommunityId());

		GlobalFilters globalFilter = new GlobalFilters();
		if (null != pdfRequest.getLocationFilters()) {
			globalFilter.setLocationFilters(pdfRequest.getLocationFilters());
			getNearmeWiseCasesCountWithGlobalFiltersRequest.setGlobalFilters(globalFilter);

		}
		if (null != pdfRequest.getDateFilter()) {
			globalFilter.setDateFilter(pdfRequest.getDateFilter());
			getNearmeWiseCasesCountWithGlobalFiltersRequest.setGlobalFilters(globalFilter);
		}
		List<GetNearmeWiseCasesCountResponse> nearMeList = nearmeService.getNearmeWiseCasesCountWithGlobalFilters(getNearmeWiseCasesCountWithGlobalFiltersRequest, null);
		Collections.sort(nearMeList, new NearMeUserCountComparator());
		if (nearMeList.size() > 10) {
			nearMeList = nearMeList.subList(0, 10);
		}
		responseObj.put("FacilitiesReported", nearMeList);
	}

	private Map<String, String> backGround(GetPDFOneImpact pdfRequest) throws ParseException {
		GetOverviewContentWithGlobalFiltersRequest getOverviewContentWithGlobalFiltersRequest = new GetOverviewContentWithGlobalFiltersRequest();
		getOverviewContentWithGlobalFiltersRequest.setCommunityId(pdfRequest.getCommunityId());
		GlobalFilters globalFilter = new GlobalFilters();

		Map<String, String> count = new HashMap<>();
		Query query = new Query(Criteria.where("communityId").is(pdfRequest.getCommunityId()))
				.addCriteria(Criteria.where("isActive").is(true));
		if (null != pdfRequest.getLocationFilters()) {
			if (null != pdfRequest.getLocationFilters().getDistrict()) {
				query.addCriteria(Criteria.where("locationDetails.district").in(pdfRequest.getLocationFilters().getDistrict()));
			} else if (null != pdfRequest.getLocationFilters().getProvince()) {
				query.addCriteria(Criteria.where("locationDetails.province").in(pdfRequest.getLocationFilters().getProvince()));
			} else if (null != pdfRequest.getLocationFilters().getCountry()) {
				query.addCriteria(Criteria.where("locationDetails.country").in(pdfRequest.getLocationFilters().getCountry()));
			}

			globalFilter.setLocationFilters(pdfRequest.getLocationFilters());
			getOverviewContentWithGlobalFiltersRequest.setGlobalFilters(globalFilter);
		}
		if (null != pdfRequest.getDateFilter()) {
			query.addCriteria(Criteria.where("createdDate").gte(pdfRequest.getDateFilter().getFrom()).lte(pdfRequest.getDateFilter().getTo()));
			globalFilter.setDateFilter(pdfRequest.getDateFilter());
			getOverviewContentWithGlobalFiltersRequest.setGlobalFilters(globalFilter);
		}
		OverviewResponseWithGlobalFilters overView = communityService.getOverviewContentWithGlobalFilters(getOverviewContentWithGlobalFiltersRequest, null);
		count.put("numberOfApplicantAndGuestUsers", Long.toString(overView.getNumberOfApplicantAndGuestUsers()));
		count.put("numberOfApplicant", Long.toString(overView.getNumberOfApplicants()));
		count.put("userRaisedCase", Long.toString(overView.getNumberOfUsersWhoRaiseCase()));
		count.put("totalCaseRased", Long.toString(mongoTemplate.count(query, CaseSetForService.class)));
		query = new Query();
		query.addCriteria(Criteria.where("_id").is(pdfRequest.getCommunityId()));
		Community community = mongoTemplate.findOne(query, Community.class);
		count.put("CommunityStartDate", community.getCreatedDate().toString());
		count.put("TodaysDate", CommonUtils.getCurrentDate().toString());
		return count;

	}

	private Integer getLabelCountIndicatorWise(Long parentQuestionId, Long questionId, Map<String, String> optionMap,
											   Map<String, String> optionLabelMap, String nationalTBIndicators, List<CaseSetForService> activeCasesRaised, String communityId, Long languageId,
											   GetPathwayChartDataForServiceRequest getPathwayChartDataForServiceRequest) {
		Set<Long> getUniqueUserLabelCountIndicatorWise = new HashSet<>();
		try {
			List<CaseSetForService> casesDataAsPerDepQuestionIdList = new ArrayList<>();
			List<String> optionLabelKeys = getOptionLabelKeys(optionLabelMap, nationalTBIndicators);
			Query query = new Query(Criteria.where("communityId").is(communityId))
					.addCriteria(Criteria.where("languageId").is(languageId))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria.where("questionResponse.dependentQuestionResponse").elemMatch(Criteria.where("_id").is(questionId).and("response.value").in(optionLabelKeys)));
			casesDataAsPerDepQuestionIdList = mongoTemplate.find(query, CaseSetForService.class);

			for (CaseSetForService casesData : casesDataAsPerDepQuestionIdList) {
				getUniqueUserLabelCountIndicatorWise.add(casesData.getUserId());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return getUniqueUserLabelCountIndicatorWise.size();
	}


	private Map<String, Long> getOptionLabelCountIndicatorWise(Long serviceQuestionId, Long questionId,
															   Map<String, String> optionMap, Map<String, String> optionLabelMap, String nationalTBIndicators,
															   List<CaseSetForService> activeCasesRaised, String communityId, Long languageId, GetPathwayChartDataForServiceRequest getPathwayChartDataForServiceRequest) {
		Set<Long> getUniqueUserOptionLabelCountIndicatorWise = new HashSet<>();
		Map<String, Long> optionLabelWiseCount = new HashMap<>();
		try {
			List<CaseSetForService> casesDataAsPerDepQuestionIdList = new ArrayList<>();
			List<String> optionLabelKeys = getOptionLabelKeys(optionLabelMap, nationalTBIndicators);
			for (String optionLabels : optionLabelKeys) {
				getUniqueUserOptionLabelCountIndicatorWise = new HashSet<>();
				Query query = new Query(Criteria.where("communityId").is(communityId))
						.addCriteria(Criteria.where("languageId").is(languageId))
						.addCriteria(Criteria.where("isActive").is(true))
						.addCriteria(Criteria.where("questionResponse.dependentQuestionResponse").elemMatch(Criteria.where("_id").is(questionId).and("response.value").in(optionLabels)));

				casesDataAsPerDepQuestionIdList = mongoTemplate.find(query, CaseSetForService.class);

				for (CaseSetForService cases : casesDataAsPerDepQuestionIdList) {
					getUniqueUserOptionLabelCountIndicatorWise.add(cases.getUserId());
				}
				optionLabelWiseCount.put(optionLabels + " " + optionMap.get(optionLabels), Long.valueOf(String.valueOf(getUniqueUserOptionLabelCountIndicatorWise.size())));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return optionLabelWiseCount;
	}

	private List<String> getOptionLabelKeys(Map<String, String> optionLabelMap, String nationalTBIndicators) {
		List<String> responseLabelKeys = new LinkedList<>();
		try {
			if (optionLabelMap != null) {
				for (Entry<String, String> entry : optionLabelMap.entrySet()) {
					if (entry.getValue().equalsIgnoreCase(nationalTBIndicators)) {
						responseLabelKeys.add(entry.getKey());
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseLabelKeys;
	}

	public Boolean containsServiceDependentResponse(List<QuestionResponse> infoList, String optionMap) {
		for (QuestionResponse currentDependantQuestion : infoList) {

			if (currentDependantQuestion.getOptionMap() != null && !currentDependantQuestion.getOptionMap().isEmpty() && currentDependantQuestion.getResponse() != null && currentDependantQuestion.getResponse().getValue() != null && !currentDependantQuestion.getResponse().getValue().isEmpty() && currentDependantQuestion.getOptionMap().get(currentDependantQuestion.getResponse().getValue().get(0)) != null && currentDependantQuestion.getOptionMap().get(currentDependantQuestion.getResponse().getValue().get(0)).equalsIgnoreCase(optionMap)) {
				return true;
			}

			if (currentDependantQuestion.getDependentQuestionResponse() != null && !currentDependantQuestion.getDependentQuestionResponse().isEmpty()) {
				return containsServiceDependentResponse(currentDependantQuestion.getDependentQuestionResponse(), optionMap);
			}


		}

		return false;


	}

	@Override
	public TopTenUsersWhoRaisedCaseResponse topTenUsersWhoRaisedCase(
			TopTenUsersWhoRaisedCaseRequest topTenUsersWhoRaisedCaseRequest, UserDTO userDTO) {
		TopTenUsersWhoRaisedCaseResponse topTenUsersWhoRaisedCaseResponse = new TopTenUsersWhoRaisedCaseResponse();
		try {
			if (topTenUsersWhoRaisedCaseRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(topTenUsersWhoRaisedCaseRequest.getCommunityId(), topTenUsersWhoRaisedCaseRequest.getRoleId()) && topTenUsersWhoRaisedCaseRequest.getIsDefaultFilters()) {
				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(topTenUsersWhoRaisedCaseRequest.getRoleId(), topTenUsersWhoRaisedCaseRequest.getCommunityId());
				FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
				JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
				if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
					filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData, topTenUsersWhoRaisedCaseRequest.getCommunityId());
					if (filterCriteriaBasedOnLocations != null) {
						globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
					} else {
						globalFilters.setLocationFilters(null);
					}
				}
				topTenUsersWhoRaisedCaseRequest.setGlobalFilters(globalFilters);
			}

			if (topTenUsersWhoRaisedCaseRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(topTenUsersWhoRaisedCaseRequest.getCommunityId(), topTenUsersWhoRaisedCaseRequest.getRoleId()) && !topTenUsersWhoRaisedCaseRequest.getIsDefaultFilters()) {
				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(topTenUsersWhoRaisedCaseRequest.getRoleId(), topTenUsersWhoRaisedCaseRequest.getCommunityId());
				GlobalFilters aggregatedGlobalFilter = globalFiltersUtil.globalFiltersAggregation(globalFilters, topTenUsersWhoRaisedCaseRequest.getGlobalFilters());
				topTenUsersWhoRaisedCaseRequest.setGlobalFilters(aggregatedGlobalFilter);
			}

			List<CaseSetForService> activeCasesRaisedList = caseSetServiceRepository.findByCommunityIdAndIsActiveTrueAndUserIdNotNullOrderByIdDesc(topTenUsersWhoRaisedCaseRequest.getCommunityId());

			if (topTenUsersWhoRaisedCaseRequest.getGlobalFilters() != null) {
				if (topTenUsersWhoRaisedCaseRequest.getGlobalFilters() != null && topTenUsersWhoRaisedCaseRequest.getGlobalFilters().getDateFilter() != null) {
					activeCasesRaisedList = caseSetServiceRepository.findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByIdDesc(topTenUsersWhoRaisedCaseRequest.getCommunityId(), topTenUsersWhoRaisedCaseRequest.getGlobalFilters().getDateFilter().getFrom(), topTenUsersWhoRaisedCaseRequest.getGlobalFilters().getDateFilter().getTo());
				}
				if (topTenUsersWhoRaisedCaseRequest.getGlobalFilters() != null && topTenUsersWhoRaisedCaseRequest.getGlobalFilters().getLocationFilters() != null) {
					activeCasesRaisedList = getCaseListAfterGlobalFilters(activeCasesRaisedList, topTenUsersWhoRaisedCaseRequest.getGlobalFilters(), topTenUsersWhoRaisedCaseRequest.getCommunityId());
				}
			}

			Map<Long, Integer> userCasesRaisedData = new HashMap<Long, Integer>();
			for (CaseSetForService caseData : activeCasesRaisedList) {
				if (userCasesRaisedData.containsKey(caseData.getUserId()))
					userCasesRaisedData.put(caseData.getUserId(), userCasesRaisedData.get(caseData.getUserId()) + 1);
				else
					userCasesRaisedData.put(caseData.getUserId(), 1);
			}

			Map<Long, Integer> userCasesRaisedDataDesc = sortByValue(false, userCasesRaisedData);

			List<TopTenUsersCasesRaiseData> topTenUserCasesDataList = new LinkedList<>();

			int count = 0;

			for (Entry<Long, Integer> entry : userCasesRaisedDataDesc.entrySet()) {
				if (count < 10) {
					TopTenUsersCasesRaiseData topTenUsersCasesRaiseData = new TopTenUsersCasesRaiseData();
					topTenUsersCasesRaiseData.setUserId(entry.getKey());
					topTenUsersCasesRaiseData.setOnboardingDate(userRepository.findById(entry.getKey()).get().getCreatedDate());
					topTenUsersCasesRaiseData.setCasesRaise(entry.getValue());
					topTenUsersCasesRaiseData.setLastCaseRaised(caseSetServiceRepository.findByCommunityIdAndUserIdAndIsActiveIsTrueOrderByIdDesc(topTenUsersWhoRaisedCaseRequest.getCommunityId(), entry.getKey()).get(0).getLastModifiedDate());
					topTenUserCasesDataList.add(topTenUsersCasesRaiseData);
				}
				count++;
			}
			topTenUsersWhoRaisedCaseResponse.setTopTenUsersCasesRaiseData(topTenUserCasesDataList);
		} catch (Exception e) {
			e.printStackTrace();
			;
		}
		return topTenUsersWhoRaisedCaseResponse;
	}


	private Map<Long, Integer> sortByValue(boolean order, Map<Long, Integer> userCasesRaisedDataMap) {
		Map<Long, Integer> sortedMap = new LinkedHashMap<Long, Integer>();
		try {
			//convert HashMap into List
			List<Entry<Long, Integer>> list = new LinkedList<Entry<Long, Integer>>(userCasesRaisedDataMap.entrySet());
			//sorting the list elements
			Collections.sort(list, new Comparator<Entry<Long, Integer>>() {
				public int compare(Entry<Long, Integer> o1, Entry<Long, Integer> o2) {
					if (order) {
						//compare two object and return an integer
						return o1.getValue().compareTo(o2.getValue());
					} else {
						return o2.getValue().compareTo(o1.getValue());
					}
				}
			});
			//prints the sorted HashMap

			for (Entry<Long, Integer> entry : list) {
				sortedMap.put(entry.getKey(), entry.getValue());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return sortedMap;

	}

	@Override
	public GetServiceUserDataChannelWiseResponse getServiceUserDataChannelWise(
			GetServiceUserDataChannelWiseRequest getServiceUserDataChannelWiseRequest, UserDTO userDTO) {
		try {
			Map<String, List<CaseSetForService>> channelWiseServiceMap = new HashMap<>();
			List<CaseSetForService> filteredCasesList = new ArrayList<>();
			List<CaseSetForService> channelWiseFilterList = new ArrayList<>();
			Set<String> serviceIdChannelName = new LinkedHashSet<>();

			if (Objects.nonNull(getServiceUserDataChannelWiseRequest.getCommunityId())) {
				GetServiceUserDataChannelWiseResponse getServiceUserDataChannelWiseResponse = new GetServiceUserDataChannelWiseResponse();

				if (getServiceUserDataChannelWiseRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getServiceUserDataChannelWiseRequest.getCommunityId(), getServiceUserDataChannelWiseRequest.getRoleId()) && getServiceUserDataChannelWiseRequest.getIsDefaultFilters()) {
					GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getServiceUserDataChannelWiseRequest.getRoleId(), getServiceUserDataChannelWiseRequest.getCommunityId());
					FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
					JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
					if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
						filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData, getServiceUserDataChannelWiseRequest.getCommunityId());
						if (filterCriteriaBasedOnLocations != null) {
							globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
						} else {
							globalFilters.setLocationFilters(null);
						}
					}
					getServiceUserDataChannelWiseRequest.setGlobalFilters(globalFilters);

				}

				if (getServiceUserDataChannelWiseRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getServiceUserDataChannelWiseRequest.getCommunityId(), getServiceUserDataChannelWiseRequest.getRoleId()) && !getServiceUserDataChannelWiseRequest.getIsDefaultFilters()) {
					GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getServiceUserDataChannelWiseRequest.getRoleId(), getServiceUserDataChannelWiseRequest.getCommunityId());
					GlobalFilters aggregatedGlobalFilter = globalFiltersUtil.globalFiltersAggregation(globalFilters, getServiceUserDataChannelWiseRequest.getGlobalFilters());
					getServiceUserDataChannelWiseRequest.setGlobalFilters(aggregatedGlobalFilter);
				}

				if (getServiceUserDataChannelWiseRequest.getGlobalFilters() != null && getServiceUserDataChannelWiseRequest.getGlobalFilters().getDateFilter() != null)
					filteredCasesList = caseSetServiceRepository.findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByIdDesc(getServiceUserDataChannelWiseRequest.getCommunityId(), getServiceUserDataChannelWiseRequest.getGlobalFilters().getDateFilter().getFrom(), getServiceUserDataChannelWiseRequest.getGlobalFilters().getDateFilter().getTo());
				else
					filteredCasesList = caseSetServiceRepository.findByCommunityIdAndIsActiveIsTrueOrderByIdDesc(getServiceUserDataChannelWiseRequest.getCommunityId());

				if (getServiceUserDataChannelWiseRequest.getGlobalFilters() != null)
					filteredCasesList = getCaseListAfterGlobalFilters(filteredCasesList, getServiceUserDataChannelWiseRequest.getGlobalFilters(), getServiceUserDataChannelWiseRequest.getCommunityId());

				List<MasterChannelType> masterChannelTypeList = masterChannelTypeRepository.findByIsactive(true);

				Set<String> uniqueMasterChannelList = new HashSet<>();

				for (MasterChannelType masterChannelType : masterChannelTypeList) {
					uniqueMasterChannelList.add(masterChannelType.getChannelShortName());
				}

				List<MasterService> masterServiceLanguageWiseList = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByServiceIdAsc(getServiceUserDataChannelWiseRequest.getCommunityId(), getServiceUserDataChannelWiseRequest.getLanguageId() != null ? getServiceUserDataChannelWiseRequest.getLanguageId() : 1L);

				List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndIsActiveIsTrueOrderByServiceIdAsc(getServiceUserDataChannelWiseRequest.getCommunityId());

				Set<Long> uniqueMasterServiceList = new HashSet<>();

				for (MasterService masterServiceData : masterServiceList)
					uniqueMasterServiceList.add(masterServiceData.getServiceId());

				for (Long uniqueServiceId : uniqueMasterServiceList)
					for (String uniqueChannelName : uniqueMasterChannelList)
						serviceIdChannelName.add(String.valueOf(uniqueServiceId) + "_" + uniqueChannelName);

				if (Objects.nonNull(filteredCasesList) && !filteredCasesList.isEmpty() && filteredCasesList.size() > 0) {
					for (String serviceWisechannelName : serviceIdChannelName) {
						channelWiseFilterList = new ArrayList<>();
						for (CaseSetForService filterCasesData : filteredCasesList) {
							if (filterCasesData.getServiceId() != null && filterCasesData.getCommunicationDetails() != null && filterCasesData.getCommunicationDetails().getChannel() != null) {
								if (serviceWisechannelName.equalsIgnoreCase(filterCasesData.getServiceId() + "_" + filterCasesData.getCommunicationDetails().getChannel())) {
									channelWiseFilterList.add(filterCasesData);
								}
							} else if (filterCasesData.getServiceId() != null && Objects.isNull(filterCasesData.getCommunicationDetails())) {
								if (serviceWisechannelName.equalsIgnoreCase(filterCasesData.getServiceId() + "_" + "webapp")) {
									channelWiseFilterList.add(filterCasesData);
								}
							}
						}
						channelWiseServiceMap.put(serviceWisechannelName, channelWiseFilterList);
					}
					getServiceUserDataChannelWiseResponse.setCasesListAsPerChannel(channelWiseServiceMap);
					getServiceUserDataChannelWiseResponse.setMasterServiceList(masterServiceLanguageWiseList);

					return getServiceUserDataChannelWiseResponse;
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

	@Override
	public String addUpdateIndicatorQuestionMapping(
			AddUpdateIndicatorQuestionMappingRequest addUpdateIndicatorQuestionMappingRequest, UserDTO userDTO) {
		try {
			if (addUpdateIndicatorQuestionMappingRequest.getCommunityId() != null) {
				if (addUpdateIndicatorQuestionMappingRequest.getId() != null) {
					IndicatorQuestionLinking indicatorQuestionLinking = indicatorQuestionLinkingRepository.findById(addUpdateIndicatorQuestionMappingRequest.getId()).get();
					if (indicatorQuestionLinking != null) {
						IndicatorQuestionLinking updateIndicatorQuestionLinking = new IndicatorQuestionLinking(indicatorQuestionLinking.getId(),
								indicatorQuestionLinking.getCommunityId(), addUpdateIndicatorQuestionMappingRequest.getIndicatorQuestionMapping(), "Admin", "Admin", indicatorQuestionLinking.getCreatedDate() != null ? indicatorQuestionLinking.getCreatedDate() : new Date(),
								indicatorQuestionLinking.getLastModifiedDate() != null ? indicatorQuestionLinking.getLastModifiedDate() : new Date());
						indicatorQuestionLinkingRepository.save(updateIndicatorQuestionLinking);
						communityServiceImpl.updateDuplicateMapping(indicatorQuestionLinking.getCommunityId());
						redisKeyUtils.deleteDataFromCache(addUpdateIndicatorQuestionMappingRequest.getCommunityId(), RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY, RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY);

						return "Data Updated.";
					}
					throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
				} else {
					IndicatorQuestionLinking insertIndicatorQuestionLinking = new IndicatorQuestionLinking(SequenceGenerator.generateSequence(IndicatorQuestionLinking.SEQUENCE_NAME),
							addUpdateIndicatorQuestionMappingRequest.getCommunityId(), addUpdateIndicatorQuestionMappingRequest.getIndicatorQuestionMapping(), "Admin", "Admin", new Date(),
							new Date());
					indicatorQuestionLinkingRepository.save(insertIndicatorQuestionLinking);
					communityServiceImpl.updateDuplicateMapping(addUpdateIndicatorQuestionMappingRequest.getCommunityId());
					redisKeyUtils.deleteDataFromCache(addUpdateIndicatorQuestionMappingRequest.getCommunityId(), RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY, RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY);

					return "Data Updated.";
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

	@Override
	public GetIndicatorQuestionMappingResponse getIndicatorQuestionMapping(
			GetIndicatorQuestionMappingRequest getIndicatorQuestionMappingRequest, UserDTO userDTO) {
		String redisKey = "";
		try {

			if (!StringUtils.isEmpty(getIndicatorQuestionMappingRequest.getCommunityId())) {
				Community community = communityRepository.findByIsactiveTrueAndId(getIndicatorQuestionMappingRequest.getCommunityId());
				ObjectMapper objectMapper = new ObjectMapper();
				String jsonString = objectMapper.writeValueAsString(getIndicatorQuestionMappingRequest);
				if (Objects.nonNull(community)) {
					if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
						logger.info("Get data from redis for getIndicatorQuestionMapping()");
						redisKey = RedisKeyUtils.createRedisKey(RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY, getIndicatorQuestionMappingRequest).concat(serverName);
						// Get the Data from Redis
						GetIndicatorQuestionMappingResponse response = redisKeyUtils.getDataFromRedis(redisKey, GetIndicatorQuestionMappingResponse.class);
						if (Objects.nonNull(response)) {
							return response;
						}
					}
					if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY) &&
							!Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
						logger.info("Get data from MongoDB for getIndicatorQuestionMapping()");
						Query cacheQuery = new Query(Criteria.where("keyIdentifier").regex(RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY))
								.addCriteria(Criteria.where("redisKey").is(jsonString));
						logger.error("Fetching Cache data from database getReportLineListDataRequest - CommunityCacheData ");
						CommunityCacheData retrivedData = mongoTemplate.findOne(cacheQuery, CommunityCacheData.class);

						if (Objects.nonNull(retrivedData)) {
							return retrivedData.getIndicatorQuestionMappingResponse();
						}
					}
					logger.info("Get data from DB for getIndicatorQuestionMapping()");
					IndicatorQuestionLinking indicatorQuestionLinking = indicatorQuestionLinkingRepository
							.findByCommunityId(getIndicatorQuestionMappingRequest.getCommunityId());
					if (indicatorQuestionLinking != null) {
						GetIndicatorQuestionMappingResponse getIndicatorQuestionMappingResponse = new GetIndicatorQuestionMappingResponse();
						getIndicatorQuestionMappingResponse.setIndicatorQuestionLinking(indicatorQuestionLinking);
						if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && Objects.nonNull(getIndicatorQuestionMappingResponse) && community.getFromCache()) {
							String data = redisKeyUtils.objectToString(getIndicatorQuestionMappingResponse);
							redisKeyUtils.save(redisKey, data);
							logger.info("Save data in redis for getIndicatorQuestionMapping()");
						} else {
							asyncImpl.saveDataInCommunityCachingData(jsonString,
									getIndicatorQuestionMappingResponse, RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY);
						}
						return getIndicatorQuestionMappingResponse;
					}
				} else {
					throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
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


	@Override
	public GetDashboardStatsForServiceResponse getDashboardStatsForCaseSetService(
			GetDashboardStatsForServiceRequest getDashboardStatsForServiceRequest, UserDTO userDTO) {

		logger.info("CaseSetServiceImpl - Inside getDashboardDetailsForService method");
		try {

			Long totalCount = caseSetServiceRepository
					.countByCommunityIdAndIsActiveTrue(getDashboardStatsForServiceRequest.getCommunityId());

			LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
			LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

			Long caseSetCountForToday = caseSetServiceRepository.countByCommunityIdAndCreatedDateBetweenAndIsActiveTrue(
					getDashboardStatsForServiceRequest.getCommunityId(),
					Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant()),
					Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant()));


			List<CaseSetServiceCaseStatus> caseStatusTotalCounts = new ArrayList<>();


			List<MasterCaseStatus> caseStatusOrderList = masterCaseStatusRepository.findByIsactive(Boolean.TRUE);

			for (MasterCaseStatus masterCaseStatus : caseStatusOrderList) {
				CaseSetServiceCaseStatus caseSetServiceCaseStatus = new CaseSetServiceCaseStatus();
				Long totalCountAsPerStatus = caseSetServiceRepository
						.countByCommunityIdAndCaseStatus_StatusAndIsActiveTrue(getDashboardStatsForServiceRequest.getCommunityId(),
								masterCaseStatus.getStatus());
				caseSetServiceCaseStatus.setCaseStatusId(masterCaseStatus.getId());
				caseSetServiceCaseStatus.setCaseStatus(masterCaseStatus.getStatus());
				caseSetServiceCaseStatus.setCount(totalCountAsPerStatus);
				caseStatusTotalCounts.add(caseSetServiceCaseStatus);
			}

			List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageId(
					getDashboardStatsForServiceRequest.getCommunityId(),
					getDashboardStatsForServiceRequest.getLanguageId());

			Map<Long, String> serviceNameMapping = new HashMap<Long, String>();

			for (MasterService masterService : masterServiceList) {
				serviceNameMapping.put(masterService.getServiceId(), masterService.getName());
			}

			List<CaseSetStatsForService> caseSetStatusAsPerService = new ArrayList<>();

			List<CaseSetServiceCaseStatus> caseSetServiceCaseStatusList = new ArrayList<>();

			for (Entry<Long, String> entry : serviceNameMapping.entrySet()) {
				caseSetServiceCaseStatusList = getCaseStatusAsPerServiceId(entry.getKey(), caseStatusOrderList, getDashboardStatsForServiceRequest);
				CaseSetStatsForService caseSetStatsForService = new CaseSetStatsForService(
						entry.getKey(), entry.getValue(), caseSetServiceCaseStatusList, getCountByService(caseSetServiceCaseStatusList));
				caseSetStatusAsPerService.add(caseSetStatsForService);
			}

			if (Objects.nonNull(caseSetStatusAsPerService) && caseSetStatusAsPerService.size() > 0) {
				return new GetDashboardStatsForServiceResponse(totalCount, caseSetCountForToday, caseSetStatusAsPerService, caseStatusTotalCounts);
			}
			throw new NotFoundException(ErrorMessages.DASHBOARD_STATS_SERVICE_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	private Long getCountByService(List<CaseSetServiceCaseStatus> caseSetServiceCaseStatusList) {
		Long countData = 0L;
		try {
			if (caseSetServiceCaseStatusList != null) {
				for (CaseSetServiceCaseStatus serviceWiseData : caseSetServiceCaseStatusList) {
					countData += serviceWiseData.getCount();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return countData;
	}

	private List<CaseSetServiceCaseStatus> getCaseStatusAsPerServiceId(Long serviceId,
																	   List<MasterCaseStatus> caseStatusOrderList,
																	   GetDashboardStatsForServiceRequest getDashboardStatsForServiceRequest) {
		List<CaseSetServiceCaseStatus> caseSetServiceCaseStatusList = new ArrayList<>();
		try {
			for (MasterCaseStatus masterCaseStatus : caseStatusOrderList) {
				CaseSetServiceCaseStatus caseSetServiceCaseStatus = new CaseSetServiceCaseStatus();
				Long totalCountAsPerStatus = caseSetServiceRepository
						.countByCommunityIdAndServiceIdAndCaseStatus_StatusAndIsActiveTrue(getDashboardStatsForServiceRequest.getCommunityId(),
								serviceId, masterCaseStatus.getStatus());
				caseSetServiceCaseStatus.setCaseStatusId(masterCaseStatus.getId());
				caseSetServiceCaseStatus.setCaseStatus(masterCaseStatus.getStatus());
				caseSetServiceCaseStatus.setCount(totalCountAsPerStatus);
				caseSetServiceCaseStatusList.add(caseSetServiceCaseStatus);
			}
		} catch (Exception e) {
			e.printStackTrace();
			;
		}
		return caseSetServiceCaseStatusList;
	}

	@Override
	public String dataAggerationForCases(DataAggregationForCasesRequest dataAggregationForCasesRequest,
										 UserDTO userDTO) {
		try {
			if (Objects.nonNull(dataAggregationForCasesRequest.getCommunityId())) {
				caseServiceAggeratedAsyncImpl.asyncDumpCasesServiceAggregatedData(dataAggregationForCasesRequest);
				return "Data Migrated";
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
	public String addUpdateIndicatorMapping(AddUpdateIndicatorMappingRequest addUpdateIndicatorMappingRequest,
											UserDTO userDTO) {
		try {
			if (addUpdateIndicatorMappingRequest.getIndicatorLabel() != null
					&& addUpdateIndicatorMappingRequest.getIsActive() != null
					&& addUpdateIndicatorMappingRequest.getCommunityId() != null) {

				if (addUpdateIndicatorMappingRequest.getId() != null
						&& addUpdateIndicatorMappingRequest.getId() > 0L) {

					Query query = new Query(Criteria.where("_id").is(addUpdateIndicatorMappingRequest.getId()));
					MasterIndicatorMapping masterIndicatorMapping = mongoTemplate.findOne(query, MasterIndicatorMapping.class);

					boolean isActive = addUpdateIndicatorMappingRequest.getIsActive();
					if (!isActive) {
						// Deleting from MasterIndicatorMapping

						if (masterIndicatorMapping != null) {
							Set<String> deactivatedCommunityIds = new HashSet<>();
							if (masterIndicatorMapping.getDeactivatedCommunityId() != null && !masterIndicatorMapping.getDeactivatedCommunityId().isEmpty()) {
								deactivatedCommunityIds = masterIndicatorMapping.getDeactivatedCommunityId();
							} else {
								deactivatedCommunityIds = new HashSet<>();
							}

							deactivatedCommunityIds.add(addUpdateIndicatorMappingRequest.getCommunityId());


							masterIndicatorMapping.setDeactivatedCommunityId(deactivatedCommunityIds);
							Set<String> communityIds = new HashSet<>();
							if (masterIndicatorMapping.getActivatedCommunityId() != null && !masterIndicatorMapping.getActivatedCommunityId().isEmpty()) {
								communityIds = masterIndicatorMapping.getActivatedCommunityId();
							} else {
								communityIds = new HashSet<>();
							}
							communityIds.remove(addUpdateIndicatorMappingRequest.getCommunityId());
							masterIndicatorMapping.setActivatedCommunityId(communityIds);
							masterIndicatorMappingRepository.save(masterIndicatorMapping);
							// Deleting from IndicatorQuestionLinking
							IndicatorQuestionLinking indicatorQuestionLinking =
									indicatorQuestionLinkingRepository.findByCommunityId(addUpdateIndicatorMappingRequest.getCommunityId());

							if (indicatorQuestionLinking != null) {
								List<IndicatorQuestionMapping> indicatorQuestionMappings =
										new ArrayList<>(indicatorQuestionLinking.getIndicatorQuestionMapping());

								indicatorQuestionMappings.removeIf(mapping ->
										mapping.getIndicatorId() == addUpdateIndicatorMappingRequest.getId());

								indicatorQuestionLinking.setIndicatorQuestionMapping(indicatorQuestionMappings);
								indicatorQuestionLinkingRepository.save(indicatorQuestionLinking);
							}

							// Deleting from UserIndicatorQuestionLinking
							UserIndicatorQuestionLinking userIndicatorQuestionLinking =
									userIndicatorQuestionLinkingRepository.findByCommunityId(addUpdateIndicatorMappingRequest.getCommunityId());

							if (userIndicatorQuestionLinking != null) {
								List<UserIndicatorQuestionMapping> userIndicatorQuestionMappings =
										new ArrayList<>(userIndicatorQuestionLinking.getUserIndicatorQuestionMapping());

								userIndicatorQuestionMappings.removeIf(mapping ->
										mapping.getIndicatorId() == addUpdateIndicatorMappingRequest.getId());


								userIndicatorQuestionLinking.setUserIndicatorQuestionMapping(userIndicatorQuestionMappings);
								userIndicatorQuestionLinkingRepository.save(userIndicatorQuestionLinking);
							}
						}
						redisKeyUtils.deleteDataFromCache(addUpdateIndicatorMappingRequest.getCommunityId(), RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY, RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY);

						return "Indicator Deactivated";
					} else {
						if (masterIndicatorMapping == null) {
							throw new NotFoundException("Indicator mapping not found");
						}

						Set<String> existing = masterIndicatorMapping.getActivatedCommunityId();
						if (existing == null) {
							existing = new HashSet<>();
						}
						existing.add(addUpdateIndicatorMappingRequest.getCommunityId());

						masterIndicatorMapping.setActivatedCommunityId(existing);

						if (masterIndicatorMapping.getDeactivatedCommunityId() != null && !masterIndicatorMapping.getDeactivatedCommunityId().isEmpty()) {
							masterIndicatorMapping.getDeactivatedCommunityId().remove(addUpdateIndicatorMappingRequest.getCommunityId());
						}

						if (addUpdateIndicatorMappingRequest.getSocialIndicator() != null && !addUpdateIndicatorMappingRequest.getSocialIndicator().isEmpty())
							masterIndicatorMapping.setSocialIndicator(addUpdateIndicatorMappingRequest.getSocialIndicator());
						if (addUpdateIndicatorMappingRequest.getTBIndicator() != null && !addUpdateIndicatorMappingRequest.getTBIndicator().isEmpty())
							masterIndicatorMapping.setTBIndicator(addUpdateIndicatorMappingRequest.getTBIndicator());
						masterIndicatorMappingRepository.save(masterIndicatorMapping);

						// Update IndicatorQuestionMapping
						// caseServiceAsyncImpl.updateIndicatorQuestionMapping(addUpdateIndicatorMappingRequest.getId(), false);
						redisKeyUtils.deleteDataFromCache(addUpdateIndicatorMappingRequest.getCommunityId(), RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY, RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY);
						return "Indicator Activated";
					}
				} else {
					Set<String> communityIds = new HashSet<>();
					communityIds.add(addUpdateIndicatorMappingRequest.getCommunityId());
					MasterIndicatorMapping masterIndicatorMapping = new MasterIndicatorMapping(
							SequenceGenerator.generateSequence(MasterIndicatorMapping.SEQUENCE_NAME),
							addUpdateIndicatorMappingRequest.getIndicatorLabel(),
							true,
							addUpdateIndicatorMappingRequest.getSocialIndicator(),
							addUpdateIndicatorMappingRequest.getTBIndicator(),
							communityIds, null, null, addUpdateIndicatorMappingRequest.getSttIndicators());

					masterIndicatorMappingRepository.save(masterIndicatorMapping);
					redisKeyUtils.deleteDataFromCache(addUpdateIndicatorMappingRequest.getCommunityId(), RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY, RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY);

					return "Indicator Added";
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
	public GetMasterIndicatorMappingResponse getMasterIndicatorMapping(UserDTO userDTO, GetMappingIndicatorRequest getMappingIndicatorRequest) {
		try {
			if (getMappingIndicatorRequest != null && getMappingIndicatorRequest.getCommunityId() != null) {
				GetMasterIndicatorMappingResponse getMasterIndicatorMappingResponse = new GetMasterIndicatorMappingResponse();
				List<MasterIndicatorMapping> masterIndicatorMappingList = new ArrayList<>();
				//activeIndicator Specifice to COmmunity
				Query activatedCommunities = new Query(Criteria.where("activatedCommunityId").in(getMappingIndicatorRequest.getCommunityId()));
				List<MasterIndicatorMapping> activeIndicator = mongoTemplate.find(activatedCommunities, MasterIndicatorMapping.class);

				masterIndicatorMappingList.addAll(activeIndicator);
				//inActive Indicator Specifice to COmmunity
				Query inactiveCommunities = new Query(Criteria.where("deactivatedCommunityId").in(getMappingIndicatorRequest.getCommunityId()));
				List<MasterIndicatorMapping> inActiveIndicator = mongoTemplate.find(inactiveCommunities, MasterIndicatorMapping.class);

				for (MasterIndicatorMapping indicators : inActiveIndicator) {
					indicators.setIsActive(false);
				}

				masterIndicatorMappingList.addAll(inActiveIndicator);
				getMasterIndicatorMappingResponse.setMasterIndicatorMappingList(masterIndicatorMappingList);

				return getMasterIndicatorMappingResponse;
			} else {
				GetMasterIndicatorMappingResponse getMasterIndicatorMappingResponse = new GetMasterIndicatorMappingResponse();
				List<MasterIndicatorMapping> masterIndicatorMappingList = masterIndicatorMappingRepository.findAll();
				getMasterIndicatorMappingResponse.setMasterIndicatorMappingList(masterIndicatorMappingList);
				return getMasterIndicatorMappingResponse;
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
	public GetServiceIndicatorDataWithGlobalFiltersResponse getServiceIndicatorDataWithGlobalFilters(GlobalFiltersRequest globalFiltersRequest,
																									 UserDTO userDTO) {
		try {
			if (globalFiltersRequest.getCommunityId() != null &&
					globalFiltersRequest.getServiceId() != null && globalFiltersRequest.getQuestionIdOptionMapServiceWiseList() != null &&
					globalFiltersRequest.getQuestionIdOptionMapServiceWiseList().size() > 0) {
				GetServiceIndicatorDataWithGlobalFiltersResponse getServiceIndicatorDataWithGlobalFiltersResponse = new GetServiceIndicatorDataWithGlobalFiltersResponse();
				List<QuestionIdOptionMapServiceWise> questionIdOptionMapServiceWiseList = new ArrayList<>();
				QuestionIdOptionMapServiceWise questionIdOptionMapServiceWiseData = new QuestionIdOptionMapServiceWise();
				List<Criteria> listCriteria = new ArrayList<>();
				Criteria userandLocationCriteria = new Criteria();
				if (globalFiltersRequest.getQuestionIdOptionMapUserWiseList() != null) {
					for (QuestionIdOptionMapUserWise questionIdOptionMapUserWise : globalFiltersRequest.getQuestionIdOptionMapUserWiseList()) {
						listCriteria.add(Criteria.where("userAggregatedData.userRegistrationQuestionList").elemMatch(Criteria.where("questionId").in(questionIdOptionMapUserWise.getQuestionIds())
								.and("response").in(questionIdOptionMapUserWise.getOptionMap())));
					}
				}

				if (globalFiltersRequest.getFilterCriteriaBasedOnLocations() != null) {
					if (null != globalFiltersRequest.getFilterCriteriaBasedOnLocations().getDistrict()) {
						listCriteria.add(Criteria.where("locationDetails.district").in(globalFiltersRequest.getFilterCriteriaBasedOnLocations().getDistrict()));
					}
					if (null != globalFiltersRequest.getFilterCriteriaBasedOnLocations().getProvince()) {
						listCriteria.add(Criteria.where("locationDetails.province").in(globalFiltersRequest.getFilterCriteriaBasedOnLocations().getProvince()));
					}
					if (null != globalFiltersRequest.getFilterCriteriaBasedOnLocations().getCountry()) {
						listCriteria.add(Criteria.where("locationDetails.country").in(globalFiltersRequest.getFilterCriteriaBasedOnLocations().getCountry()));
					}

				}

				userandLocationCriteria.andOperator(listCriteria.toArray(new Criteria[listCriteria.size()]));

				for (QuestionIdOptionMapServiceWise questionIdOptionMapServiceWise : globalFiltersRequest.getQuestionIdOptionMapServiceWiseList()) {
					if (questionIdOptionMapServiceWise.getQuestionIds() != null && questionIdOptionMapServiceWise.getQuestionIds().size() > 0
							&& questionIdOptionMapServiceWise.getOptionMap() != null && questionIdOptionMapServiceWise.getOptionMap().size() > 0) {
						questionIdOptionMapServiceWiseData = new QuestionIdOptionMapServiceWise();
						List<String> optionWiseData = new LinkedList<>();
						List<Integer> optionWiseCountData = new LinkedList<>();
						for (String selectedOption : questionIdOptionMapServiceWise.getOptionMap()) {
							optionWiseData.add(selectedOption);
							Query query = new Query(Criteria.where("communityId").is(globalFiltersRequest.getCommunityId()))
									.addCriteria(Criteria.where("isActive").is(true))
									.addCriteria(Criteria.where("serviceId").is(globalFiltersRequest.getServiceId()))
									.addCriteria(Criteria.where("casesQuestionsList").elemMatch(Criteria.where("questionId").in(questionIdOptionMapServiceWise.getQuestionIds())
											.and("response").in(selectedOption)));
							if (listCriteria != null && !listCriteria.isEmpty()) {
								query.addCriteria(userandLocationCriteria);
							}
							if (!globalFiltersRequest.getGetUniqueCount()) {
								optionWiseCountData.add((int) mongoTemplate.count(query, CasesAggregatedData.class));
							} else {
								Set<Long> uniqueUsers = new HashSet<>();
								query.fields().include("userAggregatedData.userId");
								List<CasesAggregatedData> casesAggregatorList = mongoTemplate.find(query, CasesAggregatedData.class);
								for (CasesAggregatedData cases : casesAggregatorList) {
									uniqueUsers.add(cases.getUserAggregatedData().getUserId());
								}
								optionWiseCountData.add(uniqueUsers.size());
							}
						}
						questionIdOptionMapServiceWiseData.setOptionMap(optionWiseData);
						questionIdOptionMapServiceWiseData.setQuestionIds(questionIdOptionMapServiceWise.getQuestionIds());
						questionIdOptionMapServiceWiseData.setSelectedOptionCount(optionWiseCountData);
						questionIdOptionMapServiceWiseList.add(questionIdOptionMapServiceWiseData);
					}
				}

				getServiceIndicatorDataWithGlobalFiltersResponse.setQuestionIdOptionMapServiceWiseList(questionIdOptionMapServiceWiseList);
				getServiceIndicatorDataWithGlobalFiltersResponse.setCommunityId(globalFiltersRequest.getCommunityId());
				getServiceIndicatorDataWithGlobalFiltersResponse.setServiceId(globalFiltersRequest.getServiceId());
				return getServiceIndicatorDataWithGlobalFiltersResponse;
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
	public GetServiceQuestionsForAllLangugageResponse getServiceQuestionsForAllLangugage(
			GetServiceQuestionsForAllLangugageRequest getServiceQuestionsForAllLangugageRequest, UserDTO userDTO) {
		try {
			GetServiceQuestionsForAllLangugageResponse getServiceQuestionsForAllLangugageResponse = new GetServiceQuestionsForAllLangugageResponse();
			if (getServiceQuestionsForAllLangugageRequest.getCommunityId() != null) {
				Map<Long, LinkedList<ServiceParentChildQuestionData>> getParentChildQuestionIds = getParentChildQuestionIdsByCommunityIdAndLanguageId(getServiceQuestionsForAllLangugageRequest.getCommunityId());
				getServiceQuestionsForAllLangugageResponse.setQuestionIds(getParentChildQuestionIds);
				return getServiceQuestionsForAllLangugageResponse;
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

	private Map<Long, LinkedList<ServiceParentChildQuestionData>> getParentChildQuestionIdsByCommunityIdAndLanguageId(
			String communityId) {
		Map<Long, LinkedList<ServiceParentChildQuestionData>> languageWiseQuestionIds = new LinkedHashMap<>();
		LinkedList<ServiceParentChildQuestionData> serviceParentChildQuestionDataList = new LinkedList<>();
		ServiceParentChildQuestionData serviceParentChildQuestionData = new ServiceParentChildQuestionData();
		try {
			List<CommunityLanguageLinking> communityLanguages = communityRepository.findById(communityId).get().getCommunityLanguageLinking();
			for (CommunityLanguageLinking languageId : communityLanguages) {
				serviceParentChildQuestionDataList = new LinkedList<>();
				List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(communityId, languageId.getLanguageId());
				if (serviceQuestionsList != null && serviceQuestionsList.size() > 0) {
					for (ServiceQuestions serviceQuestion : serviceQuestionsList) {
						serviceParentChildQuestionData = new ServiceParentChildQuestionData();
						if (serviceQuestion.getType().equalsIgnoreCase("radio") || serviceQuestion.getType().equalsIgnoreCase("checkbox") || serviceQuestion.getType().equalsIgnoreCase("dropdown")) {
							serviceParentChildQuestionData.setQuestionId(serviceQuestion.getId());
							serviceParentChildQuestionData.setQuestionName(serviceQuestion.getQuestion() != null ? serviceQuestion.getQuestion() : "");
							serviceParentChildQuestionData.setOptionMap(serviceQuestion.getOptionMap() != null ? serviceQuestion.getOptionMap() : null);
							serviceParentChildQuestionData.setOptionLabel(serviceQuestion.getOptionLabelMap() != null ? serviceQuestion.getOptionLabelMap() : null);
							serviceParentChildQuestionData.setQuestionType(serviceQuestion.getType() != null ? serviceQuestion.getType() : "");
							serviceParentChildQuestionData.setParentQuestionId(serviceQuestion.getServiceQuestionId() != null ? serviceQuestion.getServiceQuestionId() : null);
							serviceParentChildQuestionDataList.add(serviceParentChildQuestionData);
							Query query = new Query(Criteria.where("questionId").is(serviceQuestion.getServiceQuestionId()))
									.addCriteria(Criteria.where("languageId").is(languageId.getLanguageId()))
									.addCriteria(Criteria.where("isActive").is(true))
									.addCriteria(new Criteria().orOperator(Criteria.where("dependentSubQuestionId").exists(false),
											Criteria.where("dependentSubQuestionId").is(0)));
							List<ServiceDependentQuestions> serviceDependentQuestionList = mongoTemplate.find(query, ServiceDependentQuestions.class);
							if (serviceDependentQuestionList != null && serviceDependentQuestionList.size() > 0) {
								LinkedList<ServiceParentChildQuestionData> dependentQuestionIds =
										getDependentQuestionIds(serviceDependentQuestionList, languageId.getLanguageId(), serviceParentChildQuestionData,null);
								serviceParentChildQuestionDataList.addAll(dependentQuestionIds);
							}
						}

					}
				}
				languageWiseQuestionIds.put(languageId.getLanguageId(), serviceParentChildQuestionDataList);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return languageWiseQuestionIds;
	}


	@Scheduled(cron = "0 0 0 * * *")
	public void changeCaseStatusOfCasesRaised() {
		try {
			if (isScheduled) {
				List<ChangeCaseStatusCommunityWise> communityIds = changeCaseStatusCommunityWiseRepository.findAll();
				for (ChangeCaseStatusCommunityWise changeCaseStatusCommunityWise : communityIds) {
					if (changeCaseStatusCommunityWise.getId() != null) {
						Instant now = Instant.now(); // current date
						Instant before = now.minus(Duration.ofDays(7));
						Instant AfterOneDay = now.minus(Duration.ofDays(6));
						SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
						Date currentDate = sdf.parse(sdf.format(Date.from(now)));
						Date minusSevenDate = sdf.parse(sdf.format(Date.from(before)));
						Date minusSixDate = sdf.parse(sdf.format(Date.from(AfterOneDay)));
						List<CaseSetForService> casesList = caseSetServiceRepository.findByCommunityIdAndCaseStatus_StatusAndIsActiveIsTrueAndCreatedDateBetween(
								changeCaseStatusCommunityWise.getId(), "Open", minusSevenDate, minusSixDate);
						List<CaseStatus> casesHistoryData = new ArrayList<>();
						List<CaseSetForService> casesRaisedList = new ArrayList<>();

						for (CaseSetForService casesData : casesList) {

							casesHistoryData = new ArrayList<>();

							CaseStatus caseStatus = new CaseStatus();
							caseStatus.setId(masterCaseStatusRepository.findByStatus(changeCaseStatusCommunityWise.getCaseStatus()).getId().intValue());
							caseStatus.setStatus("Unable to resolve");
							caseStatus.setCreatedDate(currentDate);
							caseStatus.setLastModifiedDate(currentDate);
							caseStatus.setCaseResponderId(changeCaseStatusCommunityWise.getUserId());

							CaseStatus caseHistory = new CaseStatus();
							caseHistory.setId(masterCaseStatusRepository.findByStatus("Open").getId().intValue());
							caseHistory.setStatus("Open");
							caseHistory.setCreatedDate(casesData.getCreatedDate());
							caseHistory.setLastModifiedDate(currentDate);
							caseHistory.setCaseResponderId(changeCaseStatusCommunityWise.getUserId());

							casesHistoryData.add(caseHistory);

							casesData.setCaseHistory(casesHistoryData);
							casesData.setCaseStatus(caseStatus);
							casesData.setLastModifiedDate(currentDate);
							casesRaisedList.add(casesData);
						}

						if (casesRaisedList != null && casesRaisedList.size() > 0)
							saveAll(casesRaisedList);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}


	public BasicDBObject serviceWisequestionWiseCount(String communityId, Long serviceId, Long questionId, List<String> res) {
		return casesAggregatedDataRepository.serviceWisequestionWiseCount(communityId, serviceId, questionId, res);
	}


	@Override
	public GetServiceUserDataChannelWiseResponse getUserDataServiceChannelWise(
			GetServiceUserDataChannelWiseRequest getServiceUserDataChannelWiseRequest, UserDTO userDTO) {
		try {
			Map<String, List<Map<String, Integer>>> channelWiseServiceMap = new HashMap<>();
			List<Map<String, Integer>> channelWiseFilterList = new ArrayList<>();
			Map<String, Integer> counter = new HashMap<>();
			Set<String> serviceIdChannelName = new LinkedHashSet<>();
			if (Objects.nonNull(getServiceUserDataChannelWiseRequest.getCommunityId())) {
				GetServiceUserDataChannelWiseResponse getServiceUserDataChannelWiseResponse = new GetServiceUserDataChannelWiseResponse();
				List<BasicDBObject> counterList = new ArrayList<>();
				if ((getServiceUserDataChannelWiseRequest.getDateFilter() != null
						&& Objects.nonNull(getServiceUserDataChannelWiseRequest.getDateFilter()))
						|| (getServiceUserDataChannelWiseRequest.getLocationFilters() != null
						&& Objects.nonNull(getServiceUserDataChannelWiseRequest.getLocationFilters()))
						|| nullCheckUserRegQuestions(getServiceUserDataChannelWiseRequest)) {
					Query query = new Query();
					if (getServiceUserDataChannelWiseRequest.getDateFilter() != null
							&& Objects.nonNull(getServiceUserDataChannelWiseRequest.getDateFilter())) {
						query.addCriteria(
								Criteria.where("createdDate").gte(getServiceUserDataChannelWiseRequest.getDateFilter().getFrom())
										.lte(getServiceUserDataChannelWiseRequest.getDateFilter().getTo()));
					}
					if (getServiceUserDataChannelWiseRequest.getLocationFilters() != null
							&& Objects.nonNull(getServiceUserDataChannelWiseRequest.getLocationFilters())) {

						if (null != getServiceUserDataChannelWiseRequest.getLocationFilters().getDistrict()) {
							query.addCriteria(Criteria.where("locationDetails.district")
									.in(getServiceUserDataChannelWiseRequest.getLocationFilters().getDistrict()));
						} else if (null != getServiceUserDataChannelWiseRequest.getLocationFilters().getProvince()) {
							query.addCriteria(Criteria.where("locationDetails.province")
									.in(getServiceUserDataChannelWiseRequest.getLocationFilters().getProvince()));
						} else if (null != getServiceUserDataChannelWiseRequest.getLocationFilters().getCountry()) {
							query.addCriteria(Criteria.where("locationDetails.country")
									.in(getServiceUserDataChannelWiseRequest.getLocationFilters().getCountry()));
						}
					}
					if (nullCheckUserRegQuestions(getServiceUserDataChannelWiseRequest)) {
						criteriaUtil.createCriteria(getServiceUserDataChannelWiseRequest
								.getUserRegistrationQuestionOptionData().getUserRegQuestionOptionData(), query);
						query.addCriteria(
								Criteria.where("communityId").is(getServiceUserDataChannelWiseRequest.getCommunityId()));
						query.fields().include("surveyCaseId");

					}
				}
				caseSetServiceRepository.getChannelWiseUserCount(getServiceUserDataChannelWiseRequest.getCommunityId());
				List<MasterChannelType> masterChannelTypeList = masterChannelTypeRepository.findByIsactive(true);

				Set<String> uniqueMasterChannelList = new HashSet<>();

				for (MasterChannelType masterChannelType : masterChannelTypeList) {
					uniqueMasterChannelList.add(masterChannelType.getChannelShortName());
				}

				List<MasterService> masterServiceLanguageWiseList = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByServiceIdAsc(getServiceUserDataChannelWiseRequest.getCommunityId(), getServiceUserDataChannelWiseRequest.getLanguageId() != null ? getServiceUserDataChannelWiseRequest.getLanguageId() : 1L);

				List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndIsActiveIsTrueOrderByServiceIdAsc(getServiceUserDataChannelWiseRequest.getCommunityId());

				Set<Long> uniqueMasterServiceList = new HashSet<>();

				for (MasterService masterServiceData : masterServiceList)
					uniqueMasterServiceList.add(masterServiceData.getServiceId());

				for (Long uniqueServiceId : uniqueMasterServiceList)
					for (String uniqueChannelName : uniqueMasterChannelList)
						serviceIdChannelName.add(String.valueOf(uniqueServiceId) + "_" + uniqueChannelName);

				if (Objects.nonNull(counterList) && !counterList.isEmpty() && counterList.size() > 0) {
					for (String serviceWisechannelName : serviceIdChannelName) {
						channelWiseFilterList = new ArrayList<>();
						for (BasicDBObject filterCasesData : counterList) {
							counter = new HashMap<>();
							if (filterCasesData.get("serviceId") != null && filterCasesData.get("channel") != null) {
								if (serviceWisechannelName.equalsIgnoreCase(filterCasesData.get("serviceId") + "_" + filterCasesData.get("channel"))) {
									counter.put("UniqueUser", (Integer) filterCasesData.get("uniqueUserCount"));
									counter.put("CaseCount", (Integer) filterCasesData.get("overAllCount"));
									channelWiseFilterList.add(counter);
								}
							} else if (filterCasesData.get("serviceId") != null && Objects.isNull(filterCasesData.get("channel"))) {
								if (serviceWisechannelName.equalsIgnoreCase(filterCasesData.get("serviceId") + "_" + "webapp")) {
									counter.put("UniqueUser", (Integer) filterCasesData.get("uniqueUserCount"));
									counter.put("CaseCount", (Integer) filterCasesData.get("overAllCount"));
									channelWiseFilterList.add(counter);
								}
							}
						}
						channelWiseServiceMap.put(serviceWisechannelName, channelWiseFilterList);
					}
					getServiceUserDataChannelWiseResponse.setCasesCountAsPerChannel(channelWiseServiceMap);
					getServiceUserDataChannelWiseResponse.setMasterServiceList(masterServiceLanguageWiseList);

					return getServiceUserDataChannelWiseResponse;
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

	private boolean nullCheckUserRegQuestions(GetServiceUserDataChannelWiseRequest getServiceUserDataChannelWiseRequest) {
		return null != getServiceUserDataChannelWiseRequest.getUserRegistrationQuestionOptionData() && null != getServiceUserDataChannelWiseRequest.getUserRegistrationQuestionOptionData().getUserRegQuestionOptionData() && !getServiceUserDataChannelWiseRequest.getUserRegistrationQuestionOptionData().getUserRegQuestionOptionData().isEmpty();
	}



		private void createCriteria(List<UserRegQuestionOptionData> listRegQuestionsList, Query query) {
			Criteria criteria = new Criteria();
			List<Criteria> mainCriteria = new ArrayList<>();
			for (UserRegQuestionOptionData questionIndicator : listRegQuestionsList) {
				innerCriteria(mainCriteria, questionIndicator);

			}
			criteria.andOperator(mainCriteria.toArray(new Criteria[mainCriteria.size()]));

			query.addCriteria(criteria);
		}


		private void innerCriteria(List<Criteria> mainCriteria, UserRegQuestionOptionData questionIndicator) {

			if(null!=questionIndicator.getOptionMap() && !questionIndicator.getOptionMap().isEmpty())
			{
			mainCriteria.add(Criteria.where("userRegistrationQuestionList")
					.elemMatch(Criteria.where("questionId").in(questionIndicator.getQuestionIds())
							.and("response").in(questionIndicator.getOptionMap())));
		}
			if (null != questionIndicator.getDependentUserRegQuestionOptionData()
					&& !questionIndicator.getDependentUserRegQuestionOptionData().isEmpty()) {
				for (UserRegQuestionOptionData dependent : questionIndicator
						.getDependentUserRegQuestionOptionData()) {
					if(null!=dependent.getOptionMap() && !dependent.getOptionMap().isEmpty())
					{
					mainCriteria.add(
							Criteria.where("userRegistrationQuestionList").elemMatch(
									Criteria.where("questionId").in(dependent.getQuestionIds())
											.and("response").in(dependent.getOptionMap())));
					}
					if(null != dependent.getDependentUserRegQuestionOptionData()
							&& !dependent.getDependentUserRegQuestionOptionData().isEmpty())
					{
					innerCriteria(mainCriteria,dependent);
					}

				}
			}

		}

	/**
	 * Retrieves the report line list data based on the provided request and user details.
	 *
	 * @param getReportLineListDataRequest the request object containing the filter criteria
	 * @param userDTO the user details
	 * @return a list of GetReportLineListDataResponse containing the report line list data
	 * @throws NotFoundException if the input parameters are incorrect
	 * @throws InternalServerException if an internal server error occurs
	 */
	@Override
	public List<GetReportLineListDataResponse> getReportLineListData(GetReportLineListDataRequest getReportLineListDataRequest, UserDTO userDTO) {

		try {
			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			String jsonString = objectMapper.writeValueAsString(getReportLineListDataRequest);
			Query cacheQuery = new Query(Criteria.where("keyIdentifier").regex("getReportLineListDataRequest"))
					.addCriteria(Criteria.where("key").is(jsonString));
			logger.error("Fetching Cache data from database getReportLineListDataRequest - CommunityCacheData ");
			List<CommunityCacheData> retrivedData = mongoTemplate.find(cacheQuery, CommunityCacheData.class);

			if (getReportLineListDataRequest.getLoadAllData() && !retrivedData.isEmpty()) {
				logger.error("Fetching Cache data from database getReportLineListDataRequest");
				List<GetReportLineListDataResponse> reponse = new ArrayList<>();
				for (CommunityCacheData data : retrivedData) {
					reponse.addAll(data.getGetReportLineListDataResponse());
				}
				return reponse;
			} else {

				setFilterData(getReportLineListDataRequest);

				if (getReportLineListDataRequest.getCommunityId() != null && getReportLineListDataRequest.getLanguageId() != null) {
					boolean isRoleExistsByCommunityIdAndRoleId = roleSpecificContentRepository.existsByCommunityIdAndRoleId(
							getReportLineListDataRequest.getCommunityId(),
							getReportLineListDataRequest.getRoleId());
					setFilterDetails(getReportLineListDataRequest, isRoleExistsByCommunityIdAndRoleId);
					Query filteredQuery = new Query();
					Set<Long> filteredUsers = userUtil.getFilteredUsers(getReportLineListDataRequest, filteredQuery);
					Query serviceQuery = new Query(Criteria.where(CaseSetConstants.COMMUNITY_ID).is(getReportLineListDataRequest.getCommunityId()))
							.addCriteria(Criteria.where(CaseSetConstants.LANGUAGE_ID).is(getReportLineListDataRequest.getLanguageId()))
							.addCriteria(Criteria.where(CaseSetConstants.IS_ACTIVE).is(true));
					serviceQuery.fields().include(CaseSetConstants.SERVICE_ID).include(CaseSetConstants.LANGUAGE_ID).include(CaseSetConstants.NAME);
					List<MasterService> masterService = mongoTemplate.find(serviceQuery, MasterService.class);
					Map<Long, String> languageIdServiceMap = new HashMap<>();
					for (MasterService service : masterService) {
						languageIdServiceMap.put(service.getServiceId(), service.getName());
					}

					Query query1 = new Query(Criteria.where(CaseSetConstants.COMMUNITY_ID).is(getReportLineListDataRequest.getCommunityId()));
					IndicatorQuestionLinking indicatorQuestionLinking = mongoTemplate.findOne(query1, IndicatorQuestionLinking.class);

					GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest =
							IndicatorCountQuestionWiseRequestUtil.getGetIndicatorCountQuestionWiseRequest(getReportLineListDataRequest);

					Comparator<CaseSetForService> comparator = Comparator.comparing(CaseSetForService::getCreatedDate).reversed().thenComparing(CaseSetForService::getId);
					TreeSet<CaseSetForService> caseList = new TreeSet<>(comparator);
					Set<Long> indicatorIds = new HashSet<Long>();
					Set<Long> userIds = new HashSet<>();
					Map<String, Set<Long>> indicatorWiseCases = new HashMap<>();
					PrepareCaseListDTO prepareCaseListDTO = PrepareCaseListDTO.builder()
							.reportLineListDataRequest(getReportLineListDataRequest)
							.filteredUsers(filteredUsers)
							.indicatorQuestionLinking(indicatorQuestionLinking)
							.indicatorCountQuestionWiseRequest(getIndicatorCountQuestionWiseRequest)
							.caseList(caseList)
							.indicatorIds(indicatorIds)
							.userIds(userIds)
							.indicatorWiseCases(indicatorWiseCases)
							.build();
					caseListUtil.prepareCaseList(prepareCaseListDTO);
					//Getting User Details - Optimized
					Query activatedCommunities = new Query(Criteria.where(CaseSetConstants._ID).in(indicatorIds).and(CaseSetConstants.ACTIVATED_COMMUNITY_ID).in(getReportLineListDataRequest.getCommunityId()));
					List<MasterIndicatorMapping> activeIndicator = mongoTemplate.find(activatedCommunities, MasterIndicatorMapping.class);

					Map<Long, UserRegistrationInfo> userDetails = new HashMap<>();
					Query query = new Query(Criteria.where(CaseSetConstants.USER_ID).in(userIds));
					List<UserRegistrationInfo> userRegistrationList = mongoTemplate.find(query, UserRegistrationInfo.class);
					userRegistrationList.stream().forEach(user -> userDetails.put(user.getUserId(), user));

					List<RegistrationDependentQuestions> depQuesList = registrationDependentQuestionsRepository
							.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(getReportLineListDataRequest.getCommunityId(),
									getReportLineListDataRequest.getLanguageId());

					List<GetReportLineListDataResponse> response = new ArrayList<>();
					List<RegistrationQuestions> registrationQuestionList = registrationQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(getReportLineListDataRequest.getCommunityId(),
							getReportLineListDataRequest.getLanguageId());

					ConcurrentHashMap<Integer, RegistrationQuestions> registrationQuestionMap =
							new ConcurrentHashMap<>();

					registrationQuestionList.parallelStream()
							.forEach(registrationQuestions ->
									registrationQuestionMap.put(registrationQuestions.getQuestionId().intValue(), registrationQuestions)
							);

					Set<Long> breakOnRepeat = new HashSet<>();

					Query healthWorkerQuery = new Query(
							Criteria.where(CaseSetConstants.COMMUNITY_ID).is(getReportLineListDataRequest.getCommunityId())
									.and(CaseSetConstants.USER_NAME).ne(null)
					);

					List<User> healthWorkers = mongoTemplate.find(healthWorkerQuery, User.class);

					Map<Long, String> healthWorkerIdUsernameMap = healthWorkers.stream()
							.collect(Collectors.toMap(User::getId, User::getUserName));

					caseSetResponseUtil.prepareResponse(languageIdServiceMap, caseList, indicatorWiseCases, activeIndicator, userDetails, depQuesList, response, registrationQuestionMap, breakOnRepeat, healthWorkerIdUsernameMap);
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

	/**
	 * Sets the filter details for the given GetReportLineListDataRequest.
	 *
	 * @param getReportLineListDataRequest the request object containing filter details
	 * @param isRoleExistsByCommunityIdAndRoleId a boolean indicating if the role exists by community ID and role ID
	 */
	private void setFilterDetails(GetReportLineListDataRequest getReportLineListDataRequest, boolean isRoleExistsByCommunityIdAndRoleId) {
		if (getReportLineListDataRequest.getRoleId() != null
				&& isRoleExistsByCommunityIdAndRoleId
				&& getReportLineListDataRequest.getIsDefaultFilters()) {
			globalFiltersUtil.setGlobalFilterIfRoleIdPresent(getReportLineListDataRequest);
		} else if (getReportLineListDataRequest.getRoleId() != null
				&& isRoleExistsByCommunityIdAndRoleId
				&& !getReportLineListDataRequest.getIsDefaultFilters()) {
			filterUtil.setFiltersDetails(getReportLineListDataRequest);
		}
	}

	/**
	 * Sets the filter data for the given GetReportLineListDataRequest.
	 *
	 * @param getReportLineListDataRequest the request object containing filter data
	 */
	private static void setFilterData(GetReportLineListDataRequest getReportLineListDataRequest) {
		if (getReportLineListDataRequest.getGlobalFilters() == null) {
			getReportLineListDataRequest.setGlobalFilters(new GlobalFilters());
		}

		if (getReportLineListDataRequest.getGlobalFilters().getUserRegistrationFilterData() == null) {
			getReportLineListDataRequest.getGlobalFilters().setUserRegistrationFilterData(new UserRegistrationQuestionOptionData());
		}
	}
 

	@Override
	public String bulkServiceLaporTB(String communityId, Long languageId, MultipartFile file, Long serviceId,
									 UserDTO userDTO) {
		try {

			String fileUploadPath = surveyCasesUploadPath;
			file.transferTo(new File(fileUploadPath + file.getOriginalFilename()));

			File uploadfileObj = new File(fileUploadPath + file.getOriginalFilename());
			GetRegistrationQuestionsRequest request = new GetRegistrationQuestionsRequest();
			GetSurveySectionQuestionsBySectionIdRequest surveyRequest = new GetSurveySectionQuestionsBySectionIdRequest();
			AddApplicantRequest addApplicantRequest = new AddApplicantRequest();
			addApplicantRequest.setCommunityId(communityId);

			addApplicantRequest.setPreferredLanguageId(languageId);

			RegistrationInfoList regInfoListObj = new RegistrationInfoList();
			RegistrationInfo registrationInfo = new RegistrationInfo();
			LinkedList<RegistrationInfo> regInfoList = new LinkedList<>();
			List<List<QuestionResponse>> surveysList = new ArrayList<>();
			List<RegistrationInfoList> registrationList = new ArrayList<>();
			List<QuestionResponse> questionResponseList = new ArrayList<>();
			LinkedList<CaseStatus> caseStatusList = new LinkedList<>();
			QuestionResponse quesResp = new QuestionResponse();
			QuestionResponse depQuesResp = new QuestionResponse();
			List<QuestionResponse> depQuesList = new ArrayList<>();
			request.setCommunityId(communityId);
			request.setLanguageId(languageId);
			request.setIsFilters(true);
			ExcelToJSONConverterLaporTB converter = new ExcelToJSONConverterLaporTB();
			JsonNode data = converter.excelToJson(uploadfileObj);

			List<MasterCaseStatus> masterCaseStatusList = masterCaseStatusRepository.findAll();
			surveyRequest.setCommunityId(communityId);
			surveyRequest.setLanguageId(languageId);
			GetQuestionsByServiceRequest getQuestionsByServiceRequest = new GetQuestionsByServiceRequest();
			getQuestionsByServiceRequest.setCommunityId(communityId);
			getQuestionsByServiceRequest.setLanguageId(languageId);
			getQuestionsByServiceRequest.setServiceId(serviceId);
			List<GetRegistrationQuestionsResponse> regQuesList = registrationServiceImpl.getRegistrationQuestionsForDashboard(request, userDTO);
			List<GetQuestionsByServiceResponse> serviceListLikeDashbaord = getInvolvedServiceImpl.getQuestionsByServiceIdForDashboard(getQuestionsByServiceRequest, userDTO);
			quesResp = questionProcessingUtil.prepareDepQuestionList(questionResponseList, quesResp, depQuesList, serviceListLikeDashbaord);
			RegistrationInfoList registrationInfoList = new RegistrationInfoList();
			UserRegistrationQuestionsUtil.prepareRegistrationInfoList(registrationInfo, regInfoList, regQuesList);

			registrationInfoList.setRegistrationInfo(regInfoList);
			registrationInfoList.setLanguageId(languageId);

			Iterator<Entry<String, JsonNode>> fields = data.fields();
			while (fields.hasNext()) {
				Entry<String, JsonNode> field = fields.next();
				JsonNode array = field.getValue();
				for (JsonNode jsonNode : array) {
					List<RegistrationInfo> tempRegistrationList = new ArrayList<RegistrationInfo>();
					tempRegistrationList = deepCopyArrayList(regInfoList);

					List<QuestionResponse> tempQuestionResponseList = new ArrayList<QuestionResponse>();
					tempQuestionResponseList = deepCopyForServiceQues(questionResponseList);
					regInfoListObj = new RegistrationInfoList();
					Iterator<Entry<String, JsonNode>> subNodes = jsonNode.fields();
					while (subNodes.hasNext()) {
						boolean conditionCheckFlag = Boolean.FALSE;
						Entry<String, JsonNode> subNodesValue = subNodes.next();
						if (subNodesValue.getValue().asText() != "") {

							CaseStatusUtil.prepareCaseStatusList(caseStatusList, masterCaseStatusList, subNodesValue);
							int regIndex = 0;
							conditionCheckFlag = RegistrationUtil.generateTempRegistration(regInfoList, tempRegistrationList, conditionCheckFlag, subNodesValue, regIndex);
							int index = 0;
							if (!conditionCheckFlag) {
								RegistrationUtil.prepareResponses(questionResponseList, quesResp, tempQuestionResponseList, subNodesValue, index);
							}

							regInfoListObj.setRegistrationInfo(tempRegistrationList);

						}
					}
					RegistrationInfoList tempRegInfoListObj = new RegistrationInfoList();
					tempRegInfoListObj = regInfoListObj;
					tempRegInfoListObj.setLanguageId(languageId);
					registrationList.add(tempRegInfoListObj);
					surveysList.add(tempQuestionResponseList);
				}

			}
			addCasesForService(communityId, languageId, serviceId, userDTO, addApplicantRequest, surveysList, registrationList, caseStatusList);
			return "Registration and Survey Raised";
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void addCasesForService(String communityId, Long languageId, Long serviceId, UserDTO userDTO, AddApplicantRequest addApplicantRequest, List<List<QuestionResponse>> surveysList, List<RegistrationInfoList> registrationList, LinkedList<CaseStatus> caseStatusList) {
		for (int i = 0; i < registrationList.size(); i++) {
			DeviceDetails dd = new DeviceDetails();
			String serialNumber = "f0444753f024c3b7f7ca4c8de00a51cc-" + String.valueOf(SequenceGenerator.generateSequence(User.SERIAL_ID));
			dd.setSerialNumber(serialNumber);
			addApplicantRequest.setCommunityId(communityId);

			addApplicantRequest.setDeviceDetails(dd);
			addApplicantRequest.setRegistrationInfoList(registrationList.get(i));
			addApplicantRequest.setLaporTBUserFlag(Boolean.TRUE);

			AddApplicantResponse addApplicantResponse = userServiceImpl.addApplicant(addApplicantRequest, userDTO);

			AddCaseForServiceRequest addCaseForServiceRequest = new AddCaseForServiceRequest();
			UserDetails usd = new UserDetails();
			usd.setSerialNumber(serialNumber);
			addCaseForServiceRequest.setUserDetails(usd);
			addCaseForServiceRequest.setUserId(addApplicantResponse.getUserId());
			addCaseForServiceRequest.setCommunityId(communityId);
			addCaseForServiceRequest.setLanguageId(languageId);
			addCaseForServiceRequest.setServiceId(serviceId);
			addCaseForServiceRequest.setQuestionResponse(surveysList.get(i));
			addCaseForServiceRequest.setCaseStatus(caseStatusList.get(i));
			addCaseForService(addCaseForServiceRequest, userDTO);

		}
	}

	public void serviceDepQuesCapture(QuestionResponse quesResp, Entry<String, JsonNode> subNodesValue,
									  QuestionResponse serviceQues, int index, List<QuestionResponse> tempQuestionResponseList, int depServiceQues, List<String> responseList) {

		Response response = new Response();
		JSONArray value = new JSONArray();
		if (serviceQues.getDependentQuestionResponse().get(depServiceQues).getOptionMap() != null && !serviceQues.getDependentQuestionResponse().get(depServiceQues).getOptionMap().isEmpty()) {
			for (Entry<String, String> option : serviceQues.getDependentQuestionResponse().get(depServiceQues).getOptionMap().entrySet()) {

				if (subNodesValue.getValue().asText().replace("\"", " ").trim().equalsIgnoreCase(option.getValue().trim())) {
					value.add(option.getKey());

					response.setValue(value);
					responseList.add(option.getKey());
				}
			}
		} else {
			value.add(subNodesValue.getValue().asText());
			response.setValue(value);
			if (!StringUtils.isEmpty(subNodesValue.getValue().asText())) {
				responseList.add(subNodesValue.getValue().asText());
			}
		}
		tempQuestionResponseList.get(index - 1).getDependentQuestionResponse().get(depServiceQues).setResponse(response);
		quesResp.setResponse(response);

	}

	public QuestionResponse secondLevelDepQuesCapture(QuestionResponse quesResp, Entry<String, JsonNode> subNodesValue,
													  QuestionResponse serviceQues, int index, List<QuestionResponse> tempQuestionResponseList, int depServiceQues, List<String> responseList, int secondLevelDependent) {

		logger.info("Calling CaseSetServiceImpl - inside secondLevelDepQuesCapture mehod");

		QuestionResponse questionResponse = serviceQues.getDependentQuestionResponse().get(secondLevelDependent);
		if (Objects.nonNull(questionResponse) && questionResponse.getQuestion().equalsIgnoreCase(subNodesValue.getKey())) {
			Response response = new Response();
			JSONArray value = new JSONArray();
			if (questionResponse.getOptionMap() != null && !questionResponse.getOptionMap().isEmpty()) {
				for (Entry<String, String> option : questionResponse.getOptionMap().entrySet()) {
					if (subNodesValue.getValue().asText().trim().equalsIgnoreCase(option.getValue().trim())) {
						value.add(option.getKey());
						response.setValue(value);
						responseList.add(option.getKey());
					}
				}
			} else {
				value.add(subNodesValue.getValue().asText());
				response.setValue(value);
				if (!StringUtils.isEmpty(subNodesValue.getValue().asText())) {
					responseList.add(subNodesValue.getValue().asText());
				}
			}
			tempQuestionResponseList.get(index - 1).getDependentQuestionResponse().get(depServiceQues).getDependentQuestionResponse().get(secondLevelDependent).setResponse(response);
			quesResp.setResponse(response);
			return tempQuestionResponseList.get(index - 1).getDependentQuestionResponse().get(depServiceQues).getDependentQuestionResponse().get(secondLevelDependent);
		}
		return new QuestionResponse();

	}


	public List<RegistrationInfo> deepCopyArrayList(List<RegistrationInfo> originalList) {
		// create a new list to hold the deep copy of the objects
		List<RegistrationInfo> deepCopyList = new ArrayList<RegistrationInfo>();

		// iterate over each object in the original list and create a deep copy of it
		for (RegistrationInfo originalObject : originalList) {

			// create a new object for the deep copy
			RegistrationInfo deepCopyObject = new RegistrationInfo();


			deepCopyObject.setQuestionId(originalObject.getQuestionId() != null ? originalObject.getQuestionId() : null);
			deepCopyObject.setQuestionName(originalObject.getQuestionName() != null ? originalObject.getQuestionName() : null);
			deepCopyObject.setName(originalObject.getName() != null ? originalObject.getName() : null);
			deepCopyObject.setQuestionType(originalObject.getQuestionType() != null ? originalObject.getQuestionType() : null);

			if (originalObject.getOptionMap() != null) {
				Map<Integer, String> optionMapCopy = new HashMap<>();
				for (Entry<Integer, String> entry : originalObject.getOptionMap().entrySet()) {
					optionMapCopy.put(entry.getKey(), entry.getValue() != null ? entry.getValue() : null);
				}
				deepCopyObject.setOptionMap(optionMapCopy);
			} else {
				deepCopyObject.setOptionMap(null);
			}

			if (originalObject.getResponse() != null) {
				List<String> responseCopy = new ArrayList<>(originalObject.getResponse());
				deepCopyObject.setResponse(responseCopy);
			} else {
				deepCopyObject.setResponse(null);
			}

			deepCopyObject.setQuestionCategory(originalObject.getQuestionCategory() != null ? originalObject.getQuestionCategory() : null);

			if (originalObject.getDependentQuestionsList() != null) {
				List<RegistrationInfo> dependentQuestionsListCopy = new ArrayList<>();
				dependentQuestionsListCopy = deepCopyArrayList(originalObject.getDependentQuestionsList());
				deepCopyObject.setDependentQuestionsList(dependentQuestionsListCopy);
			} else {
				deepCopyObject.setDependentQuestionsList(null);
			}

			deepCopyObject.setReferenceRegistrationQuestionId(originalObject.getReferenceRegistrationQuestionId() != null ? originalObject.getReferenceRegistrationQuestionId() : null);
			deepCopyObject.setReferenceRegistrationSubQuestionId(originalObject.getReferenceRegistrationSubQuestionId() != null ? originalObject.getReferenceRegistrationSubQuestionId() : null);
			deepCopyObject.setReferenceRegistrationDependentSubQuestionId(originalObject.getReferenceRegistrationDependentSubQuestionId() != null ? originalObject.getReferenceRegistrationDependentSubQuestionId() : null);
			deepCopyObject.setDependentQuestionFlag(originalObject.getDependentQuestionFlag() != null ? originalObject.getDependentQuestionFlag() : null);

			if (originalObject.getSelectedOption() != null) {
				List<String> selectedOptionCopy = new ArrayList<>(originalObject.getSelectedOption());
				deepCopyObject.setSelectedOption(selectedOptionCopy);
			} else {
				deepCopyObject.setSelectedOption(null);
			}

			deepCopyObject.setBotQuestionName(originalObject.getBotQuestionName() != null ? originalObject.getBotQuestionName() : null);

			deepCopyList.add(deepCopyObject);
		}

		// return the deep copy list
		return deepCopyList;
	}

	public List<QuestionResponse> deepCopyForServiceQues(List<QuestionResponse> originalList) {
		// create a new list to hold the deep copy of the objects
		List<QuestionResponse> deepCopyList = new ArrayList<QuestionResponse>();

		// iterate over each object in the original list and create a deep copy of it
		for (QuestionResponse originalObject : originalList) {

			// create a new object for the deep copy
			QuestionResponse deepCopyObject = new QuestionResponse();

			// copy each field from the original object to the new object
			deepCopyObject.setId(originalObject.getId() != null ? originalObject.getId() : null);
			deepCopyObject.setTitle(originalObject.getTitle() != null ? originalObject.getTitle() : null);
			deepCopyObject.setDescription(originalObject.getDescription() != null ? originalObject.getDescription() : null);
			deepCopyObject.setQuestion(originalObject.getQuestion() != null ? originalObject.getQuestion() : null);
			deepCopyObject.setType(originalObject.getType() != null ? originalObject.getType() : null);
			deepCopyObject.setIsMandatory(originalObject.getIsMandatory() != null ? originalObject.getIsMandatory() : null);

			// create a new map for the optionMap field and copy its elements
			Map<String, String> optionMapCopy = new HashMap<String, String>();
			if (originalObject.getOptionMap() != null) {
				for (Entry<String, String> entry : originalObject.getOptionMap().entrySet()) {
					optionMapCopy.put(entry.getKey(), entry.getValue() != null ? entry.getValue() : null);
				}
			}
			deepCopyObject.setOptionMap(optionMapCopy);

			// create a new map for the optionWeightageMap field and copy its elements
			Map<String, Integer> optionWeightageMapCopy = new HashMap<String, Integer>();
			if (originalObject.getOptionWeightageMap() != null) {
				for (Entry<String, Integer> entry : originalObject.getOptionWeightageMap().entrySet()) {
					optionWeightageMapCopy.put(entry.getKey(), entry.getValue() != null ? entry.getValue() : null);
				}
			}
			deepCopyObject.setOptionWeightageMap(optionWeightageMapCopy);

			// create a new list for the dependentQuestionResponse field and copy its elements
			List<QuestionResponse> dependentQuestionResponseCopy = new ArrayList<QuestionResponse>();
			if (originalObject.getDependentQuestionResponse() != null) {
				dependentQuestionResponseCopy = deepCopyForServiceQues(originalObject.getDependentQuestionResponse());
			}
			deepCopyObject.setDependentQuestionResponse(dependentQuestionResponseCopy);

			// create a new list for the selectedOption field and copy its elements
			List<String> selectedOptionCopy = new ArrayList<String>();
			if (originalObject.getSelectedOption() != null) {
				for (String selectedOption : originalObject.getSelectedOption()) {
					selectedOptionCopy.add(selectedOption != null ? selectedOption : null);
				}
			}
			deepCopyObject.setSelectedOption(selectedOptionCopy);

			deepCopyObject.setSurveySectionQuestionId(originalObject.getSurveySectionQuestionId() != null ? originalObject.getSurveySectionQuestionId() : null);
			deepCopyObject.setReferenceSurveySectionQuestionId(originalObject.getReferenceSurveySectionQuestionId() != null ? originalObject.getReferenceSurveySectionQuestionId() : null);
			deepCopyObject.setReferenceSurveySectionSubQuestionId(originalObject.getReferenceSurveySectionSubQuestionId() != null ? originalObject.getReferenceSurveySectionSubQuestionId() : null);
			deepCopyObject.setReferenceSurveySectionDependentSubQuestionId(originalObject.getReferenceSurveySectionDependentSubQuestionId() != null ?
					originalObject.getReferenceSurveySectionDependentSubQuestionId() : null);

			deepCopyObject.setReferenceSurveySectionSubQuestionId(originalObject.getReferenceSurveySectionSubQuestionId() != null ? originalObject.getReferenceSurveySectionSubQuestionId() : null);
			deepCopyObject.setReferenceSurveySectionDependentSubQuestionId(originalObject.getReferenceSurveySectionDependentSubQuestionId() != null ? originalObject.getReferenceSurveySectionDependentSubQuestionId() : null);
			deepCopyObject.setServiceQuestionId(originalObject.getServiceQuestionId() != null ? originalObject.getServiceQuestionId() : null);
			deepCopyObject.setReferenceServiceQuestionId(originalObject.getReferenceServiceQuestionId() != null ? originalObject.getReferenceServiceQuestionId() : null);
			deepCopyObject.setReferenceServiceSubQuestionId(originalObject.getReferenceServiceSubQuestionId() != null ? originalObject.getReferenceServiceSubQuestionId() : null);
			deepCopyObject.setReferenceServiceDependentSubQuestionId(originalObject.getReferenceServiceDependentSubQuestionId() != null ? originalObject.getReferenceServiceDependentSubQuestionId() : null);
			deepCopyObject.setDependentQuestionFlag(originalObject.getDependentQuestionFlag() != null ? originalObject.getDependentQuestionFlag() : null);
			deepCopyList.add(deepCopyObject);

		}
		return deepCopyList;
	}

	@Override
	public ReportLineListExcelGenerationResponse reportLineListExcelGeneration(
			ReportLineListExcelGenerationRequest reportLineListExcelGenerationRequest, UserDTO userDTO) {
			
			
			logger.info("RasabotServiceImpl - Inside reportLineListExcelGenerationRequest method");
			ReportLineListExcelGenerationResponse reportLineListExcelGenerationResponse = new ReportLineListExcelGenerationResponse();
			String fileData = null;
			try {
				
			if (!reportLineListExcelGenerationRequest.getScheduledFlag()) {
				GetReportLineListDataRequest getReportLineListDataRequest = new GetReportLineListDataRequest();
				
				getReportLineListDataRequest.setCommunityId(reportLineListExcelGenerationRequest.getCommunityId());
				getReportLineListDataRequest.setLanguageId(reportLineListExcelGenerationRequest.getLanguageId());
				getReportLineListDataRequest.setLoadAllData(true);
				getReportLineListDataRequest.setRoleId((reportLineListExcelGenerationRequest.getRoleId() == null || !masterCommunityRoleRepo.existsByCommunityIdAndId(getReportLineListDataRequest.getCommunityId(), reportLineListExcelGenerationRequest.getRoleId())) ? null : reportLineListExcelGenerationRequest.getRoleId());
				Query cacheQuery = new Query(Criteria.where("keyIdentifier").regex("getReportLineListDataRequest"));
				mongoTemplate.remove(cacheQuery, CommunityCacheData.class);
					
					// Getting the total case count
		            long caseCount = mongoTemplate.count(
		                    new Query(Criteria.where("communityId").is(getReportLineListDataRequest.getCommunityId())
		                            .and("languageId").is(getReportLineListDataRequest.getLanguageId())
		                            .and("isActive").is(true)),
		                    CaseSetForService.class
		            );
 
		            Long limit = 10000L;
		            Long skip = 0L;
		            String filePath = null;
		    		SXSSFWorkbook workbook = new SXSSFWorkbook();
					Sheet sheet = workbook.createSheet("Report");
					SXSSFSheet sxssfSheet = (SXSSFSheet) sheet;
					sxssfSheet.setRandomAccessWindowSize(100);
					
					//formatter
					CellStyle cellStyle = workbook.createCellStyle();
					CreationHelper createHelper = workbook.getCreationHelper();
					cellStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd-MMM-yy"));
					
					String fileName = (getReportLineListDataRequest.getRoleId()!=null)?"/" + getReportLineListDataRequest.getCommunityId()+ "_" + getReportLineListDataRequest.getLanguageId() +"_"+getReportLineListDataRequest.getRoleId() + ".xlsx":"/" + getReportLineListDataRequest.getCommunityId() + "_" + getReportLineListDataRequest.getLanguageId() + ".xlsx" ;
 
//		            while (skip < caseCount) {
//		                getReportLineListDataRequest.setLimitFrom(skip.intValue());
//		                getReportLineListDataRequest.setLimitTo(limit.intValue());
//		                getReportLineListDataRequest.setLimitToApply(true);
//		                
//		                // Fetch the current batch
//		                List<GetReportLineListDataResponse> list = getReportLineListData(getReportLineListDataRequest, userDTO);
//		                filePath = ReportLineListExcelGeneration(list,reportLineListExcelGenerationRequest.getCommunityId(),reportLineListExcelGenerationRequest.getLanguageId(),Boolean.FALSE,getReportLineListDataRequest.getRoleId(), sheet, skip, cellStyle);
//		                
//		                if (skip % 100 == 0) {
//					        sxssfSheet.flushRows();
//					    }
// 
//						skip=skip+10000;
//						limit=limit+10000;
//						filePath = reportlinelistpath.concat(fileName);
//		            }
					Long batchSize = 10000L;;
					while (true) {

					    getReportLineListDataRequest.setLimitFrom(skip.intValue());
					    getReportLineListDataRequest.setLimitTo(skip.intValue()+ batchSize.intValue());
					    getReportLineListDataRequest.setLimitToApply(true);

					    List<GetReportLineListDataResponse> list =
					        getReportLineListData(getReportLineListDataRequest, userDTO);

					    if (list.isEmpty()) break; //

					    filePath = ReportLineListExcelGeneration(list,reportLineListExcelGenerationRequest.getCommunityId(),reportLineListExcelGenerationRequest.getLanguageId(),Boolean.FALSE,getReportLineListDataRequest.getRoleId(), sheet, skip, cellStyle);

					    skip += batchSize;
					}
					
		            
		            filePath= (reportLineListExcelGenerationRequest.getRoleId() == null || !masterCommunityRoleRepo.existsByCommunityIdAndId(reportLineListExcelGenerationRequest.getCommunityId(),reportLineListExcelGenerationRequest.getRoleId()))?
							reportlinelistpath + "/" + reportLineListExcelGenerationRequest.getCommunityId() + "_" + reportLineListExcelGenerationRequest.getLanguageId() + ".xlsx":
							reportlinelistpath + "/" + reportLineListExcelGenerationRequest.getCommunityId() + "_" + reportLineListExcelGenerationRequest.getLanguageId() + "_" +reportLineListExcelGenerationRequest.getRoleId()+ ".xlsx";
 
		            System.setProperty("javax.xml.transform.TransformerFactory", "com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
		          
					File directory = new File(reportlinelistpath);
					if (!directory.exists())
						directory.mkdir();
					
					FileOutputStream fileOut = new FileOutputStream(reportlinelistpath.concat(fileName));
					workbook.write(fileOut);
					fileOut.close();
					workbook.dispose();
					workbook.close();
 
					if (filePath != null) {
						fileData = fileToByteArray.encoder(filePath);
					}
 
					reportLineListExcelGenerationResponse.setFilePath(filePath);
 
					reportLineListExcelGenerationResponse.setFileData(filePath != null ? fileData : null);
 
					return reportLineListExcelGenerationResponse;
 
				}
				else {
						String filePath= (reportLineListExcelGenerationRequest.getRoleId() == null || !masterCommunityRoleRepo.existsByCommunityIdAndId(reportLineListExcelGenerationRequest.getCommunityId(),reportLineListExcelGenerationRequest.getRoleId()))?
										reportlinelistpath + "/" + reportLineListExcelGenerationRequest.getCommunityId() + "_" + reportLineListExcelGenerationRequest.getLanguageId() + ".xlsx":
										reportlinelistpath + "/" + reportLineListExcelGenerationRequest.getCommunityId() + "_" + reportLineListExcelGenerationRequest.getLanguageId() + "_" +reportLineListExcelGenerationRequest.getRoleId()+ ".xlsx";
 
				if (filePath != null) {
					File file = new File(filePath);
 
					if (file.exists() && file.isFile()) {
						fileData = fileToByteArray.encoder(filePath);
					} else {
						filePath = reportlinelistpath + "/" + reportLineListExcelGenerationRequest.getCommunityId() + "_" + reportLineListExcelGenerationRequest.getLanguageId() + ".xlsx";
						file = new File(filePath);
						if (file.exists() && file.isFile()) {
							fileData = fileToByteArray.encoder(filePath);
						} else {
							throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
						}
					}
				}
						
						reportLineListExcelGenerationResponse.setFilePath(filePath);
						
				if (fileData != null && !fileData.isEmpty()) {
					reportLineListExcelGenerationResponse.setFileData(filePath != null ? fileData : null);
				} else {
					throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
				}
					
					
				return reportLineListExcelGenerationResponse;
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;
 
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
		
		static int lastColumnIndex=0;
		static int deviceDetailsStartColumn = 0;
		static HashSet<String> columnNames = new HashSet<>();
		static HashMap<String, Long> columns = new HashMap<>();
		private static final String[] DEVICE_DETAIL_HEADERS = {
				"Device Version",
				"Cordova Version",
				"Device Model",
				"Device Manufacturer",
				"Device Serial Number",
				"Device UUID",
				"Device Platform"
		};
        private String ReportLineListExcelGeneration(List<GetReportLineListDataResponse> excelReportDataList, String communityId,Long languageId,Boolean scheduledFlag, Long roleId,Sheet sheet,Long skip,CellStyle cellStyle) throws IOException {
			
		Collections.sort(excelReportDataList, (data1, data2) -> {
			if (data1.getReportedDate() == null && data2.getReportedDate() == null) {
				return 0;
			} else if (data1.getReportedDate() == null) {
				return 1;
			} else if (data2.getReportedDate() == null) {
				return -1;
			}
			return data2.getReportedDate().compareTo(data1.getReportedDate());
		});
			
			
			Query query = new Query(Criteria.where("communityId").is(communityId))
					.addCriteria(Criteria.where("languageId").is(languageId))
					.addCriteria(Criteria.where("labelType").is("Dashboard"))
					.addCriteria(Criteria.where("isactive").is(true));
				query.fields().include("label");
				Map<String, String> translations=new HashMap<String, String>();
				try {
				translations = mongoTemplate.findOne(query,Translations.class).getLabel();
				}catch(Exception e)
				{
				logger.info("Translation Not found");
				}
			String fileName = (roleId!=null)?"/" + communityId + "_" + languageId +"_"+roleId + ".xlsx":"/" + communityId + "_" + languageId + ".xlsx" ;
			Map<String,String> locationMasterMap = new HashMap<>();
		HashMap<String, Long> column = new HashMap<>();
		HashSet<String> columnName = new HashSet<>();
			
			if(skip==0) {
			
			Row rowhead = sheet.createRow(0);
			rowhead.createCell(0).setCellValue(translations.containsKey("caseId")?translations.get("caseId"):"caseId");
			rowhead.createCell(1).setCellValue(translations.containsKey("userId")?translations.get("userId"):"userId");
			rowhead.createCell(2).setCellValue(translations.containsKey("healthWorkerUsername")?translations.get("healthWorkerUsername"):"healthWorkerUsername");
			rowhead.createCell(3).setCellValue(translations.containsKey("healthWorkerId")?translations.get("healthWorkerId"):"healthWorkerId");
			rowhead.createCell(4).setCellValue(translations.containsKey("reportedDate")?translations.get("reportedDate"):"reportedDate");
			rowhead.createCell(5).setCellValue(translations.containsKey("caseStatus")?translations.get("caseStatus"):"caseStatus");
			rowhead.createCell(6).setCellValue(translations.containsKey("validationDate")?translations.get("validationDate"):"validationDate");
			rowhead.createCell(7).setCellValue(translations.containsKey("caseClosureDate")?translations.get("caseClosureDate"):"caseClosureDate");
			rowhead.createCell(8).setCellValue(translations.containsKey("channeltype")?translations.get("channeltype"):"channeltype");
			rowhead.createCell(9).setCellValue(translations.containsKey("reportedChallenge")?translations.get("reportedChallenge"):"reportedChallenge");
			rowhead.createCell(10).setCellValue(translations.containsKey("indicatorName")?translations.get("indicatorName"):"indicatorName");
			rowhead.createCell(11).setCellValue(translations.containsKey("aaaqIndicator")?translations.get("aaaqIndicator"):"aaaqIndicator");
			rowhead.createCell(12).setCellValue(translations.containsKey("tbIndicator")?translations.get("tbIndicator"):"tbIndicator");
			rowhead.createCell(13).setCellValue(translations.containsKey("Cascade Indicators")?translations.get("Cascade Indicators"):"Cascade Indicators");
			rowhead.createCell(14).setCellValue(translations.containsKey("indicatorCount")?translations.get("indicatorCount"):"indicatorCount");
			rowhead.createCell(15).setCellValue(translations.containsKey("facility")?translations.get("facility"):"facility");
			rowhead.createCell(16).setCellValue(translations.containsKey("Raised Cased Province")?translations.get("Raised Cased Province"):"Raised Cased Province");
			rowhead.createCell(17).setCellValue(translations.containsKey("Raised Cased District")?translations.get("Raised Cased District"):"Raised Cased District");
		
			Query locationQuery = new Query(Criteria.where("communityId").is(communityId))
					.addCriteria(Criteria.where("isActive").is(true));
			List<MasterProvinceCommunitywise> masterProvince = mongoTemplate.find(locationQuery,MasterProvinceCommunitywise.class);
			
			for(MasterProvinceCommunitywise province:masterProvince)
			{
				locationMasterMap.put(province.getProvincealiasname().toString(),province.getProvincename());
			}
			List<MasterDistrictCommunitywise> masterDistrict = mongoTemplate.find(locationQuery,MasterDistrictCommunitywise.class);
			for(MasterDistrictCommunitywise district:masterDistrict)
			{
				locationMasterMap.put(district.getDistrictaliasname().toString(),district.getDistrictname());
			}
 
 
			
			
			int count=17;
			
			int lastColumnIndex1 = count;
			
			 lastColumnIndex1++;
			 rowhead.createCell(lastColumnIndex1).setCellValue(translations.containsKey("GPS/Registration Province")?translations.get("GPS/Registration Province"):"GPS/Registration Province");
 
			
			 lastColumnIndex1++;
			 rowhead.createCell(lastColumnIndex1).setCellValue(translations.containsKey("GPS/Registration District")?translations.get("GPS/Registration District"):"GPS/Registration District");
 
			 count = lastColumnIndex1;
        	
		GetRegistrationQuestionsRequest registrationQuestionsRequest = new GetRegistrationQuestionsRequest();
		registrationQuestionsRequest.setCommunityId(communityId);
		registrationQuestionsRequest.setLanguageId(languageId);
		UserDTO userDTO = new UserDTO();
			
			 List<GetRegistrationQuestionsResponse> questionsList = registrationService.getRegistrationQuestionsForDashboard(registrationQuestionsRequest, userDTO) ;
			 // Main loop to process parent and dependent questions
			 for (GetRegistrationQuestionsResponse question : questionsList) {
			     RegistrationQuestionResponse parentQuestion = question.getQuestionList().get(0);
			     String parentQuestionName = parentQuestion.getName();
		            if (parentQuestionName == null) {
		                continue;
		            }
			     
			     if (parentQuestion.getIsActive() != null && parentQuestion.getIsActive()) {
			         if (!parentQuestion.getType().equalsIgnoreCase("Image")) {
			             count++;
			             columnName.add(parentQuestionName);
			             column.put(parentQuestionName, (long) count);
			             rowhead.createCell(count).setCellValue(parentQuestionName);
			         }
			     }
			  // Process dependent questions of this parent question
			     for (RegistrationDependentQuestionsResponse dependentQuestion : parentQuestion.getDependentQuestionsList()) {
			         count = processDependentQuestions(dependentQuestion, 1, column, columnName, rowhead, count);
			     }
			 }
			 deviceDetailsStartColumn = count + 1;
			 addDeviceDetailsHeaders(rowhead, translations, deviceDetailsStartColumn);
			 columns.putAll(column);
			 columnNames.addAll(columnName);
			 lastColumnIndex = lastColumnIndex1;
			}
			
			Map<Long, DeviceDetails> deviceDetailsByUserId = fetchDeviceDetailsByUserIds(excelReportDataList, communityId);

			Long row = skip;
			Long currentrow = row + 1;
			for (int i = 0; i < excelReportDataList.size(); i++) {
				Row rows = sheet.createRow(currentrow.intValue());
				rows.createCell(0).setCellValue(excelReportDataList.get(i).getCaseId());
				if(excelReportDataList.get(i).getUserId() != null) {
				rows.createCell(1).setCellValue(excelReportDataList.get(i).getUserId());
			}
			rows.createCell(2).setCellValue(excelReportDataList.get(i).getHealthWorkerUsername());
			if (excelReportDataList.get(i).getHealthWorkerId() != null) {
				rows.createCell(3).setCellValue(excelReportDataList.get(i).getHealthWorkerId());
			}
				
 
				
			Cell cell1 = rows.createCell(4);
			cell1.setCellStyle(cellStyle);
				
				
			if (excelReportDataList.get(i).getReportedDate() != null)
				cell1.setCellValue(excelReportDataList.get(i).getReportedDate());
				
				rows.createCell(5).setCellValue(translations.containsKey(excelReportDataList.get(i).getCaseStatus())?translations.get(excelReportDataList.get(i).getCaseStatus()):excelReportDataList.get(i).getCaseStatus());
				
			Cell cell2 = rows.createCell(6);
			cell2.setCellStyle(cellStyle);
			if (excelReportDataList.get(i).getValidationDate() != null)
				cell2.setCellValue(excelReportDataList.get(i).getValidationDate());
				
				Cell cell3 = rows.createCell(7);
				cell3.setCellStyle(cellStyle);
				if(excelReportDataList.get(i).getCaseClosureDate()!=null)
				cell3.setCellValue(excelReportDataList.get(i).getCaseClosureDate());
				
 
			rows.createCell(8).setCellValue(
					(excelReportDataList.get(i).getChanneltype() != null && !excelReportDataList.get(i).getChanneltype().isEmpty())
 
							? (translations.containsKey(excelReportDataList.get(i).getChanneltype()) ? translations.get(excelReportDataList.get(i).getChanneltype()) : excelReportDataList.get(i).getChanneltype())
							: "Mobile App"
 
					);
				
				rows.createCell(9).setCellValue(excelReportDataList.get(i).getReportedChallenge());
				
				rows.createCell(10).setCellValue(excelReportDataList.get(i).getIndicatorName().toString().replace("[","").replace("]",""));
				
				
				rows.createCell(11).setCellValue(excelReportDataList.get(i).getAaaqIndicator()!=null?excelReportDataList.get(i).getAaaqIndicator().toString().replace("[","").replace("]",""):"");
				
				rows.createCell(12).setCellValue(excelReportDataList.get(i).getSocialIndicator()!=null?excelReportDataList.get(i).getSocialIndicator().toString().replace("[","").replace("]","").toString():"");
				
				rows.createCell(13).setCellValue(excelReportDataList.get(i).getCascadeIndicator()!=null?excelReportDataList.get(i).getCascadeIndicator():"");
				
				rows.createCell(14).setCellValue(excelReportDataList.get(i).getIndicatorCount());
				
				rows.createCell(15).setCellValue(excelReportDataList.get(i).getFacility());
				
				
				
				if(excelReportDataList.get(i).getUserRegLocationDetails()!= null) {
				
				rows.createCell(lastColumnIndex - 1)
						.setCellValue(excelReportDataList.get(i).getUserRegLocationDetails().getProvince() != null
								? excelReportDataList.get(i).getUserRegLocationDetails().getProvince()
								: "");
				
				rows.createCell(lastColumnIndex)
						.setCellValue(excelReportDataList.get(i).getUserRegLocationDetails().getDistrict() != null
								? excelReportDataList.get(i).getUserRegLocationDetails().getDistrict()
								: "");
			} else {
					
				rows.createCell(lastColumnIndex - 1)
						.setCellValue((excelReportDataList.get(i).getLocationDetails() != null && excelReportDataList.get(i).getLocationDetails().getProvince() != null)
								? excelReportDataList.get(i).getLocationDetails().getProvince()
								: "");
						
				rows.createCell(lastColumnIndex)
						.setCellValue((excelReportDataList.get(i).getLocationDetails() != null && excelReportDataList.get(i).getLocationDetails().getDistrict() != null)
								? excelReportDataList.get(i).getLocationDetails().getDistrict()
								: "");
					
				}
				
				String province = "";
				String district = "";
				if(excelReportDataList.get(i).getLocationDetails() != null && Objects.nonNull(excelReportDataList.get(i).getLocationDetails())) {
					for(String location:locationMasterMap.keySet())
					{
						if(excelReportDataList.get(i).getLocationDetails().getProvince()!=null && location.contains(excelReportDataList.get(i).getLocationDetails().getProvince()))	
						{
							province = locationMasterMap.get(location);
						}
						if(excelReportDataList.get(i).getLocationDetails().getDistrict()!=null && location.contains(excelReportDataList.get(i).getLocationDetails().getDistrict()))
						{
							district = locationMasterMap.get(location);
						}
					}
				rows.createCell(16).setCellValue((province != null && province.equalsIgnoreCase(""))? province: excelReportDataList.get(i).getLocationDetails().getProvince());
				rows.createCell(17).setCellValue((district != null  && district.equalsIgnoreCase(""))? district: excelReportDataList.get(i).getLocationDetails().getDistrict());
 
			}
 
			if (excelReportDataList.get(i).getRegistrationInfoList() != null
					&& excelReportDataList.get(i).getRegistrationInfoList().getQuestionAnswerList() != null) {
 
				    List<JSONObject> regQuestionAnswerList = excelReportDataList.get(i).getRegistrationInfoList().getQuestionAnswerList();
 
				    for (JSONObject regQuesAnswers : regQuestionAnswerList) {
				        try {
				            if (regQuesAnswers.get("name") != null && regQuesAnswers.get("responseList") != null) {
				                for (String columnsName : columnNames) {
				                    if (columnsName.equalsIgnoreCase(regQuesAnswers.get("name").toString())) {
				                        JSONArray jsonArray = regQuesAnswers.getJSONArray("responseList");
				                        if (jsonArray.size() != 0) {
				                        	 rows.createCell(Integer.valueOf(Long.toString(columns.get(columnsName))))
				                                    .setCellValue(jsonArray.toString().replace("[", "").replace("]", "").replace("\"", ""));
				                        }
				                        break;
				                    }
				                }
				            }
				        } catch (JSONException e) {
				            e.printStackTrace();
				        }
				    }
				}
				populateDeviceDetailsCells(rows, excelReportDataList.get(i), deviceDetailsByUserId, deviceDetailsStartColumn);
				currentrow++;
			}
		
 
					return reportlinelistpath.concat(fileName);
 
			}

	private void addDeviceDetailsHeaders(Row rowhead, Map<String, String> translations, int startColumn) {
		for (int i = 0; i < DEVICE_DETAIL_HEADERS.length; i++) {
			String header = DEVICE_DETAIL_HEADERS[i];
			rowhead.createCell(startColumn + i)
					.setCellValue(translations.containsKey(header) ? translations.get(header) : header);
		}
	}

	private Map<Long, DeviceDetails> fetchDeviceDetailsByUserIds(
			List<GetReportLineListDataResponse> excelReportDataList, String communityId) {
		Set<Long> userIds = excelReportDataList.stream()
				.map(GetReportLineListDataResponse::getUserId)
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());
		if (userIds.isEmpty()) {
			return Collections.emptyMap();
		}
		Query userQuery = new Query(Criteria.where("_id").in(userIds).and("communityId").is(communityId));
		userQuery.fields().include("deviceDetails");
		List<User> users = mongoTemplate.find(userQuery, User.class);
		Map<Long, DeviceDetails> deviceDetailsByUserId = new HashMap<>();
		for (User user : users) {
			deviceDetailsByUserId.put(user.getId(), user.getDeviceDetails());
		}
		return deviceDetailsByUserId;
	}

	private void populateDeviceDetailsCells(Row rows, GetReportLineListDataResponse reportRow,
			Map<Long, DeviceDetails> deviceDetailsByUserId, int startColumn) {
		DeviceDetails deviceDetails = null;
		if (reportRow.getUserId() != null) {
			deviceDetails = deviceDetailsByUserId.get(reportRow.getUserId());
		}
		rows.createCell(startColumn).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getVersion() : null));
		rows.createCell(startColumn + 1).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getCordova() : null));
		rows.createCell(startColumn + 2).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getModel() : null));
		rows.createCell(startColumn + 3).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getManufacturer() : null));
		rows.createCell(startColumn + 4).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getSerialNumber() : null));
		rows.createCell(startColumn + 5).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getUuid() : null));
		rows.createCell(startColumn + 6).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getPlatform() : null));
	}

	private String safeDeviceField(String value) {
		return value != null ? value : "";
	}

	public int processDependentQuestions(RegistrationDependentQuestionsResponse dependentQuestion, int depth,
										 Map<String, Long> column, Set<String> columnName, Row rowhead, int count) {
		// Check if the dependent question is active
		if (dependentQuestion.getIsActive() != null && dependentQuestion.getIsActive()) {
			count++;

			String dependentQuestionName = dependentQuestion.getName().trim();
			columnName.add(dependentQuestionName);
			column.put(dependentQuestionName, (long) count);
			rowhead.createCell(count).setCellValue(dependentQuestionName);

			// Process dependent questions of this dependent question
			for (RegistrationDependentQuestionsResponse subDependentQuestion : dependentQuestion
					.getDependentQuestionsList()) {
				count = processDependentQuestions(subDependentQuestion, depth + 1, column, columnName, rowhead, count);
			}
		}
		return count;
	}


	@Scheduled(cron = "${cron.reportLineListExcel:0 00 21 * * *}")
	public void scheduledReportLineListExcelgeneration() {
		try {
			if (isScheduled) {
				StopWatch stopWatch = new StopWatch();
				stopWatch.start();
				UserDTO userDTO = new UserDTO();
				Boolean scheduledFlag = Boolean.TRUE;
				Query cacheQuery = new Query(Criteria.where("keyIdentifier").regex("getReportLineListDataRequest"));
				mongoTemplate.remove(cacheQuery, CommunityCacheData.class);

				Query cacheApplicantQuery = new Query(Criteria.where("keyIdentifier").regex("getApplicantByFilter"));
				mongoTemplate.remove(cacheApplicantQuery, CommunityCacheData.class);

				//	Boolean scheduledFlag=Boolean.TRUE;
				logger.error("Started Schedulor for Report LineList {} ", System.currentTimeMillis());
				List<Community> communityList = communityRepository.findAllBySchedulerFlagIsTrue();
				Map<String, List<Long>> communityWiseLang = new HashMap<String, List<Long>>();
				for (Community com : communityList) {
					communityWiseLangugaeId(communityWiseLang, com);
				}

				for (Entry<String, List<Long>> commWiseMap : communityWiseLang.entrySet()) {
					Long roleId = null;
					logger.error("Report Excel Started for communityId {} , Started Time {} ", commWiseMap.getKey(), System.currentTimeMillis());
					communityWiseReportGeneration(userDTO, scheduledFlag, commWiseMap, roleId);
					logger.error("Report Excel Ended for commnunityId {} , Started Time {} ", commWiseMap.getKey(), System.currentTimeMillis());
				}
				stopWatch.stop();
				logger.error("Ended Schedulor for Report LineList Time taken in Milliseconds {} ", stopWatch.getTotalTimeMillis());
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}


		public void communityWiseLangugaeId(Map<String, List<Long>> communityWiseLang, Community com) {
			List<Long> langIds=new ArrayList<>();
			for(CommunityLanguageLinking lang:com.getCommunityLanguageLinking()	) {
				langIds.add(lang.getLanguageId());
			}
			communityWiseLang.put(com.getId(),langIds);
		}
		
		
		public void communityWiseReportGeneration(UserDTO userDTO, Boolean scheduledFlag,
				Map.Entry<String, List<Long>> commWiseMap, Long roleId) {
			for (Long langId : commWiseMap.getValue()) {
				GetReportLineListDataRequest getReportLineListDataRequest = new GetReportLineListDataRequest();

				getReportLineListDataRequest.setCommunityId(commWiseMap.getKey());
				getReportLineListDataRequest.setLanguageId(langId);

				getReportLineListDataRequest.setLoadAllData(true);

				// cehck Role id for not null and exist in system
				getReportLineListDataRequest.setRoleId((roleId == null
						|| !roleSpecificContentRepository.existsByCommunityIdAndRoleId(commWiseMap.getKey(), roleId)) ? null
								: roleId);
				try {

					// Getting the total case count
					long caseCount = mongoTemplate.count(new Query(Criteria.where("communityId")
							.is(getReportLineListDataRequest.getCommunityId()).and("languageId")
							.is(getReportLineListDataRequest.getLanguageId()).and("isActive").is(true)),
							CaseSetForService.class);

					Long limit = 10000L;
					Long skip = 0L;
					String filePath = null;
					SXSSFWorkbook workbook = new SXSSFWorkbook();
					Sheet sheet = workbook.createSheet("Report");
					SXSSFSheet sxssfSheet = (SXSSFSheet) sheet;
					sxssfSheet.setRandomAccessWindowSize(100);
					String fileName = (getReportLineListDataRequest.getRoleId() != null)
							? "/" + getReportLineListDataRequest.getCommunityId() + "_"
									+ getReportLineListDataRequest.getLanguageId() + "_"
									+ getReportLineListDataRequest.getRoleId() + ".xlsx"
							: "/" + getReportLineListDataRequest.getCommunityId() + "_"
									+ getReportLineListDataRequest.getLanguageId() + ".xlsx";
					// formatter
					CellStyle cellStyle = workbook.createCellStyle();
					CreationHelper createHelper = workbook.getCreationHelper();
					cellStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd-MMM-yy"));

					/*
					 * while (skip < caseCount) {
					 * getReportLineListDataRequest.setLimitFrom(skip.intValue());
					 * getReportLineListDataRequest.setLimitTo(limit.intValue());
					 * getReportLineListDataRequest.setLimitToApply(true);
					 * 
					 * List<GetReportLineListDataResponse> list =
					 * getReportLineListData(getReportLineListDataRequest, userDTO); filePath =
					 * ReportLineListExcelGeneration(list,
					 * getReportLineListDataRequest.getCommunityId(),
					 * getReportLineListDataRequest.getLanguageId(), Boolean.FALSE,
					 * getReportLineListDataRequest.getRoleId(), sheet, skip, cellStyle);
					 * 
					 * if (skip % 100 == 0) { sxssfSheet.flushRows(); }
					 * 
					 * skip = skip + 10000; limit = limit + 10000; filePath =
					 * reportlinelistpath.concat(fileName);
					 * 
					 * }
					 */
					
					Long batchSize = 10000L;
					while (true) {

					    getReportLineListDataRequest.setLimitFrom(skip.intValue());
					    getReportLineListDataRequest.setLimitTo(skip.intValue()+ batchSize.intValue());
					    getReportLineListDataRequest.setLimitToApply(true);

					    List<GetReportLineListDataResponse> list =
					        getReportLineListData(getReportLineListDataRequest, userDTO);

					    if (list.isEmpty()) break; //

					    filePath = ReportLineListExcelGeneration(list, getReportLineListDataRequest.getCommunityId(),
								getReportLineListDataRequest.getLanguageId(), Boolean.FALSE,
								getReportLineListDataRequest.getRoleId(), sheet, skip, cellStyle);

					    skip += batchSize;
					}	
					
				
					filePath = (getReportLineListDataRequest.getRoleId() == null || !masterCommunityRoleRepo
							.existsByCommunityIdAndId(getReportLineListDataRequest.getCommunityId(),
									getReportLineListDataRequest.getRoleId()))
											? reportlinelistpath + "/" + getReportLineListDataRequest.getCommunityId()
													+ "_" + getReportLineListDataRequest.getLanguageId() + ".xlsx"
											: reportlinelistpath + "/" + getReportLineListDataRequest.getCommunityId()
													+ "_" + getReportLineListDataRequest.getLanguageId() + "_"
													+ getReportLineListDataRequest.getRoleId() + ".xlsx";

					System.setProperty("javax.xml.transform.TransformerFactory",
							"com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");

					File directory = new File(reportlinelistpath);
					if (!directory.exists())
						directory.mkdir();

					FileOutputStream fileOut = new FileOutputStream(reportlinelistpath.concat(fileName));
					workbook.write(fileOut);
					fileOut.close();
					workbook.dispose();
					workbook.close();
					logger.error("ReportLineList Excel Generated for:" + commWiseMap.getKey());
				} catch (Exception e) {
					logger.error(e);
					logger.error("ReportLineList Excel Not Generated for:" + commWiseMap.getKey());
				}
			}
		}

		
	@Override
	public List<GetDistrictLineListDataResponse> getDistrictLineListData(
			GetDistrictLineListDataRequest getDistrictLineListDataRequest, UserDTO userDTO) {


		try {
			if (getDistrictLineListDataRequest.getCommunityId() != null) {
				List<GetDistrictLineListDataResponse> response = new ArrayList<>();
				if (getDistrictLineListDataRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getDistrictLineListDataRequest.getCommunityId(), getDistrictLineListDataRequest.getRoleId()) && getDistrictLineListDataRequest.getIsDefaultFilters()) {
					GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getDistrictLineListDataRequest.getRoleId(), getDistrictLineListDataRequest.getCommunityId());
					FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
					if (globalFilters.getGeoLocationFilter() != null) {
						JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
						if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
							filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData, getDistrictLineListDataRequest.getCommunityId());
							if (filterCriteriaBasedOnLocations != null) {
								globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
							} else {
								globalFilters.setLocationFilters(null);
							}
						}
					}
					getDistrictLineListDataRequest.setGlobalFilters(globalFilters);
				}
				if (getDistrictLineListDataRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getDistrictLineListDataRequest.getCommunityId(), getDistrictLineListDataRequest.getRoleId()) && !getDistrictLineListDataRequest.getIsDefaultFilters()) {
					GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getDistrictLineListDataRequest.getRoleId(), getDistrictLineListDataRequest.getCommunityId());
					GlobalFilters aggregatedGlobalFilter = globalFiltersUtil.globalFiltersAggregation(globalFilters, getDistrictLineListDataRequest.getGlobalFilters());


					getDistrictLineListDataRequest.setGlobalFilters(aggregatedGlobalFilter);
	}


				List<CaseSetForService> caseIdDetailsList = new ArrayList<CaseSetForService>();
				Query query = new Query();
				Criteria criteria = new Criteria();
				List<Criteria> allCriteria = new ArrayList<>();
				allCriteria.add(Criteria.where("communityId").is(getDistrictLineListDataRequest.getCommunityId())
						.andOperator(new Criteria().orOperator(
										Criteria.where("userRegLocationDetails.district").exists(true),
										Criteria.where("locationDetails.district").exists(true))
								.andOperator(Criteria.where("isActive").is(true))));

				if (getDistrictLineListDataRequest.getGlobalFilters() != null
						&& getDistrictLineListDataRequest.getGlobalFilters().getDateFilter() != null) {
					allCriteria.add(Criteria.where("createdDate").gte(getDistrictLineListDataRequest.getGlobalFilters().getDateFilter().getFrom()).lte(getDistrictLineListDataRequest.getGlobalFilters().getDateFilter().getTo()));
				}

				if (getDistrictLineListDataRequest.getGlobalFilters() != null
						&& getDistrictLineListDataRequest.getGlobalFilters().getDataSourceFilter() != null && getDistrictLineListDataRequest.getGlobalFilters().getDataSourceFilter().getService() != null
						&& !getDistrictLineListDataRequest.getGlobalFilters().getDataSourceFilter().getService().isEmpty()) {
					allCriteria.add(Criteria.where("dataSourceId").in(getDistrictLineListDataRequest.getGlobalFilters().getDataSourceFilter().getService()));
				}

				if (getDistrictLineListDataRequest.getGlobalFilters() != null
						&& getDistrictLineListDataRequest.getGlobalFilters().getServiceIds() != null
						&& !getDistrictLineListDataRequest.getGlobalFilters().getServiceIds().isEmpty()) {
					allCriteria.add(Criteria.where("serviceId").in(getDistrictLineListDataRequest.getGlobalFilters().getServiceIds()));
				}

				criteria.andOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
				query.addCriteria(criteria).with(Sort.by(Sort.Direction.DESC, "lastModifiedDate"));
				;


				// adding location filter and case status in query

				query = addCriteriasInQuery(query, getDistrictLineListDataRequest.getGlobalFilters());
				query.addCriteria(Criteria.where("caseStatus.status").nin(Constants.DeclinedAndDeActivated));
				caseIdDetailsList = mongoTemplate.find(query, CaseSetForService.class);
				if (getDistrictLineListDataRequest.getGlobalFilters() != null) {
					getDistrictLineListDataRequest.getGlobalFilters().setLocationFilters(null);
					getDistrictLineListDataRequest.getGlobalFilters().setCaseStatusFilter(null);
				}

				if (getDistrictLineListDataRequest.getGlobalFilters() != null) {
					caseIdDetailsList = getCaseListAfterGlobalFilters(caseIdDetailsList,
							getDistrictLineListDataRequest.getGlobalFilters(),
							getDistrictLineListDataRequest.getCommunityId());
				}

				HashMap<String, List<Long>> caseIdMap = new HashMap<>();
				HashMap<String, List<Long>> userIdMap = new HashMap<>();
				HashMap<String, Date> dateMap = new HashMap<>();

				for (CaseSetForService currentCase : caseIdDetailsList) {
					String district = Optional.ofNullable(currentCase.getUserRegLocationDetails())
							.map(details -> details.getDistrict())
							.orElseGet(() -> Optional.ofNullable(currentCase.getLocationDetails())
									.map(details -> details.getDistrict())
									.orElse(null));
					if (district != null) {
						caseIdMap.computeIfAbsent(district.toUpperCase(), k -> new ArrayList<>()).add(currentCase.getId());
						userIdMap.computeIfAbsent(district.toUpperCase(), k -> new ArrayList<>())
								.removeIf(userId -> Objects.equals(userId, currentCase.getUserId()));
						userIdMap.get(district.toUpperCase()).add(currentCase.getUserId());
						dateMap.put(district.toUpperCase(), currentCase.getLastModifiedDate());
					}
				}

				for (String district : caseIdMap.keySet()) {
					GetDistrictLineListDataResponse currentResponse = new GetDistrictLineListDataResponse(district, caseIdMap.get(district).size(),
							userIdMap.get(district).size(), dateMap.get(district));

					response.add(currentResponse);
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
	public String bulkServiceNephawn(String communityId, Long languageId, MultipartFile file, Long serviceId,
									 UserDTO userDTO, String dataSourceId, Long surveyId, List<Long> sectionId) {
		try {
			logger.info("Inside bulkServiceNephawn method");
			String fileUploadPath = surveyCasesUploadPath;
			file.transferTo(new File(fileUploadPath + file.getOriginalFilename()));

			File uploadfileObj = new File(fileUploadPath + file.getOriginalFilename());
			GetRegistrationQuestionsRequest request = new GetRegistrationQuestionsRequest();
			GetSurveySectionQuestionsBySectionIdRequest surveyRequest = new GetSurveySectionQuestionsBySectionIdRequest();
			AddApplicantRequest addApplicantRequest = new AddApplicantRequest();
			addApplicantRequest.setCommunityId(communityId);


			addApplicantRequest.setPreferredLanguageId((long) languageId);


			RegistrationInfoList regInfoListObj = new RegistrationInfoList();
			RegistrationInfo registrationInfo = new RegistrationInfo();
			LinkedList<RegistrationInfo> regInfoList = new LinkedList<RegistrationInfo>();
			List<List<QuestionResponse>> surveysList = new ArrayList<List<QuestionResponse>>();
			List<RegistrationInfoList> registrationList = new ArrayList<RegistrationInfoList>();
			List<QuestionResponse> questionResponseList = new ArrayList<QuestionResponse>();
			LinkedList<CaseStatus> caseStatusList = new LinkedList<CaseStatus>();
			QuestionResponse quesResp = new QuestionResponse();
			QuestionResponse depQuesResp = new QuestionResponse();
			List<QuestionResponse> depQuesList = new ArrayList<>();
			request.setCommunityId(communityId);
			request.setLanguageId(languageId);
			request.setIsFilters(true);
			ExcelToJSONConverterLaporTB converter = new ExcelToJSONConverterLaporTB();
			JsonNode data = converter.excelToJson(uploadfileObj);
			if (Objects.isNull(surveyId)) {
				caseServiceAsyncImpl.uploadExcelDataAsync(communityId, languageId, serviceId, userDTO, request, surveyRequest,
						addApplicantRequest, registrationInfo, regInfoList, surveysList, registrationList,
						questionResponseList, caseStatusList, quesResp, depQuesList, data, uploadfileObj.getName(), dataSourceId);
				return "Registration and Service Raised";
			} else {
				caseSurveyAsync.uploadExcelDataAsync(communityId, languageId, serviceId, userDTO, request, surveyRequest,
						addApplicantRequest, registrationInfo, regInfoList, surveysList, registrationList,
						questionResponseList, caseStatusList, quesResp, depQuesList, data, uploadfileObj.getName(), dataSourceId, surveyId, sectionId);
				return "Registration and Survey Raised";
			}

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private Query addCriteriasInQuery(Query query, GlobalFilters globalFilters) {
		if (globalFilters != null) {
			if (globalFilters.getLocationFilters() != null) {
				if (globalFilters.getLocationFilters().getDistrict() != null) {
					query.addCriteria(Criteria.where("locationDetails.district").in(globalFilters.getLocationFilters().getDistrict()));
				} else if (globalFilters.getLocationFilters().getProvince() != null) {
					query.addCriteria(Criteria.where("locationDetails.province").in(globalFilters.getLocationFilters().getProvince()));
				} else if (globalFilters.getLocationFilters().getCountry() != null) {
					query.addCriteria(Criteria.where("locationDetails.country").in(globalFilters.getLocationFilters().getCountry()));
				}
			}

			if (globalFilters.getCaseStatusFilter() != null && !globalFilters.getCaseStatusFilter().isEmpty()) {
				query.addCriteria(Criteria.where("caseStatus.status").in(globalFilters.getCaseStatusFilter()));
			}
		}
		return query;
	}

	@Override
	public ShowDropdownFlagResponse showDropdownFlag(ShowDropdownFlagRequest showDropdownFlagRequest, UserDTO userDTO) {
		ShowDropdownFlagResponse showDropdownFlagResponse = new ShowDropdownFlagResponse();

		try {
			if (showDropdownFlagRequest == null || showDropdownFlagRequest.getCommunityId() == null) {
				throw new IllegalArgumentException("communityId is null");
			}
			Query query = new Query(Criteria.where("communityId").is(showDropdownFlagRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria.where("communityService").is(true));
			boolean communityService = mongoTemplate.exists(query, MasterService.class);

			query = new Query(Criteria.where("communityId").is(showDropdownFlagRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(new Criteria().orOperator(Criteria.where("communityService").is(false),
							Criteria.where("communityService").is(null)));
			boolean nonCommunityService = mongoTemplate.exists(query, MasterService.class);


			showDropdownFlagResponse.setShowDropdownFlag(communityService && nonCommunityService);
			showDropdownFlagResponse.setMessage(communityService && nonCommunityService ? "Show Dropdown" : "Don't show Dropdown");
		} catch (Exception e) {
			showDropdownFlagResponse.setMessage("An error occurred while processing the request.");
		}

		return showDropdownFlagResponse;
	}
	
	public Collection<HealthWorkerUserStatusCountResponse> healthWorkerUserStatusCount(
	        @Valid HealthWorkerUserCountRequest healthWorkerUserCountRequest, UserDTO userDTO) {
	    try {
	        // Query to find active health workers in the specified community and role type
	        Query query = new Query();
	        query.addCriteria(Criteria.where("communityId").is(healthWorkerUserCountRequest.getCommunityId())
	                .and("roleType").in(healthWorkerUserCountRequest.getRoleType())
	                .and("isActive").is(true));

	        // Global Filters - Date Filter
	        if (healthWorkerUserCountRequest.getGlobalFilters() != null 
	                && healthWorkerUserCountRequest.getGlobalFilters().getDateFilter() != null) {
	            DateFilter dateFilter = healthWorkerUserCountRequest.getGlobalFilters().getDateFilter();
	            List<Criteria> dateCriteriaList = new ArrayList<>();

	            if (dateFilter.getFrom() != null) {
	                dateCriteriaList.add(Criteria.where("createdAt").gte(dateFilter.getFrom()));
	            }
	            if (dateFilter.getTo() != null) {
	                dateCriteriaList.add(Criteria.where("createdAt").lte(dateFilter.getTo()));
	            }

	            if (!dateCriteriaList.isEmpty()) {
	                query.addCriteria(new Criteria().andOperator(dateCriteriaList.toArray(new Criteria[0])));
	            }
	        }

	        // Pagination (Limit and Offset)
	        if (healthWorkerUserCountRequest.getLimitFrom() != null) {
	            query.skip(healthWorkerUserCountRequest.getLimitFrom());
	        }

	        if (healthWorkerUserCountRequest.getLimitTo() != null) {
	            query.limit(healthWorkerUserCountRequest.getLimitTo());
	        }

	        // Include necessary fields in the query
	        query.fields().include("_id").include("userName");

	        // Fetch matching users
	        List<User> users = mongoTemplate.find(query, User.class);

	        // Prepare response map and user IDs for aggregation
	        Map<Long, HealthWorkerUserStatusCountResponse> responseMap = new TreeMap<>();
	        Set<Long> userIds = new HashSet<>();

	        for (User user : users) {
	            HealthWorkerUserStatusCountResponse healthWorkerCaseStatusCountResponse =
	                    new HealthWorkerUserStatusCountResponse(user.getId(), user.getUserName(), 0L);
	            userIds.add(user.getId());
	            responseMap.put(user.getId(), healthWorkerCaseStatusCountResponse);
	        }

	        // Aggregate onboarded counts
	        Aggregation aggregation = Aggregation.newAggregation(
	                Aggregation.match(Criteria.where("healthWorkerId").in(userIds).and("isActive").is(true)),
	                Aggregation.group("healthWorkerId").count().as("onboardedCount"),
	                Aggregation.project("_id").and("onboardedCount").as("noOfUserOnboarded")
	        );

	        List<BasicDBObject> onboardedCounts = mongoTemplate.aggregate(
	                aggregation,
	                "user",
	                BasicDBObject.class
	        ).getMappedResults();

	        // Map the aggregated onboarded counts to the response
	        for (BasicDBObject doc : onboardedCounts) {
	            Long healthWorkerId = doc.getLong("_id");
	            Long onboardedCount = doc.getLong("noOfUserOnboarded");

	            if (responseMap.containsKey(healthWorkerId)) {
	                responseMap.get(healthWorkerId).setNoOfUserOnboarded(onboardedCount);
	            }
	        }

	        return responseMap.values();
	    } catch (Exception e) {
	        e.printStackTrace();
	        throw new RuntimeException("Error fetching health worker case status count", e);
	    }
	}


	@Override
	public Collection<HealthWorkerCaseStatusCountResponse> healthWorkerCaseStatusCount(
			@Valid HealthWorkerCaseStatusCountRequest healthWorkerCaseStatusCountRequest, UserDTO userDTO) {
		try {
			Query query = new Query();

			query.addCriteria(Criteria.where("communityId").is(healthWorkerCaseStatusCountRequest.getCommunityId())
					.and("roleType").in(healthWorkerCaseStatusCountRequest.getRoleType()).and("isActive").is(true));

			if (healthWorkerCaseStatusCountRequest.getLimitFrom() != null
					&& healthWorkerCaseStatusCountRequest.getLimitTo() != null) {
				query.skip(healthWorkerCaseStatusCountRequest.getLimitFrom());
				query.limit(healthWorkerCaseStatusCountRequest.getLimitTo());
			}
			query.fields().include("_id").include("userName");
			List<User> users = mongoTemplate.find(query, User.class);
			Map<Long, HealthWorkerCaseStatusCountResponse> responseMap = new TreeMap();
			Set<Long> userIds = new HashSet<Long>();

			for (User user : users) {
				HealthWorkerCaseStatusCountResponse healthWorkerCaseStatusCountResponse = new HealthWorkerCaseStatusCountResponse(
						user.getId(), user.getUserName(), 0L, null, null, null);
				userIds.add(user.getId());
				responseMap.put(user.getId(), healthWorkerCaseStatusCountResponse);
			}

			List<BasicDBObject> adminSuperAdminStats;
			if (healthWorkerCaseStatusCountRequest.getGlobalFilters() != null
					&& healthWorkerCaseStatusCountRequest.getGlobalFilters().getDateFilter() != null
					&& healthWorkerCaseStatusCountRequest.getGlobalFilters().getDateFilter().getFrom() != null
					&& healthWorkerCaseStatusCountRequest.getGlobalFilters().getDateFilter().getTo() != null) {
				adminSuperAdminStats = caseSetServiceRepository.adminSuperAdminStatsDateWise(
						healthWorkerCaseStatusCountRequest.getCommunityId(), userIds,
						healthWorkerCaseStatusCountRequest.getGlobalFilters().getDateFilter().getFrom(),
						healthWorkerCaseStatusCountRequest.getGlobalFilters().getDateFilter().getTo());
			} else {
				adminSuperAdminStats = caseSetServiceRepository
						.adminSuperAdminStats(healthWorkerCaseStatusCountRequest.getCommunityId(), userIds);

			}

			// for healthworker open cases count

			List<BasicDBObject> healthWorkerStats;
			if (healthWorkerCaseStatusCountRequest.getGlobalFilters() != null
					&& healthWorkerCaseStatusCountRequest.getGlobalFilters().getDateFilter() != null
					&& healthWorkerCaseStatusCountRequest.getGlobalFilters().getDateFilter().getFrom() != null
					&& healthWorkerCaseStatusCountRequest.getGlobalFilters().getDateFilter().getTo() != null) {
				healthWorkerStats = caseSetServiceRepository.healthWorkerStatsDateWise(
						healthWorkerCaseStatusCountRequest.getCommunityId(), userIds,
						healthWorkerCaseStatusCountRequest.getGlobalFilters().getDateFilter().getFrom(),
						healthWorkerCaseStatusCountRequest.getGlobalFilters().getDateFilter().getTo());
			} else {
				healthWorkerStats = caseSetServiceRepository
						.healthWorkerStats(healthWorkerCaseStatusCountRequest.getCommunityId(), userIds);

			}
			// admin superadmin validated,resolved,escalated cases count

			for (BasicDBObject doc : adminSuperAdminStats) {
				Long userId = doc.getLong("resId");
				String status = doc.getString("status");

				if (responseMap.containsKey(userId)) {
					if (status.equalsIgnoreCase("Validated")) {
						responseMap.get(userId).setNoOfValidatedCases(doc.getLong("count"));
					}
					if (status.equalsIgnoreCase("Resolved")) {
						responseMap.get(userId).setNoOfResolvedCases(doc.getLong("count"));
					}
					if (status.equalsIgnoreCase("Escalated")) {
						responseMap.get(userId).setNoOfEscalatedCases(doc.getLong("count"));
					}

					}

			}
			// healthworker open cases count

			for (BasicDBObject doc : healthWorkerStats) {
				if (responseMap.containsKey(doc.getLong("healthWorkerId"))) {
					responseMap.get(doc.getLong("healthWorkerId")).setNoOfCasesRaised(doc.getLong("countHealthWorkerId"));
				}
			}
			return responseMap.values();
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}


	@Override
	public byte[] generateQuestionExcel(ExcelGenerationRequest excelGenerationRequest) {
		GetQuestionsByServiceRequest getQuestionsByServiceRequest = new GetQuestionsByServiceRequest();
		getQuestionsByServiceRequest.setCommunityId(excelGenerationRequest.getCommunityId());
		getQuestionsByServiceRequest.setLanguageId(excelGenerationRequest.getLanguageId());
		getQuestionsByServiceRequest.setServiceId(excelGenerationRequest.getServiceId());
		List<GetQuestionsByServiceResponse> getQuestionsByServiceResponseList = getInvolvedService.getQuestionsByServiceIdForDashboard(getQuestionsByServiceRequest, null);
		Set<String> dataSet = new LinkedHashSet<String>();
		Set<String> districtSet = new LinkedHashSet<>();
		Set<String> facilitySet = new LinkedHashSet<>();

		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("question-sheet");
		Row row = sheet.createRow(0);

		CellStyle cellStyle = workbook.createCellStyle();
		cellStyle.setWrapText(true);
		cellStyle.setAlignment(HorizontalAlignment.CENTER);

		int cellIndex = 0;

		dataSet.add("Sr No.");
		dataSet.add("_uuid");

		GetRegistrationQuestionsRequest request = new GetRegistrationQuestionsRequest();
		request.setCommunityId(excelGenerationRequest.getCommunityId());
		request.setLanguageId(excelGenerationRequest.getLanguageId());
		request.setIsFilters(true);

		List<GetRegistrationQuestionsResponse> registrationQuestionsForDashboard = registrationService.getRegistrationQuestionsForDashboard(request, null);

		for (GetRegistrationQuestionsResponse regQues : registrationQuestionsForDashboard) {
			for (RegistrationQuestionResponse quesRespo : regQues.getQuestionList()) {
				if (quesRespo != null && quesRespo.getIsActive() != null && quesRespo.getIsActive()) {
					dataSet.add(quesRespo.getQuestion());
					districtSet = new LinkedHashSet<>();
					facilitySet = new LinkedHashSet<>();
					for (RegistrationDependentQuestionsResponse dependentQuestionsResponse : quesRespo.getDependentQuestionsList()) {
						if (dependentQuestionsResponse != null && dependentQuestionsResponse.getIsActive() != null &&
								dependentQuestionsResponse.getIsActive()) {
							if (dependentQuestionsResponse.getCommonIdentifier() != null && dependentQuestionsResponse.getCommonIdentifier().equalsIgnoreCase("District")) {
								districtSet.add(dependentQuestionsResponse.getQuestion());

							} else if (dependentQuestionsResponse.getCommonIdentifier() != null && dependentQuestionsResponse.getCommonIdentifier().equalsIgnoreCase("Facility")) {
								facilitySet.add(dependentQuestionsResponse.getQuestion());

							} else {
								dataSet.add(dependentQuestionsResponse.getQuestion());
							}

							if (dependentQuestionsResponse.getDependentQuestionsList() != null && dependentQuestionsResponse.getDependentQuestionsList().size() > 0) {
								for (RegistrationDependentQuestionsResponse innerDependentQuestionsResponse : dependentQuestionsResponse.getDependentQuestionsList()) {
									if (innerDependentQuestionsResponse != null && innerDependentQuestionsResponse.getIsActive() != null &&
											innerDependentQuestionsResponse.getIsActive()) {
										if (innerDependentQuestionsResponse.getCommonIdentifier() != null && innerDependentQuestionsResponse.getCommonIdentifier().equalsIgnoreCase("District")) {
											districtSet.add(innerDependentQuestionsResponse.getQuestion());

										} else if (innerDependentQuestionsResponse.getCommonIdentifier() != null && innerDependentQuestionsResponse.getCommonIdentifier().equalsIgnoreCase("Facility")) {
											facilitySet.add(innerDependentQuestionsResponse.getQuestion());

										} else {
											dataSet.add(innerDependentQuestionsResponse.getQuestion());
										}
									}
								}
							}
						}
					}
					if (districtSet != null && districtSet.size() > 0) {
						for (String districtData : districtSet) {
							dataSet.add(districtData);
						}
					}
					if (facilitySet != null && facilitySet.size() > 0) {
						for (String facilityData : facilitySet) {
							dataSet.add(facilityData);
						}
					}
				}
			}
		}

		for (GetQuestionsByServiceResponse getQuestionsByServiceResponse : getQuestionsByServiceResponseList) {
			for (ServiceQuestionnaireResponse serviceQuestionnaireResponse : getQuestionsByServiceResponse.getQuestionnaire()) {
				if (Objects.nonNull(serviceQuestionnaireResponse.getIsActive()) && serviceQuestionnaireResponse.getIsActive()) {
					dataSet.add(serviceQuestionnaireResponse.getQuestion());
					if (serviceQuestionnaireResponse.getDependentQuestionsList().size() > 0) {
						districtSet = new LinkedHashSet<>();
						facilitySet = new LinkedHashSet<>();
						for (DependentQuestionsResponse dependentQuestionsResponse : serviceQuestionnaireResponse.getDependentQuestionsList()) {
							if (Objects.nonNull(dependentQuestionsResponse.getIsActive()) && dependentQuestionsResponse.getIsActive()) {
								if (dependentQuestionsResponse.getCommonIdentifier() != null && dependentQuestionsResponse.getCommonIdentifier().equalsIgnoreCase("District")) {
									districtSet.add(dependentQuestionsResponse.getQuestion());

								} else if (dependentQuestionsResponse.getCommonIdentifier() != null && dependentQuestionsResponse.getCommonIdentifier().equalsIgnoreCase("Facility")) {
									facilitySet.add(dependentQuestionsResponse.getQuestion());

								} else {
									dataSet.add(dependentQuestionsResponse.getQuestion());
								}
								if (dependentQuestionsResponse.getDependentQuestionsList() != null && dependentQuestionsResponse.getDependentQuestionsList().size() > 0) {
									for (DependentQuestionsResponse innerDependentQuestionsResponse : dependentQuestionsResponse.getDependentQuestionsList()) {
										if (Objects.nonNull(innerDependentQuestionsResponse.getIsActive()) && innerDependentQuestionsResponse.getIsActive()) {
											if (innerDependentQuestionsResponse.getCommonIdentifier() != null && innerDependentQuestionsResponse.getCommonIdentifier().equalsIgnoreCase("District")) {
												districtSet.add(innerDependentQuestionsResponse.getQuestion());

											} else if (innerDependentQuestionsResponse.getCommonIdentifier() != null && innerDependentQuestionsResponse.getCommonIdentifier().equalsIgnoreCase("Facility")) {
												facilitySet.add(innerDependentQuestionsResponse.getQuestion());

											} else {
												dataSet.add(innerDependentQuestionsResponse.getQuestion());
											}
											if (innerDependentQuestionsResponse.getDependentQuestionsList() != null && innerDependentQuestionsResponse.getDependentQuestionsList().size() > 0) {
												for (DependentQuestionsResponse secondInnerDependentQuestionsResponse : innerDependentQuestionsResponse.getDependentQuestionsList()) {
													if (Objects.nonNull(secondInnerDependentQuestionsResponse.getIsActive()) && secondInnerDependentQuestionsResponse.getIsActive()) {
														if (secondInnerDependentQuestionsResponse.getCommonIdentifier() != null && secondInnerDependentQuestionsResponse.getCommonIdentifier().equalsIgnoreCase("District")) {
															districtSet.add(secondInnerDependentQuestionsResponse.getQuestion());

														} else if (secondInnerDependentQuestionsResponse.getCommonIdentifier() != null && secondInnerDependentQuestionsResponse.getCommonIdentifier().equalsIgnoreCase("Facility")) {
															facilitySet.add(secondInnerDependentQuestionsResponse.getQuestion());

														} else {
															dataSet.add(secondInnerDependentQuestionsResponse.getQuestion());
														}
													}
												}
											}
										}
									}
								}
							}
						}
					}
					if (districtSet != null && districtSet.size() > 0) {
						for (String districtData : districtSet) {
							dataSet.add(districtData);
						}
					}
					if (facilitySet != null && facilitySet.size() > 0) {
						for (String facilityData : facilitySet) {
							dataSet.add(facilityData);
						}
					}
				}
			}
		}


		for (String columnNames : dataSet) {
			Cell indexCell = createCellAtIndex(row, cellIndex);
			indexCell.setCellValue(columnNames);
			indexCell.setCellStyle(cellStyle);
			cellIndex++;
		}


		Cell dateCell = createCellAtIndex(row, cellIndex);
		dateCell.setCellValue("Created date");
		dateCell.setCellStyle(cellStyle);

		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		try {
			workbook.write(outputStream);
		} catch (IOException e) {
			logger.error(e);
			throw new InternalServerException();
		}

		return outputStream.toByteArray();
	}

	private Cell createCellAtIndex(Row row, int cellIndex) {
		Cell cell = row.createCell(cellIndex);
		CellStyle cellStyle = cell.getCellStyle();
		cellStyle.setWrapText(true);
		return cell;
	}

	@Override
	public CaseSetForService save(CaseSetForService caseSetForService) {
		return caseSetServiceRepository.save(caseSetForService);
	}

	@Override
	public List<CaseSetForService> saveAll(List<CaseSetForService> caseSetForServices) {
		caseSetForServices.forEach(this::save);
		return caseSetForServices;
	}

	@Override
	public CaseMutliMediaDetailsForServiceResponse getCaseMultimediaDetailsForService(
			GetCaseMultimediaDetailsForService getCaseDetailsForServiceRequest, UserDTO userDTO) {

		CaseMutliMediaDetailsForServiceResponse response = new CaseMutliMediaDetailsForServiceResponse();
		Map<Long, List<String>> multimediaDetailsMap = new HashMap<>();


		if (getCaseDetailsForServiceRequest.getCommunityId() != null && getCaseDetailsForServiceRequest.getLanguageId() != null) {

			Query caseSetQuery = new Query(
					Criteria.where("communityId").is(getCaseDetailsForServiceRequest.getCommunityId())
							.and("isActive").is(true));
			List<String> temp = new ArrayList<String>();


			if (getCaseDetailsForServiceRequest.getIdentifier().equalsIgnoreCase("image")) {
				caseSetQuery.addCriteria(Criteria.where("questionResponse")
						.elemMatch(Criteria.where("responseExtension.imageURLs")
								.exists(true)
								.ne(null)
								.nin(temp)));
			} else if (getCaseDetailsForServiceRequest.getIdentifier().equalsIgnoreCase("video")) {
				caseSetQuery.addCriteria(Criteria.where("questionResponse")
						.elemMatch(Criteria.where("responseExtension.videoURLs")
								.exists(true)
								.ne(null)
								.nin(temp)));
			} else {
				caseSetQuery.addCriteria(Criteria.where("questionResponse")
						.elemMatch(Criteria.where("responseExtension.audioURLs")
								.exists(true)
								.ne(null)
								.nin(temp)));
			}
			List<CaseSetForService> caseSets = mongoTemplate.find(caseSetQuery, CaseSetForService.class);

			for (CaseSetForService caseService : caseSets) {
				List<String> multimediaURLs = new ArrayList<>();

				for (QuestionResponse questionResponse : caseService.getQuestionResponse()) {
					ResponseExtension responseExtension = questionResponse.getResponseExtension();

					if (responseExtension != null) {

						if ("image".equalsIgnoreCase(getCaseDetailsForServiceRequest.getIdentifier())) {
							if (responseExtension.getImageURLs() != null && !responseExtension.getImageURLs().isEmpty()) {
								multimediaDetailsMap.put(caseService.getId(), responseExtension.getImageURLs());
							}
						} else if ("video".equalsIgnoreCase(getCaseDetailsForServiceRequest.getIdentifier())) {
							if (responseExtension.getVideoURLs() != null && !responseExtension.getVideoURLs().isEmpty()) {
								multimediaURLs.addAll(responseExtension.getVideoURLs());
								multimediaDetailsMap.put(caseService.getId(), responseExtension.getVideoURLs());
							}
						} else {
							if (responseExtension.getAudioURLs() != null && !responseExtension.getAudioURLs().isEmpty()) {
								multimediaURLs.addAll(responseExtension.getAudioURLs());
								multimediaDetailsMap.put(caseService.getId(), responseExtension.getAudioURLs());
							}
						}
					}
				}
			}

			response.setMultiMediaDetails(multimediaDetailsMap);
		}

		return response;
	}

	public Map<String, List<Object>> getCaseDatafromFirebase(GetCaseDatafromFirebaseRequest getCaseDatafromFirebaseRequest
	) {

		logger.info("UserServiceImpl - Inside getUserDatafromFirebase method");

		try {
			Map<String, List<Object>> caseResponses = new HashMap<>();

			if (getCaseDatafromFirebaseRequest.getCommunityId() != null) {
				ServerConfiguration serverConfig = mongoTemplate.findById(getCaseDatafromFirebaseRequest.getCommunityId(), ServerConfiguration.class, "server_configuration");

				if (serverConfig != null) {
					URL url = new URL(serverConfig.getDatabaseURL() + "/" + getCaseDatafromFirebaseRequest.getCommunityId() + "/discussionboard/" + ".json");
					HttpURLConnection connection = (HttpURLConnection) url.openConnection();

					try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
						StringBuilder sb = new StringBuilder();
						int c;
						while ((c = reader.read()) != -1) {
							sb.append((char) c);
						}
						String response = sb.toString();

						if (response != null && !response.equalsIgnoreCase("null")) {
							JsonObject json = JsonParser.parseString(response).getAsJsonObject();

							ZonedDateTime userStartTime = getCaseDatafromFirebaseRequest.getDateFilter() != null ? getCaseDatafromFirebaseRequest.getDateFilter().getFrom().toInstant().atZone(ZoneId.systemDefault()) : null;
							ZonedDateTime userEndTime = getCaseDatafromFirebaseRequest.getDateFilter() != null ? getCaseDatafromFirebaseRequest.getDateFilter().getTo().toInstant().atZone(ZoneId.systemDefault()) : null;

							for (String caseId : json.keySet()) {
								JsonObject caseMessages = json.getAsJsonObject(caseId);

								List<Object> messageList = new ArrayList<>();
								for (String messageId : caseMessages.keySet()) {
									JsonObject messageDetails = caseMessages.getAsJsonObject(messageId);

									if (isWithinTimeFrameGson(messageDetails, userStartTime, userEndTime)) {
										Map<String, Object> messageMap = convertToMessageMap(messageDetails);
										messageList.add(messageMap);
									}
								}
								caseResponses.put(caseId, messageList);
							}
						}
					} finally {
						connection.disconnect();
					}
				}
			}

			return caseResponses;
		} catch (BaseException e) {
			logger.error(e.getMessage(), e);
			throw e;
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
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
				logger.error("Value for 'timestamp' is not a valid number: {}", timestampElement);
				return false;
			}
		}
		return true;
	}

	private Map<String, Object> convertToMessageMap(JsonObject jsonObject) {
		Map<String, Object> messageMap = new HashMap<>();

		messageMap.put("adminunread", jsonObject.has("adminunread") ? jsonObject.get("adminunread").getAsLong() : "");
		messageMap.put("avatarurl", jsonObject.has("avatarurl") ? jsonObject.get("avatarurl").getAsString() : "");
		messageMap.put("chatType", jsonObject.has("chatType") ? jsonObject.get("chatType").getAsString() : "");
		messageMap.put("content", jsonObject.has("content") ? jsonObject.get("content").getAsString() : "");
		messageMap.put("fbuid", jsonObject.has("fbuid") ? jsonObject.get("fbuid").getAsString() : "");
		messageMap.put("key", jsonObject.has("key") ? jsonObject.get("key").getAsString() : "");
		messageMap.put("name", jsonObject.has("name") ? jsonObject.get("name").getAsString() : "");
		messageMap.put("systemuid", jsonObject.has("systemuid") ? jsonObject.get("systemuid").getAsString() : "");
		messageMap.put("timestamp", jsonObject.has("timestamp") ? jsonObject.get("timestamp").getAsLong() : "");
		messageMap.put("userid", jsonObject.has("userid") ? jsonObject.get("userid").getAsLong() : 0);
		messageMap.put("usertype", jsonObject.has("usertype") ? jsonObject.get("usertype").getAsString() : "");

		return messageMap;
	}

	@Override
	public byte[] caseChatDataExcel(CaseChatDataExcelRequest caseChatDataExcelRequest) {
		try (XSSFWorkbook xssfWorkbook = new XSSFWorkbook();
			 SXSSFWorkbook workbook = new SXSSFWorkbook(xssfWorkbook)) {

			SXSSFSheet sheet = workbook.createSheet("CaseData" + "_" + caseChatDataExcelRequest.getCaseId());
			sheet.setDisplayGridlines(false);


			// Create header style with hex color and bold font
			XSSFCellStyle headerStyle = xssfWorkbook.createCellStyle();
			XSSFFont font = xssfWorkbook.createFont();
			font.setBold(true); // Set font to bold
			headerStyle.setFont(font);
			headerStyle.setAlignment(HorizontalAlignment.LEFT);
			headerStyle.setFillForegroundColor(new XSSFColor(Color.decode("#36a98a"), null));
			headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
			headerStyle.setBorderBottom(BorderStyle.THIN);
			headerStyle.setBorderTop(BorderStyle.THIN);
			headerStyle.setBorderRight(BorderStyle.THIN);
			headerStyle.setBorderLeft(BorderStyle.THIN);
			headerStyle.setBottomBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());

			// Create data style with borders
			XSSFCellStyle dataStyle = xssfWorkbook.createCellStyle();
			dataStyle.setBorderBottom(BorderStyle.THIN);
			dataStyle.setBorderTop(BorderStyle.THIN);
			dataStyle.setBorderRight(BorderStyle.THIN);
			dataStyle.setBorderLeft(BorderStyle.THIN);
			dataStyle.setBottomBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
			dataStyle.setWrapText(true);

			// Create header row
			Row headerRow = sheet.createRow(0);
			createHeaderCell(headerRow, 0, "CaseId", headerStyle);
			createHeaderCell(headerRow, 1, "UserId", headerStyle);
			createHeaderCell(headerRow, 2, "Username", headerStyle);
			createHeaderCell(headerRow, 3, "UserType", headerStyle);
			createDataCell(headerRow, 4, "NickName", headerStyle);
			createDataCell(headerRow, 5, "ServiceName", headerStyle);
			createDataCell(headerRow, 6, "HealthWorkerId", headerStyle);
			createDataCell(headerRow, 7, "HealthWorkerUserName", headerStyle);
			createDataCell(headerRow, 8, "CaseStatus", headerStyle);
			createHeaderCell(headerRow, 9, "Date", headerStyle);
			createHeaderCell(headerRow, 10, "Time", headerStyle);
			createHeaderCell(headerRow, 11, "FacilityName", headerStyle);
			createHeaderCell(headerRow, 12, "CaseComments", headerStyle);
			createHeaderCell(headerRow, 13, "ChatMessage", headerStyle);
			UserDTO userDTO = new UserDTO();
			String communityId = caseChatDataExcelRequest.getCommunityId();
			GetCaseDatafromFirebaseRequest request = new GetCaseDatafromFirebaseRequest();
			request.setCommunityId(communityId);


			CaseSetForService caseSetForService = caseSetServiceRepository
					.findById(caseChatDataExcelRequest.getCaseId()).get();

			GetCaseDetailsForServiceRequest getCaseDetailsForServiceRequest = new GetCaseDetailsForServiceRequest();
			getCaseDetailsForServiceRequest.setCaseId(caseChatDataExcelRequest.getCaseId());
			getCaseDetailsForServiceRequest.setLanguageId(caseSetForService.getLanguageId());

			CaseDetailsForServiceResponse caseDetailsForServiceResponse = getCaseDetailsForService(getCaseDetailsForServiceRequest, userDTO);
			Map<String, List<Object>> caseData = getCaseDatafromFirebase(request);
			String caseIdStr = String.valueOf(caseChatDataExcelRequest.getCaseId());  // Convert Long to String
			List<Object> caseDetails = caseData.get(caseIdStr);
			if (caseDetails != null) {
				DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
				DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
				int rowIndex = 1;
				boolean firstRow = true;
				for (Object caseDetail : caseDetails) {
					if (caseDetail instanceof Map) {
						Map<String, Object> messageDetails = (Map<String, Object>) caseDetail;

						Row row = sheet.createRow(rowIndex++);
						createDataCell(row, 0, caseChatDataExcelRequest.getCaseId() != null ? caseChatDataExcelRequest.getCaseId().toString() : "", dataStyle);
						createDataCell(row, 1, messageDetails.get("userid") != null ? messageDetails.get("userid").toString() : "", dataStyle);
						createDataCell(row, 2, messageDetails.get("name") != null ? messageDetails.get("name").toString() : "", dataStyle);
						createDataCell(row, 3, messageDetails.get("usertype") != null ? messageDetails.get("usertype").toString() : "", dataStyle);
						createDataCell(row, 4, caseDetailsForServiceResponse.getNickName() != null ? caseDetailsForServiceResponse.getNickName() : "", dataStyle);

						if (firstRow) {
							createDataCell(row, 5, caseDetailsForServiceResponse.getServiceName() != null ? caseDetailsForServiceResponse.getServiceName() : "", dataStyle);
							createDataCell(row, 6, caseDetailsForServiceResponse.getHealthWorkerId() != null ? caseDetailsForServiceResponse.getHealthWorkerId().toString() : "", dataStyle);
							createDataCell(row, 7, caseDetailsForServiceResponse.getHealthWorkerUsername() != null ? caseDetailsForServiceResponse.getHealthWorkerUsername() : "", dataStyle);
							createDataCell(row, 8, caseDetailsForServiceResponse.getCaseStatus() != null && caseDetailsForServiceResponse.getCaseStatus().getStatus() != null ? caseDetailsForServiceResponse.getCaseStatus().getStatus() : "", dataStyle);
							createDataCell(row, 11, caseDetailsForServiceResponse.getNearmeCaseIdDetails() != null && caseDetailsForServiceResponse.getNearmeCaseIdDetails().getName() != null ? caseDetailsForServiceResponse.getNearmeCaseIdDetails().getName() : "", dataStyle);

							String comments = "";
							if (caseDetailsForServiceResponse.getCaseStatus() != null &&
									caseDetailsForServiceResponse.getCaseStatus().getCaseStatusResponse() != null &&
									caseDetailsForServiceResponse.getCaseStatus().getCaseStatusResponse().getComments() != null) {
								comments = caseDetailsForServiceResponse.getCaseStatus().getCaseStatusResponse().getComments();
							}
							createDataCell(row, 12, comments, dataStyle);
						} else {
							createDataCell(row, 5, "", dataStyle);
							createDataCell(row, 6, "", dataStyle);
							createDataCell(row, 7, "", dataStyle);
							createDataCell(row, 8, "", dataStyle);
							createDataCell(row, 11, "", dataStyle);
							createDataCell(row, 12, "", dataStyle);
						}
						long timestamp = messageDetails.get("timestamp") != null ? (long) messageDetails.get("timestamp") : 0;
						if (timestamp != 0) {
							LocalDateTime dateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneOffset.UTC);
							createDataCell(row, 9, dateTime.format(dateFormatter), dataStyle);
							createDataCell(row, 10, dateTime.format(timeFormatter), dataStyle);
						} else {
							createDataCell(row, 9, "", dataStyle);
							createDataCell(row, 10, "", dataStyle);
						}

						createDataCell(row, 13, messageDetails.get("content") != null ? messageDetails.get("content").toString() : "", dataStyle);

						firstRow = false;
					}
				}
			}

			for (int col = 0; col < headerRow.getLastCellNum(); col++) {
				sheet.trackColumnForAutoSizing(col);
				sheet.autoSizeColumn(col);
			}

			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
			workbook.write(byteArrayOutputStream);
			return byteArrayOutputStream.toByteArray();
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
	}

	// Helper method to create header cells
	private void createHeaderCell(Row row, int column, String value, CellStyle style) {
		Cell cell = row.createCell(column);
		cell.setCellValue(value);
		cell.setCellStyle(style);
	}

	// Helper method to create data cells
	private void createDataCell(Row row, int column, String value, CellStyle style) {
		Cell cell = row.createCell(column);
		cell.setCellValue(value);
		cell.setCellStyle(style);
	}

	// Formatting methods
	private String formatDate(long timestamp) {
		return new SimpleDateFormat("yyyy-MM-dd").format(timestamp);
	}

	private String formatTime(long timestamp) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a").withZone(ZoneId.systemDefault());
		return formatter.format(Instant.ofEpochMilli(timestamp));
	}

	public Query queryForCaseFilters(GlobalFilters globalFilters, Set<Long> users, Query query, String communityId,
			Set<Long> thematicQuestionIds, String selectedOption) { // new parameter
// basic filters
		query.addCriteria(Criteria.where("communityId").is(communityId))
				.addCriteria(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("caseIdStatus").ne("Draft"));

		if (users != null && !users.isEmpty()) {
			query.addCriteria(Criteria.where("userId").in(users));
		}

		if (globalFilters != null) {

			if (null != globalFilters.getDateFilter() && null != globalFilters.getDateFilter().getFrom()
					&& null != globalFilters.getDateFilter().getTo()) {
				query.addCriteria(Criteria.where("createdDate").gte(globalFilters.getDateFilter().getFrom())
						.lte(globalFilters.getDateFilter().getTo()));
			}

			if (globalFilters.getNearmeFilters() != null && !globalFilters.getNearmeFilters().isEmpty()) {
				query.addCriteria(Criteria.where("nearmeCaseIdDetails._id").in(globalFilters.getNearmeFilters()));
			}

			if (globalFilters.getDataSourceFilter() != null && globalFilters.getDataSourceFilter().getService() != null
					&& !globalFilters.getDataSourceFilter().getService().isEmpty()) {
				query.addCriteria(Criteria.where("dataSourceId").in(globalFilters.getDataSourceFilter().getService()));
			}

			if (globalFilters.getServiceIds() != null && globalFilters.getServiceIds().size() > 0) {
				query.addCriteria(Criteria.where("serviceId").in(globalFilters.getServiceIds()));
			}

			if (globalFilters.getProjectIds() != null && !globalFilters.getProjectIds().isEmpty()) {
				query.addCriteria(Criteria.where("projectIds").in(globalFilters.getProjectIds()));
			}

			if (null != globalFilters.getLocationFilters()) {
				Criteria locationCriteria = new Criteria();
				if (null != globalFilters.getLocationFilters().getDistrict()
						&& !globalFilters.getLocationFilters().getDistrict().isEmpty()) {
					locationCriteria = new Criteria().orOperator(
							Criteria.where("userRegLocationDetails").exists(true).and("userRegLocationDetails.district")
									.in(globalFilters.getLocationFilters().getDistrict()),
							Criteria.where("userRegLocationDetails").exists(false).and("locationDetails.district")
									.in(globalFilters.getLocationFilters().getDistrict()));
					query.addCriteria(locationCriteria);
				} else if (null != globalFilters.getLocationFilters().getProvince()
						&& !globalFilters.getLocationFilters().getProvince().isEmpty()) {
					locationCriteria = new Criteria().orOperator(
							Criteria.where("userRegLocationDetails").exists(true).and("userRegLocationDetails.province")
									.in(globalFilters.getLocationFilters().getProvince()),
							Criteria.where("userRegLocationDetails").exists(false).and("locationDetails.province")
									.in(globalFilters.getLocationFilters().getProvince()));
					query.addCriteria(locationCriteria);
				} else if (null != globalFilters.getLocationFilters().getCountry()
						&& !globalFilters.getLocationFilters().getCountry().isEmpty()) {
					locationCriteria = new Criteria().orOperator(
							Criteria.where("userRegLocationDetails").exists(true).and("userRegLocationDetails.country")
									.in(globalFilters.getLocationFilters().getCountry()),
							Criteria.where("userRegLocationDetails").exists(false).and("locationDetails.country")
									.in(globalFilters.getLocationFilters().getCountry()));
					query.addCriteria(locationCriteria);
				}
			}

			if (globalFilters.getCaseStatusFilter() != null) {
				query.addCriteria(Criteria.where("caseStatus.status").in(globalFilters.getCaseStatusFilter()));
			}

			if (globalFilters.getAssistedModelFlag() != null) {
				if (globalFilters.getAssistedModelFlag()) {
					query.addCriteria(Criteria.where("healthWorkerId").ne(null));
				} else {
					query.addCriteria(Criteria.where("healthWorkerId").is(null));
				}
			}

			
		}

		if (thematicQuestionIds != null && !thematicQuestionIds.isEmpty()) {
			if (selectedOption != null && !selectedOption.isEmpty()) {
				query.addCriteria(Criteria.where("questionResponse").elemMatch(
						Criteria.where("id").in(thematicQuestionIds).and("response.value").in(selectedOption)));
			}
		}
		
		return query;
	}

	@Override
	public String sendProvinceDistrictMismatchAlert() throws Exception {

		Query activeCommunitiesQuery = new Query(Criteria.where("isactive").is(true));
		List<Community> activeCommunities = mongoTemplate.find(activeCommunitiesQuery, Community.class);

		SXSSFWorkbook workbook = new SXSSFWorkbook();
		boolean hasData = false;

		for (Community community : activeCommunities) {
			String communityId = community.getId();
			String communityName = community.getName();

			if (communityName == null || communityName.isEmpty()) {
				communityName = "No Name Community";
			}
			communityName = sanitizeSheetName(communityName);

			Query caseQuery = new Query(Criteria.where("communityId").is(communityId));
			List<CaseSetForService> caseSetServices = mongoTemplate.find(caseQuery, CaseSetForService.class);
			List<LocationDetails> caseLocations = caseSetServices.stream()
					.map(CaseSetForService::getLocationDetails)
					.collect(Collectors.toList());

			if (caseLocations.isEmpty()) {
				continue;
			}

			Set<String> caseProvincesList = caseLocations.stream().filter(Objects::nonNull)
					.map(LocationDetails::getProvince).filter(Objects::nonNull).collect(Collectors.toSet());

			Set<String> caseDistrictsList = caseLocations.stream().filter(Objects::nonNull)
					.map(LocationDetails::getDistrict).filter(Objects::nonNull).collect(Collectors.toSet());

			Query provinceQuery = new Query();
			provinceQuery.fields().include("provincename").include("provincealiasname");
			List<MasterProvinceCommunitywise> masterProvinces = mongoTemplate.find(provinceQuery, MasterProvinceCommunitywise.class);

			Set<String> provincenamesList = masterProvinces.stream().map(MasterProvinceCommunitywise::getProvincename)
					.filter(Objects::nonNull).collect(Collectors.toSet());

			Set<String> provincealiasnamesList = masterProvinces.stream()
					.map(province -> (List<String>) province.getProvincealiasname()).filter(Objects::nonNull)
					.flatMap(Collection::stream).collect(Collectors.toSet());

			List<String> combinedProvinceList = new ArrayList<>();
			combinedProvinceList.addAll(provincenamesList);
			combinedProvinceList.addAll(provincealiasnamesList);

			Query districtQuery = new Query();
			districtQuery.fields().include("districtname").include("districtaliasname");
			List<MasterDistrictCommunitywise> masterDistricts = mongoTemplate.find(districtQuery, MasterDistrictCommunitywise.class);

			Set<String> districtnamesList = masterDistricts.stream().map(MasterDistrictCommunitywise::getDistrictname)
					.filter(Objects::nonNull).collect(Collectors.toSet());

			Set<String> districtaliasnamesList = masterDistricts.stream()
					.map(district -> (List<String>) district.getDistrictaliasname()).filter(Objects::nonNull)
					.flatMap(List::stream).collect(Collectors.toSet());

			List<String> combinedDistrictList = new ArrayList<>();
			combinedDistrictList.addAll(districtnamesList);
			combinedDistrictList.addAll(districtaliasnamesList);

			List<String> mismatchedProvinces = new ArrayList<>(caseProvincesList);
			mismatchedProvinces.removeAll(combinedProvinceList);

			List<String> mismatchedDistricts = new ArrayList<>(caseDistrictsList);
			mismatchedDistricts.removeAll(combinedDistrictList);

			if (!mismatchedProvinces.isEmpty() || !mismatchedDistricts.isEmpty()) {
				hasData = true;

				Sheet sheet = workbook.createSheet(communityName);

				// Create a bold font for headers
				Font headerFont = workbook.createFont();
				headerFont.setBold(true);
				CellStyle headerCellStyle = workbook.createCellStyle();
				headerCellStyle.setFont(headerFont);

				Row headerRow = sheet.createRow(0);
				Cell provinceHeaderCell = headerRow.createCell(0);
				provinceHeaderCell.setCellValue("Mismatched Provinces");
				provinceHeaderCell.setCellStyle(headerCellStyle);

				Cell districtHeaderCell = headerRow.createCell(1);
				districtHeaderCell.setCellValue("Mismatched Districts");
				districtHeaderCell.setCellStyle(headerCellStyle);

				int rowNum = 1;
				int maxSize = Math.max(mismatchedProvinces.size(), mismatchedDistricts.size());

				for (int i = 0; i < maxSize; i++) {
					Row row = sheet.createRow(rowNum++);
					if (i < mismatchedProvinces.size()) {
						row.createCell(0).setCellValue(mismatchedProvinces.get(i));
					}
					if (i < mismatchedDistricts.size()) {
						row.createCell(1).setCellValue(mismatchedDistricts.get(i));
					}
				}

				// Auto-size columns A and B
				sheet.autoSizeColumn(0);
				sheet.autoSizeColumn(1);

				VelocityContext context = new VelocityContext();
				context.put("communityId", communityId);
				context.put("communityName", communityName);
				context.put("mismatchedProvinces", mismatchedProvinces);
				context.put("mismatchedDistricts", mismatchedDistricts);

				Properties props = new Properties();
				props.setProperty("resource.loader", "class");
				props.setProperty("class.resource.loader.class", "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");

				VelocityEngine velocityEngine = new VelocityEngine(props);
				velocityEngine.init();

				// Merge template with context
				StringWriter writer = new StringWriter();
				velocityEngine.mergeTemplate("templates/mismatchAlertTemplate.vm", "UTF-8", context, writer);
				String emailBody = writer.toString();

				File tempFile = File.createTempFile("Province_District_MismatchData", ".xlsx");
				try (FileOutputStream fos = new FileOutputStream(tempFile)) {
					workbook.write(fos);
				}
				MailUtilityDTO mailUtilityDTO = new MailUtilityDTO();
				mailUtilityDTO.setToAddress(missmatchAlertEmailTo);
				mailUtilityDTO.setSubject("Province/District Mismatch Alert for " + communityName);
				mailUtilityDTO.setBody(emailBody);
				mailUtilityDTO.setFiles(new File[]{tempFile});

				sendGridMailUtility.sendEmailViaSendGrid(mailUtilityDTO);
			}
		}

		if (hasData) {
			workbook.dispose();
			workbook.close();
			return "Alert with Excel attachment sent successfully.";
		} else {
			workbook.dispose();
			workbook.close();
			return "No mismatches found.";
		}
	}

	private String sanitizeSheetName(String name) {
		if (name == null || name.isEmpty()) {
			return "Unnamed Sheet";
		}
		String sanitized = name.replaceAll("[\\/:*?\"<>|]", "_");
		return sanitized.length() > 31 ? sanitized.substring(0, 31) : sanitized;
	}


	public FilterCriteriaBasedOnLocations setLocationBasedData(JSONArray geoLocationFilterData,String communityId) {
		FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
		List<String> countryData = new ArrayList<>();
		List<String> provinceData = new ArrayList<>();
		List<String> districtData = new ArrayList<>();
		try {
			if(geoLocationFilterData != null && geoLocationFilterData.size()>0){
				for (int i = 0; i < geoLocationFilterData.size(); i++) {
					JSONObject countryObject = geoLocationFilterData.getJSONObject(i);
					Set<String> keys = countryObject.keySet();
					for (String countryDataKeys : keys) {
						//countryData.add(masterCountryCommunitywiseRepository.findByCountrynameAndCommunityId(masterCcountryDataKeys);
						MasterCountryCommunitywise masterCountryCommunitywise  = masterCountryCommunitywiseRepository.findByCommunityIdAndCountryname(communityId,countryDataKeys);
						if(masterCountryCommunitywise != null && masterCountryCommunitywise.getCountryaliasname() !=null && masterCountryCommunitywise.getCountryaliasname().size()>0) {
							for(int j=0;j<masterCountryCommunitywise.getCountryaliasname().size();j++) {
								countryData.add(masterCountryCommunitywise.getCountryaliasname().getString(j));
							}
						}
						else {
							countryData.add(countryDataKeys);
						}
						//
						JSONObject provinceObject = countryObject.getJSONObject(countryDataKeys);
						Set<String> provincekeys = provinceObject.keySet();
						for (String provinceDataKeys : provincekeys) {
							MasterProvinceCommunitywise masterProvinceCommunitywise = masterProvinceCommunitywiseRepository.findByCommunityIdAndProvincename(communityId,provinceDataKeys);
							if(masterProvinceCommunitywise != null && masterProvinceCommunitywise.getProvincealiasname() != null && masterProvinceCommunitywise.getProvincealiasname().size()>0) {
								for(int m=0;m<masterProvinceCommunitywise.getProvincealiasname().size();m++) {
									provinceData.add(!masterProvinceCommunitywise.getProvincealiasname().get(m).equals("")
											?masterProvinceCommunitywise.getProvincealiasname().getString(m):masterProvinceCommunitywise.getProvincename());
								}
							}
							else {
								provinceData.add(provinceDataKeys);
							}
							//provinceData.add(provinceDataKeys);
							JSONArray districtArray = provinceObject.getJSONArray(provinceDataKeys);
							for (int k = 0; k < districtArray.size(); k++) {
								MasterDistrictCommunitywise masterDistrictCommunitywise = masterDistrictCommunitywiseRepository.findByCommunityIdAndDistrictnameAndProvinceid(communityId,districtArray.getString(k),masterProvinceCommunitywise.getProvinceid());
								if(masterDistrictCommunitywise != null && masterDistrictCommunitywise.getDistrictaliasname() != null && masterDistrictCommunitywise.getDistrictaliasname().size()>0) {
									for(int n=0;n<masterDistrictCommunitywise.getDistrictaliasname().size();n++) {
										districtData.add(!masterDistrictCommunitywise.getDistrictaliasname().get(n).equals("")
												?masterDistrictCommunitywise.getDistrictaliasname().getString(n):masterDistrictCommunitywise.getDistrictname());
									}
								}
								else {
									districtData.add(districtArray.getString(k));
								}

							}
						}
					}
				}
				filterCriteriaBasedOnLocations.setCountry(countryData);
				filterCriteriaBasedOnLocations.setProvince(provinceData);
				filterCriteriaBasedOnLocations.setDistrict(districtData);
				return filterCriteriaBasedOnLocations;
			}
			else {
				return null;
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
				if (selectedGlobalFilters.getProjectIds() != null && !selectedGlobalFilters.getProjectIds().isEmpty()) {
					globalFilters.setProjectIds(selectedGlobalFilters.getProjectIds());
				} else if (globalFiltersAssignedForRole.getProjectIds() != null
						&& !globalFiltersAssignedForRole.getProjectIds().isEmpty()) {
					globalFilters.setProjectIds(globalFiltersAssignedForRole.getProjectIds());
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return globalFilters;
	}

	public boolean nullCheckUserRegistrationQuestions(UserRegistrationQuestionOptionData userRegistrationFilterData) {
		return null != userRegistrationFilterData && null != userRegistrationFilterData.getUserRegQuestionOptionData() && !userRegistrationFilterData.getUserRegQuestionOptionData().isEmpty();
	}

	public List<Criteria> criteriawithFilters(GlobalFilters globalFilters, Set<Long> users, List<Criteria> criteriaList,
			String communityId) {

		if (users != null && !users.isEmpty()) {
			criteriaList.add(Criteria.where("userId").in(users));
		}

		if (globalFilters != null && globalFilters.getLocationFilters() != null) {
			if (globalFilters.getLocationFilters().getDistrict() != null
					&& !globalFilters.getLocationFilters().getDistrict().isEmpty()) {

				criteriaList.add(new Criteria().orOperator(
						Criteria.where("userRegLocationDetails").exists(true).and("userRegLocationDetails.district")
								.in(globalFilters.getLocationFilters().getDistrict()),
						Criteria.where("userRegLocationDetails").exists(false).and("locationDetails.district")
								.in(globalFilters.getLocationFilters().getDistrict())));
			} else if (globalFilters.getLocationFilters().getProvince() != null
					&& !globalFilters.getLocationFilters().getProvince().isEmpty()) {

				criteriaList.add(new Criteria().orOperator(
						Criteria.where("userRegLocationDetails").exists(true).and("userRegLocationDetails.province")
								.in(globalFilters.getLocationFilters().getProvince()),
						Criteria.where("userRegLocationDetails").exists(false).and("locationDetails.province")
								.in(globalFilters.getLocationFilters().getProvince())));
			} else if (globalFilters.getLocationFilters().getCountry() != null
					&& !globalFilters.getLocationFilters().getCountry().isEmpty()) {

				criteriaList.add(new Criteria().orOperator(
						Criteria.where("userRegLocationDetails").exists(true).and("userRegLocationDetails.country")
								.in(globalFilters.getLocationFilters().getCountry()),
						Criteria.where("userRegLocationDetails").exists(false).and("locationDetails.country")
								.in(globalFilters.getLocationFilters().getCountry())));
			}
		}

		if (globalFilters != null && globalFilters.getDateFilter() != null
				&& globalFilters.getDateFilter().getFrom() != null && globalFilters.getDateFilter().getTo() != null) {

			criteriaList.add(Criteria.where("createdDate").gte(globalFilters.getDateFilter().getFrom())
					.lte(globalFilters.getDateFilter().getTo()));
		}

		if (globalFilters != null && globalFilters.getCaseStatusFilter() != null
				&& !globalFilters.getCaseStatusFilter().isEmpty()) {

			criteriaList.add(Criteria.where("caseStatus.status").in(globalFilters.getCaseStatusFilter()));
		}

		if (globalFilters != null && globalFilters.getNearmeFilters() != null
				&& !globalFilters.getNearmeFilters().isEmpty()) {

			criteriaList.add(Criteria.where("nearmeCaseIdDetails._id").in(globalFilters.getNearmeFilters()));
		}

		applyServiceFilterForFacility(globalFilters, criteriaList,true);

		if (globalFilters != null && globalFilters.getThematicQuestionFilter() != null) {

			Integer serviceQuestionId = globalFilters.getThematicQuestionFilter().getServiceQuestionId();
			String selectedOption = globalFilters.getThematicQuestionFilter().getSelectedOption();

			if (serviceQuestionId != null && selectedOption != null && !selectedOption.trim().isEmpty()) {

				Criteria thematicCriteria = Criteria.where("questionResponse").elemMatch(
						Criteria.where("_id").is(serviceQuestionId).and("response.value").in(selectedOption));

				criteriaList.add(thematicCriteria);
			}
		}

		return criteriaList;
	}


	
//	public void applyServiceFilterForFacility(GlobalFilters globalFilters, List<Criteria> criteriaList) {
//		try {
//
//// Check if globalFilters and serviceFilterforFacility exist
//			if (globalFilters == null || globalFilters.getServiceFilterforFacility() == null
//					|| globalFilters.getServiceFilterforFacility().isEmpty()) {
//				logger.debug("ServiceFilterforFacility is null or empty, skipping filter application");
//				return;
//			}
//
//			Map<String, CountyOptionRequest> serviceFilterMap = globalFilters.getServiceFilterforFacility();
//
//// Priority 1: Check and apply Facility filter (2 levels deep)
//			if (serviceFilterMap.containsKey("facility")
//					&& isValidCountyOptionRequest(serviceFilterMap.get("facility"))) {
//
//				CountyOptionRequest facilityFilter = serviceFilterMap.get("facility");
//				Criteria facilityCriteria = buildFacilityLevelCriteria(facilityFilter.getQuestionIds(),
//						facilityFilter.getSelectedOption(), FacilityFilterLevel.FACILITY);
//				criteriaList.add(facilityCriteria);
//				logger.info("Applied Facility filter for questionIds: {} with options: {}",
//						facilityFilter.getQuestionIds(), facilityFilter.getSelectedOption());
//				return; // Exit after applying highest priority
//			}
//
//// Priority 2: Check and apply SubCounty filter (1 level deep)
//			if (serviceFilterMap.containsKey("subCounty")
//					&& isValidCountyOptionRequest(serviceFilterMap.get("subCounty"))) {
//
//				CountyOptionRequest subCountyFilter = serviceFilterMap.get("subCounty");
//				Criteria subCountyCriteria = buildFacilityLevelCriteria(subCountyFilter.getQuestionIds(),
//						subCountyFilter.getSelectedOption(), FacilityFilterLevel.SUBCOUNTY);
//				criteriaList.add(subCountyCriteria);
//				logger.info("Applied SubCounty filter for questionIds: {} with options: {}",
//						subCountyFilter.getQuestionIds(), subCountyFilter.getSelectedOption());
//				return; // Exit after applying second priority
//			}
//
//// Priority 3: Check and apply County filter (root level)
//			if (serviceFilterMap.containsKey("county") && isValidCountyOptionRequest(serviceFilterMap.get("county"))) {
//
//				CountyOptionRequest countyFilter = serviceFilterMap.get("county");
//				Criteria countyCriteria = buildFacilityLevelCriteria(countyFilter.getQuestionIds(),
//						countyFilter.getSelectedOption(), FacilityFilterLevel.COUNTY);
//				criteriaList.add(countyCriteria);
//				logger.info("Applied County filter for questionIds: {} with options: {}", countyFilter.getQuestionIds(),
//						countyFilter.getSelectedOption());
//			}
//
//		} catch (Exception e) {
//			logger.error("Error while applying serviceFilterforFacility: {}", e.getMessage(), e);
//		}
//	}
	
//	private boolean isValidCountyOptionRequest(CountyOptionRequest filter) {
//		return filter != null && filter.getQuestionIds() != null && !filter.getQuestionIds().isEmpty()
//				&& filter.getSelectedOption() != null && !filter.getSelectedOption().isEmpty();
//	}

//	private Criteria buildFacilityLevelCriteria(Set<Long> questionIds, Set<String> selectedOptions,
//			FacilityFilterLevel level) {
//
//		Criteria baseCriteria = Criteria.where("_id").in(questionIds).and("response.value").in(selectedOptions);
//
//		switch (level) {
//		case FACILITY:
//// 2 levels deep: questionResponse.dependentQuestionResponse.dependentQuestionResponse
//			return Criteria.where("questionResponse").elemMatch(Criteria.where("dependentQuestionResponse")
//					.elemMatch(Criteria.where("dependentQuestionResponse").elemMatch(baseCriteria)));
//
//		case SUBCOUNTY:
//// 1 level deep: questionResponse.dependentQuestionResponse
//			return Criteria.where("questionResponse")
//					.elemMatch(Criteria.where("dependentQuestionResponse").elemMatch(baseCriteria));
//
//		case COUNTY:
//// Root level: questionResponse
//			return Criteria.where("questionResponse").elemMatch(baseCriteria);
//
//		default:
//			throw new IllegalArgumentException("Invalid FacilityFilterLevel: " + level);
//		}
//	}
	
	public enum FacilityFilterLevel {
	    FACILITY,   // 2 levels deep in dependentQuestionResponse
	    SUBCOUNTY,  // 1 level deep in dependentQuestionResponse
	    COUNTY      // Root level in questionResponse
	}
	
	
	
	
	//new
	 public void applyServiceFilterForFacility(GlobalFilters globalFilters, List<Criteria> criteriaList, boolean service) {
	        try {
	            // Check if globalFilters and serviceFilterforFacility exist
	            if (service && (globalFilters == null || globalFilters.getServiceFilterforFacility() == null
	                    || globalFilters.getServiceFilterforFacility().isEmpty())) {
	                logger.debug("ServiceFilterforFacility is null or empty, skipping filter application");
	                return;
	            }

	            if (!service && (globalFilters == null || globalFilters.getSurveyFilterforFacility() == null
	                    || globalFilters.getSurveyFilterforFacility().isEmpty())) {
	                logger.debug("ServiceFilterforFacility is null or empty, skipping filter application");
	                return;
	            }
	            
	            Map<String, CountyOptionRequest> serviceFilterMap = service ? globalFilters.getServiceFilterforFacility():globalFilters.getSurveyFilterforFacility();
	            		

	            // Priority 1: Check and apply Facility filter (2 levels deep)
	            if (serviceFilterMap.containsKey("facility")
	                    && isValidCountyOptionRequest(serviceFilterMap.get("facility"))) {

	                CountyOptionRequest facilityFilter = serviceFilterMap.get("facility");
	                List<QuestionOptionPair> normalizedFilters = normalizeFilters(facilityFilter);
	                
	                Criteria facilityCriteria = buildFacilityLevelCriteria(
	                    normalizedFilters, 
	                    FacilityFilterLevel.FACILITY
	                );
	                
	                criteriaList.add(facilityCriteria);
	                logger.info("Applied Facility filter with {} question-option pairs", normalizedFilters.size());
	                return; // Exit after applying highest priority
	            }

	            // Priority 2: Check and apply SubCounty filter (1 level deep)
	            else if (serviceFilterMap.containsKey("subCounty")
	                    && isValidCountyOptionRequest(serviceFilterMap.get("subCounty"))) {

	                CountyOptionRequest subCountyFilter = serviceFilterMap.get("subCounty");
	                List<QuestionOptionPair> normalizedFilters = normalizeFilters(subCountyFilter);
	                
	                Criteria subCountyCriteria = buildFacilityLevelCriteria(
	                    normalizedFilters, 
	                    FacilityFilterLevel.SUBCOUNTY
	                );
	                
	                criteriaList.add(subCountyCriteria);
	                logger.info("Applied SubCounty filter with {} question-option pairs", normalizedFilters.size());
	                return; // Exit after applying second priority
	            }

	            // Priority 3: Check and apply County filter (root level)
	            else if (serviceFilterMap.containsKey("county") 
	                    && isValidCountyOptionRequest(serviceFilterMap.get("county"))) {

	                CountyOptionRequest countyFilter = serviceFilterMap.get("county");
	                List<QuestionOptionPair> normalizedFilters = normalizeFilters(countyFilter);
	                
	                Criteria countyCriteria = buildFacilityLevelCriteria(
	                    normalizedFilters, 
	                    FacilityFilterLevel.COUNTY
	                );
	                
	                criteriaList.add(countyCriteria);
	                logger.info("Applied County filter with {} question-option pairs", normalizedFilters.size());
	            }

	        } catch (Exception e) {
	            logger.error("Error while applying serviceFilterforFacility: {}", e.getMessage(), e);
	        }
	    }

	    /**
	     * Validates if CountyOptionRequest has valid data (supports both formats)
	     */
	    private boolean isValidCountyOptionRequest(CountyOptionRequest filter) {
	        if (filter == null) {
	            return false;
	        }

	        // NEW FORMAT validation
	        if (filter.getFilters() != null && !filter.getFilters().isEmpty()) {
	            return filter.getFilters().stream().anyMatch(QuestionOptionPair::isValid);
	        }

	        // OLD FORMAT validation
	        return filter.getQuestionIds() != null && !filter.getQuestionIds().isEmpty()
	                && filter.getSelectedOption() != null && !filter.getSelectedOption().isEmpty();
	    }

	    /**
	     * Converts old format to new format for unified processing
	     */
	    private List<QuestionOptionPair> normalizeFilters(CountyOptionRequest request) {
	        List<QuestionOptionPair> pairs = new ArrayList<>();

	        // NEW FORMAT - Use directly if available
	        if (request.getFilters() != null && !request.getFilters().isEmpty()) {
	            return request.getFilters().stream()
	                .filter(QuestionOptionPair::isValid)
	                .collect(Collectors.toList());
	        }

	        // OLD FORMAT - Convert to new format
	        Set<Long> questionIds = request.getQuestionIds();
	        Set<String> selectedOptions = request.getSelectedOption();

	        if (questionIds != null && selectedOptions != null && !questionIds.isEmpty() && !selectedOptions.isEmpty()) {
	            // Wrap old format into a single QuestionOptionPair
	            pairs.add(new QuestionOptionPair(questionIds, selectedOptions));
	        }

	        return pairs;
	    }

	    /**
	     * Build criteria for a specific facility level (supports multiple question-option pairs)
	     */
	    private Criteria buildFacilityLevelCriteria(List<QuestionOptionPair> filters, FacilityFilterLevel level) {
	        
	        if (filters == null || filters.isEmpty()) {
	            throw new IllegalArgumentException("Filters cannot be null or empty");
	        }

	        // Build individual criteria for each QuestionOptionPair
	        // Each pair can have multiple questionIds and selectedOptions (uses .in() for Set matching)
	        List<Criteria> criteriaList = filters.stream()
	            .map(pair -> Criteria.where("_id").in(pair.getQuestionIds())
	                                .and("response.value").in(pair.getSelectedOptions()))
	            .collect(Collectors.toList());

	        if (criteriaList.isEmpty()) {
	            throw new IllegalArgumentException("No valid criteria could be built from filters");
	        }

	        // Combine multiple criteria with OR logic (any match)
	        Criteria combinedCriteria;
	        if (criteriaList.size() == 1) {
	            combinedCriteria = criteriaList.get(0);
	        } else {
	            combinedCriteria = new Criteria().orOperator(criteriaList.toArray(new Criteria[0]));
	        }

	        switch (level) {
	            case FACILITY:
	                // 2 levels deep: questionResponse.dependentQuestionResponse.dependentQuestionResponse
	                return Criteria.where("questionResponse")
	                    .elemMatch(Criteria.where("dependentQuestionResponse")
	                        .elemMatch(Criteria.where("dependentQuestionResponse")
	                            .elemMatch(combinedCriteria)));

	            case SUBCOUNTY:
	                // 1 level deep: questionResponse.dependentQuestionResponse
	                return Criteria.where("questionResponse")
	                    .elemMatch(Criteria.where("dependentQuestionResponse")
	                        .elemMatch(combinedCriteria));

	            case COUNTY:
	                // Root level: questionResponse
	                return Criteria.where("questionResponse").elemMatch(combinedCriteria);

	            default:
	                throw new IllegalArgumentException("Invalid FacilityFilterLevel: " + level);
	        }
	    }

	    /**
	     * ALTERNATIVE: Keep old method signature for existing code compatibility
	     * This method now internally uses the new approach
	     */
	    @Deprecated
	    private Criteria buildFacilityLevelCriteria(Set<Long> questionIds, Set<String> selectedOptions,
	            FacilityFilterLevel level) {
	        
	        // Convert old parameters to new format
	        QuestionOptionPair pair = new QuestionOptionPair(questionIds, selectedOptions);
	        List<QuestionOptionPair> filters = Arrays.asList(pair);
	        
	        return buildFacilityLevelCriteria(filters, level);
	    }
	//
	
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
			//////System.out.println(mainRegistrationInfoList);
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
			e.printStackTrace();;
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
			e.printStackTrace();;
		}
		return flag;
	}
	
	
	@Override
	public ServiceExcelGenerationResponse serviceExcelGenerationForAMR(GetServiceExcelGenerationRequest getServiceExcelGenerationRequest,
	        UserDTO userDTO) {
	    try {
	        ServiceExcelGenerationResponse servicesResponse = new ServiceExcelGenerationResponse();
	        if (!getServiceExcelGenerationRequest.getScheduledFlag()) {
	            Long serviceId = getServiceExcelGenerationRequest.getServiceId();

	            GetApplicantByFilterRequest getApplicantByFilterRequest = new GetApplicantByFilterRequest();
	            getApplicantByFilterRequest.setCommunityId(getServiceExcelGenerationRequest.getCommunityId());
	            getApplicantByFilterRequest.setIsactive(Boolean.TRUE);
	            getApplicantByFilterRequest.setLanguageId(getServiceExcelGenerationRequest.getLanguageId() != null ? getServiceExcelGenerationRequest.getLanguageId() : 1L);
	            getApplicantByFilterRequest.setRoleType(getServiceExcelGenerationRequest.getRoleType());
	            if (getServiceExcelGenerationRequest.getRoleId() != null && roleSpecificContent.existsByCommunityIdAndRoleId(getServiceExcelGenerationRequest.getCommunityId(), getServiceExcelGenerationRequest.getRoleId())) {
	                getApplicantByFilterRequest.setRoleId(getServiceExcelGenerationRequest.getRoleId());
	            }
	            List<GetApplicantByFilterResponse> list = userServiceImpl.getApplicantByFilter(getApplicantByFilterRequest, userDTO);

	            GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest getServiceAnalysisRequest = new GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest();
	            getServiceAnalysisRequest.setServiceId(getServiceExcelGenerationRequest.getServiceId());
	            getServiceAnalysisRequest.setCommunityId(getServiceExcelGenerationRequest.getCommunityId());
	            getServiceAnalysisRequest.setLanguageId(getServiceExcelGenerationRequest.getLanguageId());
	            if (getServiceExcelGenerationRequest.getRoleType() != null && !getServiceExcelGenerationRequest.getRoleType().isEmpty()) {
	                getServiceAnalysisRequest.setRoleType(getServiceExcelGenerationRequest.getRoleType());
	            }
	            getServiceAnalysisRequest.setRoleId((getServiceExcelGenerationRequest.getRoleId() == null || !roleSpecificContent.existsByCommunityIdAndRoleId(getServiceExcelGenerationRequest.getCommunityId(), getServiceExcelGenerationRequest.getRoleId())) ? null : getServiceExcelGenerationRequest.getRoleId());

	            List<GetServiceAnalysisByCommunityIdResponse> serviceAnalysisList = getServiceAnalysisByCommunityIdWithGlobalFilters(getServiceAnalysisRequest, userDTO,null,null);
	            Map<Long, GetApplicantByFilterResponse> userApplication = new HashMap<>();
	            for (GetApplicantByFilterResponse response : list) {
	                userApplication.put(response.getUserId(), response);
	            }
	            
	            String filePath = generateAMRServiceExcel(userApplication, serviceAnalysisList, getServiceExcelGenerationRequest.getCommunityId(), getServiceExcelGenerationRequest.getLanguageId(), getServiceExcelGenerationRequest.getScheduledFlag(), serviceId, getApplicantByFilterRequest.getRoleId());

	            String fileData = (filePath != null) ? fileToByteArray.encoder(filePath) : null;
	            servicesResponse.setPath(filePath);
	            servicesResponse.setFileData(fileData);
	            return servicesResponse;
	        } else {
	            String filePath = (getServiceExcelGenerationRequest.getRoleId() != null && roleSpecificContent.existsByCommunityIdAndRoleId(getServiceExcelGenerationRequest.getCommunityId(), getServiceExcelGenerationRequest.getRoleId()))
	                    ? surveyAnalyticsExcelPath + "/service-" + getServiceExcelGenerationRequest.getCommunityId() + "-" + getServiceExcelGenerationRequest.getLanguageId() + "-" + getServiceExcelGenerationRequest.getRoleId() + ".xlsx"
	                    : surveyAnalyticsExcelPath + "/service-" + getServiceExcelGenerationRequest.getCommunityId() + "-" + getServiceExcelGenerationRequest.getLanguageId() + ".xlsx";

	            File file = new File(filePath);
	            String fileData = (file.exists() && file.isFile()) ? fileToByteArray.encoder(filePath) : null;

	            if (fileData == null) {
	                throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
	            }
	            
	            servicesResponse.setPath(filePath);
	            servicesResponse.setFileData(fileData);
	            return servicesResponse;
	        }
	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	
	
	private String generateAMRServiceExcel(Map<Long, GetApplicantByFilterResponse> userApplication,
	        List<GetServiceAnalysisByCommunityIdResponse> serviceAnalysisList, String communityId, Long languageId,
	        Boolean scheduledFlag, Long serviceId, Long roleId) {
	    try {
	        // Fetch Translations
	        Query query = new Query(Criteria.where("communityId").is(communityId))
	                .addCriteria(Criteria.where("languageId").is(languageId))
	                .addCriteria(Criteria.where("labelType").is("Dashboard"))
	                .addCriteria(Criteria.where("isactive").is(true));
	        query.fields().include("label");
	        Map<String, String> translations = new HashMap<>();
	        try {
	            Translations translation = mongoTemplate.findOne(query, Translations.class);
	            if (translation != null)
	                translations = translation.getLabel();
	        } catch (Exception e) {
	            logger.info("Translation Not found");
	        }

	        // Create Excel Workbook
	        SXSSFWorkbook workbook = new SXSSFWorkbook();
	        Sheet sheet = workbook.createSheet("ServiceAnalysisAMR");
	        SXSSFSheet sxssfSheet = (SXSSFSheet) sheet;
	        sxssfSheet.setRandomAccessWindowSize(100);
	        CellStyle dateCellStyle = createDateCellStyle(workbook);


	        // File Naming
	        String fileName = "/service-AMR-" + communityId + "-" + languageId + (roleId != null ? "-" + roleId : "")
	                + ".xlsx";

	        // Create Header Row
	        Row headerRow = sheet.createRow(0);
	        int columnIndex = 0;

	        Map<String, Integer> columnMapping = new HashMap<>();
	        List<String> columnNames = new ArrayList<>();

	        // Recursively add Registration Questions
	        List<GetRegistrationQuestionsResponse> registrationQuestions = registrationService
	                .getRegistrationQuestionsForDashboard(new GetRegistrationQuestionsRequest(communityId, languageId),
	                        new UserDTO());

	        for (GetRegistrationQuestionsResponse question : registrationQuestions) {
	            for (RegistrationQuestionResponse parentQuestion : question.getQuestionList()) {
	                columnIndex = processRegistrationQuestionsRecursively(parentQuestion, columnMapping, columnNames, headerRow, columnIndex);
	            }
	        }

			// Include Service Data Fields
			String[] serviceFields = { "Issue ID", "UserId", "Reported Date", "Issue Name", "Channel Type", "Address",
					"Onboarding Date", "Case Status" };

	        for (String field : serviceFields) {
	            headerRow.createCell(columnIndex).setCellValue(translations.getOrDefault(field, field));
	            columnMapping.put(field, columnIndex);
	            columnNames.add(field);
	            columnIndex++;
	        }

	        // Recursively add Service Questions
	        GetQuestionsByServiceRequest getQuestionsByServiceRequest = new GetQuestionsByServiceRequest();
	        getQuestionsByServiceRequest.setCommunityId(communityId);
	        getQuestionsByServiceRequest.setLanguageId(languageId);

	        List<GetQuestionsByServiceResponse> serviceQuestionsList = getInvolvedService.getQuestionsByServiceIdForDashboard(getQuestionsByServiceRequest, new UserDTO());
	        for (GetQuestionsByServiceResponse questionResponse : serviceQuestionsList) {
	            for (ServiceQuestionnaireResponse serviceQuestion : questionResponse.getQuestionnaire()) {
	                columnIndex = processServiceQuestionsRecursively(serviceQuestion, columnMapping, columnNames, headerRow, columnIndex);
	            }
	        }

	        // Populate Excel Data
	        for (int i = 0; i < serviceAnalysisList.size(); i++) {
	            GetServiceAnalysisByCommunityIdResponse serviceData = serviceAnalysisList.get(i);
	            Row row = sheet.createRow(i + 1);
	           
	            // Registration Question Data
	            if (userApplication.containsKey(serviceData.getUserId())) {
	                GetApplicantByFilterResponse regDetails = userApplication.get(serviceData.getUserId());
	                
	                for (JSONObject regQuesAnswers : regDetails.getRegistrationInfoList().getQuestionAnswerList()) {
	                    if (regQuesAnswers.containsKey("name") && regQuesAnswers.containsKey("responseList")) {
	                        String questionName = regQuesAnswers.get("name").toString();
	                        if (columnMapping.containsKey(questionName)) {
	                            JSONArray responses = regQuesAnswers.getJSONArray("responseList");
	                            if (!responses.isEmpty()) {
	                                row.createCell(columnMapping.get(questionName)).setCellValue(
	                                        responses.toString().replace("[", "").replace("]", "").replace("\"", ""));
	                            }
	                        }
	                    }
	                }
	            }

	            // Service Data
	            row.createCell(columnMapping.get("Issue ID")).setCellValue(serviceData.getCaseId());
	            row.createCell(columnMapping.get("UserId")).setCellValue(serviceData.getUserId());
	            
	            Cell cell = row.createCell(columnMapping.get("Reported Date"));
	            cell.setCellStyle(dateCellStyle);
	            cell.setCellValue(serviceData.getCreatedDate());
	           
	            row.createCell(columnMapping.get("Issue Name")).setCellValue(serviceData.getServiceName());
	            row.createCell(columnMapping.get("Channel Type")).setCellValue(
	                    serviceData.getChannelType() != null ? serviceData.getChannelType() : "Mobile App");
	            if (serviceAnalysisList.get(i).getLocationDetails() != null
						&& serviceAnalysisList.get(i).getLocationDetails()
								.getAddress() != null) {
					row.createCell(columnMapping.get("Address")).setCellValue(
							serviceAnalysisList.get(i).getLocationDetails().getAddress());
	            }
					if (serviceAnalysisList.get(i).getCaseStatus() != null
							&& !serviceAnalysisList.get(i).getCaseStatus().isEmpty()) {
						row.createCell(columnMapping.get("Case Status")).setCellValue(
								serviceAnalysisList.get(i).getCompleteCaseStatus().getStatus() );
					
					
				}

	      
	            
					// Inside the loop where rows are being filled in
					if (userApplication.containsKey(serviceData.getUserId())) {
					    GetApplicantByFilterResponse regDetails = userApplication.get(serviceData.getUserId());
					    populateServiceQuestionResponses(row, columnMapping, serviceData, regDetails,dateCellStyle);
					} else {
					    populateServiceQuestionResponses(row, columnMapping, serviceData, null,dateCellStyle);
					}

	        }

	        // Write Excel File
	        File file = new File(surveyAnalyticsExcelPath.concat(fileName));
	        FileOutputStream fileOut = new FileOutputStream(file);
	        workbook.write(fileOut);
	        fileOut.close();
	        workbook.dispose();
	        workbook.close();
	        new PermissionConfig(file.getAbsolutePath());

	        return file.getAbsolutePath();
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	private int processRegistrationQuestionsRecursively(RegistrationQuestionResponse question, Map<String, Integer> columnMapping, List<String> columnNames, Row headerRow, int columnIndex) {
	    if (Boolean.TRUE.equals(question.getIsActive())) {
	        headerRow.createCell(columnIndex).setCellValue(question.getName());
	        columnMapping.put(question.getName(), columnIndex);
	        columnNames.add(question.getName());
	        columnIndex++;
	    }
	    if (question.getDependentQuestionsList() != null) {
	        for (RegistrationDependentQuestionsResponse dependentQuestion : question.getDependentQuestionsList()) {
	            if (Boolean.TRUE.equals(dependentQuestion.getIsActive())) {
	                columnIndex = processDependentRegistrationQuestionsRecursively(dependentQuestion, columnMapping, columnNames, headerRow, columnIndex);
	            }
	        }
	    }
	    return columnIndex;
	}

	private int processDependentRegistrationQuestionsRecursively(RegistrationDependentQuestionsResponse question, Map<String, Integer> columnMapping, List<String> columnNames, Row headerRow, int columnIndex) {
	    if (Boolean.TRUE.equals(question.getIsActive())) {
	        headerRow.createCell(columnIndex).setCellValue(question.getName());
	        columnMapping.put(question.getName(), columnIndex);
	        columnNames.add(question.getName());
	        columnIndex++;
	    }
	    if (question.getDependentQuestionsList() != null) {
	        for (RegistrationDependentQuestionsResponse subDependentQuestion : question.getDependentQuestionsList()) {
	            if (Boolean.TRUE.equals(subDependentQuestion.getIsActive())) {
	                columnIndex = processDependentRegistrationQuestionsRecursively(subDependentQuestion, columnMapping, columnNames, headerRow, columnIndex);
	            }
	        }
	    }
	    return columnIndex;
	}

	private int processServiceQuestionsRecursively(ServiceQuestionnaireResponse question, Map<String, Integer> columnMapping, List<String> columnNames, Row headerRow, int columnIndex) {
	    if (Boolean.TRUE.equals(question.getIsActive())) {
	        headerRow.createCell(columnIndex).setCellValue(question.getQuestion());
	        columnMapping.put(question.getQuestion(), columnIndex);
	        columnNames.add(question.getQuestion());
	        columnIndex++;
	    }
	    if (question.getDependentQuestionsList() != null) {
	        for (DependentQuestionsResponse dependentQuestion : question.getDependentQuestionsList()) {
	            if (Boolean.TRUE.equals(dependentQuestion.getIsActive())) {
	                columnIndex = processDependentServiceQuestionsRecursively(dependentQuestion, columnMapping, columnNames, headerRow, columnIndex);
	            }
	        }
	    }
	    return columnIndex;
	}

	private int processDependentServiceQuestionsRecursively(DependentQuestionsResponse question, Map<String, Integer> columnMapping, List<String> columnNames, Row headerRow, int columnIndex) {
	    if (Boolean.TRUE.equals(question.getIsActive())) {
	        headerRow.createCell(columnIndex).setCellValue(question.getQuestion());
	        columnMapping.put(question.getQuestion(), columnIndex);
	        columnNames.add(question.getQuestion());
	        columnIndex++;
	    }
	    if (question.getDependentQuestionsList() != null) {
	        for (DependentQuestionsResponse subDependentQuestion : question.getDependentQuestionsList()) {
	            if (Boolean.TRUE.equals(subDependentQuestion.getIsActive())) {
	                columnIndex = processDependentServiceQuestionsRecursively(subDependentQuestion, columnMapping, columnNames, headerRow, columnIndex);
	            }
	        }
	    }
	    return columnIndex;
	}

	private void populateServiceQuestionResponses(Row row, Map<String, Integer> columnMapping, GetServiceAnalysisByCommunityIdResponse serviceData, GetApplicantByFilterResponse regDetails,CellStyle dateCellStyle) {
		   if (regDetails != null && regDetails.getOnboardingDate() != null && columnMapping.containsKey("Onboarding Date")) {
		        Cell cell = row.createCell(columnMapping.get("Onboarding Date"));
		        cell.setCellStyle(dateCellStyle);
		        cell.setCellValue(regDetails.getOnboardingDate());
		    }

	    if (serviceData.getQuestionResponseAnalysis() != null) {
	        for (QuestionResponseAnalysis qr : serviceData.getQuestionResponseAnalysis()) {
	            if (qr.getQuestionName() != null && columnMapping.containsKey(qr.getQuestionName())) {
	                if (qr.getResponse() != null && !qr.getResponse().isEmpty()) {
	                    String response = String.join(", ", qr.getResponse());
	                    row.createCell(columnMapping.get(qr.getQuestionName())).setCellValue(response);
	                }
	            }
	            if (qr.getDependentQuestionResponse() != null) {
	                populateDependentServiceQuestionResponses(row, columnMapping, qr.getDependentQuestionResponse());
	            }
	        }
	    }
	}


	private void populateDependentServiceQuestionResponses(Row row, Map<String, Integer> columnMapping, List<QuestionResponseAnalysis> dependentResponses) {
	    for (QuestionResponseAnalysis qr : dependentResponses) {
	        if (qr.getQuestionName() != null && columnMapping.containsKey(qr.getQuestionName())) {
	            if (qr.getResponse() != null && !qr.getResponse().isEmpty()) {
	                String response = String.join(", ", qr.getResponse());
	                row.createCell(columnMapping.get(qr.getQuestionName())).setCellValue(response);
	            }
	        }
	        if (qr.getDependentQuestionResponse() != null) {
	            populateDependentServiceQuestionResponses(row, columnMapping, qr.getDependentQuestionResponse());
	        }
	    }
	}

	
	private CellStyle createDateCellStyle(SXSSFWorkbook workbook) {
	    CellStyle cellStyle = workbook.createCellStyle();
	    CreationHelper createHelper = workbook.getCreationHelper();
	    cellStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd-MMM-yy"));
	    return cellStyle;
	}


	@Scheduled(cron = "${cron : 0 22 11 * * * }")
	public void scheduledAMRExcelGeneration() {
	    try {
	        if (isScheduled) {
	            UserDTO userDTO = new UserDTO();
	            Boolean scheduledFlag = Boolean.TRUE;
	            String amrCommunityId = "6b35af9c8d47f9beebc5d0535dc09cd5"; 
	            Long amrLanguageId = 1L; 

	            logger.error("Service LineList Excel Started for communityId {}", amrCommunityId);
	            generateAMRServiceExcelScheduled(userDTO, scheduledFlag, amrCommunityId, amrLanguageId);
	            logger.error("Service LineList Ended for communityId {}", amrCommunityId);

	        }
	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	public void generateAMRServiceExcelScheduled(UserDTO userDTO, Boolean scheduledFlag, String communityId, Long languageId) {
	    GetApplicantByFilterRequest getApplicantByFilterRequest = new GetApplicantByFilterRequest();
	    getApplicantByFilterRequest.setCommunityId(communityId);
	    getApplicantByFilterRequest.setIsactive(Boolean.TRUE);
	    getApplicantByFilterRequest.setLanguageId(languageId);
	    
	    List<GetApplicantByFilterResponse> list = userServiceImpl.getApplicantByFilter(getApplicantByFilterRequest, userDTO);
	    
	    GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest getServiceAnalysisByCommunityIdWithGlobalFiltersRequest = new GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest();
	    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.setCommunityId(communityId);
	    getServiceAnalysisByCommunityIdWithGlobalFiltersRequest.setLanguageId(languageId);
	    
	    List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdResponseList = getServiceAnalysisByCommunityIdWithGlobalFilters(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest, userDTO,null,null);
	    
	    Map<Long, GetApplicantByFilterResponse> userApplication = new HashMap<>();
	    for (GetApplicantByFilterResponse response : list) {
	        userApplication.put(response.getUserId(), response);
	    }
	    
	    Long serviceId = null;
	    try {
	        String filePath = generateAMRServiceExcel(userApplication, getServiceAnalysisByCommunityIdResponseList, communityId, languageId, scheduledFlag, serviceId, null);
	        logger.error("AMR Service Analytics Excel Generated for: {}-{}", communityId, languageId);
	    } catch (Exception e) {
	        logger.error(e);
	        logger.error("AMR Service Analytics Excel Not Generated for: {}-{}", communityId, languageId);
	    }
	}
	
	
	@Override
	public List<Map> getQuestionResponses(AddCaseForServiceRequest getDependentQuestionResponse) {
        // Build Match criteria for first stage
        MatchOperation matchCommunity = Aggregation.match(
            Criteria.where("communityId").is(getDependentQuestionResponse.getCommunityId())
                .and("serviceId").is(getDependentQuestionResponse.getServiceId()).and("isActive").is(true)
        );
        

        // Unwind questionResponse array
        UnwindOperation unwindQuestionResponse = Aggregation.unwind("$questionResponse");

        // Match specific question by ID
        MatchOperation matchQuestion = Aggregation.match(
            Criteria.where("questionResponse._id").is(getDependentQuestionResponse.getId())
        );

        // Unwind dependentQuestionResponse array
        UnwindOperation unwindDependentQuestion = Aggregation.unwind(
            "$questionResponse.dependentQuestionResponse"
        );

        // Unwind questionResponse.response.value array
        UnwindOperation unwindResponseValue = Aggregation.unwind(
            "$questionResponse.response.value"
        );

        // Unwind dependentQuestionResponse.response.value array
        UnwindOperation unwindDependentResponseValue = Aggregation.unwind(
            "$questionResponse.dependentQuestionResponse.response.value"
        );

        // Group by questionResponse.response.value
        GroupOperation groupOperation = Aggregation.group("$questionResponse.response.value")
            .addToSet("$questionResponse.dependentQuestionResponse.response.value")
            .as("dependentSelectedResponses");

        // Build the aggregation pipeline
        Aggregation aggregation = Aggregation.newAggregation(
            matchCommunity,
            unwindQuestionResponse,
            matchQuestion,
            unwindDependentQuestion,
            unwindResponseValue,
            unwindDependentResponseValue,
            groupOperation
        );

        // Execute aggregation
        AggregationResults<Map> results = mongoTemplate.aggregate(
            aggregation,
            "caseset_service",
            Map.class
        );

        return results.getMappedResults();
    }
	
}

