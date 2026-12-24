package com.dure.imonitor.core.security.controller;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
@Data
public class FCMTokenRequest {
	
	@NotNull
	private String communityId;

}
