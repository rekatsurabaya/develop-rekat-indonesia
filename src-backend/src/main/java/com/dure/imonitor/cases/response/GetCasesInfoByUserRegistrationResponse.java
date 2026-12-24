package com.dure.imonitor.cases.response;

import java.io.Serializable;
import java.util.List;

import com.dure.imonitor.nearme.service.pojo.CaseServiceDetails;

import lombok.Data;

@Data
public class GetCasesInfoByUserRegistrationResponse implements Serializable {
	private List<CaseServiceDetails> caseServiceDetailsList;
}
