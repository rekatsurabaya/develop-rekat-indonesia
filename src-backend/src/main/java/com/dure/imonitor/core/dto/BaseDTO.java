package com.dure.imonitor.core.dto;

import java.io.Serializable;
import java.util.Date;

import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public abstract class BaseDTO implements Serializable {

	@JsonFormat(pattern = Constants.DATE_FORMAT)
	public Date createdDate;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	public Date lastModifiedDate;
	public String createdBy;
	public String lastModifiedBy;
}
