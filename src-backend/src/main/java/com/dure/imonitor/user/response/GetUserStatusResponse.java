package com.dure.imonitor.user.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetUserStatusResponse {
	
	private Boolean isActive;
	
	private Boolean isUserBlocked;

}
