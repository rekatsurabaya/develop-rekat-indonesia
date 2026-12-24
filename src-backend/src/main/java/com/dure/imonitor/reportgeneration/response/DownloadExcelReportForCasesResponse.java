package com.dure.imonitor.reportgeneration.response;

import lombok.Data;

@Data
public class DownloadExcelReportForCasesResponse {

	private String path;
	private String fileData;
}
