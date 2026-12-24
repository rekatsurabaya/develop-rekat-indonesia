package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.constants.UserConstants;
import com.dure.imonitor.cases.request.GetCaseListForServiceRequest;
import com.dure.imonitor.cases.request.GetCaseListForServiceWithGlobalFiltersRequest;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.master.model.MasterSource;
import com.dure.imonitor.master.repos.MasterSourceRepository;
import com.dure.imonitor.user.pojo.UserRegQuestionOptionData;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class CriteriaUtil {
    private final MasterSourceRepository masterSourceRepository;

    /**
     * Creates criteria for querying user registration questions.
     *
     * @param listRegQuestionsList the list of user registration question option data
     * @param query the query object to which the criteria will be added
     */
    public void createCriteria(List<UserRegQuestionOptionData> listRegQuestionsList, Query query) {
        Criteria criteria = new Criteria();
        List<Criteria> mainCriteria = new ArrayList<>();
        for (UserRegQuestionOptionData questionIndicator : listRegQuestionsList) {
            innerCriteria(mainCriteria, questionIndicator);

        }
        criteria.andOperator(mainCriteria.toArray(new Criteria[mainCriteria.size()]));

        query.addCriteria(criteria);
    }

    /**
     * Adds criteria for user registration questions and their dependent questions to the main criteria list.
     *
     * @param mainCriteria the list of main criteria to which the new criteria will be added
     * @param questionIndicator the user registration question option data containing the criteria details
     */
    private void innerCriteria(List<Criteria> mainCriteria, UserRegQuestionOptionData questionIndicator) {
        if (null != questionIndicator.getOptionMap() && !questionIndicator.getOptionMap().isEmpty()) {
            mainCriteria.add(Criteria.where("userRegistrationQuestionList")
                    .elemMatch(Criteria.where("questionId").in(questionIndicator.getQuestionIds())
                            .and("response").in(questionIndicator.getOptionMap())));
        }
        if (null != questionIndicator.getDependentUserRegQuestionOptionData()
                && !questionIndicator.getDependentUserRegQuestionOptionData().isEmpty()) {
            for (UserRegQuestionOptionData dependent : questionIndicator
                    .getDependentUserRegQuestionOptionData()) {
                if (null != dependent.getOptionMap() && !dependent.getOptionMap().isEmpty()) {
                    mainCriteria.add(
                            Criteria.where("userRegistrationQuestionList").elemMatch(
                                    Criteria.where("questionId").in(dependent.getQuestionIds())
                                            .and("response").in(dependent.getOptionMap())));
                }
                if (null != dependent.getDependentUserRegQuestionOptionData()
                        && !dependent.getDependentUserRegQuestionOptionData().isEmpty()) {
                    innerCriteria(mainCriteria, dependent);
                }

            }
        }
    }

    public static List<Criteria> criteriaWithFilters(GlobalFilters globalFilters,
                                              Set<Long> users, List<Criteria> criteriaList) {
        addIterationCriteria(users, criteriaList);
        if (null != globalFilters.getLocationFilters()) {
            if (null != globalFilters.getLocationFilters().getDistrict() && !globalFilters.getLocationFilters().getDistrict().isEmpty()) {
                Criteria iterationCriteria = new Criteria().orOperator(
                        Criteria.where(UserConstants.USER_REG_LOCATION_DETAILS).exists(true)
                                .and(UserConstants.USER_REG_LOCATION_DETAILS_DISTRICT).in(globalFilters.getLocationFilters().getDistrict()),
                        Criteria.where(UserConstants.USER_REG_LOCATION_DETAILS).exists(false)
                                .and("locationDetails.district").in(globalFilters.getLocationFilters().getDistrict()));
                criteriaList.add(iterationCriteria);
            } else if (null != globalFilters.getLocationFilters().getProvince() && !globalFilters.getLocationFilters().getProvince().isEmpty()) {
                Criteria iterationCriteria = new Criteria().orOperator(
                        Criteria.where(UserConstants.USER_REG_LOCATION_DETAILS).exists(true)
                                .and("userRegLocationDetails.province").in(globalFilters.getLocationFilters().getProvince()),
                        Criteria.where(UserConstants.USER_REG_LOCATION_DETAILS).exists(false)
                                .and("locationDetails.province").in(globalFilters.getLocationFilters().getProvince()));
                criteriaList.add(iterationCriteria);
            } else if (null != globalFilters.getLocationFilters().getCountry() && !globalFilters.getLocationFilters().getCountry().isEmpty()) {
                Criteria iterationCriteria = new Criteria().orOperator(
                        Criteria.where(UserConstants.USER_REG_LOCATION_DETAILS).exists(true)
                                .and("userRegLocationDetails.country").in(globalFilters.getLocationFilters().getCountry()),
                        Criteria.where(UserConstants.USER_REG_LOCATION_DETAILS).exists(false)
                                .and("locationDetails.country").in(globalFilters.getLocationFilters().getCountry()));
                criteriaList.add(iterationCriteria);
            }
        }
        if (null != globalFilters.getDateFilter()
                && null != globalFilters.getDateFilter().getFrom()
                && null != globalFilters.getDateFilter().getTo()) {
            Criteria iterationCriteria = Criteria.where("createdDate").gte(globalFilters.getDateFilter().getFrom()).lte(globalFilters.getDateFilter().getTo());
            criteriaList.add(iterationCriteria);
        }
        if (null != globalFilters.getCaseStatusFilter() && !globalFilters.getCaseStatusFilter().isEmpty()) {

            Criteria iterationCriteria = Criteria.where("caseStatus.status").in(globalFilters.getCaseStatusFilter());
            criteriaList.add(iterationCriteria);
        }
        if (null != globalFilters.getNearmeFilters() && !globalFilters.getNearmeFilters().isEmpty()) {
            Criteria iterationCriteria = Criteria.where("nearmeCaseIdDetails._id").in(globalFilters.getNearmeFilters());
            criteriaList.add(iterationCriteria);
        }
        return criteriaList;
    }

    private static void addIterationCriteria(Set<Long> users, List<Criteria> criteriaList) {
        if (users != null && !users.isEmpty()) {
            Criteria iterationCriteria = Criteria.where(UserConstants.USER_ID).in(users);
            criteriaList.add(iterationCriteria);
        }
    }

    public void prepareCriteriaList(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, List<Criteria> criteriaList) {
        if (null != getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId()) {
            Criteria userIdCriteria = Criteria.where(UserConstants.USER_ID).is(getCaseListForServiceWithGlobalFiltersRequest.getSearchUserId());
            criteriaList.add(userIdCriteria);
        }
        if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null
                && null != getCaseListForServiceWithGlobalFiltersRequest
                .getGlobalFilters().getDataSourceFilter()
                && null != getCaseListForServiceWithGlobalFiltersRequest
                .getGlobalFilters().getDataSourceFilter().getService()) {
            if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().getService().size() > 0) {
                Criteria dataSourceCriteria = Criteria.where("dataSourceId").in(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().getService());
                criteriaList.add(dataSourceCriteria);
            } else {
                List<MasterSource> masterSourceList = masterSourceRepository.findByCommunityIdAndMasterSourceAndIsActiveTrue(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId(), "Service");
                List<String> dataSourceIds = new ArrayList<>();
                for (MasterSource masterSource : masterSourceList) {
                    dataSourceIds.add(masterSource.getId());
                }
                getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().setService(dataSourceIds);
                Criteria dataSourceCriteria = Criteria.where("dataSourceId").in(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().getService());
                criteriaList.add(dataSourceCriteria);
            }

        }
    }
    public static boolean isServiceCheckAndPrepareCriteriaList(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, GetCaseListForServiceRequest getCaseListForServiceRequest, List<Criteria> criteriaList, boolean serviceCheck) {
        if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null
                && null != getCaseListForServiceWithGlobalFiltersRequest
                .getGlobalFilters().getAssistedModelFlag()) {
            if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getAssistedModelFlag()) {
                Criteria assistedModelCriteria = Criteria.where("healthWorkerId").ne(null);
                criteriaList.add(assistedModelCriteria);
            } else {
                Criteria assistedModelCriteria = Criteria.where("healthWorkerId").is(null);
                criteriaList.add(assistedModelCriteria);
            }
        } else if (null != getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseId()) {
            Criteria caseIdCriteria = Criteria.where("_id").is(getCaseListForServiceWithGlobalFiltersRequest.getSearchCaseId());
            criteriaList.add(caseIdCriteria);
        } else if (null != getCaseListForServiceWithGlobalFiltersRequest.getSearchServiceId()) {
            Criteria serviceNameCriteria = Criteria.where("serviceId").is(getCaseListForServiceWithGlobalFiltersRequest.getSearchServiceId());
            criteriaList.add(serviceNameCriteria);
            serviceCheck = Boolean.FALSE;
        } else if (getCaseListForServiceRequest.getUserId() != null) {
            Criteria userIdCriteria = Criteria.where(UserConstants.USER_ID).is(getCaseListForServiceRequest.getUserId());
            criteriaList.add(userIdCriteria);
        } else if (getCaseListForServiceRequest.getSocialUID() != null) {
            Criteria socialUIDCriteria = Criteria.where("socialUID").is(getCaseListForServiceRequest.getSocialUID());
            criteriaList.add(socialUIDCriteria);
        }
        return serviceCheck;
    }

    public static void addQuestionFilterInCriteriaList(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, List<Criteria> criteriaList) {
        if (getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters() != null
                && null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter()
                && null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getQuestionIds()
                && !getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getQuestionIds().isEmpty()
                && null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getOptionSelected()
                && !getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getOptionSelected().isEmpty()) {
            Criteria questionFilter = Criteria.where("questionResponse").elemMatch(Criteria.where("_id")
                    .in(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getQuestionIds())
                    .and("response.value").in(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getCommonQuestionFliter().getOptionSelected()));
            criteriaList.add(questionFilter);
        }
    }

    public static void addServiceIdRoleAndDraftCriteria(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, List<Criteria> criteriaList, boolean serviceCheck, List<Long> serviceIdsList) {
        if (serviceCheck == true && null != serviceIdsList && !serviceIdsList.isEmpty()) {
            Criteria serviceIdCriteria = Criteria.where("serviceId").in(serviceIdsList);
            criteriaList.add(serviceIdCriteria);
        }

        if (getCaseListForServiceWithGlobalFiltersRequest.getCaseIdStatusFlag()) {
            Criteria draftCriteria = Criteria.where("caseIdStatus").ne("Draft");
            criteriaList.add(draftCriteria);
        }
        if (getCaseListForServiceWithGlobalFiltersRequest.getRoleFilterId() != null) {
            Criteria roleCriteria = Criteria.where("caseStatus.caseResponderRoleId").is(getCaseListForServiceWithGlobalFiltersRequest.getRoleFilterId())
                    .and("caseStatus.status").is(getCaseListForServiceWithGlobalFiltersRequest.getCaseStatus());
            criteriaList.add(roleCriteria);
        }
    }

    public static void addOverAllCriteriaInAggregation(GetCaseListForServiceRequest getCaseListForServiceRequest, Query aggregatedQuery, Criteria overAllCriteria, List<Criteria> criteriaList) {
        if (null != getCaseListForServiceRequest.getCaseStatus()) {
            Criteria actualCaseListCriteria = Criteria.where("caseStatus.status").is(getCaseListForServiceRequest.getCaseStatus());
            criteriaList.add(actualCaseListCriteria);
            if (!criteriaList.isEmpty()) {
                overAllCriteria.andOperator(criteriaList.toArray(new Criteria[criteriaList.size()]));
            }
            aggregatedQuery.addCriteria(overAllCriteria);
        }
    }
}
