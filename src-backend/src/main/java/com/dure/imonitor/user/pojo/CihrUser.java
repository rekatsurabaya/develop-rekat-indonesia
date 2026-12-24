package com.dure.imonitor.user.pojo;

import java.util.Date;

import lombok.Data;
@Data
public class CihrUser {

	private Long userId;
	private Date onBoardingDate;
	private Date lastModifiedDate;
	private Boolean currentStatus;
	private Boolean previousStatus;
	private String reason;
	
}
