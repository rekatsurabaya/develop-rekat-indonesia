package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.MasterDashboardTemplate;

@Repository
public interface MasterDashboardTemplateRepository extends MongoRepository<MasterDashboardTemplate, Long> {

	List<MasterDashboardTemplate> findAllByAndIsActiveIsTrue();
	
	List<MasterDashboardTemplate> findByLanguageIdAndIsActiveIsTrue(Long languageId);

}
