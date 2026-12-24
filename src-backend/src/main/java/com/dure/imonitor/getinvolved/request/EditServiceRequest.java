package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.getinvolved.pojo.ServiceDetails;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;

@Data
public class EditServiceRequest {

    private String communityId;
    private Long serviceId;
    private List<ServiceDetails> serviceDetailsList;
    private List<RegistrationInfoFilter> registrationInfoFilter;
    private UserRegistrationQuestionOptionData userRegistrationFilterData;
   
    
}
