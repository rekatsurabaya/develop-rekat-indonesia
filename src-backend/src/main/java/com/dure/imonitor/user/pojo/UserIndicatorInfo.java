package com.dure.imonitor.user.pojo;

import lombok.Data;

@Data
public class UserIndicatorInfo {

	private Integer countOfUsers;
	private Integer countOfUsersPerWeek;
	private Integer countOfUsersPerMonth;
	private Integer countOfUsersUsingApp;
	private Integer countOfUsersUsingWhatsapp;
}
