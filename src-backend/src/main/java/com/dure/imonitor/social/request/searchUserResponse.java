package com.dure.imonitor.social.request;

import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@SuppressWarnings("serial")
@JsonIgnoreProperties(ignoreUnknown = true, value = { "hibernateLazyInitializer", "handler" })
@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class searchUserResponse {

	Map<String, Object> user = new LinkedHashMap<>();

	@JsonAnySetter
	void setUserDetail(String key, Object value) {
		user.put(key, value);
	}

	public Map<String, Object> getUser() {

		return user;
	}

}
