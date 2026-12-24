package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.constants.CaseSetConstants;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.pojo.*;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.request.DownloadPdfReportByUserIdRequest;
import com.dure.imonitor.cases.response.QuestionResponseData;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.LocationDetails;
import lombok.RequiredArgsConstructor;
import net.sf.json.JSONObject;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
@RequiredArgsConstructor
public class CaseSetUtil {
    private CaseSetServiceRepository caseSetServiceRepository;
    public void saveCaseSetForService(String communityId, Long languageId, CaseSetForService caseSetForService, List<ServiceQuestionOptionResponseData> serviceQuestionOptionResponseDataList, User updateUserData) {
        for (ServiceQuestionOptionResponseData serviceQuestOptResData : serviceQuestionOptionResponseDataList) {
            caseSetForService.setId(SequenceGenerator.generateSequence(CaseSetForService.SEQUENCE_NAME));
            caseSetForService.setCommunityId(communityId);
            caseSetForService.setLanguageId(languageId);
            caseSetForService.setUserId(updateUserData.getId());
            caseSetForService.setServiceId(serviceQuestOptResData.getServiceId());
            caseSetForService.setServiceName(serviceQuestOptResData.getServiceName());
            UserDetails userDetails = new UserDetails();
            userDetails.setSerialNumber(updateUserData.getDeviceDetails().getSerialNumber());
            caseSetForService.setUserDetails(userDetails);
            CaseStatus caseStatus = new CaseStatus();
            caseStatus.setId(1);
            caseStatus.setStatus("Open");
            caseStatus.setCreatedDate(new Date());
            caseStatus.setLastModifiedDate(new Date());
            caseSetForService.setCaseStatus(caseStatus);
            caseSetForService.setLocationDetails(updateUserData.getLocationDetails());
            caseSetForService.setQuestionResponse(serviceQuestOptResData.getQuestionResponseList());
            caseSetForService.setIsActive(true);
            caseSetForService.setCreatedDate(new Date());
            caseSetServiceRepository.save(caseSetForService);
        }
    }

    public void prepareVariablesIfCaseSetForServiceNotEmpty(DownloadPdfReportByUserIdRequest downloadPdfReportByUserIdRequest, Community community, List<CaseSetForService> caseSetForServiceList, Map<String, Object> variables) {
        if (caseSetForServiceList != null && !caseSetForServiceList.isEmpty()) {
            for (CaseSetForService add : caseSetForServiceList) {
                try {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(
                                    ((new URL(
                                            "https://oneimpact-next-generation-default-rtdb.firebaseio.com/"
                                                    + downloadPdfReportByUserIdRequest.getCommunityId()
                                                    + "/discussionboard/"
                                                    + downloadPdfReportByUserIdRequest.getUserId()
                                                    + ".json")).openConnection()).getInputStream(),
                                    StandardCharsets.UTF_8));

                    StringBuilder sb = new StringBuilder();
                    for (int c; (c = reader.read()) >= 0; )
                        sb.append((char) c);
                    String response = sb.toString();
                    prepareVariableByResponse(variables, response);
                } catch (Exception e) {
                    List<AdminUserChat> chatDetails = new ArrayList<>();
                    variables.put(CaseSetConstants.ADMIN_USER_CHAT_SIZE, chatDetails.size());
                    variables.put(CaseSetConstants.ADMIN_USER_CHAT_LIST, chatDetails);
                }
                variables.put("address", Optional.ofNullable(add.getLocationDetails())
                        .map(LocationDetails::getAddress)
                        .orElse(""));
                variables.put("issueReportedOn", add.getServiceName());
                variables.put("userCaseDetailsList", getDataOfCases(caseSetForServiceList, community));
                variables.put("userCaseDetailsListSize",
                        getDataOfCases(caseSetForServiceList, community).size());

                for (QuestionResponse qr : add.getQuestionResponse()) {

                    variables.put("commentsProvidedByAdmin",
                                            Optional.ofNullable(qr.getResponseExtension())
                                                    .map(ext -> ext.getComments())
                                                    .orElse(""));
                }
            }
        } else {
            variables.put(CaseSetConstants.ADMIN_USER_CHAT_SIZE, 0);
            variables.put("userCaseDetailsListSize", 0);
        }
    }

    private void prepareVariableByResponse(Map<String, Object> variables, String response) {
        if (!response.equals("null")) {

            JSONObject json = JSONObject.fromObject(response);
            List<AdminUserChat> chatDetails = getChatMessagesList(json);

            variables.put(CaseSetConstants.ADMIN_USER_CHAT_SIZE, chatDetails.size());
            variables.put(CaseSetConstants.ADMIN_USER_CHAT_LIST, chatDetails);
        } else {
            List<AdminUserChat> chatDetails = new ArrayList<>();
            variables.put(CaseSetConstants.ADMIN_USER_CHAT_SIZE, chatDetails.size());
            variables.put(CaseSetConstants.ADMIN_USER_CHAT_LIST, chatDetails);
        }
    }

    private List<UserCasesData> getDataOfCases(List<CaseSetForService> caseSetForServiceList, Community community) {
        List<UserCasesData> userCasesDataList = new ArrayList<>();
        try {
            SimpleDateFormat ft = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss aa");
            if (community.getTimezone() != null)
                ft.setTimeZone(TimeZone.getTimeZone(community.getTimezone()));
            else
                ft.setTimeZone(TimeZone.getTimeZone("GMT"));
            if (caseSetForServiceList != null && !caseSetForServiceList.isEmpty()) {
                for (CaseSetForService caseSetForService : caseSetForServiceList) {
                    UserCasesData userCasesData = new UserCasesData();
                    userCasesData.setCaseId(caseSetForService.getId());
                    userCasesData.setCaseRaisedDate(ft.format(caseSetForService.getCreatedDate()));
                    userCasesData.setCaseStatus(caseSetForService.getCaseStatus().getStatus());
                    userCasesData.setCurrentCaseStatusModificationDate(ft.format(caseSetForService.getCaseStatus().getLastModifiedDate()));
                    if (caseSetForService.getQuestionResponse() != null) {
                        userCasesData.setQuestionResponseDataList(getDataOfQuestions(caseSetForService.getQuestionResponse()));
                    } else {
                        List<QuestionResponseData> selectedOptionList = new ArrayList<>();
                        userCasesData.setQuestionResponseDataList(selectedOptionList);
                    }
                    userCasesDataList.add(userCasesData);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return userCasesDataList;
    }

    private List<QuestionResponseData> getDataOfQuestions(List<QuestionResponse> questionResponse) {
        List<QuestionResponseData> questionDataList = new ArrayList<>();
        try {
            QuestionResponseData questionData;
            if (questionResponse != null && !questionResponse.isEmpty()) {
                for (int i = 0; i < questionResponse.size(); i++) {
                    questionData = new QuestionResponseData();
                    QuestionResponse que = questionResponse.get(i);
                    questionData.setQuestion(que.getQuestion());
                    List<String> responseDataList;
                    responseDataList = prepareResponseListByFacilityAndNearMe(questionResponse, i);
                    questionData.setResponse(responseDataList);
                    questionDataList.add(questionData);
                    if (!que.getDependentQuestionResponse().isEmpty()) {
                        questionDataList = addDepQueForCommunityLineList(que, questionDataList);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return questionDataList;
    }

    private static List<String> prepareResponseListByFacilityAndNearMe(List<QuestionResponse> questionResponse, int i) {
        List<String> responseDataList;
        if (questionResponse.get(i).getType().equalsIgnoreCase(CaseSetConstants.NEAR_ME) ||
                questionResponse.get(i).getType().equalsIgnoreCase(CaseSetConstants.FACILITY) ||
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
        return responseDataList;
    }

    private List<QuestionResponseData> addDepQueForCommunityLineList(QuestionResponse mainQue, List<QuestionResponseData> questionDataList) {
        List<QuestionResponse> listQue = mainQue.getDependentQuestionResponse();
        QuestionResponseData questionData;
        if (listQue != null && !listQue.isEmpty()) {
            for (int i = 0; i < listQue.size(); i++) {
                questionData = new QuestionResponseData();
                QuestionResponse que = listQue.get(i);
                questionData.setQuestion(que.getQuestion());
                List<String> responseDataList = new ArrayList<>();
                prepareResponseDataByNearMeAndFacility(listQue, i, responseDataList);
                questionData.setResponse(responseDataList);
                questionDataList.add(questionData);

                if (que.getDependentQuestionResponse() != null && !que.getDependentQuestionResponse().isEmpty()) {
                    questionDataList = addDepQue(que, questionDataList);
                }
            }
        }
        return questionDataList;
    }

    private static void prepareResponseDataByNearMeAndFacility(List<QuestionResponse> listQue, int i, List<String> responseDataList) {
        if (listQue.get(i).getType().equalsIgnoreCase(CaseSetConstants.NEAR_ME) ||
                listQue.get(i).getType().equalsIgnoreCase(CaseSetConstants.FACILITY) ||
                listQue.get(i).getType().equalsIgnoreCase("text")) {
            responseDataList.add(String.valueOf(listQue.get(i).getResponse().getValue().get(0)));
        } else {
            for (int j = 0; j < listQue.get(i).getResponse().getValue().size(); j++) {
                if (listQue.get(i).getOptionMap().containsKey(String.valueOf(listQue.get(i).getResponse().getValue().get(j)))) {
                    responseDataList.add(listQue.get(i).getOptionMap().get(String.valueOf(listQue.get(i).getResponse().getValue().get(j))));
                }
            }
        }
    }

    public List<QuestionResponseData> addDepQue(QuestionResponse mainQue, List<QuestionResponseData> questionDataList) {
        List<QuestionResponse> listQue = mainQue.getDependentQuestionResponse();
        QuestionResponseData questionData;
        if (listQue != null && !listQue.isEmpty()) {
            for (int i = 0; i < listQue.size(); i++) {
                questionData = new QuestionResponseData();
                QuestionResponse que = listQue.get(i);
                questionData.setQuestion(que.getQuestion());
                List<String> responseDataList = new ArrayList<>();
                prepareResponseDataList(listQue, i, responseDataList);
                questionData.setResponse(responseDataList);
                questionDataList.add(questionData);

                if (que.getDependentQuestionResponse() != null && !que.getDependentQuestionResponse().isEmpty()) {
                    questionDataList = addDepQue(que, questionDataList);
                }
            }
        }
        return questionDataList;
    }

    private static void prepareResponseDataList(List<QuestionResponse> listQue, int i, List<String> responseDataList) {
        if (listQue.get(i).getType().equalsIgnoreCase(CaseSetConstants.NEAR_ME) ||
                listQue.get(i).getType().equalsIgnoreCase(CaseSetConstants.FACILITY) ||
                listQue.get(i).getType().equalsIgnoreCase("text")) {
            responseDataList.add(String.valueOf(listQue.get(i).getResponse().getValue().get(0)));
        } else {
            for (int j = 0; j < listQue.get(i).getResponse().getValue().size(); j++) {
                if (listQue.get(i).getOptionMap().containsKey(String.valueOf(listQue.get(i).getResponse().getValue().get(j)))) {
                    responseDataList.add(listQue.get(i).getOptionMap().get(String.valueOf(listQue.get(i).getResponse().getValue().get(j))));
                }
            }
        }
    }

    public List<AdminUserChat> getChatMessagesList(JSONObject object) {
        List<AdminUserChat> chatDetails = new ArrayList<>();
        if (object.size() > 0) {
            Set<?> s = object.keySet();
            Iterator<?> i = s.iterator();
            do {
                String key = i.next().toString();
                JSONObject dataObj = object.getJSONObject(key);
                if (dataObj.containsKey("usertype")) {

                    AdminUserChat adminUserChat = new AdminUserChat();
                    adminUserChat.setUserType(dataObj.getString("usertype"));
                    adminUserChat.setMessage(dataObj.getString("content"));
                    Instant instant = Instant.ofEpochMilli(Long.parseLong(dataObj.getString("timestamp")));

                    // Convert to ZonedDateTime in system default time zone
                    ZonedDateTime zonedDateTime = instant.atZone(ZoneId.systemDefault());

                    // Format the date and time
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    String formattedDateTime = zonedDateTime.format(formatter);
                    String[] dateSplit = formattedDateTime.split(" ");
                    adminUserChat.setDate(dateSplit[0]);
                    adminUserChat.setTime(dateSplit[1]);
                    chatDetails.add(adminUserChat);
                }

            } while (i.hasNext());
        }
        return chatDetails;
    }
}
