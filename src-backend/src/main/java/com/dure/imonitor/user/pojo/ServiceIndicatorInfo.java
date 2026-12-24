package com.dure.imonitor.user.pojo;

import lombok.Data;

@Data
public class ServiceIndicatorInfo {
	private Integer countOfServices;
	private Integer countOfServicesOfLastWeek;
	private Integer countOfServicesOfLastMonth;
	private Integer countOfAppRegister;
	private Integer countOfWhatsappRegister;
}
