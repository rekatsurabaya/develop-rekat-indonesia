package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponseAnalysis;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.response.GetServiceAnalysisByCommunityIdResponse;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.core.config.PermissionConfig;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.getinvolved.request.GetQuestionsByServiceRequest;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.request.GetServiceByCommunityIdRequest;
import com.dure.imonitor.getinvolved.response.*;
import com.dure.imonitor.getinvolved.service.GetInvolvedService;
import com.dure.imonitor.getinvolved.service.RegistrationService;
import com.dure.imonitor.master.model.MasterDistrictCommunitywise;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.nearme.model.Nearme;
import com.dure.imonitor.nearme.repos.NearmeRepository;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.response.GetApplicantByFilterResponse;
import com.google.gson.Gson;
import net.sf.json.JSONArray;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;

@Component
public class AnalyticsExcelGenerationUtil {

    private static final Logger logger = LogManager.getLogger(AnalyticsExcelGenerationUtil.class);

    @Value("${dure.survey.analytics.excel.path}")
    private String surveyAnalyticsExcelPath;

    @Autowired
    MongoTemplate mongoTemplate;

    @Autowired
    UserRepository userRepository;

    @Autowired
    private GetInvolvedService getInvolvedService;

    @Autowired
    private CaseSetServiceUtil caseSetServiceUtil;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private NearmeRepository nearmeRepository;

    @Autowired
    CaseSetServiceRepository caseSetServiceRepository;

    int count=0;
    Row rowhead=null;
    UserDTO userDTO = new UserDTO();
    Map<String, String> translations=null;
    SXSSFWorkbook workbook = null;

    public String analyticsExcelGeneration(Map<Long, GetApplicantByFilterResponse> userApplication,
                                           List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdResponseList,
                                           String communityId, Long languageId, Boolean scheduledFlag, Long serviceId, Long roleId) {
        try {
            translations = getTranslations(communityId, languageId);
            SXSSFWorkbook workbook = createWorkbookWithHeader(translations, communityId);
            Sheet sheet = workbook.getSheetAt(0);
            CellStyle cellStyle = createCellStyle(workbook);

            Map<String, String> locationMasterMap = getLocationMasterMap(communityId);
            Map<Long, String> healthWorkerDetails = getHealthWorkerDetails(communityId);
            HashMap<String, Long> column = new HashMap<>();
            LinkedList<String> columnName = new LinkedList<>();

            populateServiceQuestions(communityId, languageId, column, columnName, sheet);
            populateRegistrationQuestions(communityId, languageId, column, columnName, sheet);

            fillSheetWithData(userApplication, getServiceAnalysisByCommunityIdResponseList, communityId, locationMasterMap, healthWorkerDetails, column, columnName, sheet, cellStyle);

            return saveWorkbook(workbook, communityId, languageId, roleId, scheduledFlag);

        } catch (BaseException e) {
            logger.error(e);
            throw e;
        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
    }

    private Map<String, String> getTranslations(String communityId, Long languageId) {
        Query query = new Query(Criteria.where("communityId").is(communityId))
                .addCriteria(Criteria.where("languageId").is(languageId))
                .addCriteria(Criteria.where("labelType").is("Dashboard"))
                .addCriteria(Criteria.where("isactive").is(true));
        query.fields().include("label");
        try {
            return mongoTemplate.findOne(query, Translations.class).getLabel();
        } catch (Exception e) {
            logger.info("Translation Not found");
            return new HashMap<>();
        }
    }

    private SXSSFWorkbook createWorkbookWithHeader(Map<String, String> translations, String communityId) {
        workbook = new SXSSFWorkbook();
        Sheet sheet = workbook.createSheet("ServiceyAnalysis");
        rowhead = sheet.createRow(0);

        // Set header cells
        setHeaderCell(rowhead, 0, translations, "Issue ID");
        setHeaderCell(rowhead, 1, translations, "UserId");
        setHeaderCell(rowhead, 2, translations, "HealthWorkerId");
        setHeaderCell(rowhead, 3, translations, "HealthWorkerUserName");
        setHeaderCell(rowhead, 4, translations, "Reported Date");
        setHeaderCell(rowhead, 5, translations, "Validation Date");
        setHeaderCell(rowhead, 6, translations, "Case Closure Date");
        setHeaderCell(rowhead, 7, translations, "Issue Name");
        setHeaderCell(rowhead, 8, translations, "Channel Type");
        setHeaderCell(rowhead, 9, translations, "Address");
        setHeaderCell(rowhead, 10, translations, "Case Raised Province");
        setHeaderCell(rowhead, 11, translations, "Case Raised District");
        setHeaderCell(rowhead, 12, translations, "GPS/Registration Province");
        setHeaderCell(rowhead, 13, translations, "GPS/Registration District");
        setHeaderCell(rowhead, 14, translations, "Onboarding Date");
        setHeaderCell(rowhead, 15, translations, "Case Status");
        setHeaderCell(rowhead, 16, translations, "Case Comments");
        setHeaderCell(rowhead, 17, translations, "Facility Name");
        setHeaderCell(rowhead, 18, translations, "Validated By");
        setHeaderCell(rowhead, 19, translations, "Resolved By");

        if ("46a21c34d7461fd0e8c5041e48e3eb07".equalsIgnoreCase(communityId)) {
            setHeaderCell(rowhead, 20, translations, "Type Of Patient");
            count=20;
        }else count = 19;

        return workbook;
    }

    private void setHeaderCell(Row rowhead, int index, Map<String, String> translations, String key) {
        rowhead.createCell(index).setCellValue(translations.getOrDefault(key, key));
    }

    private CellStyle createCellStyle(SXSSFWorkbook workbook) {
        CellStyle cellStyle = workbook.createCellStyle();
        CreationHelper createHelper = workbook.getCreationHelper();
        cellStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd-MMM-yy"));
        return cellStyle;
    }

    private Map<String, String> getLocationMasterMap(String communityId) {
        Query locationQuery = new Query(Criteria.where("communityId").is(communityId));
        List<MasterProvinceCommunitywise> masterProvince = mongoTemplate.find(locationQuery, MasterProvinceCommunitywise.class);
        List<MasterDistrictCommunitywise> masterDistrict = mongoTemplate.find(locationQuery, MasterDistrictCommunitywise.class);

        Map<String, String> locationMasterMap = new HashMap<>();
        for (MasterProvinceCommunitywise province : masterProvince) {
            locationMasterMap.put(String.valueOf(province.getProvincealiasname()), province.getProvincename());
        }
        for (MasterDistrictCommunitywise district : masterDistrict) {
            locationMasterMap.put(String.valueOf(district.getDistrictaliasname()), district.getDistrictname());
        }
        return locationMasterMap;
    }

    private Map<Long, String> getHealthWorkerDetails(String communityId) {
        Map<Long, String> healthWorkerDetails = new HashMap<>();
        List<User> healthworkerList = userRepository.findByCommunityIdAndRoleTypeAndIsActiveTrue(communityId, "Health Worker");
        for (User user : healthworkerList) {
            if (user.getUserName() != null) {
                healthWorkerDetails.put(user.getId(), user.getUserName());
            }
        }
        return healthWorkerDetails;
    }
    private GetServiceByCommunityIdRequest getServiceByCOmmunityRequest(String communityId, Long languageId){

        GetServiceByCommunityIdRequest getServiceByCommunityIdRequest = new GetServiceByCommunityIdRequest();
        getServiceByCommunityIdRequest.setCommunityId(communityId);
        getServiceByCommunityIdRequest.setLanguageId(languageId);
        getServiceByCommunityIdRequest.setType("dashboard");
        getServiceByCommunityIdRequest.setCommunityService(false);
        return  getServiceByCommunityIdRequest;
    }
    private void populateServiceQuestions(String communityId, Long languageId, HashMap<String, Long> column, LinkedList<String> columnName, Sheet sheet) {
        GetQuestionsByServiceRequest getQuestionsByServiceRequest = new GetQuestionsByServiceRequest();
        getQuestionsByServiceRequest.setCommunityId(communityId);
        getQuestionsByServiceRequest.setLanguageId(languageId);
        GetServiceByCommunityIdRequest getServiceByCommunityIdRequest = getServiceByCOmmunityRequest(communityId, languageId);
        List<GetServiceByCommunityIdResponse> serviceLists = getInvolvedService
                .getServiceByCommunityId(getServiceByCommunityIdRequest, userDTO);
        for (GetServiceByCommunityIdResponse services : serviceLists) {
            Long serviceIdforques = services.getId();
            getQuestionsByServiceRequest.setServiceId(serviceIdforques);

            List<GetQuestionsByServiceResponse> serviceQuestionsResponseList = getInvolvedService
                    .getQuestionsByServiceIdForDashboard(getQuestionsByServiceRequest, userDTO);

            processServiceQuestions(serviceQuestionsResponseList, column, columnName);
        }
    }

    private void processServiceQuestions(List<GetQuestionsByServiceResponse> serviceQuestionsResponseList, HashMap<String, Long> column, LinkedList<String> columnName) {
        for (GetQuestionsByServiceResponse questionResponse : serviceQuestionsResponseList) {
            for (ServiceQuestionnaireResponse serviceQuestionnaireResponse : questionResponse.getQuestionnaire()) {
                if (serviceQuestionnaireResponse.getIsActive() != null && serviceQuestionnaireResponse.getIsActive()) {
                    processServiceQuestionnaireResponse(serviceQuestionnaireResponse, column, columnName);
                }
            }
        }
    }

    private void processServiceQuestionnaireResponse(ServiceQuestionnaireResponse serviceQuestionnaireResponse, HashMap<String, Long> column, LinkedList<String> columnName) {
        String serviceparentQuestionName = serviceQuestionnaireResponse.getQuestion();
        if (serviceparentQuestionName == null) {
            return;
        }
        serviceparentQuestionName = serviceparentQuestionName.trim();
        count++;
        columnName.add(String.valueOf(serviceQuestionnaireResponse.getId()) + "_" + serviceparentQuestionName);
        column.put(serviceQuestionnaireResponse.getId() + "_" + serviceparentQuestionName, (long) count);
        rowhead.createCell(count).setCellValue(serviceparentQuestionName);

        // Process dependent questions
        count = caseSetServiceUtil.processDependentQuestionsforServiceQues(
                serviceQuestionnaireResponse.getDependentQuestionsList(), column, columnName, rowhead, count, new HashSet<>());

        // Process sub-dependent questions
        processSubDependentQuestions(serviceQuestionnaireResponse.getDependentQuestionsList(), column, columnName);
    }

    private void processSubDependentQuestions(List<DependentQuestionsResponse> subDependentQuestions, HashMap<String, Long> column, LinkedList<String> columnName) {
        if (subDependentQuestions != null && !subDependentQuestions.isEmpty()) {
            for (DependentQuestionsResponse subdependentQuestion : subDependentQuestions) {
                if (subdependentQuestion != null && subdependentQuestion.getIsActive()) {
                    String serviceSubdependentQuestionName = subdependentQuestion.getQuestion().trim();
                    List<DependentQuestionsResponse> dependentQuestionsList = subdependentQuestion.getDependentQuestionsList();

                    if (dependentQuestionsList != null && !dependentQuestionsList.isEmpty()) {
                        DependentQuestionsResponse dependentQuestiondata = dependentQuestionsList.get(0);

                        if (dependentQuestiondata != null) {
                            long id = dependentQuestiondata.getQuestionId();
                            String columnKey = String.valueOf(id) + "_" + serviceSubdependentQuestionName;

                            // Check if the columnKey already exists in columnName
                            if (!columnName.contains(columnKey)) {
                                count++;
                                columnName.add(columnKey);
                                rowhead.createCell(count).setCellValue(serviceSubdependentQuestionName);
                            }
                        }
                    }
                }
            }
        }
    }

    private void populateRegistrationQuestions(String communityId, Long languageId, HashMap<String, Long> column, LinkedList<String> columnName, Sheet sheet) {
        GetRegistrationQuestionsRequest registrationQuestionsRequest = new GetRegistrationQuestionsRequest();
        registrationQuestionsRequest.setCommunityId(communityId);
        registrationQuestionsRequest.setLanguageId(languageId);

        List<GetRegistrationQuestionsResponse> questionsList = registrationService
                .getRegistrationQuestionsForDashboard(registrationQuestionsRequest, userDTO);
        logger.info("questionsResponseList {}",new Gson().toJson(questionsList));
        // Main loop to process parent and dependent questions
        for (GetRegistrationQuestionsResponse question : questionsList) {
            RegistrationQuestionResponse parentQuestion = question.getQuestionList().get(0);
            if (parentQuestion.getIsActive() != null
                    && parentQuestion.getIsActive()) {
                String parentQuestionName = parentQuestion.getName();
                if (parentQuestionName == null) {
                    continue;
                }
                if (!"Image".equalsIgnoreCase(parentQuestion.getType())) {
                    count++;
                    columnName.add(parentQuestionName);
                    column.put(parentQuestionName, (long) count);
                    rowhead.createCell(count).setCellValue(parentQuestionName);
                }

                // Process dependent questions of this parent question
                for (RegistrationDependentQuestionsResponse dependentQuestion : parentQuestion
                        .getDependentQuestionsList()) {
                    count = caseSetServiceUtil.processDependentQuestionsforRegistrationQues(dependentQuestion, 1, column, columnName,
                            rowhead, count);
                }
            }
        }
    }

    private void fillCaseSetServiceDetails(List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdResponseList, Row rows, Map<String, String> locationMasterMap, int i){
        CaseSetForService caseSetForService = caseSetServiceRepository
                .findById(getServiceAnalysisByCommunityIdResponseList.get(i).getCaseId()).get();
        if (caseSetForService != null) {

            String province = "";
            String district = "";
            if (caseSetForService.getLocationDetails() != null
                    && Objects.nonNull(caseSetForService.getLocationDetails())) {
                for (String location : locationMasterMap.keySet()) {
                    if (caseSetForService.getLocationDetails().getProvince() != null
                            && location.contains(caseSetForService.getLocationDetails().getProvince())) {
                        province = locationMasterMap.get(location);
                    }
                    if (caseSetForService.getLocationDetails().getDistrict() != null
                            && location.contains(caseSetForService.getLocationDetails().getDistrict())) {
                        district = locationMasterMap.get(location);
                    }
                }
                if(caseSetForService.getUserRegLocationDetails()!=null) {
                    rows.createCell(12)
                            .setCellValue(caseSetForService.getUserRegLocationDetails().getProvince() != null
                                    ? caseSetForService.getUserRegLocationDetails().getProvince()
                                    : "");

                    rows.createCell(13)
                            .setCellValue(caseSetForService.getUserRegLocationDetails().getDistrict() != null
                                    ? caseSetForService.getUserRegLocationDetails().getDistrict()
                                    : "");
                }

                rows.createCell(10)
                        .setCellValue(caseSetForService.getLocationDetails().getProvince() != null
                                ? caseSetForService.getLocationDetails().getProvince()
                                : "");

                rows.createCell(11)
                        .setCellValue(caseSetForService.getLocationDetails().getDistrict() != null
                                ? caseSetForService.getLocationDetails().getDistrict()
                                : "");

            }
            Nearme nearme;
            if(caseSetForService.getNearmeCaseIdDetails()!=null) {
                nearme  = nearmeRepository.findById(caseSetForService.getNearmeCaseIdDetails().getId());
            }else {
                nearme = null;
            }

            rows.createCell(17).setCellValue(
                    (nearme != null && nearme.getName() != null) ? nearme.getName() : "");


        }
    }
    private void fillSheetWithData(Map<Long, GetApplicantByFilterResponse> userApplication,
                                   List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdResponseList,
                                   String communityId, Map<String, String> locationMasterMap, Map<Long, String> healthWorkerDetails,
                                   HashMap<String, Long> column, LinkedList<String> columnName, Sheet sheet, CellStyle cellStyle) {
        for (int i = 0; i < getServiceAnalysisByCommunityIdResponseList.size(); i++) {

            if (getServiceAnalysisByCommunityIdResponseList.get(i).getUserId() != null) {

                Row rows = sheet.createRow(i + 1);
                rows.createCell(0).setCellValue(getServiceAnalysisByCommunityIdResponseList.get(i).getCaseId());

                rows.createCell(1).setCellValue(getServiceAnalysisByCommunityIdResponseList.get(i).getUserId());

                Cell cell = rows.createCell(4);
                cell.setCellStyle(cellStyle);
                cell.setCellValue(getServiceAnalysisByCommunityIdResponseList.get(i).getCreatedDate());

                Cell cell3 = rows.createCell(5);
                cell3.setCellStyle(cellStyle);

                Cell cell4 = rows.createCell(6);
                cell4.setCellStyle(cellStyle);

                if (getServiceAnalysisByCommunityIdResponseList.get(i).getCaseHistory() != null
                        && !getServiceAnalysisByCommunityIdResponseList.get(i).getCaseHistory().isEmpty()) {
                    for (CaseStatus caseStatus : getServiceAnalysisByCommunityIdResponseList.get(i)
                            .getCaseHistory()) {
                        if ("Resolved".equalsIgnoreCase(caseStatus.getStatus())) {
                            cell4.setCellValue(caseStatus.getCreatedDate());
                        }
                        if ("Validated".equalsIgnoreCase(caseStatus.getStatus())) {
                            cell3.setCellValue(caseStatus.getCreatedDate());
                        }

                    }
                }

                if (getServiceAnalysisByCommunityIdResponseList.get(i).getCompleteCaseStatus() != null
                        && getServiceAnalysisByCommunityIdResponseList.get(i).getCompleteCaseStatus()
                        .getStatus() != null
                        && "Resolved"
                        .equalsIgnoreCase(getServiceAnalysisByCommunityIdResponseList.get(i).getCompleteCaseStatus().getStatus())) {
                    cell4.setCellValue(getServiceAnalysisByCommunityIdResponseList.get(i).getCompleteCaseStatus()
                            .getCreatedDate());
                } else if (getServiceAnalysisByCommunityIdResponseList.get(i).getCompleteCaseStatus() != null
                        && getServiceAnalysisByCommunityIdResponseList.get(i).getCompleteCaseStatus()
                        .getStatus() != null
                        && "Validated"
                        .equalsIgnoreCase(getServiceAnalysisByCommunityIdResponseList.get(i).getCompleteCaseStatus().getStatus())) {
                    cell3.setCellValue(getServiceAnalysisByCommunityIdResponseList.get(i).getCompleteCaseStatus()
                            .getCreatedDate());
                }
                fillCaseSetServiceDetails(getServiceAnalysisByCommunityIdResponseList, rows, locationMasterMap,i);
                if (getServiceAnalysisByCommunityIdResponseList.get(i).getCaseStatus() != null
                        && !getServiceAnalysisByCommunityIdResponseList.get(i).getCaseStatus().isEmpty()) {
                    rows.createCell(15)
                            .setCellValue(translations.containsKey(getServiceAnalysisByCommunityIdResponseList
                                    .get(i).getCompleteCaseStatus().getStatus())
                                    ? translations.get(getServiceAnalysisByCommunityIdResponseList.get(i)
                                    .getCompleteCaseStatus().getStatus())
                                    : getServiceAnalysisByCommunityIdResponseList.get(i)
                                    .getCompleteCaseStatus().getStatus());
                    if (getServiceAnalysisByCommunityIdResponseList.get(i).getCompleteCaseStatus()
                            .getCaseStatusResponse() != null
                            && getServiceAnalysisByCommunityIdResponseList.get(i).getCompleteCaseStatus()
                            .getCaseStatusResponse().getComments() != null) {
                        rows.createCell(16).setCellValue(getServiceAnalysisByCommunityIdResponseList.get(i)
                                .getCompleteCaseStatus().getCaseStatusResponse().getComments());
                    }

                    if ("Validated"
                            .equalsIgnoreCase(getServiceAnalysisByCommunityIdResponseList.get(i).getCompleteCaseStatus().getStatus())) {
                        rows.createCell(18).setCellValue(getServiceAnalysisByCommunityIdResponseList.get(i)
                                .getCompleteCaseStatus().getCaseResponderEmail());
                    } else {
                        rows.createCell(18).setCellValue("");
                    }

                    if ("Resolved"
                            .equalsIgnoreCase(getServiceAnalysisByCommunityIdResponseList.get(i).getCompleteCaseStatus().getStatus())) {
                        rows.createCell(19).setCellValue(getServiceAnalysisByCommunityIdResponseList.get(i)
                                .getCompleteCaseStatus().getCaseResponderEmail());
                    } else {
                        rows.createCell(19).setCellValue("");
                    }


                    if ("46a21c34d7461fd0e8c5041e48e3eb07".equalsIgnoreCase(communityId)) {
                        if(userApplication.get(getServiceAnalysisByCommunityIdResponseList.get(i).getUserId())!=null) {
                            if (userApplication.get(getServiceAnalysisByCommunityIdResponseList.get(i).getUserId()).isIndexUser()) {
                                rows.createCell(20).setCellValue("Index User");
                            } else if (null != userApplication.get(getServiceAnalysisByCommunityIdResponseList.get(i).getUserId()).getIndexUserId()) {
                                rows.createCell(20).setCellValue("Household contact");
                            } else {
                                rows.createCell(20).setCellValue("");
                            }
                        }else {
                            rows.createCell(20).setCellValue("");
                        }

                    }

                }


                rows.createCell(7)
                        .setCellValue(getServiceAnalysisByCommunityIdResponseList.get(i).getServiceName());
                rows.createCell(8)
                        .setCellValue(getServiceAnalysisByCommunityIdResponseList.get(i).getChannelType() != null
                                ? getServiceAnalysisByCommunityIdResponseList.get(i).getChannelType()
                                : "Mobile App");

                if (getServiceAnalysisByCommunityIdResponseList.get(i) != null) {
                    Long healthWorkerId = getServiceAnalysisByCommunityIdResponseList.get(i).getHealthWorkerId();

                    if (healthWorkerId != null && healthWorkerId != 0) {
                        rows.createCell(2).setCellValue(healthWorkerId);
                    } else {
                        rows.createCell(2).setCellValue((String) null);
                    }
                }

                rows.createCell(3).setCellValue(
                        (getServiceAnalysisByCommunityIdResponseList.get(i).getHealthWorkerUsername() != null)
                                ? getServiceAnalysisByCommunityIdResponseList.get(i).getHealthWorkerUsername()
                                : null);

                if (getServiceAnalysisByCommunityIdResponseList.get(i).getLocationDetails() != null
                        && getServiceAnalysisByCommunityIdResponseList.get(i).getLocationDetails()
                        .getAddress() != null) {
                    rows.createCell(9).setCellValue(
                            getServiceAnalysisByCommunityIdResponseList.get(i).getLocationDetails().getAddress());
                }

                if (getServiceAnalysisByCommunityIdResponseList.get(i).getQuestionResponseAnalysis() != null) {
                    for (QuestionResponseAnalysis qr : getServiceAnalysisByCommunityIdResponseList.get(i)
                            .getQuestionResponseAnalysis()) {
                        if (qr.getQuestionName() != null)
                            serviceQuesMapping(column, columnName, 1, rows, qr); // in this method the answer to
                        // service ques gets mapped to
                        // corresponding column
                        if (qr.getDependentQuestionResponse() != null
                                && qr.getDependentQuestionResponse().size() > 0) {
                            serviceDepQues(column, columnName, rows, qr.getDependentQuestionResponse(),
                                    qr.getQuestionId(), i);
                        }
                    }
                    if (userApplication.containsKey((getServiceAnalysisByCommunityIdResponseList.get(i).getUserId())) ){
                        GetApplicantByFilterResponse regDetails = userApplication.get((getServiceAnalysisByCommunityIdResponseList.get(i).getUserId()));
                        if (regDetails.getRegistrationInfoList() != null && regDetails.getRegistrationInfoList().getQuestionAnswerList() != null) {
                            regestrationInfoMapping(column, columnName, rows, regDetails, workbook, cellStyle);

                        }
                    }
                }
            }
        }
    }

    private void regestrationInfoMapping(HashMap<String, Long> column, LinkedList<String> columnName, Row rows,
                                         GetApplicantByFilterResponse regDetails, SXSSFWorkbook workbook, CellStyle cellStyle) {

        Cell cell = rows.createCell(14); // onboarding date column number needs to be set here
        cell.setCellStyle(cellStyle);
        cell.setCellValue(regDetails.getOnboardingDate());
        List<JSONObject> regQuestionAnswerList = regDetails.getRegistrationInfoList().getQuestionAnswerList();
        for (JSONObject regQuesAnswers : regQuestionAnswerList) {
            try {
                if (regQuesAnswers.get("name") != null && regQuesAnswers.get("responseList") != null) {
                    for (String columns : columnName) {
                        if (columns.equalsIgnoreCase(regQuesAnswers.get("name").toString())) {
                            JSONArray jsonArray = regQuesAnswers.getJSONArray("responseList");
                            if (jsonArray.size() != 0) {
                                rows.createCell(Integer.valueOf(Long.toString(column.get(columns))))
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

    private void serviceDepQues(HashMap<String, Long> column, LinkedList<String> columnName, Row rows,
                                List<QuestionResponseAnalysis> qr, Long mainQuestionId, int i) {
        for (QuestionResponseAnalysis quesRespo : qr) {
            serviceDepQuesMapping(column, columnName, i, rows, quesRespo, mainQuestionId); // Pass 'i' here
            if (quesRespo.getDependentQuestionResponse() != null
                    && !quesRespo.getDependentQuestionResponse().isEmpty()) {
                serviceDepQues(column, columnName, rows, quesRespo.getDependentQuestionResponse(), mainQuestionId, i);
            }
        }
    }
    private void serviceQuesMapping(HashMap<String, Long> column, LinkedList<String> columnName, int i, Row rows,
                                    QuestionResponseAnalysis qr) {
        for (String columnNam : columnName) {
            boolean condition = qr.getQuestionName() != null && columnNam
                    .equalsIgnoreCase(String.valueOf(qr.getQuestionId()) + "_" + qr.getQuestionName().trim()) && qr.getResponse() != null && !qr.getResponse().isEmpty();
            if (condition) {
                String[] response = new String[qr.getResponse().size()];
                for (int m = 0; m < qr.getResponse().size(); m++) {
                    response[m] = qr.getResponse().get(m);
                }
                String resp = String.join(",", response);
                rows.createCell(Integer.valueOf(Long.toString(column.get(columnNam)))).setCellValue(resp);
                break;
            }
        }

    }

    private void serviceDepQuesMapping(HashMap<String, Long> column, LinkedList<String> columnName, int i, Row rows,
                                       QuestionResponseAnalysis qr, Long mainQuestionId) {
        for (String columnNam : columnName) {
            boolean condition = qr.getQuestionName() != null
                    && columnNam.equalsIgnoreCase(String.valueOf(mainQuestionId) + "_" + qr.getQuestionName().trim()) && qr.getResponse() != null && !qr.getResponse().isEmpty();
            if (condition) {
                String[] response = new String[qr.getResponse().size()];
                for (int m = 0; m < qr.getResponse().size(); m++) {
                    response[m] = qr.getResponse().get(m);
                }
                String resp = String.join(",", response);

                Long columnIndex = column.get(columnNam);
                if (columnIndex != null) {
                    rows.createCell(columnIndex.intValue()).setCellValue(resp);
                } else {
                    // Handle the case where the column name is not found in the map
                    System.err.println("Column name not found in map: " + columnNam);
                }
                break;
            }
        }
    }
    private String saveWorkbook(SXSSFWorkbook workbook, String communityId, Long languageId, Long roleId, Boolean scheduledFlag) throws IOException, IOException {
        String fileName = (roleId != null) ? "/service-" + communityId + "-" + languageId + "-" + roleId + ".xlsx"
                : "/service-" + communityId + "-" + languageId + ".xlsx";
        File file = new File(surveyAnalyticsExcelPath.concat(fileName));
        File directory = new File(surveyAnalyticsExcelPath);
        if (!directory.exists()) directory.mkdir();
        try (FileOutputStream fileOut = new FileOutputStream(surveyAnalyticsExcelPath.concat(fileName))) {
            workbook.write(fileOut);
        }
        workbook.dispose();
        workbook.close();
        new PermissionConfig(surveyAnalyticsExcelPath.concat(fileName));
        return surveyAnalyticsExcelPath.concat(fileName);
    }
}
