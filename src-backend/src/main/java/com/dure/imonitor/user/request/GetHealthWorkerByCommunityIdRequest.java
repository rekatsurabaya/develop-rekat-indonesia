package com.dure.imonitor.user.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetHealthWorkerByCommunityIdRequest {

	@NotNull
	private String communityId;
	Long roleId;
}
