package com.dure.imonitor.cases.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MissmatchAlertRequest {
	
	    @NotNull
	    private String communityId;

}
