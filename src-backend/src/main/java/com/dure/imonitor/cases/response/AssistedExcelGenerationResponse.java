package com.dure.imonitor.cases.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssistedExcelGenerationResponse {

	private String filePath;
	private String fileData;
}
