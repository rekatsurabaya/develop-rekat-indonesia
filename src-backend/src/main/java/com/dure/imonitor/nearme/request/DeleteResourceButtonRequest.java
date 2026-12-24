package com.dure.imonitor.nearme.request;

import com.atlassian.util.concurrent.NotNull;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeleteResourceButtonRequest {

	    @NotNull
	    
	    private Long   resourceId;
	    @NotBlank
	    private String communityId;
	    @NotNull
	    private String buttonId;

}
