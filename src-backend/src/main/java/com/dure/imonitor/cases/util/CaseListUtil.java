package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.dto.PrepareCaseListDTO;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.request.GetCaseListForServiceRequest;
import com.dure.imonitor.cases.request.GetCaseListForServiceWithGlobalFiltersRequest;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CaseListUtil {
    private final CommunityServiceImpl communityServiceImpl;
    private final MongoTemplate mongoTemplate;
    private final CaseSetServiceRepository caseSetServiceRepository;
    public void prepareCaseList(PrepareCaseListDTO prepareCaseListDTO) {
        if (null != prepareCaseListDTO.getIndicatorQuestionLinking()) {
            Query query = new Query();
            Criteria indicatorCriteria = communityServiceImpl.criteriaGetAllCasesforIndicator(prepareCaseListDTO.getIndicatorCountQuestionWiseRequest(), prepareCaseListDTO.getIndicatorQuestionLinking());
            query = communityServiceImpl.guerywithFiltersforCase(prepareCaseListDTO.getIndicatorCountQuestionWiseRequest(), prepareCaseListDTO.getFilteredUsers(), query);
            query.addCriteria(indicatorCriteria);

            query.with(Sort.by(Sort.Direction.DESC, "createdDate"));
            query.fields().include("_id");
            if (prepareCaseListDTO.getReportLineListDataRequest().getLimitToApply()
                    && Objects.nonNull(prepareCaseListDTO.getReportLineListDataRequest().getLimitFrom())
                    && Objects.nonNull(prepareCaseListDTO.getReportLineListDataRequest().getLimitTo())) {
                    query.skip(prepareCaseListDTO.getReportLineListDataRequest().getLimitFrom());
                    query.limit(prepareCaseListDTO.getReportLineListDataRequest().getLimitTo() - prepareCaseListDTO.getReportLineListDataRequest().getLimitFrom());
                }

            Set<Long> caseSetIds = mongoTemplate.find(query, CaseSetForService.class).stream().map(id -> id.getId()).collect(Collectors.toSet());
            for (IndicatorQuestionMapping indicatorMap : prepareCaseListDTO.getIndicatorQuestionLinking().getIndicatorQuestionMapping()) {
                Query individualIndicatorQuery = new Query();
                Long indicatorId = indicatorMap.getIndicatorId();
                prepareCaseListDTO.getIndicatorIds().add(indicatorId);
                List<CaseSetForService> caseSetForServiceList = new LinkedList<>();
                if (indicatorMap.getIndicatorQuestionList() != null && !indicatorMap.getIndicatorQuestionList().isEmpty()) {
                    Criteria individualIndicatorCriteria = communityServiceImpl.getCriteriaBasedonIndicatorForCaseIds(
                            indicatorMap);
                    individualIndicatorQuery.addCriteria(Criteria.where("_id").in(caseSetIds))
                            .addCriteria(individualIndicatorCriteria);

                    caseSetForServiceList = mongoTemplate.find(individualIndicatorQuery, CaseSetForService.class);
                }
                Set<Long> caseIdSet = new HashSet<>();

                caseSetForServiceList.stream().forEach(i -> {
                    caseIdSet.add(i.getId());
                    prepareCaseListDTO.getUserIds().add(i.getUserId());
                });
                if (prepareCaseListDTO.getIndicatorWiseCases().containsKey(indicatorMap.getIndicatorName())) {
                    caseIdSet.addAll(prepareCaseListDTO.getIndicatorWiseCases().get(indicatorMap.getIndicatorName()));
                }
                prepareCaseListDTO.getIndicatorWiseCases().put(indicatorMap.getIndicatorName(), caseIdSet);
                prepareCaseListDTO.getCaseList().addAll(caseSetForServiceList);
            }
        }
    }

    public static List<CaseSetForService> prepareCaseSetList(List<CaseSetForService> caseSetList, GetCaseListForServiceRequest getCaseListForServiceRequest) {
        if (getCaseListForServiceRequest.getCaseStatus() != null) {
            if (!getCaseListForServiceRequest.getLimitDataFlag()) {
                caseSetList = caseSetList.stream()
                        .filter(caseData -> caseData.getCaseStatus().getStatus().equalsIgnoreCase(getCaseListForServiceRequest.getCaseStatus()))
                        .collect(Collectors.toList());
            } else {
                caseSetList = caseSetList.stream()
                        .filter(caseData -> caseData.getCaseStatus() != null && caseData.getCaseStatus().getStatus() != null)
                        .filter(caseData -> caseData.getCaseStatus().getStatus().equalsIgnoreCase(getCaseListForServiceRequest.getCaseStatus()))
                        .collect(Collectors.toList());
                if (caseSetList != null && caseSetList.size() > 0) {
                    if (getCaseListForServiceRequest.getLimitTo() > caseSetList.size())
                        caseSetList = caseSetList.subList(getCaseListForServiceRequest.getLimitFrom(), getCaseListForServiceRequest.getLimitTo() - (getCaseListForServiceRequest.getLimitTo() - caseSetList.size()));
                    else
                        caseSetList = caseSetList.subList(getCaseListForServiceRequest.getLimitFrom(), getCaseListForServiceRequest.getLimitTo());
                }
            }

        }
        return caseSetList;
    }

    public List<CaseSetForService> prepareCasesSetList(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, GetCaseListForServiceRequest getCaseListForServiceRequest, List<Long> serviceIdsList) {
        List<CaseSetForService> caseSetList;
        if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {

            caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndServiceIdInAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
                    getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(), serviceIdsList, getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(), getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());

        } else {
            caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndServiceIdInAndIsActiveIsTrueOrderByCreatedDateDesc(
                    getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(), serviceIdsList);
        }
        return caseSetList;
    }

    public List<CaseSetForService> prepareCaseSetUtilIfSocialUIDPresent(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, GetCaseListForServiceRequest getCaseListForServiceRequest, List<Long> serviceIdsList) {
        List<CaseSetForService> caseSetList;
        if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
            caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndServiceIdInAndSocialUIDAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
                    getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(), serviceIdsList,
                    getCaseListForServiceRequest.getSocialUID(), getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(), getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());
        } else {
            caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndServiceIdInAndSocialUIDAndIsActiveIsTrueOrderByCreatedDateDesc(
                    getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(), serviceIdsList,
                    getCaseListForServiceRequest.getSocialUID());
        }
        return caseSetList;
    }

    public List<CaseSetForService> prepareCaseSetListIfUserIdPresent(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, GetCaseListForServiceRequest getCaseListForServiceRequest, List<Long> serviceIdsList) {
        List<CaseSetForService> caseSetList;
        if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
            caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndServiceIdInAndUserIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
                    getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(), serviceIdsList,
                    getCaseListForServiceRequest.getUserId(), getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(), getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());
        } else {

            caseSetList = caseSetServiceRepository.findByCommunityIdAndLanguageIdAndServiceIdInAndUserIdAndIsActiveIsTrueOrderByCreatedDateDesc(
                    getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceRequest.getLanguageId(), serviceIdsList,
                    getCaseListForServiceRequest.getUserId());
        }
        return caseSetList;
    }

    public List<CaseSetForService> prepareCaseSetListIfSearchCaseNamePresent(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, GetCaseListForServiceRequest getCaseListForServiceRequest, List<Long> serviceIdsList) {
        List<CaseSetForService> caseSetList;
        if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null
                && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
            caseSetList = caseSetServiceRepository.findByCommunityIdAndServiceIdInAndCreatedDateBetweenAndServiceNameRegexIgnoreCaseAndIsActiveIsTrueOrderByCreatedDateDesc(
                    getCaseListForServiceRequest.getCommunityId(), serviceIdsList, getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()
                            .getFrom(), getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()
                            .getTo(), getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseName());
        } else {
            caseSetList = caseSetServiceRepository.findByCommunityIdAndServiceIdInAndServiceNameRegexIgnoreCaseAndIsActiveIsTrueOrderByCreatedDateDesc(
                    getCaseListForServiceRequest.getCommunityId(), serviceIdsList, getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseName());
        }
        return caseSetList;
    }

    public List<CaseSetForService> prepareCaseSetListIfSearchCaseIdPresent(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, GetCaseListForServiceRequest getCaseListForServiceRequest, List<Long> serviceIdsList) {
        List<CaseSetForService> caseSetList;
        if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null
                && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
            caseSetList = caseSetServiceRepository.findByIdAndServiceIdInAndCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
                    getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseId(), serviceIdsList,
                    getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()
                            .getFrom(), getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()
                            .getTo());
        } else {
            caseSetList = caseSetServiceRepository.findByIdAndServiceIdInAndCommunityIdAndIsActiveIsTrueOrderByCreatedDateDesc(
                    getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseId(), serviceIdsList,
                    getCaseListForServiceRequest.getCommunityId());
        }
        return caseSetList;
    }

    public List<CaseSetForService> prepareCaseSetListIFSearchUserIdPresent(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, GetCaseListForServiceRequest getCaseListForServiceRequest, List<Long> serviceIdsList) {
        List<CaseSetForService> caseSetList;
        if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null
                && getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null) {
            caseSetList = caseSetServiceRepository
                    .findByCommunityIdAndUserIdAndServiceIdInAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
                            getCaseListForServiceRequest.getCommunityId(), getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId(), serviceIdsList,
                            getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()
                                    .getFrom(),
                            getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()
                                    .getTo());
        } else {

            caseSetList = caseSetServiceRepository
                    .findByCommunityIdAndServiceIdInAndUserIdAndIsActiveIsTrueOrderByCreatedDateDesc(
                            getCaseListForServiceRequest.getCommunityId(), serviceIdsList, getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId());
        }
        return caseSetList;
    }
}
