package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.pojo.TopTenUsersCasesRaiseData;

import lombok.Data;

@Data
public class TopTenUsersWhoRaisedCaseResponse {
	private List<TopTenUsersCasesRaiseData> topTenUsersCasesRaiseData;
}
