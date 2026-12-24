package com.dure.imonitor.rasabot.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.rasabot.model.WeeklyUserUsageChartData;

@Repository
public interface WeeklyUserUsageChartDataRepository extends MongoRepository<WeeklyUserUsageChartData, Long>{

	boolean existsByCommunityId(String communityId);
	
	WeeklyUserUsageChartData findByCommunityId(String communityId);

	void deleteByCommunityId(String communityId);
}
