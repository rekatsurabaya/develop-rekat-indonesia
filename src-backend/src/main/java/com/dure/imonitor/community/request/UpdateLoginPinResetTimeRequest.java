
package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class UpdateLoginPinResetTimeRequest {
	private String communityId;
	private Integer pinResetTime;
}
