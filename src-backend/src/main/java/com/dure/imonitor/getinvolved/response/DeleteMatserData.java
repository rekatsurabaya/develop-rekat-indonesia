package com.dure.imonitor.getinvolved.response;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

@Data
@JsonInclude(Include.NON_NULL)
public class DeleteMatserData {
	
	private List<Long> surveyIds = new ArrayList<Long>();

	private List<Long> serviceIds = new ArrayList<Long>();
	
	private List<Long> registrationQtnIds = new ArrayList<Long>();

}
