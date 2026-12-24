package com.dure.imonitor.rasabot.model;

import lombok.Data;

@Data
public class WeeklyData {
	private String date;
	private String day;
	private String time;
	private Integer noOfUsage;
}
