package com.dure.imonitor.master.request;

import java.util.List;

import lombok.Data;

@Data
public class MasterLocationDataByCountryIdRequest {

	private List<Long> countryIds;
}
