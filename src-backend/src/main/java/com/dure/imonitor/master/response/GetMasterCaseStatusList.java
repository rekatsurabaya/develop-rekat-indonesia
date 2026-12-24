package com.dure.imonitor.master.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetMasterCaseStatusList {
	private Long id;
	private String status;
	private Boolean isactive;
}
