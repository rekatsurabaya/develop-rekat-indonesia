package com.dure.imonitor.user.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SkippedFlagUpdate {

	@NotNull
	private String communityId;
	
	@NotNull
	private Long userId;
	
}
