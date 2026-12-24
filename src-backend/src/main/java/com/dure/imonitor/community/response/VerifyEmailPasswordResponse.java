package com.dure.imonitor.community.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VerifyEmailPasswordResponse {

	private Boolean isVerified = Boolean.FALSE;
}
