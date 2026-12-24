package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.request.GetCaseListForServiceRequest;
import com.dure.imonitor.cases.request.GetCaseListForServiceWithGlobalFiltersRequest;
import com.dure.imonitor.cases.response.GetCaseListForInboxResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CaseListForInboxResponseUtil {
    private final MongoTemplate mongoTemplate;
    public void createCaseListForInboxResponse(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, GetCaseListForServiceRequest getCaseListForServiceRequest, GetCaseListForInboxResponse response, Criteria countStatusCriteria) {
        if (!getCaseListForServiceRequest.getLoadAllData()
                && getCaseListForServiceRequest.getCaseStatusList() != null
                && getCaseListForServiceRequest.getCaseStatusList().size() > 0) {
            Map<String, Integer> caseStatusCount = new HashMap<>();
            List<String> masterCaseStatusList = getCaseListForServiceRequest.getCaseStatusList();
            for (String caseStatus : masterCaseStatusList) {
                Criteria caseStatusCriteria = new Criteria();
                caseStatusCriteria.and("caseStatus.status").is(caseStatus);
                if (null != countStatusCriteria) {
                    caseStatusCriteria = new Criteria().andOperator(countStatusCriteria, caseStatusCriteria);
                } else {
                    caseStatusCriteria = countStatusCriteria;
                }
                Query caseCountQuery = new Query();
                caseCountQuery.addCriteria(caseStatusCriteria);

                caseCountQuery.addCriteria(Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()))
                        .addCriteria(Criteria.where("isActive").is(true));

                caseStatusCount.put(caseStatus, (int) (long) mongoTemplate.count(caseCountQuery, CaseSetForService.class));
            }
            response.setCaseStatusCount(caseStatusCount);
        }
    }
}
