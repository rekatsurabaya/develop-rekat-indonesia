package com.dure.imonitor.cases.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
public class Response {

	public Response() {
		super();
	}

	private JSONArray value;
}
