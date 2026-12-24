package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigService;

@Repository
public interface ChartConfigServiceRepository extends MongoRepository<ChartConfigService, Long> {

	List<ChartConfigService> findByCommunityIdAndServiceIdAndLanguageId(String communityId, Long serviceId, Long languageId);
	
	List<ChartConfigService> findByChartConfigId(Long chartConfigId);
	
	ChartConfigService findByCommunityIdAndServiceIdAndLanguageIdAndCaseStatusId(String communityId, Long serviceId, Long languageId, Integer caseStatusId);
	
}
