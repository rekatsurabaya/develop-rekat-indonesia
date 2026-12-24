package com.dure.imonitor.user.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExternalUser {
	private String qrCode;
	private String rtmUUID;
	private Boolean providerFlag = Boolean.FALSE;
	private String rtmProviderId;
	private String userUUID;
}