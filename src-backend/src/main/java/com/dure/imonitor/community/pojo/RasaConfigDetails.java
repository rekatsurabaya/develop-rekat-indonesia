package com.dure.imonitor.community.pojo;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

@Data
public class RasaConfigDetails {


	private String channelName;

	private Map<Long,String> urls = new HashMap<Long, String>();

}
