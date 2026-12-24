package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.community.pojo.CommunityProgram;

import lombok.Data;

@Data
public class AddCommunityProgramWiseRequest {
	
	private Long id;
	
	private String programName;
	
	private List<CommunityProgram> communities;

}
