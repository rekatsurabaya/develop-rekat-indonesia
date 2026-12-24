package com.dure.imonitor.user.request;

import com.dure.imonitor.user.pojo.ExternalUser;

import lombok.Data;

@Data
public class ApplicantIfExistRequest {

    private String communityId;
    private String serialNumber;
    private String socialUID;
    private Boolean externalUserFlag = Boolean.FALSE;
    private ExternalUser externalUser;
}
