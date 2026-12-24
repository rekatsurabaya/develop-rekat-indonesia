package com.dure.imonitor.dynamicdashboard.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigCommunityData;

@Repository
public interface ChartConfigCommunityDataRepository extends MongoRepository<ChartConfigCommunityData, Long> {

	ChartConfigCommunityData findByChartConfigCommunityId(Long chartConfigCommunityId);
	
}
