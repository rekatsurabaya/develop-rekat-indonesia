package com.dure.imonitor.user.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
@Data
public class LastActive30DaysRequest {
	@NotNull
	private String communityId;
}
