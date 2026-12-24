package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.constants.UserConstants;
import com.dure.imonitor.cases.dto.ExcelDataFieldsDTO;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.Response;
import com.dure.imonitor.cases.pojo.ServiceQuestionOptionResponseData;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.service.impl.UserServiceImpl;
import lombok.RequiredArgsConstructor;
import net.sf.json.JSONArray;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class UploadUserDataByExcelUtil {
    private UserServiceImpl userServiceImpl;
    public boolean fetchDataFromExcelAndProcess(ExcelDataFieldsDTO excelDataFieldsDTO) {
        String communityId = excelDataFieldsDTO.getCommunityId();
        User user = excelDataFieldsDTO.getUser();
        LocationDetails locationDetails = excelDataFieldsDTO.getLocationDetails();
        List<RegistrationInfo> registrationInfoList = excelDataFieldsDTO.getRegistrationInfoList();
        Row row = excelDataFieldsDTO.getRow();
        MasterCommunityRole masterCommunityRole = excelDataFieldsDTO.getMasterCommunityRole();
        Map<String, RegistrationQuestions> regQuesData = excelDataFieldsDTO.getRegQuesData();
        List<MasterService> masterServiceList = excelDataFieldsDTO.getMasterServiceList();
        Map<String, ServiceQuestions> serviceQuesData = excelDataFieldsDTO.getServiceQuesData();
        List<ServiceQuestionOptionResponseData> serviceQuestionOptionResponseDataList = excelDataFieldsDTO.getServiceQuestionOptionResponseDataList();
        RegistrationInfo registrationInfo;
        Cell cell;
        List<QuestionResponse> questionResponseList;
        ServiceQuestionOptionResponseData serviceQuestionOptionResponseData;
        try {
            for (int cn = 0; cn < row.getLastCellNum(); cn++) {
                questionResponseList = new ArrayList<>();
                serviceQuestionOptionResponseData = new ServiceQuestionOptionResponseData();
                cell = row.getCell(cn, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                cell.setCellType(CellType.STRING);
                switch (cn) {
                    case 0:
                        saveUser(communityId, user, masterCommunityRole, cell);
                        break;
                    case 1:
                        prepateRegistrationInfoByAge(registrationInfoList, regQuesData, cell);
                        break;
                    case 2:
                        registrationInfo = new RegistrationInfo();
                        prepareRegistrationInfoByGender(registrationInfoList, regQuesData, registrationInfo, cell);
                        break;
                    case 3:
                        registrationInfo = new RegistrationInfo();
                        prepareRegistrationInfoByUserType(registrationInfoList, regQuesData, registrationInfo, cell);
                        break;
                    case 4:
                        locationDetails.setCountry(cell.toString());
                        break;
                    case 5:
                        locationDetails.setProvince(cell.toString());
                        break;
                    case 6:
                        locationDetails.setDistrict(cell.toString());
                        break;
                    case 7:
                        prepareDataByBarriersTBHealth(masterServiceList, serviceQuesData, serviceQuestionOptionResponseDataList, cell, questionResponseList, serviceQuestionOptionResponseData);
                        break;
                    case 8:
                        prepareDataByTBTreatment(masterServiceList, serviceQuesData, serviceQuestionOptionResponseDataList, cell, questionResponseList, serviceQuestionOptionResponseData);
                        break;
                    case 9:
                        prepareDataByHumanRightViolation(masterServiceList, serviceQuesData, serviceQuestionOptionResponseDataList, cell, questionResponseList, serviceQuestionOptionResponseData);
                        break;
                    case 10:
                        prepareDataByTBSigma(masterServiceList, serviceQuesData, serviceQuestionOptionResponseDataList, cell, questionResponseList, serviceQuestionOptionResponseData);
                        break;
                    default:
                        break;
                }

            }
        } catch (Exception ex) {
            return true;
        }
        return false;
    }

    private void prepareDataByTBSigma(List<MasterService> masterServiceList, Map<String, ServiceQuestions> serviceQuesData, List<ServiceQuestionOptionResponseData> serviceQuestionOptionResponseDataList, Cell cell, List<QuestionResponse> questionResponseList, ServiceQuestionOptionResponseData serviceQuestionOptionResponseData) {
        QuestionResponse questionResponse;
        Long serviceId;
        String serviceName;
        if (!cell.toString().equalsIgnoreCase("")) {
            questionResponse = new QuestionResponse();
            if (serviceQuesData.containsKey("TB Stigma")) {
                ServiceQuestions serviceQues = serviceQuesData.get("TB Stigma");
                questionResponse.setId(serviceQues.getId());
                questionResponse.setTitle(serviceQues.getTitle());
                questionResponse.setQuestion(serviceQues.getQuestion());
                questionResponse.setType(serviceQues.getType());
                questionResponse.setOptionMap(serviceQues.getOptionMap());
                String indexOfOptionMap = getServiceQuestionIndex(questionResponse.getOptionMap(), cell.toString());
                Response response = new Response();
                JSONArray responseValue = new JSONArray();
                responseValue.add(indexOfOptionMap);
                response.setValue(responseValue);
                questionResponse.setResponse(response);
            }
            questionResponseList.add(questionResponse);
            serviceId = masterServiceList.get(3).getServiceId();
            serviceName = masterServiceList.get(3).getName();
            serviceQuestionOptionResponseData.setServiceId(serviceId);
            serviceQuestionOptionResponseData.setServiceName(serviceName);
            serviceQuestionOptionResponseData.setQuestionResponseList(questionResponseList);
            serviceQuestionOptionResponseDataList.add(serviceQuestionOptionResponseData);
        }
    }

    private void prepareDataByHumanRightViolation(List<MasterService> masterServiceList, Map<String, ServiceQuestions> serviceQuesData, List<ServiceQuestionOptionResponseData> serviceQuestionOptionResponseDataList, Cell cell, List<QuestionResponse> questionResponseList, ServiceQuestionOptionResponseData serviceQuestionOptionResponseData) {
        QuestionResponse questionResponse;
        String serviceName;
        Long serviceId;
        if (!cell.toString().equalsIgnoreCase("")) {
            questionResponse = new QuestionResponse();
            if (serviceQuesData.containsKey("Human Rights Violations")) {
                ServiceQuestions serviceQues = serviceQuesData.get("Human Rights Violations");
                questionResponse.setId(serviceQues.getId());
                questionResponse.setTitle(serviceQues.getTitle());
                questionResponse.setQuestion(serviceQues.getQuestion());
                questionResponse.setType(serviceQues.getType());
                questionResponse.setOptionMap(serviceQues.getOptionMap());
                String indexOfOptionMap = getServiceQuestionIndex(questionResponse.getOptionMap(), cell.toString());
                Response response = new Response();
                JSONArray responseValue = new JSONArray();
                responseValue.add(indexOfOptionMap);
                response.setValue(responseValue);
                questionResponse.setResponse(response);
            }
            questionResponseList.add(questionResponse);
            serviceId = masterServiceList.get(2).getServiceId();
            serviceName = masterServiceList.get(2).getName();
            serviceQuestionOptionResponseData.setServiceId(serviceId);
            serviceQuestionOptionResponseData.setServiceName(serviceName);
            serviceQuestionOptionResponseData.setQuestionResponseList(questionResponseList);
            serviceQuestionOptionResponseDataList.add(serviceQuestionOptionResponseData);
        }
    }

    private void prepareDataByTBTreatment(List<MasterService> masterServiceList, Map<String, ServiceQuestions> serviceQuesData, List<ServiceQuestionOptionResponseData> serviceQuestionOptionResponseDataList, Cell cell, List<QuestionResponse> questionResponseList, ServiceQuestionOptionResponseData serviceQuestionOptionResponseData) {
        String serviceName;
        Long serviceId;
        QuestionResponse questionResponse;
        if (!cell.toString().equalsIgnoreCase("")) {
            questionResponse = new QuestionResponse();
            if (serviceQuesData.containsKey("I do not have access to the support services I need during my TB treatment")) {
                ServiceQuestions serviceQues = serviceQuesData.get("I do not have access to the support services I need during my TB treatment");
                questionResponse.setId(serviceQues.getId());
                questionResponse.setTitle(serviceQues.getTitle());
                questionResponse.setQuestion(serviceQues.getQuestion());
                questionResponse.setType(serviceQues.getType());
                questionResponse.setOptionMap(serviceQues.getOptionMap());
                String indexOfOptionMap = getServiceQuestionIndex(questionResponse.getOptionMap(), cell.toString());
                Response response = new Response();
                JSONArray responseValue = new JSONArray();
                responseValue.add(indexOfOptionMap);
                response.setValue(responseValue);
                questionResponse.setResponse(response);
            }
            questionResponseList.add(questionResponse);
            serviceId = masterServiceList.get(1).getServiceId();
            serviceName = masterServiceList.get(1).getName();
            serviceQuestionOptionResponseData.setServiceId(serviceId);
            serviceQuestionOptionResponseData.setServiceName(serviceName);
            serviceQuestionOptionResponseData.setQuestionResponseList(questionResponseList);
            serviceQuestionOptionResponseDataList.add(serviceQuestionOptionResponseData);
        }
    }

    private void prepareDataByBarriersTBHealth(List<MasterService> masterServiceList, Map<String, ServiceQuestions> serviceQuesData, List<ServiceQuestionOptionResponseData> serviceQuestionOptionResponseDataList, Cell cell, List<QuestionResponse> questionResponseList, ServiceQuestionOptionResponseData serviceQuestionOptionResponseData) {
        Long serviceId;
        String serviceName;
        QuestionResponse questionResponse;
        if (!cell.toString().equalsIgnoreCase("")) {
            questionResponse = new QuestionResponse();
            if (serviceQuesData.containsKey("Barriers to TB Health Services")) {
                ServiceQuestions serviceQues = serviceQuesData.get("Barriers to TB Health Services");
                questionResponse.setId(serviceQues.getId());
                questionResponse.setTitle(serviceQues.getTitle());
                questionResponse.setQuestion(serviceQues.getQuestion());
                questionResponse.setType(serviceQues.getType());
                questionResponse.setOptionMap(serviceQues.getOptionMap());
                String indexOfOptionMap = getServiceQuestionIndex(questionResponse.getOptionMap(), cell.toString());
                Response response = new Response();
                JSONArray responseValue = new JSONArray();
                responseValue.add(indexOfOptionMap);
                response.setValue(responseValue);
                questionResponse.setResponse(response);
            }
            questionResponseList.add(questionResponse);
            serviceId = masterServiceList.get(0).getServiceId();
            serviceName = masterServiceList.get(0).getName();
            serviceQuestionOptionResponseData.setServiceId(serviceId);
            serviceQuestionOptionResponseData.setServiceName(serviceName);
            serviceQuestionOptionResponseData.setQuestionResponseList(questionResponseList);
            serviceQuestionOptionResponseDataList.add(serviceQuestionOptionResponseData);
        }
    }

    private void prepareRegistrationInfoByUserType(List<RegistrationInfo> registrationInfoList, Map<String, RegistrationQuestions> regQuesData, RegistrationInfo registrationInfo, Cell cell) {
        if (regQuesData.containsKey("Type of user")) {
            RegistrationQuestions regQuest = regQuesData.get("Type of user");
            registrationInfo.setQuestionId(Integer.valueOf(String.valueOf(regQuest.getQuestionId())));
            registrationInfo.setName(regQuest.getQuestion());
            registrationInfo.setOptionMap(regQuest.getOptionMap());
            registrationInfo.setQuestionCategory(UserConstants.REGISTRATION);
            String indexOfOptionMap = getIndex(registrationInfo.getOptionMap(), cell.toString());
            List<String> responseDataList = new ArrayList<>();
            responseDataList.add(indexOfOptionMap);
            registrationInfo.setResponse(responseDataList);
        }
        registrationInfoList.add(registrationInfo);
    }

    private void prepareRegistrationInfoByGender(List<RegistrationInfo> registrationInfoList, Map<String, RegistrationQuestions> regQuesData, RegistrationInfo registrationInfo, Cell cell) {
        if (regQuesData.containsKey("Gender")) {
            RegistrationQuestions regQuest = regQuesData.get("Gender");
            registrationInfo.setQuestionId(Integer.valueOf(String.valueOf(regQuest.getQuestionId())));
            registrationInfo.setName(regQuest.getQuestion());
            registrationInfo.setOptionMap(regQuest.getOptionMap());
            registrationInfo.setQuestionCategory(UserConstants.REGISTRATION);
            String indexOfOptionMap = getIndex(registrationInfo.getOptionMap(), cell.toString());
            List<String> responseDataList = new ArrayList<>();
            responseDataList.add(indexOfOptionMap);
            registrationInfo.setResponse(responseDataList);
        }
        registrationInfoList.add(registrationInfo);
    }

    private void prepateRegistrationInfoByAge(List<RegistrationInfo> registrationInfoList, Map<String, RegistrationQuestions> regQuesData, Cell cell) {
        RegistrationInfo registrationInfo;
        if (!cell.toString().equalsIgnoreCase("")) {
            registrationInfo = new RegistrationInfo();
            if (regQuesData.containsKey("Age")) {
                RegistrationQuestions regQuest = regQuesData.get("Age");
                registrationInfo.setQuestionId(Integer.valueOf(String.valueOf(regQuest.getQuestionId())));
                registrationInfo.setName(regQuest.getQuestion());
                registrationInfo.setOptionMap(regQuest.getOptionMap());
                registrationInfo.setQuestionCategory(UserConstants.REGISTRATION);
                String indexOfOptionMap = getIndex(registrationInfo.getOptionMap(), cell.toString());
                List<String> responseDataList = new ArrayList<>();
                responseDataList.add(indexOfOptionMap);
                registrationInfo.setResponse(responseDataList);
            }
            registrationInfoList.add(registrationInfo);
        }
    }

    private void saveUser(String communityId, User user, MasterCommunityRole masterCommunityRole, Cell cell) {
        if (cell.toString().equalsIgnoreCase("")) {
            DeviceDetails deviceDetails = new DeviceDetails();
            deviceDetails.setSerialNumber(String.valueOf(UUID.randomUUID()));
            user.setId(SequenceGenerator.generateSequence(User.SEQUENCE_NAME));
            user.setDeviceDetails(deviceDetails);
            user.setCreatedDate(new Date());
            user.setLastModifiedDate(new Date());
            user.setCommunityId(communityId);
            user.setRoleId(masterCommunityRole.getId());
            user.setRoleType(masterCommunityRole.getMasterRoleType().getRoleType());
            user.setUserType(user.getRoleType());
            userServiceImpl.save(user);
        }
    }

    private String getServiceQuestionIndex(Map<String, String> optionMap, String responseData) {
        String responseIndex = null;
        try {
            for (Map.Entry<String, String> entry : optionMap.entrySet()) {
                if (entry.getValue().equalsIgnoreCase(responseData)) {
                    responseIndex = String.valueOf(entry.getKey());
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return responseIndex;
    }

    private String getIndex(Map<Integer, String> optionMap, String responseData) {
        String responseIndex = null;
        try {
            for (Map.Entry<Integer, String> entry : optionMap.entrySet()) {
                if (entry.getValue().equalsIgnoreCase(responseData)) {
                    responseIndex = String.valueOf(entry.getKey());
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return responseIndex;
    }
}
