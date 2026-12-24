
package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class ResetPinRequest {

	private String pin;
	private String userName;
	private String password;
	
}
