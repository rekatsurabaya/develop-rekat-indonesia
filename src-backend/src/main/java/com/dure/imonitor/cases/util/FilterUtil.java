package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cases.request.GetReportLineListDataRequest;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.user.service.impl.RoleAuthorityServiceImpl;
import lombok.RequiredArgsConstructor;
import net.sf.json.JSONArray;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class FilterUtil {
    private final RoleAuthorityServiceImpl roleAuthorityServiceImpl;
    private final LocationBaseDataUtil locationBaseDataUtil;

    /**
     * Sets the filter details for the given GetReportLineListDataRequest.
     *
     * @param getReportLineListDataRequest the request object containing the filter details to be set
     */
    public void setFiltersDetails(GetReportLineListDataRequest getReportLineListDataRequest) {
        GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getReportLineListDataRequest.getRoleId(), getReportLineListDataRequest.getCommunityId());
        if (!Objects.nonNull(getReportLineListDataRequest.getGlobalFilters().getLocationFilters())) {
            FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = null;
            JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
            if (geoLocationFilterData != null && !geoLocationFilterData.isEmpty()) {
                filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData, getReportLineListDataRequest.getCommunityId());
                if (filterCriteriaBasedOnLocations != null) {
                    getReportLineListDataRequest.getGlobalFilters().setLocationFilters(filterCriteriaBasedOnLocations);
                } else {
                    getReportLineListDataRequest.getGlobalFilters().setLocationFilters(null);
                }
            }
        }
        if (getReportLineListDataRequest.getGlobalFilters().getDateFilter() == null) {
            if (globalFilters != null && globalFilters.getDateFilter() != null) {
                getReportLineListDataRequest.getGlobalFilters().setDateFilter(globalFilters.getDateFilter());
            }
        }
        if (globalFilters != null && globalFilters.getUserRegistrationFilterData() != null) {
            getReportLineListDataRequest.getGlobalFilters().setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
        }
    }
}
