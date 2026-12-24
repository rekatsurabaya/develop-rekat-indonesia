package com.dure.imonitor.opendashboard.request;

import lombok.Data;

@Data
public class CasesCountDetails {
	private String quarter;
	private Long openCount;
	private Long resolvedCount;
	private Long totalCount;

}
