package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigCommunity;

@Repository
public interface ChartConfigCommunityRepository extends MongoRepository<ChartConfigCommunity, Long> {

	List<ChartConfigCommunity> findByChartConfigId(Long chartConfigId);
	
	List<ChartConfigCommunity> findByCommunityIdAndComponentIdAndLanguageId(String communityId, Long componentId, Long languageId);
	
	ChartConfigCommunity findByCommunityIdAndLanguageIdAndCaseStatusId(String communityId, Long languageId, Integer caseStatusId);
}
