package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class LoginRequest {

    private String userName;
    private String communityId;
    private String password;
    private String pin;
}
