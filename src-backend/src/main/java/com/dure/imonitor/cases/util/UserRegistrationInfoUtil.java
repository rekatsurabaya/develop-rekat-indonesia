package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.request.DownloadPdfReportByUserIdRequest;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.repos.RegistrationQuestionsRepository;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserRegistrationData;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class UserRegistrationInfoUtil {
    private final UserRegistrationInfoRepository userRegistrationInfoRepository;
    private RegistrationQuestionsRepository registrationQuestionsRepository;
    public void saveUserRegistrationInfo(String communityId, Long languageId, UserRegistrationInfo userRegistrationInfo, List<RegistrationInfo> registrationInfoList, User updateUserData) {
        userRegistrationInfo.setId(SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME));
        userRegistrationInfo.setCommunityId(communityId);
        userRegistrationInfo.setUserId(updateUserData.getId());
        userRegistrationInfo.setUserType(updateUserData.getRoleType());
        userRegistrationInfo.setLocationDetails(updateUserData.getLocationDetails());
        RegistrationInfoList registrationInfoDataList = new RegistrationInfoList();
        registrationInfoDataList.setLanguageId(languageId);
        registrationInfoDataList.setRegistrationInfo(registrationInfoList);
        userRegistrationInfo.setRegistrationInfoList(registrationInfoDataList);
        userRegistrationInfoRepository.save(userRegistrationInfo);
    }

    public List<UserRegistrationData> getUserRegistrationData(DownloadPdfReportByUserIdRequest downloadPdfReportByUserIdRequest, UserRegistrationInfo userRegInfo, List<UserRegistrationData> userRegDataList) {
        if (userRegInfo != null) {
            userRegDataList = new ArrayList<>();
            if (userRegInfo.getRegistrationInfoList() != null) {
                if (userRegInfo.getRegistrationInfoList().getRegistrationInfo() != null && userRegInfo.getRegistrationInfoList().getRegistrationInfo().size() > 0)
                    for (RegistrationInfo regInfo : userRegInfo.getRegistrationInfoList().getRegistrationInfo()) {
                        UserRegistrationData userRegData = new UserRegistrationData();
                        List<String> responseList = new ArrayList<>();
                        userRegData.setQuestion(registrationQuestionsRepository.findByCommunityIdAndQuestionIdAndLanguageId(downloadPdfReportByUserIdRequest.getCommunityId(), Long.valueOf(String.valueOf(regInfo.getQuestionId())), downloadPdfReportByUserIdRequest.getLanguageId() != null ? Long.valueOf(String.valueOf(downloadPdfReportByUserIdRequest.getLanguageId())) : 1l).getQuestion());
                        if (regInfo.getQuestionType() != null) {
                            if (regInfo.getQuestionType().equalsIgnoreCase("radio") || regInfo.getQuestionType().equalsIgnoreCase("checkbox") || regInfo.getQuestionType().equalsIgnoreCase("dropdown")) {
                                for (int i = 0; i < regInfo.getResponse().size(); i++)
                                    responseList.add(regInfo.getOptionMap().get(Integer.valueOf(String.valueOf(regInfo.getResponse().get(i)))));
                                userRegData.setResponse(responseList);
                            } else if (regInfo.getQuestionType().equalsIgnoreCase("text")) {
                                responseList.add(regInfo.getResponse().get(0));
                                userRegData.setResponse(responseList);
                            }
                        } else if (regInfo.getOptionMap() != null && regInfo.getOptionMap().size() > 0) {
                            for (int i = 0; i < regInfo.getResponse().size(); i++)
                                responseList.add(regInfo.getOptionMap().get(Integer.valueOf(String.valueOf(regInfo.getResponse().get(i)))));
                            userRegData.setResponse(responseList);
                        } else {
                            responseList.add(regInfo.getResponse().get(0) != null ? regInfo.getResponse().get(0) : "");
                            userRegData.setResponse(responseList);
                        }
                        userRegDataList.add(userRegData);
                    }

            }

        }
        return userRegDataList;
    }
}
