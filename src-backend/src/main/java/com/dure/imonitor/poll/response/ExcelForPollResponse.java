package com.dure.imonitor.poll.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExcelForPollResponse {
	private String filePath;
	private String fileData;
}
