package com.dure.imonitor.master.request;

import lombok.Data;

@Data
public class MasterDistrictCommunitywiseRequest {
String communityId;
Long countryId;
Long provinceId;
String provincename;

Long roleId;
private Boolean isDefaultFilters = Boolean.TRUE;
private Integer levelId;
}
