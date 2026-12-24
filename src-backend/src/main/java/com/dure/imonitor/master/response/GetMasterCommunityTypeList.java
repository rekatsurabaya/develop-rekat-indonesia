package com.dure.imonitor.master.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetMasterCommunityTypeList {


	private Long id;

	private String communityType;

	private Boolean isactive;
	
	
}
