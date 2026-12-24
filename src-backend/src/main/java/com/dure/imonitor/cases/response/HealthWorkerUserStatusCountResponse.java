package com.dure.imonitor.cases.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data

@AllArgsConstructor
@NoArgsConstructor
public class HealthWorkerUserStatusCountResponse {
	private Long userId;
	private String userName;
	private Long noOfUserOnboarded;
//	private Long noOfResolvedCases;
//	private Long noOfValidatedCases;
//	private Long noOfEscalatedCases;
}
