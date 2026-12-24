package com.dure.imonitor.nearme.response;

import com.dure.imonitor.user.pojo.LocationDetails;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaseRaisedUserDetails {
	private Long caseId;
	private Long userId;
	private String userAddress;
	private LocationDetails locationDetails;
}
