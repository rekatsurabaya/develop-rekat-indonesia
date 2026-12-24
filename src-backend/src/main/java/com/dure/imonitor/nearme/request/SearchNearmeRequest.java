package com.dure.imonitor.nearme.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SearchNearmeRequest {
	
	@NotNull
	private String communityId; 
	
	private String name;
	private String region;
	
	private Integer limitFrom;
	private Integer limitTo;

}
