package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cases.request.GetCaseListForServiceRequest;
import com.dure.imonitor.cases.request.GetCaseListForServiceWithGlobalFiltersRequest;
import com.dure.imonitor.cases.request.GetReportLineListDataRequest;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.record.GlobalFilterRecord;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.repos.RoleSpecificContentRepository;
import com.dure.imonitor.user.service.impl.RoleAuthorityServiceImpl;
import io.jsonwebtoken.lang.Collections;
import lombok.RequiredArgsConstructor;
import net.sf.json.JSONArray;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GlobalFiltersUtil {
    private final RoleAuthorityServiceImpl roleAuthorityServiceImpl;
    private final LocationBaseDataUtil locationBaseDataUtil;
    private final RoleSpecificContentRepository roleSpecificContentRepository;
    private final GlobalRegistrationUtil globalRegistrationUtil;
    private final MongoTemplate mongoTemplate;
    private final CriteriaUtil criteriaUtil;

    /**
     * Sets global filters for the given request if a role ID is present.
     *
     * @param getReportLineListDataRequest the request containing the data to populate the global filters
     */
    public void setGlobalFilterIfRoleIdPresent(GetReportLineListDataRequest getReportLineListDataRequest) {
        GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getReportLineListDataRequest.getRoleId(), getReportLineListDataRequest.getCommunityId());
        FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations;
        JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
        if (geoLocationFilterData != null && !geoLocationFilterData.isEmpty()) {
            filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData, getReportLineListDataRequest.getCommunityId());
            if (filterCriteriaBasedOnLocations != null) {
                getReportLineListDataRequest.getGlobalFilters().setLocationFilters(filterCriteriaBasedOnLocations);
            } else {
                getReportLineListDataRequest.getGlobalFilters().setLocationFilters(null);
            }
        }
        if (Objects.nonNull(globalFilters.getDateFilter())) {
            getReportLineListDataRequest.getGlobalFilters().setDateFilter(globalFilters.getDateFilter());
        }
        if (Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
            getReportLineListDataRequest.getGlobalFilters().setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
        }
    }

    public boolean isLevelBasedBasedOnFilter(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, boolean levelBased, GetCaseListForServiceRequest getCaseListForServiceRequest) {
        if (getCaseListForServiceWithGlobalFiltersRequest.getRoleId() != null
                && roleSpecificContentRepository
                .existsByCommunityIdAndRoleId(getCaseListForServiceWithGlobalFiltersRequest
                        .getCommunityId(), getCaseListForServiceWithGlobalFiltersRequest
                        .getRoleId())
                && getCaseListForServiceWithGlobalFiltersRequest.getIsDefaultFilters()) {
            GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getCaseListForServiceWithGlobalFiltersRequest.getRoleId(), getCaseListForServiceWithGlobalFiltersRequest.getCommunityId());
            levelBased = globalFilters.getLevelBased();
            FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations;
            JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
            if (globalFilters.getLevelBased()) {
                getCaseListForServiceRequest.setCaseStatusList(globalFilters.getCaseStatusFiltersforadmins());
            }
            if (!Collections.isEmpty(geoLocationFilterData)) {
                filterCriteriaBasedOnLocations = locationBaseDataUtil.setLocationBasedData(geoLocationFilterData, getCaseListForServiceWithGlobalFiltersRequest.getCommunityId());
                if (filterCriteriaBasedOnLocations != null) {
                    globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
                } else {
                    globalFilters.setLocationFilters(null);
                }
            }
            if (globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
                globalFilters.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
            }
            getCaseListForServiceWithGlobalFiltersRequest.setGlobalFilters(globalFilters);
            getCaseListForServiceRequest.setGlobalFilters(globalFilters);
        }
        return levelBased;
    }

    public GlobalFilterRecord getGlobalFilterRecord(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, boolean levelBased, GetCaseListForServiceRequest getCaseListForServiceRequest, Set<Long> existingFilteredUser) {
        if (getCaseListForServiceWithGlobalFiltersRequest.getRoleId() != null
                && roleSpecificContentRepository
                .existsByCommunityIdAndRoleId(getCaseListForServiceWithGlobalFiltersRequest
                                .getCommunityId(),
                        getCaseListForServiceWithGlobalFiltersRequest.getRoleId())
                && !getCaseListForServiceWithGlobalFiltersRequest.getIsDefaultFilters()) {
            GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getCaseListForServiceWithGlobalFiltersRequest.getRoleId(), getCaseListForServiceWithGlobalFiltersRequest.getCommunityId());
            levelBased = globalFilters.getLevelBased();
            GlobalFilters aggregatedGlobalFilter = globalFiltersAggregation(globalFilters, getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters());
            if (Objects.isNull(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData())) {
                if (Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
                    Query query = new Query();
                    if (UserRegistrationQuestionsUtil.nullCheckUserRegistrationQuestions(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData())) {
                        criteriaUtil.createCriteria(globalFilters.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
                        query.addCriteria(
                                Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()));
                        query.fields().include("userId");
                        existingFilteredUser = mongoTemplate.find(query,
                                UserAggregatedData.class).stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet());
                    }
                }
            }
            getCaseListForServiceWithGlobalFiltersRequest.setGlobalFilters(aggregatedGlobalFilter);
            getCaseListForServiceRequest.setGlobalFilters(aggregatedGlobalFilter);
        }
        return new GlobalFilterRecord(levelBased, existingFilteredUser);
    }

    public GlobalFilters globalFiltersAggregation(GlobalFilters globalFiltersAssignedForRole, GlobalFilters selectedGlobalFilters) {
        GlobalFilters globalFilters = new GlobalFilters();
        try {
            if (selectedGlobalFilters != null && globalFiltersAssignedForRole != null) {
                setDAteAndRegistrationInfoFilter(globalFiltersAssignedForRole, selectedGlobalFilters, globalFilters);
                setserviceAndSurveyFilter(globalFiltersAssignedForRole, selectedGlobalFilters, globalFilters);
                setCaseStatusAndNearMeFilter(globalFiltersAssignedForRole, selectedGlobalFilters, globalFilters);
                if (selectedGlobalFilters.getLocationFilters() != null) {
                    globalFilters.setLocationFilters(selectedGlobalFilters.getLocationFilters());
                } else if (Objects.isNull(selectedGlobalFilters.getLocationFilters())) {
                    globalFilters.setLocationFilters(globalFiltersAssignedForRole.getLocationFilters() != null ? globalFiltersAssignedForRole.getLocationFilters() : null);
                }
                globalFilters.setCommonQuestionFliter(selectedGlobalFilters.getCommonQuestionFliter());
                globalFilters.setServiceIds(selectedGlobalFilters.getServiceIds() != null ? selectedGlobalFilters.getServiceIds() : null);
                globalFilters.setSurveyIds(selectedGlobalFilters.getSurveyIds() != null ? selectedGlobalFilters.getSurveyIds() : null);
                if (selectedGlobalFilters.getProjectIds() != null && !selectedGlobalFilters.getProjectIds().isEmpty()) {
                    globalFilters.setProjectIds(selectedGlobalFilters.getProjectIds());
                } else if (globalFiltersAssignedForRole.getProjectIds() != null
                        && !globalFiltersAssignedForRole.getProjectIds().isEmpty()) {
                    globalFilters.setProjectIds(globalFiltersAssignedForRole.getProjectIds());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return globalFilters;
    }

    private static void setCaseStatusAndNearMeFilter(GlobalFilters globalFiltersAssignedForRole, GlobalFilters selectedGlobalFilters, GlobalFilters globalFilters) {
        if (selectedGlobalFilters.getCaseStatusFilter() != null) {
            globalFilters.setCaseStatusFilter(selectedGlobalFilters.getCaseStatusFilter());
        } else if (Objects.isNull(selectedGlobalFilters.getCaseStatusFilter())) {
            globalFilters.setCaseStatusFilter(globalFiltersAssignedForRole.getCaseStatusFilter() != null ? globalFiltersAssignedForRole.getCaseStatusFilter() : null);
        }
        if (selectedGlobalFilters.getNearmeFilters() != null) {
            globalFilters.setNearmeFilters(selectedGlobalFilters.getNearmeFilters());
        } else if (Objects.isNull(selectedGlobalFilters.getNearmeFilters())) {
            globalFilters.setNearmeFilters(globalFiltersAssignedForRole.getNearmeFilters() != null ? globalFiltersAssignedForRole.getNearmeFilters() : null);
        }
    }

    private static void setserviceAndSurveyFilter(GlobalFilters globalFiltersAssignedForRole, GlobalFilters selectedGlobalFilters, GlobalFilters globalFilters) {
        if (selectedGlobalFilters.getServiceFilters() != null) {
            globalFilters.setServiceFilters(selectedGlobalFilters.getServiceFilters());
        } else if (Objects.isNull(selectedGlobalFilters.getServiceFilters())) {
            globalFilters.setServiceFilters(globalFiltersAssignedForRole.getServiceFilters() != null ? globalFiltersAssignedForRole.getServiceFilters() : null);
        }
        if (selectedGlobalFilters.getSurveyFilters() != null) {
            globalFilters.setSurveyFilters(selectedGlobalFilters.getSurveyFilters());
        } else if (Objects.isNull(selectedGlobalFilters.getSurveyFilters())) {
            globalFilters.setSurveyFilters(globalFiltersAssignedForRole.getSurveyFilters() != null ? globalFiltersAssignedForRole.getSurveyFilters() : null);
        }
    }

    private void setDAteAndRegistrationInfoFilter(GlobalFilters globalFiltersAssignedForRole, GlobalFilters selectedGlobalFilters, GlobalFilters globalFilters) {
        if (selectedGlobalFilters.getDateFilter() != null) {
            globalFilters.setDateFilter(selectedGlobalFilters.getDateFilter());
        } else if (Objects.isNull(selectedGlobalFilters.getDateFilter())) {
            globalFilters.setDateFilter(globalFiltersAssignedForRole.getDateFilter() != null ? globalFiltersAssignedForRole.getDateFilter() : null);
        }
        if (selectedGlobalFilters.getRegistrationInfoFilter() != null) {
            List<RegistrationInfoFilter> registrationInfoFilterList = globalRegistrationUtil.getFilterRegistrationList(globalFiltersAssignedForRole, selectedGlobalFilters.getRegistrationInfoFilter());
            globalFilters.setRegistrationInfoFilter(registrationInfoFilterList);
        } else if (Objects.isNull(selectedGlobalFilters.getRegistrationInfoFilter())) {
            globalFilters.setRegistrationInfoFilter(globalFiltersAssignedForRole.getRegistrationInfoFilter() != null ? globalFiltersAssignedForRole.getRegistrationInfoFilter() : null);
        }
    }
}
