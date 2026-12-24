package com.dure.imonitor.user.controller;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateUserStatusCIHRRequest {

	@NotNull
	private Long userId;
	
	private String communityId;
	
	private String selectedStatus;
	
}
