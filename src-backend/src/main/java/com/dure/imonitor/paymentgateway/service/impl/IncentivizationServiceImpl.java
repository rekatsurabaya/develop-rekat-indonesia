package com.dure.imonitor.paymentgateway.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.paymentgateway.pojo.GetUserListByMaxSurveyPojo;
import com.dure.imonitor.paymentgateway.pojo.UserDetailsForIncentivization;
import com.dure.imonitor.paymentgateway.request.GetUserListByMaxSurveyRequest;
import com.dure.imonitor.paymentgateway.response.GetUserListByMaxSurveyResponse;
import com.dure.imonitor.paymentgateway.service.IncentivizationService;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.repos.UserRepository;

@Service
public class IncentivizationServiceImpl implements IncentivizationService {

	private static final Logger logger = LogManager.getLogger(IncentivizationServiceImpl.class);

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CaseSetSurveyRepository caseSetSurveyRepository;

	@Override
	public GetUserListByMaxSurveyResponse getUserListByMaxSurvey(
			GetUserListByMaxSurveyRequest getUserListByMaxSurveyRequest, UserDTO userDTO) {

		logger.info("IncentivizationServiceImpl - Inside getUserListByMaxSurvey method");

		try {
			List<User> communityUserList = userRepository
					.findByCommunityId(getUserListByMaxSurveyRequest.getCommunityId());

			Map<Long, Long> surveyCountsOfUser = new HashMap<Long, Long>();
			communityUserList.forEach((i) -> {
				surveyCountsOfUser.put(i.getId(),
						caseSetSurveyRepository.countByCommunityIdAndUserIdAndSurveyId(
								getUserListByMaxSurveyRequest.getCommunityId(), i.getId(),
								getUserListByMaxSurveyRequest.getSurveyId()));
			});

			if (getUserListByMaxSurveyRequest.getLimit() != null) {
				if (getUserListByMaxSurveyRequest.getLimit() >= 30)
					getUserListByMaxSurveyRequest.setLimit(30);
			} else
				getUserListByMaxSurveyRequest.setLimit(10);

			Map<Long, Long> surveyCountsOfUserDesc = surveyCountsOfUser.entrySet().stream()
					.sorted((Map.Entry.<Long, Long>comparingByValue().reversed()))
					.limit((int) getUserListByMaxSurveyRequest.getLimit()).collect(Collectors.toMap(Map.Entry::getKey,
							Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));

			List<GetUserListByMaxSurveyPojo> userListByMaxSurvey = new ArrayList<GetUserListByMaxSurveyPojo>();
			surveyCountsOfUserDesc.forEach((k, v) -> {
				if (userRepository.existsByIdAndCommunityId(k, getUserListByMaxSurveyRequest.getCommunityId())) {
					GetUserListByMaxSurveyPojo getUserListByMaxSurveyPojo = new GetUserListByMaxSurveyPojo();
					getUserListByMaxSurveyPojo.setSurveyCount(v);
					UserDetailsForIncentivization userDetailsForIncentivization = new UserDetailsForIncentivization();
					userDetailsForIncentivization.setId(k);

					User user = userRepository.findById(k).get();
					userDetailsForIncentivization.setUserName(user.getUserName());

					Profile userProfile = new Profile();
					if (user.getProfile() != null) {
						userProfile = user.getProfile();
						userDetailsForIncentivization.setPhoneNumber(userProfile.getPhoneNumber());
						userDetailsForIncentivization.setNickname(userProfile.getNickName());
					} else {
						userDetailsForIncentivization.setNickname(null);
						userDetailsForIncentivization.setPhoneNumber(null);
					}
					getUserListByMaxSurveyPojo.setUserDetailsForIncentivization(userDetailsForIncentivization);
					getUserListByMaxSurveyPojo.setUserRank(userListByMaxSurvey.size() + 1);

					userListByMaxSurvey.add(getUserListByMaxSurveyPojo);
				}
			});

			GetUserListByMaxSurveyResponse getUserListByMaxSurveyResponse = new GetUserListByMaxSurveyResponse();
			getUserListByMaxSurveyResponse.setUserListByMaxSurvey(userListByMaxSurvey);
			getUserListByMaxSurveyResponse.setCommunityId(getUserListByMaxSurveyRequest.getCommunityId());
			getUserListByMaxSurveyResponse.setSurveyId(getUserListByMaxSurveyRequest.getSurveyId());
			return getUserListByMaxSurveyResponse;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

}
