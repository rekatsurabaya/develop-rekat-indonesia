package com.dure.imonitor.master.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetMasterViewTypeList {
	private Long viewId;
	private String viewType;
	private Boolean isActive;
}
