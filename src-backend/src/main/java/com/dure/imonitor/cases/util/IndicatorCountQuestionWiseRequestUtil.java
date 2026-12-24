package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.request.GetReportLineListDataRequest;
import com.dure.imonitor.community.request.GetIndicatorCountQuestionWiseRequest;

public class IndicatorCountQuestionWiseRequestUtil {
    private IndicatorCountQuestionWiseRequestUtil() {
    }

    /**
     * Creates a GetIndicatorCountQuestionWiseRequest object based on the provided GetReportLineListDataRequest.
     *
     * @param getReportLineListDataRequest the request containing the data to populate the GetIndicatorCountQuestionWiseRequest
     * @return a GetIndicatorCountQuestionWiseRequest object populated with data from the provided request
     */
    public static GetIndicatorCountQuestionWiseRequest getGetIndicatorCountQuestionWiseRequest(GetReportLineListDataRequest getReportLineListDataRequest) {
        GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
        getIndicatorCountQuestionWiseRequest.setCommunityId(getReportLineListDataRequest.getCommunityId());
        getIndicatorCountQuestionWiseRequest.setDateFilter(getReportLineListDataRequest.getGlobalFilters() != null && getReportLineListDataRequest.getGlobalFilters().getDateFilter() != null ? getReportLineListDataRequest.getGlobalFilters().getDateFilter() : null);
        getIndicatorCountQuestionWiseRequest.setLocationFilters(getReportLineListDataRequest.getGlobalFilters() != null && getReportLineListDataRequest.getGlobalFilters().getLocationFilters() != null ? getReportLineListDataRequest.getGlobalFilters().getLocationFilters() : null);
        if (getReportLineListDataRequest.getGlobalFilters() != null && getReportLineListDataRequest.getGlobalFilters().getDataSourceFilter() != null && getReportLineListDataRequest.getGlobalFilters().getDataSourceFilter().getService() != null && !getReportLineListDataRequest.getGlobalFilters().getDataSourceFilter().getService().isEmpty())
            getIndicatorCountQuestionWiseRequest.setDataSourceFilter(getReportLineListDataRequest.getGlobalFilters().getDataSourceFilter());
        if (getReportLineListDataRequest.getGlobalFilters() != null && getReportLineListDataRequest.getGlobalFilters().getServiceIds() != null && !getReportLineListDataRequest.getGlobalFilters().getServiceIds().isEmpty())
            getIndicatorCountQuestionWiseRequest.setServiceIds(getReportLineListDataRequest.getGlobalFilters().getServiceIds());
        return getIndicatorCountQuestionWiseRequest;
    }
}
