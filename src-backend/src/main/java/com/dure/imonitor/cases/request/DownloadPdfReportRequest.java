package com.dure.imonitor.cases.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DownloadPdfReportRequest {
	@NotNull
	private Long caseId;
	
	@NotNull
	private String communityId;
	
	private String nickName;
	
	private Boolean allInfo = Boolean.TRUE;
	

}
