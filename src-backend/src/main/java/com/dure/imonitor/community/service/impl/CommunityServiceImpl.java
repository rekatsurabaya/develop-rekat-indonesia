package com.dure.imonitor.community.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.SecureRandom;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;

import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.bson.Document;
import org.joda.time.DateTime;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.FacetOperation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.cases.model.AnalyticCaseSetService;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetProjection;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.CommunityCaseCategory;
import com.dure.imonitor.cases.model.CommunityCaseSupport;
import com.dure.imonitor.cases.model.IndicatorQuestionLinking;
import com.dure.imonitor.cases.model.MasterIndicatorMapping;
import com.dure.imonitor.cases.pojo.CaseSetServiceCaseStatus;
import com.dure.imonitor.cases.pojo.CaseSetStatsForService;
import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;
import com.dure.imonitor.cases.pojo.IndicatorQuestions;
import com.dure.imonitor.cases.repos.AnalyticCaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cases.request.GetFilterByLocationForCommunityRequest;
import com.dure.imonitor.cases.request.GetGraphStatsCountUserWiseRequest;
import com.dure.imonitor.cases.request.GetSurveyDashboardUsingCommunityIdRequest;
import com.dure.imonitor.cases.response.GetCaseListForMapResponse;
import com.dure.imonitor.cases.response.GetDashboardStatsForServiceResponse;
import com.dure.imonitor.cases.response.GetGraphStatsCountUserWiseResponse;
import com.dure.imonitor.cases.response.GetServiceInfoForDashboardUsingCommunityIdResponse;
import com.dure.imonitor.cases.response.ServiceExcelGenerationResponse;
import com.dure.imonitor.cases.service.impl.CaseSetServiceImpl;
import com.dure.imonitor.cms.model.CommunityContentList;
import com.dure.imonitor.cms.model.ContentData;
import com.dure.imonitor.cms.pojo.ChildContent;
import com.dure.imonitor.cms.pojo.Content;
import com.dure.imonitor.cms.pojo.ContentType;
import com.dure.imonitor.cms.repos.CommunityContentListRepository;
import com.dure.imonitor.cms.repos.ContentDataRepository;
import com.dure.imonitor.cms.request.CopyContentRequest;
import com.dure.imonitor.cms.service.CMSService;
import com.dure.imonitor.community.controller.KioskLoginRequest;
import com.dure.imonitor.community.controller.request.AssistedModelLoginRequest;
import com.dure.imonitor.community.dto.AddServerConfigurationRequest;
import com.dure.imonitor.community.dto.CacheDTO;
import com.dure.imonitor.community.dto.CommunityBrandingDTO;
import com.dure.imonitor.community.dto.CommunityCategoryLinkingDTO;
import com.dure.imonitor.community.dto.CommunityConfigurationDTO;
import com.dure.imonitor.community.dto.CommunitySocialApiDTO;
import com.dure.imonitor.community.dto.CommunitySupportLinkingDTO;
import com.dure.imonitor.community.dto.CommunityTemplateLinkingDTO;
import com.dure.imonitor.community.dto.GeoLocation;
import com.dure.imonitor.community.dto.IndicatorCounters;
import com.dure.imonitor.community.dto.TranslationsDTO;
import com.dure.imonitor.community.model.AutomatedRemainder;
import com.dure.imonitor.community.model.CloneHistory;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityBranding;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.model.CommunityCategoryLinking;
import com.dure.imonitor.community.model.CommunityChannelLinking;
import com.dure.imonitor.community.model.CommunityConfiguration;
import com.dure.imonitor.community.model.CommunityPaymentGatewayLinking;
import com.dure.imonitor.community.model.CommunityProgramWise;
import com.dure.imonitor.community.model.CommunityProvince;
import com.dure.imonitor.community.model.CommunityRegion;
import com.dure.imonitor.community.model.CommunitySectionLinking;
import com.dure.imonitor.community.model.CommunitySocialApi;
import com.dure.imonitor.community.model.CommunitySupportLinking;
import com.dure.imonitor.community.model.CommunityTemplateLinking;
import com.dure.imonitor.community.model.HybridLocationComponent;
import com.dure.imonitor.community.model.JiraConfiguration;
import com.dure.imonitor.community.model.LayoutDetails;
import com.dure.imonitor.community.model.MandE;
import com.dure.imonitor.community.model.MasterDataSet;
import com.dure.imonitor.community.model.MasterLanguage;
import com.dure.imonitor.community.model.Program;
import com.dure.imonitor.community.model.ServerConfiguration;
import com.dure.imonitor.community.model.StaticCount;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.model.UserLoggedActivity;
import com.dure.imonitor.community.pojo.AvatarDataForCloning;
import com.dure.imonitor.community.pojo.CasesCounts;
import com.dure.imonitor.community.pojo.ChannelDetails;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.pojo.CommunityProgram;
import com.dure.imonitor.community.pojo.DateFilter;
import com.dure.imonitor.community.pojo.ForumGroupDataForCloning;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.pojo.NearMeDataForCloning;
import com.dure.imonitor.community.pojo.Page;
import com.dure.imonitor.community.pojo.Province;
import com.dure.imonitor.community.pojo.Region;
import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.community.pojo.ServiceDataForCloning;
import com.dure.imonitor.community.pojo.ServiceFilters;
import com.dure.imonitor.community.pojo.SurveyDataForCloning;
import com.dure.imonitor.community.pojo.SurveyFilters;
import com.dure.imonitor.community.repos.AutomatedRemainderRepository;
import com.dure.imonitor.community.repos.CloneHistoryRepository;
import com.dure.imonitor.community.repos.CommunityBrandingRepository;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.CommunityCategoryRepository;
import com.dure.imonitor.community.repos.CommunityChannelLinkingRepository;
import com.dure.imonitor.community.repos.CommunityConfigurationRepository;
import com.dure.imonitor.community.repos.CommunityPaymentGatewayLinkingRepository;
import com.dure.imonitor.community.repos.CommunityProgramWiseRepository;
import com.dure.imonitor.community.repos.CommunityProvinceRepository;
import com.dure.imonitor.community.repos.CommunityRegionRepository;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.repos.CommunitySectionLinkingRepository;
import com.dure.imonitor.community.repos.CommunitySocialApiRepository;
import com.dure.imonitor.community.repos.CommunitySupportRepository;
import com.dure.imonitor.community.repos.CommunityTemplateLinkingRepository;
import com.dure.imonitor.community.repos.HybridLocationComponentRepository;
import com.dure.imonitor.community.repos.JiraConfigurationRepository;
import com.dure.imonitor.community.repos.LayoutDetailsRepository;
import com.dure.imonitor.community.repos.MandERepository;
import com.dure.imonitor.community.repos.MasterDataSetRepository;
import com.dure.imonitor.community.repos.MasterLanguageRepository;
import com.dure.imonitor.community.repos.ProgramRepository;
import com.dure.imonitor.community.repos.ServerConfigurationRepo;
import com.dure.imonitor.community.repos.TranslationsRepository;
import com.dure.imonitor.community.request.AddAutomatedRemainderWithQuestionnaireRequest;
import com.dure.imonitor.community.request.AddChannelsForCommunityIdRequest;
import com.dure.imonitor.community.request.AddCommunityProgramWiseRequest;
import com.dure.imonitor.community.request.AddCommunityProvinceRequest;
import com.dure.imonitor.community.request.AddCommunityRegionRequest;
import com.dure.imonitor.community.request.AddCommunitySectionLinkingRequest;
import com.dure.imonitor.community.request.AddConfigurationRequest;
import com.dure.imonitor.community.request.AddHybridLocationComponentRequest;
import com.dure.imonitor.community.request.AddLayoutDetailsRequest;
import com.dure.imonitor.community.request.AddProgramDataRequest;
import com.dure.imonitor.community.request.BroadcastNotificationsviaSocialMediaChannelsRequest;
import com.dure.imonitor.community.request.CloneCommunityDataRequest;
import com.dure.imonitor.community.request.CloningDataListByCommunityIdRequest;
import com.dure.imonitor.community.request.CommunityBrandingRequest;
import com.dure.imonitor.community.request.CommunityBrandingUpdateRequest;
import com.dure.imonitor.community.request.CommunityDetailsRequest;
import com.dure.imonitor.community.request.CommunityLatLongRequest;
import com.dure.imonitor.community.request.CommunityListForCloningRequest;
import com.dure.imonitor.community.request.CommunityRegistrationRequest;
import com.dure.imonitor.community.request.CommunityTemplateRequest;
import com.dure.imonitor.community.request.CommunityUpdateRequest;
import com.dure.imonitor.community.request.DefineViewTypeForContentListRequest;
import com.dure.imonitor.community.request.GetAssistedModelFlagRequest;
import com.dure.imonitor.community.request.GetAutomatedRemainderWithQuestionnaireRequest;
import com.dure.imonitor.community.request.GetChannelListByCommunityIdRequest;
import com.dure.imonitor.community.request.GetCommunityCategoryListRequest;
import com.dure.imonitor.community.request.GetCommunityChannelConfigurationRequest;
import com.dure.imonitor.community.request.GetCommunityEvidenceCaptureFlagsRequest;
import com.dure.imonitor.community.request.GetCommunityPaymentGatewayConfigurationRequest;
import com.dure.imonitor.community.request.GetCommunityProgramWiseAndLanguageRequest;
import com.dure.imonitor.community.request.GetCommunityProgramWiseRequest;
import com.dure.imonitor.community.request.GetCommunityProvinceRequest;
import com.dure.imonitor.community.request.GetCommunityRegionRequest;
import com.dure.imonitor.community.request.GetCommunitySectionLinkingRequest;
import com.dure.imonitor.community.request.GetCommunitySupportListRequest;
import com.dure.imonitor.community.request.GetCommunityWiseLanguagesRequest;
import com.dure.imonitor.community.request.GetConfigurationRequest;
import com.dure.imonitor.community.request.GetDashboardConfigurationByCommunityIdRequest;
import com.dure.imonitor.community.request.GetDemographicProfileContentRequest;
import com.dure.imonitor.community.request.GetDistrictWiseIndicatorRequest;
import com.dure.imonitor.community.request.GetFacilityWiseCounterRequest;
import com.dure.imonitor.community.request.GetGlobalFiltersForAllLanguagesRequest;
import com.dure.imonitor.community.request.GetGlobalFiltersForCommunityRequest;
import com.dure.imonitor.community.request.GetHybridLocationComponentRequest;
import com.dure.imonitor.community.request.GetIndicatorCountQuestionWiseRequest;
import com.dure.imonitor.community.request.GetJiraFeeedbackForCommunityRequest;
import com.dure.imonitor.community.request.GetLoggedOutFlagRequest;
import com.dure.imonitor.community.request.GetMandERequest;
import com.dure.imonitor.community.request.GetOperationalOverviewContentRequest;
import com.dure.imonitor.community.request.GetOperationalOverviewContentWithGlobalFiltersRequest;
import com.dure.imonitor.community.request.GetOverviewContentWithGlobalFiltersRequest;
import com.dure.imonitor.community.request.GetPDFDataByCommunityIdRequest;
import com.dure.imonitor.community.request.GetProgramDataByIdRequest;
import com.dure.imonitor.community.request.GetResponderNotificationFlagRequest;
import com.dure.imonitor.community.request.GetServiceMetaDataRequest;
import com.dure.imonitor.community.request.GetServiceMetaDataResponse;
import com.dure.imonitor.community.request.GetSurveyMetaDataRequest;
import com.dure.imonitor.community.request.GetTemplatesByCommunityIdRequest;
import com.dure.imonitor.community.request.GetTranslationsByCommunityIdForRegisteredLanguagesRequest;
import com.dure.imonitor.community.request.GetTranslationsByCommunityIdRequest;
import com.dure.imonitor.community.request.GetUserReportingThresholdRequest;
import com.dure.imonitor.community.request.IdentifyUserTypeRequest;
import com.dure.imonitor.community.request.LoginRequest;
import com.dure.imonitor.community.request.PublishCommunityRequest;
import com.dure.imonitor.community.request.RaiseJiraIssueForCommunityRequest;
import com.dure.imonitor.community.request.SaveCommunityCategoryRequest;
import com.dure.imonitor.community.request.SaveCommunityChannelConfigurationRequest;
import com.dure.imonitor.community.request.SaveCommunityPaymentGatewayConfigurationRequest;
import com.dure.imonitor.community.request.SaveCommunitySupportRequest;
import com.dure.imonitor.community.request.SaveCommunityTemplateRequest;
import com.dure.imonitor.community.request.SetCommunityEvidenceCaptureFlagsRequest;
import com.dure.imonitor.community.request.SetCommunityForCloningRequest;
import com.dure.imonitor.community.request.SetJiraFeeedbackAttachmnetForCommunityRequest;
import com.dure.imonitor.community.request.SetJiraFeeedbackForCommunityRequest;
import com.dure.imonitor.community.request.UpdateAutomatedRemainderWithQuestionnaireRequest;
import com.dure.imonitor.community.request.UpdateCommunitySectionLinkingRequest;
import com.dure.imonitor.community.request.UpdateLayoutDetailsRequest;
import com.dure.imonitor.community.request.UpdateLoginPinResetTimeRequest;
import com.dure.imonitor.community.request.UpdateProgramDataRequest;
import com.dure.imonitor.community.request.UpdateResponderNotificationsRequest;
import com.dure.imonitor.community.request.VerifyEmailPasswordRequest;
import com.dure.imonitor.community.request.VerifyTokenRequest;
import com.dure.imonitor.community.response.AAAQIndicatorWiseResponse;
import com.dure.imonitor.community.response.AppversionResponse;
import com.dure.imonitor.community.response.CloningDataListByCommunityIdResponse;
import com.dure.imonitor.community.response.CommunityDetailsResponse;
import com.dure.imonitor.community.response.CommunityLatLongResponse;
import com.dure.imonitor.community.response.CommunityListResponse;
import com.dure.imonitor.community.response.CommunityRegistrationResponse;
import com.dure.imonitor.community.response.CommunityUpdateResponse;
import com.dure.imonitor.community.response.GenerateTokenResponse;
import com.dure.imonitor.community.response.GetChannelListByCommunityIdResponse;
import com.dure.imonitor.community.response.GetCommunityChannelConfigurationResponse;
import com.dure.imonitor.community.response.GetCommunityDetailsResponse;
import com.dure.imonitor.community.response.GetCommunityEvidenceCaptureFlagsResponse;
import com.dure.imonitor.community.response.GetCommunityListResponse;
import com.dure.imonitor.community.response.GetCommunityPaymentGatewayConfigurationResponse;
import com.dure.imonitor.community.response.GetDashboardConfigurationByCommunityIdResponse;
import com.dure.imonitor.community.response.GetDemographicProfileContentResponse;
import com.dure.imonitor.community.response.GetFacilityWiseCounterResponse;
import com.dure.imonitor.community.response.GetGlobalFiltersForCommunityResponse;
import com.dure.imonitor.community.response.GetHybridLocationComponentResponse;
import com.dure.imonitor.community.response.GetIndicatorWiseDemographicsByCommunityIdResponse;
import com.dure.imonitor.community.response.GetMasterLanguageListResponse;
import com.dure.imonitor.community.response.GetOperationalOverviewContentResponse;
import com.dure.imonitor.community.response.GetPDFDataByCommunityIdResponse;
import com.dure.imonitor.community.response.GetProgramDataByIdResponse;
import com.dure.imonitor.community.response.GetSurveyMetaDataResponse;
import com.dure.imonitor.community.response.GetTranslationsByCommunityIdForRegisteredLanguagesResponse;
import com.dure.imonitor.community.response.GetTranslationsByCommunityIdResponse;
import com.dure.imonitor.community.response.IdentifyUserTypeResponse;
import com.dure.imonitor.community.response.LoginResponse;
import com.dure.imonitor.community.response.OverviewResponseWithGlobalFilters;
import com.dure.imonitor.community.response.VerifyEmailPasswordResponse;
import com.dure.imonitor.community.service.CommunityService;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.constants.MongoDBUtils;
import com.dure.imonitor.core.dto.MailUtilityDTO;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.JiraIssueCreate;
import com.dure.imonitor.core.utils.MD5Utils;
import com.dure.imonitor.core.utils.NotificationsViaSocialChannelsUtility;
import com.dure.imonitor.core.utils.ResponseUtils;
import com.dure.imonitor.core.utils.SendGridMailUtility;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.dynamicdashboard.response.CaseStatusSpecificCount;
import com.dure.imonitor.dynamicdashboard.response.ChannelSpecificCountForService;
import com.dure.imonitor.dynamicdashboard.response.GetServiceCountAnanlysisResponse;
import com.dure.imonitor.dynamicdashboard.response.GetSurveyCountAnanlysisResponse;
import com.dure.imonitor.dynamicdashboard.response.ServiceSpecificCount;
import com.dure.imonitor.dynamicdashboard.response.SurveySpecificCount;
import com.dure.imonitor.getconnected.model.ForumChat;
import com.dure.imonitor.getconnected.model.MasterAvatar;
import com.dure.imonitor.getconnected.repos.ForumChatRepository;
import com.dure.imonitor.getconnected.repos.MasterAvatarRepository;
import com.dure.imonitor.getconnected.request.CloneAvatarDataUsingCommunityIdRequest;
import com.dure.imonitor.getconnected.request.CloneForumGroupDataUsingCommunityIdRequest;
import com.dure.imonitor.getconnected.service.GetConnectedService;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.MasterSurvey;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.model.SurveySection;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.repos.MasterSurveyRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveySectionRepository;
import com.dure.imonitor.getinvolved.request.CloneRegistrationQuestionRequest;
import com.dure.imonitor.getinvolved.request.CloneServiceToOtherCommunityRequest;
import com.dure.imonitor.getinvolved.request.CloneSurveyToOtherCommunityRequest;
import com.dure.imonitor.getinvolved.request.GetQuestionsByServiceRequest;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.request.GetServiceByCommunityIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyByCommunityIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveySectionQuestionsBySectionIdRequest;
import com.dure.imonitor.getinvolved.response.GetQuestionsByServiceResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsAppResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.GetServiceByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveySectionQuestionsBySectionIdResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionAppResponse;
import com.dure.imonitor.getinvolved.service.GetInvolvedService;
import com.dure.imonitor.getinvolved.service.RegistrationService;
import com.dure.imonitor.getinvolved.service.SurveyService;
import com.dure.imonitor.getinvolved.service.impl.RegistrationServiceImpl;
import com.dure.imonitor.master.model.MasterCaseStatus;
import com.dure.imonitor.master.model.MasterChannelType;
import com.dure.imonitor.master.model.MasterContentType;
import com.dure.imonitor.master.model.MasterCountryCommunitywise;
import com.dure.imonitor.master.model.MasterDistrictCommunitywise;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.master.repos.MasterCaseStatusRepository;
import com.dure.imonitor.master.repos.MasterChannelTypeRepository;
import com.dure.imonitor.master.repos.MasterContentTypeRepository;
import com.dure.imonitor.master.repos.MasterCountryCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterCountryRepository;
import com.dure.imonitor.master.repos.MasterDistrictCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterProvinceCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterTemplateRepository;
import com.dure.imonitor.nearme.model.Nearme;
import com.dure.imonitor.nearme.repos.NearmeRepository;
import com.dure.imonitor.nearme.request.CloneNearmeDataUsingCommunityId;
import com.dure.imonitor.nearme.request.GetNearmeByCommunityIdRequest;
import com.dure.imonitor.nearme.response.CaseRaisedUserDetails;
import com.dure.imonitor.nearme.response.GetNearmeByCommunityIdResponse;
import com.dure.imonitor.nearme.response.GetUserLocationByServiceQuestionIdResponse;
import com.dure.imonitor.nearme.service.NearMeService;
import com.dure.imonitor.nearme.service.impl.NearMeServiceImpl;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.GeneratePin;
import com.dure.imonitor.user.model.MasterCommunityComponent;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserIndicatorQuestionLinking;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.model.UserRoleProjection;
import com.dure.imonitor.user.pojo.ComponentVariables;
import com.dure.imonitor.user.pojo.ForumApprovalDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.MasterRoleType;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfoAnalysis;
import com.dure.imonitor.user.pojo.UserIndicatorQuestionMapping;
import com.dure.imonitor.user.pojo.UserIndicatorQuestions;
import com.dure.imonitor.user.pojo.UserRegQuestionOptionData;
import com.dure.imonitor.user.repos.CommunityComponentRepository;
import com.dure.imonitor.user.repos.GeneratePinRepository;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.repos.RoleSpecificContentRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.request.GetUserCountForDashboardRequest;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;
import com.dure.imonitor.user.response.ChannelSpecificCount;
import com.dure.imonitor.user.response.OverviewResponse;
import com.dure.imonitor.user.service.impl.RoleAuthorityServiceImpl;
import com.dure.imonitor.user.service.impl.UserServiceImpl;
import com.dure.imonitor.user.service.impl.UserServiecImplHelper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.mongodb.client.result.UpdateResult;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
@Transactional
public class CommunityServiceImpl implements CommunityService {

	private static final Logger logger = LogManager.getLogger(CommunityServiceImpl.class);
	@Autowired
	private AnalyticCaseSetServiceRepository analyticCaseSetServiceRepository;
	@Autowired
	private UserRegistrationInfoRepository userRegistrationInfoRepository;
	@Autowired
	MasterCaseStatusRepository masterCaseStatusRepository;
	@Autowired
	private RegistrationService registrationService;
	@Autowired
	private ModelMapper modelMapper;
	@Autowired
	private CaseSetSurveyRepository caseSetSurveyRepository;
	@Autowired
	private MasterLanguageRepository masterLanguageRepository;
	@Autowired
	CaseSetServiceRepository caseSetServiceRepository;
	@Autowired
	private TranslationsRepository translationsRepository;
	@Lazy
	@Autowired
	private PDFAsyncServiceImpl asyncServiceImpl;

	@Autowired
	private CommunityRepository communityRepository;

	@Autowired
	private CommunitySocialApiRepository communitySocialApiRepository;

	@Autowired
	private MasterDataSetRepository masterDataSetRepository;

	@Autowired
	private MasterCommunityRoleRepository masterCommunityRoleRepository;

	@Autowired
	private UserRepository userRepository;
	@Autowired
	private GeneratePinRepository pinRepository;

	@Autowired
	private SendGridMailUtility sendgridMailUtility;

	@Autowired
	CommunityComponentRepository componentRepository;

	@Autowired
	ContentDataRepository contentDataRepository;

	@Autowired
	private ProgramRepository programRepository;

	@Autowired
	private ServerConfigurationRepo serverConfigurationRepo;

	@Autowired
	private CommunityBrandingRepository communityBrandingRepository;

	@Autowired
	private MasterContentTypeRepository masterContentTypeRepository;

	@Autowired
	private CommunityTemplateLinkingRepository communityTemplateLinkingRepository;

	@Autowired
	private MasterTemplateRepository masterTemplateRepository;

	@Autowired
	private GetConnectedService getConnectedService;

	@Autowired
	CMSService cmsService;

	@Autowired
	private GetInvolvedService getInvolvedService;

	@Autowired
	private SurveyService surveyService;

	@Autowired
	private NearMeService nearmeService;

	@Autowired
	private CloneHistoryRepository cloneHistoryRepository;

	@Autowired
	private MasterServiceRepository masterServiceRepository;

	@Autowired
	private MasterSurveyRepository masterSurveyRepository;

	@Autowired
	private MasterAvatarRepository masterAvatarRepository;

	@Autowired
	private ForumChatRepository forumChatRepository;

	@Autowired
	private CommunityChannelLinkingRepository communityChannelLinkingRepository;

	@Autowired
	private CommunityPaymentGatewayLinkingRepository communityPaymentGatewayLinkingRepository;

	@Autowired
	private MasterChannelTypeRepository masterChannelTypeRepository;

	@Autowired
	private CommunityContentListRepository communityContentListRepository;

	@Autowired
	private RegistrationServiceImpl registrationServiceImpl;

	@Autowired
	private CommunitySupportRepository communitySupportRepository;

	@Autowired
	private CommunityCategoryRepository communityCategoryRepository;

	@Autowired
	private CommunityConfigurationRepository communityConfigurationRepository;

	@Autowired
	private CommunitySectionLinkingRepository communitySectionLinkingRepository;
	
	@Autowired
	private NotificationsViaSocialChannelsUtility notificationsViaSocialChannelsUtility;
	
	@Autowired
	private CommunityRegionRepository communityRegionRepository;
	
	@Autowired
	private LayoutDetailsRepository layoutDetailsRepository;
	
	@Autowired
	private CommunityProgramWiseRepository communityProgramWiseRepository;
	
	@Autowired
	private CommunityProvinceRepository communityProvinceRepository;
	
	@Autowired
	private SurveySectionRepository surveySectionRepository;
	
	@Autowired
	private CaseSetServiceImpl caseSetServiceImpl;
	
	@Autowired
	private JiraIssueCreate jiraIssueCreate;
	
	@Autowired
	private UserServiceImpl userServiceImpl;
	
	@Autowired
	private JiraConfigurationRepository jiraConfigurationRepository;
	
	@Autowired
	private RegistrationDependentQuestionsRepository registrationDependentQuestionsRepository;
	
	@Autowired
	private RoleAuthorityServiceImpl roleAuthorityServiceImpl;
	
	@Autowired
	MongoTemplate mongoTemplate;
	
	@Autowired
	CacheManager cacheManager;
	
	@Autowired
	private RoleSpecificContentRepository roleSpecificContentRepository;
	
	@Value("${email.register.subject:null}")
	private String registrationSubject;

	@Value("${email.register.from:null}")
	private String mailFrom;

	@Value("${email.register.footer:null}")
	private String mailFooter;

	@Value("${email.register.body:null}")
	private String mailBody;
	
	@Value("${email.twofactorauthentication.subject:null}")
	private String pinMailSubject;
	
	@Value("${email.twofactorauthentication.body:null}")
	private String pinMailBody;
	
	@Value("${dure.report.translations.excel.path:null}")
    String fileUploadPath;

	
	@Autowired
	private MasterCountryCommunitywiseRepository masterCountryCommunitywiseRepository;
	
	@Autowired
	private MasterProvinceCommunitywiseRepository masterProvinceCommunitywiseRepository;
	
	@Autowired
	private MasterDistrictCommunitywiseRepository masterDistrictCommunitywiseRepository;

	@Autowired
	NearmeRepository nearmeRepository;
	
	@Autowired
	AutomatedRemainderRepository automatedRemainderRepository;
	
	@Autowired
	NearMeServiceImpl nearMeServiceImpl;
	
	@Autowired
	CommunityCacheDataRepository communityCacheDataRepository;
	
	@Autowired
	private RedisKeyUtils redisKeyUtils;

	@Autowired
	private MongoDBUtils mongoDBUtils;

	@Autowired
	private HybridLocationComponentRepository hybridLocationComponentRepository;
	
	@Autowired
	MandERepository mandERepository;
	
	@Value("${dure.isScheduled:true}")
	private boolean isScheduled;

	@Value("${spring.data.mongodb.authentication-database}")
	String dbIdentifier;

	@Value("${server.name}")
	String serverName;
	
	@Autowired
	private MasterCountryRepository masterCountryRepository;
	
	@Autowired
	CommunityServiceHelper communityServiceHelper;
	
	@Autowired
	private UserServiecImplHelper userServiceImplHelper;

	@Override
	public List<GetMasterLanguageListResponse> getMasterLangugageList(UserDTO userDTO) {

		
		logger.info("CommunityServiceImpl - Inside getMasterLangugageList method");
		try {

			List<MasterLanguage> langList = masterLanguageRepository.findAll();

			if (Objects.nonNull(langList) && langList.size() > 0)
				return ResponseUtils.getMasterLanguageList(
						langList.stream().map(MasterLanguage::getLanguageDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.LIST_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetTranslationsByCommunityIdResponse getTranslationsByCommunityId(
			GetTranslationsByCommunityIdRequest getTranslationsByCommunityId, UserDTO userDTO) {

			logger.info("CommunityServiceImpl - Inside getTranslationsByCommunityId method");
			try {
				communityServiceHelper.validateRequest(getTranslationsByCommunityId);

				Community community = communityRepository
						.findByIsactiveTrueAndId(getTranslationsByCommunityId.getCommunityId());
				communityServiceHelper.validateCommunity(community);

				String jsonString = communityServiceHelper.prepareJsonString(getTranslationsByCommunityId);
				String redisKey = RedisKeyUtils.createRedisKey(RedisKeyUtils.TRANSLATIONS_KEY, getTranslationsByCommunityId)
						.concat(serverName);

				GetTranslationsByCommunityIdResponse response = communityServiceHelper.getCachedResponse(community, jsonString, redisKey);
				if (response != null) {
					return response;
				}

				Translations translation = translationsRepository.findByCommunityIdAndLanguageIdAndLabelType(
						getTranslationsByCommunityId.getCommunityId(),
						Integer.parseInt(getTranslationsByCommunityId.getLanguageId().toString()),
						getTranslationsByCommunityId.getLabelType());

				response = communityServiceHelper.processTranslation(community, jsonString, redisKey, translation);
				if (response != null) {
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
	public TranslationsDTO addTranslationsByCommunityId(TranslationsDTO translationsDTO, UserDTO userDTO) {
	    logger.info("CommunityServiceImpl - Inside addTranslationsByCommunityId method");

	    try {
	        // Validate input
	        if (translationsDTO.getLanguages() == null || translationsDTO.getLanguages().isEmpty() || translationsDTO.getCommunityId() == null) {
	            throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	        }

	        Translations translation = null;

	        for (int i = 0; i < translationsDTO.getLanguages().size(); i++) {
	            JSONObject language = translationsDTO.getLanguages().getJSONObject(i);
	            int languageId = Integer.parseInt(language.get("id").toString());
	            String labelKey = language.get("label").toString();
	            String labelValue = language.get("labelvalue").toString();

	            if (translationsRepository.existsByLanguageIdAndCommunityIdAndLabelType(languageId, translationsDTO.getCommunityId(), translationsDTO.getLabelType())) {
	                // Existing translation
	                translation = translationsRepository.findByCommunityIdAndLanguageIdAndLabelType(
	                        translationsDTO.getCommunityId(),
	                        languageId,
	                        translationsDTO.getLabelType()
	                );

	                Map<String, String> labels = translation.getLabel();
	                if (labels.containsKey(labelKey)) {
	                    // Update existing label
	                    labels.replace(labelKey, labelValue);
	                } else {
	                    // Add new label
	                    labels.put(labelKey, labelValue);
	                }
	            } else {
	                // New translation
	                Map<String, String> labels = new HashMap<>();
	                labels.put(labelKey, labelValue);
	                translation = new Translations(
	                        SequenceGenerator.generateSequence(Translations.SEQUENCE_NAME),
	                        translationsDTO.getCommunityId(),
	                        translationsDTO.getDomain(),
	                        translationsDTO.getPage(),
	                        translationsDTO.getDescription(),
	                        translationsDTO.getPageComponent(),
	                        translationsDTO.getSubComponent(),
	                        translationsDTO.getLabelType(),
	                        labels,
	                        languageId,
	                        language.get("locale").toString()
	                );
	            }

	            // Save translation and clear cache
	            redisKeyUtils.delete(RedisKeyUtils.TRANSLATIONS_KEY, translationsDTO.getCommunityId());
	            translation = translationsRepository.save(translation);
	        }

	        redisKeyUtils.deleteDataFromCache(translationsDTO.getCommunityId(), RedisKeyUtils.TRANSLATIONS_KEY, RedisKeyUtils.TRANSLATIONS_KEY);
	        return modelMapper.map(translation, TranslationsDTO.class);

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}


	@Override
	public CommunityRegistrationResponse registerCommunity(CommunityRegistrationRequest communityRegistrationRequest,
			UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside registerCommunity method");

		try {
			// TODO : transaction management
			if(communityRegistrationRequest.getEmail() != null) {
			
			boolean emailValidation = emailValidation(communityRegistrationRequest.getEmail());
			
			if(emailValidation) {
				if (userRepository.existsByUserName(communityRegistrationRequest.getEmail())
						|| communityRepository.existsById(MD5Utils.md5Hex(communityRegistrationRequest.getEmail())))
					throw new NotFoundException(ErrorMessages.EMAIL_EXISTS);

				CommunityLanguageLinking communityLanguageLinking = new CommunityLanguageLinking();

				List<CommunityLanguageLinking> languageList = new ArrayList<CommunityLanguageLinking>();
				languageList.add(communityLanguageLinking);
				Community community = new Community(MD5Utils.md5Hex(communityRegistrationRequest.getEmail()),
						communityRegistrationRequest.getName(), communityRegistrationRequest.getEmail(),
						communityRegistrationRequest.getRegistrationMode(),
						communityRegistrationRequest.getDegfaultMapView(),
						communityRegistrationRequest.getCommunityVersion(), languageList);
				        community.setIsactive(true);

				community = save(community);
				Query query = new Query(Criteria.where("communityId").is(community.getId())).addCriteria(Criteria.where("isActive").is(true));
				IndicatorQuestionLinking indicatorQuestionLinking = mongoTemplate.findOne(query,IndicatorQuestionLinking.class);
				if(indicatorQuestionLinking==null)
				{
					List<IndicatorQuestionMapping> indicatorQuestionMapping = new ArrayList<>();
					IndicatorQuestionLinking questionMapping = new IndicatorQuestionLinking();
					questionMapping.setId(SequenceGenerator.generateSequence(IndicatorQuestionLinking.SEQUENCE_NAME));
					questionMapping.setCommunityId(community.getId());
					questionMapping.setIndicatorQuestionMapping(indicatorQuestionMapping);
					questionMapping.setCreatedBy("Admin");
					questionMapping.setCreatedDate(new Date());
					questionMapping.setLastModifiedDate(new Date());
					mongoTemplate.save(questionMapping);

				}
				// create social API
				defaultSocialAPIRegistration(community.getId());

				// create translations label
				defaultTranslationRegistration(community.getId());

				// TODO : community static data need to rebuild

				defaultCommunityInfomation(community.getId());

				// create role
				defaultRoleRegistration(community.getId());

				// default master component addition
				defaultMasterComponentCreation(community.getId());

				// template linking
				defaultTemplateLinking(communityRegistrationRequest);

				defaultContentList(community.getId());

				// avtaar addition
				defaultAvtaarList(community.getId());

				// user registering
				String password = CommonUtils.generateRandomPassword(10);

				MasterCommunityRole masterCommunityRole = masterCommunityRoleRepository.findByCommunityIdAndMasterRoleType(
						MD5Utils.md5Hex(communityRegistrationRequest.getEmail()), new MasterRoleType());
				User user = new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME),
						communityRegistrationRequest.getEmail(), MD5Utils.md5Hex(communityRegistrationRequest.getEmail()),
						masterCommunityRole.getId(), masterCommunityRole.getMasterRoleType().getRoleType(),
						MD5Utils.md5Hex(password), new LinkedList<String>(Arrays.asList(MD5Utils.md5Hex(password))));

				user = userServiceImpl.save(user);

				// Sending an email for password

				String body = mailBody.replace("{0}", communityRegistrationRequest.getEmail()).replace("{1}", password)
						+ mailFooter;
				MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(mailFrom, communityRegistrationRequest.getEmail(), null,
						registrationSubject, body);

				sendgridMailUtility.sendEmail(mailUtilityDTO);

				return new CommunityRegistrationResponse(MD5Utils.md5Hex(communityRegistrationRequest.getEmail()),
						communityRegistrationRequest.getName(), user.getUserName(), masterCommunityRole.getMasterRoleType(),
						masterCommunityRole.getId(), masterCommunityRole.getRoleName(),
						masterCommunityRole.getComponentList());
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


	private void defaultAvtaarList(String communityId) {

		logger.info("CommunityServiceImpl - Inside defaultAvtaarList method");

		List<MasterAvatar> avtaarList = new ArrayList<MasterAvatar>();

		MasterDataSet masterDataSet = masterDataSetRepository.findBydefaultDataType(Constants.DEFAULT_AVTAAR);

		if (masterDataSet.getAvtaarList() != null && masterDataSet.getAvtaarList().size() > 0) {

			for (JSONObject obj : masterDataSet.getAvtaarList()) {

				MasterAvatar masterAvtaar = new MasterAvatar(
						SequenceGenerator.generateSequence(MasterAvatar.SEQUENCE_NAME), communityId,
						obj.getString("name"), obj.getString("url"), Boolean.TRUE);

				avtaarList.add(masterAvtaar);
			}
			masterAvatarRepository.saveAll(avtaarList);
		}

	}

	public CommunityContentList defaultContentList(String communityId) {

		logger.info("CommunityServiceImpl - Inside defaultContentList method");

		// Add content for information
		List<MasterContentType> contentTypeList = masterContentTypeRepository.findAll();

		List<ContentType> typeList = new ArrayList<ContentType>();

		for (MasterContentType masterContentType : contentTypeList) {

			ContentType tempContentType = new ContentType(masterContentType.getContentId(),
					masterContentType.getContentType(), masterContentType.getContentName(), null, null,
					masterContentType.getIsactive());

			typeList.add(tempContentType);
		}
		CommunityContentList communityContentList = new CommunityContentList(
				SequenceGenerator.generateSequence(CommunityContentList.SEQUENCE_NAME), communityId, typeList);

		communityContentList = communityContentListRepository.save(communityContentList);

		return communityContentList;
	}

	private void defaultTemplateLinking(CommunityRegistrationRequest communityRegistrationRequest) {

		logger.info("CommunityServiceImpl - Inside defaultTemplateLinking method");

		CommunityTemplateLinking communityTemplateLinking = new CommunityTemplateLinking();

		/*
		 * if (communityRegistrationRequest.getTemplateList() != null &&
		 * communityRegistrationRequest.getTemplateList().size() > 0) {
		 * 
		 * communityTemplateLinking = new CommunityTemplateLinking(
		 * SequenceGenerator.generateSequence(CommunityTemplateLinking.SEQUENCE_NAME),
		 * MD5Utils.md5Hex(communityRegistrationRequest.getEmail()),
		 * communityRegistrationRequest.getTemplateList());
		 * 
		 * } else { MasterTemplate masterTemplate =
		 * masterTemplateRepository.findById(1l).get();
		 * 
		 * List<CommunityWiseTemplates> templateList = new
		 * ArrayList<CommunityWiseTemplates>();
		 * 
		 * CommunityWiseTemplates communityWiseTemplates = new
		 * CommunityWiseTemplates(masterTemplate.getId(),
		 * masterTemplate.getTemplateName(), masterTemplate.getLabel(),
		 * masterTemplate.getIsactive());
		 * 
		 * templateList.add(communityWiseTemplates);
		 * 
		 * communityTemplateLinking = new CommunityTemplateLinking(
		 * SequenceGenerator.generateSequence(CommunityTemplateLinking.SEQUENCE_NAME),
		 * MD5Utils.md5Hex(communityRegistrationRequest.getEmail()), templateList);
		 * 
		 * } communityTemplateLinkingRepository.save(communityTemplateLinking);
		 */
	}

	private void defaultCommunityInfomation(String communityId) {

		logger.info("CommunityServiceImpl - Inside defaultCommunityInfomation method");

		// Add content for information
		List<MasterContentType> contentTypeList = masterContentTypeRepository.findByContentId(1);

		List<ContentData> contentDataList = new ArrayList<ContentData>();

		for (MasterContentType masterContentType : contentTypeList) {

			ContentData contentData = new ContentData(SequenceGenerator.generateSequence(ContentData.SEQUENCE_NAME),
					communityId, masterContentType.getContentId(), 0l,null, masterContentType.getContentType(),
					masterContentType.getContentName() != null ? masterContentType.getContentName() : "",
					new ArrayList<Content>(), new ArrayList<ChildContent>(), false, 1,false,false,false,false,false);

			// Delete data from redis
			redisKeyUtils.deleteDataFromCache(contentData.getCommunityId(),RedisKeyUtils.CONTENT_HIERARCHY_KEY, MongoDBUtils.CLEAR_GET_CONTENT_HIERARCHY);
			contentDataList.add(contentData);
		}

		contentDataRepository.saveAll(contentDataList);

	}

	@Override
	public TranslationsDTO updateTranslationsByCommunityId(TranslationsDTO translationsDTO, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside addTranslationsByCommunityId method");

		try {

			Translations translations = translationsRepository.findById(translationsDTO.getId()).get();

			if (Objects.nonNull(translations) && translationsDTO.getLanguageId() != null
					&& (translations.getLanguageId() != translationsDTO.getLanguageId())
					&& translationsDTO.getCommunityId() != null
					&& (translationsDTO.getCommunityId().equalsIgnoreCase(translations.getCommunityId()))
					&& translationsDTO.getDomain() != null && translationsDTO.getLabel() != null
					&& translationsDTO.getLocale() != null && translationsDTO.getPage() != null) {

				translations = new Translations(translations.getId(), translationsDTO.getCommunityId(),
						translationsDTO.getDomain(), translationsDTO.getPage(),
						translationsDTO.getDescription() != null ? translationsDTO.getDescription()
								: translations.getDescription(),
						translationsDTO.getPageComponent() != null ? translationsDTO.getPageComponent()
								: translations.getPageComponent(),
						translationsDTO.getSubComponent() != null ? translationsDTO.getSubComponent()
								: translations.getSubComponent(),
						translationsDTO.getLabelType() != null ? translationsDTO.getLabelType()
								: translations.getLabelType(),
						translationsDTO.getLabel(), translationsDTO.getLanguageId(), translationsDTO.getLocale());

				//redisKeyUtils.delete(RedisKeyUtils.TRANSLATIONS_KEY, translations.getCommunityId());
				translations = translationsRepository.save(translations);
				redisKeyUtils.deleteDataFromCache(translationsDTO.getCommunityId(), RedisKeyUtils.TRANSLATIONS_KEY, RedisKeyUtils.TRANSLATIONS_KEY);
				return modelMapper.map(translations, TranslationsDTO.class);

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
	public List<CommunityLanguageLinking> getCommunityWiseLanguages(
	        GetCommunityWiseLanguagesRequest getCommunityWiseLanguageRequest, UserDTO userDTO) {

	    logger.info("CommunityServiceImpl - Inside getCommunityWiseLanguageRequest method");

	    try {
	        Community community = communityRepository.findById(getCommunityWiseLanguageRequest.getCommunityId()).orElse(null);

	        if (community != null) {
	            return community.getCommunityLanguageLinking();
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

	
//	public List<CommunityLanguageLinking> getCommunityWiseLanguages(
//			GetCommunityWiseLanguagesRequest getCommunityWiseLanguageRequest, UserDTO userDTO) {
//
//		logger.info("CommunityServiceImpl - Inside getCommunityWiseLanguageRequest method");
//
//		try {
//
//			ObjectMapper objectMapper = new ObjectMapper();
//			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//			String redisKey = RedisKeyUtils.createRedisKey(RedisKeyUtils.COMMUNITY_KEY,getCommunityWiseLanguageRequest);
//
//			boolean isCache = isCache(getCommunityWiseLanguageRequest.getCommunityId());
//
//			if (isCache) {
//				logger.info("CommunityServiceImpl - Get data from redis for getCommunityWiseLanguages()");
//				// Get data from Redis
//				List<CommunityLanguageLinking> communityLanguageLinkings = redisKeyUtils.getListOfDataFromRedis(redisKey, CommunityLanguageLinking.class);
//				if (!CollectionUtils.isEmpty(communityLanguageLinkings)) {
//					return communityLanguageLinkings;
//				}
//			}
//
//			Community community = communityRepository.findById(getCommunityWiseLanguageRequest.getCommunityId()).get();
//
//			if (!Objects.isNull(community))
//			{
//				// Saving data in Redis
//				String cachingData = objectMapper.writeValueAsString(community.getCommunityLanguageLinking());
//				if (!StringUtils.isEmpty(cachingData) && isCache) {
//					redisKeyUtils.save(redisKey, cachingData);
//					logger.info("CommunityServiceImpl - Save data to redis for getCommunityWiseLanguages()");
//				}
//				return community.getCommunityLanguageLinking();
//			}
//
//			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
//
//		} catch (BaseException e) {
//			logger.error(e);
//			throw e;
//
//		} catch (Exception e) {
//			logger.error(e);
//			throw new InternalServerException();
//		}
	@Override
	public VerifyEmailPasswordResponse verifyEmailPassword(VerifyEmailPasswordRequest verifyEmailPasswordRequest) {
		logger.info("CommunityServiceImpl - Inside verifyEmailPassword method");
		try {
			VerifyEmailPasswordResponse verifyEmailPasswordResponse = new VerifyEmailPasswordResponse(false);

			if (!userRepository.existsByUserNameAndIsActive(verifyEmailPasswordRequest.getUserName(), Boolean.TRUE)) {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

			User user = userRepository.findByUserName(verifyEmailPasswordRequest.getUserName());

			if (user.getLoginCount() >= 3) {
				user.setDashBoardLogin(Boolean.FALSE);
				userServiceImpl.save(user);
				throw new NotFoundException(ErrorMessages.TOO_Many_Attempts);
			}

			Optional<Community> communityOpt = communityRepository.findById(user.getCommunityId());
			if (!communityOpt.isPresent()) {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}
			Community community = communityOpt.get();

			if (community.getEnableTwofactorAuthentcation()) {
				return handleTwoFactorAuthentication(verifyEmailPasswordRequest, verifyEmailPasswordResponse, user, community);
			} else {
				return handleRegularAuthentication(verifyEmailPasswordRequest, verifyEmailPasswordResponse, user);
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private VerifyEmailPasswordResponse handleTwoFactorAuthentication(VerifyEmailPasswordRequest verifyEmailPasswordRequest,
			VerifyEmailPasswordResponse verifyEmailPasswordResponse, User user, Community community) throws Exception {
		if (user.getPassword().equals(MD5Utils.md5Hex(verifyEmailPasswordRequest.getPassword()))) {
			String pin = generatePin();
			user.setPin(MD5Utils.md5Hex(pin));
			user.setLoginCount(0);
			user.setFirstPinLogin(Boolean.FALSE);
			user.setDashBoardLogin(Boolean.TRUE);
			userServiceImpl.save(user);
			verifyEmailPasswordResponse.setIsVerified(Boolean.TRUE);

			if (community.getOtpBySMS()) {
				sendSms(user, pin);
			} else {
				sendEmail(verifyEmailPasswordRequest, pin);
			}
			return verifyEmailPasswordResponse;
		} else {
			user.setLoginCount(user.getLoginCount() + 1);
			userServiceImpl.save(user);
			throw new NotFoundException(ErrorMessages.PASSWORD_INCORRECT);
		}
	}

	private VerifyEmailPasswordResponse handleRegularAuthentication(VerifyEmailPasswordRequest verifyEmailPasswordRequest,
			VerifyEmailPasswordResponse verifyEmailPasswordResponse, User user) {
		if (MD5Utils.md5Hex(verifyEmailPasswordRequest.getPassword()).equalsIgnoreCase(user.getPassword())) {
			verifyEmailPasswordResponse.setIsVerified(Boolean.TRUE);
			user.setLoginCount(0);
			userServiceImpl.save(user);
			return verifyEmailPasswordResponse;
		} else {
			user.setLoginCount(user.getLoginCount() + 1);
			userServiceImpl.save(user);
			throw new NotFoundException(ErrorMessages.PASSWORD_INCORRECT);
		}
	}

	private String generatePin() {
		Random random = new SecureRandom();
		return "%04d".formatted(random.nextInt(10000));
	}

	private void sendEmail(VerifyEmailPasswordRequest verifyEmailPasswordRequest, String pin) throws Exception {
		String body = pinMailBody.replace("{0}", verifyEmailPasswordRequest.getUserName()).replace("{1}", pin) + mailFooter;
		MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(mailFrom, verifyEmailPasswordRequest.getUserName(), null, pinMailSubject, body);
		sendgridMailUtility.sendEmail(mailUtilityDTO);
	}

	private void sendSms(User user, String pin) throws Exception {
		if (user != null && user.getProfile() != null && user.getProfile().getPhoneNumber() != null) {
			notificationsViaSocialChannelsUtility.sendSms(user.getProfile().getPhoneNumber(), "Your OTP for Two Factor Authentication is " + pin);
		} else {
			throw new NotFoundException(ErrorMessages.PhoneNumber_Incorrect);
		}
	}

	@Override
	public LoginResponse dashboardLogin(LoginRequest loginRequest) {

		logger.info("CommunityServiceImpl - Inside dashboardLogin method");

		try {
			
			if (loginRequest.getCommunityId() != null && !loginRequest.getCommunityId().trim().isEmpty()
					&& !userRepository.existsByUserNameAndCommunityIdAndIsActiveTrue(loginRequest.getUserName(),
							loginRequest.getCommunityId()))
			{
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}
			else if (!userRepository.existsByUserNameAndIsActive(loginRequest.getUserName(), true)) {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

			User user = userRepository.findByUserName(loginRequest.getUserName());
			if(loginRequest.getCommunityId() != null && !loginRequest.getCommunityId().trim().isEmpty())
			{
				user = userRepository.findByUserNameAndCommunityId(loginRequest.getUserName(),loginRequest.getCommunityId());
			}
			if (user.getLoginCount() >= 10) {
				communityServiceHelper.handleTooManyAttempts(user);
			}

			Community community = communityRepository.findById(user.getCommunityId()).orElseThrow(() -> new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS));
			LocalDate date = LocalDate.now();

			if (communityServiceHelper.isTwoFactorAuthEnabled(community)) {
				return communityServiceHelper.handleTwoFactorAuth(loginRequest, user, community, date);
			}

			return communityServiceHelper.handleRegularLogin(loginRequest, user, community, date);

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}


	private void defaultRoleRegistration(String communityId) {

		logger.info("CommunityServiceImpl - Inside defaultRoleRegistration method");

		List<MasterCommunityRole> masterCommunityRoleList = new ArrayList<MasterCommunityRole>();

		for (String roleType : Constants.DEFAULT_ROLE_TYPE) {

			MasterDataSet masterDataSet = masterDataSetRepository.findBydefaultDataType(roleType);

			MasterCommunityRole masterCommunityRole = new MasterCommunityRole(
					SequenceGenerator.generateSequence(MasterCommunityRole.SEQUENCE_NAME), communityId, roleType,
					masterDataSet.getMasterRoleType(), masterDataSet.getComponentList());

			masterCommunityRoleList.add(masterCommunityRole);

		}

		masterCommunityRoleRepository.saveAll(masterCommunityRoleList);
	}
	
	private void defaultTranslationRegistration(String communityId) {

		redisKeyUtils.delete(RedisKeyUtils.TRANSLATIONS_KEY,communityId);

		logger.info("CommunityServiceImpl - Inside defaultTranslationRegistration method");

		List<Translations> translationList = new ArrayList<Translations>();

		MasterDataSet masterDataSet = masterDataSetRepository.findBydefaultDataType("Mobile");

		Translations mobileTranslations = new Translations(
				SequenceGenerator.generateSequence(Translations.SEQUENCE_NAME), communityId, masterDataSet.getDomain(),
				masterDataSet.getPage(), masterDataSet.getDefaultDataType(), masterDataSet.getData(),
				Integer.parseInt(String.valueOf(masterDataSet.getLanguageid().longValue())), masterDataSet.getLocale());

		translationList.add(mobileTranslations);

		masterDataSet = masterDataSetRepository.findBydefaultDataType("Dashboard");

		Translations dashboardTranslations = new Translations(
				SequenceGenerator.generateSequence(Translations.SEQUENCE_NAME), communityId, masterDataSet.getDomain(),
				masterDataSet.getPage(), masterDataSet.getDefaultDataType(), masterDataSet.getData(),
				Integer.parseInt(String.valueOf(masterDataSet.getLanguageid().longValue())), masterDataSet.getLocale());

		translationList.add(dashboardTranslations);

		translationsRepository.saveAll(translationList);
	}

	private void defaultSocialAPIRegistration(String communityId) {

		logger.info("CommunityServiceImpl - Inside defaultSocialAPIRegistration method");

		CommunitySocialApiDTO communitySocialApiDTO = new CommunitySocialApiDTO();
		CommunitySocialApi communitySocialApi = new CommunitySocialApi(
				SequenceGenerator.generateSequence(CommunitySocialApi.SEQUENCE_NAME), communityId,
				communitySocialApiDTO.getVersionid(), communitySocialApiDTO.getVersionstatus(),
				communitySocialApiDTO.getOnesignalRestapi(), communitySocialApiDTO.getOnesignalAppid(),
				communitySocialApiDTO.getCloudinaryCloudName(), communitySocialApiDTO.getCloudinaryPreset(),
				communitySocialApiDTO.getMixpanelToken(), communitySocialApiDTO.getMixpanelApiKey(),
				communitySocialApiDTO.getMixpanelApiSecret(), communitySocialApiDTO.getPiwigoUrl(),
				communitySocialApiDTO.getPiwigoUserName(), communitySocialApiDTO.getPiwigoUserPwd(),
				communitySocialApiDTO.getOnesignalExplorerAppid(), communitySocialApiDTO.getOnesignalExplorerRestapi());

		// Delete data from redis
		redisKeyUtils.delete(RedisKeyUtils.COMMUNITY_SOCIAL_API_KEY,communitySocialApi.getCommunityId());
		communitySocialApiRepository.save(communitySocialApi);
	}

	private void defaultMasterComponentCreation(String communityId) {

		logger.info("CommunityServiceImpl - Inside defaultMasterComponentCreation method");

		MasterDataSet masterDataSet = masterDataSetRepository.findBydefaultDataType(Constants.DEFAULT_COMPONENT_TYPE);
		MasterCommunityComponent masterCommiunityComponent = new MasterCommunityComponent(
				SequenceGenerator.generateSequence(MasterCommunityComponent.SEQUENCE_NAME),
				Constants.DEFAULT_VERSION_ID, communityId, masterDataSet.getComponentList());
		componentRepository.save(masterCommiunityComponent);
	}

	@Override
	public GetDashboardConfigurationByCommunityIdResponse getDashboardConfigurationByCommunityId(
			GetDashboardConfigurationByCommunityIdRequest getDashboardConfigurationByCommunityIdRequest,
			UserDTO userDTO) {
		String redisKey = buildRedisKey(getDashboardConfigurationByCommunityIdRequest);
		
		if (!isCommunityIdValid(getDashboardConfigurationByCommunityIdRequest)) {
			throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
		}

		Community community = getCommunity(getDashboardConfigurationByCommunityIdRequest);
		if (community == null) {
			throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
		}

		if (community.getFromCache()) {
			GetDashboardConfigurationByCommunityIdResponse cacheData = fetchFromCache(redisKey);
			if (cacheData != null) {
				return cacheData;
			}

			GetDashboardConfigurationByCommunityIdResponse response = fetchFromCommunityCache(community, redisKey);
			if (response != null) {
				return response;
			}
		}

		CommunitySocialApi communitySocialApi = fetchCommunitySocialApi(getDashboardConfigurationByCommunityIdRequest);
		Boolean flagHybridModel = fetchHybridModelFlag(getDashboardConfigurationByCommunityIdRequest);
		CommunitySectionLinking communitySection = fetchCommunitySectionLinking(getDashboardConfigurationByCommunityIdRequest);

		if (communitySocialApi != null && communitySection != null) {
			GetDashboardConfigurationByCommunityIdResponse response = buildResponse(communitySocialApi, communitySection, flagHybridModel);

			if (community.getFromCache()) {
				try {
					saveToCache(redisKey, response, community);
				} catch (JsonProcessingException e) {
					e.printStackTrace();
				}
			}

			return response;
		}
		
		throw new InternalServerException();
	}

	private boolean isCommunityIdValid(GetDashboardConfigurationByCommunityIdRequest request) {
		return !StringUtils.isEmpty(request.getCommunityid());
	}

	private Community getCommunity(GetDashboardConfigurationByCommunityIdRequest request) {
	    return communityRepository.findByIsactiveTrueAndId(request.getCommunityid());
	}

	private GetDashboardConfigurationByCommunityIdResponse fetchFromCache(String redisKey) {
	    return redisKeyUtils.getDataFromRedis(redisKey, GetDashboardConfigurationByCommunityIdResponse.class);
	}

	private GetDashboardConfigurationByCommunityIdResponse fetchFromCommunityCache(Community community, String redisKey) {
	    CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(redisKey, RedisKeyUtils.COMMUNITY_SOCIAL_API_KEY);
	    return communityCacheData != null ? communityCacheData.getDashboardConfigurationByCommunityIdResponse() : null;
	}

	private CommunitySocialApi fetchCommunitySocialApi(GetDashboardConfigurationByCommunityIdRequest request) {
	    return communitySocialApiRepository.findByCommunityId(request.getCommunityid());
	}

	private Boolean fetchHybridModelFlag(GetDashboardConfigurationByCommunityIdRequest request) {
	    return hybridLocationComponentRepository.existsByCommunityId(request.getCommunityid());
	}

	private CommunitySectionLinking fetchCommunitySectionLinking(GetDashboardConfigurationByCommunityIdRequest request) {
	    Query query = new Query(Criteria.where("communityId").is(request.getCommunityid()));
	    query.fields().include("imageSize").include("videoSize");
	    List<CommunitySectionLinking> list = mongoTemplate.find(query, CommunitySectionLinking.class);
	    return !list.isEmpty() ? list.get(0) : null;
	}

	private GetDashboardConfigurationByCommunityIdResponse buildResponse(CommunitySocialApi communitySocialApi, 
	                                                                      CommunitySectionLinking communitySection, 
	                                                                      Boolean flagHybridModel) {
	    Integer imageSize = communitySection.getImageSize();
	    Integer videoSize = communitySection.getVideoSize();

	    return new GetDashboardConfigurationByCommunityIdResponse(
	            communitySocialApi.getId(),
	            communitySocialApi.getCommunityId(),
	            communitySocialApi.getVersionid(),
	            communitySocialApi.getVersionstatus(),
	            communitySocialApi.getOnesignalRestapi(),
	            communitySocialApi.getOnesignalAppid(),
	            communitySocialApi.getCloudinaryCloudName(),
	            communitySocialApi.getCloudinaryPreset(),
	            communitySocialApi.getMixpanelToken(),
	            communitySocialApi.getMixpanelApiKey(),
	            communitySocialApi.getMixpanelApiSecret(),
	            communitySocialApi.getPiwigoUrl(),
	            communitySocialApi.getPiwigoUserName(),
	            communitySocialApi.getPiwigoUserPwd(),
	            communitySocialApi.getOnesignalExplorerAppid(),
	            communitySocialApi.getOnesignalExplorerRestapi(),
	            flagHybridModel,
	            communitySocialApi.getIsactive(),
	            communitySocialApi.getCreatedDate(),
	            communitySocialApi.getLastModifiedDate(),
	            imageSize,
	            videoSize
	    );
	}

	private void saveToCache(String redisKey, GetDashboardConfigurationByCommunityIdResponse response, Community community) throws JsonProcessingException {
	    if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())) {
	        String data = redisKeyUtils.objectToString(response);
	        redisKeyUtils.save(redisKey, data);
	    } else {
	        asyncServiceImpl.saveDataInMobileCommunitySocialApi(redisKey, response, RedisKeyUtils.COMMUNITY_SOCIAL_API_KEY);
	    }
	}

	private String buildRedisKey(GetDashboardConfigurationByCommunityIdRequest request) {
	    ObjectMapper objectMapper = new ObjectMapper();
	    objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	    try {
	        String jsonString = objectMapper.writeValueAsString(request).concat(serverName);
	        return RedisKeyUtils.COMMUNITY_SOCIAL_API_KEY + jsonString;
	    } catch (JsonProcessingException e) {
	        throw new InternalServerException();
	    }
	}

	
	@Override
			public CommunityUpdateResponse updateCommunity(CommunityUpdateRequest communityUpdateRequest,
					UserDTO userDTO) {
				logger.info("CommunityServiceImpl - Inside updateCommunity method");

				try {
					Optional<Community> communityOptional = communityRepository
							.findById(communityUpdateRequest.getId());
					if (communityOptional.isEmpty()) {
						throw new NotFoundException(ErrorMessages.INTERNAL_SERVER);
					}

					Community community = communityOptional.get();
					communityServiceHelper.updateBasicDetails(community, communityUpdateRequest);
					updateLocationDetails(community, communityUpdateRequest);
					communityServiceHelper.updateOptionalFields(community, communityUpdateRequest);
					communityServiceHelper.updateCacheSettings(community, communityUpdateRequest);
					communityServiceHelper.updateAuthSettings(community, communityUpdateRequest);

					community = save(community);

					return buildCommunityUpdateResponse(community, communityUpdateRequest);
				} catch (BaseException e) {
					logger.error(e);
					throw e;
				} catch (Exception e) {
					logger.error(e);
					throw new InternalServerException();
				}
			}

			public void updateLocationDetails(Community community, CommunityUpdateRequest request) {
			    if (request.getLatitude() != null && request.getLongitude() != null) {
			        try {
			            String defaultLocation = getLatLongPositions(request.getLatitude() + "," + request.getLongitude());
			            if (defaultLocation != null) {
			                community.setDefaultLocation(defaultLocation);
			            }
			        } catch (Exception e) {
			            logger.error("Error fetching default location for coordinates: " 
			                + request.getLatitude() + "," + request.getLongitude(), e);
			            // Optionally set a fallback or leave the defaultLocation as null
			        }
			        community.setLatitude(request.getLatitude());
			        community.setLongitude(request.getLongitude());
			    }
			    community.setLocationMappedCommunity(request.getLocationMappedCommunity());
			}

			private CommunityUpdateResponse buildCommunityUpdateResponse(Community community,
					CommunityUpdateRequest request) {
				return new CommunityUpdateResponse(request.getId(), request.getName(), request.getEmail(),
						request.getProject(), request.getCommunityType(), request.getSummary(),
						request.getCommunityLanguageLinking(), request.getDefaultMapView(), request.getHelpDeskNo(),
						request.getLogo(), request.getCommunityMobileUrl(), request.getLocationMappedCommunity(),
						community.getAuthFlag());
			}

			
			
			@Override
			public CommunityDetailsResponse getCommunityDetails(CommunityDetailsRequest communityDetailsRequest,
					UserDTO userDTO) {
				logger.info("CommunityServiceImpl - Inside getCommunityDetails method");
				try {

					Community community = communityRepository.findById(communityDetailsRequest.getId()).get();

					if (Objects.nonNull(community))
						return new CommunityDetailsResponse(community.getId(), community.getName(),
								community.getEmail(), community.getProject(), community.getCommunityType(),
								community.getSummary(), community.getCommunityLanguageLinking(),
								community.getDefaultMapView(), community.getHelpDeskNo(), community.getLogo(),
								community.getRegistrationMode(), community.getCommunityVersion(),
								community.getCommunityMobileUrl() != null ? community.getCommunityMobileUrl() : null,
								community.getCreatedDate(), community.getLastModifiedDate(), null, null,
								community.getLatitude(), community.getLongitude(),
								community.getTimezone() != null ? community.getTimezone() : null);

					throw new NotFoundException(ErrorMessages.INTERNAL_SERVER);

				} catch (BaseException e) {
					logger.error(e);
					throw e;

				} catch (Exception e) {
					logger.error(e);
					throw new InternalServerException();
				}
			}

	@Override
	public CommunitySocialApiDTO publishCommunity(PublishCommunityRequest publishCommunityRequest, UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside publishCommunity method");
		try {

			CommunitySocialApi communitySocialApi = communitySocialApiRepository
					.findByCommunityId(publishCommunityRequest.getCommunityId());

			if (Objects.nonNull(communitySocialApi)) {
				communitySocialApi.setFacebookLink(
						publishCommunityRequest.getFacebookLink() != null ? publishCommunityRequest.getFacebookLink()
								: "");
				communitySocialApi.setTwitterLink(
						publishCommunityRequest.getTwitterLink() != null ? publishCommunityRequest.getTwitterLink()
								: "");
				communitySocialApi.setPlayStoreLink(
						publishCommunityRequest.getPlayStoreLink() != null ? publishCommunityRequest.getPlayStoreLink()
								: "");
				communitySocialApi.setAppStoreLink(
						publishCommunityRequest.getAppStoreLink() != null ? publishCommunityRequest.getAppStoreLink()
								: "");

				if (publishCommunityRequest.getAppVersion() != null) {

					List<String> versionHistory = new ArrayList<String>();
					if (communitySocialApi.getVersionHistory() != null) {
						versionHistory = communitySocialApi.getVersionHistory();
						versionHistory.add(communitySocialApi.getAppVersion());
					}

					communitySocialApi.setVersionHistory(versionHistory);
					communitySocialApi.setAppVersion(publishCommunityRequest.getAppVersion());

				}
				communitySocialApi = new CommunitySocialApi(communitySocialApi.getId(),
						communitySocialApi.getCommunityId(), communitySocialApi.getVersionid(),
						communitySocialApi.getVersionstatus(), communitySocialApi.getOnesignalRestapi(),
						communitySocialApi.getOnesignalAppid(), communitySocialApi.getCloudinaryCloudName(),
						communitySocialApi.getCloudinaryPreset(), communitySocialApi.getMixpanelToken(),
						communitySocialApi.getMixpanelApiKey(), communitySocialApi.getMixpanelApiSecret(),
						communitySocialApi.getPiwigoUrl(), communitySocialApi.getPiwigoUserName(),
						communitySocialApi.getPiwigoUserPwd(), communitySocialApi.getOnesignalExplorerAppid(),
						communitySocialApi.getOnesignalExplorerRestapi(), communitySocialApi.getFacebookLink(),
						communitySocialApi.getTwitterLink(), communitySocialApi.getPlayStoreLink(),
						communitySocialApi.getAppStoreLink(), communitySocialApi.getAppVersion(),
						communitySocialApi.getVersionHistory());

				// Delete data from redis
				redisKeyUtils.delete(RedisKeyUtils.COMMUNITY_SOCIAL_API_KEY,communitySocialApi.getCommunityId());
				communitySocialApi = communitySocialApiRepository.save(communitySocialApi);
				return modelMapper.map(communitySocialApi, CommunitySocialApiDTO.class);
			}

			throw new NotFoundException(ErrorMessages.INTERNAL_SERVER);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetTranslationsByCommunityIdForRegisteredLanguagesResponse getTranslationsByCommunityIdForRegisteredLanguages(
			GetTranslationsByCommunityIdForRegisteredLanguagesRequest getTranslationsByCommunityIdForRegisteredLanguagesRequest,
			UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside getTranslationsByCommunityIdForRegisteredLanguages method");
		try {

			List<Translations> listOfTranslations = translationsRepository.findByCommunityIdAndLabelType(
					getTranslationsByCommunityIdForRegisteredLanguagesRequest.getCommunityId(),
					getTranslationsByCommunityIdForRegisteredLanguagesRequest.getLabelType());

			if (Objects.nonNull(listOfTranslations) && listOfTranslations.size() > 0)
				return ResponseUtils.getTranslationListByCommunityId(listOfTranslations.stream()
						.map(Translations::getTranslationDto).collect(Collectors.toList()));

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
	public TranslationsDTO deleteLabelFromTranslationsByCommunityId(TranslationsDTO translationsDTO, UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside deleteLabelFromTranslationsByCommunityId method");

		if (translationsDTO.getLanguages() == null || translationsDTO.getLanguages().isEmpty() || translationsDTO.getCommunityId() == null) {
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		}

		try {
			for (int i = 0; i < translationsDTO.getLanguages().size(); i++) {
				JSONObject language = translationsDTO.getLanguages().getJSONObject(i);
				int languageId = Integer.parseInt(language.get("id").toString());
				String labelKey = language.get("label").toString();

				if (translationsRepository.existsByLanguageIdAndCommunityIdAndLabelType(languageId, translationsDTO.getCommunityId(), translationsDTO.getLabelType())) {
					Translations translation = translationsRepository.findByCommunityIdAndLanguageIdAndLabelType(
							translationsDTO.getCommunityId(), languageId, translationsDTO.getLabelType());

					if (translation.getLabel().containsKey(labelKey)) {
						Map<String, String> labels = translation.getLabel();
						labels.remove(labelKey);

						translation.setLabel(labels);
						updateTranslationFields(translationsDTO, translation, languageId, language.get("locale").toString());

						redisKeyUtils.delete(RedisKeyUtils.TRANSLATIONS_KEY, translation.getCommunityId());
						translation = translationsRepository.save(translation);
					}
				}
			}

			return modelMapper.map(translationsRepository.findByCommunityIdAndLanguageIdAndLabelType(
					translationsDTO.getCommunityId(), 
					Integer.parseInt(translationsDTO.getLanguages().getJSONObject(0).get("id").toString()), 
					translationsDTO.getLabelType()), 
					TranslationsDTO.class);

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void updateTranslationFields(TranslationsDTO translationsDTO, Translations translation, int languageId, String locale) {
		translation.setDomain(translationsDTO.getDomain() != null ? translationsDTO.getDomain() : translation.getDomain());
		translation.setPage(translationsDTO.getPage() != null ? translationsDTO.getPage() : translation.getPage());
		translation.setDescription(translationsDTO.getDescription() != null ? translationsDTO.getDescription() : translation.getDescription());
		translation.setPageComponent(translationsDTO.getPageComponent() != null ? translationsDTO.getPageComponent() : translation.getPageComponent());
		translation.setSubComponent(translationsDTO.getSubComponent() != null ? translationsDTO.getSubComponent() : translation.getSubComponent());
		translation.setLabelType(translationsDTO.getLabelType() != null ? translationsDTO.getLabelType() : translation.getLabelType());
		translation.setLanguageId(languageId);
		translation.setLocale(locale);
	}

	@Override
	public AppversionResponse getAppVersion(CommunityDetailsRequest communityDetailsRequest, UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside getAppVersion method");
		try {
			if (communityDetailsRequest.getId() != null) {
				CommunitySectionLinking communitySectionLinking = communitySectionLinkingRepository
						.findByCommunityIdAndIsActive(communityDetailsRequest.getId(),Boolean.TRUE).get(0);

				AppversionResponse appVersion = new AppversionResponse(communitySectionLinking.getAppVersion()!=null?communitySectionLinking.getAppVersion():null,
						                                              communitySectionLinking.getForceUpdate()!=null?communitySectionLinking.getForceUpdate():false,
						                                              communitySectionLinking.getSoftUpdate()!=null?communitySectionLinking.getSoftUpdate():false,
						                                            		  communitySectionLinking.getForceUpdateText());	
						                                            		  
			return appVersion;

			}
			throw new BadRequestException(ErrorMessages.BAD_REQUEST);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addProgramData(AddProgramDataRequest addProgramDataRequest, UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside addProgramData method");

		try {
			if (addProgramDataRequest.getProgramName() != null && addProgramDataRequest.getCommunityList() != null) {
				if (!programRepository.existsByProgramName(addProgramDataRequest.getProgramName())) {
					Program program = new Program(SequenceGenerator.generateSequence(Program.SEQUENCE_NAME),
							addProgramDataRequest.getProgramName(), addProgramDataRequest.getIsactive(),
							addProgramDataRequest.getCommunityList(), new Date(), new Date());

					programRepository.save(program);

					return DashboardMessages.ADD_PROGRAM;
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
	public String updateProgramData(UpdateProgramDataRequest updateProgramDataRequest, UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside updateProgramData method");
		try {
			if (updateProgramDataRequest.getId() != 0L && updateProgramDataRequest.getProgramName() != null
					&& updateProgramDataRequest.getCommunityList() != null) {
				if (programRepository.existsByIdAndProgramName(updateProgramDataRequest.getId(),
						updateProgramDataRequest.getProgramName())) {

					Program program = programRepository.findById(updateProgramDataRequest.getId()).get();

					program = new Program(updateProgramDataRequest.getId(), updateProgramDataRequest.getProgramName(),
							updateProgramDataRequest.getIsactive(),
							updateProgramDataRequest.getCommunityList() != null
									? updateProgramDataRequest.getCommunityList()
									: null,
							program.getCreatedDate(), new Date());

					programRepository.save(program);

					return DashboardMessages.UPDATE_PROGRAM;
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
	public List<GetProgramDataByIdResponse> getProgramDataById(GetProgramDataByIdRequest getProgramDataByIdRequest,
			UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside getProgramDataById method");

		try {
			if (getProgramDataByIdRequest.getId() != 0L && getProgramDataByIdRequest.getIsactive() != null) {
				List<Program> listOfProgram = programRepository.findByIdAndIsactive(getProgramDataByIdRequest.getId(),
						getProgramDataByIdRequest.getIsactive());

				if (Objects.nonNull(listOfProgram) && listOfProgram.size() > 0)
					return ResponseUtils.getProgramByCommunityIdResponse(listOfProgram.stream()
							.map(Program::getProgramDTO).collect(Collectors.toList()));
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
	public CommunityBrandingDTO getCommunityBrandingByCommunityId(
			@Valid CommunityBrandingRequest communityBrandingRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getCommunityBranding method");

		try {
			if (communityBrandingRepository.existsByCommunityId(communityBrandingRequest.getCommunityId())) {

				CommunityBranding communityBranding = communityBrandingRepository
						.findByCommunityId(communityBrandingRequest.getCommunityId());

				return modelMapper.map(communityBranding, CommunityBrandingDTO.class);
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
	public CommunityTemplateLinkingDTO getTemplatesByCommunityId(
			GetTemplatesByCommunityIdRequest getTemplatesByCommunityIdRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getTemplatesByCommunityId method");

		try {
			if (communityTemplateLinkingRepository
					.existsByCommunityId(getTemplatesByCommunityIdRequest.getCommunityId())) {

				CommunityTemplateLinking CommunityTemplateLinking = communityTemplateLinkingRepository
						.findByCommunityId(getTemplatesByCommunityIdRequest.getCommunityId());

				CommunityTemplateLinkingDTO communityTemplateLinkingDTO = new CommunityTemplateLinkingDTO(
						CommunityTemplateLinking.getId(), CommunityTemplateLinking.getCommunityId(),
						CommunityTemplateLinking.getTemplateList());

				return communityTemplateLinkingDTO;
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
	public String cloneCommunityData(CloneCommunityDataRequest cloneCommunityDataRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getTemplatesByCommunityId method");

		try {
			if (Objects.nonNull(cloneCommunityDataRequest)) {

				// cms cloning
				if (cloneCommunityDataRequest.getContentMgmt()) {

					for (String contentType : cloneCommunityDataRequest.getContentTypeList()) {

						CopyContentRequest copyContentRequest = new CopyContentRequest();
						copyContentRequest.setCommunityId(cloneCommunityDataRequest.getCommunityId());
						copyContentRequest.setContentType(contentType);
						copyContentRequest.setDefaultLanguageId(cloneCommunityDataRequest.getDefaultLanguageId());
						copyContentRequest.setTargetCommunityId(cloneCommunityDataRequest.getTargetCommunityId());
						copyContentRequest.setTargetLanguageId(cloneCommunityDataRequest.getTargetLanguageId());
						cmsService.cloneContentToAnotherCommunity(copyContentRequest, userDTO);
					}

					CloneRegistrationQuestionRequest cloneRegistrationQuestionRequest = new CloneRegistrationQuestionRequest(
							cloneCommunityDataRequest.getTargetCommunityId(),
							cloneCommunityDataRequest.getCommunityId(),
							Long.valueOf(cloneCommunityDataRequest.getTargetLanguageId()));

					registrationServiceImpl.cloneRegistrationQuestions(cloneRegistrationQuestionRequest, userDTO);
				}

				// service cloning

				if (cloneCommunityDataRequest.getServices()) {

					CloneServiceToOtherCommunityRequest cloneServiceToOtherCommunityRequest = new CloneServiceToOtherCommunityRequest();
					cloneServiceToOtherCommunityRequest.setCommunityId(cloneCommunityDataRequest.getCommunityId());
					cloneServiceToOtherCommunityRequest
							.setLanguageId(Long.valueOf(cloneCommunityDataRequest.getDefaultLanguageId()));
					cloneServiceToOtherCommunityRequest.setServiceIdList(cloneCommunityDataRequest.getServiceIdList());
					cloneServiceToOtherCommunityRequest
							.setTargetCommunityId(cloneCommunityDataRequest.getTargetCommunityId());
					cloneServiceToOtherCommunityRequest
							.setTargetLanguageId(Long.valueOf(cloneCommunityDataRequest.getTargetLanguageId()));
					getInvolvedService.cloneServiceToOtherCommunity(cloneServiceToOtherCommunityRequest, userDTO);

				}

				// survey cloning

				if (cloneCommunityDataRequest.getSurvey()) {

					CloneSurveyToOtherCommunityRequest cloneSurveyToOtherCommunityRequest = new CloneSurveyToOtherCommunityRequest();
					cloneSurveyToOtherCommunityRequest.setCommunityId(cloneCommunityDataRequest.getCommunityId());
					cloneSurveyToOtherCommunityRequest
							.setLanguageId(Long.valueOf(cloneCommunityDataRequest.getDefaultLanguageId()));
					cloneSurveyToOtherCommunityRequest.setSurveyIdList(cloneCommunityDataRequest.getSurveyIdList());
					cloneSurveyToOtherCommunityRequest
							.setTargetCommunityId(cloneCommunityDataRequest.getTargetCommunityId());
					cloneSurveyToOtherCommunityRequest
							.setTargetLanguageId(Long.valueOf(cloneCommunityDataRequest.getTargetLanguageId()));
					surveyService.cloneSurveyToOtherCommunity(cloneSurveyToOtherCommunityRequest, userDTO);

				}

				// avtaar cloning
				if (cloneCommunityDataRequest.getAvtaar()) {
					CloneAvatarDataUsingCommunityIdRequest cloneAvatarDataUsingCommunityIdRequest = new CloneAvatarDataUsingCommunityIdRequest();
					cloneAvatarDataUsingCommunityIdRequest.setCommunityId(cloneCommunityDataRequest.getCommunityId());
					cloneAvatarDataUsingCommunityIdRequest
							.setTargetCommunityId(cloneCommunityDataRequest.getTargetCommunityId());
					getConnectedService.cloneAvatarDataUsingCommunityId(cloneAvatarDataUsingCommunityIdRequest,
							userDTO);
				}

				// nearme cloning

				if (cloneCommunityDataRequest.getNearme()) {

					CloneNearmeDataUsingCommunityId cloneNearmeDataUsingCommunityId = new CloneNearmeDataUsingCommunityId();
					cloneNearmeDataUsingCommunityId.setCommunityId(cloneCommunityDataRequest.getCommunityId());
					cloneNearmeDataUsingCommunityId
							.setDefaultLanguageId(cloneCommunityDataRequest.getDefaultLanguageId());
					cloneNearmeDataUsingCommunityId
							.setTargetCommunityId(cloneCommunityDataRequest.getTargetCommunityId());
					cloneNearmeDataUsingCommunityId
							.setTargetLanguageId(cloneCommunityDataRequest.getTargetLanguageId());
					nearmeService.cloneNearmeDataUsingCommunityId(cloneNearmeDataUsingCommunityId, userDTO);
				}

				// forumgroup cloning

				if (cloneCommunityDataRequest.getForumGroup()) {

					CloneForumGroupDataUsingCommunityIdRequest cloneForumGroupDataUsingCommunityIdRequest = new CloneForumGroupDataUsingCommunityIdRequest();
					cloneForumGroupDataUsingCommunityIdRequest
							.setCommunityId(cloneCommunityDataRequest.getCommunityId());
					cloneForumGroupDataUsingCommunityIdRequest
							.setDefaultLanguageId(cloneCommunityDataRequest.getDefaultLanguageId());
					cloneForumGroupDataUsingCommunityIdRequest
							.setTargetLanguageId(cloneCommunityDataRequest.getTargetLanguageId());
					cloneForumGroupDataUsingCommunityIdRequest
							.setTargetCommunityId(cloneCommunityDataRequest.getTargetCommunityId());
					getConnectedService.cloneForumGroupDataUsingCommunityId(cloneForumGroupDataUsingCommunityIdRequest,
							userDTO);
				}

				CloneHistory cloneHistory = new CloneHistory(
						SequenceGenerator.generateSequence(CloneHistory.SEQUENCE_NAME),
						cloneCommunityDataRequest.getCommunityId(), cloneCommunityDataRequest.getContentTypeList(),
						cloneCommunityDataRequest.getTargetCommunityId(),
						cloneCommunityDataRequest.getDefaultLanguageId(),
						cloneCommunityDataRequest.getTargetLanguageId(), cloneCommunityDataRequest.getServiceIdList(),
						cloneCommunityDataRequest.getSurveyIdList(), cloneCommunityDataRequest.getContentMgmt(),
						cloneCommunityDataRequest.getNearme(), cloneCommunityDataRequest.getServices(),
						cloneCommunityDataRequest.getSurvey(), cloneCommunityDataRequest.getAvtaar(),
						cloneCommunityDataRequest.getForumGroup(), new Date());

				cloneHistoryRepository.save(cloneHistory);

				if (communityBrandingRepository.existsByCommunityId(cloneCommunityDataRequest.getCommunityId())) {

					CommunityBranding communityBranding = new CommunityBranding();

					communityBranding = communityBrandingRepository
							.findByCommunityId(cloneCommunityDataRequest.getCommunityId());

					if (!communityBrandingRepository
							.existsByCommunityId(cloneCommunityDataRequest.getTargetCommunityId())) {
						CommunityBranding targetCommunityBranding = new CommunityBranding(
								SequenceGenerator.generateSequence(CommunityBranding.SEQUENCE_NAME),
								cloneCommunityDataRequest.getTargetCommunityId(),
								communityBranding.getBrandingDetails(),communityBranding.getIsLogoVisible(),communityBranding.getLastSync());
						communityBrandingRepository.save(targetCommunityBranding);
					}

				}

				// enable other components

				enableComponentsOnSetup(cloneCommunityDataRequest.getTargetCommunityId());

				return DashboardMessages.MSG_DASHBOARD_CLONE_COMMUNITY;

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

	public void enableComponentsOnSetup(String communityId) {

		MasterCommunityComponent communityComponent = componentRepository.findByCommunityId(communityId);

		List<ComponentVariables> dashboardComponentVariablesList = communityComponent.getComponentList().getDashboardSections();
		
		List<ComponentVariables> mobileComponentVariablesList = communityComponent.getComponentList().getMobileSections();

		List<ComponentVariables> saveDashboardVariableList = new ArrayList<ComponentVariables>();
		
		List<ComponentVariables> saveMobileVariableList = new ArrayList<ComponentVariables>();
		
		for (ComponentVariables componentVariable : dashboardComponentVariablesList) {
			if (componentVariable.getComponentId().intValue() != 0) {

				if (!componentVariable.getVisible()) {
					componentVariable.setVisible(Boolean.TRUE);
					hirarechyenableComponent(componentVariable);
				}
				saveDashboardVariableList.add(componentVariable);
			}
		}
		
		for (ComponentVariables componentVariable : mobileComponentVariablesList) {
			if (componentVariable.getComponentId().intValue() != 0) {

				if (!componentVariable.getVisible()) {
					componentVariable.setVisible(Boolean.TRUE);
					hirarechyenableComponent(componentVariable);
				}
				saveMobileVariableList.add(componentVariable);
			}
		}
		
		communityComponent.getComponentList().setDashboardSections(saveDashboardVariableList);
		
		communityComponent.getComponentList().setMobileSections(saveMobileVariableList);

		componentRepository.save(communityComponent);

		List<MasterCommunityRole> masterCommunityRoleList = masterCommunityRoleRepository
				.findByCommunityId(communityId);

		for (MasterCommunityRole masterCommunityRole : masterCommunityRoleList) {

			if (masterCommunityRole.getComponentList() != null) {

				masterCommunityRole.getComponentList().setDashboardSections(saveDashboardVariableList);
				
				masterCommunityRole.getComponentList().setMobileSections(saveMobileVariableList);

				masterCommunityRoleRepository.save(masterCommunityRole);
			}
		}
	}

	private void hirarechyenableComponent(ComponentVariables componentVariable) {

		if (componentVariable.getChilds() != null && componentVariable.getChilds().size() > 0) {
			List<ComponentVariables> childVariableList = new ArrayList<ComponentVariables>();
			for (ComponentVariables childVariable : componentVariable.getChilds()) {
				if (!childVariable.getVisible()) {
					childVariable.setVisible(Boolean.TRUE);
				}
				if (childVariable.getChilds() != null && childVariable.getChilds().size() > 0)
					hirarechyenableComponent(childVariable);

				childVariableList.add(childVariable);

			}
			componentVariable.setChilds(childVariableList);
		}
	}

	@Override
	public List<CommunityListResponse> communityListForCloning(
			CommunityListForCloningRequest communityListForCloningRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getTemplatesByCommunityId method");

		try {
			if (Objects.nonNull(communityListForCloningRequest)) {

				List<Community> communityList = communityRepository.findAll();

				communityList.removeIf(community -> community.getId()
						.equalsIgnoreCase(communityListForCloningRequest.getCommunityId()));

				List<CommunityListResponse> communityResponseList = new ArrayList<CommunityListResponse>();

				for (Community community : communityList) {
					if (community.getIsactive()) {
						CommunityListResponse communityListResponse = new CommunityListResponse();
						communityListResponse.setCommunityId(community.getId());
						communityListResponse.setCommunityName(community.getName());
						communityListResponse.setTags(community.getTags());
						communityListResponse.setTemplateDescription(community.getTemplateDescription());
						communityListResponse.setImage(community.getImage());
						communityListResponse.setTemplateTitle(community.getTemplateTitle());
						communityResponseList.add(communityListResponse);
					}
				}
				return communityResponseList;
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
	public CloningDataListByCommunityIdResponse cloningDataListByCommunityId(
			CloningDataListByCommunityIdRequest cloningDataListByCommunityIdRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside cloningDataListByCommunityId method");

		try {
			if (Objects.nonNull(cloningDataListByCommunityIdRequest)) {

				List<ServiceDataForCloning> serviceListForCloning = serviceDataByCommunityId(
						cloningDataListByCommunityIdRequest, userDTO);

				List<SurveyDataForCloning> surveyListForCloning = surveyDataByCommunityId(
						cloningDataListByCommunityIdRequest, userDTO);

				List<AvatarDataForCloning> avatarListForCloning = avatarForCloning(cloningDataListByCommunityIdRequest,
						userDTO);

				List<ForumGroupDataForCloning> forumListForCloning = forumForCloning(
						cloningDataListByCommunityIdRequest, userDTO);

				List<ContentData> contentTypeForCloning = contentDataRepository
						.findDistinctContentTypeByCommunityIdAndLanguageId(
								cloningDataListByCommunityIdRequest.getCommunityId(),
								cloningDataListByCommunityIdRequest.getLanguageId());

				Set<String> contentList = new HashSet<String>();

				contentTypeForCloning.forEach(contentData -> contentList.add(contentData.getContentType()));

				// nearme is pending
				List<NearMeDataForCloning> nearmeListForCloning = new ArrayList<NearMeDataForCloning>();

				return new CloningDataListByCommunityIdResponse(contentList, serviceListForCloning,
						surveyListForCloning, avatarListForCloning, forumListForCloning, nearmeListForCloning);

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

	private List<ForumGroupDataForCloning> forumForCloning(
			CloningDataListByCommunityIdRequest cloningDataListByCommunityIdRequest, UserDTO userDTO) {

		List<ForumChat> listOfForumChatGroup = forumChatRepository.findByCommunityIdAndLanguageIdAndIsactive(
				cloningDataListByCommunityIdRequest.getCommunityId(),
				cloningDataListByCommunityIdRequest.getLanguageId().intValue(), Boolean.TRUE);

		List<ForumGroupDataForCloning> forumListForCloning = new ArrayList<ForumGroupDataForCloning>();

		for (ForumChat forumChat : listOfForumChatGroup) {
			ForumGroupDataForCloning forumGroupDataForCloning = new ForumGroupDataForCloning(forumChat.getId(),
					forumChat.getLabel());

			forumListForCloning.add(forumGroupDataForCloning);

		}
		return forumListForCloning;

	}

	private List<AvatarDataForCloning> avatarForCloning(
			CloningDataListByCommunityIdRequest cloningDataListByCommunityIdRequest, UserDTO userDTO) {

		List<MasterAvatar> avatarList = masterAvatarRepository
				.findByCommunityIdAndIsactive(cloningDataListByCommunityIdRequest.getCommunityId(), Boolean.TRUE);

		List<AvatarDataForCloning> avtaarListForCloning = new ArrayList<AvatarDataForCloning>();

		for (MasterAvatar masterAvatar : avatarList) {
			AvatarDataForCloning avatarDataForCloning = new AvatarDataForCloning(masterAvatar.getId(),
					masterAvatar.getNameOfAvatar(), masterAvatar.getUrlOfImage());

			avtaarListForCloning.add(avatarDataForCloning);

		}
		return avtaarListForCloning;
	}

	private List<SurveyDataForCloning> surveyDataByCommunityId(
			CloningDataListByCommunityIdRequest cloningDataListByCommunityIdRequest, UserDTO userDTO) {

		List<MasterSurvey> masterSurveyList = masterSurveyRepository
				.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
						cloningDataListByCommunityIdRequest.getCommunityId(),
						cloningDataListByCommunityIdRequest.getLanguageId());

		List<SurveyDataForCloning> surveyListCloning = new ArrayList<SurveyDataForCloning>();

		for (MasterSurvey masterSurvey : masterSurveyList) {

			SurveyDataForCloning surveyDataForCloning = new SurveyDataForCloning(masterSurvey.getSurveyId(),
					masterSurvey.getName());
			surveyListCloning.add(surveyDataForCloning);
		}

		return surveyListCloning;

	}

	private List<ServiceDataForCloning> serviceDataByCommunityId(
			CloningDataListByCommunityIdRequest cloningDataListByCommunityIdRequest, UserDTO userDTO) {

		List<MasterService> masterServiceList = masterServiceRepository
				.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
						cloningDataListByCommunityIdRequest.getCommunityId(),
						cloningDataListByCommunityIdRequest.getLanguageId());

		List<ServiceDataForCloning> serviceListCloning = new ArrayList<ServiceDataForCloning>();

		for (MasterService masterService : masterServiceList) {

			ServiceDataForCloning serviceDataForCloning = new ServiceDataForCloning(masterService.getServiceId(),
					masterService.getName());

			serviceListCloning.add(serviceDataForCloning);
		}

		return serviceListCloning;
	}

	@Override
	public String updateCommunityBranding(CommunityBrandingUpdateRequest communityBrandingUpdateRequest,
			UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside updateCommunityBranding method");
		try {

			if (communityBrandingRepository.existsByCommunityId(communityBrandingUpdateRequest.getCommunityId())) {

				CommunityBranding communityBranding = communityBrandingRepository
						.findByCommunityId(communityBrandingUpdateRequest.getCommunityId());

				communityBranding.setBrandingDetails(communityBrandingUpdateRequest.getBrandingDetails());
				
				communityBranding.setIsLogoVisible(communityBrandingUpdateRequest.getIsLogoVisible());
				
				communityBrandingRepository.save(communityBranding);

				return DashboardMessages.MSG_DASHBOARD_UPDATE_COMMUNITY;

			} else {

				CommunityBranding communityBranding = new CommunityBranding(
						SequenceGenerator.generateSequence(CommunityBranding.SEQUENCE_NAME),
						communityBrandingUpdateRequest.getCommunityId(),
						communityBrandingUpdateRequest.getBrandingDetails(),communityBrandingUpdateRequest.getIsLogoVisible(),LocalDateTime.now());

				communityBrandingRepository.save(communityBranding);
			}
			throw new NotFoundException(ErrorMessages.BAD_REQUEST);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetChannelListByCommunityIdResponse getChannelListByCommunityId(
			GetChannelListByCommunityIdRequest getChannelListByCommunityIdRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getChannelListByCommunityId method");
		try {
			String communityId = getChannelListByCommunityIdRequest.getCommunityId();
			CommunityChannelLinking communityChannelLinkingOpt = communityChannelLinkingRepository.findByCommunityId(communityId);

			if (communityChannelLinkingOpt != null) {
				CommunityChannelLinking communityChannelLinking = communityChannelLinkingOpt;
				List<MasterChannelType> masterChannelTypeList = masterChannelTypeRepository.findByIsactive(Boolean.TRUE);
				Set<Long> channelIdSet = masterChannelTypeList.stream().map(MasterChannelType::getId).collect(Collectors.toSet());

				List<ChannelDetails> channelDetailList = communityChannelLinking.getChannelDetails().stream()
						.filter(channelDetails -> channelIdSet.contains(channelDetails.getChannelId()))
						.collect(Collectors.toList());

				Community community = communityRepository.findById(communityId).orElseThrow(() -> new NotFoundException(ErrorMessages.DATA_NOT_FOUND));
				List<CommunityLanguageLinking> communityLanguageLinkingList = community.getCommunityLanguageLinking();

				if (communityChannelLinking.getLanguagesForVoiceBot() != null && !communityChannelLinking.getLanguagesForVoiceBot().isEmpty()) {
					communityLanguageLinkingList.forEach(languageLink -> {
						if (communityChannelLinking.getLanguagesForVoiceBot().contains(languageLink.getLanguageId())) {
							languageLink.setIsVoiceBotEnabled(Boolean.TRUE);
						}
					});
				}

				return new GetChannelListByCommunityIdResponse(communityId, channelDetailList, communityChannelLinking.getIsVoiceBotEnabled(), communityLanguageLinkingList);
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
	public String addChannelsForCommunityId(AddChannelsForCommunityIdRequest addChannelsForCommunityIdRequest,
			UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside addChannelsForCommunityId method");
		try {

			if (Objects.isNull(addChannelsForCommunityIdRequest)) {
				throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
			}


			CommunityChannelLinking communityChannelLinking = communityChannelLinkingRepository
				    .findByCommunityId(addChannelsForCommunityIdRequest.getCommunityId());

				if (communityChannelLinking == null) {
				    communityChannelLinking = new CommunityChannelLinking(
							SequenceGenerator.generateSequence(CommunityChannelLinking.SEQUENCE_NAME),
							addChannelsForCommunityIdRequest.getCommunityId());
				}

			communityChannelLinking.setChannelDetails(addChannelsForCommunityIdRequest.getChannelDetails());
			communityChannelLinking.setIsBotEnabled(addChannelsForCommunityIdRequest.getIsBotEnabled());
			communityChannelLinking.setIsRasaBotEnabled(addChannelsForCommunityIdRequest.getIsRasaBotEnabled());
			communityChannelLinking.setIsVoiceBotEnabled(addChannelsForCommunityIdRequest.getIsVoiceBotEnabled());
			communityChannelLinking.setLanguageUrlsForRasaBot(addChannelsForCommunityIdRequest.getLanguageUrlsForRasaBot());
			communityChannelLinking.setLanguagesForVoiceBot(addChannelsForCommunityIdRequest.getLanguagesForVoiceBot());
			communityChannelLinking.setRasaChannelDetails(addChannelsForCommunityIdRequest.getRasaChannelDetails());
			communityChannelLinking.setBotName(addChannelsForCommunityIdRequest.getBotName());
			communityChannelLinking.setIsWhatsAppBotEnabled(addChannelsForCommunityIdRequest.getIsWhatsAppBotEnabled());
			communityChannelLinking.setWhatsAppBotUrls(addChannelsForCommunityIdRequest.getWhatsAppBotUrls());
			communityChannelLinking.setCreatedDate(new Date());

			communityChannelLinkingRepository.save(communityChannelLinking);
			redisKeyUtils.delete(RedisKeyUtils.COMMUNITY_CHANNEL_CONFIGURATION_KEY, communityChannelLinking.getCommunityId());

			return DashboardMessages.MSG_DASHBOARD_CHANNEL_ADDITION_FOR_COMMUNITY;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String defineViewTypeForContentList(DefineViewTypeForContentListRequest defineViewTypeForContentListRequest,
			UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside defineViewTypeForContentList method");
		try {

			if (defineViewTypeForContentListRequest.getViewId() != null
					&& defineViewTypeForContentListRequest.getViewType() != null) {

				if (communityContentListRepository
						.existsByCommunityId(defineViewTypeForContentListRequest.getCommunityId())) {

					CommunityContentList communityContentList = communityContentListRepository
							.findByCommunityId(defineViewTypeForContentListRequest.getCommunityId());

					List<ContentType> typeList = new ArrayList<ContentType>();

					for (ContentType contentType : communityContentList.getContentTypeList()) {

						if (contentType.getContentId().intValue() == defineViewTypeForContentListRequest.getContentId()
								.intValue()) {
							contentType.setViewId(defineViewTypeForContentListRequest.getViewId());
							contentType.setViewType(defineViewTypeForContentListRequest.getViewType());
						}
						typeList.add(contentType);
					}

					communityContentList.setContentTypeList(typeList);

					communityContentListRepository.save(communityContentList);

				}

				return DashboardMessages.MSG_DASHBOARD_DEFINE_VIEWTYPE;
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
	public String saveCommunityChannelConfiguration(
			SaveCommunityChannelConfigurationRequest saveCommunityChannelConfigurationRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside saveCommunityChannelConfiguration method");
		try {

			if (Objects.nonNull(saveCommunityChannelConfigurationRequest)) {
				CommunityChannelLinking communityChannelLinking = new CommunityChannelLinking();

				if (communityChannelLinkingRepository
						.existsByCommunityId(saveCommunityChannelConfigurationRequest.getCommunityId())) {

					communityChannelLinking = communityChannelLinkingRepository
							.findByCommunityId(saveCommunityChannelConfigurationRequest.getCommunityId());

					if (saveCommunityChannelConfigurationRequest.getChannelDetails() != null)
						communityChannelLinking
								.setChannelDetails(saveCommunityChannelConfigurationRequest.getChannelDetails());

					if (saveCommunityChannelConfigurationRequest.getIsBotEnabled() != null)
						communityChannelLinking
								.setIsBotEnabled(saveCommunityChannelConfigurationRequest.getIsBotEnabled());

					if (saveCommunityChannelConfigurationRequest.getIsRasaBotEnabled() != null)
						communityChannelLinking
								.setIsRasaBotEnabled(saveCommunityChannelConfigurationRequest.getIsRasaBotEnabled());

					if (saveCommunityChannelConfigurationRequest.getIsVoiceBotEnabled() != null)
						communityChannelLinking
								.setIsVoiceBotEnabled(saveCommunityChannelConfigurationRequest.getIsVoiceBotEnabled());

					if (saveCommunityChannelConfigurationRequest.getLanguagesForVoiceBot() != null
							&& saveCommunityChannelConfigurationRequest.getLanguagesForVoiceBot().size() > 0)
						communityChannelLinking.setLanguagesForVoiceBot(
								saveCommunityChannelConfigurationRequest.getLanguagesForVoiceBot());

					if (saveCommunityChannelConfigurationRequest.getLanguageUrlsForRasaBot() != null
							&& saveCommunityChannelConfigurationRequest.getLanguageUrlsForRasaBot().size() > 0)
						communityChannelLinking.setLanguageUrlsForRasaBot(
								saveCommunityChannelConfigurationRequest.getLanguageUrlsForRasaBot());

					if (saveCommunityChannelConfigurationRequest.getGenderAsPerLanguageForRasaBot() != null
							&& saveCommunityChannelConfigurationRequest.getGenderAsPerLanguageForRasaBot().size() > 0)
						communityChannelLinking.setGenderAsPerLanguageForRasaBot(
								saveCommunityChannelConfigurationRequest.getGenderAsPerLanguageForRasaBot());

					if (saveCommunityChannelConfigurationRequest.getCmsDetails() != null)
						communityChannelLinking
								.setCmsDetailsForChannel(saveCommunityChannelConfigurationRequest.getCmsDetails());

					if (saveCommunityChannelConfigurationRequest.getServiceDetails() != null)
						communityChannelLinking.setServiceDetailsForChannel(
								saveCommunityChannelConfigurationRequest.getServiceDetails());

					if (saveCommunityChannelConfigurationRequest.getSurveyDetails() != null)
						communityChannelLinking.setSurveyDetailsForChannel(
								saveCommunityChannelConfigurationRequest.getSurveyDetails());

					if (saveCommunityChannelConfigurationRequest.getConfigurationType() != null)
						communityChannelLinking
								.setConfigurationType(saveCommunityChannelConfigurationRequest.getConfigurationType());

					if (saveCommunityChannelConfigurationRequest.getRasaChannelDetails() != null
							&& saveCommunityChannelConfigurationRequest.getRasaChannelDetails().size() > 0)
						communityChannelLinking.setRasaChannelDetails(
								saveCommunityChannelConfigurationRequest.getRasaChannelDetails());
					
					if(saveCommunityChannelConfigurationRequest.getBotName() != null)
						communityChannelLinking.setBotName(saveCommunityChannelConfigurationRequest.getBotName());
					
					if (saveCommunityChannelConfigurationRequest.getIsWhatsAppBotEnabled() != null)
						communityChannelLinking
								.setIsWhatsAppBotEnabled(saveCommunityChannelConfigurationRequest.getIsWhatsAppBotEnabled());
					
					if (saveCommunityChannelConfigurationRequest.getWhatsAppBotUrls()!= null
							&& saveCommunityChannelConfigurationRequest.getWhatsAppBotUrls().size() > 0)
						communityChannelLinking.setWhatsAppBotUrls(
								saveCommunityChannelConfigurationRequest.getWhatsAppBotUrls());

								
				} else {
					communityChannelLinking = new CommunityChannelLinking(
							SequenceGenerator.generateSequence(CommunityChannelLinking.SEQUENCE_NAME),
							saveCommunityChannelConfigurationRequest.getCommunityId(),
							saveCommunityChannelConfigurationRequest.getChannelDetails(),
							saveCommunityChannelConfigurationRequest.getLanguagesForVoiceBot() != null
									? saveCommunityChannelConfigurationRequest.getLanguagesForVoiceBot()
									: null,
							saveCommunityChannelConfigurationRequest.getLanguageUrlsForRasaBot() != null
									? saveCommunityChannelConfigurationRequest.getLanguageUrlsForRasaBot()
									: null,
							saveCommunityChannelConfigurationRequest.getGenderAsPerLanguageForRasaBot() != null
									? saveCommunityChannelConfigurationRequest.getGenderAsPerLanguageForRasaBot()
									: null,
							saveCommunityChannelConfigurationRequest.getIsBotEnabled() != null
									? saveCommunityChannelConfigurationRequest.getIsBotEnabled()
									: Boolean.TRUE,
							saveCommunityChannelConfigurationRequest.getIsRasaBotEnabled() != null
									? saveCommunityChannelConfigurationRequest.getIsRasaBotEnabled()
									: Boolean.FALSE,
							saveCommunityChannelConfigurationRequest.getIsVoiceBotEnabled() != null
									? saveCommunityChannelConfigurationRequest.getIsVoiceBotEnabled()
									: Boolean.FALSE,
							Boolean.TRUE,
							saveCommunityChannelConfigurationRequest.getCmsDetails() != null
									? saveCommunityChannelConfigurationRequest.getCmsDetails()
									: null,
							saveCommunityChannelConfigurationRequest.getServiceDetails() != null
									? saveCommunityChannelConfigurationRequest.getServiceDetails()
									: null,
							saveCommunityChannelConfigurationRequest.getSurveyDetails() != null
									? saveCommunityChannelConfigurationRequest.getSurveyDetails()
									: null,
							saveCommunityChannelConfigurationRequest.getConfigurationType() != null
									? saveCommunityChannelConfigurationRequest.getConfigurationType()
									: null,
							saveCommunityChannelConfigurationRequest.getRasaChannelDetails() != null
									? saveCommunityChannelConfigurationRequest.getRasaChannelDetails()
									: null,
							saveCommunityChannelConfigurationRequest.getBotName() != null
									? saveCommunityChannelConfigurationRequest.getBotName()
									: "LISA",
							saveCommunityChannelConfigurationRequest.getIsWhatsAppBotEnabled() != null
									? saveCommunityChannelConfigurationRequest.getIsWhatsAppBotEnabled()
									: Boolean.FALSE,
							saveCommunityChannelConfigurationRequest.getWhatsAppBotUrls() != null
									? saveCommunityChannelConfigurationRequest.getWhatsAppBotUrls()
									: null);

					communityChannelLinking.setCreatedDate(new Date());
				}
				// Save VAS configuration
				communityChannelLinking
						.setVASConfigDetails(saveCommunityChannelConfigurationRequest.getVasConfigDetails());
				communityChannelLinking.setLastModifiedDate(new Date());
				communityChannelLinking = communityChannelLinkingRepository.save(communityChannelLinking);
				// Delete data from redis
				//redisKeyUtils.delete(RedisKeyUtils.COMMUNITY_CHANNEL_CONFIGURATION_KEY,communityChannelLinking.getCommunityId());
				return DashboardMessages.MSG_DASHBOARD_CHANNEL_CONFIGURATION_FOR_COMMUNITY;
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
	public GetCommunityChannelConfigurationResponse getCommunityChannelConfiguration(
	        GetCommunityChannelConfigurationRequest request, UserDTO userDTO) {

	    if (!communityChannelLinkingRepository.existsByCommunityId(request.getCommunityId())) {
	        return null;
	    }

	    logger.info("CommunityServiceImpl - Fetching data for getCommunityChannelConfiguration()");

	    try {
	        CommunityChannelLinking channelLinking = communityChannelLinkingRepository
	                .findByCommunityId(request.getCommunityId());

	        Community community = communityRepository.findById(request.getCommunityId()).orElseThrow();
	        List<CommunityLanguageLinking> communityLanguageLinkingList = community.getCommunityLanguageLinking();

	        List<CommunityLanguageLinking> voicebotLanguageList = communityServiceHelper.processVoiceBotLanguages(channelLinking, communityLanguageLinkingList);

	        // Use voicebotLanguageList if it’s not empty, otherwise fallback to the original list
	        if (!voicebotLanguageList.isEmpty()) {
	            communityLanguageLinkingList = voicebotLanguageList;
	        }

	        return buildResponse(channelLinking, communityLanguageLinkingList);

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	

	private GetCommunityChannelConfigurationResponse buildResponse(
	        CommunityChannelLinking channelLinking, List<CommunityLanguageLinking> languageLinkingList) {

	    return new GetCommunityChannelConfigurationResponse(
	            channelLinking.getId(),
	            channelLinking.getCommunityId(),
	            channelLinking.getConfigurationType(),
	            channelLinking.getChannelDetails(),
	            channelLinking.getIsBotEnabled(),
	            channelLinking.getIsRasaBotEnabled(),
	            channelLinking.getIsVoiceBotEnabled(),
	            channelLinking.getIsBotEnabled(),
	            languageLinkingList,
	            channelLinking.getCmsDetailsForChannel(),
	            channelLinking.getServiceDetailsForChannel(),
	            channelLinking.getSurveyDetailsForChannel(),
	            channelLinking.getIsActive(),
	            channelLinking.getVASConfigDetails(),
	            channelLinking.getRasaChannelDetails(),
	            channelLinking.getBotName() != null ? channelLinking.getBotName() : "LISA"
	    );
	}

	

	@Override
	public List<Community> getAllCommunities() {

		logger.info("CommunityServiceImpl - Inside get all communities method");

		List<Community> communities = communityRepository.findAll();
		communities = communities.stream().sorted(Comparator.comparing(Community::getId).reversed())
				.collect(Collectors.toList());
		return communities.stream().limit(4).collect(Collectors.toList());

	}

	@Override
	public CommunityChannelLinking getCommunityChannelLinking(String communityId) {
		return communityChannelLinkingRepository.findByCommunityId(communityId);

	}

	@Override
	public List<Community> getAllCommunitiesForUssdCode(String serviceCode) {

		logger.info("CommunityServiceImpl - Inside get all communities method");
		List<CommunityChannelLinking> communityChannels = communityChannelLinkingRepository.findAll().stream()
				.filter(communityChannelLinking -> !communityChannelLinking.getVASConfigDetails().isEmpty())
				.filter(communityChannelLinking -> serviceCode.equals(
						communityChannelLinking.getVASConfigDetails().stream().findAny().get().getUssdServiceCode()))
				.collect(Collectors.toList());

		List<Community> communities = communityRepository.findAll().stream()
				.filter(community -> communityChannels.stream()
						.anyMatch(channel -> channel.getCommunityId().equals(community.getId())))
				.sorted(Comparator.comparing(Community::getId).reversed()).collect(Collectors.toList());

		return communities.stream().limit(4).collect(Collectors.toList());

	}

	@Override
	public String saveCommunityPaymentGatewayConfiguration(
			SaveCommunityPaymentGatewayConfigurationRequest saveCommunityPaymentGatewayConfigurationRequest,
			UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside saveCommunityChannelConfiguration method");
		try {

			if (Objects.nonNull(saveCommunityPaymentGatewayConfigurationRequest)) {
				CommunityPaymentGatewayLinking communityPaymentGatewayLinking = new CommunityPaymentGatewayLinking();

				if (communityPaymentGatewayLinkingRepository.existsByCommunityIdAndPaymentGatewayAndConfigurationType(
						saveCommunityPaymentGatewayConfigurationRequest.getCommunityId(),
						saveCommunityPaymentGatewayConfigurationRequest.getPaymentGateway(),
						saveCommunityPaymentGatewayConfigurationRequest.getConfigurationType())) {

					communityPaymentGatewayLinking = communityPaymentGatewayLinkingRepository
							.findByCommunityIdAndPaymentGatewayAndConfigurationType(
									saveCommunityPaymentGatewayConfigurationRequest.getCommunityId(),
									saveCommunityPaymentGatewayConfigurationRequest.getPaymentGateway(),
									saveCommunityPaymentGatewayConfigurationRequest.getConfigurationType());

					if (saveCommunityPaymentGatewayConfigurationRequest.getMpesaAuth() != null)
						communityPaymentGatewayLinking
								.setMpesaAuth(saveCommunityPaymentGatewayConfigurationRequest.getMpesaAuth());

					if (saveCommunityPaymentGatewayConfigurationRequest.getMpesaClientKey() != null)
						communityPaymentGatewayLinking
								.setMpesaClientKey(saveCommunityPaymentGatewayConfigurationRequest.getMpesaClientKey());

					if (saveCommunityPaymentGatewayConfigurationRequest.getMpesaClientSecret() != null)
						communityPaymentGatewayLinking.setMpesaClientSecret(
								saveCommunityPaymentGatewayConfigurationRequest.getMpesaClientSecret());

					if (saveCommunityPaymentGatewayConfigurationRequest.getMpesaAuthenticationURL() != null)
						communityPaymentGatewayLinking.setMpesaAuthenticationURL(
								saveCommunityPaymentGatewayConfigurationRequest.getMpesaAuthenticationURL());

					if (saveCommunityPaymentGatewayConfigurationRequest.getContenttype() != null)
						communityPaymentGatewayLinking
								.setContenttype(saveCommunityPaymentGatewayConfigurationRequest.getContenttype());

					if (saveCommunityPaymentGatewayConfigurationRequest.getMpesaPaymentURL() != null)
						communityPaymentGatewayLinking.setMpesaPaymentURL(
								saveCommunityPaymentGatewayConfigurationRequest.getMpesaPaymentURL());

					if (saveCommunityPaymentGatewayConfigurationRequest.getMpesaShortCode() != null)
						communityPaymentGatewayLinking
								.setMpesaShortCode(saveCommunityPaymentGatewayConfigurationRequest.getMpesaShortCode());

					if (saveCommunityPaymentGatewayConfigurationRequest.getMpesaCredentials() != null)
						communityPaymentGatewayLinking.setMpesaCredentials(
								saveCommunityPaymentGatewayConfigurationRequest.getMpesaCredentials());

					if (saveCommunityPaymentGatewayConfigurationRequest.getMpesaInitiatorName() != null)
						communityPaymentGatewayLinking.setMpesaInitiatorName(
								saveCommunityPaymentGatewayConfigurationRequest.getMpesaInitiatorName());

					if (saveCommunityPaymentGatewayConfigurationRequest.getMpesaResultURL() != null)
						communityPaymentGatewayLinking
								.setMpesaResultURL(saveCommunityPaymentGatewayConfigurationRequest.getMpesaResultURL());

					if (saveCommunityPaymentGatewayConfigurationRequest.getMpesaTimeoutURL() != null)
						communityPaymentGatewayLinking.setMpesaTimeoutURL(
								saveCommunityPaymentGatewayConfigurationRequest.getMpesaTimeoutURL());

					if (saveCommunityPaymentGatewayConfigurationRequest.getResponseMessage() != null)
						communityPaymentGatewayLinking.setResponseMessage(
								saveCommunityPaymentGatewayConfigurationRequest.getResponseMessage());

				} else {
					communityPaymentGatewayLinking = new CommunityPaymentGatewayLinking(
							SequenceGenerator.generateSequence(CommunityPaymentGatewayLinking.SEQUENCE_NAME),
							saveCommunityPaymentGatewayConfigurationRequest.getCommunityId(),
							saveCommunityPaymentGatewayConfigurationRequest.getConfigurationType(),
							saveCommunityPaymentGatewayConfigurationRequest.getPaymentGateway() != null
									? saveCommunityPaymentGatewayConfigurationRequest.getPaymentGateway()
									: null,
							saveCommunityPaymentGatewayConfigurationRequest.getMpesaAuth() != null
									? saveCommunityPaymentGatewayConfigurationRequest.getMpesaAuth()
									: null,
							saveCommunityPaymentGatewayConfigurationRequest.getMpesaClientKey() != null
									? saveCommunityPaymentGatewayConfigurationRequest.getMpesaClientKey()
									: null,
							saveCommunityPaymentGatewayConfigurationRequest.getMpesaClientSecret() != null
									? saveCommunityPaymentGatewayConfigurationRequest.getMpesaClientSecret()
									: null,
							saveCommunityPaymentGatewayConfigurationRequest.getMpesaAuthenticationURL() != null
									? saveCommunityPaymentGatewayConfigurationRequest.getMpesaAuthenticationURL()
									: null,
							saveCommunityPaymentGatewayConfigurationRequest.getContenttype() != null
									? saveCommunityPaymentGatewayConfigurationRequest.getContenttype()
									: null,
							saveCommunityPaymentGatewayConfigurationRequest.getMpesaPaymentURL() != null
									? saveCommunityPaymentGatewayConfigurationRequest.getMpesaPaymentURL()
									: null,
							saveCommunityPaymentGatewayConfigurationRequest.getMpesaShortCode() != null
									? saveCommunityPaymentGatewayConfigurationRequest.getMpesaShortCode()
									: null,
							saveCommunityPaymentGatewayConfigurationRequest.getMpesaCredentials() != null
									? saveCommunityPaymentGatewayConfigurationRequest.getMpesaCredentials()
									: null,
							saveCommunityPaymentGatewayConfigurationRequest.getMpesaInitiatorName() != null
									? saveCommunityPaymentGatewayConfigurationRequest.getMpesaInitiatorName()
									: null,
							saveCommunityPaymentGatewayConfigurationRequest.getMpesaResultURL() != null
									? saveCommunityPaymentGatewayConfigurationRequest.getMpesaResultURL()
									: null,
							saveCommunityPaymentGatewayConfigurationRequest.getMpesaTimeoutURL() != null
									? saveCommunityPaymentGatewayConfigurationRequest.getMpesaTimeoutURL()
									: null,
							saveCommunityPaymentGatewayConfigurationRequest.getResponseMessage() != null
									? saveCommunityPaymentGatewayConfigurationRequest.getResponseMessage()
									: null);

				}
				communityPaymentGatewayLinking = communityPaymentGatewayLinkingRepository
						.save(communityPaymentGatewayLinking);

				return DashboardMessages.MSG_DASHBOARD_PAYMENT_GATEWAY_CONFIGURATION_FOR_COMMUNITY;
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
	public List<GetCommunityListResponse> getCommunityList(UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getCommunityChannelConfiguration method");

		try {

			List<Community> communities = communityRepository.findAllByOrderByIdAsc();

			List<GetCommunityListResponse> communityList = new ArrayList<GetCommunityListResponse>();

			for (Community community : communities) {

				GetCommunityListResponse getCommunityListResponse = new GetCommunityListResponse(community.getId(),
						community.getName(),
						community.getCommunityType() != null ? community.getCommunityType() : null);
				communityList.add(getCommunityListResponse);

			}
			return communityList;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetCommunityPaymentGatewayConfigurationResponse getCommunityPaymentGatewayConfiguration(
			GetCommunityPaymentGatewayConfigurationRequest getCommunityPaymentGatewayConfigurationRequest,
			UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getCommunityPaymentGatewayConfiguration method");
		try {

			if (communityPaymentGatewayLinkingRepository.existsByCommunityIdAndPaymentGatewayAndConfigurationType(
					getCommunityPaymentGatewayConfigurationRequest.getCommunityId(),
					getCommunityPaymentGatewayConfigurationRequest.getPaymentGateway(),
					getCommunityPaymentGatewayConfigurationRequest.getConfigurationType())) {

				CommunityPaymentGatewayLinking communityPaymentGatewayLinking = communityPaymentGatewayLinkingRepository
						.findByCommunityIdAndPaymentGatewayAndConfigurationType(
								getCommunityPaymentGatewayConfigurationRequest.getCommunityId(),
								getCommunityPaymentGatewayConfigurationRequest.getPaymentGateway(),
								getCommunityPaymentGatewayConfigurationRequest.getConfigurationType());

				return new GetCommunityPaymentGatewayConfigurationResponse(communityPaymentGatewayLinking.getId(),
						communityPaymentGatewayLinking.getCommunityId(),
						communityPaymentGatewayLinking.getConfigurationType(),
						communityPaymentGatewayLinking.getPaymentGateway(),
						communityPaymentGatewayLinking.getMpesaAuth(),
						communityPaymentGatewayLinking.getMpesaClientKey(),
						communityPaymentGatewayLinking.getMpesaClientSecret(),
						communityPaymentGatewayLinking.getMpesaAuthenticationURL(),
						communityPaymentGatewayLinking.getContenttype(),
						communityPaymentGatewayLinking.getMpesaPaymentURL(),
						communityPaymentGatewayLinking.getMpesaShortCode(),
						communityPaymentGatewayLinking.getMpesaCredentials(),
						communityPaymentGatewayLinking.getMpesaInitiatorName(),
						communityPaymentGatewayLinking.getMpesaResultURL(),
						communityPaymentGatewayLinking.getMpesaTimeoutURL(),
						communityPaymentGatewayLinking.getResponseMessage());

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
	public String saveCommunityTemplateList(SaveCommunityTemplateRequest saveCommunityTemplateRequest,
			UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside defaultTemplateLinking method");
		try {
			CommunityTemplateLinking communityTemplateLinking = new CommunityTemplateLinking();

			if (communityTemplateLinkingRepository.existsByCommunityId(saveCommunityTemplateRequest.getCommunityId())) {
				communityTemplateLinking = communityTemplateLinkingRepository
						.findByCommunityId(saveCommunityTemplateRequest.getCommunityId());
			} else {
				communityTemplateLinking.setId(SequenceGenerator.generateSequence(CommunityTemplateLinking.SEQUENCE_NAME));
			}
			communityTemplateLinking.setCommunityId(saveCommunityTemplateRequest.getCommunityId());

			if (saveCommunityTemplateRequest.getTemplateList().size() != 0)
				communityTemplateLinking.setTemplateList(saveCommunityTemplateRequest.getTemplateList());

			communityTemplateLinking.setIsactive(saveCommunityTemplateRequest.getIsActive());

			communityTemplateLinkingRepository.save(communityTemplateLinking);

			return DashboardMessages.MSG_DASHBOARD_COMMUNITY_TEMPLATE_SAVE;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String saveCommunitySupportList(SaveCommunitySupportRequest saveCommunitySupportRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside saveCommunitySupportList method");
		try {

			if (communitySupportRepository.existsByCommunityId(saveCommunitySupportRequest.getCommunityId()))
				communitySupportRepository.deleteByCommunityId(saveCommunitySupportRequest.getCommunityId());

			List<CommunitySupportLinking> supportLinkingList = new ArrayList<CommunitySupportLinking>();

			for (CommunityCaseSupport communityCaseSupport : saveCommunitySupportRequest.getSupportList()) {

				CommunitySupportLinking communitySupportLinking = new CommunitySupportLinking(
						SequenceGenerator.generateSequence(CommunitySupportLinking.SEQUENCE_NAME),
						saveCommunitySupportRequest.getCommunityId(), communityCaseSupport.getSupportId(),
						communityCaseSupport.getSupportName(), communityCaseSupport.getSupportDescription());
				supportLinkingList.add(communitySupportLinking);
			}

			communitySupportRepository.saveAll(supportLinkingList);

			return DashboardMessages.SAVE_COMMUNITY_SUPPORT;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String saveCommunityCategoryList(SaveCommunityCategoryRequest saveCommunityCategoryRequest,
			UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside saveCommunityCategoryList method");
		try {

			if (communityCategoryRepository.existsByCommunityId(saveCommunityCategoryRequest.getCommunityId()))
				communityCategoryRepository.deleteByCommunityId(saveCommunityCategoryRequest.getCommunityId());

			List<CommunityCategoryLinking> categoryLinkingList = new ArrayList<CommunityCategoryLinking>();

			for (CommunityCaseCategory communityCaseCategory : saveCommunityCategoryRequest.getCategoryList()) {

				CommunityCategoryLinking communityCategoryLinking = new CommunityCategoryLinking(
						SequenceGenerator.generateSequence(CommunityCategoryLinking.SEQUENCE_NAME),
						saveCommunityCategoryRequest.getCommunityId(), communityCaseCategory.getCategoryId(),
						communityCaseCategory.getCategoryName(), communityCaseCategory.getCategoryDescription());
				categoryLinkingList.add(communityCategoryLinking);
			}

			communityCategoryRepository.saveAll(categoryLinkingList);

			return DashboardMessages.SAVE_COMMUNITY_CATEGORY;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<CommunityCategoryLinkingDTO> getCommunityCategoryList(
			GetCommunityCategoryListRequest getCommunityCategoryListRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getCommunityCategoryList method");
		try {

			if (communityCategoryRepository.existsByCommunityId(getCommunityCategoryListRequest.getCommunityId())) {

				List<CommunityCategoryLinking> categoryLinking = communityCategoryRepository
						.findByCommunityId(getCommunityCategoryListRequest.getCommunityId());

				List<CommunityCategoryLinkingDTO> responseList = new ArrayList<CommunityCategoryLinkingDTO>();
				for (CommunityCategoryLinking category : categoryLinking) {

					CommunityCategoryLinkingDTO communityCategoryLinkingDTO = new CommunityCategoryLinkingDTO(
							category.getId(), category.getCommunityId(), category.getCategoryId(),
							category.getCategoryName(), category.getCategoryDescription());
					responseList.add(communityCategoryLinkingDTO);
				}
				return responseList;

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
	public List<CommunitySupportLinkingDTO> getCommunitySupportList(
			GetCommunitySupportListRequest getCommunitySupportListRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getCommunitySupportList method");
		try {

			if (communitySupportRepository.existsByCommunityId(getCommunitySupportListRequest.getCommunityId())) {

				List<CommunitySupportLinking> supportLinking = communitySupportRepository
						.findByCommunityId(getCommunitySupportListRequest.getCommunityId());

				List<CommunitySupportLinkingDTO> responseList = new ArrayList<CommunitySupportLinkingDTO>();
				for (CommunitySupportLinking support : supportLinking) {

					CommunitySupportLinkingDTO communitySupportLinkingDTO = new CommunitySupportLinkingDTO(
							support.getId(), support.getCommunityId(), support.getSupportId(), support.getSupportName(),
							support.getSupportDescription());

					responseList.add(communitySupportLinkingDTO);
				}
				return responseList;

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
	public CommunityDetailsResponse getCommunityAndBrandingDetails(CommunityDetailsRequest communityDetailsRequest,
			UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside getCommunityDetails method");
		try {
			Community community = communityRepository.findById(communityDetailsRequest.getId()).get();

			 Query locationQuery = new Query(Criteria.where("communityId").is(communityDetailsRequest.getId()));
		        List<MasterCountryCommunitywise> countries = mongoTemplate.find(locationQuery, MasterCountryCommunitywise.class);
		        List<String> countryNames = countries.stream()
		                                             .map(MasterCountryCommunitywise::getCountryname)
		                                             .collect(Collectors.toList());
			
			if (Objects.nonNull(community))
				return new CommunityDetailsResponse(community.getId(), community.getName(), community.getEmail(),
						community.getProject(), community.getCommunityType(), community.getSummary(),
						community.getCommunityLanguageLinking(), community.getDefaultMapView(),
						community.getHelpDeskNo(), community.getLogo(), community.getRegistrationMode(),
						community.getCommunityVersion(),
						community.getCommunityMobileUrl() != null ? community.getCommunityMobileUrl() : null,
						community.getCreatedDate(), community.getLastModifiedDate(),
						communityBrandingRepository.findByCommunityId(communityDetailsRequest.getId()),
						community.getDefaultLocation(), community.getLatitude(), community.getLongitude(),
						community.getTimezone() != null ? community.getTimezone() : null,community.getIsactive()!=null ? community.getIsactive() : Boolean.FALSE,
						community.getSchedulerFlag()!=null?community.getSchedulerFlag():Boolean.FALSE,
						community.getLocationMappedCommunity() !=null ? community.getLocationMappedCommunity() : null,
								community.getAdditionalContent() !=null ? community.getAdditionalContent() : null,
						community.getCacheProvider() !=null ? community.getCacheProvider() : null,
						community.getFromCache() !=null ? community.getFromCache() : null,
						community.getEnableEscalation() != null ? community.getEnableEscalation():null,
						countryNames
						);

			throw new NotFoundException(ErrorMessages.INTERNAL_SERVER);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public CommunityTemplateLinkingDTO getMasterAndTemplatesByCommunityId(
			GetTemplatesByCommunityIdRequest getTemplatesByCommunityIdRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getTemplatesByCommunityId method");

		try {

			CommunityTemplateLinking CommunityTemplateLinking = communityTemplateLinkingRepository
					.findByCommunityId(getTemplatesByCommunityIdRequest.getCommunityId());

			if (CommunityTemplateLinking == null)
				throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);

			CommunityTemplateLinkingDTO communityTemplateLinkingDTO = new CommunityTemplateLinkingDTO(
					CommunityTemplateLinking.getId(), CommunityTemplateLinking.getCommunityId(),
					CommunityTemplateLinking.getTemplateList(), masterTemplateRepository.findAll());

			return communityTemplateLinkingDTO;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public void saveDefaultLocation(GeoLocation location) {

		logger.info("CommunityServiceImpl - Inside getTemplatesByCommunityId method");

		try {
			Community community = communityRepository.findById(location.getCommunityId()).get();
			if (community != null) {
				String defaultLocation = getLatLongPositions(location.getLatitude() + "," + location.getLongitude());
				if (defaultLocation != null) {
					community.setDefaultLocation(defaultLocation);
					save(community);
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

	public String getLatLongPositions(String latlng) throws Exception {
		int responseCode = 0;
		String api = "https://maps.googleapis.com/maps/api/geocode/xml?latlng=" + URLEncoder.encode(latlng, "UTF-8")
				+ "&sensor=false&key=AIzaSyAnG5oSTa8QUz3zRTYv1plcUdNcVAVKf3Y";
		URL url = new URL(api);
		HttpURLConnection httpConnection = (HttpURLConnection) url.openConnection();
		httpConnection.connect();
		responseCode = httpConnection.getResponseCode();
		if (responseCode == 200) {
			DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();

			org.w3c.dom.Document document = builder.parse(httpConnection.getInputStream());
			XPathFactory xPathfactory = XPathFactory.newInstance();
			XPath xpath = xPathfactory.newXPath();
			XPathExpression expr = xpath.compile("/GeocodeResponse/status");
			String status = (String) expr.evaluate(document, XPathConstants.STRING);
			if ("OK".equals(status)) {
				expr = xpath.compile("//formatted_address");
				String address = (String) expr.evaluate(document, XPathConstants.STRING);
				// expr = xpath.compile("//geometry/location/lng");
				// String longitude = (String) expr.evaluate(document, XPathConstants.STRING);
				return address;
			} else {
				return null;
			}
		}
		return null;
	}

	@Override
	public List<CommunityListResponse> getBotConfigComminities() {

		logger.info("CommunityServiceImpl - Inside saveDefaultLocation method");
		List<CommunityListResponse> communityList = new ArrayList<>();
		try {
			// get bot configured communities
			List<CommunityChannelLinking> communityLinking = communityChannelLinkingRepository
					.findByIsActiveIsTrueAndIsBotEnabledIsTrue();
			// collect community ids
			Set<String> communityIds = new HashSet<String>();
			communityLinking.forEach(comChannelLink -> {
				if (comChannelLink.getLanguageUrlsForRasaBot() != null
						&& comChannelLink.getLanguageUrlsForRasaBot().size() > 0) {
					communityIds.add(comChannelLink.getCommunityId());

				}
			});
			// Get communities
			List<Community> communities = communityRepository.findByIdIn(communityIds);
			communities.forEach(community -> {
				communityList.add(new CommunityListResponse(community.getId(), community.getName()));
				System.out.println("communityId " + community.getId() + "Name " + community.getName());
			});
			return communityList;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<CommunityLanguageLinking> getCommunityLinkedLanguages(String communityId) {

		logger.info("CommunityServiceImpl - Inside getCommunityWiseLanguageRequest method");

		try {
			Community community = communityRepository.findById(communityId).get();

			if (!Objects.isNull(community))
				return community.getCommunityLanguageLinking();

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
	public OverviewResponse getOverviewResponse(GetUserCountForDashboardRequest getDetailsOfDashboardRequest,
			UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside getUserCountForDashboard method");
		try {
			OverviewResponse overviewResponse = new OverviewResponse();
			if (getDetailsOfDashboardRequest.getLanguageId() == null)
				getDetailsOfDashboardRequest.setLanguageId(1);
			if (getDetailsOfDashboardRequest.getCommunityId() != null) {

				CommunityChannelLinking linkedChannels = communityChannelLinkingRepository
						.findByCommunityId(getDetailsOfDashboardRequest.getCommunityId());
				List<CaseSetForService> listOfCaseSetForService = caseSetServiceRepository
						.findByCommunityIdAndIsActiveTrueOrderByServiceId(getDetailsOfDashboardRequest.getCommunityId());

				List<MasterChannelType> masterChannelTypes = masterChannelTypeRepository.findAll();
				Set<Long> userIds = new HashSet<>();
				List<MasterService> masterServices = masterServiceRepository
						.findByCommunityIdAndLanguageIdAndIsActiveTrue(getDetailsOfDashboardRequest.getCommunityId(),
								Long.valueOf(getDetailsOfDashboardRequest.getLanguageId()));
				listOfCaseSetForService.forEach(caseSetService -> {
					if (caseSetService.getUserId() != null)
						userIds.add(caseSetService.getUserId());
				});

				// get users for given community
				List<User> users = userRepository
						.findByCommunityIdAndIsActiveTrue(getDetailsOfDashboardRequest.getCommunityId());
				overviewResponse.setNumberOfUsersWhoRaiseCase(userIds.size());
				long applicantCount = users.stream().filter(user -> "Applicant".equalsIgnoreCase(user.getRoleType()))
						.count();

				long guestCount = users.stream().filter(user -> "GuestUser".equalsIgnoreCase(user.getRoleType()))
						.count();

				long patientCount = users.stream().filter(user -> "Patient".equalsIgnoreCase(user.getRoleType()))
						.count();
				
				long MDRTBCount = users.stream().filter(user -> "MDR-TB".equalsIgnoreCase(user.getRoleType())).count(); //pakistan specific roletype
						
				
				long DSTBCount = users.stream().filter(user -> "DS-TB".equalsIgnoreCase(user.getRoleType())) .count(); //pakistan specific roletype
						
				

				// filter applicants
				overviewResponse.setNumberOfApplicants(applicantCount+ DSTBCount + MDRTBCount);
				overviewResponse.setNumberOfGuestUsers(guestCount);
				overviewResponse.setNumberOfApplicantAndGuestUsers(applicantCount + guestCount + patientCount + DSTBCount + MDRTBCount);
				overviewResponse.setNumberOfForumChatUsers(users
						.stream().filter(
								user -> user.getRoleType() != null
										&& Constants.APPLICANT_ROLE_TYPE.contains(user.getRoleType())
										&& user.getForumDetails() != null
										&& user.getForumDetails().stream()
												.anyMatch(ForumApprovalDetails::getForumChatApproval))
						.count());
				List<ChannelSpecificCount> channelSpecificCountList = new ArrayList<ChannelSpecificCount>();

				if (linkedChannels != null && linkedChannels.getChannelDetails().size() > 0) {

					for (ChannelDetails channelDetails : linkedChannels.getChannelDetails()) {

						ChannelSpecificCount channelSpecificCounts = new ChannelSpecificCount();
						Optional<MasterChannelType> masterChannelTypeOpt = masterChannelTypes.stream()
								.filter(masterChannel -> channelDetails.getChannelName().toLowerCase()
										.equalsIgnoreCase(masterChannel.getChannelName().toLowerCase()))
								.findAny();
						if (masterChannelTypeOpt.isPresent()) {
							MasterChannelType masterChannelType = masterChannelTypeOpt.get();
//							if ("whatsapp".contains(masterChannelType.getChannelName().toLowerCase())
//									|| "ivr".contains(masterChannelType.getChannelName().toLowerCase())) {
							// code commented because of user registration count is wrong
							
							if ("ivr".contains(masterChannelType.getChannelName().toLowerCase())) {
								channelSpecificCounts.setChannelCount(users.stream().filter(user -> user
										.getCommunicationDetailLst() != null
										&& user.getCommunicationDetailLst().stream().anyMatch(
												channelCount -> channelCount.getChannel() != null && masterChannelType
														.getChannelName().toLowerCase()
														.equalsIgnoreCase(channelCount.getChannel().toLowerCase())))
										.count());

							} else
								channelSpecificCounts.setChannelCount(users.stream()
										.filter(user -> user.getCommunicationDetails() != null
												&& user.getCommunicationDetails().getChannel() != null
												&& masterChannelType.getChannelName().toLowerCase().equalsIgnoreCase(
														user.getCommunicationDetails().getChannel().toLowerCase()))
										.count());

							channelSpecificCounts.setChannelType(masterChannelType.getChannelType());
							channelSpecificCounts.setChannelName(masterChannelType.getChannelName());
							channelSpecificCounts.setChannelShortName(masterChannelType.getChannelShortName());

							channelSpecificCountList.add(channelSpecificCounts);
						}
					}
					overviewResponse.setChannelSpecificUserCount(channelSpecificCountList);
				}
				overviewResponse.setRegistrationInfoAnalysis(registrationInfoAnalysis(getDetailsOfDashboardRequest));  //RegistrationInfo Response Counters

				// Service related count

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
				Map<String, GetServiceInfoForDashboardUsingCommunityIdResponse> serviceDashBoardMap = new HashMap<String, GetServiceInfoForDashboardUsingCommunityIdResponse>();

				if (countMap.size() > 0) {
					for (Entry<String, GetServiceInfoForDashboardUsingCommunityIdResponse> entry : countMap
							.entrySet()) {

						String[] arrOfStr = entry.getKey().split("_");
						if (serviceDashBoardMap.containsKey(arrOfStr[0])) {
							GetServiceInfoForDashboardUsingCommunityIdResponse getServiceInfoForDashboardUsingCommunityIdResponse = entry
									.getValue();
							getServiceInfoForDashboardUsingCommunityIdResponse.setNumberOfUsers(
									getServiceInfoForDashboardUsingCommunityIdResponse.getNumberOfUsers()
											+ serviceDashBoardMap.get(arrOfStr[0]).getNumberOfUsers());
							serviceDashBoardMap.put(arrOfStr[0], getServiceInfoForDashboardUsingCommunityIdResponse);
						} else
							serviceDashBoardMap.put(arrOfStr[0], entry.getValue());

					}
				}
				overviewResponse.setGetServiceInfoForDashboardUsingCommunityIdResponse(
						serviceDashBoardMap.values().stream().collect(Collectors.toList()));
				
				List<CaseSetSurvey> surveys = new ArrayList<CaseSetSurvey>();
				
				try {
//					surveys = caseSetSurveyRepository
//							.findByCommunityIdAndIsActiveTrue(getDetailsOfDashboardRequest.getCommunityId());
					surveys = caseSetSurveyRepository
							.findByCommunityIdAndIsActiveTrueAndUserIdNotNull(getDetailsOfDashboardRequest.getCommunityId());
				} catch (Exception e) {
					surveys = new ArrayList<CaseSetSurvey>();
				}

				 

				if (surveys != null || surveys.size() > 0) {
					Map<Object, Object> mapCount = surveys.stream()
							.collect(Collectors.groupingBy(
									p -> Arrays.asList(p.getSurveyId(), p.getSurveyName(), p.getUserId()),
									Collectors.collectingAndThen(Collectors.toSet(), Set::size)));

					List<Object> mapList = mapCount.keySet().stream().collect(Collectors.toCollection(ArrayList::new));
					mapList.forEach(obj -> {
						String outValue = obj.toString().substring(1, obj.toString().length() - 1);
						List<String> list = Pattern.compile(",").splitAsStream(outValue).collect(Collectors.toList());
						GetSurveyDashboardUsingCommunityIdRequest request = overviewResponse.getResponseList().stream()
								.filter(l -> Long.parseLong(list.get(0)) == l.getSurveyId()).findAny().orElse(null);
						if (request == null) {
							request = new GetSurveyDashboardUsingCommunityIdRequest();
							request.setNumberOfUsers(Long.parseLong("1"));
							request.setSurveyId(Long.parseLong(list.get(0)));
							request.setSurveyName(list.get(1));
							overviewResponse.getResponseList().add(request);
						} else
							request.setNumberOfUsers(request.getNumberOfUsers() + 1);

					});
				}

				Long totalCount = surveys != null ? Long.valueOf(surveys.size()) : 0L;

				Long countByLanguageId = surveys.stream().filter(survey -> Long
						.valueOf(getDetailsOfDashboardRequest.getLanguageId()).equals(survey.getLanguageId())).count();

				List<MasterSurvey> masterSurveyList = masterSurveyRepository
						.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
								getDetailsOfDashboardRequest.getCommunityId(),
								Long.valueOf(getDetailsOfDashboardRequest.getLanguageId()));

				List<SurveySpecificCount> surveySpecificCountList = new ArrayList<SurveySpecificCount>();

				for (MasterSurvey masterSurvey : masterSurveyList) {

					SurveySpecificCount surveySpecificCount = new SurveySpecificCount();
					Long surveyResponseCount = surveys.stream()
							.filter(survey -> masterSurvey.getSurveyId().equals(survey.getSurveyId())).count();

					Long languageSpecficResponseCount = surveys.stream()
							.filter(survey -> masterSurvey.getSurveyId().equals(survey.getSurveyId())
									&& Long.valueOf(getDetailsOfDashboardRequest.getLanguageId())
											.equals(survey.getLanguageId()))
							.count();

					channelSpecificCountList = new ArrayList<ChannelSpecificCount>();

					if (linkedChannels != null && linkedChannels.getChannelDetails() != null
							&& linkedChannels.getChannelDetails().size() > 0) {
						for (ChannelDetails channelDetails : linkedChannels.getChannelDetails()) {

							ChannelSpecificCount channelSpecificCounts = new ChannelSpecificCount();

							Long channelResponseCount = 0l;

							Optional<MasterChannelType> masterChannelTypeOpt = masterChannelTypes.stream()
									.filter(masterChannel -> channelDetails.getChannelName().toLowerCase()
											.equalsIgnoreCase(masterChannel.getChannelName().toLowerCase()))
									.findAny();
							if (masterChannelTypeOpt.isPresent()) {
								MasterChannelType masterChannelType = masterChannelTypeOpt.get();

								channelSpecificCounts.setChannelCount(surveys.stream()
										.filter(survey -> masterSurvey.getSurveyId().equals(survey.getSurveyId())
												&& survey.getCommunicationDetails() != null
												&& survey.getCommunicationDetails().getChannel() != null
												&& masterChannelType.getChannelName().toLowerCase().contains(
														survey.getCommunicationDetails().getChannel().toLowerCase()))
										.count());

								channelSpecificCounts.setChannelType(masterChannelType.getChannelType());
								channelSpecificCounts.setChannelName(masterChannelType.getChannelName());
								channelSpecificCounts.setChannelShortName(masterChannelType.getChannelShortName());

								channelSpecificCountList.add(channelSpecificCounts);
							}
						}
					}
					surveySpecificCount.setSurveyId(masterSurvey.getSurveyId());
					surveySpecificCount.setSurveyName(masterSurvey.getName());
					surveySpecificCount.setLanguageId(Long.valueOf(getDetailsOfDashboardRequest.getLanguageId()));
					surveySpecificCount.setTotalResponseCount(surveyResponseCount);
					surveySpecificCount.setLanguageSpecificResponseCount(languageSpecficResponseCount);
					surveySpecificCount.setChannelSpecficCount(channelSpecificCountList);
					surveySpecificCountList.add(surveySpecificCount);
				}
				overviewResponse.setGetSurveyCountAnanlysisResponse(
						new GetSurveyCountAnanlysisResponse(getDetailsOfDashboardRequest.getCommunityId(), totalCount,
								countByLanguageId, surveySpecificCountList));

				totalCount = listOfCaseSetForService != null ? Long.valueOf(listOfCaseSetForService.size()) : 0L;
				List<MasterCaseStatus> masterCaseStatusList = masterCaseStatusRepository.findByIsactive(Boolean.TRUE);

				countByLanguageId = listOfCaseSetForService.stream().filter(service -> Long
						.valueOf(getDetailsOfDashboardRequest.getLanguageId()).equals(service.getLanguageId())).count();

				List<ServiceSpecificCount> serviceSpecificCountList = new ArrayList<ServiceSpecificCount>();

				for (MasterService masterService : masterServices) {

					ServiceSpecificCount serviceSpecificCount = new ServiceSpecificCount();

					Long serviceResponseCount = listOfCaseSetForService.stream()
							.filter(service -> masterService.getServiceId().equals(service.getServiceId())).count();

					Long languageSpecficResponseCount = listOfCaseSetForService.stream()
							.filter(survey -> masterService.getServiceId().equals(survey.getServiceId())
									&& Long.valueOf(getDetailsOfDashboardRequest.getLanguageId())
											.equals(survey.getLanguageId()))
							.count();

					List<CaseStatusSpecificCount> caseStatusSpecificCountList = caseStatusSpecificCount(
							masterCaseStatusList, getDetailsOfDashboardRequest, masterService, listOfCaseSetForService);
					List<ChannelSpecificCountForService> channelServiceSpecificCountList = caseStatusSpecificCountByChannel(
							masterCaseStatusList, linkedChannels, getDetailsOfDashboardRequest, masterService,
							masterChannelTypes, listOfCaseSetForService);
					serviceSpecificCount.setServiceId(masterService.getServiceId());
					serviceSpecificCount.setServiceName(masterService.getName());
					serviceSpecificCount.setLanguageId(Long.valueOf(getDetailsOfDashboardRequest.getLanguageId()));
					serviceSpecificCount.setTotalResponseCount(serviceResponseCount);
					serviceSpecificCount.setLanguageSpecificResponseCount(languageSpecficResponseCount);
					serviceSpecificCount.setCaseStatusSpecificCount(caseStatusSpecificCountList);
					serviceSpecificCount.setChannelSpecficCount(channelServiceSpecificCountList);
					serviceSpecificCountList.add(serviceSpecificCount);

				}

				overviewResponse.setGetServiceCountAnanlysisResponse(
						new GetServiceCountAnanlysisResponse(getDetailsOfDashboardRequest.getCommunityId(), totalCount,
								countByLanguageId, serviceSpecificCountList));

				// getDashboardStats
				List<CaseSetServiceCaseStatus> reOrderCaseStatusTotalCounts = new ArrayList<CaseSetServiceCaseStatus>();

				totalCount = listOfCaseSetForService != null ? Long.valueOf(listOfCaseSetForService.size()) : 0L;

				List<CaseSetStatsForService> caseSetStatsForServiceList = analyticCaseSetServiceRepository
						.getCaseSetStatsForService(getDetailsOfDashboardRequest.getCommunityId());

				Map<Long, String> serviceNameMapping = new HashMap<Long, String>();

				for (MasterService masterService : masterServices) {
					serviceNameMapping.put(masterService.getServiceId(), masterService.getName());
				}

				List<CaseSetStatsForService> updatedList = new ArrayList<CaseSetStatsForService>();
				Set<Long> serviceIdList = new HashSet<Long>();
				for (CaseSetStatsForService caseSetStatsForService : caseSetStatsForServiceList) {
					if (!serviceIdList.contains(caseSetStatsForService.getServiceId())) {
						caseSetStatsForService
								.setServiceName(serviceNameMapping.get(caseSetStatsForService.getServiceId()));
						updatedList.add(caseSetStatsForService);
						serviceIdList.add(caseSetStatsForService.getServiceId());
					}
				}

				for (CaseSetStatsForService caseSetStatsForService : updatedList) {

					List<AnalyticCaseSetService> analyticCaseSetServiceList = analyticCaseSetServiceRepository
							.findByCommunityIdAndServiceIdAndTotalCountGreaterThan(
									getDetailsOfDashboardRequest.getCommunityId(),
									caseSetStatsForService.getServiceId(), 0l);

					for (AnalyticCaseSetService analyticCaseSetService : analyticCaseSetServiceList) {

						totalCount = totalCount + analyticCaseSetService.getTotalCount();
					}

					caseSetStatsForService.setTotalCount(totalCount);
				}

				List<CaseSetServiceCaseStatus> caseStatusTotalCounts = analyticCaseSetServiceRepository
						.getCaseStatusTotalCounts(getDetailsOfDashboardRequest.getCommunityId());

				LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
				LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

				int caseSetCountForToday = listOfCaseSetForService.stream()
						.filter(service -> service.getCreatedDate()
								.after(Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant()))
								&& service.getCreatedDate()
										.before(Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant())))
						.collect(Collectors.toList()).size();

				// caseSetServiceRepository.countByCommunityIdAndCreatedDateBetween(
				// getDetailsOfDashboardRequest.getCommunityId(),
				// Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant()),
				// Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant()));

				// Rahul added on 04-02-2021

				boolean condition = caseStatusTotalCounts != null && caseStatusTotalCounts.size() > 0 && masterCaseStatusList != null && masterCaseStatusList.size() > 0;
				if (condition) {
					for (MasterCaseStatus aMasterCaseStatusList : masterCaseStatusList) {
						for (CaseSetServiceCaseStatus caseStatusTotalCount : caseStatusTotalCounts) {
							if (aMasterCaseStatusList.getStatus()
									.equalsIgnoreCase(caseStatusTotalCount.getCaseStatus())) {
								CaseSetServiceCaseStatus orderCaseStatus = new CaseSetServiceCaseStatus();
								orderCaseStatus.setCaseStatusId(caseStatusTotalCount.getCaseStatusId());
								orderCaseStatus.setCaseStatus(caseStatusTotalCount.getCaseStatus());
								orderCaseStatus.setCount(caseStatusTotalCount.getCount());
								reOrderCaseStatusTotalCounts.add(orderCaseStatus);
							}
						}
					}
				}
				overviewResponse.setDashboardStatsForServiceResponse(new GetDashboardStatsForServiceResponse(totalCount,
						Long.valueOf(caseSetCountForToday), caseSetStatsForServiceList, caseStatusTotalCounts));

				// getCaseListForMap

				if (getDetailsOfDashboardRequest.getUserId() != null)
					listOfCaseSetForService = listOfCaseSetForService.stream()
							.filter(service -> service.getLanguageId()
									.equals(Long.valueOf(getDetailsOfDashboardRequest.getLanguageId()))
									&& getDetailsOfDashboardRequest.getUserId().equals(service.getUserId()))
							.collect(Collectors.toList());

				serviceNameMapping = new HashMap<Long, String>();

				for (MasterService masterService : masterServices) {
					serviceNameMapping.put(masterService.getServiceId(), masterService.getName());
				}

				if (Objects.nonNull(listOfCaseSetForService)) {
					List<GetCaseListForMapResponse> responseList = new ArrayList<GetCaseListForMapResponse>();
					for (CaseSetForService caseSet : listOfCaseSetForService) {
						GetCaseListForMapResponse getCaseListForMapResponse = new GetCaseListForMapResponse(
								caseSet.getUserId(),
								caseSet.getUserDetails() != null ? caseSet.getUserDetails().getUserName() : "",
								caseSet.getId(), caseSet.getServiceId(), serviceNameMapping.get(caseSet.getServiceId()),
								caseSet.getCreatedDate(),
								(caseSet.getUserDetails() != null && caseSet.getUserDetails().getLocation() != null)
										? caseSet.getUserDetails().getLocation().getCoordinates()
										: null,
										(caseSet.getCaseStatus() != null && caseSet.getCaseStatus().getStatus() != null) ? caseSet.getCaseStatus().getStatus() : null, caseSet.getLanguageId(),
								caseSet.getLastModifiedDate() != null ? caseSet.getLastModifiedDate() : null);
						responseList.add(getCaseListForMapResponse);

					}
					overviewResponse.setCaseListForMapResponses(responseList);
				}

				return overviewResponse;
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

	private List<ChannelSpecificCountForService> caseStatusSpecificCountByChannel(
			List<MasterCaseStatus> masterCaseStatusList, CommunityChannelLinking linkedChannels,
			GetUserCountForDashboardRequest getServiceCountAnanlysisRequest, MasterService masterService,
			List<MasterChannelType> masterChannelTypes, List<CaseSetForService> services) {

		List<ChannelSpecificCountForService> channelSpecificCountList = new ArrayList<ChannelSpecificCountForService>();

		if (linkedChannels != null && linkedChannels.getChannelDetails() != null
				&& linkedChannels.getChannelDetails().size() > 0) {

			for (ChannelDetails channelDetails : linkedChannels.getChannelDetails()) {

				ChannelSpecificCountForService channelSpecificCounts = new ChannelSpecificCountForService();

				Long channelResponseCount = 0l;

				Optional<MasterChannelType> masterChannelTypeOpt = masterChannelTypes.stream()
						.filter(masterChannel -> channelDetails.getChannelName().toLowerCase()
								.equalsIgnoreCase(masterChannel.getChannelName().toLowerCase()))
						.findAny();
				if (masterChannelTypeOpt.isPresent()) {
					MasterChannelType masterChannelType = masterChannelTypeOpt.get();

					if (masterChannelType != null) {
						channelSpecificCounts.setChannelCount(services.stream()
								.filter(service -> masterService.getServiceId().equals(service.getServiceId())
										&& service.getCommunicationDetails() != null
										&& service.getCommunicationDetails().getChannel() != null
										&& masterChannelType.getChannelName().toLowerCase()
												.contains(service.getCommunicationDetails().getChannel().toLowerCase()))
								.count());

						//
						// channelResponseCount =
						// caseSetServiceRepository.countByCommunityIdAndServiceIdAndCommunicationDetails_Channel(getServiceCountAnanlysisRequest.getCommunityId(),
						// masterService.getServiceId(),"bot_"+masterChannelType.getChannelShortName())
						// + channelResponseCount;

						channelSpecificCounts.setChannelType(masterChannelType.getChannelType());
						channelSpecificCounts.setChannelName(masterChannelType.getChannelName());
						channelSpecificCounts.setChannelShortName(masterChannelType.getChannelShortName());
						channelSpecificCounts.setChannelCount(channelResponseCount);
						channelSpecificCounts
								.setCaseStatusSpecificCount(caseStatusSpecificCountForChannel(masterCaseStatusList,
										services, getServiceCountAnanlysisRequest, masterService, masterChannelType));

						channelSpecificCountList.add(channelSpecificCounts);
					}
				}
			}
		}
		return channelSpecificCountList;
	}

	private List<CaseStatusSpecificCount> caseStatusSpecificCountForChannel(List<MasterCaseStatus> masterCaseStatusList,
			List<CaseSetForService> listOfCaseSetForService,
			GetUserCountForDashboardRequest getServiceCountAnanlysisRequest, MasterService masterService,
			MasterChannelType masterChannelType) {

		List<CaseStatusSpecificCount> caseStatusSpecificCountList = new ArrayList<CaseStatusSpecificCount>();

		for (MasterCaseStatus masterCaseStatus : masterCaseStatusList) {

			Long caseSpecificCount = listOfCaseSetForService
					.stream().filter(
							service -> masterService.getServiceId().equals(service.getServiceId())
									&& service.getCaseStatus() != null && service.getCaseStatus().getStatus() != null
									&& service.getCaseStatus().getStatus().equals(masterCaseStatus.getStatus())
									&& service.getCommunicationDetails() != null
									&& service.getCommunicationDetails().getChannel() != null
									&& masterChannelType.getChannelName().toLowerCase()
											.contains(service.getCommunicationDetails().getChannel().toLowerCase()))
					.count();

			// caseSpecificCount =
			// caseSetServiceRepository.countByCommunityIdAndServiceIdAndCaseStatus_StatusAndCommunicationDetails_Channel(getServiceCountAnanlysisRequest.getCommunityId(),
			// masterService.getServiceId(), masterCaseStatus.getStatus(),
			// "bot_"+masterChannelType.getChannelShortName()) + caseSpecificCount;

			CaseStatusSpecificCount caseStatusSpecificCount = new CaseStatusSpecificCount(masterCaseStatus.getId(),
					masterCaseStatus.getStatus(), caseSpecificCount);

			caseStatusSpecificCountList.add(caseStatusSpecificCount);

		}

		return caseStatusSpecificCountList;
	}

	private List<CaseStatusSpecificCount> caseStatusSpecificCount(List<MasterCaseStatus> masterCaseStatusList,
			GetUserCountForDashboardRequest getServiceCountAnanlysisRequest, MasterService masterService,
			List<CaseSetForService> listOfCaseSetForService) {

		List<CaseStatusSpecificCount> caseStatusSpecificCountList = new ArrayList<CaseStatusSpecificCount>();

		for (MasterCaseStatus masterCaseStatus : masterCaseStatusList) {

			Long caseSpecificCount = listOfCaseSetForService.stream()
					.filter(service -> service.getCaseStatus() != null && service.getCaseStatus().getStatus() != null
							&& service.getCaseStatus().getStatus().equalsIgnoreCase(masterCaseStatus.getStatus())
							&& masterService.getServiceId().equals(service.getServiceId()))
					.count();

			CaseStatusSpecificCount caseStatusSpecificCount = new CaseStatusSpecificCount(masterCaseStatus.getId(),
					masterCaseStatus.getStatus(), caseSpecificCount);

			caseStatusSpecificCountList.add(caseStatusSpecificCount);
		}
		return caseStatusSpecificCountList;
	}

	private List<RegistrationInfoAnalysis> registrationInfoAnalysis(
			GetUserCountForDashboardRequest getDetailsOfDashboardRequest) {

		logger.info("UserServiceImpl - Inside registrationInfoAnalysis method");

		List<RegistrationInfoAnalysis> registrationInfoList = new ArrayList<>();
		List<User> userList = new ArrayList<>();

		if (getDetailsOfDashboardRequest.getLocationWiseFilterList() != null && getDetailsOfDashboardRequest.getDateFilter() != null) {
			userList = getUserListByLocationAndDateFilter(getDetailsOfDashboardRequest);
		} else if (getDetailsOfDashboardRequest.getLocationWiseFilterList() != null) {
			userList = getUserListByLocationFilter(getDetailsOfDashboardRequest);
		} else if (getDetailsOfDashboardRequest.getDateFilter() != null) {
			userList = userRepository.findByCommunityIdAndIsActiveTrueAndLastModifiedDateBetweenAndRoleTypeIn(
					getDetailsOfDashboardRequest.getCommunityId(),
					getDetailsOfDashboardRequest.getDateFilter().getFrom(),
					getDetailsOfDashboardRequest.getDateFilter().getTo(),
					Constants.APPLICANT_ROLE_TYPE);
		} else {
			userList = userRepository.findByCommunityIdAndIsActiveTrueAndRoleTypeIn(
					getDetailsOfDashboardRequest.getCommunityId(),
					Constants.APPLICANT_ROLE_TYPE);
		}

		Map<Long, List<String>> options = getOptionsMap(getDetailsOfDashboardRequest);

		for (Map.Entry<Long, List<String>> currentFilter : options.entrySet()) {
			userList = userServiceImplHelper.getUserListAfterRegistrationGlobalFilter(userList,
					getDetailsOfDashboardRequest.getCommunityId(), currentFilter);
		}

		Set<Long> userIds = userList.stream().map(User::getId).collect(Collectors.toSet());

		GetRegistrationQuestionsRequest getRegistrationQuestionsRequest = createGetRegistrationQuestionsRequest(getDetailsOfDashboardRequest);

		List<GetRegistrationQuestionsAppResponse> getregistrationQuestionResponseList = registrationService
				.getRegistrationQuestions(getRegistrationQuestionsRequest, null);

		List<RegistrationDependentQuestions> getregistrationDependentQuestionResponseList = registrationDependentQuestionsRepository
				.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(getDetailsOfDashboardRequest.getCommunityId(),
						getDetailsOfDashboardRequest.getLanguageId());

		List<UserRegistrationInfo> userRegistrationInfoList = getUserRegistrationInfoList(getDetailsOfDashboardRequest, userIds);

		Map<Integer, Map<Integer, Integer>> questionAnsCount = sortingResponses(userRegistrationInfoList);

		populateRegistrationInfoList(getregistrationQuestionResponseList, questionAnsCount, registrationInfoList);
		populateDependentRegistrationInfoList(getregistrationDependentQuestionResponseList, questionAnsCount, registrationInfoList);

		return registrationInfoList;
	}

	private List<User> getUserListByLocationAndDateFilter(GetUserCountForDashboardRequest getDetailsOfDashboardRequest) {
		if (getDetailsOfDashboardRequest.getLocationWiseFilterList().getDistrict() != null) {
			return userRepository.findByCommunityIdAndIsActiveTrueAndLocationDetails_DistrictInAndLastModifiedDateBetweenAndRoleTypeIn(
					getDetailsOfDashboardRequest.getCommunityId(),
					getDetailsOfDashboardRequest.getLocationWiseFilterList().getDistrict(),
					getDetailsOfDashboardRequest.getDateFilter().getFrom(),
					getDetailsOfDashboardRequest.getDateFilter().getTo(),
					Constants.APPLICANT_ROLE_TYPE);
		} else if (getDetailsOfDashboardRequest.getLocationWiseFilterList().getProvince() != null) {
			return userRepository.findByCommunityIdAndIsActiveTrueAndLocationDetails_ProvinceInAndLastModifiedDateBetweenAndRoleTypeIn(
					getDetailsOfDashboardRequest.getCommunityId(),
					getDetailsOfDashboardRequest.getLocationWiseFilterList().getProvince(),
					getDetailsOfDashboardRequest.getDateFilter().getFrom(),
					getDetailsOfDashboardRequest.getDateFilter().getTo(),
					Constants.APPLICANT_ROLE_TYPE);
		} else if (getDetailsOfDashboardRequest.getLocationWiseFilterList().getCountry() != null) {
			return userRepository.findByCommunityIdAndIsActiveTrueAndLocationDetails_CountryInAndLastModifiedDateBetweenAndRoleTypeIn(
					getDetailsOfDashboardRequest.getCommunityId(),
					getDetailsOfDashboardRequest.getLocationWiseFilterList().getCountry(),
					getDetailsOfDashboardRequest.getDateFilter().getFrom(),
					getDetailsOfDashboardRequest.getDateFilter().getTo(),
					Constants.APPLICANT_ROLE_TYPE);
		}
		return new ArrayList<>();
	}

	private List<User> getUserListByLocationFilter(GetUserCountForDashboardRequest getDetailsOfDashboardRequest) {
		if (getDetailsOfDashboardRequest.getLocationWiseFilterList().getDistrict() != null) {
			return userRepository.findByCommunityIdAndIsActiveTrueAndLocationDetails_DistrictInAndRoleTypeIn(
					getDetailsOfDashboardRequest.getCommunityId(),
					getDetailsOfDashboardRequest.getLocationWiseFilterList().getDistrict(),
					Constants.APPLICANT_ROLE_TYPE);
		} else if (getDetailsOfDashboardRequest.getLocationWiseFilterList().getProvince() != null) {
			return userRepository.findByCommunityIdAndIsActiveTrueAndLocationDetails_ProvinceInAndRoleTypeIn(
					getDetailsOfDashboardRequest.getCommunityId(),
					getDetailsOfDashboardRequest.getLocationWiseFilterList().getProvince(),
					Constants.APPLICANT_ROLE_TYPE);
		} else if (getDetailsOfDashboardRequest.getLocationWiseFilterList().getCountry() != null) {
			return userRepository.findByCommunityIdAndIsActiveTrueAndLocationDetails_CountryInAndRoleTypeIn(
					getDetailsOfDashboardRequest.getCommunityId(),
					getDetailsOfDashboardRequest.getLocationWiseFilterList().getCountry(),
					Constants.APPLICANT_ROLE_TYPE);
		}
		return new ArrayList<>();
	}

	private Map<Long, List<String>> getOptionsMap(GetUserCountForDashboardRequest getDetailsOfDashboardRequest) {
		Map<Long, List<String>> options = new HashMap<>();
		if (getDetailsOfDashboardRequest.getRegistrationInfoFilter() != null) {
			for (RegistrationInfoFilter currentFilter : getDetailsOfDashboardRequest.getRegistrationInfoFilter()) {
				options.computeIfAbsent((long) currentFilter.getQuestionId(), k -> new ArrayList<>()).add(currentFilter.getOption());
			}
		}
		return options;
	}

	private GetRegistrationQuestionsRequest createGetRegistrationQuestionsRequest(GetUserCountForDashboardRequest getDetailsOfDashboardRequest) {
		GetRegistrationQuestionsRequest getRegistrationQuestionsRequest = new GetRegistrationQuestionsRequest();
		getRegistrationQuestionsRequest.setCommunityId(getDetailsOfDashboardRequest.getCommunityId());
		getRegistrationQuestionsRequest.setLanguageId(getDetailsOfDashboardRequest.getLanguageId() != null
				? getDetailsOfDashboardRequest.getLanguageId()
				: 1L);
		getRegistrationQuestionsRequest.setIsExtensionChatQuestion(getDetailsOfDashboardRequest.getIsExtensionChatQuestion());
		return getRegistrationQuestionsRequest;
	}

	private List<UserRegistrationInfo> getUserRegistrationInfoList(GetUserCountForDashboardRequest getDetailsOfDashboardRequest, Set<Long> userIds) {
		List<UserRegistrationInfo> userRegistrationInfoList = new ArrayList<>();
		if (!userIds.isEmpty()) {
			userRegistrationInfoList = userRegistrationInfoRepository.findByCommunityIdAndUserIdIn(
					getDetailsOfDashboardRequest.getCommunityId(), userIds);
		}
		userRegistrationInfoList.removeIf(userRegistrationInfo -> userRegistrationInfo != null && userRegistrationInfo.getUserId() != null
				&& !userRepository.existsByIdAndIsActiveTrue(userRegistrationInfo.getUserId()));
		return userRegistrationInfoList;
	}

	private void populateRegistrationInfoList(List<GetRegistrationQuestionsAppResponse> getregistrationQuestionResponseList,
			Map<Integer, Map<Integer, Integer>> questionAnsCount, List<RegistrationInfoAnalysis> registrationInfoList) {
		if (getregistrationQuestionResponseList != null && !getregistrationQuestionResponseList.isEmpty()) {
			for (GetRegistrationQuestionsAppResponse response : getregistrationQuestionResponseList) {
				for (RegistrationQuestionAppResponse registrationQuestion : response.getQuestionList()) {
					RegistrationInfoAnalysis registrationInfoAnalysis = new RegistrationInfoAnalysis();
					registrationInfoAnalysis.setQuestionId(registrationQuestion.getQuestionId().intValue());
					registrationInfoAnalysis.setQuestionName(registrationQuestion.getQuestion());
					registrationInfoAnalysis.setName(registrationQuestion.getName());
					if (questionAnsCount.containsKey(registrationQuestion.getQuestionId().intValue())) {
						Map<Integer, Integer> optionSpecificCount = questionAnsCount.get(registrationQuestion.getQuestionId().intValue());
						Map<String, Integer> answerCount = new LinkedHashMap<>();
						for (Map.Entry<Integer, String> map : registrationQuestion.getOptionMap().entrySet()) {
							if (optionSpecificCount.containsKey(map.getKey())) {
								answerCount.put(map.getValue(), optionSpecificCount.get(map.getKey()));
							}
						}
						registrationInfoAnalysis.setAnswerCount(answerCount);
					}
					registrationInfoList.add(registrationInfoAnalysis);
				}
			}
		}
	}

	private void populateDependentRegistrationInfoList(List<RegistrationDependentQuestions> getregistrationDependentQuestionResponseList,
			Map<Integer, Map<Integer, Integer>> questionAnsCount, List<RegistrationInfoAnalysis> registrationInfoList) {
		if (getregistrationDependentQuestionResponseList != null && !getregistrationDependentQuestionResponseList.isEmpty()) {
			for (RegistrationDependentQuestions registrationQuestion : getregistrationDependentQuestionResponseList) {
				RegistrationInfoAnalysis registrationInfoAnalysis = new RegistrationInfoAnalysis();
				registrationInfoAnalysis.setQuestionId(registrationQuestion.getSubQuestionId().intValue());
				registrationInfoAnalysis.setQuestionName(registrationQuestion.getQuestion());
				registrationInfoAnalysis.setName(registrationQuestion.getName());
				if (questionAnsCount.containsKey(registrationQuestion.getSubQuestionId().intValue())) {
					Map<Integer, Integer> optionSpecificCount = questionAnsCount.get(registrationQuestion.getSubQuestionId().intValue());
					Map<String, Integer> answerCount = new LinkedHashMap<>();
					for (Map.Entry<Integer, String> map : registrationQuestion.getOptionMap().entrySet()) {
						if (optionSpecificCount.containsKey(map.getKey())) {
							answerCount.put(map.getValue(), optionSpecificCount.get(map.getKey()));
						}
					}
					registrationInfoAnalysis.setAnswerCount(answerCount);
				}
				registrationInfoList.add(registrationInfoAnalysis);
			}
		}
	}

	private Map<Integer, Map<Integer, Integer>> sortingResponses(List<UserRegistrationInfo> userRegistrationInfoList) {

		Map<Integer, Map<Integer, Integer>> questionAnswer = new LinkedHashMap<>();
		Map<Integer, Integer> optionCount = new LinkedHashMap<Integer, Integer>();
		List<Long> ids = new ArrayList<>();
		Boolean botUserFlag=Boolean.FALSE; // to check whether this user is registered from bot
		for (UserRegistrationInfo userRegistrationInfo : userRegistrationInfoList) {
			//if(userRegistrationInfo.getUserId()==40093) {
				if(userRegistrationInfo.getSocialUID()!=null) {
					botUserFlag=Boolean.TRUE;
				}
				if (userRegistrationInfo.getRegistrationInfoList() != null
						&& userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo() != null
						&& !userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo().isEmpty()) {
					for (RegistrationInfo registrationInfo : userRegistrationInfo.getRegistrationInfoList()
							.getRegistrationInfo()) {

							if (questionAnswer.containsKey(registrationInfo.getQuestionId()))
							optionCount = questionAnswer.get(registrationInfo.getQuestionId());
						else
							optionCount = new LinkedHashMap<Integer, Integer>();

						if (registrationInfo != null && registrationInfo.getResponse() != null
								&& registrationInfo.getResponse().size() > 0) {
							for (Integer i = 0; i < registrationInfo.getResponse().size(); i++) {

								Integer k = 0;
								boolean condition = registrationInfo.getResponse().get(i) != null && isInteger(registrationInfo.getResponse().get(i));
								if(condition) {
									if (registrationInfo.getOptionMap() != null
											&& registrationInfo.getOptionMap().containsKey(
													Integer.valueOf(registrationInfo.getResponse().get(i)))) {
										if (optionCount.containsKey(
												Integer.valueOf(registrationInfo.getResponse().get(i))))
											k = optionCount
													.get(Integer.valueOf(registrationInfo.getResponse().get(i)));
										optionCount.put(Integer.valueOf(registrationInfo.getResponse().get(i)),
												k + 1);
									}
									questionAnswer.put(registrationInfo.getQuestionId(), optionCount);
								}
								
							}
						}
					
							if(registrationInfo.getDependentQuestionsList()!=null && registrationInfo.getDependentQuestionsList().size()>0) {
							//checkForProperDependentQuestionId(questionAnswer, ids, userRegistrationInfo, registrationInfo);
							sortingDependentResponses(registrationInfo.getDependentQuestionsList(),questionAnswer,botUserFlag);
							
							
					
					}
					
				}
				//}
			}
			
		}//logger.info(" ids {} ",ids);
		return questionAnswer;
	}

	private void checkForProperDependentQuestionId(Map<Integer, Map<Integer, Integer>> questionAnswer, List<Long> ids,
			UserRegistrationInfo userRegistrationInfo, RegistrationInfo registrationInfo) {
		Map<String,Long> questIdMap = new HashMap<>();
		Query query = new Query(Criteria.where("communityId").is(userRegistrationInfo.getCommunityId())).addCriteria(Criteria.where("languageId").is(userRegistrationInfo.getRegistrationInfoList().getLanguageId() != null ? userRegistrationInfo.getRegistrationInfoList().getLanguageId():1))
				.addCriteria(Criteria.where("isActive").is(true));
				
		List<RegistrationDependentQuestions> resq = mongoTemplate.find(query, RegistrationDependentQuestions.class);
		for(RegistrationDependentQuestions singleDependent: resq)
		{
			questIdMap.put(singleDependent.getOptionMap().get(1), singleDependent.getSubQuestionId());
		}
		if(!questIdMap.isEmpty()) {
			for (RegistrationInfo dependentregistrationInfoSecondary : registrationInfo.getDependentQuestionsList()) {
				if (questionAnswer.containsKey(dependentregistrationInfoSecondary.getQuestionId()) && questIdMap.containsKey(dependentregistrationInfoSecondary.getOptionMap().get(1))) {
					dependentregistrationInfoSecondary.setQuestionId((int)(long)questIdMap.get(dependentregistrationInfoSecondary.getOptionMap().get(1)));
}
			}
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
	
	
	private void sortingDependentResponses(List<RegistrationInfo> dependentRegistrationList,
			Map<Integer, Map<Integer, Integer>> questionAnswer, Boolean botUserFlag) {

		for (RegistrationInfo dependentRegistrationInfo : dependentRegistrationList) {
			if (dependentRegistrationInfo == null || dependentRegistrationInfo.getResponse() == null
					|| dependentRegistrationInfo.getResponse().isEmpty()) {
				continue; // Skip if null or empty
			}

			Integer depQuesId = botUserFlag
					? (int) (long) (dependentRegistrationInfo.getReferenceRegistrationSubQuestionId() != null
							? dependentRegistrationInfo.getReferenceRegistrationSubQuestionId()
							: dependentRegistrationInfo.getQuestionId())
					: dependentRegistrationInfo.getQuestionId();

			Map<Integer, Integer> optionDependentCount = questionAnswer.getOrDefault(depQuesId, new LinkedHashMap<>());

			for (String response : dependentRegistrationInfo.getResponse()) {
				if (response != null && isInteger(response)) {
					Integer responseValue = Integer.valueOf(response);

					if (dependentRegistrationInfo.getOptionMap() != null
							&& dependentRegistrationInfo.getOptionMap().containsKey(responseValue)) {

						int count = optionDependentCount.getOrDefault(responseValue, 0);
						optionDependentCount.put(responseValue, count + 1);
					}
				}
			}

			questionAnswer.put(depQuesId, optionDependentCount);

           // Recursive call for dependent questions
			if (dependentRegistrationInfo.getDependentQuestionsList() != null
					&& !dependentRegistrationInfo.getDependentQuestionsList().isEmpty()) {
				sortingDependentResponses(dependentRegistrationInfo.getDependentQuestionsList(), questionAnswer,
						botUserFlag);
			}
		}
	}


	@Override
	public CommunityLatLongResponse getCommunityLatLong(CommunityLatLongRequest communityLatLongRequest,
			UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getCommunityDefaultLatLong method");

		try {
			if (communityLatLongRequest.getCommunityId() != null) {
				Community community = communityRepository.findById(communityLatLongRequest.getCommunityId()).get();
				if (community != null) {

					CommunityLatLongResponse communityLatLongResponse = new CommunityLatLongResponse(community.getId(),
							community.getLatitude(), community.getLongitude(), community.getDefaultMapView());

					return communityLatLongResponse;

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
	public String addConfiguration(AddConfigurationRequest addConfigurationRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside addConfiguration method");

		try {

			if (addConfigurationRequest.getCommunityId() != null && addConfigurationRequest.getPages() != null) {

				CommunityConfiguration communityconfiguration = communityConfigurationRepository
						.findByCommunityId(addConfigurationRequest.getCommunityId());

				if (communityconfiguration != null) {

					ArrayList<Page> pages = communityconfiguration.getPages();

					int counter = 0;

					for (Page page : pages) {

						if (page.getPagename()
								.equalsIgnoreCase(addConfigurationRequest.getPages().get(0).getPagename())) {

							page.setCharts(addConfigurationRequest.getPages().get(0).getCharts());

						}

						else {
							counter += 1;
						}
					}

					if (counter == pages.size()) {
						pages.add(addConfigurationRequest.getPages().get(0));
					}

					communityconfiguration.setLastModifiedDate(new Date());

					communityConfigurationRepository.save(communityconfiguration);
				}

				else {

					CommunityConfiguration communityConfiguration = new CommunityConfiguration(
							SequenceGenerator.generateSequence(CommunityConfiguration.SEQUENCE_NAME),
							addConfigurationRequest.getCommunityId(), addConfigurationRequest.getPages());

					communityConfiguration.setCreatedDate(new Date());

					communityConfiguration.setLastModifiedDate(new Date());

					communityConfigurationRepository.save(communityConfiguration);

				}
				redisKeyUtils.deleteDataFromCache(addConfigurationRequest.getCommunityId(),RedisKeyUtils.COMMUNITY_CHANNEL_CONFIGURATION_KEY,RedisKeyUtils.COMMUNITY_CHANNEL_CONFIGURATION_KEY);

				return DashboardMessages.MSG_ADD_CONFIGURATION;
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
	public CommunityConfigurationDTO getConfiguration(GetConfigurationRequest getConfigurationRequest,
			UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getConfiguration method");

		try {

			if (getConfigurationRequest.getCommunityId() != null) {

				CommunityConfiguration communityconfiguration = communityConfigurationRepository
						.findByCommunityId(getConfigurationRequest.getCommunityId());

				if (communityconfiguration != null) {

					CommunityConfigurationDTO communityConfigurationDTO = new CommunityConfigurationDTO(
							communityconfiguration.getId(), communityconfiguration.getCommunityId(),
							communityconfiguration.getPages());

					communityConfigurationDTO.setCreatedDate(communityconfiguration.getCreatedDate());

					communityConfigurationDTO.setLastModifiedDate(communityconfiguration.getLastModifiedDate());

					return communityConfigurationDTO;
				}

				else {

					throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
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
	public String addCommunitySectionLinking(AddCommunitySectionLinkingRequest addCommunitySectionLinkingRequest,
			UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside addCommunitySectionLinking method");
		try {
			CommunitySectionLinking communitySectionLinking = new CommunitySectionLinking();
			if (Objects.nonNull(addCommunitySectionLinkingRequest.getCommunityId())
					&& Objects.nonNull(addCommunitySectionLinkingRequest.getSectionId())
					&& Objects.nonNull(addCommunitySectionLinkingRequest.getSectionName())
					&& Objects.nonNull(addCommunitySectionLinkingRequest.getKeyValueMap())) {

				if(communityRepository.existsById(addCommunitySectionLinkingRequest.getCommunityId())) {
					if(communitySectionLinkingRepository.existsByCommunityId(addCommunitySectionLinkingRequest.getCommunityId())) {
						communitySectionLinking = communitySectionLinkingRepository.findByIdAndCommunityId(addCommunitySectionLinkingRequest.getId(),addCommunitySectionLinkingRequest.getCommunityId()).get(0);
						 
						communitySectionLinking.setSectionId(addCommunitySectionLinkingRequest.getSectionId());
						communitySectionLinking.setSectionName(addCommunitySectionLinkingRequest.getSectionName()); 
						communitySectionLinking.setLayoutMap(addCommunitySectionLinkingRequest.getLayoutMap());
						communitySectionLinking.setKeyValueMap(addCommunitySectionLinkingRequest.getKeyValueMap());
						communitySectionLinking.setIsActive(addCommunitySectionLinkingRequest.getIsActive());
						communitySectionLinking.setUserConsentFlag(addCommunitySectionLinkingRequest.getUserConsentFlag());
						communitySectionLinking.setFeedbackMobileFlag(addCommunitySectionLinkingRequest.getFeedbackMobileFlag());
						communitySectionLinking.setFeedbackDesktopFlag(addCommunitySectionLinkingRequest.getFeedbackDesktopFlag());
						communitySectionLinking.setTemplateId(addCommunitySectionLinkingRequest.getTemplateId());
						communitySectionLinking.setLastModifiedDate(new Date());
						
						if(addCommunitySectionLinkingRequest.getAppVersion()!=null)
							communitySectionLinking.setAppVersion(addCommunitySectionLinkingRequest.getAppVersion());	
						
						if(addCommunitySectionLinkingRequest.getForceUpdate()!=null)
							communitySectionLinking.setForceUpdate(addCommunitySectionLinkingRequest.getForceUpdate());	
						
						if(addCommunitySectionLinkingRequest.getSoftUpdate()!=null)
							communitySectionLinking.setSoftUpdate(addCommunitySectionLinkingRequest.getSoftUpdate());

						if(addCommunitySectionLinkingRequest.getUserReportingThreshold()!=null)
							communitySectionLinking.setUserReportingThreshold(addCommunitySectionLinkingRequest.getUserReportingThreshold());						
							
						if(null!= addCommunitySectionLinkingRequest.getForceUpdateText())
							communitySectionLinking.setForceUpdateText(addCommunitySectionLinkingRequest.getForceUpdateText());	
					}
					else {
						communitySectionLinking = new CommunitySectionLinking(SequenceGenerator.generateSequence(CommunitySectionLinking.SEQUENCE_NAME), 
						addCommunitySectionLinkingRequest.getCommunityId(), addCommunitySectionLinkingRequest.getSectionId(), addCommunitySectionLinkingRequest.getSectionName(), 
						addCommunitySectionLinkingRequest.getLayoutMap(),
						addCommunitySectionLinkingRequest.getKeyValueMap(),addCommunitySectionLinkingRequest.getIsActive(),
						addCommunitySectionLinkingRequest.getUserConsentFlag(),addCommunitySectionLinkingRequest.getFeedbackMobileFlag(),
						addCommunitySectionLinkingRequest.getFeedbackDesktopFlag(),(Objects.nonNull(addCommunitySectionLinkingRequest.getTemplateId()) && addCommunitySectionLinkingRequest.getTemplateId()!=0l) ? addCommunitySectionLinkingRequest.getTemplateId():1l,
						addCommunitySectionLinkingRequest.getAppVersion()!=null?addCommunitySectionLinkingRequest.getAppVersion():Constants.APP_VERSION,
					    addCommunitySectionLinkingRequest.getForceUpdate() !=null ? addCommunitySectionLinkingRequest.getForceUpdate() : false,
					    addCommunitySectionLinkingRequest.getSoftUpdate() !=null ?  addCommunitySectionLinkingRequest.getSoftUpdate() : false,
					    (Objects.nonNull(addCommunitySectionLinkingRequest.getUserReportingThreshold()) && addCommunitySectionLinkingRequest.getUserReportingThreshold()!=0l) ? addCommunitySectionLinkingRequest.getUserReportingThreshold():3l,new Date(),new Date(),
					    		addCommunitySectionLinkingRequest.getForceUpdateText(),addCommunitySectionLinkingRequest.getImageSize(),addCommunitySectionLinkingRequest.getVideoSize());
					
					}

					communitySectionLinkingRepository.save(communitySectionLinking);

					return DashboardMessages.MSG_ADD_COMMUNITY_SECTION_CONFIGURATION;
				}
				throw new BadRequestException(ErrorMessages.NO_DATA_FOUND);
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
	public String updateCommunitySectionLinking(
			UpdateCommunitySectionLinkingRequest updateCommunitySectionLinkingRequest, UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside updateCommunitySectionLinking method");
		try {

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
	public List<CommunitySectionLinking> getCommunitySectionLinking(
			GetCommunitySectionLinkingRequest getCommunitySectionLinkingRequest, UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside getCommunitySectionLinking method");
		try {
			if (Objects.nonNull(getCommunitySectionLinkingRequest.getCommunityId())) {
				if (communityRepository.existsById(getCommunitySectionLinkingRequest.getCommunityId())) {
					List<CommunitySectionLinking> communitySectionLinkingList = new ArrayList<CommunitySectionLinking>();

					if (getCommunitySectionLinkingRequest.getId() != null
							&& getCommunitySectionLinkingRequest.getId() != 0L)
						communitySectionLinkingList = communitySectionLinkingRepository.findByIdAndCommunityId(
								getCommunitySectionLinkingRequest.getId(),
								getCommunitySectionLinkingRequest.getCommunityId());
					else
						communitySectionLinkingList = communitySectionLinkingRepository.findByCommunityIdAndIsActive(
								getCommunitySectionLinkingRequest.getCommunityId(), Boolean.TRUE);

					
					if(communitySectionLinkingList.size()==0) {
						LinkedHashMap<String, String> defaultKeyValue = new LinkedHashMap<String, String>();
						
						defaultKeyValue.put("primary-bg-color" , "#1D2028");
						defaultKeyValue.put("lang-icon-background","#444548");
						defaultKeyValue.put("bottomsheet-bg-color","#1D2028");
						defaultKeyValue.put("search-box-background","#444548");
						defaultKeyValue.put("chat-header-background","#444548");
						defaultKeyValue.put("chat-sentmsg-background","#ffffff");
						defaultKeyValue.put("chat-repliesmsg-background","#444548");
						defaultKeyValue.put("button-primary-color","#ef550a");
						defaultKeyValue.put("button-secondary-color","#444548");
						defaultKeyValue.put("body-font-family","'Karla', sans-serif");
						defaultKeyValue.put("heading-font-family","'Rubik', sans-serif");
						defaultKeyValue.put("base-font-family","'Karla', sans-serif");
						defaultKeyValue.put("base-dark-color","#ffffff");
						defaultKeyValue.put("base-dark-grey","#8D9093");
						defaultKeyValue.put("back-arrow-color","#aeb1b4");
						defaultKeyValue.put("input-border-grey","#5d6063");
						defaultKeyValue.put("bottompaper-nav-color","#aeb1b4");
						defaultKeyValue.put("bottomnav-active-color","#ffffff");
						defaultKeyValue.put("chat-sentmsg-color","#1D2028");
						defaultKeyValue.put("chat-repliesmsg-color","#ffffff");
						defaultKeyValue.put("lang-border-grey","#dddddd");
						defaultKeyValue.put("color-white","#fff");
						defaultKeyValue.put("card-icon-color","#8D9093");
						defaultKeyValue.put("swal-bg-color","#fff");
						defaultKeyValue.put("reportbutton-secondary-color","#c3c5c8");
						defaultKeyValue.put("chat-bg-screen-color","#fff");
						defaultKeyValue.put("contentaction-box-color","#f1f3f6");
						defaultKeyValue.put("chatbtmmenu-bg-color","#ffffff");
						defaultKeyValue.put("tour-text-color","#1d2028");
						defaultKeyValue.put("tour-bg-color","#ffffff");
						defaultKeyValue.put("tour-activedot-color","#235de3");
						defaultKeyValue.put("tour-badge-color","#235de3");
						defaultKeyValue.put("bottom-navigation-background", "#dddddd");
						defaultKeyValue.put("loader-background-color", "#dddddd");
						
						
						
						CommunitySectionLinking commSec = new CommunitySectionLinking();
						commSec.setKeyValueMap(defaultKeyValue);
						commSec.setCommunityId(getCommunitySectionLinkingRequest.getCommunityId());
						commSec.setIsActive(Boolean.TRUE);
						commSec.setFeedbackDesktopFlag(Boolean.FALSE);
						commSec.setFeedbackMobileFlag(Boolean.FALSE);
						commSec.setUserConsentFlag(Boolean.TRUE);
						commSec.setTemplateId(1l);
						commSec.setAppVersion(Constants.APP_VERSION);
						commSec.setForceUpdate(Boolean.FALSE);
						commSec.setSoftUpdate(Boolean.FALSE);
						commSec.setUserReportingThreshold(3l);
						communitySectionLinkingList.add(commSec);
					    
					   
					}
					
					return communitySectionLinkingList;
				}
				throw new BadRequestException(ErrorMessages.NO_DATA_FOUND);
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
	public List<CommunityListResponse> getAllCommunities(UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getAllCommunities method");

		try {
			List<Community> communityList = communityRepository.findAllByIsactiveIsFalse();
			List<CommunityListResponse> communityResponseList = new ArrayList<CommunityListResponse>();

			for (Community community : communityList) {
				if (community.getIsactive()) {
					CommunityListResponse communityListResponse = new CommunityListResponse();
					communityListResponse.setCommunityId(community.getId());
					communityListResponse.setCommunityName(community.getName());
					communityResponseList.add(communityListResponse);
				}
			}
			return communityResponseList;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	@Override
	public List<CommunityListResponse> getAllActiveCommunities(UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getAllCommunities method");

		try {
			List<Community> communityList = communityRepository.findAll();
			List<CommunityListResponse> communityResponseList = new ArrayList<CommunityListResponse>();

			for (Community community : communityList) {
				if (community.getIsactive()) {
					CommunityListResponse communityListResponse = new CommunityListResponse();
					communityListResponse.setCommunityId(community.getId());
					communityListResponse.setCommunityName(community.getName());
					communityResponseList.add(communityListResponse);
				}
			}
			return communityResponseList;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	@Override
	public String updateCommunityTemplate(CommunityTemplateRequest templateRequest, UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside updateCommunityTemplate method");
		try {
			Optional<Community> community = communityRepository.findById(templateRequest.getCommunityId());
			if (community.isPresent()) {
				Community communityObj = community.get();
				communityObj.setTemplateTitle(templateRequest.getTitle());
				communityObj.setTemplateDescription(templateRequest.getDescription());
				communityObj.setImage(templateRequest.getImage());
				communityObj.setTags(templateRequest.getTags());
				communityObj.setIsactive(true);
				save(communityObj);
				return DashboardMessages.MSG_UPDATE_COMMUNITY_SECTION_CONFIGURATION;
			} else
				throw new BadRequestException(ErrorMessages.NO_DATA_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String updateCommunityTemplateConfig(CommunityTemplateRequest templateRequest, UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside updateCommunityTemplate method");
		try {
			Optional<Community> community = communityRepository.findById(templateRequest.getCommunityId());
			if (community.isPresent()) {
				Community communityObj = community.get();
				communityObj.setIsTemplateConfigured(templateRequest.getIsTemplateConfigured());
				save(communityObj);
				return DashboardMessages.MSG_UPDATE_COMMUNITY_SECTION_CONFIGURATION;
			} else
				throw new BadRequestException(ErrorMessages.NO_DATA_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String updateResponderNotifications(UpdateResponderNotificationsRequest updateResponderNotificationsRequest,
			UserDTO userDTO) {
		// TODO Auto-generated method stub
		logger.info("CommunityServiceImpl - Inside updateResponderNotifications method");
		try {

		Optional<Community> community1 = communityRepository.findById(updateResponderNotificationsRequest.getCommunityId());
		Community community = community1.get();
		if(updateResponderNotificationsRequest.getIsEnableResponderNotifications() != null) {
			community.setIsEnableResponderNotification(updateResponderNotificationsRequest.getIsEnableResponderNotifications());
			save(community);
		}

		return DashboardMessages.MSG_UPDATE_RESPONDER_NOTIFICATIONS;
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
	public Boolean getResponderNotificationFlag(GetResponderNotificationFlagRequest getResponderNotificationFlagRequest,
			UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside getResponderNotificationFlag method");
		Boolean  flagResponderNotification = Boolean.FALSE;
		try {
		Community community = communityRepository.findById(getResponderNotificationFlagRequest.getCommunityId()).get();

		if(community != null && community.getIsEnableResponderNotification() != null) {
			flagResponderNotification = community.getIsEnableResponderNotification();
		}

		return flagResponderNotification;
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
	public String broadcastNotificationsviaSocialMediaChannels(BroadcastNotificationsviaSocialMediaChannelsRequest broadcastNotificationsviaSocialMediaChannelsRequest,UserDTO userDTO) {
		
		logger.info("CommunityServiceImpl - Inside broadcastNotificationsviaSocialMediaChannels method");
		try {

			if(broadcastNotificationsviaSocialMediaChannelsRequest.getCommunityId() != null && broadcastNotificationsviaSocialMediaChannelsRequest.getMessage() != null) {
				
				List<User> userList = new ArrayList<User>();
				 
			if(broadcastNotificationsviaSocialMediaChannelsRequest.getUserIdList() != null) {
				
				
				for(long userId : broadcastNotificationsviaSocialMediaChannelsRequest.getUserIdList()) {
					
					User user = userRepository.findByIdAndCommunityId(userId,broadcastNotificationsviaSocialMediaChannelsRequest.getCommunityId());
					
					userList.add(user);						
				}
				
			}
			
			else {
			
			userList = userRepository.findByCommunityId(broadcastNotificationsviaSocialMediaChannelsRequest.getCommunityId());
			
			}
			
			if(userList != null) {
				
				for(User user : userList) {
					
					if(user != null && user.getCommunicationDetails() != null && user.getCommunicationDetails().getChannel() != null){
						
				        String channel = user.getCommunicationDetails().getChannel();
				        
				        String nickname ="";
				        
				        if(user.getProfile() !=null && user.getProfile().getNickName() != null) {
				        	
				        	nickname = user.getProfile().getNickName();
				        	
				        }
				           
				        
						String facebookmessage = "Hello "+ nickname + "!" + "\n" + "Message : " + broadcastNotificationsviaSocialMediaChannelsRequest.getMessage();	
						
						
						String telegramMessage = "Hello "+ nickname + "! " + System.lineSeparator() + " Message : " + broadcastNotificationsviaSocialMediaChannelsRequest.getMessage();	
						
								
						if("facebook".equalsIgnoreCase(channel) && user.getSocialUID() != null) {
							
							notificationsViaSocialChannelsUtility.sendNotificationUpdateViaFacebook(broadcastNotificationsviaSocialMediaChannelsRequest.getCommunityId(),user.getSocialUID(),facebookmessage);
							
						}
						
                         if("telegram".equalsIgnoreCase(channel) && user.getSocialUID() != null) {
							
							notificationsViaSocialChannelsUtility.sendNotificationViaTelegram(broadcastNotificationsviaSocialMediaChannelsRequest.getCommunityId(),user.getSocialUID(),telegramMessage);
							
						}
                         
                         if("whatsapp".equalsIgnoreCase(channel) && user.getSocialUID() != null) {
 							
 							notificationsViaSocialChannelsUtility.sendNotificationViaDialogue360(facebookmessage,user.getSocialUID(),broadcastNotificationsviaSocialMediaChannelsRequest.getCommunityId());
 							
 						}
				}
				
			}
			}
		
		return DashboardMessages.MSG_SEND_NOTIFICATION_VIA_SOCIAL_MEDIA;
		}
			 
			 throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			 
		}catch (BaseException e) {
				logger.error(e);
				throw e;

			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
	}
	
	
	@Override
	public CommunityRegion getCommunityRegions(GetCommunityRegionRequest getCommunityRegionRequest,UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getCommunityRegions method");
		
		try {
			
			if(getCommunityRegionRequest.getCommunityId() != null) {
				
			
			CommunityRegion communityRegion = communityRegionRepository.findByCommunityId(getCommunityRegionRequest.getCommunityId());
			
			List<Region> list = new ArrayList<Region>();
			
			if(getCommunityRegionRequest.getCountryCode() !=null) {			
			     for(Region region : communityRegion.getRegionList()) {
			    	 if(region.getCountryCode().equalsIgnoreCase(getCommunityRegionRequest.getCountryCode())){
			    		 list.add(region);
			    	 }
			     }
			     
			     communityRegion.setRegionList(list);			
			     
			}
			 
			return communityRegion;
				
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

	public Boolean getAssistedModelFlag(GetAssistedModelFlagRequest getAssistedModelFlagRequest,UserDTO userDTO) {
		
		logger.info("CommunityServiceImpl - Inside getAssistedModelFlag method");
		Boolean  flagAssistedModel = Boolean.FALSE;
		
		try {
			
		Community community = communityRepository.findById(getAssistedModelFlagRequest.getCommunityId()).get();
			
		if(community != null && community.getEnableAssistedModelFlag() != null) {
			flagAssistedModel = community.getEnableAssistedModelFlag();
		}
		
		return flagAssistedModel;
      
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
	public String updateLoginPinResetTime(UpdateLoginPinResetTimeRequest updateLoginPinResetTimeRequest,
			UserDTO userDTO) {
		// TODO Auto-generated method stub
		logger.info("CommunityServiceImpl - Inside updateLoginPinResetTime method");
		try {
			
		Optional<Community> community1 = communityRepository.findById(updateLoginPinResetTimeRequest.getCommunityId());
		Community community = community1.get();
		
		if(updateLoginPinResetTimeRequest.getPinResetTime() != null) {
			
			community.setLoginPinResetTime(updateLoginPinResetTimeRequest.getPinResetTime());
			save(community);
		}
		
		return DashboardMessages.Pin_Reset_Time_Updated;
		
		}catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	
	}
		
	
   @Override
   public IdentifyUserTypeResponse IdentifyUserType(IdentifyUserTypeRequest identifyUserTypeRequest, UserDTO userDTO) {
		// TODO Auto-generated method stub
try {
	IdentifyUserTypeResponse identifyUserTypeResponse = new IdentifyUserTypeResponse();
	User user = new User();
			if(Objects.nonNull(identifyUserTypeRequest) && userRepository.existsByUserNameAndIsActive(identifyUserTypeRequest.getUserName(), Boolean.TRUE)) {
			user = userRepository.findByUserName(identifyUserTypeRequest.getUserName());
			System.out.println(user.getUserName());
			Optional<Community> community = communityRepository.findById(user.getCommunityId());
			Community community1 = community.get();

			if(community1.getEnableTwofactorAuthentcation()) {
				if(user!=null) {
			if(user.getFirstPinLogin() || user.getPinExpired()) {
					identifyUserTypeResponse.setResetPin(Boolean.TRUE);
					if(user.getPinExpired()) {
						identifyUserTypeResponse.setPinExpired(Boolean.TRUE);
					}
			}
			identifyUserTypeResponse.setAlreadyUser(Boolean.TRUE);
			identifyUserTypeResponse.setIsUserApproved(user.getIsUserApproved());
			identifyUserTypeResponse.setIsUserDeclined(user.getIsUserDeclined());
				}
			}else {
				identifyUserTypeResponse.setResetPin(Boolean.FALSE);
				identifyUserTypeResponse.setPinExpired(Boolean.FALSE);
				identifyUserTypeResponse.setAlreadyUser(Boolean.TRUE);
				identifyUserTypeResponse.setIsUserApproved(user.getIsUserApproved());
				identifyUserTypeResponse.setIsUserDeclined(user.getIsUserDeclined());
			}
				
				
			}
		return	identifyUserTypeResponse;
		
}catch (BaseException e) {
	logger.error(e);
	throw e;

} catch (Exception e) {
	logger.error(e);
	throw new InternalServerException();
}
	
	}
   @Override
	public void generatePin(VerifyTokenRequest generateToken) {
		GenerateTokenResponse generateTokenResponse = new GenerateTokenResponse();
		logger.info("CommunityServiceImpl - Inside verifyEmailPassword method");
		try {
			Optional<GeneratePin> pinObj = pinRepository.findByPhoneNumber(generateToken.getPhoneNumber());
			GeneratePin pinClass = new GeneratePin();
			Random rnd = new SecureRandom();
		    int number = rnd.nextInt(999999);
			String pin =  "%06d".formatted(number);
			if (pinObj.isPresent()) {
				pinClass = pinObj.get();
				pinClass.setPin(pin);
			} else {
				pinClass.setId(SequenceGenerator.generateSequence(GeneratePin.SEQUENCE_NAME));
				pinClass.setPin(pin);
				pinClass.setPhoneNumber(generateToken.getPhoneNumber());
			}
			pinClass.setPinGeneratedTime(DateTime.now());
			pinRepository.save(pinClass);
			notificationsViaSocialChannelsUtility.sendSms(generateToken.getPhoneNumber(),
					"Your OTP for is " + pinClass.getPin());
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		generateTokenResponse.setToken("Token successfully sent");

	}
	@Override
	public VerifyEmailPasswordResponse verifyToken(VerifyTokenRequest tokenRequest) {

		logger.info("CommunityServiceImpl - Inside verifyToken method");
		try {

			Optional<GeneratePin> pin = pinRepository.findByPhoneNumber(tokenRequest.getPhoneNumber());
			long diff = DateTime.now().getMillis() - pin.get().getPinGeneratedTime().getMillis();
			
			
			long seconds = TimeUnit. MILLISECONDS. toSeconds(diff);
			if (seconds > 600 ||( pin.isPresent() && pin.get().getPin().equals(tokenRequest.getPin()))) 
				return new VerifyEmailPasswordResponse(false);
			return new VerifyEmailPasswordResponse(true);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public LoginResponse kioskLogin(KioskLoginRequest kioskloginRequest) {
		// TODO Auto-generated method stub


		logger.info("CommunityServiceImpl - Inside kioskLogin method");
		
		try {
			
			if(userRepository.existsByIdAndIsActiveTrue(kioskloginRequest.getUserId())) {
				
				User user = userRepository.findByIdAndIsActiveTrue(kioskloginRequest.getUserId());
				
				MasterCommunityRole masterCommunityRole = masterCommunityRoleRepository.findById(user.getRoleId())
						.get();
				
				Community community = communityRepository.findById(user.getCommunityId()).get();
				return new LoginResponse(user.getCommunityId(), user.getId(), user.getUserName(),
						masterCommunityRole.getMasterRoleType(), masterCommunityRole.getId(),
						masterCommunityRole.getRoleName(), masterCommunityRole.getComponentList(),
						community.getName(), community.getEmail(), community.getCommunityLanguageLinking(),
						community.getLogo(), user.getFirstTimeLogin(),community.getIsTemplateConfigured(),user.getNearmeDetails() != null ? user.getNearmeDetails() : null,
						community.getCommunityMobileUrl(),masterCommunityRole.getLevelBased(),community.getEnableEscalation());
				}else {
				
				throw new  NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			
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
	public String addLayoutDetails(AddLayoutDetailsRequest addLayoutDetailsRequest, UserDTO userDTO) {
		// TODO Auto-generated method stub
		logger.info("CommunityServiceImpl - Inside addLayoutDetails method");
		try {
		LayoutDetails layoutDetails = new LayoutDetails(SequenceGenerator.generateSequence(LayoutDetails.SEQUENCE_NAME),addLayoutDetailsRequest.getLayoutName());
		layoutDetails.setCreatedDate(CommonUtils.getCurrentDate());
		layoutDetailsRepository.save(layoutDetails);
		
		
		return AppMessages.MSG_LAYOUT_ADDED;

	} catch (BaseException e) {
		logger.error(e);
		throw e;

	} catch (Exception e) {
		logger.error(e);
		throw new InternalServerException();
	}
	}

	@Override
	public String updateLayoutDetails(UpdateLayoutDetailsRequest updateLayoutDetailsRequest, UserDTO userDTO) {
		// TODO Auto-generated method stub
		logger.info("CommunityServiceImpl - Inside updateLayoutDetails method");

		try {
			if(layoutDetailsRepository.existsById(updateLayoutDetailsRequest.getId())) {
			LayoutDetails layoutDetails = layoutDetailsRepository.findById(updateLayoutDetailsRequest.getId()).get();
			layoutDetails.setLayoutName(updateLayoutDetailsRequest.getLayoutName());
			layoutDetailsRepository.save(layoutDetails);
			return DashboardMessages.MSG_UPDATE_LAYOUT_DETAILS;
			}else {
				throw new  NotFoundException(ErrorMessages.ID_NOT_FOUND);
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
	public String addCommunityProgramWise(
			AddCommunityProgramWiseRequest addCommunityProgramWiseRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside addCommunityProgramWise method");

		try {

			if(addCommunityProgramWiseRequest.getProgramName()!=null){
				
				
				CommunityProgramWise communityProgramWise = communityProgramWiseRepository.findByProgramName(addCommunityProgramWiseRequest.getProgramName());
				
				if(communityProgramWise !=null) {
				
				communityProgramWise = new CommunityProgramWise(addCommunityProgramWiseRequest.getId(),addCommunityProgramWiseRequest.getProgramName(),
							addCommunityProgramWiseRequest.getCommunities());
				}
				
				else {
					communityProgramWise = new CommunityProgramWise(SequenceGenerator.generateSequence(CommunityProgramWise.SEQUENCE_NAME),addCommunityProgramWiseRequest.getProgramName(),
							addCommunityProgramWiseRequest.getCommunities());
				}
				
				communityProgramWiseRepository.save(communityProgramWise);
				
				return "Communties added successfully";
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
	public CommunityProgramWise getCommunityProgramWise(
		  GetCommunityProgramWiseRequest getCommunityProgramWiseRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getCommunityProgramWise method");

		try {

			CommunityProgramWise communityProgramWise = new CommunityProgramWise();
			
			if(getCommunityProgramWiseRequest.getId() != null || getCommunityProgramWiseRequest.getProgramName() != null) {
			
			
			if(getCommunityProgramWiseRequest.getId()!=null){
					
				communityProgramWise = communityProgramWiseRepository.findById(getCommunityProgramWiseRequest.getId()).get();
				
				}
			else if(getCommunityProgramWiseRequest.getId()==null && getCommunityProgramWiseRequest.getProgramName() != null) {
				
				communityProgramWise = communityProgramWiseRepository.findByProgramName(getCommunityProgramWiseRequest.getProgramName());
				
			}
			
			return communityProgramWise;
			
		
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
	public CommunityProgramWise getCommunityProgramAndLanguageWise(
			GetCommunityProgramWiseAndLanguageRequest getCommunityProgramWiseAndLanguageRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getCommunityProgramAndLanguageWise method");

		try {

			if(getCommunityProgramWiseAndLanguageRequest.getProgramId() != null) {	
				
			List<CommunityProgram> response = new ArrayList();
			
			CommunityProgramWise communityProgramWise = communityProgramWiseRepository.findById(getCommunityProgramWiseAndLanguageRequest.getProgramId()).get();	
			
			for(CommunityProgram communityProgram: communityProgramWise.getCommunities()){
				
				CommunityChannelLinking communityChannel = communityChannelLinkingRepository.findByCommunityId(communityProgram.getCommunityId());
				
				if(communityChannel !=null && communityChannel.getIsBotEnabled() && communityChannel.getLanguagesForVoiceBot().contains(getCommunityProgramWiseAndLanguageRequest.getLanguageId())) {
					response.add(communityProgram);
					}
				
			
			}
			
			communityProgramWise.setCommunities(response);	
			
			return communityProgramWise;
				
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
	public String addCommunityRegions(
			AddCommunityRegionRequest addCommunityRegionRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside addCommunityRegions method");

		try {

			if(addCommunityRegionRequest.getCommunityId() != null){
				
				
				CommunityRegion communityRegion = communityRegionRepository.findByCommunityId(addCommunityRegionRequest.getCommunityId());
				
				if(communityRegion !=null) {
				
					communityRegion = new CommunityRegion(communityRegion.getId(),addCommunityRegionRequest.getCommunityId(),
							addCommunityRegionRequest.getLanguageId(),addCommunityRegionRequest.getRegionList(),Boolean.TRUE);
					
				}
				
				else {
					communityRegion = new CommunityRegion(SequenceGenerator.generateSequence(CommunityRegion.SEQUENCE_NAME),addCommunityRegionRequest.getCommunityId(),
							addCommunityRegionRequest.getLanguageId(),addCommunityRegionRequest.getRegionList(),Boolean.TRUE);
				}
				
				communityRegionRepository.save(communityRegion);
				
				return "Communties Regions added successfully";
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
	public String addCommunityProvince(
			AddCommunityProvinceRequest addCommunityProvinceRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside addCommunityProvince method");

		try {

			if(addCommunityProvinceRequest.getCommunityId() != null){
				
				
				CommunityProvince communityProvince = communityProvinceRepository.findByCommunityId(addCommunityProvinceRequest.getCommunityId());
				
				if(communityProvince !=null) {
				
					communityProvince = new CommunityProvince(communityProvince.getId(),addCommunityProvinceRequest.getCommunityId(),
							addCommunityProvinceRequest.getLanguageId(),addCommunityProvinceRequest.getProvinceList(),Boolean.TRUE);
					
				}
				
				else {
					communityProvince = new CommunityProvince(SequenceGenerator.generateSequence(CommunityProvince.SEQUENCE_NAME),addCommunityProvinceRequest.getCommunityId(),
							addCommunityProvinceRequest.getLanguageId(),addCommunityProvinceRequest.getProvinceList(),Boolean.TRUE);
				}
				
				communityProvinceRepository.save(communityProvince);
				
				return "Communties Province added successfully";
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
	public CommunityProvince getCommunityProvince(GetCommunityProvinceRequest getCommunityProvinceRequest,UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getCommunityProvince method");
		
		try {
			
			if(getCommunityProvinceRequest.getCommunityId() != null) {
				
			
			CommunityProvince communityProvince = communityProvinceRepository.findByCommunityId(getCommunityProvinceRequest.getCommunityId());
			
		List<Province> list = new ArrayList<Province>();
			
			if(getCommunityProvinceRequest.getRegionId() !=null) {			
			     for(Province province : communityProvince.getProvinceList()) {
			    	 if(province.getRegionId() == getCommunityProvinceRequest.getRegionId()){
			    		 list.add(province);
			    	 }
			     }
			     
			     communityProvince.setProvinceList(list);
			}
			     
			
			
			return communityProvince;
				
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
	public String setCommunityEvidenceCaptureFlags(SetCommunityEvidenceCaptureFlagsRequest setCommunityEvidenceCaptureFlagsRequest,UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside setCommunityEvidenceCaptureFlags method");
		
		try {
			
			if(setCommunityEvidenceCaptureFlagsRequest.getCommunityId() != null) {
			
			List<CommunitySectionLinking> communitySectionLinkinglist = communitySectionLinkingRepository.findByCommunityIdAndIsActive(setCommunityEvidenceCaptureFlagsRequest.getCommunityId(),Boolean.TRUE);
			
		    for(CommunitySectionLinking communitySectionLinking : communitySectionLinkinglist ) {
			
			if("Mobile Config".equalsIgnoreCase(communitySectionLinking.getSectionName())) {
				
				communitySectionLinking.setIsCameraCapture(setCommunityEvidenceCaptureFlagsRequest.getIsCameraCapture());
				communitySectionLinking.setIsImageCapture(setCommunityEvidenceCaptureFlagsRequest.getIsImageCapture());
				communitySectionLinking.setIsVideoCapture(setCommunityEvidenceCaptureFlagsRequest.getIsVideoCapture());
				communitySectionLinking.setIsAudioCapture(setCommunityEvidenceCaptureFlagsRequest.getIsAudioCapture());
				
				communitySectionLinkingRepository.save(communitySectionLinking);		
				
			}}
		    
		    return "Flags set successfully";
		    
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
	public GetCommunityEvidenceCaptureFlagsResponse getCommunityEvidenceCaptureFlags(GetCommunityEvidenceCaptureFlagsRequest getCommunityEvidenceCaptureFlagsRequest,UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getCommunityEvidenceCaptureFlags method");
		
		try {
			
			if(getCommunityEvidenceCaptureFlagsRequest.getCommunityId() != null) {
			
			List<CommunitySectionLinking> communitySectionLinkinglist = communitySectionLinkingRepository.findByCommunityIdAndIsActive(getCommunityEvidenceCaptureFlagsRequest.getCommunityId(),Boolean.TRUE);
			
			GetCommunityEvidenceCaptureFlagsResponse  getCommunityEvidenceCaptureFlagsResponse = new GetCommunityEvidenceCaptureFlagsResponse();
			
		    for(CommunitySectionLinking communitySectionLinking : communitySectionLinkinglist ) {
			
			if("Mobile Config".equalsIgnoreCase(communitySectionLinking.getSectionName())) {
				
				getCommunityEvidenceCaptureFlagsResponse = new GetCommunityEvidenceCaptureFlagsResponse(communitySectionLinking.getIsImageCapture()!=null?communitySectionLinking.getIsImageCapture():Boolean.TRUE,
						communitySectionLinking.getIsCameraCapture()!=null?communitySectionLinking.getIsCameraCapture():Boolean.TRUE,
								communitySectionLinking.getIsVideoCapture()!=null?communitySectionLinking.getIsVideoCapture():Boolean.TRUE,
										communitySectionLinking.getIsAudioCapture()!=null?communitySectionLinking.getIsAudioCapture():Boolean.TRUE);
				
			}}
		    
		    return getCommunityEvidenceCaptureFlagsResponse;
		    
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
	public GetGlobalFiltersForCommunityResponse getGlobalFiltersForCommunity(GetGlobalFiltersForCommunityRequest getGlobalFiltersForCommunityRequest,UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getGlobalFiltersForCommunity method");
		
		try {
			 ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				String jsonString = objectMapper.writeValueAsString(getGlobalFiltersForCommunityRequest);

			if(communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString,"getGlobalFiltersForCommunity")) {
				logger.error("Fetching Cache data from database getGlobalFiltersForCommunity");
				CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(jsonString,"getGlobalFiltersForCommunity");
				
				return communityCacheData.getGetGlobalFiltersForCommunityResponse();
			}
			else {
				if(getGlobalFiltersForCommunityRequest.getCommunityId() != null) {
					
					GetGlobalFiltersForCommunityResponse getGlobalFiltersForCommunityResponse = new GetGlobalFiltersForCommunityResponse();
					
					//setting registration questions filters
					
					GetRegistrationQuestionsRequest getRegistrationQuestionsRequest = new GetRegistrationQuestionsRequest();
					
					getRegistrationQuestionsRequest.setCommunityId(getGlobalFiltersForCommunityRequest.getCommunityId());
					getRegistrationQuestionsRequest.setLanguageId(getGlobalFiltersForCommunityRequest.getLanguageId());
					getRegistrationQuestionsRequest.setIsFilters(Boolean.TRUE);		
					
					List<GetRegistrationQuestionsResponse> registrationFilter = registrationServiceImpl.getRegistrationQuestionsForDashboard(getRegistrationQuestionsRequest,userDTO);
					
					//setting service filters
					
					List<ServiceFilters> serviceFiltersList = new ArrayList();
					
					List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByServiceIdAsc(getGlobalFiltersForCommunityRequest.getCommunityId(),getGlobalFiltersForCommunityRequest.getLanguageId());
					
					for(MasterService ms : masterServiceList) {
						
						ServiceFilters serviceFilters = new ServiceFilters();
						
						GetQuestionsByServiceRequest request = new GetQuestionsByServiceRequest();
						
						request.setCommunityId(getGlobalFiltersForCommunityRequest.getCommunityId());	
						request.setServiceId(ms.getServiceId());
						request.setLanguageId(getGlobalFiltersForCommunityRequest.getLanguageId());
						List<GetQuestionsByServiceResponse> currentFilter = getInvolvedService.getQuestionsByServiceId(request, userDTO);
						serviceFilters.setServiceQuestions(currentFilter);	
						serviceFiltersList.add(serviceFilters);				
					}
					
					// setting survey filters
					
					List<SurveyFilters> surveyFiltersList = new ArrayList();
					
					List<MasterSurvey> masterSurveyList = masterSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(getGlobalFiltersForCommunityRequest.getCommunityId(),getGlobalFiltersForCommunityRequest.getLanguageId());
					
					for(MasterSurvey mastersurvey : masterSurveyList ) {
						
						List<SurveySection> surveySectionList = surveySectionRepository.findByCommunityIdAndLanguageIdAndSurveyIdAndIsActiveTrue(getGlobalFiltersForCommunityRequest.getCommunityId(),getGlobalFiltersForCommunityRequest.getLanguageId(),mastersurvey.getSurveyId());
						
						for(SurveySection surveySection : surveySectionList) {
							
							SurveyFilters surveyFilters = new SurveyFilters();
							
							GetSurveySectionQuestionsBySectionIdRequest surveyrequest = new GetSurveySectionQuestionsBySectionIdRequest();
							
							surveyrequest.setCommunityId(getGlobalFiltersForCommunityRequest.getCommunityId());
							surveyrequest.setLanguageId(getGlobalFiltersForCommunityRequest.getLanguageId());
							surveyrequest.setSurveyId(mastersurvey.getSurveyId());
							surveyrequest.setSectionId(surveySection.getSectionId());
							
							List<GetSurveySectionQuestionsBySectionIdResponse> currentsurveyfilter = surveyService.getSurveyQuestionsForDashboard(surveyrequest,userDTO);
							
							surveyFilters.setSurveyQuestions(currentsurveyfilter);	
							surveyFiltersList.add(surveyFilters);		
							
						}
					}
					
					getGlobalFiltersForCommunityResponse.setRegistrationQuestionsFilters(registrationFilter);
					getGlobalFiltersForCommunityResponse.setServiceFilters(serviceFiltersList);	
					getGlobalFiltersForCommunityResponse.setSurveyFilters(surveyFiltersList);
					getGlobalFiltersForCommunityResponse.setLanguageId(getGlobalFiltersForCommunityRequest.getLanguageId());
					//setting nearme facilities
					try {
					GetNearmeByCommunityIdRequest getNearmeByCommunityIdRequest = new GetNearmeByCommunityIdRequest();
					
					getNearmeByCommunityIdRequest.setCommunityId(getGlobalFiltersForCommunityRequest.getCommunityId());
					getNearmeByCommunityIdRequest.setIsactive(1);
					getNearmeByCommunityIdRequest.setLanguageId(getGlobalFiltersForCommunityRequest.getLanguageId().intValue());
					
					List<GetNearmeByCommunityIdResponse> nearmeFilter = nearmeService.getNearmeByCommunityId(getNearmeByCommunityIdRequest,userDTO);
					
					getGlobalFiltersForCommunityResponse.setNearmeFilters(nearmeFilter);
					}catch (Exception e) {
	                    logger.error(e);

	                }
					
					//setting location filters
					
					GetFilterByLocationForCommunityRequest getFilterByLocationForCommunityRequest = new GetFilterByLocationForCommunityRequest();
					
					getFilterByLocationForCommunityRequest.setCommunityId(getGlobalFiltersForCommunityRequest.getCommunityId());
					
					JSONArray locationFilter = caseSetServiceImpl.getFilerByLocationForCommunityId(getFilterByLocationForCommunityRequest, userDTO);
					
					getGlobalFiltersForCommunityResponse.setLocationFilters(locationFilter);
					
					asyncServiceImpl.saveDataInCommunityGlobalFiltersCachingData(jsonString,
							getGlobalFiltersForCommunityResponse,"getGlobalFiltersForCommunity");
					
					return getGlobalFiltersForCommunityResponse;
			
			    
				}
					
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
	public OverviewResponseWithGlobalFilters getOverviewContentWithGlobalFilters(
			GetOverviewContentWithGlobalFiltersRequest getOverviewContentWithGlobalFiltersRequest, UserDTO userDTO) {
		logger.info("CommunityServiceImpl - Inside getOverviewContentWithGlobalFilters method");
		try {
			OverviewResponseWithGlobalFilters overviewResponse = new OverviewResponseWithGlobalFilters();
			
			if(getOverviewContentWithGlobalFiltersRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(getOverviewContentWithGlobalFiltersRequest.getCommunityId(),getOverviewContentWithGlobalFiltersRequest.getRoleId()) && getOverviewContentWithGlobalFiltersRequest.getIsDefaultFilters()) {
				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getOverviewContentWithGlobalFiltersRequest.getRoleId(),getOverviewContentWithGlobalFiltersRequest.getCommunityId());
				FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
				if(globalFilters.getGeoLocationFilter() != null) {
					JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
					if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
						filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,getOverviewContentWithGlobalFiltersRequest.getCommunityId());
						if(filterCriteriaBasedOnLocations != null) {
							globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);				
						}
						else {
							globalFilters.setLocationFilters(null);
						}
					}
				}
				if(getOverviewContentWithGlobalFiltersRequest.getForNewDesignMonthWise())
				{
					globalFilters.setDateFilter(getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getDateFilter());
					
				}
				getOverviewContentWithGlobalFiltersRequest.setGlobalFilters(globalFilters);   
			}
			if(getOverviewContentWithGlobalFiltersRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(getOverviewContentWithGlobalFiltersRequest.getCommunityId(),getOverviewContentWithGlobalFiltersRequest.getRoleId()) && !getOverviewContentWithGlobalFiltersRequest.getIsDefaultFilters()) {
				GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getOverviewContentWithGlobalFiltersRequest.getRoleId(),getOverviewContentWithGlobalFiltersRequest.getCommunityId());
				GlobalFilters aggregatedGlobalFilter = globalFiltersAggregation(globalFilters,getOverviewContentWithGlobalFiltersRequest.getGlobalFilters());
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
				getOverviewContentWithGlobalFiltersRequest.setGlobalFilters(aggregatedGlobalFilter);   
			}
			if(getOverviewContentWithGlobalFiltersRequest.getForNewDesignMonthWise())
			{
				getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().setDateFilter(getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getDateFilter());
				
			}
			
			if (getOverviewContentWithGlobalFiltersRequest.getLanguageId() == null)
				getOverviewContentWithGlobalFiltersRequest.setLanguageId(1);
			if (getOverviewContentWithGlobalFiltersRequest.getCommunityId() != null) {
				
				List<CaseSetProjection> listCaseSetProjectionForService= new ArrayList<>();

				List<CaseSetForService> listOfCaseSetForService = new ArrayList<CaseSetForService> ();
				if(getOverviewContentWithGlobalFiltersRequest.getGlobalFilters() != null && getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
					listOfCaseSetForService = caseSetServiceRepository
							.findByCommunityIdAndIsActiveTrueAndCreatedDateBetweenOrderByServiceId(getOverviewContentWithGlobalFiltersRequest.getCommunityId(),getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(),
									getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());
				}
				
				else {
//					listOfCaseSetForService = caseSetServiceRepository
//							.findByCommunityIdAndIsActiveTrueOrderByServiceId(getOverviewContentWithGlobalFiltersRequest.getCommunityId());
					listCaseSetProjectionForService=caseSetServiceRepository.findProjectedByCommunityIdAndIsActiveTrueOrderByServiceId(getOverviewContentWithGlobalFiltersRequest.getCommunityId());	
				}
				
	     /*List<CaseSetForService> casesAfterFilters = new ArrayList<CaseSetForService>();
				
				if(getOverviewContentWithGlobalFiltersRequest.getGlobalFilters() != null && getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getRegistrationInfoFilter() != null) {
					for(CaseSetForService currentCase : listOfCaseSetForService) {
						
						UserRegistrationInfo info = userRegistrationInfoRepository.findByUserIdAndCommunityId(currentCase.getUserId() , getOverviewContentWithGlobalFiltersRequest.getCommunityId());
						if(info !=null && info.getRegistrationInfoList() != null && info.getRegistrationInfoList().getRegistrationInfo() != null) {
							for(RegistrationInfo currentInfo : info.getRegistrationInfoList().getRegistrationInfo() ) {
								
								for(RegistrationInfoFilter currentFilter : getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getRegistrationInfoFilter()) {
								
								if(currentInfo.getQuestionId() == currentFilter.getQuestionId()){
									if(currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0))).equalsIgnoreCase(currentFilter.getOption())){
										casesAfterFilters.add(currentCase);
										}
								
								}
								}
							}
						
						}
						}
					listOfCaseSetForService = casesAfterFilters;
				}*/
				
				Set<Long> userIds = new HashSet<>();
				
				if(getOverviewContentWithGlobalFiltersRequest.getGlobalFilters() != null) {
					listOfCaseSetForService = caseSetServiceImpl.getCaseListAfterGlobalFilters(listOfCaseSetForService,getOverviewContentWithGlobalFiltersRequest.getGlobalFilters(),getOverviewContentWithGlobalFiltersRequest.getCommunityId())	;
					
					listOfCaseSetForService.forEach(caseSetService -> {
						if (caseSetService.getUserId() != null)
							userIds.add(caseSetService.getUserId());
					});
				}else {
				
					listCaseSetProjectionForService.forEach(caseSetService -> {
						if (caseSetService.getUserId() != null)
							userIds.add(caseSetService.getUserId());
					});
				
				}
				Set<Long> userIdsNew = new HashSet<>();
				
				if(getOverviewContentWithGlobalFiltersRequest.getRoleType()!=null) {
					for(Long userId:userIds) {
						User user = userRepository.findByIdAndCommunityId(userId, getOverviewContentWithGlobalFiltersRequest.getCommunityId());
						if(user!=null && user.getRoleType()!=null && user.getRoleType().equalsIgnoreCase(getOverviewContentWithGlobalFiltersRequest.getRoleType())){
							userIdsNew.add(userId);
							}
						}
					overviewResponse.setNumberOfUsersWhoRaiseCase(userIdsNew.size());
				}
				else {
				overviewResponse.setNumberOfUsersWhoRaiseCase(userIds.size());
				}

				// get users for given community
				List<User> users = new ArrayList<User>();
				List<UserRoleProjection>listUserRoleProjections= new ArrayList<>();
				if(getOverviewContentWithGlobalFiltersRequest.getGlobalFilters() != null && getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
					users = userRepository
							.findByCommunityIdAndIsActiveTrueAndCreatedDateBetween(getOverviewContentWithGlobalFiltersRequest.getCommunityId(),getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(),
									getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());
				}
				else {
//				users = userRepository
//						.findByCommunityIdAndIsActiveTrue(getOverviewContentWithGlobalFiltersRequest.getCommunityId());
					listUserRoleProjections=userRepository.findProjectedByCommunityIdAndIsActiveTrue(getOverviewContentWithGlobalFiltersRequest.getCommunityId());
				}
				
				List<User> usersAfterFilters = new ArrayList<User>();
				
				/*if(getOverviewContentWithGlobalFiltersRequest.getGlobalFilters() != null && getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getRegistrationInfoFilter() != null) {
					for(User currentUser : users) {
						
						UserRegistrationInfo info = userRegistrationInfoRepository.findByUserIdAndCommunityId(currentUser.getId() , getOverviewContentWithGlobalFiltersRequest.getCommunityId());
						if(info !=null && info.getRegistrationInfoList() != null && info.getRegistrationInfoList().getRegistrationInfo() != null) {
							for(RegistrationInfo currentInfo : info.getRegistrationInfoList().getRegistrationInfo() ) {
								
								for(RegistrationInfoFilter currentFilter : getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getRegistrationInfoFilter()) {
								
								if((int)currentInfo.getQuestionId() == (int)currentFilter.getQuestionId() ){
									if((!currentInfo.getOptionMap().isEmpty() && currentInfo.getResponse()!=null && !currentInfo.getResponse().isEmpty() && currentInfo.getResponse().get(0)!=null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0)))!=null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0))).equalsIgnoreCase(currentFilter.getOption())) 
										 || (currentInfo.getDependentQuestionsList()!=null && !currentInfo.getDependentQuestionsList().isEmpty() && caseSetServiceImpl.containsDependentResponse(currentInfo.getDependentQuestionsList(),currentFilter.getOption()))){
										if(!usersAfterFilters.contains(currentUser)) {
										usersAfterFilters.add(currentUser);
										}}
								
								}}
								
								
							}
						
						}
						}
					users = usersAfterFilters;
				}*/
				Map<Long,List<String>> options  = new HashMap<>();
				if(getOverviewContentWithGlobalFiltersRequest.getGlobalFilters() != null && getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getRegistrationInfoFilter() != null) {
					for(RegistrationInfoFilter currentFilter : getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getRegistrationInfoFilter()) {
						if(options.containsKey((long)currentFilter.getQuestionId())){
							List<String> optionMap = options.get((long)currentFilter.getQuestionId());
							optionMap.add(currentFilter.getOption());
							options.put((long)currentFilter.getQuestionId(), optionMap);
							}
						
						else {
							List<String> optionMap = new ArrayList<>();
							optionMap.add(currentFilter.getOption());
							options.put((long)currentFilter.getQuestionId(), optionMap);
						}
								}
					
					for(Map.Entry<Long, List<String>> currentFilter : options.entrySet()) {
						List<User> usersAfterRegistrationFilters = new ArrayList<User>();
						usersAfterRegistrationFilters = userServiceImplHelper.getUserListAfterRegistrationGlobalFilter(users,getOverviewContentWithGlobalFiltersRequest.getCommunityId(),currentFilter);
						users = usersAfterRegistrationFilters;
						
					}
				}
				
				if(getOverviewContentWithGlobalFiltersRequest.getGlobalFilters() != null && getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getLocationFilters() !=null ) {
					users = userServiceImplHelper.filterUserListByLocations(getOverviewContentWithGlobalFiltersRequest.getCommunityId(),
							getOverviewContentWithGlobalFiltersRequest.getGlobalFilters().getLocationFilters(),users);
					}
				
				if(null == getOverviewContentWithGlobalFiltersRequest.getGlobalFilters()) {
					long applicantCount = listUserRoleProjections.stream().filter(user -> "Applicant".equalsIgnoreCase(user.getRoleType()))
							.count();

					long guestCount = listUserRoleProjections.stream().filter(user -> "GuestUser".equalsIgnoreCase(user.getRoleType()))
							.count();

					long patientCount = listUserRoleProjections.stream().filter(user -> "Patient".equalsIgnoreCase(user.getRoleType()))
							.count();
					
	                long MDRTBCount = listUserRoleProjections.stream().filter(user -> "MDR-TB".equalsIgnoreCase(user.getRoleType())).count(); //pakistan specific roletype
							
					
					long DSTBCount = listUserRoleProjections.stream().filter(user -> "DS-TB".equalsIgnoreCase(user.getRoleType())) .count(); //pakistan specific roletype

					if(getOverviewContentWithGlobalFiltersRequest.getRoleType()!=null) {
						
						long Count = listUserRoleProjections.stream().filter(user -> getOverviewContentWithGlobalFiltersRequest.getRoleType().equalsIgnoreCase(user.getRoleType())) .count(); //pakistan specific roletype
						
						overviewResponse.setNumberOfApplicants(Count);
						
						overviewResponse.setNumberOfApplicantAndGuestUsers(Count);
						
					}
					
					else {
					overviewResponse.setNumberOfApplicants(applicantCount+ DSTBCount + MDRTBCount);
					}
					if("6b35af9c8d47f9beebc5d0535dc09cd5".equalsIgnoreCase(getOverviewContentWithGlobalFiltersRequest.getCommunityId()))
					{
						long whatsappUserCount = users.stream()
							    .filter(user -> user.getCommunicationDetails() != null) // check communicationDetails not null
							    .filter(user -> "whatsapp".equalsIgnoreCase(user.getCommunicationDetails().getChannel())) // check channel
							    .count();
						overviewResponse.setNumberOfApplicantAndGuestUsers((applicantCount + guestCount + patientCount + DSTBCount + MDRTBCount)-whatsappUserCount);
					}else
					{
					overviewResponse.setNumberOfApplicantAndGuestUsers(applicantCount + guestCount + patientCount + DSTBCount + MDRTBCount);
					}
					
				}else {
					long applicantCount = users.stream().filter(user -> "Applicant".equalsIgnoreCase(user.getRoleType()))
							.count();
	
					long guestCount = users.stream().filter(user -> "GuestUser".equalsIgnoreCase(user.getRoleType()))
							.count();
	
					long patientCount = users.stream().filter(user -> "Patient".equalsIgnoreCase(user.getRoleType()))
							.count();
					
	                long MDRTBCount = users.stream().filter(user -> "MDR-TB".equalsIgnoreCase(user.getRoleType())).count(); //pakistan specific roletype
							
					
					long DSTBCount = users.stream().filter(user -> "DS-TB".equalsIgnoreCase(user.getRoleType())) .count(); //pakistan specific roletype
				
				
				// filter applicants
				
				if(getOverviewContentWithGlobalFiltersRequest.getRoleType()!=null) {
					
					long Count = users.stream().filter(user -> getOverviewContentWithGlobalFiltersRequest.getRoleType().equalsIgnoreCase(user.getRoleType())) .count(); //pakistan specific roletype
					
					overviewResponse.setNumberOfApplicants(Count);
					
					overviewResponse.setNumberOfApplicantAndGuestUsers(Count);
					
				}
				
				else {
				overviewResponse.setNumberOfApplicants(applicantCount+ DSTBCount + MDRTBCount);
				
				if("6b35af9c8d47f9beebc5d0535dc09cd5".equalsIgnoreCase(getOverviewContentWithGlobalFiltersRequest.getCommunityId()))
				{
					long whatsappUserCount = users.stream()
						    .filter(user -> user.getCommunicationDetails() != null) // check communicationDetails not null
						    .filter(user -> "whatsapp".equalsIgnoreCase(user.getCommunicationDetails().getChannel())) // check channel
						    .count();
					overviewResponse.setNumberOfApplicantAndGuestUsers((applicantCount + guestCount + patientCount + DSTBCount + MDRTBCount)-whatsappUserCount);
				}else
				{
				overviewResponse.setNumberOfApplicantAndGuestUsers(applicantCount + guestCount + patientCount + DSTBCount + MDRTBCount);
				}
				}
				}
				return overviewResponse;
				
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

	// Helper method to process default filters
	private void processDefaultFilters(GetOverviewContentWithGlobalFiltersRequest request,
			GlobalFilters globalFilters) {
		FilterCriteriaBasedOnLocations locationFilters = setLocationFilters(globalFilters, request.getCommunityId());
		if (locationFilters != null) {
			globalFilters.setLocationFilters(locationFilters);
		}
		if (request.getForNewDesignMonthWise()) {
			globalFilters.setDateFilter(request.getGlobalFilters().getDateFilter());
		}
		request.setGlobalFilters(globalFilters);
	}

	// Helper method to fetch case set services
	private List<CaseSetForService> fetchCaseSetServices(GetOverviewContentWithGlobalFiltersRequest request) {
		if (request.getGlobalFilters() != null && request.getGlobalFilters().getDateFilter() != null) {
			return caseSetServiceRepository.findByCommunityIdAndIsActiveTrueAndCreatedDateBetweenOrderByServiceId(
					request.getCommunityId(), request.getGlobalFilters().getDateFilter().getFrom(),
					request.getGlobalFilters().getDateFilter().getTo());
		}
		return caseSetServiceRepository.findByCommunityIdAndIsActiveTrueOrderByServiceId(request.getCommunityId());
	}

	// Helper method to extract unique user IDs from case sets
	private Set<Long> extractUserIds(List<CaseSetForService> caseSetServices) {
		return caseSetServices.stream().filter(caseSet -> caseSet.getUserId() != null).map(CaseSetForService::getUserId)
				.collect(Collectors.toSet());
	}

	// Helper method to filter users by role type
	private Set<Long> filterUsersByRoleType(GetOverviewContentWithGlobalFiltersRequest request, Set<Long> userIds) {
		if (request.getRoleType() == null) {
			return userIds;
		}
		return userIds.stream().filter(userId -> {
			User user = userRepository.findByIdAndCommunityId(userId, request.getCommunityId());
			return user != null && request.getRoleType().equalsIgnoreCase(user.getRoleType());
		}).collect(Collectors.toSet());
	}

	// Helper method to fetch users with global filters
	private List<User> fetchUsersWithFilters(GetOverviewContentWithGlobalFiltersRequest request) {
		if (request.getGlobalFilters() != null && request.getGlobalFilters().getDateFilter() != null) {
			return userRepository.findByCommunityIdAndIsActiveTrueAndCreatedDateBetween(request.getCommunityId(),
					request.getGlobalFilters().getDateFilter().getFrom(),
					request.getGlobalFilters().getDateFilter().getTo());
		}
		return userRepository.findByCommunityIdAndIsActiveTrue(request.getCommunityId());
	}

	// Helper method to apply global filters to users
	private List<User> applyGlobalFiltersToUsers(GetOverviewContentWithGlobalFiltersRequest request, List<User> users) {
		if (request.getGlobalFilters() != null) {
			if (request.getGlobalFilters().getRegistrationInfoFilter() != null) {
				users = applyRegistrationFilters(request, users);
			}
			if (request.getGlobalFilters().getLocationFilters() != null) {
				users = userServiceImplHelper.filterUserListByLocations(request.getCommunityId(),
						request.getGlobalFilters().getLocationFilters(), users);
			}
		}
		return users;
	}

	// Helper method to apply registration filters
	private List<User> applyRegistrationFilters(GetOverviewContentWithGlobalFiltersRequest request, List<User> users) {
		Map<Long, List<String>> options = request.getGlobalFilters().getRegistrationInfoFilter().stream()
				.collect(Collectors.groupingBy(filter -> Long.valueOf(filter.getQuestionId()), // Convert Integer to
																								// Long
						Collectors.mapping(RegistrationInfoFilter::getOption, Collectors.toList())));

		for (Map.Entry<Long, List<String>> entry : options.entrySet()) {
			users = userServiceImplHelper.getUserListAfterRegistrationGlobalFilter(users, request.getCommunityId(), entry);
		}
		return users;
	}

	// Helper method to calculate user counts
	private void calculateUserCounts(GetOverviewContentWithGlobalFiltersRequest request,
			OverviewResponseWithGlobalFilters response, List<User> users) {

		Map<String, Long> roleCounts = users.stream()
				.collect(Collectors.groupingBy(User::getRoleType, Collectors.counting()));

		long applicantCount = roleCounts.getOrDefault("Applicant", 0L) + roleCounts.getOrDefault("MDR-TB", 0L)
				+ roleCounts.getOrDefault("DS-TB", 0L);

		long totalUsers = roleCounts.values().stream().mapToLong(Long::longValue).sum();

		if (request.getRoleType() != null) {
			response.setNumberOfApplicants(roleCounts.getOrDefault(request.getRoleType(), 0L));
			response.setNumberOfApplicantAndGuestUsers(roleCounts.getOrDefault(request.getRoleType(), 0L));
		} else {
			response.setNumberOfApplicants(applicantCount);
			response.setNumberOfApplicantAndGuestUsers(totalUsers);
		}
	}

	// Helper method to set location filters
	private FilterCriteriaBasedOnLocations setLocationFilters(GlobalFilters globalFilters, String communityId) {
		JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
		if (geoLocationFilterData != null && !geoLocationFilterData.isEmpty()) {
			return setLocationBasedData(geoLocationFilterData, communityId);
		}
		return null;
	}

	
	private boolean emailValidation(String email) {
		boolean flag = false;
		try {
			String regex = "^(?=.{1,64}@)[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*@[^-][A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,6})$";
			Pattern pattern = Pattern.compile(regex);  
			Matcher matcher = pattern.matcher(email); 
			flag =  matcher.matches();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return flag;
		 
		  
	}

	@Override
	public String setCommunityForCloning(SetCommunityForCloningRequest setCommunityForCloningRequest,UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside setCommunityForCloning method");
		
		try {
			
			if(setCommunityForCloningRequest.getCommunityId() != null && communityRepository.existsById(setCommunityForCloningRequest.getCommunityId())){			
		    
				Community community = communityRepository.findById(setCommunityForCloningRequest.getCommunityId()).get();
				
				community.setIsactive(setCommunityForCloningRequest.getIsActive()!=null ? setCommunityForCloningRequest.getIsActive(): Boolean.FALSE);
				save(community);
				return "community set for cloning";
				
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
	public String raiseJiraIssueForCommunity(RaiseJiraIssueForCommunityRequest raiseJiraIssueForCommunityRequest,UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside raiseJiraIssueForCommunity method");
		
		try {
			
			if(raiseJiraIssueForCommunityRequest.getCommunityId() != null){			
		    
				return jiraIssueCreate.createJiraIssue(raiseJiraIssueForCommunityRequest.getCommunityId(),raiseJiraIssueForCommunityRequest.getSummary(),raiseJiraIssueForCommunityRequest.getDescription());				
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
	public String setJiraFeeedbackForCommunity(SetJiraFeeedbackForCommunityRequest setJiraFeeedbackForCommunityRequest,UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside setJiraFeeedbackForCommunity method");
		
		try {
			
			if(setJiraFeeedbackForCommunityRequest.getCommunityId() != null && communityRepository.existsById(setJiraFeeedbackForCommunityRequest.getCommunityId())){			
		    
				JiraConfiguration jiraConfiguration = jiraConfigurationRepository.findByCommunityId(setJiraFeeedbackForCommunityRequest.getCommunityId());
				
				if(jiraConfiguration!=null) {
					jiraConfiguration.setUsername(setJiraFeeedbackForCommunityRequest.getUsername());
					jiraConfiguration.setApiKey(setJiraFeeedbackForCommunityRequest.getApiKey());
					jiraConfiguration.setIsJiraFeedback(setJiraFeeedbackForCommunityRequest.getIsJiraFeedback()!=null?setJiraFeeedbackForCommunityRequest.getIsJiraFeedback():Boolean.FALSE);
					jiraConfigurationRepository.save(jiraConfiguration);
					
				}
				
				else {
					JiraConfiguration data = new JiraConfiguration(SequenceGenerator.generateSequence(JiraConfiguration.SEQUENCE_NAME),setJiraFeeedbackForCommunityRequest.getCommunityId(),
							setJiraFeeedbackForCommunityRequest.getUsername(),setJiraFeeedbackForCommunityRequest.getApiKey(),setJiraFeeedbackForCommunityRequest.getProjectKey()!=null?setJiraFeeedbackForCommunityRequest.getProjectKey():null,
									setJiraFeeedbackForCommunityRequest.getPriorityId()!=null?setJiraFeeedbackForCommunityRequest.getPriorityId():null,setJiraFeeedbackForCommunityRequest.getIssueId()!=null?setJiraFeeedbackForCommunityRequest.getIssueId():null,setJiraFeeedbackForCommunityRequest.getIsJiraFeedback());
					jiraConfigurationRepository.save(data);			
				}
				
				
				return "flag set successfully";
				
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
	public JiraConfiguration getJiraFeeedbackForCommunity(GetJiraFeeedbackForCommunityRequest getJiraFeeedbackForCommunityRequest,UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getJiraFeeedbackForCommunity method");
		
		try {
			
			if(getJiraFeeedbackForCommunityRequest.getCommunityId() != null && communityRepository.existsById(getJiraFeeedbackForCommunityRequest.getCommunityId())){			
		    
				JiraConfiguration jiraConfiguration = jiraConfigurationRepository.findByCommunityId(getJiraFeeedbackForCommunityRequest.getCommunityId());
				
				if(jiraConfiguration == null) {
					JiraConfiguration response = new JiraConfiguration();
					response.setIsJiraFeedback(Boolean.FALSE);	
					return response;
				}
		      return jiraConfiguration;
				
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
	public String setJiraFeeedbackAttachmnetForCommunity(SetJiraFeeedbackAttachmnetForCommunityRequest setJiraFeeedbackAttachmnetForCommunityRequest,UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside setJiraFeeedbackAttachmnetForCommunity method");
		
		try {
			
			if(setJiraFeeedbackAttachmnetForCommunityRequest.getCommunityId() != null && communityRepository.existsById(setJiraFeeedbackAttachmnetForCommunityRequest.getCommunityId())){			
		    
				jiraIssueCreate.addAttachmentToJIRA(setJiraFeeedbackAttachmnetForCommunityRequest.getCommunityId(),setJiraFeeedbackAttachmnetForCommunityRequest.getIssueId(),setJiraFeeedbackAttachmnetForCommunityRequest.getFilePath());				
				
				
				return "attached added successfully";
				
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
	public GetOperationalOverviewContentResponse getOperationalOverviewContent(
			GetOperationalOverviewContentRequest getOperationalOverviewContentRequest, UserDTO userDTO) {
		
		try {
			GetOperationalOverviewContentResponse overviewResponse = new GetOperationalOverviewContentResponse();
			if (getOperationalOverviewContentRequest.getLanguageId() == null)
				getOperationalOverviewContentRequest.setLanguageId(1);
			if (getOperationalOverviewContentRequest.getCommunityId() != null) {

				CommunityChannelLinking linkedChannels = communityChannelLinkingRepository
						.findByCommunityId(getOperationalOverviewContentRequest.getCommunityId());
				List<CaseSetForService> listOfCaseSetForService = caseSetServiceRepository
						.findByCommunityIdAndIsActiveTrueOrderByServiceId(getOperationalOverviewContentRequest.getCommunityId());

				List<MasterChannelType> masterChannelTypes = masterChannelTypeRepository.findAll();
				Set<Long> userIds = new HashSet<>();
				List<MasterService> masterServices = masterServiceRepository
						.findByCommunityIdAndLanguageIdAndIsActiveTrue(getOperationalOverviewContentRequest.getCommunityId(),
								Long.valueOf(getOperationalOverviewContentRequest.getLanguageId()));
				listOfCaseSetForService.forEach(caseSetService -> {
					if (caseSetService.getUserId() != null)
						userIds.add(caseSetService.getUserId());
				});

				// get users for given community
				List<User> users = userRepository
						.findByCommunityIdAndIsActiveTrue(getOperationalOverviewContentRequest.getCommunityId());
				overviewResponse.setNumberOfUsersWhoRaiseCase(userIds.size());
				long applicantCount = users.stream().filter(user -> "Applicant".equalsIgnoreCase(user.getRoleType()))
						.count();

				long guestCount = users.stream().filter(user -> "GuestUser".equalsIgnoreCase(user.getRoleType()))
						.count();

				long patientCount = users.stream().filter(user -> "Patient".equalsIgnoreCase(user.getRoleType()))
						.count();
				
                long MDRTBCount = users.stream().filter(user -> "MDR-TB".equalsIgnoreCase(user.getRoleType())).count(); //pakistan specific roletype
						
				
				long DSTBCount = users.stream().filter(user -> "DS-TB".equalsIgnoreCase(user.getRoleType())) .count(); //pakistan specific roletype

				// filter applicants
				overviewResponse.setNumberOfApplicants(applicantCount+ DSTBCount + MDRTBCount);
				overviewResponse.setNumberOfGuestUsers(guestCount);
				overviewResponse.setNumberOfApplicantAndGuestUsers(applicantCount + guestCount + patientCount + DSTBCount + MDRTBCount);
				overviewResponse.setNumberOfForumChatUsers(users
						.stream().filter(
								user -> user.getRoleType() != null
										&& Constants.APPLICANT_ROLE_TYPE.contains(user.getRoleType())
										&& user.getForumDetails() != null
										&& user.getForumDetails().stream()
												.anyMatch(ForumApprovalDetails::getForumChatApproval)).count());
				List<ChannelSpecificCount> channelSpecificCountList = new ArrayList<ChannelSpecificCount>();

				if (linkedChannels != null && linkedChannels.getChannelDetails().size() > 0) {

					for (ChannelDetails channelDetails : linkedChannels.getChannelDetails()) {

						ChannelSpecificCount channelSpecificCounts = new ChannelSpecificCount();
						Optional<MasterChannelType> masterChannelTypeOpt = masterChannelTypes.stream()
								.filter(masterChannel -> channelDetails.getChannelName().toLowerCase()
										.equalsIgnoreCase(masterChannel.getChannelName().toLowerCase()))
								.findAny();
						if (masterChannelTypeOpt.isPresent()) {
							MasterChannelType masterChannelType = masterChannelTypeOpt.get();
//							if ("whatsapp".contains(masterChannelType.getChannelName().toLowerCase())
//									|| "ivr".contains(masterChannelType.getChannelName().toLowerCase())) {
							// code commented because of user registration count is wrong
							
							if ("ivr".contains(masterChannelType.getChannelName().toLowerCase())) {
								channelSpecificCounts.setChannelCount(users.stream().filter(user -> user
										.getCommunicationDetailLst() != null
										&& user.getCommunicationDetailLst().stream().anyMatch(
												channelCount -> channelCount.getChannel() != null && masterChannelType
														.getChannelName().toLowerCase()
														.equalsIgnoreCase(channelCount.getChannel().toLowerCase())))
										.count());

							} else
								channelSpecificCounts.setChannelCount(users.stream()
										.filter(user -> user.getCommunicationDetails() != null
												&& user.getCommunicationDetails().getChannel() != null 
												&& user.getRoleType()!= null && !"GuestUser".equalsIgnoreCase(user.getRoleType())
												&& masterChannelType.getChannelName().toLowerCase().equalsIgnoreCase(
														user.getCommunicationDetails().getChannel().toLowerCase()))
										.count());

							channelSpecificCounts.setChannelType(masterChannelType.getChannelType());
							channelSpecificCounts.setChannelName(masterChannelType.getChannelName());
							channelSpecificCounts.setChannelShortName(masterChannelType.getChannelShortName());

							channelSpecificCountList.add(channelSpecificCounts);
						}
					}
					overviewResponse.setChannelSpecificUserCount(channelSpecificCountList);
					
					
				}
				GetUserCountForDashboardRequest getDetailsOfDashboardRequest = new GetUserCountForDashboardRequest();
				getDetailsOfDashboardRequest.setCommunityId(getOperationalOverviewContentRequest.getCommunityId());
				getDetailsOfDashboardRequest.setLanguageId(getOperationalOverviewContentRequest.getLanguageId());			
				overviewResponse.setRegistrationInfoAnalysis(registrationInfoAnalysis(getDetailsOfDashboardRequest));

				// Service related count

			

				Long totalCount = listOfCaseSetForService != null ? Long.valueOf(listOfCaseSetForService.size()) : 0L;
				List<MasterCaseStatus> masterCaseStatusList = masterCaseStatusRepository.findByIsactive(Boolean.TRUE);

				Long countByLanguageId = listOfCaseSetForService.stream().filter(service -> Long
						.valueOf(getDetailsOfDashboardRequest.getLanguageId()).equals(service.getLanguageId())).count();

				List<ServiceSpecificCount> serviceSpecificCountList = new ArrayList<ServiceSpecificCount>();

				for (MasterService masterService : masterServices) {

					ServiceSpecificCount serviceSpecificCount = new ServiceSpecificCount();

					Long serviceResponseCount = listOfCaseSetForService.stream()
							.filter(service -> masterService.getServiceId().equals(service.getServiceId())).count();

					Long languageSpecficResponseCount = listOfCaseSetForService.stream()
							.filter(survey -> masterService.getServiceId().equals(survey.getServiceId())
									&& Long.valueOf(getDetailsOfDashboardRequest.getLanguageId())
											.equals(survey.getLanguageId()))
							.count();

					List<CaseStatusSpecificCount> caseStatusSpecificCountList = caseStatusSpecificCount(
							masterCaseStatusList, getDetailsOfDashboardRequest, masterService, listOfCaseSetForService);
					List<ChannelSpecificCountForService> channelServiceSpecificCountList = caseStatusSpecificCountByChannel(
							masterCaseStatusList, linkedChannels, getDetailsOfDashboardRequest, masterService,
							masterChannelTypes, listOfCaseSetForService);
					serviceSpecificCount.setServiceId(masterService.getServiceId());
					serviceSpecificCount.setServiceName(masterService.getName());
					serviceSpecificCount.setLanguageId(Long.valueOf(getDetailsOfDashboardRequest.getLanguageId()));
					serviceSpecificCount.setTotalResponseCount(serviceResponseCount);
					serviceSpecificCount.setLanguageSpecificResponseCount(languageSpecficResponseCount);
					serviceSpecificCount.setCaseStatusSpecificCount(caseStatusSpecificCountList);
					serviceSpecificCount.setChannelSpecficCount(channelServiceSpecificCountList);
					serviceSpecificCountList.add(serviceSpecificCount);

				}

				overviewResponse.setGetServiceCountAnanlysisResponse(
						new GetServiceCountAnanlysisResponse(getDetailsOfDashboardRequest.getCommunityId(), totalCount,
								countByLanguageId, serviceSpecificCountList));

	
				return overviewResponse;
			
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
	public GetDemographicProfileContentResponse getDemographicProfileContent(
			GetDemographicProfileContentRequest getDemographicProfileContentRequest, UserDTO userDTO) {

		try {
			GetDemographicProfileContentResponse overviewResponse = new GetDemographicProfileContentResponse();
			if (getDemographicProfileContentRequest.getLanguageId() == null)
				getDemographicProfileContentRequest.setLanguageId(1);
			if (getDemographicProfileContentRequest.getCommunityId() != null) {
				GetUserCountForDashboardRequest getDetailsOfDashboardRequest = new GetUserCountForDashboardRequest();
				
				
				if(getDemographicProfileContentRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(getDemographicProfileContentRequest.getCommunityId(),getDemographicProfileContentRequest.getRoleId()) && getDemographicProfileContentRequest.getIsDefaultFilters()) {
					GlobalFilters filters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getDemographicProfileContentRequest.getRoleId(),getDemographicProfileContentRequest.getCommunityId());
					if(filters!=null && filters.getRegistrationInfoFilter()!=null) {
						getDemographicProfileContentRequest.setRegistrationInfoFilter(filters.getRegistrationInfoFilter());  
					}
					
					if(filters!=null && filters.getDateFilter()!=null) {
						getDemographicProfileContentRequest.setDateFilter(filters.getDateFilter());
					}
					
					FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
					JSONArray geoLocationFilterData = filters.getGeoLocationFilter();
					if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
						filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,getDemographicProfileContentRequest.getCommunityId());
						if(filterCriteriaBasedOnLocations != null) {
							filters.setLocationFilters(filterCriteriaBasedOnLocations);				
						}
						else {
							filters.setLocationFilters(null);
						}
					}
					
					if(filters!=null && filters.getLocationFilters()!=null) {
						getDemographicProfileContentRequest.setLocationFilters(filterCriteriaBasedOnLocations);  
					}
				
	            }
				
				if(getDemographicProfileContentRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(getDemographicProfileContentRequest.getCommunityId(),getDemographicProfileContentRequest.getRoleId()) && !getDemographicProfileContentRequest.getIsDefaultFilters()) {
					GlobalFilters filters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getDemographicProfileContentRequest.getRoleId(),getDemographicProfileContentRequest.getCommunityId());
					if(filters!=null && filters.getRegistrationInfoFilter()!=null) {
						List<RegistrationInfoFilter> registrationInfoFilterList = userServiceImplHelper.getFilterRegistrationList(filters.getRegistrationInfoFilter(),getDemographicProfileContentRequest.getRegistrationInfoFilter());
						getDemographicProfileContentRequest.setRegistrationInfoFilter(registrationInfoFilterList);  
						
					}
					
					if(getDemographicProfileContentRequest.getDateFilter()==null && filters!=null && filters.getDateFilter()!=null) {
						getDemographicProfileContentRequest.setDateFilter(filters.getDateFilter());
					}
					if(null == getDemographicProfileContentRequest.getLocationFilters() && null != filters && null!=filters.getLocationFilters())
					{
						getDemographicProfileContentRequest.setLocationFilters(filters.getLocationFilters());
					}
					
				}
				
				getDetailsOfDashboardRequest.setLanguageId(getDemographicProfileContentRequest.getLanguageId());
				getDetailsOfDashboardRequest.setCommunityId(getDemographicProfileContentRequest.getCommunityId());
				getDetailsOfDashboardRequest.setDateFilter(getDemographicProfileContentRequest.getDateFilter());
				getDetailsOfDashboardRequest.setRegistrationInfoFilter(getDemographicProfileContentRequest.getRegistrationInfoFilter()!=null?getDemographicProfileContentRequest.getRegistrationInfoFilter():null);
				getDetailsOfDashboardRequest.setLocationWiseFilterList(getDemographicProfileContentRequest.getLocationFilters());
				getDetailsOfDashboardRequest.setIsExtensionChatQuestion(getDemographicProfileContentRequest.getIsExtensionChatQuestion());
				overviewResponse.setRegistrationInfoAnalysis(registrationInfoAnalysis(getDetailsOfDashboardRequest));
				
				return overviewResponse;
			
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
	public GetOperationalOverviewContentResponse getOperationalOverviewContentWithGlobalFilters(
	        GetOperationalOverviewContentWithGlobalFiltersRequest request, UserDTO userDTO) {
	    try {
	        if (request.getLanguageId() == null) {
	            request.setLanguageId(1);
	        }

	        if (request.getCommunityId() == null) {
	            throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	        }

	        GetOperationalOverviewContentResponse overviewResponse = new GetOperationalOverviewContentResponse();

	        CommunityChannelLinking linkedChannels = communityChannelLinkingRepository.findByCommunityId(request.getCommunityId());
	        List<CaseSetForService> caseSetForServices = communityServiceHelper.fetchCaseSetForServices(request);
	        List<User> users = communityServiceHelper.fetchUsers(request);

	        if (request.getGlobalFilters() != null && request.getGlobalFilters().getRegistrationInfoFilter() != null) {
	            users = communityServiceHelper.filterUsersByRegistrationInfo(users, request);
	        }

	        if (request.getGlobalFilters() != null && request.getGlobalFilters().getLocationFilters() != null) {
	            users = userServiceImplHelper.filterUserListByLocations(request.getCommunityId(),
	                    request.getGlobalFilters().getLocationFilters(), users);
	        }

	       populateOverviewResponse(overviewResponse, users, caseSetForServices, linkedChannels, request);

	        return overviewResponse;
	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	
	// Populate the response object
	private void populateOverviewResponse(GetOperationalOverviewContentResponse response, List<User> users,
	                                      List<CaseSetForService> caseSetForServices, CommunityChannelLinking linkedChannels,
	                                      GetOperationalOverviewContentWithGlobalFiltersRequest request) {
	    response.setNumberOfUsersWhoRaiseCase(caseSetForServices.stream()
	            .map(CaseSetForService::getUserId).filter(Objects::nonNull).distinct().count());

	    long applicantCount = countUsersByRoleType(users, "Applicant");
	    long guestCount = countUsersByRoleType(users, "GuestUser");
	    long patientCount = countUsersByRoleType(users, "Patient");
	    long MDRTBCount = countUsersByRoleType(users, "MDR-TB");
	    long DSTBCount = countUsersByRoleType(users, "DS-TB");

	    response.setNumberOfApplicants(applicantCount + DSTBCount + MDRTBCount);
	    response.setNumberOfGuestUsers(guestCount);
	    response.setNumberOfApplicantAndGuestUsers(applicantCount + guestCount + patientCount + DSTBCount + MDRTBCount);
	    response.setNumberOfForumChatUsers(countForumChatUsers(users));

	    response.setChannelSpecificUserCount(calculateChannelSpecificCounts(linkedChannels, users));
	    response.setRegistrationInfoAnalysis(registrationInfoAnalysis(new GetUserCountForDashboardRequest(
	    )));
	    response.setGetServiceCountAnanlysisResponse(calculateServiceCountAnalysis(request, caseSetForServices));
	}

	private long countUsersByRoleType(List<User> users, String roleType) {
	    return users.stream().filter(user -> roleType.equalsIgnoreCase(user.getRoleType())).count();
	}

	private long countForumChatUsers(List<User> users) {
	    return users.stream()
	            .filter(user -> user.getRoleType() != null && Constants.APPLICANT_ROLE_TYPE.contains(user.getRoleType()) &&
	                    user.getForumDetails() != null &&
	                    user.getForumDetails().stream().anyMatch(ForumApprovalDetails::getForumChatApproval))
	            .count();
	}

	private List<ChannelSpecificCount> calculateChannelSpecificCounts(CommunityChannelLinking linkedChannels, List<User> users) {
	    List<ChannelSpecificCount> channelCounts = new ArrayList<>();
	    if (linkedChannels != null && linkedChannels.getChannelDetails() != null) {
	        List<MasterChannelType> masterChannelTypes = masterChannelTypeRepository.findAll();
	        for (ChannelDetails channelDetails : linkedChannels.getChannelDetails()) {
	            masterChannelTypes.stream()
	                    .filter(masterChannel -> channelDetails.getChannelName().equalsIgnoreCase(masterChannel.getChannelName()))
	                    .findFirst()
	                    .ifPresent(masterChannelType -> {
	                        ChannelSpecificCount count = new ChannelSpecificCount();
	                        count.setChannelName(masterChannelType.getChannelName());
	                        count.setChannelType(masterChannelType.getChannelType());
	                        count.setChannelShortName(masterChannelType.getChannelShortName());
	                        count.setChannelCount(users.stream()
	                                .filter(user -> user.getCommunicationDetails() != null &&
	                                        masterChannelType.getChannelName().equalsIgnoreCase(user.getCommunicationDetails().getChannel()))
	                                .count());
	                        channelCounts.add(count);
	                    });
	        }
	    }
	    return channelCounts;
	}

	private GetServiceCountAnanlysisResponse calculateServiceCountAnalysis(
	        GetOperationalOverviewContentWithGlobalFiltersRequest request, List<CaseSetForService> caseSetForServices) {
	    List<MasterService> masterServices = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveTrue(
	            request.getCommunityId(), Long.valueOf(request.getLanguageId()));
	    List<MasterCaseStatus> masterCaseStatuses = masterCaseStatusRepository.findByIsactive(Boolean.TRUE);

	    List<ServiceSpecificCount> serviceCounts = new ArrayList<>();
	    for (MasterService service : masterServices) {
	        ServiceSpecificCount count = new ServiceSpecificCount();
	        count.setServiceId(service.getServiceId());
	        count.setServiceName(service.getName());
	        count.setTotalResponseCount(caseSetForServices.stream()
	                .filter(cs -> cs.getServiceId().equals(service.getServiceId())).count());
	        count.setLanguageSpecificResponseCount(caseSetForServices.stream()
	                .filter(cs -> cs.getServiceId().equals(service.getServiceId())
	                        && cs.getLanguageId().equals(Long.valueOf(request.getLanguageId()))).count());
	        count.setCaseStatusSpecificCount(caseStatusSpecificCount(masterCaseStatuses, request, service, caseSetForServices));
	        serviceCounts.add(count);
	    }

	    return new GetServiceCountAnanlysisResponse(
	            request.getCommunityId(),
	            (long) caseSetForServices.size(),
	            caseSetForServices.stream().filter(cs -> cs.getLanguageId().equals(Long.valueOf(request.getLanguageId()))).count(),
	            serviceCounts
	    );
	}

	// Implement the caseStatusSpecificCount method
	private List<CaseStatusSpecificCount> caseStatusSpecificCount(
	        List<MasterCaseStatus> masterCaseStatuses,
	        GetOperationalOverviewContentWithGlobalFiltersRequest request,
	        MasterService service,
	        List<CaseSetForService> caseSetForServices) {

	    List<CaseStatusSpecificCount> caseStatusCounts = new ArrayList<>();
	    for (MasterCaseStatus masterCaseStatus : masterCaseStatuses) {
	        CaseStatusSpecificCount count = new CaseStatusSpecificCount();
	        count.setCaseStatus(masterCaseStatus.getStatus());

	        // Filter the CaseSetForService list by serviceId and matching case status ID
	        count.setCount(caseSetForServices.stream()
	                .filter(cs -> cs.getServiceId().equals(service.getServiceId()) &&
	                        cs.getCaseStatus() != null &&
	                        cs.getCaseStatus().getId().equals(masterCaseStatus.getId())) // Use getId() to match case status ID
	                .count());

	        caseStatusCounts.add(count);
	    }
	    return caseStatusCounts;
	}



	
	

	@Override
	public Long getUserReportingThreshold(GetUserReportingThresholdRequest getUserReportingThresholdRequest,
			UserDTO userDTO) {

		try {
			
			if(getUserReportingThresholdRequest.getCommunityId()!=null && communityRepository.existsById(getUserReportingThresholdRequest.getCommunityId())) {
				
				long response = 0l;
				
				List<CommunitySectionLinking> communitySectionLinkingList = communitySectionLinkingRepository.findByCommunityIdAndIsActive(getUserReportingThresholdRequest.getCommunityId(), Boolean.TRUE);
				
				
				if(communitySectionLinkingList!=null && communitySectionLinkingList.get(0)!=null && communitySectionLinkingList.get(0).getUserReportingThreshold()!=null) {
					response = communitySectionLinkingList.get(0).getUserReportingThreshold();
							
				}
				
				return response;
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
	public String addServerConfigurationByCommunityId(AddServerConfigurationRequest serverConfigurationRequest) {
		logger.info("CommunityServiceImpl - Inside addTranslationsByCommunityId method");

		try {
			if (serverConfigurationRequest.getCommunityId() != null) {
				if (!serverConfigurationRepo.existsById(serverConfigurationRequest.getCommunityId())) {
					ServerConfiguration serverConfig = new ServerConfiguration(serverConfigurationRequest.getCommunityId(),serverConfigurationRequest.getCommunityName(),serverConfigurationRequest.getGoogleMapKey(),
							serverConfigurationRequest.getApiKey(),serverConfigurationRequest.getMobileGoogleKey(),serverConfigurationRequest.getBackendGoogleKey(), serverConfigurationRequest.getAuthDomain(),serverConfigurationRequest.getDatabaseURL(),serverConfigurationRequest.getProjectId(),serverConfigurationRequest.getStorageBucket(),
							serverConfigurationRequest.getMessagingSenderId(),serverConfigurationRequest.getAppId(),serverConfigurationRequest.getMeasurementId(),serverConfigurationRequest.getServerKey());						
							serverConfigurationRepo.save(serverConfig);

					return DashboardMessages.ADD_COMMUNITY_SERVER;
				}
				else {
					ServerConfiguration serverConfig = new ServerConfiguration(serverConfigurationRequest.getCommunityId(),serverConfigurationRequest.getCommunityName(),serverConfigurationRequest.getGoogleMapKey(),
							serverConfigurationRequest.getApiKey(),serverConfigurationRequest.getMobileGoogleKey(), serverConfigurationRequest.getBackendGoogleKey(), serverConfigurationRequest.getAuthDomain(),serverConfigurationRequest.getDatabaseURL(),serverConfigurationRequest.getProjectId(),serverConfigurationRequest.getStorageBucket(),
							serverConfigurationRequest.getMessagingSenderId(),serverConfigurationRequest.getAppId(),serverConfigurationRequest.getMeasurementId(),serverConfigurationRequest.getServerKey());						
							serverConfigurationRepo.save(serverConfig);
							
					return DashboardMessages.UPDATE_COMMUNITY_SERVER;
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
	public List<ServerConfiguration> getCommunityServerConfiguration(AddServerConfigurationRequest serverConfigurationRequest) {
		logger.info("CommunityServiceImpl - Inside getCommunityServerConfiguration method");

		try {
			if (serverConfigurationRequest.getCommunityId() == null
					|| serverConfigurationRequest.getCommunityId().isEmpty()) {
				return mongoTemplate.findAll(ServerConfiguration.class);
			} else {
				Query query = new Query(Criteria.where("_id").is(serverConfigurationRequest.getCommunityId()));
				return mongoTemplate.find(query, ServerConfiguration.class);
			}
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	
	public FilterCriteriaBasedOnLocations setLocationBasedData(JSONArray geoLocationFilterData, String communityId) {
	    if (geoLocationFilterData == null || geoLocationFilterData.isEmpty()) {
	        return null;
	    }

	    FilterCriteriaBasedOnLocations filterCriteria = new FilterCriteriaBasedOnLocations();
	    List<String> countryData = new ArrayList<>();
	    List<String> provinceData = new ArrayList<>();
	    List<String> districtData = new ArrayList<>();

	    try {
	        for (int i = 0; i < geoLocationFilterData.size(); i++) {
	            JSONObject countryObject = geoLocationFilterData.getJSONObject(i);
	            communityServiceHelper.processCountryData(countryObject, communityId, countryData, provinceData, districtData);
	        }

	        if (!countryData.isEmpty()) filterCriteria.setCountry(countryData);
	        if (!provinceData.isEmpty()) filterCriteria.setProvince(provinceData);
	        if (!districtData.isEmpty()) filterCriteria.setDistrict(districtData);

	        return filterCriteria;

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

	@Override
//	@Cacheable("clearPDFCachedData")
	public GetPDFDataByCommunityIdResponse getPDFDataByCommunityId(GetPDFDataByCommunityIdRequest request) {
	    try {
	        // Check if the data is in cache
	        if (isCachedDataAvailable(request)) {
	            return getCachedData(request);
	        }

	        if (request.getCommunityId() != null) {
	            Query query = new Query();
	            Set<Long> userIds = getUserIds(request, query);

	            GetPDFDataByCommunityIdResponse response = new GetPDFDataByCommunityIdResponse();

	            // Apply filters and get updated content and TB facility
	            applyGlobalFilters(request);
	            Map<String, Long> counters = getUpdatedContentAndTBFacility(request);
	            response.setUpdatedContentAndTBFacility(counters);

	            // Apply charts
	            applyCharts(request, response, userIds);

	            // Set community details
	            setCommunityDetails(request, response);

	            // Set partners details
	            setPartnersDetails(request, response);

	            // Apply service-wise line charts
	            Map<String, Map<String, Integer>> serviceWiseLineChart = getServiceWiseLineChart(request, userIds);
	            response.setServiceWiseLineChart(serviceWiseLineChart);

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

	// Helper methods

	private boolean isCachedDataAvailable(GetPDFDataByCommunityIdRequest request) {
	    return communityCacheDataRepository.existsByKeyAndKeyIdentifier(request.toString(), "clearPDFCachedData");
	}

	private GetPDFDataByCommunityIdResponse getCachedData(GetPDFDataByCommunityIdRequest request) throws IOException {
	    logger.error("Fetching Cache data from database getPDFDataByCommunityId");
	    GetPDFDataByCommunityIdResponse response = new GetPDFDataByCommunityIdResponse();
	    CommunityCacheData cacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(request.toString(), "clearPDFCachedData");
	    ObjectMapper mapper = new ObjectMapper();
	    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	    response = mapper.readValue(cacheData.getResponseData().toString(), new TypeReference<GetPDFDataByCommunityIdResponse>() {});
	    return response;
	}

	private Set<Long> getUserIds(GetPDFDataByCommunityIdRequest request, Query query) {
	    Set<Long> userIds = new HashSet<>();
	    if (nullCheckUserRegQuestions(request.getUserRegistrationFilterData())) {
	        createCriteria(request.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
	        query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
	        query.fields().include("userId");
	        userIds = mongoTemplate.find(query, UserAggregatedData.class)
	                .stream()
	                .map(UserAggregatedData::getUserId)
	                .collect(Collectors.toSet());
	    }
	    return userIds;
	}

//	private void applyGlobalFilters(GetPDFDataByCommunityIdRequest request) {
//	    if (request.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(request.getCommunityId(), request.getRoleId())) {
//	        GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(request.getRoleId(), request.getCommunityId());
//	        applyLocationFilter(request, globalFilters);
//	        applyDateFilter(request, globalFilters);
//	        applyUserRegistrationFilter(request, globalFilters);
//	    }
//	}

	private void applyLocationFilter(GetPDFDataByCommunityIdRequest request, GlobalFilters globalFilters) {
	    if (globalFilters != null && globalFilters.getGeoLocationFilter() != null && !globalFilters.getGeoLocationFilter().isEmpty()) {
	        FilterCriteriaBasedOnLocations filter = setLocationBasedData(globalFilters.getGeoLocationFilter(), request.getCommunityId());
	        request.setLocationFilters(filter != null ? filter : null);
	    }
	}

//	private void applyDateFilter(GetPDFDataByCommunityIdRequest request, GlobalFilters globalFilters) {
//	    if (globalFilters != null && globalFilters.getDateFilter() != null) {
//	        request.setDateFilter(globalFilters.getDateFilter());
//	    }
//	}

	private void applyUserRegistrationFilter(GetPDFDataByCommunityIdRequest request, GlobalFilters globalFilters) {
	    if (globalFilters != null && globalFilters.getUserRegistrationFilterData() != null) {
	        request.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
	    }
	}

	private Map<String, Long> getUpdatedContentAndTBFacility(GetPDFDataByCommunityIdRequest request) {
	    return asyncServiceImpl.updatedContentAndTBFacility(request.getCommunityId(), request.getDateFilter(), request.getLocationFilters());
	}

	private void applyCharts(GetPDFDataByCommunityIdRequest request, GetPDFDataByCommunityIdResponse response, Set<Long> userIds) throws ParseException {
	    GlobalFilters filters = new GlobalFilters();
	    filters.setLocationFilters(request.getLocationFilters());
	    filters.setServiceIds(request.getServiceIds());

	    // Apply first chart
	    asyncServiceImpl.cumulativeChartandMonthWise(request, response, filters, userIds, false);

	    // Apply second chart (Month Wise)
	    applyMonthWiseChart(request, filters, userIds);

	    // Apply third chart
	    asyncServiceImpl.cumulativeChartandMonthWise(request, response, filters, userIds, true);
	}

	private void applyMonthWiseChart(GetPDFDataByCommunityIdRequest request, GlobalFilters filters, Set<Long> userIds) throws ParseException {
	    if (request.getDateFilter() == null) {
	        setDefaultDateFilter(filters);
	    } else {
	        filters.setDateFilter(request.getDateFilter());
	    }
	}

	private void setDefaultDateFilter(GlobalFilters filters) throws ParseException {
	    DateFilter dateFilter = new DateFilter();
	    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	    LocalDate currentDate = LocalDate.now();
	    String stringDate = currentDate.getYear() + "-" + currentDate.getMonthValue() + "-01 00:00:00";
	    Date fromDate = formatter.parse(stringDate);
	    dateFilter.setFrom(fromDate);
	    dateFilter.setTo(new Date());
	    filters.setDateFilter(dateFilter);
	}

	private void setCommunityDetails(GetPDFDataByCommunityIdRequest request, GetPDFDataByCommunityIdResponse response) {
	    Map<String, String> communityDetails = new HashMap<>();
	    Query query = new Query().addCriteria(Criteria.where("_id").is(request.getCommunityId()));
	    Community community = mongoTemplate.findOne(query, Community.class);

	    communityDetails.put("CommunityStartDate", community.getCreatedDate() != null ? community.getCreatedDate().toString() : null);
	    try {
			communityDetails.put("TodaysDate", CommonUtils.getCurrentDate().toString());
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	    communityDetails.put("ContactNumber", community.getContactNumber());
	    communityDetails.put("Mail", community.getContactEmail());
	    communityDetails.put("DashboardURL", community.getDashboardURL());
	    response.setCommunityDetails(communityDetails);
	}

	private void setPartnersDetails(GetPDFDataByCommunityIdRequest request, GetPDFDataByCommunityIdResponse response) {
	    List<Map<String, String>> partnersDetails = new LinkedList<>();
	    Query query = new Query().addCriteria(Criteria.where("_id").is(request.getCommunityId()));
	    Community community = mongoTemplate.findOne(query, Community.class);
	    if (community != null && community.getAdditionalContent() != null) {
	        partnersDetails.addAll(community.getAdditionalContent());
	    }
	    response.setPartnersDetails(partnersDetails);
	}

	private Map<String, Map<String, Integer>> getServiceWiseLineChart(GetPDFDataByCommunityIdRequest request, Set<Long> userIds) {
	    return asyncServiceImpl.indicatorWiseLineChart(request, userIds);
	}


	@Override
	//@Cacheable("clearserviceIndicatorWiseLineChart")
	public GetPDFDataByCommunityIdResponse serviceIndicatorWiseLineChart(
			GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest) {
		logger.info("CommunityController - Inside the CommunityServiceImple");
		String redisKey = "";
		try {
			Set<Long> existingFilteredUser = new HashSet<>();

			if (StringUtils.isEmpty(getPDFDataByCommunityIdRequest.getCommunityId())) {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

			Community community = communityRepository.findByIsactiveTrueAndId(getPDFDataByCommunityIdRequest.getCommunityId());
			if (community == null) {
				throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
			}

			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			String jsonString = objectMapper.writeValueAsString(getPDFDataByCommunityIdRequest).concat(serverName);
			redisKey = RedisKeyUtils.SERVICE_INDICATOR_WISE_LINE_CHART_KEY + jsonString;

			GetPDFDataByCommunityIdResponse cacheData = communityServiceHelper.getCacheData(community, redisKey, jsonString);
			if (cacheData != null) {
				return cacheData;
			}

			GlobalFilters globalFilters = communityServiceHelper.getGlobalFilters(getPDFDataByCommunityIdRequest);
			Set<Long> userIds = getUserIds(getPDFDataByCommunityIdRequest, globalFilters, existingFilteredUser);

			GetPDFDataByCommunityIdResponse response = new GetPDFDataByCommunityIdResponse();
			Map<String, Map<String, Integer>> serviceIndicatorWiseLineChart = asyncServiceImpl.indicatorWiseLineChart(getPDFDataByCommunityIdRequest, userIds);
			response.setServiceWiseLineChart(serviceIndicatorWiseLineChart);

			communityServiceHelper.saveCacheData(community, redisKey, jsonString, response);

			return response;

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	public Set<Long> getUserIds(GetPDFDataByCommunityIdRequest request, GlobalFilters globalFilters, Set<Long> existingFilteredUser) {
		Set<Long> userIds = new HashSet<>();
		Query query = new Query();

		if (globalFilters != null && globalFilters.getUserRegistrationFilterData() != null) {
			createCriteria(globalFilters.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
			query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
			query.fields().include("userId");
			existingFilteredUser = mongoTemplate.find(query, UserAggregatedData.class).stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet());
		}

		if (request.getUserRegistrationFilterData() != null) {
			createCriteria(request.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
			query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));

			if (!existingFilteredUser.isEmpty()) {
				query.addCriteria(Criteria.where("userId").in(existingFilteredUser));
			}
			query.fields().include("userId");
			userIds = mongoTemplate.find(query, UserAggregatedData.class).stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet());
		}

		if (userIds.isEmpty()) {
			userIds = existingFilteredUser;
		}

		return userIds;
	}

	@Override
	//@Cacheable("cleargetCumulativeAndMonthWise")
	public GetPDFDataByCommunityIdResponse getCumulativeAndMonthWise(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest) {
	    String redisKey = "";
	    Set<Long> existingFilteredUser = new HashSet<>();

	    try {
	    	validateRequest(getPDFDataByCommunityIdRequest);

	        Community community = communityRepository.findByIsactiveTrueAndId(getPDFDataByCommunityIdRequest.getCommunityId());
	        if (community == null) {
	            throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
	        }

	        String jsonString = createJsonString(getPDFDataByCommunityIdRequest, community);
	        GetPDFDataByCommunityIdResponse cachedResponse = communityServiceHelper.getCachedResponse(community, jsonString);
	        if (cachedResponse != null) {
	            return cachedResponse;
	        }

	        GetPDFDataByCommunityIdResponse response = new GetPDFDataByCommunityIdResponse();
	        existingFilteredUser = applyRoleSpecificFilters(getPDFDataByCommunityIdRequest, existingFilteredUser);

	        Set<Long> userIds = getUserIds(getPDFDataByCommunityIdRequest, existingFilteredUser);
	        GlobalFilters filters = communityServiceHelper.createGlobalFilters(getPDFDataByCommunityIdRequest);
	        DateFilter filteredPeriod = null;

	        if (getPDFDataByCommunityIdRequest.getDateFilter() != null) {
	            applyDateFilter(getPDFDataByCommunityIdRequest, filters);
	            filteredPeriod = filters.getDateFilter();
	            filters.setDateFilter(null);
	        }
	        asyncServiceImpl.cumulativeChartandMonthWise(getPDFDataByCommunityIdRequest, response, filters, userIds, false);
	        if (filteredPeriod != null) {
	            filters.setDateFilter(filteredPeriod);
	        } else {
	            applyDateFilter(getPDFDataByCommunityIdRequest, filters);
	        }
	        asyncServiceImpl.cumulativeChartandMonthWise(getPDFDataByCommunityIdRequest, response, filters, userIds, true);

	        communityServiceHelper.cacheResponse(community, jsonString, response);
	        return response;

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	private void validateRequest(GetPDFDataByCommunityIdRequest request) {
	    if (StringUtils.isEmpty(request.getCommunityId())) {
	        throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	    }
	}

	private String createJsonString(GetPDFDataByCommunityIdRequest request, Community community) throws JsonProcessingException {
	    ObjectMapper objectMapper = new ObjectMapper();
	    objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	    return objectMapper.writeValueAsString(request).concat(serverName);
	}

	private Set<Long> getUserIds(GetPDFDataByCommunityIdRequest request, Set<Long> existingFilteredUser) {
	    Set<Long> userIds = new HashSet<>();
	    if (nullCheckUserRegQuestions(request.getUserRegistrationFilterData())) {
	        Query query = new Query();
	        createCriteria(request.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
	        query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
	        if (!existingFilteredUser.isEmpty()) {
	            query.addCriteria(Criteria.where("userId").in(existingFilteredUser));
	        }
	        query.fields().include("userId");
	        userIds = mongoTemplate.find(query, UserAggregatedData.class).stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet());
	    }
	    if (userIds.isEmpty()) {
	        userIds = existingFilteredUser;
	    }
	    return userIds;
	}

	private Set<Long> applyRoleSpecificFilters(GetPDFDataByCommunityIdRequest request, Set<Long> existingFilteredUser) {
	    if (request.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(request.getCommunityId(), request.getRoleId())) {
	        GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(request.getRoleId(), request.getCommunityId());

	        if (Objects.nonNull(globalFilters.getGeoLocationFilter()) && !globalFilters.getGeoLocationFilter().isEmpty()) {
	            FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations =
	                setLocationBasedData(globalFilters.getGeoLocationFilter(), request.getCommunityId());

	            request.setLocationFilters(filterCriteriaBasedOnLocations != null ? filterCriteriaBasedOnLocations : null);
	        }

	        if (request.getDateFilter() == null && globalFilters.getDateFilter() != null) {
	            request.setDateFilter(globalFilters.getDateFilter());
	        }

	        if (globalFilters.getServiceIds() != null && !globalFilters.getServiceIds().isEmpty()) {
	            request.setServiceIds(globalFilters.getServiceIds());
	        }

	        if (globalFilters.getUserRegistrationFilterData() != null) {
	            request.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());

	            if (nullCheckUserRegQuestions(globalFilters.getUserRegistrationFilterData())) {
	                Query query = new Query();
	                createCriteria(globalFilters.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
	                query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
	                query.fields().include("userId");

	                existingFilteredUser = mongoTemplate.find(query, UserAggregatedData.class).stream()
	                    .map(UserAggregatedData::getUserId)
	                    .collect(Collectors.toSet());
	            }
	        }
	    }

	    return existingFilteredUser;
	}

	
	
	private void applyDateFilter(GetPDFDataByCommunityIdRequest request, GlobalFilters filters) throws ParseException {
	    if (request.getDateFilter() != null) {
	        DateFilter dateFilter = new DateFilter();
	        Date from = setTimeToStartOfDay(request.getDateFilter().getFrom());
	        Date to = setTimeToEndOfDay(request.getDateFilter().getTo());
	        dateFilter.setFrom(from);
	        dateFilter.setTo(to);
	        filters.setDateFilter(dateFilter);
	    } else {
	        DateFilter dateFilter = new DateFilter();
	        Date date = new Date();
	        LocalDate currentdate = LocalDate.now();
	        int currentMonth = currentdate.getMonth().getValue();
	        int currentYear = currentdate.getYear();
	        String stringDate = currentYear + "-" + (currentMonth < 10 ? "0" + currentMonth : currentMonth) + "-01 00:00:00";
	        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
	        Date fromDate = formatter.parse(stringDate);
	        dateFilter.setFrom(fromDate);
	        dateFilter.setTo(date);
	        filters.setDateFilter(dateFilter);
	    }
	}
	
	private Date setTimeToStartOfDay(Date date) {
	    LocalDateTime localDateTime = date.toInstant().atZone(ZoneOffset.UTC).toLocalDateTime();
	    localDateTime = localDateTime.with(LocalTime.MIN);
	    return Date.from(localDateTime.toInstant(ZoneOffset.UTC));
	}

	private Date setTimeToEndOfDay(Date date) {
	    LocalDateTime localDateTime = date.toInstant().atZone(ZoneOffset.UTC).toLocalDateTime();
	    localDateTime = localDateTime.with(LocalTime.MAX);
	    return Date.from(localDateTime.toInstant(ZoneOffset.UTC));
	}

	
//	private Date setTimeToStartOfDay(Date date) {
//        LocalDateTime localDateTime = date.toInstant().atZone(ZoneId.of("Asia/Kolkata")).toLocalDateTime();
//        localDateTime = localDateTime.with(LocalTime.MIN);
//        return Date.from(localDateTime.atZone(ZoneId.of("Asia/Kolkata")).toInstant());
//    }
//
//    private Date setTimeToEndOfDay(Date date) {
//        LocalDateTime localDateTime = date.toInstant().atZone(ZoneId.of("Asia/Kolkata")).toLocalDateTime();
//        localDateTime = localDateTime.with(LocalTime.MAX);
//        return Date.from(localDateTime.atZone(ZoneId.of("Asia/Kolkata")).toInstant());
//    }

	

	private void lineChartForServiceMonthWise(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
			GetPDFDataByCommunityIdResponse response) {
		GetGraphStatsCountUserWiseRequest serviceWiseCount = new GetGraphStatsCountUserWiseRequest();

		serviceWiseCount.setCommunityId(getPDFDataByCommunityIdRequest.getCommunityId());
		//serviceWiseCount.setLanguageId(Long.valueOf(getPDFDataByCommunityIdRequest.getLanguageId()));
		serviceWiseCount.setGivenDays(365);
		if(null!=getPDFDataByCommunityIdRequest.getDateFilter() && null!=getPDFDataByCommunityIdRequest.getDateFilter().getTo())
		{
			serviceWiseCount.setTo(getPDFDataByCommunityIdRequest.getDateFilter().getTo());
		}
		serviceWiseCount.setLocationFilters(getPDFDataByCommunityIdRequest.getLocationFilters());
		serviceWiseCount.setTop3(true);
		GetGraphStatsCountUserWiseResponse getGraphStatsCountUserWiseResponse = caseSetServiceImpl.getGraphStatsCountUserWise(serviceWiseCount,null);
		Map<String,List<Map<String,Integer>>> reportedCount = getGraphStatsCountUserWiseResponse.getCount();
		Map<String,Map<String,Integer>> filteredCountLanguageWise = new LinkedHashMap<>();
		Map<String,Map<String,Integer>> filteredCountLanguageWiseTop3 = new LinkedHashMap<>();
		Map<String,Integer> serviceTotalCount = new HashMap<>();
		for (Entry<String, List<Map<String, Integer>>> serviceCount : reportedCount.entrySet()) {
			String serviceKey = serviceCount.getKey();
			String[] arrOfStr = serviceKey.split("_");

			String languageId = (null!= getPDFDataByCommunityIdRequest.getLanguageId() ? getPDFDataByCommunityIdRequest.getLanguageId().toString() : "1");
			if (arrOfStr[1].equalsIgnoreCase(languageId)) {
				serviceTotalCount.put(arrOfStr[2],serviceCount.getValue().get(0).get("total"));
				serviceCount.getValue().get(0).remove("total");
				filteredCountLanguageWise.put(arrOfStr[2], serviceCount.getValue().get(0));
				}
		}
		Map<String, Integer> sortedServiceCountWise = sortByValue(serviceTotalCount);
		int count= 0;
		for(Entry<String, Integer> serviceCount : sortedServiceCountWise.entrySet())
		{
			filteredCountLanguageWiseTop3.put(serviceCount.getKey(), filteredCountLanguageWise.get(serviceCount.getKey()));
			count ++;
			if(count==3)
				break;
		}
		//logger.info(sortedServiceCountWise);
		response.setServiceWiseLineChart(filteredCountLanguageWiseTop3);
	}
	
	
    public static HashMap<String, Integer> sortByValue(Map<String, Integer> serviceTotalCount)
    {
        List<Map.Entry<String, Integer> > list =
               new LinkedList<Map.Entry<String, Integer> >(serviceTotalCount.entrySet());
 
        Collections.sort(list, new Comparator<Map.Entry<String, Integer> >() {
            @Override
			public int compare(Map.Entry<String, Integer> counter1,
                               Map.Entry<String, Integer> counter2)
            {
                return (counter2.getValue()).compareTo(counter1.getValue());
            }
        });
         
        HashMap<String, Integer> temp = new LinkedHashMap<String, Integer>();
        for (Map.Entry<String, Integer> aa : list) {
            temp.put(aa.getKey(), aa.getValue());
        }
        return temp;
    }

   
	@Override
	//@Cacheable("cleargetIndicatorWiseAgeGenderByCommunityId")
	public GetIndicatorWiseDemographicsByCommunityIdResponse getIndicatorWiseAgeGenderByCommunityId(
			GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest) {
		String redisKey = "";
		try {
			Set<Long> existingFilteredUser = new HashSet<>();
			Community community = communityRepository.findByIsactiveTrueAndId(getPDFDataByCommunityIdRequest.getCommunityId());
			if (Objects.nonNull(community)) {
				ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				String jsonString = objectMapper.writeValueAsString(getPDFDataByCommunityIdRequest).concat(serverName);

				if (Boolean.TRUE.equals(community.getFromCache()) && Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())) {
					logger.info("CommunityServiceImpl - Get data from redis for getIndicatorWiseAgeGenderByCommunityId()");
					redisKey = RedisKeyUtils.INDICATOR_WISE_DEMO_GRAPHICS_KEY + jsonString;

					GetIndicatorWiseDemographicsByCommunityIdResponse response = redisKeyUtils.getDataFromRedis(redisKey, GetIndicatorWiseDemographicsByCommunityIdResponse.class);
					if (Objects.nonNull(response)) {
						return response;
					}
				}

				if (Boolean.TRUE.equals(community.getFromCache()) && communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, "cleargetIndicatorWiseAgeGenderByCommunityId")
						&& !Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())) {
					logger.error("Fetching Cache data from database cleargetIndicatorWiseAgeGenderByCommunityId");
					GetIndicatorWiseDemographicsByCommunityIdResponse response = new GetIndicatorWiseDemographicsByCommunityIdResponse();
					CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(jsonString, "cleargetIndicatorWiseAgeGenderByCommunityId");
					response.setGetIndicatorWiseDemographicsByCommunityIdData(communityCacheData.getResponseData());
					return response;
				} else {
					if (getPDFDataByCommunityIdRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getPDFDataByCommunityIdRequest.getCommunityId(), getPDFDataByCommunityIdRequest.getRoleId())) {
						GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getPDFDataByCommunityIdRequest.getRoleId(), getPDFDataByCommunityIdRequest.getCommunityId());
						applyGlobalFiltersforDemographics(getPDFDataByCommunityIdRequest, globalFilters, existingFilteredUser);
					}
					return processDemographics(getPDFDataByCommunityIdRequest, existingFilteredUser, community, jsonString, redisKey);
				}
			} else {
				throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (IOException e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private GetIndicatorWiseDemographicsByCommunityIdResponse processDemographics(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest, Set<Long> existingFilteredUser, Community community, String jsonString, String redisKey) throws IOException {
		GetIndicatorWiseDemographicsByCommunityIdResponse getIndicatorWiseDemographicsByCommunityIdResponse = new GetIndicatorWiseDemographicsByCommunityIdResponse();
		Map<String, Map<String, Map<String, Long>>> ageGenderMap = new HashMap<>();
		Map<String, String> registrationQuestionNameId = getUserIndicatorData(getPDFDataByCommunityIdRequest);

		Set<Long> userIds = getUserIdsForCommunity(getPDFDataByCommunityIdRequest, existingFilteredUser);

		Set<Long> commonAgeSet = new HashSet<>(userIds);
		Set<Long> commonGenderSet = new HashSet<>(userIds);
		Set<Long> commonKPSet = new HashSet<>(userIds);
		Set<Long> commonTypeOfTBSet= new HashSet<>(userIds);

		Map<String, String> indicatorMap = Map.of(
				"Age", "Age",
				"Gender", "Gender",
				"Key Population", "userTypeIndicator",
				"Type of TB", "typeOfTB"
		);

		for (Map.Entry<String, String> entry : indicatorMap.entrySet()) {
			String indicatorName = entry.getKey();
			String mapKey = entry.getValue();
			Set<Long> commonSet = switch (indicatorName) {
				case "Age" -> commonAgeSet;
				case "Gender" -> commonGenderSet;
				case "Key Population" -> commonKPSet;
				case "Type of TB" -> commonTypeOfTBSet;
				default -> new HashSet<>();
			};

			boolean processIndicator = switch (indicatorName) {
				case "Age" -> getPDFDataByCommunityIdRequest.isGetAge();
				case "Gender" -> getPDFDataByCommunityIdRequest.isGetGender();
				case "Key Population" -> getPDFDataByCommunityIdRequest.isGetKP();
				case "Type of TB" -> getPDFDataByCommunityIdRequest.isGetTypeOfTB();
				default -> false;
			};

			if (processIndicator) {
				try {
					Map<String, Map<String, Long>> demographics = processIndicator(indicatorName, mapKey, getPDFDataByCommunityIdRequest, registrationQuestionNameId, commonSet);
					ageGenderMap.put(mapKey, demographics);
				} catch (Exception ex) {
					ageGenderMap.put(mapKey, Collections.emptyMap());
					logger.error("Exception while processing {} Indicator: {}", indicatorName, ex);
				}
			}
		}

		getIndicatorWiseDemographicsByCommunityIdResponse.setGetIndicatorWiseDemographicsByCommunityId(ageGenderMap);
		GetIndicatorWiseDemographicsByCommunityIdResponse getIndicatorWiseDemographicsByCommunityId = new GetIndicatorWiseDemographicsByCommunityIdResponse();
		getIndicatorWiseDemographicsByCommunityId.setGetIndicatorWiseDemographicsByCommunityIdData(getIndicatorWiseDemographicsByCommunityIdResponse);
		if (Boolean.TRUE.equals(community.getFromCache())) {
			if (Objects.nonNull(getIndicatorWiseDemographicsByCommunityId) && Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())) {
				String data = redisKeyUtils.objectToString(getIndicatorWiseDemographicsByCommunityId);
				redisKeyUtils.save(redisKey, data);
				logger.info("CommunityServiceImpl - Save data to redis for getIndicatorWiseAgeGenderByCommunityId()");
			} else {
				asyncServiceImpl.saveDataInCommunityCachingData(jsonString, getIndicatorWiseDemographicsByCommunityIdResponse, "cleargetIndicatorWiseAgeGenderByCommunityId");
			}
		}
		return getIndicatorWiseDemographicsByCommunityId;
	}
	
	
	
	private Set<Long> getUserIdsForCommunity(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest, Set<Long> existingFilteredUser) {
	    Set<Long> userIds = new HashSet<>();
	    Query query = new Query();

	    if (nullCheckUserRegQuestions(getPDFDataByCommunityIdRequest.getUserRegistrationFilterData())) {
	        createCriteria(getPDFDataByCommunityIdRequest.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
	        query.addCriteria(Criteria.where("communityId").is(getPDFDataByCommunityIdRequest.getCommunityId()));
	        
	        if (existingFilteredUser != null && !existingFilteredUser.isEmpty()) {
	            query.addCriteria(Criteria.where("userId").in(existingFilteredUser));
	        }

	        query.fields().include("userId");
	        userIds = mongoTemplate.find(query, UserAggregatedData.class)
	                               .stream()
	                               .map(UserAggregatedData::getUserId)
	                               .collect(Collectors.toSet());
	    }

	    if (userIds.isEmpty()) {
	        userIds = existingFilteredUser;
	    }
	    
	    return userIds;
	}

	public void applyGlobalFiltersforDemographics(GetPDFDataByCommunityIdRequest request, GlobalFilters globalFilters, Set<Long> existingFilteredUser) {
	    if (request.getIsDefaultFilters()) {
	        if (globalFilters != null && globalFilters.getGeoLocationFilter() != null && !globalFilters.getGeoLocationFilter().isEmpty()) {
	            FilterCriteriaBasedOnLocations locationFilters = setLocationBasedData(
	                    globalFilters.getGeoLocationFilter(), request.getCommunityId());
	            request.setLocationFilters(locationFilters != null ? locationFilters : null);
	        }
	        if (globalFilters != null && globalFilters.getDateFilter() != null) {
	            request.setDateFilter(globalFilters.getDateFilter());
	        }
	        if (globalFilters != null && globalFilters.getUserRegistrationFilterData() != null) {
	            request.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
	        }
	    } else {
	        if (request.getLocationFilters() == null && globalFilters != null 
	            && globalFilters.getGeoLocationFilter() != null && !globalFilters.getGeoLocationFilter().isEmpty()) {
	            FilterCriteriaBasedOnLocations locationFilters = setLocationBasedData(
	                    globalFilters.getGeoLocationFilter(), request.getCommunityId());
	            request.setLocationFilters(locationFilters != null ? locationFilters : null);
	        }
	        if (globalFilters != null && globalFilters.getDateFilter() != null && request.getDateFilter() == null) {
	            request.setDateFilter(globalFilters.getDateFilter());
	        }
	        if (globalFilters != null && globalFilters.getUserRegistrationFilterData() != null) {
	            Query query = new Query();
	            if (nullCheckUserRegQuestions(globalFilters.getUserRegistrationFilterData())) {
	                createCriteria(globalFilters.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
	                query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
	                query.fields().include("userId");
	                existingFilteredUser.addAll(
	                        mongoTemplate.find(query, UserAggregatedData.class).stream()
	                                .map(UserAggregatedData::getUserId)
	                                .collect(Collectors.toSet())
	                );
	            }
	        }
	    }
	}

	
	
	private Map<String, Map<String, Long>> processIndicator(
	        String indicatorName,
	        String mapKey,
	        GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
	        Map<String, String> registrationQuestionNameId,
	        Set<Long> commonSet) {

	    try {
	        // Retrieve the question details for the indicator
	        String indicatorQuestion = registrationQuestionNameId.get(indicatorName);
	        String[] arrOfStr = indicatorQuestion.split("_");

	        // Fetch the option map
	        Map<Integer, String> optionMap = getOptionMapIndicatorWise(getPDFDataByCommunityIdRequest, arrOfStr);

	        // Prepare request object
	        GetIndicatorCountQuestionWiseRequest indicatorRequest = new GetIndicatorCountQuestionWiseRequest();
	        indicatorRequest.setCommunityId(getPDFDataByCommunityIdRequest.getCommunityId());
	        indicatorRequest.setRegistrationQuestionId(Long.parseLong(arrOfStr[0]));
	        indicatorRequest.setOptionMap(optionMap);
	        indicatorRequest.setDateFilter(getPDFDataByCommunityIdRequest.getDateFilter());
	        indicatorRequest.setLocationFilters(getPDFDataByCommunityIdRequest.getLocationFilters());
	        indicatorRequest.setIsParentCheck("true".equalsIgnoreCase(arrOfStr[1]));
	        indicatorRequest.setNearmeFilters(getPDFDataByCommunityIdRequest.getNearmeFilters());
	        indicatorRequest.setTopIndicator(getPDFDataByCommunityIdRequest.getTopIndicator());
	        indicatorRequest.setAssistedModelFlag(getPDFDataByCommunityIdRequest.getAssistedModelFlag());
	        indicatorRequest.setIsIndexUser(getPDFDataByCommunityIdRequest.getIsIndexUser());
	        indicatorRequest.setProjectIds(getPDFDataByCommunityIdRequest.getProjectIds());

	        // Fetch indicator-wise demographics
	        return getIndicatorWiseDemographicsByCommunityId(indicatorRequest, commonSet, indicatorName);

	    } catch (Exception ex) {
	        logger.error("Exception while processing {} Indicator: {}", indicatorName, ex);
	        return Collections.emptyMap();
	    }
	}


	
	
	
	
	private Map<String, String> getUserIndicatorData(
			GetPDFDataByCommunityIdRequest getIndicatorCountQuestionWiseRequest) {
		Query query = new Query(Criteria.where("communityId").is(getIndicatorCountQuestionWiseRequest.getCommunityId()));
		UserIndicatorQuestionLinking userIndicatorQuestions=  mongoTemplate.findOne(query, UserIndicatorQuestionLinking.class);
		Map<String,String> registrationQuestionNameId = new HashMap<>();
		if(null != userIndicatorQuestions)
		{
		List<UserIndicatorQuestionMapping> indicatorsList = userIndicatorQuestions.getUserIndicatorQuestionMapping();

		for (UserIndicatorQuestionMapping indicator : indicatorsList) {

			List<UserIndicatorQuestions> indicatorsQuestions = indicator.getIndicatorQuestionList();
			for (UserIndicatorQuestions questions : indicatorsQuestions) {
				if (questions.getParentQuestionId() == 0) {
					registrationQuestionNameId.put(indicator.getIndicatorName(), questions.getQuestionId()+ "_"+"true");
				} else {
					registrationQuestionNameId.put(indicator.getIndicatorName(), questions.getSubQuestionId() +"_"+ "false");
				}
				break;

			}

		}
		}
		return registrationQuestionNameId;

	}

	private Map<String, List<String>> getIndicatorQuestionAndOptionSelected(
	        GetPDFDataByCommunityIdRequest getIndicatorCountQuestionWiseRequest) {
	    Map<String, List<String>> registrationQuestionNameId = new HashMap<>();

	    // Fetch user indicator question linking by communityId
	    Query query = new Query(Criteria.where("communityId").is(getIndicatorCountQuestionWiseRequest.getCommunityId()));
	    UserIndicatorQuestionLinking userIndicatorQuestions = mongoTemplate.findOne(query, UserIndicatorQuestionLinking.class);

	    if (userIndicatorQuestions != null) {
	        List<UserIndicatorQuestionMapping> indicatorsList = userIndicatorQuestions.getUserIndicatorQuestionMapping();

	        // Populate question ID and selected options
	        for (UserIndicatorQuestionMapping indicator : indicatorsList) {
	            indicator.getIndicatorQuestionList().stream().findFirst().ifPresent(question -> {
	                String key = question.getParentQuestionId() == 0
	                        ? Long.toString(question.getQuestionId())
	                        : Long.toString(question.getSubQuestionId());
	                registrationQuestionNameId.put(key, question.getSelectedOptions());
	            });
	        }
	    }

	    return registrationQuestionNameId;
	}

	private Map<Integer, String> getOptionMapIndicatorWise(
	        GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest, String[] arrOfStr) {
	    boolean isParentQuestion = "true".equalsIgnoreCase(arrOfStr[1]);
	    long questionId = Long.parseLong(arrOfStr[0]);

	    // Build the common query
	    Query query = new Query(Criteria.where("communityId").is(getPDFDataByCommunityIdRequest.getCommunityId()))
	            .addCriteria(Criteria.where("isActive").is(true))
	            .addCriteria(Criteria.where("languageId").is(1));

	    query.addCriteria(Criteria.where(isParentQuestion ? "questionId" : "subQuestionId").is(questionId));
	    query.fields().include("optionMap");

	    // Fetch the option map based on the question type
	    return isParentQuestion
	            ? mongoTemplate.findOne(query, RegistrationQuestions.class).getOptionMap()
	            : mongoTemplate.findOne(query, RegistrationDependentQuestions.class).getOptionMap();
	}


	
	public Map<String, Map<String, Long>> getIndicatorWiseDemographicsByCommunityId(
			GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest, Set<Long> userIds,
			String indicatorName) {
		try {
			Map<String, Map<String, Long>> registrationIndicator = new LinkedHashMap<>();

			// Validate if OptionMap is available and not empty
			if (getIndicatorCountQuestionWiseRequest.getOptionMap() != null
					&& !getIndicatorCountQuestionWiseRequest.getOptionMap().isEmpty()) {

				for (Integer option : getIndicatorCountQuestionWiseRequest.getOptionMap().keySet()) {
					Set<Long> filteredUsers = fetchFilteredUsers(getIndicatorCountQuestionWiseRequest, userIds, option,
							indicatorName);

					// Fetch active users based on filtered users
					Set<Long> activeUsers = fetchActiveUsers(filteredUsers);

					// Fetch indicator data and store in registrationIndicator map
					Map<String, Long> sortIndicatorQuetionLinking = fetchIndicatorData(
							getIndicatorCountQuestionWiseRequest, activeUsers);

					registrationIndicator.put(getIndicatorCountQuestionWiseRequest.getOptionMap().get(option),
							sortIndicatorQuetionLinking);
				}
			}

			return registrationIndicator;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	// Method to fetch filtered users based on communityId, option, and
	// indicatorName
	private Set<Long> fetchFilteredUsers(GetIndicatorCountQuestionWiseRequest request, Set<Long> userIds,
			Integer option, String indicatorName) {
		Set<Long> filteredUsers = new HashSet<>();

		Query query = new Query(Criteria.where("communityId").is(request.getCommunityId()));

		if (request.getIsParentCheck()) {
			query.addCriteria(
					Criteria.where("registrationInfoList.registrationInfo").elemMatch(Criteria.where("questionId")
							.is(request.getRegistrationQuestionId()).and("response").is(option.toString())));
		} else if (("74414f75fe4717e3ff858bbdfa0bb5fc".equalsIgnoreCase(request.getCommunityId())|| "1e9d21b8b39baf92e9f8180237085839".equalsIgnoreCase(request.getCommunityId()))
				&& "Key Population".equalsIgnoreCase(indicatorName)) {
			query.addCriteria(Criteria
					.where("registrationInfoList.registrationInfo.dependentQuestionsList.dependentQuestionsList")
					.elemMatch(Criteria.where("questionId").is(request.getRegistrationQuestionId()).and("response")
							.is(option.toString())));
		} else {
			query.addCriteria(Criteria.where("registrationInfoList.registrationInfo.dependentQuestionsList")
					.elemMatch(Criteria.where("questionId").is(request.getRegistrationQuestionId()).and("response")
							.is(option.toString())));
		}

		query.fields().include("userId");
		List<UserRegistrationInfo> userRegistrationInfo = mongoTemplate.find(query, UserRegistrationInfo.class);

		if (userIds != null && !userIds.isEmpty()) {
			for (UserRegistrationInfo userData : userRegistrationInfo) {
				if (userIds.contains(userData.getUserId())) {
					filteredUsers.add(userData.getUserId());
				}
			}
		} else {
			userRegistrationInfo.forEach(userData -> filteredUsers.add(userData.getUserId()));
		}

		return filteredUsers;
	}

	// Method to fetch active users from the filtered users
	private Set<Long> fetchActiveUsers(Set<Long> filteredUsers) {
		if (filteredUsers.isEmpty()) {
			return Collections.emptySet();
		}

		Query query = new Query(Criteria.where("_id").in(filteredUsers))
				.addCriteria(Criteria.where("isActive").is(true));
		query.fields().include("_id");

		List<User> activeUsers = mongoTemplate.find(query, User.class);

		Set<Long> activeUserIds = new HashSet<>();
		activeUsers.forEach(user -> activeUserIds.add(user.getId()));

		return activeUserIds;
	}

	// Method to fetch indicator data
	private Map<String, Long> fetchIndicatorData(GetIndicatorCountQuestionWiseRequest request, Set<Long> activeUsers) {
		Query query = new Query(Criteria.where("communityId").is(request.getCommunityId()));
		IndicatorQuestionLinking indicators = mongoTemplate.findOne(query, IndicatorQuestionLinking.class);

		return indicatorDataUserCase(request, new HashMap<>(), activeUsers, indicators);
	}


	private Map<String, Long> indicatorDataUserCase(
			GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,
			Map<String, Long> sortIndicatorQuetionLinking, Set<Long> users, IndicatorQuestionLinking indicators) {

		Map<String, Long> indicatorQuestionLinking = new HashMap<>();

		// Master Indicator Check
		Map<Long, String> indicatorIdName = new HashMap<>();
		Map<Long, Boolean> checkActiveIndicator = new HashMap<>();
		List<MasterIndicatorMapping> masterIndicators = mongoTemplate.findAll(MasterIndicatorMapping.class);

		for (MasterIndicatorMapping masterIndicator : masterIndicators) {
			indicatorIdName.put(masterIndicator.getId(), masterIndicator.getIndicatorLabel());
			checkActiveIndicator.put(masterIndicator.getId(), masterIndicator.getIsActive());
		}

		if (indicators != null) {
			List<IndicatorQuestionMapping> indicatorMappingList = indicators.getIndicatorQuestionMapping();
			sortIndicatorQuetionLinking = new HashMap<>();
			List<Criteria> commonCriteria = guerywithFiltersDemographic2(getIndicatorCountQuestionWiseRequest, users,
					new Query());
			List<Criteria> allIndicators = new ArrayList<>();
			List<Criteria> top3Indicator = new ArrayList<>();
			List<Criteria> top5Indicator = new ArrayList<>();

			for (IndicatorQuestionMapping indicatorMap : indicatorMappingList) {
				if (!Boolean.TRUE.equals(checkActiveIndicator.get(indicatorMap.getIndicatorId()))) {
					continue;
				}

				long caseCount = getCaseCountByIndicatorsOverAll(getIndicatorCountQuestionWiseRequest, indicatorMap,
						commonCriteria, allIndicators, top3Indicator, top5Indicator).getCasesRaised();
				indicatorQuestionLinking.put(indicatorIdName.get(indicatorMap.getIndicatorId()), caseCount);
			}

			sortIndicatorQuetionLinking = sortByCount(indicatorQuestionLinking);

			// Handle All Indicators, Top 3 Indicators, and Top 5 Indicators
			handleIndicatorCounts(getIndicatorCountQuestionWiseRequest, sortIndicatorQuetionLinking, commonCriteria,
					allIndicators, top3Indicator, top5Indicator);
		}

		return sortIndicatorQuetionLinking;
	}

	private void handleIndicatorCounts(GetIndicatorCountQuestionWiseRequest request,
			Map<String, Long> sortIndicatorQuetionLinking, List<Criteria> commonCriteria, List<Criteria> allIndicators,
			List<Criteria> top3Indicator, List<Criteria> top5Indicator) {

		if (request.getTopIndicator() == null) {
			return;
		}

		// All Indicators
		Criteria allCriteria = new Criteria().orOperator(allIndicators.toArray(new Criteria[0]));
		IndicatorCounters allIndicatorCounters = new IndicatorCounters();
		facetforIndicator(request, commonCriteria, allIndicatorCounters, allCriteria, allIndicators);
		sortIndicatorQuetionLinking.put("All Indicators", (long) allIndicatorCounters.getCasesRaised());

		// Top 3 Indicators
		if (request.getTopIndicator().get("top_three_indicator") != null) {
			Criteria top3Criteria = new Criteria().orOperator(top3Indicator.toArray(new Criteria[0]));
			IndicatorCounters top3Counter = new IndicatorCounters();
			facetforIndicator(request, commonCriteria, top3Counter, top3Criteria, top3Indicator);
			sortIndicatorQuetionLinking.put("Top 3", (long) top3Counter.getCasesRaised());
		}

		// Top 5 Indicators
		if (request.getTopIndicator().get("top_five_indicator") != null) {
			Criteria top5Criteria = new Criteria().orOperator(top5Indicator.toArray(new Criteria[0]));
			IndicatorCounters top5Counter = new IndicatorCounters();
			facetforIndicator(request, commonCriteria, top5Counter, top5Criteria, top5Indicator);
			sortIndicatorQuetionLinking.put("Top 5", (long) top5Counter.getCasesRaised());
		}
	}


	
	//Old Method
//	public Set<CaseSetForService> getCaseListByIndicators(
//			GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest, Set<Long> users,
//			IndicatorQuestionMapping indicatorMap , boolean getIds) {
//		Query query;
//		List<String> optionList;
//		List<Map<Long, List<String>>> listQuestions;
//		Map<Long,List<String>> questionIdOptionMap1 = new HashMap<>();
//		Map<Long, List<Map<Long, List<String>>>> parentQuestionsoptionMap =new HashMap<>();
//		for (IndicatorQuestions questionIndicator: indicatorMap.getIndicatorQuestionList())
//		{
//			questionIdOptionMap1 = new HashMap<>();
//			optionList = new ArrayList<>();
//			optionList.addAll(questionIndicator.getSelectedOptions());
//				listQuestions = new ArrayList<>();
//				if(!questionIdOptionMap1.containsKey(questionIndicator.getQuestionId()))
//				{
//					questionIdOptionMap1.put(questionIndicator.getQuestionId(), optionList);
//					listQuestions.add(questionIdOptionMap1);
//				}
//				if(!parentQuestionsoptionMap.containsKey(questionIndicator.getParentQuestionId()))
//				{
//					parentQuestionsoptionMap.put(questionIndicator.getParentQuestionId(), listQuestions);
//				}
//				else
//				{
//					List<Map<Long,List<String>>> presentList = parentQuestionsoptionMap.get(questionIndicator.getParentQuestionId());
//					presentList.addAll(listQuestions);
//					parentQuestionsoptionMap.put(questionIndicator.getParentQuestionId(), presentList);
//				}
//				
//			}
//
//		Set<CaseSetForService> overAllList = new HashSet<>();
//		for(Long parentQuestionId: parentQuestionsoptionMap.keySet())
//		{
//			
//			if(parentQuestionId!=null && parentQuestionId==0)
//			{
//				listQuestions = new ArrayList<>();
//				listQuestions = parentQuestionsoptionMap.get(parentQuestionId);
//				for(Map<Long, List<String>> questionQuestion :listQuestions)
//				{
//					for(Long questionIds:questionQuestion.keySet())
//					{
//						query = guerywithFilters(getIndicatorCountQuestionWiseRequest, users);
//						query.addCriteria(Criteria.where("questionResponse")
//								.elemMatch(Criteria.where("_id").in(questionIds).and("response.value").in(questionQuestion.get(questionIds))));
//						if(!getIds)
//							query.fields().include("_id").include("userId").include("locationDetails").include("nearmeCaseIdDetails").include("createdDate").include("caseStatus");
//						else
//							query.fields().include("_id");
//						List<CaseSetForService> caseList = mongoTemplate.find(query, CaseSetForService.class);
//						overAllList.addAll(caseList);
//					}
//				}
//			}
//			else
//			{
//
//				listQuestions = new ArrayList<>();
//				listQuestions = parentQuestionsoptionMap.get(parentQuestionId);
//				for(Map<Long, List<String>> questionQuestion :listQuestions)
//				{
//					for(Long questionIds:questionQuestion.keySet())
//					{
//						query = guerywithFilters(getIndicatorCountQuestionWiseRequest, users);
//						query.addCriteria(Criteria.where("questionResponse.dependentQuestionResponse")
//								.elemMatch(Criteria.where("_id").in(questionIds).and("response.value").in(questionQuestion.get(questionIds))));
//						if(!getIds)
//							query.fields().include("_id").include("userId").include("locationDetails").include("nearmeCaseIdDetails").include("createdDate").include("caseStatus");
//						else
//							query.fields().include("_id");
//						List<CaseSetForService> caseList = mongoTemplate.find(query, CaseSetForService.class);
//						overAllList.addAll(caseList);
//					}
//				}
//				
//			}
//			
//		}
//		return overAllList;
//	}
	
	
	//New Method
	public List<CaseSetForService> getCaseListByIndicators(
			GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest, 
			IndicatorQuestionMapping indicatorMap, Query query) {
		List<CaseSetForService> caseList = new ArrayList<>();

		Criteria combinedLocationCriteria = new Criteria();
		Criteria criteria = new Criteria();
		List<Criteria> allCriteria = new ArrayList<>();
		for (IndicatorQuestions questionIndicator : indicatorMap.getIndicatorQuestionList()) {

			indicatorQuestionQuery(allCriteria, questionIndicator);

		}

		criteria.orOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
		
		
		if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters())
		{
			Criteria locationCriteria = new Criteria();
			if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()  && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()));
				locationCriteria = new Criteria().orOperator(
		                Criteria.where("userRegLocationDetails").exists(true)
		                .and("userRegLocationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()),
		        Criteria.where("userRegLocationDetails").exists(false)
		                .and("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict())
		);
				
				combinedLocationCriteria.andOperator(criteria,locationCriteria);
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()  && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()));
				locationCriteria = new Criteria().orOperator(
		                Criteria.where("userRegLocationDetails").exists(true)
		                .and("userRegLocationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()),
		        Criteria.where("userRegLocationDetails").exists(false)
		                .and("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince())
		) ;
				combinedLocationCriteria.andOperator(criteria,locationCriteria);
				
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()  && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()));
				
				locationCriteria = new Criteria().orOperator(
		                Criteria.where("userRegLocationDetails").exists(true)
		                .and("userRegLocationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()),
		        Criteria.where("userRegLocationDetails").exists(false)
		                .and("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry())
		);
				combinedLocationCriteria.andOperator(criteria,locationCriteria);
				
			}
			else
			{
				combinedLocationCriteria = criteria;
			}
			}
		else
		{
			combinedLocationCriteria = criteria;
		}
		
		if (getIndicatorCountQuestionWiseRequest.getAssistedModelFlag() != null) {
	        if (getIndicatorCountQuestionWiseRequest.getAssistedModelFlag()) {
	            combinedLocationCriteria.andOperator(Criteria.where("healthWorkerId").ne(null)); 
	        } else {
	            combinedLocationCriteria.andOperator(Criteria.where("healthWorkerId").is(null)); 
	        }
	    }
		
		if(getIndicatorCountQuestionWiseRequest.getIsIndexUser() != null) {
			if(getIndicatorCountQuestionWiseRequest.getIsIndexUser()){
				combinedLocationCriteria.andOperator(Criteria.where("isIndexUser").is(true));
			}else {
				combinedLocationCriteria.andOperator(Criteria.where("isIndexUser").is(false));
			}
		}
		//combinedLocationCriteria.andOperator(Criteria.where("caseStatus.status").nin(Constants.DeclinedAndDeActivated));
		if (!allCriteria.isEmpty()) {
			query.addCriteria(combinedLocationCriteria);
			query.addCriteria(Criteria.where("caseStatus.status").nin(Constants.DeclinedAndDeActivated));
			 caseList = mongoTemplate.find(query, CaseSetForService.class);
			
		 }
		return caseList;
	}
	
	//gps
	public List<CaseSetForService> getCaseListByIndicatorsByGPSFLag(
			GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest, 
			IndicatorQuestionMapping indicatorMap, Query query) {
		List<CaseSetForService> caseList = new ArrayList<>();

		Criteria combinedLocationCriteria = new Criteria();
		Criteria criteria = new Criteria();
		List<Criteria> allCriteria = new ArrayList<>();
		for (IndicatorQuestions questionIndicator : indicatorMap.getIndicatorQuestionList()) {

			indicatorQuestionQuery(allCriteria, questionIndicator);

		}

		criteria.orOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
		
		
		if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters())
		{
			Criteria locationCriteria = new Criteria();
			if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()  && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict().isEmpty())
			{
//			query.addCriteria(Criteria.where("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()));
			if(getIndicatorCountQuestionWiseRequest.getGpsFlag()) {
				locationCriteria = new Criteria().where("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict());
				
			}
			else {
//				query.addCriteria(Criteria.where("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()));
				locationCriteria = new Criteria().where("userRegLocationDetails").exists(true)
		                .and("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict());
				}
				
				combinedLocationCriteria.andOperator(criteria,locationCriteria);
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()  && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()));
//				locationCriteria = new Criteria().orOperator(
//		                Criteria.where("userRegLocationDetails").exists(true)
//		                .and("userRegLocationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()),
//		        Criteria.where("userRegLocationDetails").exists(false)
//		                .and("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince())
//		) ;

				if (getIndicatorCountQuestionWiseRequest.getGpsFlag()) {			
					locationCriteria = new Criteria().where("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince());
					
//							.and("userRegLocationDetails.district")
//							.in(
					
				} else {
//					query.addCriteria(Criteria.where("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()));
					locationCriteria = new Criteria().where("userRegLocationDetails").exists(true)
							.and("locationDetails.province")
							.in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince());
				}

				combinedLocationCriteria.andOperator(criteria, locationCriteria);

//				combinedLocationCriteria.andOperator(criteria,locationCriteria);

			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()  && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()));
				
//				locationCriteria = new Criteria().orOperator(
//		                Criteria.where("userRegLocationDetails").exists(true)
//		                .and("userRegLocationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()),
//		        Criteria.where("userRegLocationDetails").exists(false)
//		                .and("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry())
//		);
				if(getIndicatorCountQuestionWiseRequest.getGpsFlag()) {
					locationCriteria= new Criteria().where("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry());
				}
				else {
					locationCriteria = new Criteria().where("userRegLocationDetails").exists(true)
			                .and("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry());
					}
				combinedLocationCriteria.andOperator(criteria,locationCriteria);
				
			}
			else
			{
				combinedLocationCriteria = criteria;
			}
			}
		else
		{
			combinedLocationCriteria = criteria;
		}
		//combinedLocationCriteria.andOperator(Criteria.where("caseStatus.status").nin(Constants.DeclinedAndDeActivated));
		if (!allCriteria.isEmpty()) {
			query.addCriteria(combinedLocationCriteria);
			query.addCriteria(Criteria.where("caseStatus.status").nin(Constants.DeclinedAndDeActivated));
			 caseList = mongoTemplate.find(query, CaseSetForService.class);
			
		 }
		return caseList;
	}

	
	//HighChartCaseList
	public List<CaseSetForService> getCaseListByIndicatorsForHighChart(
			GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest, 
			List<IndicatorQuestionMapping> list,Set<Long> userIds) {
		
		Query query = new Query(Criteria.where("locationDetails").ne(null));
		
			query.fields().include("_id").include("userId").include("locationDetails").include("nearmeCaseIdDetails").include("createdDate").include("caseStatus");
			query = guerywithFiltersforCase(getIndicatorCountQuestionWiseRequest, userIds, query);
		Criteria criteria = new Criteria();
		List<Criteria> allCriteria = new ArrayList<>();
		for(IndicatorQuestionMapping indicator:list)
		{
			for (IndicatorQuestions questionIndicator : indicator.getIndicatorQuestionList()) {

				indicatorQuestionQuery(allCriteria, questionIndicator);

			}}
		 criteria.orOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
		 List<CaseSetForService> caseList = new ArrayList<>();
		 if(!allCriteria.isEmpty())
		 {
			 query.addCriteria(criteria);
			 caseList = mongoTemplate.find(query, CaseSetForService.class);
			
		 }
		return caseList;
	}

	//Specific for Counters
	public IndicatorCounters getCaseCountByIndicators(
			GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest, 
			IndicatorQuestionMapping indicatorMap, Query query) {
		
		IndicatorCounters indicatorCounters = new IndicatorCounters();

		Criteria combinedLocationCriteria = new Criteria();
		Criteria criteria = new Criteria();
		List<Criteria> allCriteria = new ArrayList<>();
		for (IndicatorQuestions questionIndicator : indicatorMap.getIndicatorQuestionList()) {

			indicatorQuestionQuery(allCriteria, questionIndicator);

		}

		criteria.orOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
		
		
		if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters())
		{
			Criteria locationCriteria = new Criteria();
			if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()));
				locationCriteria = new Criteria().orOperator(
		                Criteria.where("userRegLocationDetails").exists(true)
		                .and("userRegLocationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()),
		        Criteria.where("userRegLocationDetails").exists(false)
		                .and("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict())
		);
				
				combinedLocationCriteria.andOperator(criteria,locationCriteria);
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()));
				locationCriteria = new Criteria().orOperator(
		                Criteria.where("userRegLocationDetails").exists(true)
		                .and("userRegLocationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()),
		        Criteria.where("userRegLocationDetails").exists(false)
		                .and("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince())
		) ;
				combinedLocationCriteria.andOperator(criteria,locationCriteria);
				
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()));
				
				locationCriteria = new Criteria().orOperator(
		                Criteria.where("userRegLocationDetails").exists(true)
		                .and("userRegLocationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()),
		        Criteria.where("userRegLocationDetails").exists(false)
		                .and("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry())
		);
				combinedLocationCriteria.andOperator(criteria,locationCriteria);
				
			}
			else
			{
				combinedLocationCriteria = criteria;
			}
			}
		else
		{
			combinedLocationCriteria = criteria;
		}
		combinedLocationCriteria.andOperator(Criteria.where("caseStatus.status").nin(Constants.DeclinedAndDeActivated));
		if (!allCriteria.isEmpty()) {
			query.addCriteria(combinedLocationCriteria);
			 indicatorCounters.setCasesRaised((int) mongoTemplate.count(query, CaseSetForService.class));	
			 indicatorCounters.setPeopleReported(mongoTemplate.find(query, CaseSetForService.class).stream().map(CaseSetForService::getUserId).collect(Collectors.toSet()).size());
		 }
		return indicatorCounters;
	}

	public IndicatorCounters testgetCaseCountByIndicators(
			GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,
			IndicatorQuestionMapping indicatorMap,List<Criteria> commonCriteria) {

		IndicatorCounters indicatorCounters = new IndicatorCounters();

		Criteria questionsCriteria = new Criteria();
		List<Criteria> questionWiseCriteriaList = new ArrayList<>();
		for (IndicatorQuestions questionIndicator : indicatorMap.getIndicatorQuestionList()) {

			indicatorQuestionQuery(questionWiseCriteriaList, questionIndicator);

		}

		questionsCriteria.orOperator(questionWiseCriteriaList.toArray(new Criteria[questionWiseCriteriaList.size()]));


		facetforIndicator(getIndicatorCountQuestionWiseRequest, commonCriteria, indicatorCounters,
				questionsCriteria, questionWiseCriteriaList);
		return indicatorCounters;
	}
	
	
	public IndicatorCounters getCaseCountByIndicatorsOverAll(
			GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,
			IndicatorQuestionMapping indicatorMap,List<Criteria> commonCriteria, List<Criteria> allIndicators, List<Criteria> top3Indicator, List<Criteria> top5Indicator) {

		IndicatorCounters indicatorCounters = new IndicatorCounters();

		boolean checkTop3 = null != getIndicatorCountQuestionWiseRequest.getTopIndicator() && null !=getIndicatorCountQuestionWiseRequest.getTopIndicator().get("top_three_indicator") ?getIndicatorCountQuestionWiseRequest.getTopIndicator().get("top_three_indicator").contains(indicatorMap.getIndicatorName()):false;
		boolean checkTop5 = null != getIndicatorCountQuestionWiseRequest.getTopIndicator() && null !=getIndicatorCountQuestionWiseRequest.getTopIndicator().get("top_five_indicator") ?getIndicatorCountQuestionWiseRequest.getTopIndicator().get("top_five_indicator").contains(indicatorMap.getIndicatorName()):false;
		Criteria questionsCriteria = new Criteria();
		List<Criteria> questionWiseCriteriaList = new ArrayList<>();
		for (IndicatorQuestions questionIndicator : indicatorMap.getIndicatorQuestionList()) {

			indicatorQuestionQueryTopIndicators(questionWiseCriteriaList, questionIndicator,allIndicators,top3Indicator,top5Indicator,checkTop3,checkTop5);

		}

		questionsCriteria.orOperator(questionWiseCriteriaList.toArray(new Criteria[questionWiseCriteriaList.size()]));


		facetforIndicator(getIndicatorCountQuestionWiseRequest, commonCriteria, indicatorCounters,
				questionsCriteria, questionWiseCriteriaList);
		return indicatorCounters;
	}

	public void facetforIndicator(GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,
			List<Criteria> commonCriteria, IndicatorCounters indicatorCounters,
			Criteria questionsCriteria, List<Criteria> questionWiseCriteriaList) {
		Criteria combinedLocationCriteria = new Criteria();
		if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters())
		{
			Criteria locationCriteria = new Criteria();
			if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()));
				locationCriteria = new Criteria().orOperator(
		                Criteria.where("userRegLocationDetails").exists(true)
		                .and("userRegLocationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()),
		        Criteria.where("userRegLocationDetails").exists(false)
		                .and("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict())
		);

				combinedLocationCriteria.andOperator(questionsCriteria,locationCriteria);
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()));
				locationCriteria = new Criteria().orOperator(
		                Criteria.where("userRegLocationDetails").exists(true)
		                .and("userRegLocationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()),
		        Criteria.where("userRegLocationDetails").exists(false)
		                .and("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince())
		) ;
				combinedLocationCriteria.andOperator(questionsCriteria,locationCriteria);

			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()));

				locationCriteria = new Criteria().orOperator(
		                Criteria.where("userRegLocationDetails").exists(true)
		                .and("userRegLocationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()),
		        Criteria.where("userRegLocationDetails").exists(false)
		                .and("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry())
		);
				combinedLocationCriteria.andOperator(questionsCriteria,locationCriteria);
			}
			else
			{
				combinedLocationCriteria = questionsCriteria;
			}
			}
		else
		{
			combinedLocationCriteria = questionsCriteria;
		}
		//combinedLocationCriteria.andOperator(Criteria.where("caseStatus.status").nin(Constants.DeclinedAndDeActivated));
		if (!questionWiseCriteriaList.isEmpty()) {
			//query.addCriteria(combinedLocationCriteria);
			//Aggregation
			//Criteria.
			//preCriteria.add(combinedLocationCriteria);
			//preCriteria.andOperator(combinedLocationCriteria);
			//MatchOperation match =Aggregation.match(criteria);
			Criteria finalCriteria=new Criteria();
			finalCriteria.andOperator(commonCriteria.toArray(new Criteria[commonCriteria.size()]));
			finalCriteria = new Criteria().andOperator(finalCriteria, combinedLocationCriteria);
			Query q=new Query();
			q.addCriteria(finalCriteria);
		
			MatchOperation match = Aggregation.match(finalCriteria);
			GroupOperation project = Aggregation.group().addToSet("userId").as("userId");
			FacetOperation facets = Aggregation.facet(Aggregation.count().as("total")).as("total")
					.and(project).as("userId");

			org.bson.Document result = mongoTemplate
					.aggregate(Aggregation.newAggregation(match, facets), "caseset_service", org.bson.Document.class)
					.getUniqueMappedResult();

		//System.out.println(result);

		List<org.bson.Document> facetres = (List<org.bson.Document>) result.get("total");
		Integer total = 0;
		if (facetres.size() > 0) {
			total = facetres.get(0).getInteger("total");
		}

		facetres = (List<org.bson.Document>) result.get("userId");
		List<Long> userCount = new ArrayList();
		if (facetres.size() > 0) {
			// userCount.add(facetres.get(0).get("userId");
			//
			userCount.addAll((Collection<? extends Long>) facetres.get(0).get("userId"));
			// System.out.println(facetres.get(0).get("userId"));
			//caseRaisedUsers.addAll(userCount);
			// System.out.println(userCount);
		}


		//logger.info("userList {}",userCount);

		 indicatorCounters.setCasesRaised(total);
			 indicatorCounters.setPeopleReported(userCount.size());
		 }
	}


	public Query guerywithFiltersDemographic(GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,
			Set<Long> users, Query query) {
		query.addCriteria(Criteria.where("communityId").is(getIndicatorCountQuestionWiseRequest.getCommunityId()))
		.addCriteria(Criteria.where("isActive").is(true));
				
		if(users!=null)
		{
				query.addCriteria(Criteria.where("userId").in(users));
		}
		if(null != getIndicatorCountQuestionWiseRequest.getDateFilter()
				&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom() 
				&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getTo())
		{
			query.addCriteria(Criteria.where("createdDate").gte(getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom()).lte(getIndicatorCountQuestionWiseRequest.getDateFilter().getTo()));
			
		}
		if(getIndicatorCountQuestionWiseRequest.getNearmeFilters()!=null && !getIndicatorCountQuestionWiseRequest.getNearmeFilters().isEmpty())
		{
			query.addCriteria(Criteria.where("nearmeCaseIdDetails._id").in(getIndicatorCountQuestionWiseRequest.getNearmeFilters()));
		}
		return query;
	}

	public Query guerywithFiltersforUsers(GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,
			Set<Long> users, Query query) {
		query.addCriteria(Criteria.where("communityId").is(getIndicatorCountQuestionWiseRequest.getCommunityId()))
		.addCriteria(Criteria.where("isActive").is(true));
				
		if(users!=null && !users.isEmpty())
		{
				if( !getIndicatorCountQuestionWiseRequest.getUserCollectionCheck())
					query.addCriteria(Criteria.where("userId").in(users));
				else
					query.addCriteria(Criteria.where("_id").in(users));
		}
		
		if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters())
		{
			if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict().isEmpty())
			{
				query.addCriteria(Criteria.where("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()));	
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince().isEmpty())
			{
				query.addCriteria(Criteria.where("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()));
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry().isEmpty())
			{
				query.addCriteria(Criteria.where("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()));				
			}
			}
		if(null != getIndicatorCountQuestionWiseRequest.getDateFilter()
				&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom() 
				&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getTo())
		{
			query.addCriteria(Criteria.where("createdDate").gte(getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom()).lte(getIndicatorCountQuestionWiseRequest.getDateFilter().getTo()));
			
		}
		if(getIndicatorCountQuestionWiseRequest.getAssistedModelFlag() != null) {
			if(getIndicatorCountQuestionWiseRequest.getAssistedModelFlag()){
				query.addCriteria(Criteria.where("healthWorkerId").ne(null));
			}else {
				query.addCriteria(Criteria.where("healthWorkerId").is(null));
			}
		}
		
		if(getIndicatorCountQuestionWiseRequest.getIsIndexUser() != null) {
			if(getIndicatorCountQuestionWiseRequest.getIsIndexUser()){
				query.addCriteria(Criteria.where("isIndexUser").is(true));
			}else {
				query.addCriteria(Criteria.where("isIndexUser").is(false));
			}
		}
			return query;
	}
	
	
	
	public Query guerywithFiltersforUsersGetApplicantByFilter(GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,Set<Long> users, Query query) {
		query.addCriteria(Criteria.where("communityId").is(getIndicatorCountQuestionWiseRequest.getCommunityId())).addCriteria(Criteria.where("isActive").is(true));
				
		if(users!=null && !users.isEmpty()){
			query.addCriteria(Criteria.where("_id").in(users));
		}
		
		if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters())
		{
			if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict().isEmpty())
			{
				query.addCriteria(Criteria.where("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()));	
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince().isEmpty())
			{
				query.addCriteria(Criteria.where("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()));
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry().isEmpty())
			{
				query.addCriteria(Criteria.where("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()));				
			}
			}
		if(null != getIndicatorCountQuestionWiseRequest.getDateFilter()
				&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom() 
				&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getTo()){
			query.addCriteria(Criteria.where("createdDate").gte(getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom()).lte(getIndicatorCountQuestionWiseRequest.getDateFilter().getTo()));
			
		}
		
		if("6b35af9c8d47f9beebc5d0535dc09cd5".equalsIgnoreCase(getIndicatorCountQuestionWiseRequest.getCommunityId()))
		{
			// "communicationDetails.channel":{$ne:"whatsapp"}
			query.addCriteria(Criteria.where("communicationDetails.channel").ne("whatsapp"));
		}
			return query;
	}
	
	
	
	public Query guerywithFiltersforCase(GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,
			Set<Long> users, Query query) {
		query.addCriteria(Criteria.where("communityId").is(getIndicatorCountQuestionWiseRequest.getCommunityId()))
		.addCriteria(Criteria.where("isActive").is(true));
				
		if(users!=null && !users.isEmpty())
		{
				if( !getIndicatorCountQuestionWiseRequest.getUserCollectionCheck())
					query.addCriteria(Criteria.where("userId").in(users));
				else
					query.addCriteria(Criteria.where("_id").in(users));
		}
		

		if(null != getIndicatorCountQuestionWiseRequest.getDateFilter()
				&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom() 
				&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getTo())
		{
			query.addCriteria(Criteria.where("createdDate").gte(getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom()).lte(getIndicatorCountQuestionWiseRequest.getDateFilter().getTo()));
			
		}
		if(getIndicatorCountQuestionWiseRequest.getNearmeFilters()!=null && !getIndicatorCountQuestionWiseRequest.getNearmeFilters().isEmpty())
		{
			query.addCriteria(Criteria.where("nearmeCaseIdDetails._id").in(getIndicatorCountQuestionWiseRequest.getNearmeFilters()));
		}
		if(getIndicatorCountQuestionWiseRequest.getDataSourceFilter()!=null && getIndicatorCountQuestionWiseRequest.getDataSourceFilter().getService()!=null && !getIndicatorCountQuestionWiseRequest.getDataSourceFilter().getService().isEmpty())
		{
			query.addCriteria(Criteria.where("dataSourceId").in(getIndicatorCountQuestionWiseRequest.getDataSourceFilter().getService()));
		}
		if(getIndicatorCountQuestionWiseRequest.getServiceIds() != null && getIndicatorCountQuestionWiseRequest.getServiceIds().size()>0) {
			query.addCriteria(Criteria.where("serviceId").in(getIndicatorCountQuestionWiseRequest.getServiceIds()));
		}
		if (getIndicatorCountQuestionWiseRequest.getProjectIds() != null
				&& !getIndicatorCountQuestionWiseRequest.getProjectIds().isEmpty()) {
			query.addCriteria(Criteria.where("projectIds").in(getIndicatorCountQuestionWiseRequest.getProjectIds()));
		}
		if(getIndicatorCountQuestionWiseRequest.getAssistedModelFlag() != null) {
		if(getIndicatorCountQuestionWiseRequest.getAssistedModelFlag()){
			query.addCriteria(Criteria.where("healthWorkerId").ne(null));
		}else {
			query.addCriteria(Criteria.where("healthWorkerId").is(null));
		}
	}
		if(getIndicatorCountQuestionWiseRequest.getIsIndexUser() != null) {
			if(getIndicatorCountQuestionWiseRequest.getIsIndexUser()){
				query.addCriteria(Criteria.where("isIndexUser").is(true));
			}else {
				query.addCriteria(Criteria.where("isIndexUser").is(false));
			}
		}
		query.addCriteria(Criteria.where("caseIdStatus").ne("Draft"));		
			return query;
	}
	
	public List<Criteria> guerywithFiltersDemographic2(GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,
			Set<Long> users, Query query) {
		List<Criteria> criterias=new ArrayList<>();
		criterias.add(Criteria.where("communityId").is(getIndicatorCountQuestionWiseRequest.getCommunityId()));
		criterias.add(Criteria.where("isActive").is(true));

		if(users!=null)
		{
			criterias.add(Criteria.where("userId").in(users));
		}
		if(null != getIndicatorCountQuestionWiseRequest.getDateFilter()
				&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom()
				&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getTo())
		{
			criterias.add(Criteria.where("createdDate").gte(getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom()).lte(getIndicatorCountQuestionWiseRequest.getDateFilter().getTo()));

		}
		if(getIndicatorCountQuestionWiseRequest.getNearmeFilters()!=null && !getIndicatorCountQuestionWiseRequest.getNearmeFilters().isEmpty())
		{
			criterias.add(Criteria.where("nearmeCaseIdDetails._id").in(getIndicatorCountQuestionWiseRequest.getNearmeFilters()));
		}
		criterias.add(Criteria.where("caseStatus.status").nin(Constants.DeclinedAndDeActivated));
		if (getIndicatorCountQuestionWiseRequest.getAssistedModelFlag() != null) {
	        if (getIndicatorCountQuestionWiseRequest.getAssistedModelFlag()) {
	            criterias.add(Criteria.where("healthWorkerId").ne(null));
	        } else {
	            criterias.add(Criteria.where("healthWorkerId").is(null));
	        }
	    }
		
		if(getIndicatorCountQuestionWiseRequest.getIsIndexUser() != null) {
			if(getIndicatorCountQuestionWiseRequest.getIsIndexUser()){
				criterias.add(Criteria.where("isIndexUser").is(true));
			}else {
				criterias.add(Criteria.where("isIndexUser").is(false));
			}
		}

		if (getIndicatorCountQuestionWiseRequest.getProjectIds() != null
				&& !getIndicatorCountQuestionWiseRequest.getProjectIds().isEmpty()) {
			criterias.add(Criteria.where("projectIds").in(getIndicatorCountQuestionWiseRequest.getProjectIds()));
		}

		return criterias;
	}

	public Criteria guerywithFiltersforUsers2(GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,
			Set<Long> users, Query query) {
		Criteria criteria=new Criteria();
		criteria=Criteria.where("communityId").is(getIndicatorCountQuestionWiseRequest.getCommunityId())
		.and("isActive").is(true);

		if(users!=null && !users.isEmpty())
		{
				if( !getIndicatorCountQuestionWiseRequest.getUserCollectionCheck())
					criteria.and("userId").in(users);
				else
					criteria.and("_id").in(users);
		}

		if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters())
		{
			if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict().isEmpty())
			{
				criteria.and("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict());
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince().isEmpty())
			{
				criteria.and("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince());
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry().isEmpty())
			{
				criteria.and("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry());
			}
			}
		if(null != getIndicatorCountQuestionWiseRequest.getDateFilter()
				&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom()
				&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getTo())
		{
			 DateFilter dateFilter = new DateFilter();
			    Date from = getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom();
			    Date to = getIndicatorCountQuestionWiseRequest.getDateFilter().getTo();

			    from = setTimeToStartOfDay(from);
			    to = setTimeToEndOfDay(to);

			    dateFilter.setFrom(from);
			    dateFilter.setTo(to);

			
			criteria.and("createdDate").gte(from).lte(to);
		}
		
	
			return criteria;
	}


    public static HashMap<String, Long> sortByCount(Map<String, Long> serviceTotalCount)
    {
        List<Map.Entry<String, Long> > list =
               new LinkedList<Map.Entry<String, Long> >(serviceTotalCount.entrySet());
 
        Collections.sort(list, new Comparator<Map.Entry<String, Long> >() {
            @Override
			public int compare(Map.Entry<String, Long> counter1,
                               Map.Entry<String, Long> counter2)
            {
                return (counter2.getValue()).compareTo(counter1.getValue());
            }
        });
         
        HashMap<String, Long> temp = new LinkedHashMap<String, Long>();
        for (Map.Entry<String, Long> aa : list) {
            temp.put(aa.getKey(), aa.getValue());
        }
        return temp;
    }

    
        
    public Map<String,Integer> monthWiseIndicator(List<CaseSetForService> cases)
    {
    	Map<String,Integer> monthlyCases=new LinkedHashMap<>();
		Set<Long> janCount = new HashSet<>();
		Set<Long> febCount= new HashSet<>();
		Set<Long> marCount= new HashSet<>();
		Set<Long> aprCount= new HashSet<>();
		Set<Long> mayCount= new HashSet<>();
		Set<Long> junCount= new HashSet<>();
		Set<Long> julCount= new HashSet<>();
		Set<Long> augCount= new HashSet<>();
		Set<Long> sepCount= new HashSet<>();
		Set<Long> octCount= new HashSet<>();
		Set<Long> novCount= new HashSet<>();
		Set<Long> decCount= new HashSet<>();
		Set<Long> yearWiseCount = new HashSet<>();
		for(CaseSetForService caseSet:cases) {
			yearWiseCount.add(caseSet.getUserId());
			if(caseSet.getCreatedDate().getMonth()==0) {
				janCount.add(caseSet.getUserId());		
				}
			else if(caseSet.getCreatedDate().getMonth()==1) {
				febCount.add(caseSet.getUserId());		
				}
			else if(caseSet.getCreatedDate().getMonth()==2) {
				marCount.add(caseSet.getUserId());		
				}
			else if(caseSet.getCreatedDate().getMonth()==3) {
				aprCount.add(caseSet.getUserId());		
				}
			else if(caseSet.getCreatedDate().getMonth()==4) {
				mayCount.add(caseSet.getUserId());		
				}
			else if(caseSet.getCreatedDate().getMonth()==5) {
				junCount.add(caseSet.getUserId());		
				}
			else if(caseSet.getCreatedDate().getMonth()==6) {
				julCount.add(caseSet.getUserId());		
				}
			else if(caseSet.getCreatedDate().getMonth()==7) {
				augCount.add(caseSet.getUserId());		
				}
			else if(caseSet.getCreatedDate().getMonth()==8) {
				sepCount.add(caseSet.getUserId());		
				}
			else if(caseSet.getCreatedDate().getMonth()==9) {
				octCount.add(caseSet.getUserId());		
				}
			else if(caseSet.getCreatedDate().getMonth()==10) {
				novCount.add(caseSet.getUserId());		
				}
			else {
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
			 monthlyCases.put("Sep", sepCount.size());
			 monthlyCases.put("Oct", octCount.size());
			 monthlyCases.put("Nov", novCount.size());
			 monthlyCases.put("Dec", decCount.size());
			 monthlyCases.put("total", yearWiseCount.size());
			 return monthlyCases;
    }
    
    
	@Override
	public GetPDFDataByCommunityIdResponse getGenderUserTypeAndTPT(
			GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest) {
		try {
			
			if (getPDFDataByCommunityIdRequest.getCommunityId()!=null) {
				
				//Initial call for Getting Indicators with QuestionIds
				Map<String, String> registrationQuestionNameId = getUserIndicatorData(getPDFDataByCommunityIdRequest);
				Map<String, List<String>> questionIdWithSelectedOption = getIndicatorQuestionAndOptionSelected(getPDFDataByCommunityIdRequest);
				//Gender VS userType 
				Map<String,Map<String,Integer>> genderVsUserTypeChart = new LinkedHashMap<>();
				GetPDFDataByCommunityIdResponse response = new GetPDFDataByCommunityIdResponse();
				
				Query query;
				asyncGenderVSUSerTypeChart(getPDFDataByCommunityIdRequest, registrationQuestionNameId,
						genderVsUserTypeChart, response);
				
				//TPT Identified
//				Map<String, String> registrationQuestionNameId = getUserIndicatorData(getPDFDataByCommunityIdRequest);
//				String ageQuestion =registrationQuestionNameId.get("Total No. Of TB Patients");
//				String[] arrOfStr = ageQuestion.split("_");
				Map<String,Integer> tptIdentified = new HashMap<>();
				Map<String,Integer> tptIdentifiedForCurrentMonth = new HashMap<>();
				Set<Long> activeUserIds = new HashSet<>();

				asyncServiceImpl.asyncMonthWiseTPT(getPDFDataByCommunityIdRequest, registrationQuestionNameId,
						questionIdWithSelectedOption, response, tptIdentifiedForCurrentMonth, activeUserIds);
				
				
				//OverAll
				activeUserIds = new HashSet<>();
				getPDFDataByCommunityIdRequest.setDateFilter(null);
				overAllTPT(getPDFDataByCommunityIdRequest, registrationQuestionNameId,
						questionIdWithSelectedOption, response, tptIdentified, activeUserIds);
				
				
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

	
	
	
	public void overAllTPT(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
			Map<String, String> registrationQuestionNameId, Map<String, List<String>> questionIdWithSelectedOption,
			GetPDFDataByCommunityIdResponse response, Map<String, Integer> tptIdentified,
			Set<Long> activeUserIds) throws ParseException {
		Query query;
		activeUserIds = getActiveUserIds(getPDFDataByCommunityIdRequest,activeUserIds);
		// OverAll
		try {
			String tbQuestion = registrationQuestionNameId.get("Total No. Of TB Patients");
			
			String[] arrOfIndicatorQuestion = tbQuestion.split("_");
			query = getTPTDataOverAllandMonthWise(getPDFDataByCommunityIdRequest, registrationQuestionNameId,
					questionIdWithSelectedOption, activeUserIds, arrOfIndicatorQuestion,true);

			List<UserRegistrationInfo> userRegistrationInfo = mongoTemplate.find(query, UserRegistrationInfo.class);
			tptIdentified.put("TBPatients", userRegistrationInfo.size());
		} catch (Exception ex) {
			tptIdentified.put("TBPatients", null);
		}
		try {
			String tbQuestion = registrationQuestionNameId.get("Household Members");

			String[] arrOfIndicatorQuestion = tbQuestion.split("_");
			// New Logic
				query = getTPTDataOverAllandMonthWise(getPDFDataByCommunityIdRequest, registrationQuestionNameId,
						questionIdWithSelectedOption, activeUserIds,arrOfIndicatorQuestion,false);

			List<UserRegistrationInfo> userRegistrationInfoForHousehold = mongoTemplate.find(query,
					UserRegistrationInfo.class);
			
			Integer totalCount= 0;
			totalCount = getTotalCount(arrOfIndicatorQuestion, userRegistrationInfoForHousehold, totalCount);
			tptIdentified.put("HouseHoldContacts", totalCount);
		} catch (Exception ex) {
			tptIdentified.put("HouseHoldContacts", null);
		}

		try {
			String tbQuestion = registrationQuestionNameId.get("Child 0-5");
			String[] arrOfIndicatorQuestion = tbQuestion.split("_");
			// new Logic
				query = getTPTDataOverAllandMonthWise(getPDFDataByCommunityIdRequest, registrationQuestionNameId,
						questionIdWithSelectedOption, activeUserIds,arrOfIndicatorQuestion,false);
			List<UserRegistrationInfo> userRegistrationInfoForChild = mongoTemplate.find(query,
					UserRegistrationInfo.class);
			Integer totalCount= 0;
			totalCount = getTotalCount(arrOfIndicatorQuestion, userRegistrationInfoForChild, totalCount);
			tptIdentified.put("ChildCount", totalCount);
		} catch (Exception ex) {
			tptIdentified.put("ChildCount", null);
		}

		try {
			String tbQuestion = registrationQuestionNameId.get("TPT Screening");
			String[] arrOfIndicatorQuestion = tbQuestion.split("_");
			query = getTPTDataOverAllandMonthWise(getPDFDataByCommunityIdRequest, registrationQuestionNameId,
					questionIdWithSelectedOption, activeUserIds, arrOfIndicatorQuestion,true);
			List<UserRegistrationInfo> userRegistrationInfoForNotScreened = mongoTemplate.find(query,
					UserRegistrationInfo.class);

			tptIdentified.put("NotScreened", userRegistrationInfoForNotScreened.size());
		} catch (Exception ex) {
			tptIdentified.put("NotScreened", null);
		}
		
		response.setTptIdentified(tptIdentified);
	}

	public Integer getTotalCount(String[] arrOfIndicatorQuestion,
			List<UserRegistrationInfo> userRegistrationInfoForHousehold, Integer totalCount) {
		for(UserRegistrationInfo userDetails:userRegistrationInfoForHousehold)
		{
			if("true".equalsIgnoreCase(arrOfIndicatorQuestion[1]))
			{
				for(RegistrationInfo registrationInfoParent :userDetails.getRegistrationInfoList().getRegistrationInfo())
				{
					boolean condition = registrationInfoParent.getQuestionId()== Long.parseLong(arrOfIndicatorQuestion[0]) && null != registrationInfoParent.getResponse() && !registrationInfoParent.getResponse().isEmpty();
					if(condition) {

						String counterResponse = registrationInfoParent.getResponse().get(0);
						if (StringUtils.isNumeric(counterResponse)) {
							totalCount = totalCount + Integer.valueOf(counterResponse);
							break;
						}
					}
				}
			}
			else
			{
				for(RegistrationInfo registrationInfoParent :userDetails.getRegistrationInfoList().getRegistrationInfo())
				{
					if(Objects.nonNull(registrationInfoParent.getDependentQuestionsList()) && !registrationInfoParent.getDependentQuestionsList().isEmpty())
					{
					for(RegistrationInfo registrationInfoDependent :registrationInfoParent.getDependentQuestionsList())
					{
					boolean condition1 = registrationInfoDependent.getQuestionId()== Long.parseLong(arrOfIndicatorQuestion[0]) && null != registrationInfoDependent.getResponse() && !registrationInfoDependent.getResponse().isEmpty();
					if(condition1) {

						String counterResponse = registrationInfoDependent.getResponse().get(0);
						if (StringUtils.isNumeric(counterResponse)) {
							totalCount = totalCount + Integer.valueOf(counterResponse);
							break;
						}
					}
					}break;
				}
				}
			}
		}
		return totalCount;
	}

	
	public void asyncGenderVSUSerTypeChart(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
			Map<String, String> registrationQuestionNameId, Map<String, Map<String, Integer>> genderVsUserTypeChart,
			GetPDFDataByCommunityIdResponse response) {
		try {
			Map<String, Integer> userTypeCount = new LinkedHashMap<>();

			String[] gender = getQuestionDetails("Gender", registrationQuestionNameId);
			Map<Integer, String> genderOptionMap = getQuestionOptionMap(gender,
					getPDFDataByCommunityIdRequest.getCommunityId(), "Gender");

			String[] keyPopulation = getQuestionDetails("Key Population", registrationQuestionNameId);
			Map<Integer, String> userTypeOptionMap = getQuestionOptionMap(keyPopulation,
					getPDFDataByCommunityIdRequest.getCommunityId(), "Key Population");

			if (userTypeOptionMap != null && !userTypeOptionMap.isEmpty()) {
				for (Integer userType : userTypeOptionMap.keySet()) {
					userTypeCount = new LinkedHashMap<>();
					if (genderOptionMap != null && !genderOptionMap.isEmpty()) {
						for (Integer option : genderOptionMap.keySet()) {
// Build and execute the query to get matching users based on gender and user type
							int userCount = getUserCount(getPDFDataByCommunityIdRequest, gender, keyPopulation,
									userType, option);
							userTypeCount.put(genderOptionMap.get(option), userCount);
						}
					}
					genderVsUserTypeChart.put(userTypeOptionMap.get(userType), userTypeCount);
				}
			}

			response.setGenderVsUserTypeChart(genderVsUserTypeChart);
		} catch (Exception ex) {
// Handle exceptions (e.g., logging or rethrowing)
		}
	}

	private String[] getQuestionDetails(String questionName, Map<String, String> registrationQuestionNameId) {
		String questionId = registrationQuestionNameId.get(questionName);
		return questionId != null ? questionId.split("_") : new String[0];
	}

	private Map<Integer, String> getQuestionOptionMap(String[] questionDetails, String communityId,
			String questionType) {
		Map<Integer, String> optionMap = new HashMap<>();
		if (questionDetails.length > 1) {
			Query query = new Query(Criteria.where("communityId").is(communityId))
					.addCriteria(Criteria.where("isActive").is(true)).addCriteria(Criteria.where("languageId").is(1));

			if ("true".equals(questionDetails[1])) {
				query.addCriteria(Criteria.where("questionId").is(Long.parseLong(questionDetails[0])));
				RegistrationQuestions registrationQuestion = mongoTemplate.findOne(query, RegistrationQuestions.class);
				optionMap = registrationQuestion != null ? registrationQuestion.getOptionMap() : optionMap;
			} else {
				query.addCriteria(Criteria.where("subQuestionId").is(Long.parseLong(questionDetails[0])));
				RegistrationDependentQuestions registrationDependentQuestion = mongoTemplate.findOne(query,
						RegistrationDependentQuestions.class);
				optionMap = registrationDependentQuestion != null ? registrationDependentQuestion.getOptionMap()
						: optionMap;
			}
		}
		return optionMap;
	}

	private int getUserCount(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest, String[] gender,
			String[] keyPopulation, Integer userType, Integer genderOption) {
// Base query for user registration info
		Query query = new Query(Criteria.where("communityId").is(getPDFDataByCommunityIdRequest.getCommunityId()));
		query.fields().include("userId");

		Criteria genderCriteria = buildGenderCriteria(gender, genderOption);
		Criteria userTypeCriteria = buildUserTypeCriteria(keyPopulation, userType);

		query.addCriteria(new Criteria().andOperator(genderCriteria, userTypeCriteria));

// Fetch User IDs
		List<UserRegistrationInfo> userRegistrationInfo = mongoTemplate.find(query, UserRegistrationInfo.class);
		Set<Long> userIds = userRegistrationInfo.stream().map(UserRegistrationInfo::getUserId)
				.collect(Collectors.toSet());

// Build query for active users with location and date filters
		Query userQuery = new Query(Criteria.where("_id").in(userIds).and("isActive").is(true));

		applyLocationFilters(getPDFDataByCommunityIdRequest, userQuery);
		applyDateFilters(getPDFDataByCommunityIdRequest, userQuery);

// Count the number of users
		return (int) mongoTemplate.count(userQuery, User.class);
	}

	private Criteria buildGenderCriteria(String[] gender, Integer option) {
		if ("true".equals(gender[1])) {
			return Criteria.where("registrationInfoList.registrationInfo").elemMatch(
					Criteria.where("questionId").is(Long.parseLong(gender[0])).and("response").in(option.toString()));
		} else {
			return Criteria.where("registrationInfoList.registrationInfo.dependentQuestionsList").elemMatch(
					Criteria.where("questionId").is(Long.parseLong(gender[0])).and("response").in(option.toString()));
		}
	}

	private Criteria buildUserTypeCriteria(String[] keyPopulation, Integer userType) {
		if ("true".equals(keyPopulation[1])) {
			return Criteria.where("registrationInfoList.registrationInfo").elemMatch(Criteria.where("questionId")
					.is(Long.parseLong(keyPopulation[0])).and("response").in(userType.toString()));
		} else {
			return Criteria.where("registrationInfoList.registrationInfo.dependentQuestionsList").elemMatch(Criteria
					.where("questionId").is(Long.parseLong(keyPopulation[0])).and("response").in(userType.toString()));
		}
	}

	private void applyLocationFilters(GetPDFDataByCommunityIdRequest request, Query query) {
		if (request.getLocationFilters() != null) {
			if (request.getLocationFilters().getDistrict() != null
					&& !request.getLocationFilters().getDistrict().isEmpty()) {
				query.addCriteria(
						Criteria.where("locationDetails.district").in(request.getLocationFilters().getDistrict()));
			} else if (request.getLocationFilters().getProvince() != null
					&& !request.getLocationFilters().getProvince().isEmpty()) {
				query.addCriteria(
						Criteria.where("locationDetails.province").in(request.getLocationFilters().getProvince()));
			} else if (request.getLocationFilters().getCountry() != null
					&& !request.getLocationFilters().getCountry().isEmpty()) {
				query.addCriteria(
						Criteria.where("locationDetails.country").in(request.getLocationFilters().getCountry()));
			}
		}
	}

	private void applyDateFilters(GetPDFDataByCommunityIdRequest request, Query query) {
		if (request.getDateFilter() != null && request.getDateFilter().getFrom() != null
				&& request.getDateFilter().getTo() != null) {
			query.addCriteria(Criteria.where("createdDate").gte(request.getDateFilter().getFrom())
					.lte(request.getDateFilter().getTo()));
		}
	}
	
	
	public Query getTPTDataOverAllandMonthWise(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
			Map<String, String> registrationQuestionNameId, Map<String, List<String>> questionIdWithSelectedOption,
			Set<Long> activeUserIds, String[] arrOfIndicatorQuestion,boolean checkSelectedOption) {
		Query query;
		List<String> selectedOption = questionIdWithSelectedOption.get(arrOfIndicatorQuestion[0]);
		
		query = new Query(Criteria.where("communityId").is(getPDFDataByCommunityIdRequest.getCommunityId()))
				.addCriteria(Criteria.where("userId").in(activeUserIds));
		if(checkSelectedOption)
		{
		if("true".equalsIgnoreCase(arrOfIndicatorQuestion[1]))
		{
				query.addCriteria(Criteria.where("registrationInfoList.registrationInfo")
						.elemMatch(Criteria.where("questionId").is(Long.parseLong(arrOfIndicatorQuestion[0])).and("response").in(selectedOption)));
		}else
		{
			query.addCriteria(
					Criteria.where("registrationInfoList.registrationInfo.dependentQuestionsList")
					.elemMatch(Criteria.where("questionId").is(Long.parseLong(arrOfIndicatorQuestion[0])).and("response").in(selectedOption)));
		}
	}
		else
		{

			if("true".equalsIgnoreCase(arrOfIndicatorQuestion[1]))
			{
					query.addCriteria(Criteria.where("registrationInfoList.registrationInfo.questionId").is(Long.parseLong(arrOfIndicatorQuestion[0])));
			}else
			{
				query.addCriteria(
						Criteria.where("registrationInfoList.registrationInfo.dependentQuestionsList.questionId").is(Long.parseLong(arrOfIndicatorQuestion[0])));
			}
		
		}
		return query;
	}

	public Set<Long> getActiveUserIds(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,Set<Long> activeUserIds) {
		Query query;
		query = new Query(Criteria.where("communityId").is(getPDFDataByCommunityIdRequest.getCommunityId()))
				.addCriteria(Criteria.where("isActive").is(true));
		if(null != getPDFDataByCommunityIdRequest.getLocationFilters())
		{
		if(null != getPDFDataByCommunityIdRequest.getLocationFilters().getDistrict() && !getPDFDataByCommunityIdRequest.getLocationFilters().getDistrict().isEmpty())
		{
			query.addCriteria(Criteria.where("locationDetails.district").in(getPDFDataByCommunityIdRequest.getLocationFilters().getDistrict()));
		}
		else if(null != getPDFDataByCommunityIdRequest.getLocationFilters().getProvince() && !getPDFDataByCommunityIdRequest.getLocationFilters().getProvince().isEmpty())
		{
			query.addCriteria(Criteria.where("locationDetails.province").in(getPDFDataByCommunityIdRequest.getLocationFilters().getProvince()));
		}
		else if(null != getPDFDataByCommunityIdRequest.getLocationFilters().getCountry() && !getPDFDataByCommunityIdRequest.getLocationFilters().getCountry().isEmpty())
		{
			query.addCriteria(Criteria.where("locationDetails.country").in(getPDFDataByCommunityIdRequest.getLocationFilters().getCountry()));
		}
		}
		if(null != getPDFDataByCommunityIdRequest.getDateFilter()
				&& null != getPDFDataByCommunityIdRequest.getDateFilter().getFrom() 
				&& null != getPDFDataByCommunityIdRequest.getDateFilter().getTo())
		{
			query.addCriteria(Criteria.where("createdDate").gte(getPDFDataByCommunityIdRequest.getDateFilter().getFrom()).lte(getPDFDataByCommunityIdRequest.getDateFilter().getTo()));
			
		}
		List<User> activeUserWithFilters = mongoTemplate.find(query, User.class);
		
		
		for(User user:activeUserWithFilters)
		{
			activeUserIds.add(user.getId());
		}
		return activeUserIds;
	}
	 
	
	@Override
	// @Cacheable("cleargetDistrictWiseIndicator")
	public Map<String, List<Map<String, Long>>> getDistrictWiseIndicator(
			GetDistrictWiseIndicatorRequest getDistrictWiseIndicatorRequest) {
		String redisKey = "";
		try {
			Set<Long> existingFilteredUser = new HashSet<>();
			logger.info("CommunityServiceImpl - Inside getDistrictWiseIndicatorService method");
			if (!StringUtils.isEmpty(getDistrictWiseIndicatorRequest.getCommunityId())) {
				Community community = communityRepository.findByIsactiveTrueAndId(getDistrictWiseIndicatorRequest.getCommunityId());
				if (Objects.nonNull(community)) {
					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
					String jsonString = objectMapper.writeValueAsString(getDistrictWiseIndicatorRequest).concat(serverName);

					if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
						logger.info("CommunityServiceImpl - Get data from redis for getDistrictWiseIndicator()");
						redisKey = RedisKeyUtils.INDICATORS_DISTRICT_WISE_KEY + jsonString;

						// Get the data from Redis
						Map<String, List<Map<String, Long>>> responseMap = redisKeyUtils.getDataFromRedis(redisKey, Map.class);
						if (!MapUtils.isEmpty(responseMap)) {
							return responseMap;
						}
					}

					// Get the Data from CommunityCacheData
					if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, "cleargetDistrictWiseIndicator") && !Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
						logger.error("Fetching Cache data from database cleargetDistrictWiseIndicator");
						CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(jsonString, "cleargetDistrictWiseIndicator");
						return communityCacheData.getDistrictMap();
					} else {
						applyGlobalFilters(getDistrictWiseIndicatorRequest, existingFilteredUser);

						Query query = new Query();
						Set<Long> userIds = getUserIds(getDistrictWiseIndicatorRequest, existingFilteredUser, query);

						query = new Query(Criteria.where("communityId").is(getDistrictWiseIndicatorRequest.getCommunityId()));
						IndicatorQuestionLinking indicatorQuestionLinking = mongoTemplate.findOne(query, IndicatorQuestionLinking.class);

						GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = createIndicatorCountRequest(getDistrictWiseIndicatorRequest);
						Map<String, List<Map<String, Long>>> districtMap = processIndicators(indicatorQuestionLinking, getIndicatorCountQuestionWiseRequest, userIds,getDistrictWiseIndicatorRequest);

						cacheResponse(community, jsonString, districtMap);
						return districtMap;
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

	private void applyGlobalFilters(GetDistrictWiseIndicatorRequest getDistrictWiseIndicatorRequest, Set<Long> existingFilteredUser) {
		if (getDistrictWiseIndicatorRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getDistrictWiseIndicatorRequest.getCommunityId(), getDistrictWiseIndicatorRequest.getRoleId()) && getDistrictWiseIndicatorRequest.getIsDefaultFilters()) {
			GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getDistrictWiseIndicatorRequest.getRoleId(), getDistrictWiseIndicatorRequest.getCommunityId());
			FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
			JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
			if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
				filterCriteriaBasedOnLocations = setLocationBasedData(geoLocationFilterData, getDistrictWiseIndicatorRequest.getCommunityId());
				getDistrictWiseIndicatorRequest.setLocationFilters(filterCriteriaBasedOnLocations != null ? filterCriteriaBasedOnLocations : null);
			}
			if (globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getDateFilter())) {
				getDistrictWiseIndicatorRequest.setDateFilter(globalFilters.getDateFilter());
			}
			if (globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
				getDistrictWiseIndicatorRequest.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
			}
		} else if (getDistrictWiseIndicatorRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getDistrictWiseIndicatorRequest.getCommunityId(), getDistrictWiseIndicatorRequest.getRoleId()) && !getDistrictWiseIndicatorRequest.getIsDefaultFilters()) {
			GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getDistrictWiseIndicatorRequest.getRoleId(), getDistrictWiseIndicatorRequest.getCommunityId());
			if (!Objects.nonNull(getDistrictWiseIndicatorRequest.getLocationFilters())) {
				FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
				JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
				if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
					filterCriteriaBasedOnLocations = setLocationBasedData(geoLocationFilterData, getDistrictWiseIndicatorRequest.getCommunityId());
					getDistrictWiseIndicatorRequest.setLocationFilters(filterCriteriaBasedOnLocations != null ? filterCriteriaBasedOnLocations : null);
				}
			}
			if (!Objects.nonNull(getDistrictWiseIndicatorRequest.getDateFilter()) && globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getDateFilter())) {
				getDistrictWiseIndicatorRequest.setDateFilter(globalFilters.getDateFilter());
			}
			if (globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
				Query query = new Query();
				if (nullCheckUserRegQuestions(globalFilters.getUserRegistrationFilterData())) {
					createCriteria(globalFilters.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
					query.addCriteria(Criteria.where("communityId").is(getDistrictWiseIndicatorRequest.getCommunityId()));
					query.fields().include("userId");
					existingFilteredUser.addAll(mongoTemplate.find(query, UserAggregatedData.class).stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet()));
				}
			}
		}
	}

	private Set<Long> getUserIds(GetDistrictWiseIndicatorRequest getDistrictWiseIndicatorRequest, Set<Long> existingFilteredUser, Query query) {
		Set<Long> userIds = new HashSet<>();
		if (nullCheckUserRegQuestions(getDistrictWiseIndicatorRequest.getUserRegistrationFilterData())) {
			createCriteria(getDistrictWiseIndicatorRequest.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
			query.addCriteria(Criteria.where("communityId").is(getDistrictWiseIndicatorRequest.getCommunityId()));
			if (existingFilteredUser != null && !existingFilteredUser.isEmpty()) {
				query.addCriteria(Criteria.where("userId").in(existingFilteredUser));
			}
			query.fields().include("userId");
			userIds.addAll(mongoTemplate.find(query, UserAggregatedData.class).stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet()));
		}
		if (userIds.isEmpty()) {
			userIds = existingFilteredUser;
		}
		return userIds;
	}

	private GetIndicatorCountQuestionWiseRequest createIndicatorCountRequest(GetDistrictWiseIndicatorRequest getDistrictWiseIndicatorRequest) {
		GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
		getIndicatorCountQuestionWiseRequest.setCommunityId(getDistrictWiseIndicatorRequest.getCommunityId());
		getIndicatorCountQuestionWiseRequest.setDateFilter(getDistrictWiseIndicatorRequest.getDateFilter());
		getIndicatorCountQuestionWiseRequest.setLocationFilters(getDistrictWiseIndicatorRequest.getLocationFilters());
		getIndicatorCountQuestionWiseRequest.setAssistedModelFlag(getDistrictWiseIndicatorRequest.getAssistedModelFlag());
		getIndicatorCountQuestionWiseRequest.setIsIndexUser(getDistrictWiseIndicatorRequest.getIsIndexUser());
		getIndicatorCountQuestionWiseRequest.setProjectIds(getDistrictWiseIndicatorRequest.getProjectIds());
		return getIndicatorCountQuestionWiseRequest;
	}

	private Map<String, List<Map<String, Long>>> processIndicators(IndicatorQuestionLinking indicatorQuestionLinking, GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest, Set<Long> userIds, GetDistrictWiseIndicatorRequest getDistrictWiseIndicatorRequest) {
		Map<String, List<Map<String, Long>>> districtMap = new HashMap<>();
		List<Map<String, Long>> indicatorMapList = new ArrayList<>();
		try {
			for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
				Query query = new Query();
				query.fields().include("userId").include("locationDetails").include("userRegLocationDetails");
				getIndicatorCountQuestionWiseRequest.setNearmeFilters(getDistrictWiseIndicatorRequest.getNearmeFilters());
				if (getDistrictWiseIndicatorRequest.getDataSourceFilter() != null && getDistrictWiseIndicatorRequest.getDataSourceFilter().getService() != null && !getDistrictWiseIndicatorRequest.getDataSourceFilter().getService().isEmpty())
					getIndicatorCountQuestionWiseRequest.setDataSourceFilter(getDistrictWiseIndicatorRequest.getDataSourceFilter());
				if (getDistrictWiseIndicatorRequest.getServiceIds() != null && !getDistrictWiseIndicatorRequest.getServiceIds().isEmpty())
					getIndicatorCountQuestionWiseRequest.setServiceIds(getDistrictWiseIndicatorRequest.getServiceIds());

				if (getDistrictWiseIndicatorRequest.getAssistedModelFlag() != null) {
					if (getDistrictWiseIndicatorRequest.getAssistedModelFlag()) {
						query.addCriteria(Criteria.where("healthWorkerId").ne(null));
					} else {
						query.addCriteria(Criteria.where("healthWorkerId").is(null));
					}
				}

				if (getDistrictWiseIndicatorRequest.getIsIndexUser() != null) {
					if (getDistrictWiseIndicatorRequest.getIsIndexUser()) {
						query.addCriteria(Criteria.where("isIndexUser").is(true));
					} else {
						query.addCriteria(Criteria.where("isIndexUser").is(false));
					}
				}

				query = guerywithFiltersforCase(getIndicatorCountQuestionWiseRequest, userIds, query);
				List<CaseSetForService> cases = getCaseListByIndicators(getIndicatorCountQuestionWiseRequest, indicatorMap, query);

				Map<String, Long> innerMap = new HashMap<>();
				Map<String, Boolean> check = new HashMap<>();

				indicatorMapList = new LinkedList<>();
				for (CaseSetForService CheckCase : cases) {
					if (CheckCase.getUserRegLocationDetails() != null && Objects.nonNull(CheckCase.getUserRegLocationDetails())
							&& Objects.nonNull(CheckCase.getUserRegLocationDetails().getDistrict()) && !"".equalsIgnoreCase(CheckCase.getUserRegLocationDetails().getDistrict())) {

						if (CheckCase.getLocationDetails() != null) {
							CheckCase.getLocationDetails().setDistrict(CheckCase.getUserRegLocationDetails().getDistrict());
						} else {
							LocationDetails locationDetails = new LocationDetails();
							locationDetails.setDistrict(CheckCase.getUserRegLocationDetails().getDistrict());
							CheckCase.setLocationDetails(locationDetails);
						}
					}
					boolean condition1 = CheckCase.getLocationDetails() != null && Objects.nonNull(CheckCase.getLocationDetails())
							&& Objects.nonNull(CheckCase.getLocationDetails().getDistrict()) && !"".equalsIgnoreCase(CheckCase.getLocationDetails().getDistrict()) && !check.containsKey(CheckCase.getUserId() + CheckCase.getLocationDetails().getDistrict());
					if (condition1) {
						updateDistrictMap(districtMap, indicatorMapList, CheckCase, indicatorMap);
						if (CheckCase.getUserId() != null) {
							check.put(CheckCase.getUserId().toString() + CheckCase.getLocationDetails().getDistrict(), true);
						}
					}
				}
			}
			updateDistrictMapWithIndicators(indicatorQuestionLinking, districtMap);
		} catch (NullPointerException e) {
			logger.error("IndicatorQuestionLinking is null: " , e.getMessage());
		}
		return districtMap;
	}

	private void updateDistrictMap(Map<String, List<Map<String, Long>>> districtMap, List<Map<String, Long>> indicatorMapList, CaseSetForService CheckCase, IndicatorQuestionMapping indicatorMap) {
		Map<String, Long> innerMap;
		if (districtMap.containsKey(CheckCase.getLocationDetails().getDistrict())) {
			indicatorMapList = districtMap.get(CheckCase.getLocationDetails().getDistrict());
			for (Map<String, Long> innerindicatorMap : indicatorMapList) {
				if (innerindicatorMap.containsKey(indicatorMap.getIndicatorName())) {
					innerindicatorMap.put(indicatorMap.getIndicatorName(), innerindicatorMap.get(indicatorMap.getIndicatorName()) + 1);
					districtMap.put(CheckCase.getLocationDetails().getDistrict(), indicatorMapList);
					break;
				} else {
					innerindicatorMap.put(indicatorMap.getIndicatorName(), (long) 1);
					districtMap.put(CheckCase.getLocationDetails().getDistrict(), indicatorMapList);
					break;
				}
			}
		} else {
			innerMap = new HashMap<>();
			innerMap.put(indicatorMap.getIndicatorName(), (long) 1);
			indicatorMapList = new LinkedList<>();
			indicatorMapList.add(innerMap);
			districtMap.put(CheckCase.getLocationDetails().getDistrict(), indicatorMapList);
		}
	}

	private void updateDistrictMapWithIndicators(IndicatorQuestionLinking indicatorQuestionLinking, Map<String, List<Map<String, Long>>> districtMap) {
		for (IndicatorQuestionMapping indicators : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
			for (String districts : districtMap.keySet()) {
				Map<String, Long> newMap = new HashMap<>();
				newMap = districtMap.get(districts).get(0);
				if (!newMap.containsKey(indicators.getIndicatorName())) {
					Map<String, Long> innerMap = new HashMap<>();
					innerMap.put(indicators.getIndicatorName(), (long) 0);
					List<Map<String, Long>> indicatorMapList = new LinkedList<>();
					indicatorMapList.add(sortByCount(districtMap.get(districts).get(0)));
					indicatorMapList.get(0).putAll(innerMap);
					districtMap.put(districts, indicatorMapList);
				}
			}
		}
	}

	private void cacheResponse(Community community, String jsonString, Map<String, List<Map<String, Long>>> districtMap) throws JsonProcessingException  {
		if (community.getFromCache()) {
			if (!MapUtils.isEmpty(districtMap) && Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())) {
				String data = redisKeyUtils.objectToString(districtMap);
				redisKeyUtils.save(RedisKeyUtils.INDICATORS_DISTRICT_WISE_KEY + jsonString, data);
				logger.info("CommunityServiceImpl - Save data to redis for getDistrictWiseIndicator()");
			} else {
				asyncServiceImpl.saveDataInCommunityCachingDistrictData(jsonString, districtMap, "cleargetDistrictWiseIndicator");
			}
		}
	} 	
	
	@Override
	public List<GetGlobalFiltersForCommunityResponse> getGlobalFiltersForAllLanguages(
			GetGlobalFiltersForAllLanguagesRequest getGlobalFiltersForAllLanguagesRequest, UserDTO userDTO) {

		logger.info("CommunityServiceImpl - Inside getGlobalFiltersForAllLanguages method");

		try {

			if (getGlobalFiltersForAllLanguagesRequest.getCommunityId() != null) {

				List<GetGlobalFiltersForCommunityResponse> response = new ArrayList<>();

				GetGlobalFiltersForCommunityRequest request = new GetGlobalFiltersForCommunityRequest();

				request.setCommunityId(getGlobalFiltersForAllLanguagesRequest.getCommunityId());

				for (long langId : getGlobalFiltersForAllLanguagesRequest.getLanguageIds()) {
					try {
						request.setLanguageId(langId);
						GetGlobalFiltersForCommunityResponse currentFilters = getGlobalFiltersForCommunity(request,
								null);

						response.add(currentFilters);
					} catch (Exception e) {
						logger.error(e);
					}

				}

				return response;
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
	
//		@Override
//		public GetFacilityWiseCounterResponse getFaciltyWiseCounter(GetFacilityWiseCounterRequest getFacilityWiseCounterRequest) {
//			try {
//				Set<Long> existingFilteredUser = new HashSet<>();
//
//				if (getFacilityWiseCounterRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getFacilityWiseCounterRequest.getCommunityId(), getFacilityWiseCounterRequest.getRoleId()) && getFacilityWiseCounterRequest.getIsDefaultFilters()) {
//					applyGlobalFilters(getFacilityWiseCounterRequest, existingFilteredUser);
//				} else if (getFacilityWiseCounterRequest.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getFacilityWiseCounterRequest.getCommunityId(), getFacilityWiseCounterRequest.getRoleId()) && !getFacilityWiseCounterRequest.getIsDefaultFilters()) {
//					applyNonDefaultGlobalFilters(getFacilityWiseCounterRequest, existingFilteredUser);
//				}
//
//				Set<Long> userIds = getUserIds(getFacilityWiseCounterRequest, existingFilteredUser);
//
//				String facilityName = null;
//				Query query = new Query(Criteria.where("communityId").is(getFacilityWiseCounterRequest.getCommunityId()));
//				IndicatorQuestionLinking indicatorQuestionLinking = mongoTemplate.findOne(query, IndicatorQuestionLinking.class);
//
//				GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = createIndicatorCountQuestionWiseRequest(getFacilityWiseCounterRequest);
//
//				GetFacilityWiseCounterResponse getFacilityWiseCounterResponse = new GetFacilityWiseCounterResponse();
//				Map<String, List<Map<String, Long>>> facilityMap = new HashMap<>();
//				List<Map<String, Long>> indicatorMapList = new ArrayList<>();
//
//				if (indicatorQuestionLinking != null && indicatorQuestionLinking.getIndicatorQuestionMapping() != null) {
//					for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
//						query = new Query(Criteria.where("nearmeCaseIdDetails").ne(null));
//						query.fields().include("userId").include("locationDetails").include("nearmeCaseIdDetails");
//						getIndicatorCountQuestionWiseRequest.setNearmeFilters(getFacilityWiseCounterRequest.getNearmeFilters());
//						if (getFacilityWiseCounterRequest.getDataSourceFilter() != null && getFacilityWiseCounterRequest.getDataSourceFilter().getService() != null && !getFacilityWiseCounterRequest.getDataSourceFilter().getService().isEmpty())
//							getIndicatorCountQuestionWiseRequest.setDataSourceFilter(getFacilityWiseCounterRequest.getDataSourceFilter());
//						if (getFacilityWiseCounterRequest.getServiceIds() != null && !getFacilityWiseCounterRequest.getServiceIds().isEmpty())
//							getIndicatorCountQuestionWiseRequest.setServiceIds(getFacilityWiseCounterRequest.getServiceIds());
//
//						query = guerywithFiltersforCase(getIndicatorCountQuestionWiseRequest, userIds, query);
//						List<CaseSetForService> cases = getCaseListByIndicators(getIndicatorCountQuestionWiseRequest, indicatorMap, query);
//
//						Map<String, Long> innerMap = new HashMap<>();
//						Map<String, Boolean> check = new HashMap<>();
//
//						indicatorMapList = new LinkedList<>();
//						for (CaseSetForService CheckCase : cases) {
//							if (isValidCase(CheckCase, check)) {
//								Nearme nearmeList = nearmeRepository.findById(CheckCase.getNearmeCaseIdDetails().getId());
//								if (nearmeList == null) {
//									continue;
//								}
//								facilityName = nearmeList.getName();
//								updateFacilityMap(facilityMap, indicatorMapList, indicatorMap, facilityName);
//								check.put(CheckCase.getUserId().toString() + CheckCase.getNearmeCaseIdDetails().getId(), true);
//							}
//						}
//					}
//				}
//				updateFacilityMapWithIndicators(indicatorQuestionLinking, facilityMap);
//				getFacilityWiseCounterResponse.setGetFacilityWiseCounterResponse(facilityMap);
//				GetFacilityWiseCounterResponse getFacilityWiseCounterRes = new GetFacilityWiseCounterResponse();
//				getFacilityWiseCounterRes.setGetFacilityWiseCounterResponseData(getFacilityWiseCounterResponse);
//				return getFacilityWiseCounterRes;
//			} catch (Exception e) {
//				e.printStackTrace();
//				return null;
//			}
//		}
	
	@Override
	public GetFacilityWiseCounterResponse getFaciltyWiseCounter(GetFacilityWiseCounterRequest getFacilityWiseCounterRequest) {
	    try {
	        Set<Long> existingFilteredUser = new HashSet<>();

	        if (getFacilityWiseCounterRequest.getRoleId() != null &&
	            roleSpecificContentRepository.existsByCommunityIdAndRoleId(
	                getFacilityWiseCounterRequest.getCommunityId(),
	                getFacilityWiseCounterRequest.getRoleId()) &&
	            getFacilityWiseCounterRequest.getIsDefaultFilters()) {
	            applyGlobalFilters(getFacilityWiseCounterRequest, existingFilteredUser);
	        } else if (getFacilityWiseCounterRequest.getRoleId() != null &&
	            roleSpecificContentRepository.existsByCommunityIdAndRoleId(
	                getFacilityWiseCounterRequest.getCommunityId(),
	                getFacilityWiseCounterRequest.getRoleId()) &&
	            !getFacilityWiseCounterRequest.getIsDefaultFilters()) {
	            applyNonDefaultGlobalFilters(getFacilityWiseCounterRequest, existingFilteredUser);
	        }

	        Set<Long> userIds = getUserIds(getFacilityWiseCounterRequest, existingFilteredUser);

	        // Fresh query — not reused below
	        Query indicatorQuery = new Query(Criteria.where("communityId")
	            .is(getFacilityWiseCounterRequest.getCommunityId()));
	        IndicatorQuestionLinking indicatorQuestionLinking = mongoTemplate.findOne(
	            indicatorQuery, IndicatorQuestionLinking.class);

	        GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest =
	            createIndicatorCountQuestionWiseRequest(getFacilityWiseCounterRequest);

	        GetFacilityWiseCounterResponse getFacilityWiseCounterResponse = new GetFacilityWiseCounterResponse();
	        Map<String, List<Map<String, Long>>> facilityMap = new HashMap<>();
	        List<Map<String, Long>> indicatorMapList = new ArrayList<>();

	        if (indicatorQuestionLinking != null &&
	            indicatorQuestionLinking.getIndicatorQuestionMapping() != null) {

	            for (IndicatorQuestionMapping indicatorMap :
	                indicatorQuestionLinking.getIndicatorQuestionMapping()) {

	                // ✅ Fresh query for each indicator
	                Query caseQuery = new Query(Criteria.where("nearmeCaseIdDetails").ne(null));
	                caseQuery.fields().include("userId")
	                                  .include("locationDetails")
	                                  .include("nearmeCaseIdDetails");

	                getIndicatorCountQuestionWiseRequest.setNearmeFilters(
	                    getFacilityWiseCounterRequest.getNearmeFilters());

	                if (getFacilityWiseCounterRequest.getDataSourceFilter() != null &&
	                    getFacilityWiseCounterRequest.getDataSourceFilter().getService() != null &&
	                    !getFacilityWiseCounterRequest.getDataSourceFilter().getService().isEmpty()) {
	                    getIndicatorCountQuestionWiseRequest.setDataSourceFilter(
	                        getFacilityWiseCounterRequest.getDataSourceFilter());
	                }

	                if (getFacilityWiseCounterRequest.getServiceIds() != null &&
	                    !getFacilityWiseCounterRequest.getServiceIds().isEmpty()) {
	                    getIndicatorCountQuestionWiseRequest.setServiceIds(
	                        getFacilityWiseCounterRequest.getServiceIds());
	                }

	                caseQuery = guerywithFiltersforCase(
	                    getIndicatorCountQuestionWiseRequest, userIds, caseQuery);
	                List<CaseSetForService> cases = getCaseListByIndicators(
	                    getIndicatorCountQuestionWiseRequest, indicatorMap, caseQuery);

	                //  Collect all nearme IDs BEFORE the loop
	                Set<Long> nearmeIds = cases.stream()
	                    .filter(c -> c.getNearmeCaseIdDetails() != null)
	                    .map(c -> c.getNearmeCaseIdDetails().getId())
	                    .collect(Collectors.toSet());

	                //  One DB call with projection  fetching names
	                Map<Long, String> nearmeIdToNameMap = new HashMap<>();
	                if (!nearmeIds.isEmpty()) {
	                    Query nearmeQuery = new Query(Criteria.where("_id").in(nearmeIds));
	                    nearmeQuery.fields().include("name");
	                    List<Nearme> nearmeList = mongoTemplate.find(nearmeQuery, Nearme.class);
	                    for (Nearme n : nearmeList) {
	                        nearmeIdToNameMap.put(n.getId(), n.getName());
	                    }
	                }

	                Map<String, Boolean> check = new HashMap<>();
	                indicatorMapList = new LinkedList<>();

	                //  Zero DB calls inside this loop now
	                for (CaseSetForService CheckCase : cases) {
	                    if (isValidCase(CheckCase, check)) {
	                        Long nearmeId = CheckCase.getNearmeCaseIdDetails().getId();
	                        String name = nearmeIdToNameMap.get(nearmeId);
	                        if (name == null) continue;

	                        updateFacilityMap(facilityMap, indicatorMapList, indicatorMap, name);
	                        check.put(CheckCase.getUserId().toString() + nearmeId, true);
	                    }
	                }
	            }
	        }

	        updateFacilityMapWithIndicators(indicatorQuestionLinking, facilityMap);
	        getFacilityWiseCounterResponse.setGetFacilityWiseCounterResponse(facilityMap);
	        GetFacilityWiseCounterResponse getFacilityWiseCounterRes = new GetFacilityWiseCounterResponse();
	        getFacilityWiseCounterRes.setGetFacilityWiseCounterResponseData(getFacilityWiseCounterResponse);
	        return getFacilityWiseCounterRes;

	    } catch (Exception e) {
	        e.printStackTrace();
	        return null;
	    }
	}
	

		private void applyGlobalFilters(GetFacilityWiseCounterRequest getFacilityWiseCounterRequest, Set<Long> existingFilteredUser) {
			GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getFacilityWiseCounterRequest.getRoleId(), getFacilityWiseCounterRequest.getCommunityId());
			FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
			JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
			if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
				filterCriteriaBasedOnLocations = setLocationBasedData(geoLocationFilterData, getFacilityWiseCounterRequest.getCommunityId());
				getFacilityWiseCounterRequest.setLocationFilters(filterCriteriaBasedOnLocations != null ? filterCriteriaBasedOnLocations : null);
			}
			if (globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getDateFilter())) {
				getFacilityWiseCounterRequest.setDateFilter(globalFilters.getDateFilter());
			}
			if (globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
				getFacilityWiseCounterRequest.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
			}
		}

		private void applyNonDefaultGlobalFilters(GetFacilityWiseCounterRequest getFacilityWiseCounterRequest, Set<Long> existingFilteredUser) {
			GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getFacilityWiseCounterRequest.getRoleId(), getFacilityWiseCounterRequest.getCommunityId());
			if (!Objects.nonNull(getFacilityWiseCounterRequest.getLocationFilters())) {
				FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
				JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
				if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
					filterCriteriaBasedOnLocations = setLocationBasedData(geoLocationFilterData, getFacilityWiseCounterRequest.getCommunityId());
					getFacilityWiseCounterRequest.setLocationFilters(filterCriteriaBasedOnLocations != null ? filterCriteriaBasedOnLocations : null);
				}
			}
			if (!Objects.nonNull(getFacilityWiseCounterRequest.getDateFilter()) && globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getDateFilter())) {
				getFacilityWiseCounterRequest.setDateFilter(globalFilters.getDateFilter());
			}
			if (globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
				Query query = new Query();
				if (nullCheckUserRegQuestions(globalFilters.getUserRegistrationFilterData())) {
					createCriteria(globalFilters.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
					query.addCriteria(Criteria.where("communityId").is(getFacilityWiseCounterRequest.getCommunityId()));
					query.fields().include("userId");
					existingFilteredUser.addAll(mongoTemplate.find(query, UserAggregatedData.class).stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet()));
				}
			}
		}

		private Set<Long> getUserIds(GetFacilityWiseCounterRequest getFacilityWiseCounterRequest, Set<Long> existingFilteredUser) {
			Set<Long> userIds = new HashSet<>();
			Query query = new Query();
			if (nullCheckUserRegQuestions(getFacilityWiseCounterRequest.getUserRegistrationFilterData())) {
				createCriteria(getFacilityWiseCounterRequest.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
				query.addCriteria(Criteria.where("communityId").is(getFacilityWiseCounterRequest.getCommunityId()));
				if (existingFilteredUser != null && !existingFilteredUser.isEmpty()) {
					query.addCriteria(Criteria.where("userId").in(existingFilteredUser));
				}
				query.fields().include("userId");
				userIds.addAll(mongoTemplate.find(query, UserAggregatedData.class).stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet()));
			}
			if (userIds.isEmpty()) {
				userIds = existingFilteredUser;
			}
			return userIds;
		}

		private GetIndicatorCountQuestionWiseRequest createIndicatorCountQuestionWiseRequest(GetFacilityWiseCounterRequest getFacilityWiseCounterRequest) {
			GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
			getIndicatorCountQuestionWiseRequest.setCommunityId(getFacilityWiseCounterRequest.getCommunityId());
			getIndicatorCountQuestionWiseRequest.setDateFilter(getFacilityWiseCounterRequest.getDateFilter());
			getIndicatorCountQuestionWiseRequest.setLocationFilters(getFacilityWiseCounterRequest.getLocationFilters());
			getIndicatorCountQuestionWiseRequest.setAssistedModelFlag(getFacilityWiseCounterRequest.getAssistedModelFlag());
			getIndicatorCountQuestionWiseRequest.setIsIndexUser(getFacilityWiseCounterRequest.getIsIndexUser());
			getIndicatorCountQuestionWiseRequest.setProjectIds(getFacilityWiseCounterRequest.getProjectIds());
			return getIndicatorCountQuestionWiseRequest;
		}

		private boolean isValidCase(CaseSetForService CheckCase, Map<String, Boolean> check) {
			return Objects.nonNull(CheckCase.getNearmeCaseIdDetails()) && Objects.nonNull(CheckCase.getNearmeCaseIdDetails().getId()) && CheckCase.getUserId() != null && !check.containsKey(CheckCase.getUserId().toString() + CheckCase.getNearmeCaseIdDetails().getId());
		}

		private void updateFacilityMap(Map<String, List<Map<String, Long>>> facilityMap, List<Map<String, Long>> indicatorMapList, IndicatorQuestionMapping indicatorMap, String facilityName) {
			if (facilityMap.containsKey(facilityName)) {
				indicatorMapList = facilityMap.get(facilityName);
				for (Map<String, Long> innerindicatorMap : indicatorMapList) {
					if (innerindicatorMap.containsKey(indicatorMap.getIndicatorName())) {
						innerindicatorMap.put(indicatorMap.getIndicatorName(), innerindicatorMap.get(indicatorMap.getIndicatorName()) + 1);
						facilityMap.put(facilityName, indicatorMapList);
						break;
					} else {
						innerindicatorMap.put(indicatorMap.getIndicatorName(), (long) 1);
						facilityMap.put(facilityName, indicatorMapList);
						break;
					}
				}
			} else {
				Map<String, Long> innerMap = new HashMap<>();
				innerMap.put(indicatorMap.getIndicatorName(), (long) 1);
				indicatorMapList = new LinkedList<>();
				indicatorMapList.add(innerMap);
				facilityMap.put(facilityName, indicatorMapList);
			}
		}

		private void updateFacilityMapWithIndicators(IndicatorQuestionLinking indicatorQuestionLinking, Map<String, List<Map<String, Long>>> facilityMap) {
			if (indicatorQuestionLinking != null && indicatorQuestionLinking.getIndicatorQuestionMapping() != null) {
				for (IndicatorQuestionMapping indicators : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
					for (String facilities : facilityMap.keySet()) {
						Map<String, Long> newMap = new HashMap<>();
						newMap = facilityMap.get(facilities).get(0);
						if (!newMap.containsKey(indicators.getIndicatorName())) {
							Map<String, Long> innerMap = new HashMap<>();
							innerMap.put(indicators.getIndicatorName(), (long) 0);
							List<Map<String, Long>> indicatorMapList = new LinkedList<>();
							indicatorMapList.add(sortByCount(facilityMap.get(facilities).get(0)));
							indicatorMapList.get(0).putAll(innerMap);
							facilityMap.put(facilities, indicatorMapList);
						}
					}
				}
			}
		}
		
		
		// Add these as class-level fields
		private final Map<Long, String> masterIndicatorIdName = new ConcurrentHashMap<>();
		private final Map<Long, Boolean> masterCheckActiveIndicator = new ConcurrentHashMap<>();

		// Add this method in the same class — loads master indicators once at startup
		@PostConstruct
		private void loadMasterIndicators() {
		    List<MasterIndicatorMapping> masterIndicators = mongoTemplate.findAll(MasterIndicatorMapping.class);
		    for (MasterIndicatorMapping masterIndicator : masterIndicators) {
		        masterIndicatorIdName.put(masterIndicator.getId(), masterIndicator.getIndicatorLabel());
		        masterCheckActiveIndicator.put(masterIndicator.getId(), masterIndicator.getIsActive());
		    }
		    logger.info("Loaded {} master indicators at startup", masterIndicators.size());
		}

		// Also inject ObjectMapper instead of creating it every request
		@Autowired
		private ObjectMapper objectMapper;
		
		@Override
		public GetPDFDataByCommunityIdResponse getSocialIndicator(
		        GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest) {
		    String redisKey = "";
		    try {
		        Set<Long> existingFilteredUser = new HashSet<>();

		        if (!StringUtils.isEmpty(getPDFDataByCommunityIdRequest.getCommunityId())) {
		            Community community = communityRepository
		                    .findByIsactiveTrueAndId(getPDFDataByCommunityIdRequest.getCommunityId());
		            if (Objects.nonNull(community)) {

		                logger.info("getSocialIndicator - STEP 1: community found {}", community.getId());

		                String jsonString = objectMapper.writeValueAsString(getPDFDataByCommunityIdRequest)
		                        .concat(serverName);

		                GetPDFDataByCommunityIdResponse cachedResponse = communityServiceHelper.fetchFromCache(community,
		                        jsonString);
		                if (cachedResponse != null) {
		                    logger.info("getSocialIndicator - STEP 2: cache hit, returning early");
		                    return cachedResponse;
		                }

		                logger.info("getSocialIndicator - STEP 2: cache miss, proceeding");

		                boolean hasRoleSpecificContent = getPDFDataByCommunityIdRequest.getRoleId() != null
		                        && roleSpecificContentRepository.existsByCommunityIdAndRoleId(
		                                getPDFDataByCommunityIdRequest.getCommunityId(),
		                                getPDFDataByCommunityIdRequest.getRoleId());

		                logger.info("getSocialIndicator - STEP 3: role check done, hasRoleSpecificContent={}", hasRoleSpecificContent);

		                if (hasRoleSpecificContent && getPDFDataByCommunityIdRequest.getIsDefaultFilters()) {
		                    GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(
		                            getPDFDataByCommunityIdRequest.getRoleId(),
		                            getPDFDataByCommunityIdRequest.getCommunityId());
		                    applyFiltersBasedOnRole(getPDFDataByCommunityIdRequest, globalFilters, true, existingFilteredUser);
		                } else if (hasRoleSpecificContent && !getPDFDataByCommunityIdRequest.getIsDefaultFilters()) {
		                    GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(
		                            getPDFDataByCommunityIdRequest.getRoleId(),
		                            getPDFDataByCommunityIdRequest.getCommunityId());
		                    applyFiltersBasedOnRole(getPDFDataByCommunityIdRequest, globalFilters, false, existingFilteredUser);
		                }

		                logger.info("getSocialIndicator - STEP 4: filters applied");

		                Query query = new Query();
		                Set<Long> userIds = fetchUserIds(getPDFDataByCommunityIdRequest, existingFilteredUser);

		                logger.info("getSocialIndicator - STEP 5: userIds fetched, count={}", userIds.size());

		                GetPDFDataByCommunityIdResponse getPDFDataByCommunityIdResponse = new GetPDFDataByCommunityIdResponse();
		                Map<String, Map<String, Integer>> socialIndicatorsData = new LinkedHashMap<>();
		                Map<String, Map<String, Set<Long>>> indicatorUsers = new HashMap<>();
		                Map<String, Set<Long>> socialIndicatorUsers = new HashMap<>();
		                Set<Long> caseList = new LinkedHashSet<>();
		                Map<Long, String> nearMeDetails = new ConcurrentHashMap<>();
		                Map<Long, Map<String, String>> translationDetails = new ConcurrentHashMap<>();

		                CompletableFuture<Void> nearMeFuture = CompletableFuture.runAsync(
		                        () -> asyncServiceImpl.asyncNearMeDetails(getPDFDataByCommunityIdRequest, nearMeDetails));
		                CompletableFuture<Void> translationFuture = CompletableFuture.runAsync(
		                        () -> asyncServiceImpl.asyncTranslation(getPDFDataByCommunityIdRequest, translationDetails));

		                logger.info("getSocialIndicator - STEP 6: async tasks started");

		                Map<Long, String> caseIdandDistrictMap = new HashMap<>();
		                Map<Long, Long> caseIdandFacilityMap = new HashMap<>();
		                GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();

		                Map<Long, String> indicatorIdName = new HashMap<>(masterIndicatorIdName);
		                Map<Long, Boolean> checkActiveIndicator = new HashMap<>(masterCheckActiveIndicator);

		                logger.info("getSocialIndicator - STEP 7: master indicators loaded, count={}", indicatorIdName.size());

		                query = new Query(
		                        Criteria.where("communityId").is(getPDFDataByCommunityIdRequest.getCommunityId()));
		                getIndicatorCountQuestionWiseRequest.setCommunityId(getPDFDataByCommunityIdRequest.getCommunityId());
		                getIndicatorCountQuestionWiseRequest.setLocationFilters(getPDFDataByCommunityIdRequest.getLocationFilters());
		                getIndicatorCountQuestionWiseRequest.setDateFilter(getPDFDataByCommunityIdRequest.getDateFilter());
		                getIndicatorCountQuestionWiseRequest.setProjectIds(getPDFDataByCommunityIdRequest.getProjectIds());
		                IndicatorQuestionLinking indicators = mongoTemplate.findOne(query, IndicatorQuestionLinking.class);

		                logger.info("getSocialIndicator - STEP 8: indicator linking fetched, found={}", indicators != null);

		                try {
		                    CompletableFuture.allOf(nearMeFuture, translationFuture).join();
		                    logger.info("getSocialIndicator - STEP 9: async tasks completed, nearMe={}, translations={}",
		                            nearMeDetails.size(), translationDetails.size());
		                } catch (CompletionException e) {
		                    logger.error("Async tasks failed", e.getCause());
		                    throw new InternalServerException();
		                }

		                if (null != indicators) {
		                    List<IndicatorQuestionMapping> indicatorMappingList = indicators.getIndicatorQuestionMapping();

		                    logger.info("getSocialIndicator - STEP 10: starting indicator loop, total indicators={}",
		                            indicatorMappingList.size());

		                    getIndicatorCountQuestionWiseRequest.setNearmeFilters(getPDFDataByCommunityIdRequest.getNearmeFilters());
		                    getIndicatorCountQuestionWiseRequest.setAssistedModelFlag(getPDFDataByCommunityIdRequest.getAssistedModelFlag());
		                    getIndicatorCountQuestionWiseRequest.setIsIndexUser(getPDFDataByCommunityIdRequest.getIsIndexUser());
		                    if (getPDFDataByCommunityIdRequest.getDataSourceFilter() != null
		                            && getPDFDataByCommunityIdRequest.getDataSourceFilter().getService() != null
		                            && !getPDFDataByCommunityIdRequest.getDataSourceFilter().getService().isEmpty()) {
		                        getIndicatorCountQuestionWiseRequest.setDataSourceFilter(getPDFDataByCommunityIdRequest.getDataSourceFilter());
		                    }
		                    if (getPDFDataByCommunityIdRequest.getServiceIds() != null
		                            && !getPDFDataByCommunityIdRequest.getServiceIds().isEmpty()) {
		                        getIndicatorCountQuestionWiseRequest.setServiceIds(getPDFDataByCommunityIdRequest.getServiceIds());
		                    }

		                    Map<String, Integer> overAllResponse = new TreeMap<>((str1, str2) -> str1.compareTo(str2));
		                    int indicatorIndex = 0;

		                    for (IndicatorQuestionMapping indicatorMap : indicatorMappingList) {
		                        indicatorIndex++;
		                        logger.info("getSocialIndicator - STEP 11: processing indicator {}/{}, id={}",
		                                indicatorIndex, indicatorMappingList.size(), indicatorMap.getIndicatorId());

		                        Map<String, Integer> socialIndicatorOrdered = new TreeMap<>((str1, str2) -> str2.compareTo(str1));
		                        socialIndicatorUsers = new HashMap<>();
		                        caseList = new LinkedHashSet<>();

		                        if (null == checkActiveIndicator.get(indicatorMap.getIndicatorId())
		                                || !checkActiveIndicator.get(indicatorMap.getIndicatorId())) {
		                            logger.info("getSocialIndicator - indicator {} is inactive, skipping", indicatorMap.getIndicatorId());
		                            continue;
		                        }

		                        query = new Query();
		                        query.fields().include("_id").include("userId").include("questionResponse")
		                                .include("locationDetails").include("nearmeCaseIdDetails");

		                        query = guerywithFiltersforCase(getIndicatorCountQuestionWiseRequest, userIds, query);

		                        long caseStart = System.currentTimeMillis();
		                        List<CaseSetForService> uniqueCases = getCaseListByIndicators(
		                                getIndicatorCountQuestionWiseRequest, indicatorMap, query);
		                        logger.info("getSocialIndicator - indicator {} fetched {} cases in {}ms",
		                                indicatorMap.getIndicatorId(), uniqueCases.size(), System.currentTimeMillis() - caseStart);

		                        logger.info("getSocialIndicator - indicator {} starting case processing loop", indicatorMap.getIndicatorId());
		                        long processStart = System.currentTimeMillis();
		                        Map<String, Boolean> uniqueUserSelectMap = new HashMap<>();
		                        for (CaseSetForService individualCase : uniqueCases) {
		                            if (individualCase != null) {
		                                communityServiceHelper.processCaseDetails(individualCase, caseIdandDistrictMap, caseIdandFacilityMap);
		                                communityServiceHelper.processQuestionResponses(individualCase, socialIndicatorOrdered,
		                                        uniqueUserSelectMap, indicatorUsers, socialIndicatorUsers, caseList,
		                                        indicatorMap, translationDetails, getPDFDataByCommunityIdRequest.getLanguageId());
		                            }
		                        }

		                        logger.info("getSocialIndicator - indicator {} processing done", indicatorMap.getIndicatorId());

		                        String indicatorName = indicatorIdName.get(indicatorMap.getIndicatorId());
		                        boolean condition1 = getPDFDataByCommunityIdRequest.getLanguageId() != null
		                                && translationDetails != null && !translationDetails.isEmpty()
		                                && null != translationDetails.get(getPDFDataByCommunityIdRequest.getLanguageId())
		                                && null != translationDetails.get(getPDFDataByCommunityIdRequest.getLanguageId()).get(indicatorName);
		                        if (condition1) {
		                            indicatorName = translationDetails.get(getPDFDataByCommunityIdRequest.getLanguageId()).get(indicatorName);
		                        }

		                        for (String individualSocialIndicator : socialIndicatorOrdered.keySet()) {
		                            overAllResponse.put(individualSocialIndicator + "_" + indicatorName,
		                                    socialIndicatorOrdered.get(individualSocialIndicator));
		                        }

		                        indicatorUsers.put(indicatorName, socialIndicatorUsers);
		                    }

		                    logger.info("getSocialIndicator - STEP 12: all indicators processed");

		                    Long language = getPDFDataByCommunityIdRequest.getLanguageId();
		                    Map<String, String> translatedIndicators = (language != null && translationDetails != null)
		                            ? translationDetails.get(language) : null;

		                    for (Map.Entry<String, Integer> entry : overAllResponse.entrySet()) {
		                        String[] ar = entry.getKey().split("_");

		                        String translatedSocialIndicator = null;

		                        if (translationDetails != null 
		                                && language != null 
		                                && translationDetails.get(language) != null) {

		                            translatedSocialIndicator = translationDetails.get(language).get(ar[0]);
		                        }

		                        // fallback to original key
		                        if (translatedSocialIndicator == null) {
		                            translatedSocialIndicator = ar[0];
		                        }

		                        String indicatorName = (ar.length > 1 && ar[1] != null) ? ar[1] : "UNKNOWN";

		                        socialIndicatorsData
		                                .computeIfAbsent(indicatorName, k -> new LinkedHashMap<>())
		                                .put(translatedSocialIndicator, entry.getValue());
		                    }

		                    Map<String, Map<String, List<String>>> districtIndicator = new HashMap<>();
		                    Map<String, Map<String, List<String>>> facilityIndicator = new HashMap<>();

		                    if (translatedIndicators != null && !translatedIndicators.isEmpty()) {
		                        communityServiceHelper.processDistrictIndicators(indicatorUsers, translatedIndicators,
		                                districtIndicator, caseIdandDistrictMap);
		                    }

		                    if (translatedIndicators != null && !translatedIndicators.isEmpty()) {
		                        communityServiceHelper.processFacilityIndicators(indicatorUsers, translatedIndicators,
		                                facilityIndicator, caseIdandFacilityMap, nearMeDetails);
		                    }

		                    getPDFDataByCommunityIdResponse.setSocialIndicators(socialIndicatorsData);
		                    getPDFDataByCommunityIdResponse.setSocialIndicatorsDistrictList(districtIndicator);
		                    getPDFDataByCommunityIdResponse.setSocialIndicatorsFacilityList(facilityIndicator);
		                }

		                logger.info("getSocialIndicator - STEP 13: saving to cache");
		                redisKeyUtils.saveDataInRedis(community.getFromCache(), community.getCacheProvider(), redisKey,
		                        getPDFDataByCommunityIdResponse);
		                mongoDBUtils.save(jsonString, MongoDBUtils.CLEAR_GET_SOCIAL_INDICATOR, community.getCacheProvider(),
		                        community.getFromCache(), getPDFDataByCommunityIdResponse);

		                logger.info("getSocialIndicator - STEP 14: done, returning response");
		                return getPDFDataByCommunityIdResponse;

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
		
		
	
		public void applyFiltersBasedOnRole(GetPDFDataByCommunityIdRequest request, GlobalFilters globalFilters, boolean isDefaultFilters, Set<Long> existingFilteredUser) {
		    if (globalFilters == null) {
		        return;
		    }

		    // Apply location filters
		    if (isDefaultFilters || (!isDefaultFilters && request.getLocationFilters() == null)) {
		        JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
		        if (geoLocationFilterData != null && !geoLocationFilterData.isEmpty()) {
		            FilterCriteriaBasedOnLocations locationFilters = setLocationBasedData(geoLocationFilterData, request.getCommunityId());
		            request.setLocationFilters(locationFilters != null ? locationFilters : null);
		        }
		    }

		    // Apply date filters
		    if (isDefaultFilters || (!isDefaultFilters && request.getDateFilter() == null)) {
		        if (globalFilters.getDateFilter() != null) {
		            request.setDateFilter(globalFilters.getDateFilter());
		        }
		    }

		    // Apply user registration filters
		    if (globalFilters.getUserRegistrationFilterData() != null) {
		        if (isDefaultFilters) {
		            request.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
		        } else {
		            Query query = new Query();
		            if (nullCheckUserRegQuestions(globalFilters.getUserRegistrationFilterData())) {
		                createCriteria(globalFilters.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
		                query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
		                query.fields().include("userId");

		                Set<Long> filteredUsers = mongoTemplate.find(query, UserAggregatedData.class)
		                        .stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet());
		                existingFilteredUser.addAll(filteredUsers);
		            }
		        }
		    }
		}

		
		

	
	@Override
	public String addAutomatedRemainderWithQuestionnaire(
			AddAutomatedRemainderWithQuestionnaireRequest addAutomatedRemainderWithQuestionnaireRequest,
			UserDTO userDTO) {
		try {
			if(addAutomatedRemainderWithQuestionnaireRequest.getCommunityId() != null &&
					addAutomatedRemainderWithQuestionnaireRequest.getTime() != null &&
						addAutomatedRemainderWithQuestionnaireRequest.getTimezone() != null &&
							addAutomatedRemainderWithQuestionnaireRequest.getFromDate() != null &&
						 		addAutomatedRemainderWithQuestionnaireRequest.getToDate() != null &&
						 			addAutomatedRemainderWithQuestionnaireRequest.getRemainderQuestionnaire() != null) {
				AutomatedRemainder automatedRemainder = new AutomatedRemainder(
						SequenceGenerator.generateSequence(AutomatedRemainder.SEQUENCE_NAME),
						addAutomatedRemainderWithQuestionnaireRequest.getCommunityId(),
						addAutomatedRemainderWithQuestionnaireRequest.getRemainderType(),
						addAutomatedRemainderWithQuestionnaireRequest.getRemainderDescription(),
						addAutomatedRemainderWithQuestionnaireRequest.getTimezone(),
						addAutomatedRemainderWithQuestionnaireRequest.getTime(),
						addAutomatedRemainderWithQuestionnaireRequest.getFromDate(),
						addAutomatedRemainderWithQuestionnaireRequest.getToDate(),
						addAutomatedRemainderWithQuestionnaireRequest.getRemainderQuestionnaire(),
						addAutomatedRemainderWithQuestionnaireRequest.getLanguageId(),
						addAutomatedRemainderWithQuestionnaireRequest.getIsActive(), new Date(), new Date());

				automatedRemainderRepository.save(automatedRemainder);

				return DashboardMessages.MSG_REMAINDER_SET;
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
	public String updateAutomatedRemainderWithQuestionnaire(
			UpdateAutomatedRemainderWithQuestionnaireRequest updateAutomatedRemainderWithQuestionnaireRequest,
			UserDTO userDTO) {
		try {
			if(updateAutomatedRemainderWithQuestionnaireRequest.getId() != null &&
					updateAutomatedRemainderWithQuestionnaireRequest.getCommunityId() != null &&
							updateAutomatedRemainderWithQuestionnaireRequest.getTime() != null &&
								updateAutomatedRemainderWithQuestionnaireRequest.getTimezone() != null &&
									updateAutomatedRemainderWithQuestionnaireRequest.getFromDate() != null &&
										updateAutomatedRemainderWithQuestionnaireRequest.getToDate() != null &&
											updateAutomatedRemainderWithQuestionnaireRequest.getRemainderQuestionnaire() != null) {

				AutomatedRemainder automatedRemainder = new AutomatedRemainder(
						updateAutomatedRemainderWithQuestionnaireRequest.getId(),
						updateAutomatedRemainderWithQuestionnaireRequest.getCommunityId(),
						updateAutomatedRemainderWithQuestionnaireRequest.getRemainderType(),
						updateAutomatedRemainderWithQuestionnaireRequest.getRemainderDescription(),
						updateAutomatedRemainderWithQuestionnaireRequest.getTimezone(),
						updateAutomatedRemainderWithQuestionnaireRequest.getTime(),
						updateAutomatedRemainderWithQuestionnaireRequest.getFromDate(),
						updateAutomatedRemainderWithQuestionnaireRequest.getToDate(),
						updateAutomatedRemainderWithQuestionnaireRequest.getRemainderQuestionnaire(),
						updateAutomatedRemainderWithQuestionnaireRequest.getLanguageId(),
						updateAutomatedRemainderWithQuestionnaireRequest.getIsActive(),automatedRemainderRepository.findById(updateAutomatedRemainderWithQuestionnaireRequest.getId()).get().getCreatedDate(), new Date());

				automatedRemainderRepository.save(automatedRemainder);

				return DashboardMessages.MSG_REMAINDER_SET;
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
	public List<AutomatedRemainder> getAutomatedRemainderWithQuestionnaire(
			GetAutomatedRemainderWithQuestionnaireRequest getAutomatedRemainderWithQuestionnaireRequest,
			UserDTO userDTO) {
		try {
			if(getAutomatedRemainderWithQuestionnaireRequest.getCommunityId() != null) {

				List<AutomatedRemainder> automatedRemainderList = new ArrayList<>();
				
				if(getAutomatedRemainderWithQuestionnaireRequest.getId() != null)
					automatedRemainderList = automatedRemainderRepository.findByIdAndCommunityIdAndIsActiveIsTrue(getAutomatedRemainderWithQuestionnaireRequest.getId(),
							getAutomatedRemainderWithQuestionnaireRequest.getCommunityId());
				else
					automatedRemainderList = automatedRemainderRepository.findByCommunityIdAndIsActiveIsTrue(
							getAutomatedRemainderWithQuestionnaireRequest.getCommunityId());
				
				return automatedRemainderList;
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

	
	
//	@Scheduled(cron = "0 0 */1 * * *")
	@Override
	public String removeGlobalFilterApplicantFilterReportLineListCacheData() {
		logger.error("cache evict for removeGlobalFilterApplicantFilterReportLineListCacheData api call");
		//forclearPDFCachedData
		//asyncServiceImpl.updatePDFCachedData();

		//For FacilityWise Counter
		asyncServiceImpl.updateApplicantByFilterResponseCached();
		
		//For Report Line List
		asyncServiceImpl.updateReportLineListResponseCached();
		
		//For Global Filters For Community Response
		asyncServiceImpl.updateGlobalFiltersForCommunityResponseCached();
		
		return "removeGlobalFilterApplicantFilterReportLineListCacheData From Cache Removal Done";
	}
	
	@Scheduled(cron = "0 0 */24 * * *")
	@Override
	public String removePDFDataFromCache() throws JsonProcessingException {
		if(isScheduled)
		{
		logger.error("cache evict for removePDFFromCache api call");
		// forclearPDFCachedData
		// asyncServiceImpl.updatePDFCachedData();
		asyncServiceImpl.scheduledCacheClear();

		// Remove data from Redis
	//	asyncServiceImpl.updateDataFromRedis();
		}
		return "PDFData From Cache Removal Done";
	}
	
	@Override
	public String removePDFDataFromCacheByCommunityId(String communityId,Boolean hardReload, Long roleId , String selectedOption,Boolean syncCommunityExcel, Boolean syncServiceExcel, Boolean syncReportExcel) throws JsonProcessingException {
		logger.error("cache evict for removePDFFromCache community wise api call");
		CacheDTO cache = cacheValidate(communityId);
		if (!StringUtils.isEmpty(communityId) && cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
			asyncServiceImpl.updateDataFromRedis(communityId);
		}
		else
		{

			if(hardReload.equals(true))
			{
			ArrayList<String> cachedList = new ArrayList<>(Arrays.asList("cleargetFaciltyWiseCounter",MongoDBUtils.CLEAR_GET_SOCIAL_INDICATOR,
					"cleargetCumulativeAndMonthWise","clearserviceIndicatorWiseLineChart","cleargetDistrictWiseIndicator","cleargetIndicatorWiseAgeGenderByCommunityId"
					,"clearaaaqIndicatorWise","cleargetUserLocationByServiceIndicator"));
			Query query = new Query(Criteria.where("keyIdentifier").in(cachedList));

			query.addCriteria(Criteria.where("key").regex(communityId+".*"+serverName+"$"));
			mongoTemplate.remove(query, CommunityCacheData.class);
			}else {
		asyncServiceImpl.updateFacilityWiseCounterCachedByCommunityId(communityId,hardReload);
//		//For Social Indicator
		asyncServiceImpl.updateSocialIndicatorCachedByCommunityId(communityId,hardReload);
////		//cleargetCumulativeAndMonthWise
		asyncServiceImpl.updateCumulativeandMonthWiseCachedByCommunityId(communityId,hardReload);
////		//clearserviceIndicatorWiseLineChart
		asyncServiceImpl.updateServiceIndicatorWiseLineChartCachedByCommunityId(communityId,hardReload);
////		//cleargetDistrictWiseIndicator
		asyncServiceImpl.updateDistrictWiseIndicatorCachedByCommunityId(communityId,hardReload);
////		//cleargetIndicatorWiseAgeGenderByCommunityId
		asyncServiceImpl.updateIndicatorWiseAgeGenderCachedByCommunityId(communityId,hardReload);
////		//cleargetIndicatorWiseAgeGenderByCommunityId
		asyncServiceImpl.updateAAAQIndicatorWiseCachedByCommunityId(communityId,hardReload);
////		//cleargetUserLocationByServiceIndicator
		asyncServiceImpl.updateUserLocationByServiceIndicatorCachedByCommunityId(communityId,hardReload);
			}
		
		}

		Query cacheApplicantQuery= new Query(Criteria.where("keyIdentifier").regex("getApplicantByFilter"));
		mongoTemplate.remove(cacheApplicantQuery,CommunityCacheData.class);
		

		Map<String,List<Long>> communityWiseLang=new HashMap<String,List<Long>>();
		Community community = mongoTemplate.findById(communityId,Community.class);
		caseSetServiceImpl.communityWiseLangugaeId(communityWiseLang,community);
		
		asyncServiceImpl.syncExcelGeneration(communityId, true, communityWiseLang, roleId, selectedOption,
			    Boolean.TRUE.equals(syncCommunityExcel),
			    Boolean.TRUE.equals(syncServiceExcel),
			    Boolean.TRUE.equals(syncReportExcel));
		
		
		 CommunityBranding communityBranding = communityBrandingRepository.findByCommunityId(communityId);

		    if (communityBranding != null) {
		       
		        communityBranding.setLastSync(LocalDateTime.now((ZoneOffset.UTC)));
		       
		        communityBrandingRepository.save(communityBranding);
		  
		    } 
		
		return "PDFData By CommunityWise From Cache Removal Done";
	}
	
	
	@Override
	public String hardremovePDFDataFromCache() {
		logger.error("cache evict for hardRemovePDFDataFromCache api call");
		//forclearPDFCachedData
		//cacheManager.getCache("clearPDFCachedData").clear();
		//For FacilityWise Counter
		cacheManager.getCache("cleargetFaciltyWiseCounter").clear();
		
		//For Social Indicator
		cacheManager.getCache(MongoDBUtils.CLEAR_GET_SOCIAL_INDICATOR).clear();
		
		//cleargetCumulativeAndMonthWise
		cacheManager.getCache("cleargetCumulativeAndMonthWise").clear();
	
		//clearserviceIndicatorWiseLineChart
		cacheManager.getCache("clearserviceIndicatorWiseLineChart").clear();
	
		//cleargetDistrictWiseIndicator
		cacheManager.getCache("cleargetDistrictWiseIndicator").clear();
	
		//cleargetIndicatorWiseAgeGenderByCommunityId
		cacheManager.getCache("cleargetIndicatorWiseAgeGenderByCommunityId").clear();
		
		//clearaaaqIndicatorWise
		cacheManager.getCache("clearaaaqIndicatorWise").clear();
		
		//cleargetUserLocationByServiceIndicator
		cacheManager.getCache("cleargetUserLocationByServiceIndicator").clear();
		
		return "PDFData From Hard Cache Removal Done";
	}


	@Override
	//@Cacheable("cleargetUserLocationByServiceIndicator")
	public GetUserLocationByServiceQuestionIdResponse getUserLocationByServiceIndicator(
			@Valid GetPDFDataByCommunityIdRequest getUserLocationByServiceQuestionIdRequest) {

		logger.info("CommunityServiceImpl - Inside getUserLocationByServiceQuestionIdWithGlobalFilters method");

		String redisKey = "";
		try {
			// Validate community ID
			if (StringUtils.isEmpty(getUserLocationByServiceQuestionIdRequest.getCommunityId())) {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

			Community community = communityRepository
					.findByIsactiveTrueAndId(getUserLocationByServiceQuestionIdRequest.getCommunityId());
			if (Objects.isNull(community)) {
				throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
			}

			// Serialize request for cache key
			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			String jsonString = objectMapper.writeValueAsString(getUserLocationByServiceQuestionIdRequest)
					.concat(serverName);

			// Check Redis cache
			if (community.getFromCache() && Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())) {
				logger.info("CommunityServiceImpl - Get data from redis for getUserLocationByServiceIndicator()");
				redisKey = RedisKeyUtils.USER_LOCATION_BY_SERVICE_INDICATORS_KEY + jsonString;
				GetUserLocationByServiceQuestionIdResponse cachedData = redisKeyUtils.getDataFromRedis(redisKey,
						GetUserLocationByServiceQuestionIdResponse.class);
				if (Objects.nonNull(cachedData)) {
					return cachedData;
				}
			}

			// Check database cache
			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString,
					"cleargetUserLocationByServiceIndicator")
					&& !Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
				logger.info("Fetching cache data from database cleargetUserLocationByServiceIndicator");
				return fetchDatabaseCache(jsonString);
			}

			// Process filters and fetch user location
			Set<Long> userIds = applyFilters(getUserLocationByServiceQuestionIdRequest);
			Map<Long, List<NearmeCaseIdDetails>> nearmeMap = fetchIndicatorData(userIds,
					getUserLocationByServiceQuestionIdRequest);

			// Prepare response
			GetUserLocationByServiceQuestionIdResponse response = new GetUserLocationByServiceQuestionIdResponse();
			response.setNearmeMapList(nearmeMap);

			// Save to cache if applicable
			if (community.getFromCache()) {
				cacheResponse(response, jsonString, community.getCacheProvider(), redisKey);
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

	private GetUserLocationByServiceQuestionIdResponse fetchDatabaseCache(String jsonString) {
		CommunityCacheData cacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(jsonString,
				"cleargetUserLocationByServiceIndicator");
		GetUserLocationByServiceQuestionIdResponse response = new GetUserLocationByServiceQuestionIdResponse();
		response.setNearmeMapData(cacheData.getResponseData());
		return response;
	}

	private Set<Long> applyFilters(GetPDFDataByCommunityIdRequest request) {
		Set<Long> userIds = new HashSet<>();
		GlobalFilters globalFilters = null;

		if (Objects.nonNull(request.getRoleId()) && roleSpecificContentRepository
				.existsByCommunityIdAndRoleId(request.getCommunityId(), request.getRoleId())) {
			globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(request.getRoleId(),
					request.getCommunityId());

			// Apply location filters
			if (Objects.isNull(request.getLocationFilters()) && globalFilters != null) {
				FilterCriteriaBasedOnLocations locationFilters = setLocationBasedData(
						globalFilters.getGeoLocationFilter(), request.getCommunityId());
				request.setLocationFilters(locationFilters);
			}

			// Apply date filters
			if (Objects.isNull(request.getDateFilter()) && globalFilters != null) {
				request.setDateFilter(globalFilters.getDateFilter());
			}

			// Apply user registration filters
			if (globalFilters != null && nullCheckUserRegQuestions(globalFilters.getUserRegistrationFilterData())) {
				Query query = new Query();
				createCriteria(globalFilters.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
				query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
				query.fields().include("userId");

				userIds = mongoTemplate.find(query, UserAggregatedData.class).stream()
						.map(UserAggregatedData::getUserId).collect(Collectors.toSet());
			}
		}
		return userIds;
	}

	private Map<Long, List<NearmeCaseIdDetails>> fetchIndicatorData(Set<Long> userIds,
			GetPDFDataByCommunityIdRequest request) {
		Map<Long, List<NearmeCaseIdDetails>> nearmeMap = new HashMap<>();
		IndicatorQuestionLinking indicatorQuestionLinking = fetchIndicatorQuestionMapping(request);

		// Map GetPDFDataByCommunityIdRequest to GetIndicatorCountQuestionWiseRequest
		GetIndicatorCountQuestionWiseRequest indicatorRequest = mapToIndicatorRequest(request);

		for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
			// Pass the mapped request to guerywithFiltersforCase
			Query query = guerywithFiltersforCase(indicatorRequest, userIds, new Query());

			// Use the mapped request in getCaseListByIndicators
			List<CaseSetForService> caseList = getCaseListByIndicators(indicatorRequest, indicatorMap, query);

			List<NearmeCaseIdDetails> nearmeDetails = caseList.stream()
					.map(caseData -> transformToNearmeDetails(caseData, request)).collect(Collectors.toList());

			nearmeMap.put(indicatorMap.getIndicatorId(), nearmeDetails);
		}
		return nearmeMap;
	}

	// Utility method to map GetPDFDataByCommunityIdRequest to
	// GetIndicatorCountQuestionWiseRequest
	private GetIndicatorCountQuestionWiseRequest mapToIndicatorRequest(GetPDFDataByCommunityIdRequest pdfRequest) {
		GetIndicatorCountQuestionWiseRequest indicatorRequest = new GetIndicatorCountQuestionWiseRequest();
		indicatorRequest.setCommunityId(pdfRequest.getCommunityId());
		indicatorRequest.setDateFilter(pdfRequest.getDateFilter());
		indicatorRequest.setLocationFilters(pdfRequest.getLocationFilters());
		indicatorRequest.setGpsFlag(pdfRequest.getGpsFlag());
		indicatorRequest.setNearmeFilters(pdfRequest.getNearmeFilters());
		indicatorRequest.setServiceIds(pdfRequest.getServiceIds());
		indicatorRequest.setProjectIds(pdfRequest.getProjectIds());
		return indicatorRequest;
	}

	private IndicatorQuestionLinking fetchIndicatorQuestionMapping(GetPDFDataByCommunityIdRequest request) {
		if (Objects.isNull(request.getIndicatorQuestionsMapping())
				|| request.getIndicatorQuestionsMapping().isEmpty()) {
			Query query = new Query(Criteria.where("communityId").is(request.getCommunityId()));
			return mongoTemplate.findOne(query, IndicatorQuestionLinking.class);
		} else {
			IndicatorQuestionLinking linking = new IndicatorQuestionLinking();
			linking.setIndicatorQuestionMapping(request.getIndicatorQuestionsMapping());
			return linking;
		}
	}

	private NearmeCaseIdDetails transformToNearmeDetails(CaseSetForService caseData,
			GetPDFDataByCommunityIdRequest request) {
		NearmeCaseIdDetails details = new NearmeCaseIdDetails();
		CaseRaisedUserDetails userDetails = new CaseRaisedUserDetails();
		userDetails.setCaseId(caseData.getId());
		userDetails.setUserId(caseData.getUserId());

		if (request.getGpsFlag() != null) {
			userDetails.setLocationDetails(
					request.getGpsFlag() ? caseData.getLocationDetails() : caseData.getUserRegLocationDetails());
		} else {
			userDetails.setLocationDetails(
					caseData.getUserRegLocationDetails() != null ? caseData.getUserRegLocationDetails()
							: caseData.getLocationDetails());
		}
		details.setCaseRaisedUserDetails(userDetails);
		return details;
	}

	private void cacheResponse(GetUserLocationByServiceQuestionIdResponse response, String jsonString,
			String cacheProvider, String redisKey) throws JsonProcessingException {
		if (Constants.REDIS.equalsIgnoreCase(cacheProvider)) {
			String data = redisKeyUtils.objectToString(response);
			redisKeyUtils.save(redisKey, data);
			logger.info("CommunityServiceImpl - Save data to redis for getUserLocationByServiceIndicator()");
		} else {
			asyncServiceImpl.saveDataInCommunityCachingData(jsonString, response,
					"cleargetUserLocationByServiceIndicator");
		}
	}
	
	
	
	
	public boolean nullCheckUserRegQuestions(UserRegistrationQuestionOptionData userRegistrationFilterData) {
		return null != userRegistrationFilterData && null != userRegistrationFilterData.getUserRegQuestionOptionData() && !userRegistrationFilterData.getUserRegQuestionOptionData().isEmpty();
	}
	
	public void createCriteria(List<UserRegQuestionOptionData> listRegQuestionsList, Query query) {
		Criteria criteria = new Criteria();
		List<Criteria> mainCriteria = new ArrayList<>();
		for (UserRegQuestionOptionData questionIndicator : listRegQuestionsList) {
			innerCriteria(mainCriteria, questionIndicator);

		}
		if(!mainCriteria.isEmpty()) {
			criteria.andOperator(mainCriteria.toArray(new Criteria[mainCriteria.size()]));
		}
		query.addCriteria(criteria);
	}


	private void innerCriteria(List<Criteria> mainCriteria, UserRegQuestionOptionData questionIndicator) {
//		Criteria parentCriteria = new Criteria().andOperator(
//				Criteria.where("userRegistrationQuestionList").elemMatch(
//						Criteria.where("questionId").in(questionIndicator.getQuestionIds())
//								.and("response").in(questionIndicator.getOptionMap())));
//		Criteria dependentcriteria = new Criteria();
//		List<Criteria> dependentCriteria = new ArrayList<>();
//		if (null != questionIndicator.getDependentUserRegQuestionOptionData()
//				&& !questionIndicator.getDependentUserRegQuestionOptionData().isEmpty()) {
//			for (UserRegQuestionOptionData dependent : questionIndicator
//					.getDependentUserRegQuestionOptionData()) {
//				dependentCriteria.add(
//						Criteria.where("userRegistrationQuestionList").elemMatch(
//								Criteria.where("questionId").in(dependent.getQuestionIds())
//										.and("response").in(dependent.getOptionMap())));
//				innerCriteria(dependentCriteria,dependent);
//
//			}
//
//			mainCriteria.add(new Criteria().orOperator(parentCriteria, dependentcriteria.andOperator(
//							dependentCriteria.toArray(new Criteria[dependentCriteria.size()]))));
//		} else {
//			mainCriteria.add(Criteria.where("userRegistrationQuestionList")
//					.elemMatch(Criteria.where("questionId").in(questionIndicator.getQuestionIds())
//							.and("response").in(questionIndicator.getOptionMap())));
//		}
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


	@Override
	//@Cacheable("clearaaaqIndicatorWise")
	public AAAQIndicatorWiseResponse aaaqIndicatorWise(
			@Valid GetPDFDataByCommunityIdRequest getAAAQIndicatorChart) {
		try {
			Community community = findCommunityByCommunityId(getAAAQIndicatorChart.getCommunityId());
			if (Objects.nonNull(community)) {
				ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				String jsonString = objectMapper.writeValueAsString(getAAAQIndicatorChart).concat(serverName);
				String redisKey = RedisKeyUtils.INDICATOR_WISE_DATA_KEY + jsonString;
				boolean isCache = community.getFromCache();
				if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && isCache) {
					// Get the data from Redis
					AAAQIndicatorWiseResponse cacheData = redisKeyUtils.getDataFromRedis(redisKey, AAAQIndicatorWiseResponse.class);
					if (Objects.nonNull(cacheData)) {
						return cacheData;
						
					}
				}
				if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, "clearaaaqIndicatorWise") && !Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && isCache) {
					logger.error("Fetching Cache data from database clearaaaqIndicatorWise");
					AAAQIndicatorWiseResponse aaaqIndicatorWiseResponse = new AAAQIndicatorWiseResponse();
					CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(jsonString, "clearaaaqIndicatorWise");
					aaaqIndicatorWiseResponse.setAaaqResponseData(communityCacheData.getResponseData());
					return aaaqIndicatorWiseResponse;
				} else {
					applyGlobalFilters(getAAAQIndicatorChart);
					logger.info("Request Body {} ", getAAAQIndicatorChart);
					Query query = new Query();
					Set<Long> userIds = new HashSet<>();
					if (nullCheckUserRegQuestions(getAAAQIndicatorChart.getUserRegistrationFilterData())) {
						createCriteria(getAAAQIndicatorChart.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
						query.addCriteria(Criteria.where("communityId").is(getAAAQIndicatorChart.getCommunityId()));
						query.fields().include("userId");
						userIds = new HashSet<>(mongoTemplate.findDistinct(query, "userId", "userAggregatedData", Long.class));
					}
					Map<Long, List<String>> aaaqMapping = getAAAQMapping(getAAAQIndicatorChart);
					AAAQIndicatorWiseResponse aaaqIndicatorWiseResponse = new AAAQIndicatorWiseResponse();
					Map<String, Map<String, Integer>> aaaqResponse = new HashMap<>();
					IndicatorQuestionLinking indicatorQuestionLinking = getIndicatorQuestionLinking(getAAAQIndicatorChart);
					GetIndicatorCountQuestionWiseRequest indicatorCountRequest = createIndicatorCountRequest(getAAAQIndicatorChart);
					processIndicators(indicatorQuestionLinking, aaaqMapping, indicatorCountRequest, userIds, aaaqResponse);
					aaaqIndicatorWiseResponse.setAaaqResponse(aaaqResponse);
					cacheResponse(isCache, community, jsonString, aaaqIndicatorWiseResponse);
					return aaaqIndicatorWiseResponse;
				}
			} else {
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

	private void applyGlobalFilters(GetPDFDataByCommunityIdRequest getAAAQIndicatorChart) {
		if (getAAAQIndicatorChart.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getAAAQIndicatorChart.getCommunityId(), getAAAQIndicatorChart.getRoleId()) && getAAAQIndicatorChart.getIsDefaultFilters()) {
			GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getAAAQIndicatorChart.getRoleId(), getAAAQIndicatorChart.getCommunityId());
			FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
			JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
			if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
				filterCriteriaBasedOnLocations = setLocationBasedData(geoLocationFilterData, getAAAQIndicatorChart.getCommunityId());
				getAAAQIndicatorChart.setLocationFilters(filterCriteriaBasedOnLocations != null ? filterCriteriaBasedOnLocations : null);
			}
			if (globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getDateFilter())) {
				getAAAQIndicatorChart.setDateFilter(globalFilters.getDateFilter());
			}
			if (globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
				getAAAQIndicatorChart.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
			}
		} else if (getAAAQIndicatorChart.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(getAAAQIndicatorChart.getCommunityId(), getAAAQIndicatorChart.getRoleId()) && !getAAAQIndicatorChart.getIsDefaultFilters()) {
			GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getAAAQIndicatorChart.getRoleId(), getAAAQIndicatorChart.getCommunityId());
			if (!Objects.nonNull(getAAAQIndicatorChart.getLocationFilters())) {
				FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
				JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
				if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
					filterCriteriaBasedOnLocations = setLocationBasedData(geoLocationFilterData, getAAAQIndicatorChart.getCommunityId());
					getAAAQIndicatorChart.setLocationFilters(filterCriteriaBasedOnLocations != null ? filterCriteriaBasedOnLocations : null);
				}
			}
			boolean condition = !Objects.nonNull(getAAAQIndicatorChart.getDateFilter()) && globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getDateFilter());
			if (condition) {
				getAAAQIndicatorChart.setDateFilter(globalFilters.getDateFilter());
			}
			if (globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
				getAAAQIndicatorChart.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
			}
		}
	}

	private Map<Long, List<String>> getAAAQMapping(GetPDFDataByCommunityIdRequest getAAAQIndicatorChart) {
		Map<Long, List<String>> aaaqMapping = new HashMap<>();
		List<MasterIndicatorMapping> masterIndicators = new ArrayList<>();
		Query query;
		if (getAAAQIndicatorChart.isAaaqIndicator()) {
			query = new Query(new Criteria().andOperator(Criteria.where("socialIndicator").exists(true), Criteria.where("socialIndicator").ne(aaaqMapping)));
			masterIndicators = mongoTemplate.find(query, MasterIndicatorMapping.class);
		} else {
			query = new Query(new Criteria().andOperator(Criteria.where("tBIndicator").exists(true), Criteria.where("tBIndicator").ne(aaaqMapping)));
			masterIndicators = mongoTemplate.find(query, MasterIndicatorMapping.class);
		}
		for (MasterIndicatorMapping indicators : masterIndicators) {
			aaaqMapping.put(indicators.getId(), getAAAQIndicatorChart.isAaaqIndicator() ? indicators.getSocialIndicator() : indicators.getTBIndicator());
		}
		return aaaqMapping;
	}

	private IndicatorQuestionLinking getIndicatorQuestionLinking(GetPDFDataByCommunityIdRequest getAAAQIndicatorChart) {
		IndicatorQuestionLinking indicatorQuestionLinking = new IndicatorQuestionLinking();
		if (getAAAQIndicatorChart.getIndicatorQuestionsMapping() == null || getAAAQIndicatorChart.getIndicatorQuestionsMapping().isEmpty()) {
			Query query = new Query(Criteria.where("communityId").is(getAAAQIndicatorChart.getCommunityId()));
			indicatorQuestionLinking = mongoTemplate.findOne(query, IndicatorQuestionLinking.class);
		} else {
			indicatorQuestionLinking.setIndicatorQuestionMapping(getAAAQIndicatorChart.getIndicatorQuestionsMapping());
		}
		return indicatorQuestionLinking;
	}

	private GetIndicatorCountQuestionWiseRequest createIndicatorCountRequest(GetPDFDataByCommunityIdRequest getAAAQIndicatorChart) {
		GetIndicatorCountQuestionWiseRequest indicatorCountRequest = new GetIndicatorCountQuestionWiseRequest();
		indicatorCountRequest.setCommunityId(getAAAQIndicatorChart.getCommunityId());
		indicatorCountRequest.setDateFilter(getAAAQIndicatorChart.getDateFilter());
		indicatorCountRequest.setLocationFilters(getAAAQIndicatorChart.getLocationFilters());
		indicatorCountRequest.setNearmeFilters(getAAAQIndicatorChart.getNearmeFilters());
		indicatorCountRequest.setAssistedModelFlag(getAAAQIndicatorChart.getAssistedModelFlag());
		indicatorCountRequest.setIsIndexUser(getAAAQIndicatorChart.getIsIndexUser());
		indicatorCountRequest.setProjectIds(getAAAQIndicatorChart.getProjectIds());
		return indicatorCountRequest;
	}

//	private void processIndicators(IndicatorQuestionLinking indicatorQuestionLinking, Map<Long, List<String>> aaaqMapping, GetIndicatorCountQuestionWiseRequest indicatorCountRequest, Set<Long> userIds, Map<String, Map<String, Integer>> aaaqResponse) {
//		for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
//			List<String> socialIndicator = aaaqMapping.get(indicatorMap.getIndicatorId());
//			if (socialIndicator != null && !socialIndicator.isEmpty()) {
//				Query query = new Query();
//				query.fields().include("_id").include("userId").include("locationDetails").include("nearmeCaseIdDetails").include("createdDate").include("caseStatus");
//				List<Criteria> finalCriteria = criteriaswithFilters(indicatorCountRequest, userIds, query);
//				IndicatorCounters indicatorCounter = testgetCaseCountByIndicators(indicatorCountRequest, indicatorMap, finalCriteria);
//				for (String individualSocialIndicator : socialIndicator) {
//					aaaqResponse.computeIfAbsent(individualSocialIndicator, k -> new HashMap<>()).put(indicatorMap.getIndicatorName(), indicatorCounter.getCasesRaised());
//				}
//			}
//		}
//	}
	
	private void processIndicators(
	        IndicatorQuestionLinking indicatorQuestionLinking,
	        Map<Long, List<String>> aaaqMapping,
	        GetIndicatorCountQuestionWiseRequest indicatorCountRequest,
	        Set<Long> userIds,
	        Map<String, Map<String, Integer>> aaaqResponse) {

	    Query baseQuery = new Query();
	    baseQuery.fields()
	            .include("_id")
	            .include("userId")
	            .include("locationDetails")
	            .include("nearmeCaseIdDetails")
	            .include("createdDate")
	            .include("caseStatus");

	    List<Criteria> baseCriteria =
	            criteriaswithFilters(indicatorCountRequest, userIds, baseQuery);

	    for (IndicatorQuestionMapping indicatorMap
	            : indicatorQuestionLinking.getIndicatorQuestionMapping()) {

	        List<String> socialIndicator =
	                aaaqMapping.get(indicatorMap.getIndicatorId());

	        if (socialIndicator == null || socialIndicator.isEmpty()) {
	            continue;
	        }

	        IndicatorCounters indicatorCounter =
	                testgetCaseCountByIndicators(
	                        indicatorCountRequest,
	                        indicatorMap,
	                        new ArrayList<>(baseCriteria)
	                );

	        for (String individualSocialIndicator : socialIndicator) {

	            aaaqResponse
	                    .computeIfAbsent(
	                            individualSocialIndicator,
	                            k -> new HashMap<>())
	                    .put(
	                            indicatorMap.getIndicatorName(),
	                            indicatorCounter.getCasesRaised()
	                    );
	        }
	    }
	}

	private void cacheResponse(boolean isCache, Community community, String jsonString, AAAQIndicatorWiseResponse aaaqIndicatorWiseResponse) throws JsonProcessingException {
		if (isCache) {
			if (Objects.nonNull(aaaqIndicatorWiseResponse) && Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())) {
				String data = redisKeyUtils.objectToString(aaaqIndicatorWiseResponse);
				redisKeyUtils.save(RedisKeyUtils.INDICATOR_WISE_DATA_KEY + jsonString, data);
			} else {
				asyncServiceImpl.saveDataInCommunityCachingData(jsonString, aaaqIndicatorWiseResponse, "clearaaaqIndicatorWise");
			}
		}
	}

	//new code for indicator wise count by province 
//	@Override
//	public Map<String, Map<String, Long>> getUserLocationForHighChartByServiceIndicator1(
//			@Valid GetPDFDataByCommunityIdRequest request) {
//		try {
//			validateRequest(request);
//
//			Map<String, Map<String, Long>> counts = new HashMap<>();
//
//			GlobalFilters globalFilters = setGlobalFilters(request);
//			if (globalFilters != null) {
//				applyGlobalFilters(request, globalFilters);
//			}
//
//			Set<Long> userIds = fetchUserIdsByFilters(request);
//
//			IndicatorQuestionLinking indicatorQuestionLinking = fetchIndicatorQuestionLinking(request);
//
//			if (indicatorQuestionLinking != null) {
//				Map<List<String>, String> isoCodeMapWithAlias = fetchIsoCodeMapWithAlias(request.getCommunityId());
//
//				for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
//					List<CaseSetForService> cases = fetchCaseListByIndicators(request, indicatorMap, userIds);
//
//					Map<String, Long> provinceCount = communityServiceHelper.aggregateProvinceCounts(cases,
//							isoCodeMapWithAlias);
//					counts.put(indicatorMap.getIndicatorName(), provinceCount);
//				}
//			}
//
//			return counts;
//		} catch (BaseException e) {
//			logger.error(e);
//			throw e;
//		} catch (Exception e) {
//			logger.error(e);
//			throw new InternalServerException();
//		}
//	}
	@Override
	public Map<String, Map<String, Long>> getUserLocationForHighChartByServiceIndicator1(
	        @Valid GetPDFDataByCommunityIdRequest request) {

	    try {
	        validateRequest(request);

	        Map<String, Map<String, Long>> counts = new HashMap<>();

	        GlobalFilters globalFilters = setGlobalFilters(request);
	        if (globalFilters != null) {
	            applyGlobalFilters(request, globalFilters);
	        }

	        Set<Long> userIds = fetchUserIdsByFilters(request);

	        IndicatorQuestionLinking indicatorQuestionLinking =
	                fetchIndicatorQuestionLinking(request);

	        if (indicatorQuestionLinking == null ||
	                indicatorQuestionLinking.getIndicatorQuestionMapping() == null) {
	            return counts;
	        }

	        List<IndicatorQuestionMapping> mappings =
	                indicatorQuestionLinking.getIndicatorQuestionMapping();

	        // fetch ONCE 
	        Map<List<String>, String> isoCodeMapWithAlias =
	                fetchIsoCodeMapWithAlias(request.getCommunityId());

	        for (IndicatorQuestionMapping indicatorMap : mappings) {

	            List<CaseSetForService> cases = fetchCaseListByIndicators(request, indicatorMap, userIds);

	            if (cases == null || cases.isEmpty()) {
	                continue;
	            }

	            Map<String, Long> provinceCount =
	                    communityServiceHelper.aggregateProvinceCounts(
	                            cases,
	                            isoCodeMapWithAlias
	                    );

	            counts.put(indicatorMap.getIndicatorName(), provinceCount);
	        }

	        return counts;

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}
	

	private GlobalFilters setGlobalFilters(GetPDFDataByCommunityIdRequest request) {
		if (request.getRoleId() != null && roleSpecificContentRepository
				.existsByCommunityIdAndRoleId(request.getCommunityId(), request.getRoleId())) {
			return roleAuthorityServiceImpl.setRoleSpecificFiltersData(request.getRoleId(), request.getCommunityId());
		}
		return null;
	}

	private void applyGlobalFilters(GetPDFDataByCommunityIdRequest request, GlobalFilters globalFilters) {
		if (request.getIsDefaultFilters() && globalFilters != null) {
			setFiltersFromGlobalData(request, globalFilters);
		}
	}

	private void setFiltersFromGlobalData(GetPDFDataByCommunityIdRequest request, GlobalFilters globalFilters) {
		if (globalFilters.getGeoLocationFilter() != null) {
			FilterCriteriaBasedOnLocations locationFilters = setLocationBasedData(globalFilters.getGeoLocationFilter(),
					request.getCommunityId());
			request.setLocationFilters(locationFilters);
		}
		request.setDateFilter(globalFilters.getDateFilter());
		request.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
	}

	private Set<Long> fetchUserIdsByFilters(GetPDFDataByCommunityIdRequest request) {
		if (nullCheckUserRegQuestions(request.getUserRegistrationFilterData())) {
			Query query = new Query();
			createCriteria(request.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
			query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
			query.fields().include("userId");
			return mongoTemplate.find(query, UserAggregatedData.class).stream().map(UserAggregatedData::getUserId)
					.collect(Collectors.toSet());
		}
		return new HashSet<>();
	}

	private IndicatorQuestionLinking fetchIndicatorQuestionLinking(GetPDFDataByCommunityIdRequest request) {
		if (request.getIndicatorQuestionsMapping() == null || request.getIndicatorQuestionsMapping().isEmpty()) {
			Query query = new Query(Criteria.where("communityId").is(request.getCommunityId()));
			return mongoTemplate.findOne(query, IndicatorQuestionLinking.class);
		} else {
			IndicatorQuestionLinking indicatorQuestionLinking = new IndicatorQuestionLinking();
			indicatorQuestionLinking.setIndicatorQuestionMapping(request.getIndicatorQuestionsMapping());
			return indicatorQuestionLinking;
		}
	}

	private Map<List<String>, String> fetchIsoCodeMapWithAlias(String communityId) {
		Query query = new Query(Criteria.where("communityId").is(communityId));
		List<MasterProvinceCommunitywise> provinceData = mongoTemplate.find(query, MasterProvinceCommunitywise.class);

		Map<List<String>, String> isoCodeMapWithAlias = new HashMap<>();
		for (MasterProvinceCommunitywise province : provinceData) {
			if (province.getProvincealiasname() != null) {
				isoCodeMapWithAlias.put(province.getProvincealiasname(),
						province.getProvinceisocode2() != null && province.getProvinceisocode2() == ""
								? province.getProvinceisocode2()
								: province.getProvinceisocode());
			}
		}
		return isoCodeMapWithAlias;
	}

//	private List<CaseSetForService> fetchCaseListByIndicators(GetPDFDataByCommunityIdRequest request,
//			IndicatorQuestionMapping indicatorMap, Set<Long> userIds) {
//		GetIndicatorCountQuestionWiseRequest indicatorRequest = new GetIndicatorCountQuestionWiseRequest();
//		indicatorRequest.setCommunityId(request.getCommunityId());
//		indicatorRequest.setDateFilter(request.getDateFilter());
//		indicatorRequest.setLocationFilters(request.getLocationFilters());
//		indicatorRequest.setAssistedModelFlag(request.getAssistedModelFlag());
//		indicatorRequest.setIsIndexUser(request.getIsIndexUser());
//		indicatorRequest.setDataSourceFilter(request.getDataSourceFilter());
//		indicatorRequest.setServiceIds(request.getServiceIds());
//
//		Query query = guerywithFiltersforCase(indicatorRequest, userIds, new Query());
//		return getCaseListByIndicators(indicatorRequest, indicatorMap, query);
//	}

	private List<CaseSetForService> fetchCaseListByIndicators(
	        GetPDFDataByCommunityIdRequest request,
	        IndicatorQuestionMapping indicatorMap,
	        Set<Long> userIds) {

	   

	    Query baseQuery = guerywithFiltersforCase(
	            buildMinimalRequest(request),
	            userIds,
	            new Query()
	    );

	    return getCaseListByIndicatorsForHighChart(
	            buildMinimalRequest(request),
	            indicatorMap,
	            baseQuery
	    );
	}
	
	//adding the helper here
	private GetIndicatorCountQuestionWiseRequest buildMinimalRequest(
	        GetPDFDataByCommunityIdRequest request) {

	    GetIndicatorCountQuestionWiseRequest req =
	            new GetIndicatorCountQuestionWiseRequest();

	    req.setCommunityId(request.getCommunityId());
	    req.setDateFilter(request.getDateFilter());
	    req.setLocationFilters(request.getLocationFilters());
	    req.setAssistedModelFlag(request.getAssistedModelFlag());
	    req.setIsIndexUser(request.getIsIndexUser());
	    req.setDataSourceFilter(request.getDataSourceFilter());
	    req.setServiceIds(request.getServiceIds());
	    req.setProjectIds(request.getProjectIds());

	    return req;
	}


	//HighMap
	@Override
	//@Cacheable("cleargetUserLocationForHighChartByServiceIndicator")
	public Map<String,Map<String,List<Map<String, Long>>>> getUserLocationForHighChartByServiceIndicator(
			@Valid GetPDFDataByCommunityIdRequest getUserLocationByServiceQuestionIdRequest) {
		logger.info("CommunityServiceImpl - Inside getUserLocationForHighChartByServiceIndicator method");
		try {
			if (getUserLocationByServiceQuestionIdRequest.getCommunityId() != null) {
				Map<String,Map<String,List<Map<String, Long>>>> indicatorWiseResponse = new HashMap<>();
				if(getUserLocationByServiceQuestionIdRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(getUserLocationByServiceQuestionIdRequest.getCommunityId(),getUserLocationByServiceQuestionIdRequest.getRoleId()) && getUserLocationByServiceQuestionIdRequest.getIsDefaultFilters()) {
					GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getUserLocationByServiceQuestionIdRequest.getRoleId(),getUserLocationByServiceQuestionIdRequest.getCommunityId());
					FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
					JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
					if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
						filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,getUserLocationByServiceQuestionIdRequest.getCommunityId());
						if(filterCriteriaBasedOnLocations != null) {
							getUserLocationByServiceQuestionIdRequest.setLocationFilters(filterCriteriaBasedOnLocations);
						}
						else {
							getUserLocationByServiceQuestionIdRequest.setLocationFilters(null);
						}
					}
					if(globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getDateFilter()))
					{
						getUserLocationByServiceQuestionIdRequest.setDateFilter(globalFilters.getDateFilter());
					}
					if(globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData()))
					{
						getUserLocationByServiceQuestionIdRequest.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
					}
		        }
				else if(getUserLocationByServiceQuestionIdRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(getUserLocationByServiceQuestionIdRequest.getCommunityId(),getUserLocationByServiceQuestionIdRequest.getRoleId()) && !getUserLocationByServiceQuestionIdRequest.getIsDefaultFilters()) {
					GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getUserLocationByServiceQuestionIdRequest.getRoleId(),getUserLocationByServiceQuestionIdRequest.getCommunityId());
					if(!Objects.nonNull(getUserLocationByServiceQuestionIdRequest.getLocationFilters())) {
					FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
					JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
					if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
						filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,getUserLocationByServiceQuestionIdRequest.getCommunityId());
						if(filterCriteriaBasedOnLocations != null) {
							getUserLocationByServiceQuestionIdRequest.setLocationFilters(filterCriteriaBasedOnLocations);				
						}
						else {
							getUserLocationByServiceQuestionIdRequest.setLocationFilters(null);
						}
					}}
					boolean condition = !Objects.nonNull(getUserLocationByServiceQuestionIdRequest.getDateFilter()) && globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getDateFilter());
					if(condition) {
						getUserLocationByServiceQuestionIdRequest.setDateFilter(globalFilters.getDateFilter());
					}
					if(globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData()))
					{
						getUserLocationByServiceQuestionIdRequest.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
					}
		        }
				
				Query query= new Query();
				 if (getUserLocationByServiceQuestionIdRequest.getAssistedModelFlag() != null) {
		                if (getUserLocationByServiceQuestionIdRequest.getAssistedModelFlag()) {
		                    query.addCriteria(Criteria.where("healthWorkerId").ne(null)); 
		                } else {
		                    query.addCriteria(Criteria.where("healthWorkerId").is(null));
		                }
		            }
				Set<Long> userIds = new HashSet<>();
				if (nullCheckUserRegQuestions(getUserLocationByServiceQuestionIdRequest.getUserRegistrationFilterData())) {
					createCriteria(getUserLocationByServiceQuestionIdRequest
							.getUserRegistrationFilterData().getUserRegQuestionOptionData(),query);
					query.addCriteria(
							Criteria.where("communityId").is(getUserLocationByServiceQuestionIdRequest.getCommunityId()));
					query.fields().include("userId");
					userIds = mongoTemplate.find(query,
							UserAggregatedData.class).stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet());
				}
				IndicatorQuestionLinking indicatorQuestionLinking = new IndicatorQuestionLinking();
				if(getUserLocationByServiceQuestionIdRequest.getIndicatorQuestionsMapping()==null || getUserLocationByServiceQuestionIdRequest.getIndicatorQuestionsMapping().isEmpty())
				{
				query = new Query(Criteria.where("communityId").is(getUserLocationByServiceQuestionIdRequest.getCommunityId()));
				indicatorQuestionLinking = mongoTemplate.findOne(query, IndicatorQuestionLinking.class);
				}
				else
				{
					indicatorQuestionLinking.setIndicatorQuestionMapping(getUserLocationByServiceQuestionIdRequest.getIndicatorQuestionsMapping());
					
				}
				GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
				getIndicatorCountQuestionWiseRequest.setCommunityId(getUserLocationByServiceQuestionIdRequest.getCommunityId());
				getIndicatorCountQuestionWiseRequest.setDateFilter(getUserLocationByServiceQuestionIdRequest.getDateFilter());
				getIndicatorCountQuestionWiseRequest.setLocationFilters(getUserLocationByServiceQuestionIdRequest.getLocationFilters());
				
				if(null != indicatorQuestionLinking){
					
					Map<List<String>,String> isocodeMapwithAliasName = new HashMap<>();
					List<String> newISOCode = new ArrayList<>();
					//country
					if(getUserLocationByServiceQuestionIdRequest.getCountryLevelDrilldown()){
					Query countryQuery = new Query(
							Criteria.where("communityId").is(getUserLocationByServiceQuestionIdRequest.getCommunityId()));
					// .addCriteria(new
					// Criteria().orOperator(Criteria.where("provincealiasname").in(provinceLevel.keySet()),Criteria.where("provincename").in(provinceLevel.keySet())));
					List<MasterCountryCommunitywise> countryData = mongoTemplate.find(countryQuery,
							MasterCountryCommunitywise.class);

					for (MasterCountryCommunitywise country : countryData) {
						List<String> countryList = new ArrayList<String>();
						if (country != null && country.getCountryaliasname() != null
								&& country.getCountryaliasname().size() > 0) {
							for (int j = 0; j < country.getCountryaliasname().size(); j++) {
								countryList.add(country.getCountryaliasname().getString(j));
							}
						}
						isocodeMapwithAliasName.put(countryList,
								country.getCountryisocode2() != null ? country.getCountryisocode2()
										: country.getCountryisocode());
						newISOCode.add(country.getCountryisocode2() != null ? country.getCountryisocode2()
								: country.getCountryisocode());
					}
					logger.info("isocodeMapwithAliasName {}", isocodeMapwithAliasName);
				}
					
					
					//province 
					if(getUserLocationByServiceQuestionIdRequest.getProvinceLevelDrilldown()){
					Query provinceQuery = new Query(Criteria.where("communityId").is(getUserLocationByServiceQuestionIdRequest.getCommunityId()))
							.addCriteria(Criteria.where("isActive").is(true));
					// .addCriteria(new
					// Criteria().orOperator(Criteria.where("provincealiasname").in(provinceLevel.keySet()),Criteria.where("provincename").in(provinceLevel.keySet())));
					List<MasterProvinceCommunitywise> provinceData = mongoTemplate.find(provinceQuery,
							MasterProvinceCommunitywise.class);
					
					for(MasterProvinceCommunitywise province :provinceData)
					{
						List<String> provinceList = new ArrayList<String>();
						if(province != null && province.getProvincealiasname() !=null && province.getProvincealiasname().size()>0) {
							for(int j=0;j<province.getProvincealiasname().size();j++) {
								provinceList.add(province.getProvincealiasname().getString(j));					
							}
						}
						isocodeMapwithAliasName.put(provinceList,province.getProvinceisocode2()!=null ?province.getProvinceisocode2() : province.getProvinceisocode());
						newISOCode.add(province.getProvinceisocode2()!=null ?province.getProvinceisocode2() : province.getProvinceisocode());
					}
					
					}

					if(getUserLocationByServiceQuestionIdRequest.getDistrictLevelDrilldown()){
					Query districtQuery = new Query(Criteria.where("communityId")
							.is(getUserLocationByServiceQuestionIdRequest.getCommunityId()));
					// .addCriteria(new
					// Criteria().orOperator(Criteria.where("provincealiasname").in(provinceLevel.keySet()),Criteria.where("provincename").in(provinceLevel.keySet())));
					List<MasterDistrictCommunitywise> districtData = mongoTemplate.find(districtQuery,
							MasterDistrictCommunitywise.class);

					for(MasterDistrictCommunitywise district :districtData)
					{
						List<String> districtList = new ArrayList<String>();
						if(district != null && district.getDistrictaliasname() !=null && district.getDistrictaliasname().size()>0) {
							for(int j=0;j<district.getDistrictaliasname().size();j++) {
								districtList.add(district.getDistrictaliasname().getString(j));					
							}
						}
						isocodeMapwithAliasName.put(districtList,district.getDistrictisocode2()!= null ? district.getDistrictisocode2() : district.getDistrictisocode());
						newISOCode.add(district.getDistrictisocode2()!= null ? district.getDistrictisocode2() : district.getDistrictisocode());
					}
					logger.info("isocodeMapwithAliasName {}",isocodeMapwithAliasName);
					}

					for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
						Map<String,List<Map<String, Long>>> response = new HashMap<>();
						List<CaseSetForService> caseSetForServiceList = new ArrayList<>();
						List<String> newISOCodes = new ArrayList<>(newISOCode);
						query = new Query();
						query.fields().include("_id").include("userId").include("locationDetails").include("nearmeCaseIdDetails").include("createdDate").include("caseStatus");
						if(getUserLocationByServiceQuestionIdRequest.getDataSourceFilter() != null && getUserLocationByServiceQuestionIdRequest.getDataSourceFilter().getService() != null && !getUserLocationByServiceQuestionIdRequest.getDataSourceFilter().getService().isEmpty())
							getIndicatorCountQuestionWiseRequest.setDataSourceFilter(getUserLocationByServiceQuestionIdRequest.getDataSourceFilter());
						if(getUserLocationByServiceQuestionIdRequest.getServiceIds() != null && !getUserLocationByServiceQuestionIdRequest.getServiceIds().isEmpty())
							getIndicatorCountQuestionWiseRequest.setServiceIds(getUserLocationByServiceQuestionIdRequest.getServiceIds());
						getIndicatorCountQuestionWiseRequest.setAssistedModelFlag(getUserLocationByServiceQuestionIdRequest.getAssistedModelFlag());
						query = guerywithFiltersforCase(getIndicatorCountQuestionWiseRequest, userIds, query);
						caseSetForServiceList= getCaseListByIndicators(getIndicatorCountQuestionWiseRequest,indicatorMap,query);
						
						Map<String,Set<Long>> countryLevel = new HashMap<>();
						Map<String,Set<Long>> provinceLevel = new HashMap<>();
						Map<String,Set<Long>> districtLevel = new HashMap<>();
						Set<Long> userIdsList = new HashSet<>();
						
						for(CaseSetForService cases:caseSetForServiceList)
						{
							if (cases.getLocationDetails() != null && Objects.nonNull(cases.getLocationDetails())) {
								if(getUserLocationByServiceQuestionIdRequest.getCountryLevelDrilldown())
								{
									if (!countryLevel.containsKey(cases.getLocationDetails().getCountry())) {
										userIdsList = new HashSet<>();
										userIdsList.add(cases.getUserId());
										countryLevel.put(cases.getLocationDetails().getCountry(), userIdsList);
									} else {
										userIdsList = countryLevel.get(cases.getLocationDetails().getCountry());
										userIdsList.add(cases.getUserId());
										countryLevel.put(cases.getLocationDetails().getCountry(), userIdsList);
									}
									}
								if(getUserLocationByServiceQuestionIdRequest.getProvinceLevelDrilldown()) {
								if (!provinceLevel.containsKey(cases.getLocationDetails().getProvince())) {
									userIdsList = new HashSet<>();
									userIdsList.add(cases.getUserId());
									provinceLevel.put(cases.getLocationDetails().getProvince(), userIdsList);
								} else {
									userIdsList = provinceLevel.get(cases.getLocationDetails().getProvince());
									userIdsList.add(cases.getUserId());
									provinceLevel.put(cases.getLocationDetails().getProvince(), userIdsList);
								}
								}
								if(getUserLocationByServiceQuestionIdRequest.getDistrictLevelDrilldown())
								{
									if (!districtLevel.containsKey(cases.getLocationDetails().getDistrict())) {
										userIdsList = new HashSet<>();
										userIdsList.add(cases.getUserId());
										districtLevel.put(cases.getLocationDetails().getDistrict(), userIdsList);
									} else {
										userIdsList = districtLevel.get(cases.getLocationDetails().getDistrict());
										userIdsList.add(cases.getUserId());
										districtLevel.put(cases.getLocationDetails().getDistrict(), userIdsList);
									}
									}
								
							}

						}
						
						// Country Level
						countryLevelCounter(getUserLocationByServiceQuestionIdRequest, response, countryLevel,isocodeMapwithAliasName,newISOCodes);

						
						//Province Level
						provinceLevelCounter(getUserLocationByServiceQuestionIdRequest, response, provinceLevel,isocodeMapwithAliasName,newISOCodes);
						
						//District Level
						districtLevelCounter(getUserLocationByServiceQuestionIdRequest, response, districtLevel,isocodeMapwithAliasName,newISOCodes);
						indicatorWiseResponse.put(indicatorMap.getIndicatorId().toString(),response);
					}
					
			}
				
				
					return indicatorWiseResponse;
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

	private void countryLevelCounter(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
			Map<String, List<Map<String, Long>>> response, Map<String, Set<Long>> countryLevel, Map<List<String>, String> isocodeMapwithAliasName, List<String> newISOCode) {
		if(getPDFDataByCommunityIdRequest.getCountryLevelDrilldown())
		{
		
		List<Map<String, Long>> arrayCountry = new ArrayList<>();
		Map<String, Long> countryCounter = new HashMap<>();
	
		
		List<String> isocodeWithCases = new ArrayList<>();
		for(List<String> aliasName:isocodeMapwithAliasName.keySet())
		{
			for(String countryCase:countryLevel.keySet())
			{
				if(countryCase != null && aliasName.contains(countryCase))
						{
					countryCounter = new HashMap<>();
					countryCounter.put(isocodeMapwithAliasName.get(aliasName),
							(long) countryLevel.get(countryCase).size());
					arrayCountry.add(countryCounter);	
					isocodeWithCases.add(isocodeMapwithAliasName.get(aliasName));
						}
				
			}
			
		}
		
		newISOCode.removeAll(isocodeWithCases);
		for(String unRaisedIso:newISOCode)
		{
			countryCounter = new HashMap<>();
			countryCounter.put(unRaisedIso,0L);
			arrayCountry.add(countryCounter);	
		}
			response.put("CountryLevel",arrayCountry);
		}
	}

	private void provinceLevelCounter(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
			Map<String, List<Map<String, Long>>> response, Map<String, Set<Long>> provinceLevel, Map<List<String>, String> isocodeMapwithAliasName, List<String> newISOCode) {
		if(getPDFDataByCommunityIdRequest.getProvinceLevelDrilldown())
		{
		
		List<Map<String, Long>> arrayProvince = new ArrayList<>();
		Map<String, Long> provinceCounter = new HashMap<>();

		
	//	logger.info("isocodeMapwithAliasName {}",isocodeMapwithAliasName);
		List<String> isocodeWithCases = new ArrayList<>();
		for(List<String> aliasName:isocodeMapwithAliasName.keySet())
		{
			for(String provinceCase:provinceLevel.keySet())
			{
				if(provinceCase != null && aliasName.contains(provinceCase))
						{
					provinceCounter = new HashMap<>();
					provinceCounter.put(isocodeMapwithAliasName.get(aliasName),
							(long) provinceLevel.get(provinceCase).size());
					arrayProvince.add(provinceCounter);	
					isocodeWithCases.add(isocodeMapwithAliasName.get(aliasName));
						}
				
			}
			
		}
		
		newISOCode.removeAll(isocodeWithCases);
		for(String unRaisedIso:newISOCode)
		{
			provinceCounter = new HashMap<>();
			provinceCounter.put(unRaisedIso,0L);
			arrayProvince.add(provinceCounter);	
		}
			response.put("ProvinceLevel",arrayProvince);
		}
	}

	private void districtLevelCounter(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
			Map<String, List<Map<String, Long>>> response, Map<String, Set<Long>> districtLevel, Map<List<String>, String> isocodeMapwithAliasName, List<String> newISOCode) {
		if(getPDFDataByCommunityIdRequest.getDistrictLevelDrilldown())
		{
		
		List<Map<String, Long>> arrayDistrict = new ArrayList<>();
		Map<String, Long> districtCounter = new HashMap<>();

		List<String> isocodeWithCases = new ArrayList<>();
		for(List<String> aliasName:isocodeMapwithAliasName.keySet())
		{
			for(String districtCase:districtLevel.keySet())
			{
				if(districtCase != null && aliasName.contains(districtCase))
						{
					districtCounter = new HashMap<>();
					districtCounter.put(isocodeMapwithAliasName.get(aliasName),
							(long) districtLevel.get(districtCase).size());
					arrayDistrict.add(districtCounter);	
					isocodeWithCases.add(isocodeMapwithAliasName.get(aliasName));
						}
				
			}
			
		}
		
		newISOCode.removeAll(isocodeWithCases);
		for(String unRaisedIso:newISOCode)
		{
			districtCounter = new HashMap<>();
			districtCounter.put(unRaisedIso,0L);
			arrayDistrict.add(districtCounter);	
		}
			response.put("DistrictLevel",arrayDistrict);
		}
	}

	// Counter Specific Method
	public Long getCasesCountByIndicators(GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,
			IndicatorQuestionMapping indicatorMap, Query query) {
		Criteria combinedLocationCriteria = new Criteria();
		Criteria criteria = new Criteria();
		List<Criteria> allCriteria = new ArrayList<>();
		for (IndicatorQuestions questionIndicator : indicatorMap.getIndicatorQuestionList()) {

			indicatorQuestionQuery(allCriteria, questionIndicator);

		}

		criteria.orOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
		
		
		if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters())
		{
			Criteria locationCriteria = new Criteria();
			if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()));
				locationCriteria = new Criteria().orOperator(
		                Criteria.where("userRegLocationDetails").exists(true)
		                .and("userRegLocationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()),
		        Criteria.where("userRegLocationDetails").exists(false)
		                .and("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict())
		);
				
				combinedLocationCriteria.andOperator(criteria,locationCriteria);
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()));
				locationCriteria = new Criteria().orOperator(
		                Criteria.where("userRegLocationDetails").exists(true)
		                .and("userRegLocationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()),
		        Criteria.where("userRegLocationDetails").exists(false)
		                .and("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince())
		) ;
				combinedLocationCriteria.andOperator(criteria,locationCriteria);
				
			}
			else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()  && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry().isEmpty())
			{
//				query.addCriteria(Criteria.where("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()));
				
				locationCriteria = new Criteria().orOperator(
		                Criteria.where("userRegLocationDetails").exists(true)
		                .and("userRegLocationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()),
		        Criteria.where("userRegLocationDetails").exists(false)
		                .and("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry())
		);
				combinedLocationCriteria.andOperator(criteria,locationCriteria);
				
			}
			else
			{
				combinedLocationCriteria = criteria;
			}
			}
		else
		{
			combinedLocationCriteria = criteria;
		}
		combinedLocationCriteria.andOperator(Criteria.where("caseStatus.status").nin(Constants.DeclinedAndDeActivated));
		Long caseCount = 0L;
		if (!allCriteria.isEmpty()) {
			query.addCriteria(combinedLocationCriteria);
			caseCount = mongoTemplate.count(query, CaseSetForService.class);

		}
		return caseCount;
		
	}

	@Override
	public List<UserLoggedActivity> getUserActivityByDate(GetLoggedOutFlagRequest getLoggedOutFlagRequest) {
		Query query = new Query(Criteria.where("communityId").is(getLoggedOutFlagRequest.getCommunityId()).and("userId")
				.is(getLoggedOutFlagRequest.getUserId()));
		query.with(Sort.by(Direction.DESC, "createdDate"));
		return mongoTemplate.find(query, UserLoggedActivity.class);

	}
	@Override
	public Community save(Community community) {
		// Delete data from redis
		redisKeyUtils.delete(RedisKeyUtils.COMMUNITY_CHANNEL_CONFIGURATION_KEY,community.getId());
		redisKeyUtils.delete(RedisKeyUtils.COMMUNITY_KEY,community.getId());
		redisKeyUtils.delete(RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY,community.getId());
		return communityRepository.save(community);
	}

	@Override
	public String removeMobileCacheData(String communityId) {
		redisKeyUtils.delete(RedisKeyUtils.MOBILE_KEY,communityId);
		return "Data removed from Cache";
	}
	@Override
	public void setUserLoggedOut(String communityId, Long userId, Date loggedIn, String userName, Date createdDate) {

		asyncServiceImpl.asyncSetUserLoggedOut(communityId, userId, userName, loggedIn, createdDate);

	}

	@Override
	public String addHybridLocationComponent(@Valid AddHybridLocationComponentRequest addHybridLocationComponentRequest,
			UserDTO userDTO) {
		try {
			if(addHybridLocationComponentRequest != null) {
				if(addHybridLocationComponentRequest.getId() != null) {
					String flagForLocation = checkLocationUpdate(addHybridLocationComponentRequest,addHybridLocationComponentRequest.getCommunityId());
					if("Success".equalsIgnoreCase(flagForLocation)) {
						HybridLocationComponent hybridLocationComponent = new HybridLocationComponent(addHybridLocationComponentRequest.getId(),
								addHybridLocationComponentRequest.getCommunityId(),addHybridLocationComponentRequest.getHybridLocationComponentName(),addHybridLocationComponentRequest.getLocationFilters(),
								addHybridLocationComponentRequest.getUserRegistrationQuestionOptionData(), addHybridLocationComponentRequest.getComponentData(),addHybridLocationComponentRequest.getIsActive(),new Date(),new Date());
						hybridLocationComponentRepository.save(hybridLocationComponent);
					}else {
						return flagForLocation;
					}
				}else {
					String flagForLocation = checkLocationUpdate(addHybridLocationComponentRequest,addHybridLocationComponentRequest.getCommunityId());
					if("Success".equalsIgnoreCase(flagForLocation)) {
						HybridLocationComponent hybridLocationComponent = new HybridLocationComponent(SequenceGenerator.generateSequence(HybridLocationComponent.SEQUENCE_NAME),
								addHybridLocationComponentRequest.getCommunityId(),addHybridLocationComponentRequest.getHybridLocationComponentName(),addHybridLocationComponentRequest.getLocationFilters(),
								addHybridLocationComponentRequest.getUserRegistrationQuestionOptionData(), addHybridLocationComponentRequest.getComponentData(),addHybridLocationComponentRequest.getIsActive(),new Date(),new Date());
						hybridLocationComponentRepository.save(hybridLocationComponent);
					}else {
						return flagForLocation;
					}
				}
				return "Data Saved";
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
	public GetHybridLocationComponentResponse getHybridLocationComponent(
			@Valid GetHybridLocationComponentRequest getHybridLocationComponentRequest, UserDTO userDTO) {
		try {
			GetHybridLocationComponentResponse getHybridLocationComponentResponse = new GetHybridLocationComponentResponse();
			List<HybridLocationComponent> hybridLocationComponentList = new ArrayList<>();
			if(getHybridLocationComponentRequest != null) {
				if(getHybridLocationComponentRequest.getCommunityId() != null && Objects.isNull(getHybridLocationComponentRequest.getId())){
					if(getHybridLocationComponentRequest.getProvinceName() != null && getHybridLocationComponentRequest.getDistrictName() != null)
						hybridLocationComponentList = hybridLocationComponentRepository.findByCommunityIdAndLocationFilters_ProvinceInAndLocationFilters_DistrictInAndIsActiveTrue(getHybridLocationComponentRequest.getCommunityId(),getHybridLocationComponentRequest.getProvinceName(),getHybridLocationComponentRequest.getDistrictName());
					else
						hybridLocationComponentList = hybridLocationComponentRepository.findByCommunityIdAndIsActiveTrue(getHybridLocationComponentRequest.getCommunityId());
					getHybridLocationComponentResponse.setHybridLocationComponentList(hybridLocationComponentList);
				}else if(getHybridLocationComponentRequest.getCommunityId() != null && Objects.nonNull(getHybridLocationComponentRequest.getId())) {
					hybridLocationComponentList = hybridLocationComponentRepository.findByIdAndCommunityIdAndIsActiveTrue(getHybridLocationComponentRequest.getId(),getHybridLocationComponentRequest.getCommunityId());
					getHybridLocationComponentResponse.setHybridLocationComponentList(hybridLocationComponentList);
				}
				return getHybridLocationComponentResponse;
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
	
	private String checkLocationUpdate(AddHybridLocationComponentRequest addHybridLocationComponentRequest,String communityId) {
		String returnData = null;
		try {
			if(addHybridLocationComponentRequest.getLocationFilters() != null) {
				Query query = new Query(Criteria.where("communityId").is(communityId));
				if (null != addHybridLocationComponentRequest.getLocationFilters().getDistrict() && addHybridLocationComponentRequest.getLocationFilters().getDistrict().size()>0  && !"".equalsIgnoreCase(addHybridLocationComponentRequest.getLocationFilters().getDistrict().get(0))) {
					query.addCriteria(Criteria.where("locationFilters.district").in(addHybridLocationComponentRequest.getLocationFilters().getDistrict()));
					if(addHybridLocationComponentRequest.getId()!=null)
					{
						query.addCriteria(Criteria.where("_id").ne(addHybridLocationComponentRequest.getId()));
					}
					if (mongoTemplate.exists(query, HybridLocationComponent.class)) {
						returnData = "District Already Exists Please Update";
					}else {
						returnData = "Success";
					}
					
				} else if (null != addHybridLocationComponentRequest.getLocationFilters().getProvince() && addHybridLocationComponentRequest.getLocationFilters().getProvince().size()>0  && !"".equalsIgnoreCase(addHybridLocationComponentRequest.getLocationFilters().getProvince().get(0))) {
					query.addCriteria(Criteria.where("locationFilters.province").in(addHybridLocationComponentRequest.getLocationFilters().getProvince()));
					if(addHybridLocationComponentRequest.getId()!=null)
					{
						query.addCriteria(Criteria.where("_id").ne(addHybridLocationComponentRequest.getId()));
					}
					if (mongoTemplate.exists(query, HybridLocationComponent.class)) {
						returnData = "Province Already Exists Please Update";
					}else {
						returnData = "Success";
					}
				} else if (null != addHybridLocationComponentRequest.getLocationFilters().getCountry()) {
					query.addCriteria(Criteria.where("locationFilters.country").in(addHybridLocationComponentRequest.getLocationFilters().getCountry()));
					if(addHybridLocationComponentRequest.getId()!=null)
					{
						query.addCriteria(Criteria.where("_id").is(addHybridLocationComponentRequest.getId()));
					}
					if (mongoTemplate.exists(query, HybridLocationComponent.class)) {
						returnData = "Country Already Exists Please Update";
					}else {
						returnData = "Success";
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return returnData;
	}

	@Override
	public String addMandEJson(GetMandERequest getMandERequest)
	{
		MandE mandE;
		if(Objects.nonNull(getMandERequest))
		{
		if(getMandERequest.getId()!=null&&getMandERequest.getId()!=0)
		{

			mandE=new MandE(getMandERequest.getId(),getMandERequest.getCommunityId(),getMandERequest.getJsonObject(),
				getMandERequest.getLocationDetails(),getMandERequest.getCreatedDate(),new Date());
			if(!mandERepository.existsById(getMandERequest.getId()))
					{
				return "Update Id not found";
					}

			mandERepository.save(mandE);
			return "Updated succesfully";
			}
		else
		{
			mandE=new MandE(SequenceGenerator.generateSequence(MandE.SEQUENCE_NAME),getMandERequest.getCommunityId(),getMandERequest.getJsonObject(),
					getMandERequest.getLocationDetails(),new Date(),new Date());
			if(mandERepository.existsByCommunityId(getMandERequest.getCommunityId()))
			{
			return "community already Exist!";
			}
				mandERepository.save(mandE);
			return "added successfully";
		}
		}
		else
		{
			throw new InternalServerException();
		}

	}

	@Override
	public List<MandE> getMandEdata()
	{
		List<MandE> mAndEList= mandERepository.findAll();
		if(mAndEList.size()<0)
		{
			throw new BadRequestException(ErrorMessages.NO_DATA_FOUND);
		}
		return mAndEList;


	}
	@Override
	public List<MandE> getMandEdataBycommunityId(GetMandERequest getMandERequest)
	{

		if(getMandERequest.getCommunityId()!=null)
	{
			List<MandE> mandEList=mandERepository.findByCommunityId(getMandERequest.getCommunityId());
			if(mandEList.size()<0)
			{
				throw new BadRequestException(ErrorMessages.NO_DATA_FOUND);
			}
			return mandEList;

	}
		else
		{
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		}


	}



	@Override
	public Community findCommunityByCommunityId(String community) {
		Optional<Community> dbData = communityRepository.findById(community);
		return dbData.orElse(null);
	}

	@Override
	public boolean isCache(String communityId) {
		Community community = findCommunityByCommunityId(communityId);
		if (Objects.nonNull(community)){
			return community.getFromCache();
		}
		throw new BadRequestException("Community details no found for the " + communityId + "ID");
	}

	@Override
	public CacheDTO cacheValidate(String communityId) {
		Community community = findCommunityByCommunityId(communityId);
		if (Objects.nonNull(community)){
			return new CacheDTO(communityId,community.getCacheProvider(),community.getFromCache());
		}
		throw new BadRequestException("Community details no found for the " + communityId + "ID");
	}

	public List<Criteria> criteriaswithFilters(GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,
											   Set<Long> users, Query query) {
		Query criteriaQuery = new Query();
			List<Criteria> criterias = new ArrayList<>();
			criterias.add(Criteria.where("communityId").is(getIndicatorCountQuestionWiseRequest.getCommunityId()));
			criterias.add(Criteria.where("isActive").is(true));
			if(users!=null && !users.isEmpty())
			{
			if( !getIndicatorCountQuestionWiseRequest.getUserCollectionCheck())
			criterias.add(Criteria.where("userId").in(users));
			else
			criterias.add(Criteria.where("_id").in(users));
			}
			
			if(null != getIndicatorCountQuestionWiseRequest.getDateFilter()
			&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom()
			&& null != getIndicatorCountQuestionWiseRequest.getDateFilter().getTo())
			{
			criterias.add(Criteria.where("createdDate").gte(getIndicatorCountQuestionWiseRequest.getDateFilter().getFrom()).lte(getIndicatorCountQuestionWiseRequest.getDateFilter().getTo()));
			}
			
			 if (getIndicatorCountQuestionWiseRequest.getAssistedModelFlag() != null) {
			        if (getIndicatorCountQuestionWiseRequest.getAssistedModelFlag()) {
			            criterias.add(Criteria.where("healthWorkerId").ne(null)); 
			        } else {
			            criterias.add(Criteria.where("healthWorkerId").is(null));  
			        }
			    }
			 
			
			 if(getIndicatorCountQuestionWiseRequest.getIsIndexUser() != null) {
					if(getIndicatorCountQuestionWiseRequest.getIsIndexUser()){
						criterias.add(Criteria.where("isIndexUser").is(true));
					}else {
						criterias.add(Criteria.where("isIndexUser").is(false));
					}
				}
			
			if( !getIndicatorCountQuestionWiseRequest.getUserCollectionCheck()) {
			if(getIndicatorCountQuestionWiseRequest.getNearmeFilters()!=null && !getIndicatorCountQuestionWiseRequest.getNearmeFilters().isEmpty())
			{
			criterias.add(Criteria.where("nearmeCaseIdDetails._id").in(getIndicatorCountQuestionWiseRequest.getNearmeFilters()));
			}
			
			if(getIndicatorCountQuestionWiseRequest.getServiceIds()!=null && !getIndicatorCountQuestionWiseRequest.getServiceIds().isEmpty())
			{
			criterias.add(Criteria.where("serviceId").in(getIndicatorCountQuestionWiseRequest.getServiceIds()));
			}

			if (getIndicatorCountQuestionWiseRequest.getProjectIds() != null
					&& !getIndicatorCountQuestionWiseRequest.getProjectIds().isEmpty()) {
				criterias.add(Criteria.where("projectIds").in(getIndicatorCountQuestionWiseRequest.getProjectIds()));
			}
			
			
			if(getIndicatorCountQuestionWiseRequest.getDataSourceFilter() != null && getIndicatorCountQuestionWiseRequest.getDataSourceFilter().getService() != null && !getIndicatorCountQuestionWiseRequest.getDataSourceFilter().getService().isEmpty()) {
				criterias.add(Criteria.where("dataSourceId").in(getIndicatorCountQuestionWiseRequest.getDataSourceFilter()));
			   }		
			
			
			if(getIndicatorCountQuestionWiseRequest.getCaseStatusFilter()!=null && !getIndicatorCountQuestionWiseRequest.getCaseStatusFilter().isEmpty())
			{
			criterias.add(Criteria.where("caseStatus.status").in(getIndicatorCountQuestionWiseRequest.getCaseStatusFilter()));
			}
			
			criterias.add(Criteria.where("caseStatus.status").nin(Constants.DeclinedAndDeActivated));
			}
			return criterias;
			}

			public Criteria getCriteriaForCasesCountByIndicators(
			GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,
			IndicatorQuestionMapping indicatorMap, Query query) {
				Criteria combinedLocationCriteria = new Criteria();
				Criteria criteria = new Criteria();
				List<Criteria> allCriteria = new ArrayList<>();
				if(indicatorMap.getIndicatorQuestionList()!= null && !indicatorMap.getIndicatorQuestionList().isEmpty()) {
				for (IndicatorQuestions questionIndicator : indicatorMap.getIndicatorQuestionList()) {

					indicatorQuestionQuery(allCriteria, questionIndicator);

				}

				criteria.orOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));

				}
				if(indicatorMap.getIndicatorQuestionList()!= null && !indicatorMap.getIndicatorQuestionList().isEmpty() &&
						null != getIndicatorCountQuestionWiseRequest.getLocationFilters())
				{
					Criteria locationCriteria = new Criteria();
					if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict().isEmpty() )
					{
//						query.addCriteria(Criteria.where("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()));
						locationCriteria = new Criteria().orOperator(
				                Criteria.where("userRegLocationDetails").exists(true)
				                .and("userRegLocationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()),
				        Criteria.where("userRegLocationDetails").exists(false)
				                .and("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict())
				);

						combinedLocationCriteria.andOperator(criteria,locationCriteria);
					}
					else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince().isEmpty())
					{
//						query.addCriteria(Criteria.where("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()));
						locationCriteria = new Criteria().orOperator(
				                Criteria.where("userRegLocationDetails").exists(true)
				                .and("userRegLocationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()),
				        Criteria.where("userRegLocationDetails").exists(false)
				                .and("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince())
				) ;
						combinedLocationCriteria.andOperator(criteria,locationCriteria);

					}
					else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry() && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry().isEmpty())
					{
//						query.addCriteria(Criteria.where("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()));

						locationCriteria = new Criteria().orOperator(
				                Criteria.where("userRegLocationDetails").exists(true)
				                .and("userRegLocationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()),
				        Criteria.where("userRegLocationDetails").exists(false)
				                .and("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry())
				);
						combinedLocationCriteria.andOperator(criteria,locationCriteria);

					}
					else
					{
						combinedLocationCriteria = criteria;
					}
					}
				else
				{
					combinedLocationCriteria = criteria;
				}
				
				Long caseCount = 0L;
				if (!allCriteria.isEmpty()) {
					//query.addCriteria(combinedLocationCriteria);
					//caseCount = mongoTemplate.count(query, CaseSetForService.class);

				}
				return combinedLocationCriteria;


			}
			
			
			
			public Criteria criteriaGetAllCasesforIndicator(
					GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest,
					IndicatorQuestionLinking indicators) {
				Criteria combinedLocationCriteria = new Criteria();
				Criteria criteria = new Criteria();
				Criteria statusCriteria = Criteria.where("caseStatus.status")
						.nin(Constants.DeclinedAndDeActivated);
				List<Criteria> allCriteria = new ArrayList<>();
				for (IndicatorQuestionMapping indicatorMap : indicators.getIndicatorQuestionMapping()) {
					for (IndicatorQuestions questionIndicator : indicatorMap.getIndicatorQuestionList()) {

						indicatorQuestionQuery(allCriteria, questionIndicator);

					}
				}

				criteria.orOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
				if (null != getIndicatorCountQuestionWiseRequest.getLocationFilters()) {
					Criteria locationCriteria = new Criteria();
					if (null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()
							&& !getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict().isEmpty()) {
//						query.addCriteria(Criteria.where("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()));
						locationCriteria = new Criteria().orOperator(
								Criteria.where("userRegLocationDetails").exists(true)
										.and("userRegLocationDetails.district")
										.in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()),
								Criteria.where("userRegLocationDetails").exists(false).and("locationDetails.district")
										.in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()));

						combinedLocationCriteria = new Criteria()
								.andOperator(criteria, locationCriteria, statusCriteria);
					} else if (null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()
							&& !getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince().isEmpty()) {
//						query.addCriteria(Criteria.where("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()));
						locationCriteria = new Criteria().orOperator(
								Criteria.where("userRegLocationDetails").exists(true)
										.and("userRegLocationDetails.province")
										.in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()),
								Criteria.where("userRegLocationDetails").exists(false).and("locationDetails.province")
										.in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()));
						combinedLocationCriteria = new Criteria()
								.andOperator(criteria, locationCriteria, statusCriteria);

					} else if (null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()
							&& !getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry().isEmpty()) {
//						query.addCriteria(Criteria.where("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()));

						locationCriteria = new Criteria().orOperator(
								Criteria.where("userRegLocationDetails").exists(true)
										.and("userRegLocationDetails.country")
										.in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()),
								Criteria.where("userRegLocationDetails").exists(false).and("locationDetails.country")
										.in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()));
						combinedLocationCriteria = new Criteria()
								.andOperator(criteria, locationCriteria, statusCriteria);

					} else {
						combinedLocationCriteria = new Criteria().andOperator(criteria, statusCriteria);
					}
				} else {
					combinedLocationCriteria = new Criteria().andOperator(criteria, statusCriteria);
				}
				return combinedLocationCriteria;

			}

			public void indicatorQuestionQuery(List<Criteria> allCriteria, IndicatorQuestions questionIndicator) {
				if(questionIndicator.getSelectedOptions()!=null && !questionIndicator.getSelectedOptions().isEmpty()) {
				if (questionIndicator.getParentQuestionId() != null
						&& questionIndicator.getParentQuestionId() == 0) {
					allCriteria.add(Criteria.where("questionResponse")
							.elemMatch(Criteria.where("_id").in(questionIndicator.getQuestionId())
									.and("response.value").in(questionIndicator.getSelectedOptions())));
				} else {
					allCriteria.add(Criteria.where("questionResponse.dependentQuestionResponse")
							.elemMatch(Criteria.where("_id").in(questionIndicator.getQuestionId())
									.and("response.value").in(questionIndicator.getSelectedOptions())));
				}
				}
				else
				{
					if (questionIndicator.getParentQuestionId() != null
							&& questionIndicator.getParentQuestionId() == 0) {
						allCriteria.add(Criteria.where("questionResponse._id").in(questionIndicator.getQuestionId()));
					} else {
						allCriteria.add(Criteria.where("questionResponse.dependentQuestionResponse._id").in(questionIndicator.getQuestionId()));
					}
					
					
				}
			}
			
			public void indicatorQuestionQueryTopIndicators(
			        List<Criteria> questionWiseCriteria,
			        IndicatorQuestions questionIndicator,
			        List<Criteria> allIndicators,
			        List<Criteria> top3Indicator,
			        List<Criteria> top5Indicator,
			        boolean checkTop3,
			        boolean checkTop5) {

			    if (questionIndicator.getQuestionId() == null) {
			        return; // Exit early if question ID is null
			    }

			    boolean hasSelectedOptions = questionIndicator.getSelectedOptions() != null 
			            && !questionIndicator.getSelectedOptions().isEmpty();
			    boolean isParentQuestion = questionIndicator.getParentQuestionId() != null 
			            && questionIndicator.getParentQuestionId() == 0;

			    String basePath = isParentQuestion ? "questionResponse" : "questionResponse.dependentQuestionResponse";

			    if (hasSelectedOptions) {
			        Criteria baseCriteria = Criteria.where(basePath)
			                .elemMatch(Criteria.where("_id").in(questionIndicator.getQuestionId())
			                        .and("response.value").in(questionIndicator.getSelectedOptions()));

			        addCriteriaToLists(baseCriteria, questionWiseCriteria, allIndicators, top3Indicator, top5Indicator, checkTop3, checkTop5);
			    } else {
			        Criteria baseCriteria = Criteria.where(basePath + "._id").in(questionIndicator.getQuestionId());

			        addCriteriaToLists(baseCriteria, questionWiseCriteria, allIndicators, top3Indicator, top5Indicator, checkTop3, checkTop5);
			    }
			}

			private void addCriteriaToLists(
			        Criteria criteria,
			        List<Criteria> questionWiseCriteria,
			        List<Criteria> allIndicators,
			        List<Criteria> top3Indicator,
			        List<Criteria> top5Indicator,
			        boolean checkTop3,
			        boolean checkTop5) {

			    questionWiseCriteria.add(criteria);
			    allIndicators.add(criteria);

			    if (checkTop3) {
			        top3Indicator.add(criteria);
			    }
			    if (checkTop5) {
			        top5Indicator.add(criteria);
			    }
			}

			
			public void indicatorQuestionQueryAllIndicators(List<Criteria> allCriteria, IndicatorQuestions questionIndicator) {
				if(questionIndicator.getSelectedOptions()!=null && !questionIndicator.getSelectedOptions().isEmpty()) {
				if (questionIndicator.getParentQuestionId() != null
						&& questionIndicator.getParentQuestionId() == 0) {
					allCriteria.add(Criteria.where("questionResponse")
							.elemMatch(Criteria.where("_id").in(questionIndicator.getQuestionId())
									.and("response.value").in(questionIndicator.getSelectedOptions())));
				} else {
					allCriteria.add(Criteria.where("questionResponse.dependentQuestionResponse")
							.elemMatch(Criteria.where("_id").in(questionIndicator.getQuestionId())
									.and("response.value").in(questionIndicator.getSelectedOptions())));
				}
				}
				else
				{
					if (questionIndicator.getParentQuestionId() != null
							&& questionIndicator.getParentQuestionId() == 0) {
						allCriteria.add(Criteria.where("questionResponse._id").in(questionIndicator.getQuestionId()));
					} else {
						allCriteria.add(Criteria.where("questionResponse.dependentQuestionResponse._id").in(questionIndicator.getQuestionId()));
					}
					
					
				}
			}
			
			
			public Criteria getCriteriaBasedonIndicatorForCaseIds(IndicatorQuestionMapping indicatorMap) {
				Criteria criteria = new Criteria();
				List<Criteria> allCriteria = new ArrayList<>();
				if(indicatorMap.getIndicatorQuestionList()!= null && !indicatorMap.getIndicatorQuestionList().isEmpty()) {
				for (IndicatorQuestions questionIndicator : indicatorMap.getIndicatorQuestionList()) {

					indicatorQuestionQuery(allCriteria, questionIndicator);

				}
				
				criteria.orOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
				criteria.andOperator(Criteria.where("caseStatus.status").nin(Constants.DeclinedAndDeActivated));
				}
				return criteria;


			}

			@Override
			public Map<String, Long> getTBPeopleCount(GetPDFDataByCommunityIdRequest getIndicatorCountQuestionWiseRequest) {
			    try {
			        Map<String, Long> countResponse = new HashMap<>();
			        Set<Long> existingFilteredUser = new HashSet<>();

			        if (getIndicatorCountQuestionWiseRequest.getRoleId() != null &&
			            roleSpecificContentRepository.existsByCommunityIdAndRoleId(
			                getIndicatorCountQuestionWiseRequest.getCommunityId(),
			                getIndicatorCountQuestionWiseRequest.getRoleId())) {

			            GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(
			                getIndicatorCountQuestionWiseRequest.getRoleId(),
			                getIndicatorCountQuestionWiseRequest.getCommunityId()
			            );

			            if (getIndicatorCountQuestionWiseRequest.getIsDefaultFilters()) {
			                applyDefaultFilters(globalFilters, getIndicatorCountQuestionWiseRequest);
			            } else {
			                applyCustomFilters(globalFilters, getIndicatorCountQuestionWiseRequest, existingFilteredUser);
			            }
			        }

			        Map<String, List<String>> selectedOptions = new HashMap<>();
			        Map<String, String> registrationQuestionNameId = getTPTIndicatorQuestion(getIndicatorCountQuestionWiseRequest, selectedOptions);

			        logger.info("Selected Options: {}, Registration Question Name ID: {}", selectedOptions, registrationQuestionNameId);

			        // Fetch user IDs based on criteria
			        Set<Long> userIds = fetchUserIds(getIndicatorCountQuestionWiseRequest, existingFilteredUser);

			        // Handle TB-related metrics
			        processTBMetrics(registrationQuestionNameId, getIndicatorCountQuestionWiseRequest, userIds, selectedOptions, countResponse);

			        return countResponse;
			    } catch (BaseException e) {
			        logger.error(e);
			        throw e;
			    } catch (Exception e) {
			        logger.error(e);
			        throw new InternalServerException();
			    }
			}

			public void applyDefaultFilters(GlobalFilters globalFilters, GetPDFDataByCommunityIdRequest request) {
			    if (globalFilters != null) {
			        if (globalFilters.getGeoLocationFilter() != null && !globalFilters.getGeoLocationFilter().isEmpty()) {
			            FilterCriteriaBasedOnLocations locationFilters = setLocationBasedData(globalFilters.getGeoLocationFilter(), request.getCommunityId());
			            request.setLocationFilters(locationFilters != null ? locationFilters : null);
			        }
			        if (globalFilters.getDateFilter() != null) {
			            request.setDateFilter(globalFilters.getDateFilter());
			        }
			        if (globalFilters.getUserRegistrationFilterData() != null) {
			            request.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
			        }
			    }
			}

			public void applyCustomFilters(GlobalFilters globalFilters, GetPDFDataByCommunityIdRequest request, Set<Long> existingFilteredUser) {
			    if (globalFilters != null) {
			        if (!Objects.nonNull(request.getLocationFilters()) && globalFilters.getGeoLocationFilter() != null && !globalFilters.getGeoLocationFilter().isEmpty()) {
			            FilterCriteriaBasedOnLocations locationFilters = setLocationBasedData(globalFilters.getGeoLocationFilter(), request.getCommunityId());
			            request.setLocationFilters(locationFilters != null ? locationFilters : null);
			        }

			        if (!Objects.nonNull(request.getDateFilter()) && globalFilters.getDateFilter() != null) {
			            request.setDateFilter(globalFilters.getDateFilter());
			        }

			        if (globalFilters.getUserRegistrationFilterData() != null) {
			            Query query = new Query();
			            if (nullCheckUserRegQuestions(globalFilters.getUserRegistrationFilterData())) {
			                createCriteria(globalFilters.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
			                query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
			                query.fields().include("userId");
			                existingFilteredUser.addAll(
			                    mongoTemplate.find(query, UserAggregatedData.class).stream()
			                        .map(UserAggregatedData::getUserId).collect(Collectors.toSet())
			                );
			            }
			        }
			    }
			}

			public Set<Long> fetchUserIds(GetPDFDataByCommunityIdRequest request, Set<Long> existingFilteredUser) {
			    Set<Long> userIds = new HashSet<>();
			    Query query = new Query();

			    if (nullCheckUserRegQuestions(request.getUserRegistrationFilterData())) {
			        createCriteria(request.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
			        query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
			        if (!existingFilteredUser.isEmpty()) {
			            query.addCriteria(Criteria.where("userId").in(existingFilteredUser));
			        }
			        query.fields().include("userId");
			        userIds.addAll(
			            mongoTemplate.find(query, UserAggregatedData.class).stream()
			                .map(UserAggregatedData::getUserId).collect(Collectors.toSet())
			        );
			    }

			    if (userIds.isEmpty()) {
			        userIds = existingFilteredUser;
			    }

			    return userIds;
			}

			public void processTBMetrics(Map<String, String> registrationQuestionNameId, GetPDFDataByCommunityIdRequest request,
			                              Set<Long> userIds, Map<String, List<String>> selectedOptions, Map<String, Long> countResponse) {
			    List<String> tbMetrics = Arrays.asList(
			        "Confirmed TB cases",
			        "Children below 5 years age",
			        "Children between 5 - 15 years age",
			        "Children below 5 years old who are not initiated on TPT"
			    );

			    for (String metric : tbMetrics) {
			        try {
			            String tbUsers = registrationQuestionNameId.get(metric);
			            if (tbUsers == null) {
			                countResponse.put(metric, 0L);
			                continue;
			            }

			            String[] arrOfStr = tbUsers.split("_");
			            GetIndicatorCountQuestionWiseRequest metricRequest = new GetIndicatorCountQuestionWiseRequest();
			            metricRequest.setCommunityId(request.getCommunityId());
			            metricRequest.setRegistrationQuestionId(Long.parseLong(arrOfStr[0]));
			            metricRequest.setDateFilter(request.getDateFilter());
			            metricRequest.setLocationFilters(request.getLocationFilters());
			            metricRequest.setIsParentCheck("true".equalsIgnoreCase(arrOfStr[1]));

			            countResponse.put(metric, countfoTPT(metricRequest, userIds, selectedOptions.get(metric)));
			        } catch (Exception ex) {
			            countResponse.put(metric, 0L);
			            logger.error("Exception while processing {}: {}", metric, ex);
			        }
			    }
			}

			
			public long countfoTPT(
					GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest, Set<Long> userIds,List<String> selectedOption) {
				try {
					Set<Long> users = new HashSet<>();
					Query query = new Query(Criteria.where("communityId").is(getIndicatorCountQuestionWiseRequest.getCommunityId()));
							//.addCriteria(Criteria.where("isActive").is(true))
					if(getIndicatorCountQuestionWiseRequest.getIsParentCheck())
					{
							query.addCriteria(Criteria.where("registrationInfoList.registrationInfo")
									.elemMatch(Criteria.where("questionId").is(getIndicatorCountQuestionWiseRequest.getRegistrationQuestionId()).and("response").in(selectedOption)));
					}else
					{
						query.addCriteria(Criteria.where("registrationInfoList.registrationInfo.dependentQuestionsList")
								.elemMatch(Criteria.where("questionId").is(getIndicatorCountQuestionWiseRequest.getRegistrationQuestionId()).and("response").in(selectedOption)));
					}
					//.addCriteria(Criteria.where("registrationInfoList.registrationInfo.questionId").is(getIndicatorCountQuestionWiseRequest.getRegistrationQuestionId()));
					query.fields().include("userId");	
					List<UserRegistrationInfo> userRegistrationInfo = mongoTemplate.find(query, UserRegistrationInfo.class);
					if(userIds!=null && !userIds.isEmpty())
					{
						for(Long filterUsers:userIds) {
						for(UserRegistrationInfo userData:userRegistrationInfo)
						{
							if(userData.getUserId().equals(filterUsers))
								users.add(userData.getUserId());
						}
						}
					}
					else {
						for(UserRegistrationInfo userData:userRegistrationInfo)
						{
							users.add(userData.getUserId());
						}
					}
					getIndicatorCountQuestionWiseRequest.setUserCollectionCheck(true);
					if(!userRegistrationInfo.isEmpty()) {
					query = guerywithFiltersforUsers(getIndicatorCountQuestionWiseRequest, users, new Query());	
					logger.info("Final User Query: {}", query);   // for query
					return mongoTemplate.count(query, User.class);
					}

					return 0;
				}
				catch (BaseException e) {
					logger.error(e); 
					throw e;

				} catch (Exception e) {
					logger.error(e);
					throw new InternalServerException();
				}
			}

			private Map<String, String> getTPTIndicatorQuestion(
					GetPDFDataByCommunityIdRequest getIndicatorCountQuestionWiseRequest, Map<String,List<String>> selectedOptions) {
				Query query = new Query(Criteria.where("communityId").is(getIndicatorCountQuestionWiseRequest.getCommunityId()));
				UserIndicatorQuestionLinking userIndicatorQuestions=  mongoTemplate.findOne(query, UserIndicatorQuestionLinking.class);
				Map<String,String> registrationQuestionNameId = new HashMap<>();
				if(null != userIndicatorQuestions)
				{
				List<UserIndicatorQuestionMapping> indicatorsList = userIndicatorQuestions.getUserIndicatorQuestionMapping();

				for (UserIndicatorQuestionMapping indicator : indicatorsList) {

					List<UserIndicatorQuestions> indicatorsQuestions = indicator.getIndicatorQuestionList();
					
					for (UserIndicatorQuestions questions : indicatorsQuestions) {
						if (questions.getParentQuestionId() == 0) {
							registrationQuestionNameId.put(indicator.getIndicatorName(), questions.getQuestionId()+ "_"+"true");
							selectedOptions.put(indicator.getIndicatorName(),questions.getSelectedOptions());
						} else {
							registrationQuestionNameId.put(indicator.getIndicatorName(), questions.getSubQuestionId() +"_"+ "false");
							selectedOptions.put(indicator.getIndicatorName(),questions.getSelectedOptions());
						}
						break;

					}

				}
				}
				return registrationQuestionNameId;

			}

			
			@Override
			public JSONObject assistedModelUserLogin(AssistedModelLoginRequest loginRequest) {
				JSONObject response = new JSONObject();
				Query query = new Query();
				createUserCriteria(loginRequest.getRegistrationQuestions(), query);
				if (loginRequest.getUserId() != null) {
					query.addCriteria(Criteria.where("userId").is(loginRequest.getUserId()));
					long count = mongoTemplate.count(query, UserRegistrationInfo.class);
					if (count == 1)
						response.put("userExists", true);
					else
						response.put("userExists", false);
					return response;
				} else {
					List<UserRegistrationInfo> userList = mongoTemplate.find(query, UserRegistrationInfo.class);
					if (userList != null && userList.size() == 1) {
						response.put("userExists", true);
						response.put("userId", userList.get(0).getUserId());
					} else
						response.put("userExists", false);
					return response;

				}
			}
			
			public void createUserCriteria(List<UserRegQuestionOptionData> listRegQuestionsList, Query query) {
				Criteria criteria = new Criteria();
				List<Criteria> mainCriteria = new ArrayList<>();
				for (UserRegQuestionOptionData questionIndicator : listRegQuestionsList) {
					innerUserCriteria(mainCriteria, questionIndicator);

				}
				criteria.andOperator(mainCriteria.toArray(new Criteria[mainCriteria.size()]));

				query.addCriteria(criteria);
			}


			private void innerUserCriteria(List<Criteria> mainCriteria, UserRegQuestionOptionData questionIndicator) {
				
				if(null!=questionIndicator.getOptionMap() && !questionIndicator.getOptionMap().isEmpty())
				{
				mainCriteria.add(Criteria.where("registrationInfoList.registrationInfo")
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
								Criteria.where("registrationInfoList.registrationInfo").elemMatch(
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
			
			@Override
			public List<String> getAllCommunityIds() {
			    Query query = new Query();
			    query.fields().include("communityId"); 
			    List<Community> communities = mongoTemplate.find(query, Community.class);

			    List<String> communityIds = communities.stream()
			            .map(Community::getId)
			            .collect(Collectors.toList()); 

			    return communityIds;
			}



			@Override
			public List<GetCommunityDetailsResponse> getAllCommunityDetails() {
			    Query communityQuery = new Query();
			    List<Community> communities = mongoTemplate.find(communityQuery, Community.class);

			    List<String> communityIds = communities.stream()
			        .map(Community::getId)
			        .distinct()
			        .collect(Collectors.toList());

			    Query locationQuery = new Query(Criteria.where("communityId").in(communityIds));
			    List<MasterCountryCommunitywise> countries = mongoTemplate.find(locationQuery, MasterCountryCommunitywise.class);

			    Map<String, List<String>> communityLocationsMap = countries.stream()
			        .collect(Collectors.groupingBy(
			            MasterCountryCommunitywise::getCommunityId,
			            Collectors.mapping(MasterCountryCommunitywise::getCountryname, Collectors.toList())
			        ));

			    return communities.stream()
			        .map(community -> {
			            GetCommunityDetailsResponse response = new GetCommunityDetailsResponse();
			            response.setCommunityId(community.getId());
			            response.setName(community.getName());
			            response.setEmail(community.getEmail());
			            response.setIsActive(community.getIsactive());
			            response.setLocations(communityLocationsMap.getOrDefault(community.getId(), Collections.emptyList()));
			            response.setCreatedDate(community.getCreatedDate());
			            return response;
			        })
			        .collect(Collectors.toList());
			}

			
			@Override
			public GetServiceMetaDataResponse getServiceMetaDataForCommunity(GetServiceMetaDataRequest request) {
			    GetServiceByCommunityIdRequest getServiceByCommunityIdRequest = new GetServiceByCommunityIdRequest();
			    getServiceByCommunityIdRequest.setCommunityId(request.getCommunityId());
			    getServiceByCommunityIdRequest.setLanguageId(request.getLanguageId());
			    UserDTO userdto = new UserDTO();

			    Query userQuery = new Query(Criteria.where("communityId").is(request.getCommunityId()).and("isActive").is(true));
			    long activeUserCount = mongoTemplate.count(userQuery, User.class);

			    List<GetServiceByCommunityIdResponse> services = getInvolvedService.getServiceByCommunityId(getServiceByCommunityIdRequest, userdto);

			    Map<String, CasesCounts> serviceCasesCountMap = new HashMap<>();

			    for (GetServiceByCommunityIdResponse service : services) {
			    	CasesCounts caseCounts = new CasesCounts();

			        Query openCasesQuery = new Query(Criteria.where("serviceId").is(service.getId())
			                .and("isActive").is(true)
			                .and("caseStatus.status").is("Open"));
			        long openCaseCount = mongoTemplate.count(openCasesQuery, CaseSetForService.class);
			        caseCounts.setOpenCasesCount(openCaseCount);

			        Query resolvedCasesQuery = new Query(Criteria.where("serviceId").is(service.getId())
			                .and("isActive").is(true)
			                .and("caseStatus.status").is("Resolved"));
			        long resolvedCaseCount = mongoTemplate.count(resolvedCasesQuery, CaseSetForService.class);
			        caseCounts.setResolvedCasesCount(resolvedCaseCount);

			        serviceCasesCountMap.put(service.getName(), caseCounts);
			    }

			    GetServiceMetaDataResponse response = new GetServiceMetaDataResponse();
			    response.setActiveUserCount(activeUserCount);
			    response.setServiceCasesCount(serviceCasesCountMap);

			    return response;
			}

			
			
			@Override
			public GetSurveyMetaDataResponse getSurveyMetaDataForCommunity(GetSurveyMetaDataRequest request) {

			    Query userQuery = new Query(Criteria.where("communityId").is(request.getCommunityId()).and("isActive").is(true));
			    long activeUsersCount = mongoTemplate.count(userQuery, User.class);

			    GetSurveyByCommunityIdRequest getSurveyByCommunityIdRequest = new GetSurveyByCommunityIdRequest();
			    getSurveyByCommunityIdRequest.setCommunityId(request.getCommunityId());
			    getSurveyByCommunityIdRequest.setLanguageId(request.getLanguageId());
			    UserDTO userdto = new UserDTO();  

			    List<GetSurveyByCommunityIdResponse> surveys = surveyService.getSurveyByCommunityId(getSurveyByCommunityIdRequest, userdto);

			    Map<String, Map<String, Long>> surveyCounts = new HashMap<>();

			    for (GetSurveyByCommunityIdResponse survey : surveys) {
			        Query surveyQuery = new Query(Criteria.where("surveyId").is(survey.getId()).and("isActive").is(true));
			        long totalSurveyCount = mongoTemplate.count(surveyQuery, CaseSetSurvey.class);

			        Map<String, Long> surveyData = new HashMap<>();
			        surveyData.put("totalSurveyCount", totalSurveyCount);

			        surveyCounts.put(survey.getName(), surveyData);
			    }

			    GetSurveyMetaDataResponse response = new GetSurveyMetaDataResponse();
			    response.setActiveUsersCount(activeUsersCount);
			    response.setSurveyCounts(surveyCounts);

			    return response;
			}

			@Override
			public ServiceExcelGenerationResponse downloadTemplate(String communityId) throws Exception {
				Optional<Community> community = communityRepository.findById(communityId);
				if (community.isEmpty()) {
					throw new Exception("Community not found");
				}

				SXSSFWorkbook workbook = new SXSSFWorkbook();
				SXSSFSheet sheet = workbook.createSheet("Template");

				sheet.setColumnWidth(0, 15000);
				CellStyle style = workbook.createCellStyle();
				style.setWrapText(true);

				SXSSFRow headerRow = sheet.createRow(0);
				SXSSFCell cell = headerRow.createCell(0);
				cell.setCellStyle(style);
				cell.setCellValue("Label");

				Community community1 = community.get();

				int columnIndex = 1;
				for (CommunityLanguageLinking linking : community1.getCommunityLanguageLinking()) {
					String locale = linking.getLocale();
					headerRow.createCell(columnIndex).setCellValue(locale);
					columnIndex++;
				}

				int rowIndex = 1;
				for (CommunityLanguageLinking linking : community1.getCommunityLanguageLinking()) {
					if ("en_US".equals(linking.getLocale())) {
						List<Translations> translations = translationsRepository
								.findByCommunityIdAndLanguageIdAndLocale(communityId, linking.getLanguageId(),
										linking.getLocale());

						for (Translations translation : translations) {
							Map<String, String> map = translation.getLabel();

							for (String key : map.keySet()) {
								SXSSFRow row = sheet.createRow(rowIndex);
								SXSSFCell cells = row.createCell(0);
								cells.setCellStyle(style);
								cells.setCellValue(key);
								rowIndex++;
							}
						}
					}
				}

				ByteArrayOutputStream out = new ByteArrayOutputStream();
				workbook.write(out);
				workbook.dispose();
				workbook.close();

				byte[] excelBytes = out.toByteArray();

				String filePath = fileUploadPath + "/TranslationTemplate.xlsx";
				File file = new File(filePath);

				try (FileOutputStream fos = new FileOutputStream(file)) {
					fos.write(excelBytes);
				}

				ServiceExcelGenerationResponse response = new ServiceExcelGenerationResponse();
				response.setPath(filePath);

				String base64FileData = Base64.getEncoder().encodeToString(excelBytes);
				response.setFileData(base64FileData);

				return response;
			}

			@Override
			public void processUploadedExcelForTranslations(MultipartFile file, String communityId, String labelType,
					UserDTO userDTO) throws Exception {
//				try (InputStream is = file.getInputStream(); XSSFWorkbook workbook = new XSSFWorkbook(is)) {
//					XSSFSheet sheet = workbook.getSheetAt(0);
				try {
//					File uploadfileObj = new File("D:\\Upload.xlsx");

					Path path = Path.of(fileUploadPath, file.getOriginalFilename());
					Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

					FileInputStream fis = new FileInputStream(path.toFile());
					XSSFWorkbook workbook = new XSSFWorkbook(fis);
					XSSFSheet sheet = workbook.getSheetAt(0);

					Row headerRow = sheet.getRow(0);
					int numberOfColumns = headerRow.getPhysicalNumberOfCells();

					Map<Integer, Map<String, String>> labelsMapByLanguageId = new HashMap<>();

					for (int i = 1; i <= sheet.getLastRowNum(); i++) {
						Row row = sheet.getRow(i);
						if (row == null)
							continue;

						String labelKey = row.getCell(0).getStringCellValue();

						for (int j = 1; j < numberOfColumns; j++) {
							Cell localeCell = headerRow.getCell(j);
							String locale = localeCell.getStringCellValue();

							Cell valueCell = row.getCell(j);
							String labelValue = valueCell != null ? valueCell.getStringCellValue() : null;

							Integer languageId = getLanguageIdByLocale(communityId, labelType, locale);

							labelsMapByLanguageId.computeIfAbsent(languageId, k -> new HashMap<>());

							if (labelValue != null && !labelValue.trim().isEmpty()) {
								labelsMapByLanguageId.get(languageId).put(labelKey, labelValue);
							}
						}
					}

					for (Map.Entry<Integer, Map<String, String>> entry : labelsMapByLanguageId.entrySet()) {
						Integer languageId = entry.getKey();
						Map<String, String> newLabelMap = entry.getValue();

						Translations translation;
						if (translationsRepository.existsByLanguageIdAndCommunityIdAndLabelType(languageId, communityId,
								labelType)) {
							translation = translationsRepository.findByCommunityIdAndLanguageIdAndLabelType(communityId,
									languageId, labelType);
							Map<String, String> existingLabelMap = translation.getLabel();

							existingLabelMap.putAll(newLabelMap);
							translation.setLabel(existingLabelMap);
						} else {
							throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
					}

						translationsRepository.save(translation);
						redisKeyUtils.deleteDataFromCache(communityId, RedisKeyUtils.TRANSLATIONS_KEY,
								RedisKeyUtils.TRANSLATIONS_KEY);
					}

				} catch (Exception e) {
					throw new Exception("Error processing template: " + e.getMessage(), e);
				}
			}

			private Integer getLanguageIdByLocale(String communityId, String labelType, String locale) {
				Translations translation = translationsRepository.findByCommunityIdAndLabelTypeAndLocale(communityId,
						labelType, locale);
				return translation.getLanguageId();
			}
			
			
			
			@Override
			public String updateDuplicateMapping(String communityId)
			{
				Query query = new Query(Criteria.where("communityId").is(communityId));
				
				IndicatorQuestionLinking indicator = mongoTemplate.findOne(query,IndicatorQuestionLinking.class);
				
				
				List<IndicatorQuestionMapping> mapping = new LinkedList<>();
				Map<String,List<IndicatorQuestions>> index = new LinkedHashMap<>();
				
				for(IndicatorQuestionMapping individualIndicator: indicator.getIndicatorQuestionMapping())
				{
					if(null!= individualIndicator.getIndicatorId() && null!= individualIndicator.getIndicatorName() && individualIndicator.getIsActive()) {
					if(index.containsKey(individualIndicator.getIndicatorId().toString()+"_"+individualIndicator.getIndicatorName()))
					{
						index.get(individualIndicator.getIndicatorId().toString()+"_"+individualIndicator.getIndicatorName()).addAll(
								individualIndicator.getIndicatorQuestionList());
						logger.info("size of Already Contains Indicator {}",individualIndicator.getIndicatorId().toString()+"_"+individualIndicator.getIndicatorName());
					}
					else
					{
						index.put(individualIndicator.getIndicatorId().toString()+"_"+individualIndicator.getIndicatorName(),
								individualIndicator.getIndicatorQuestionList());
						
					}
				}					
				}
				
				for(String indicatorMap : index.keySet())
				{
					IndicatorQuestionMapping indicatorMapping = new IndicatorQuestionMapping();
					indicatorMapping.setIndicatorId(Long.parseLong(indicatorMap.split("_")[0]));
					indicatorMapping.setIndicatorName(indicatorMap.split("_")[1]);
					indicatorMapping.setIsActive(true);
					indicatorMapping.setIndicatorQuestionList(index.get(indicatorMap));
					mapping.add(indicatorMapping);
				}
				
				indicator.setIndicatorQuestionMapping(mapping);	
				mongoTemplate.save(indicator);
				logger.info("size of Map {} actual Map {}",index.size(),new Gson().toJson(index));
			return "updated Indicator";
			
			}

			@Override
			public Map<String, Map<String, String>> getSocialCascadeAndTBIndicator(String communityId) {
				Map<String, Map<String, String>> response = new HashMap<>();
				Query getIndicatorQuestionQuery = new Query(Criteria.where("communityId").is(communityId));
				
				IndicatorQuestionLinking questionsLinkage = mongoTemplate.findOne(getIndicatorQuestionQuery,IndicatorQuestionLinking.class);
				//IndicatorQuestionLinking 
				Set<Long> indicatorsId = questionsLinkage.getIndicatorQuestionMapping().stream()
						.map(IndicatorQuestionMapping::getIndicatorId).collect(Collectors.toSet());
				Query getMasterIndicator = new Query(Criteria.where("_id").in(indicatorsId));
				
				List<MasterIndicatorMapping> masterIndicators = mongoTemplate.find(getMasterIndicator,MasterIndicatorMapping.class);
				for(MasterIndicatorMapping indicator: masterIndicators)
				{
					Map<String, String> innerMap = new HashMap<>();
					if(indicator.getSocialIndicator()!=null && !indicator.getSocialIndicator().isEmpty())
						innerMap.put("socialIndicator",indicator.getSocialIndicator().get(0));
					if(indicator.getTBIndicator()!=null && !indicator.getTBIndicator().isEmpty())
						innerMap.put("tbIndicator",indicator.getTBIndicator().get(0));
					if(indicator.getSttIndicators()!=null)
						innerMap.put("cascadeIndicator",indicator.getSttIndicators());
					
					response.put(indicator.getIndicatorLabel(),innerMap);
				}
				
				return response;
			}
			
			@Override
			public String updateStaticCount(GetSurveyMetaDataRequest request) {
			    saveOrUpdateStaticCount(request);
			    return "Count / Flag updated successfully";
			}
			
			@Override
			public String deleteKeyFromStaticCount(GetSurveyMetaDataRequest request) {

			    Query query = new Query();
			    query.addCriteria(
			        Criteria.where("communityId").is(request.getCommunityId())
			                .and("surveyCategory").is(request.getSurveyCategory())
			    );

			    if (request.getLanguageId() != null) {
			        query.addCriteria(Criteria.where("languageId").is(request.getLanguageId()));
			    }

			    List<StaticCount> staticCounts =
			            mongoTemplate.find(query, StaticCount.class);
			    String key = request.getKeyToDelete();
			    
			    for (StaticCount sc : staticCounts) {

			        Update archiveUpdate = new Update();
			        boolean hasDataToArchive = false;

			        /* counter */
			        if (sc.getCounter() != null && sc.getCounter().containsKey(key)) {
			            archiveUpdate.set("archivedCounter." + key, sc.getCounter().get(key));
			            hasDataToArchive = true;
			        }

			        /* enableStaticCount */
			        if (sc.getEnableStaticCount() != null && sc.getEnableStaticCount().containsKey(key)) {
			            archiveUpdate.set("archivedEnableStaticCount." + key,
			                    sc.getEnableStaticCount().get(key));
			            hasDataToArchive = true;
			        }

			        /* enableChart */
			        if (sc.getEnableChart() != null && sc.getEnableChart().containsKey(key)) {
			            archiveUpdate.set("archivedEnableChart." + key,
			                    sc.getEnableChart().get(key));
			            hasDataToArchive = true;
			        }

			        /* translateChart */
			        if (sc.getTranslateChart() != null && sc.getTranslateChart().containsKey(key)) {
			            archiveUpdate.set("archivedTranslateChart." + key,
			                    sc.getTranslateChart().get(key));
			            hasDataToArchive = true;
			        }

			        /* orderChart */
			        if (sc.getOrderChart() != null && sc.getOrderChart().containsKey(key)) {
			            archiveUpdate.set("archivedOrderChart." + key,
			                    sc.getOrderChart().get(key));
			            hasDataToArchive = true;
			        }

			        /* enableResetedTranlate */
			        if (sc.getEnableResetedTranlate() != null
			                && sc.getEnableResetedTranlate().containsKey(key)) {
			            archiveUpdate.set("archivedEnableResetedTranlate." + key,
			                    sc.getEnableResetedTranlate().get(key));
			            hasDataToArchive = true;
			        }
			        
			        if (sc.getResetTranslateChart() != null
			                && sc.getResetTranslateChart().containsKey(key)) {
			            archiveUpdate.set("archivedResetedTranlateChart." + key,
			                    sc.getResetTranslateChart().get(key));
			            hasDataToArchive = true;
			        }

			        if (hasDataToArchive) {
			        	archiveUpdate.set("keyDeletedBy." + key,request.getDeletedBy());
			        	archiveUpdate.set("keyDeletedOn." + key,new Date());
			            mongoTemplate.updateFirst(
			                    Query.query(Criteria.where("_id").is(sc.getId())),
			                    archiveUpdate,
			                    StaticCount.class
			            );
			        }
			    }
			    
			    Update update = new Update()
			            .unset("counter." + key)
			            .unset("enableStaticCount." + key)
			            .unset("enableChart." + key)
			            .unset("translateChart." + key)
			            .unset("orderChart." + key)
			            .unset("enableResetedTranlate." + key)
			            .unset("resetTranslateChart." + key);

			    mongoTemplate.updateMulti(query, update, StaticCount.class);
			    
//			    String key = request.getKeyToDelete();
//
//			    Update update = new Update()
//			            .unset("counter." + key)
//			            .unset("enableStaticCount." + key)
//			            .unset("enableChart." + key)
//			            .unset("translateChart." + key)
//			            .unset("orderChart." + key)
//			            .unset("enableResetedTranlate." + key);
//			    
//			    UpdateResult result = mongoTemplate.updateMulti(query, update, StaticCount.class);
			    //commented to remove question level commonIdentifier
			    Query questionQuestion = new Query(Criteria.where("communityId").is(request.getCommunityId()));

			    updateCommonIdentifier(
			            "survey_section_questions",
			            request.getKeyToDelete(),
			            questionQuestion
			    );

			    updateCommonIdentifier(
			            "survey_dependent_questions",
			            request.getKeyToDelete(),
			            questionQuestion
			    );
//
//			    logger.error("Key '" + key + "' removed from " + result.getModifiedCount() + " document(s)");
			    return "Key '" + key + "' removed from document(s)";
			}
			
			private void updateCommonIdentifier(
			        String collectionName,
			        String keyToRemove,
			        Query query) {

			    List<Document> docs = mongoTemplate
			            .find(query, Document.class, collectionName);

			    for (Document doc : docs) {

			    	Object id = doc.get("_id");
			        String currentValue = doc.getString("commonIdentifier");
			        String updatedValue = updateCommonIdentifierValue(currentValue, keyToRemove);

			        Query updateQuery = Query.query(Criteria.where("_id").is(id));
			        Update update = new Update();

			        if (updatedValue == null) {
			            update.unset("commonIdentifier");
			        } else {
			            update.set("commonIdentifier", updatedValue);
			        }

			        mongoTemplate.updateFirst(updateQuery, update, collectionName);
			    }
			}
			
			private String updateCommonIdentifierValue(String currentValue, String keyToRemove) {

			    if (currentValue == null || currentValue.isBlank()) {
			        return null;
			    }

			    List<String> values = Arrays.stream(currentValue.split(","))
			            .map(String::trim)
			            .filter(v -> !v.equals(keyToRemove))
			            .toList();

			    if (values.isEmpty()) {
			        return null; // means UNSET
			    }

			    return String.join(",", values);
			}

			
			public StaticCount saveOrUpdateStaticCount(GetSurveyMetaDataRequest request) {

			    String communityId = request.getCommunityId();
			    Map<String, Long> newCounterMap = request.getCounter();
			    Map<String, Boolean> newEnableStaticCountMap = request.getEnableStaticCount();
			    Map<String, Boolean> newEnableChartMap = request.getEnableChart();
			    Map<String, Boolean> enableResetedTranlate = request.getEnableResetedTranlate();
			    Map<String, Object> newTranslateChartMap = request.getTranslateChart();
			    Map<String, Long> orderChart = request.getOrderChart();
			    
			    Map<String, Object> resetTranslate = request.getTranslateChart();
			    
			    Query query = new Query(Criteria.where("communityId").is(communityId)
			            .and("surveyCategory").is(request.getSurveyCategory()));
			    StaticCount existingData = mongoTemplate.findOne(query, StaticCount.class);

			    if (existingData != null) {

			        // ✅ Update counter (Map<String, Long>)
			        if (newCounterMap != null) {
			            if (existingData.getCounter() == null) {
			                existingData.setCounter(new HashMap<>());
			            }
			            newCounterMap.forEach((key, value) ->
			                existingData.getCounter().merge(key, value, (oldVal, newVal) -> newVal)
			            );
			            existingData.setLastCounterUpdatedBy(request.getLastCounterUpdatedBy());
			        }

			        // ✅ Update enableStaticCount (Map<String, Boolean>)
			        if (newEnableStaticCountMap != null) {
			            if (existingData.getEnableStaticCount() == null) {
			                existingData.setEnableStaticCount(new HashMap<>());
			            }
			            newEnableStaticCountMap.forEach((key, value) ->
			                existingData.getEnableStaticCount().merge(key, value, (oldVal, newVal) -> newVal)
			            );
			            existingData.setLastEnableStaticCountUpdatedBy(request.getLastEnableStaticCountUpdatedBy());
			        }

			        // ✅ Update enableChart (Map<String, Boolean>)
			        if (newEnableChartMap != null) {
			            if (existingData.getEnableChart() == null) {
			                existingData.setEnableChart(new HashMap<>());
			            }
			            newEnableChartMap.forEach((key, value) ->
			                existingData.getEnableChart().merge(key, value, (oldVal, newVal) -> newVal)
			            );
			            existingData.setLastEnableChartUpdatedBy(request.getLastEnableChartUpdatedBy());
			        }

			     // ✅ Update translateChart (Map<String, Object>)
			        if (newTranslateChartMap != null) {
			            if (existingData.getTranslateChart() == null)
			                existingData.setTranslateChart(new HashMap<>());
			            newTranslateChartMap.forEach((key, value) ->
			                existingData.getTranslateChart().merge(key, value, (oldVal, newVal) -> newVal)
			            );
			            existingData.setLastTranslateChartUpdatedBy(request.getLastTranslateChartUpdatedBy());
			        }
			        
			        //reset translate 
			        if (resetTranslate != null) {
			            if (existingData.getResetTranslateChart() == null) {
			                existingData.setResetTranslateChart(new HashMap<>());
			            }

			            resetTranslate.forEach((key, value) ->
			                existingData.getResetTranslateChart().putIfAbsent(key, value)
			            );
			        }
			        
			     // ✅ reset translate Enable
			        if (enableResetedTranlate != null) {
			            if (existingData.getEnableResetedTranlate() == null) {
			                existingData.setEnableResetedTranlate(new HashMap<>());
			            }
			            enableResetedTranlate.forEach((key, value) ->
			                existingData.getResetTranslateChart().merge(key, value, (oldVal, newVal) -> newVal)
			            );
			        }
			        
			     // ✅ Update setOrdering (Map<String, Object>)
			        if (orderChart != null) {
			            if (existingData.getOrderChart() == null) {
			                existingData.setOrderChart(new HashMap<>());
			            }
			            orderChart.forEach((key, value) ->
			                existingData.getOrderChart().merge(key, value, (oldVal, newVal) -> newVal)
			            );
			            existingData.setLastOrderChartUpdatedBy(request.getLastOrderChartUpdatedBy());
			        }

			        // 🔁 Save updates back to MongoDB
			        Update update = new Update()
			                .set("counter", existingData.getCounter())
			                .set("enableStaticCount", existingData.getEnableStaticCount())
			                .set("enableChart", existingData.getEnableChart())
			                .set("translateChart", existingData.getTranslateChart())
			                .set("resetTranslateChart", existingData.getResetTranslateChart())
			                .set("orderChart", existingData.getOrderChart())
			                .set("lastCounterUpdatedBy", existingData.getLastCounterUpdatedBy())
			                .set("lastEnableStaticCountUpdatedBy", existingData.getLastEnableStaticCountUpdatedBy())
			                .set("lastEnableChartUpdatedBy", existingData.getLastEnableChartUpdatedBy())
			                .set("lastTranslateChartUpdatedBy", existingData.getLastTranslateChartUpdatedBy())
			                .set("lastOrderChartUpdatedBy", existingData.getLastOrderChartUpdatedBy());

			        mongoTemplate.updateFirst(query, update, StaticCount.class);
			        return existingData;

			    } else {
			        // 🆕 Create new document
			        StaticCount newData = new StaticCount();
			        newData.setCommunityId(communityId);
			        newData.setSurveyCategory(request.getSurveyCategory());

			        newData.setCounter(newCounterMap);
			        newData.setEnableStaticCount(newEnableStaticCountMap);
			        newData.setEnableChart(newEnableChartMap);
			        newData.setTranslateChart(newTranslateChartMap);
			        newData.setResetTranslateChart(newTranslateChartMap);
			        newData.setOrderChart(orderChart);
			        
			        
			        newData.setLastCounterUpdatedBy(request.getLastCounterUpdatedBy());
			        newData.setLastEnableStaticCountUpdatedBy(request.getLastEnableStaticCountUpdatedBy());
			        newData.setLastEnableChartUpdatedBy(request.getLastEnableChartUpdatedBy());
			        newData.setLastTranslateChartUpdatedBy(request.getLastTranslateChartUpdatedBy());
			        newData.setLastOrderChartUpdatedBy(request.getLastOrderChartUpdatedBy());

			        return mongoTemplate.save(newData);
			    }
			}
			
			
//Old Code
//			public StaticCount saveOrUpdateStaticCount(GetSurveyMetaDataRequest request) {
//
//			    String communityId = request.getCommunityId();
//			    Map<String, Long> newCounterMap = request.getCounter();
//			    Map<String, Boolean> newEnableMap = request.getEnableStaticCount();
//			    
//
//			    Query query = new Query(Criteria.where("communityId").is(communityId)
//			    		.and("surveyCategory").is(request.getSurveyCategory()));
//			    StaticCount existingData = mongoTemplate.findOne(query, StaticCount.class);
//
//			    if (existingData != null) {
//
//			        // ✅ Update Counter (Map<String, Long>)
//			        if (newCounterMap != null) {
//			            newCounterMap.forEach((key, value) ->
//			                existingData.getCounter().merge(key, value, (oldVal, newVal) -> newVal)
//			            );
//			        }
//
//			        // ✅ Update enableStaticCount (Map<String, Boolean>)
//			        if (newEnableMap != null) {
//			            if (existingData.getEnableStaticCount() == null) {
//			                existingData.setEnableStaticCount(new HashMap<>());
//			            }
//			            newEnableMap.forEach((key, value) ->
//			                existingData.getEnableStaticCount().merge(key, value, (oldVal, newVal) -> newVal)
//			            );
//			        }
//
//			        // 🔁 Save Updates Back to MongoDB
//			        Update update = new Update()
//			                .set("counter", existingData.getCounter())
//			                .set("enableStaticCount", existingData.getEnableStaticCount());
//
//			        mongoTemplate.updateFirst(query, update, StaticCount.class);
//			        return existingData;
//			    } else {
//
//			        // 🆕 Create New Document
//			        StaticCount newData = new StaticCount();
//			        newData.setCommunityId(communityId);
//			        newData.setCounter(newCounterMap);
//			        newData.setEnableStaticCount(newEnableMap);
//			        
//			        
//			        
//			        newData.setSurveyCategory(request.getSurveyCategory());
//			        newData.setLastCounterUpdatedBy(request.getLastCounterUpdatedBy());
//			        newData.setLastEnableChartUpdatedBy(request.getLastEnableChartUpdatedBy());	
//			        newData.setLastEnableStaticCountUpdatedBy(request.getLastEnableStaticCountUpdatedBy());      
//			        newData.setLastTranslateChartUpdatedBy(request.getLastTranslateChartUpdatedBy());
//			        
//			        return mongoTemplate.save(newData);
//			    }
//			}

			@Override
			public StaticCount getStaticCountByCommunityId(String communityId, String surveyCategory) {
				Query query = new Query(Criteria.where("communityId").is(communityId).and("surveyCategory").is(surveyCategory));
				return mongoTemplate.findOne(query, StaticCount.class);
			}
			
			public List<CaseSetForService> getCaseListByIndicatorsForHighChart(
					GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest, 
					IndicatorQuestionMapping indicatorMap, Query query) {
				List<CaseSetForService> caseList = new ArrayList<>();

				Criteria combinedLocationCriteria = new Criteria();
				Criteria criteria = new Criteria();
				List<Criteria> allCriteria = new ArrayList<>();
				for (IndicatorQuestions questionIndicator : indicatorMap.getIndicatorQuestionList()) {

					indicatorQuestionQuery(allCriteria, questionIndicator);

				}

				criteria.orOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
				
				
				if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters())
				{
					Criteria locationCriteria = new Criteria();
					if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()  && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict().isEmpty())
					{
//						query.addCriteria(Criteria.where("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()));
						locationCriteria = new Criteria().orOperator(
				                Criteria.where("userRegLocationDetails").exists(true)
				                .and("userRegLocationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict()),
				        Criteria.where("userRegLocationDetails").exists(false)
				                .and("locationDetails.district").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getDistrict())
				);
						
						combinedLocationCriteria.andOperator(criteria,locationCriteria);
					}
					else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()  && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince().isEmpty())
					{
//						query.addCriteria(Criteria.where("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()));
						locationCriteria = new Criteria().orOperator(
				                Criteria.where("userRegLocationDetails").exists(true)
				                .and("userRegLocationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince()),
				        Criteria.where("userRegLocationDetails").exists(false)
				                .and("locationDetails.province").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getProvince())
				) ;
						combinedLocationCriteria.andOperator(criteria,locationCriteria);
						
					}
					else if(null != getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()  && !getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry().isEmpty())
					{
//						query.addCriteria(Criteria.where("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()));
						
						locationCriteria = new Criteria().orOperator(
				                Criteria.where("userRegLocationDetails").exists(true)
				                .and("userRegLocationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry()),
				        Criteria.where("userRegLocationDetails").exists(false)
				                .and("locationDetails.country").in(getIndicatorCountQuestionWiseRequest.getLocationFilters().getCountry())
				);
						combinedLocationCriteria.andOperator(criteria,locationCriteria);
						
					}
					else
					{
						combinedLocationCriteria = criteria;
					}
					}
				else
				{
					combinedLocationCriteria = criteria;
				}
				
				if (getIndicatorCountQuestionWiseRequest.getAssistedModelFlag() != null) {
			        if (getIndicatorCountQuestionWiseRequest.getAssistedModelFlag()) {
			            combinedLocationCriteria.andOperator(Criteria.where("healthWorkerId").ne(null)); 
			        } else {
			            combinedLocationCriteria.andOperator(Criteria.where("healthWorkerId").is(null)); 
			        }
			    }
				
				if(getIndicatorCountQuestionWiseRequest.getIsIndexUser() != null) {
					if(getIndicatorCountQuestionWiseRequest.getIsIndexUser()){
						combinedLocationCriteria.andOperator(Criteria.where("isIndexUser").is(true));
					}else {
						combinedLocationCriteria.andOperator(Criteria.where("isIndexUser").is(false));
					}
				}
				//combinedLocationCriteria.andOperator(Criteria.where("caseStatus.status").nin(Constants.DeclinedAndDeActivated));
				if (!allCriteria.isEmpty()) {
					query.addCriteria(combinedLocationCriteria);
					query.addCriteria(Criteria.where("caseStatus.status").nin(Constants.DeclinedAndDeActivated));
					
					query.fields()
			         .include("userRegLocationDetails.province")
			         .include("locationDetails.province");
					
					 caseList = mongoTemplate.find(query, CaseSetForService.class);
					
				 }
				return caseList;
			}
}