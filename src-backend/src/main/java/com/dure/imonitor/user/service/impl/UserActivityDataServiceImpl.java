package com.dure.imonitor.user.service.impl;

import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TimeZone;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Collation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.core.config.FileToByteArray;
import com.dure.imonitor.core.config.PermissionConfig;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.MailUtilityDTO;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.SendGridMailUtility;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserActivityData;
import com.dure.imonitor.user.model.UserNameProjection;
import com.dure.imonitor.user.repos.UserActivityDataRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.request.GetUserActivityRequest;
import com.dure.imonitor.user.request.UserActivityExcelGenerationRequest;
import com.dure.imonitor.user.request.UserCheckInRequest;
import com.dure.imonitor.user.request.UserCheckoutRequest;
import com.dure.imonitor.user.response.GetUserActivityResponse;
import com.dure.imonitor.user.response.UserActivityExcelGenerationResponse;
import com.dure.imonitor.user.service.UserActivityService;

@Service
public class UserActivityDataServiceImpl implements UserActivityService {

	@Autowired
	UserActivityDataRepository userActivityDataRepository;
	
	@Autowired
	CommunityRepository communityRepository;
	
	   @Autowired
	    private UserActivityDataServiceImpl userActivityDataService;

	private static final Logger logger = LogManager.getLogger(UserActivityDataServiceImpl.class);

	@Autowired
	private FileToByteArray fileToByteArray;

	@Value("${dure.report.activity.excel.path:null}")
	private String userActivitypath;

	@Autowired
	MongoTemplate mongoTemplate;

	@Value("${dure.isScheduled:true}")
	private boolean isScheduled;
	
	@Autowired
	private SendGridMailUtility sendgridMailUtility;
	
	@Autowired
	UserRepository userRepository;
	
	@Value("${email.checkOutReport.to:null}")
//	@Value("${email.checkOutReport.to:anil.kumar@duretechnologies.com }")
	private String checkOutEmail;
	
	@Value("${server.name:null}")
	private String serverName;
	
//	@Override
//	public List<GetUserActivityResponse> getUserActivity(@RequestBody GetUserActivityRequest request) {
//
//	    List<UserActivityData> userList;
//
//	    Query query = new Query(Criteria.where("communityId").is(request.getCommunityId()));
//
//	    if (request.getFromDate() != null && request.getToDate() != null) {
//	        query.addCriteria(Criteria.where("createdDate").gte(request.getFromDate()).lte(request.getToDate()));
//	    }
//	    if (request.getLimitFrom() != null && request.getLimitTo() != null) {
//	        query.skip(request.getLimitFrom()).limit(request.getLimitTo() - request.getLimitFrom());
//	    }
//
//	    query.with(Sort.by(Sort.Direction.DESC, "createdDate"));
//	    userList = mongoTemplate.find(query, UserActivityData.class);
////	    userList.sort(Comparator.comparing(UserActivityData::getCreatedDate).reversed());
//	    
//	    Set<Long> uniqueIdWithBlankName = userList.stream()
//	            .filter(user -> {
//	                String name = user.getUserName();
//	                return name == null || name.trim().isEmpty();
//	            })
//	            .map(UserActivityData::getUserId)
//	            .filter(Objects::nonNull)
//	            .collect(Collectors.toSet());
//	    
//	    List<GetUserActivityResponse> responseList = new ArrayList<>();
//	    Map<Long, String> mapIdVsName = new HashMap<>();
//	    if (!uniqueIdWithBlankName.isEmpty()) {
//	    List<UserNameProjection>uniqueUserList=userRepository.findProjectedByIdIn(uniqueIdWithBlankName);
//	    
//	    mapIdVsName = uniqueUserList.stream()
//	    	    .filter(user -> user.getId() != null)
//	    	    .collect(Collectors.toMap(
//	    	    		UserNameProjection::getId,
//	    	    		UserNameProjection::getUserName,
//	    	        (existing, replacement) -> existing
//	    	    ));
//	    }
//	    
//	    for (UserActivityData user : userList) {
//	        GetUserActivityResponse response = new GetUserActivityResponse();
//	        response.setCommunityId(user.getCommunityId());
//	        response.setUserId(user.getUserId());
//	        if (user.getUserName() == null || user.getUserName().trim().isEmpty()) {
//	            String userName = mapIdVsName.get(user.getUserId());
//	            if (userName != null) {
//	                response.setUserName(userName);
//	            }
//	        } else {
//	            response.setUserName(user.getUserName());
//	        }
//	        response.setUserCheckedIn(user.getUserCheckedIn());
//	        response.setUserCheckedOut(user.getUserCheckedOut());
//	        response.setCreatedDate(user.getCreatedDate());
//	        response.setTotalTime(user.getTotalTime());
//	        response.setCheckinAddress(user.getCheckinAddress());
//	        response.setCheckoutAddress(user.getCheckoutAddress());
//
//	        if (user.getUserCheckedOut() != null && user.getUserCheckedIn() != null) {
//	            long totalTimeMillis = user.getUserCheckedOut().getTime() - user.getUserCheckedIn().getTime();
//	            long hours = totalTimeMillis / (60 * 60 * 1000);
//	            long minutes = (totalTimeMillis % (60 * 60 * 1000)) / (60 * 1000);
//	            long seconds = (totalTimeMillis % (60 * 1000)) / 1000;
//
//	            String totalTimeFormatted = "%02d:%02d:%02d".formatted(hours, minutes, seconds);
//	            response.setTotalTime(totalTimeFormatted);
//	        }
//
//	        responseList.add(response);
//	    }
//
//	    return responseList;
//	}

//	//new code for only one response for multiple first  check in & last check out
//	@Override
//	public List<GetUserActivityResponse> getUserActivity(@RequestBody GetUserActivityRequest request) {
//
//	    Query query = new Query(Criteria.where("communityId").is(request.getCommunityId()));
//
//	    if (request.getFromDate() != null && request.getToDate() != null) {
//	        query.addCriteria(Criteria.where("createdDate").gte(request.getFromDate()).lte(request.getToDate()));
//	    }
//
//	    query.with(Sort.by(Sort.Direction.DESC, "createdDate"));
//	    List<UserActivityData> userList = mongoTemplate.find(query, UserActivityData.class);
//
//	    // resolve blank usernames
//	    Set<Long> uniqueIdWithBlankName = userList.stream()
//	            .filter(u -> u.getUserName() == null || u.getUserName().trim().isEmpty())
//	            .map(UserActivityData::getUserId)
//	            .filter(Objects::nonNull)
//	            .collect(Collectors.toSet());
//
//	    Map<Long, String> mapIdVsName = new HashMap<>();
//	    if (!uniqueIdWithBlankName.isEmpty()) {
//	        List<UserNameProjection> uniqueUserList = userRepository.findProjectedByIdIn(uniqueIdWithBlankName);
//	        mapIdVsName = uniqueUserList.stream()
//	                .filter(u -> u.getId() != null)
//	                .collect(Collectors.toMap(
//	                        UserNameProjection::getId,
//	                        UserNameProjection::getUserName,
//	                        (a, b) -> a));
//	    }
//
//	    List<GetUserActivityResponse> responseList = new ArrayList<>();
//
//	    // NO grouping needed anymore — each document IS already one user's one day
//	    for (UserActivityData doc : userList) {
//
//	        GetUserActivityResponse response = new GetUserActivityResponse();
//	        response.setCommunityId(doc.getCommunityId());
//	        response.setUserId(doc.getUserId());
//
//	        String userName = doc.getUserName();
//	        if (userName == null || userName.trim().isEmpty()) {
//	            userName = mapIdVsName.get(doc.getUserId());
//	        }
//	        response.setUserName(userName);
//
//	        // FIRST check-in — always the top-level field, never overwritten by later sessions
//	        response.setUserCheckedIn(doc.getUserCheckedIn());
//	        response.setCheckinAddress(doc.getCheckinAddress());
//	        response.setCreatedDate(doc.getCreatedDate());
//
//	        // LAST check-out — from the LAST entry in "sessions" if present, otherwise the top-level field
//	        Date lastCheckedOut;
//	        String lastCheckoutAddress;
//
//	        List<UserActivityData.SessionEntry> sessions = doc.getSessions();
//	        if (sessions != null && !sessions.isEmpty()) {
//	            UserActivityData.SessionEntry lastSession = sessions.get(sessions.size() - 1);
//	            lastCheckedOut = lastSession.getUserCheckedOut();
//	            lastCheckoutAddress = lastSession.getCheckoutAddress();
//	        } else {
//	            lastCheckedOut = doc.getUserCheckedOut();
//	            lastCheckoutAddress = doc.getCheckoutAddress();
//	        }
//
//	        response.setUserCheckedOut(lastCheckedOut);
//	        response.setCheckoutAddress(lastCheckoutAddress);
//
//	        if (lastCheckedOut != null) {
//	            long totalTimeMillis = lastCheckedOut.getTime() - doc.getUserCheckedIn().getTime();
//	            long hours = totalTimeMillis / (60 * 60 * 1000);
//	            long minutes = (totalTimeMillis % (60 * 60 * 1000)) / (60 * 1000);
//	            long seconds = (totalTimeMillis % (60 * 1000)) / 1000;
//	            response.setTotalTime("%02d:%02d:%02d".formatted(hours, minutes, seconds));
//	        } else {
//	            response.setTotalTime(null); // still checked in
//	        }
//
//	        responseList.add(response);
//	    }
//
//	    // already sorted DESC by createdDate from the query, but re-affirm after any manipulation
//	    responseList.sort(Comparator.comparing(GetUserActivityResponse::getCreatedDate).reversed());
//
//	    int totalRecords = responseList.size();
//	    if (request.getLimitFrom() != null && request.getLimitTo() != null) {
//	        int from = Math.max(0, Math.min(request.getLimitFrom(), totalRecords));
//	        int to = Math.max(from, Math.min(request.getLimitTo(), totalRecords));
//	        responseList = new ArrayList<>(responseList.subList(from, to));
//	    }
//
//	    return responseList;
//	}

	
	@Override
	public List<GetUserActivityResponse> getUserActivity(@RequestBody GetUserActivityRequest request) {

		Query query = new Query(Criteria.where("communityId").is(request.getCommunityId()));

		// Date filter
		if (request.getFromDate() != null && request.getToDate() != null) {
			query.addCriteria(Criteria.where("createdDate").gte(request.getFromDate()).lte(request.getToDate()));
		}

		// Sort by latest activity
		query.with(Sort.by(Sort.Direction.DESC, "createdDate"));

		List<UserActivityData> userList = mongoTemplate.find(query, UserActivityData.class);

		// Resolve blank usernames
		Set<Long> uniqueIdWithBlankName = userList.stream()
				.filter(u -> u.getUserName() == null || u.getUserName().trim().isEmpty())
				.map(UserActivityData::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());

		Map<Long, String> mapIdVsName = new HashMap<>();

		if (!uniqueIdWithBlankName.isEmpty()) {

			List<UserNameProjection> uniqueUserList = userRepository.findProjectedByIdIn(uniqueIdWithBlankName);

			mapIdVsName = uniqueUserList.stream().filter(u -> u.getId() != null)
					.collect(Collectors.toMap(UserNameProjection::getId, UserNameProjection::getUserName, (a, b) -> a));
		}

		List<GetUserActivityResponse> responseList = new ArrayList<>();

		for (UserActivityData doc : userList) {

			GetUserActivityResponse response = new GetUserActivityResponse();

			response.setCommunityId(doc.getCommunityId());
			response.setUserId(doc.getUserId());

			// Username
			String userName = doc.getUserName();

			if (userName == null || userName.trim().isEmpty()) {
				userName = mapIdVsName.get(doc.getUserId());
			}

			response.setUserName(userName);

			// FIRST CHECK-IN
			response.setUserCheckedIn(doc.getUserCheckedIn());
			response.setCheckinAddress(doc.getCheckinAddress());
			response.setCreatedDate(doc.getCreatedDate());

			// Get all additional sessions
			List<UserActivityData.SessionEntry> sessions = doc.getSessions();

			// LAST CHECK-OUT
			Date lastCheckedOut = doc.getUserCheckedOut();
			String lastCheckoutAddress = doc.getCheckoutAddress();

			if (sessions != null && !sessions.isEmpty()) {

				for (UserActivityData.SessionEntry session : sessions) {

					if (session.getUserCheckedOut() != null) {
						lastCheckedOut = session.getUserCheckedOut();
						lastCheckoutAddress = session.getCheckoutAddress();
					}
				}
			}

			response.setUserCheckedOut(lastCheckedOut);
			response.setCheckoutAddress(lastCheckoutAddress);

			// BUILD SESSION RESPONSE
			List<GetUserActivityResponse.SessionResponse> sessionResponses = new ArrayList<>();

			long totalTimeMillis = 0;

			// FIRST SESSION - top-level MongoDB fields
			if (doc.getUserCheckedIn() != null) {

				long firstSessionMillis = 0;

				if (doc.getUserCheckedOut() != null) {

					firstSessionMillis = doc.getUserCheckedOut().getTime() - doc.getUserCheckedIn().getTime();

					totalTimeMillis += Math.max(0, firstSessionMillis);
				}

				sessionResponses.add(new GetUserActivityResponse.SessionResponse(doc.getUserCheckedIn(),
						doc.getUserCheckedOut(), doc.getCheckinAddress(), doc.getCheckoutAddress(),
						doc.getUserCheckedOut() != null ? formatTotalTime(firstSessionMillis) : null));
			}

			// ADDITIONAL SESSIONS
			if (sessions != null && !sessions.isEmpty()) {

				for (UserActivityData.SessionEntry session : sessions) {

					long sessionMillis = 0;

					if (session.getUserCheckedIn() != null && session.getUserCheckedOut() != null) {

						sessionMillis = session.getUserCheckedOut().getTime() - session.getUserCheckedIn().getTime();

						totalTimeMillis += Math.max(0, sessionMillis);
					}

					sessionResponses.add(new GetUserActivityResponse.SessionResponse(session.getUserCheckedIn(),
							session.getUserCheckedOut(), session.getCheckinAddress(), session.getCheckoutAddress(),
							session.getUserCheckedOut() != null ? formatTotalTime(sessionMillis) : null));
				}
			}

			// SET ALL SESSIONS
			response.setSessions(sessionResponses);

			// TOTAL EFFECTIVE TIME - SUM OF ALL SESSIONS
			if (lastCheckedOut != null) {
				response.setTotalTime(formatTotalTime(totalTimeMillis));
			} else {
				response.setTotalTime(null);
			}

			responseList.add(response);
		}

		// Sort by createdDate DESC
		responseList.sort(Comparator.comparing(GetUserActivityResponse::getCreatedDate,
				Comparator.nullsLast(Comparator.reverseOrder())));

		// Pagination
		int totalRecords = responseList.size();

		if (request.getLimitFrom() != null && request.getLimitTo() != null) {

			int from = Math.max(0, Math.min(request.getLimitFrom(), totalRecords));

			int to = Math.max(from, Math.min(request.getLimitTo(), totalRecords));

			responseList = new ArrayList<>(responseList.subList(from, to));
		}

		return responseList;
	}

	// TIME FORMATTING
	private String formatTotalTime(long totalMillis) {

		long totalSeconds = totalMillis / 1000;

		long hours = totalSeconds / 3600;
		long minutes = (totalSeconds % 3600) / 60;
		long seconds = totalSeconds % 60;

		return String.format("%02d:%02d:%02d", hours, minutes, seconds);
	}

	@Override
	public UserActivityExcelGenerationResponse userActivityExcelGeneration(
			UserActivityExcelGenerationRequest userActivityExcelGenerationRequest, UserDTO userDTO) {

		logger.info("UserActivityDataServiceImpl - Inside userActivityExcelGeneration method");
		UserActivityExcelGenerationResponse userActivityExcelGenerationResponse = new UserActivityExcelGenerationResponse();

		try {

			if (!userActivityExcelGenerationRequest.getScheduledFlag()) {
				GetUserActivityRequest request = new GetUserActivityRequest();

			 request.setCommunityId(userActivityExcelGenerationRequest.getCommunityId());
				
				List<GetUserActivityResponse> list = getUserActivity(request);

				String filePath = UserActivityExcelGeneration(list, userActivityExcelGenerationRequest.getCommunityId());

				new PermissionConfig(filePath);

				userActivityExcelGenerationResponse.setFilePath(filePath);
				userActivityExcelGenerationResponse
						.setFileData(filePath != null ? fileToByteArray.encoder(filePath) : null);

				return userActivityExcelGenerationResponse;
			} else {
				String fileData = null;
				
				String filePath = userActivitypath + "/" + "UserActivityReport.xlsx";
				if (filePath != null) {
					fileData = fileToByteArray.encoder(filePath);
				}

				userActivityExcelGenerationResponse.setFilePath(filePath);

				if (fileData != null && !fileData.isEmpty()) {
					userActivityExcelGenerationResponse.setFileData(filePath != null ? fileData : null);
				} else {
					throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
				}

				return userActivityExcelGenerationResponse;
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private String UserActivityExcelGeneration(List<GetUserActivityResponse> userActivitylist, String communityId) throws IOException {

		SXSSFWorkbook workbook = new SXSSFWorkbook();
		SXSSFSheet sheet = workbook.createSheet("UserActivityReport");
		
		Collections.sort(userActivitylist, (data1, data2) -> {
	        if (data1.getCreatedDate() == null && data2.getCreatedDate() == null) {
	            return 0;
	        } else if (data1.getCreatedDate() == null) {
	            return 1;
	        } else if (data2.getCreatedDate() == null) {
	            return -1;
	        }
	        return data2.getCreatedDate().compareTo(data1.getCreatedDate());
	    });

		SXSSFRow rowhead = sheet.createRow(0);
		rowhead.createCell(0).setCellValue("User ID");
		rowhead.createCell(1).setCellValue("User Name");
		rowhead.createCell(2).setCellValue("Checked In");
		rowhead.createCell(3).setCellValue("Checked Out");
		rowhead.createCell(4).setCellValue("Created Date");
		rowhead.createCell(5).setCellValue("Total Time");
		rowhead.createCell(6).setCellValue("CheckInAddress");
		rowhead.createCell(7).setCellValue("CheckOutAddress");

		CellStyle dateStyle = workbook.createCellStyle();
		CreationHelper createHelper = workbook.getCreationHelper();
		dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd-MMM-yyyy HH:mm:ss"));

		for (int i = 0; i < userActivitylist.size(); i++) {
			SXSSFRow rows = sheet.createRow(i + 1);
			GetUserActivityResponse userActivity = userActivitylist.get(i);

			rows.createCell(0).setCellValue(userActivity.getUserId() != null ? userActivity.getUserId() : null);
			rows.createCell(1).setCellValue(userActivity.getUserName()!= null ? userActivity.getUserName() : "" );
			rows.createCell(2).setCellValue(userActivity.getUserCheckedIn()!= null ? userActivity.getUserCheckedIn() : null );
			rows.createCell(3).setCellValue(userActivity.getUserCheckedOut()!= null ? userActivity.getUserCheckedOut() : new Date());
			rows.createCell(4).setCellValue(userActivity.getCreatedDate() != null ? userActivity.getCreatedDate(): null );
			rows.createCell(5).setCellValue(userActivity.getTotalTime()!= null ? userActivity.getTotalTime(): null);
			rows.createCell(6).setCellValue(userActivity.getCheckinAddress() != null ? userActivity.getCheckinAddress() : "");
			rows.createCell(7).setCellValue(userActivity.getCheckoutAddress() != null ? userActivity.getCheckoutAddress() : "");

		
			Cell checkedInCell = rows.createCell(2);
			if (userActivity.getUserCheckedIn() != null) {
			    checkedInCell.setCellStyle(dateStyle);
			    checkedInCell.setCellValue(userActivity.getUserCheckedIn());
			} else {
			    checkedInCell.setCellValue("");
			}

			Cell checkedOutCell = rows.createCell(3);
			if (userActivity.getUserCheckedOut() != null) {
			    checkedOutCell.setCellStyle(dateStyle);
			    checkedOutCell.setCellValue(userActivity.getUserCheckedOut());
			} else {
			    checkedOutCell.setCellValue("");
			}

			Cell createdDateCell = rows.createCell(4);
			if (userActivity.getCreatedDate() != null) {
			    createdDateCell.setCellStyle(dateStyle);
			    createdDateCell.setCellValue(userActivity.getCreatedDate());
			} else {
			    createdDateCell.setCellValue("");
			}


			rows.createCell(5).setCellValue(userActivity.getTotalTime()!= null ? userActivity.getTotalTime() : "");

			if (userActivity.getCheckinAddress() != null  ) {
				rows.createCell(6).setCellValue(userActivity.getCheckinAddress() != null ? userActivity.getCheckinAddress() : "");
			}
			if(userActivity.getCheckoutAddress() != null) {
				rows.createCell(7).setCellValue(userActivity.getCheckoutAddress() != null ? userActivity.getCheckoutAddress() : "");

			}
		
		}

		String fileName = "/UserActivityReport.xlsx";
		String filePath = userActivitypath.concat(fileName);

		FileOutputStream fileOut = new FileOutputStream(filePath);
		workbook.write(fileOut);
		fileOut.close();
		workbook.dispose();
		workbook.close();

		return filePath;
	}




	
	@Scheduled(cron = "0 58 23 * * *") 
	public void scheduledUserActivityExcelGeneration() {
		if(isScheduled)
		{
	    try {
	        UserDTO userDTO = new UserDTO();
	        

	       

	       List <UserActivityData> userActivity = userActivityDataRepository.findAll();

	            GetUserActivityRequest request = new GetUserActivityRequest();
	            request.setCommunityId(userActivity.get(0).getCommunityId());

	            try {
	            	logger.error("scheduledUserActivityExcelGeneration Excel Started for Time Started {} ", System.currentTimeMillis());
	                List<GetUserActivityResponse> list = getUserActivity(request);
	                String filePath = UserActivityExcelGeneration(list, userActivity.get(0).getCommunityId());
	                logger.error("scheduledUserActivityExcelGeneration Ended for Time Ended {} ", System.currentTimeMillis());
	                logger.info("User Activity Excel Generated for Community ID: " + userActivity.get(0).getCommunityId());
	            } catch (Exception e) {
	                logger.error(e);
	                logger.error("User Activity Excel Not Generated for Community ID: " + userActivity.get(0).getCommunityId());
	            }
	        
	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }}
	}



	
	
	
	
	//Old old Logic for Checkin 
//	@Override
//	public String checkinUser(UserCheckInRequest userCheckInRequest) {
//	    Date now = new Date();
//	    Date startOfDay = getStartOfDayforCheckout(now);
//
//	    List<UserActivityData> userActivities = userActivityDataRepository
//	            .findByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserId(userCheckInRequest.getCommunityId(),userCheckInRequest.getUserId(),startOfDay, now);
//
//	    if (!userActivities.isEmpty()) {
//	        throw new RuntimeException("You have already Checked in today.");
//	    }
//	    Date userCheckedOut = null;
//	    UserActivityData userActivity = new UserActivityData();
//	    userActivity.setCommunityId(userCheckInRequest.getCommunityId());
//	    userActivity.setUserName(userCheckInRequest.getUserName());
//	    userActivity.setUserId(userCheckInRequest.getUserId());
//	    userActivity.setUserCheckedIn(now);
//		userActivity.setUserCheckedOut(userCheckedOut);
//	    userActivity.setCreatedDate(now);
//	    userActivity.setCheckinAddress(userCheckInRequest.getCheckinAddress());	
//	    userActivityDataRepository.save(userActivity);
//		return userCheckInRequest.getUserName();
//	}
	
	//old for check in 
//	@Override
//	public String checkinUser(UserCheckInRequest userCheckInRequest) {
//
//	    Date now = new Date();
//	    Date startOfDay = getStartOfDayforCheckout(now);
//
//	    // Get today's latest activity
//	    UserActivityData lastActivity = userActivityDataRepository
//	            .findFirstByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserCheckedInDesc(
//	                    userCheckInRequest.getCommunityId(),
//	                    userCheckInRequest.getUserId(),
//	                    startOfDay,
//	                    now
//	            );
//
//	    // If user is already checked in and not checked out, block
//	    if (lastActivity != null && lastActivity.getUserCheckedOut() == null) {
//	        throw new RuntimeException("You are already checked in. Please check out first.");
//	    }
//	    
//	   
//	    if(userCheckInRequest.getUserName()==null ||(userCheckInRequest.getUserName()!=null && userCheckInRequest.getUserName().equals("")))
//	    {
//	    	Query query = new Query(Criteria.where("_id").is(userCheckInRequest.getUserId()));
//	    	userCheckInRequest.setUserName(mongoTemplate.findOne(query,User.class).getUserName());
//	    	
//	    }
//	    // Allow new check-in
//	    UserActivityData userActivity = new UserActivityData();
//	    userActivity.setCommunityId(userCheckInRequest.getCommunityId());
//	    userActivity.setUserName(userCheckInRequest.getUserName());
//	    userActivity.setUserId(userCheckInRequest.getUserId());
//	    userActivity.setUserCheckedIn(now);
//	    userActivity.setUserCheckedOut(null);
//	    userActivity.setCreatedDate(now);
//	    userActivity.setCheckinAddress(userCheckInRequest.getCheckinAddress());
//
//	    userActivityDataRepository.save(userActivity);
//
//	    return userCheckInRequest.getUserName();
//	}
	
	
	//new logic for multiple check in and checkout added session 
	@Override
	public String checkinUser(UserCheckInRequest userCheckInRequest) {

	    Date now = new Date();
	    Date startOfDay = getStartOfDayforCheckout(now);

	    // find TODAY's single document for this user (one doc per user per day now, not one per session)
	    UserActivityData todayDoc = userActivityDataRepository
	            .findFirstByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserCheckedInDesc(
	                    userCheckInRequest.getCommunityId(),
	                    userCheckInRequest.getUserId(),
	                    startOfDay,
	                    now
	            );

	    if (userCheckInRequest.getUserName() == null || userCheckInRequest.getUserName().equals("")) {
	        Query query = new Query(Criteria.where("_id").is(userCheckInRequest.getUserId()));
	        userCheckInRequest.setUserName(mongoTemplate.findOne(query, User.class).getUserName());
	    }

	    if (todayDoc == null) {
	        // FIRST check-in of the day — behaves exactly like before
	        UserActivityData userActivity = new UserActivityData();
	        userActivity.setCommunityId(userCheckInRequest.getCommunityId());
	        userActivity.setUserName(userCheckInRequest.getUserName());
	        userActivity.setUserId(userCheckInRequest.getUserId());
	        userActivity.setUserCheckedIn(now);
	        userActivity.setUserCheckedOut(null);
	        userActivity.setCreatedDate(now);
	        userActivity.setCheckinAddress(userCheckInRequest.getCheckinAddress());

	        userActivityDataRepository.save(userActivity);
	        return userCheckInRequest.getUserName();
	    }

	    // A document already exists for today — check if the LATEST session is still open
	    boolean isCurrentlyCheckedIn;
	    if (!todayDoc.getSessions().isEmpty()) {
	        UserActivityData.SessionEntry lastSession = todayDoc.getSessions().get(todayDoc.getSessions().size() - 1);
	        isCurrentlyCheckedIn = lastSession.getUserCheckedOut() == null;
	    } else {
	        isCurrentlyCheckedIn = todayDoc.getUserCheckedOut() == null;
	    }

	    if (isCurrentlyCheckedIn) {
	        throw new RuntimeException("You are already checked in. Please check out first.");
	    }

	    // append a NEW session entry — top-level fields stay untouched
	    UserActivityData.SessionEntry newSession = new UserActivityData.SessionEntry(now, userCheckInRequest.getCheckinAddress());
	    todayDoc.getSessions().add(newSession);

	    userActivityDataRepository.save(todayDoc);
	    return userCheckInRequest.getUserName();
	}

//old old checkout Logic 
//	@Override
//	public String checkoutUser(UserCheckoutRequest userCheckoutRequest) {
//		Date now = new Date();
//		Date startOfDayout = getStartOfDayforCheckout(now);
//
//
//		UserActivityData userActivityOptional = userActivityDataRepository
//				.findByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserId(userCheckoutRequest.getCommunityId(),userCheckoutRequest.getUserId() ,startOfDayout, now)
//				.get(0);
//
//		if (userActivityOptional.getUserCheckedOut() != null) {
//			throw new RuntimeException("You have already Checked out today.");
//		}
//
//		
//		
//		userActivityOptional.setUserCheckedOut(now);
//		userActivityOptional.setCheckoutAddress(userCheckoutRequest.getCheckoutAddress());
//		userActivityDataRepository.save(userActivityOptional);
//		return userCheckoutRequest.getUserName();
//	}
	
	//old logic 
//	@Override
//	public String checkoutUser(UserCheckoutRequest userCheckoutRequest) {
//
//	    Date now = new Date();
//	    Date startOfDay = getStartOfDayforCheckout(now);
//
//	    // Fetch today's latest activity
//	    UserActivityData lastActivity = userActivityDataRepository
//	            .findFirstByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserCheckedInDesc(
//	                    userCheckoutRequest.getCommunityId(),
//	                    userCheckoutRequest.getUserId(),
//	                    startOfDay,
//	                    now
//	            );
//
//	    // No check-in today
//	    if (lastActivity == null) {
//	        throw new RuntimeException("You have not checked in today.");
//	    }
//
//	    // Already checked out
//	    if (lastActivity.getUserCheckedOut() != null) {
//	        throw new RuntimeException("You have already checked out.");
//	    }
//
//	    // Perform checkout on the latest active check-in
//	    lastActivity.setUserCheckedOut(now);
//	    lastActivity.setCheckoutAddress(userCheckoutRequest.getCheckoutAddress());
//	    // ---- Calculate Effective Hours ----
//	    Date checkInTime = lastActivity.getUserCheckedIn();
//	    long diffMillis = now.getTime() - checkInTime.getTime();
//
//	    double hours = diffMillis / (1000.0 * 60 * 60);   // millis → hours
//	    double roundedHours = Math.round(hours * 100.0) / 100.0; // 2 decimal places
//
//	    lastActivity.setEffectiveHours(roundedHours);
//	    // -----------------------------------
//	    userActivityDataRepository.save(lastActivity);
//
//	    return userCheckoutRequest.getUserName();
//	}
	
	//new logic for multiple check out and checkout added session 
	@Override
	public String checkoutUser(UserCheckoutRequest userCheckoutRequest) {

	    Date now = new Date();
	    Date startOfDay = getStartOfDayforCheckout(now);

	    UserActivityData todayDoc = userActivityDataRepository
	            .findFirstByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserCheckedInDesc(
	                    userCheckoutRequest.getCommunityId(),
	                    userCheckoutRequest.getUserId(),
	                    startOfDay,
	                    now
	            );

	    if (todayDoc == null) {
	        throw new RuntimeException("You have not checked in today.");
	    }

	    if (!todayDoc.getSessions().isEmpty()) {
	        // an extra session is open — close THAT one
	        UserActivityData.SessionEntry lastSession = todayDoc.getSessions().get(todayDoc.getSessions().size() - 1);

	        if (lastSession.getUserCheckedOut() != null) {
	            throw new RuntimeException("You have already checked out.");
	        }

	        lastSession.setUserCheckedOut(now);
	        lastSession.setCheckoutAddress(userCheckoutRequest.getCheckoutAddress());

	        long diffMillis = now.getTime() - lastSession.getUserCheckedIn().getTime();
	        double hours = diffMillis / (1000.0 * 60 * 60);
	        lastSession.setEffectiveHours(Math.round(hours * 100.0) / 100.0);

	    } else {
	        // no extra sessions yet — this is closing the FIRST (top-level) check-in, exactly as before
	        if (todayDoc.getUserCheckedOut() != null) {
	            throw new RuntimeException("You have already checked out.");
	        }

	        todayDoc.setUserCheckedOut(now);
	        todayDoc.setCheckoutAddress(userCheckoutRequest.getCheckoutAddress());

	        long diffMillis = now.getTime() - todayDoc.getUserCheckedIn().getTime();
	        double hours = diffMillis / (1000.0 * 60 * 60);
	        todayDoc.setEffectiveHours(Math.round(hours * 100.0) / 100.0);
	    }

	    userActivityDataRepository.save(todayDoc);
	    return userCheckoutRequest.getUserName();
	}
//	@Override
//	public Map<String, Object> isUserCheckedInToday(String communityId, Long userId) {
//
//	    Date now = new Date();
//	    Date startOfDay = getStartOfDayforCheckout(now);
//
//	    Map<String, Object> data = new HashMap<>();
//
//	    // Always fetch today's LATEST entry
//	    UserActivityData lastActivity = userActivityDataRepository
//	            .findFirstByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserCheckedInDesc(
//	                    communityId,
//	                    userId,
//	                    startOfDay,
//	                    now
//	            );
//
//	    // No activity today
//	    if (lastActivity == null) {
//	        data.put("hasCheckedIn", false);
//	        return data;
//	    }
//
//	    // If latest entry is still active
//	    if (lastActivity.getUserCheckedOut() == null) {
//	        data.put("hasCheckedIn", true);
//	        data.put("checkedInTime", lastActivity.getUserCheckedIn());
//	        return data;
//	    }
//
//	    // Latest entry already checked out
//	    data.put("hasCheckedIn", false);
//	    return data;
//	}
//
	
	@Override
	public Map<String, Object> isUserCheckedInToday(String communityId, Long userId) {

	    Date now = new Date();
	    Date startOfDay = getStartOfDayforCheckout(now);

	    Map<String, Object> data = new HashMap<>();

	    UserActivityData lastActivity = userActivityDataRepository
	            .findFirstByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserCheckedInDesc(
	                    communityId,
	                    userId,
	                    startOfDay,
	                    now
	            );

	    if (lastActivity == null) {
	        data.put("hasCheckedIn", false);
	        return data;
	    }

	    // Check the LATEST session — either the last item in "sessions", or the top-level pair if none exist
	    List<UserActivityData.SessionEntry> sessions = lastActivity.getSessions();

	    Date currentCheckedInTime;
	    boolean stillCheckedIn;

	    if (sessions != null && !sessions.isEmpty()) {
	        UserActivityData.SessionEntry lastSession = sessions.get(sessions.size() - 1);
	        stillCheckedIn = lastSession.getUserCheckedOut() == null;
	        currentCheckedInTime = lastSession.getUserCheckedIn();
	    } else {
	        stillCheckedIn = lastActivity.getUserCheckedOut() == null;
	        currentCheckedInTime = lastActivity.getUserCheckedIn();
	    }

	    if (stillCheckedIn) {
	        data.put("hasCheckedIn", true);
	        data.put("checkedInTime", currentCheckedInTime);
	        return data;
	    }

	    data.put("hasCheckedIn", false);
	    return data;
	}

//	private Date getStartOfDay(Date date) {
//		Calendar calendar = Calendar.getInstance();
//		calendar.setTime(date);
//		calendar.set(Calendar.HOUR_OF_DAY, 00);
//		calendar.set(Calendar.MINUTE, 00);
//		calendar.set(Calendar.SECOND, 59);
//		calendar.set(Calendar.MILLISECOND, 59);
//		return calendar.getTime();
//	}
	
	private Date getStartOfDayforCheckout(Date date) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		calendar.set(Calendar.HOUR_OF_DAY, 00);
		calendar.set(Calendar.MINUTE, 00);
		calendar.set(Calendar.SECOND, 00);
		calendar.set(Calendar.MILLISECOND, 00);
		return calendar.getTime();
	}
	
	

//	@Scheduled(cron = "0 50 23 * * ?")
//	public void automaticCheckout() {
//		if (isScheduled) {
//			Date now = new Date();
//			Date startDay = getStartOfDay2(now);
//			Date endOfDay = getEndOfDay(now);
//			logger.error("Automated Checkout Time Started {} ", System.currentTimeMillis());
//			Query query = new Query();
//			query.addCriteria(Criteria.where("userCheckedIn").gte(startDay).lte(endOfDay));
//			query.addCriteria(Criteria.where("userCheckedOut").is(null));
//
//			List<String> checkoutMissingIds = mongoTemplate.find(query, UserActivityData.class).stream()
//					.map(UserActivityData::getId).collect(Collectors.toList());
//
//			if (!checkoutMissingIds.isEmpty()) {
//				Query updateQuery = new Query();
//				updateQuery.addCriteria(Criteria.where("_id").in(checkoutMissingIds));
//
//				Update checkOutUpdate = new Update();
//				checkOutUpdate.set("userCheckedOut", now);
//
//				mongoTemplate.updateMulti(updateQuery, checkOutUpdate, UserActivityData.class);
//				logger.error("Automated Checkout Time Ended {} ", System.currentTimeMillis());
//			}
//					}
//	}


	
	@Scheduled(cron = "0 50 23 * * ?", zone = "Africa/Johannesburg")
//	@Scheduled(cron = "0 15 12 * * ?", zone = "Asia/Kolkata")
//	@Scheduled(cron = "0 59 11 * * ?")
	public void automaticCheckout() {
		if(serverName!=null && !"NG".equalsIgnoreCase(serverName))
		{
		    logger.info("automaticCheckout skipped because serverName = {}", serverName);
			return ;
		}
		logger.info("automaticCheckout called. serverName = {}", serverName);
	        Date now = new Date();
	        Date startDay = getStartOfDay2(now);
	        Date endOfDay = getEndOfDay(now);
	        boolean autoCheckoutPerformed = false;

	        logger.error("Automated Checkout Time Started {} ", System.currentTimeMillis());

	        // 1️⃣ Get all active users for community for Staff
	        Query activeUsersQuery = new Query();
	        activeUsersQuery.addCriteria(Criteria.where("communityId").is("e35272e4e1c3a84cf32dc071240d80b6"));
	        activeUsersQuery.addCriteria(Criteria.where("isActive").is(true));
	        activeUsersQuery.addCriteria(Criteria.where("roleId").in(1084,1227));
	        //activeUsersQuery.addCriteria(Criteria.where("userType").nin(Arrays.asList("Applicant", "GuestUser", "Admin", "SuperAdmin")));
	        activeUsersQuery.with(Sort.by(Sort.Direction.ASC, "userName"));
	        activeUsersQuery.collation(Collation.of("en").strength(Collation.ComparisonLevel.secondary()));
	        List<User> activeUsers = mongoTemplate.find(activeUsersQuery, User.class);

	        // 2️⃣ Get today's UserActivityData
	        Query activityQuery = new Query();
	        activityQuery.addCriteria(Criteria.where("userCheckedIn").gte(startDay).lte(endOfDay));
	        List<UserActivityData> todaysActivities = mongoTemplate.find(activityQuery, UserActivityData.class);

	        Map<Long, List<UserActivityData>> activityMap = todaysActivities.stream()
	                .collect(Collectors.groupingBy(
	                        UserActivityData::getUserId,
	                        Collectors.collectingAndThen(
	                                Collectors.toList(),
	                                list -> {
	                                    list.sort(Comparator.comparing(UserActivityData::getUserCheckedIn));
	                                    return list;
	                                }
	                        )
	                ));

	        // 3️⃣ Build Table HTML
	        StringBuilder bodyBuilder = new StringBuilder();
	        //old code 
//	        bodyBuilder.append("<h3>Daily Attendance Report</h3>");
//	        //bodyBuilder.append("<p><b>Date:</b> ").append(new SimpleDateFormat("yyyy-MM-dd").format(now)).append("</p>");
//	        bodyBuilder.append("<p><b>Date:</b> ")
//	        .append(new SimpleDateFormat("yyyy-MM-dd") {{
//	            setTimeZone(TimeZone.getTimeZone("Africa/Johannesburg"));
//	        }}.format(now))
//	        .append("</p>");
//	        bodyBuilder.append("<table border='1' cellpadding='5' cellspacing='0' style='border-collapse: collapse;'>");
//	        bodyBuilder.append("<tr style='background-color:#f2f2f2;'>")
//	                .append("<th>Name</th><th>Status</th><th>Check-In</th><th>Check-Out</th><th>Remarks</th>")
//	                .append("</tr>");
	        bodyBuilder.append("<h3>Daily Attendance Report</h3>");

	     // Date in South Africa Time
	     bodyBuilder.append("<p><b>Date:</b> ")
	         .append(new SimpleDateFormat("yyyy-MM-dd") {{
	             setTimeZone(TimeZone.getTimeZone("Africa/Johannesburg"));
	         }}.format(now))
	         .append("</p>");

	     bodyBuilder.append("<table border='1' cellpadding='5' cellspacing='0' style='border-collapse: collapse;'>");

	     // Table Header (with new columns)
	     bodyBuilder.append("<tr style='background-color:#f2f2f2;'>")
	         .append("<th>Name</th>")
	         .append("<th>Status</th>")
	         .append("<th>Check-In</th>")
	         .append("<th>Check-Out</th>")
	         .append("<th>Checked-In Address</th>")
	         .append("<th>Checked-Out Address</th>")
	         .append("<th>Remarks</th>")
	         .append("</tr>");

	        List<String> missingCheckoutIds = new ArrayList<>();

	        for (User user : activeUsers) {

	            List<UserActivityData> activities = activityMap.get(user.getId());

	            // No activity today
	            if (activities == null || activities.isEmpty()) {
	                bodyBuilder.append("<tr>")
	                        .append("<td>").append(user.getUserName()).append("</td>")
	                        .append("<td>❌ Not Checked-In</td>")
	                        .append("<td>-</td>")
	                        .append("<td>-</td>")
	                        .append("<td></td>")
	                        .append("<td></td>")
	                        .append("<td>User did not check-in today</td>")
	                        .append("</tr>");
	                continue;
	            }

//	            int rowSpan = activities.size();

//	            boolean isFirstRow = true;

	            for (UserActivityData activity : activities) {

	                String status;
	                String remarks = "";
	                String checkOut = "-";

	                String checkIn = formatDate(activity.getUserCheckedIn());
	                String checkInAddress = activity.getCheckinAddress();
	                String checkOutAddress = activity.getCheckoutAddress();
	                List<UserActivityData.SessionEntry> sessions = activity.getSessions();

	                if (sessions == null) {
	                    sessions = new ArrayList<>();
	                }
	                
		            int rowSpan = 1 + sessions.size();
		            boolean isFirstRow = true;
		            
	                if (activity.getUserCheckedOut() == null) {
	                    status = "✅ Checked-In & Checked-Out";
	                    remarks = "Auto-checked out by system";
	                    checkOut = formatDate(now);
	                    missingCheckoutIds.add(activity.getId());
	                } else {
	                    status = "✅ Checked-In & Checked-Out";
	                    if (Boolean.TRUE.equals(activity.getAutoCheckOut())) {
	                        remarks = "Auto-checked out by system";
	                    }
	                    checkOut = formatDate(activity.getUserCheckedOut());
	                }

	                bodyBuilder.append("<tr>");

	                // Print Name only once with rowspan
	                if (isFirstRow) {
	                    bodyBuilder.append("<td rowspan='").append(rowSpan).append("'>")
	                            .append(user.getUserName())
	                            .append("</td>");
	                    isFirstRow = false;
	                }

	                bodyBuilder.append("<td>").append(status).append("</td>")
	                        .append("<td>").append(checkIn).append("</td>")
	                        .append("<td>").append(checkOut).append("</td>")
	                        .append("<td>").append(checkInAddress == null ? "" : checkInAddress).append("</td>")
	                        .append("<td>").append(checkOutAddress == null ? "" : checkOutAddress).append("</td>")
	                        .append("<td>").append(remarks).append("</td>")
	                        .append("</tr>");

					// ==========================================
					// ADDITIONAL SESSION ROWS
					// ==========================================
	                boolean sessionUpdated = false;
					for (UserActivityData.SessionEntry session : sessions) {

						String sessionStatus;
						String sessionRemarks = "";
						

						String sessionCheckIn = formatDate(session.getUserCheckedIn());
						String sessionCheckOut = formatDate(session.getUserCheckedOut());

						String sessionCheckInAddress = session.getCheckinAddress();
						String sessionCheckOutAddress = session.getCheckoutAddress();
                        
//						if (session.getUserCheckedOut() == null) {
//
//						    sessionStatus = "✅ Checked-In & Auto Check-Out";
//
//						    session.setUserCheckedOut(now);
//						    session.setAutoCheckOut(true);   // ADD THIS
//
//						    sessionCheckOut = formatDate(now);
//
//						    sessionRemarks = "Auto-checked out by system";
//
//						    if (session.getUserCheckedIn() != null) {
//
//						        long diffMillis =
//						                now.getTime() - session.getUserCheckedIn().getTime();
//
//						        double hours =
//						                diffMillis / (1000.0 * 60 * 60);
//
//						        double roundedHours =
//						                Math.round(hours * 100.0) / 100.0;
//
//						        session.setEffectiveHours(roundedHours);
//						    }
//
//						    sessionUpdated = true;   // ⭐ VERY IMPORTANT
//						}
//				
//						else {
//					 
//							sessionStatus = "✅ Checked-In & Checked-Out";
//						}
						
						if (session.getUserCheckedOut() == null) {

						    // Still checked in, so auto checkout now
						    sessionStatus = "✅ Checked-In & Auto Checked-Out ";

						    session.setUserCheckedOut(now);
						    session.setAutoCheckOut(true);

						    sessionCheckOut = formatDate(now);

						    sessionRemarks = "Auto-checked out by system";

						    if (session.getUserCheckedIn() != null) {

						        long diffMillis =
						                now.getTime() - session.getUserCheckedIn().getTime();

						        double hours =
						                diffMillis / (1000.0 * 60 * 60);

						        double roundedHours =
						                Math.round(hours * 100.0) / 100.0;

						        session.setEffectiveHours(roundedHours);
						    }

						    sessionUpdated = true;
						    autoCheckoutPerformed = true;

						} else {

						    sessionStatus = "✅ Checked-In & Checked-Out";

						    // IMPORTANT
						    if (Boolean.TRUE.equals(session.getAutoCheckOut())) {
						        sessionRemarks = "Auto-checked out by system";
						    }
						}

						bodyBuilder.append("<tr>");

						bodyBuilder.append("<td>").append(sessionStatus).append("</td>");

						bodyBuilder.append("<td>").append(sessionCheckIn).append("</td>");

						bodyBuilder.append("<td>").append(sessionCheckOut).append("</td>");

						bodyBuilder.append("<td>").append(sessionCheckInAddress == null ? "" : sessionCheckInAddress)
								.append("</td>");

						bodyBuilder.append("<td>").append(sessionCheckOutAddress == null ? "" : sessionCheckOutAddress)
								.append("</td>");

						bodyBuilder.append("<td>").append(sessionRemarks).append("</td>");

						bodyBuilder.append("</tr>");
					}

					if (sessionUpdated) {
					    activity.setSessions(sessions);
					    userActivityDataRepository.save(activity);
					}
	            }
	        }

	        bodyBuilder.append("</table>");

	        // 4️⃣ Perform automatic checkout for missing checkout users
	        if (!missingCheckoutIds.isEmpty()) {
	            Query updateQuery = new Query(Criteria.where("_id").in(missingCheckoutIds));
	            Update checkOutUpdate = new Update().set("userCheckedOut", now)
	            		.set("autoCheckOut",true);
	            mongoTemplate.updateMulti(updateQuery, checkOutUpdate, UserActivityData.class);
	        }

	        // 5️⃣ Send email
	        String mailFrom = "imonitor@duretechnologies.com";
	       // List<String> mailTo = Arrays.asList("katy@ubunyefoundation.co.za", "lumka@ubunyefoundation.co.za");

	        logger.info("Mail From: {}", mailFrom);
	        logger.info("Mail To: {}", checkOutEmail);
	        MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(
	                mailFrom,
	                checkOutEmail,
	                null,
	                "Daily Attendance Report",
	                bodyBuilder.toString()
	        );

	        try {
	        	  logger.info("Starting email sending...");
				sendgridMailUtility.sendEmail(mailUtilityDTO);
				logger.info("Email sent successfully.");
			} catch (Exception e) {
				// TODO Auto-generated catch block
				   logger.error("Email sending failed.", e);
				e.printStackTrace();
			}
	        logger.error("Automated Checkout Time Ended {} ", System.currentTimeMillis());
	}

//	private String formatDate(Date date) {
//	    return (date != null) ? new SimpleDateFormat("HH:mm:ss").format(date) : "-";
//	}
	
	private String formatDate(Date date) {
	    if (date == null) return "-";
	    SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
	    sdf.setTimeZone(TimeZone.getTimeZone("Africa/Johannesburg")); // ✅ SA Time
	    return sdf.format(date);
	}

	
	
    private Date getEndOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }
    
    private Date getStartOfDay2(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 00);
        calendar.set(Calendar.MINUTE, 00);
        calendar.set(Calendar.SECOND, 00);
        calendar.set(Calendar.MILLISECOND, 00);
        return calendar.getTime();
    }
	
}
