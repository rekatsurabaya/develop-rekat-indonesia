package com.dure.imonitor.nearme.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NearmeMapData {

	private long id;
	private String address;
	private String communityId;
	private String name;
	private String code;
	private String latitude;
	private String longitude;
	private String type;
	private Integer countOfCasesRaised;
}
