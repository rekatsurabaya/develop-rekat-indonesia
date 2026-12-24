package com.dure.imonitor.user.response;

import java.util.List;

import com.dure.imonitor.user.pojo.Profile;

import lombok.Data;

@Data
public class GetUserRegistrationListResponse {

	private Long id;
    private String userName;
    private Long roleId;
    private String roleType;
    private String communityId;
    private String deviceSerialNumber;
    private Profile profile;
    private List<RegistrationResponse> registrationResponseList;
    
}
