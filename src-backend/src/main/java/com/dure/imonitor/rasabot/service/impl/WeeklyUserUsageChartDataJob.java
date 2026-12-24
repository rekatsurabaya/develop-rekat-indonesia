package com.dure.imonitor.rasabot.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.rasabot.repos.WeeklyUserUsageChartDataRepository;


@Service
public class WeeklyUserUsageChartDataJob {
	
	Logger logger = LoggerFactory.getLogger(WeeklyUserUsageChartDataJob.class);
	
	@Autowired
	public WeeklyUserUsageChartDataRepository weeklyUserUsageChartDataRepository;
	
	@Autowired
	public CommunityRepository communityRepository;
	
	@Autowired
	public RasabotServiceImpl rasabotServiceImpl;
	
	/*@Scheduled(cron = "0 55 23 * * *")
	public void jobtriggerForAIBotDataExport() {
		try {
			List<Community> communityList = communityRepository.findAll();
			for(Community community : communityList) {
				GetWeeklyDashboardChartDataRequest getWeeklyDashboardChartDataRequest = new GetWeeklyDashboardChartDataRequest();
				getWeeklyDashboardChartDataRequest.setCommunityId(community.getId());
				logger.info("job started for "+getWeeklyDashboardChartDataRequest.getCommunityId());
				rasabotServiceImpl.synchWeeklyDashboardChartDataChannelWiseUsingFirebase(getWeeklyDashboardChartDataRequest, new UserDTO());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}*/
	
}
