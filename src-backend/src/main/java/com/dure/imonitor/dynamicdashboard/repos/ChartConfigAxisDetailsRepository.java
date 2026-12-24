package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfigAxisDetails;

@Repository
public interface ChartConfigAxisDetailsRepository extends MongoRepository<ChartConfigAxisDetails, Long> {

	List<ChartConfigAxisDetails> findByChartConfigId(Long chartConfigId);
}
