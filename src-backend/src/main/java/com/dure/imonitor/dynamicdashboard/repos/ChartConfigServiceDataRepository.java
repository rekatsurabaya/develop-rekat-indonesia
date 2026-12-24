package com.dure.imonitor.dynamicdashboard.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceData;

@Repository
public interface ChartConfigServiceDataRepository extends MongoRepository<ChartConfigServiceData, Long> {

	ChartConfigServiceData findByChartConfigServiceId(Long chartConfigServiceId);
	
}
