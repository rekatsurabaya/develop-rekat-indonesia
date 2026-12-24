package com.dure.imonitor.opendashboard.service.impl;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.unwind;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.AddFieldsOperation;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationExpression;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators;
import org.springframework.data.mongodb.core.aggregation.FacetOperation;
import org.springframework.data.mongodb.core.aggregation.Fields;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.ProjectionOperation;
import org.springframework.data.mongodb.core.aggregation.SortOperation;
import org.springframework.data.mongodb.core.aggregation.StringOperators;
import org.springframework.data.mongodb.core.aggregation.UnwindOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.service.impl.CaseSetServiceImpl;
import com.dure.imonitor.community.pojo.DateFilter;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.repos.ServiceDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.ServiceQuestionsRepository;
import com.dure.imonitor.nearme.service.pojo.ServiceDependentQuestion;
import com.dure.imonitor.opendashboard.model.SubCountyOptionResponse;
import com.dure.imonitor.opendashboard.pojo.ServiceWiseCount;
import com.dure.imonitor.opendashboard.request.CasesCountDetails;
import com.dure.imonitor.opendashboard.request.CasesRaisedRequest;
import com.dure.imonitor.opendashboard.request.CountyOptionRequest;
import com.dure.imonitor.opendashboard.request.HumanRightsCasesRequest;
import com.dure.imonitor.opendashboard.request.OpenDashboardRequest;
import com.dure.imonitor.opendashboard.request.StatusRequest;
import com.dure.imonitor.opendashboard.request.SubCountyOptionRequest;
import com.dure.imonitor.opendashboard.response.CasesOptionResponseDetails;
import com.dure.imonitor.opendashboard.response.CountyOptionResponse;
import com.dure.imonitor.opendashboard.response.GetCasesCountByServicesResponse;
import com.dure.imonitor.opendashboard.response.GetCasesCountByStatusResponse;
import com.dure.imonitor.opendashboard.response.GetCasesReportedOverTimeResponse;
import com.dure.imonitor.opendashboard.response.StatusResponseResult;
import com.dure.imonitor.opendashboard.service.OpenDashboardService;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;
import com.mongodb.BasicDBObject;

@Service
public class OpenDashboardServiceImpl implements OpenDashboardService {
	private static final Logger logger = LogManager.getLogger(OpenDashboardServiceImpl.class);

	@Autowired
	private CaseSetServiceRepository caseSetServiceRepository;

	@Autowired
	private MasterServiceRepository masterServiceRepository;

	@Autowired
	MongoTemplate mongoTemplate;

	@Autowired
	private ServiceQuestionsRepository serviceQuestionsRepository;

	@Autowired
	private ServiceDependentQuestionsRepository serviceDependentQuestionsRepository;

	@Autowired
	private CaseSetServiceImpl caseSetServiceImpl;
	
	@Autowired
	CommunityServiceImpl communityServiceImpl;

	

	@Override
	public GetCasesCountByStatusResponse getCasesCountByStatus(OpenDashboardRequest openDashboardRequest,
			UserDTO userDTO) {
		try {
			GetCasesCountByStatusResponse getCasesCountByStatusResponse = new GetCasesCountByStatusResponse();
			if (openDashboardRequest.getCommunityId() != null && openDashboardRequest.getCaseStatusList() != null
					&& openDashboardRequest.getCaseStatusList().size() > 0) {
				if(openDashboardRequest.isOldFilter())
					checkforFilter(openDashboardRequest);
				else
					getRegistrationFilterUserIds(openDashboardRequest);
				if (openDashboardRequest.getPeriodType() != null)
					getDateRange(openDashboardRequest);

				Map<String, Long> caseStatusCount = new HashMap<>();
//				if(openDashboardRequest.getGlobalFilters() != null) {
//					if(openDashboardRequest.getGlobalFilters().getDateFilter() != null && openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null 
//							&& openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
//						for(String caseStatus : openDashboardRequest.getCaseStatusList()) {
//							Long count = caseSetServiceRepository.countByCommunityIdAndCaseStatus_StatusAndIsActiveTrueAndAndCreatedDateBetween(openDashboardRequest.getCommunityId(), caseStatus,openDashboardRequest.getGlobalFilters().getDateFilter().getFrom(),openDashboardRequest.getGlobalFilters().getDateFilter().getTo());
//							caseStatusCount.put(caseStatus, count);
//						}
//					}
//				}else {
//					for(String caseStatus : openDashboardRequest.getCaseStatusList()) {
//						Long count = caseSetServiceRepository.countByCommunityIdAndCaseStatus_StatusAndIsActiveTrue(openDashboardRequest.getCommunityId(), caseStatus);
//						caseStatusCount.put(caseStatus, count);
//					}
//				}

				for (String caseStatus : openDashboardRequest.getCaseStatusList()) {
					Query caseRaisedQuery = new Query(
							Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
							.addCriteria(Criteria.where("caseStatus.status").is(caseStatus))
							.addCriteria(Criteria.where("isActive").is(true))
							.addCriteria(Criteria.where("caseIdStatus").ne("Draft"));
					if (openDashboardRequest.getGlobalFilters() != null
							&& openDashboardRequest.getGlobalFilters().getDateFilter() != null
							&& openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null
							&& openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
						caseRaisedQuery.addCriteria(Criteria.where("createdDate")
								.gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
								.lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo()));
					}
					if (openDashboardRequest.isCheckFilter()) {
						caseRaisedQuery
								.addCriteria(Criteria.where("userId").in(openDashboardRequest.getFilteredUser()));
					}
					if (openDashboardRequest.getServiceIdFilter() != null) {
						caseRaisedQuery
								.addCriteria(Criteria.where("serviceId").is(openDashboardRequest.getServiceIdFilter()));
					}
					createQueryForFacilityFilter(openDashboardRequest.getGlobalFilters(),caseRaisedQuery);
					
					
					
					
					//if Open
					if("Open".equalsIgnoreCase(caseStatus))
					{
						Long openCount = mongoTemplate.count(caseRaisedQuery, CaseSetForService.class);
						caseRaisedQuery.addCriteria(Criteria.where("feedbackType").in(Arrays.asList("Compliment", "Contentment")));
						caseStatusCount.put(caseStatus.concat("-Complement"), mongoTemplate.count(caseRaisedQuery, CaseSetForService.class));
						caseStatusCount.put(caseStatus,openCount - mongoTemplate.count(caseRaisedQuery, CaseSetForService.class));
					}
					else {
					caseStatusCount.put(caseStatus, mongoTemplate.count(caseRaisedQuery, CaseSetForService.class));
					}
				}
				
				getCasesCountByStatusResponse.setCaseStatusCount(caseStatusCount);
				return getCasesCountByStatusResponse;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	// utility method for get date
	public static OpenDashboardRequest getDateRange(OpenDashboardRequest openDashboardRequest) {

		int fromYear = 0;
		int fromMonth = 0;
		int toYear = 0;
		int toMonth = 0;
		LocalDateTime fromDate = null;
		LocalDateTime toDate = null;

		if (openDashboardRequest.getGlobalFilters() == null)
			openDashboardRequest.setGlobalFilters(new GlobalFilters());

		if (openDashboardRequest.getGlobalFilters().getDateFilter() == null)
			openDashboardRequest.getGlobalFilters().setDateFilter(new DateFilter());

		if (openDashboardRequest.getPeriodType() != null && openDashboardRequest.getPeriodType().equals("YEARLY")) {
			// check period type and generate start and end date for input year
			if (openDashboardRequest.getFrom() != null) {
				String[] partsFrom = openDashboardRequest.getFrom().split("-");
				fromYear = Integer.parseInt(partsFrom[0]);
			}

			if (openDashboardRequest.getTo() != null) {
				String[] partsTo = openDashboardRequest.getTo().split("-");
				toYear = Integer.parseInt(partsTo[0]);
			}

			fromDate = LocalDateTime.of(fromYear, 1, 1, 0, 0);
			toDate = LocalDateTime.of(toYear, 12, 31, 23, 59, 59, 999999999);

		} else if (openDashboardRequest.getPeriodType() != null
				&& openDashboardRequest.getPeriodType().equals("MONTHLY")) {
			// check period type and generate start and end date for input year-month
			if (openDashboardRequest.getFrom() != null) {
				String[] partsFrom = openDashboardRequest.getFrom().split("-");
				fromYear = Integer.parseInt(partsFrom[0]);
				fromMonth = (partsFrom.length > 1) ? Integer.parseInt(partsFrom[1]) : 0;
			}
			if (openDashboardRequest.getTo() != null) {
				String[] partsTo = openDashboardRequest.getTo().split("-");
				toYear = Integer.parseInt(partsTo[0]);
				toMonth = (partsTo.length > 1) ? Integer.parseInt(partsTo[1]) : 0;
			}

			fromDate = LocalDateTime.of(fromYear, fromMonth, 1, 0, 0);
			toDate = YearMonth.of(toYear, toMonth).atEndOfMonth().atTime(23, 59, 59, 999999999);

		} else if (openDashboardRequest.getPeriodType() != null
				&& openDashboardRequest.getPeriodType().equals("QUARTERLY")) {
			// check period type and generate start and end date for input Quarter

			if (openDashboardRequest.getFrom() != null) {
				String[] partsFrom = openDashboardRequest.getFrom().split("-");
				fromYear = Integer.parseInt(partsFrom[0]);
				fromMonth = (partsFrom.length > 1) ? Integer.parseInt(partsFrom[1]) : 0;
			}

			int startMonth = (Integer.parseInt(openDashboardRequest.getQuarter()) - 1) * 3 + 1;
			int endMonth = startMonth + 2;
			fromDate = LocalDateTime.of(fromYear, startMonth, 1, 0, 0);
			toDate = YearMonth.of(fromYear, endMonth).atEndOfMonth().atTime(23, 59, 59, 999999999);
			
		} else if (openDashboardRequest.getPeriodType() != null
				&& openDashboardRequest.getPeriodType().equals("CUSTOM")) {

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            LocalDate fromLocalDate =
                    LocalDate.parse(openDashboardRequest.getFrom(), formatter);

            LocalDate toLocalDate =
                    LocalDate.parse(openDashboardRequest.getTo(), formatter);

            fromDate = fromLocalDate.atStartOfDay();
            toDate = toLocalDate.atTime(23, 59, 59);
        


		} else {
			// System.out.println("Invalid parameters. Please provide a valid combination of
			// parameters.");
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

	        // Parse the string into a LocalDateTime object
	         fromDate = LocalDateTime.parse(openDashboardRequest.getFrom(), formatter);
	         toDate =  LocalDateTime.parse(openDashboardRequest.getTo(), formatter);
			
			
		}
		try {
			DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
			if (fromDate != null && toDate != null) {
				openDashboardRequest.getGlobalFilters().getDateFilter()
						.setFrom(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").parse(fromDate.format(dateTimeFormat)));
				openDashboardRequest.getGlobalFilters().getDateFilter()
						.setTo(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").parse(toDate.format(dateTimeFormat)));
			}
		} catch (Exception e) {
			System.err.println(e);
		}
		return openDashboardRequest;
	}

	@Override
	public GetCasesCountByServicesResponse getCasesCountByServices(OpenDashboardRequest openDashboardRequest,
			UserDTO userDTO) {
		try {
			GetCasesCountByServicesResponse getCasesCountByServicesResponse = new GetCasesCountByServicesResponse();
			if (openDashboardRequest.getCommunityId() != null) {
				Map<String, Long> caseServiceCount = new LinkedHashMap<>();
				List<Long> serviceIdsList = new ArrayList<>();
				Map<Long, String> serviceNameMapping = getServiceList(openDashboardRequest, serviceIdsList);

				checkforFilter(openDashboardRequest);

				if (openDashboardRequest.getPeriodType() != null)
					getDateRange(openDashboardRequest);

				// List<MasterService> masterServiceList =
				// masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByServiceIdAsc(openDashboardRequest.getCommunityId(),openDashboardRequest.getLanguageId());
//				if(openDashboardRequest.getGlobalFilters() != null) {
//					if(openDashboardRequest.getGlobalFilters().getDateFilter() != null && openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null 
//							&& openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
//						for(MasterService masterService : masterServiceList) {
//							Long count = caseSetServiceRepository.countByCommunityIdAndServiceIdAndIsActiveTrueAndAndCreatedDateBetween(openDashboardRequest.getCommunityId(), masterService.getServiceId(),openDashboardRequest.getGlobalFilters().getDateFilter().getFrom(),openDashboardRequest.getGlobalFilters().getDateFilter().getTo());
//							caseServiceCount.put(masterService.getName(), count);
//						}
//					}
//				}else {
//					for(MasterService masterService : masterServiceList) {
//						Long count = caseSetServiceRepository.countByCommunityIdAndServiceIdAndIsActiveTrue(openDashboardRequest.getCommunityId(), masterService.getServiceId());
//						caseServiceCount.put(masterService.getName(), count);
//					}
//				}
				List<ServiceWiseCount> serviceWiseCount = new LinkedList<>();
				for (Long masterService : serviceIdsList) {
					ServiceWiseCount individualServiceCount = new ServiceWiseCount();
					Query caseRaisedQuery = new Query(
							Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
							.addCriteria(Criteria.where("serviceId").is(masterService))
							.addCriteria(Criteria.where("isActive").is(true))
							.addCriteria(Criteria.where("caseIdStatus").ne("Draft"));
					if (openDashboardRequest.getGlobalFilters() != null
							&& openDashboardRequest.getGlobalFilters().getDateFilter() != null
							&& openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null
							&& openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
						caseRaisedQuery.addCriteria(Criteria.where("createdDate")
								.gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
								.lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo()));
					}
					if (openDashboardRequest.isCheckFilter()) {
						caseRaisedQuery
								.addCriteria(Criteria.where("userId").in(openDashboardRequest.getFilteredUser()));
					}
					Long count = mongoTemplate.count(caseRaisedQuery, CaseSetForService.class);
					individualServiceCount.setCount(count);
					individualServiceCount.setServiceId(masterService);
					individualServiceCount.setServiceName(serviceNameMapping.get(masterService));
					serviceWiseCount.add(individualServiceCount);

					caseServiceCount.put(serviceNameMapping.get(masterService), count);
				}
				getCasesCountByServicesResponse.setCaseServiceCount(caseServiceCount);
				getCasesCountByServicesResponse.setServiceWiseCount(serviceWiseCount);
				return getCasesCountByServicesResponse;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetCasesReportedOverTimeResponse getCasesReportedOverTime(OpenDashboardRequest openDashboardRequest,
	                                                                  UserDTO userDTO) {
	    try {
	        GetCasesReportedOverTimeResponse getCasesReportedOverTimeResponse = new GetCasesReportedOverTimeResponse();

	        if (openDashboardRequest.getCommunityId() != null) {

	            if (openDashboardRequest.isOldFilter()) {
	                checkforFilter(openDashboardRequest); 
	            }

	            getRegistrationFilterUserIds(openDashboardRequest); // ✅ Always apply registration filter

	            if (openDashboardRequest.isMonthlyDataFlag()) {
	                Map<String, Long> responseMap = new LinkedHashMap<>();
	                Map<String, String> monthMap = new LinkedHashMap<>();

	                monthMap.put("01", "Jan"); monthMap.put("02", "Feb"); monthMap.put("03", "Mar");
	                monthMap.put("04", "Apr"); monthMap.put("05", "May"); monthMap.put("06", "Jun");
	                monthMap.put("07", "Jul"); monthMap.put("08", "Aug"); monthMap.put("09", "Sep");
	                monthMap.put("10", "Oct"); monthMap.put("11", "Nov"); monthMap.put("12", "Dec");

	                Map<String, String> last12Months = (openDashboardRequest.getGlobalFilters() != null &&
	                        openDashboardRequest.getGlobalFilters().getDateFilter() != null &&
	                        openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null)
	                        ? getDates(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
	                        : getDates(new Date());

	                for (Map.Entry<String, String> entry : last12Months.entrySet()) {
	                    LocalDateTime fromDate = LocalDateTime.parse(entry.getValue() + "-" + entry.getKey() + "-01T00:00:00");
	                    LocalDateTime toDate;
	                    int month = Integer.parseInt(entry.getKey());
	                    switch (month) {
	                        case 2:
	                            toDate = LocalDateTime.parse(entry.getValue() + "-" + entry.getKey() +
	                                    ((Integer.parseInt(entry.getValue()) % 4 == 0) ? "-29T23:59:59" : "-28T23:59:59"));
	                            break;
	                        case 4: case 6: case 9: case 11:
	                            toDate = LocalDateTime.parse(entry.getValue() + "-" + entry.getKey() + "-30T23:59:59");
	                            break;
	                        default:
	                            toDate = LocalDateTime.parse(entry.getValue() + "-" + entry.getKey() + "-31T23:59:59");
	                    }

	                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
	                    Date startDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").parse(fromDate.format(formatter));
	                    Date endDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").parse(toDate.format(formatter));

	                    Query query = new Query(Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
	                            .addCriteria(Criteria.where("isActive").is(true));

	                    if (openDashboardRequest.isCheckFilter()) {
	                        query.addCriteria(Criteria.where("userId").in(openDashboardRequest.getFilteredUser()));
	                    }

	                    if (openDashboardRequest.getServiceIdFilter() != null) {
	                        query.addCriteria(Criteria.where("serviceId").is(openDashboardRequest.getServiceIdFilter()));
	                    }

	                    query.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate));
	                    query.addCriteria(Criteria.where("caseIdStatus").ne("Draft"));
	                    createQueryForFacilityFilter(openDashboardRequest.getGlobalFilters(),query);
	                    responseMap.put(monthMap.get(entry.getKey()) + "-" + entry.getValue(),
	                            mongoTemplate.count(query, CaseSetForService.class));
	                }

	                getCasesReportedOverTimeResponse.setCasesReportedOverTime(responseMap);

	            } else {
	                // QUARTERLY DATA LOGIC
	                if (openDashboardRequest.getGlobalFilters() != null &&
	                        openDashboardRequest.getGlobalFilters().getDateFilter() != null &&
	                        openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null) {
	                    openDashboardRequest.getGlobalFilters().getDateFilter()
	                            .setFrom(getQuarterEndDate(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom()));
	                }

	                Map<String, Long> responseMapForQuarter = new LinkedHashMap<>();
	                Map<String, String> last4Quarters = (openDashboardRequest.getGlobalFilters() != null &&
	                        openDashboardRequest.getGlobalFilters().getDateFilter() != null &&
	                        openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null)
	                        ? getQuarter(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
	                        : getQuarter(new Date());

	                for (Map.Entry<String, String> entry : last4Quarters.entrySet()) {
	                    LocalDateTime toDate;
	                    int month = Integer.parseInt(entry.getKey());
	                    if (month == 4 || month == 6 || month == 9 || month == 11) {
	                        toDate = LocalDateTime.parse(entry.getValue() + "-" + entry.getKey() + "-30T23:59:59");
	                    } else {
	                        toDate = LocalDateTime.parse(entry.getValue() + "-" + entry.getKey() + "-31T23:59:59");
	                    }

	                    LocalDateTime fromDate = LocalDateTime
	                            .parse(entry.getValue() + "-" + entry.getKey() + "-01T00:00:00")
	                            .minusMonths(2);

	                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
	                    Date startDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").parse(fromDate.format(formatter));
	                    Date endDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").parse(toDate.format(formatter));

	                    Query query = new Query(Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
	                            .addCriteria(Criteria.where("isActive").is(true));

	                    if (openDashboardRequest.isCheckFilter()) {
	                        query.addCriteria(Criteria.where("userId").in(openDashboardRequest.getFilteredUser()));
	                    }

	                    if (openDashboardRequest.getServiceIdFilter() != null) {
	                        query.addCriteria(Criteria.where("serviceId").is(openDashboardRequest.getServiceIdFilter()));
	                    }

	                    query.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate));
	                    createQueryForFacilityFilter(openDashboardRequest.getGlobalFilters(),query);
	                    responseMapForQuarter.put("Q" + (month / 3) + "-" + entry.getValue(),
	                            mongoTemplate.count(query, CaseSetForService.class));
	                }

	                getCasesReportedOverTimeResponse.setCasesReportedOverTime(responseMapForQuarter);
	            }

	            return getCasesReportedOverTimeResponse;
	        }

	        throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}
	
	public Map<String, String> getDates(Date fromDate) {
		Map<String, String> monthMap = new LinkedHashMap<>();
		for (int i = 0; i < 12; i++) {
			Calendar last12Date = Calendar.getInstance();
			last12Date.setTime(fromDate); // Give Your Date
			last12Date.add(Calendar.MONTH, -i);
			int year = last12Date.get(Calendar.YEAR);
			int monthData = last12Date.get(Calendar.MONTH) + 1;
			monthMap.put(monthData < 10 ? "0".concat(String.valueOf(monthData)) : String.valueOf(monthData),
					String.valueOf(year));
		}
		return monthMap;
	}

	public Map<String, String> getQuarter(Date fromDate) {
		// code to calculate last 4 quarter

		Map<String, String> quarterMap = new LinkedHashMap<>();
		Calendar cal = Calendar.getInstance();
		cal.setTime(fromDate);

		int month = cal.get(Calendar.MONTH) + 1; // Calendar.MONTH is zero-based
		int currentQuarter = (month - 1) / 3 + 1; // Calculate the current quarter

		for (int i = 0; i < 4; i++) {
			int calculatedQuarter = currentQuarter - i;
			int year = cal.get(Calendar.YEAR);

			// Adjust year and quarter if calculated quarter is negative or zero
			if (calculatedQuarter <= 0) {
				calculatedQuarter += 4;
				year--;
			}

			// Get the ending month of the current quarter (3rd, 6th, 9th, 12th)
			int quarterEndingMonth = calculatedQuarter * 3;

			// Add to the map in the format MM=YYYY
			String formattedMonth = quarterEndingMonth < 10 ? "0" + quarterEndingMonth
					: String.valueOf(quarterEndingMonth);
			quarterMap.put(formattedMonth, String.valueOf(year));
		}
		return quarterMap;
	}

	public static Date getQuarterEndDate(Date date) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		int month = calendar.get(Calendar.MONTH);

		// Calculate the end month and day of the current quarter
		int[] endMonths = { Calendar.MARCH, Calendar.JUNE, Calendar.SEPTEMBER, Calendar.DECEMBER };
		int[] endDays = { 31, 30, 30, 31 };

		int quarter = month / 3;
		calendar.set(Calendar.MONTH, endMonths[quarter]);
		calendar.set(Calendar.DAY_OF_MONTH, endDays[quarter]);

		return calendar.getTime();
	}

	@Override
	public Map<String, Map<String, Long>> getServiceWiseStatusCounter(OpenDashboardRequest openDashboardRequest,
			UserDTO userDTO) {
		Map<String, Map<String, Long>> response = new HashMap<>();
		List<Long> serviceIdsList = new ArrayList<>();
		Map<Long, String> serviceNameMapping = getServiceList(openDashboardRequest, serviceIdsList);

		checkforFilter(openDashboardRequest);

		if (openDashboardRequest.getPeriodType() != null)
			getDateRange(openDashboardRequest);

		List<String> caseStatusList = openDashboardRequest.getCaseStatusList();
		for (String status : caseStatusList) {
			Map<String, Long> serviceCounter = new HashMap<>();
			for (Long service : serviceIdsList) {
				Query serviceStatusCounter;
				if (status.equalsIgnoreCase("Unable to resolve")) {
					serviceStatusCounter = new Query(
							Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
							.addCriteria(Criteria.where("serviceId").is(service))
							.addCriteria(Criteria.where("caseStatus.status")
									.in(Arrays.asList("Unable to resolve", "Escalated")))
							.addCriteria(Criteria.where("isActive").is(true));
				} else {
					serviceStatusCounter = new Query(
							Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
							.addCriteria(Criteria.where("serviceId").is(service))
							.addCriteria(Criteria.where("caseStatus.status").is(status))
							.addCriteria(Criteria.where("isActive").is(true));
				}
				if (dateFilterCheck(openDashboardRequest)) {
					serviceStatusCounter.addCriteria(Criteria.where("createdDate")
							.gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
							.lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo()));
				}
				if (openDashboardRequest.isCheckFilter()) {
					serviceStatusCounter
							.addCriteria(Criteria.where("userId").in(openDashboardRequest.getFilteredUser()));
				}
				serviceStatusCounter.addCriteria(Criteria.where("caseIdStatus").ne("Draft"));

				serviceCounter.put(serviceNameMapping.get(service),
						mongoTemplate.count(serviceStatusCounter, CaseSetForService.class));
			}
			response.put(status, serviceCounter);
		}
		return response;
	}

	public Map<Long, String> getServiceList(OpenDashboardRequest openDashboardRequest, List<Long> serviceIdsList) {
		List<MasterService> masterServiceList;
		Map<Long, String> serviceNameMapping = new HashMap<Long, String>();

		Query masterServiceQuery = new Query(Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
				.addCriteria(Criteria.where("languageId").is(1))
				.addCriteria(new Criteria().orOperator(Criteria.where("communityService").is(null),
						Criteria.where("communityService").is(false)))
				.addCriteria(Criteria.where("isActive").is(true));

		if (openDashboardRequest.getServiceIdFilter() != null) {
			masterServiceQuery.addCriteria(Criteria.where("serviceId").is(openDashboardRequest.getServiceIdFilter()));
		}
		masterServiceQuery.fields().include("serviceId").include("name");
		masterServiceList = mongoTemplate.find(masterServiceQuery, MasterService.class);

		masterServiceList.stream().forEach(masterService -> {
			serviceNameMapping.put(masterService.getServiceId(), masterService.getName());
			serviceIdsList.add(masterService.getServiceId());
		});
		return serviceNameMapping;
	}

	public boolean dateFilterCheck(OpenDashboardRequest openDashboardRequest) {
		return openDashboardRequest.getGlobalFilters() != null
				&& openDashboardRequest.getGlobalFilters().getDateFilter() != null
				&& openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null
				&& openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null;
	}

	@Override
	public Map<String, Long> countiesOrUserTypeReportingCases(OpenDashboardRequest openDashboardRequest,
			UserDTO userDTO) {

		if (openDashboardRequest.getPeriodType() != null)
			getDateRange(openDashboardRequest);
		if(openDashboardRequest.isOldFilter())
			checkforFilter(openDashboardRequest);
		else
			getRegistrationFilterUserIds(openDashboardRequest);
		Map<String, Long> response = new HashMap<>();
		Map<String, Long> sortedResponse = new HashMap<>();
		List<Long> serviceIdsList = new ArrayList<>();
		getServiceList(openDashboardRequest, serviceIdsList);
		

		checkforFilter(openDashboardRequest);
		if("County".equals(openDashboardRequest.getUserIdentifier()))
				{
			
			Query query = new Query(Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true)).addCriteria(Criteria.where("languageId").is(1))
					.addCriteria(Criteria.where("commonIdentifier")
							.is("County"));
			query.fields().include("optionMap").include("serviceQuestionId").include("isoCodeOptionMap");
			ServiceQuestions countyQuestion = mongoTemplate.findOne(query, ServiceQuestions.class);
			Long questionId = countyQuestion.getServiceQuestionId();
			Map<String, String> optionMap = countyQuestion.getOptionMap();
			if(openDashboardRequest.isByIsoCode() && countyQuestion.getIsoCodeOptionMap()!=null)
			{
				optionMap = countyQuestion.getIsoCodeOptionMap();
			}
			boolean applyFilter = true;
			try {
				if(openDashboardRequest.getGlobalFilters() != null){
				    Map<String, CountyOptionRequest> serviceFilterMap = openDashboardRequest.getGlobalFilters().getServiceFilterforFacility();
				    
				    if(serviceFilterMap != null && serviceFilterMap.containsKey("county") 
				            && !serviceFilterMap.containsKey("subCounty")) {
				        
				        CountyOptionRequest countyFilter = serviceFilterMap.get("county");
				        
				        if(countyFilter != null && countyFilter.getSelectedOption() != null 
				                && !countyFilter.getSelectedOption().isEmpty()) {
				            
				            // Filter optionMap to only include selected options
				            Map<String, String> filteredOptionMap = new LinkedHashMap<>();
				            for(String selectedOption : countyFilter.getSelectedOption()) {
				                if(optionMap.containsKey(selectedOption)) {
				                    filteredOptionMap.put(selectedOption, optionMap.get(selectedOption));
				                }
				            }
				            
				            // Use filtered map if not empty, otherwise use original
				            if(!filteredOptionMap.isEmpty()) {
				                optionMap = filteredOptionMap;
				            }
				        }
				        applyFilter = false;
				    }
				}
				for (String selectedOption : optionMap.keySet()) {
	                
	                // Build base query with all filters
	                Query caseRaisedQuery = new Query(
	                        Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
	                        .addCriteria(Criteria.where("serviceId").in(serviceIdsList))
	                        .addCriteria(Criteria.where("isActive").is(true))
	                        .addCriteria(Criteria.where("caseIdStatus").ne("Draft"));
	                if (openDashboardRequest.isCheckFilter()) {
	                	caseRaisedQuery.addCriteria(Criteria.where("userId").in(openDashboardRequest.getFilteredUser()));
					}
	                // Add date filter if present
	                if (openDashboardRequest.getGlobalFilters() != null
	                        && openDashboardRequest.getGlobalFilters().getDateFilter() != null
	                        && openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null
	                        && openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
	                    caseRaisedQuery.addCriteria(Criteria.where("createdDate")
	                            .gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
	                            .lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo()));
	                }
	                
	                // Add criteria to match the specific question and selected option
	                caseRaisedQuery.addCriteria(Criteria.where("questionResponse").elemMatch(
	                        Criteria.where("_id").is(questionId)
	                                .and("response.value").in(selectedOption)
	                ));
	                if(applyFilter)
	                	createQueryForFacilityFilter(openDashboardRequest.getGlobalFilters(),caseRaisedQuery);
	                // Count and store result
	                long count = mongoTemplate.count(caseRaisedQuery, CaseSetForService.class);
	                response.put(optionMap.get(selectedOption), count);
	            }
				sortedResponse = sortByCount(response);
			} catch (Exception ex) {
				logger.error("Exception while County Option map {}", ex);
			}
			}
		else
		{
		Query query = new Query(Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
				.addCriteria(Criteria.where("isActive").is(true)).addCriteria(Criteria.where("languageId").is(1))
				.addCriteria(Criteria.where("commonIdentifier")
						.is(openDashboardRequest.getUserIdentifier() != null ? openDashboardRequest.getUserIdentifier()
								: "County"));
		query.fields().include("optionMap").include("questionId");
		RegistrationQuestions userTypeQuestion = mongoTemplate.findOne(query, RegistrationQuestions.class);

		try {
			for (Integer selectedOption : userTypeQuestion.getOptionMap().keySet()) {
				Query registrationQuery = new Query(
						Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
						.addCriteria(Criteria.where("registrationInfoList.registrationInfo")
								.elemMatch(Criteria.where("questionId").is(userTypeQuestion.getQuestionId())
										.and("response").in(selectedOption.toString())));
				if (openDashboardRequest.isCheckFilter()) {
					registrationQuery.addCriteria(Criteria.where("userId").in(openDashboardRequest.getFilteredUser()));
				}
				registrationQuery.fields().include("userId");
				Set<Long> userRegistered = mongoTemplate.find(registrationQuery, UserRegistrationInfo.class).stream()
						.map(userList -> userList.getUserId()).collect(Collectors.toSet());

				Query caseRaisedQuery = new Query(
						Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
						.addCriteria(Criteria.where("serviceId").in(serviceIdsList))
						.addCriteria(Criteria.where("userId").in(userRegistered))
						.addCriteria(Criteria.where("isActive").is(true))
						.addCriteria(Criteria.where("caseIdStatus").ne("Draft"));
				if (openDashboardRequest.getGlobalFilters() != null
						&& openDashboardRequest.getGlobalFilters().getDateFilter() != null
						&& openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null
						&& openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
					caseRaisedQuery.addCriteria(Criteria.where("createdDate")
							.gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
							.lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo()));
				}
				createQueryForFacilityFilter(openDashboardRequest.getGlobalFilters(),caseRaisedQuery);

				response.put(userTypeQuestion.getOptionMap().get(selectedOption),
						mongoTemplate.count(caseRaisedQuery, CaseSetForService.class));
			}
			sortedResponse = sortByCount(response);
		} catch (Exception ex) {
			logger.error("Exception while County Option map {}", ex);
		}
		}

		return sortedResponse;
	}

//
//    private void checkforFilter(String communityId, List<Long> questionIds, List<Long> subQuestionIds,
//			List<String> selectedOption, boolean checkFilter, Set<Long> filteredUser) {

	public void checkforFilter(OpenDashboardRequest openDashboardRequest) {

		if (openDashboardRequest.getQuestionIds() != null && !openDashboardRequest.getQuestionIds().isEmpty()
				&& openDashboardRequest.getSelectedOption() != null
				&& !openDashboardRequest.getSelectedOption().isEmpty()) {
			openDashboardRequest.setFilteredUser(filteredUserIds(openDashboardRequest.getCommunityId(),
					openDashboardRequest.getQuestionIds(), openDashboardRequest.getSelectedOption(), "registrationInfoList.registrationInfo"));
			openDashboardRequest.setCheckFilter(true);
		} else if (openDashboardRequest.getSubQuestionIds() != null
				&& !openDashboardRequest.getSubQuestionIds().isEmpty()
				&& openDashboardRequest.getSelectedOption() != null
				&& !openDashboardRequest.getSelectedOption().isEmpty()) {

			openDashboardRequest.setFilteredUser(filteredUserIds(openDashboardRequest.getCommunityId(),
					openDashboardRequest.getSubQuestionIds(), openDashboardRequest.getSelectedOption(), "registrationInfoList.registrationInfo.dependentQuestionsList"));
			openDashboardRequest.setCheckFilter(true);
		}
		else if(openDashboardRequest.getFacilityQuestionIds() != null
				&& !openDashboardRequest.getFacilityQuestionIds().isEmpty()
				&& openDashboardRequest.getSelectedOption() != null
				&& !openDashboardRequest.getSelectedOption().isEmpty())
		{
			openDashboardRequest.setFilteredUser(filteredUserIds(openDashboardRequest.getCommunityId(),
					openDashboardRequest.getFacilityQuestionIds(), openDashboardRequest.getSelectedOption(), "registrationInfoList.registrationInfo.dependentQuestionsList.dependentQuestionsList"));
			openDashboardRequest.setCheckFilter(true);
		}
	}

	public static HashMap<String, Long> sortByCount(Map<String, Long> orderCount) {
		List<Map.Entry<String, Long>> list = new LinkedList<Map.Entry<String, Long>>(orderCount.entrySet());

		Collections.sort(list, new Comparator<Map.Entry<String, Long>>() {
			public int compare(Map.Entry<String, Long> counter1, Map.Entry<String, Long> counter2) {
				return (counter2.getValue()).compareTo(counter1.getValue());
			}
		});

		HashMap<String, Long> temp = new LinkedHashMap<String, Long>();
		for (Map.Entry<String, Long> aa : list) {
			temp.put(aa.getKey(), aa.getValue());
		}
		return temp;
	}

	@Override
	public Map<String, Long> distributionOfHumanRights(OpenDashboardRequest openDashboardRequest, UserDTO userDTO) {
		try {
			Map<String, Long> distributionOfHumanRightsResponse = new LinkedHashMap<>();
			if (openDashboardRequest.getCommunityId() != null && openDashboardRequest.getLanguageId() != null
					&& openDashboardRequest.getServiceId() != null) {

				checkforFilter(openDashboardRequest);

				if (openDashboardRequest.getPeriodType() != null)
					getDateRange(openDashboardRequest);

				List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
						.findByCommunityIdAndLanguageIdAndServiceIdAndIsActiveIsTrue(
								openDashboardRequest.getCommunityId(), openDashboardRequest.getLanguageId(),
								openDashboardRequest.getServiceId());
				ServiceQuestions serviceQuestionsData = null;
				for (ServiceQuestions serviceQuestions : serviceQuestionsList) {
					if (serviceQuestions.getCommonIdentifier().equalsIgnoreCase("Human Rights")) {
						serviceQuestionsData = serviceQuestions;
						break;
					}
				}
				if (serviceQuestionsData != null && serviceQuestionsData.getOptionMap() != null) {
					for (Map.Entry<String, String> entry : serviceQuestionsData.getOptionMap().entrySet()) {
						Query caseRaisedQuery = new Query(
								Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
								.addCriteria(Criteria.where("serviceId").is(openDashboardRequest.getServiceId()))
								.addCriteria(Criteria.where("isActive").is(true))
								.addCriteria(Criteria.where("questionResponse.response.value").is(entry.getKey()));
						if (openDashboardRequest.getGlobalFilters() != null
								&& openDashboardRequest.getGlobalFilters().getDateFilter() != null
								&& openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null
								&& openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
							caseRaisedQuery.addCriteria(Criteria.where("createdDate")
									.gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
									.lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo()));
						}
						if (openDashboardRequest.isCheckFilter()) {
							caseRaisedQuery
									.addCriteria(Criteria.where("userId").in(openDashboardRequest.getFilteredUser()));
						}
//						if(openDashboardRequest.getServiceIdFilter()!=null)
//						{
//							caseRaisedQuery.addCriteria(Criteria.where("serviceId").is(openDashboardRequest.getServiceIdFilter()));
//						}
						caseRaisedQuery.addCriteria(Criteria.where("caseIdStatus").ne("Draft"));
						Long count = mongoTemplate.count(caseRaisedQuery, CaseSetForService.class);
						distributionOfHumanRightsResponse.put(entry.getValue(), count);
					}
				}

				return distributionOfHumanRightsResponse;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<Map<String, Map<String, Long>>> distributionOfHumanRightsIssues(
			OpenDashboardRequest openDashboardRequest, UserDTO userDTO) {
		try {
			List<Map<String, Map<String, Long>>> distributionOfHumanRightsIssues = new LinkedList<>();
			Map<String, Map<String, Long>> identiferMap = new LinkedHashMap<>();
			Map<String, Long> dataMap = new LinkedHashMap<>();
			if (openDashboardRequest.getCommunityId() != null && openDashboardRequest.getLanguageId() != null
					&& openDashboardRequest.getServiceId() != null) {

				checkforFilter(openDashboardRequest);

				if (openDashboardRequest.getPeriodType() != null)
					getDateRange(openDashboardRequest);

				List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
						.findByCommunityIdAndLanguageIdAndServiceIdAndIsActiveIsTrue(
								openDashboardRequest.getCommunityId(), openDashboardRequest.getLanguageId(),
								openDashboardRequest.getServiceId());
				Long serviceQuestionId = null;
				for (ServiceQuestions serviceQuestions : serviceQuestionsList) {
					if (serviceQuestions.getCommonIdentifier().equalsIgnoreCase("Human Rights")) {
						serviceQuestionId = serviceQuestions.getServiceQuestionId();
						break;
					}
				}

				for (String commonIdentifier : openDashboardRequest.getDistributionOnCasesIdentifier()) {
					identiferMap = new LinkedHashMap<>();
					dataMap = new LinkedHashMap<>();
					List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository
							.findByQuestionIdAndDependentSubQuestionIdAndCommonIdentifierAndIsActiveIsTrue(
									serviceQuestionId, 0L, commonIdentifier);
					Map<String, String> selectedLanguageOptionMap = null;
					List<Long> questionIds = new ArrayList<>();
					for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionsList) {
						if (serviceDependentQuestions.getLanguageId().equals(openDashboardRequest.getLanguageId())) {
							selectedLanguageOptionMap = serviceDependentQuestions.getOptionMap();
						}
						questionIds.add(serviceDependentQuestions.getId());
					}
					if (selectedLanguageOptionMap != null && !selectedLanguageOptionMap.isEmpty()) {
						for (Map.Entry<String, String> entry : selectedLanguageOptionMap.entrySet()) {
							Query caseRaisedQuery = new Query(
									Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
									.addCriteria(Criteria.where("serviceId").is(openDashboardRequest.getServiceId()))
									.addCriteria(Criteria.where("isActive").is(true))
									.addCriteria(Criteria.where("questionResponse.dependentQuestionResponse")
											.elemMatch(Criteria.where("_id").in(questionIds).and("response.value")
													.in(entry.getKey())));

							if (openDashboardRequest.getGlobalFilters() != null
									&& openDashboardRequest.getGlobalFilters().getDateFilter() != null
									&& openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null
									&& openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
								caseRaisedQuery.addCriteria(Criteria.where("createdDate")
										.gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
										.lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo()));
							}
							if (openDashboardRequest.isCheckFilter()) {
								caseRaisedQuery.addCriteria(
										Criteria.where("userId").in(openDashboardRequest.getFilteredUser()));
							}

//							if(openDashboardRequest.getServiceIdFilter()!=null)
//							{
//								caseRaisedQuery.addCriteria(Criteria.where("serviceId").is(openDashboardRequest.getServiceIdFilter()));
//							}
							caseRaisedQuery.addCriteria(Criteria.where("caseIdStatus").ne("Draft"));
							Long count = mongoTemplate.count(caseRaisedQuery, CaseSetForService.class);
							dataMap.put(entry.getValue(), count);
						}
					}
					identiferMap.put(commonIdentifier, dataMap);
					distributionOfHumanRightsIssues.add(identiferMap);
				}
				return distributionOfHumanRightsIssues;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<Map<String, Map<String, Long>>> casesReportedUnderCommodities(OpenDashboardRequest openDashboardRequest,
			UserDTO userDTO) {
		try {
			if (openDashboardRequest.getPeriodType() != null)
				getDateRange(openDashboardRequest);

			List<Map<String, Map<String, Long>>> casesReportedUnderCommodities = new LinkedList<>();
			Map<String, Map<String, Long>> identiferMap = new LinkedHashMap<>();
			Map<String, Long> dataMap = new LinkedHashMap<>();
			if (openDashboardRequest.getCommunityId() != null && openDashboardRequest.getLanguageId() != null
					&& openDashboardRequest.getServiceId() != null) {

				checkforFilter(openDashboardRequest);

				List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
						.findByCommunityIdAndLanguageIdAndServiceIdAndIsActiveIsTrue(
								openDashboardRequest.getCommunityId(), openDashboardRequest.getLanguageId(),
								openDashboardRequest.getServiceId());
				Long serviceQuestionId = null;
				for (ServiceQuestions serviceQuestions : serviceQuestionsList) {
					if (serviceQuestions.getCommonIdentifier().equalsIgnoreCase("Commodities")) {
						serviceQuestionId = serviceQuestions.getServiceQuestionId();
						break;
					}
				}

				for (String commonIdentifier : openDashboardRequest.getDistributionOnCasesIdentifier()) {
					identiferMap = new LinkedHashMap<>();
					dataMap = new LinkedHashMap<>();
					List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository
							.findByQuestionIdAndDependentSubQuestionIdAndCommonIdentifierAndIsActiveIsTrue(
									serviceQuestionId, 0L, commonIdentifier);
					Map<String, String> selectedLanguageOptionMap = null;
					List<Long> questionIds = new ArrayList<>();
					for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionsList) {
						if (serviceDependentQuestions.getLanguageId().equals(openDashboardRequest.getLanguageId())) {
							selectedLanguageOptionMap = serviceDependentQuestions.getOptionMap();
						}
						questionIds.add(serviceDependentQuestions.getId());
					}
					if (selectedLanguageOptionMap != null && !selectedLanguageOptionMap.isEmpty()) {
						for (Map.Entry<String, String> entry : selectedLanguageOptionMap.entrySet()) {
							Query caseRaisedQuery = new Query(
									Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
									.addCriteria(Criteria.where("serviceId").is(openDashboardRequest.getServiceId()))
									.addCriteria(Criteria.where("isActive").is(true))
									.addCriteria(Criteria.where("questionResponse.dependentQuestionResponse")
											.elemMatch(Criteria.where("_id").in(questionIds).and("response.value")
													.in(entry.getKey())));
							if (openDashboardRequest.getGlobalFilters() != null
									&& openDashboardRequest.getGlobalFilters().getDateFilter() != null
									&& openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null
									&& openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
								caseRaisedQuery.addCriteria(Criteria.where("createdDate")
										.gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
										.lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo()));
							}
							if (openDashboardRequest.isCheckFilter()) {
								caseRaisedQuery.addCriteria(
										Criteria.where("userId").in(openDashboardRequest.getFilteredUser()));
							}
//							if(openDashboardRequest.getServiceIdFilter()!=null)
//							{
//								caseRaisedQuery.addCriteria(Criteria.where("serviceId").is(openDashboardRequest.getServiceIdFilter()));
//							}
							caseRaisedQuery.addCriteria(Criteria.where("caseIdStatus").ne("Draft"));
							Long count = mongoTemplate.count(caseRaisedQuery, CaseSetForService.class);
							dataMap.put(entry.getValue(), count);
						}
					}
					identiferMap.put(commonIdentifier, dataMap);
					casesReportedUnderCommodities.add(identiferMap);
				}
				return casesReportedUnderCommodities;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public Map<String, Map<String, Long>> consumablesReportedAsStockOut(OpenDashboardRequest openDashboardRequest,
			UserDTO userDTO) {
		try {
			Map<String, Map<String, Long>> consumablesReportedAsStockOut = new LinkedHashMap<>();
			Map<String, Long> identiferMap = new LinkedHashMap<>();
			if (openDashboardRequest.getCommunityId() != null && openDashboardRequest.getLanguageId() != null
					&& openDashboardRequest.getServiceId() != null) {

				checkforFilter(openDashboardRequest);

				if (openDashboardRequest.getPeriodType() != null)
					getDateRange(openDashboardRequest);

				for (String commonIdentifier : openDashboardRequest.getDistributionOnCasesIdentifier()) {
					identiferMap = new LinkedHashMap<>();
					List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository
							.findByCommonIdentifierAndIsActiveIsTrue(commonIdentifier);
					Map<String, String> selectedLanguageOptionMap = null;
					List<Long> questionIds = new ArrayList<>();
					for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionsList) {
						if (serviceDependentQuestions.getLanguageId().equals(openDashboardRequest.getLanguageId())) {
							selectedLanguageOptionMap = serviceDependentQuestions.getOptionMap();
						}
						questionIds.add(serviceDependentQuestions.getId());
					}
					if (selectedLanguageOptionMap != null && !selectedLanguageOptionMap.isEmpty()) {
						for (Map.Entry<String, String> entry : selectedLanguageOptionMap.entrySet()) {
							Query caseRaisedQuery = new Query(
									Criteria.where("communityId").is(openDashboardRequest.getCommunityId()))
									.addCriteria(Criteria.where("serviceId").is(openDashboardRequest.getServiceId()))
									.addCriteria(Criteria.where("isActive").is(true))
									.addCriteria(Criteria.where(
											"questionResponse.dependentQuestionResponse.dependentQuestionResponse")
											.elemMatch(Criteria.where("_id").in(questionIds).and("response.value")
													.in(entry.getKey())));
							if (openDashboardRequest.getGlobalFilters() != null
									&& openDashboardRequest.getGlobalFilters().getDateFilter() != null
									&& openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null
									&& openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
								caseRaisedQuery.addCriteria(Criteria.where("createdDate")
										.gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
										.lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo()));
							}
							if (openDashboardRequest.isCheckFilter()) {
								caseRaisedQuery.addCriteria(
										Criteria.where("userId").in(openDashboardRequest.getFilteredUser()));
							}
//							if(openDashboardRequest.getServiceIdFilter()!=null)
//							{
//								caseRaisedQuery.addCriteria(Criteria.where("serviceId").is(openDashboardRequest.getServiceIdFilter()));
//							}
							caseRaisedQuery.addCriteria(Criteria.where("caseIdStatus").ne("Draft"));
							Long count = mongoTemplate.count(caseRaisedQuery, CaseSetForService.class);
							identiferMap.put(entry.getValue(), count);
						}
					}
					consumablesReportedAsStockOut.put(commonIdentifier, identiferMap);
				}
				return consumablesReportedAsStockOut;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public CountyOptionResponse getCountyOptions(CountyOptionRequest CountyOptionRequest) {
		CountyOptionResponse countyOptionResponse = new CountyOptionResponse();
		try {
			if(CountyOptionRequest.getFromRegistration())
			{
			
				if(CountyOptionRequest.getFromSurvey())
				{


					Query questionQuery = new Query(Criteria.where("communityId").is(CountyOptionRequest.getCommunityId())
							.and("commonIdentifier").is("County").and("isActive").is(true));

					List<SurveySectionQuestions> serviceQuestion = mongoTemplate.find(questionQuery,
							SurveySectionQuestions.class);
					Set<Long> questionIds = new HashSet<>();
					if (!serviceQuestion.isEmpty()) {

						questionIds = serviceQuestion.stream().map(question -> question.getSurveySectionQuestionId())
								.collect(Collectors.toSet());
						countyOptionResponse.setQuestionIds(questionIds);
						serviceQuestion = serviceQuestion.stream()
								.filter(question -> question.getLanguageId() == (CountyOptionRequest.getLanguageId() != null
										? CountyOptionRequest.getLanguageId()
										: 1))
								.collect(Collectors.toList());
						if (!serviceQuestion.isEmpty()) {
							countyOptionResponse.setServiceOptionMap(serviceQuestion.get(0).getOptionMap());
						}

					}
					
				
				}
			else {
			Query questionQuery = new Query(Criteria.where("communityId").is(CountyOptionRequest.getCommunityId())
					.and("commonIdentifier").is("Province").and("isActive").is(true));

			List<RegistrationQuestions> registrationQuestions = mongoTemplate.find(questionQuery,
					RegistrationQuestions.class);
			Set<Long> questionIds = new HashSet<>();
			if (!registrationQuestions.isEmpty()) {

				questionIds = registrationQuestions.stream().map(question -> question.getQuestionId())
						.collect(Collectors.toSet());
				countyOptionResponse.setQuestionIds(questionIds);
				registrationQuestions = registrationQuestions.stream()
						.filter(question -> question.getLanguageId() == (CountyOptionRequest.getLanguageId() != null
								? CountyOptionRequest.getLanguageId()
								: 1))
						.collect(Collectors.toList());
				if (!registrationQuestions.isEmpty()) {
					countyOptionResponse.setOptionMap(registrationQuestions.get(0).getOptionMap());
				}

			}}}
			else
			{

				Query questionQuery = new Query(Criteria.where("communityId").is(CountyOptionRequest.getCommunityId())
						.and("commonIdentifier").is("County").and("isActive").is(true).and("serviceId").is(583));

				List<ServiceQuestions> serviceQuestion = mongoTemplate.find(questionQuery,
						ServiceQuestions.class);
				Set<Long> questionIds = new HashSet<>();
				if (!serviceQuestion.isEmpty()) {

					questionIds = serviceQuestion.stream().map(question -> question.getServiceQuestionId())
							.collect(Collectors.toSet());
					countyOptionResponse.setQuestionIds(questionIds);
					serviceQuestion = serviceQuestion.stream()
							.filter(question -> question.getLanguageId() == (CountyOptionRequest.getLanguageId() != null
									? CountyOptionRequest.getLanguageId()
									: 1))
							.collect(Collectors.toList());
					if (!serviceQuestion.isEmpty()) {
						countyOptionResponse.setServiceOptionMap(serviceQuestion.get(0).getOptionMap());
					}

				}
				
			}

			return countyOptionResponse;
		} catch (Exception e) {
			throw new InternalServerException();
		}

	}

	@Override
	public SubCountyOptionResponse getSubCountyOptions(SubCountyOptionRequest subCountyOptionRequest) {
		SubCountyOptionResponse subCountyOptionResponse = new SubCountyOptionResponse();
		try {
			if(subCountyOptionRequest.getFromRegistration()) {
			if(subCountyOptionRequest.getFromSurvey())	
			{
				Query dependentServiceQuestionQuery = new Query();
				
					dependentServiceQuestionQuery = new Query(Criteria.where("questionId").in(subCountyOptionRequest.getQuestionIds())
						.and("communityId").is(subCountyOptionRequest.getCommunityId()).and("selectedOption")
						.in(subCountyOptionRequest.getServiceQuestionSelectedOptions()).and("isActive").is(true).and("dependentSubQuestionId").is(0));
				
				List<SurveyDependentQuestions> surveyDepQuestions = mongoTemplate.find(dependentServiceQuestionQuery,
						SurveyDependentQuestions.class);
				Set<Long> questionIds = new HashSet<>();
				if (!surveyDepQuestions.isEmpty()) {

					questionIds = surveyDepQuestions.stream().map(question -> question.getSubQuestionId())
							.collect(Collectors.toSet());
					subCountyOptionResponse.setQuestionIdForFilter( surveyDepQuestions.stream().map(question -> question.getId())
							.collect(Collectors.toSet()));
					subCountyOptionResponse.setSubQuestionIds(questionIds);
					surveyDepQuestions = surveyDepQuestions.stream()
							.filter(question -> question.getLanguageId() == (subCountyOptionRequest.getLanguageId() != null
									? subCountyOptionRequest.getLanguageId()
									: 1))
							.collect(Collectors.toList());
					if (!surveyDepQuestions.isEmpty()) {
						subCountyOptionResponse.setServiceOptionMap(surveyDepQuestions.get(0).getOptionMap());
					}

				}
			
				
			
			}
				
			else
			{
			Query questionQuery = new Query();
			if(subCountyOptionRequest.getDependentquestionIds()!=null && !subCountyOptionRequest.getDependentquestionIds().isEmpty())
			{
				questionQuery = new Query(Criteria.where("dependentSubQuestionId").in(subCountyOptionRequest.getDependentquestionIds())
						.and("communityId").is(subCountyOptionRequest.getCommunityId()).and("selectedOption")
						.in(subCountyOptionRequest.getSelectedOptions()).and("isActive").is(true));
			}
			else
			{
			questionQuery = new Query(Criteria.where("questionId").in(subCountyOptionRequest.getQuestionIds())
					.and("communityId").is(subCountyOptionRequest.getCommunityId()).and("selectedOption")
					.in(subCountyOptionRequest.getSelectedOptions()).and("isActive").is(true));
			}
			List<RegistrationDependentQuestions> registrationDepQuestions = mongoTemplate.find(questionQuery,
					RegistrationDependentQuestions.class);
			Set<Long> questionIds = new HashSet<>();
			if (!registrationDepQuestions.isEmpty()) {

				questionIds = registrationDepQuestions.stream().map(question -> question.getSubQuestionId())
						.collect(Collectors.toSet());
				subCountyOptionResponse.setSubQuestionIds(questionIds);
				registrationDepQuestions = registrationDepQuestions.stream()
						.filter(question -> question.getLanguageId() == (subCountyOptionRequest.getLanguageId() != null
								? subCountyOptionRequest.getLanguageId()
								: 1))
						.collect(Collectors.toList());
				if (!registrationDepQuestions.isEmpty()) {
					subCountyOptionResponse.setOptionMap(registrationDepQuestions.get(0).getOptionMap());
				}

			}
			}
		}
		else
		{

			Query dependentServiceQuestionQuery = new Query();
			if(subCountyOptionRequest.getDependentquestionIds()!=null && !subCountyOptionRequest.getDependentquestionIds().isEmpty())
			{
				dependentServiceQuestionQuery = new Query(Criteria.where("dependentSubQuestionId").in(subCountyOptionRequest.getDependentquestionIds())
						.and("communityId").is(subCountyOptionRequest.getCommunityId()).and("selectedOption")
						.in(subCountyOptionRequest.getServiceQuestionSelectedOptions()).and("isActive").is(true));
			}
			else
			{
				dependentServiceQuestionQuery = new Query(Criteria.where("questionId").in(subCountyOptionRequest.getQuestionIds())
					.and("communityId").is(subCountyOptionRequest.getCommunityId()).and("selectedOption")
					.in(subCountyOptionRequest.getServiceQuestionSelectedOptions()).and("isActive").is(true).and("dependentSubQuestionId").is(0));
			}
			List<ServiceDependentQuestions> serviceDepQuestions = mongoTemplate.find(dependentServiceQuestionQuery,
					ServiceDependentQuestions.class);
			Set<Long> questionIds = new HashSet<>();
			if (!serviceDepQuestions.isEmpty()) {

				questionIds = serviceDepQuestions.stream().map(question -> question.getSubQuestionId())
						.collect(Collectors.toSet());
				subCountyOptionResponse.setQuestionIdForFilter( serviceDepQuestions.stream().map(question -> question.getId())
						.collect(Collectors.toSet()));
				subCountyOptionResponse.setSubQuestionIds(questionIds);
				serviceDepQuestions = serviceDepQuestions.stream()
						.filter(question -> question.getLanguageId() == (subCountyOptionRequest.getLanguageId() != null
								? subCountyOptionRequest.getLanguageId()
								: 1))
						.collect(Collectors.toList());
				if (!serviceDepQuestions.isEmpty()) {
					subCountyOptionResponse.setServiceOptionMap(serviceDepQuestions.get(0).getOptionMap());
				}

			}
		
			
		}
			return subCountyOptionResponse;
		} catch (Exception e) {
			throw new InternalServerException();
		}

	}

	public Set<Long> filteredUserIds(String communityId, List<Long> questionId, List<String> selectedOption,
			String levelCheck) {
		Set<Long> userIds = new HashSet<>();

			Query query = new Query(Criteria.where("communityId").is(communityId))
					.addCriteria(Criteria.where(levelCheck)
							.elemMatch(Criteria.where("questionId").in(questionId).and("response").in(selectedOption)));
			query.fields().include("userId");

			userIds = mongoTemplate.find(query, UserRegistrationInfo.class).stream().map(user -> user.getUserId())
					.collect(Collectors.toSet());

		return userIds;
	}
	
	private void getRegistrationFilterUserIds(OpenDashboardRequest openDashboardRequest) {
	    
	    if (nullCheckUserRegQuestions(openDashboardRequest.getUserRegistrationFilterData())) {
	    	Set<Long> userIds = new HashSet<>();
	        Query query = new Query();
	        communityServiceImpl.createCriteria(openDashboardRequest.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
	        query.addCriteria(Criteria.where("communityId").is(openDashboardRequest.getCommunityId()));
	       
	        query.fields().include("userId");
	        openDashboardRequest.setCheckFilter(true);
	        userIds = mongoTemplate.find(query, UserAggregatedData.class).stream().map(UserAggregatedData::getUserId).collect(Collectors.toSet());
	        openDashboardRequest.setFilteredUser(userIds);
	    }
	    
	   
	}
	
	public boolean nullCheckUserRegQuestions(UserRegistrationQuestionOptionData userRegistrationFilterData) {
		return null != userRegistrationFilterData && null != userRegistrationFilterData.getUserRegQuestionOptionData() && !userRegistrationFilterData.getUserRegQuestionOptionData().isEmpty();
	}

	@Override
	public List<CasesOptionResponseDetails> casesCountForOpenDashboard(CasesRaisedRequest casesRaisedRequest,
			UserDTO userDTO) throws ParseException {
		List<CasesOptionResponseDetails> cases = new ArrayList<CasesOptionResponseDetails>();
		List<String> commonIdentifierList = Arrays.asList("Commodities", "Treatment literacy", "Support Groups",
				"Human Rights", "Service delivery");
		Query query = new Query(Criteria.where("communityId").is(casesRaisedRequest.getCommunityId())
				.and("commonIdentifier").in(commonIdentifierList).and("serviceId").in(casesRaisedRequest.getServiceId())
				.and("isActive").is(true).and("languageId").is(1));
		List<ServiceQuestions> serviceQuestionList = mongoTemplate.find(query, ServiceQuestions.class);
		for (ServiceQuestions serviceQuestion : serviceQuestionList) {
			Map<String, String> optionMap = serviceQuestion.getOptionMap();
			List<CasesOptionResponseDetails> casesService = buildServiceQuestion(casesRaisedRequest, serviceQuestion,
					optionMap);
			cases.addAll(casesService);
		}
		return cases;
	}

	private List<CasesOptionResponseDetails> buildServiceQuestion(CasesRaisedRequest casesRaisedRequest,
			ServiceQuestions serviceQuestion, Map<String, String> optionMap) throws ParseException {

		List<CasesOptionResponseDetails> responseList = new ArrayList<>();
		CasesOptionResponseDetails servQue = new CasesOptionResponseDetails();
		if (casesRaisedRequest.getIdentifier() != null
				&& casesRaisedRequest.getIdentifier().equalsIgnoreCase("resolvedCommoditiesCases")) {
			if (casesRaisedRequest.getServiceId() != 455L) {
				return Collections.emptyList();
			}
			servQue.setName("Cases of " + serviceQuestion.getCommonIdentifier() + " Resolved");
			Map<String, Long> cases = caseResolvedCommoditiesCount(casesRaisedRequest.getServiceId(),
					casesRaisedRequest.getCommunityId());
			servQue.setOptionCounts(cases);
			responseList.add(servQue);

		} else {
			Map<String, Long> countForEachOption = getCountForEachOption(serviceQuestion.getServiceId(),
					serviceQuestion.getServiceQuestionId(), serviceQuestion.getCommunityId(),
					serviceQuestion.getLanguageId(), optionMap, casesRaisedRequest);

			servQue.setName(serviceQuestion.getCommonIdentifier() + " cases Reported over Time");
			servQue.setOptionCounts(countForEachOption);
			servQue.setChartType("trendLine");

			List<CasesOptionResponseDetails> countForDependentEachOption = getCountForDependentEachOption(
					serviceQuestion, casesRaisedRequest);

			if (countForDependentEachOption != null && !countForDependentEachOption.isEmpty()) {
				responseList.add(servQue);
				responseList.addAll(countForDependentEachOption);
			} else {
				responseList.add(servQue);
			}
		}

		return responseList;
	}

	public Map<String, Long> getCountForEachOption(Long serviceId, Long serviceQuestionId, String communityId,
			Long languageId, Map<String, String> optionMap, CasesRaisedRequest casesRaisedRequest)
			throws ParseException {
		Map<String, Long> responseMapForQuarterBased = new LinkedHashMap<>();
		Map<String, Map<String, Date>> quarterDates = quarterwiseDate();

		for (Map.Entry<String, Map<String, Date>> entry : quarterDates.entrySet()) {
			Query query = new Query();

			Date startDate = entry.getValue().get("startDate");
			Date endDate = entry.getValue().get("endDate");

			ZoneId zoneId = ZoneId.of("UTC");

			LocalDateTime startLocalDateTime = convertDateToLocalDateTime(startDate, zoneId).withHour(0).withMinute(0)
					.withSecond(0);

			LocalDateTime endLocalDateTime = convertDateToLocalDateTime(endDate, zoneId).withHour(23).withMinute(59)
					.withSecond(59);
			Date startQueryDate = Date.from(startLocalDateTime.atZone(zoneId).toInstant());
			Date endQueryDate = Date.from(endLocalDateTime.atZone(zoneId).toInstant());

			query.addCriteria(Criteria.where("questionResponse").elemMatch(Criteria.where("_id").in(serviceQuestionId))
					.and("createdDate").gte(startQueryDate).lte(endQueryDate).and("isActive").is(true)
					.and("caseIdStatus").nin("Draft"));

			if (casesRaisedRequest.getCaseStatusFilter() != null
					&& !casesRaisedRequest.getCaseStatusFilter().isEmpty()) {
				query.addCriteria(Criteria.where("caseStatus.status").in(casesRaisedRequest.getCaseStatusFilter()));
			}

			long count = mongoTemplate.count(query, CaseSetForService.class);

			responseMapForQuarterBased.put(entry.getKey(), count);
		}

		return responseMapForQuarterBased;
	}

	private static LocalDateTime convertDateToLocalDateTime(Date date, ZoneId zoneId) {
		return date.toInstant().atZone(zoneId).toLocalDateTime();
	}

	private List<CasesOptionResponseDetails> getCountForDependentEachOption(ServiceQuestions serviceQuestion,
			CasesRaisedRequest casesRaisedRequest) throws ParseException {

		List<String> commonIdentifierList = Arrays.asList("Recipient of care", "Community Volunteer level",
				"Community level", "Facility Level", "Name of consumable", "Cash Transfer",
				"Enrollment of patients on NHIF", "Safety Net Programs", "Staffing", "Quality of care",
				"Where Gender based violence?", "Gender based violence action taken",
				"Discrimination/Stigmatization action taken", "Gender Based Violence", "Discrimination/Stigmatization",
				"Neglect", "Where Neglect", "Neglect action taken", "Sexual Reproductive Health Rights",
				"Where Discrimination/Stigmatization");

		Map<String, Map<String, Date>> quarterDates = quarterwiseDate();
		List<CasesOptionResponseDetails> responseList = new ArrayList<>();
		Map<String, CasesOptionResponseDetails> responseMap = new LinkedHashMap<>();
		String chartType;
		Query query = new Query();
		if (serviceQuestion.getServiceId() == 455) {
			query = new Query(new Criteria().orOperator(
					Criteria.where("commonIdentifier").in(commonIdentifierList).and("questionId")
							.is(serviceQuestion.getServiceQuestionId()).and("isActive").is(true),
					Criteria.where("_id").in(911)));
		} else {
			query = new Query(Criteria.where("commonIdentifier").in(commonIdentifierList).and("questionId")
					.is(serviceQuestion.getServiceQuestionId()).and("isActive").is(true));

		}

		List<ServiceDependentQuestions> serviceDependentQuestionsList = mongoTemplate.find(query,
				ServiceDependentQuestions.class);

		Query dependentQuery = new Query();
		Map<String, List<Long>> commonIdentifierQueMap = serviceDependentQuestionsList.stream()
				.collect(Collectors.groupingBy(ServiceDependentQuestions::getCommonIdentifier,
						Collectors.mapping(ServiceDependentQuestions::getId, Collectors.toList())));

		Map<String, Map<String, String>> commIdentifierOptionMap = serviceDependentQuestionsList.stream()
				.filter(option -> option.getOptionMap() != null && !option.getOptionMap().isEmpty())
				.collect(Collectors.toMap(ServiceDependentQuestions::getCommonIdentifier,
						ServiceDependentQuestions::getOptionMap, (existingValue, newValue) -> existingValue));

		for (Map.Entry<String, Map<String, Date>> entry : quarterDates.entrySet()) {
			String quarterName = entry.getKey();
			Date startDate = entry.getValue().get("startDate");
			Date endDate = entry.getValue().get("endDate");

			for (String commonIdentifier : commonIdentifierQueMap.keySet()) {
				CasesOptionResponseDetails casesResponseDetails = responseMap.getOrDefault(commonIdentifier,
						new CasesOptionResponseDetails());
				if (commonIdentifier.equalsIgnoreCase("Facility Level")
						|| commonIdentifier.equalsIgnoreCase("Sexual Reproductive Health Rights")
						|| commonIdentifier.equalsIgnoreCase("Discrimination/Stigmatization")
						|| commonIdentifier.equalsIgnoreCase("Neglect")
						|| commonIdentifier.equalsIgnoreCase("Where Neglect")
						|| commonIdentifier.equalsIgnoreCase("Neglect action taken")
						|| commonIdentifier.equalsIgnoreCase("Where Discrimination/Stigmatization")
						|| commonIdentifier.equalsIgnoreCase("Discrimination/Stigmatization action taken")) {
					casesResponseDetails.setName(commonIdentifier + " cases Reported over Time");
					chartType = "barChart";
					casesResponseDetails.setChartType(chartType);
					Map<String, String> optionMap = commIdentifierOptionMap.get(commonIdentifier);
					for (String optionKey : optionMap.keySet()) {
						dependentQuery = new Query();
						dependentQuery
								.addCriteria(new Criteria().orOperator(
										Criteria.where("questionResponse.dependentQuestionResponse")
												.elemMatch(Criteria.where("_id")
														.in(commonIdentifierQueMap.get(commonIdentifier))
														.and("response.value").is(optionKey)),
										Criteria.where(
												"questionResponse.dependentQuestionResponse.dependentQuestionResponse")
												.elemMatch(Criteria.where("_id")
														.in(commonIdentifierQueMap.get(commonIdentifier))
														.and("response.value").is(optionKey)),
										Criteria.where(
												"questionResponse.dependentQuestionResponse.dependentQuestionResponse.dependentQuestionResponse")
												.elemMatch(Criteria.where("_id")
														.in(commonIdentifierQueMap.get(commonIdentifier))
														.and("response.value").is(optionKey))))
								.addCriteria(Criteria.where("isActive").is(true))
								.addCriteria(Criteria.where("caseIdStatus").nin("Draft"))
								.addCriteria(Criteria.where("communityId").is(casesRaisedRequest.getCommunityId()));

						long count = mongoTemplate.count(dependentQuery, CaseSetForService.class);
						casesResponseDetails.getOptionCounts().put(optionMap.get(optionKey), count);

					}
				} else {
					chartType = "trendLine";

					casesResponseDetails.setName(commonIdentifier + " cases Reported over Time");
					casesResponseDetails.getOptionCounts().putIfAbsent(quarterName, 0L);
					casesResponseDetails.setChartType(chartType);
					ZoneId zoneId = ZoneId.of("UTC");

					LocalDateTime startLocalDateTime = convertDateToLocalDateTime(startDate, zoneId).withHour(0)
							.withMinute(0).withSecond(0);

					LocalDateTime endLocalDateTime = convertDateToLocalDateTime(endDate, zoneId).withHour(23)
							.withMinute(59).withSecond(59);
					startDate = Date.from(startLocalDateTime.atZone(zoneId).toInstant());
					endDate = Date.from(endLocalDateTime.atZone(zoneId).toInstant());
					dependentQuery = new Query();

					List<Long> list = commonIdentifierQueMap.get(commonIdentifier);
					if (commonIdentifier.equalsIgnoreCase("Gender based violence action taken")) {
						list.add(1009L);
						dependentQuery.addCriteria(new Criteria().orOperator(
								Criteria.where("questionResponse.dependentQuestionResponse")
										.elemMatch(Criteria.where("_id").in(list)),
								Criteria.where("questionResponse.dependentQuestionResponse.dependentQuestionResponse")
										.elemMatch(Criteria.where("_id").in(list)),
								Criteria.where(
										"questionResponse.dependentQuestionResponse.dependentQuestionResponse.dependentQuestionResponse")
										.elemMatch(Criteria.where("_id").in(list))))
								.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate))
								.addCriteria(Criteria.where("isActive").is(true))
								.addCriteria(Criteria.where("caseIdStatus").nin("Draft"))
								.addCriteria(Criteria.where("communityId").is(casesRaisedRequest.getCommunityId()));
					} else {
						dependentQuery.addCriteria(new Criteria().orOperator(
								Criteria.where("questionResponse.dependentQuestionResponse")
										.elemMatch(Criteria.where("_id").in(list)),
								Criteria.where("questionResponse.dependentQuestionResponse.dependentQuestionResponse")
										.elemMatch(Criteria.where("_id").in(list)),
								Criteria.where(
										"questionResponse.dependentQuestionResponse.dependentQuestionResponse.dependentQuestionResponse")
										.elemMatch(Criteria.where("_id").in(list))))
								.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate))
								.addCriteria(Criteria.where("isActive").is(true))
								.addCriteria(Criteria.where("caseIdStatus").nin("Draft"))
								.addCriteria(Criteria.where("communityId").is(casesRaisedRequest.getCommunityId()));
					}

					if (casesRaisedRequest.getCaseStatusFilter() != null
							&& !casesRaisedRequest.getCaseStatusFilter().isEmpty()) {
						dependentQuery.addCriteria(
								Criteria.where("caseStatus.status").in(casesRaisedRequest.getCaseStatusFilter()));
					}

					long count = mongoTemplate.count(dependentQuery, CaseSetForService.class);
					casesResponseDetails.getOptionCounts().put(quarterName, count);
				}
				responseMap.put(commonIdentifier, casesResponseDetails);
			}

		}

		responseList.addAll(responseMap.values());

		return responseList;
	}

	public Map<String, Map<String, Date>> quarterwiseDate() throws ParseException {
		Map<String, String> quarterMap = new LinkedHashMap<>();
		quarterMap.put("03", "Jan-Mar");
		quarterMap.put("06", "Apr-Jun");
		quarterMap.put("09", "Jul-Sep");
		quarterMap.put("12", "Oct-Dec");

		Map<String, String> last4Quarters = getQuarter(new Date());
		Map<String, Map<String, Date>> quarterDates = new LinkedHashMap<>();

		DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

		for (Map.Entry<String, String> entry : last4Quarters.entrySet()) {
			LocalDate toDate;
			if (entry.getKey().equalsIgnoreCase("04") || entry.getKey().equalsIgnoreCase("06")
					|| entry.getKey().equalsIgnoreCase("09") || entry.getKey().equalsIgnoreCase("11")) {
				toDate = LocalDate.parse(entry.getValue() + "-" + entry.getKey() + "-30").plusDays(1);
			} else {
				toDate = LocalDate.parse(entry.getValue() + "-" + entry.getKey() + "-31").plusDays(1);
			}

			LocalDate fromDateTemp = LocalDate.parse(entry.getValue() + "-" + entry.getKey() + "-01");
			LocalDate fromDate = fromDateTemp.minusMonths(2).plusDays(1);

			Date startDate = dateFormat.parse(fromDate.format(dateTimeFormat));
			Date endDate = dateFormat.parse(toDate.format(dateTimeFormat));

			Map<String, Date> dateRange = new HashMap<>();
			dateRange.put("startDate", startDate);
			dateRange.put("endDate", endDate);
			quarterDates.put("Q" + (Long.parseLong(entry.getKey()) / 3) + "-" + entry.getValue(), dateRange);
		}

		return quarterDates;
	}

	public Map<String, Long> caseResolvedCommoditiesCount(Long serviceId, String communityId) throws ParseException {
		Map<String, Long> responseMapForQuarterBased = new LinkedHashMap<>();
		Map<String, Map<String, Date>> quarterDates = quarterwiseDate();

		for (Map.Entry<String, Map<String, Date>> entry : quarterDates.entrySet()) {
			Date startDate = entry.getValue().get("startDate");
			Date endDate = entry.getValue().get("endDate");
			ZoneId zoneId = ZoneId.of("UTC");

			LocalDateTime startLocalDateTime = convertDateToLocalDateTime(startDate, zoneId).withHour(0).withMinute(0)
					.withSecond(0);

			LocalDateTime endLocalDateTime = convertDateToLocalDateTime(endDate, zoneId).withHour(23).withMinute(59)
					.withSecond(59);
			startDate = Date.from(startLocalDateTime.atZone(zoneId).toInstant());
			endDate = Date.from(endLocalDateTime.atZone(zoneId).toInstant());
			Query query = new Query();
			query.addCriteria(Criteria.where("serviceId").is(serviceId).and("communityId").is(communityId)
					.and("caseStatus.status").is("Resolved").and("createdDate").gte(startDate).lte(endDate)
					.and("isActive").is(true).and("caseIdStatus").nin("Draft"));
			long count = mongoTemplate.count(query, CaseSetForService.class);

			responseMapForQuarterBased.put(entry.getKey(), count);
		}
		return responseMapForQuarterBased;
	}

	@Override
	public List<CasesCountDetails> casesCountBasedOnStatus(CasesRaisedRequest casesRaisedRequest, UserDTO userDTO)
			throws ParseException {
		if (casesRaisedRequest.getServiceId() != 455L) {
			return null;
		}

		List<String> caseStatusFilter = casesRaisedRequest.getCaseStatusFilter();
		Map<String, Map<String, Long>> responseMapForQuarterBased = new LinkedHashMap<>();
		Map<String, Map<String, Date>> quarterDates = quarterwiseDate();

		for (Map.Entry<String, Map<String, Date>> entry : quarterDates.entrySet()) {
			Date startDate = entry.getValue().get("startDate");
			Date endDate = entry.getValue().get("endDate");
			ZoneId zoneId = ZoneId.of("UTC");

			LocalDateTime startLocalDateTime = convertDateToLocalDateTime(startDate, zoneId).withHour(0).withMinute(0)
					.withSecond(0);

			LocalDateTime endLocalDateTime = convertDateToLocalDateTime(endDate, zoneId).withHour(23).withMinute(59)
					.withSecond(59);
			startDate = Date.from(startLocalDateTime.atZone(zoneId).toInstant());
			endDate = Date.from(endLocalDateTime.atZone(zoneId).toInstant());

			Map<String, Long> counts = new HashMap<>();

			if (caseStatusFilter.contains("Open")) {
				Query openQuery = new Query();
				openQuery.addCriteria(Criteria.where("serviceId").is(casesRaisedRequest.getServiceId())
						.and("communityId").is(casesRaisedRequest.getCommunityId()).and("caseStatus.status").is("Open")
						.and("createdDate").gte(startDate).lte(endDate).and("isActive").is(true).and("caseIdStatus")
						.nin("Draft"));
				long openCount = mongoTemplate.count(openQuery, CaseSetForService.class);
				counts.put("Open", openCount);
			}

			if (caseStatusFilter.contains("Resolved")) {
				Query resolvedQuery = new Query();
				resolvedQuery.addCriteria(Criteria.where("serviceId").is(casesRaisedRequest.getServiceId())
						.and("communityId").is(casesRaisedRequest.getCommunityId()).and("caseStatus.status")
						.is("Resolved").and("isActive").is(true).and("createdDate").gte(startDate).lte(endDate)
						.and("caseIdStatus").nin("Draft"));
				long resolvedCount = mongoTemplate.count(resolvedQuery, CaseSetForService.class);
				counts.put("Resolved", resolvedCount);
			}

			Query totalQuery = new Query();
			totalQuery.addCriteria(Criteria.where("serviceId").is(casesRaisedRequest.getServiceId()).and("communityId")
					.is(casesRaisedRequest.getCommunityId()).and("createdDate").gte(startDate).lte(endDate)
					.and("isActive").is(true).and("caseIdStatus").nin("Draft"));
			long totalCount = mongoTemplate.count(totalQuery, CaseSetForService.class);
			counts.put("Total", totalCount);

			responseMapForQuarterBased.put(entry.getKey(), counts);
		}

		return convertToCasesCountDetails(responseMapForQuarterBased);
	}

	private List<CasesCountDetails> convertToCasesCountDetails(
			Map<String, Map<String, Long>> responseMapForQuarterBased) {
		List<CasesCountDetails> casesCountDetailsList = new ArrayList<>();
		for (Map.Entry<String, Map<String, Long>> entry : responseMapForQuarterBased.entrySet()) {
			String quarter = entry.getKey();
			Map<String, Long> counts = entry.getValue();
			CasesCountDetails details = new CasesCountDetails();
			details.setQuarter(quarter);
			details.setOpenCount(counts.getOrDefault("Open", 0L));
			details.setResolvedCount(counts.getOrDefault("Resolved", 0L));
			details.setTotalCount(counts.getOrDefault("Total", 0L));
			casesCountDetailsList.add(details);
		}
		return casesCountDetailsList;
	}

	@Override
	public Map<String, Map<String, Long>> casesReportedUnderHumanRights(HumanRightsCasesRequest casesRaisedRequest,
			UserDTO userDTO) {

		if (casesRaisedRequest.getServiceId() != 458L) {
			return null;
		}
		List<String> commonIdentifierList = Arrays.asList("Gender Based Violence", "Rape cases",
				"Discrimination/Stigmatization", "PLHIV cases", "Neglect", "Who is the Perpetrator");

		Map<String, String> linkage = new LinkedHashMap<>();
		linkage.put("Gender Based Violence", "Rape cases");
		linkage.put("Discrimination/Stigmatization", "PLHIV cases");
		linkage.put("Neglect", "Who is the Perpetrator");

		Query query = new Query(Criteria.where("commonIdentifier").in(commonIdentifierList).and("isActive").is(true));
		List<ServiceDependentQuestions> serviceDependentQuestionsList = mongoTemplate.find(query,
				ServiceDependentQuestions.class);

		Map<String, List<Long>> commonIdentifierQueMap = serviceDependentQuestionsList.stream()
				.collect(Collectors.groupingBy(ServiceDependentQuestions::getCommonIdentifier,
						Collectors.mapping(ServiceDependentQuestions::getId, Collectors.toList())));

		Map<String, Map<String, String>> commIdentifierOptionMap = serviceDependentQuestionsList.stream()
				.filter(option -> option.getOptionMap() != null && !option.getOptionMap().isEmpty())
				.collect(Collectors.toMap(ServiceDependentQuestions::getCommonIdentifier,
						ServiceDependentQuestions::getOptionMap, (existingValue, newValue) -> existingValue));

		Map<String, Map<String, Long>> resultMap = new LinkedHashMap<>();

		for (String commonIdentifier : linkage.keySet()) {

			Map<String, String> optionMap = commIdentifierOptionMap.get(commonIdentifier);

			for (String optionKey : optionMap.keySet()) {

				Criteria baseCriteria = Criteria.where("questionResponse.dependentQuestionResponse")
						.elemMatch(Criteria.where("_id").in(commonIdentifierQueMap.get(commonIdentifier))
								.and("response.value").is(optionKey));

				Map<String, String> dependentOptionMap = commIdentifierOptionMap.get(linkage.get(commonIdentifier));

				Map<String, Long> optionCountMap = resultMap.getOrDefault(optionMap.get(optionKey),
						new LinkedHashMap<>());

				for (String dependentOptionKey : dependentOptionMap.keySet()) {

					Criteria andOperator = Criteria
							.where("questionResponse.dependentQuestionResponse.dependentQuestionResponse").elemMatch(
									Criteria.where("_id").in(commonIdentifierQueMap.get(linkage.get(commonIdentifier)))
											.and("response.value").is(dependentOptionKey));

					Criteria finalCriteria = new Criteria().andOperator(baseCriteria, andOperator);
					Query dependentQuery = new Query(finalCriteria);
					dependentQuery.addCriteria(Criteria.where("isActive").is(true).and("caseIdStatus").nin("Draft")
							.and("communityId").is(casesRaisedRequest.getCommunityId()));

					long totalCount = mongoTemplate.count(dependentQuery, CaseSetForService.class);

					optionCountMap.merge(dependentOptionMap.get(dependentOptionKey), totalCount, Long::sum);
				}

				resultMap.put(optionMap.get(optionKey), optionCountMap);
			}
		}

		return resultMap;
	}
	
	
	@Override
	public Map<String,Long> getAssistedAndNormalUserCaseCounts(
			OpenDashboardRequest openDashboardRequest) {
		Map<String,Long> response = new HashMap<>();
		if (openDashboardRequest.isOldFilter())
			checkforFilter(openDashboardRequest);
		else
			getRegistrationFilterUserIds(openDashboardRequest);
		
		if (openDashboardRequest.getPeriodType() != null)
			getDateRange(openDashboardRequest);

		Criteria baseCriteria = Criteria.where("communityId").is(openDashboardRequest.getCommunityId()).and("isActive")
				.is(true).and("caseIdStatus").ne("Draft");

		if (openDashboardRequest.getGlobalFilters() != null
				&& openDashboardRequest.getGlobalFilters().getDateFilter() != null
				&& openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null
				&& openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
			baseCriteria = baseCriteria.and("createdDate")
					.gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
					.lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo());
		}

		if (openDashboardRequest.isCheckFilter()) {
			baseCriteria = baseCriteria.and("userId").in(openDashboardRequest.getFilteredUser());
		}

		Criteria assistedCriteria = new Criteria().andOperator(baseCriteria, Criteria.where("healthWorkerId").ne(null));
		Query assistedQuery = new Query(assistedCriteria);
		//applyServiceFilterForFacility(openDashboardRequest.getGlobalFilters(),assistedQuery);
		createQueryForFacilityFilter(openDashboardRequest.getGlobalFilters(),assistedQuery);
		long assistedCount = mongoTemplate.count(assistedQuery, CaseSetForService.class);
		response.put("Peer Monitors",assistedCount);
		Criteria normalCriteria = new Criteria().andOperator(baseCriteria, Criteria.where("healthWorkerId").is(null));
		Query normalQuery = new Query(normalCriteria);
		//applyServiceFilterForFacility(openDashboardRequest.getGlobalFilters(),normalQuery);
		createQueryForFacilityFilter(openDashboardRequest.getGlobalFilters(),normalQuery);
		long normalCount = mongoTemplate.count(normalQuery, CaseSetForService.class);
		response.put("Others",normalCount);
		//return new GetAssistedAndNormalcasesCountResponse(assistedCount, normalCount);
		return response;
	}
	
	//Latest FIlyter Logic
	public Query createQueryForFacilityFilter(GlobalFilters globalFilters, Query query)
	{
		List<Criteria> criteriaList = new ArrayList<>();
		caseSetServiceImpl.applyServiceFilterForFacility(globalFilters,criteriaList,true);
		if (!criteriaList.isEmpty()) {
			 query.addCriteria(criteriaList.get(0));
		}
		if (globalFilters != null && globalFilters.getProjectIds() != null && !globalFilters.getProjectIds().isEmpty()) {
			query.addCriteria(Criteria.where("projectIds").in(globalFilters.getProjectIds()));
		}
		return query;
	}

	@Override
	public Map<String, Map<String, Integer>> getCasesByThematicArea(OpenDashboardRequest openDashboardRequest) {

	    List<String> commonIdentifierList = Arrays.asList("Thematic area", "Compliment");
	    String regexPattern = commonIdentifierList.stream()
	    	    .map(Pattern::quote) // Safely escape each string
	    	    .collect(Collectors.joining("|"));
	    //Query query = new Query(Criteria.where("commonIdentifier").regex(commonIdentifierList).and("isActive").is(true).and("languageId").in(1));
	    Query query = new Query(
	    	    Criteria.where("commonIdentifier").regex(regexPattern, "i") // "i" for case-insensitive
	    	    .and("isActive").is(true)
	    	    .and("languageId").is(1)
	    	);
	    List<ServiceQuestions> serviceQuestionsList = mongoTemplate.find(query, ServiceQuestions.class);

	    Map<Long, Map<String, String>> questionIdToOptionMap = new HashMap<>();
	    Map<String, Long> identifierToQuestionId = new HashMap<>();

	    for (ServiceQuestions question : serviceQuestionsList) {
	        questionIdToOptionMap.put(question.getServiceQuestionId(), question.getOptionMap());

	        String matchedKeyword = commonIdentifierList.stream()
	            .filter(keyword -> question.getCommonIdentifier().toLowerCase().contains(keyword.toLowerCase()))
	            .findFirst()
	            .orElse(null);

	        if (matchedKeyword != null) {
	            identifierToQuestionId.put(matchedKeyword, question.getServiceQuestionId());
	        }
	    }

	    Long feedbackQuestionId = identifierToQuestionId.get("Compliment");
	    Long reportQuestionId = identifierToQuestionId.get("Thematic area");

	    if (feedbackQuestionId == null || reportQuestionId == null) {
	        throw new RuntimeException("Required questions not found in database");
	    }
	    if (openDashboardRequest.isOldFilter())
			checkforFilter(openDashboardRequest);
		else
			getRegistrationFilterUserIds(openDashboardRequest);
	    Criteria baseCriteria = Criteria.where("communityId").is(openDashboardRequest.getCommunityId()).and("isActive").is(true);

	    if (openDashboardRequest.getGlobalFilters() != null
	            && openDashboardRequest.getGlobalFilters().getDateFilter() != null
	            && openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null
	            && openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
	        baseCriteria = baseCriteria.and("createdDate")
	                .gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
	                .lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo());
	    }

	    if (openDashboardRequest.isCheckFilter()) {
	        baseCriteria = baseCriteria.and("userId").in(openDashboardRequest.getFilteredUser());
	    }
	    
	    baseCriteria = baseCriteria.and("questionResponse._id").in(feedbackQuestionId, reportQuestionId);

	    Criteria finalCriteria = applyFacilityFilterForAggregation(baseCriteria,openDashboardRequest.getGlobalFilters(),
                null,
                 null) ;
	    Aggregation aggregation = Aggregation.newAggregation(
	    	    Aggregation.match(finalCriteria), // ✅ uses all filters
	    	    Aggregation.unwind("questionResponse"),
	    	    Aggregation.match(
	    	        Criteria.where("questionResponse._id").in(feedbackQuestionId, reportQuestionId)
	    	    ),
	    	    Aggregation.unwind("questionResponse.response.value"),
	    	    Aggregation.group("_id")
	    	        .push(
	    	            new BasicDBObject("questionId", "$questionResponse._id")
	    	                .append("responseValue", "$questionResponse.response.value")
	    	        ).as("responses"),
	    	    Aggregation.project()
	    	        .and(ConditionalOperators.ifNull("responses").then(Collections.emptyList())).as("responses")
	    	        .and(
	    	            ArrayOperators.Filter.filter("responses")
	    	                .as("item")
	    	                .by(ComparisonOperators.Eq.valueOf("$$item.questionId").equalToValue(feedbackQuestionId))
	    	        ).as("feedbacks")
	    	        .and(
	    	            ArrayOperators.Filter.filter("responses")
	    	                .as("item")
	    	                .by(ComparisonOperators.Eq.valueOf("$$item.questionId").equalToValue(reportQuestionId))
	    	        ).as("reports"),
	    	    Aggregation.project()
	    	        .and(ArrayOperators.ArrayElemAt.arrayOf("feedbacks.responseValue").elementAt(0)).as("feedbackValue")
	    	        .and(ArrayOperators.ArrayElemAt.arrayOf("reports.responseValue").elementAt(0)).as("reportValue")
	    	);

	    List<Document> results = mongoTemplate.aggregate(aggregation, "caseset_service", Document.class).getMappedResults();

	    Map<String, Map<String, Integer>> resultMap = new HashMap<>();

	    Map<String, String> feedbackOptions = questionIdToOptionMap.get(feedbackQuestionId);
	    Map<String, String> reportOptions = questionIdToOptionMap.get(reportQuestionId);

	    for (Document doc : results) {
	        String feedbackOption = doc.getString("feedbackValue");
	        String reportOption = doc.getString("reportValue");

	        String feedbackType = feedbackOptions.getOrDefault(feedbackOption, "Unknown");
	        String reportOn = reportOptions.getOrDefault(reportOption, "Unknown");

	        if ((!feedbackType.equals("Compliment") && !feedbackType.equals("Complaint")) 
	        	    || feedbackType.equals("Unknown") 
	        	    || reportOn.equals("Unknown")) {
	        	    continue;
	        	}

	        resultMap
	            .computeIfAbsent(feedbackType, k -> new HashMap<>())
	            .merge(reportOn, 1, Integer::sum);
	    }

	    return resultMap;
	}

	
	@Override
	public Map<String , Map<String, Map<String, Integer>>> getTableData(OpenDashboardRequest openDashboardRequest) {
		 Map<String , Map<String, Map<String, Integer>>> finalResponse = new HashMap<>();
	    Map<String, Map<String, Integer>> resultMap = new HashMap<>();

	    // Step 1: Build Criteria
	    Criteria baseCriteria = Criteria.where("communityId").is(openDashboardRequest.getCommunityId())
	                                    .and("isActive").is(true);

	    if (openDashboardRequest.isOldFilter())
	        checkforFilter(openDashboardRequest);
	    else
	        getRegistrationFilterUserIds(openDashboardRequest);

	    if (openDashboardRequest.getGlobalFilters() != null &&
	        openDashboardRequest.getGlobalFilters().getDateFilter() != null &&
	        openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null &&
	        openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
	        baseCriteria = baseCriteria.and("createdDate")
	                                   .gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
	                                   .lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo());
	    }

	    if (openDashboardRequest.isCheckFilter()) {
	        baseCriteria = baseCriteria.and("userId").in(openDashboardRequest.getFilteredUser());
	    }

	    // Step 2: Fetch dependent questions
	    Query query = new Query(
	        Criteria.where("commonIdentifier")
	                .regex(openDashboardRequest.getTableIdentifier(), "i")
	                .and("isActive").is(true)
	    );
	    List<ServiceDependentQuestions> tableQuestions = mongoTemplate.find(query, ServiceDependentQuestions.class);

	    // Organize by selectedOption and collect parent question IDs
	    Map<String, List<Long>> selectedOptionDependent = new HashMap<>();
	    Map<String, Map<String, String>> dependentOptionMap = new HashMap<>();
	    Set<Long> parentQuestionIds = new HashSet<>();
	    Set<String> titleLabel = new HashSet<>();
	    String finalTitle;
	    for (ServiceDependentQuestions question : tableQuestions) {
	        if (question.getSelectedOption() == null || question.getSelectedOption().isEmpty()) continue;

	        String optionKey = question.getSelectedOption().get(0).toString();
	        selectedOptionDependent.computeIfAbsent(optionKey, k -> new ArrayList<>()).add(question.getId());

	        dependentOptionMap.putIfAbsent(optionKey, question.getOptionMap());
	        parentQuestionIds.add(question.getDependentSubQuestionId());
	        if (question.getChartTitle() != null && !question.getChartTitle().trim().isEmpty()) {
	            titleLabel.add(question.getChartTitle());
	        }
	    }
	    
	    if (!titleLabel.isEmpty()) {
	        finalTitle = titleLabel.iterator().next();  // first string
	    } else {
	        finalTitle = "Put Chart Title";  // default fallback
	    }

	    // Step 3: Fetch parent optionMap to resolve top-level labels
	    Query parentQuery = new Query(
	        Criteria.where("communityId").is(openDashboardRequest.getCommunityId())
	                .and("isActive").is(true)
	                .and("subQuestionId").in(parentQuestionIds)
	                .and("languageId").is(1)
	    );
	    List<ServiceDependentQuestions> parentQuestions = mongoTemplate.find(parentQuery, ServiceDependentQuestions.class);

	    Map<String, String> parentOptionMap = parentQuestions.stream()
	        .flatMap(q -> q.getOptionMap().entrySet().stream())
	        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a));

	    // Step 4: Aggregation pipeline setup
	    final String RESPONSE_PATH = "casesQuestionsList.response";
	    final String QUESTION_ID_PATH = "casesQuestionsList.questionId";

	    for (Map.Entry<String, List<Long>> entry : selectedOptionDependent.entrySet()) {
	        String optionKey = entry.getKey();
	        List<Long> questionIds = entry.getValue();
	        Map<String, String> labelMap = dependentOptionMap.get(optionKey);
	        String parentLabel = parentOptionMap.getOrDefault(optionKey, optionKey);

	        // Apply facility filter using reusable method
	        Criteria finalCriteria = applyFacilityFilterForAggregation(
	            baseCriteria, 
	            openDashboardRequest.getGlobalFilters(),QUESTION_ID_PATH,RESPONSE_PATH
	        );

	        // Build aggregation with updated criteria
	        Aggregation aggregation = Aggregation.newAggregation(
	            match(finalCriteria),
	            unwind("casesQuestionsList"),
	            match(Criteria.where(QUESTION_ID_PATH).in(questionIds)),
	            unwind(RESPONSE_PATH),
	            group(RESPONSE_PATH).count().as("count"),
	            project("count").and("_id").as("option")
	        );
	        // Build aggregation
//	        Aggregation aggregation = Aggregation.newAggregation(
//	            match(baseCriteria),
//	            unwind("casesQuestionsList"),
//	            match(Criteria.where(QUESTION_ID_PATH).in(questionIds)),
//	            unwind(RESPONSE_PATH),
//	            group(RESPONSE_PATH).count().as("count"),
//	            project("count").and("_id").as("option")
//	        );

	        AggregationResults<Document> results = mongoTemplate.aggregate(aggregation, "casesAggregatedData", Document.class);

	        // Step 5: Initialize map with 0 counts
	        Map<String, Integer> optionCountMap = labelMap.values().stream()
	            .collect(Collectors.toMap(label -> label, label -> 0, (a, b) -> b, LinkedHashMap::new));

	        // Step 6: Populate actual counts
	        for (Document doc : results) {
	            String optionCode = doc.getString("option");
	            int count = doc.getInteger("count", 0);
	            String label = labelMap.getOrDefault(optionCode, optionCode);
	            optionCountMap.put(label, count);
	        }

	        resultMap.put(parentLabel, optionCountMap);
	    }
	    //finalResponse.put(!titleLabel.isEmpty()? titleLabel.toString() : "Put Title",resultMap);
	    finalResponse.put(finalTitle, resultMap);
	    return finalResponse;
	}
	
	
	/**
	 * Applies serviceFilterforFacility to aggregation criteria with custom field paths
	 * This overloaded method allows custom field paths for different use cases
	 * 
	 * @param baseCriteria - Base criteria to combine with
	 * @param globalFilters - Global filters containing serviceFilterforFacility
	 * @param isDashboardV2 - Flag to check if DashboardV2 is enabled
	 * @param questionIdPath - Path to question ID field (e.g., "casesQuestionsList.questionId")
	 * @param responsePath - Path to response field (e.g., "casesQuestionsList.response")
	 * @return Combined criteria with facility filter applied
	 */
	public Criteria applyFacilityFilterForAggregation(Criteria baseCriteria,
	                                                  GlobalFilters globalFilters,
	                                                  String questionIdPath,
	                                                  String responsePath) {
	    try {
	        if (globalFilters != null && globalFilters.getProjectIds() != null
	                && !globalFilters.getProjectIds().isEmpty()) {
	            baseCriteria = baseCriteria.and("projectIds").in(globalFilters.getProjectIds());
	        }

	        // Check if globalFilters and serviceFilterforFacility exist
	        if (globalFilters == null 
	                || globalFilters.getServiceFilterforFacility() == null 
	                || globalFilters.getServiceFilterforFacility().isEmpty()) {
	            logger.debug("ServiceFilterforFacility is null or empty, skipping filter");
	            return baseCriteria;
	        }
	        
	        Map<String, CountyOptionRequest> serviceFilterMap = globalFilters.getServiceFilterforFacility();
	        Criteria facilityCriteria = null;
	        String appliedFilterType = null;
	     
	        
	        // Priority 1: Facility
	        if (serviceFilterMap.containsKey("facility") 
	                && isValidCountyOptionRequest(serviceFilterMap.get("facility"))) {
	        	CountyOptionRequest facilityFilter = serviceFilterMap.get("facility");
	        	if(questionIdPath==null && responsePath==null)
	        	{
	        		facilityCriteria =Criteria.where("questionResponse.dependentQuestionResponse.dependentQuestionResponse").elemMatch(Criteria.where("_id")
							.in(facilityFilter.getQuestionIds())
							.and("response.value").in(facilityFilter.getSelectedOption())); 
	        	}
	        	else
	        	{
	        		facilityCriteria =Criteria.where("casesQuestionsList").elemMatch(Criteria.where("questionId")
							.in(facilityFilter.getQuestionIds())
							.and("response").in(facilityFilter.getSelectedOption()));
	        	}
	            appliedFilterType = "Facility";
	        }
	        // Priority 2: SubCounty
	        else if (serviceFilterMap.containsKey("subCounty") 
	                && isValidCountyOptionRequest(serviceFilterMap.get("subCounty"))) {
	        	CountyOptionRequest subCountyFilter = serviceFilterMap.get("subCounty");
	        	if(questionIdPath==null && responsePath==null)
	        	{
	        		facilityCriteria =Criteria.where("questionResponse.dependentQuestionResponse").elemMatch(Criteria.where("_id")
							.in(subCountyFilter.getQuestionIds())
							.and("response.value").in(subCountyFilter.getSelectedOption())); 
	        	}
	        	else
	        	{
	        		facilityCriteria =Criteria.where("casesQuestionsList").elemMatch(Criteria.where("questionId")
							.in(subCountyFilter.getQuestionIds())
							.and("response").in(subCountyFilter.getSelectedOption()));
	        	}
	        	
	        	
	            appliedFilterType = "SubCounty";
	        }
	        // Priority 3: County
	        else if (serviceFilterMap.containsKey("county") 
	                && isValidCountyOptionRequest(serviceFilterMap.get("county"))) {
	        	 CountyOptionRequest countyFilter = serviceFilterMap.get("county");
	        	if(questionIdPath==null && responsePath==null)
	        	{
	        		facilityCriteria =Criteria.where("questionResponse").elemMatch(Criteria.where("_id")
							.in(countyFilter.getQuestionIds())
							.and("response.value").in(countyFilter.getSelectedOption())); 
	        	}
	        	else
	        	{
	        		facilityCriteria =Criteria.where("casesQuestionsList").elemMatch(Criteria.where("questionId")
							.in(countyFilter.getQuestionIds())
							.and("response").in(countyFilter.getSelectedOption()));
	        	}
	            appliedFilterType = "County";
	        }
	        
	        // Combine with base criteria if facility criteria exists
	        if (facilityCriteria != null) {
	            logger.info("Applied {} filter in aggregation", appliedFilterType);
	            return new Criteria().andOperator(baseCriteria, facilityCriteria);
	        }
	        
	        return baseCriteria;
	        
	    } catch (Exception e) {
	        logger.error("Error while applying facility filter in aggregation: {}", e.getMessage(), e);
	        return baseCriteria;
	    }
	}
	
	private boolean isValidCountyOptionRequest(CountyOptionRequest filter) {
	    return filter != null 
	        && filter.getQuestionIds() != null 
	        && !filter.getQuestionIds().isEmpty()
	        && filter.getSelectedOption() != null
	        && !filter.getSelectedOption().isEmpty();
	}
	
	
	@Override
	public Map<String, Map<String, Map<String, Integer>>> getTBStackedBarChartData(OpenDashboardRequest openDashboardRequest) {
	    Map<String, Map<String, Map<String, Integer>>> finalResult = new LinkedHashMap<>();
	    // Step 1: Build Criteria
	    Criteria baseCriteria = Criteria.where("communityId").is(openDashboardRequest.getCommunityId())
	                                    .and("isActive").is(true);
	    final String RESPONSE_PATH = "casesQuestionsList.response";
	    final String QUESTION_ID_PATH = "casesQuestionsList.questionId";
	    if (openDashboardRequest.isOldFilter())
	        checkforFilter(openDashboardRequest);
	    else
	        getRegistrationFilterUserIds(openDashboardRequest);

	    if (openDashboardRequest.getGlobalFilters() != null &&
	        openDashboardRequest.getGlobalFilters().getDateFilter() != null &&
	        openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null &&
	        openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
	        baseCriteria = baseCriteria.and("createdDate")
	                                   .gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
	                                   .lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo());
	    }

	    if (openDashboardRequest.isCheckFilter()) {
	        baseCriteria = baseCriteria.and("userId").in(openDashboardRequest.getFilteredUser());
	    }
	    Long targetLanguageId = openDashboardRequest.getLanguageId(); // Set your language filter

	    // Step 1: Fetch dependent questions
	    Query serviceDependentQuestions = new Query();
	    serviceDependentQuestions.addCriteria(Criteria.where("commonIdentifier").regex("TB_stackedbarchart_"));
	    List<ServiceDependentQuestions> dependentQuestionDoc = mongoTemplate.find(serviceDependentQuestions, ServiceDependentQuestions.class, "service_dependent_questions");

	    // Step 2: Split commonIdentifier by comma and map each identifier to its document
	    Map<String, ServiceDependentQuestions> identifierMap = new HashMap<>();
	    for (ServiceDependentQuestions question : dependentQuestionDoc) {
	        String commonIdentifier = question.getCommonIdentifier();
	        if (commonIdentifier == null) continue;

	        String[] ids = commonIdentifier.split(",");
	        for (String id : ids) {
	            String trimmed = id.trim();
	            identifierMap.put(trimmed, question);
	        }
	    }

	    // Step 3: Group by numeric suffix (e.g., _1, _2)
	    Map<String, List<ServiceDependentQuestions>> groupedBySuffix = new HashMap<>();
	    for (String identifier : identifierMap.keySet()) {
	        String suffix = identifier.replaceAll(".*?(\\d+)$", "$1");
	        groupedBySuffix.computeIfAbsent(suffix, k -> new ArrayList<>()).add(identifierMap.get(identifier));
	    }

	    // Step 4: Process each suffix group
	    for (Map.Entry<String, List<ServiceDependentQuestions>> entry : groupedBySuffix.entrySet()) {
	        String suffix = entry.getKey();
	        List<ServiceDependentQuestions> docs = entry.getValue();

	        List<Long> whereIds = docs.stream()
	                .filter(d -> d.getCommonIdentifier() != null && d.getCommonIdentifier().contains("_where"))
	                .map(d -> d.getId())
	                .toList();

//	        List<Long> whereIds = docs.stream()
//	                .filter(d -> d.getCommonIdentifier() != null
//	                        && d.getCommonIdentifier().contains("_where"))
//	                .map(d -> {
//	                    Number id = d.get("_id", Number.class);  // Safe for Integer & Long
//	                    return id.longValue();                   // Convert safely
//	                })
//	                .toList();
	        
	        List<Long> issueIds = docs.stream()
	                .filter(d -> d.getCommonIdentifier() != null && d.getCommonIdentifier().contains("_issue"))
	                .map(d -> d.getId())
	                .toList();
	        
//	        List<Long> issueIds = docs.stream()
//	                .filter(d -> d.getString("commonIdentifier") != null
//	                        && d.getString("commonIdentifier").contains("_issue"))
//	                .map(d -> {
//	                    Number id = d.get("_id", Number.class);  // Safe for Integer & Long
//	                    return id.longValue();                   // Convert safely
//	                })
//	                .toList();

	        if (whereIds.isEmpty() || issueIds.isEmpty()) continue;

	        // Step 5: Get all option keys and build label maps
	        Set<String> whereOptionKeys = new HashSet<>();
	        Set<String> issueOptionKeys = new HashSet<>();
	        Map<String, String> whereOptionKeyToLabel = new HashMap<>();
	        Map<String, String> issueOptionKeyToLabel = new HashMap<>();

	        for (ServiceDependentQuestions d : docs) {
	            String id = d.getCommonIdentifier();
	            if (id == null) continue;

	            Long langId = d.getLanguageId();
	            Map<String, String> optionMap = d.getOptionMap();
	            if (optionMap == null) continue;

	            if (id.contains("_where")) {
	                whereOptionKeys.addAll(optionMap.keySet());
	                if (langId != null && langId.equals(targetLanguageId)) {
	                    whereOptionKeyToLabel.putAll(optionMap);
	                }
	            } else if (id.contains("_issue")) {
	                issueOptionKeys.addAll(optionMap.keySet());
	                if (langId != null && langId.equals(targetLanguageId)) {
	                    issueOptionKeyToLabel.putAll(optionMap);
	                }
	            }
	        }

	        // Step 6: Aggregation pipeline
	        MatchOperation matchOperation = Aggregation.match(
	                new Criteria().andOperator(
	                        Criteria.where("casesQuestionsList.questionId").in(whereIds),
	                        Criteria.where("casesQuestionsList.questionId").in(issueIds)
	                )
	        );

	        ProjectionOperation projectOperation = Aggregation.project()
	                .and("casesQuestionsList").as("questions");

	        AddFieldsOperation separateFields = AddFieldsOperation.builder()
	                .addFieldWithValue("whereAnswers",
	                        new Document("$filter", new Document("input", "$questions")
	                                .append("as", "q")
	                                .append("cond", new Document("$in", Arrays.asList("$$q.questionId", whereIds)))
	                        ))
	                .addFieldWithValue("issueAnswers",
	                        new Document("$filter", new Document("input", "$questions")
	                                .append("as", "q")
	                                .append("cond", new Document("$in", Arrays.asList("$$q.questionId", issueIds)))
	                        ))
	                .build();

	        UnwindOperation unwindWhere = Aggregation.unwind("whereAnswers");
	        UnwindOperation unwindIssue = Aggregation.unwind("issueAnswers");

	        AddFieldsOperation aliasFields = AddFieldsOperation.builder()
	                .addFieldWithValue("whereResp", "$whereAnswers.response")
	                .addFieldWithValue("issueResp", "$issueAnswers.response")
	                .build();

	        GroupOperation group = Aggregation.group("whereResp", "issueResp").count().as("count");
	        
	        Criteria finalCriteria = applyFacilityFilterForAggregation(
		            baseCriteria, 
		            openDashboardRequest.getGlobalFilters(),QUESTION_ID_PATH,RESPONSE_PATH
		        );

	        Aggregation aggregation = Aggregation.newAggregation(
	        		match(finalCriteria),
	                matchOperation,
	                projectOperation,
	                separateFields,
	                unwindWhere,
	                unwindIssue,
	                aliasFields,
	                group
	        );

	        AggregationResults<Document> results = mongoTemplate.aggregate(aggregation, "casesAggregatedData", Document.class);

	        // Step 7: Initialize chartData with default 0s
	        Map<String, Map<String, Integer>> chartData = new LinkedHashMap<>();
	        for (String whereKey : whereOptionKeys) {
	            Map<String, Integer> innerMap = new LinkedHashMap<>();
	            for (String issueKey : issueOptionKeys) {
	                innerMap.put(issueKey, 0);
	            }
	            chartData.put(whereKey, innerMap);
	        }

	        // Step 8: Fill actual counts
	        for (Document doc : results.getMappedResults()) {
	            Document idDoc = (Document) doc.get("_id");

	            List<String> whereRespList = idDoc.get("whereResp") instanceof List
	                    ? (List<String>) idDoc.get("whereResp")
	                    : Collections.singletonList(idDoc.getString("whereResp"));
	            List<String> issueRespList = idDoc.get("issueResp") instanceof List
	                    ? (List<String>) idDoc.get("issueResp")
	                    : Collections.singletonList(idDoc.getString("issueResp"));

	            String whereKey = whereRespList != null && !whereRespList.isEmpty() ? whereRespList.get(0) : null;
	            String issueKey = issueRespList != null && !issueRespList.isEmpty() ? issueRespList.get(0) : null;

	            if (whereKey == null || issueKey == null) continue;

	            Integer count = doc.getInteger("count", 0);
	            if (chartData.containsKey(whereKey) && chartData.get(whereKey).containsKey(issueKey)) {
	                chartData.get(whereKey).put(issueKey, count);
	            }
	        }

	        // Step 9: Replace keys with labels
	        Map<String, Map<String, Integer>> chartDataWithLabels = new LinkedHashMap<>();
	        for (Map.Entry<String, Map<String, Integer>> whereEntry : chartData.entrySet()) {
	            String whereKey = whereEntry.getKey();
	            String whereLabel = whereOptionKeyToLabel.getOrDefault(whereKey, whereKey);

	            Map<String, Integer> newIssueMap = new LinkedHashMap<>();
	            for (Map.Entry<String, Integer> issueEntry : whereEntry.getValue().entrySet()) {
	                String issueKey = issueEntry.getKey();
	                String issueLabel = issueOptionKeyToLabel.getOrDefault(issueKey, issueKey);
	                newIssueMap.put(issueLabel, issueEntry.getValue());
	            }

	            chartDataWithLabels.put(whereLabel, newIssueMap);
	        }

	        finalResult.put("TB_stackedbarchart_" + suffix, chartDataWithLabels);
	    }

	    // Log full result (safe for debug)

	    return finalResult;
	}

	@Override
	public Map<String, Map<String, Map<String, Map<String, Integer>>>> getMalariaLineChart(
			OpenDashboardRequest openDashboardRequest) {
	    Map<String, Map<String, Map<String, Map<String, Integer>>>> resultMap = new LinkedHashMap<>();
//---
	    Criteria baseCriteria = Criteria.where("communityId")
	            .is(openDashboardRequest.getCommunityId())
	            .and("isActive").is(true);

	    if (openDashboardRequest.isOldFilter()) {
	        checkforFilter(openDashboardRequest);
	    } else {
	        getRegistrationFilterUserIds(openDashboardRequest);
	    }

	    if (openDashboardRequest.getGlobalFilters() != null
	            && openDashboardRequest.getGlobalFilters().getDateFilter() != null
	            && openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null
	            && openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
	        baseCriteria = baseCriteria.and("createdDate")
	                .gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
	                .lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo());
	    }

	    // Fetch dependent questions
	    Query query = new Query(Criteria.where("commonIdentifier")
	            .regex(openDashboardRequest.getTableIdentifier(), "i")
	            .and("isActive").is(true));

	    List<ServiceDependentQuestions> tableQuestions = mongoTemplate.find(query, ServiceDependentQuestions.class);

	    final String RESPONSE_PATH = "casesQuestionsList.response";
	    final String QUESTION_ID_PATH = "casesQuestionsList.questionId";

	    // Rolling 12 months
	    List<YearMonth> last12Months = new ArrayList<>();
	    YearMonth current = YearMonth.now();
	    for (int i = 11; i >= 0; i--) {
	        last12Months.add(current.minusMonths(i));
	    }
	    List<String> rollingMonthLabels = last12Months.stream()
	            .map(ym -> ym.getMonth().name().substring(0, 3) + "-" + ym.getYear())
	            .collect(Collectors.toList());

	    int chartIndex = 1;

	    // Process each question separately
	    for (ServiceDependentQuestions question : tableQuestions) {
	        List<Long> questionIds = Collections.singletonList(question.getId());
	        Map<String, String> optionMap = question.getOptionMap(); // optionCode -> label
	        String questionText =question.getChartTitle() !=null ? question.getChartTitle(): question.getTitle();

	        Criteria finalCriteria = applyFacilityFilterForAggregation(
		            baseCriteria, 
		            openDashboardRequest.getGlobalFilters(),QUESTION_ID_PATH,RESPONSE_PATH
		        );

	        // Aggregation pipeline
	        Aggregation aggregation = Aggregation.newAggregation(
	                match(finalCriteria),
	                unwind("casesQuestionsList"),
	                match(Criteria.where(QUESTION_ID_PATH).in(questionIds)),
	                unwind(RESPONSE_PATH),
	                match(Criteria.where("createdDate").ne(null)),
	                project()
	                        .and(RESPONSE_PATH).as("option")
	                        .andExpression("month(createdDate)").as("month")
	                        .andExpression("year(createdDate)").as("year"),
	                group("option", "year", "month").count().as("count"),
	                project("count")
	                        .and("_id.option").as("option")
	                        .and("_id.month").as("month")
	                        .and("_id.year").as("year")
	        );

	        AggregationResults<Document> results =
	                mongoTemplate.aggregate(aggregation, "casesAggregatedData", Document.class);

	        Map<String, Map<String, Integer>> optionMonthMap = new LinkedHashMap<>();

	        // Initialize with all months = 0
	        if (optionMap != null) {
	            for (String label : optionMap.values()) {
	                optionMonthMap.put(label, initMonths(rollingMonthLabels));
	            }
	        }

	        // Populate actual counts
	        for (Document doc : results.getMappedResults()) {
	            String optionCode = doc.getString("option");
	            Integer monthNum = doc.getInteger("month");
	            Integer yearNum = doc.getInteger("year");
	            Integer count = doc.getInteger("count", 0);

	            String label = (optionMap != null) ? optionMap.getOrDefault(optionCode, optionCode) : optionCode;
	            if (label == null) label = optionCode;

	            if (monthNum != null && yearNum != null && monthNum >= 1 && monthNum <= 12) {
	                YearMonth ym = YearMonth.of(yearNum, monthNum);
	                String ymLabel = ym.getMonth().name().substring(0, 3) + "-" + ym.getYear();

	                if (rollingMonthLabels.contains(ymLabel)) {
	                    optionMonthMap.get(label).put(ymLabel, count);
	                }
	            }
	        }

	        // Build chartKey per question
	        String chartKey = openDashboardRequest.getTableIdentifier().toLowerCase() + chartIndex++;
	        Map<String, Map<String, Map<String, Integer>>> questionWrapper = new LinkedHashMap<>();
	        questionWrapper.put(questionText, optionMonthMap);

	        resultMap.put(chartKey, questionWrapper);
	    }

	    return resultMap;
		// TODO Auto-generated method stub
		
	}
	
	// helper to prefill months
	private Map<String, Integer> initMonths(List<String> months) {
	    Map<String, Integer> monthMap = new LinkedHashMap<>();
	    for (String m : months) {
	        monthMap.put(m, 0);
	    }
	    return monthMap;
	}
	
	
	
//	public Map<String, Map<String, Map<String, Integer>>> getTBStackedBarChartData() {
//        Map<String, Map<String, Map<String, Integer>>> finalResult = new LinkedHashMap<>();
//
//        // Step 1: Fetch dependent questions
//        Query sdqQuery = new Query();
//        sdqQuery.addCriteria(Criteria.where("commonIdentifier").regex("TB_stackedbarchart_"));
//        List<Document> sdqDocs = mongoTemplate.find(sdqQuery, Document.class, "service_dependent_questions");
//
//        // Step 2: Group by suffix (e.g., 1, 2, 3)
//        Map<String, List<Document>> groupedBySuffix = new HashMap<>();
//        for (Document doc : sdqDocs) {
//            String identifier = doc.getString("commonIdentifier");
//            if (identifier == null) continue;
//
//            String suffix = identifier.replaceAll(".*_(\\d+)$", "$1");
//            groupedBySuffix.computeIfAbsent(suffix, k -> new ArrayList<>()).add(doc);
//        }
//
//        logger.info(" question {}", new Gson().toJson(groupedBySuffix));
//        // Step 3: Process each suffix group
//        for (Map.Entry<String, List<Document>> entry : groupedBySuffix.entrySet()) {
//            String suffix = entry.getKey();
//            List<Document> docs = entry.getValue();
//
//            List<Long> whereIds = docs.stream()
//                    .filter(d -> d.getString("commonIdentifier").contains("_where"))
//                    .map(d -> d.getLong("_id"))
//                    .collect(Collectors.toList());
//
//            List<Long> issueIds = docs.stream()
//                    .filter(d -> d.getString("commonIdentifier").contains("_issue"))
//                    .map(d -> d.getLong("_id"))
//                    .collect(Collectors.toList());
//
//            if (whereIds.isEmpty() || issueIds.isEmpty()) {
//                continue;
//            }
//
//            // Step 4: Aggregation pipeline
//            MatchOperation initialMatch = Aggregation.match(
//                    Criteria.where("casesQuestionsList.questionId").in(whereIds, issueIds)
//            );
//
//            ProjectionOperation projectStage = Aggregation.project()
//                    .and("casesQuestionsList").as("questions");
//
//            UnwindOperation unwind = Aggregation.unwind("questions");
//
//            MatchOperation filterStage = Aggregation.match(
//                    Criteria.where("questions.questionId").in(whereIds, issueIds)
//            );
//
//            GroupOperation group = Aggregation.group("questions.questionId", "questions.response")
//                    .count().as("count");
//
//            Aggregation aggregation = Aggregation.newAggregation(
//                    initialMatch,
//                    projectStage,
//                    unwind,
//                    filterStage,
//                    group
//            );
//
//            AggregationResults<Document> results = mongoTemplate.aggregate(aggregation, "casesAggregatedData", Document.class);
//
//            Map<String, Map<String, Integer>> chartData = new LinkedHashMap<>();
//
//            for (Document doc : results.getMappedResults()) {
//                Document idDoc = (Document) doc.get("_id");
//                Long qId = idDoc.getLong("questionId");
//                List<String> responses = (List<String>) idDoc.get("response");
//                if (responses == null || responses.isEmpty()) continue;
//
//                String optionKey = responses.get(0);
//                Integer count = doc.getInteger("count", 0);
//
//                if (whereIds.contains(qId)) {
//                    chartData.putIfAbsent(optionKey, new LinkedHashMap<>());
//                } else if (issueIds.contains(qId)) {
//                    for (String whereKey : chartData.keySet()) {
//                        chartData.get(whereKey).put(optionKey, count);
//                    }
//                }
//            }
//
//            finalResult.put("TB_stackedbarchart_" + suffix, chartData);
//        }
//
//        return finalResult;
//    }
	
	
	
	
	
//	public Map<String, Map<String, Map<String, Integer>>> getTBStackedBarChartData() {
//	    Map<String, Map<String, Map<String, Integer>>> finalChartMap = new HashMap<>();
//
//	    // Step 1: Get dependent questions
//	    Query sdqQuery = new Query();
//	    sdqQuery.addCriteria(Criteria.where("commonIdentifier").regex("TB_stackedbarchart_"));
//	    List<Document> dependentQuestions = mongoTemplate.find(sdqQuery, Document.class, "service_dependent_questions");
//
//	    // Step 2: Group by base chart id (like TB_stackedbarchart_3)
//	    Map<String, List<Document>> grouped = dependentQuestions.stream()
//	        .collect(Collectors.groupingBy(doc -> {
//	            String identifier = doc.getString("commonIdentifier");
//	            // Take first part up to last "_"
//	            return identifier.substring(0, identifier.lastIndexOf("_"));
//	        }));
//
//	    for (Map.Entry<String, List<Document>> entry : grouped.entrySet()) {
//	        String baseIdentifier = entry.getKey();
//	        List<Document> questionDocs = entry.getValue();
//
//	        List<Long> whereQuestionIds = questionDocs.stream()
//	            .filter(d -> d.getString("commonIdentifier").contains("_where"))
//	            .map(d -> d.getLong("_id"))
//	            .collect(Collectors.toList());
//
//	        List<Long> issueQuestionIds = questionDocs.stream()
//	            .filter(d -> d.getString("commonIdentifier").contains("_issue"))
//	            .map(d -> d.getLong("_id"))
//	            .collect(Collectors.toList());
//
//	        if (whereQuestionIds.isEmpty() || issueQuestionIds.isEmpty()) {
//	            continue;
//	        }
//
//	        // Step 3: Match documents having both where and issue
//	        MatchOperation matchStage = Aggregation.match(
//	            Criteria.where("casesQuestionsList.questionId").in(whereQuestionIds)
//	                    .and("casesQuestionsList.questionId").in(issueQuestionIds)
//	        );
//
//	        // Step 4: Project only needed list
//	        ProjectionOperation projectStage = Aggregation.project()
//	            .and("casesQuestionsList").as("questions");
//
//	        // Unwind
//	        AggregationOperation unwind = Aggregation.unwind("questions");
//
//	        // Filter only where and issue questionIds
//	        MatchOperation filterStage = Aggregation.match(
//	            Criteria.where("questions.questionId").in(whereQuestionIds).orOperator(
//	                Criteria.where("questions.questionId").in(issueQuestionIds)
//	            )
//	        );
//
//	        // Step 5: Group by questionId and optionKey (we take first response key)
//	        GroupOperation group = Aggregation.group("questions.questionId", "questions.response")
//	            .count().as("count");
//
//	        Aggregation aggregation = Aggregation.newAggregation(
//	            matchStage,
//	            projectStage,
//	            unwind,
//	            filterStage,
//	            group
//	        );
//
//	        AggregationResults<Document> results = mongoTemplate.aggregate(aggregation, "casesAggregatedData", Document.class);
//
//	        // Step 6: Post-process to create final nested map
//	        Map<String, Map<String, Integer>> chartMap = new HashMap<>();
//
//	        for (Document doc : results.getMappedResults()) {
//	            Document idDoc = (Document) doc.get("_id");
//	            Long qId = idDoc.getLong("questionId");
//	            List<String> responses = (List<String>) idDoc.get("response");
//	            if (responses == null || responses.isEmpty()) continue;
//
//	            String optionKey = responses.get(0);
//
//	            if (whereQuestionIds.contains(qId)) {
//	                chartMap.putIfAbsent(optionKey, new HashMap<>());
//	            } else if (issueQuestionIds.contains(qId)) {
//	                // Insert into each existing where group
//	                for (String whereKey : chartMap.keySet()) {
//	                    chartMap.get(whereKey).put(optionKey, doc.getInteger("count"));
//	                }
//	            }
//	        }
//
//	        finalChartMap.put(baseIdentifier, chartMap);
//	    }
//
//	    return finalChartMap;
//	}
	
	
	
	
//	 public Map<String, StackedBarChartResponse> getTBStackedBarChartData() {
//        // 1. Dynamically find the relevant questions from ServiceDependentQuestions
//        List<ServiceDependentQuestions> chartQuestions = mongoTemplate.find(
//                org.springframework.data.mongodb.core.query.Query.query(Criteria.where("commonIdentifier").regex(Pattern.compile("^TB_stack"))),
//                ServiceDependentQuestions.class, "qasales2.service_dependent_questions" // Collection name
//        );
//
//        // Separate questions into 'where' and 'issue' based on commonIdentifier
//        Map<String, ServiceDependentQuestions> whereQuestionsMap = new HashMap<>();
//        Map<String, ServiceDependentQuestions> issueQuestionsMap = new HashMap<>();
//
//        Pattern suffixPattern = Pattern.compile("_(where|issue)([0-9]+)");
//
//        for (ServiceDependentQuestions question : chartQuestions) {
//            String commonIdentifier = question.getCommonIdentifier();
//            String[] identifiers = commonIdentifier.split(",\\s*"); // Handle comma-separated identifiers
//
//            for (String ident : identifiers) {
//                Matcher matcher = suffixPattern.matcher(ident);
//                if (matcher.find()) {
//                    String type = matcher.group(1); // "where" or "issue"
//                    String suffix = matcher.group(2); // "1", "2", "3", "4" etc.
//
//                    if ("where".equals(type)) {
//                        whereQuestionsMap.put(suffix, question);
//                    } else if ("issue".equals(type)) {
//                        issueQuestionsMap.put(suffix, question);
//                    }
//                }
//            }
//        }
//
//        Map<String, StackedBarChartResponse> allChartsData = new HashMap<>();
//        int chartCounter = 1;
//
//        // Iterate through all potential suffixes to find pairs
//        Set<String> allSuffixes = new HashSet<>();
//        allSuffixes.addAll(whereQuestionsMap.keySet());
//        allSuffixes.addAll(issueQuestionsMap.keySet());
//
//        for (String suffix : allSuffixes) {
//            ServiceDependentQuestions whereQuestion = whereQuestionsMap.get(suffix);
//            ServiceDependentQuestions issueQuestion = issueQuestionsMap.get(suffix);
//
//            // If we find a pair (whereX and issueX), generate a chart
//            if (whereQuestion != null && issueQuestion != null) {
//                allChartsData.put("TB_Chart_" + chartCounter++, generateChartData(whereQuestion, issueQuestion));
//            }
//        }
//
//        return allChartsData;
//    }
//
//    private StackedBarChartResponse generateChartData(ServiceDependentQuestions barSegmentQuestionMeta, ServiceDependentQuestions xAxisQuestionMeta) {
//        Long barSegmentQuestionId = barSegmentQuestionMeta.getQuestionId();
//        Map<String, String> barSegmentOptionMap = barSegmentQuestionMeta.getOptionMap();
//        String barSegmentQuestionTitle = barSegmentQuestionMeta.getQuestion();
//
//        Long xAxisQuestionId = xAxisQuestionMeta.getQuestionId();
//        Map<String, String> xAxisOptionMap = xAxisQuestionMeta.getOptionMap();
//        String xAxisQuestionTitle = xAxisQuestionMeta.getQuestion();
//
//        // MongoDB Aggregation Pipeline
//        Aggregation aggregation = newAggregation(
//                // Unwind the casesQuestionsList to work with individual questions
//                unwind("casesQuestionsList"),
//
//                // First Match: Filter for the 'barSegmentQuestionId' and ensure it has a response
//                match(new Criteria().andOperator(
//                        Criteria.where("casesQuestionsList.questionId").is(barSegmentQuestionId),
//                        Criteria.where("casesQuestionsList.response").ne(null).ne(Collections.emptyList())
//                )),
//                // Project the response for the bar segment question
//                project()
//                        // Changed from .andInclude() to .and() for aliasing
//                        .and("casesQuestionsList.response").as("barSegmentResponse")
//                        .andExclude("_id"),
//
//                // Unwind again to find the X-axis question within the same original document
//                unwind("casesQuestionsList"),
//
//                // Second Match: Filter for the 'xAxisQuestionId' within the same case
//                match(new Criteria().andOperator(
//                        Criteria.where("casesQuestionsList.questionId").is(xAxisQuestionId),
//                        Criteria.where("casesQuestionsList.response").ne(null).ne(Collections.emptyList())
//                )),
//                // Project both responses (bar segment and X-axis)
//                project()
//                        // Keeping existing 'barSegmentResponse' field from previous stage
//                        .and("barSegmentResponse").as("barSegmentResponse")
//                        // Changed from .andInclude() to .and() for aliasing
//                        .and("casesQuestionsList.response").as("xAxisResponse"),
//
//                // Group by both responses to count occurrences (this is your 'and' condition)
//                group(fields().and("barSegment", "$barSegmentResponse").and("xAxis", "$xAxisResponse"))
//                        .count().as("count"),
//
//                // Project to reshape the output
//                project()
//                        .and("_id.barSegment").as("barSegmentResponseRaw")
//                        .and("_id.xAxis").as("xAxisResponseRaw")
//                        .and("count").as("count")
//        );
//
//        AggregationResults<Map> results = mongoTemplate.aggregate(aggregation, "casesAggregatedData", Map.class);
//        List<Map> mappedResults = results.getMappedResults();
//
//        // Process results to build the StackedBarChartResponse
//        Map<String, Map<String, Long>> processedData = new LinkedHashMap<>();
//        Set<String> allCategories = new LinkedHashSet<>(); // X-axis labels
//        Set<String> allSeriesNames = new LinkedHashSet<>(); // Stacked bar segments
//
//        for (Map<String, Object> result : mappedResults) {
//            List<String> barSegmentResponseRaw = (List<String>) result.get("barSegmentResponseRaw");
//            List<String> xAxisResponseRaw = (List<String>) result.get("xAxisResponseRaw");
//            Integer count = (Integer) result.get("count");
//
//            if (barSegmentResponseRaw != null && !barSegmentResponseRaw.isEmpty() && xAxisResponseRaw != null && !xAxisResponseRaw.isEmpty()) {
//                String barSegmentOptionKey = barSegmentResponseRaw.get(0);
//                String xAxisOptionKey = xAxisResponseRaw.get(0);
//
//                // Get the display names from the option maps
//                String barSegmentLabel = barSegmentOptionMap.getOrDefault(barSegmentOptionKey, "Unknown " + barSegmentQuestionTitle);
//                String xAxisLabel = xAxisOptionMap.getOrDefault(xAxisOptionKey, "Unknown " + xAxisQuestionTitle);
//
//                allCategories.add(xAxisLabel);
//                allSeriesNames.add(barSegmentLabel);
//
//                processedData.computeIfAbsent(xAxisLabel, k -> new LinkedHashMap<>())
//                        .put(barSegmentLabel, processedData.getOrDefault(xAxisLabel, new LinkedHashMap<>())
//                                .getOrDefault(barSegmentLabel, 0L) + count);
//            }
//        }
//
//        List<StackedBarChartData> chartData = allCategories.stream()
//                .map(category -> new StackedBarChartData(category, processedData.getOrDefault(category, Collections.emptyMap())))
//                .collect(Collectors.toList());
//
//        return new StackedBarChartResponse(
//                barSegmentQuestionTitle + " by " + xAxisQuestionTitle, // Dynamic Chart Title
//                xAxisQuestionTitle,
//                "Count",
//                new ArrayList<>(allCategories),
//                new ArrayList<>(allSeriesNames),
//                chartData
//        );
//    }
	
	
@Override
public Map<String, Object> getWordCloudDataByCategory(OpenDashboardRequest openDashboardRequest) {
        
	Criteria baseCriteria = Criteria.where("communityId")
            .is(openDashboardRequest.getCommunityId())
            .and("isActive").is(true);

    if (openDashboardRequest.isOldFilter()) {
        checkforFilter(openDashboardRequest);
    } else {
        getRegistrationFilterUserIds(openDashboardRequest);
    }

    if (openDashboardRequest.getGlobalFilters() != null
            && openDashboardRequest.getGlobalFilters().getDateFilter() != null
            && openDashboardRequest.getGlobalFilters().getDateFilter().getFrom() != null
            && openDashboardRequest.getGlobalFilters().getDateFilter().getTo() != null) {
        baseCriteria = baseCriteria.and("createdDate")
                .gte(openDashboardRequest.getGlobalFilters().getDateFilter().getFrom())
                .lte(openDashboardRequest.getGlobalFilters().getDateFilter().getTo());
    }
        // Step 1: Get WordCloud questions metadata
        Map<String, List<Long>> questionIds = getWordCloudQuestionIds(openDashboardRequest.getCommunityId());
        List<Long> textSubQuestionId = questionIds.get("textQuestionId");
        List<Long> questionId = questionIds.get("questionId");
        
        
        List<Long> allQuestionIds = new ArrayList<>();
        if (questionId != null) allQuestionIds.addAll(questionId);
        if (textSubQuestionId != null) allQuestionIds.addAll(textSubQuestionId);
        
        // Step 2: Build aggregation pipeline
//        MatchOperation match = Aggregation.match(
//            Criteria.where("communityId").is(communityId)
//                .and("casesQuestionsList").elemMatch(
//                    Criteria.where("questionId").in(allQuestionIds)
//                )
//        );
        
        baseCriteria = baseCriteria.and("casesQuestionsList").elemMatch(
              Criteria.where("questionId").in(allQuestionIds));
        
        Criteria finalCriteria = applyFacilityFilterForAggregation(
	            baseCriteria, 
	            openDashboardRequest.getGlobalFilters(),"casesQuestionsList","casesQuestionsList"
	        );
        
        // Project to extract responses        
        ProjectionOperation project1 = Aggregation.project()
        	    .and(ConditionalOperators.ifNull("caseId").then("_id")).as("caseId")
        	    .and(ArrayOperators.ArrayElemAt.arrayOf(
        	        ArrayOperators.Filter.filter("casesQuestionsList")
        	            .as("q")
        	            .by(ctx -> new Document("$in", Arrays.asList("$$q.questionId", questionId))) // ✅ custom $in
        	    ).elementAt(0)).as("category")
        	    .and(ArrayOperators.ArrayElemAt.arrayOf(
        	        ArrayOperators.Filter.filter("casesQuestionsList")
        	            .as("q")
        	            .by(ctx -> new Document("$in", Arrays.asList("$$q.questionId", textSubQuestionId))) // ✅ custom $in
        	    ).elementAt(0)).as("textResponse");
        
        // Extract response values
        ProjectionOperation project2 = Aggregation.project()
            .and("caseId").as("caseId")
            .and(ArrayOperators.ArrayElemAt.arrayOf("category.response").elementAt(0)).as("categoryOption")
            .and(ArrayOperators.ArrayElemAt.arrayOf("textResponse.response").elementAt(0)).as("textValue");
        
        // Filter non-empty responses
        MatchOperation filterEmpty = Aggregation.match(
            Criteria.where("categoryOption").exists(true).ne(null).ne("")
                .and("textValue").exists(true).ne(null).ne("")
        );
        
        // Tokenize and process text
        ProjectionOperation tokenize = Aggregation.project()
            .and("categoryOption").as("categoryOption")
            .and(StringOperators.Split.valueOf("textValue").split(" ")).as("words");
        
        UnwindOperation unwind = Aggregation.unwind("words");
        
        // Clean and normalize words
        ProjectionOperation cleanWords = Aggregation.project()
            .and("categoryOption").as("categoryOption")
            .and(StringOperators.Trim.valueOf(
                StringOperators.ToLower.lowerValueOf("words")
            )).as("word");
        
        // Filter stop words and empty strings
        List<String> stopWords = Arrays.asList(
            "the", "a", "an", "and", "or", "but", "in", "on", "at", 
            "to", "for", "of", "with", "by", "from", "is", "are", 
            "was", "were", "been", "be", "have", "has", "had", ""
        );
        
        MatchOperation filterStopWords = Aggregation.match(
            Criteria.where("word").nin(stopWords).ne("")
        );
        
        // Group by category and word
        GroupOperation group1 = Aggregation.group("categoryOption", "word")
            .count().as("frequency");
        
        // Reshape to get category as field
        ProjectionOperation reshape = Aggregation.project()
            .and("_id.categoryOption").as("category")
            .and("_id.word").as("word")
            .and("frequency").as("frequency");
        
        // Group by category to create word arrays
        GroupOperation group2 = Aggregation.group("category")
            .push(new BasicDBObject("word", "$word")
                .append("frequency", "$frequency")).as("words")
            .sum("frequency").as("totalWords");
        
        // Sort words by frequency within each category
		AggregationExpression sortWordsExpr = context -> new Document("$sortArray",
				new Document("input", "$words").append("sortBy", new Document("frequency", -1)));

		ProjectionOperation sortWords = Aggregation.project().and("_id").as("category")
				.and(ArrayOperators.Slice.sliceArrayOf(sortWordsExpr).itemCount(50)).as("words").and("totalWords")
				.as("totalWords");
        
        SortOperation sort = Aggregation.sort(Sort.Direction.DESC, "totalWords");
        
        // Execute aggregation
        Aggregation aggregation = Aggregation.newAggregation(
            match(finalCriteria), project1, project2, filterEmpty,
            tokenize, unwind, cleanWords, filterStopWords,
            group1, reshape, group2, sortWords, sort
        );
        
        List<Map> results = mongoTemplate.aggregate(
            aggregation, 
            "casesAggregatedData", 
            Map.class
        ).getMappedResults();
        
        // Step 3: Map category options to labels
        Map<String, String> categoryLabels = getCategoryLabels(openDashboardRequest.getCommunityId(), questionId.get(0));
        
        // Step 4: Format response
        return formatWordCloudResponse(results, categoryLabels);
    }
    
    /**
     * Get question IDs for WordCloud questions
     */
private Map<String, List<Long>> getWordCloudQuestionIds(String communityId) {
    // Query the ServiceDependentQuestions collection
    List<Map> questions = mongoTemplate.aggregate(
        Aggregation.newAggregation(
            Aggregation.match(
                Criteria.where("communityId").is(communityId)
                    .and("commonIdentifier").regex("^WordCloud")
            ),
            Aggregation.project()
                .and("_id").as("questionId")
                .and("commonIdentifier").as("commonIdentifier")
                .and("optionMap").as("optionMap")
        ),
        "service_dependent_questions",
        Map.class
    ).getMappedResults();

    Map<String, List<Long>> ids = new HashMap<>();

    for (Map q : questions) {
        String identifier = (String) q.get("commonIdentifier");
        Number questionIdNum = (Number) q.get("questionId");
        if (questionIdNum == null) continue; // safety check

        Long questionId = questionIdNum.longValue();

        if ("WordCloud_Category".equals(identifier)) {
            ids.computeIfAbsent("questionId", k -> new ArrayList<>()).add(questionId);
        } else if ("WordCloud_Text".equals(identifier)) {
            ids.computeIfAbsent("textQuestionId", k -> new ArrayList<>()).add(questionId);
        }
    }

    return ids;
}
    
    /**
     * Get category labels from optionMap
     */
    private Map<String, String> getCategoryLabels(String communityId, Long questionId) {
        Map question = mongoTemplate.aggregate(
            Aggregation.newAggregation(
                Aggregation.match(
                    Criteria.where("communityId").is(communityId)
                        .and("_id").is(questionId)
                ),
                Aggregation.project("optionMap")
            ),
            "service_dependent_questions",
            Map.class
        ).getUniqueMappedResult();
        
        return question != null ? (Map<String, String>) question.get("optionMap") : new HashMap<>();
    }
    
    /**
     * Format response with category labels
     */
    private Map<String, Object> formatWordCloudResponse(
        List<Map> results, 
        Map<String, String> categoryLabels
    ) {
        List<Map<String, Object>> formattedData = new ArrayList<>();
        
        for (Map result : results) {
            String categoryOption = (String) result.get("category");
            String categoryLabel = categoryLabels.getOrDefault(categoryOption, categoryOption);
            
            Map<String, Object> categoryData = new HashMap<>();
            categoryData.put("category", categoryOption);
            categoryData.put("categoryLabel", categoryLabel);
            categoryData.put("words", result.get("words"));
            categoryData.put("totalWords", result.get("totalWords"));
            
            formattedData.add(categoryData);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", formattedData);
        response.put("totalCategories", formattedData.size());
        
        return response;
    }
    
    
    
    @Override
    public StatusResponseResult getStatusResponseCounters(StatusRequest request) {
        // Step 1: Fetch question IDs for status questions
        List<Long> questionIds = fetchQuestionIds( 
            request.getCommonIdentifier(), 
            request.getLanguageId()
        );
        
        if (questionIds.isEmpty()) {
            throw new IllegalStateException("No question IDs found for the given criteria");
        }

        // Step 2: Fetch option map for project questions
        Map<String, String> optionMap = fetchProjectOptionMap(
            request.getCommunityId(),
            request.getServiceId(),
            request.getLanguageId()
        );

        // Step 3: Build the aggregation pipeline
        Aggregation aggregation = buildAggregationPipeline(
            request.getCommunityId(), 
            questionIds, 
            request.getServiceId()
        );

        // Step 4: Execute aggregation
        AggregationResults<StatusResponseResult> results = mongoTemplate.aggregate(
            aggregation,
            "caseset_service", // Replace with your actual collection name
            StatusResponseResult.class
        );

        StatusResponseResult result = results.getUniqueMappedResult();
        
        // Step 5: Replace option keys with actual option values in byProjectResponse
        if (result != null && result.getByProjectResponse() != null && optionMap != null) {
            result.getByProjectResponse().forEach(projectCounter -> {
                String optionKey = projectCounter.getProjectResponse();
                String optionValue = optionMap.getOrDefault(optionKey, optionKey);
                projectCounter.setProjectResponse(optionValue);
            });
        }

        return result;
    }

    private List<Long> fetchQuestionIds(String commonIdentifier, Integer languageId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("commonIdentifier").is(commonIdentifier)
                .and("isActive").is(true)
                .and("languageId").is(languageId));
        
        List<ServiceDependentQuestion> questions = mongoTemplate.find(
            query, 
            ServiceDependentQuestion.class, 
            "service_dependent_questions" // Replace with your actual collection name
        );
        
        return questions.stream()
                .map(ServiceDependentQuestion::getId)
                .collect(Collectors.toList());
    }

    private Map<String, String> fetchProjectOptionMap(String communityId, Long serviceId, Integer languageId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("communityId").is(communityId)
                .and("serviceId").is(serviceId)
                .and("isActive").is(true)
                .and("commonIdentifier").is("Project")
                .and("languageId").is(languageId));
        
        ServiceQuestions serviceQuestion = mongoTemplate.findOne(
            query, 
            ServiceQuestions.class, 
            "service_questions"
        );
        
        return (serviceQuestion != null && serviceQuestion.getOptionMap() != null) 
            ? serviceQuestion.getOptionMap() 
            : Map.of();
    }

    private Aggregation buildAggregationPipeline(String communityId, 
                                                  List<Long> questionIds, 
                                                  Long serviceId) {
        // Match stage 1: Filter by communityId and isActive
    	MatchOperation matchCommunity = Aggregation.match(
                Criteria.where("communityId").is(communityId)
                        .and("isActive").is(true)
            );

            // Unwind stages
            UnwindOperation unwindQuestion = Aggregation.unwind("questionResponse");
            UnwindOperation unwindDependent1 = Aggregation.unwind("questionResponse.dependentQuestionResponse");
            UnwindOperation unwindDependent2 = Aggregation.unwind("questionResponse.dependentQuestionResponse.dependentQuestionResponse");
            UnwindOperation unwindDependent3 = Aggregation.unwind(
                "questionResponse.dependentQuestionResponse.dependentQuestionResponse.dependentQuestionResponse",
                true
            );

            // Match stage 2: Filter by question IDs at 3rd or 4th level
            MatchOperation matchQuestionIds = Aggregation.match(
                new Criteria().orOperator(
                    Criteria.where("questionResponse.dependentQuestionResponse.dependentQuestionResponse._id").in(questionIds),
                    Criteria.where("questionResponse.dependentQuestionResponse.dependentQuestionResponse.dependentQuestionResponse._id").in(questionIds)
                )
            );

            // Unwind response values
            UnwindOperation unwindResponseValue = Aggregation.unwind("questionResponse.response.value");
            
            // Add custom stage for conditional field selection
            AggregationOperation addFieldsOperation = (AggregationOperation) context -> {
                org.bson.Document condFor4thLevel = new org.bson.Document("$in", 
                    java.util.Arrays.asList(
                        "$questionResponse.dependentQuestionResponse.dependentQuestionResponse.dependentQuestionResponse._id",
                        questionIds
                    )
                );
                
                org.bson.Document statusQuestionIdCond = new org.bson.Document("$cond",
                    new org.bson.Document("if", condFor4thLevel)
                        .append("then", "$questionResponse.dependentQuestionResponse.dependentQuestionResponse.dependentQuestionResponse._id")
                        .append("else", "$questionResponse.dependentQuestionResponse.dependentQuestionResponse._id")
                );
                
                org.bson.Document statusResponseValueCond = new org.bson.Document("$cond",
                    new org.bson.Document("if", condFor4thLevel)
                        .append("then", "$questionResponse.dependentQuestionResponse.dependentQuestionResponse.dependentQuestionResponse.response.value")
                        .append("else", "$questionResponse.dependentQuestionResponse.dependentQuestionResponse.response.value")
                );
                
                return new org.bson.Document("$addFields", 
                    new org.bson.Document("statusQuestionId", statusQuestionIdCond)
                        .append("statusResponseValue", statusResponseValueCond)
                );
            };
            
            // Project stage
            ProjectionOperation project = Aggregation.project()
                .and("serviceId").as("serviceId")
                .and("serviceName").as("serviceName")
                .and("questionResponse.response.value").as("projectResponse")
                .and("statusResponseValue").as("statusResponse")
                .and("statusQuestionId").as("statusQuestionId");
            
            // Unwind statusResponse after projection
            UnwindOperation unwindStatusValue = Aggregation.unwind("statusResponse");

            // Facet stage with two pipelines
            FacetOperation facet = Aggregation.facet()
                // Pipeline 1: byServiceId
                .and(
                    Aggregation.group(
                        Fields.fields("serviceName", "statusResponse")
                    ).count().as("count"),
                    Aggregation.group("_id.serviceName")
                        .push(new BasicDBObject("status", "$_id.statusResponse")
                                .append("count", "$count"))
                        .as("statusCounts")
                        .sum("count").as("totalCount"),
                    Aggregation.project()
                        .andExclude("_id")
                        .and("_id").as("serviceName")
                        .and("statusCounts").as("statusCounts")
                        .and("totalCount").as("totalCount"),
                    Aggregation.sort(Sort.Direction.ASC, "serviceId")
                ).as("byServiceId")
                // Pipeline 2: byProjectResponse (filtered by serviceId)
                .and(
                    Aggregation.match(Criteria.where("serviceId").is(serviceId)),
                    Aggregation.group(
                        Fields.fields("projectResponse", "statusResponse")
                    ).count().as("count"),
                    Aggregation.group("_id.projectResponse")
                        .push(new BasicDBObject("status", "$_id.statusResponse")
                                .append("count", "$count"))
                        .as("statusCounts")
                        .sum("count").as("totalCount"),
                    Aggregation.project()
                        .andExclude("_id")
                        .and("_id").as("projectResponse")
                        .and("statusCounts").as("statusCounts")
                        .and("totalCount").as("totalCount"),
                    Aggregation.sort(Sort.Direction.DESC, "totalCount")
                ).as("byProjectResponse");

        return Aggregation.newAggregation(
            matchCommunity,
            unwindQuestion,
            unwindDependent1,
            unwindDependent2,
            unwindDependent3,
            matchQuestionIds,
            unwindResponseValue,
            addFieldsOperation,
            project,
            unwindStatusValue,
            facet
        );
    }
    
    @Override
    public Map<String, Long> serviceCaseCounter(StatusRequest request) {
        // Extract communityId from request
        String communityId = request.getCommunityId(); // Assuming StatusRequest has this field
        
        // Build query with criteria
        Query query = new Query();
        query.addCriteria(Criteria.where("communityId").is(communityId)
                                  .and("isActive").is(true));
        
        // Query caseset_service collection
        long casesetCount = mongoTemplate.count(query, "caseset_service");
        
        // Query master_service collection
        long masterCount = mongoTemplate.count(query, "master_service");
        
        // Prepare response map
        Map<String, Long> counterMap = new HashMap<>();
        counterMap.put("caseset_service", casesetCount);
        counterMap.put("master_service", masterCount);
        
        return counterMap;
    }
}
