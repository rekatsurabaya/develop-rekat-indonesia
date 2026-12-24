package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.request.GetCaseListForServiceRequest;
import com.dure.imonitor.cases.request.GetCaseListForServiceWithGlobalFiltersRequest;

public class CaselistForServiceRequestUtil {
    private CaselistForServiceRequestUtil() {
    }
    public static GetCaseListForServiceRequest prepareGetCaseListForServiceRequest(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest) {
        GetCaseListForServiceRequest getCaseListForServiceRequest = new GetCaseListForServiceRequest();
        setIds(getCaseListForServiceWithGlobalFiltersRequest, getCaseListForServiceRequest);
        getCaseListForServiceRequest.setFilterList(getCaseListForServiceWithGlobalFiltersRequest.getFilterList() != null ? getCaseListForServiceWithGlobalFiltersRequest.getFilterList() : null);
        getCaseListForServiceRequest.setLocationWiseFilterList(getCaseListForServiceWithGlobalFiltersRequest.getLocationWiseFilterList() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLocationWiseFilterList() : null);
        getCaseListForServiceRequest.setLocationFlag(getCaseListForServiceWithGlobalFiltersRequest.getLocationFlag() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLocationFlag() : false);
        getCaseListForServiceRequest.setNetworkFlag(getCaseListForServiceWithGlobalFiltersRequest.getNetworkFlag() != null ? getCaseListForServiceWithGlobalFiltersRequest.getNetworkFlag() : false);
        getCaseListForServiceRequest.setCommunityService(getCaseListForServiceWithGlobalFiltersRequest.getCommunityService() != null ? getCaseListForServiceWithGlobalFiltersRequest.getCommunityService() : false);
        getCaseListForServiceRequest.setLoadAllData(getCaseListForServiceWithGlobalFiltersRequest.getLoadAllData() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLoadAllData() : false);
        getCaseListForServiceRequest.setCaseStatus(getCaseListForServiceWithGlobalFiltersRequest.getCaseStatus() != null ? getCaseListForServiceWithGlobalFiltersRequest.getCaseStatus() : null);
        getCaseListForServiceRequest.setLimitDataFlag(getCaseListForServiceWithGlobalFiltersRequest.getLimitDataFlag() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLimitDataFlag() : false);
        getCaseListForServiceRequest.setLimitFrom(getCaseListForServiceWithGlobalFiltersRequest.getLimitFrom() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLimitFrom() : null);
        getCaseListForServiceRequest.setLimitTo(getCaseListForServiceWithGlobalFiltersRequest.getLimitTo() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLimitTo() : null);
        getCaseListForServiceRequest.setCaseStatusList(getCaseListForServiceWithGlobalFiltersRequest.getCaseStatusList() != null ? getCaseListForServiceWithGlobalFiltersRequest.getCaseStatusList() : null);
        getCaseListForServiceRequest.setSearchCaseId(getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseId());
        getCaseListForServiceRequest.setSearchUserId(getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId());
        getCaseListForServiceRequest.setSearchCaseName(getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseName());
        getCaseListForServiceRequest.setSearchServiceId(getCaseListForServiceWithGlobalFiltersRequest.getSearchServiceId());
        getCaseListForServiceRequest.setGlobalFilters(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters());
        if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter() != null && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().getService() != null && !getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().getService().isEmpty())
            getCaseListForServiceRequest.setDataSourceFilter(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter());
        return getCaseListForServiceRequest;
    }

    private static void setIds(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, GetCaseListForServiceRequest getCaseListForServiceRequest) {
        getCaseListForServiceRequest.setCommunityId(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId() != null ? getCaseListForServiceWithGlobalFiltersRequest.getCommunityId() : null);
        getCaseListForServiceRequest.setLanguageId(getCaseListForServiceWithGlobalFiltersRequest.getLanguageId() != null ? getCaseListForServiceWithGlobalFiltersRequest.getLanguageId() : null);
        getCaseListForServiceRequest.setSelectedLanguage(getCaseListForServiceWithGlobalFiltersRequest.getSelectedLanguage() != null ? getCaseListForServiceWithGlobalFiltersRequest.getSelectedLanguage() : null);
        getCaseListForServiceRequest.setUserId(getCaseListForServiceWithGlobalFiltersRequest.getUserId() != null ? getCaseListForServiceWithGlobalFiltersRequest.getUserId() : null);
        getCaseListForServiceRequest.setSocialUID(getCaseListForServiceWithGlobalFiltersRequest.getSocialUID() != null ? getCaseListForServiceWithGlobalFiltersRequest.getSocialUID() : null);
    }
}
