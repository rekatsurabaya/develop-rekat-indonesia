package com.dure.imonitor.core.dto;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class ResponseDTO<T> {

	private int status;
	private T data;
	private String message;
	private JSONArray suggested_replies;
	private Integer dataSize;

}
