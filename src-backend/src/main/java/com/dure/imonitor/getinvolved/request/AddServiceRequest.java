package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.getinvolved.pojo.ServiceDetails;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;

@Data
public class AddServiceRequest {

    private String communityId;
    private List<ServiceDetails> serviceDetailsList;
    private Boolean timerActive = Boolean.TRUE;
    private String timerValue;
    private List<RegistrationInfoFilter> registrationInfoFilter;
    private UserRegistrationQuestionOptionData userRegistrationFilterData;

}
