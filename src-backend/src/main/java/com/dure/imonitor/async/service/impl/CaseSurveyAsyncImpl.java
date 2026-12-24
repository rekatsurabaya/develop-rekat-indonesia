package com.dure.imonitor.async.service.impl;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import com.dure.imonitor.cases.util.QuestionProcessingUtil;
import com.dure.imonitor.cases.util.UserRegistrationQuestionsUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.Response;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.cases.request.AddCaseSetSurveyRequest;
import com.dure.imonitor.cases.response.AddCaseSetForSurveyResponse;
import com.dure.imonitor.cases.service.impl.CaseSetServiceImpl;
import com.dure.imonitor.cases.service.impl.CaseSetSurveyServiceImpl;
import com.dure.imonitor.core.dto.MailUtilityDTO;
import com.dure.imonitor.core.utils.SendGridMailUtility;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.model.SurveySection;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.repos.RegistrationQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveySectionQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveySectionRepository;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.request.GetSurveySectionQuestionsBySectionIdRequest;
import com.dure.imonitor.getinvolved.response.DependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.GetSurveySectionQuestionsBySectionIdResponse;
import com.dure.imonitor.getinvolved.response.RegistrationDependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionResponse;
import com.dure.imonitor.getinvolved.response.SurveyQuestionnaireResponse;
import com.dure.imonitor.getinvolved.service.impl.RegistrationServiceImpl;
import com.dure.imonitor.getinvolved.service.impl.SurveyServiceImpl;
import com.dure.imonitor.master.dto.MasterSourceDTO;
import com.dure.imonitor.master.dto.MasterSourceMappingDTO;
import com.dure.imonitor.master.model.ExcelErrorLogs;
import com.dure.imonitor.master.model.MasterCaseStatus;
import com.dure.imonitor.master.pojo.ExcelErrorDetails;
import com.dure.imonitor.master.repos.MasterCaseStatusRepository;
import com.dure.imonitor.master.service.MasterSourceMappingService;
import com.dure.imonitor.master.service.MasterSourceService;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.dure.imonitor.user.request.AddApplicantRequest;
import com.dure.imonitor.user.response.AddApplicantResponse;
import com.dure.imonitor.user.service.impl.UserServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
public class CaseSurveyAsyncImpl {

    private static final Logger logger = LogManager.getLogger(CaseSurveyAsyncImpl.class);

    @Autowired
    private MasterCaseStatusRepository masterCaseStatusRepository;

    @Lazy
    @Autowired
    RegistrationServiceImpl registrationServiceImpl;

    @Lazy
    @Autowired
    SurveyServiceImpl surveyServiceImpl;

    @Lazy
    @Autowired
    CaseSetServiceImpl caseSetServiceImpl;

	@Lazy
	@Autowired
	QuestionProcessingUtil questionProcessingUtil;

    @Autowired
    SurveySectionQuestionsRepository surveySectionQuestionsRepository;

    @Autowired
    private RegistrationQuestionsRepository regQuestionRepo;

    @Autowired
    private MasterSourceService masterSourceService;

    @Lazy
    @Autowired
    private UserServiceImpl userServiceImpl;

    @Autowired
    CaseSetSurveyServiceImpl caseSetSurveyService;
    @Autowired
    private MasterSourceMappingService masterSourceMappingService;

    @Value("${email.caseraised.from}")
    private String mailFrom;

    @Value("${email.excelnotification.to:null}")
    private String mailTo;

    @Autowired
    CaseServiceAsyncImpl caseServiceAsync;

    @Autowired
    private SendGridMailUtility sendgridMailUtility;

    @Autowired
    private SurveySectionRepository surveySectionRepository;

    @Async
    public void uploadExcelDataAsync(String communityId, Long languageId, Long serviceId, UserDTO userDTO,
                                     GetRegistrationQuestionsRequest request, GetSurveySectionQuestionsBySectionIdRequest surveyRequest,
                                     AddApplicantRequest addApplicantRequest, RegistrationInfo registrationInfo,
                                     LinkedList<RegistrationInfo> regInfoList, List<List<QuestionResponse>> surveysList,
                                     List<RegistrationInfoList> registrationList, List<QuestionResponse> questionResponseList,
                                     LinkedList<CaseStatus> caseStatusList, QuestionResponse quesResp, List<QuestionResponse> depQuesList,
			JsonNode data, String name, String dataSourceId, Long surveyId, List<Long> sectionId) {

		logger.info("Calling CaseSurveyAsyncImpl -------- Inside uploadExcelDataAsync method");

		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		RegistrationInfoList regInfoListObj;
		QuestionResponse depQuesResp;
		List<MasterCaseStatus> masterCaseStatusList = masterCaseStatusRepository.findAll();
		List<GetRegistrationQuestionsResponse> regQuesList = registrationServiceImpl
				.getRegistrationQuestionsForDashboard(request, userDTO);
		List<SurveySection> surveyList = surveySectionRepository
				.findByCommunityIdAndSurveyIdAndLanguageIdOrderBySequenceIdAsc(communityId, surveyId, languageId);
		Map<Long, List<Long>> sectionWiseQuestionId = new HashMap();

		List<GetSurveySectionQuestionsBySectionIdResponse> surveyQuesList = new ArrayList<>();

		if (Objects.isNull(sectionId)) {
			if (!surveyList.isEmpty()) {
				for (SurveySection surveySection : surveyList) {
					surveyRequest.setCommunityId(communityId);
					surveyRequest.setLanguageId(languageId);
					surveyRequest.setSurveyId(surveyId);
					surveyRequest.setSectionId(surveySection.getSectionId());
					surveyQuesList.addAll(surveyServiceImpl.getSurveyQuestionsForDashboard(surveyRequest, userDTO));
				}
			}
		} else {
			for(Long sid:sectionId)
			{
			surveyRequest.setCommunityId(communityId);
			surveyRequest.setLanguageId(languageId);
			surveyRequest.setSurveyId(surveyId);
			surveyRequest.setSectionId(sid);
			surveyQuesList.addAll(surveyServiceImpl.getSurveyQuestionsForDashboard(surveyRequest, userDTO));
			}
		}
		for (GetSurveySectionQuestionsBySectionIdResponse surveyQuestionList : surveyQuesList) {
			Long mapSectionId = surveyQuestionList.getSectionId();
			for (SurveyQuestionnaireResponse survey : surveyQuestionList.getQuestionnaire()) {
				if (survey.getIsActive()) {
					quesResp = new QuestionResponse();
					quesResp.setId(survey.getId());
					quesResp.setQuestion(survey.getQuestion());
					quesResp.setDescription(survey.getDescription());
					quesResp.setType(survey.getType());
					quesResp.setTitle(survey.getTitle());
					quesResp.setOptionMap(survey.getOptionMap());
					quesResp.setSelectedOption(null);
					quesResp.setIsMandatory(survey.getIsMandatory());
					sectionWiseQuestionId.computeIfAbsent(mapSectionId, k -> new ArrayList<>()).add(survey.getId());
					if (survey.getDependentQuestionsList().size() > 0 && survey.getDependentQuestionsList() != null) {
						depQuesList = new ArrayList<>();
						for (DependentQuestionsResponse depQues : survey.getDependentQuestionsList()) {
							if (depQues.getIsActive()) {
								depQuesResp = new QuestionResponse();
								questionProcessingUtil.serviceDepQuesCreation(depQuesResp, depQues);
								depQuesList.add(depQuesResp);
								depQues.getDependentQuestionId();
								sectionWiseQuestionId.computeIfAbsent(mapSectionId, k -> new ArrayList<>())
										.add(depQues.getDependentQuestionId());

							}
						}
					} else {
						depQuesList = new ArrayList<>();
					}
					quesResp.setDependentQuestionResponse(depQuesList);
					questionResponseList.add(quesResp);
				}
			}

		}
		RegistrationInfoList registrationInfoList = new RegistrationInfoList();
		for (GetRegistrationQuestionsResponse regQues : regQuesList) {
			for (RegistrationQuestionResponse quesRespo : regQues.getQuestionList()) {
				registrationInfo = new RegistrationInfo();
				registrationInfo.setQuestionId((int) (long) quesRespo.getQuestionId());
				registrationInfo.setQuestionName(quesRespo.getQuestion());
				registrationInfo.setName(quesRespo.getName());
				registrationInfo.setQuestionType(quesRespo.getType());
				registrationInfo.setOptionMap(quesRespo.getOptionMap());
				registrationInfo.setQuestionCategory(quesRespo.getQuestionCategory());
				registrationInfo.setIsMandatory(quesRespo.getIsMandatory());
				if (quesRespo.getDependentQuestionsList().size() > 0 && quesRespo.getDependentQuestionsList() != null) {
					List<RegistrationInfo> depRegQuesList = new ArrayList<>();
					for (RegistrationDependentQuestionsResponse depRegQues : quesRespo.getDependentQuestionsList()) {
						if (depRegQues.getIsActive()) {
							RegistrationInfo depRegInfo = new RegistrationInfo();
							UserRegistrationQuestionsUtil.registrationDepQuesStructure(depRegQues, depRegInfo);
							depRegQuesList.add(depRegInfo);
						}
					}
					registrationInfo.setDependentQuestionsList(depRegQuesList);
				}
			}
			regInfoList.add(registrationInfo);
		}

		registrationInfoList.setRegistrationInfo(regInfoList);
		registrationInfoList.setLanguageId(languageId);
		Map<Integer, ExcelErrorDetails> errorDetailMap = new HashMap<>();
		int keyCounter = 0;
		Iterator<Map.Entry<String, JsonNode>> fields = data.fields();
		while (fields.hasNext()) {
			Map.Entry<String, JsonNode> field = fields.next();
			JsonNode array = field.getValue();
			int row = 0;
			for (JsonNode jsonNode : array) {
				row++;
				List<RegistrationInfo> tempRegistrationList = new ArrayList<RegistrationInfo>();
				tempRegistrationList = caseSetServiceImpl.deepCopyArrayList(regInfoList);
				List<QuestionResponse> tempQuestionResponseList = new ArrayList<QuestionResponse>();
				tempQuestionResponseList = caseSetServiceImpl.deepCopyForServiceQues(questionResponseList);
				regInfoListObj = new RegistrationInfoList();
				Iterator<Map.Entry<String, JsonNode>> subNodes = jsonNode.fields();
				while (subNodes.hasNext()) {
					boolean conditionCheckFlag = Boolean.FALSE;
					Map.Entry<String, JsonNode> subNodesValue = subNodes.next();
					List<String> responseList = new ArrayList<>();
					if (subNodesValue.getValue().asText() != "") {
						for (MasterCaseStatus status : masterCaseStatusList) {
							if ("Open".equalsIgnoreCase(status.getStatus())) {
								CaseStatus caseStatus = new CaseStatus();
								caseStatus.setId(status.getId().intValue());
								caseStatus.setStatus(status.getStatus());
								caseStatus.setCreatedDate(new Date());
								caseStatusList.add(caseStatus);
								break;
							}
						}
						int regIndex = 0;
						for (RegistrationInfo ques : regInfoList) {
							if (!conditionCheckFlag) {
								regIndex++;
								if (ques.getQuestionName().trim().equalsIgnoreCase(subNodesValue.getKey().trim())) {
									List<String> responses = new ArrayList<>();
									if (ques.getOptionMap() != null && !ques.getOptionMap().isEmpty()) {
										for (Map.Entry<Integer, String> option : ques.getOptionMap().entrySet()) {
											if (subNodesValue.getValue().asText().trim()
													.equalsIgnoreCase(option.getValue().trim())) {
												responses.add(String.valueOf(option.getKey()));
												responseList.add(option.getValue());
											}
										}
									} else {
										responses.add(subNodesValue.getValue().asText());
										if (!StringUtils.isEmpty(subNodesValue.getValue().asText())) {
											responseList.add(subNodesValue.getValue().asText());
										}
									}
									boolean condition = ques.getQuestionName().trim().equalsIgnoreCase(subNodesValue.getKey().trim())
											&& CollectionUtils.isEmpty(responseList) && !StringUtils.isEmpty(ques.getQuestionType()) && ques.getIsMandatory();
									if (condition) {
										if (!"text".equalsIgnoreCase(ques.getQuestionType())) {
											addDataInErrorDetailMap(errorDetailMap,
													new ExcelErrorDetails(subNodesValue.getKey(), row,
															subNodesValue.getKey().trim()
																	+ "  should match with given options. "),
													keyCounter);
											keyCounter++;
											responseList = Collections.EMPTY_LIST;
										} else {
											addDataInErrorDetailMap(errorDetailMap,
													new ExcelErrorDetails(subNodesValue.getKey(), row,
															subNodesValue.getKey() + "  is mandatory to fill."),
													keyCounter);
											keyCounter++;
											responseList = Collections.EMPTY_LIST;
										}
									}
									tempRegistrationList.get(regIndex - 1).setResponse(responses);
									conditionCheckFlag = Boolean.TRUE;
									break;
								}

								if (ques.getDependentQuestionsList() != null
										&& !ques.getDependentQuestionsList().isEmpty()) {

									for (int depQues = 0; depQues < ques.getDependentQuestionsList()
											.size(); depQues++) {
										if (ques.getDependentQuestionsList().get(depQues).getName().trim()
												.equalsIgnoreCase(subNodesValue.getKey().trim())
												&& ques.getDependentQuestionsList().get(depQues).getOptionMap()
														.containsValue(subNodesValue.getValue().asText())
												&& CollectionUtils.isEmpty(responseList)) {
											List<String> responses = new ArrayList<>();
											if (ques.getDependentQuestionsList().get(depQues).getOptionMap() != null
													&& !ques.getDependentQuestionsList().get(depQues).getOptionMap()
															.isEmpty()) {
												for (Map.Entry<Integer, String> option : ques
														.getDependentQuestionsList().get(depQues).getOptionMap()
														.entrySet()) {
													if (subNodesValue.getValue().asText().trim()
															.equalsIgnoreCase(option.getValue().trim())) {
														responses.add(String.valueOf(option.getKey()));
														responseList.add(option.getValue());
													}
												}
											} else {
												responses.add(subNodesValue.getValue().asText());
												if (!StringUtils.isEmpty(subNodesValue.getValue().asText())) {
													responseList.add(subNodesValue.getValue().asText());
												}
											}

											// Validating registration dependent question
											if (ques.getDependentQuestionsList().get(depQues).getIsMandatory()
													&& CollectionUtils.isEmpty(responseList)) {
												if (!"text".equalsIgnoreCase(ques.getDependentQuestionsList()
														.get(depQues).getQuestionType())) {
													addDataInErrorDetailMap(errorDetailMap, new ExcelErrorDetails(
															subNodesValue.getKey(), row,
															subNodesValue.getKey()
																	+ "  should match with given options. "),
															keyCounter);
													keyCounter++;
													responseList = Collections.EMPTY_LIST;
												} else {
													if (ques.getDependentQuestionsList().get(depQues)
															.getIsMandatory()) {
														addDataInErrorDetailMap(errorDetailMap,
																new ExcelErrorDetails(subNodesValue.getKey(), row,
																		subNodesValue.getKey()
																				+ "  is mandatory to fill."),
																keyCounter);
														keyCounter++;
														responseList = Collections.EMPTY_LIST;
													}
												}
											}
											tempRegistrationList.get(regIndex - 1).getDependentQuestionsList()
													.get(depQues).setResponse(responses);
											conditionCheckFlag = Boolean.TRUE;
											break;
										}
									}
								}
							}
						}
						int index = 0;
						if (!conditionCheckFlag) {
							for (QuestionResponse surveyQues : questionResponseList) {
								index++;
								if (surveyQues.getQuestion().equalsIgnoreCase(subNodesValue.getKey())) {
									Response response = new Response();
									JSONArray value = new JSONArray();
									if (surveyQues.getOptionMap() != null && !surveyQues.getOptionMap().isEmpty()) {
										// subNodesValue.getValue().asText()
										for (Map.Entry<String, String> option : surveyQues.getOptionMap().entrySet()) {

											if (subNodesValue.getValue().asText().replace("\"", " ").trim()
													.equalsIgnoreCase(option.getValue().trim())) {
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
									tempQuestionResponseList.get(index - 1).setResponse(response);
									SurveySectionQuestions serviceQuestions = getSurveyQuestionByCommunityIdAndLanguageIdAndQuestionAndSurveyAndSection(
											communityId, languageId, subNodesValue.getKey(), surveyRequest);
									if (Objects.nonNull(serviceQuestions)
											&& !StringUtils.isEmpty(serviceQuestions.getType())
											&& serviceQuestions.getIsMandatory()) {
										if (!"text".equalsIgnoreCase(serviceQuestions.getType())
												&& CollectionUtils.isEmpty(responseList)) {
											addDataInErrorDetailMap(errorDetailMap,
													new ExcelErrorDetails(subNodesValue.getKey(), row,
															subNodesValue.getKey()
																	+ "  should match with options. "),
													keyCounter);
											responseList = Collections.EMPTY_LIST;
											keyCounter++;
										} else {
											if (serviceQuestions.getIsMandatory()
													&& CollectionUtils.isEmpty(responseList)) {
												addDataInErrorDetailMap(errorDetailMap,
														new ExcelErrorDetails(subNodesValue.getKey(), row,
																subNodesValue.getKey() + "  is mandatory to fill."),
														keyCounter);
												responseList = Collections.EMPTY_LIST;
												keyCounter++;
											}
										}
									}
									conditionCheckFlag = Boolean.TRUE;
									break;
								}
								if (surveyQues.getDependentQuestionResponse() != null
										&& !surveyQues.getDependentQuestionResponse().isEmpty()) {
									for (int depServiceQues = 0; depServiceQues < surveyQues
											.getDependentQuestionResponse().size(); depServiceQues++) {
										// this method helps for the survey Dependent Question Response Capture
										if (surveyQues.getDependentQuestionResponse().get(depServiceQues).getQuestion()
												.equalsIgnoreCase(subNodesValue.getKey())) {
											QuestionResponse questionResponse = surveyQues
													.getDependentQuestionResponse().get(depServiceQues);
											caseSetServiceImpl.serviceDepQuesCapture(quesResp, subNodesValue,
													surveyQues, index, tempQuestionResponseList, depServiceQues,
													responseList);
											if (Objects.nonNull(questionResponse)
													&& !StringUtils.isEmpty(questionResponse.getType())
													&& questionResponse.getIsMandatory()
													&& CollectionUtils.isEmpty(responseList)) {
												if (!"text".equalsIgnoreCase(questionResponse.getType())) {
													addDataInErrorDetailMap(errorDetailMap, new ExcelErrorDetails(
															subNodesValue.getKey(), row,
															subNodesValue.getKey()
																	+ "  should match with options. "),
															keyCounter);
													keyCounter++;
													responseList = Collections.EMPTY_LIST;
												} else {
													addDataInErrorDetailMap(errorDetailMap,
															new ExcelErrorDetails(subNodesValue.getKey(), row,
																	subNodesValue.getKey() + "  is mandatory to fill."),
															keyCounter);
													keyCounter++;
													responseList = Collections.EMPTY_LIST;
												}
											}
											break;
										}
										List<QuestionResponse> questionResponses = surveyQues
												.getDependentQuestionResponse();
										if (!questionResponses.isEmpty()) {
											QuestionResponse questionResponse = surveyQues
													.getDependentQuestionResponse().get(depServiceQues);
											if (!questionResponse.getDependentQuestionResponse().isEmpty()) {
												for (int secondLevelDependent = 0; secondLevelDependent < questionResponse
														.getDependentQuestionResponse()
														.size(); secondLevelDependent++) {
													QuestionResponse validateDependentQuestion = caseSetServiceImpl
															.secondLevelDepQuesCapture(quesResp, subNodesValue,
																	questionResponse, index, tempQuestionResponseList,
																	depServiceQues, responseList, secondLevelDependent);
													if (Objects.nonNull(validateDependentQuestion)
															&& !StringUtils.isEmpty(validateDependentQuestion.getType())
															&& CollectionUtils.isEmpty(responseList)
															&& validateDependentQuestion.getIsMandatory()) {
														if (!"text".equalsIgnoreCase(questionResponse.getType())) {
															addDataInErrorDetailMap(errorDetailMap,
																	new ExcelErrorDetails(subNodesValue.getKey(), row,
																			subNodesValue.getKey()
																					+ "  should match with given options. "),
																	keyCounter);
															keyCounter++;
															responseList = Collections.EMPTY_LIST;
														} else {
															addDataInErrorDetailMap(errorDetailMap,
																	new ExcelErrorDetails(subNodesValue.getKey(), row,
																			subNodesValue.getKey()
																					+ "  is mandatory to fill."),
																	keyCounter);
															keyCounter++;
															responseList = Collections.EMPTY_LIST;
														}
													}
												}
											}
										}
									}
								}
							}
						}

						regInfoListObj.setRegistrationInfo(tempRegistrationList);
						if (jsonNode.has("Created date")) {
							String date = jsonNode.get("Created date").textValue();
							if (!StringUtils.isEmpty(date)) {
								Date formattedDateAsDate = null;
								if (!"".equals(date) || date != null) {
									SimpleDateFormat inputFormat = new SimpleDateFormat("MM/dd/yy HH:mm");
									SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
									try {
										Date date1 = inputFormat.parse(date);
										String formattedDate = outputFormat.format(date1);
										formattedDateAsDate = outputFormat.parse(formattedDate);
									} catch (ParseException e) {
										throw new RuntimeException(e);
									}
								}
								regInfoListObj.setCreatedDate(formattedDateAsDate);
							}
						}
						if ("_uuid".equalsIgnoreCase(subNodesValue.getKey())) {
							regInfoListObj.setUuid(subNodesValue.getValue().asText().trim());
						}
					} else {
						for (RegistrationInfo ques : regInfoList) {
							// For registration question
							if (ques.getQuestionName().trim().equalsIgnoreCase(subNodesValue.getKey().trim())) {
								if (Objects.nonNull(ques) && !StringUtils.isEmpty(ques.getQuestionType())
										&& ques.getIsMandatory()) {
									if (!"text".equalsIgnoreCase(ques.getQuestionType())) {
										addDataInErrorDetailMap(errorDetailMap,
												new ExcelErrorDetails(subNodesValue.getKey(), row,
														subNodesValue.getKey()
																+ "  should match with given options. "),
												keyCounter);
										keyCounter++;
										break;
									} else {
										addDataInErrorDetailMap(errorDetailMap,
												new ExcelErrorDetails(subNodesValue.getKey(), row,
														subNodesValue.getKey() + "  is mandatory to fill."),
												keyCounter);
										keyCounter++;
										break;
									}
								}
								// For registration dependent question
								if (ques.getDependentQuestionsList() != null
										&& !ques.getDependentQuestionsList().isEmpty()) {
									for (int depQues = 0; depQues < ques.getDependentQuestionsList()
											.size(); depQues++) {
										RegistrationInfo registrationQuestions = ques.getDependentQuestionsList()
												.get(depQues);
										if (registrationQuestions.getName().trim().equalsIgnoreCase(
												subNodesValue.getKey().trim()) && ques.getIsMandatory()) {
											if (!"text".equalsIgnoreCase(registrationQuestions.getQuestionType())) {
												addDataInErrorDetailMap(errorDetailMap,
														new ExcelErrorDetails(subNodesValue.getKey(), row,
																subNodesValue.getKey()
																		+ "  should match with given options. "),
														keyCounter);
												keyCounter++;
												break;
											} else {
												addDataInErrorDetailMap(errorDetailMap,
														new ExcelErrorDetails(subNodesValue.getKey(), row,
																subNodesValue.getKey() + "  is mandatory to fill."),
														keyCounter);
												keyCounter++;
												break;
											}
										}
									}
								}
							}
						}
						int index = 0;
						for (QuestionResponse surveyQues : questionResponseList) {
							index++;
							if (surveyQues.getQuestion().equalsIgnoreCase(subNodesValue.getKey())) {
								SurveySectionQuestions surveyQuestions = getSurveyQuestionByCommunityIdAndLanguageIdAndQuestionAndSurveyAndSection(
										communityId, languageId, subNodesValue.getKey(), surveyRequest);
								if (Objects.nonNull(surveyQuestions) && !StringUtils.isEmpty(surveyQuestions.getType())
										&& surveyQuestions.getIsMandatory()) {
									if (!"text".equalsIgnoreCase(surveyQuestions.getType())) {
										addDataInErrorDetailMap(errorDetailMap,
												new ExcelErrorDetails(subNodesValue.getKey(), row,
														subNodesValue.getKey()
																+ "  should match with given options. "),
												keyCounter);
										keyCounter++;
										break;
									} else {
										addDataInErrorDetailMap(errorDetailMap,
												new ExcelErrorDetails(subNodesValue.getKey(), row,
														subNodesValue.getKey() + "  is mandatory to fill."),
												keyCounter);
										keyCounter++;
										break;
									}
								}
							}
							// Validate SecondLevelDependentQuestion
							if (surveyQues.getDependentQuestionResponse() != null
									&& !surveyQues.getDependentQuestionResponse().isEmpty()) {
								for (int depSurveyQues = 0; depSurveyQues < surveyQues.getDependentQuestionResponse()
										.size(); depSurveyQues++) {
									List<QuestionResponse> questionResponses = surveyQues
											.getDependentQuestionResponse();
									if (!questionResponses.isEmpty()) {
										QuestionResponse questionResponse = surveyQues.getDependentQuestionResponse()
												.get(depSurveyQues);
										boolean condition1 = questionResponse.getQuestion().trim()
												.equalsIgnoreCase(subNodesValue.getKey().trim()) && Objects.nonNull(questionResponse)
												&& !StringUtils.isEmpty(questionResponse.getType())
												&& questionResponse.getIsMandatory();
										if (condition1) {
if (!"text".equalsIgnoreCase(questionResponse.getType())) {
										addDataInErrorDetailMap(errorDetailMap, new ExcelErrorDetails(
												subNodesValue.getKey(), row,
												subNodesValue.getKey()
														+ "  should match with given options. "),
												keyCounter);
										keyCounter++;
										break;
} else {
										addDataInErrorDetailMap(errorDetailMap,
												new ExcelErrorDetails(subNodesValue.getKey(), row,
														subNodesValue.getKey() + "  is mandatory to fill."),
												keyCounter);
										keyCounter++;
										break;
}
}
										if (!questionResponse.getDependentQuestionResponse().isEmpty()) {
											for (int secondLevelDependent = 0; secondLevelDependent < questionResponse
													.getDependentQuestionResponse().size(); secondLevelDependent++) {
												QuestionResponse validateDependentQuestion = tempQuestionResponseList
														.get(index - 1).getDependentQuestionResponse()
														.get(depSurveyQues).getDependentQuestionResponse()
														.get(secondLevelDependent);
												boolean condition2 = Objects.nonNull(validateDependentQuestion)
														&& !StringUtils.isEmpty(validateDependentQuestion.getType())
														&& validateDependentQuestion.getIsMandatory() && validateDependentQuestion.getQuestion().trim()
														.equalsIgnoreCase(subNodesValue.getKey());
												if (condition2) {
if (!"text".equalsIgnoreCase(questionResponse.getType())) {
												addDataInErrorDetailMap(errorDetailMap,
														new ExcelErrorDetails(subNodesValue.getKey(), row,
																subNodesValue.getKey()
																		+ "  should match with given options. "),
														keyCounter);
												keyCounter++;
												break;
} else {
												addDataInErrorDetailMap(errorDetailMap,
														new ExcelErrorDetails(subNodesValue.getKey(), row,
																subNodesValue.getKey()
																		+ "  is mandatory to fill."),
														keyCounter);
												keyCounter++;
												break;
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
				RegistrationInfoList tempRegInfoListObj = new RegistrationInfoList();
				tempRegInfoListObj = regInfoListObj;
				tempRegInfoListObj.setLanguageId(languageId);
				registrationList.add(tempRegInfoListObj);
				surveysList.add(tempQuestionResponseList);
			}
			logger.info("Error Map {}" , errorDetailMap);
		}

		Long questionId = checkProfileQuestion(communityId, "Profile", true, languageId);

		Set<Integer> rowNumbers = errorDetailMap.values().stream().map(ExcelErrorDetails::getRowNo)
				.collect(Collectors.toSet());

		registrationList.removeIf(item -> rowNumbers.contains(registrationList.indexOf(item) + 1));
		if (rowNumbers != null) {
			for (Integer item : rowNumbers) {
				try {
					registrationList.remove(item.intValue() + 1);
				} catch (Exception e) {

				}
			}
		}
		surveysList.removeIf(item -> rowNumbers.contains(surveysList.indexOf(item) + 1));
		Long successCount = 0L;
		Long failedCount = 0L;
		List<String> failedUID = new LinkedList<>();
		for (int i = 0; i < registrationList.size(); i++) {

			try {

				DeviceDetails dd = new DeviceDetails();
				String serialNumber = registrationList.get(i).getUuid();
				dd.setSerialNumber(serialNumber);
				addApplicantRequest.setCommunityId(communityId);

				addApplicantRequest.setDeviceDetails(dd);
				addApplicantRequest.setRegistrationInfoList(registrationList.get(i));
				addApplicantRequest.setLaporTBUserFlag(Boolean.TRUE);
				addApplicantRequest.setUserType("Applicant");
				MasterSourceDTO masterSource = new MasterSourceDTO();

				// TODO :: Remove this condition after Demo

				if ("f0444753f024c3b7f7ca4c8de00a51cc".equalsIgnoreCase(communityId)) {
					MasterSourceDTO defaultMasterSource = new MasterSourceDTO();
					defaultMasterSource.setDataSource("Default");
					defaultMasterSource.setCommunityId(communityId);
					defaultMasterSource.setMasterSource("Default");
					masterSource = defaultMasterSource;
				} else {
					if (StringUtils.isEmpty(dataSourceId)) {
						masterSource = masterSourceService.getMasterSourceByName("Default");
						if (Objects.isNull(masterSource)) {
							MasterSourceDTO defaultMasterSource = new MasterSourceDTO();
							defaultMasterSource.setDataSource("Default");
							defaultMasterSource.setCommunityId(communityId);
							defaultMasterSource.setMasterSource("Default");
							masterSourceService.addMasterSource(defaultMasterSource);
							dataSourceId = defaultMasterSource.getMasterSourceId();
						}
					}
					if (StringUtils.isEmpty(masterSource.getMasterSourceId())) {
						masterSource = masterSourceService.getMasterSourceById(dataSourceId);
						if (StringUtils.isEmpty(masterSource.getDataSource())) {
							masterSource = masterSourceService.getMasterSourceByName("Default");
							if (Objects.isNull(masterSource)) {
								MasterSourceDTO defaultMasterSource = new MasterSourceDTO();
								defaultMasterSource.setDataSource("Default");
								defaultMasterSource.setCommunityId(communityId);
								defaultMasterSource.setMasterSource("Default");
								masterSourceService.addMasterSource(defaultMasterSource);
							}
						}
					}
				}

				if (Objects.isNull(masterSource.getDataSource())) {
					masterSource = masterSourceService.getMasterSourceById(dataSourceId);
				}
				CommunicationDetails communicationDetails = new CommunicationDetails();
				if (Objects.nonNull(addApplicantRequest.getCommunicationDetails())) {
					communicationDetails = addApplicantRequest.getCommunicationDetails();
					communicationDetails.setChannel(masterSource.getDataSource());
				} else {
					communicationDetails.setChannel(masterSource.getDataSource());
				}
				addApplicantRequest.setCommunicationDetails(communicationDetails);
				Profile profile = new Profile();
				for (RegistrationInfo infoData : registrationList.get(i).getRegistrationInfo()) {
					boolean condition3 = questionId != 0L && questionId.equals(Long.valueOf(infoData.getQuestionId())) && !infoData.getResponse().isEmpty();
					if (condition3) {
						profile.setNickName(infoData.getResponse().get(0));
					}
				}
				addApplicantRequest.setProfile(profile);
				addApplicantRequest.setDataSourceId(dataSourceId);
				AddApplicantResponse addApplicantResponse = userServiceImpl.addApplicant(addApplicantRequest, userDTO);
				Map<Long, LinkedList<QuestionResponse>> resMap = new HashMap<>();
				surveysList.get(i).get(0).getId();
				for (QuestionResponse checkSec : surveysList.get(i)) {

					for (Long checkSectionQID : sectionWiseQuestionId.keySet()) {

						Boolean qidFlag = sectionWiseQuestionId.get(checkSectionQID).contains(checkSec.getId());
						if (qidFlag) {
							resMap.computeIfAbsent(checkSectionQID, k -> new LinkedList<>()).add(checkSec);
							break;
						}

					}

				}

				Boolean firstCase = true;
				Long firstCaseId = 0L;
				for (Long sectionIde : resMap.keySet()) {
					AddCaseSetSurveyRequest addCaseSetSurveyRequest = new AddCaseSetSurveyRequest();
					UserDetails usd = new UserDetails();
					usd.setSerialNumber(serialNumber);
					addCaseSetSurveyRequest.setUserDetails(usd);
					addCaseSetSurveyRequest.setUserId(addApplicantResponse.getUserId());
					addCaseSetSurveyRequest.setCommunityId(communityId);
					addCaseSetSurveyRequest.setLanguageId(languageId);
					addCaseSetSurveyRequest.setSurveyId(surveyId);
					// addCaseSetSurveyRequest.setSectionId(sectionId != null ? sectionId :
					// surveyRequest.getSectionId());
					addCaseSetSurveyRequest.setSectionId(sectionIde);
					addCaseSetSurveyRequest.setQuestionResponse(resMap.get(sectionIde));
					addCaseSetSurveyRequest.setCommunicationDetails(communicationDetails);
					if (!firstCase) {
						addCaseSetSurveyRequest.setRefIdForMultipleSections(firstCaseId);
					}
					AddCaseSetForSurveyResponse addCaseSetForSurveyResponse = caseSetSurveyService
							.addCaseSetForSurvey(addCaseSetSurveyRequest, userDTO);
					if (firstCase) {
						firstCaseId = (addCaseSetForSurveyResponse.getCaseRefId());
						firstCase = false;

					}

//                AddCaseSetSurveyRequest addCaseSetSurveyRequest = new AddCaseSetSurveyRequest();
//                UserDetails usd = new UserDetails();
//                usd.setSerialNumber(serialNumber);
//                addCaseSetSurveyRequest.setUserDetails(usd);
//                addCaseSetSurveyRequest.setUserId(addApplicantResponse.getUserId());
//                addCaseSetSurveyRequest.setCommunityId(communityId);
//                addCaseSetSurveyRequest.setLanguageId(languageId);
//                addCaseSetSurveyRequest.setSurveyId(surveyId);
//                addCaseSetSurveyRequest.setSectionId(sectionId != null ? sectionId : surveyRequest.getSectionId());
//                addCaseSetSurveyRequest.setQuestionResponse(new LinkedList<>(surveysList.get(i)));
//                addCaseSetSurveyRequest.setCommunicationDetails(communicationDetails);
//                caseSetSurveyService.addCaseSetForSurvey(addCaseSetSurveyRequest, userDTO);
					JSONObject jsonObject = new JSONObject();
					jsonObject.put("id", surveyId);
					jsonObject.put("datasource", masterSource.getDataSource());
					jsonObject.put("total", successCount);

					logger.info("Adding data in MasterSourceMapping document");

					MasterSourceMappingDTO masterSourceMapping = new MasterSourceMappingDTO();
					masterSourceMapping.setCommunityId(communityId);
					masterSourceMapping.setType("Survey");
					masterSourceMapping.setSurvey(Collections.singletonList(jsonObject));
					logger.info("master source mapping {}" , masterSourceMapping.toString());
					masterSourceMappingService.addMasterSourceMapping(masterSourceMapping);

					successCount++;
				}
			} catch (Exception ex) {
				logger.error("Exception for {} Exception", registrationList.get(i).getUuid(), ex);
			}

		}
		File excel = null;
		List<ExcelErrorDetails> excelErrorDetails = addExcelErrorDetailList(errorDetailMap);
		String body = "Uploaded " + name + " file with " + successCount
				+ " success records. \n Records are limited to 5000 rows per upload.";
		logger.info("Mailing.....");
		MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(mailFrom, mailTo, null, "Bulk Survey Upload", body);

		ExcelErrorLogs errorLogs = new ExcelErrorLogs();
		if (!CollectionUtils.isEmpty(excelErrorDetails)) {
			errorLogs = caseServiceAsync.addExcelErrorLogs(communityId, languageId, name, excelErrorDetails);
			excel = caseServiceAsync.createExcel(errorLogs);
			mailUtilityDTO.setFiles(new File[] { excel });
		}
		try {
			sendgridMailUtility.sendEmail(mailUtilityDTO);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		stopWatch.stop();
		logger.info("Upload Time taken " + stopWatch.getTotalTimeMillis());
	}

    
public List<ExcelErrorDetails> addExcelErrorDetailList(Map<Integer,ExcelErrorDetails> errorDetailsMap){
List<ExcelErrorDetails> responseList = new ArrayList<>();
if (MapUtils.isNotEmpty(errorDetailsMap)) {
responseList = new ArrayList<>(errorDetailsMap.values());
}
return responseList;

}
    public void addDataInErrorDetailMap(Map<Integer, ExcelErrorDetails> map, ExcelErrorDetails value, Integer keyCounter) {
        map.put(keyCounter, value);
    }

    private SurveySectionQuestions getSurveyQuestionByCommunityIdAndLanguageIdAndQuestion(String communityId, Long languageId, String question) {
        return surveySectionQuestionsRepository
                .findByCommunityIdAndLanguageIdAndQuestionAndIsActiveTrue
                        (communityId, languageId, question);
    }
    
    private SurveySectionQuestions getSurveyQuestionByCommunityIdAndLanguageIdAndQuestionAndSurveyAndSection(String communityId, Long languageId, String question,GetSurveySectionQuestionsBySectionIdRequest surveyRequest ) {
        return surveySectionQuestionsRepository
                .findByCommunityIdAndLanguageIdAndQuestionAndSurveyIdAndSectionIdAndIsActiveTrue
                        (communityId, languageId, question,surveyRequest.getSurveyId(),surveyRequest.getSectionId());
    }

    private Long checkProfileQuestion(String communityId, String commonIdentifier, Boolean isActive, long languageId) {
        Long questionId = 0L;
        try {
            RegistrationQuestions regQuestion = regQuestionRepo.findByCommunityIdAndCommonIdentifierAndIsActiveAndLanguageId(communityId, commonIdentifier, isActive, languageId);
            if (regQuestion != null) {
                questionId = regQuestion.getQuestionId();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return questionId;
    }
}
