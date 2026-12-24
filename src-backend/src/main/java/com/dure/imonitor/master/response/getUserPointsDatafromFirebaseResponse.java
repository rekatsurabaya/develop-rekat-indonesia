
package com.dure.imonitor.master.response;

import java.util.Map;

import com.dure.imonitor.master.pojo.UserPoints;

import lombok.Data;

@Data
public class getUserPointsDatafromFirebaseResponse {
	
	private Map<String, UserPoints> userPointsdata;
	
}
