package com.dure.imonitor.user.response;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class GetFacilityListResponse {

	List<String> facilityNames = new ArrayList<String>();
}
