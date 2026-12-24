package com.dure.imonitor.master.request;

import lombok.Data;

@Data
public class AddMasterLanguageRequest {
	private String name;
	private String locale;
	private String iconUrl;
	private Boolean isactive = Boolean.TRUE;
}
