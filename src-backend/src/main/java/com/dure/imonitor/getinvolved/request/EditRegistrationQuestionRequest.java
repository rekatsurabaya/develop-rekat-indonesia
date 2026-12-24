package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class EditRegistrationQuestionRequest {


    private String communityId;
    private List<EditRegistrationQuestionnaireRequest> registrationQuestionnaireList;
}
