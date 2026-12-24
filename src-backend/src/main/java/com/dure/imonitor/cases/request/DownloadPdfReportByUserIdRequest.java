package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class DownloadPdfReportByUserIdRequest {

	private String communityId;
	private Long userId;
	private Integer languageId;
}
