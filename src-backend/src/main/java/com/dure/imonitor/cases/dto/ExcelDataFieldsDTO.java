package com.dure.imonitor.cases.dto;

import com.dure.imonitor.cases.pojo.ServiceQuestionOptionResponseData;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import lombok.*;
import org.apache.poi.ss.usermodel.Row;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExcelDataFieldsDTO {
    private String communityId;
    private User user;
    private LocationDetails locationDetails;
    private List<RegistrationInfo> registrationInfoList;
    private Row row;
    private MasterCommunityRole masterCommunityRole;
    private Map<String, RegistrationQuestions> regQuesData;
    private List<MasterService> masterServiceList;
    private Map<String, ServiceQuestions> serviceQuesData;
    private List<ServiceQuestionOptionResponseData> serviceQuestionOptionResponseDataList;
}
