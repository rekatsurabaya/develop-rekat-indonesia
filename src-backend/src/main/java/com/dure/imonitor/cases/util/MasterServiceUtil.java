package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.constants.CaseSetConstants;
import com.dure.imonitor.cases.request.GetCaseListForServiceRequest;
import com.dure.imonitor.cases.request.GetCaseListForServiceWithGlobalFiltersRequest;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MasterServiceUtil {
    private final MongoTemplate mongoTemplate;
    private final MasterServiceRepository masterServiceRepository;
    public List<MasterService> getMasterServiceList(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, GetCaseListForServiceRequest getCaseListForServiceRequest) {
        List<MasterService> masterServiceList;
        if (!getCaseListForServiceRequest.getCommunityService()) {
            Query masterServiceQuery = new Query(Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()))
                    .addCriteria(Criteria.where("languageId").is(getCaseListForServiceRequest.getSelectedLanguage() != null
                            ? getCaseListForServiceRequest.getSelectedLanguage()
                            : 1))
                    .addCriteria(new Criteria().orOperator(Criteria.where(CaseSetConstants.COMMUNITY_SERVICE).is(null),
                            Criteria.where(CaseSetConstants.COMMUNITY_SERVICE).is(false)));
            masterServiceList = mongoTemplate.find(masterServiceQuery, MasterService.class);
        } else {
            Query masterServiceQuery = new Query(Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()))
                    .addCriteria(Criteria.where("languageId").is(getCaseListForServiceRequest.getSelectedLanguage() != null
                            ? getCaseListForServiceRequest.getSelectedLanguage()
                            : 1)).addCriteria(Criteria.where(CaseSetConstants.COMMUNITY_SERVICE).is(true));
            masterServiceList = mongoTemplate.find(masterServiceQuery, MasterService.class);
        }
        return masterServiceList;
    }

    public List<MasterService> prepareMasterServiceList(GetCaseListForServiceRequest getCaseListForServiceRequest) {
        List<MasterService> masterServiceList;
        if (!getCaseListForServiceRequest.getCommunityService()) {
            masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageId(
                    getCaseListForServiceRequest.getCommunityId(),
                    getCaseListForServiceRequest.getSelectedLanguage() != null
                            ? getCaseListForServiceRequest.getSelectedLanguage()
                            : 1);
            masterServiceList = masterServiceList.stream()
                    .filter(p -> !p.getCommunityService() || Objects.isNull(p.getCommunityService()))
                    .collect(Collectors.toList());

        } else {
            masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndCommunityService(
                    getCaseListForServiceRequest.getCommunityId(),
                    getCaseListForServiceRequest.getSelectedLanguage() != null
                            ? getCaseListForServiceRequest.getSelectedLanguage()
                            : 1,
                    Boolean.TRUE);
        }
        return masterServiceList;
    }
}
