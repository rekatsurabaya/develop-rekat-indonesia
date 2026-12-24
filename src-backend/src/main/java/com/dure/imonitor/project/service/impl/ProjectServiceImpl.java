package com.dure.imonitor.project.service.impl;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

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
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.MasterSurvey;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.repos.MasterSurveyRepository;
import com.dure.imonitor.master.model.MasterDistrictCommunitywise;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.master.repos.MasterDistrictCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterDistrictRepo;
import com.dure.imonitor.master.repos.MasterProvinceCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterProvinceRepository;
import com.dure.imonitor.project.model.Project;
import com.dure.imonitor.project.pojo.AssignedItem;
import com.dure.imonitor.project.pojo.ProjectGeography;
import com.dure.imonitor.project.pojo.ProjectLga;
import com.dure.imonitor.project.repos.ProjectRepository;
import com.dure.imonitor.project.request.AddProjectRequest;
import com.dure.imonitor.project.request.ArchiveProjectRequest;
import com.dure.imonitor.project.request.BackfillProjectIdsRequest;
import com.dure.imonitor.project.request.DeleteProjectRequest;
import com.dure.imonitor.project.request.GetAssignableItemsRequest;
import com.dure.imonitor.project.request.GetNextProjectCodeRequest;
import com.dure.imonitor.project.request.GetProjectByIdRequest;
import com.dure.imonitor.project.request.GetProjectScopeSummaryRequest;
import com.dure.imonitor.project.request.GetProjectsRequest;
import com.dure.imonitor.project.request.MigrateProjectsRequest;
import com.dure.imonitor.project.request.UpdateProjectRequest;
import com.dure.imonitor.project.response.AssignableItemsResponse;
import com.dure.imonitor.project.response.BackfillProjectIdsResponse;
import com.dure.imonitor.project.response.MigrateProjectsResponse;
import com.dure.imonitor.project.response.ProjectDetailResponse;
import com.dure.imonitor.project.response.ProjectScopeSummaryResponse;
import com.dure.imonitor.project.response.ProjectSummaryResponse;
import com.dure.imonitor.project.response.ProjectWarning;
import com.dure.imonitor.project.response.UpdateProjectResponse;
import com.dure.imonitor.project.service.ProjectService;
import com.dure.imonitor.project.service.ProjectTaggingService;
import com.dure.imonitor.user.dto.UserDTO;

import net.sf.json.JSONArray;

@Service
public class ProjectServiceImpl implements ProjectService {

	private static final Logger logger = LogManager.getLogger(ProjectServiceImpl.class);

	private static final Pattern PROJECT_CODE_PATTERN = Pattern.compile("^[A-Za-z0-9-]{3,20}$");
	private static final String LGA_ALL = "ALL";
	private static final String LGA_SELECTED = "SELECTED";
	private static final String ITEM_SERVICE = "SERVICE";
	private static final String ITEM_SURVEY = "SURVEY";

	@Autowired
	private ProjectRepository projectRepository;
	@Autowired
	private MasterServiceRepository masterServiceRepository;
	@Autowired
	private MasterSurveyRepository masterSurveyRepository;
	@Autowired
	private MasterProvinceCommunitywiseRepository masterProvinceCommunitywiseRepository;
	@Autowired
	private MasterDistrictCommunitywiseRepository masterDistrictCommunitywiseRepository;
	@Autowired
	private MasterProvinceRepository masterProvinceRepository;
	@Autowired
	private MasterDistrictRepo masterDistrictRepo;
	@Autowired
	private CommunityRepository communityRepository;
	@Autowired
	private MongoTemplate mongoTemplate;
	@Autowired
	private ProjectTaggingService projectTaggingService;

	@Override
	public ProjectDetailResponse addProject(AddProjectRequest request, UserDTO userDTO) {
		try {
			validateCommunityId(request.getCommunityId());
			validateProjectCode(request.getProjectCode());
			validateName(request.getName());
			validateDates(request.getStartDate(), request.getEndDate());
			validateGeographies(request.getGeographies());
			validateAssignedItems(request.getCommunityId(), request.getAssignedItems());

			String nameLower = normalizeName(request.getName());
			if (projectRepository.existsByCommunityIdAndProjectCodeIgnoreCase(request.getCommunityId(),
					request.getProjectCode().trim())) {
				throw new BadRequestException("Project code already exists for this community");
			}
			if (projectRepository.existsByCommunityIdAndNameLower(request.getCommunityId(), nameLower)) {
				throw new BadRequestException("Project name already exists for this community");
			}

			Project project = new Project();
			project.setId(SequenceGenerator.generateSequence(Project.SEQUENCE_NAME));
			project.setCommunityId(request.getCommunityId().trim());
			project.setProjectCode(request.getProjectCode().trim());
			project.setName(request.getName().trim());
			project.setNameLower(nameLower);
			project.setStartDate(request.getStartDate());
			project.setEndDate(endOfDayIfNeeded(request.getEndDate()));
			project.setFundingOrganisation(trimToNull(request.getFundingOrganisation()));
			project.setFundingAmount(request.getFundingAmount());
			project.setIsArchived(Boolean.FALSE);
			project.setIsLegacy(Boolean.FALSE);
			project.setEligibleForLiveTagging(Boolean.TRUE);
			project.setGeographies(enrichGeographies(request.getCommunityId(), request.getGeographies()));
			project.setAssignedItems(normalizeAssignedItems(request.getAssignedItems()));
			project.setCreatedDate(new Date());
			project.setLastModifiedDate(new Date());
			project.setCreatedBy(resolveUser(userDTO));
			project.setLastModifiedBy(resolveUser(userDTO));

			projectRepository.save(project);
			// Stamp projectIds onto matching historical cases/surveys (dynamic project id)
			try {
				projectTaggingService.backfillProjectIds(project);
			} catch (Exception backfillEx) {
				logger.error("addProject backfill failed for projectId={}", project.getId(), backfillEx);
			}
			return toDetail(project);
		} catch (BadRequestException | NotFoundException e) {
			throw e;
		} catch (Exception e) {
			logger.error("addProject failed", e);
			throw new InternalServerException("Failed to create project");
		}
	}

	@Override
	public List<ProjectSummaryResponse> getProjects(GetProjectsRequest request, UserDTO userDTO) {
		validateCommunityId(request.getCommunityId());
		List<Project> projects = projectRepository.findByCommunityId(request.getCommunityId());
		List<ProjectSummaryResponse> filtered = projects.stream()
				.filter(p -> filterProject(p, request))
				.map(this::toSummary)
				.sorted(statusThenNameComparator())
				.collect(Collectors.toList());

		int from = request.getLimitFrom() != null ? Math.max(0, request.getLimitFrom()) : 0;
		int to = request.getLimitTo() != null ? request.getLimitTo() : filtered.size();
		if (to < from) {
			to = from;
		}
		if (from >= filtered.size()) {
			return new ArrayList<>();
		}
		return filtered.subList(from, Math.min(to, filtered.size()));
	}

	@Override
	public Integer getProjectsCount(GetProjectsRequest request) {
		validateCommunityId(request.getCommunityId());
		return (int) projectRepository.findByCommunityId(request.getCommunityId()).stream()
				.filter(p -> filterProject(p, request)).count();
	}

	@Override
	public ProjectDetailResponse getProjectById(GetProjectByIdRequest request, UserDTO userDTO) {
		return toDetail(requireProject(request.getCommunityId(), request.getProjectId()));
	}

	@Override
	public UpdateProjectResponse updateProject(UpdateProjectRequest request, UserDTO userDTO) {
		try {
			Project project = requireProject(request.getCommunityId(), request.getProjectId());
			validateName(request.getName());
			validateDates(request.getStartDate(), request.getEndDate());
			validateGeographies(request.getGeographies());
			validateAssignedItems(request.getCommunityId(), request.getAssignedItems());

			String nameLower = normalizeName(request.getName());
			if (projectRepository.existsByCommunityIdAndNameLowerAndIdNot(request.getCommunityId(), nameLower,
					project.getId())) {
				throw new BadRequestException("Project name already exists for this community");
			}

			List<ProjectWarning> warnings = buildUpdateWarnings(project, request);

			project.setName(request.getName().trim());
			project.setNameLower(nameLower);
			project.setStartDate(request.getStartDate());
			project.setEndDate(endOfDayIfNeeded(request.getEndDate()));
			// Optional fields: only overwrite when present so older clients omit safely
			if (request.getFundingOrganisation() != null) {
				project.setFundingOrganisation(trimToNull(request.getFundingOrganisation()));
			}
			if (request.getFundingAmount() != null) {
				project.setFundingAmount(request.getFundingAmount());
			}
			project.setGeographies(enrichGeographies(request.getCommunityId(), request.getGeographies()));
			project.setAssignedItems(normalizeAssignedItems(request.getAssignedItems()));
			project.setLastModifiedDate(new Date());
			project.setLastModifiedBy(resolveUser(userDTO));
			projectRepository.save(project);

			UpdateProjectResponse response = new UpdateProjectResponse();
			response.setProject(toDetail(project));
			response.setWarnings(warnings);
			return response;
		} catch (BadRequestException | NotFoundException e) {
			throw e;
		} catch (Exception e) {
			logger.error("updateProject failed", e);
			throw new InternalServerException("Failed to update project");
		}
	}

	@Override
	public ProjectDetailResponse archiveProject(ArchiveProjectRequest request, UserDTO userDTO) {
		Project project = requireProject(request.getCommunityId(), request.getProjectId());
		project.setIsArchived(Boolean.TRUE.equals(request.getIsArchived()));
		project.setLastModifiedDate(new Date());
		project.setLastModifiedBy(resolveUser(userDTO));
		projectRepository.save(project);
		return toDetail(project);
	}

	@Override
	public String deleteProject(DeleteProjectRequest request, UserDTO userDTO) {
		Project project = requireProject(request.getCommunityId(), request.getProjectId());
		if (Boolean.TRUE.equals(project.getIsLegacy())) {
			throw new BadRequestException("Legacy project cannot be deleted");
		}
		// Pull this projectId from all response/aggregated docs, then delete Project
		projectTaggingService.removeProjectIdFromResponses(request.getCommunityId(), project.getId());
		projectRepository.delete(project);
		return "Project deleted successfully";
	}

	@Override
	public BackfillProjectIdsResponse backfillProjectIds(BackfillProjectIdsRequest request, UserDTO userDTO) {
		Project project = requireProject(request.getCommunityId(), request.getProjectId());
		return projectTaggingService.backfillProjectIds(project);
	}

	@Override
	public Map<String, String> getNextProjectCode(GetNextProjectCodeRequest request, UserDTO userDTO) {
		validateCommunityId(request.getCommunityId());
		int year = request.getYear() != null ? request.getYear() : LocalDate.now(ZoneOffset.UTC).getYear();
		String prefix = "PRJ-" + year + "-";
		int maxSeq = 0;
		for (Project p : projectRepository.findByCommunityId(request.getCommunityId())) {
			if (p.getProjectCode() != null && p.getProjectCode().toUpperCase(Locale.ROOT).startsWith(prefix)) {
				String suffix = p.getProjectCode().substring(prefix.length());
				try {
					maxSeq = Math.max(maxSeq, Integer.parseInt(suffix));
				} catch (NumberFormatException ignored) {
					// skip non-numeric suffixes
				}
			}
		}
		Map<String, String> result = new HashMap<>();
		result.put("projectCode", String.format("%s%03d", prefix, maxSeq + 1));
		return result;
	}

	@Override
	public ProjectScopeSummaryResponse getProjectScopeSummary(GetProjectScopeSummaryRequest request, UserDTO userDTO) {
		validateCommunityId(request.getCommunityId());
		List<Project> projects = projectRepository.findByCommunityId(request.getCommunityId());
		if (request.getProjectIds() != null && !request.getProjectIds().isEmpty()) {
			Set<Long> ids = new HashSet<>(request.getProjectIds());
			projects = projects.stream().filter(p -> ids.contains(p.getId())).collect(Collectors.toList());
		} else {
			projects = projects.stream().filter(p -> !Boolean.TRUE.equals(p.getIsArchived()))
					.collect(Collectors.toList());
		}

		Set<String> states = new LinkedHashSet<>();
		Set<Long> serviceIds = new HashSet<>();
		Set<Long> surveyIds = new HashSet<>();
		List<Long> projectIds = new ArrayList<>();
		for (Project p : projects) {
			projectIds.add(p.getId());
			if (p.getGeographies() != null) {
				for (ProjectGeography g : p.getGeographies()) {
					if (g.getStateName() != null) {
						states.add(g.getStateName());
					}
				}
			}
			if (p.getAssignedItems() != null) {
				for (AssignedItem item : p.getAssignedItems()) {
					if (ITEM_SERVICE.equalsIgnoreCase(item.getItemType())) {
						serviceIds.add(item.getItemId());
					} else if (ITEM_SURVEY.equalsIgnoreCase(item.getItemType())) {
						surveyIds.add(item.getItemId());
					}
				}
			}
		}

		ProjectScopeSummaryResponse response = new ProjectScopeSummaryResponse();
		response.setProjectIds(projectIds);
		response.setStateNames(new ArrayList<>(states));
		response.setServiceCount(serviceIds.size());
		response.setSurveyCount(surveyIds.size());
		if (projectIds.size() > 1) {
			response.setOverlapNote(
					"Totals can count a response once per project; the headline total counts each response once.");
		}
		return response;
	}

	@Override
	public AssignableItemsResponse getAssignableItems(GetAssignableItemsRequest request, UserDTO userDTO) {
		validateCommunityId(request.getCommunityId());
		String type = request.getItemType() == null ? "ALL" : request.getItemType().toUpperCase(Locale.ROOT);
		Long languageId = request.getLanguageId() != null ? request.getLanguageId() : 1L;
		String q = request.getQ() != null ? request.getQ().trim().toLowerCase(Locale.ROOT) : null;

		List<Project> allProjects = projectRepository.findByCommunityId(request.getCommunityId());
		AssignableItemsResponse response = new AssignableItemsResponse();

		if ("SERVICE".equals(type) || "ALL".equals(type)) {
			List<MasterService> services = masterServiceRepository
					.findByCommunityIdAndLanguageIdAndIsActiveTrue(request.getCommunityId(), languageId);
			Set<Long> seen = new HashSet<>();
			for (MasterService service : services) {
				if (service.getServiceId() == null || !seen.add(service.getServiceId())) {
					continue;
				}
				if (q != null && (service.getName() == null
						|| !service.getName().toLowerCase(Locale.ROOT).contains(q))) {
					continue;
				}
				AssignableItemsResponse.AssignableServiceItem item = new AssignableItemsResponse.AssignableServiceItem();
				item.setServiceId(service.getServiceId());
				item.setName(service.getName());
				item.setStatus(service.getStatus());
				item.setAlsoInProjects(findAlsoIn(allProjects, service.getServiceId(), ITEM_SERVICE));
				response.getServices().add(item);
			}
		}

		if ("SURVEY".equals(type) || "ALL".equals(type)) {
			List<MasterSurvey> surveys = masterSurveyRepository
					.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(request.getCommunityId(),
							languageId);
			Set<Long> seen = new HashSet<>();
			for (MasterSurvey survey : surveys) {
				if (survey.getSurveyId() == null || !seen.add(survey.getSurveyId())) {
					continue;
				}
				if (q != null && (survey.getName() == null
						|| !survey.getName().toLowerCase(Locale.ROOT).contains(q))) {
					continue;
				}
				AssignableItemsResponse.AssignableSurveyItem item = new AssignableItemsResponse.AssignableSurveyItem();
				item.setSurveyId(survey.getSurveyId());
				item.setName(survey.getName());
				item.setStatus(survey.getStatus());
				item.setAlsoInProjects(findAlsoIn(allProjects, survey.getSurveyId(), ITEM_SURVEY));
				response.getSurveys().add(item);
			}
		}
		return response;
	}

	@Override
	public MigrateProjectsResponse migrateProjects(MigrateProjectsRequest request, UserDTO userDTO) {
		MigrateProjectsResponse response = new MigrateProjectsResponse();
		List<String> communityIds = request.getCommunityIds();
		if (communityIds == null || communityIds.isEmpty()) {
			communityIds = communityRepository.findAllByIsactiveIsTrue().stream().map(Community::getId)
					.filter(Objects::nonNull).collect(Collectors.toList());
		}

		for (String communityId : communityIds) {
			MigrateProjectsResponse.CommunityMigrationResult result = new MigrateProjectsResponse.CommunityMigrationResult();
			result.setCommunityId(communityId);
			try {
				migrateOneCommunity(communityId, userDTO, result);
				result.setStatus("SUCCESS");
			} catch (Exception e) {
				logger.error("Migration failed for community {}", communityId, e);
				result.setStatus("FAILED");
				result.setMessage(e.getMessage());
			}
			response.getResults().add(result);
		}
		return response;
	}

	private void migrateOneCommunity(String communityId, UserDTO userDTO,
			MigrateProjectsResponse.CommunityMigrationResult result) {
		Optional<Project> existingLegacy = projectRepository.findByCommunityIdAndIsLegacyTrue(communityId);
		Project legacy;
		if (existingLegacy.isPresent()) {
			legacy = existingLegacy.get();
		} else {
			legacy = new Project();
			legacy.setId(SequenceGenerator.generateSequence(Project.SEQUENCE_NAME));
			legacy.setCommunityId(communityId);
			legacy.setProjectCode("PRJ-LEGACY-001");
			legacy.setName("Legacy (unassigned)");
			legacy.setNameLower(normalizeName(legacy.getName()));
			legacy.setStartDate(resolveEarliestResponseDate(communityId));
			Calendar cal = Calendar.getInstance();
			cal.set(2099, Calendar.DECEMBER, 31, 23, 59, 59);
			legacy.setEndDate(cal.getTime());
			legacy.setIsArchived(Boolean.FALSE);
			legacy.setIsLegacy(Boolean.TRUE);
			legacy.setEligibleForLiveTagging(Boolean.FALSE);
			legacy.setGeographies(buildAllStatesGeography(communityId));
			legacy.setCreatedDate(new Date());
			legacy.setCreatedBy(resolveUser(userDTO));
		}

		List<AssignedItem> items = new ArrayList<>();
		Set<Long> serviceIds = new HashSet<>();
		for (MasterService s : masterServiceRepository.findByCommunityIdAndIsActiveTrue(communityId)) {
			if (s.getServiceId() != null && serviceIds.add(s.getServiceId())) {
				items.add(new AssignedItem(s.getServiceId(), ITEM_SERVICE));
			}
		}
		Set<Long> surveyIds = new HashSet<>();
		for (MasterSurvey s : masterSurveyRepository.findByCommunityIdAndIsActiveTrue(communityId)) {
			if (s.getSurveyId() != null && surveyIds.add(s.getSurveyId())) {
				items.add(new AssignedItem(s.getSurveyId(), ITEM_SURVEY));
			}
		}
		legacy.setAssignedItems(items);
		legacy.setLastModifiedDate(new Date());
		legacy.setLastModifiedBy(resolveUser(userDTO));
		if (legacy.getGeographies() == null || legacy.getGeographies().isEmpty()) {
			legacy.setGeographies(buildAllStatesGeography(communityId));
		}
		projectRepository.save(legacy);

		result.setLegacyProjectId(legacy.getId());
		result.setServicesAssigned(serviceIds.size());
		result.setSurveysAssigned(surveyIds.size());

		long serviceBackfill = backfillProjectIds("caseset_service", CaseSetForService.class, communityId,
				legacy.getId());
		long surveyBackfill = backfillProjectIds("caseset_survey", CaseSetSurvey.class, communityId, legacy.getId());
		long casesAgg = backfillProjectIds("casesAggregatedData", CasesAggregatedData.class, communityId,
				legacy.getId());
		long surveyAgg = backfillProjectIds("surveyAggregatedData", SurveyAggregatedData.class, communityId,
				legacy.getId());

		result.setServiceResponsesBackfilled(serviceBackfill);
		result.setSurveyResponsesBackfilled(surveyBackfill);
		result.setCasesAggregatedBackfilled(casesAgg);
		result.setSurveyAggregatedBackfilled(surveyAgg);
		result.setMessage("Legacy project upserted and historical projectIds backfilled where missing");
	}

	private long backfillProjectIds(String collectionHint, Class<?> entityClass, String communityId, Long legacyId) {
		Query query = new Query(Criteria.where("communityId").is(communityId)
				.andOperator(new Criteria().orOperator(
						Criteria.where("projectIds").exists(false),
						Criteria.where("projectIds").is(null),
						Criteria.where("projectIds").size(0))));
		Update update = new Update().addToSet("projectIds", legacyId);
		return mongoTemplate.updateMulti(query, update, entityClass).getModifiedCount();
	}

	private Date resolveEarliestResponseDate(String communityId) {
		Query q = new Query(Criteria.where("communityId").is(communityId));
		q.fields().include("createdDate");
		q.with(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC, "createdDate"))
				.limit(1);
		CaseSetForService firstService = mongoTemplate.findOne(q, CaseSetForService.class);
		CaseSetSurvey firstSurvey = mongoTemplate.findOne(q, CaseSetSurvey.class);
		Date earliest = null;
		if (firstService != null && firstService.getCreatedDate() != null) {
			earliest = firstService.getCreatedDate();
		}
		if (firstSurvey != null && firstSurvey.getCreatedDate() != null) {
			if (earliest == null || firstSurvey.getCreatedDate().before(earliest)) {
				earliest = firstSurvey.getCreatedDate();
			}
		}
		return earliest != null ? earliest : new Date();
	}

	private List<ProjectGeography> buildAllStatesGeography(String communityId) {
		List<ProjectGeography> geos = new ArrayList<>();
		List<MasterProvinceCommunitywise> provinces = masterProvinceCommunitywiseRepository
				.findByCommunityIdAndLevelIdAndIsActive(communityId, 1, true,
						org.springframework.data.domain.Sort.by("provincename"));
		if (provinces == null || provinces.isEmpty()) {
			provinces = masterProvinceCommunitywiseRepository.findByCommunityIdAndLevelIdAndIsActive(communityId, 0,
					true, org.springframework.data.domain.Sort.by("provincename"));
		}
		if (provinces != null) {
			for (MasterProvinceCommunitywise p : provinces) {
				ProjectGeography g = new ProjectGeography();
				g.setStateId(p.getId());
				g.setStateName(p.getProvincename());
				g.setStateMatchNames(buildMatchNames(p.getProvincename(), p.getProvincealiasname()));
				g.setLgaMode(LGA_ALL);
				g.setLgas(new ArrayList<>());
				geos.add(g);
			}
		}
		if (geos.isEmpty()) {
			ProjectGeography fallback = new ProjectGeography();
			fallback.setStateName("ALL");
			fallback.setStateMatchNames(List.of("all"));
			fallback.setLgaMode(LGA_ALL);
			fallback.setLgas(new ArrayList<>());
			geos.add(fallback);
		}
		return geos;
	}

	private List<AssignableItemsResponse.AlsoInProject> findAlsoIn(List<Project> projects, Long itemId,
			String itemType) {
		List<AssignableItemsResponse.AlsoInProject> list = new ArrayList<>();
		for (Project p : projects) {
			if (Boolean.TRUE.equals(p.getIsArchived())) {
				continue;
			}
			if (p.getAssignedItems() == null) {
				continue;
			}
			for (AssignedItem item : p.getAssignedItems()) {
				if (itemId.equals(item.getItemId()) && itemType.equalsIgnoreCase(item.getItemType())) {
					AssignableItemsResponse.AlsoInProject also = new AssignableItemsResponse.AlsoInProject();
					also.setId(p.getId());
					also.setProjectCode(p.getProjectCode());
					also.setName(p.getName());
					list.add(also);
					break;
				}
			}
		}
		return list;
	}

	private List<ProjectWarning> buildUpdateWarnings(Project existing, UpdateProjectRequest request) {
		List<ProjectWarning> warnings = new ArrayList<>();
		long outsideWindow = countResponsesOutsideWindow(existing.getCommunityId(), existing.getId(),
				request.getStartDate(), endOfDayIfNeeded(request.getEndDate()));
		if (outsideWindow > 0) {
			warnings.add(new ProjectWarning("RESPONSES_OUTSIDE_WINDOW",
					outsideWindow + " existing tagged responses fall outside the new date window.", outsideWindow));
		}
		return warnings;
	}

	private long countResponsesOutsideWindow(String communityId, Long projectId, Date start, Date end) {
		Criteria base = Criteria.where("communityId").is(communityId).and("projectIds").is(projectId);
		Criteria outside = new Criteria().orOperator(Criteria.where("createdDate").lt(start),
				Criteria.where("createdDate").gt(end));
		Query query = new Query(new Criteria().andOperator(base, outside));
		return mongoTemplate.count(query, CaseSetForService.class)
				+ mongoTemplate.count(query, CaseSetSurvey.class);
	}

	private long countTaggedResponses(String communityId, Long projectId) {
		Query query = new Query(Criteria.where("communityId").is(communityId).and("projectIds").is(projectId));
		return mongoTemplate.count(query, CaseSetForService.class)
				+ mongoTemplate.count(query, CaseSetSurvey.class);
	}

	private boolean filterProject(Project p, GetProjectsRequest request) {
		if (!Boolean.TRUE.equals(request.getIncludeArchived()) && Boolean.TRUE.equals(p.getIsArchived())) {
			return false;
		}
		if (!Boolean.TRUE.equals(request.getIncludeLegacy()) && Boolean.TRUE.equals(p.getIsLegacy())) {
			return false;
		}
		if (request.getQ() != null && !request.getQ().isBlank()) {
			String q = request.getQ().trim().toLowerCase(Locale.ROOT);
			boolean match = (p.getName() != null && p.getName().toLowerCase(Locale.ROOT).contains(q))
					|| (p.getProjectCode() != null && p.getProjectCode().toLowerCase(Locale.ROOT).contains(q));
			if (!match) {
				return false;
			}
		}
		if (request.getStatus() != null && !request.getStatus().isBlank()) {
			if (!request.getStatus().equalsIgnoreCase(deriveStatus(p))) {
				return false;
			}
		}
		if (request.getStateId() != null) {
			boolean hasState = p.getGeographies() != null && p.getGeographies().stream()
					.anyMatch(g -> request.getStateId().equals(g.getStateId()));
			if (!hasState) {
				return false;
			}
		}
		return true;
	}

	private Comparator<ProjectSummaryResponse> statusThenNameComparator() {
		Map<String, Integer> order = Map.of("ACTIVE", 0, "UPCOMING", 1, "COMPLETED", 2);
		return Comparator
				.comparing((ProjectSummaryResponse s) -> order.getOrDefault(s.getStatus(), 9))
				.thenComparing(s -> s.getName() == null ? "" : s.getName(), String.CASE_INSENSITIVE_ORDER);
	}

	private Project requireProject(String communityId, Long projectId) {
		validateCommunityId(communityId);
		if (projectId == null) {
			throw new BadRequestException("Project ID is required");
		}
		return projectRepository.findByCommunityIdAndId(communityId, projectId)
				.orElseThrow(() -> new NotFoundException("Project not found"));
	}

	private void validateCommunityId(String communityId) {
		if (communityId == null || communityId.isBlank()) {
			throw new BadRequestException("Community ID is required");
		}
	}

	private void validateProjectCode(String code) {
		if (code == null || !PROJECT_CODE_PATTERN.matcher(code.trim()).matches()) {
			throw new BadRequestException(
					"Project code must be 3-20 characters and contain only letters, digits and hyphens");
		}
	}

	private void validateName(String name) {
		if (name == null || name.trim().length() < 3 || name.trim().length() > 120) {
			throw new BadRequestException("Project name must be between 3 and 120 characters");
		}
	}

	private void validateDates(Date start, Date end) {
		if (start == null || end == null) {
			throw new BadRequestException("Start date and end date are required");
		}
		if (end.before(start)) {
			throw new BadRequestException("End date must be on or after start date");
		}
	}

	private void validateGeographies(List<ProjectGeography> geographies) {
		if (geographies == null || geographies.isEmpty()) {
			throw new BadRequestException("At least one state is required");
		}
		for (ProjectGeography g : geographies) {
			applyTreeKeys(g);
			if ((g.getStateName() == null || g.getStateName().isBlank()) && g.getStateId() == null
					&& (g.getStateIsoCode() == null || g.getStateIsoCode().isBlank())) {
				throw new BadRequestException(
						"State requires stateName (or stateKey from location tree), or stateId / stateIsoCode");
			}
			String mode = g.getLgaMode() == null ? LGA_ALL : g.getLgaMode().toUpperCase(Locale.ROOT);
			if (!LGA_ALL.equals(mode) && !LGA_SELECTED.equals(mode)) {
				throw new BadRequestException("lgaMode must be ALL or SELECTED");
			}
			if (LGA_SELECTED.equals(mode) && (g.getLgas() == null || g.getLgas().isEmpty())) {
				throw new BadRequestException("At least one LGA is required for selected mode");
			}
			if (LGA_SELECTED.equals(mode) && g.getLgas() != null) {
				for (ProjectLga lga : g.getLgas()) {
					applyTreeKeys(lga);
					if ((lga.getLgaName() == null || lga.getLgaName().isBlank()) && lga.getLgaId() == null
							&& (lga.getLgaIsoCode() == null || lga.getLgaIsoCode().isBlank())) {
						throw new BadRequestException(
								"Each LGA requires lgaName (or lgaKey from location tree), or lgaId / lgaIsoCode");
					}
				}
			}
		}
	}

	/** Parses Name@#ISO@#Alias from location-tree keys into name + ISO fields. */
	private void applyTreeKeys(ProjectGeography g) {
		String[] parts = parseTreeKey(g.getStateKey());
		if (parts != null) {
			if (g.getStateName() == null || g.getStateName().isBlank()) {
				g.setStateName(parts[0]);
			}
			if ((g.getStateIsoCode() == null || g.getStateIsoCode().isBlank()) && parts.length > 1) {
				g.setStateIsoCode(parts[1]);
			}
		}
	}

	private void applyTreeKeys(ProjectLga lga) {
		String[] parts = parseTreeKey(lga.getLgaKey());
		if (parts != null) {
			if (lga.getLgaName() == null || lga.getLgaName().isBlank()) {
				lga.setLgaName(parts[0]);
			}
			if ((lga.getLgaIsoCode() == null || lga.getLgaIsoCode().isBlank()) && parts.length > 1) {
				lga.setLgaIsoCode(parts[1]);
			}
		}
	}

	private String[] parseTreeKey(String key) {
		if (key == null || key.isBlank()) {
			return null;
		}
		String[] parts = key.split("@#", -1);
		if (parts.length < 2 || parts[0] == null || parts[0].isBlank()) {
			return null;
		}
		return parts;
	}

	private void validateAssignedItems(String communityId, List<AssignedItem> items) {
		if (items == null || items.isEmpty()) {
			throw new BadRequestException("At least one service or survey is required");
		}
		for (AssignedItem item : items) {
			if (item.getItemId() == null || item.getItemType() == null) {
				throw new BadRequestException("assignedItems require itemId and itemType");
			}
			if (ITEM_SERVICE.equalsIgnoreCase(item.getItemType())) {
				if (!masterServiceRepository.existsByCommunityIdAndServiceId(communityId, item.getItemId())) {
					throw new BadRequestException("Service not found in this community: " + item.getItemId());
				}
			} else if (ITEM_SURVEY.equalsIgnoreCase(item.getItemType())) {
				if (!masterSurveyRepository.existsByCommunityIdAndSurveyId(communityId, item.getItemId())) {
					throw new BadRequestException("Survey not found in this community: " + item.getItemId());
				}
			} else {
				throw new BadRequestException("itemType must be SERVICE or SURVEY");
			}
		}
	}

	private List<AssignedItem> normalizeAssignedItems(List<AssignedItem> items) {
		Map<String, AssignedItem> unique = new HashMap<>();
		for (AssignedItem item : items) {
			String key = item.getItemType().toUpperCase(Locale.ROOT) + ":" + item.getItemId();
			unique.put(key, new AssignedItem(item.getItemId(), item.getItemType().toUpperCase(Locale.ROOT)));
		}
		return new ArrayList<>(unique.values());
	}

	private List<ProjectGeography> enrichGeographies(String communityId, List<ProjectGeography> input) {
		List<ProjectGeography> result = new ArrayList<>();
		for (ProjectGeography g : input) {
			applyTreeKeys(g);
			ProjectGeography enriched = new ProjectGeography();
			enriched.setStateId(g.getStateId());
			enriched.setStateIsoCode(blankToNull(g.getStateIsoCode()));
			enriched.setStateKey(g.getStateKey());
			enriched.setStateName(g.getStateName() != null ? g.getStateName().trim() : null);
			String mode = g.getLgaMode() == null ? LGA_ALL : g.getLgaMode().toUpperCase(Locale.ROOT);
			enriched.setLgaMode(mode);

			MasterProvinceCommunitywise resolvedState = resolveState(communityId, g);
			List<String> stateMatches = new ArrayList<>();
			if (resolvedState != null) {
				enriched.setStateId(resolvedState.getId());
				if (enriched.getStateName() == null || enriched.getStateName().isBlank()) {
					enriched.setStateName(resolvedState.getProvincename());
				}
				if (enriched.getStateIsoCode() == null) {
					enriched.setStateIsoCode(resolvedState.getProvinceisocode());
				}
				stateMatches.addAll(buildMatchNames(resolvedState.getProvincename(), resolvedState.getProvincealiasname()));
				if (resolvedState.getProvinceisocode() != null) {
					stateMatches.add(normalize(resolvedState.getProvinceisocode()));
				}
			} else if (g.getStateId() != null) {
				masterProvinceRepository.findById(g.getStateId()).ifPresent(mp -> {
					stateMatches.addAll(buildMatchNames(mp.getProvincename(), mp.getProvincealiasname()));
					if (enriched.getStateName() == null || enriched.getStateName().isBlank()) {
						enriched.setStateName(mp.getProvincename());
					}
					if (enriched.getStateIsoCode() == null) {
						enriched.setStateIsoCode(mp.getProvinceisocode());
					}
					if (mp.getProvinceisocode() != null) {
						stateMatches.add(normalize(mp.getProvinceisocode()));
					}
				});
			}
			if (enriched.getStateName() != null) {
				stateMatches.add(normalize(enriched.getStateName()));
			}
			if (enriched.getStateIsoCode() != null) {
				stateMatches.add(normalize(enriched.getStateIsoCode()));
			}
			if (g.getStateMatchNames() != null) {
				g.getStateMatchNames().forEach(n -> stateMatches.add(normalize(n)));
			}
			if (enriched.getStateName() == null || enriched.getStateName().isBlank()) {
				throw new BadRequestException("Could not resolve state name from provided geography");
			}
			enriched.setStateMatchNames(dedupeStrings(stateMatches));

			List<ProjectLga> lgas = new ArrayList<>();
			if (LGA_SELECTED.equals(mode) && g.getLgas() != null) {
				for (ProjectLga lga : g.getLgas()) {
					applyTreeKeys(lga);
					ProjectLga el = new ProjectLga();
					el.setLgaId(lga.getLgaId());
					el.setLgaIsoCode(blankToNull(lga.getLgaIsoCode()));
					el.setLgaKey(lga.getLgaKey());
					el.setLgaName(lga.getLgaName() != null ? lga.getLgaName().trim() : null);
					List<String> lgaMatches = new ArrayList<>();
					MasterDistrictCommunitywise resolvedLga = resolveLga(communityId, lga, enriched.getStateId());
					if (resolvedLga != null) {
						el.setLgaId(resolvedLga.getId());
						if (el.getLgaName() == null || el.getLgaName().isBlank()) {
							el.setLgaName(resolvedLga.getDistrictname());
						}
						if (el.getLgaIsoCode() == null) {
							el.setLgaIsoCode(resolvedLga.getDistrictisocode());
						}
						lgaMatches.addAll(
								buildMatchNames(resolvedLga.getDistrictname(), resolvedLga.getDistrictaliasname()));
						if (resolvedLga.getDistrictisocode() != null) {
							lgaMatches.add(normalize(resolvedLga.getDistrictisocode()));
						}
					} else if (lga.getLgaId() != null) {
						masterDistrictRepo.findById(lga.getLgaId()).ifPresent(md -> {
							lgaMatches.addAll(buildMatchNames(md.getDistrictname(), md.getDistrictaliasname()));
							if (el.getLgaName() == null || el.getLgaName().isBlank()) {
								el.setLgaName(md.getDistrictname());
							}
							if (el.getLgaIsoCode() == null) {
								el.setLgaIsoCode(md.getDistrictisocode());
							}
							if (md.getDistrictisocode() != null) {
								lgaMatches.add(normalize(md.getDistrictisocode()));
							}
						});
					}
					if (el.getLgaName() != null) {
						lgaMatches.add(normalize(el.getLgaName()));
					}
					if (el.getLgaIsoCode() != null) {
						lgaMatches.add(normalize(el.getLgaIsoCode()));
					}
					if (lga.getLgaMatchNames() != null) {
						lga.getLgaMatchNames().forEach(n -> lgaMatches.add(normalize(n)));
					}
					if (el.getLgaName() == null || el.getLgaName().isBlank()) {
						throw new BadRequestException("Could not resolve LGA name from provided geography");
					}
					el.setLgaMatchNames(dedupeStrings(lgaMatches));
					lgas.add(el);
				}
			}
			enriched.setLgas(lgas);
			result.add(enriched);
		}
		return result;
	}

	private MasterProvinceCommunitywise resolveState(String communityId, ProjectGeography g) {
		if (g.getStateId() != null) {
			Optional<MasterProvinceCommunitywise> byId = masterProvinceCommunitywiseRepository.findById(g.getStateId());
			if (byId.isPresent() && communityId.equals(byId.get().getCommunityId())) {
				return byId.get();
			}
		}
		if (g.getStateIsoCode() != null && !g.getStateIsoCode().isBlank()) {
			MasterProvinceCommunitywise byIso = masterProvinceCommunitywiseRepository
					.findByProvinceisocodeAndCommunityId(g.getStateIsoCode().trim(), communityId);
			if (byIso != null) {
				return byIso;
			}
		}
		if (g.getStateName() != null && !g.getStateName().isBlank()) {
			MasterProvinceCommunitywise byName = masterProvinceCommunitywiseRepository
					.findByCommunityIdAndProvincenameAndIsActiveTrue(communityId, g.getStateName().trim());
			if (byName == null) {
				byName = masterProvinceCommunitywiseRepository.findByCommunityIdAndProvincename(communityId,
						g.getStateName().trim());
			}
			return byName;
		}
		return null;
	}

	private MasterDistrictCommunitywise resolveLga(String communityId, ProjectLga lga, Long stateId) {
		if (lga.getLgaId() != null) {
			Optional<MasterDistrictCommunitywise> byId = masterDistrictCommunitywiseRepository.findById(lga.getLgaId());
			if (byId.isPresent() && communityId.equals(byId.get().getCommunityId())) {
				return byId.get();
			}
		}
		if (lga.getLgaIsoCode() != null && !lga.getLgaIsoCode().isBlank()) {
			MasterDistrictCommunitywise byIso = masterDistrictCommunitywiseRepository
					.findByDistrictisocodeAndCommunityId(lga.getLgaIsoCode().trim(), communityId);
			if (byIso != null) {
				return byIso;
			}
		}
		if (lga.getLgaName() != null && !lga.getLgaName().isBlank()) {
			if (stateId != null) {
				MasterDistrictCommunitywise byNameAndState = masterDistrictCommunitywiseRepository
						.findByCommunityIdAndDistrictnameAndProvinceid(communityId, lga.getLgaName().trim(), stateId);
				if (byNameAndState != null) {
					return byNameAndState;
				}
			}
			return masterDistrictCommunitywiseRepository.findByCommunityIdAndDistrictname(communityId,
					lga.getLgaName().trim());
		}
		return null;
	}

	private String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}

	private List<String> buildMatchNames(String canonical, JSONArray aliases) {
		List<String> names = new ArrayList<>();
		if (canonical != null) {
			names.add(normalize(canonical));
		}
		if (aliases != null) {
			for (int i = 0; i < aliases.size(); i++) {
				Object val = aliases.get(i);
				if (val != null && !val.toString().isBlank()) {
					names.add(normalize(val.toString()));
				}
			}
		}
		return dedupeStrings(names);
	}

	private List<String> dedupeStrings(List<String> values) {
		return new ArrayList<>(new LinkedHashSet<>(values.stream().filter(Objects::nonNull).collect(Collectors.toList())));
	}

	private String deriveStatus(Project project) {
		Date now = new Date();
		if (project.getStartDate() != null && now.before(project.getStartDate())) {
			return "UPCOMING";
		}
		if (project.getEndDate() != null && now.after(project.getEndDate())) {
			return "COMPLETED";
		}
		return "ACTIVE";
	}

	private ProjectSummaryResponse toSummary(Project project) {
		ProjectSummaryResponse r = new ProjectSummaryResponse();
		r.setId(project.getId());
		r.setCommunityId(project.getCommunityId());
		r.setProjectCode(project.getProjectCode());
		r.setName(project.getName());
		r.setStartDate(project.getStartDate());
		r.setEndDate(project.getEndDate());
		r.setStatus(deriveStatus(project));
		r.setIsArchived(project.getIsArchived());
		r.setIsLegacy(project.getIsLegacy());
		List<String> states = new ArrayList<>();
		if (project.getGeographies() != null) {
			project.getGeographies().forEach(g -> {
				if (g.getStateName() != null) {
					states.add(g.getStateName());
				}
			});
		}
		r.setStateNames(states);
		r.setStateCount(states.size());
		int services = 0;
		int surveys = 0;
		if (project.getAssignedItems() != null) {
			for (AssignedItem item : project.getAssignedItems()) {
				if (ITEM_SERVICE.equalsIgnoreCase(item.getItemType())) {
					services++;
				} else if (ITEM_SURVEY.equalsIgnoreCase(item.getItemType())) {
					surveys++;
				}
			}
		}
		r.setServiceCount(services);
		r.setSurveyCount(surveys);
		r.setCreatedDate(project.getCreatedDate());
		r.setLastModifiedDate(project.getLastModifiedDate());
		return r;
	}

	private ProjectDetailResponse toDetail(Project project) {
		ProjectDetailResponse r = new ProjectDetailResponse();
		r.setId(project.getId());
		r.setCommunityId(project.getCommunityId());
		r.setProjectCode(project.getProjectCode());
		r.setName(project.getName());
		r.setStartDate(project.getStartDate());
		r.setEndDate(project.getEndDate());
		r.setFundingOrganisation(project.getFundingOrganisation());
		r.setFundingAmount(project.getFundingAmount());
		r.setStatus(deriveStatus(project));
		r.setIsArchived(project.getIsArchived());
		r.setIsLegacy(project.getIsLegacy());
		r.setEligibleForLiveTagging(project.getEligibleForLiveTagging());
		r.setGeographies(project.getGeographies());
		r.setAssignedItems(project.getAssignedItems());
		r.setCreatedBy(project.getCreatedBy());
		r.setCreatedDate(project.getCreatedDate());
		r.setLastModifiedBy(project.getLastModifiedBy());
		r.setLastModifiedDate(project.getLastModifiedDate());
		return r;
	}

	private Date endOfDayIfNeeded(Date end) {
		return end;
	}

	private String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	private String normalizeName(String name) {
		return name.trim().toLowerCase(Locale.ROOT);
	}

	private String normalize(String value) {
		return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
	}

	private String resolveUser(UserDTO userDTO) {
		if (userDTO != null && userDTO.getUserName() != null && !userDTO.getUserName().isBlank()) {
			return userDTO.getUserName();
		}
		return "system";
	}
}

