package com.dure.imonitor.user.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssistedUsersFromPayloadResponse {
	private String message;
	private Long surveyCount;
	private Long serviceCount;

}
