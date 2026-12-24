package com.dure.imonitor.master.request;

import lombok.Data;

@Data
public class UpdateMasterLanguageRequest {

	private Long id;
	private String name;
	private String locale;
	private String iconUrl;
	private Boolean isactive = Boolean.TRUE;
}
