package com.dure.imonitor.master.response;

import lombok.Data;

@Data
public class GetUserDataFromFirebaseResponse {

	private String userId;
	private Integer registration;
	private Integer information;
	private Integer nearme;
	private Integer chat;
	private Integer service;
	private Integer survey;
	private Integer share;
	private Integer totalPoints;
	private Integer redeemPoints;
	private Integer currentPoints;

}
