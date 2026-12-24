package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class VerifyEmailPasswordRequest {
	private String userName;
    private String password;
}