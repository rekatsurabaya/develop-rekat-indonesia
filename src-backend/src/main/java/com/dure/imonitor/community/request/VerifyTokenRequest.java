package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class VerifyTokenRequest {
	private String phoneNumber;
	private String pin;
}