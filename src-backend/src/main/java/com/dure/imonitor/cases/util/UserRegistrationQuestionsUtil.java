package com.dure.imonitor.cases.util;

import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationDependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionResponse;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import java.util.ArrayList;
import java.util.List;


public class UserRegistrationQuestionsUtil {
    private UserRegistrationQuestionsUtil(){}
    public static boolean nullCheckUserRegistrationQuestions(UserRegistrationQuestionOptionData userRegistrationFilterData) {
        return null != userRegistrationFilterData && null != userRegistrationFilterData.getUserRegQuestionOptionData() && !userRegistrationFilterData.getUserRegQuestionOptionData().isEmpty();
    }

    public static void prepareRegistrationInfoList(RegistrationInfo registrationInfo, List<RegistrationInfo> regInfoList, List<GetRegistrationQuestionsResponse> regQuesList) {
        for (GetRegistrationQuestionsResponse regQues : regQuesList) {
            for (RegistrationQuestionResponse quesRespo : regQues.getQuestionList()) {
                registrationInfo = new RegistrationInfo();
                registrationInfo.setQuestionId((int) (long) quesRespo.getQuestionId());
                registrationInfo.setQuestionName(quesRespo.getQuestion());
                registrationInfo.setName(quesRespo.getName());
                registrationInfo.setQuestionType(quesRespo.getType());
                registrationInfo.setOptionMap(quesRespo.getOptionMap());
                registrationInfo.setQuestionCategory(quesRespo.getQuestionCategory());
                if (quesRespo.getDependentQuestionsList() != null && !quesRespo.getDependentQuestionsList().isEmpty()) {
                    List<RegistrationInfo> depRegQuesList = new ArrayList<>();
                    extractDepQuestions(quesRespo, depRegQuesList);
                    registrationInfo.setDependentQuestionsList(depRegQuesList);
                }
            }
            regInfoList.add(registrationInfo);
        }
    }

    private static void extractDepQuestions(RegistrationQuestionResponse quesRespo, List<RegistrationInfo> depRegQuesList) {
        for (RegistrationDependentQuestionsResponse depRegQues : quesRespo.getDependentQuestionsList()) {
            if (Boolean.TRUE.equals(depRegQues.getIsActive())) {
                RegistrationInfo depRegInfo = new RegistrationInfo();

                registrationDepQuesStructure(depRegQues, depRegInfo);
                depRegQuesList.add(depRegInfo);
            }
        }
    }

    public static void registrationDepQuesStructure(RegistrationDependentQuestionsResponse depRegQues, RegistrationInfo depRegInfo) {

        depRegInfo.setOptionMap(depRegQues.getOptionMap() != null ? depRegQues.getOptionMap() : null);
        depRegInfo.setQuestionId(depRegQues.getSubQuestionId().intValue());
        depRegInfo.setQuestionType(depRegQues.getType());
        depRegInfo.setName(depRegQues.getQuestion());
        depRegInfo.setIsMandatory(depRegQues.getIsMandatory());
        depRegInfo.setSelectedOption(depRegQues.getSelectedOption() != null ? depRegQues.getSelectedOption() : null);
        if (depRegQues.getDependentQuestionsList() != null && !depRegQues.getDependentQuestionsList().isEmpty()) {
            RegistrationInfo depInsideDepRegInfo = new RegistrationInfo();
            List<RegistrationInfo> depRegQuesList = new ArrayList<>();
            for (RegistrationDependentQuestionsResponse depInsideDepRegQues : depRegQues.getDependentQuestionsList()) {
                if (Boolean.TRUE.equals(depRegQues.getIsActive())) {
                    registrationDepQuesStructure(depInsideDepRegQues, depInsideDepRegInfo);
                    depRegQuesList.add(depInsideDepRegInfo);
                    depRegInfo.setDependentQuestionsList(depRegQuesList);
                }
            }
        }

    }
}
