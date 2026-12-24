package com.dure.imonitor.user.pojo;

import java.util.List;

import lombok.Data;

@Data
public class UserLocationDetails {
	private Long countryId;
	private List<Long> provinceId;
	private List<Long> cityId;
}
