package com.dure.imonitor.master.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetMasterContentTypeList {


	private Long id;

	private String contentType;
	
	private Long contentId;
	
	private String contentName;

	private Boolean isactive;
}
