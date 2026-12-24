package com.dure.imonitor.cms.pojo;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;


@Data
@JsonInclude(Include.NON_NULL)
public class Content implements Serializable{

	private String icon;
	private String backgroundColor;
	private String backgroundImage;
	private String logo;
	private String title;
	private String shortDesc;
	private String longDesc;
	private String description;
	private String logoURL;
	private Object infographics;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date lastModifiedAt;
	private List<FormQuestions> questionList;
	private Object extension;
	private String sourceLabel;
	private String sourceURL;
	private String organisationName;
	private String country;
	private Boolean likeEnable = Boolean.TRUE ;
	private Boolean commentEnable = Boolean.TRUE ;
	private String audioURL;
	
}
