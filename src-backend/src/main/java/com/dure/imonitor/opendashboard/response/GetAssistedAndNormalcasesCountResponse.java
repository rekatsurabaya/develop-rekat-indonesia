package com.dure.imonitor.opendashboard.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetAssistedAndNormalcasesCountResponse {
	
	 private Long assistedUsercasescount;
	 private Long normalUserCasesCount;

}
