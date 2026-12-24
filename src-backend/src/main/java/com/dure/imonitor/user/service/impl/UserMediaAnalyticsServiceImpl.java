package com.dure.imonitor.user.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.UserMediaAnalytics;
import com.dure.imonitor.user.repos.UserMediaAnalyticsRepository;
import com.dure.imonitor.user.request.GetClicksCountSummaryRequest;
import com.dure.imonitor.user.request.GetClicksDataSummaryRequest;
import com.dure.imonitor.user.request.UserMediaAnalyticsRequest;
import com.dure.imonitor.user.response.ClicksCountSummaryResponse;
import com.dure.imonitor.user.response.ClicksCountSummaryResponseWrapper;
import com.dure.imonitor.user.response.ClicksDataSummaryResponse;
import com.dure.imonitor.user.response.UserMediaAnalyticsResponse;
import com.dure.imonitor.user.service.UserMediaAnalyticsService;

import jakarta.validation.Valid;

@Service
public class UserMediaAnalyticsServiceImpl implements UserMediaAnalyticsService {

	private static final Logger logger = LogManager.getLogger(UserMediaAnalyticsServiceImpl.class);

	@Autowired
	UserMediaAnalyticsRepository userMediaAnalyticsRepository;

	@Override
	public UserMediaAnalyticsResponse saveUserDetailsOnClicks(
			@Valid UserMediaAnalyticsRequest userMediaAnalyticsRequest, UserDTO userDTO) {

		UserMediaAnalyticsResponse response = new UserMediaAnalyticsResponse();

		try {
			if (userMediaAnalyticsRequest == null) {
				response.setMessage("UserMediaAnalytics object is null or invalid userId.");
				return response;
			}

			if (userMediaAnalyticsRequest.getVideoId() == null || userMediaAnalyticsRequest.getVideoId().isEmpty()) {
				response.setMessage("VideoId is required.");
				return response;
			}

			UserMediaAnalytics userAnalytics = new UserMediaAnalytics();
			userAnalytics.setCommunityId(userMediaAnalyticsRequest.getCommunityId());
			userAnalytics.setVideoLink(userMediaAnalyticsRequest.getVideoLink());
			userAnalytics.setUserId(userMediaAnalyticsRequest.getUserId());
			userAnalytics.setVideoId(userMediaAnalyticsRequest.getVideoId());
			userAnalytics.setStartDate(new Date());
			userAnalytics.setEndDate(new Date());

			userMediaAnalyticsRepository.insert(userAnalytics);
			response.setMessage("UserMediaAnalytics saved successfully.");

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

		return response;
	}

	@Override
	public ClicksCountSummaryResponseWrapper getClicksSummary(GetClicksCountSummaryRequest request) {
	    ClicksCountSummaryResponseWrapper responseWrapper = new ClicksCountSummaryResponseWrapper();
	    List<ClicksCountSummaryResponse> responseList = new ArrayList<>();
	    UserMediaAnalytics userMediaAnalytics = new UserMediaAnalytics();

	    try {
	        Date startDate = request.getStartDate();
	        Date endDate = request.getEndDate();
	        List<String> videoIds = request.getVideoIds();

	        if ((startDate == null && endDate == null && videoIds == null || videoIds.isEmpty())) {
	            // No start date, end date, and video IDs provided, fetch data for all videos
	            List<String> allVideoIds = getAllVideoIds();
	            for (String videoId : allVideoIds) {
	                ClicksCountSummaryResponse clicksSummary = fetchClicksSummaryForVideoId(videoId, startDate, endDate);
	                responseList.add(clicksSummary);
	            }
	        } 
	        else if (startDate != null && endDate != null && (videoIds == null || videoIds.isEmpty())) {
	            // Start date and end date provided, but no video IDs provided, fetch data for all videos between the date range
	            List<String> allVideoIds = getAllVideoIds();
	            for (String videoId : allVideoIds) {
	                ClicksCountSummaryResponse clicksSummary = fetchClicksSummaryForVideoId(videoId, startDate, endDate);
	                responseList.add(clicksSummary);
	            }
	        
	        } else {
	            // Fetch data for each video ID provided
	            for (String videoId : videoIds) {
	                ClicksCountSummaryResponse clicksSummary = fetchClicksSummaryForVideoId(videoId, startDate, endDate);
	                responseList.add(clicksSummary);
	            }
	        }

	        responseWrapper.setClickCountsummaries(responseList);

	    } catch (Exception e) {
	        ClicksCountSummaryResponse errorResponse = new ClicksCountSummaryResponse();
	        errorResponse.setMessage("Error occurred while retrieving clicks summary.");

	        responseList.clear();
	        responseList.add(errorResponse);

	        responseWrapper.setClickCountsummaries(responseList);
	        logger.error("Error occurred while retrieving clicks summary: ", e);
	    }

	    return responseWrapper;
	}

	private ClicksCountSummaryResponse fetchClicksSummaryForVideoId(String videoId, Date startDate, Date endDate) {
	    ClicksCountSummaryResponse clicksSummary = new ClicksCountSummaryResponse();
	    clicksSummary.setVideoId(videoId);

	    if (startDate != null && endDate != null) {
	        // Fetch clicks summary for the given video ID and date range
	        long clicksbetweenDates = userMediaAnalyticsRepository.countByStartDateGreaterThanEqualAndEndDateLessThanEqualAndVideoIdIn(startDate, endDate, videoId);
	        clicksSummary.setClicksbetweenDates(clicksbetweenDates);

	        List<UserMediaAnalytics> totalClicks = userMediaAnalyticsRepository.findByVideoIdInAndStartDateBetween(videoId, startDate, endDate);
	        long totalClicksCount = totalClicks.size();
	        clicksSummary.setTotalClicksCount(totalClicksCount);

	        List<UserMediaAnalytics> userClicks = userMediaAnalyticsRepository.findByVideoIdInAndStartDateBetween(videoId, startDate, endDate);
	        Set<Long> uniqueUserClicks = new HashSet<>();
	        for (UserMediaAnalytics click : userClicks) {
	            if (click.getUserId() != null) {
	                uniqueUserClicks.add(click.getUserId());
	            }
	        }
	        long uniqueClicksCount = uniqueUserClicks.size();
	        clicksSummary.setUniqueClicksCount(uniqueClicksCount);
	    } else {
	        // Fetch clicks summary for the given video ID without considering the date range
	        List<UserMediaAnalytics> totalClicks = userMediaAnalyticsRepository.findByVideoIdIn(videoId);
	        long totalClicksCount = totalClicks.size();
	        clicksSummary.setTotalClicksCount(totalClicksCount);

	        List<UserMediaAnalytics> userClicks = userMediaAnalyticsRepository.findByVideoIdIn(videoId);
	        Set<Long> uniqueUserClicks = new HashSet<>();
	        for (UserMediaAnalytics click : userClicks) {
	            if (click.getUserId() != null) {
	                uniqueUserClicks.add(click.getUserId());
	            }
	        }
	        long uniqueClicksCount = uniqueUserClicks.size();
	        clicksSummary.setUniqueClicksCount(uniqueClicksCount);
	    }

	    return clicksSummary;
	}


	private List<String> getAllVideoIds() {
	    List<String> allVideoIds = new ArrayList<>();

	    // Fetch all video IDs from your data source and add them to the list
	    List<UserMediaAnalytics> userMediaAnalyticsList = userMediaAnalyticsRepository.findAll();
	    for (UserMediaAnalytics analytics : userMediaAnalyticsList) {
	        String videoId = analytics.getVideoId();
	        if (!allVideoIds.contains(videoId)) {
	            allVideoIds.add(videoId);
	        }
	    }

	    return allVideoIds;
	}

	@Override
	public List<ClicksDataSummaryResponse> getClicksDataSummary(GetClicksDataSummaryRequest request) {
		List<UserMediaAnalytics> ClickUsersData;

		if (request.getVideoId() != null && request.getStartDate() != null && request.getEndDate() != null) {
			ClickUsersData = userMediaAnalyticsRepository.findByVideoIdAndStartDateBetween(request.getVideoId(),
					request.getStartDate(), request.getEndDate());

		} else if (request.getVideoId() != null) {
			ClickUsersData = userMediaAnalyticsRepository.findByVideoId(request.getVideoId());

		} else if (request.getStartDate() != null && request.getEndDate() != null) {
			ClickUsersData = userMediaAnalyticsRepository.findByStartDateBetween(request.getStartDate(),
					request.getEndDate());

		} else {
			ClickUsersData = userMediaAnalyticsRepository.findAll();
		}

		List<ClicksDataSummaryResponse> responseList = new ArrayList<>();

		for (UserMediaAnalytics clicksData : ClickUsersData) {
			ClicksDataSummaryResponse clickDataResponse = new ClicksDataSummaryResponse();
			clickDataResponse.setVideoLink(clicksData.getVideoLink());
			clickDataResponse.setUserId(clicksData.getUserId());
			clickDataResponse.setCommunityId(clicksData.getCommunityId());
			clickDataResponse.setStartDate(clicksData.getStartDate());
			clickDataResponse.setEnddate(clicksData.getEndDate());
			responseList.add(clickDataResponse);
		}

		return responseList;
	}

}
