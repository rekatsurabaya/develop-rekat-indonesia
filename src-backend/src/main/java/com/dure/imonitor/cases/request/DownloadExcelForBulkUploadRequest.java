package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class DownloadExcelForBulkUploadRequest {
	private String communityId;
	private Long languageId;
}
