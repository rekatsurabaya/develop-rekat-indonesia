package com.dure.imonitor.cases.dto;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.IndicatorQuestionLinking;
import com.dure.imonitor.cases.request.GetReportLineListDataRequest;
import com.dure.imonitor.community.request.GetIndicatorCountQuestionWiseRequest;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.Set;

@Getter
@Setter
@Builder
public class PrepareCaseListDTO {
    private GetReportLineListDataRequest reportLineListDataRequest;
    private Set<Long> filteredUsers;
    private IndicatorQuestionLinking indicatorQuestionLinking;
    private GetIndicatorCountQuestionWiseRequest indicatorCountQuestionWiseRequest;
    private Set<CaseSetForService> caseList;
    private Set<Long> indicatorIds;
    private Set<Long> userIds;
    private Map<String, Set<Long>> indicatorWiseCases;
}
