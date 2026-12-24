package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class GetInfoUsingLatLongRequest {

	private String latitude;
	private String longitude;
	private String apikey;
}
