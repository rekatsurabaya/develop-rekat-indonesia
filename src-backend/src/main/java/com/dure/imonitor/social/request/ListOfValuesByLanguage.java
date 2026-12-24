package com.dure.imonitor.social.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@SuppressWarnings("serial")
@JsonIgnoreProperties(ignoreUnknown = true, value = { "hibernateLazyInitializer", "handler" })
@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class ListOfValuesByLanguage {

	private int id = 7;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

}
