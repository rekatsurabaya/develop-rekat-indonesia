package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.MasterChart;

@Repository
public interface MasterChartRepository extends MongoRepository<MasterChart, Long> {

	List<MasterChart> findAllByAndIsActiveIsTrue();
	
}
