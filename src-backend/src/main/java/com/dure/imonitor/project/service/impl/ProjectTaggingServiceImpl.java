package com.dure.imonitor.project.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.CasesAggregatedData;
import com.dure.imonitor.cases.model.SurveyAggregatedData;
import com.dure.imonitor.project.model.Project;
import com.dure.imonitor.project.pojo.AssignedItem;
import com.dure.imonitor.project.pojo.ProjectGeography;
import com.dure.imonitor.project.pojo.ProjectLga;
import com.dure.imonitor.project.repos.ProjectRepository;
import com.dure.imonitor.project.response.BackfillProjectIdsResponse;
import com.dure.imonitor.project.service.ProjectTaggingService;
import com.dure.imonitor.user.pojo.LocationDetails;

@Service
public class ProjectTaggingServiceImpl implements ProjectTaggingService {

	private static final Logger logger = LogManager.getLogger(ProjectTaggingServiceImpl.class);

	public static final String ITEM_TYPE_SERVICE = "SERVICE";
	public static final String ITEM_TYPE_SURVEY = "SURVEY";

	@Autowired
	private ProjectRepository projectRepository;
	@Autowired
	private MongoTemplate mongoTemplate;

	@Override
	public List<Long> resolveProjectIds(String communityId, Long itemId, String itemType, Date createdDate,
			LocationDetails primaryLocation, LocationDetails fallbackLocation) {
		List<Long> matched = new ArrayList<>();
		if (communityId == null || communityId.isBlank() || itemId == null || itemType == null || createdDate == null) {
			return matched;
		}

		LocationDetails location = resolveLocation(primaryLocation, fallbackLocation);
		String province = normalize(location != null ? location.getProvince() : null);
		String district = normalize(location != null ? location.getDistrict() : null);

		List<Project> candidates = projectRepository
				.findByCommunityIdAndIsArchivedFalseAndEligibleForLiveTaggingTrue(communityId);

		Set<Long> ids = new LinkedHashSet<>();
		for (Project project : candidates) {
			try {
				if (!isWithinDateWindow(project, createdDate)) {
					continue;
				}
				if (!isAssigned(project, itemId, itemType)) {
					continue;
				}
				if (!matchesGeography(project, province, district)) {
					continue;
				}
				ids.add(project.getId());
			} catch (Exception e) {
				logger.warn("Project tagging skip for project {} : {}", project.getId(), e.getMessage());
			}
		}
		matched.addAll(ids);
		return matched;
	}

	@Override
	public BackfillProjectIdsResponse backfillProjectIds(Project project) {
		BackfillProjectIdsResponse response = new BackfillProjectIdsResponse();
		response.setProjectId(project.getId());
		response.setProjectCode(project.getProjectCode());
		if (project.getId() == null || project.getCommunityId() == null || project.getAssignedItems() == null
				|| project.getAssignedItems().isEmpty()) {
			response.setMessage("Nothing to backfill");
			return response;
		}

		Set<Long> serviceCaseIds = new HashSet<>();
		Set<Long> surveyCaseIds = new HashSet<>();

		for (AssignedItem item : project.getAssignedItems()) {
			if (item == null || item.getItemId() == null || item.getItemType() == null) {
				continue;
			}
			if (ITEM_TYPE_SERVICE.equalsIgnoreCase(item.getItemType())) {
				serviceCaseIds.addAll(findMatchingServiceCaseIds(project, item.getItemId()));
			} else if (ITEM_TYPE_SURVEY.equalsIgnoreCase(item.getItemType())) {
				surveyCaseIds.addAll(findMatchingSurveyCaseIds(project, item.getItemId()));
			}
		}

		long serviceUpdated = addProjectIdToIds(CaseSetForService.class, serviceCaseIds, project.getId());
		long surveyUpdated = addProjectIdToIds(CaseSetSurvey.class, surveyCaseIds, project.getId());

		// Mirror onto aggregated docs linked by caseId / survey response id
		long casesAgg = 0;
		long surveyAgg = 0;
		if (!serviceCaseIds.isEmpty()) {
			Query aq = new Query(Criteria.where("communityId").is(project.getCommunityId()).and("caseId")
					.in(serviceCaseIds));
			casesAgg = mongoTemplate.updateMulti(aq, new Update().addToSet("projectIds", project.getId()),
					CasesAggregatedData.class).getModifiedCount();
		}
		if (!surveyCaseIds.isEmpty()) {
			Query aq = new Query(Criteria.where("communityId").is(project.getCommunityId()).and("surveyCaseId")
					.in(surveyCaseIds));
			surveyAgg = mongoTemplate.updateMulti(aq, new Update().addToSet("projectIds", project.getId()),
					SurveyAggregatedData.class).getModifiedCount();
		}

		response.setServiceCasesUpdated(serviceUpdated);
		response.setSurveyCasesUpdated(surveyUpdated);
		response.setCasesAggregatedUpdated(casesAgg);
		response.setSurveyAggregatedUpdated(surveyAgg);
		response.setMessage("Backfill completed for matching historical responses");
		logger.info(
				"backfillProjectIds projectId={} serviceCases={} surveyCases={} casesAgg={} surveyAgg={}",
				project.getId(), serviceUpdated, surveyUpdated, casesAgg, surveyAgg);
		return response;
	}

	@Override
	public long removeProjectIdFromResponses(String communityId, Long projectId) {
		if (communityId == null || communityId.isBlank() || projectId == null) {
			return 0L;
		}
		Query q = new Query(Criteria.where("communityId").is(communityId).and("projectIds").is(projectId));
		Update u = new Update().pull("projectIds", projectId);
		long total = 0;
		total += mongoTemplate.updateMulti(q, u, CaseSetForService.class).getModifiedCount();
		total += mongoTemplate.updateMulti(q, u, CaseSetSurvey.class).getModifiedCount();
		total += mongoTemplate.updateMulti(q, u, CasesAggregatedData.class).getModifiedCount();
		total += mongoTemplate.updateMulti(q, u, SurveyAggregatedData.class).getModifiedCount();
		logger.info("removeProjectIdFromResponses communityId={} projectId={} modifiedDocsApprox={}", communityId,
				projectId, total);
		return total;
	}

	private Set<Long> findMatchingServiceCaseIds(Project project, Long serviceId) {
		Set<Long> ids = new HashSet<>();
		Query query = baseItemQuery(project.getCommunityId(), "serviceId", serviceId, project);
		List<CaseSetForService> cases = mongoTemplate.find(query, CaseSetForService.class);
		for (CaseSetForService c : cases) {
			LocationDetails location = resolveLocation(c.getLocationDetails(), c.getUserRegLocationDetails());
			String province = normalize(location != null ? location.getProvince() : null);
			String district = normalize(location != null ? location.getDistrict() : null);
			if (!matchesGeography(project, province, district)) {
				continue;
			}
			ids.add(c.getId());
		}
		return ids;
	}

	private Set<Long> findMatchingSurveyCaseIds(Project project, Long surveyId) {
		Set<Long> ids = new HashSet<>();
		Query query = baseItemQuery(project.getCommunityId(), "surveyId", surveyId, project);
		List<CaseSetSurvey> cases = mongoTemplate.find(query, CaseSetSurvey.class);
		for (CaseSetSurvey c : cases) {
			LocationDetails location = c.getLocationDetails();
			String province = normalize(location != null ? location.getProvince() : null);
			String district = normalize(location != null ? location.getDistrict() : null);
			if (!matchesGeography(project, province, district)) {
				continue;
			}
			ids.add(c.getId());
		}
		return ids;
	}

	private Query baseItemQuery(String communityId, String itemField, Long itemId, Project project) {
		Query query = new Query();
		query.addCriteria(Criteria.where("communityId").is(communityId).and(itemField).is(itemId));
		if (project.getStartDate() != null && project.getEndDate() != null) {
			query.addCriteria(Criteria.where("createdDate").gte(project.getStartDate()).lte(project.getEndDate()));
		}
		query.fields().include("_id").include("locationDetails").include("userRegLocationDetails")
				.include("createdDate");
		return query;
	}

	private long addProjectIdToIds(Class<?> entityClass, Set<Long> ids, Long projectId) {
		if (ids == null || ids.isEmpty()) {
			return 0L;
		}
		Query q = new Query(Criteria.where("_id").in(ids));
		return mongoTemplate.updateMulti(q, new Update().addToSet("projectIds", projectId), entityClass)
				.getModifiedCount();
	}

	private LocationDetails resolveLocation(LocationDetails primary, LocationDetails fallback) {
		if (primary != null && (hasText(primary.getProvince()) || hasText(primary.getDistrict()))) {
			return primary;
		}
		return fallback;
	}

	private boolean isWithinDateWindow(Project project, Date createdDate) {
		if (project.getStartDate() != null && createdDate.before(project.getStartDate())) {
			return false;
		}
		if (project.getEndDate() != null && createdDate.after(project.getEndDate())) {
			return false;
		}
		return true;
	}

	private boolean isAssigned(Project project, Long itemId, String itemType) {
		if (project.getAssignedItems() == null) {
			return false;
		}
		for (AssignedItem item : project.getAssignedItems()) {
			if (item != null && itemId.equals(item.getItemId()) && itemType.equalsIgnoreCase(item.getItemType())) {
				return true;
			}
		}
		return false;
	}

	private boolean matchesGeography(Project project, String province, String district) {
		if (project.getGeographies() == null || project.getGeographies().isEmpty()) {
			return false;
		}
		if (!hasText(province) && !hasText(district)) {
			return false;
		}
		for (ProjectGeography geo : project.getGeographies()) {
			if (geo == null) {
				continue;
			}
			boolean stateMatch = matchNames(province, geo.getStateMatchNames(), geo.getStateName());
			if (!stateMatch) {
				continue;
			}
			if ("ALL".equalsIgnoreCase(geo.getLgaMode())) {
				return true;
			}
			if (geo.getLgas() == null || geo.getLgas().isEmpty()) {
				continue;
			}
			for (ProjectLga lga : geo.getLgas()) {
				if (lga != null && matchNames(district, lga.getLgaMatchNames(), lga.getLgaName())) {
					return true;
				}
			}
		}
		return false;
	}

	private boolean matchNames(String value, List<String> matchNames, String canonical) {
		if (!hasText(value)) {
			return false;
		}
		if (matchNames != null) {
			for (String name : matchNames) {
				if (value.equals(normalize(name))) {
					return true;
				}
			}
		}
		return value.equals(normalize(canonical));
	}

	private String normalize(String value) {
		return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
	}

	private boolean hasText(String value) {
		return value != null && !value.trim().isEmpty();
	}
}
