package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.Response;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.fasterxml.jackson.databind.JsonNode;
import net.sf.json.JSONArray;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
public class RegistrationUtil {
    private RegistrationUtil() {
    }
    public static boolean generateTempRegistration(List<RegistrationInfo> regInfoList,
                                                   List<RegistrationInfo> tempRegistrationList,
                                                   boolean conditionCheckFlag,
                                                   Map.Entry<String, JsonNode> subNodesValue,
                                                   int regIndex) {
        for (RegistrationInfo ques : regInfoList) {
            if (!conditionCheckFlag) {
                regIndex++;
                if (ques.getQuestionName().trim().equalsIgnoreCase(subNodesValue.getKey().trim())) {
                    List<String> responses = new ArrayList<>();
                    prepareResponses1(subNodesValue, ques, responses);
                    tempRegistrationList.get(regIndex - 1).setResponse(responses);
                    conditionCheckFlag = Boolean.TRUE;
                    break;
                }

                if (ques.getDependentQuestionsList() != null && !ques.getDependentQuestionsList().isEmpty()) {

                    conditionCheckFlag = isConditionCheckFlag(tempRegistrationList, conditionCheckFlag, subNodesValue, regIndex, ques);

                }
            }
        }
        return conditionCheckFlag;
    }

    private static boolean isConditionCheckFlag(List<RegistrationInfo> tempRegistrationList, boolean conditionCheckFlag, Map.Entry<String, JsonNode> subNodesValue, int regIndex, RegistrationInfo ques) {
        for (int depQues = 0; depQues < ques.getDependentQuestionsList().size(); depQues++) {
            if (ques.getDependentQuestionsList().get(depQues).getName().trim().equalsIgnoreCase(subNodesValue.getKey().trim())
                    && ques.getDependentQuestionsList().get(depQues).getOptionMap().containsValue(subNodesValue.getValue().asText())) {
                List<String> responses = new ArrayList<>();
                prepareResponses2(subNodesValue, ques, depQues, responses);

                tempRegistrationList.get(regIndex - 1).getDependentQuestionsList().get(depQues).setResponse(responses);
                conditionCheckFlag = Boolean.TRUE;
                break;
            }
        }
        return conditionCheckFlag;
    }

    private static void prepareResponses1(Map.Entry<String, JsonNode> subNodesValue, RegistrationInfo ques, List<String> responses) {
        if (ques.getOptionMap() != null && !ques.getOptionMap().isEmpty()) {
            for (Map.Entry<Integer, String> option : ques.getOptionMap().entrySet()) {

                if (subNodesValue.getValue().asText().trim().equalsIgnoreCase(option.getValue().trim())) {

                    responses.add(String.valueOf(option.getKey()));
                }
            }
        } else {

            responses.add(subNodesValue.getValue().asText());
        }
    }

    private static void prepareResponses2(Map.Entry<String, JsonNode> subNodesValue, RegistrationInfo ques, int depQues, List<String> responses) {
        if (ques.getDependentQuestionsList().get(depQues).getOptionMap() != null
                && !ques.getDependentQuestionsList().get(depQues).getOptionMap().isEmpty()) {
            for (Map.Entry<Integer, String> option : ques.getDependentQuestionsList().get(depQues).getOptionMap().entrySet()) {

                if (subNodesValue.getValue().asText().trim().equalsIgnoreCase(option.getValue().trim())) {

                    responses.add(String.valueOf(option.getKey()));
                }
            }
        } else {
            responses.add(subNodesValue.getValue().asText());
        }
    }

    public static void prepareResponses(List<QuestionResponse> questionResponseList, QuestionResponse quesResp, List<QuestionResponse> tempQuestionResponseList, Map.Entry<String, JsonNode> subNodesValue, int index) {
        for (QuestionResponse serviceQues : questionResponseList) {
            index++;
            if (serviceQues.getQuestion().equalsIgnoreCase(subNodesValue.getKey())) {
                Response response = new Response();
                JSONArray value = new JSONArray();
                generateResponse(subNodesValue, serviceQues, response, value);
                tempQuestionResponseList.get(index - 1).setResponse(response);
                break;
            }
            if (serviceQues.getDependentQuestionResponse() != null && !serviceQues.getDependentQuestionResponse().isEmpty()) {
                for (int depServiceQues = 0; depServiceQues < serviceQues.getDependentQuestionResponse().size(); depServiceQues++) {

                    serviceDepQuesCapture(quesResp, subNodesValue, serviceQues, index, tempQuestionResponseList, depServiceQues);    //this method helps for the service Dependent Question Response Capture

                }
            }
        }
    }

    private static void generateResponse(Map.Entry<String, JsonNode> subNodesValue, QuestionResponse serviceQues, Response response, JSONArray value) {
        if (serviceQues.getOptionMap() != null && !serviceQues.getOptionMap().isEmpty()) {
            for (Map.Entry<String, String> option : serviceQues.getOptionMap().entrySet()) {

                if (subNodesValue.getValue().asText().replace("\"", " ").trim().equalsIgnoreCase(option.getValue().trim())) {
                    value.add(option.getKey());
                    response.setValue(value);
                }
            }
        } else {
            value.add(subNodesValue.getValue().asText());
            response.setValue(value);
        }
    }

    private static void serviceDepQuesCapture(QuestionResponse quesResp, Map.Entry<String, JsonNode> subNodesValue,
                                      QuestionResponse serviceQues, int index, List<QuestionResponse> tempQuestionResponseList, int depServiceQues) {


        if (serviceQues.getDependentQuestionResponse().get(depServiceQues).getQuestion().equalsIgnoreCase(subNodesValue.getKey())) {
            Response response = new Response();
            JSONArray value = new JSONArray();
            if (serviceQues.getDependentQuestionResponse().get(depServiceQues).getOptionMap() != null && !serviceQues.getDependentQuestionResponse().get(depServiceQues).getOptionMap().isEmpty()) {
                for (Map.Entry<String, String> option : serviceQues.getDependentQuestionResponse().get(depServiceQues).getOptionMap().entrySet()) {

                    if (subNodesValue.getValue().asText().replace("\"", " ").trim().equalsIgnoreCase(option.getValue().trim())) {
                        value.add(option.getKey());

                        response.setValue(value);
                    }
                }
            } else {
                value.add(subNodesValue.getValue().asText());
                response.setValue(value);
            }
            tempQuestionResponseList.get(index - 1).getDependentQuestionResponse().get(depServiceQues).setResponse(response);
            quesResp.setResponse(response);

        }
    }

}
