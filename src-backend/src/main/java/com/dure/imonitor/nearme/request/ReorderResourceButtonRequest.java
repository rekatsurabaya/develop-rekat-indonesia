package com.dure.imonitor.nearme.request;

import java.util.List;

import com.atlassian.util.concurrent.NotNull;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReorderResourceButtonRequest {
	    
	    @NotNull
	    
	    private Long         resourceId;
	    @NotBlank
	    private String       communityId;
	    
	    private List<String> orderedButtonIds;

}
