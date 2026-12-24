package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class ToggleResourceButtonRequest {

	 private Long    resourceId;
	    private String  communityId;
	    private String  buttonId;
	    private Boolean isActive = Boolean.TRUE;

}
