package com.dure.imonitor.core.dto;

import java.io.Serializable;
import java.util.Date;

import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.MappedSuperclass;
import lombok.Data;

/** This is Base Entity Class */
@MappedSuperclass
@Data
public abstract class BaseDocument implements Serializable {

	@JsonFormat(pattern = Constants.DATE_FORMAT)
	protected Date createdDate;

	@JsonFormat(pattern = Constants.DATE_FORMAT)
	protected Date lastModifiedDate;

	protected String createdBy;
	protected String lastModifiedBy;

}
