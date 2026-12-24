package com.dure.imonitor.user.pojo;

import lombok.Data;

@Data
public class ContentDataIndicatorInfo {
	private Integer countOfContentData;
	private Integer countOfViewContentDataPerWeek;
	private Integer countOfViewContentDataPerMonth;
	private Integer countOfViewContentDataUsingApp;
	private Integer countOfViewContentDataUsingWhatsapp;
}
