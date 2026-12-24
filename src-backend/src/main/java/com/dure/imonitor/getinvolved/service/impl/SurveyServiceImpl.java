
package com.dure.imonitor.getinvolved.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.SurveyIndicatorData;
import com.dure.imonitor.cases.model.SurveyIndicatorQuestionData;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.repos.SurveyIndicatorDataRepository;
import com.dure.imonitor.cases.request.SurveyExcelGenerationRequest;
import com.dure.imonitor.community.dto.CacheDTO;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.config.FileToByteArray;
import com.dure.imonitor.core.config.PermissionConfig;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.constants.ExcelFileUtil;
import com.dure.imonitor.core.constants.MongoDBUtils;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.ResponseUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.dto.MasterSurveyDTO;
import com.dure.imonitor.getinvolved.dto.SurveySectionDTO;
import com.dure.imonitor.getinvolved.dto.SurveySectionQuestionsDTO;
import com.dure.imonitor.getinvolved.model.MasterSurvey;
import com.dure.imonitor.getinvolved.model.MasterSurveyCategory;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveySection;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.model.SurveyWeightageLegends;
import com.dure.imonitor.getinvolved.pojo.SectionDetails;
import com.dure.imonitor.getinvolved.pojo.SectionList;
import com.dure.imonitor.getinvolved.pojo.SectionQuestionSequence;
import com.dure.imonitor.getinvolved.pojo.SurveyDetails;
import com.dure.imonitor.getinvolved.pojo.SurveyList;
import com.dure.imonitor.getinvolved.pojo.SurveySectionQuestionsList;
import com.dure.imonitor.getinvolved.pojo.SectionSequence;
import com.dure.imonitor.getinvolved.pojo.SurveySequence;
import com.dure.imonitor.getinvolved.repos.MasterSurveyRepository;
import com.dure.imonitor.getinvolved.repos.SurveyDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveySectionQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveySectionRepository;
import com.dure.imonitor.getinvolved.repos.SurveyWeightageLegendsRepository;
import com.dure.imonitor.getinvolved.request.AddSectionAndSectionQuestionRequest;
import com.dure.imonitor.getinvolved.request.AddSurveyCategory;
import com.dure.imonitor.getinvolved.request.AddSurveyDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.AddSurveyRequest;
import com.dure.imonitor.getinvolved.request.AddSurveySectionQuestionRequest;
import com.dure.imonitor.getinvolved.request.AddSurveyWeightageLegendsRequest;
import com.dure.imonitor.getinvolved.request.BulkAddSurveyRequest;
import com.dure.imonitor.getinvolved.request.CheckSurveyBasedOnRegistration;
import com.dure.imonitor.getinvolved.request.CloneMultipleSurveyRequest;
import com.dure.imonitor.getinvolved.request.CloneSectionList;
import com.dure.imonitor.getinvolved.request.CloneSurveyList;
import com.dure.imonitor.getinvolved.request.CloneSurveyQuestionsRequest;
import com.dure.imonitor.getinvolved.request.CloneSurveyToOtherCommunityRequest;
import com.dure.imonitor.getinvolved.request.CloneSurveyToOtherLanguageRequest;
import com.dure.imonitor.getinvolved.request.DeleteSurveyRequest;
import com.dure.imonitor.getinvolved.request.DeleteSurveySectionDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.DeleteSurveySectionQuestionRequest;
import com.dure.imonitor.getinvolved.request.DeleteSurveySectionRequest;
import com.dure.imonitor.getinvolved.request.EditSectionRequest;
import com.dure.imonitor.getinvolved.request.EditSurveyDependentQuestion;
import com.dure.imonitor.getinvolved.request.EditSurveyDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.EditSurveyDependentQuestionsRequest;
import com.dure.imonitor.getinvolved.request.EditSurveyRequest;
import com.dure.imonitor.getinvolved.request.EditSurveySectionQuestionRequest;
import com.dure.imonitor.getinvolved.request.EditSurveySectionQuestionnaireRequest;
import com.dure.imonitor.getinvolved.request.GetMultipleSectionsWithQueResponseBySurveyIdRequest;
import com.dure.imonitor.getinvolved.request.GetOverallSurveyDataRequest;
import com.dure.imonitor.getinvolved.request.GetQuestionsBySurveyAndSectionIdForAllLanguageRequest;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.request.GetSampleSurveyExcelUNAIDSRequest;
import com.dure.imonitor.getinvolved.request.GetSectionByIdRequest;
import com.dure.imonitor.getinvolved.request.GetSectionBySurveyIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyByCommunityIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyByIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyEvidenceCaptureFlagsRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyQuestionByIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveySectionQuestionsByIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveySectionQuestionsBySectionIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyWeightageLegendsRequest;
import com.dure.imonitor.getinvolved.request.QuestionListSurveyForCloning;
import com.dure.imonitor.getinvolved.request.RearrangeSurveySectionQuestionsRequest;
import com.dure.imonitor.getinvolved.request.RearrangeSurveySectionsRequest;
import com.dure.imonitor.getinvolved.request.RearrangeSurveysRequest;
import com.dure.imonitor.getinvolved.request.SetConfiguarationForSurveyRequest;
import com.dure.imonitor.getinvolved.request.SurveyDependentQuestionsRequest;
import com.dure.imonitor.getinvolved.request.SurveyQuestionnaireRequest;
import com.dure.imonitor.getinvolved.response.DependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.GetAllSectionBySurveyIdResponse;
import com.dure.imonitor.getinvolved.response.GetAllSurveyByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetAllSurveySectionQuestionsBySectionIdResponse;
import com.dure.imonitor.getinvolved.response.GetMultipleSectionsWithQueResponseBySurveyIdResponse;
import com.dure.imonitor.getinvolved.response.GetOverallSurveyDataResponse;
import com.dure.imonitor.getinvolved.response.GetQuestionsBySurveyAndSectionIdForAllLanguageResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.GetSectionByIdResponse;
import com.dure.imonitor.getinvolved.response.GetSectionBySurveyIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyByIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyEvidenceCaptureFlagsResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyQuestionByIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveySectionQuestionsByIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveySectionQuestionsBySectionIdResponse;
import com.dure.imonitor.getinvolved.response.RegistrationDependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionResponse;
import com.dure.imonitor.getinvolved.response.SampleSurveyExcelResponse;
import com.dure.imonitor.getinvolved.response.SurveyBasedOnRegistrationResponse;
import com.dure.imonitor.getinvolved.response.SurveyQuestionnaireResponse;
import com.dure.imonitor.getinvolved.service.RegistrationService;
import com.dure.imonitor.getinvolved.service.SurveyService;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;

import jakarta.validation.Valid;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
public class SurveyServiceImpl implements SurveyService {

	private static final Logger logger = LogManager.getLogger(SurveyServiceImpl.class);

	@Autowired
	private MasterSurveyRepository masterSurveyRepository;

	@Autowired
	private SurveySectionRepository surveySectionRepository;

	@Autowired
	private SurveySectionQuestionsRepository surveySectionQuestionsRepository;

	@Autowired
	private SurveyDependentQuestionsRepository surveyDependentQuestionsRepository;

	@Autowired
	private CommunityServiceImpl communityServiceImpl;
	
	@Autowired
	private CaseSetSurveyRepository caseSetSurveyRepository;
	
	@Autowired
	private SurveyWeightageLegendsRepository surveyWeightageLegendsRepository;
	
	@Autowired
	private FileToByteArray fileToByteArray;
	
	@Value("${dure.odk.json.upload.path}")
	private String odkJSONUploadPath;
	
	@Value("${dure.intiate.survey.sample.path}")
	private String surveySampleExcelPath;
	
	@Autowired
	private SurveyIndicatorDataRepository surveyIndicatorDataRepository;

	@Autowired
	private RedisKeyUtils redisKeyUtils;

	@Autowired
	MongoTemplate mongoTemplate;
	@Autowired
	private MongoDBUtils mongoDBUtils;
	@Lazy
	@Autowired
	private PDFAsyncServiceImpl asyncServiceImpl;
	@Autowired
	CommunityCacheDataRepository communityCacheDataRepository;
	
	@Autowired
	CommunityRepository communityRepository;
	
	@Autowired
	private RegistrationService registrationService;
	
	@Value("${server.name}")
	String serverName;

	@Override
	public String addSurveysInBulk(BulkAddSurveyRequest bulkAddSurveyRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside addSurveysInBulk method");

		try {
			// TODO: Need to Update CreatedBy & UpdatedBy Fields
			for (SurveyList surveyList : bulkAddSurveyRequest.getSurveyList()) {

				Long surveyId = SequenceGenerator.generateSequence(MasterSurvey.SURVEY_ID_SEQUENCE_NAME);

				for (SurveyDetails surveyDetail : surveyList.getSurveyDetailsList()) {
					Long sequenceId = masterSurveyRepository.countByCommunityIdAndLanguageId(
							bulkAddSurveyRequest.getCommunityId(), surveyDetail.getLanguageId());

					MasterSurvey masterSurvey = new MasterSurvey(
							SequenceGenerator.generateSequence(MasterSurvey.SEQUENCE_NAME),
							bulkAddSurveyRequest.getCommunityId(), surveyId, surveyDetail.getLanguageId(),
							surveyDetail.getName(), surveyDetail.getDescription(), surveyDetail.getStatus(),
							surveyDetail.getChannelType(), surveyDetail.getLocation(), surveyDetail.getIconUrl(),
							Boolean.FALSE,Boolean.TRUE, (sequenceId + 1l),null,surveyDetail.getIsAIspecific(),surveyDetail.getSurveyScoreFlag(),surveyDetail.getRoleId()!=null?surveyDetail.getRoleId():null
									,surveyDetail.getRoleType()!=null?surveyDetail.getRoleType():null,surveyDetail.getSpecialSurvey(),
											bulkAddSurveyRequest.getRegistrationInfoFilter(), bulkAddSurveyRequest.getUserRegistrationFilterData(),surveyDetail.getMasterCategory(), surveyDetail.getCategoryName(),
											surveyDetail.getCategoryNameList(),
											surveyDetail.getEnableSRVerification() ,surveyDetail.getIsVisibleforApp());

					masterSurvey.setCreatedDate(CommonUtils.getCurrentDate());
					masterSurveyRepository.save(masterSurvey);
					// Delete data from redis
	                redisKeyUtils.deleteDataFromCache(bulkAddSurveyRequest.getCommunityId(),RedisKeyUtils.MASTER_SURVEY_KEY, RedisKeyUtils.MASTER_SURVEY_KEY);
				}

				for (SectionList sectionList : surveyList.getSectionList()) {

					Long sectionId = SequenceGenerator.generateSequence(SurveySection.SURVEY_SECTION_ID_SEQUENCE_NAME);

					for (SectionDetails sectionDetails : sectionList.getSectionDetailsList()) {

						Long sequenceId = surveySectionRepository.countByCommunityIdAndSurveyIdAndLanguageId(
								bulkAddSurveyRequest.getCommunityId(), surveyId, sectionDetails.getLanguageId());

						SurveySection surveySection = new SurveySection(
								SequenceGenerator.generateSequence(SurveySection.SEQUENCE_NAME),
								bulkAddSurveyRequest.getCommunityId(), sectionId, sectionDetails.getLanguageId(),
								surveyId, sectionDetails.getName(), sectionDetails.getDescription(), Boolean.TRUE,
								(sequenceId + 1l),null,sectionDetails.getSectionScoreFlag());
						surveySection.setCreatedDate(CommonUtils.getCurrentDate());

						// Delete data from Cache
						redisKeyUtils.deleteDataFromCache(bulkAddSurveyRequest.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

						surveySectionRepository.save(surveySection);
					}

					for (SurveySectionQuestionsList surveySectionQuestionsList : sectionList
							.getSectionQuestionsList()) {

						Long surveySectionQuestionId = SequenceGenerator
								.generateSequence(SurveySectionQuestions.SURVEY_SECTION_QUESTIONS_ID_SEQUENCE_NAME);

						for (SurveyQuestionnaireRequest surveyQuestionnaireRequest : surveySectionQuestionsList
								.getSurveyQuestionnaireList()) {

							Long sequenceId = surveySectionQuestionsRepository
									.countByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(
											bulkAddSurveyRequest.getCommunityId(), surveyId, sectionId,
											surveyQuestionnaireRequest.getLanguageId());

							SurveySectionQuestions surveySectionQuestions = new SurveySectionQuestions(
									SequenceGenerator.generateSequence(SurveySectionQuestions.SEQUENCE_NAME),
									bulkAddSurveyRequest.getCommunityId(), surveySectionQuestionId,
									surveyQuestionnaireRequest.getLanguageId(), surveyId, sectionId,
									surveyQuestionnaireRequest.getTitle(), surveyQuestionnaireRequest.getDescription(),
									surveyQuestionnaireRequest.getQuestion(), surveyQuestionnaireRequest.getType(),
									surveyQuestionnaireRequest.getOptionMap(),
									surveyQuestionnaireRequest.getHiddenOptions(),
									surveyQuestionnaireRequest.getOptionWeightageMap()!=null?surveyQuestionnaireRequest.getOptionWeightageMap():null,
									surveyQuestionnaireRequest.getIsMandatory(), Boolean.TRUE, (sequenceId + 1l),
									surveyQuestionnaireRequest.getQuestionIndicator()!=null?surveyQuestionnaireRequest.getQuestionIndicator():null, surveyQuestionnaireRequest.getIsVisibleforApp() );
							surveyQuestionnaireRequest.setTerminateQues(surveyQuestionnaireRequest.getTerminateQues()!=null?surveyQuestionnaireRequest.getTerminateQues():null);							
							surveyQuestionnaireRequest.setTerminateQuesFlag(surveyQuestionnaireRequest.getTerminateQuesFlag()!=null?surveyQuestionnaireRequest.getTerminateQuesFlag():null);				
							surveyQuestionnaireRequest.setDependentQuesMap(surveyQuestionnaireRequest.getDependentQuesMap()!=null?surveyQuestionnaireRequest.getDependentQuesMap():null);	
							surveySectionQuestions.setCreatedDate(CommonUtils.getCurrentDate());

							// Remove Data From Cache
							redisKeyUtils.deleteDataFromCache(surveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

							surveySectionQuestionsRepository.save(surveySectionQuestions);

							if (Objects.nonNull(surveyQuestionnaireRequest.getDependentQuestionsList())) {

								for (SurveyDependentQuestionsRequest surveyDependentQuestionsRequest : surveyQuestionnaireRequest
										.getDependentQuestionsList()) {

									SurveyDependentQuestions surveyDependentQuestions = new SurveyDependentQuestions(
											SequenceGenerator.generateSequence(SurveyDependentQuestions.SEQUENCE_NAME),
											surveyQuestionnaireRequest.getLanguageId(), surveySectionQuestionId,
											SequenceGenerator.generateSequence(
													SurveyDependentQuestions.SURVEY_SUBQUESTIONS_ID_SEQUENCE_NAME),0l,surveyDependentQuestionsRequest.getTitle(),											surveyDependentQuestionsRequest.getSelectedOption(),
											surveyDependentQuestionsRequest.getQuestion(),
											surveyDependentQuestionsRequest.getType(),
											surveyDependentQuestionsRequest.getOptionMap(),
											surveyDependentQuestionsRequest.getHiddenOptions(),
											surveyDependentQuestionsRequest.getWeightageOptionMap()!=null?surveyDependentQuestionsRequest.getWeightageOptionMap():null,
											 surveyDependentQuestionsRequest.getIsMandatory(), Boolean.TRUE, 0l,null,bulkAddSurveyRequest.getCommunityId(),
											 surveyDependentQuestionsRequest.getQuestionIndicator()!=null?surveyDependentQuestionsRequest.getQuestionIndicator():null,
													 surveyDependentQuestionsRequest.getCommonIdentifier() != null ? surveyDependentQuestionsRequest.getCommonIdentifier() : null,surveyDependentQuestionsRequest.getImageTags()!=null?surveyDependentQuestionsRequest.getImageTags():null,surveyDependentQuestionsRequest.getTerminateQues()!=null?surveyDependentQuestionsRequest.getTerminateQues():null,
															 surveyDependentQuestionsRequest.getTerminateQuesFlag()!=null?surveyDependentQuestionsRequest.getTerminateQuesFlag():false,
																	 surveyDependentQuestionsRequest.getDependentQuesMap()!=null?surveyDependentQuestionsRequest.getDependentQuesMap():null,null,null, surveyDependentQuestionsRequest.getIsVisibleforApp() );
									surveyDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());

									surveyDependentQuestions = surveyDependentQuestionsRepository
											.save(surveyDependentQuestions);

									childDependentQuestion(surveySectionQuestionId,
											surveyQuestionnaireRequest.getLanguageId(), surveyDependentQuestionsRequest,
											surveyDependentQuestions,bulkAddSurveyRequest.getCommunityId());

								}
							}
						}
					}
				}
			}
            redisKeyUtils.deleteDataFromCache(bulkAddSurveyRequest.getCommunityId(),RedisKeyUtils.MASTER_SURVEY_KEY, RedisKeyUtils.MASTER_SURVEY_KEY);

			return AppMessages.MSG_SURVEY_AND_QUESTIONS_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addSurvey(AddSurveyRequest addSurveyRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside addSurvey method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update CreatedBy & UpdatedBy Fields
			Long surveyId = SequenceGenerator.generateSequence(MasterSurvey.SURVEY_ID_SEQUENCE_NAME);

			for (SurveyDetails surveyDetail : addSurveyRequest.getSurveyDetailsList()) {
				Long sequenceId = masterSurveyRepository.countByCommunityIdAndLanguageId(
						addSurveyRequest.getCommunityId(), surveyDetail.getLanguageId());

				MasterSurvey masterSurvey = new MasterSurvey(
						SequenceGenerator.generateSequence(MasterSurvey.SEQUENCE_NAME),
						addSurveyRequest.getCommunityId(), surveyId, surveyDetail.getLanguageId(),
						surveyDetail.getName(), surveyDetail.getDescription(), surveyDetail.getStatus(),
						surveyDetail.getChannelType(), surveyDetail.getLocation(), surveyDetail.getIconUrl(),
						surveyDetail.getIsSectionEnabled() != null ? surveyDetail.getIsSectionEnabled() : Boolean.FALSE, Boolean.TRUE, (sequenceId + 1l),null,surveyDetail.getIsAIspecific() != null ? surveyDetail.getIsAIspecific() : false,
								surveyDetail.getSurveyScoreFlag(),surveyDetail.getRoleId()!=null?surveyDetail.getRoleId():null,surveyDetail.getRoleType()!=null?surveyDetail.getRoleType():null, surveyDetail.getSpecialSurvey()
								, addSurveyRequest.getRegistrationInfoFilter(), addSurveyRequest.getUserRegistrationFilterData(),
								surveyDetail.getMasterCategory(),surveyDetail.getCategoryName(),surveyDetail.getCategoryNameList(),
								surveyDetail.getEnableSRVerification(), surveyDetail.getIsVisibleforApp());

				masterSurvey.setCreatedDate(CommonUtils.getCurrentDate());
				masterSurveyRepository.save(masterSurvey);
				// Delete data from redis or mongo
				//redisKeyUtils.delete(RedisKeyUtils.MASTER_SURVEY_KEY,masterSurvey.getCommunityId());
                redisKeyUtils.deleteDataFromCache(addSurveyRequest.getCommunityId(),RedisKeyUtils.MASTER_SURVEY_KEY, RedisKeyUtils.MASTER_SURVEY_KEY);

				updateSurveyData(masterSurvey);
				
				if (!uniqueLanguageIds.contains(masterSurvey.getLanguageId()))
					uniqueLanguageIds.add(masterSurvey.getLanguageId());
			}
			Long surveyCount = masterSurveyRepository.countByCommunityId(addSurveyRequest.getCommunityId());

			if (surveyCount.intValue() == 1)
				communityServiceImpl.enableComponentsOnSetup(addSurveyRequest.getCommunityId());

            redisKeyUtils.deleteDataFromCache(addSurveyRequest.getCommunityId(),RedisKeyUtils.MASTER_SURVEY_KEY, RedisKeyUtils.MASTER_SURVEY_KEY);

			return AppMessages.MSG_SURVEY_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}


	@Override
	public String addSectionAndSectionQuestion(AddSectionAndSectionQuestionRequest addSectionAndSectionQuestionRequest,
			UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside addSectionAndSectionQuestion method");

		try {
			List<Long> sectionUniqueLanguageIds = new ArrayList<>();
			List<Long> sectionQuestionUniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			Long sectionId = SequenceGenerator.generateSequence(SurveySection.SURVEY_SECTION_ID_SEQUENCE_NAME);

			for (SectionDetails sectionDetail : addSectionAndSectionQuestionRequest.getSectionDetailsList()) {
				Long sequenceId = surveySectionRepository.countByCommunityIdAndSurveyIdAndLanguageId(
						addSectionAndSectionQuestionRequest.getCommunityId(),
						addSectionAndSectionQuestionRequest.getSurveyId(), sectionDetail.getLanguageId());

				SurveySection surveySection = new SurveySection(
						SequenceGenerator.generateSequence(SurveySection.SEQUENCE_NAME),
						addSectionAndSectionQuestionRequest.getCommunityId(), sectionId, sectionDetail.getLanguageId(),
						addSectionAndSectionQuestionRequest.getSurveyId(), sectionDetail.getName(),
						sectionDetail.getDescription(), Boolean.TRUE, (sequenceId + 1l),null,sectionDetail.getSectionScoreFlag());
				surveySection.setCreatedDate(CommonUtils.getCurrentDate());

				// Delete data from Cache
				
				redisKeyUtils.deleteDataFromCache(surveySection.getCommunityId(),RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY,MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID);

				surveySectionRepository.save(surveySection);

				if (!sectionUniqueLanguageIds.contains(sectionDetail.getLanguageId()))
					sectionUniqueLanguageIds.add(sectionDetail.getLanguageId());

			}

			Long surveySectionQuestionId = SequenceGenerator
					.generateSequence(SurveySectionQuestions.SURVEY_SECTION_QUESTIONS_ID_SEQUENCE_NAME);

			for (SurveyQuestionnaireRequest surveyQuestionnaireRequest : addSectionAndSectionQuestionRequest
					.getSurveyQuestionnaireList()) {

				Long sequenceId = surveySectionQuestionsRepository
						.countByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(
								addSectionAndSectionQuestionRequest.getCommunityId(),
								addSectionAndSectionQuestionRequest.getSurveyId(), sectionId,
								surveyQuestionnaireRequest.getLanguageId());

				SurveySectionQuestions surveySectionQuestions = new SurveySectionQuestions(
						SequenceGenerator.generateSequence(SurveySectionQuestions.SEQUENCE_NAME),
						addSectionAndSectionQuestionRequest.getCommunityId(), surveySectionQuestionId,
						surveyQuestionnaireRequest.getLanguageId(), addSectionAndSectionQuestionRequest.getSurveyId(),
						sectionId, surveyQuestionnaireRequest.getTitle(), surveyQuestionnaireRequest.getDescription(),
						surveyQuestionnaireRequest.getQuestion(), surveyQuestionnaireRequest.getType(),
						surveyQuestionnaireRequest.getOptionMap(), 
						surveyQuestionnaireRequest.getHiddenOptions(),
						surveyQuestionnaireRequest.getOptionWeightageMap()!=null?surveyQuestionnaireRequest.getOptionWeightageMap():null,
						surveyQuestionnaireRequest.getIsMandatory(),
						Boolean.TRUE, (sequenceId + 1l),
						surveyQuestionnaireRequest.getQuestionIndicator()!=null?surveyQuestionnaireRequest.getQuestionIndicator():null , surveyQuestionnaireRequest.getIsVisibleforApp() );
				surveySectionQuestions.setCreatedDate(CommonUtils.getCurrentDate());

				// Remove Data From Cache
				redisKeyUtils.deleteDataFromCache(surveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

				surveySectionQuestionsRepository.save(surveySectionQuestions);

				if (!sectionQuestionUniqueLanguageIds.contains(surveyQuestionnaireRequest.getLanguageId()))
					sectionQuestionUniqueLanguageIds.add(surveyQuestionnaireRequest.getLanguageId());
			}

			return AppMessages.MSG_SURVEY_SECTION_ADDED_WITH_QUESTION;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

		@Override
	public String addSurveySectionQuestion(AddSurveySectionQuestionRequest addSurveySectionQuestionRequest,
			UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside addSurveySectionQuestion method");

		try {
			// TODO: Need to Update CreatedBy & UpdatedBy Fields
			List<Long> sectionQuestionUniqueLanguageIds = new ArrayList<>();

			Long surveySectionQuestionId = SequenceGenerator
					.generateSequence(SurveySectionQuestions.SURVEY_SECTION_QUESTIONS_ID_SEQUENCE_NAME);

			for (SurveyQuestionnaireRequest surveyQuestionnaireRequest : addSurveySectionQuestionRequest
					.getSurveyQuestionnaireList()) {

				Long sequenceId = surveySectionQuestionsRepository
						.countByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(
								addSurveySectionQuestionRequest.getCommunityId(),
								addSurveySectionQuestionRequest.getSurveyId(),
								addSurveySectionQuestionRequest.getSectionId(),
								surveyQuestionnaireRequest.getLanguageId());

				/*
				 * SurveySectionQuestions surveySectionQuestions = new SurveySectionQuestions(
				 * SequenceGenerator.generateSequence(SurveySectionQuestions.SEQUENCE_NAME),
				 * addSurveySectionQuestionRequest.getCommunityId(), surveySectionQuestionId,
				 * surveyQuestionnaireRequest.getLanguageId(),
				 * addSurveySectionQuestionRequest.getSurveyId(),
				 * addSurveySectionQuestionRequest.getSectionId(),
				 * surveyQuestionnaireRequest.getTitle(),
				 * surveyQuestionnaireRequest.getDescription(),
				 * surveyQuestionnaireRequest.getQuestion(),
				 * surveyQuestionnaireRequest.getType(),
				 * surveyQuestionnaireRequest.getOptionMap(),
				 * surveyQuestionnaireRequest.getOptionWeightageMap()!=null?
				 * surveyQuestionnaireRequest.getOptionWeightageMap():null),
				 * surveyQuestionnaireRequest.getIsMandatory(), Boolean.TRUE, (sequenceId +
				 * 1l),surveyQuestionnaireRequest.getDependentQuestion(),
				 * surveyQuestionnaireRequest.getDependentOption());
				 */
				SurveySectionQuestions surveySectionQuestions = new SurveySectionQuestions();
						surveySectionQuestions.setId(SequenceGenerator.generateSequence(SurveySectionQuestions.SEQUENCE_NAME));
						surveySectionQuestions.setCommunityId(addSurveySectionQuestionRequest.getCommunityId());
						surveySectionQuestions.setSurveySectionQuestionId(surveySectionQuestionId);
						surveySectionQuestions.setLanguageId(surveyQuestionnaireRequest.getLanguageId());
						surveySectionQuestions.setSectionId(addSurveySectionQuestionRequest.getSectionId());
						surveySectionQuestions.setSurveyId(addSurveySectionQuestionRequest.getSurveyId());
						surveySectionQuestions.setTitle(surveyQuestionnaireRequest.getTitle());
						surveySectionQuestions.setDescription(surveyQuestionnaireRequest.getDescription());
						surveySectionQuestions.setQuestion(surveyQuestionnaireRequest.getQuestion());
						surveySectionQuestions.setType(surveyQuestionnaireRequest.getType());
						surveySectionQuestions.setOptionMap(surveyQuestionnaireRequest.getOptionMap());
						surveySectionQuestions.setHiddenOptions(surveyQuestionnaireRequest.getHiddenOptions());
						surveySectionQuestions.setOptionWeightageMap(surveyQuestionnaireRequest.getOptionWeightageMap()!=null?surveyQuestionnaireRequest.getOptionWeightageMap():null);
						surveySectionQuestions.setIsMandatory(surveyQuestionnaireRequest.getIsMandatory());
						surveySectionQuestions.setIsActive(true);
						surveySectionQuestions.setSequenceId(sequenceId + 1l);
						surveySectionQuestions.setDependentQuestion(surveyQuestionnaireRequest.getDependentQuestion());
						surveySectionQuestions.setDependentOption(surveyQuestionnaireRequest.getDependentOption());
						surveySectionQuestions.setCreatedDate(CommonUtils.getCurrentDate());
						surveySectionQuestions.setQuestionIndicator(surveyQuestionnaireRequest.getQuestionIndicator()!=null?surveyQuestionnaireRequest.getQuestionIndicator():null);
						surveySectionQuestions.setCommonIdentifier(surveyQuestionnaireRequest.getCommonIdentifier() != null ? surveyQuestionnaireRequest.getCommonIdentifier() : null);
						surveySectionQuestions.setImageTags(surveyQuestionnaireRequest.getImageTags()!=null?surveyQuestionnaireRequest.getImageTags():null);
						surveySectionQuestions.setTerminateQues(surveyQuestionnaireRequest.getTerminateQues()!=null?surveyQuestionnaireRequest.getTerminateQues():null);
						surveySectionQuestions.setTerminateQuesFlag(surveyQuestionnaireRequest.getTerminateQuesFlag()!=null?surveyQuestionnaireRequest.getTerminateQuesFlag():false);
						surveySectionQuestions.setDependentQuesMap(surveyQuestionnaireRequest.getDependentQuesMap()!=null?surveyQuestionnaireRequest.getDependentQuesMap():null);
						surveySectionQuestions.setChartTitle(surveyQuestionnaireRequest.getChartTitle());
						surveySectionQuestions.setIsVisibleforApp(surveyQuestionnaireRequest.getIsVisibleforApp());
						// Remove Data From Cache
						redisKeyUtils.deleteDataFromCache(surveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

						surveySectionQuestionsRepository.save(surveySectionQuestions);

				if (!sectionQuestionUniqueLanguageIds.contains(surveyQuestionnaireRequest.getLanguageId()))
					sectionQuestionUniqueLanguageIds.add(surveyQuestionnaireRequest.getLanguageId());
				
				boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
						addSurveySectionQuestionRequest.getCommunityId(),addSurveySectionQuestionRequest.getSurveyId(),surveyQuestionnaireRequest.getLanguageId());
				
				if(checkSurveyIndicatorData)
					addSurveyIndicatorQuestionData(surveySectionQuestions);
				else
					addSurveyAndIndicatorData(addSurveySectionQuestionRequest,surveySectionQuestions);
			}
			redisKeyUtils.deleteDataFromCache(addSurveySectionQuestionRequest.getCommunityId(), RedisKeyUtils.MASTER_SURVEY_KEY , RedisKeyUtils.MASTER_SURVEY_KEY );

			return AppMessages.MSG_SURVEY_SECTION_QUESTION_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String addSurveyDependentQuestions(AddSurveyDependentQuestionRequest addSurveyDependentQuestionRequest,
			UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside addSurveyDependentQuestions method");

		try {
			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			if (Objects.nonNull(addSurveyDependentQuestionRequest.getDependentQuestionsList())) {

				List<Long> dependentQuestionUniqueLanguageIds = new ArrayList<>();

				Long subQuestionId = SequenceGenerator
						.generateSequence(SurveyDependentQuestions.SURVEY_SUBQUESTIONS_ID_SEQUENCE_NAME);

				Long sequenceId = 0l;
				for (SurveyDependentQuestionsRequest surveyDependentQuestionsRequest : addSurveyDependentQuestionRequest
						.getDependentQuestionsList()) {

					sequenceId = 1l;
					SurveyDependentQuestions surveyDependentQuestions = new SurveyDependentQuestions(
							SequenceGenerator.generateSequence(SurveyDependentQuestions.SEQUENCE_NAME),
							surveyDependentQuestionsRequest.getLanguageId(),
							addSurveyDependentQuestionRequest.getSurveySectionQuestionId(), subQuestionId,
							addSurveyDependentQuestionRequest.getSubQuestionId() != null
									? addSurveyDependentQuestionRequest.getSubQuestionId()
									: 0l,
							surveyDependentQuestionsRequest.getTitle(),
							surveyDependentQuestionsRequest.getSelectedOption(),
							surveyDependentQuestionsRequest.getQuestion(), surveyDependentQuestionsRequest.getType(),
							surveyDependentQuestionsRequest.getOptionMap(),
							surveyDependentQuestionsRequest.getHiddenOptions(),
							surveyDependentQuestionsRequest.getWeightageOptionMap()!=null?surveyDependentQuestionsRequest.getWeightageOptionMap():null,
							surveyDependentQuestionsRequest.getIsMandatory(), Boolean.TRUE, sequenceId + 1l,null,
							addSurveyDependentQuestionRequest.getCommunityId() != null 
							? addSurveyDependentQuestionRequest.getCommunityId() : null ,
									surveyDependentQuestionsRequest.getQuestionIndicator()!=null?surveyDependentQuestionsRequest.getQuestionIndicator():null,
											surveyDependentQuestionsRequest.getCommonIdentifier() != null ? surveyDependentQuestionsRequest.getCommonIdentifier() : null,surveyDependentQuestionsRequest.getImageTags()!=null?surveyDependentQuestionsRequest.getImageTags():null,
													surveyDependentQuestionsRequest.getTerminateQues()!=null?surveyDependentQuestionsRequest.getTerminateQues():null,surveyDependentQuestionsRequest.getTerminateQuesFlag()!=null?surveyDependentQuestionsRequest.getTerminateQuesFlag():false,
															surveyDependentQuestionsRequest.getDependentQuesMap()!=null?surveyDependentQuestionsRequest.getDependentQuesMap():null,null,surveyDependentQuestionsRequest.getChartTitle(), surveyDependentQuestionsRequest.getIsVisibleforApp()	);
					surveyDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());


					// Remove Data From Cache
					redisKeyUtils.deleteDataFromCache(surveyDependentQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

					surveyDependentQuestions = surveyDependentQuestionsRepository.save(surveyDependentQuestions);

					childDependentQuestion(addSurveyDependentQuestionRequest.getSurveySectionQuestionId(),
							surveyDependentQuestionsRequest.getLanguageId(), surveyDependentQuestionsRequest,
							surveyDependentQuestions,addSurveyDependentQuestionRequest.getCommunityId() != null 
							? addSurveyDependentQuestionRequest.getCommunityId() : null);

					if (!dependentQuestionUniqueLanguageIds.contains(surveyDependentQuestionsRequest.getLanguageId()))
						dependentQuestionUniqueLanguageIds.add(surveyDependentQuestionsRequest.getLanguageId());
					
					boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
							addSurveyDependentQuestionRequest.getCommunityId(),addSurveyDependentQuestionRequest.getSurveyId(),surveyDependentQuestionsRequest.getLanguageId());
					
					if(checkSurveyIndicatorData)
						addSurveyIndicatorDependentQuestionData(addSurveyDependentQuestionRequest,surveyDependentQuestions);
					
				}
			}
			redisKeyUtils.deleteDataFromCache(addSurveyDependentQuestionRequest.getCommunityId(), RedisKeyUtils.MASTER_SURVEY_KEY , RedisKeyUtils.MASTER_SURVEY_KEY );

			return AppMessages.MSG_SURVEY_DEPENDENT_QUESTIONS_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String cloneSurveyToOtherCommunity(CloneSurveyToOtherCommunityRequest cloneSurveyToOtherCommunityRequest,
			UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside cloneSurveyToOtherCommunity method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			for (Long surveyId : cloneSurveyToOtherCommunityRequest.getSurveyIdList()) {

				MasterSurvey masterSurvey = masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(
						cloneSurveyToOtherCommunityRequest.getCommunityId(), surveyId,
						cloneSurveyToOtherCommunityRequest.getLanguageId());

				if (Objects.nonNull(masterSurvey)) {

					Long surveySequenceId = masterSurveyRepository.countByCommunityIdAndLanguageId(
							cloneSurveyToOtherCommunityRequest.getTargetCommunityId(),
							cloneSurveyToOtherCommunityRequest.getTargetLanguageId());

					Long clonedSurveyId = SequenceGenerator.generateSequence(MasterSurvey.SURVEY_ID_SEQUENCE_NAME);

					MasterSurvey clonedMasterSurvey = new MasterSurvey(
							SequenceGenerator.generateSequence(MasterSurvey.SEQUENCE_NAME),
							cloneSurveyToOtherCommunityRequest.getTargetCommunityId(), clonedSurveyId,
							cloneSurveyToOtherCommunityRequest.getTargetLanguageId(), masterSurvey.getName(),
							masterSurvey.getDescription(), masterSurvey.getStatus(), masterSurvey.getChannelType(),
							masterSurvey.getLocation(), masterSurvey.getIconUrl(), masterSurvey.getIsSectionEnabled(), masterSurvey.getIsActive(),
							(surveySequenceId + 1l),null,masterSurvey.getIsAIspecific(),masterSurvey.getSurveyScoreFlag(),masterSurvey.getRoleId()!=null?masterSurvey.getRoleId():null,
									masterSurvey.getRoleType()!=null?masterSurvey.getRoleType():null, masterSurvey.getSpecialSurvey(),
											masterSurvey.getRegistrationInfoFilter(), masterSurvey.getUserRegistrationFilterData(),masterSurvey.getMasterCategory(),masterSurvey.getCategoryName(),
											masterSurvey.getCategoryNameList(),
											masterSurvey.getEnableSRVerification() , masterSurvey.getIsVisibleforApp());

					clonedMasterSurvey.setCreatedDate(CommonUtils.getCurrentDate());
					masterSurveyRepository.save(clonedMasterSurvey);
					// Delete data from redis
					redisKeyUtils.delete(RedisKeyUtils.MASTER_SURVEY_KEY,clonedMasterSurvey.getCommunityId());

					cloneSurveySectionAndQuestionsOfSurveyToOtherCommunitySurvey(cloneSurveyToOtherCommunityRequest,
							surveyId, masterSurvey, clonedSurveyId);

				}

			}
			uniqueLanguageIds.add(cloneSurveyToOtherCommunityRequest.getTargetLanguageId());

			return AppMessages.MSG_SURVEYS_CLONED_TO_COMMUNITY;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void cloneSurveySectionAndQuestionsOfSurveyToOtherCommunitySurvey(
			CloneSurveyToOtherCommunityRequest cloneSurveyToOtherCommunityRequest, Long surveyId,
			MasterSurvey masterSurvey, Long clonedSurveyId) throws ParseException {

		List<SurveySection> surveySectionList = surveySectionRepository
				.findByCommunityIdAndSurveyIdAndLanguageIdOrderBySequenceIdAsc(masterSurvey.getCommunityId(), surveyId,
						masterSurvey.getLanguageId());

		List<Long> sectionUniqueLanguageIds = new ArrayList<>();
		List<Long> sectionQuestionUniqueLanguageIds = new ArrayList<>();
		sectionQuestionUniqueLanguageIds.add(cloneSurveyToOtherCommunityRequest.getTargetLanguageId());

		for (SurveySection surveySection : surveySectionList) {

			Long sectionSequenceId = surveySectionRepository.countByCommunityIdAndSurveyIdAndLanguageId(
					cloneSurveyToOtherCommunityRequest.getTargetCommunityId(), clonedSurveyId,
					cloneSurveyToOtherCommunityRequest.getTargetLanguageId());

			Long clonedSectionId = SequenceGenerator.generateSequence(SurveySection.SURVEY_SECTION_ID_SEQUENCE_NAME);

			SurveySection clonedSurveySection = new SurveySection(
					SequenceGenerator.generateSequence(SurveySection.SEQUENCE_NAME),
					cloneSurveyToOtherCommunityRequest.getTargetCommunityId(), clonedSectionId,
					cloneSurveyToOtherCommunityRequest.getTargetLanguageId(), clonedSurveyId, surveySection.getName(),
					surveySection.getDescription(), surveySection.getIsActive(), (sectionSequenceId + 1l),null,surveySection.getSectionScoreFlag());
			clonedSurveySection.setCreatedDate(CommonUtils.getCurrentDate());

			// Delete data from Cache
			redisKeyUtils.deleteDataFromCache(clonedSurveySection.getCommunityId(),RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY,MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID);

			surveySectionRepository.save(clonedSurveySection);

			List<SurveySectionQuestions> surveySectionQuestionsList = surveySectionQuestionsRepository
					.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdOrderBySequenceIdAsc(
							masterSurvey.getCommunityId(), surveyId, surveySection.getSectionId(),
							masterSurvey.getLanguageId());

			for (SurveySectionQuestions surveySectionQuestions : surveySectionQuestionsList) {

				Long sectionQuestionSequenceId = surveySectionQuestionsRepository
						.countByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(
								cloneSurveyToOtherCommunityRequest.getTargetCommunityId(), clonedSurveyId,
								clonedSectionId, cloneSurveyToOtherCommunityRequest.getTargetLanguageId());

				Long clonedSurveySectionQuestionId = SequenceGenerator
						.generateSequence(SurveySectionQuestions.SURVEY_SECTION_QUESTIONS_ID_SEQUENCE_NAME);

				SurveySectionQuestions clonedSurveySectionQuestions = new SurveySectionQuestions(
						SequenceGenerator.generateSequence(SurveySectionQuestions.SEQUENCE_NAME),
						cloneSurveyToOtherCommunityRequest.getTargetCommunityId(), clonedSurveySectionQuestionId,
						cloneSurveyToOtherCommunityRequest.getTargetLanguageId(), clonedSurveyId, clonedSectionId,
						surveySectionQuestions.getTitle(), surveySectionQuestions.getDescription(),
						surveySectionQuestions.getQuestion(), surveySectionQuestions.getType(),
						surveySectionQuestions.getOptionMap(), surveySectionQuestions.getHiddenOptions(), surveySectionQuestions.getIsMandatory(),
						surveySectionQuestions.getIsActive(), (sectionQuestionSequenceId + 1l));
				clonedSurveySectionQuestions.setCreatedDate(CommonUtils.getCurrentDate());

				// Remove Data From Cache
				redisKeyUtils.deleteDataFromCache(clonedSurveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

				surveySectionQuestionsRepository.save(clonedSurveySectionQuestions);

				List<SurveyDependentQuestions> surveyDependentQuestionsList = surveyDependentQuestionsRepository
						.findByQuestionIdAndLanguageId(surveySectionQuestions.getSurveySectionQuestionId(),
								surveySectionQuestions.getLanguageId());

				List<Long> dependentQuestionUniqueLanguageIds = new ArrayList<>();

				for (SurveyDependentQuestions surveyDependentQuestions : surveyDependentQuestionsList) {

					if (surveyDependentQuestions.getDependentSubQuestionId() == null
							|| (surveyDependentQuestions.getDependentSubQuestionId() != null
									&& surveyDependentQuestions.getDependentSubQuestionId().intValue() == 0)) {

						Long subQuestionId = SequenceGenerator
								.generateSequence(SurveyDependentQuestions.SURVEY_SUBQUESTIONS_ID_SEQUENCE_NAME);

						SurveyDependentQuestions clonedSurveyDependentQuestions = new SurveyDependentQuestions(
								SequenceGenerator.generateSequence(SurveyDependentQuestions.SEQUENCE_NAME),
								cloneSurveyToOtherCommunityRequest.getTargetLanguageId(), clonedSurveySectionQuestionId,
								subQuestionId, 0l, surveyDependentQuestions.getTitle(),
								surveyDependentQuestions.getSelectedOption(), surveyDependentQuestions.getQuestion(),
								surveyDependentQuestions.getType(), surveyDependentQuestions.getOptionMap(), 
								surveyDependentQuestions.getHiddenOptions(),
								surveyDependentQuestions.getOptionWeightageMap()!=null?surveyDependentQuestions.getOptionWeightageMap():null,
								surveyDependentQuestions.getIsMandatory(), surveyDependentQuestions.getIsActive(),
								surveyDependentQuestions.getSequenceId(),null,cloneSurveyToOtherCommunityRequest.getTargetCommunityId(),
								surveyDependentQuestions.getQuestionIndicator()!=null?surveyDependentQuestions.getQuestionIndicator():null,null,surveyDependentQuestions.getImageTags()!=null?surveyDependentQuestions.getImageTags():null,null,null,null,null,null , surveyDependentQuestions.getIsVisibleforApp() );
						clonedSurveyDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());

						// Remove Data From Cache
						redisKeyUtils.deleteDataFromCache(clonedSurveyDependentQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

						surveyDependentQuestionsRepository.save(clonedSurveyDependentQuestions);

						childQuestionsCloning(surveyDependentQuestions, subQuestionId, clonedSurveySectionQuestionId,cloneSurveyToOtherCommunityRequest.getTargetCommunityId());

					}
				}
				dependentQuestionUniqueLanguageIds.add(cloneSurveyToOtherCommunityRequest.getTargetLanguageId());
			}
		}
		sectionUniqueLanguageIds.add(cloneSurveyToOtherCommunityRequest.getTargetLanguageId());
	}

	private void childQuestionsCloning(SurveyDependentQuestions surveyDependentQuestions, Long dependentSubQuestionId,
			Long questionId,String targetCommunityId) throws ParseException {

		if (surveyDependentQuestionsRepository.existsByQuestionIdAndDependentSubQuestionIdAndLanguageId(
				surveyDependentQuestions.getQuestionId(), surveyDependentQuestions.getSubQuestionId(),
				surveyDependentQuestions.getLanguageId())) {

			List<SurveyDependentQuestions> childQuestionList = surveyDependentQuestionsRepository
					.findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrue(
							surveyDependentQuestions.getQuestionId(), surveyDependentQuestions.getLanguageId(),surveyDependentQuestions.getSubQuestionId()
							);

			for (SurveyDependentQuestions childQuestion : childQuestionList) {

				Long childQuestionId = SequenceGenerator
						.generateSequence(SurveyDependentQuestions.SURVEY_SUBQUESTIONS_ID_SEQUENCE_NAME);

				SurveyDependentQuestions clonedChildDependentQuestions = new SurveyDependentQuestions(
						SequenceGenerator.generateSequence(ServiceDependentQuestions.SEQUENCE_NAME),
						surveyDependentQuestions.getLanguageId(), questionId, childQuestionId, dependentSubQuestionId,
						childQuestion.getTitle(), childQuestion.getSelectedOption(), childQuestion.getQuestion(),
						childQuestion.getType(), childQuestion.getOptionMap(),
						childQuestion.getHiddenOptions(),
						surveyDependentQuestions.getOptionWeightageMap()!=null?surveyDependentQuestions.getOptionWeightageMap():null,childQuestion.getIsMandatory(),
						childQuestion.getIsActive(), childQuestion.getSequenceId(),null,targetCommunityId,
						childQuestion.getQuestionIndicator()!=null?childQuestion.getQuestionIndicator():null,null,surveyDependentQuestions.getImageTags()!=null?surveyDependentQuestions.getImageTags():null,null,null,null,null,null , surveyDependentQuestions.getIsVisibleforApp());
				clonedChildDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());

				// Remove Data From Cache
				redisKeyUtils.deleteDataFromCache(clonedChildDependentQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

				surveyDependentQuestionsRepository.save(clonedChildDependentQuestions);

				if (surveyDependentQuestionsRepository.existsByQuestionIdAndDependentSubQuestionIdAndLanguageId(
						childQuestion.getQuestionId(), childQuestion.getSubQuestionId(), childQuestion.getLanguageId()))
					childQuestionsCloning(childQuestion, childQuestionId, questionId,targetCommunityId);
			}
		}
	}

	@Override
	public String cloneSurveyToOtherLanguage(CloneSurveyToOtherLanguageRequest cloneSurveyToOtherLanguageRequest,
			UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside cloneSurveyToOtherLanguage method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			for (Long surveyId : cloneSurveyToOtherLanguageRequest.getSurveyIdList()) {

				MasterSurvey masterSurvey = masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(
						cloneSurveyToOtherLanguageRequest.getCommunityId(), surveyId,
						cloneSurveyToOtherLanguageRequest.getLanguageId());

				if (Objects.nonNull(masterSurvey)) {

					Long surveySequenceId = masterSurveyRepository.countByCommunityIdAndLanguageId(
							cloneSurveyToOtherLanguageRequest.getCommunityId(),
							cloneSurveyToOtherLanguageRequest.getTargetLanguageId());

					MasterSurvey clonedMasterSurvey = new MasterSurvey(
							SequenceGenerator.generateSequence(MasterSurvey.SEQUENCE_NAME),
							masterSurvey.getCommunityId(), surveyId,
							cloneSurveyToOtherLanguageRequest.getTargetLanguageId(), masterSurvey.getName(),
							masterSurvey.getDescription(), masterSurvey.getStatus(), masterSurvey.getChannelType(),
							masterSurvey.getLocation(), masterSurvey.getIconUrl(), masterSurvey.getIsSectionEnabled(), masterSurvey.getIsActive(),
							(surveySequenceId + 1l),null,masterSurvey.getIsAIspecific(),masterSurvey.getSurveyScoreFlag(),masterSurvey.getRoleId()!=null?masterSurvey.getRoleId():null,
									masterSurvey.getRoleType()!=null?masterSurvey.getRoleType():null,masterSurvey.getSpecialSurvey(),
											masterSurvey.getRegistrationInfoFilter(), masterSurvey.getUserRegistrationFilterData(), masterSurvey.getMasterCategory(), masterSurvey.getCategoryName(),
											masterSurvey.getCategoryNameList(),
											masterSurvey.getEnableSRVerification(), masterSurvey.getIsVisibleforApp());
					clonedMasterSurvey.setCreatedDate(CommonUtils.getCurrentDate());
					masterSurveyRepository.save(clonedMasterSurvey);
					// Delete data from redis
					redisKeyUtils.delete(RedisKeyUtils.MASTER_SURVEY_KEY,clonedMasterSurvey.getCommunityId());

					cloneSurveySectionsAndQuestionsOfSurveyToOtherLanguage(cloneSurveyToOtherLanguageRequest, surveyId,
							masterSurvey);

				}
			}
			uniqueLanguageIds.add(cloneSurveyToOtherLanguageRequest.getTargetLanguageId());

			return AppMessages.MSG_SURVEYS_CLONED_TO_LANGUAGE;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<SurveyDependentQuestions> twilioSurveyQuesions() {

		logger.info("SurveyServiceImpl - Inside twilioSurveyQuesions");
		return surveyDependentQuestionsRepository.findAll().stream().limit(5).collect(Collectors.toList());

	}

	private void cloneSurveySectionsAndQuestionsOfSurveyToOtherLanguage(
			CloneSurveyToOtherLanguageRequest cloneSurveyToOtherLanguageRequest, Long surveyId,
			MasterSurvey masterSurvey) throws ParseException {

		List<SurveySection> surveySectionList = surveySectionRepository
				.findByCommunityIdAndSurveyIdAndLanguageIdOrderBySequenceIdAsc(masterSurvey.getCommunityId(), surveyId,
						masterSurvey.getLanguageId());

		List<Long> sectionUniqueLanguageIds = new ArrayList<>();
		List<Long> sectionQuestionUniqueLanguageIds = new ArrayList<>();
		sectionQuestionUniqueLanguageIds.add(cloneSurveyToOtherLanguageRequest.getTargetLanguageId());

		for (SurveySection surveySection : surveySectionList) {

			Long sectionSequenceId = surveySectionRepository.countByCommunityIdAndSurveyIdAndLanguageId(
					masterSurvey.getCommunityId(), surveyId, cloneSurveyToOtherLanguageRequest.getTargetLanguageId());

			SurveySection clonedSurveySection = new SurveySection(
					SequenceGenerator.generateSequence(SurveySection.SEQUENCE_NAME),
					cloneSurveyToOtherLanguageRequest.getCommunityId(), surveySection.getSectionId(),
					cloneSurveyToOtherLanguageRequest.getTargetLanguageId(), surveyId, surveySection.getName(),
					surveySection.getDescription(), surveySection.getIsActive(), (sectionSequenceId + 1l),null,surveySection.getSectionScoreFlag());
			clonedSurveySection.setCreatedDate(CommonUtils.getCurrentDate());

			// Delete data from Cache
			redisKeyUtils.deleteDataFromCache(clonedSurveySection.getCommunityId(),RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY,MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID);

			surveySectionRepository.save(clonedSurveySection);

			List<SurveySectionQuestions> surveySectionQuestionsList = surveySectionQuestionsRepository
					.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdOrderBySequenceIdAsc(
							masterSurvey.getCommunityId(), surveyId, surveySection.getSectionId(),
							masterSurvey.getLanguageId());

			for (SurveySectionQuestions surveySectionQuestions : surveySectionQuestionsList) {

				Long sectionQuestionSequenceId = surveySectionQuestionsRepository
						.countByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(masterSurvey.getCommunityId(), surveyId,
								surveySection.getSectionId(), cloneSurveyToOtherLanguageRequest.getTargetLanguageId());

				SurveySectionQuestions clonedSurveySectionQuestions = new SurveySectionQuestions(
						SequenceGenerator.generateSequence(SurveySectionQuestions.SEQUENCE_NAME),
						cloneSurveyToOtherLanguageRequest.getCommunityId(),
						surveySectionQuestions.getSurveySectionQuestionId(),
						cloneSurveyToOtherLanguageRequest.getTargetLanguageId(), surveyId, surveySection.getSectionId(),
						surveySectionQuestions.getTitle(), surveySectionQuestions.getDescription(),
						surveySectionQuestions.getQuestion(), surveySectionQuestions.getType(),
						surveySectionQuestions.getOptionMap(),surveySectionQuestions.getHiddenOptions(), surveySectionQuestions.getIsMandatory(),
						surveySectionQuestions.getIsActive(), (sectionQuestionSequenceId + 1l));
				clonedSurveySectionQuestions.setCreatedDate(CommonUtils.getCurrentDate());

				// Remove Data From Cache
				redisKeyUtils.deleteDataFromCache(clonedSurveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

				surveySectionQuestionsRepository.save(clonedSurveySectionQuestions);

				List<SurveyDependentQuestions> surveyDependentQuestionsList = surveyDependentQuestionsRepository
						.findByQuestionIdAndLanguageId(surveySectionQuestions.getSurveySectionQuestionId(),
								surveySectionQuestions.getLanguageId());

				List<Long> dependentQuestionUniqueLanguageIds = new ArrayList<>();

				for (SurveyDependentQuestions surveyDependentQuestions : surveyDependentQuestionsList) {

					SurveyDependentQuestions clonedSurveyDependentQuestions = new SurveyDependentQuestions(
							SequenceGenerator.generateSequence(SurveyDependentQuestions.SEQUENCE_NAME),
							cloneSurveyToOtherLanguageRequest.getTargetLanguageId(),
							surveySectionQuestions.getSurveySectionQuestionId(),
							SequenceGenerator
									.generateSequence(SurveyDependentQuestions.SURVEY_SUBQUESTIONS_ID_SEQUENCE_NAME),
							null, surveyDependentQuestions.getTitle(), surveyDependentQuestions.getSelectedOption(),
							surveyDependentQuestions.getQuestion(), surveyDependentQuestions.getType(),
							surveyDependentQuestions.getOptionMap(),
							surveyDependentQuestions.getHiddenOptions(),
							surveyDependentQuestions.getOptionWeightageMap()!=null ?surveyDependentQuestions.getOptionWeightageMap():null,
							surveyDependentQuestions.getIsMandatory(),
							surveyDependentQuestions.getIsActive(), surveyDependentQuestions.getSequenceId(),null,cloneSurveyToOtherLanguageRequest.getCommunityId(),
							surveyDependentQuestions.getQuestionIndicator()!=null?surveyDependentQuestions.getQuestionIndicator():null,null,surveyDependentQuestions.getImageTags()!=null?surveyDependentQuestions.getImageTags():null,null,null,null,null,null , surveyDependentQuestions.getIsVisibleforApp());
							clonedSurveyDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());

					// Remove Data From Cache
					redisKeyUtils.deleteDataFromCache(clonedSurveyDependentQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

					surveyDependentQuestionsRepository.save(clonedSurveyDependentQuestions);

				}
				dependentQuestionUniqueLanguageIds.add(cloneSurveyToOtherLanguageRequest.getTargetLanguageId());
			}

		}
		sectionUniqueLanguageIds.add(cloneSurveyToOtherLanguageRequest.getTargetLanguageId());
	}

	@Override
	public String editSurvey(EditSurveyRequest editSurveyRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside editSurvey method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields

			for (SurveyDetails surveyDetail : editSurveyRequest.getSurveyDetailsList()) {

				if (masterSurveyRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
						editSurveyRequest.getCommunityId(), editSurveyRequest.getSurveyId(),
						surveyDetail.getLanguageId())) {

					MasterSurvey masterSurvey = masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(
							editSurveyRequest.getCommunityId(), editSurveyRequest.getSurveyId(),
							surveyDetail.getLanguageId());

					masterSurvey.setName(surveyDetail.getName());
					masterSurvey.setDescription(surveyDetail.getDescription());
					masterSurvey.setStatus(surveyDetail.getStatus());
					masterSurvey.setChannelType(surveyDetail.getChannelType());
					masterSurvey.setLocation(surveyDetail.getLocation());
					masterSurvey.setIconUrl(surveyDetail.getIconUrl());
					masterSurvey.setSurveyScoreFlag(surveyDetail.getSurveyScoreFlag());
					masterSurvey.setSpecialSurvey(surveyDetail.getSpecialSurvey()!=null ? surveyDetail.getSpecialSurvey():masterSurvey.getSpecialSurvey());
					masterSurvey.setCategoryName(surveyDetail.getCategoryName()!=null ? surveyDetail.getCategoryName():masterSurvey.getCategoryName());
					masterSurvey.setMasterCategory(surveyDetail.getMasterCategory()!=null ? surveyDetail.getMasterCategory():masterSurvey.getMasterCategory());
					masterSurvey.setEnableSRVerification(surveyDetail.getEnableSRVerification()!=null ? surveyDetail.getEnableSRVerification():masterSurvey.getEnableSRVerification());
					masterSurvey.setCategoryNameList(surveyDetail.getCategoryNameList()!=null? surveyDetail.getCategoryNameList():masterSurvey.getCategoryNameList());	
					masterSurvey.setRegistrationInfoFilter(editSurveyRequest.getRegistrationInfoFilter()!=null ? editSurveyRequest.getRegistrationInfoFilter():editSurveyRequest.getRegistrationInfoFilter());
					
					masterSurvey.setUserRegistrationFilterData(editSurveyRequest.getUserRegistrationFilterData()!=null ? 
							editSurveyRequest.getUserRegistrationFilterData():editSurveyRequest.getUserRegistrationFilterData());
					
					if(surveyDetail.getIsSectionEnabled() != null)
						masterSurvey.setIsSectionEnabled(surveyDetail.getIsSectionEnabled());
					
					if(surveyDetail.getIsAIspecific() !=null)
						masterSurvey.setIsAIspecific(surveyDetail.getIsAIspecific());
					
					if(surveyDetail.getIsVisibleforApp() !=null)
					masterSurvey.setIsVisibleforApp(surveyDetail.getIsVisibleforApp());
					
					masterSurveyRepository.save(masterSurvey);
					// Delete data from redis
					redisKeyUtils.deleteDataFromCache(editSurveyRequest.getCommunityId(), RedisKeyUtils.MASTER_SURVEY_KEY , RedisKeyUtils.MASTER_SURVEY_KEY );


					updateSurveyData(masterSurvey);
					
				} else {
					Long sequenceId = masterSurveyRepository.countByCommunityIdAndLanguageId(
							editSurveyRequest.getCommunityId(), surveyDetail.getLanguageId());

					MasterSurvey masterSurvey = new MasterSurvey(
							SequenceGenerator.generateSequence(MasterSurvey.SEQUENCE_NAME),
							editSurveyRequest.getCommunityId(), editSurveyRequest.getSurveyId(),
							surveyDetail.getLanguageId(), surveyDetail.getName(), surveyDetail.getDescription(),
							surveyDetail.getStatus(), surveyDetail.getChannelType(), surveyDetail.getLocation(),
							surveyDetail.getIconUrl(),surveyDetail.getIsSectionEnabled() != null ? surveyDetail.getIsSectionEnabled() : Boolean.FALSE, Boolean.TRUE, (sequenceId + 1l),null,surveyDetail.getIsAIspecific(),
									surveyDetail.getSurveyScoreFlag(),surveyDetail.getRoleId()!=null?surveyDetail.getRoleId():null,
											surveyDetail.getRoleType()!=null?surveyDetail.getRoleType():null,surveyDetail.getSpecialSurvey(),
													editSurveyRequest.getRegistrationInfoFilter(), editSurveyRequest.getUserRegistrationFilterData(), surveyDetail.getMasterCategory(), surveyDetail.getCategoryName(),surveyDetail.getCategoryNameList(),
													surveyDetail.getEnableSRVerification(), surveyDetail.getIsVisibleforApp());

					masterSurvey.setCreatedDate(CommonUtils.getCurrentDate());
					masterSurveyRepository.save(masterSurvey);
					// Delete data from redis
					redisKeyUtils.deleteDataFromCache(editSurveyRequest.getCommunityId(), RedisKeyUtils.MASTER_SURVEY_KEY , RedisKeyUtils.MASTER_SURVEY_KEY );

					updateSurveyData(masterSurvey);
				}

				if (!uniqueLanguageIds.contains(surveyDetail.getLanguageId()))
					uniqueLanguageIds.add(surveyDetail.getLanguageId());
				
				
				
				
			}
			return AppMessages.MSG_SURVEY_UPDATED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	

	@Override
	public String editSection(EditSectionRequest editSectionRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside editSection method");

		try {
			List<Long> sectionUniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields

			for (SectionDetails sectionDetail : editSectionRequest.getSectionDetailsList()) {

				if (surveySectionRepository.existsByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(
						editSectionRequest.getCommunityId(), editSectionRequest.getSurveyId(),
						editSectionRequest.getSectionId(), sectionDetail.getLanguageId())) {

					SurveySection surveySection = surveySectionRepository
							.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(editSectionRequest.getCommunityId(),
									editSectionRequest.getSurveyId(), editSectionRequest.getSectionId(),
									sectionDetail.getLanguageId());

					surveySection.setName(sectionDetail.getName());
					surveySection.setDescription(sectionDetail.getDescription());
					surveySection.setSectionScoreFlag(sectionDetail.getSectionScoreFlag());

					// Delete data from Cache
					redisKeyUtils.deleteDataFromCache(surveySection.getCommunityId(),RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY,MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID);

					surveySectionRepository.save(surveySection);
				} else {
					Long sequenceId = surveySectionRepository.countByCommunityIdAndSurveyIdAndLanguageId(
							editSectionRequest.getCommunityId(), editSectionRequest.getSurveyId(),
							sectionDetail.getLanguageId());

					SurveySection surveySection = new SurveySection(
							SequenceGenerator.generateSequence(SurveySection.SEQUENCE_NAME),
							editSectionRequest.getCommunityId(), editSectionRequest.getSectionId(),
							sectionDetail.getLanguageId(), editSectionRequest.getSurveyId(), sectionDetail.getName(),
							sectionDetail.getDescription(), Boolean.TRUE, (sequenceId + 1l),null,sectionDetail.getSectionScoreFlag());
					surveySection.setCreatedDate(CommonUtils.getCurrentDate());

					// Delete data from Cache
					redisKeyUtils.deleteDataFromCache(surveySection.getCommunityId(),RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY,MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID);

					surveySectionRepository.save(surveySection);
				}

				if (!sectionUniqueLanguageIds.contains(sectionDetail.getLanguageId()))
					sectionUniqueLanguageIds.add(sectionDetail.getLanguageId());
			}

			return AppMessages.MSG_SURVEY_SECTION_UPDATED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String editSurveySectionQuestion(EditSurveySectionQuestionRequest editSurveySectionQuestionRequest,
			UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside editSurveySectionQuestion method");

		try {
			List<Long> sectionQuestionUniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields

			for (EditSurveySectionQuestionnaireRequest questionnaireRequest : editSurveySectionQuestionRequest
					.getSurveySectionQuestionnaireList()) {

				if (surveySectionQuestionsRepository
						.existsByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdAndLanguageId(
								editSurveySectionQuestionRequest.getCommunityId(),
								editSurveySectionQuestionRequest.getSurveyId(),
								editSurveySectionQuestionRequest.getSectionId(), questionnaireRequest.getId(),
								questionnaireRequest.getLanguageId())) {

					SurveySectionQuestions surveySectionQuestions = surveySectionQuestionsRepository
							.findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdAndLanguageId(
									editSurveySectionQuestionRequest.getCommunityId(),
									editSurveySectionQuestionRequest.getSurveyId(),
									editSurveySectionQuestionRequest.getSectionId(), questionnaireRequest.getId(),
									questionnaireRequest.getLanguageId());

					surveySectionQuestions.setTitle(questionnaireRequest.getTitle());
					surveySectionQuestions.setDescription(questionnaireRequest.getDescription());
					surveySectionQuestions.setQuestion(questionnaireRequest.getQuestion());
					surveySectionQuestions.setType(questionnaireRequest.getType());
					surveySectionQuestions.setOptionMap(questionnaireRequest.getOptionMap());
					surveySectionQuestions.setHiddenOptions(questionnaireRequest.getHiddenOptions());
					surveySectionQuestions.setOptionWeightageMap(questionnaireRequest.getOptionWeightageMap()!=null?
							questionnaireRequest.getOptionWeightageMap():null);
					surveySectionQuestions.setIsMandatory(questionnaireRequest.getIsMandatory());
					surveySectionQuestions.setDependentQuestion(questionnaireRequest.getDependentQuestion());
					surveySectionQuestions.setDependentOption(questionnaireRequest.getDependentOption());
					surveySectionQuestions.setQuestionIndicator(questionnaireRequest.getQuestionIndicator()!=null?questionnaireRequest.getQuestionIndicator():null);
					surveySectionQuestions.setImageTags(questionnaireRequest.getImageTags()!=null?questionnaireRequest.getImageTags():null);

					surveySectionQuestions.setTerminateQues(questionnaireRequest.getTerminateQues()!=null?questionnaireRequest.getTerminateQues():null);
					surveySectionQuestions.setTerminateQuesFlag(questionnaireRequest.getTerminateQuesFlag()!=null?questionnaireRequest.getTerminateQuesFlag():false);
					surveySectionQuestions.setDependentQuesMap(questionnaireRequest.getDependentQuesMap()!=null?questionnaireRequest.getDependentQuesMap():null);
				    surveySectionQuestions.setCommonIdentifier(questionnaireRequest.getCommonIdentifier()!=null?questionnaireRequest.getCommonIdentifier():surveySectionQuestions.getCommonIdentifier());
				    surveySectionQuestions.setChartTitle(questionnaireRequest.getChartTitle());
				    surveySectionQuestions.setIsVisibleforApp(questionnaireRequest.getIsVisibleforApp());
					// Remove Data From Cache
					redisKeyUtils.deleteDataFromCache(surveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

					surveySectionQuestionsRepository.save(surveySectionQuestions);
					
					boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
							editSurveySectionQuestionRequest.getCommunityId(),editSurveySectionQuestionRequest.getSurveyId(),questionnaireRequest.getLanguageId());
					
					if(checkSurveyIndicatorData)
						updateSurveyIndicatorQuestionData(surveySectionQuestions);
					
					if (Objects.nonNull(questionnaireRequest.getDependentQuestionsList()))
						editDependentQuestionsForEditSectionQuestion(questionnaireRequest);
				} else
					addExtraQuestionsWithDifferentLanguageId(editSurveySectionQuestionRequest, questionnaireRequest);

				
				if (!sectionQuestionUniqueLanguageIds.contains(questionnaireRequest.getLanguageId()))
					sectionQuestionUniqueLanguageIds.add(questionnaireRequest.getLanguageId());
				
				

			}

			return AppMessages.MSG_SURVEY_SECTION_QUESTION_UPDATED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	private void addExtraQuestionsWithDifferentLanguageId(
			EditSurveySectionQuestionRequest editSurveySectionQuestionRequest,
			EditSurveySectionQuestionnaireRequest questionnaireRequest) throws ParseException {

		Long sequenceId = surveySectionQuestionsRepository.countByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(
				editSurveySectionQuestionRequest.getCommunityId(), editSurveySectionQuestionRequest.getSurveyId(),
				editSurveySectionQuestionRequest.getSectionId(), questionnaireRequest.getLanguageId());

		SurveySectionQuestions surveySectionQuestions = new SurveySectionQuestions(
				SequenceGenerator.generateSequence(SurveySectionQuestions.SEQUENCE_NAME),
				editSurveySectionQuestionRequest.getCommunityId(), questionnaireRequest.getId(),
				questionnaireRequest.getLanguageId(), editSurveySectionQuestionRequest.getSurveyId(),
				editSurveySectionQuestionRequest.getSectionId(), questionnaireRequest.getTitle(),
				questionnaireRequest.getDescription(), questionnaireRequest.getQuestion(),
				questionnaireRequest.getType(), questionnaireRequest.getOptionMap(), questionnaireRequest.getHiddenOptions(),
				 questionnaireRequest.getOptionWeightageMap()!=null?questionnaireRequest.getOptionWeightageMap():null,
				questionnaireRequest.getIsMandatory(), Boolean.TRUE, (sequenceId + 1l),questionnaireRequest.getDependentQuestion(),questionnaireRequest.getDependentOption() , questionnaireRequest.getIsVisibleforApp());

		surveySectionQuestions.setCreatedDate(CommonUtils.getCurrentDate());

		// Remove Data From Cache
		redisKeyUtils.deleteDataFromCache(surveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

		surveySectionQuestionsRepository.save(surveySectionQuestions);

		if (Objects.nonNull(questionnaireRequest.getDependentQuestionsList())) {

			List<Long> dependentQuestionUniqueLanguageIds = new ArrayList<>();

			for (EditSurveyDependentQuestionsRequest surveyDependentQuestionsRequest : questionnaireRequest
					.getDependentQuestionsList()) {

				SurveyDependentQuestions surveyDependentQuestions = new SurveyDependentQuestions(
						SequenceGenerator.generateSequence(SurveyDependentQuestions.SEQUENCE_NAME),
						questionnaireRequest.getLanguageId(), questionnaireRequest.getId(),
						surveyDependentQuestionsRequest.getSubQuestionId(), 0l,
						surveyDependentQuestionsRequest.getTitle(), surveyDependentQuestionsRequest.getSelectedOption(),
						surveyDependentQuestionsRequest.getQuestion(), surveyDependentQuestionsRequest.getType(),
						surveyDependentQuestionsRequest.getOptionMap(),
						surveyDependentQuestionsRequest.getHiddenOptions(),
						surveyDependentQuestionsRequest.getOptionWeightageMap()!=null?surveyDependentQuestionsRequest.getOptionWeightageMap():null,
						surveyDependentQuestionsRequest.getIsMandatory(), Boolean.TRUE, 0l,null,editSurveySectionQuestionRequest.getCommunityId(),
						surveyDependentQuestionsRequest.getQuestionIndicator()!=null?surveyDependentQuestionsRequest.getQuestionIndicator():null,
						surveyDependentQuestionsRequest.getCommonIdentifier() != null ? surveyDependentQuestionsRequest.getCommonIdentifier() : null,surveyDependentQuestionsRequest.getImageTags()!=null?surveyDependentQuestionsRequest.getImageTags():null,null,false,null,null,null ,surveyDependentQuestionsRequest.getIsVisibleforApp() );
				surveyDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());

				// Remove Data From Cache
				redisKeyUtils.deleteDataFromCache(surveyDependentQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

				surveyDependentQuestions = surveyDependentQuestionsRepository.save(surveyDependentQuestions);

				if (surveyDependentQuestionsRequest.getChildQuestionList() != null
						&& surveyDependentQuestionsRequest.getChildQuestionList().size() > 0) {

					editChildDependentQuestion(questionnaireRequest.getId(), questionnaireRequest.getLanguageId(),
							surveyDependentQuestionsRequest, surveyDependentQuestions);

				}
			}
			dependentQuestionUniqueLanguageIds.add(questionnaireRequest.getLanguageId());
		}
	}

	private void editDependentQuestionsForEditSectionQuestion(
			EditSurveySectionQuestionnaireRequest questionnaireRequest) throws ParseException {
		/*
		 * 
		 * List<Long> dependentQuestionUniqueLanguageIds = new ArrayList<>();
		 * 
		 * for(EditSurveyDependentQuestionsRequest editSurveyDependentQuestionsRequest :
		 * questionnaireRequest.getDependentQuestionsList()) {
		 * 
		 * if(surveyDependentQuestionsRepository.existsByQuestionIdAndLanguageId(
		 * questionnaireRequest.getId(), questionnaireRequest.getLanguageId(),
		 * editSurveyDependentQuestionsRequest.getId())) {
		 * 
		 * SurveyDependentQuestions surveyDependentQuestions =
		 * surveyDependentQuestionsRepository.
		 * findByQuestionIdAndLanguageIdAndId(questionnaireRequest.getId(),
		 * questionnaireRequest.getLanguageId(),
		 * editSurveyDependentQuestionsRequest.getId());
		 * 
		 * surveyDependentQuestions.setTitle(editSurveyDependentQuestionsRequest.
		 * getTitle()); surveyDependentQuestions.setSelectedOption(
		 * editSurveyDependentQuestionsRequest.getSelectedOption());
		 * surveyDependentQuestions.setQuestion(editSurveyDependentQuestionsRequest.
		 * getQuestion());
		 * surveyDependentQuestions.setType(editSurveyDependentQuestionsRequest.getType(
		 * ));
		 * surveyDependentQuestions.setOptionMap(editSurveyDependentQuestionsRequest.
		 * getOptionMap());
		 * surveyDependentQuestions.setIsMandatory(editSurveyDependentQuestionsRequest.
		 * getIsMandatory());
		 * 
		 * surveyDependentQuestions =
		 * surveyDependentQuestionsRepository.save(surveyDependentQuestions);
		 * 
		 * if(editSurveyDependentQuestionsRequest.getChildQuestionList() != null &&
		 * editSurveyDependentQuestionsRequest.getChildQuestionList().size() > 0) {
		 * 
		 * 
		 * editChildDependentQuestion(questionnaireRequest.getId(),questionnaireRequest.
		 * getLanguageId(), editSurveyDependentQuestionsRequest,
		 * surveyDependentQuestions);
		 * 
		 * }
		 * 
		 * } else { SurveyDependentQuestions surveyDependentQuestions = new
		 * SurveyDependentQuestions(
		 * SequenceGenerator.generateSequence(SurveyDependentQuestions.SEQUENCE_NAME),
		 * questionnaireRequest.getLanguageId(),
		 * questionnaireRequest.getId(),SequenceGenerator.generateSequence(
		 * SurveyDependentQuestions.SURVEY_SUBQUESTIONS_ID_SEQUENCE_NAME),null,
		 * editSurveyDependentQuestionsRequest.getTitle(),
		 * editSurveyDependentQuestionsRequest.getSelectedOption(),
		 * editSurveyDependentQuestionsRequest.getQuestion(),
		 * editSurveyDependentQuestionsRequest.getType(),
		 * editSurveyDependentQuestionsRequest.getOptionMap(),
		 * editSurveyDependentQuestionsRequest.getIsMandatory(), Boolean.TRUE,0l);
		 * surveyDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());
		 * 
		 * surveyDependentQuestions =
		 * surveyDependentQuestionsRepository.save(surveyDependentQuestions);
		 * 
		 * if(editSurveyDependentQuestionsRequest.getChildQuestionList() != null &&
		 * editSurveyDependentQuestionsRequest.getChildQuestionList().size() > 0) {
		 * 
		 * editChildDependentQuestion(questionnaireRequest.getId(),questionnaireRequest.
		 * getLanguageId(), editSurveyDependentQuestionsRequest,
		 * surveyDependentQuestions);
		 * 
		 * }
		 * 
		 * } }
		 * dependentQuestionUniqueLanguageIds.add(questionnaireRequest.getLanguageId());
		 * cacheDependentQuestionsBySurveySectionQuestionId(questionnaireRequest.getId()
		 * , dependentQuestionUniqueLanguageIds);
		 */}

	@Override
	public String rearrangeSurveys(RearrangeSurveysRequest rearrangeSurveysRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside rearrangeSurveys method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields

			for (SurveySequence surveySequence : rearrangeSurveysRequest.getSurveySequenceList()) {

				List<MasterSurvey> masterSurveyList = masterSurveyRepository.findByCommunityIdAndSurveyId(
						rearrangeSurveysRequest.getCommunityId(), surveySequence.getSurveyId());

				for (MasterSurvey masterSurvey : masterSurveyList) {
					masterSurvey.setSequenceId(surveySequence.getSequenceId());
					masterSurveyRepository.save(masterSurvey);
					// Delete data from redis
					redisKeyUtils.delete(RedisKeyUtils.MASTER_SURVEY_KEY,masterSurvey.getCommunityId());

					if (!uniqueLanguageIds.contains(masterSurvey.getLanguageId()))
						uniqueLanguageIds.add(masterSurvey.getLanguageId());
				}
			}
			return AppMessages.MSG_SURVEYS_REARRANGED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String rearrangeSurveySections(RearrangeSurveySectionsRequest rearrangeSurveySectionsRequest,
			UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside rearrangeSurveySections method");

		try {
			if (rearrangeSurveySectionsRequest.getSectionSequenceList() == null
					|| rearrangeSurveySectionsRequest.getSectionSequenceList().isEmpty()) {
				throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

			for (SectionSequence sectionSequence : rearrangeSurveySectionsRequest.getSectionSequenceList()) {
				List<SurveySection> surveySectionList = surveySectionRepository.findByCommunityIdAndSurveyIdAndSectionId(
						rearrangeSurveySectionsRequest.getCommunityId(),
						rearrangeSurveySectionsRequest.getSurveyId(),
						sectionSequence.getSectionId());

				for (SurveySection surveySection : surveySectionList) {
					surveySection.setSequenceId(sectionSequence.getSequenceId());
					surveySectionRepository.save(surveySection);
					redisKeyUtils.deleteDataFromCache(surveySection.getCommunityId(),
							RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY, MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID);
				}
			}
			return AppMessages.MSG_SURVEY_SECTIONS_REARRANGED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String rearrangeSurveySectionQuestions(
			RearrangeSurveySectionQuestionsRequest rearrangeSurveySectionQuestionsRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside rearrangeSurveySectionQuestions method");

		try {
			// TODO: Need to Update UpdatedBy Fields

			for (SectionQuestionSequence sectionQuestionSequence : rearrangeSurveySectionQuestionsRequest
					.getSectionQuestionSequenceList()) {

				if (rearrangeSurveySectionQuestionsRequest.getQuestionId().intValue() == 0) {

					List<SurveySectionQuestions> surveySectionQuestionsList = surveySectionQuestionsRepository
							.findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionId(
									rearrangeSurveySectionQuestionsRequest.getCommunityId(),
									rearrangeSurveySectionQuestionsRequest.getSurveyId(),
									rearrangeSurveySectionQuestionsRequest.getSectionId(),
									sectionQuestionSequence.getQuestionId());

					for (SurveySectionQuestions surveySectionQuestions : surveySectionQuestionsList) {

						if (surveySectionQuestions.getSurveySectionQuestionId().intValue() == sectionQuestionSequence
								.getQuestionId().intValue()) {
							surveySectionQuestions.setSequenceId(sectionQuestionSequence.getSequenceId());

							// Remove Data From Cache
							redisKeyUtils.deleteDataFromCache(surveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

							surveySectionQuestionsRepository.save(surveySectionQuestions);
						}
					}
				} else {

					childQuestionSequenceChange(rearrangeSurveySectionQuestionsRequest, sectionQuestionSequence);

				}
			}

			return AppMessages.MSG_SURVEY_SECTION_QUESTIONS_REARRANGED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	private void childQuestionSequenceChange(
			RearrangeSurveySectionQuestionsRequest rearrangeSurveySectionQuestionsRequest,
			SectionQuestionSequence sectionQuestionSequence) {

		List<SurveyDependentQuestions> surveyDependentQuestionList = new ArrayList<SurveyDependentQuestions>();
		List<SurveyDependentQuestions> saveSurveyDependentQuestionList = new ArrayList<SurveyDependentQuestions>();

		if (rearrangeSurveySectionQuestionsRequest.getSubQuestionId() != null
				&& rearrangeSurveySectionQuestionsRequest.getSubQuestionId().intValue() != 0) {
			surveyDependentQuestionList = surveyDependentQuestionsRepository.findByQuestionIdAndDependentSubQuestionId(
					rearrangeSurveySectionQuestionsRequest.getQuestionId(),
					rearrangeSurveySectionQuestionsRequest.getSubQuestionId());

			for (SurveyDependentQuestions childQuestion : surveyDependentQuestionList) {

				if (childQuestion.getSubQuestionId().intValue() == sectionQuestionSequence.getQuestionId().intValue()) {
					childQuestion.setSequenceId(sectionQuestionSequence.getSequenceId());
					saveSurveyDependentQuestionList.add(childQuestion);
				}
			}

		} else {

			surveyDependentQuestionList = surveyDependentQuestionsRepository
					.findByQuestionId(rearrangeSurveySectionQuestionsRequest.getQuestionId());

			for (SurveyDependentQuestions childQuestion : surveyDependentQuestionList) {

				boolean condition = (childQuestion.getDependentSubQuestionId() == null
						|| (childQuestion.getDependentSubQuestionId() != null
								&& childQuestion.getDependentSubQuestionId().intValue() == 0)) && childQuestion.getSubQuestionId().intValue() == sectionQuestionSequence.getQuestionId()
						.intValue();
				if (condition) {
childQuestion.setSequenceId(sectionQuestionSequence.getSequenceId());
saveSurveyDependentQuestionList.add(childQuestion);

// Remove Data From Cache
redisKeyUtils.deleteDataFromCache(rearrangeSurveySectionQuestionsRequest.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);
}
			}
		}
		surveyDependentQuestionsRepository.saveAll(saveSurveyDependentQuestionList);
	}

	@Override
	public List<GetSurveyByCommunityIdResponse> getSurveyByCommunityId(
			GetSurveyByCommunityIdRequest getSurveyByCommunityIdRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside getSurveyByCommunityId method");
		String redisKey = "";
		try {
			List<MasterSurvey> masterSurveyList = new ArrayList<MasterSurvey>();

			if (!StringUtils.isEmpty(getSurveyByCommunityIdRequest.getCommunityId())) {
				Community community = communityRepository
						.findByIsactiveTrueAndId(getSurveyByCommunityIdRequest.getCommunityId());
				if (Objects.nonNull(community)) {

					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
					String jsonString = objectMapper.writeValueAsString(getSurveyByCommunityIdRequest).concat(serverName);
					redisKey = RedisKeyUtils.MASTER_SURVEY_KEY + jsonString;

					if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
						// Get Data from Redis
						GetSurveyByCommunityIdResponse cacheData = redisKeyUtils.getDataFromRedis(redisKey,
								GetSurveyByCommunityIdResponse.class);
						if (Objects.nonNull(cacheData)) {
							List<GetSurveyByCommunityIdResponse> cacheresponseList = new ArrayList<>();
							cacheresponseList.add(cacheData);
							return cacheresponseList;
						}
					}

					if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString,
							RedisKeyUtils.MASTER_SURVEY_KEY)
							&& !Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())
							&& community.getFromCache()) {
						logger.error("Fetching Cache data from database getSurveyByCommunityId");
						// List<GetServiceByCommunityIdResponse> responseList = new ArrayList<>();
						CommunityCacheData communityCacheData = communityCacheDataRepository
								.findByKeyAndKeyIdentifier(jsonString, RedisKeyUtils.MASTER_SURVEY_KEY);

						return communityCacheData.getSurveyByCommunityIdResponse();

					} else {

						if (getSurveyByCommunityIdRequest.getType() != null
								&& "dashboard".equalsIgnoreCase(getSurveyByCommunityIdRequest.getType())) {
							logger.info("SurveyServiceImpl - Get data from DB for getSurveyByCommunityId()");
							if (getSurveyByCommunityIdRequest.getCategoryName() != null) {
								masterSurveyList = masterSurveyRepository
										.findByCommunityIdAndCategoryNameAndLanguageIdOrderBySequenceIdAsc(
												getSurveyByCommunityIdRequest.getCommunityId(),
												getSurveyByCommunityIdRequest.getCategoryName(),
												getSurveyByCommunityIdRequest.getLanguageId());

							} else {
								masterSurveyList = masterSurveyRepository
										.findByCommunityIdAndLanguageIdOrderBySequenceIdAsc(
												getSurveyByCommunityIdRequest.getCommunityId(),
												getSurveyByCommunityIdRequest.getLanguageId());
							}

						} else {
							Query query = new Query();

							query.addCriteria(
									Criteria.where("communityId").is(getSurveyByCommunityIdRequest.getCommunityId()))
									.addCriteria(Criteria.where("isActive").is(true));

							if (getSurveyByCommunityIdRequest.getLanguageId() != null) {
								query.addCriteria(
										Criteria.where("languageId").is(getSurveyByCommunityIdRequest.getLanguageId()));
							}
							//private List<String> categoryNameList;
//							if (getSurveyByCommunityIdRequest.getCategoryName() != null) {
//								query.addCriteria(Criteria.where("categoryName")
//										.is(getSurveyByCommunityIdRequest.getCategoryName()));
//							}
//							
							if (getSurveyByCommunityIdRequest.getCategoryName() != null && !getSurveyByCommunityIdRequest.getCategoryName().isEmpty()) {
							    query.addCriteria(
							        new Criteria().orOperator(
							            Criteria.where("categoryName").is(getSurveyByCommunityIdRequest.getCategoryName()),
							            Criteria.where("categoryNameList").in(getSurveyByCommunityIdRequest.getCategoryName())
							        )
							    );
							}

							if (getSurveyByCommunityIdRequest.getSurveyId() != null) {
								query.addCriteria(
										Criteria.where("surveyId").is(getSurveyByCommunityIdRequest.getSurveyId()));
							} else if (getSurveyByCommunityIdRequest.getIsSpecialSuvrey()
									&& getSurveyByCommunityIdRequest.getSurveyId() == null) {
								if (getSurveyByCommunityIdRequest.getSurveyList() != null
										&& !getSurveyByCommunityIdRequest.getSurveyList().isEmpty()) {
									query.addCriteria(Criteria.where("surveyId")
											.in(getSurveyByCommunityIdRequest.getSurveyList()))
											.addCriteria(Criteria.where("specialSurvey").is(true));
								} else {
									query.addCriteria(
											new Criteria().orOperator(Criteria.where("specialSurvey").is(null),
													Criteria.where("specialSurvey").is(false)));
								}
							} else {
								query.addCriteria(new Criteria().orOperator(Criteria.where("specialSurvey").is(null),
										Criteria.where("specialSurvey").is(false)));
							}
							query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));

							masterSurveyList = mongoTemplate.find(query, MasterSurvey.class);

						}

						// check for archive
						List<MasterSurvey> masterSurveys = new ArrayList<MasterSurvey>();
						masterSurveyList.forEach(masterSurvey -> {
							if (!"archived".equalsIgnoreCase(masterSurvey.getManagingStatus()))
								masterSurveys.add(masterSurvey);

						});

						List<GetSurveyByCommunityIdResponse> responseList = ResponseUtils
								.getSurveyByCommunityIdResponse(masterSurveys.stream()
										.map(MasterSurvey::getMasterSurveyDTO).collect(Collectors.toList()));

						if (community.getFromCache()) {
							String response = redisKeyUtils.objectToString(responseList);
							if (Objects.nonNull(responseList)
									&& Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())) {
								logger.info("SurveyServiceImpl - Save data to redis for getSurveyByCommunityId()");
								redisKeyUtils.save(redisKey, response);
							} else {
								asyncServiceImpl.saveDataInMobileMasterSurvey(jsonString, responseList,
										RedisKeyUtils.MASTER_SURVEY_KEY);
							}

						}
						return responseList;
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
	
	
	@Override
	public List<GetOverallSurveyDataResponse> getOverallSurveyData(
			GetOverallSurveyDataRequest getOverallSurveyDataRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside getOverallSurveyData method");
		try {
			if (getOverallSurveyDataRequest.getCommunityId() != null) {

				Query query = new Query(Criteria.where("communityId").is(getOverallSurveyDataRequest.getCommunityId()))
						.addCriteria(Criteria.where("languageId").is(getOverallSurveyDataRequest.getLanguageId()))
						.addCriteria(Criteria.where("isActive").is(true))
						.addCriteria(new Criteria().orOperator(Criteria.where("specialSurvey").is(null),
										Criteria.where("specialSurvey").is(false)));
				List<MasterSurvey> surveys = mongoTemplate.find(query, MasterSurvey.class);

//				Set<Long> distinctSurveyIds = new HashSet<>();
//				for (MasterSurvey survey : surveys) {
//					distinctSurveyIds.add(survey.getSurveyId());
//				}
//
//				// Creating a new list to store surveys with distinct surveyIds
//				List<MasterSurvey> surveysWithDistinctIds = new ArrayList<>();
//				for (MasterSurvey survey : surveys) {
//					if (distinctSurveyIds.contains(survey.getSurveyId())) {
//						surveysWithDistinctIds.add(survey);
//						distinctSurveyIds.remove(survey.getSurveyId()); // Removing added surveyId to ensure uniqueness
//					}
//				}

				List<GetOverallSurveyDataResponse> getOverallSurveyDataResponseList = new ArrayList<GetOverallSurveyDataResponse>();

				for (MasterSurvey survey : surveys) {
					GetOverallSurveyDataResponse getOverallSurveyDataResponse = new GetOverallSurveyDataResponse();
					getOverallSurveyDataResponse.setSurveyId(survey.getSurveyId());
					getOverallSurveyDataResponse.setSurveyName(survey.getName());

					// isActive , community
					Query countQuery = new Query(
							Criteria.where("communityId").is(getOverallSurveyDataRequest.getCommunityId()))
							.addCriteria(Criteria.where("surveyId").is(survey.getSurveyId()))
							.addCriteria(Criteria.where("isActive").is(true));
					
					if (getOverallSurveyDataRequest.getDateFilter()!=null
							&& getOverallSurveyDataRequest.getDateFilter().getFrom()!=null  
							&& getOverallSurveyDataRequest.getDateFilter().getTo() !=null) {
						countQuery.addCriteria(Criteria.where("createdDate")
								.gte(getOverallSurveyDataRequest.getDateFilter().getFrom())
								.lte(getOverallSurveyDataRequest.getDateFilter().getTo()));
					}
					if (getOverallSurveyDataRequest.getUniqueUsers()) {
						getOverallSurveyDataResponse.setUniqueCount((long) new HashSet<>(
								mongoTemplate.findDistinct(countQuery, "userId", "caseset_survey", Long.class)).size());
					}
					Long sectionWiseUniqueCount = (long) new HashSet<>(
							mongoTemplate.findDistinct(countQuery, "sectionRefId", "caseset_survey", Long.class)).size();
					countQuery.addCriteria(Criteria.where("sectionRefId").is(null));
					
					
					
					Long formsCount = mongoTemplate.count(countQuery, CaseSetSurvey.class);

					getOverallSurveyDataResponse.setFormsCount(sectionWiseUniqueCount+formsCount);

					

					getOverallSurveyDataResponseList.add(getOverallSurveyDataResponse);
				}
				return getOverallSurveyDataResponseList;
			}
			throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<GetAllSurveyByCommunityIdResponse> getAllSurveyByCommunityId(
			GetSurveyByCommunityIdRequest getSurveyByCommunityIdRequest, UserDTO userDTO) {	logger.info("SurveyServiceImpl - Inside getAllSurveyByCommunityId method");
			String redisKey = "";
			try {
				List<MasterSurvey> masterSurveyList = new ArrayList<MasterSurvey>();

				if (!StringUtils.isEmpty(getSurveyByCommunityIdRequest.getCommunityId())) {
					Community community = communityRepository
							.findByIsactiveTrueAndId(getSurveyByCommunityIdRequest.getCommunityId());
					if (Objects.nonNull(community)) {

						ObjectMapper objectMapper = new ObjectMapper();
						objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
						String jsonString = objectMapper.writeValueAsString(getSurveyByCommunityIdRequest).concat(serverName);
						redisKey = RedisKeyUtils.MASTER_SURVEY_KEY + jsonString;

						if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
							// Get Data from Redis
							GetAllSurveyByCommunityIdResponse cacheData = redisKeyUtils.getDataFromRedis(redisKey,
									GetAllSurveyByCommunityIdResponse.class);
							if (Objects.nonNull(cacheData)) {
								List<GetAllSurveyByCommunityIdResponse> cacheresponseList = new ArrayList<>();
								cacheresponseList.add(cacheData);
								return cacheresponseList;
							}
						}

						if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString,
								RedisKeyUtils.MASTER_SURVEY_KEY)
								&& !Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())
								&& community.getFromCache()) {
							logger.error("Fetching Cache data from database getSurveyByCommunityId");
							// List<GetServiceByCommunityIdResponse> responseList = new ArrayList<>();
							CommunityCacheData communityCacheData = communityCacheDataRepository
									.findByKeyAndKeyIdentifier(jsonString, RedisKeyUtils.MASTER_SURVEY_KEY);

							return communityCacheData.getAllSurveyByCommunityIdResponse();

						} else {
							
							Query query = new Query();

							if (getSurveyByCommunityIdRequest.getType() != null
									&& "dashboard".equalsIgnoreCase(getSurveyByCommunityIdRequest.getType())) {
								logger.info("SurveyServiceImpl - Get data from DB for getSurveyByCommunityId()");
								if (getSurveyByCommunityIdRequest.getCategoryName() != null) {
//									Query query=new Query();
//									query.addCriteria(Criteria.where(redisKey).is(getSurveyByCommunityIdRequest.getCommunityId()))	;	
									masterSurveyList = masterSurveyRepository
											.findByCommunityIdAndCategoryNameAndLanguageIdOrderBySequenceIdAsc(
													getSurveyByCommunityIdRequest.getCommunityId(),
													getSurveyByCommunityIdRequest.getCategoryName(),
													getSurveyByCommunityIdRequest.getLanguageId());

								} else {
									masterSurveyList = masterSurveyRepository
											.findByCommunityIdAndLanguageIdOrderBySequenceIdAsc(
													getSurveyByCommunityIdRequest.getCommunityId(),
													getSurveyByCommunityIdRequest.getLanguageId());
								}

							}
							else {
								
//								Query query = new Query();

								query.addCriteria(
										Criteria.where("communityId").is(getSurveyByCommunityIdRequest.getCommunityId()))
										.addCriteria(Criteria.where("isActive").is(true));

								if (getSurveyByCommunityIdRequest.getLanguageId() != null) {
									query.addCriteria(
											Criteria.where("languageId").is(getSurveyByCommunityIdRequest.getLanguageId()));
								}
								if (getSurveyByCommunityIdRequest.getCategoryName() != null) {
									query.addCriteria(Criteria.where("categoryName")
											.is(getSurveyByCommunityIdRequest.getCategoryName()));
								}

								if (getSurveyByCommunityIdRequest.getSurveyId() != null) {
									query.addCriteria(
											Criteria.where("surveyId").is(getSurveyByCommunityIdRequest.getSurveyId()));
								} else if (getSurveyByCommunityIdRequest.getIsSpecialSuvrey()
										&& getSurveyByCommunityIdRequest.getSurveyId() == null) {
									if (getSurveyByCommunityIdRequest.getSurveyList() != null
											&& !getSurveyByCommunityIdRequest.getSurveyList().isEmpty()) {
										query.addCriteria(Criteria.where("surveyId")
												.in(getSurveyByCommunityIdRequest.getSurveyList()))
												.addCriteria(Criteria.where("specialSurvey").is(true));
									} else {
										query.addCriteria(
												new Criteria().orOperator(Criteria.where("specialSurvey").is(null),
														Criteria.where("specialSurvey").is(false)));
									}
								}
									else {
									query.addCriteria(new Criteria().orOperator(Criteria.where("specialSurvey").is(null),
											Criteria.where("specialSurvey").is(false)));
								}
								query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));

								masterSurveyList = mongoTemplate.find(query, MasterSurvey.class);

							}
							

//							Query query = new Query();
//							query.with(Sort.by(Sort.Direction.DESC, "createdDate"));
//							if (getSurveyByCommunityIdRequest.getLimitFrom() != null
//									&& getSurveyByCommunityIdRequest.getLimitTo() != null) {
	//
//								query.skip(getSurveyByCommunityIdRequest.getLimitFrom());
//								query.limit(getSurveyByCommunityIdRequest.getLimitTo() - getSurveyByCommunityIdRequest.getLimitFrom());
	//
//							} 
//								else {
//								query.limit(10);
//							}
//							masterSurveyList = mongoTemplate.find(query, MasterSurvey.class);
						

							// check for archive
							List<MasterSurvey> masterSurveys = new ArrayList<MasterSurvey>();
							masterSurveyList.forEach(masterSurvey -> {
								if (!"archived".equalsIgnoreCase(masterSurvey.getManagingStatus()))
									masterSurveys.add(masterSurvey);

							});

//			List<GetAllSurveyByCommunityIdResponse> responseList = ResponseUtils.getSurveyByCommunityIdResponse(
//					masterSurveys.stream().map(MasterSurvey::getMasterSurveyDTO).collect(Collectors.toList()));

							List<GetAllSurveyByCommunityIdResponse> responseList = new LinkedList();

							List<MasterSurveyDTO> masterSurveyDTOList = masterSurveys.stream()
									.map(MasterSurvey::getMasterSurveyDTO).collect(Collectors.toList());

							for (MasterSurveyDTO masterSurveyDTO : masterSurveyDTOList) {

								GetSectionBySurveyIdRequest getAllSectionBySurveyIdRequest = new GetSectionBySurveyIdRequest(
										masterSurveyDTO.getCommunityId(), masterSurveyDTO.getSurveyId(), masterSurveyDTO.getLanguageId(),"mobile");
								List<GetAllSectionBySurveyIdResponse> getAllSectionBySurveyIdResponseList = new LinkedList<>();
								try {
									List<GetSectionBySurveyIdResponse> sectionBySurveyIdResponseList = getSectionBySurveyId(
											getAllSectionBySurveyIdRequest, null);

									for (GetSectionBySurveyIdResponse section : sectionBySurveyIdResponseList) {
										GetSurveySectionQuestionsBySectionIdRequest getSurveySectionQuestionsBySectionIdRequest = new GetSurveySectionQuestionsBySectionIdRequest(
												section.getCommunityId(), section.getSurveyId(), section.getId(),
												masterSurveyDTO.getLanguageId());

										List<GetSurveySectionQuestionsBySectionIdResponse> getSurveyQuestionsForDashboard = getSurveySectionQuestionsBySectionId(
												getSurveySectionQuestionsBySectionIdRequest, null);

										List<GetAllSurveySectionQuestionsBySectionIdResponse> getAllSurveySectionQuestionsBySectionIdResponseList = new LinkedList<>();

										for (GetSurveySectionQuestionsBySectionIdResponse question : getSurveyQuestionsForDashboard) {

											GetAllSurveySectionQuestionsBySectionIdResponse getSurveySectionQuestionsBySectionIdResponse = new GetAllSurveySectionQuestionsBySectionIdResponse();
											getSurveySectionQuestionsBySectionIdResponse
													.setCommunityId(question.getCommunityId());
											getSurveySectionQuestionsBySectionIdResponse
													.setSurveyId(question.getSurveyId());
											getSurveySectionQuestionsBySectionIdResponse
													.setLanguageId(question.getLanguageId());
											getSurveySectionQuestionsBySectionIdResponse
													.setSectionId(question.getSectionId());
											getSurveySectionQuestionsBySectionIdResponse
													.setSectionName(question.getSectionName());
											getSurveySectionQuestionsBySectionIdResponse
													.setQuestionnaire(question.getQuestionnaire());

											getAllSurveySectionQuestionsBySectionIdResponseList
													.add(getSurveySectionQuestionsBySectionIdResponse);
										}

										GetAllSectionBySurveyIdResponse getAllSectionBySurveyIdResponse = new GetAllSectionBySurveyIdResponse();
										getAllSectionBySurveyIdResponse.setId(section.getId());
										getAllSectionBySurveyIdResponse.setCommunityId(section.getCommunityId());
										getAllSectionBySurveyIdResponse.setSurveyId(section.getSurveyId());
										getAllSectionBySurveyIdResponse.setName(section.getName());
										getAllSectionBySurveyIdResponse.setDescription(section.getDescription());
										getAllSectionBySurveyIdResponse.setIsActive(section.getIsActive());
										getAllSectionBySurveyIdResponse.setSectionScoreFlag(section.getSectionScoreFlag());
										getAllSectionBySurveyIdResponse.setGetAllSurveySectionQuestionsBySectionIdResponseList(
														getAllSurveySectionQuestionsBySectionIdResponseList);

										getAllSectionBySurveyIdResponseList.add(getAllSectionBySurveyIdResponse);
									}
								} catch (Exception ex) {
								}

								GetAllSurveyByCommunityIdResponse getallServiceByCommunityIdResponse = new GetAllSurveyByCommunityIdResponse();
								getallServiceByCommunityIdResponse.setId(masterSurveyDTO.getSurveyId());
								getallServiceByCommunityIdResponse.setCommunityId(masterSurveyDTO.getCommunityId());
								getallServiceByCommunityIdResponse.setName(masterSurveyDTO.getName());
								getallServiceByCommunityIdResponse.setStatus(masterSurveyDTO.getStatus());
								getallServiceByCommunityIdResponse.setChannelType(masterSurveyDTO.getChannelType());
								getallServiceByCommunityIdResponse.setLocation(masterSurveyDTO.getLocation());
								getallServiceByCommunityIdResponse.setDescription(masterSurveyDTO.getDescription());
								getallServiceByCommunityIdResponse.setIconUrl(masterSurveyDTO.getIconUrl());
								getallServiceByCommunityIdResponse.setSequenceId(masterSurveyDTO.getSequenceId());
								getallServiceByCommunityIdResponse
										.setIsSectionEnabled(masterSurveyDTO.getIsSectionEnabled() != null
												? masterSurveyDTO.getIsSectionEnabled()
												: Boolean.FALSE);
								getallServiceByCommunityIdResponse.setIsActive(masterSurveyDTO.getIsActive());
								getallServiceByCommunityIdResponse.setIsAIspecific(masterSurveyDTO.getIsAIspecific());
								getallServiceByCommunityIdResponse.setSurveyScoreFlag(masterSurveyDTO.getSurveyScoreFlag());
								getallServiceByCommunityIdResponse.setRoleType(masterSurveyDTO.getRoleType());
								getallServiceByCommunityIdResponse.setRoleId(masterSurveyDTO.getRoleId());
								getallServiceByCommunityIdResponse.setSpecialSurvey(masterSurveyDTO.getSpecialSurvey());
								getallServiceByCommunityIdResponse.setMasterCategory(masterSurveyDTO.getMasterCategory());
								getallServiceByCommunityIdResponse.setCategoryName(masterSurveyDTO.getCategoryName());
								getallServiceByCommunityIdResponse.setIsVisibleforApp(masterSurveyDTO.getIsVisibleforApp());

								getallServiceByCommunityIdResponse
										.setGetAllSectionBySurveyIdResponseList(getAllSectionBySurveyIdResponseList);

								responseList.add(getallServiceByCommunityIdResponse);
							}

							return responseList;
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


	@Override
	public List<GetSurveyByIdResponse> getSurveyById(GetSurveyByIdRequest getSurveyByIdRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside getSurveyById method");

		try {

			List<MasterSurvey> masterSurveyList = masterSurveyRepository
					.findByCommunityIdAndSurveyIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							getSurveyByIdRequest.getCommunityId(), getSurveyByIdRequest.getSurveyId());

			if (Objects.nonNull(masterSurveyList) && masterSurveyList.size() > 0) {

				return getSurveyByIdResponse(
						masterSurveyList.stream().map(MasterSurvey::getMasterSurveyDTO).collect(Collectors.toList()));
			}
			throw new NotFoundException(ErrorMessages.SURVEY_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetSurveyByIdResponse> getSurveyByIdResponse(List<MasterSurveyDTO> masterSurveyDTOList) {

		List<GetSurveyByIdResponse> getSurveyByIdResponseList = new LinkedList<GetSurveyByIdResponse>();

		for (MasterSurveyDTO masterSurveyDTO : masterSurveyDTOList) {

			GetSurveyByIdResponse getServiceByIdResponse = new GetSurveyByIdResponse(masterSurveyDTO.getSurveyId(),
					masterSurveyDTO.getCommunityId(), masterSurveyDTO.getLanguageId(), masterSurveyDTO.getName(),
					masterSurveyDTO.getStatus(), masterSurveyDTO.getChannelType(), masterSurveyDTO.getLocation(),
					masterSurveyDTO.getDescription(), masterSurveyDTO.getIconUrl(), masterSurveyDTO.getSequenceId(),masterSurveyDTO.getIsSectionEnabled(),
					masterSurveyDTO.getSurveyScoreFlag(),
					masterSurveyDTO.getIsAIspecific() != null ? masterSurveyDTO.getIsAIspecific() : false ,
							masterSurveyDTO.getSpecialSurvey(),
							masterSurveyDTO.getRegistrationInfoFilter(),
							masterSurveyDTO.getUserRegistrationFilterData(),
							masterSurveyDTO.getMasterCategory(),masterSurveyDTO.getCategoryName(),
							masterSurveyDTO.getEnableSRVerification(),
							masterSurveyDTO.getCategoryNameList() ,  masterSurveyDTO.getIsVisibleforApp());

			getSurveyByIdResponseList.add(getServiceByIdResponse);
		}

		return getSurveyByIdResponseList;
	}

	@Override
	public List<GetSectionBySurveyIdResponse> getSectionBySurveyId(
			GetSectionBySurveyIdRequest getSectionBySurveyIdRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside getSectionBySurveyId method");

		try {
			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			String jsonString = objectMapper.writeValueAsString(getSectionBySurveyIdRequest);

			CacheDTO cacheValidate = communityServiceImpl.cacheValidate(getSectionBySurveyIdRequest.getCommunityId());
			String redisKey = RedisKeyUtils.createRedisKey(RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY,getSectionBySurveyIdRequest).concat(serverName);
			List<GetSectionBySurveyIdResponse> dataFromRedisList = redisKeyUtils.getListOfDataFromRedis(cacheValidate.isFromCache(), cacheValidate.getCacheProvider(), redisKey, GetSectionBySurveyIdResponse.class);
			if (!CollectionUtils.isEmpty(dataFromRedisList)){
				logger.info("SurveyServiceImpl - Get data from redis for getSectionBySurveyId()");
				return dataFromRedisList;
			}
			List<GetSectionBySurveyIdResponse> dataFromMongoDBCache = mongoDBUtils.getListOfDataFromMongoDBCache(jsonString, MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID, cacheValidate.getCacheProvider(), cacheValidate.isFromCache(), GetSectionBySurveyIdResponse.class);
			if (!CollectionUtils.isEmpty(dataFromMongoDBCache)){
				logger.info("SurveyServiceImpl - Get data from mongoDB for getSectionBySurveyId()");
				return dataFromMongoDBCache;
			}

			List<SurveySection> surveySectionList = new ArrayList<SurveySection>();
			if (getSectionBySurveyIdRequest.getType() != null
					&& "dashboard".equalsIgnoreCase(getSectionBySurveyIdRequest.getType())) {
				logger.info("SurveyServiceImpl - Get data DB redis for getSectionBySurveyId()");
				surveySectionList = surveySectionRepository
						.findByCommunityIdAndSurveyIdAndLanguageIdOrderBySequenceIdAsc(
								getSectionBySurveyIdRequest.getCommunityId(), getSectionBySurveyIdRequest.getSurveyId(),
								getSectionBySurveyIdRequest.getLanguageId());
			} else {
				surveySectionList = surveySectionRepository
						.findByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
								getSectionBySurveyIdRequest.getCommunityId(), getSectionBySurveyIdRequest.getSurveyId(),
								getSectionBySurveyIdRequest.getLanguageId());
			}

			if (Objects.nonNull(surveySectionList) && surveySectionList.size() > 0) {
				List<GetSectionBySurveyIdResponse> responseList = getSectionBySurveyIdResponse(surveySectionList.stream().map(SurveySection::getSurveySectionDTO)
						.collect(Collectors.toList()));
				redisKeyUtils.saveDataInRedis(cacheValidate.isFromCache(),cacheValidate.getCacheProvider(),redisKey, responseList);
				mongoDBUtils.save(jsonString,MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID, cacheValidate.getCacheProvider(), cacheValidate.isFromCache(),responseList);
				return responseList;
			}
			throw new NotFoundException(ErrorMessages.SURVEY_SECTION_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetSectionBySurveyIdResponse> getSectionBySurveyIdResponse(
			List<SurveySectionDTO> surveySectionDTOList) {

		List<GetSectionBySurveyIdResponse> getSectionBySurveyIdResponseList = new LinkedList<GetSectionBySurveyIdResponse>();

		for (SurveySectionDTO surveySectionDTO : surveySectionDTOList) {
			GetSectionBySurveyIdResponse getSectionBySurveyIdResponse = new GetSectionBySurveyIdResponse(
					surveySectionDTO.getSectionId(), surveySectionDTO.getCommunityId(), surveySectionDTO.getSurveyId(),
					surveySectionDTO.getName(), surveySectionDTO.getDescription(), surveySectionDTO.getIsActive(),surveySectionDTO.getSectionScoreFlag());
			getSectionBySurveyIdResponseList.add(getSectionBySurveyIdResponse);
		}

		return getSectionBySurveyIdResponseList;
	}

	@Override
	public List<GetSectionByIdResponse> getSectionById(GetSectionByIdRequest getSectionByIdRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside getSectionById method");

		try {

			List<SurveySection> surveySectionList = surveySectionRepository
					.findByCommunityIdAndSurveyIdAndSectionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							getSectionByIdRequest.getCommunityId(), getSectionByIdRequest.getSurveyId(),
							getSectionByIdRequest.getSectionId());

			if (Objects.nonNull(surveySectionList) && surveySectionList.size() > 0) {

				return getSectionByIdResponse(surveySectionList.stream().map(SurveySection::getSurveySectionDTO)
						.collect(Collectors.toList()));
			}

			throw new NotFoundException(ErrorMessages.SURVEY_SECTION_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetSectionByIdResponse> getSectionByIdResponse(List<SurveySectionDTO> surveySectionDTOList) {

		List<GetSectionByIdResponse> getSectionByIdResponseList = new LinkedList<GetSectionByIdResponse>();

		for (SurveySectionDTO surveySectionDTO : surveySectionDTOList) {
			GetSectionByIdResponse getSectionByIdResponse = new GetSectionByIdResponse(surveySectionDTO.getSectionId(),
					surveySectionDTO.getCommunityId(), surveySectionDTO.getLanguageId(), surveySectionDTO.getSurveyId(),
					surveySectionDTO.getName(), surveySectionDTO.getDescription(),surveySectionDTO.getSectionScoreFlag());
			getSectionByIdResponseList.add(getSectionByIdResponse);
		}

		return getSectionByIdResponseList;
	}

	@Override
	public List<GetSurveySectionQuestionsBySectionIdResponse> getSurveySectionQuestionsBySectionId(
			GetSurveySectionQuestionsBySectionIdRequest getSurveySectionQuestionsBySectionIdRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside getSurveySectionQuestionsBySectionId method");

		try {
			String jsonString = redisKeyUtils.objectToString(getSurveySectionQuestionsBySectionIdRequest).concat(serverName);
			String redisKey = RedisKeyUtils.createRedisKey(RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,getSurveySectionQuestionsBySectionIdRequest).concat(serverName);
			CacheDTO cacheValidate = communityServiceImpl.cacheValidate(getSurveySectionQuestionsBySectionIdRequest.getCommunityId());
			List<GetSurveySectionQuestionsBySectionIdResponse> dataFromRedisList = redisKeyUtils.getListOfDataFromRedis(cacheValidate.isFromCache(), cacheValidate.getCacheProvider(), redisKey, GetSurveySectionQuestionsBySectionIdResponse.class);
			if (!CollectionUtils.isEmpty(dataFromRedisList)){
				logger.info("CommunityServiceImpl - Get data from redis for getDashboardConfigurationByCommunityId()");
				return dataFromRedisList;
			}
			List<GetSurveySectionQuestionsBySectionIdResponse> fromCache = mongoDBUtils.getListOfDataFromMongoDBCache(jsonString, MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID, cacheValidate.getCacheProvider(), cacheValidate.isFromCache(), GetSurveySectionQuestionsBySectionIdResponse.class);
			if (!CollectionUtils.isEmpty(fromCache)){
				return fromCache;
			}
			List<SurveySectionQuestions> surveySectionQuestionsList = surveySectionQuestionsRepository
					.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							getSurveySectionQuestionsBySectionIdRequest.getCommunityId(),
							getSurveySectionQuestionsBySectionIdRequest.getSurveyId(),
							getSurveySectionQuestionsBySectionIdRequest.getSectionId(),
							getSurveySectionQuestionsBySectionIdRequest.getLanguageId());

			if (Objects.nonNull(surveySectionQuestionsList) && surveySectionQuestionsList.size() > 0) {
				List<GetSurveySectionQuestionsBySectionIdResponse> surveyQuestionnaire = getSurveyQuestionnaire(surveySectionQuestionsList.stream().map(SurveySectionQuestions::getSurveySectionQuestionsDTO).collect(Collectors.toList()),null);
				redisKeyUtils.saveDataInRedis(cacheValidate.isFromCache(),cacheValidate.getCacheProvider(),redisKey, surveyQuestionnaire);
				mongoDBUtils.save(jsonString,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID, cacheValidate.getCacheProvider(), cacheValidate.isFromCache(),surveyQuestionnaire);
				return surveyQuestionnaire;
			}
			throw new NotFoundException(ErrorMessages.SURVEY_SECTION_QUESTION_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetSurveySectionQuestionsBySectionIdResponse> getSurveyQuestionnaire(
			List<SurveySectionQuestionsDTO> surveySectionQuestionsDTOList,String type) {

		List<GetSurveySectionQuestionsBySectionIdResponse> getSurveySectionQuestionsBySectionIdResponseList = new LinkedList<GetSurveySectionQuestionsBySectionIdResponse>();

		for (SurveySectionQuestionsDTO surveySectionQuestionsDTO : surveySectionQuestionsDTOList) {

			List<SurveyQuestionnaireResponse> surveyQuestionnaireResponseList = new LinkedList<SurveyQuestionnaireResponse>();

			List<SurveyDependentQuestions> surveyDependentQuestions = getDependentQuestionsBySurveySectionQuestionId(
					surveySectionQuestionsDTO);

			List<DependentQuestionsResponse> surveyDependentQuestionsResponse = new LinkedList<DependentQuestionsResponse>();

			for (SurveyDependentQuestions dependentQuestion : surveyDependentQuestions) {
				
				// Filter dependent optionMap based on hiddenOptions
				Map<String, String> depOptionMap = dependentQuestion.getOptionMap();
				Map<String, Boolean> depHiddenOptions = dependentQuestion.getHiddenOptions();

				if (depHiddenOptions != null && !depHiddenOptions.isEmpty()) {
					depOptionMap = depOptionMap.entrySet().stream()
//				        .filter(entry -> !Boolean.TRUE.equals(depHiddenOptions.get(entry.getKey())))
							 .filter(entry -> {
						            String optionNumber = entry.getKey().replace("option_", "");
						            return !Boolean.TRUE.equals(depHiddenOptions.get(optionNumber));
						        })
				        .collect(Collectors.toMap(
				            Map.Entry::getKey,
				            Map.Entry::getValue,
				            (e1, e2) -> e1,
				            LinkedHashMap::new
				        ));
				}


				if (dependentQuestion.getDependentSubQuestionId() == null
						|| (dependentQuestion.getDependentSubQuestionId() != null
								&& dependentQuestion.getDependentSubQuestionId().intValue() == 0)) {
					DependentQuestionsResponse dependentQuestionsResponse = new DependentQuestionsResponse(
							dependentQuestion.getId(), dependentQuestion.getQuestionId(),
							surveySectionQuestionsDTO.getLanguageId(),
							dependentQuestion.getSubQuestionId() != null ? dependentQuestion.getSubQuestionId() : 0l,
							dependentQuestion.getDependentSubQuestionId() != null
									? dependentQuestion.getDependentSubQuestionId()
									: 0l,
							dependentQuestion.getTitle(), dependentQuestion.getSelectedOption(),
							dependentQuestion.getQuestion(), dependentQuestion.getType(),
							depOptionMap,
							//dependentQuestion.getOptionMap(), 
							depHiddenOptions,
							//dependentQuestion.getHiddenOptions(),
							dependentQuestion.getOptionWeightageMap(),
							dependentQuestion.getIsMandatory(),
							surveyDependentQuestionsResponse, dependentQuestion.getSequenceId(),
							dependentQuestion.getIsActive(),
							dependentQuestion.getQuestionIndicator()!=null?dependentQuestion.getQuestionIndicator():null,
									dependentQuestion.getCommonIdentifier() != null ? dependentQuestion.getCommonIdentifier():null,dependentQuestion.getImageTags()!=null?dependentQuestion.getImageTags():null,dependentQuestion.getTerminateQues()!=null?dependentQuestion.getTerminateQues():null,
											dependentQuestion.getTerminateQuesFlag()!=null?dependentQuestion.getTerminateQuesFlag():false,
													dependentQuestion.getDependentQuesMap()!=null?dependentQuestion.getDependentQuesMap():null,
															dependentQuestion.getMultipleSectionDependentKeys(),dependentQuestion.getSubQuestionId()+"_"+"Dependent",null,null,null , dependentQuestion.getIsVisibleforApp());
/*
					if (surveyDependentQuestionsRepository.existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
							surveySectionQuestionsDTO.getSurveySectionQuestionId(), surveySectionQuestionsDTO.getLanguageId(),
							dependentQuestionsResponse.getSubQuestionId())) {*/
					dependentQuestionsResponse = getChildSubQuestions(surveySectionQuestionsDTO,
							dependentQuestionsResponse,type);
					//}

					surveyDependentQuestionsResponse.add(dependentQuestionsResponse);

				}
			}

			// Filter dependent optionMap based on hiddenOptions
			Map<String, String> optionMap = surveySectionQuestionsDTO.getOptionMap();
			Map<String, Boolean> hiddenOptions = surveySectionQuestionsDTO.getHiddenOptions();

			if (hiddenOptions != null && !hiddenOptions.isEmpty()) {
				optionMap = optionMap.entrySet().stream()
//			        .filter(entry -> !Boolean.TRUE.equals(hiddenOptions.get(entry.getKey())))
						 .filter(entry -> {
					            String optionNumber = entry.getKey().replace("option_", "");
					            return !Boolean.TRUE.equals(hiddenOptions.get(optionNumber));
					        })
			        .collect(Collectors.toMap(
			            Map.Entry::getKey,
			            Map.Entry::getValue,
			            (e1, e2) -> e1,
			            LinkedHashMap::new
			        ));
			}

			
			SurveyQuestionnaireResponse surveyQuestionnaireResponse = new SurveyQuestionnaireResponse(
					surveySectionQuestionsDTO.getSurveySectionQuestionId(), surveySectionQuestionsDTO.getTitle(),
					surveySectionQuestionsDTO.getDescription(), surveySectionQuestionsDTO.getQuestion(),
					surveySectionQuestionsDTO.getType(),
					optionMap,
					//surveySectionQuestionsDTO.getOptionMap(), 
					//surveySectionQuestionsDTO.getHiddenOptions(),
					hiddenOptions,
					surveySectionQuestionsDTO.getOptionWeightageMap(),
					surveySectionQuestionsDTO.getIsMandatory(), surveySectionQuestionsDTO.getIsActive(),
					surveySectionQuestionsDTO.getSequenceId(), surveyDependentQuestionsResponse,
					surveySectionQuestionsDTO.getQuestionIndicator()!=null?surveySectionQuestionsDTO.getQuestionIndicator():null,
							surveySectionQuestionsDTO.getCommonIdentifier() != null ? surveySectionQuestionsDTO.getCommonIdentifier() : null,surveySectionQuestionsDTO.getImageTags(),surveySectionQuestionsDTO.getTerminateQues()!=null?surveySectionQuestionsDTO.getTerminateQues():null,
									surveySectionQuestionsDTO.getTerminateQuesFlag()!=null?surveySectionQuestionsDTO.getTerminateQuesFlag():false,
            surveySectionQuestionsDTO.getDependentQuesMap()!=null?surveySectionQuestionsDTO.getDependentQuesMap():null,
            		surveySectionQuestionsDTO.getMultipleSectionDependentKeys(), surveySectionQuestionsDTO.getSurveySectionQuestionId()+"_"+"Parent" , surveySectionQuestionsDTO.getIsVisibleforApp()
					);
			surveyQuestionnaireResponseList.add(surveyQuestionnaireResponse);

			GetSurveySectionQuestionsBySectionIdResponse getSurveySectionQuestionsBySectionIdResponse = new GetSurveySectionQuestionsBySectionIdResponse(
					surveySectionQuestionsDTO.getCommunityId(), surveySectionQuestionsDTO.getSurveyId(),
					surveySectionQuestionsDTO.getLanguageId(), surveySectionQuestionsDTO.getSectionId(),surveySectionQuestionsDTO.getTitle(),
					surveyQuestionnaireResponseList);

			getSurveySectionQuestionsBySectionIdResponseList.add(getSurveySectionQuestionsBySectionIdResponse);

		}
		return getSurveySectionQuestionsBySectionIdResponseList;
	}

	private DependentQuestionsResponse getChildSubQuestions(SurveySectionQuestionsDTO surveySectionQuestionsDTO,
			DependentQuestionsResponse dependentQuestionsResponse,String type) {
		List<DependentQuestionsResponse> childResponseList = new ArrayList<DependentQuestionsResponse>();

		if (surveyDependentQuestionsRepository.existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
				surveySectionQuestionsDTO.getSurveySectionQuestionId(), surveySectionQuestionsDTO.getLanguageId(),
				dependentQuestionsResponse.getSubQuestionId())) {

//			List<SurveyDependentQuestions> childQuestionList = surveyDependentQuestionsRepository
//					.findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrue(
//							surveySectionQuestionsDTO.getSurveySectionQuestionId(),
//							surveySectionQuestionsDTO.getLanguageId(), dependentQuestionsResponse.getSubQuestionId());
			List<SurveyDependentQuestions> childQuestionList = new LinkedList<>();
			if(type== null)
			{
			childQuestionList = surveyDependentQuestionsRepository
					.findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							surveySectionQuestionsDTO.getSurveySectionQuestionId(),
							surveySectionQuestionsDTO.getLanguageId(), dependentQuestionsResponse.getSubQuestionId());
			}
			else
			{
				childQuestionList = surveyDependentQuestionsRepository
						.findByQuestionIdAndLanguageIdAndDependentSubQuestionIdOrderBySequenceIdAsc(
								surveySectionQuestionsDTO.getSurveySectionQuestionId(),
								surveySectionQuestionsDTO.getLanguageId(), dependentQuestionsResponse.getSubQuestionId());
			}
			
			for (SurveyDependentQuestions childQuestion : childQuestionList) {
				
				// Filter dependent optionMap based on hiddenOptions
				Map<String, String> optionMap = childQuestion.getOptionMap();
				Map<String, Boolean> hiddenOptions = childQuestion.getHiddenOptions();

				if (hiddenOptions != null && !hiddenOptions.isEmpty()) {
					optionMap = optionMap.entrySet().stream()
//				        .filter(entry -> !Boolean.TRUE.equals(hiddenOptions.get(entry.getKey())))
							 .filter(entry -> {
						            String optionNumber = entry.getKey().replace("option_", "");
						            return !Boolean.TRUE.equals(hiddenOptions.get(optionNumber));
						        })
				        .collect(Collectors.toMap(
				            Map.Entry::getKey,
				            Map.Entry::getValue,
				            (e1, e2) -> e1,
				            LinkedHashMap::new
				        ));
				}
				
				DependentQuestionsResponse questionsResponse = new DependentQuestionsResponse(childQuestion.getId(),
						childQuestion.getQuestionId(), surveySectionQuestionsDTO.getLanguageId(),
						childQuestion.getSubQuestionId() != null ? childQuestion.getSubQuestionId() : 0l,
						childQuestion.getDependentSubQuestionId() != null ? childQuestion.getDependentSubQuestionId()
								: 0l,
						childQuestion.getTitle(), childQuestion.getSelectedOption(), childQuestion.getQuestion(),
						childQuestion.getType(), 
						optionMap,
						
						//childQuestion.getOptionMap(),
						//childQuestion.getHiddenOptions(),
						hiddenOptions,
						childQuestion.getOptionWeightageMap(),
						childQuestion.getIsMandatory(), null,
						childQuestion.getSequenceId(), childQuestion.getIsActive(),
						childQuestion.getQuestionIndicator()!=null?childQuestion.getQuestionIndicator():null,
								childQuestion.getCommonIdentifier() != null ? childQuestion.getCommonIdentifier() : null,childQuestion.getImageTags()!=null?childQuestion.getImageTags():null,childQuestion.getTerminateQues()!=null?childQuestion.getTerminateQues():null,
										childQuestion.getTerminateQuesFlag()!=null?childQuestion.getTerminateQuesFlag():false,
												childQuestion.getDependentQuesMap()!=null?childQuestion.getDependentQuesMap():null,
														childQuestion.getMultipleSectionDependentKeys(),childQuestion.getSubQuestionId()+"_"+"Dependent",null,null,null, childQuestion.getIsVisibleforApp());
/*
				if (surveyDependentQuestionsRepository.existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
						surveySectionQuestionsDTO.getSurveySectionQuestionId(),
						surveySectionQuestionsDTO.getLanguageId(), childQuestion.getSubQuestionId())) {
					*/questionsResponse = getChildSubQuestions(surveySectionQuestionsDTO, questionsResponse,type);
				//}

				childResponseList.add(questionsResponse);
			}
		}
		dependentQuestionsResponse.setDependentQuestionsList(childResponseList);

		return dependentQuestionsResponse;
	}

	private List<SurveyDependentQuestions> getDependentQuestionsBySurveySectionQuestionId(
			SurveySectionQuestionsDTO surveySectionQuestionsDTO) {

		List<SurveyDependentQuestions> surveyDependentQuestions = new LinkedList<SurveyDependentQuestions>();
		surveyDependentQuestions = surveyDependentQuestionsRepository
				.findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
						surveySectionQuestionsDTO.getSurveySectionQuestionId(),
						surveySectionQuestionsDTO.getLanguageId());

		if (Objects.nonNull(surveyDependentQuestions) && surveyDependentQuestions.size() > 0) {

			return surveyDependentQuestions;
		}

		return surveyDependentQuestions;
	}

	@Override
	public List<GetSurveySectionQuestionsByIdResponse> getSurveySectionQuestionsById(
			GetSurveySectionQuestionsByIdRequest getSurveySectionQuestionsByIdRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside getSurveySectionQuestionsById method");

		try {

			List<SurveySectionQuestions> surveySectionQuestionsList = surveySectionQuestionsRepository
					.findBySurveyIdAndSectionIdAndSurveySectionQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							getSurveySectionQuestionsByIdRequest.getSurveyId(),
							getSurveySectionQuestionsByIdRequest.getSectionId(),
							getSurveySectionQuestionsByIdRequest.getQuestionId());

			if (Objects.nonNull(surveySectionQuestionsList) && surveySectionQuestionsList.size() > 0) {

				return getSurveySectionQuestionsByIdResponse(surveySectionQuestionsList.stream()
						.map(SurveySectionQuestions::getSurveySectionQuestionsDTO).collect(Collectors.toList()),null);
			}
			throw new NotFoundException(ErrorMessages.SURVEY_SECTION_QUESTION_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetSurveySectionQuestionsByIdResponse> getSurveySectionQuestionsByIdResponse(
			List<SurveySectionQuestionsDTO> surveySectionQuestionsDTOList,String type) {

		List<GetSurveySectionQuestionsByIdResponse> getSurveySectionQuestionsByIdResponseList = new LinkedList<GetSurveySectionQuestionsByIdResponse>();

		for (SurveySectionQuestionsDTO surveySectionQuestionsDTO : surveySectionQuestionsDTOList) {

			List<SurveyDependentQuestions> surveyDependentQuestions = getDependentQuestionsBySurveySectionQuestionId(
					surveySectionQuestionsDTO);

			List<DependentQuestionsResponse> surveyDependentQuestionsResponse = new LinkedList<DependentQuestionsResponse>();

			for (SurveyDependentQuestions dependentQuestion : surveyDependentQuestions) {

				if (dependentQuestion.getDependentSubQuestionId() == null
						|| (dependentQuestion.getDependentSubQuestionId() != null
								&& dependentQuestion.getDependentSubQuestionId().intValue() == 0)) {
					DependentQuestionsResponse dependentQuestionsResponse = new DependentQuestionsResponse(
							dependentQuestion.getId(), dependentQuestion.getQuestionId(),
							surveySectionQuestionsDTO.getLanguageId(), dependentQuestion.getSubQuestionId(),
							dependentQuestion.getDependentSubQuestionId(), dependentQuestion.getTitle(),
							dependentQuestion.getSelectedOption(), dependentQuestion.getQuestion(),
							dependentQuestion.getType(), dependentQuestion.getOptionMap(), dependentQuestion.getHiddenOptions(),
							dependentQuestion.getOptionWeightageMap(),
							dependentQuestion.getIsMandatory(), surveyDependentQuestionsResponse,
							dependentQuestion.getSequenceId(), dependentQuestion.getIsActive(),
							dependentQuestion.getQuestionIndicator()!=null?dependentQuestion.getQuestionIndicator():null,
									dependentQuestion.getCommonIdentifier() != null ? dependentQuestion.getCommonIdentifier() : null,dependentQuestion.getImageTags()!=null?dependentQuestion.getImageTags():null,dependentQuestion.getTerminateQues()!=null?dependentQuestion.getTerminateQues():null,dependentQuestion.getTerminateQuesFlag()!=null?dependentQuestion.getTerminateQuesFlag():false,
											dependentQuestion.getDependentQuesMap()!=null?dependentQuestion.getDependentQuesMap():null,
													dependentQuestion.getMultipleSectionDependentKeys(),
													dependentQuestion.getSubQuestionId()+"_"+"Dependent",null,null,null , dependentQuestion.getIsVisibleforApp());
					/*if (surveyDependentQuestionsRepository.existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
							surveySectionQuestionsDTO.getSurveySectionQuestionId(), surveySectionQuestionsDTO.getLanguageId(),
							dependentQuestionsResponse.getSubQuestionId())) {
					*/dependentQuestionsResponse = getChildSubQuestions(surveySectionQuestionsDTO,
							dependentQuestionsResponse,type);
					//}
					surveyDependentQuestionsResponse.add(dependentQuestionsResponse);

				}
			}

			GetSurveySectionQuestionsByIdResponse getSurveySectionQuestionsByIdResponse = new GetSurveySectionQuestionsByIdResponse(
					surveySectionQuestionsDTO.getSurveySectionQuestionId(), surveySectionQuestionsDTO.getLanguageId(),
					surveySectionQuestionsDTO.getTitle(), surveySectionQuestionsDTO.getDescription(),
					surveySectionQuestionsDTO.getQuestion(), surveySectionQuestionsDTO.getType(),
					surveySectionQuestionsDTO.getOptionMap(),surveySectionQuestionsDTO.getHiddenOptions(), surveySectionQuestionsDTO.getOptionWeightageMap(),
					surveySectionQuestionsDTO.getIsMandatory(),
					surveySectionQuestionsDTO.getSequenceId(), surveyDependentQuestionsResponse,surveySectionQuestionsDTO.getImageTags() ,surveySectionQuestionsDTO.getIsVisibleforApp() );
getSurveySectionQuestionsByIdResponseList.add(getSurveySectionQuestionsByIdResponse);
		}

		return getSurveySectionQuestionsByIdResponseList;
	}

	@Override
	public String deleteSurvey(DeleteSurveyRequest deleteSurveyRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside deleteSurvey method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields
			if (Objects.nonNull(deleteSurveyRequest.getLanguageId())) {

				if (masterSurveyRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
						deleteSurveyRequest.getCommunityId(), deleteSurveyRequest.getSurveyId(),
						deleteSurveyRequest.getLanguageId())) {

					MasterSurvey masterSurvey = masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(
							deleteSurveyRequest.getCommunityId(), deleteSurveyRequest.getSurveyId(),
							deleteSurveyRequest.getLanguageId());
					masterSurvey.setIsActive(deleteSurveyRequest.getIsActive());
					masterSurveyRepository.save(masterSurvey);
					// Delete data from redis
	                redisKeyUtils.deleteDataFromCache(deleteSurveyRequest.getCommunityId(),RedisKeyUtils.MASTER_SURVEY_KEY, RedisKeyUtils.MASTER_SURVEY_KEY);


					deleteSectionBySurveyIdAndLanguageId(masterSurvey.getSurveyId(), masterSurvey.getLanguageId(),
							deleteSurveyRequest.getIsActive());

					uniqueLanguageIds.add(deleteSurveyRequest.getLanguageId());
					
					boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
							deleteSurveyRequest.getCommunityId(),deleteSurveyRequest.getSurveyId(),deleteSurveyRequest.getLanguageId());
					
					if(checkSurveyIndicatorData)
						deleteSurveyData(deleteSurveyRequest.getCommunityId(),deleteSurveyRequest.getSurveyId(),
								deleteSurveyRequest.getLanguageId(),deleteSurveyRequest.getIsActive());
					
					
				} else
					throw new NotFoundException(ErrorMessages.SURVEY_NOT_FOUND);

			} else {

				if (masterSurveyRepository.existsByCommunityIdAndSurveyId(deleteSurveyRequest.getCommunityId(),
						deleteSurveyRequest.getSurveyId())) {

					List<MasterSurvey> masterSurveyList = masterSurveyRepository.findByCommunityIdAndSurveyId(
							deleteSurveyRequest.getCommunityId(), deleteSurveyRequest.getSurveyId());

					for (MasterSurvey masterSurvey : masterSurveyList) {
						masterSurvey.setIsActive(deleteSurveyRequest.getIsActive());
						masterSurveyRepository.save(masterSurvey);
						// Delete data from redis
		                redisKeyUtils.deleteDataFromCache(deleteSurveyRequest.getCommunityId(),RedisKeyUtils.MASTER_SURVEY_KEY, RedisKeyUtils.MASTER_SURVEY_KEY);
						deleteSectionsBySurveyId(masterSurvey.getSurveyId(), deleteSurveyRequest.getIsActive());

						if (!uniqueLanguageIds.contains(masterSurvey.getLanguageId()))
							uniqueLanguageIds.add(masterSurvey.getLanguageId());
						
						boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyId(
								deleteSurveyRequest.getCommunityId(),deleteSurveyRequest.getSurveyId());
						
						if(checkSurveyIndicatorData)
							deleteSurveyData(deleteSurveyRequest.getCommunityId(),deleteSurveyRequest.getSurveyId(),
									deleteSurveyRequest.getLanguageId(),deleteSurveyRequest.getIsActive());
					}

				} else
					throw new NotFoundException(ErrorMessages.SURVEY_NOT_FOUND);
			}
            redisKeyUtils.deleteDataFromCache(deleteSurveyRequest.getCommunityId(),RedisKeyUtils.MASTER_SURVEY_KEY, RedisKeyUtils.MASTER_SURVEY_KEY);

			return AppMessages.MSG_SURVEY_DELETED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void deleteSectionBySurveyIdAndLanguageId(Long surveyId, Long languageId, Boolean isActive) {

		if (surveySectionRepository.existsBySurveyIdAndLanguageId(surveyId, languageId)) {

			List<SurveySection> surveySectionList = surveySectionRepository.findBySurveyIdAndLanguageId(surveyId,
					languageId);

			List<Long> sectionUniqueLanguageIds = new ArrayList<>();
			sectionUniqueLanguageIds.add(languageId);

			for (SurveySection surveySection : surveySectionList) {
				surveySection.setIsActive(isActive);
				// Delete data from Cache
				redisKeyUtils.deleteDataFromCache(surveySection.getCommunityId(),RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY,MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID);
				surveySectionRepository.save(surveySection);
				deleteSectionQuestionsBySectionIdAndLanguageId(surveySection.getSectionId(),
						surveySection.getLanguageId(), isActive);
			}
		}
	}

	private void deleteSectionsBySurveyId(Long surveyId, Boolean isActive) {

		if (surveySectionRepository.existsBySurveyId(surveyId)) {

			List<SurveySection> surveySectionList = surveySectionRepository.findBySurveyId(surveyId);
			List<Long> sectionUniqueLanguageIds = new ArrayList<>();

			for (SurveySection surveySection : surveySectionList) {
				surveySection.setIsActive(isActive);
				// Delete data from Cache
				redisKeyUtils.deleteDataFromCache(surveySection.getCommunityId(),RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY,MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID);
				surveySectionRepository.save(surveySection);
				deleteSectionQuestionsBySectionId(surveySection.getSectionId(), isActive);

				if (!sectionUniqueLanguageIds.contains(surveySection.getLanguageId()))
					sectionUniqueLanguageIds.add(surveySection.getLanguageId());
			}
		}
	}

	private void deleteSectionQuestionsBySectionId(Long sectionId, Boolean isActive) {

		if (surveySectionQuestionsRepository.existsBySectionId(sectionId)) {

			List<SurveySectionQuestions> surveySectionQuestionList = surveySectionQuestionsRepository
					.findBySectionId(sectionId);

			for (SurveySectionQuestions surveySectionQuestions : surveySectionQuestionList) {
				surveySectionQuestions.setIsActive(isActive);

				// Remove Data From Cache
				redisKeyUtils.deleteDataFromCache(surveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

				surveySectionQuestionsRepository.save(surveySectionQuestions);
				
				boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
						surveySectionQuestions.getCommunityId(),surveySectionQuestions.getSurveyId(),surveySectionQuestions.getLanguageId());
				
				if(checkSurveyIndicatorData)
					deleteSurveyIndicatorQuestionData(surveySectionQuestions);
				
				
				deleteDependentQuestionsByQuestionId(surveySectionQuestions.getSurveySectionQuestionId(),surveySectionQuestions.getSurveyId(), isActive, surveySectionQuestions.getCommunityId());
			}
		}
	}

	private void deleteDependentQuestionsByQuestionId(Long surveySectionQuestionId,Long surveyId, Boolean isActive, String communityId) {

		if (surveyDependentQuestionsRepository.existsByQuestionId(surveySectionQuestionId)) {

			List<SurveyDependentQuestions> surveyDependentQuestionList = surveyDependentQuestionsRepository
					.findByQuestionId(surveySectionQuestionId);

			for (SurveyDependentQuestions surveyDependentQuestions : surveyDependentQuestionList) {
				surveyDependentQuestions.setIsActive(isActive);

				// Remove Data From Cache
				redisKeyUtils.deleteDataFromCache(communityId,RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

				surveyDependentQuestionsRepository.save(surveyDependentQuestions);
				
				boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
						communityId,surveyId,surveyDependentQuestions.getLanguageId());
				
				if(checkSurveyIndicatorData)
					deleteSurveyIndicatorDependentQuestionData(communityId,surveyId,
							surveyDependentQuestions.getLanguageId(),surveyDependentQuestions.getId(),surveyDependentQuestions.getIsActive());
			}
		}
	}

	private void deleteSectionQuestionsBySectionIdAndLanguageId(Long sectionId, Long languageId, Boolean isActive) {

		if (surveySectionQuestionsRepository.existsBySectionIdAndLanguageId(sectionId, languageId)) {

			List<SurveySectionQuestions> surveySectionQuestionList = surveySectionQuestionsRepository
					.findBySectionIdAndLanguageId(sectionId, languageId);
			List<Long> sectionQuestionUniqueLanguageIds = new ArrayList<>();
			sectionQuestionUniqueLanguageIds.add(languageId);

			for (SurveySectionQuestions surveySectionQuestions : surveySectionQuestionList) {
				surveySectionQuestions.setIsActive(isActive);

				// Remove Data From Cache
				redisKeyUtils.deleteDataFromCache(surveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

				surveySectionQuestionsRepository.save(surveySectionQuestions);
				
				boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
						surveySectionQuestions.getCommunityId(),surveySectionQuestions.getSurveyId(),languageId);
				
				if(checkSurveyIndicatorData)
					deleteSurveyIndicatorQuestionData(surveySectionQuestions);
				
				
				deleteDependentQuestionsByQuestionIdAndLanguageId(surveySectionQuestions.getSurveySectionQuestionId(),
						surveySectionQuestions.getLanguageId(), isActive,surveySectionQuestions.getSurveyId());
			}
		}
	}

	private void deleteDependentQuestionsByQuestionIdAndLanguageId(Long questionId, Long languageId, Boolean isActive,Long surveyId) {

		if (surveyDependentQuestionsRepository.existsByQuestionIdAndLanguageId(questionId, languageId)) {

			List<SurveyDependentQuestions> surveyDependentQuestionList = surveyDependentQuestionsRepository
					.findByQuestionIdAndLanguageId(questionId, languageId);

			List<Long> dependentQuestionUniqueLanguageIds = new ArrayList<>();
			dependentQuestionUniqueLanguageIds.add(languageId);

			for (SurveyDependentQuestions surveyDependentQuestions : surveyDependentQuestionList) {
				surveyDependentQuestions.setIsActive(isActive);

				// Remove Data From Cache
				redisKeyUtils.deleteDataFromCache(surveyDependentQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

				surveyDependentQuestionsRepository.save(surveyDependentQuestions);
				
				boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
						surveyDependentQuestions.getCommunityId(),surveyId,surveyDependentQuestions.getLanguageId());
				
				if(checkSurveyIndicatorData)
					deleteSurveyIndicatorDependentQuestionData(surveyDependentQuestions.getCommunityId(),surveyId,
							surveyDependentQuestions.getLanguageId(),surveyDependentQuestions.getId(),surveyDependentQuestions.getIsActive());
				
				
			}
		}
	}

	

	@Override
	public String deleteSurveySection(DeleteSurveySectionRequest deleteSurveySectionRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside deleteSurveySection method");

		try {
			List<Long> sectionUniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields
			if (Objects.nonNull(deleteSurveySectionRequest.getLanguageId())) {

				if (surveySectionRepository.existsBySurveyIdAndSectionIdAndLanguageId(
						deleteSurveySectionRequest.getSurveyId(), deleteSurveySectionRequest.getSectionId(),
						deleteSurveySectionRequest.getLanguageId())) {

					SurveySection surveySection = surveySectionRepository.findBySurveyIdAndSectionIdAndLanguageId(
							deleteSurveySectionRequest.getSurveyId(), deleteSurveySectionRequest.getSectionId(),
							deleteSurveySectionRequest.getLanguageId());
					surveySection.setIsActive(deleteSurveySectionRequest.getIsActive());
					// Delete data from Cache
					redisKeyUtils.deleteDataFromCache(surveySection.getCommunityId(),RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY,MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID);
					surveySectionRepository.save(surveySection);

					deleteSectionQuestionsBySectionIdAndLanguageId(surveySection.getSectionId(),
							surveySection.getLanguageId(), deleteSurveySectionRequest.getIsActive());

					sectionUniqueLanguageIds.add(deleteSurveySectionRequest.getLanguageId());

				} else
					throw new NotFoundException(ErrorMessages.SURVEY_SECTION_NOT_FOUND);
			} else {

				if (surveySectionRepository.existsBySurveyIdAndSectionId(deleteSurveySectionRequest.getSurveyId(),
						deleteSurveySectionRequest.getSectionId())) {

					List<SurveySection> surveySectionList = surveySectionRepository.findBySurveyIdAndSectionId(
							deleteSurveySectionRequest.getSurveyId(), deleteSurveySectionRequest.getSectionId());

					for (SurveySection surveySection : surveySectionList) {
						surveySection.setIsActive(deleteSurveySectionRequest.getIsActive());
						// Delete data from Cache
						redisKeyUtils.deleteDataFromCache(surveySection.getCommunityId(),RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY,MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID);
						surveySectionRepository.save(surveySection);
						deleteSectionQuestionsBySectionId(surveySection.getSectionId(),
								deleteSurveySectionRequest.getIsActive());

						if (!sectionUniqueLanguageIds.contains(surveySection.getLanguageId()))
							sectionUniqueLanguageIds.add(surveySection.getLanguageId());
					}

				} else
					throw new NotFoundException(ErrorMessages.SURVEY_SECTION_NOT_FOUND);
			}

			return AppMessages.MSG_SURVEY_SECTION_DELETED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String deleteSurveySectionQuestion(DeleteSurveySectionQuestionRequest deleteSurveySectionQuestionRequest,
			UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside deleteSurveySectionQuestion method");

		try {
			List<Long> sectionQuestionUniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields
			if (Objects.nonNull(deleteSurveySectionQuestionRequest.getLanguageId())) {

				if (surveySectionQuestionsRepository.existsBySectionIdAndSurveySectionQuestionIdAndLanguageId(
						deleteSurveySectionQuestionRequest.getSectionId(),
						deleteSurveySectionQuestionRequest.getQuestionId(),
						deleteSurveySectionQuestionRequest.getLanguageId())) {

					SurveySectionQuestions surveySectionQuestions = surveySectionQuestionsRepository
							.findBySectionIdAndSurveySectionQuestionIdAndLanguageId(
									deleteSurveySectionQuestionRequest.getSectionId(),
									deleteSurveySectionQuestionRequest.getQuestionId(),
									deleteSurveySectionQuestionRequest.getLanguageId());
					surveySectionQuestions.setIsActive(deleteSurveySectionQuestionRequest.getIsActive());

					// Remove Data From Cache
					redisKeyUtils.deleteDataFromCache(surveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

					surveySectionQuestionsRepository.save(surveySectionQuestions);
					
					boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
							surveySectionQuestions.getCommunityId(),surveySectionQuestions.getSurveyId(),deleteSurveySectionQuestionRequest.getLanguageId());
					
					if(checkSurveyIndicatorData)
						deleteSurveyIndicatorQuestionData(surveySectionQuestions);
					
					deleteDependentQuestionsByQuestionIdAndLanguageId(
							surveySectionQuestions.getSurveySectionQuestionId(), surveySectionQuestions.getLanguageId(),
							deleteSurveySectionQuestionRequest.getIsActive(),surveySectionQuestions.getSurveyId());

					sectionQuestionUniqueLanguageIds.add(deleteSurveySectionQuestionRequest.getLanguageId());
				} else
					throw new NotFoundException(ErrorMessages.SURVEY_SECTION_QUESTION_NOT_FOUND);
			} else {

				if (surveySectionQuestionsRepository.existsBySectionIdAndSurveySectionQuestionId(
						deleteSurveySectionQuestionRequest.getSectionId(),
						deleteSurveySectionQuestionRequest.getQuestionId())) {

					List<SurveySectionQuestions> surveySectionQuestionList = surveySectionQuestionsRepository
							.findBySectionIdAndSurveySectionQuestionId(
									deleteSurveySectionQuestionRequest.getSectionId(),
									deleteSurveySectionQuestionRequest.getQuestionId());

					for (SurveySectionQuestions surveySectionQuestions : surveySectionQuestionList) {
						surveySectionQuestions.setIsActive(deleteSurveySectionQuestionRequest.getIsActive());

						// Remove Data From Cache
						redisKeyUtils.deleteDataFromCache(surveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

						surveySectionQuestionsRepository.save(surveySectionQuestions);
						
						boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
								surveySectionQuestions.getCommunityId(),surveySectionQuestions.getSurveyId(),surveySectionQuestions.getLanguageId());
						
						if(checkSurveyIndicatorData)
							deleteSurveyIndicatorQuestionData(surveySectionQuestions);
						
						deleteDependentQuestionsByQuestionId(surveySectionQuestions.getSurveySectionQuestionId(),surveySectionQuestions.getSurveyId(),
								deleteSurveySectionQuestionRequest.getIsActive(), surveySectionQuestions.getCommunityId());

						if (!sectionQuestionUniqueLanguageIds.contains(surveySectionQuestions.getLanguageId()))
							sectionQuestionUniqueLanguageIds.add(surveySectionQuestions.getLanguageId());

					}

				} else
					throw new NotFoundException(ErrorMessages.SURVEY_SECTION_QUESTION_NOT_FOUND);
			}

			return AppMessages.MSG_SURVEY_SECTION_QUESTION_DELETED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	
	@Override
	public String deleteSurveySectionDependentQuestion(
			DeleteSurveySectionDependentQuestionRequest deleteSurveySectionDependentQuestionRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside deleteSurveySectionDependentQuestion method");

		try {

			// TODO: Need to Update UpdatedBy Fields
			if (deleteSurveySectionDependentQuestionRequest.getLanguageId() != null) {
				SurveyDependentQuestions surveyDependentQuestions = surveyDependentQuestionsRepository
						.findByQuestionIdAndLanguageIdAndSubQuestionId(
								deleteSurveySectionDependentQuestionRequest.getQuestionId(),
								deleteSurveySectionDependentQuestionRequest.getLanguageId(),
								deleteSurveySectionDependentQuestionRequest.getSubQuestionId());
				surveyDependentQuestions.setIsActive(deleteSurveySectionDependentQuestionRequest.getIsActive());

				// Remove Data From Cache
				redisKeyUtils.deleteDataFromCache(surveyDependentQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

				surveyDependentQuestionsRepository.save(surveyDependentQuestions);
				
				boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
						surveyDependentQuestions.getCommunityId(),deleteSurveySectionDependentQuestionRequest.getSurveyId(),surveyDependentQuestions.getLanguageId());
				
				if(checkSurveyIndicatorData)
					deleteSurveyIndicatorDependentQuestionData(surveyDependentQuestions.getCommunityId(),deleteSurveySectionDependentQuestionRequest.getSurveyId(),
							surveyDependentQuestions.getLanguageId(),surveyDependentQuestions.getId(),deleteSurveySectionDependentQuestionRequest.getIsActive());
				
				
				

			} else {
				List<SurveyDependentQuestions> surveyDependentQuestionsList = surveyDependentQuestionsRepository
						.findByQuestionIdAndSubQuestionId(deleteSurveySectionDependentQuestionRequest.getQuestionId(),
								deleteSurveySectionDependentQuestionRequest.getSubQuestionId());

				List<SurveyDependentQuestions> tempList = new ArrayList<SurveyDependentQuestions>();
				for (SurveyDependentQuestions surveyDependentQuestions : surveyDependentQuestionsList) {
					surveyDependentQuestions.setIsActive(deleteSurveySectionDependentQuestionRequest.getIsActive());

					// Remove Data From Cache
					redisKeyUtils.deleteDataFromCache(surveyDependentQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

					tempList.add(surveyDependentQuestions);
					
					boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
							surveyDependentQuestions.getCommunityId(),deleteSurveySectionDependentQuestionRequest.getSurveyId(),surveyDependentQuestions.getLanguageId());
					
					if(checkSurveyIndicatorData)
						deleteSurveyIndicatorDependentQuestionData(surveyDependentQuestions.getCommunityId(),deleteSurveySectionDependentQuestionRequest.getSurveyId(),
								surveyDependentQuestions.getLanguageId(),surveyDependentQuestions.getId(),deleteSurveySectionDependentQuestionRequest.getIsActive());
					
				}
				surveyDependentQuestionsRepository.saveAll(tempList);
			}
			return AppMessages.MSG_SURVEY_SECTION_DEPENDENT_QUESTION_DELETED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void childDependentQuestion(Long surveySectionQuestionId, Long languageId,
			SurveyDependentQuestionsRequest questionRequest, SurveyDependentQuestions surveyDependentQuestions,String communityId)
			throws ParseException {

		Long subQuestionId = SequenceGenerator
				.generateSequence(SurveyDependentQuestions.SURVEY_SUBQUESTIONS_ID_SEQUENCE_NAME);
		if (questionRequest.getChildQuestionList() != null && questionRequest.getChildQuestionList().size() > 0) {

			for (SurveyDependentQuestionsRequest childQuestionRequest : questionRequest.getChildQuestionList()) {

				SurveyDependentQuestions childQuestion = new SurveyDependentQuestions(
						SequenceGenerator.generateSequence(SurveyDependentQuestions.SEQUENCE_NAME), languageId,
						surveySectionQuestionId, subQuestionId, surveyDependentQuestions.getSubQuestionId(),
						childQuestionRequest.getTitle(), childQuestionRequest.getSelectedOption(),
						childQuestionRequest.getQuestion(), childQuestionRequest.getType(),
						childQuestionRequest.getOptionMap(), 
						childQuestionRequest.getHiddenOptions(),
						childQuestionRequest.getWeightageOptionMap()!=null?childQuestionRequest.getWeightageOptionMap():null,
						childQuestionRequest.getIsMandatory(), Boolean.TRUE, 0l,null,communityId,
						childQuestionRequest.getQuestionIndicator()!=null?childQuestionRequest.getQuestionIndicator():null,
								childQuestionRequest.getCommonIdentifier() != null ? childQuestionRequest.getCommonIdentifier() : null,childQuestionRequest.getImageTags()!=null?childQuestionRequest.getImageTags():null,childQuestionRequest.getTerminateQues()!=null?childQuestionRequest.getTerminateQues():null,childQuestionRequest.getTerminateQuesFlag()!=null?childQuestionRequest.getTerminateQuesFlag():false,
										childQuestionRequest.getDependentQuesMap()!=null?childQuestionRequest.getDependentQuesMap():null,
												null, null, childQuestionRequest.getIsVisibleforApp()
						);
				childQuestion.setCreatedDate(CommonUtils.getCurrentDate());

				// Remove Data From Cache
				redisKeyUtils.deleteDataFromCache(childQuestion.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

				surveyDependentQuestions =
						surveyDependentQuestionsRepository.save(childQuestion);

				if (childQuestionRequest.getChildQuestionList() != null
						&& childQuestionRequest.getChildQuestionList().size() > 0)
					childDependentQuestion(surveySectionQuestionId, languageId, childQuestionRequest, childQuestion,communityId);
			}

		}
	}

	private void editChildDependentQuestion(Long questionId, Long languageId,
			EditSurveyDependentQuestionsRequest editSurveyDependentQuestionsRequest,
			SurveyDependentQuestions surveyDependentQuestions) throws ParseException {
		/*
		 * 
		 * SurveyDependentQuestions dependentQuestions = new SurveyDependentQuestions();
		 * for(EditSurveyDependentQuestionsRequest dependentQuestionsRequest :
		 * editSurveyDependentQuestionsRequest.getChildQuestionList()) {
		 * 
		 * if(dependentQuestionsRequest.getId() != null &&
		 * surveyDependentQuestionsRepository.existsByQuestionIdAndLanguageIdAndId(
		 * questionId, languageId, dependentQuestionsRequest.getId())) {
		 * 
		 * dependentQuestions =
		 * surveyDependentQuestionsRepository.findByQuestionIdAndLanguageIdAndId(
		 * questionId, languageId, dependentQuestionsRequest.getId());
		 * 
		 * dependentQuestions.setTitle(dependentQuestionsRequest.getTitle());
		 * dependentQuestions.setSelectedOption(dependentQuestionsRequest.
		 * getSelectedOption());
		 * dependentQuestions.setQuestion(dependentQuestionsRequest.getQuestion());
		 * dependentQuestions.setType(dependentQuestionsRequest.getType());
		 * dependentQuestions.setOptionMap(dependentQuestionsRequest.getOptionMap());
		 * dependentQuestions.setIsMandatory(dependentQuestionsRequest.getIsMandatory())
		 * ;
		 * 
		 * 
		 * }else { dependentQuestions = new SurveyDependentQuestions(
		 * SequenceGenerator.generateSequence(SurveyDependentQuestions.SEQUENCE_NAME),
		 * languageId,
		 * questionId,SequenceGenerator.generateSequence(SurveyDependentQuestions.
		 * SURVEY_SUBQUESTIONS_ID_SEQUENCE_NAME),surveyDependentQuestions.
		 * getSubQuestionId(), dependentQuestionsRequest.getTitle(),
		 * dependentQuestionsRequest.getSelectedOption(),
		 * dependentQuestionsRequest.getQuestion(), dependentQuestionsRequest.getType(),
		 * dependentQuestionsRequest.getOptionMap(),
		 * dependentQuestionsRequest.getIsMandatory(), Boolean.TRUE,0l);
		 * 
		 * dependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());
		 * 
		 * }
		 * 
		 * dependentQuestions =
		 * surveyDependentQuestionsRepository.save(dependentQuestions);
		 * 
		 * if(dependentQuestionsRequest.getChildQuestionList() != null &&
		 * dependentQuestionsRequest.getChildQuestionList().size() > 0)
		 * editChildDependentQuestion(questionId, languageId, dependentQuestionsRequest,
		 * dependentQuestions); }
		 */}

	@Override
	public String editSurveyDependentQuestions(
			@Valid EditSurveyDependentQuestionRequest editSurveyDependentQuestionsRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside editSurveyDependentQuestions method");

		try {

			for (EditSurveyDependentQuestion editSurveyDependentQuestion : editSurveyDependentQuestionsRequest
					.getDependentQuestionList()) {

				if (surveyDependentQuestionsRepository.existsByQuestionIdAndSubQuestionIdAndLanguageId(
						editSurveyDependentQuestionsRequest.getSurveySectionQuestionId(),
						editSurveyDependentQuestionsRequest.getSubQuestionId(),
						editSurveyDependentQuestion.getLanguageId())) {

					SurveyDependentQuestions surveyDependentQuestions = surveyDependentQuestionsRepository
							.findByQuestionIdAndSubQuestionIdAndLanguageId(
									editSurveyDependentQuestionsRequest.getSurveySectionQuestionId(),
									editSurveyDependentQuestionsRequest.getSubQuestionId(),
									editSurveyDependentQuestion.getLanguageId()); 
					
					surveyDependentQuestions.setDependentSubQuestionId(editSurveyDependentQuestionsRequest.getDependentSubQuestionId()!=null?editSurveyDependentQuestionsRequest.getDependentSubQuestionId():0l);
					surveyDependentQuestions.setTitle(editSurveyDependentQuestion.getTitle());
					surveyDependentQuestions.setQuestion(editSurveyDependentQuestion.getQuestion());
					surveyDependentQuestions.setType(editSurveyDependentQuestion.getType());
					surveyDependentQuestions.setOptionMap(editSurveyDependentQuestion.getOptionMap());
					surveyDependentQuestions.setHiddenOptions(editSurveyDependentQuestion.getHiddenOptions());
					surveyDependentQuestions.setIsMandatory(editSurveyDependentQuestion.getIsMandatory());
					surveyDependentQuestions.setSelectedOption(editSurveyDependentQuestion.getSelectedOption());
					surveyDependentQuestions.setOptionWeightageMap(editSurveyDependentQuestion.getOptionWeightageMap()!=null?editSurveyDependentQuestion.getOptionWeightageMap():null);

					surveyDependentQuestions.setCommunityId(editSurveyDependentQuestionsRequest.getCommunityId());
					surveyDependentQuestions.setCommonIdentifier(editSurveyDependentQuestion.getCommonIdentifier() != null ? editSurveyDependentQuestion.getCommonIdentifier() :null);

					surveyDependentQuestions.setImageTags(editSurveyDependentQuestion.getImageTags() != null
							? editSurveyDependentQuestion.getImageTags()
							: null);
					surveyDependentQuestions.setTerminateQues(editSurveyDependentQuestion.getTerminateQues()!=null?editSurveyDependentQuestion.getTerminateQues():surveyDependentQuestions.getTerminateQues());
					surveyDependentQuestions.setTerminateQuesFlag(editSurveyDependentQuestion.getTerminateQuesFlag()!=null?editSurveyDependentQuestion.getTerminateQuesFlag():surveyDependentQuestions.getTerminateQuesFlag());
					surveyDependentQuestions.setDependentQuesMap(editSurveyDependentQuestion.getDependentQuesMap()!=null?editSurveyDependentQuestion.getDependentQuesMap():surveyDependentQuestions.getDependentQuesMap());
					surveyDependentQuestions.setMultipleSectionDependentKeys(surveyDependentQuestions.getMultipleSectionDependentKeys());
					surveyDependentQuestions.setChartTitle(editSurveyDependentQuestion.getChartTitle());
					surveyDependentQuestions.setIsVisibleforApp(editSurveyDependentQuestion.getIsVisibleforApp());

					// Remove Data From Cache
					redisKeyUtils.deleteDataFromCache(surveyDependentQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

					surveyDependentQuestionsRepository.save(surveyDependentQuestions);
					
					boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
							editSurveyDependentQuestionsRequest.getCommunityId(),editSurveyDependentQuestionsRequest.getSurveyId(),editSurveyDependentQuestion.getLanguageId());
					
					if(checkSurveyIndicatorData)
						updateSurveyIndicatorDependentQuestionData(editSurveyDependentQuestionsRequest,surveyDependentQuestions);
					
					
				} else {

					SurveyDependentQuestions surveyDependentQuestions = new SurveyDependentQuestions(
							SequenceGenerator.generateSequence(SurveyDependentQuestions.SEQUENCE_NAME),
							editSurveyDependentQuestion.getLanguageId(),
							editSurveyDependentQuestionsRequest.getSurveySectionQuestionId(),
							editSurveyDependentQuestionsRequest.getSubQuestionId(),
							editSurveyDependentQuestionsRequest.getDependentSubQuestionId() != null
									? editSurveyDependentQuestionsRequest.getDependentSubQuestionId()
									: 0l,
							editSurveyDependentQuestion.getTitle(), editSurveyDependentQuestion.getSelectedOption(),
							editSurveyDependentQuestion.getQuestion(), editSurveyDependentQuestion.getType(),
							editSurveyDependentQuestion.getOptionMap(),
							editSurveyDependentQuestion.getHiddenOptions(),
							editSurveyDependentQuestion.getOptionWeightageMap()!=null?editSurveyDependentQuestion.getOptionWeightageMap():null,
							editSurveyDependentQuestion.getIsMandatory(),
							Boolean.TRUE, 0l,null,editSurveyDependentQuestionsRequest.getCommunityId() != null 
							? editSurveyDependentQuestionsRequest.getCommunityId() : null,
									editSurveyDependentQuestion.getQuestionIndicator()!=null?editSurveyDependentQuestion.getQuestionIndicator():null,
											editSurveyDependentQuestion.getCommonIdentifier() != null ? editSurveyDependentQuestion.getCommonIdentifier() : null,editSurveyDependentQuestion.getImageTags()!=null?editSurveyDependentQuestion.getImageTags():null,editSurveyDependentQuestion.getTerminateQues()!=null?editSurveyDependentQuestion.getTerminateQues():null,editSurveyDependentQuestion.getTerminateQuesFlag()!=null?editSurveyDependentQuestion.getTerminateQuesFlag():false,
													editSurveyDependentQuestion.getDependentQuesMap()!=null?editSurveyDependentQuestion.getDependentQuesMap():null,
															null,editSurveyDependentQuestion.getChartTitle() ,editSurveyDependentQuestion.getIsVisibleforApp() );
					surveyDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());

					// Remove Data From Cache
					redisKeyUtils.deleteDataFromCache(surveyDependentQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

					surveyDependentQuestions = surveyDependentQuestionsRepository.save(surveyDependentQuestions);
					
					boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
							editSurveyDependentQuestionsRequest.getCommunityId(),editSurveyDependentQuestionsRequest.getSurveyId(),editSurveyDependentQuestion.getLanguageId());
					
					if(checkSurveyIndicatorData)
						updateSurveyIndicatorDependentQuestionData(editSurveyDependentQuestionsRequest,surveyDependentQuestions);
					
				}
			}
			return AppMessages.MSG_SURVEY_DEPENDENT_QUESTIONS_UPDATED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<GetSurveySectionQuestionsBySectionIdResponse> getSurveyQuestionsForDashboard(
	        @Valid GetSurveySectionQuestionsBySectionIdRequest getSurveySectionQuestionsBySectionIdRequest,
	        UserDTO userDTO) {

	    logger.info("SurveyServiceImpl - Inside getSurveyQuestionsForDashboard method");

	    try {
	        List<SurveySectionQuestions> surveySectionQuestionsList = new ArrayList<>();

	        if (getSurveySectionQuestionsBySectionIdRequest.getSurveyId() != null &&
	                getSurveySectionQuestionsBySectionIdRequest.getSectionId() != null) {
	            surveySectionQuestionsList = surveySectionQuestionsRepository
	                    .findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdOrderBySequenceIdAsc(
	                            getSurveySectionQuestionsBySectionIdRequest.getCommunityId(),
	                            getSurveySectionQuestionsBySectionIdRequest.getSurveyId(),
	                            getSurveySectionQuestionsBySectionIdRequest.getSectionId(),
	                            getSurveySectionQuestionsBySectionIdRequest.getLanguageId());
	        } else {
	            surveySectionQuestionsList = surveySectionQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySurveyIdAsc(
	                    getSurveySectionQuestionsBySectionIdRequest.getCommunityId(),
	                    getSurveySectionQuestionsBySectionIdRequest.getLanguageId());
	        }

	        if (surveySectionQuestionsList.isEmpty()) {
	            logger.warn("No survey section questions found for the provided criteria.");
	            return Collections.emptyList();
	        }

	        return getSurveyQuestionnaireForDashboard(surveySectionQuestionsList.stream()
	                .map(SurveySectionQuestions::getSurveySectionQuestionsDTO).collect(Collectors.toList()),"dashboard");

	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}


	private List<GetSurveySectionQuestionsBySectionIdResponse> getSurveyQuestionnaireForDashboard(
			List<SurveySectionQuestionsDTO> surveySectionQuestionsDTOList,String type) {

		List<GetSurveySectionQuestionsBySectionIdResponse> getSurveySectionQuestionsBySectionIdResponseList = new LinkedList<GetSurveySectionQuestionsBySectionIdResponse>();

		for (SurveySectionQuestionsDTO surveySectionQuestionsDTO : surveySectionQuestionsDTOList) {

			List<SurveyQuestionnaireResponse> surveyQuestionnaireResponseList = new LinkedList<SurveyQuestionnaireResponse>();

			List<SurveyDependentQuestions> surveyDependentQuestions = getDependentQuestionsBySurveySectionQuestionIdForDashboard(
					surveySectionQuestionsDTO);

			List<DependentQuestionsResponse> surveyDependentQuestionsResponse = new LinkedList<DependentQuestionsResponse>();

			for (SurveyDependentQuestions dependentQuestion : surveyDependentQuestions) {

				if (dependentQuestion.getDependentSubQuestionId() == null
						|| (dependentQuestion.getDependentSubQuestionId() != null
								&& dependentQuestion.getDependentSubQuestionId().intValue() == 0)) {
					DependentQuestionsResponse dependentQuestionsResponse = new DependentQuestionsResponse(
							dependentQuestion.getId(), dependentQuestion.getQuestionId(),
							surveySectionQuestionsDTO.getLanguageId(),
							dependentQuestion.getSubQuestionId() != null ? dependentQuestion.getSubQuestionId() : 0l,
							dependentQuestion.getDependentSubQuestionId() != null
									? dependentQuestion.getDependentSubQuestionId()
									: 0l,
							dependentQuestion.getTitle(), dependentQuestion.getSelectedOption(),
							dependentQuestion.getQuestion(), dependentQuestion.getType(),
							dependentQuestion.getOptionMap(),dependentQuestion.getHiddenOptions(), dependentQuestion.getOptionWeightageMap()
							, dependentQuestion.getIsMandatory(),
							surveyDependentQuestionsResponse, dependentQuestion.getSequenceId(),
							dependentQuestion.getIsActive(),dependentQuestion.getQuestionIndicator()!=null?dependentQuestion.getQuestionIndicator():null,
									dependentQuestion.getCommonIdentifier() != null ? dependentQuestion.getCommonIdentifier() : null,dependentQuestion.getImageTags()!=null?dependentQuestion.getImageTags():null,dependentQuestion.getTerminateQues()!=null?dependentQuestion.getTerminateQues():null,
											dependentQuestion.getTerminateQuesFlag()!=null?dependentQuestion.getTerminateQuesFlag():false,
													dependentQuestion.getDependentQuesMap()!=null?dependentQuestion.getDependentQuesMap():null,
															dependentQuestion.getMultipleSectionDependentKeys(), dependentQuestion.getSubQuestionId()+"_"+"Dependent",null,null,null ,dependentQuestion.getIsVisibleforApp() );

					/*if (surveyDependentQuestionsRepository.existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
							surveySectionQuestionsDTO.getSurveySectionQuestionId(), surveySectionQuestionsDTO.getLanguageId(),
							dependentQuestionsResponse.getSubQuestionId())) {
					*/	
						dependentQuestionsResponse = getChildSubQuestions(surveySectionQuestionsDTO,dependentQuestionsResponse,type);
					//}
					surveyDependentQuestionsResponse.add(dependentQuestionsResponse);

				}
			}

			SurveyQuestionnaireResponse surveyQuestionnaireResponse = new SurveyQuestionnaireResponse(
					surveySectionQuestionsDTO.getSurveySectionQuestionId(), surveySectionQuestionsDTO.getTitle(),
					surveySectionQuestionsDTO.getDescription(), surveySectionQuestionsDTO.getQuestion(),
					surveySectionQuestionsDTO.getType(), surveySectionQuestionsDTO.getOptionMap(),surveySectionQuestionsDTO.getHiddenOptions(), surveySectionQuestionsDTO.getOptionWeightageMap(),
					surveySectionQuestionsDTO.getIsMandatory(), surveySectionQuestionsDTO.getIsActive(),
					surveySectionQuestionsDTO.getSequenceId(), surveyDependentQuestionsResponse,
					surveySectionQuestionsDTO.getQuestionIndicator()!=null?surveySectionQuestionsDTO.getQuestionIndicator():null,
							surveySectionQuestionsDTO.getCommonIdentifier() != null ? surveySectionQuestionsDTO.getCommonIdentifier() : null,surveySectionQuestionsDTO.getImageTags(),surveySectionQuestionsDTO.getTerminateQues()!=null?surveySectionQuestionsDTO.getTerminateQues():null,surveySectionQuestionsDTO.getTerminateQuesFlag()!=null?surveySectionQuestionsDTO.getTerminateQuesFlag():false,
									surveySectionQuestionsDTO.getDependentQuesMap()!=null?surveySectionQuestionsDTO.getDependentQuesMap():null,
											surveySectionQuestionsDTO.getMultipleSectionDependentKeys(),surveySectionQuestionsDTO.getSurveySectionQuestionId()+"_"+"Parent" ,surveySectionQuestionsDTO.getIsVisibleforApp() );

			surveyQuestionnaireResponseList.add(surveyQuestionnaireResponse);

			GetSurveySectionQuestionsBySectionIdResponse getSurveySectionQuestionsBySectionIdResponse = new GetSurveySectionQuestionsBySectionIdResponse(
					surveySectionQuestionsDTO.getCommunityId(), surveySectionQuestionsDTO.getSurveyId(),
					surveySectionQuestionsDTO.getLanguageId(), surveySectionQuestionsDTO.getSectionId(),surveySectionQuestionsDTO.getTitle(),
				
					surveyQuestionnaireResponseList);
			
			if(masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(surveySectionQuestionsDTO.getCommunityId(),surveySectionQuestionsDTO.getSurveyId(),surveySectionQuestionsDTO.getLanguageId())!=null) {
				getSurveySectionQuestionsBySectionIdResponse.setSurveyName(masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(surveySectionQuestionsDTO.getCommunityId(),surveySectionQuestionsDTO.getSurveyId(),surveySectionQuestionsDTO.getLanguageId()).getName());
			}

			getSurveySectionQuestionsBySectionIdResponseList.add(getSurveySectionQuestionsBySectionIdResponse);

		}
		return getSurveySectionQuestionsBySectionIdResponseList;
	}

	 @Override
	 public  List<SurveyDependentQuestions> getDependentQuestionsBySurveySectionQuestionIdForDashboard(
			SurveySectionQuestionsDTO surveySectionQuestionsDTO) {

		List<SurveyDependentQuestions> surveyDependentQuestions = new LinkedList<SurveyDependentQuestions>();

		surveyDependentQuestions = surveyDependentQuestionsRepository.findByQuestionIdAndLanguageIdOrderBySequenceIdAsc(
				surveySectionQuestionsDTO.getSurveySectionQuestionId(), surveySectionQuestionsDTO.getLanguageId());

		return surveyDependentQuestions;
	}

	@Override
	public List<GetSurveyQuestionByIdResponse> getSurveyQuestionById(
			@Valid GetSurveyQuestionByIdRequest getSurveyQuestionByIdRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside getQuestionByIdForDashboard method");

		try {
			List<GetSurveyQuestionByIdResponse> responseList = new ArrayList<GetSurveyQuestionByIdResponse>();

			if (getSurveyQuestionByIdRequest.getSubQuestionId() != null
					&& getSurveyQuestionByIdRequest.getSubQuestionId().intValue() != 0) {
				responseList = dependentQuestionById(getSurveyQuestionByIdRequest);
			} else {
				responseList = questionById(getSurveyQuestionByIdRequest);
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

	private List<GetSurveyQuestionByIdResponse> questionById(
			@Valid GetSurveyQuestionByIdRequest getSurveyQuestionByIdRequest) {

		List<GetSurveyQuestionByIdResponse> responseList = new ArrayList<GetSurveyQuestionByIdResponse>();

		List<SurveySectionQuestions> questionList = new ArrayList<SurveySectionQuestions>();

		GetSurveyQuestionByIdResponse getSurveyQuestionByIdResponse = new GetSurveyQuestionByIdResponse();

		questionList = surveySectionQuestionsRepository
				.findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionId(
						getSurveyQuestionByIdRequest.getCommunityId(), getSurveyQuestionByIdRequest.getSurveyId(),
						getSurveyQuestionByIdRequest.getSectionId(), getSurveyQuestionByIdRequest.getQuestionId());

		for (SurveySectionQuestions surveyQuestion : questionList) {

			getSurveyQuestionByIdResponse = new GetSurveyQuestionByIdResponse(surveyQuestion.getId(),
					surveyQuestion.getSurveySectionQuestionId(), null, null, surveyQuestion.getLanguageId(),
					surveyQuestion.getTitle(), surveyQuestion.getDescription(), surveyQuestion.getQuestion(),
					surveyQuestion.getType(), surveyQuestion.getOptionMap(),surveyQuestion.getHiddenOptions(), surveyQuestion.getOptionWeightageMap(), null, surveyQuestion.getIsMandatory(),
					surveyQuestion.getSequenceId(),surveyQuestion.getDependentQuestion(),surveyQuestion.getDependentOption(),
					surveyQuestion.getQuestionIndicator()!=null?surveyQuestion.getQuestionIndicator():null,
							surveyQuestion.getCommonIdentifier() != null ? 	surveyQuestion.getCommonIdentifier()  : null,surveyQuestion.getImageTags()!=null?surveyQuestion.getImageTags():null,surveyQuestion.getTerminateQues()!=null?surveyQuestion.getTerminateQues():null,
									surveyQuestion.getTerminateQuesFlag()!=null?surveyQuestion.getTerminateQuesFlag():false,
											surveyQuestion.getDependentQuesMap()!=null?surveyQuestion.getDependentQuesMap():null,
													surveyQuestion.getMultipleSectionDependentKeys(),
													surveyQuestion.getChartTitle() ,  surveyQuestion.getIsVisibleforApp());
			

			responseList.add(getSurveyQuestionByIdResponse);
		}
		return responseList;
	}

	private List<GetSurveyQuestionByIdResponse> dependentQuestionById(
			@Valid GetSurveyQuestionByIdRequest getSurveyQuestionByIdRequest) {

		List<SurveyDependentQuestions> dependentQuestionList = new ArrayList<SurveyDependentQuestions>();

		GetSurveyQuestionByIdResponse getQuestionResponse = new GetSurveyQuestionByIdResponse();

		List<GetSurveyQuestionByIdResponse> responseList = new ArrayList<GetSurveyQuestionByIdResponse>();

		dependentQuestionList = surveyDependentQuestionsRepository.findByQuestionIdAndSubQuestionId(
				getSurveyQuestionByIdRequest.getQuestionId(), getSurveyQuestionByIdRequest.getSubQuestionId());

		for (SurveyDependentQuestions surveyDependentQuestions : dependentQuestionList) {

			getQuestionResponse = new GetSurveyQuestionByIdResponse(surveyDependentQuestions.getId(),
					surveyDependentQuestions.getQuestionId(), surveyDependentQuestions.getSubQuestionId(),
					surveyDependentQuestions.getDependentSubQuestionId(), surveyDependentQuestions.getLanguageId(),
					surveyDependentQuestions.getTitle(), null, surveyDependentQuestions.getQuestion(),
					surveyDependentQuestions.getType(), surveyDependentQuestions.getOptionMap(),surveyDependentQuestions.getHiddenOptions(), surveyDependentQuestions.getOptionWeightageMap(),
					surveyDependentQuestions.getSelectedOption(), surveyDependentQuestions.getIsMandatory(),
					surveyDependentQuestions.getSequenceId(),null,null,
					surveyDependentQuestions.getQuestionIndicator()!=null?surveyDependentQuestions.getQuestionIndicator():null,
							surveyDependentQuestions.getCommonIdentifier() != null ? 	surveyDependentQuestions.getCommonIdentifier()  : null,surveyDependentQuestions.getImageTags()!=null?surveyDependentQuestions.getImageTags():null,surveyDependentQuestions.getTerminateQues()!=null?surveyDependentQuestions.getTerminateQues():null,
									surveyDependentQuestions.getTerminateQuesFlag()!=null?surveyDependentQuestions.getTerminateQuesFlag():false,
											surveyDependentQuestions.getDependentQuesMap()!=null?surveyDependentQuestions.getDependentQuesMap():null,
													surveyDependentQuestions.getMultipleSectionDependentKeys(),
													surveyDependentQuestions.getChartTitle() , surveyDependentQuestions.getIsVisibleforApp());
			responseList.add(getQuestionResponse);
		}

		return responseList;
	}

	@Override
	public List<SurveySectionQuestions> getSurveySectionQuestionsBySurvey(String communityId, Long sectionId,
			Long surveyId, Long languageId) {

		logger.info("SurveyServiceImpl - Inside getSurveySectionQuestionsById method");

		return surveySectionQuestionsRepository.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveTrueOrderBySequenceIdAsc(communityId,
				surveyId, sectionId,languageId);

	}
	
	@Override
	public List<SurveySectionQuestions> getSurveySectionQuestionsBySurveySectionQuestionId(String communityId,Long sectionId,
			Long surveyId,Long surveySectionQuestionId,Long languageId) {
	
		logger.info("SurveyServiceImpl - Inside getSurveySectionQuestionsById method");

		return	surveySectionQuestionsRepository
					.findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdAndLanguageIdAndIsActiveIsTrue(communityId,
							surveyId,sectionId,surveySectionQuestionId,languageId
							);


	}


	@Override
	public String cloneSurveyQuestions(CloneSurveyQuestionsRequest cloneSurveyQuestionsRequest,
			UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside cloneSurveyQuestions method");

		try {
			
			if(masterSurveyRepository.existsByCommunityIdAndSurveyId(cloneSurveyQuestionsRequest.getTargetCommunityId(), cloneSurveyQuestionsRequest.getSurveyId())) {
				
				if(surveySectionRepository.existsBySurveyIdAndSectionId(cloneSurveyQuestionsRequest.getSurveyId(), cloneSurveyQuestionsRequest.getSectionId())) {
				
					for(QuestionListSurveyForCloning questionListSurveyForCloning : cloneSurveyQuestionsRequest.getQuestionList()) {
			
						List<SurveySectionQuestions> surveySectionQuestionsList = surveySectionQuestionsRepository
								.findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdInAndLanguageIdOrderBySequenceIdAsc(
										questionListSurveyForCloning.getCommunityId(), questionListSurveyForCloning.getSurveyId(), questionListSurveyForCloning.getSectionId(),
										questionListSurveyForCloning.getQuestions(),questionListSurveyForCloning.getLanguageId());
					
						for (SurveySectionQuestions surveySectionQuestions : surveySectionQuestionsList) {

							Long sectionQuestionSequenceId = surveySectionQuestionsRepository
									.countByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(
											cloneSurveyQuestionsRequest.getTargetCommunityId(), cloneSurveyQuestionsRequest.getSurveyId(),
											cloneSurveyQuestionsRequest.getSectionId(), cloneSurveyQuestionsRequest.getLanguageId());

							Long clonedSurveySectionQuestionId = SequenceGenerator
									.generateSequence(SurveySectionQuestions.SURVEY_SECTION_QUESTIONS_ID_SEQUENCE_NAME);

							SurveySectionQuestions clonedSurveySectionQuestions = new SurveySectionQuestions(
									SequenceGenerator.generateSequence(SurveySectionQuestions.SEQUENCE_NAME),
									cloneSurveyQuestionsRequest.getTargetCommunityId(), clonedSurveySectionQuestionId,
									cloneSurveyQuestionsRequest.getLanguageId(), cloneSurveyQuestionsRequest.getSurveyId(), cloneSurveyQuestionsRequest.getSectionId(),
									surveySectionQuestions.getTitle(), surveySectionQuestions.getDescription(),
									surveySectionQuestions.getQuestion(), surveySectionQuestions.getType(),
									surveySectionQuestions.getOptionMap(),surveySectionQuestions.getHiddenOptions(), surveySectionQuestions.getIsMandatory(),
									surveySectionQuestions.getIsActive(), (sectionQuestionSequenceId + 1l));
							clonedSurveySectionQuestions.setCreatedDate(CommonUtils.getCurrentDate());

							// Remove Data From Cache
							redisKeyUtils.deleteDataFromCache(clonedSurveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

							surveySectionQuestionsRepository.save(clonedSurveySectionQuestions);

							subQuestionCloning(cloneSurveyQuestionsRequest, surveySectionQuestions,
									clonedSurveySectionQuestionId);

					}
					
					}
					return AppMessages.MSG_SURVEYS_CLONED_TO_COMMUNITY;
				}
			
				throw new NotFoundException(ErrorMessages.SURVEY_SECTION_NOT_FOUND);
			
			}
			throw new NotFoundException(ErrorMessages.SURVEY_NOT_FOUND);
						
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void subQuestionCloning(CloneSurveyQuestionsRequest cloneSurveyQuestionsRequest,
			SurveySectionQuestions surveySectionQuestions, Long clonedSurveySectionQuestionId) throws ParseException {
		List<SurveyDependentQuestions> surveyDependentQuestionsList = surveyDependentQuestionsRepository
				.findByQuestionIdAndLanguageId(surveySectionQuestions.getSurveySectionQuestionId(),
						surveySectionQuestions.getLanguageId());

		for (SurveyDependentQuestions surveyDependentQuestions : surveyDependentQuestionsList) {

			if (surveyDependentQuestions.getDependentSubQuestionId() == null
					|| (surveyDependentQuestions.getDependentSubQuestionId() != null
							&& surveyDependentQuestions.getDependentSubQuestionId().intValue() == 0)) {

				Long subQuestionId = SequenceGenerator
						.generateSequence(SurveyDependentQuestions.SURVEY_SUBQUESTIONS_ID_SEQUENCE_NAME);

				SurveyDependentQuestions clonedSurveyDependentQuestions = new SurveyDependentQuestions(
						SequenceGenerator.generateSequence(SurveyDependentQuestions.SEQUENCE_NAME),
						cloneSurveyQuestionsRequest.getLanguageId(), clonedSurveySectionQuestionId,
						subQuestionId, 0l, surveyDependentQuestions.getTitle(),
						surveyDependentQuestions.getSelectedOption(), surveyDependentQuestions.getQuestion(),
						surveyDependentQuestions.getType(), surveyDependentQuestions.getOptionMap(),
						surveyDependentQuestions.getHiddenOptions(),
						surveyDependentQuestions.getOptionWeightageMap()!=null ? surveyDependentQuestions.getOptionWeightageMap():null,
							surveyDependentQuestions.getIsMandatory(), surveyDependentQuestions.getIsActive(),
						surveyDependentQuestions.getSequenceId(),null,cloneSurveyQuestionsRequest.getTargetCommunityId(),
						surveyDependentQuestions.getQuestionIndicator()!=null?surveyDependentQuestions.getQuestionIndicator():null,
								surveyDependentQuestions.getCommonIdentifier() != null ? surveyDependentQuestions.getCommonIdentifier() : null,surveyDependentQuestions.getImageTags()!=null?surveyDependentQuestions.getImageTags():null,null,null,null,null,null , surveyDependentQuestions.getIsVisibleforApp() );
				clonedSurveyDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());

				// Remove Data From Cache
				redisKeyUtils.deleteDataFromCache(clonedSurveyDependentQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

				surveyDependentQuestionsRepository.save(clonedSurveyDependentQuestions);

				childQuestionsCloning(surveyDependentQuestions, subQuestionId, clonedSurveySectionQuestionId,cloneSurveyQuestionsRequest.getTargetCommunityId());

			}
		}
	}
	@Override
	public String cloneMultipleSurvey(CloneMultipleSurveyRequest cloneMultipleSurveyRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside cloneMultipleSurvey method");

		try {

			for(CloneSurveyList cloneSurvey : cloneMultipleSurveyRequest.getSurveyList()) {

				MasterSurvey masterSurvey = masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(
						cloneSurvey.getCommunityId(), cloneSurvey.getSurveyId(),
						cloneSurvey.getLanguageId());

				Long surveySequenceId = masterSurveyRepository.countByCommunityIdAndLanguageId(
						cloneMultipleSurveyRequest.getTargetCommunityId(),
						cloneMultipleSurveyRequest.getLanguageId());

				Long clonedSurveyId = SequenceGenerator.generateSequence(MasterSurvey.SURVEY_ID_SEQUENCE_NAME);

					MasterSurvey clonedMasterSurvey = new MasterSurvey(
							SequenceGenerator.generateSequence(MasterSurvey.SEQUENCE_NAME),
							cloneMultipleSurveyRequest.getTargetCommunityId(), clonedSurveyId,
							cloneMultipleSurveyRequest.getLanguageId(), masterSurvey.getName(),
							masterSurvey.getDescription(), masterSurvey.getStatus(), masterSurvey.getChannelType(),
							masterSurvey.getLocation(), masterSurvey.getIconUrl(), masterSurvey.getIsSectionEnabled(), masterSurvey.getIsActive(),
							(surveySequenceId + 1l),null,masterSurvey.getIsAIspecific(),masterSurvey.getSurveyScoreFlag(),
							masterSurvey.getRoleId()!=null?masterSurvey.getRoleId():null,masterSurvey.getRoleType()!=null?masterSurvey.getRoleType():null,
									masterSurvey.getSpecialSurvey(), masterSurvey.getRegistrationInfoFilter(), masterSurvey.getUserRegistrationFilterData(), masterSurvey.getMasterCategory(), masterSurvey.getCategoryName(),
									masterSurvey.getCategoryNameList(),
									masterSurvey.getEnableSRVerification(), masterSurvey.getIsVisibleforApp());

					clonedMasterSurvey.setCreatedDate(CommonUtils.getCurrentDate());
					masterSurveyRepository.save(clonedMasterSurvey);
					// Delete data from redis
		            redisKeyUtils.deleteDataFromCache(cloneSurvey.getCommunityId(),RedisKeyUtils.MASTER_SURVEY_KEY, RedisKeyUtils.MASTER_SURVEY_KEY);

				if(cloneSurvey.getSectionList() != null && cloneSurvey.getSectionList().size() > 0) {
					CloneSpecificSurveySectionQuestions(cloneMultipleSurveyRequest,
							cloneSurvey,clonedSurveyId);
				}else {
					cloneAllSurveySectionQuestions(cloneMultipleSurveyRequest,
							cloneSurvey, clonedSurveyId);
					
				}
			}
			redisKeyUtils.deleteDataFromCache(cloneMultipleSurveyRequest.getTargetCommunityId(), RedisKeyUtils.MASTER_SURVEY_KEY , RedisKeyUtils.MASTER_SURVEY_KEY );

			return AppMessages.MSG_SURVEYS_CLONED_TO_COMMUNITY;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void CloneSpecificSurveySectionQuestions(CloneMultipleSurveyRequest cloneMultipleSurveyRequest,
			CloneSurveyList cloneSurvey, Long clonedSurveyId) throws ParseException {

		for(CloneSectionList cloneSections : cloneSurvey.getSectionList()) {

			SurveySection surveySection = surveySectionRepository
					.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(cloneSurvey.getCommunityId(),
							cloneSurvey.getSurveyId(), cloneSections.getSectionId(),cloneMultipleSurveyRequest.getLanguageId());

			Long sectionSequenceId = surveySectionRepository.countByCommunityIdAndSurveyIdAndLanguageId(
					cloneMultipleSurveyRequest.getTargetCommunityId(), clonedSurveyId,
					cloneMultipleSurveyRequest.getLanguageId());

			Long clonedSectionId = SequenceGenerator.generateSequence(SurveySection.SURVEY_SECTION_ID_SEQUENCE_NAME);
			
			SurveySection clonedSurveySection = new SurveySection(
					SequenceGenerator.generateSequence(SurveySection.SEQUENCE_NAME),
					cloneMultipleSurveyRequest.getTargetCommunityId(), clonedSectionId,
					cloneMultipleSurveyRequest.getLanguageId(), clonedSurveyId, surveySection.getName(),
					surveySection.getDescription(), surveySection.getIsActive(), (sectionSequenceId + 1l),null,surveySection.getSectionScoreFlag());
			clonedSurveySection.setCreatedDate(CommonUtils.getCurrentDate());
			// Delete data from Cache
			redisKeyUtils.deleteDataFromCache(clonedSurveySection.getCommunityId(),RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY,MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID);
			surveySectionRepository.save(clonedSurveySection);

			
			if(cloneSections.getQuestions() != null && cloneSections.getQuestions().size() > 0)
				cloneSpecificSectionQuestions(cloneMultipleSurveyRequest, cloneSurvey, clonedSurveyId, surveySection,
						clonedSectionId,cloneSections);
			else
				cloneAllSectionQuestions(cloneMultipleSurveyRequest, cloneSurvey, clonedSurveyId, surveySection,
						clonedSectionId);
		}

	}

	private void cloneSpecificSectionQuestions(CloneMultipleSurveyRequest cloneMultipleSurveyRequest,
			CloneSurveyList cloneSurvey, Long clonedSurveyId, SurveySection surveySection, Long clonedSectionId,
			CloneSectionList cloneSections) throws ParseException {
		
		List<SurveySectionQuestions> surveySectionQuestionsList = new ArrayList<SurveySectionQuestions>();
		if(cloneSections.getQuestions() != null && cloneSections.getQuestions().size() > 0)
			 surveySectionQuestionsList  = surveySectionQuestionsRepository
					.findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdInAndLanguageIdOrderBySequenceIdAsc(
							cloneSurvey.getCommunityId(), cloneSurvey.getSurveyId(),
							surveySection.getSectionId(), cloneSections.getQuestions(),cloneMultipleSurveyRequest.getLanguageId());
		else
		 surveySectionQuestionsList  = surveySectionQuestionsRepository
				.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdOrderBySequenceIdAsc(
						cloneSurvey.getCommunityId(), cloneSurvey.getSurveyId(),
						surveySection.getSectionId(), cloneMultipleSurveyRequest.getLanguageId());
			
		for (SurveySectionQuestions surveySectionQuestions : surveySectionQuestionsList) {

			Long sectionQuestionSequenceId = surveySectionQuestionsRepository
					.countByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(
							cloneMultipleSurveyRequest.getTargetCommunityId(), clonedSurveyId, clonedSectionId,
							cloneMultipleSurveyRequest.getLanguageId());

			Long clonedSurveySectionQuestionId = SequenceGenerator
					.generateSequence(SurveySectionQuestions.SURVEY_SECTION_QUESTIONS_ID_SEQUENCE_NAME);

			SurveySectionQuestions clonedSurveySectionQuestions = new SurveySectionQuestions(
					SequenceGenerator.generateSequence(SurveySectionQuestions.SEQUENCE_NAME),
					cloneMultipleSurveyRequest.getTargetCommunityId(), clonedSurveySectionQuestionId,
					cloneMultipleSurveyRequest.getLanguageId(), clonedSurveyId, clonedSectionId,
					surveySectionQuestions.getTitle(), surveySectionQuestions.getDescription(),
					surveySectionQuestions.getQuestion(), surveySectionQuestions.getType(),
					surveySectionQuestions.getOptionMap(), surveySectionQuestions.getHiddenOptions(), surveySectionQuestions.getIsMandatory(),
					surveySectionQuestions.getIsActive(), (sectionQuestionSequenceId + 1l));

			clonedSurveySectionQuestions.setCreatedDate(CommonUtils.getCurrentDate());

			// Remove Data From Cache
			redisKeyUtils.deleteDataFromCache(clonedSurveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

			surveySectionQuestionsRepository.save(clonedSurveySectionQuestions);

			cloneAllSubquestions(cloneMultipleSurveyRequest, surveySectionQuestions, clonedSurveySectionQuestionId);
		}
	}

	private void cloneAllSurveySectionQuestions(CloneMultipleSurveyRequest cloneMultipleSurveyRequest,
			CloneSurveyList cloneSurveyList, Long clonedSurveyId) throws ParseException {

		List<SurveySection> surveySectionList = surveySectionRepository
				.findByCommunityIdAndSurveyIdAndLanguageIdOrderBySequenceIdAsc(cloneSurveyList.getCommunityId(),
						cloneSurveyList.getSurveyId(), cloneMultipleSurveyRequest.getLanguageId());

		for (SurveySection surveySection : surveySectionList) {

			Long sectionSequenceId = surveySectionRepository.countByCommunityIdAndSurveyIdAndLanguageId(
					cloneMultipleSurveyRequest.getTargetCommunityId(), clonedSurveyId,
					cloneMultipleSurveyRequest.getLanguageId());

			Long clonedSectionId = SequenceGenerator.generateSequence(SurveySection.SURVEY_SECTION_ID_SEQUENCE_NAME);

			SurveySection clonedSurveySection = new SurveySection(
					SequenceGenerator.generateSequence(SurveySection.SEQUENCE_NAME),
					cloneMultipleSurveyRequest.getTargetCommunityId(), clonedSectionId,
					cloneMultipleSurveyRequest.getLanguageId(), clonedSurveyId, surveySection.getName(),
					surveySection.getDescription(), surveySection.getIsActive(), (sectionSequenceId + 1l),null,surveySection.getSectionScoreFlag());
			clonedSurveySection.setCreatedDate(CommonUtils.getCurrentDate());
			// Delete data from Cache
			redisKeyUtils.deleteDataFromCache(clonedSurveySection.getCommunityId(),RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY,MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID);
			surveySectionRepository.save(clonedSurveySection);

			cloneAllSectionQuestions(cloneMultipleSurveyRequest, cloneSurveyList, clonedSurveyId, surveySection,
					clonedSectionId);
		}
	}

	private void cloneAllSectionQuestions(CloneMultipleSurveyRequest cloneMultipleSurveyRequest,
			CloneSurveyList cloneSurveyList, Long clonedSurveyId, SurveySection surveySection, Long clonedSectionId)
			throws ParseException {
		
		List<SurveySectionQuestions> surveySectionQuestionsList = surveySectionQuestionsRepository
				.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdOrderBySequenceIdAsc(
						cloneSurveyList.getCommunityId(), cloneSurveyList.getSurveyId(),
						surveySection.getSectionId(), cloneMultipleSurveyRequest.getLanguageId());

		for (SurveySectionQuestions surveySectionQuestions : surveySectionQuestionsList) {

			Long sectionQuestionSequenceId = surveySectionQuestionsRepository
					.countByCommunityIdAndSurveyIdAndSectionIdAndLanguageId(
							cloneMultipleSurveyRequest.getTargetCommunityId(), clonedSurveyId, clonedSectionId,
							cloneMultipleSurveyRequest.getLanguageId());

			Long clonedSurveySectionQuestionId = SequenceGenerator
					.generateSequence(SurveySectionQuestions.SURVEY_SECTION_QUESTIONS_ID_SEQUENCE_NAME);

			SurveySectionQuestions clonedSurveySectionQuestions = new SurveySectionQuestions(
					SequenceGenerator.generateSequence(SurveySectionQuestions.SEQUENCE_NAME),
					cloneMultipleSurveyRequest.getTargetCommunityId(), clonedSurveySectionQuestionId,
					cloneMultipleSurveyRequest.getLanguageId(), clonedSurveyId, clonedSectionId,
					surveySectionQuestions.getTitle(), surveySectionQuestions.getDescription(),
					surveySectionQuestions.getQuestion(), surveySectionQuestions.getType(),
					surveySectionQuestions.getOptionMap(),surveySectionQuestions.getHiddenOptions(), surveySectionQuestions.getIsMandatory(),
					surveySectionQuestions.getIsActive(), (sectionQuestionSequenceId + 1l));

			clonedSurveySectionQuestions.setCreatedDate(CommonUtils.getCurrentDate());

			// Remove Data From Cache
			redisKeyUtils.deleteDataFromCache(clonedSurveySectionQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

			surveySectionQuestionsRepository.save(clonedSurveySectionQuestions);

			cloneAllSubquestions(cloneMultipleSurveyRequest, surveySectionQuestions, clonedSurveySectionQuestionId);
		}
	}

	private void cloneAllSubquestions(CloneMultipleSurveyRequest cloneMultipleSurveyRequest,
			SurveySectionQuestions surveySectionQuestions, Long clonedSurveySectionQuestionId) throws ParseException {
		List<SurveyDependentQuestions> surveyDependentQuestionsList = surveyDependentQuestionsRepository
				.findByQuestionIdAndLanguageId(surveySectionQuestions.getSurveySectionQuestionId(),
						surveySectionQuestions.getLanguageId());

		for (SurveyDependentQuestions surveyDependentQuestions : surveyDependentQuestionsList) {

			if (surveyDependentQuestions.getDependentSubQuestionId() == null
					|| (surveyDependentQuestions.getDependentSubQuestionId() != null
							&& surveyDependentQuestions.getDependentSubQuestionId().intValue() == 0)) {

				Long subQuestionId = SequenceGenerator
						.generateSequence(SurveyDependentQuestions.SURVEY_SUBQUESTIONS_ID_SEQUENCE_NAME);

				SurveyDependentQuestions clonedSurveyDependentQuestions = new SurveyDependentQuestions(
						SequenceGenerator.generateSequence(SurveyDependentQuestions.SEQUENCE_NAME),
						cloneMultipleSurveyRequest.getLanguageId(), clonedSurveySectionQuestionId,
						subQuestionId, 0l, surveyDependentQuestions.getTitle(),
						surveyDependentQuestions.getSelectedOption(), surveyDependentQuestions.getQuestion(),
						surveyDependentQuestions.getType(), surveyDependentQuestions.getOptionMap(),
						surveyDependentQuestions.getHiddenOptions(),
						surveyDependentQuestions.getOptionWeightageMap()!=null?surveyDependentQuestions.getOptionWeightageMap():null,
						surveyDependentQuestions.getIsMandatory(), surveyDependentQuestions.getIsActive(),
						surveyDependentQuestions.getSequenceId(),null,cloneMultipleSurveyRequest.getTargetCommunityId(),
						surveyDependentQuestions.getQuestionIndicator()!=null?surveyDependentQuestions.getQuestionIndicator():null,null,surveyDependentQuestions.getImageTags(),null,null,null,null,null ,surveyDependentQuestions.getIsVisibleforApp() );
				clonedSurveyDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());

				// Remove Data From Cache
				redisKeyUtils.deleteDataFromCache(clonedSurveyDependentQuestions.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);

				surveyDependentQuestionsRepository.save(clonedSurveyDependentQuestions);

				childQuestionsCloning(surveyDependentQuestions, subQuestionId, clonedSurveySectionQuestionId,cloneMultipleSurveyRequest.getTargetCommunityId());

			}
		}

	}
	

	@Override
	public List<SurveySectionQuestions> getSurveySectionQuestionsBySurvey(
			Long surveyId) {
	
		logger.info("SurveyServiceImpl - Inside getSurveySectionQuestionsById method");

		return	surveySectionQuestionsRepository
					.findBysurveyIdOrderByIdAsc(
							surveyId
							);


	}

	@Override
	public GetQuestionsBySurveyAndSectionIdForAllLanguageResponse getQuestionsBySurveyAndSectionIdForAllLanguage(
			@Valid GetQuestionsBySurveyAndSectionIdForAllLanguageRequest getQuestionsBySurveyAndSectionIdForAllLanguageRequest,
			UserDTO userDTO) {
		logger.info("SurveyServiceImpl - Inside getQuestionsBySurveyAndSectionIdForAllLanguage method");
		GetQuestionsBySurveyAndSectionIdForAllLanguageResponse responseObject = new GetQuestionsBySurveyAndSectionIdForAllLanguageResponse();
		JSONObject surveyQuestionObject = new JSONObject();
		JSONObject questionObject = new JSONObject();
		JSONArray surveyQuestionArray = new JSONArray();
		try {
			List<SurveySectionQuestions> surveySectionQuestionsList = surveySectionQuestionsRepository
						.findByCommunityIdAndSurveyIdAndSectionIdAndIsActiveTrue(
								getQuestionsBySurveyAndSectionIdForAllLanguageRequest.getCommunityId(),
								getQuestionsBySurveyAndSectionIdForAllLanguageRequest.getSurveyId(),
								getQuestionsBySurveyAndSectionIdForAllLanguageRequest.getSectionId());
				for (SurveySectionQuestions aSurveySectionQuestionsList : surveySectionQuestionsList) {
					
					if(surveyQuestionObject.containsKey(String.valueOf(aSurveySectionQuestionsList.getSurveySectionQuestionId()))){
						surveyQuestionArray = surveyQuestionObject.getJSONArray(String.valueOf(aSurveySectionQuestionsList.getSurveySectionQuestionId()));
						questionObject = new JSONObject();
						questionObject.put("id", aSurveySectionQuestionsList.getId());
						questionObject.put("questionId", aSurveySectionQuestionsList.getSurveySectionQuestionId());
						questionObject.put("surveyId", aSurveySectionQuestionsList.getSurveyId());
						questionObject.put("sectionId", aSurveySectionQuestionsList.getSectionId());
						questionObject.put("languageId", aSurveySectionQuestionsList.getLanguageId());
						questionObject.put("title", aSurveySectionQuestionsList.getTitle());
						questionObject.put("description", aSurveySectionQuestionsList.getDescription());
						questionObject.put("question", aSurveySectionQuestionsList.getQuestion());
						questionObject.put("type", aSurveySectionQuestionsList.getType());
						questionObject.put("optionMap", aSurveySectionQuestionsList.getOptionMap() != null ? aSurveySectionQuestionsList.getOptionMap() : null);
						questionObject.put("hiddenOptions", aSurveySectionQuestionsList.getHiddenOptions() != null ? aSurveySectionQuestionsList.getHiddenOptions() : null);
						questionObject.put("optionWeightageMap",aSurveySectionQuestionsList.getOptionWeightageMap() != null ? aSurveySectionQuestionsList.getOptionWeightageMap() : null );
						questionObject.put("isMandatory", aSurveySectionQuestionsList.getIsMandatory());
						questionObject.put("sequenceId", aSurveySectionQuestionsList.getSequenceId());
						questionObject.put("dependentQuestions", aSurveySectionQuestionsList.getDependentQuestion()!= null ? aSurveySectionQuestionsList.getDependentQuestion() : null);
						questionObject.put("dependentOptions", aSurveySectionQuestionsList.getDependentOption() != null ? aSurveySectionQuestionsList.getDependentOption() : null);
						questionObject.put("questionIndicator", aSurveySectionQuestionsList.getQuestionIndicator()!=null?aSurveySectionQuestionsList.getQuestionIndicator():null);
						questionObject.put("commonIdentifier", aSurveySectionQuestionsList.getCommonIdentifier()!=null?aSurveySectionQuestionsList.getCommonIdentifier():null);
						questionObject.put("chartTitle", aSurveySectionQuestionsList.getChartTitle()!=null?aSurveySectionQuestionsList.getChartTitle():null);
						questionObject.put("isVisibleforApp", aSurveySectionQuestionsList.getIsVisibleforApp());
					}
					else {
						surveyQuestionArray = new JSONArray();
						questionObject = new JSONObject();
						questionObject.put("id", aSurveySectionQuestionsList.getId());
						questionObject.put("questionId", aSurveySectionQuestionsList.getSurveySectionQuestionId());
						questionObject.put("surveyId", aSurveySectionQuestionsList.getSurveyId());
						questionObject.put("sectionId", aSurveySectionQuestionsList.getSectionId());
						questionObject.put("languageId", aSurveySectionQuestionsList.getLanguageId());
						questionObject.put("title", aSurveySectionQuestionsList.getTitle());
						questionObject.put("description", aSurveySectionQuestionsList.getDescription());
						questionObject.put("question", aSurveySectionQuestionsList.getQuestion());
						questionObject.put("type", aSurveySectionQuestionsList.getType());
						questionObject.put("optionMap", aSurveySectionQuestionsList.getOptionMap() != null ? aSurveySectionQuestionsList.getOptionMap() : null);
						questionObject.put("hiddenOptions", aSurveySectionQuestionsList.getHiddenOptions() != null ? aSurveySectionQuestionsList.getHiddenOptions() : null);
						questionObject.put("optionWeightageMap",aSurveySectionQuestionsList.getOptionWeightageMap() != null ? aSurveySectionQuestionsList.getOptionWeightageMap() : null );
						questionObject.put("isMandatory", aSurveySectionQuestionsList.getIsMandatory());
						questionObject.put("sequenceId", aSurveySectionQuestionsList.getSequenceId());
						questionObject.put("dependentQuestions", aSurveySectionQuestionsList.getDependentQuestion()!= null ? aSurveySectionQuestionsList.getDependentQuestion() : null);
						questionObject.put("dependentOptions", aSurveySectionQuestionsList.getDependentOption() != null ? aSurveySectionQuestionsList.getDependentOption() : null);
						questionObject.put("questionIndicator", aSurveySectionQuestionsList.getQuestionIndicator()!=null?aSurveySectionQuestionsList.getQuestionIndicator():null);
						questionObject.put("commonIdentifier", aSurveySectionQuestionsList.getCommonIdentifier()!=null?aSurveySectionQuestionsList.getCommonIdentifier():null);
						questionObject.put("chartTitle", aSurveySectionQuestionsList.getChartTitle()!=null?aSurveySectionQuestionsList.getChartTitle():null);
						questionObject.put("isVisibleforApp", aSurveySectionQuestionsList.getIsVisibleforApp());

					}
					surveyQuestionArray.add(questionObject);
					surveyQuestionObject.put(String.valueOf(aSurveySectionQuestionsList.getSurveySectionQuestionId()), surveyQuestionArray);
				}
				responseObject.setResponseObject(surveyQuestionObject);		
		
				return 	responseObject;	
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override

	public List<SurveySectionQuestions> getSurveySectionQuestionsByService(Long sectionId) {

		logger.info("SurveyServiceImpl - Inside getSurveySectionQuestionsById method");

		return surveySectionQuestionsRepository.findBySectionId(sectionId).stream().limit(4).limit(1)
				.collect(Collectors.toList());

	}

	/*
	 * Archive master surveys
	 */
	@Override
    public void archiveMasterSurveys(List<Long> surveysIds) {
		logger.info("SurveyServiceImpl - Inside deleteAllMasterSurveys method");
		// archive master survey
		List<MasterSurvey> masterSurveys = masterSurveyRepository.findBySurveyIdIn(surveysIds);
		masterSurveys.forEach(survey->{
			// Delete data from redis
            redisKeyUtils.deleteDataFromCache(survey.getCommunityId(),RedisKeyUtils.MASTER_SURVEY_KEY, RedisKeyUtils.MASTER_SURVEY_KEY);
			survey.setManagingStatus("archived");survey.setIsActive(Boolean.FALSE);
		});
		masterSurveyRepository.saveAll(masterSurveys);
        // archive survey sections
		List<SurveySection> surveySecions = surveySectionRepository.findBySurveyIdIn(surveysIds);
		surveySecions.forEach(surveySecion->
		{
			// Delete data from Cache
			redisKeyUtils.deleteDataFromCache(surveySecion.getCommunityId(),RedisKeyUtils.SECTION_BY_SURVEY_ID_KEY,MongoDBUtils.CLEAR_GET_SECTION_BY_SURVEY_ID);
			surveySecion.setManagingStatus("archived");surveySecion.setIsActive(Boolean.FALSE);
		});
		surveySectionRepository.saveAll(surveySecions);
        // get survey question ids 
        List<Long> questionIds = new ArrayList<Long>();
        // change the status of transaction data
        List<CaseSetSurvey> surveys = new ArrayList<CaseSetSurvey>();
        for(Long surveyId:surveysIds) {
        	List<SurveySectionQuestions> surveySectionQuestions = surveySectionQuestionsRepository.findBySurveyId(surveyId);
        	surveySectionQuestions.forEach(surveySectionQt->{questionIds.add(surveySectionQt.getSurveySectionQuestionId());});
        	// collect all surveys
        	List<CaseSetSurvey> tempSurveys = caseSetSurveyRepository.findBySurveyId(surveyId);
        	if(tempSurveys!=null && tempSurveys.size()>0)
        	surveys.addAll(tempSurveys);
        }
        //archive survey section questions
        List<SurveySectionQuestions> surveySecionQuestions = surveySectionQuestionsRepository.findBySurveyIdIn(surveysIds);
        surveySecionQuestions.forEach(surveySecionQuestion->{
			surveySecionQuestion.setManagingStatus("archived");surveySecionQuestion.setIsActive(Boolean.FALSE);
			// Remove Data From Cache
			redisKeyUtils.deleteDataFromCache(surveySecionQuestion.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);
		});
        surveySectionQuestionsRepository.saveAll(surveySecionQuestions);
        //archive survey dependent questions
        List<SurveyDependentQuestions> dependentQuestions = surveyDependentQuestionsRepository.findByQuestionIdIn(surveysIds);
        dependentQuestions.forEach(surveySecionQuestion->{surveySecionQuestion.setManagingStatus("archived");surveySecionQuestion.setIsActive(Boolean.FALSE);
			// Remove Data From Cache
			redisKeyUtils.deleteDataFromCache(surveySecionQuestion.getCommunityId(),RedisKeyUtils.SURVEY_SECTION_QUESTION_BY_SECTION_ID_KEY,MongoDBUtils.CLEAR_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);
		});
        surveyDependentQuestionsRepository.saveAll(dependentQuestions);
       
       
        surveys.forEach(survey->{survey.setManagingStatus("archived");survey.setIsActive(Boolean.FALSE);});
        // Update survey active status
        caseSetSurveyRepository.saveAll(surveys);
        
    }

	@Override
	public List<GetMultipleSectionsWithQueResponseBySurveyIdResponse> getMultipleSectionsWithQueResponseBySurveyId(
			@Valid GetMultipleSectionsWithQueResponseBySurveyIdRequest getMultipleSectionsWithQueResponseBySurveyIdRequest,
			UserDTO userDTO) {
		logger.info("SurveyServiceImpl - Inside getMultipleSectionsWithQueResponseBySurveyId method");
		List<GetMultipleSectionsWithQueResponseBySurveyIdResponse> responseDataList = new ArrayList<GetMultipleSectionsWithQueResponseBySurveyIdResponse>();
		try {
			List<SurveySection> surveySectionList = new ArrayList<SurveySection>();
			List<SurveySectionQuestions> surveySectionQuestionsList = new ArrayList<SurveySectionQuestions>();
			List<GetSurveySectionQuestionsBySectionIdResponse> getSurveySectionQuestionsBySectionIdResponse = new ArrayList<GetSurveySectionQuestionsBySectionIdResponse>();
			
			if(getMultipleSectionsWithQueResponseBySurveyIdRequest.getCommunityId() != null && 
					!getMultipleSectionsWithQueResponseBySurveyIdRequest.getSurveyId().equals(0L) && 
					!getMultipleSectionsWithQueResponseBySurveyIdRequest.getLanguageId().equals(0L)) {
				if (getMultipleSectionsWithQueResponseBySurveyIdRequest.getType() != null
						&& "dashboard".equalsIgnoreCase(getMultipleSectionsWithQueResponseBySurveyIdRequest.getType())) {
					surveySectionList = surveySectionRepository
							.findByCommunityIdAndSurveyIdAndLanguageIdOrderBySequenceIdAsc(
									getMultipleSectionsWithQueResponseBySurveyIdRequest.getCommunityId(), getMultipleSectionsWithQueResponseBySurveyIdRequest.getSurveyId(),
									getMultipleSectionsWithQueResponseBySurveyIdRequest.getLanguageId());
					for(SurveySection surveySection : surveySectionList) {
						surveySectionQuestionsList = surveySectionQuestionsRepository
								.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
										surveySection.getCommunityId(),
										surveySection.getSurveyId(),
										surveySection.getSectionId(),
										surveySection.getLanguageId());
						
						if (Objects.nonNull(surveySectionQuestionsList) && surveySectionQuestionsList.size() > 0) {
							getSurveySectionQuestionsBySectionIdResponse= getSurveyQuestionnaire(surveySectionQuestionsList.stream()
									.map(SurveySectionQuestions::getSurveySectionQuestionsDTO).collect(Collectors.toList()),getMultipleSectionsWithQueResponseBySurveyIdRequest.getType());
						}
						if(Objects.nonNull(getSurveySectionQuestionsBySectionIdResponse) && getSurveySectionQuestionsBySectionIdResponse.size()>0) {
							for (GetSurveySectionQuestionsBySectionIdResponse aGetSurveySectionQuestionsBySectionIdResponse : getSurveySectionQuestionsBySectionIdResponse) {
								GetMultipleSectionsWithQueResponseBySurveyIdResponse getMultipleSectionsWithQueResponseBySurveyIdResponse = new GetMultipleSectionsWithQueResponseBySurveyIdResponse();
								getMultipleSectionsWithQueResponseBySurveyIdResponse.setCommunityId(aGetSurveySectionQuestionsBySectionIdResponse.getCommunityId());
								getMultipleSectionsWithQueResponseBySurveyIdResponse.setSurveyId(aGetSurveySectionQuestionsBySectionIdResponse.getSurveyId());
								getMultipleSectionsWithQueResponseBySurveyIdResponse.setLanguageId(aGetSurveySectionQuestionsBySectionIdResponse.getLanguageId());
								getMultipleSectionsWithQueResponseBySurveyIdResponse.setSectionId(aGetSurveySectionQuestionsBySectionIdResponse.getSectionId());
								getMultipleSectionsWithQueResponseBySurveyIdResponse.setSectionName(surveySection.getName() != null ? surveySection.getName() : "");
								getMultipleSectionsWithQueResponseBySurveyIdResponse.setQuestionnaire(aGetSurveySectionQuestionsBySectionIdResponse.getQuestionnaire());
								responseDataList.add(getMultipleSectionsWithQueResponseBySurveyIdResponse);
							}
						}
					}
					
					
				} else {
					surveySectionList = surveySectionRepository
							.findByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
									getMultipleSectionsWithQueResponseBySurveyIdRequest.getCommunityId(), getMultipleSectionsWithQueResponseBySurveyIdRequest.getSurveyId(),
									getMultipleSectionsWithQueResponseBySurveyIdRequest.getLanguageId());
					
					for(SurveySection surveySection : surveySectionList) {
						surveySectionQuestionsList = surveySectionQuestionsRepository
								.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
										surveySection.getCommunityId(),
										surveySection.getSurveyId(),
										surveySection.getSectionId(),
										surveySection.getLanguageId());
						
						if (Objects.nonNull(surveySectionQuestionsList) && surveySectionQuestionsList.size() > 0) {
							getSurveySectionQuestionsBySectionIdResponse= getSurveyQuestionnaire(surveySectionQuestionsList.stream()
									.map(SurveySectionQuestions::getSurveySectionQuestionsDTO).collect(Collectors.toList()),getMultipleSectionsWithQueResponseBySurveyIdRequest.getType());
						}
						List<SurveyQuestionnaireResponse> surveySectionQuesList=new ArrayList<SurveyQuestionnaireResponse>();
						GetMultipleSectionsWithQueResponseBySurveyIdResponse getMultipleSectionsWithQueResponseBySurveyIdResponse = new GetMultipleSectionsWithQueResponseBySurveyIdResponse();
						getMultipleSectionsWithQueResponseBySurveyIdResponse.setCommunityId(surveySection.getCommunityId());
						getMultipleSectionsWithQueResponseBySurveyIdResponse.setSurveyId(surveySection.getSurveyId());
						getMultipleSectionsWithQueResponseBySurveyIdResponse.setLanguageId(surveySection.getLanguageId());
						getMultipleSectionsWithQueResponseBySurveyIdResponse.setSectionId(surveySection.getSectionId());
						getMultipleSectionsWithQueResponseBySurveyIdResponse.setSectionName(surveySection.getName() != null ? surveySection.getName() : "");
						if(Objects.nonNull(getSurveySectionQuestionsBySectionIdResponse) && getSurveySectionQuestionsBySectionIdResponse.size()>0) {
							for (GetSurveySectionQuestionsBySectionIdResponse aGetSurveySectionQuestionsBySectionIdResponse : getSurveySectionQuestionsBySectionIdResponse) {
								surveySectionQuesList.addAll(aGetSurveySectionQuestionsBySectionIdResponse.getQuestionnaire());								/*
								 * getMultipleSectionsWithQueResponseBySurveyIdResponse.setCommunityId(
								 * getSurveySectionQuestionsBySectionIdResponse.get(b).getCommunityId());
								 * getMultipleSectionsWithQueResponseBySurveyIdResponse.setSurveyId(
								 * getSurveySectionQuestionsBySectionIdResponse.get(b).getSurveyId());
								 * getMultipleSectionsWithQueResponseBySurveyIdResponse.setLanguageId(
								 * getSurveySectionQuestionsBySectionIdResponse.get(b).getLanguageId());
								 * getMultipleSectionsWithQueResponseBySurveyIdResponse.setSectionId(
								 * getSurveySectionQuestionsBySectionIdResponse.get(b).getSectionId());
								 * getMultipleSectionsWithQueResponseBySurveyIdResponse.setSectionName(
								 * surveySection.getName() != null ? surveySection.getName() : "");
								 */
									}
							getMultipleSectionsWithQueResponseBySurveyIdResponse.setQuestionnaire(surveySectionQuesList);
							responseDataList.add(getMultipleSectionsWithQueResponseBySurveyIdResponse);

						}
					}
				}
				return responseDataList;
			}
			
			throw new NotFoundException(ErrorMessages.SURVEY_SECTION_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	
	@Override
	public List<MasterSurvey> getSurveysByCommunityIdAndLanguage(String communityId, Long languageId) {
		return masterSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(communityId, languageId);
	}

	@Override
	public List<SurveySection> getSurveySectionBySurveyWithLang(String communityId, Long languageId,
			Long surveyId) {

		logger.info("SurveyServiceImpl - Inside getSurveySectionQuestionsBySurveyWithLang method");

		return surveySectionRepository.findByCommunityIdAndLanguageIdAndSurveyIdAndIsActiveTrue(communityId,languageId,
				surveyId);

	}

	@Override
	public String addSurveysAndQuestionsByJsonFile(MultipartFile file,String communityId,Long surveyId,
			UserDTO userDTO) {
		logger.info("SurveyServiceImpl - Inside addSurveysAndQuestionsByJsonFile method");
		try {
			if(surveyId != null) {
				List<Long> surveyIds = new ArrayList<>();
				surveyIds.add(surveyId);
				surveySectionQuestionsRepository.deleteBySurveyIdIn(surveyIds);
				surveySectionRepository.deleteBySurveyIdIn(surveyIds);
				masterSurveyRepository.deleteBySurveyIdIn(surveyIds);
				
				String fileUploadPath = odkJSONUploadPath;
				
				file.transferTo(new File(fileUploadPath+file.getOriginalFilename()));
				
				File uploadfileObj = new File(fileUploadPath + file.getOriginalFilename());
				
				logger.info(uploadfileObj.getPath());
				
				new PermissionConfig(uploadfileObj.getPath());
				
				BulkAddSurveyRequest bulkAddSurveyRequest = new BulkAddSurveyRequest();
				bulkAddSurveyRequest.setCommunityId(communityId);
				List<SurveyList> surveyList = getSurveyListByJSONFile(uploadfileObj.getPath());
				bulkAddSurveyRequest.setSurveyList(surveyList);
				addSurveysInBulk(bulkAddSurveyRequest, userDTO);
			}
			else{
				String fileUploadPath = odkJSONUploadPath;
				
				file.transferTo(new File(fileUploadPath+file.getOriginalFilename()));
				
				File uploadfileObj = new File(fileUploadPath + file.getOriginalFilename());
				
				logger.info(uploadfileObj.getPath());
				
				new PermissionConfig(uploadfileObj.getPath());
				
				BulkAddSurveyRequest bulkAddSurveyRequest = new BulkAddSurveyRequest();
				bulkAddSurveyRequest.setCommunityId(communityId);
				List<SurveyList> surveyList = getSurveyListByJSONFile(uploadfileObj.getPath());
				bulkAddSurveyRequest.setSurveyList(surveyList);
				addSurveysInBulk(bulkAddSurveyRequest, userDTO);
			}
			return DashboardMessages.MSG_FILE_UPLOAD;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<SurveyList> getSurveyListByJSONFile(String jsonFilePath) {
		List<SurveyList> surveyList = new ArrayList<SurveyList>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			JSONObject jsonObject = mapper.readValue(Path.of(jsonFilePath).toFile(),JSONObject.class);
			SurveyDetails surveyDetails = new SurveyDetails();
			SectionDetails sectionDetails = new SectionDetails();
			SurveyQuestionnaireRequest surveyQuestionnaireRequest = new SurveyQuestionnaireRequest();
			SurveySectionQuestionsList surveySectionQuestionsList = new SurveySectionQuestionsList();
			SectionList sectionDataList = new SectionList();
			SurveyList surveyDataList= new SurveyList();
			List<SurveyQuestionnaireRequest> surveyQuestionnaireRequestList = new ArrayList<SurveyQuestionnaireRequest>();
			List<SectionDetails> sectionDetailsList = new ArrayList<SectionDetails>();
			List<SurveyDetails> surveyDetailsList = new ArrayList<SurveyDetails>();
			List<SurveySectionQuestionsList> surveySectionQuestionsDataList = new ArrayList<SurveySectionQuestionsList>();
			List<SectionList> sectionList = new ArrayList<SectionList>();
			if (jsonObject != null && jsonObject.size() > 0) {
				logger.info("JSON File Import Starts");
				JSONObject specificationObject = (JSONObject) jsonObject.get("specification");
				logger.info("Survey Part Start");
				//survey part begins
				if (specificationObject != null && specificationObject.size() > 0) {
					JSONObject settingsObject = (JSONObject) specificationObject.get("settings");
					if (settingsObject != null && settingsObject.size() > 0) {
						JSONObject survey = (JSONObject) settingsObject.get("survey");
						if (survey != null && survey.size() > 0) {
							JSONObject surveyDisplayObject = (JSONObject) survey.get("display");
							if (surveyDisplayObject != null && surveyDisplayObject.size() > 0) {
								JSONObject surveyDisplayTitleObject = (JSONObject) surveyDisplayObject.get("title");
								if (surveyDisplayTitleObject != null && surveyDisplayTitleObject.size() > 0) {
									try {
										JSONObject surveyDisplayTitleTextObject = (JSONObject) surveyDisplayTitleObject.get("text");
										String surveyName = surveyDisplayTitleTextObject.getString("default");
										surveyDetails = new SurveyDetails();
										surveyDetails.setName(surveyName);
										surveyDetails.setChannelType("ODK");
										surveyDetails.setIsSectionEnabled(true);
										surveyDetails.setLanguageId(1l);
										surveyDetails.setStatus("DRAFT");
										logger.info("Survey Name:"+surveyName);
										surveyDetailsList.add(surveyDetails);
									} catch (Exception e) {
										String surveyName = surveyDisplayTitleObject.getString("text");
										surveyDetails = new SurveyDetails();
										surveyDetails.setName(surveyName);
										surveyDetails.setChannelType("ODK");
										surveyDetails.setIsSectionEnabled(true);
										surveyDetails.setLanguageId(1l);
										surveyDetails.setStatus("DRAFT");
										logger.info("Survey Name:"+surveyName);
										surveyDetailsList.add(surveyDetails);
									}
									
								}
							}
						}
					}
					
					logger.info("Survey Details Added In List");
					logger.info("Survey Part End");
					//survey part end
					logger.info("Choice Name Part Start For Radio and Multi Select Section");
					// for checkbox and radio type questions start
					
					JSONObject choicesObject = (JSONObject) specificationObject.get("choices");
					JSONArray choiceNameArray = new JSONArray();
					Map<String,List<String>> mapOfChoiceObject = new HashMap<String,List<String>>();
					List<String> optionValues = new ArrayList<String>();
					Iterator <String> listOfChoiceNames = choicesObject.keys();
					
					while (listOfChoiceNames.hasNext()) {
						String key = listOfChoiceNames.next();
						choiceNameArray = choicesObject.getJSONArray(key);	
						optionValues = new ArrayList<String>();
						for(int b=0;b<choiceNameArray.size();b++) {
							 JSONObject sectionObject = choiceNameArray.getJSONObject(b);
							 try {
								 optionValues.add(sectionObject.getJSONObject("display").getJSONObject("title").getJSONObject("text").getString("default"));
							} catch (Exception e) {
								optionValues.add(sectionObject.getJSONObject("display").getJSONObject("title").getString("text"));
							}
							 mapOfChoiceObject.put(key, optionValues);
						}
						
					}
					logger.info("Map added For MultiSelect");
					logger.info("Choice Name Part End For Radio and Multi Select Section");
					// for checkbox and radio type questions end
					
					logger.info("Survey Section Part Start");
					
					//section part begins
					JSONArray sectionObjectArray = new JSONArray();
					JSONObject sectionObjectList = (JSONObject) specificationObject.get("sections");
					if (sectionObjectList != null && sectionObjectList.size() > 0) {
						Iterator <String> listOfSectionNames = sectionObjectList.keys();
						do {
							String sectionName = listOfSectionNames.next();
							if(!"survey".equalsIgnoreCase(sectionName) && !"initial".equalsIgnoreCase(sectionName)) {
								sectionObjectArray.add(sectionObjectList.get(sectionName));
							}
						}while (listOfSectionNames.hasNext());
						for(int i=0;i<sectionObjectArray.size();i++) {
							 JSONObject sectionObject = sectionObjectArray.getJSONObject(i);
								sectionDetails = new SectionDetails();
								sectionDetailsList = new ArrayList<SectionDetails>();
								sectionDetails.setName(sectionObject.getString("section_name"));
								sectionDetails.setLanguageId(1l);
								logger.info("Survey Section Name:"+sectionDetails.getName());
								sectionDetailsList.add(sectionDetails);
								
								JSONArray sectionQuestionArray = sectionObjectArray.getJSONObject(i).getJSONArray("prompts");
								
								logger.info("Survey Section Question Addition Part Start");
								
								//survey section question logic start
								for(int j=0;j<sectionQuestionArray.size();j++) {
									Boolean flag = false;
									JSONObject promptsObject = sectionQuestionArray.getJSONObject(j);
									try {
										if("Integer".equalsIgnoreCase(promptsObject.getString("type")) || "Number".equalsIgnoreCase(promptsObject.getString("type")) ||  
												"String".equalsIgnoreCase(promptsObject.getString("type")) || "Text".equalsIgnoreCase(promptsObject.getString("type")) ||
												"select_one".equalsIgnoreCase(promptsObject.getString("type")) || "select_multiple".equalsIgnoreCase(promptsObject.getString("type"))) {
												surveyQuestionnaireRequest = new SurveyQuestionnaireRequest();
												surveyQuestionnaireRequestList = new ArrayList<SurveyQuestionnaireRequest>();
												try {
													surveyQuestionnaireRequest.setTitle(promptsObject.getJSONObject("display").getJSONObject("prompt").getJSONObject("text").getString("default"));
													surveyQuestionnaireRequest.setQuestion(promptsObject.getJSONObject("display").getJSONObject("prompt").getJSONObject("text").getString("default"));
												} catch (Exception e) {
													surveyQuestionnaireRequest.setTitle(promptsObject.getJSONObject("display").getJSONObject("prompt").getString("text"));
													surveyQuestionnaireRequest.setQuestion(promptsObject.getJSONObject("display").getJSONObject("prompt").getString("text"));
												}
												
												surveyQuestionnaireRequest.setLanguageId(1l);
												if("Integer".equalsIgnoreCase(promptsObject.getString("type")) || "Number".equalsIgnoreCase(promptsObject.getString("type")))
													surveyQuestionnaireRequest.setType("Number");
												else if("String".equalsIgnoreCase(promptsObject.getString("type")) || "Text".equalsIgnoreCase(promptsObject.getString("type")))
													surveyQuestionnaireRequest.setType("Text");
												else if("select_one".equalsIgnoreCase(promptsObject.getString("type")) && "".equalsIgnoreCase(promptsObject.getString("appearance")))
													surveyQuestionnaireRequest.setType("Radio");
												else if("select_one".equalsIgnoreCase(promptsObject.getString("type")) && "minimal".equalsIgnoreCase(promptsObject.getString("appearance")))
													surveyQuestionnaireRequest.setType("Dropdown");
												else if("select_multiple".equalsIgnoreCase(promptsObject.getString("type")))
													surveyQuestionnaireRequest.setType("Checkbox");
												
												
												if("select_one".equalsIgnoreCase(promptsObject.getString("type"))) {
													Map<String,String> choiceObjectMap = new HashMap<String,String>();
													for(int r=0;r<mapOfChoiceObject.get(promptsObject.getString("values_list")).size();r++){
														choiceObjectMap.put(String.valueOf(r+1), String.valueOf(mapOfChoiceObject.get(promptsObject.getString("values_list")).get(r)));
													}
													surveyQuestionnaireRequest.setOptionMap(choiceObjectMap);
												}
												else if("select_multiple".equalsIgnoreCase(promptsObject.getString("type"))) {
													Map<String,String> choiceObjectMap = new HashMap<String,String>();
													for(int r=0;r<mapOfChoiceObject.get(promptsObject.getString("values_list")).size();r++){
														choiceObjectMap.put(String.valueOf(r+1), String.valueOf(mapOfChoiceObject.get(promptsObject.getString("values_list")).get(r)));
													}
													surveyQuestionnaireRequest.setOptionMap(choiceObjectMap);
												}
												try {
													surveyQuestionnaireRequest.setIsMandatory(promptsObject.getBoolean("required"));
												} catch (Exception e) {
													surveyQuestionnaireRequest.setIsMandatory(false);
												}
												logger.info("Survey Section Question Name:"+surveyQuestionnaireRequest.getQuestion());
												surveyQuestionnaireRequestList.add(surveyQuestionnaireRequest);
												flag = true;
										}
									} catch (Exception e) {
										
									}
									
								if(flag) {
									surveySectionQuestionsList = new SurveySectionQuestionsList();
									surveySectionQuestionsList.setSurveyQuestionnaireList(surveyQuestionnaireRequestList);
									surveySectionQuestionsDataList.add(surveySectionQuestionsList);	
								}
								
							}
								sectionDataList = new SectionList();
								sectionDataList.setSectionDetailsList(sectionDetailsList);
								sectionDataList.setSectionQuestionsList(surveySectionQuestionsDataList);
								sectionList.add(sectionDataList);
								logger.info("Survey Section List Size:"+sectionDetailsList.size());
								logger.info("Survey Section Question List Size:"+surveySectionQuestionsDataList.size());
								surveySectionQuestionsDataList = new ArrayList<SurveySectionQuestionsList>();
								
						}
						logger.info("Survey Section Question Addition Part End");
					}
					
					logger.info("Survey Section Part End");
					//section part end
					
					surveyDataList= new SurveyList();
					surveyDataList.setSurveyDetailsList(surveyDetailsList);
					surveyDataList.setSectionList(sectionList);
					
					surveyList.add(surveyDataList);
					
					logger.info("Survey List Bulk Insert Part Start");
				}
			}
		}
	    catch(Exception ex) {
	    	ex.printStackTrace();
	    }
		return surveyList;
	}
	
	@Override
	public String setConfiguarationForSurvey(
			@Valid SetConfiguarationForSurveyRequest setConfiguarationForSurveyRequest, UserDTO userDTO) {
		logger.info("SurveyServiceImpl - Inside setConfiguarationForSurvey method");

		try {

			MasterSurvey masterSurvey = new MasterSurvey();

			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			for (int i = 0; i < setConfiguarationForSurveyRequest.getSurveyIds().size(); i++) {

				if (setConfiguarationForSurveyRequest.getLanguageId() != null) {
					masterSurvey = masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(
							setConfiguarationForSurveyRequest.getCommunityId(),
							setConfiguarationForSurveyRequest.getSurveyIds().get(i),
							setConfiguarationForSurveyRequest.getLanguageId());

					masterSurvey.setIsAudioCapture(setConfiguarationForSurveyRequest.getIsAudioCapture());		
					masterSurvey.setIsImageCapture(setConfiguarationForSurveyRequest.getIsImageCapture());
					masterSurvey.setIsCameraCapture(setConfiguarationForSurveyRequest.getIsCameraCapture());
					masterSurvey.setIsVideoCapture(setConfiguarationForSurveyRequest.getIsVideoCapture());
					
					masterSurveyRepository.save(masterSurvey);
					// Delete data from redis
					redisKeyUtils.delete(RedisKeyUtils.MASTER_SURVEY_KEY,masterSurvey.getCommunityId());
				} else {
					List<MasterSurvey> masterSurveyList = new ArrayList<MasterSurvey>();
					masterSurveyList = masterSurveyRepository.findByCommunityIdAndSurveyId(
							setConfiguarationForSurveyRequest.getCommunityId(),
							setConfiguarationForSurveyRequest.getSurveyIds().get(i));
					List<MasterSurvey> surveyList = new ArrayList<MasterSurvey>();
					for (MasterSurvey survey : masterSurveyList) {

						survey.setIsAudioCapture(setConfiguarationForSurveyRequest.getIsAudioCapture());		
						survey.setIsImageCapture(setConfiguarationForSurveyRequest.getIsImageCapture());
						survey.setIsCameraCapture(setConfiguarationForSurveyRequest.getIsCameraCapture());
						survey.setIsVideoCapture(setConfiguarationForSurveyRequest.getIsVideoCapture());
						// Delete data from redis
						redisKeyUtils.delete(RedisKeyUtils.MASTER_SURVEY_KEY,survey.getCommunityId());
						surveyList.add(survey);
					}
					masterSurveyRepository.saveAll(surveyList);
				}
				

			}
			

			return "Survey Configurations Set Successfully";

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@Override
	public GetSurveyEvidenceCaptureFlagsResponse getSurveyEvidenceCaptureFlags(GetSurveyEvidenceCaptureFlagsRequest getSurveyEvidenceCaptureFlagsRequest,UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getSurveyEvidenceCaptureFlags method");
		
		try {
			
			if(getSurveyEvidenceCaptureFlagsRequest.getCommunityId() != null && getSurveyEvidenceCaptureFlagsRequest.getSurveyId()!=null) {
				MasterSurvey masterSurvey = new MasterSurvey();
			if(getSurveyEvidenceCaptureFlagsRequest.getLanguageId() != null) {
				masterSurvey = masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(getSurveyEvidenceCaptureFlagsRequest.getCommunityId(),getSurveyEvidenceCaptureFlagsRequest.getSurveyId(), getSurveyEvidenceCaptureFlagsRequest.getLanguageId());
			}
			
			else {
				masterSurvey = masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(getSurveyEvidenceCaptureFlagsRequest.getCommunityId(), getSurveyEvidenceCaptureFlagsRequest.getSurveyId(),(long)1);
			}
			
			if(masterSurvey == null)
				throw new BadRequestException(ErrorMessages.NO_DATA_FOUND);
			
			GetSurveyEvidenceCaptureFlagsResponse getSurveyEvidenceCaptureFlagsResponse= new GetSurveyEvidenceCaptureFlagsResponse(masterSurvey.getIsImageCapture()!=null?masterSurvey.getIsImageCapture():Boolean.TRUE,
					masterSurvey.getIsCameraCapture()!=null?masterSurvey.getIsCameraCapture():Boolean.TRUE,
							masterSurvey.getIsVideoCapture()!=null?masterSurvey.getIsVideoCapture():Boolean.TRUE,
									masterSurvey.getIsAudioCapture()!=null?masterSurvey.getIsAudioCapture():Boolean.TRUE);
			
			return getSurveyEvidenceCaptureFlagsResponse;
		    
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
	public String addSurveyWeightageLegends(@Valid AddSurveyWeightageLegendsRequest addSurveyWeightageLegendsRequest,
			UserDTO userDTO) {
		try {
			
			if(addSurveyWeightageLegendsRequest.getSectionId()!=null && surveyWeightageLegendsRepository.existsByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveTrue(addSurveyWeightageLegendsRequest.getCommunityId(),addSurveyWeightageLegendsRequest.getSurveyId(),
					addSurveyWeightageLegendsRequest.getSectionId(),addSurveyWeightageLegendsRequest.getLanguageId())){
				
				
				SurveyWeightageLegends swl=surveyWeightageLegendsRepository.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveTrue(addSurveyWeightageLegendsRequest.getCommunityId(),addSurveyWeightageLegendsRequest.getSurveyId(),
						addSurveyWeightageLegendsRequest.getSectionId(),addSurveyWeightageLegendsRequest.getLanguageId());
			 
				//Map <String,ValueRange>legends=new HashMap<String,ValueRange>();	
				swl.setSectionId(addSurveyWeightageLegendsRequest.getSectionId());	
				swl.setSurveyId(addSurveyWeightageLegendsRequest.getSurveyId());
				
				/*
				 * for(Map.Entry<String,Map<String,Integer>> map :
				 * addSurveyWeightageLegendsRequest.getLegends().entrySet()) {
				 * for(Map.Entry<String,Integer> rangeValues:map.getValue().entrySet()) {
				 * legends.put(
				 * map.getKey(),ValueRange.of(Integer.valueOf(rangeValues.getKey()),
				 * rangeValues.getValue()));
				 * 
				 * 
				 * }; }
				 */
				
				swl.setLegends(addSurveyWeightageLegendsRequest.getLegends());
				swl.setIsActive(addSurveyWeightageLegendsRequest.getIsActive());	
				surveyWeightageLegendsRepository.save(swl);
				
			}
			
			else if(surveyWeightageLegendsRepository.existsByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveTrue(addSurveyWeightageLegendsRequest.getCommunityId(),addSurveyWeightageLegendsRequest.getSurveyId(),addSurveyWeightageLegendsRequest.getLanguageId()))
			{
				SurveyWeightageLegends swl=surveyWeightageLegendsRepository.findByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveTrue(addSurveyWeightageLegendsRequest.getCommunityId(),addSurveyWeightageLegendsRequest.getSurveyId(),
						addSurveyWeightageLegendsRequest.getLanguageId());
			 
				//Map <String,ValueRange>legends=new HashMap<String,ValueRange>();	
				swl.setSurveyId(addSurveyWeightageLegendsRequest.getSurveyId());	
				
				
				/*
				 * for(Map.Entry<String,Map<String,Integer>> map :
				 * addSurveyWeightageLegendsRequest.getLegends().entrySet()) {
				 * for(Map.Entry<String,Integer> rangeValues:map.getValue().entrySet()) {
				 * legends.put(
				 * map.getKey(),ValueRange.of(Integer.valueOf(rangeValues.getKey()),
				 * rangeValues.getValue()));
				 * 
				 * 
				 * }; }
				 */
				
				swl.setLegends(addSurveyWeightageLegendsRequest.getLegends());
				swl.setIsActive(addSurveyWeightageLegendsRequest.getIsActive());
				surveyWeightageLegendsRepository.save(swl);
			}
			else {
				
				/*
				 * Map<String,ValueRange> legends=new HashMap<String,ValueRange>();
				 * 
				 * for(Map.Entry<String,Map<String,Integer>> map :
				 * addSurveyWeightageLegendsRequest.getLegends().entrySet()) {
				 * for(Map.Entry<String,Integer> rangeValues:map.getValue().entrySet()) {
				 * legends.put(
				 * map.getKey(),ValueRange.of(Integer.valueOf(rangeValues.getKey()),
				 * rangeValues.getValue()));
				 * 
				 * 
				 * } }
				 */
		
			
				SurveyWeightageLegends swl=new SurveyWeightageLegends(SequenceGenerator.generateSequence(SurveyWeightageLegends.SURVEY_SEQUENCE_NAME),
						addSurveyWeightageLegendsRequest.getCommunityId(),
						addSurveyWeightageLegendsRequest.getSurveyId(),addSurveyWeightageLegendsRequest.getSectionId(),
						addSurveyWeightageLegendsRequest.getIsActive(),
						addSurveyWeightageLegendsRequest.getLanguageId(),
						addSurveyWeightageLegendsRequest.getLegends());
						surveyWeightageLegendsRepository.save(swl);
				
			
			
			}
			return "Legends Added";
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
	public List<SurveyWeightageLegends> getSurveyWeightageLegends(
			GetSurveyWeightageLegendsRequest getSurveyWeightageLegendsRequest, UserDTO userDTO) {
		try {
			List<SurveyWeightageLegends> swl=new ArrayList<>();
			SurveyWeightageLegends objSwl=new SurveyWeightageLegends();
			if(getSurveyWeightageLegendsRequest.getLanguageId()!=null  && getSurveyWeightageLegendsRequest.getSurveyId()!=null) {
				objSwl=surveyWeightageLegendsRepository.findByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveTrue(getSurveyWeightageLegendsRequest.getCommunityId()
					 ,getSurveyWeightageLegendsRequest.getSurveyId(),getSurveyWeightageLegendsRequest.getLanguageId());
				swl.add(objSwl);
			
			}
			else if(getSurveyWeightageLegendsRequest.getLanguageId()!=null && getSurveyWeightageLegendsRequest.getSectionId()!=null && getSurveyWeightageLegendsRequest.getSurveyId()!=null)
			{
				
				objSwl=surveyWeightageLegendsRepository.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveTrue(getSurveyWeightageLegendsRequest.getCommunityId(),getSurveyWeightageLegendsRequest.getSurveyId()
						,getSurveyWeightageLegendsRequest.getSectionId(),getSurveyWeightageLegendsRequest.getLanguageId());
				swl.add(objSwl);
				}
			else if(getSurveyWeightageLegendsRequest.getSectionId()!=null && getSurveyWeightageLegendsRequest.getSurveyId()!=null)
			{
				swl=surveyWeightageLegendsRepository.findByCommunityIdAndSurveyIdAndSectionIdAndIsActiveTrue(getSurveyWeightageLegendsRequest.getCommunityId(),getSurveyWeightageLegendsRequest.getSurveyId()
						,getSurveyWeightageLegendsRequest.getSectionId());
			}
			else if(getSurveyWeightageLegendsRequest.getSurveyId()!=null) {
			swl=surveyWeightageLegendsRepository.findByCommunityIdAndSurveyIdAndIsActiveTrue(getSurveyWeightageLegendsRequest.getCommunityId()
						 ,getSurveyWeightageLegendsRequest.getSurveyId());
				
			}
			else {
				swl=surveyWeightageLegendsRepository.findByCommunityIdAndLanguageIdAndIsActiveTrue(getSurveyWeightageLegendsRequest.getCommunityId(),getSurveyWeightageLegendsRequest.getLanguageId());
			}
			return swl;
			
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
	public SampleSurveyExcelResponse getSampleSurveyExcel(UserDTO userDTO) {
		SampleSurveyExcelResponse sampleSurveyResponse=new SampleSurveyExcelResponse();
		String fileData=null;
		//	File file =new File(surveyAnalyticsExcelPath+"survey"+"-"+surveyExcelGenerationRequest.getCommunityId()+"-"+String.valueOf(surveyExcelGenerationRequest.getLanguageId())+ ".xlsx");
			String filePath=surveySampleExcelPath+"customerSurveys"+".xlsx";
			if(filePath != null){
				fileData = fileToByteArray.encoder(filePath);	
			}
			sampleSurveyResponse.setPath(filePath);
			
			sampleSurveyResponse.setFileData(filePath != null ? fileData : null);
		return sampleSurveyResponse;
	}

	@Override
	public List<SurveySectionQuestions> getSurveySectionQuestionsBySurveySectionQuestionId(String communityId,
			Long sectionId, Long surveyId, Long surveySectionQuestionId) {
		
		
			logger.info("SurveyServiceImpl - Inside getSurveySectionQuestionsById method");

			return	surveySectionQuestionsRepository
						.findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdAndLanguageIdAndIsActiveIsTrue(communityId,
								surveyId,sectionId,surveySectionQuestionId,surveySectionQuestionId
								);
	}
	
	
	
	private void addSurveyAndIndicatorData(AddSurveySectionQuestionRequest addSurveySectionQuestionRequest,SurveySectionQuestions surveySectionQuestions) {
		try {
			List<SurveyIndicatorQuestionData> surveyIndicatorQuestionDataList = new LinkedList<>();
			
			MasterSurvey masterSurvey = masterSurveyRepository.findBySurveyIdAndLanguageId(addSurveySectionQuestionRequest.getSurveyId(),surveySectionQuestions.getLanguageId());
			
			SurveyIndicatorQuestionData surveyIndicatorQuestionData = new SurveyIndicatorQuestionData();
			surveyIndicatorQuestionData.setQuestionId(surveySectionQuestions.getSurveySectionQuestionId());
			surveyIndicatorQuestionData.setQuestionName(surveySectionQuestions.getQuestion() != null ? surveySectionQuestions.getQuestion() : "");
			surveyIndicatorQuestionData.setSubQuestionId(0L);
			surveyIndicatorQuestionData.setLanguageId(surveySectionQuestions.getLanguageId());
			surveyIndicatorQuestionData.setOptionMap(addOptionMap(surveySectionQuestions.getOptionMap()));
			
			surveyIndicatorQuestionDataList.add(surveyIndicatorQuestionData);
			
			SurveyIndicatorData surveyIndicatorData = new SurveyIndicatorData(SequenceGenerator.generateSequence(SurveyIndicatorData.SEQUENCE_NAME), 
					addSurveySectionQuestionRequest.getCommunityId(), surveyIndicatorQuestionDataList, addSurveySectionQuestionRequest.getSurveyId(), masterSurvey.getName() != null ? masterSurvey.getName() : "", surveySectionQuestions.getLanguageId(),Boolean.TRUE);
			redisKeyUtils.deleteDataFromCache(addSurveySectionQuestionRequest.getCommunityId(), RedisKeyUtils.MASTER_SURVEY_KEY , RedisKeyUtils.MASTER_SURVEY_KEY );

			surveyIndicatorDataRepository.save(surveyIndicatorData);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}

	private LinkedHashMap<String, Integer> addOptionMap(Map<String, String> optionMap) {
		LinkedHashMap<String, Integer> optionDataMap = new LinkedHashMap<>();
		try {
			for (String keys : optionMap.values()) {
				optionDataMap.put(keys, 0);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return optionDataMap;
	}

	private void addSurveyIndicatorQuestionData(SurveySectionQuestions surveySectionQuestions) {
		try {
			SurveyIndicatorData surveyIndicatorData = surveyIndicatorDataRepository.findByCommunityIdAndSurveyIdAndLanguageId(surveySectionQuestions.getCommunityId(),
					surveySectionQuestions.getSurveyId(), surveySectionQuestions.getLanguageId());
			
			List<SurveyIndicatorQuestionData> updateSurveyIndicatorQuestionList = surveyIndicatorData.getSurveyIndicatorQuestionData();
			
			SurveyIndicatorQuestionData surveyIndicatorQuestionData = new SurveyIndicatorQuestionData();
			surveyIndicatorQuestionData.setQuestionId(surveySectionQuestions.getSurveySectionQuestionId());
			surveyIndicatorQuestionData.setQuestionName(surveySectionQuestions.getQuestion() != null ? surveySectionQuestions.getQuestion() : "");
			surveyIndicatorQuestionData.setSubQuestionId(0L);
			surveyIndicatorQuestionData.setLanguageId(surveySectionQuestions.getLanguageId());
			surveyIndicatorQuestionData.setOptionMap(addOptionMap(surveySectionQuestions.getOptionMap()));
			updateSurveyIndicatorQuestionList.add(surveyIndicatorQuestionData);
			
			surveyIndicatorData.setSurveyIndicatorQuestionData(updateSurveyIndicatorQuestionList);
			surveyIndicatorDataRepository.save(surveyIndicatorData);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private LinkedHashMap<String, Integer> updateKeysOfSurveyQuestionId(LinkedHashMap<String, Integer> optionMap,Map<String, String> updateOptionMapForQuestionId) {
		LinkedHashMap<String,Integer> updateOptionMap = new LinkedHashMap<>();
		try {
			for (String keys : optionMap.keySet()) {
				for(String updateKeys : updateOptionMapForQuestionId.values()) {
					if(updateKeys.equalsIgnoreCase(keys)) {
						updateOptionMap.put(updateKeys, optionMap.get(updateKeys));
					}
					else {
						updateOptionMap.put(updateKeys,0);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return updateOptionMap;
	}
	
	private void updateSurveyIndicatorQuestionData(SurveySectionQuestions surveySectionQuestions) {
		try {
			SurveyIndicatorData surveyIndicatorData = surveyIndicatorDataRepository.findByCommunityIdAndSurveyIdAndLanguageId(surveySectionQuestions.getCommunityId(),
					surveySectionQuestions.getSurveyId(), surveySectionQuestions.getLanguageId());
			
			List<SurveyIndicatorQuestionData> updateSurveyIndicatorQuestionDataList = new LinkedList<>();
			
			List<SurveyIndicatorQuestionData> updateSurveyIndicatorQuestionList = surveyIndicatorData.getSurveyIndicatorQuestionData();
			
			if(updateSurveyIndicatorQuestionList.size()>0) {
				for(SurveyIndicatorQuestionData surveyIndicatorQuestionData : updateSurveyIndicatorQuestionList) {
					if(surveyIndicatorQuestionData.getQuestionId().equals(surveySectionQuestions.getSurveySectionQuestionId())) {
						LinkedHashMap<String,Integer> updateOptionMap= updateKeysOfSurveyQuestionId(surveyIndicatorQuestionData.getOptionMap(),surveySectionQuestions.getOptionMap());
						surveyIndicatorQuestionData.setQuestionName(surveySectionQuestions.getQuestion());
						surveyIndicatorQuestionData.setOptionMap(updateOptionMap);
						updateSurveyIndicatorQuestionDataList.add(surveyIndicatorQuestionData);
					}
					else {
						updateSurveyIndicatorQuestionDataList.add(surveyIndicatorQuestionData);
					}
				}
			}
			else {
				SurveyIndicatorQuestionData surveyIndicatorQuestionData = new SurveyIndicatorQuestionData();
				surveyIndicatorQuestionData.setQuestionId(surveySectionQuestions.getSurveySectionQuestionId());
				surveyIndicatorQuestionData.setQuestionName(surveySectionQuestions.getQuestion() != null ? surveySectionQuestions.getQuestion(): "");
				surveyIndicatorQuestionData.setLanguageId(surveySectionQuestions.getLanguageId());
				surveyIndicatorQuestionData.setOptionMap(addOptionMap(surveySectionQuestions.getOptionMap()));
				surveyIndicatorQuestionData.setSubQuestionId(0L);
				surveyIndicatorQuestionData.setIsActive(Boolean.TRUE);
				updateSurveyIndicatorQuestionDataList.add(surveyIndicatorQuestionData);			}
			surveyIndicatorData.setSurveyIndicatorQuestionData(updateSurveyIndicatorQuestionDataList);
			surveyIndicatorDataRepository.save(surveyIndicatorData);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	private void addSurveyIndicatorDependentQuestionData(AddSurveyDependentQuestionRequest addSurveyDependentQuestionRequest , SurveyDependentQuestions surveyDependentQuestions) {
		try {
			SurveyIndicatorData surveyIndicatorData = surveyIndicatorDataRepository.findByCommunityIdAndSurveyIdAndLanguageId(surveyDependentQuestions.getCommunityId(),
					addSurveyDependentQuestionRequest.getSurveyId(), surveyDependentQuestions.getLanguageId());
			
			List<SurveyIndicatorQuestionData> updateSurveyIndicatorQuestionList = surveyIndicatorData.getSurveyIndicatorQuestionData();
			
			SurveyIndicatorQuestionData surveyIndicatorQuestionData = new SurveyIndicatorQuestionData();
			surveyIndicatorQuestionData.setQuestionId(surveyDependentQuestions.getId());
			surveyIndicatorQuestionData.setQuestionName(surveyDependentQuestions.getQuestion() != null ? surveyDependentQuestions.getQuestion() : "");
			surveyIndicatorQuestionData.setSubQuestionId(surveyDependentQuestions.getSubQuestionId());
			surveyIndicatorQuestionData.setLanguageId(surveyDependentQuestions.getLanguageId());
			surveyIndicatorQuestionData.setOptionMap(addOptionMap(surveyDependentQuestions.getOptionMap()));
			updateSurveyIndicatorQuestionList.add(surveyIndicatorQuestionData);
			
			surveyIndicatorData.setSurveyIndicatorQuestionData(updateSurveyIndicatorQuestionList);
			redisKeyUtils.deleteDataFromCache(addSurveyDependentQuestionRequest.getCommunityId(), RedisKeyUtils.MASTER_SURVEY_KEY , RedisKeyUtils.MASTER_SURVEY_KEY );

			surveyIndicatorDataRepository.save(surveyIndicatorData);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	
	private void updateSurveyIndicatorDependentQuestionData(EditSurveyDependentQuestionRequest editSurveyDependentQuestionRequest,SurveyDependentQuestions surveyDependentQuestions) {
		try {
			SurveyIndicatorData surveyIndicatorData = surveyIndicatorDataRepository.findByCommunityIdAndSurveyIdAndLanguageId(editSurveyDependentQuestionRequest.getCommunityId(),
					editSurveyDependentQuestionRequest.getSurveyId(), surveyDependentQuestions.getLanguageId());
			
			List<SurveyIndicatorQuestionData> updateSurveyIndicatorQuestionList = surveyIndicatorData.getSurveyIndicatorQuestionData();
			
			if(updateSurveyIndicatorQuestionList.size()>0) {
				for(SurveyIndicatorQuestionData surveyIndicatorQuestionData : updateSurveyIndicatorQuestionList) {
					if(surveyIndicatorQuestionData.getQuestionId().equals(surveyDependentQuestions.getId())) {
						LinkedHashMap<String,Integer> updateOptionMap= updateKeysOfSurveyQuestionId(surveyIndicatorQuestionData.getOptionMap(),surveyDependentQuestions.getOptionMap());
						surveyIndicatorQuestionData.setOptionMap(updateOptionMap);
						updateSurveyIndicatorQuestionList.add(surveyIndicatorQuestionData);
					}
					else {
						updateSurveyIndicatorQuestionList.add(surveyIndicatorQuestionData);
					}
				}
			}
			surveyIndicatorData.setSurveyIndicatorQuestionData(updateSurveyIndicatorQuestionList);
			surveyIndicatorDataRepository.save(surveyIndicatorData);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	private void deleteSurveyIndicatorQuestionData(SurveySectionQuestions surveySectionQuestions) {
		try {
			SurveyIndicatorData surveyIndicatorData = surveyIndicatorDataRepository.findByCommunityIdAndSurveyIdAndLanguageId(surveySectionQuestions.getCommunityId(),
					surveySectionQuestions.getSurveyId(), surveySectionQuestions.getLanguageId());
			
			List<SurveyIndicatorQuestionData> updateSurveyIndicatorQuestionList = surveyIndicatorData.getSurveyIndicatorQuestionData();
			Integer index = 0;
			for(SurveyIndicatorQuestionData surveyIndicatorQuestionData : updateSurveyIndicatorQuestionList) {
				if(surveyIndicatorQuestionData.getQuestionId().equals(surveySectionQuestions.getSurveySectionQuestionId())) {
					surveyIndicatorQuestionData.setIsActive(surveySectionQuestions.getIsActive());
					updateSurveyIndicatorQuestionList.set(index, surveyIndicatorQuestionData);
				}
				index++;
			}
			surveyIndicatorData.setSurveyIndicatorQuestionData(updateSurveyIndicatorQuestionList);
			redisKeyUtils.deleteDataFromCache(surveySectionQuestions.getCommunityId(), RedisKeyUtils.MASTER_SURVEY_KEY , RedisKeyUtils.MASTER_SURVEY_KEY );

			surveyIndicatorDataRepository.save(surveyIndicatorData);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	
	private void deleteSurveyIndicatorDependentQuestionData(String communityId, Long surveyId, Long languageId,Long questionId,Boolean isActive) {
		try {
			SurveyIndicatorData surveyIndicatorData = surveyIndicatorDataRepository.findByCommunityIdAndSurveyIdAndLanguageId(communityId,
					surveyId, languageId);
			
			List<SurveyIndicatorQuestionData> updateSurveyIndicatorQuestionList = surveyIndicatorData.getSurveyIndicatorQuestionData();
			Integer index = 0;
			for(SurveyIndicatorQuestionData surveyIndicatorQuestionData : updateSurveyIndicatorQuestionList) {
				if(surveyIndicatorQuestionData.getQuestionId().equals(questionId)) {
					surveyIndicatorQuestionData.setIsActive(isActive);
					updateSurveyIndicatorQuestionList.set(index, surveyIndicatorQuestionData);
				}
				index++;
			}
			surveyIndicatorData.setSurveyIndicatorQuestionData(updateSurveyIndicatorQuestionList);
			redisKeyUtils.deleteDataFromCache(communityId, RedisKeyUtils.MASTER_SURVEY_KEY , RedisKeyUtils.MASTER_SURVEY_KEY );

			surveyIndicatorDataRepository.save(surveyIndicatorData);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	private void deleteSurveyData(String communityId, Long surveyId, Long languageId,Boolean isActive) {
		try {
			
			if(Objects.isNull(languageId)) {
				List<SurveyIndicatorData> surveyIndicatorDataList = surveyIndicatorDataRepository.findByCommunityIdAndSurveyId(communityId,
						surveyId);
				
				for(SurveyIndicatorData surveyIndicatorData : surveyIndicatorDataList) {
					List<SurveyIndicatorQuestionData> updateSurveyIndicatorQuestionList = surveyIndicatorData.getSurveyIndicatorQuestionData();
					
					List<SurveyIndicatorQuestionData> updateSurveyIndicatorQuestionDataList = new LinkedList<>();
					
					if(updateSurveyIndicatorQuestionList.size()>0) {
						for(SurveyIndicatorQuestionData surveyIndicatorQuestionData : updateSurveyIndicatorQuestionList) {
							surveyIndicatorQuestionData.setIsActive(isActive);
							updateSurveyIndicatorQuestionDataList.add(surveyIndicatorQuestionData);
						}
					}
					surveyIndicatorData.setSurveyIndicatorQuestionData(updateSurveyIndicatorQuestionList);
					surveyIndicatorData.setIsActive(isActive);
					redisKeyUtils.deleteDataFromCache(communityId, RedisKeyUtils.MASTER_SURVEY_KEY , RedisKeyUtils.MASTER_SURVEY_KEY );

					surveyIndicatorDataRepository.save(surveyIndicatorData);
				}
			}
			else {
				SurveyIndicatorData surveyIndicatorData = surveyIndicatorDataRepository.findByCommunityIdAndSurveyIdAndLanguageId(communityId,
						surveyId, languageId);
				
				List<SurveyIndicatorQuestionData> updateSurveyIndicatorQuestionList = surveyIndicatorData.getSurveyIndicatorQuestionData();
				
				List<SurveyIndicatorQuestionData> updateSurveyIndicatorQuestionDataList = new LinkedList<>();
				
				if(updateSurveyIndicatorQuestionList.size()>0) {
					for(SurveyIndicatorQuestionData surveyIndicatorQuestionData : updateSurveyIndicatorQuestionList) {
						surveyIndicatorQuestionData.setIsActive(isActive);
						updateSurveyIndicatorQuestionDataList.add(surveyIndicatorQuestionData);
					}
				}
				surveyIndicatorData.setSurveyIndicatorQuestionData(updateSurveyIndicatorQuestionList);
				surveyIndicatorData.setIsActive(isActive);
				redisKeyUtils.deleteDataFromCache(communityId, RedisKeyUtils.MASTER_SURVEY_KEY , RedisKeyUtils.MASTER_SURVEY_KEY );

				surveyIndicatorDataRepository.save(surveyIndicatorData);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	
	private void updateSurveyData(MasterSurvey masterSurvey) {
		try {
			boolean checkSurveyIndicatorData = surveyIndicatorDataRepository.existsByCommunityIdAndSurveyIdAndLanguageId(
					masterSurvey.getCommunityId(),masterSurvey.getSurveyId(),masterSurvey.getLanguageId());
			
			if(checkSurveyIndicatorData) {
				SurveyIndicatorData surveyIndicatorData = surveyIndicatorDataRepository.findByCommunityIdAndSurveyIdAndLanguageId(masterSurvey.getCommunityId(),masterSurvey.getSurveyId(),masterSurvey.getLanguageId());
				surveyIndicatorData.setSurveyName(masterSurvey.getName());
				surveyIndicatorDataRepository.save(surveyIndicatorData);
			}
			else {
				List<SurveyIndicatorQuestionData> surveyIndicatorQuestionDataList = new LinkedList<>();
				
				SurveyIndicatorData surveyIndicatorData = new SurveyIndicatorData(SequenceGenerator.generateSequence(SurveyIndicatorData.SEQUENCE_NAME), 
						masterSurvey.getCommunityId(), surveyIndicatorQuestionDataList, masterSurvey.getSurveyId(), masterSurvey.getName() != null ? masterSurvey.getName() : "", masterSurvey.getLanguageId(),Boolean.TRUE);
                redisKeyUtils.deleteDataFromCache(masterSurvey.getCommunityId(),RedisKeyUtils.MASTER_SURVEY_KEY, RedisKeyUtils.MASTER_SURVEY_KEY);

				surveyIndicatorDataRepository.save(surveyIndicatorData);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public SampleSurveyExcelResponse getSampleSurveyExcelUNAIDS(
			GetSampleSurveyExcelUNAIDSRequest getSampleSurveyExcelUNAIDSRequest, UserDTO userDTO) {
		try {
			String fileData=null;
			SampleSurveyExcelResponse sampleSurveyResponse=new SampleSurveyExcelResponse();
				String filePath=surveySampleExcelPath+getSampleSurveyExcelUNAIDSRequest.getCommunityId()+"_"+getSampleSurveyExcelUNAIDSRequest.getSurveyId()+".xlsx";
				if(filePath != null){
					fileData = fileToByteArray.encoder(filePath);	
				}
				sampleSurveyResponse.setPath(filePath);
				
				sampleSurveyResponse.setFileData(filePath != null ? fileData : null);
			return sampleSurveyResponse;
			
			
			
			
		}catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		
	}

	@Override
	public String addUpdateSurveyCategory(AddSurveyCategory addUpdateSurveyCategory) {
		try {
			Query duplicateCheckQuery = new Query(Criteria.where("surveyCategory").is(addUpdateSurveyCategory.getCategory())).
					addCriteria(Criteria.where("communityId").is(addUpdateSurveyCategory.getCommunityId()));

		if(addUpdateSurveyCategory.getId()!=null)
		{
			duplicateCheckQuery.addCriteria(Criteria.where("_id").ne(addUpdateSurveyCategory.getId()));
			if(mongoTemplate.exists(duplicateCheckQuery,MasterSurveyCategory.class))
				throw new BadRequestException(ErrorMessages.CATEGORY_DUPLICATE_ENTRY);
			Query query = new Query(Criteria.where("_id").is(addUpdateSurveyCategory.getId()));
			MasterSurveyCategory surveyCategory = mongoTemplate.findOne(query, MasterSurveyCategory.class);
			surveyCategory.setIsActive(addUpdateSurveyCategory.getIsActive()!=null ? addUpdateSurveyCategory.getIsActive(): surveyCategory.getIsActive());
			surveyCategory.setSurveyCategory(addUpdateSurveyCategory.getCategory()!=null ? addUpdateSurveyCategory.getCategory(): surveyCategory.getSurveyCategory());
			surveyCategory.setDescription(addUpdateSurveyCategory.getDescription()!=null ? addUpdateSurveyCategory.getDescription(): surveyCategory.getDescription());
			surveyCategory.setImageURL(addUpdateSurveyCategory.getImageURL()!=null ? addUpdateSurveyCategory.getImageURL(): surveyCategory.getImageURL());	
			
			
			mongoTemplate.save(surveyCategory);
			List<MasterSurvey> masterSurveyList = masterSurveyRepository.findByCommunityIdAndIsActiveTrueAndMasterCategory(addUpdateSurveyCategory.getCommunityId(),addUpdateSurveyCategory.getId());
			List<MasterSurvey> updatedMasterSurveyList = new ArrayList<>();
			if(masterSurveyList != null && masterSurveyList.size()>0) {
				for(MasterSurvey masterSurvey : masterSurveyList) {
					if(masterSurvey != null) {
						masterSurvey.setCategoryName(addUpdateSurveyCategory.getCategory()!=null ? addUpdateSurveyCategory.getCategory(): surveyCategory.getSurveyCategory());
						updatedMasterSurveyList.add(masterSurvey);
					}
				}
				masterSurveyRepository.saveAll(updatedMasterSurveyList);
			}
			
				return "Survey Category Updated";
		}
		else
		{

			if(mongoTemplate.exists(duplicateCheckQuery,MasterSurveyCategory.class))
				throw new BadRequestException(ErrorMessages.CATEGORY_DUPLICATE_ENTRY);
			MasterSurveyCategory masterSurveyCategory =new  MasterSurveyCategory(SequenceGenerator.generateSequence(MasterSurveyCategory.SEQUENCE_NAME),
					addUpdateSurveyCategory.getCommunityId(),true,addUpdateSurveyCategory.getCategory(),addUpdateSurveyCategory.getDescription(),addUpdateSurveyCategory.getImageURL());
			mongoTemplate.save(masterSurveyCategory);
			return "Suvrey Category Added";

		}
		}
		catch(Exception ex)
		{
			logger.error("Exception while Add/Update Category Call {}",ex);
			throw ex;
		}
	}

	@Override
	public List<MasterSurveyCategory> getSurveyCategories(AddSurveyCategory getSurveyCatogories) {
		try {
			Query query= new Query(Criteria.where("communityId").is(getSurveyCatogories.getCommunityId()));
			return mongoTemplate.find(query,MasterSurveyCategory.class);
		}
		catch(Exception ex)
		{
			logger.error("Exception while Get Category Call {}",ex);
			throw ex;
		}
	}


	@Override
	public SurveyBasedOnRegistrationResponse checkSurveyBasedOnRegistration(CheckSurveyBasedOnRegistration userCheckForSurvey) {
		try {
			if(userCheckForSurvey!=null && userCheckForSurvey.getCommunityId()!=null && userCheckForSurvey.getUserId()!=null)
			{
				SurveyBasedOnRegistrationResponse surveyBasedOnRegistrationResponse = new SurveyBasedOnRegistrationResponse();
				Query query = new Query(Criteria.where("communityId").is(userCheckForSurvey.getCommunityId()))
						.addCriteria(Criteria.where("specialSurvey").is(true))
						.addCriteria(Criteria.where("isActive").is(true));
				query.fields().include("surveyId").include("userRegistrationFilterData");
				List<MasterSurvey> specialMasterSurvey = mongoTemplate.find(query,MasterSurvey.class);
				Set<Long> surveyIds = new HashSet<>();
				List<CaseSetSurvey> newRaisedSurvey = new LinkedList<>();
				
				for(MasterSurvey surveys:specialMasterSurvey)
				{
					if (communityServiceImpl.nullCheckUserRegQuestions(surveys.getUserRegistrationFilterData())) {
						query = new Query();
						communityServiceImpl.createCriteria(surveys.getUserRegistrationFilterData().getUserRegQuestionOptionData(),query);
						query.addCriteria(
								Criteria.where("communityId").is(userCheckForSurvey.getCommunityId()));
						query.addCriteria(
								Criteria.where("userId").is(userCheckForSurvey.getUserId()));
						if(mongoTemplate.exists(query,UserAggregatedData.class))
						{
							surveyIds.add(surveys.getSurveyId());
						}
					}
				}
				if(surveyIds!=null && !surveyIds.isEmpty())
				{
					query = new Query(Criteria.where("surveyId").in(surveyIds))
							.addCriteria(Criteria.where("userId").is(userCheckForSurvey.getUserId()));
					query.fields().include("surveyId");
					newRaisedSurvey = mongoTemplate.find(query,CaseSetSurvey.class);
					Set<Long> alreadyRaisedSurvey = new HashSet<>();
					if(newRaisedSurvey != null)
					{
						for(CaseSetSurvey survey:newRaisedSurvey)
						{
							alreadyRaisedSurvey.add(survey.getSurveyId());
						}
					}
					
					if(alreadyRaisedSurvey!=null && !alreadyRaisedSurvey.isEmpty())
					{
						surveyBasedOnRegistrationResponse.setAlreadyRaisedSurvey(alreadyRaisedSurvey);
						query = new Query(Criteria.where("communityId").is(userCheckForSurvey.getCommunityId()))
								.addCriteria(Criteria.where("isActive").is(true))
								.addCriteria(Criteria.where("languageId").is(null != userCheckForSurvey.getLanguageId()?userCheckForSurvey.getLanguageId():1))
								.addCriteria(Criteria.where("surveyId").in(alreadyRaisedSurvey));
						surveyBasedOnRegistrationResponse.setAlreadyRaisedSurveyList(
								ResponseUtils.getSurveyByCommunityIdResponse(
										mongoTemplate.find(query,MasterSurvey.class).stream().map(MasterSurvey::getMasterSurveyDTO).collect(Collectors.toList())));
						surveyIds.removeAll(alreadyRaisedSurvey);
					}
					if(surveyIds!=null && !surveyIds.isEmpty()) {
					surveyBasedOnRegistrationResponse.setShowPopup(true);
					query = new Query(Criteria.where("communityId").is(userCheckForSurvey.getCommunityId()))
							.addCriteria(Criteria.where("isActive").is(true))
							.addCriteria(Criteria.where("languageId").is(null != userCheckForSurvey.getLanguageId()?userCheckForSurvey.getLanguageId():1))
							.addCriteria(Criteria.where("surveyId").in(surveyIds));
					surveyBasedOnRegistrationResponse.setPendingSurveyList(
							ResponseUtils.getSurveyByCommunityIdResponse(
									mongoTemplate.find(query,MasterSurvey.class).stream().map(MasterSurvey::getMasterSurveyDTO).collect(Collectors.toList())));
					surveyBasedOnRegistrationResponse.setSurveyList(surveyIds);	}				
				}
				
				return surveyBasedOnRegistrationResponse;
			}
			throw new BadRequestException(ErrorMessages.BAD_REQUEST); 
		}
		catch(Exception ex)
		{
			logger.error("Exception while Get Category Call {}",ex);
			throw ex;
		}
	}

	@Override
	public byte[] downloadSurveyQuestionExcel(SurveyExcelGenerationRequest excelGenerationRequest) {

	    logger.info("Calling downloadSurveyQuestionExcel to Dynamically generate Excel");

	    Workbook workbook = new XSSFWorkbook();
	    Sheet sheet = workbook.createSheet("question-sheet");
	    Row row = sheet.createRow(0);
	    int cellIndex = 0;

	    CellStyle cellStyle = ExcelFileUtil.createCellStyle(workbook);


	    Set<String> dataSet = new LinkedHashSet<>();
	    Set<String> districtSet = new LinkedHashSet<>();
	    Set<String> facilitySet = new LinkedHashSet<>();
	    
	    if (excelGenerationRequest.getSurveyId() != 323) {
	    GetRegistrationQuestionsRequest request = new GetRegistrationQuestionsRequest();
	    request.setCommunityId(excelGenerationRequest.getCommunityId());
	    request.setLanguageId(excelGenerationRequest.getLanguageId());
	    request.setIsFilters(true);

	    List<GetRegistrationQuestionsResponse> registrationQuestionsForDashboard = registrationService.getRegistrationQuestionsForDashboard(request, null);
	    System.out.println(new Gson().toJson(registrationQuestionsForDashboard));
	    for (GetRegistrationQuestionsResponse regQues : registrationQuestionsForDashboard) {
	        for (RegistrationQuestionResponse quesRespo : regQues.getQuestionList()) {
	            if (quesRespo != null && quesRespo.getIsActive() != null && quesRespo.getIsActive()) {
	                dataSet.add(quesRespo.getQuestion());
	                districtSet.clear();
	                facilitySet.clear();
	                for (RegistrationDependentQuestionsResponse dependentQuestionsResponse : quesRespo.getDependentQuestionsList()) {
	                    if (dependentQuestionsResponse != null && dependentQuestionsResponse.getIsActive() != null && dependentQuestionsResponse.getIsActive()) {
	                        if ("District".equalsIgnoreCase(dependentQuestionsResponse.getCommonIdentifier())) {
	                            districtSet.add(dependentQuestionsResponse.getQuestion());
	                        } else if ("Facility".equalsIgnoreCase(dependentQuestionsResponse.getCommonIdentifier())) {
	                            facilitySet.add(dependentQuestionsResponse.getQuestion());
	                        } else {
	                            dataSet.add(dependentQuestionsResponse.getQuestion());
	                        }
	                        if (dependentQuestionsResponse.getDependentQuestionsList() != null && !dependentQuestionsResponse.getDependentQuestionsList().isEmpty()) {
	                            for (RegistrationDependentQuestionsResponse innerDependentQuestionsResponse : dependentQuestionsResponse.getDependentQuestionsList()) {
	                                if (innerDependentQuestionsResponse != null && innerDependentQuestionsResponse.getIsActive() != null && innerDependentQuestionsResponse.getIsActive()) {
	                                    if ("District".equalsIgnoreCase(innerDependentQuestionsResponse.getCommonIdentifier())) {
	                                        districtSet.add(innerDependentQuestionsResponse.getQuestion());
	                                    } else if ("Facility".equalsIgnoreCase(innerDependentQuestionsResponse.getCommonIdentifier())) {
	                                        facilitySet.add(innerDependentQuestionsResponse.getQuestion());
	                                    } else {
	                                        dataSet.add(innerDependentQuestionsResponse.getQuestion());
	                                    }
	                                }
	                            }
	                        }
	                    }
	                }
	                dataSet.addAll(districtSet);
	                dataSet.addAll(facilitySet);
	            }
	        }
	    }
	}
	    MasterSurvey masterSurvey = masterSurveyRepository.findByCommunityIdAndLanguageIdAndSurveyIdAndIsActiveIsTrueOrderBySequenceIdAsc(
	        excelGenerationRequest.getCommunityId(), excelGenerationRequest.getLanguageId(), excelGenerationRequest.getSurveyId());

	    if (masterSurvey != null) {
	        List<SurveySection> surveyList = surveySectionRepository.findByCommunityIdAndSurveyIdAndSectionIdInAndLanguageIdOrderBySequenceIdAsc(
	            excelGenerationRequest.getCommunityId(), excelGenerationRequest.getSurveyId(), excelGenerationRequest.getSectionIds(), excelGenerationRequest.getLanguageId());
	        if (!surveyList.isEmpty()) {
	            for (SurveySection surveySection : surveyList) {
	                List<SurveySectionQuestions> surveySectionQuestionsList = surveySectionQuestionsRepository.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdOrderBySequenceIdAsc(
	                    surveySection.getCommunityId(), surveySection.getSurveyId(), surveySection.getSectionId(), surveySection.getLanguageId());
	                List<GetSurveySectionQuestionsBySectionIdResponse> responseList = new ArrayList<>();
	                if (!surveySectionQuestionsList.isEmpty()) {
	                    responseList = getSurveyQuestionnaireForDashboard(surveySectionQuestionsList.stream()
	                        .map(SurveySectionQuestions::getSurveySectionQuestionsDTO).collect(Collectors.toList()), null);
	                }
	                for (GetSurveySectionQuestionsBySectionIdResponse data : responseList) {
	                    List<SurveyQuestionnaireResponse> questionnaireList = data.getQuestionnaire().stream().filter(SurveyQuestionnaireResponse::getIsActive).collect(Collectors.toList());
	                    for (SurveyQuestionnaireResponse question : questionnaireList) {
	                        dataSet.add(question.getQuestion());
	                        List<DependentQuestionsResponse> dependentQuestionsList = question.getDependentQuestionsList().stream().filter(DependentQuestionsResponse::getIsActive).collect(Collectors.toList());
	                        if (!dependentQuestionsList.isEmpty()) {
	                            for (DependentQuestionsResponse dependentQuestionsResponse : dependentQuestionsList) {
	                                dataSet.add(dependentQuestionsResponse.getQuestion());
	                                if (dependentQuestionsResponse.getDependentQuestionsList() != null && !dependentQuestionsResponse.getDependentQuestionsList().isEmpty()) {
	                                    for (DependentQuestionsResponse firstDependentQuestionsResponse : dependentQuestionsResponse.getDependentQuestionsList()) {
	                                        dataSet.add(firstDependentQuestionsResponse.getQuestion());
	                                        if (firstDependentQuestionsResponse.getDependentQuestionsList() != null && !firstDependentQuestionsResponse.getDependentQuestionsList().isEmpty()) {
	                                            for (DependentQuestionsResponse secondDependentQuestionsResponse : firstDependentQuestionsResponse.getDependentQuestionsList()) {
	                                                dataSet.add(secondDependentQuestionsResponse.getQuestion());
	                                            }
	                                        }
	                                    }
	                                }
	                            }
	                        }
	                    }
	                }
	      
				//dataSet.add("new_sheet_ptr");
//				dataSet.add("new_sheet_ptr"+"_|"+surveySection.getName());
//				String sheetName=surveySection.getName();
//				if(sheetName.contains(":"))
//				{
//					sheetNames.add(sheetName.replaceAll(":", " "));
//	
//				}
//				else {
//				sheetNames.add(sheetName);
//				}
		}
			}
		}

	    ExcelFileUtil.createCell(row, cellIndex, "Sr No.", cellStyle);
	    cellIndex++;
//		ExcelFileUtil.createCell(row,cellIndex,"_uuid",cellStyle);
//		cellIndex++;
//		int sheetPtr=0;
		for(String columnNames : dataSet) {
//			if(columnNames.startsWith( "new_sheet_ptr_|"))
//			{
//			workbook.setSheetName(sheetPtr, sheetNames.get(sheetPtr));	
//			sheetPtr++;
//			if(!(dataSet.size()==dataSet.indexOf(columnNames)+1)) {
//			sheet = workbook.createSheet("question-sheet");
//	     	row = sheet.createRow(0);
//			cellIndex=0;
//			ExcelFileUtil.createCell(row,cellIndex,"Sr No.",cellStyle);
//			cellIndex++;
//			ExcelFileUtil.createCell(row,cellIndex,"_uuid",cellStyle);
//			cellIndex++;
//			
//			}
//			continue;
//			}
			ExcelFileUtil.createCell(row,cellIndex,columnNames,cellStyle);
			cellIndex ++;
		

			
		
		}

		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		try {
			workbook.write(outputStream);
		} catch (IOException e) {
			logger.error(e);
			throw new InternalServerException();
		}

		return outputStream.toByteArray();
	}

	@Override
	public String updateMultiSectionDependency(@Valid EditSurveySectionQuestionRequest editSurveySectionQuestionRequest,
			UserDTO userDTO) {
		try {
		
			
					
			if(editSurveySectionQuestionRequest.getParentCheck()) {
				Query dependentQuesMapQuery = new Query(Criteria.where("communityId").is(editSurveySectionQuestionRequest.getCommunityId()))
						.addCriteria(Criteria.where("surveySectionQuestionId").is(editSurveySectionQuestionRequest.getSurveySectionQuestionId()))
						.addCriteria(Criteria.where("sectionId").is(editSurveySectionQuestionRequest.getSectionId()))
						.addCriteria(Criteria.where("languageId").is(editSurveySectionQuestionRequest.getLanguageId()));
				Update updatedependentQuesMap = new Update();

				updatedependentQuesMap.set("dependentQuesMap",editSurveySectionQuestionRequest.getDependentQuesMap());
				mongoTemplate.updateMulti(dependentQuesMapQuery,updatedependentQuesMap,SurveySectionQuestions.class);
				
				//new Approach
				if(editSurveySectionQuestionRequest.getMultipleSectionDependentKeys()!=null && 
						Objects.nonNull(editSurveySectionQuestionRequest.getMultipleSectionDependentKeys())) {
				Query multipleSectionDependentKeysQuery = new Query(Criteria.where("communityId").is(editSurveySectionQuestionRequest.getCommunityId()))
						.addCriteria(Criteria.where("surveySectionQuestionId").is(editSurveySectionQuestionRequest.getSurveySectionQuestionId()));
					
				
				Update updateMultipleSectionDependentKeys = new Update();
				updateMultipleSectionDependentKeys.set("multipleSectionDependentKeys",editSurveySectionQuestionRequest.getMultipleSectionDependentKeys());
				mongoTemplate.updateMulti(multipleSectionDependentKeysQuery,updateMultipleSectionDependentKeys,SurveySectionQuestions.class);
				}
				
			}
			else
			{
				Query getQuestionQuery = new Query(Criteria.where("languageId").is(editSurveySectionQuestionRequest.getLanguageId()))
						.addCriteria(Criteria.where("subQuestionId").is(editSurveySectionQuestionRequest.getSubQuestionId()))
						.addCriteria(Criteria.where("questionId").is(editSurveySectionQuestionRequest.getSurveySectionQuestionId()));
				
				Update update = new Update();

				update.set("dependentQuesMap",editSurveySectionQuestionRequest.getDependentQuesMap());
				mongoTemplate.updateMulti(getQuestionQuery,update,SurveyDependentQuestions.class);
				
				
				//new Approach
				if(editSurveySectionQuestionRequest.getMultipleSectionDependentKeys()!=null && 
						Objects.nonNull(editSurveySectionQuestionRequest.getMultipleSectionDependentKeys()))
				{
				Query multipleSectionDependentKeysQuery = new Query(Criteria.where("subQuestionId").is(editSurveySectionQuestionRequest.getSubQuestionId()))
						.addCriteria(Criteria.where("questionId").is(editSurveySectionQuestionRequest.getSurveySectionQuestionId()));
				
				Update updateMultipleSectionDependentKeys = new Update();
				updateMultipleSectionDependentKeys.set("multipleSectionDependentKeys",editSurveySectionQuestionRequest.getMultipleSectionDependentKeys());
				mongoTemplate.updateMulti(multipleSectionDependentKeysQuery,updateMultipleSectionDependentKeys,SurveyDependentQuestions.class);
				}
				
			}
		
		return "Updated Survey Dependency across Sections";
		}
		catch(Exception ex)
		{
			logger.error("Exception fro updateMultiSectionDependency {}", ex);
			return "Error While Adding Dependency";
		}
	}




}