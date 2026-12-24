package com.dure.imonitor.core.requestGenerator;

import java.util.List;

import lombok.Data;

@Data
public class ResponseObject {

	private String multicast_id;
	
	private Integer success;
	
	private Integer failure;
	
	private Integer canonical_ids;
	
	private List<Result> results;
	
}
