package com.dure.imonitor.cases.model;

import java.util.Date;

import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class CommunityCaseSupport {

	private Long supportId;
	private String supportName;
	private String supportDescription;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	public Date createdDate;

}
