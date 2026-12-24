package com.dure.imonitor.cases.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.OverviewProgramDashboardData;


@Repository
public interface OverviewProgramDashboardDataRepository extends MongoRepository<OverviewProgramDashboardData, Long> {

	List<OverviewProgramDashboardData> findByCommunityId(String communityId);

	List<OverviewProgramDashboardData> findByCommunityIdAndUserRegistrationQuestions_QuestionIdAndUserRegistrationQuestions_QuestionOptionName(
			String communityId, Long userRegistrationQuestionId, String userRegistrationQuestionIdResponse);

	List<OverviewProgramDashboardData> findByCommunityIdAndUserRegistrationQuestions_QuestionId(String communityId,
			Long userRegistrationQuestionId);

}
