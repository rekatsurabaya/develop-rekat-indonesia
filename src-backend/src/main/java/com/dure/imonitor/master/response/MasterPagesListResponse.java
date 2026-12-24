package com.dure.imonitor.master.response;

import lombok.Data;
import net.sf.json.JSONObject;

@Data
public class MasterPagesListResponse {

	private JSONObject page;
	private JSONObject section;
	private JSONObject chart;
	
}
