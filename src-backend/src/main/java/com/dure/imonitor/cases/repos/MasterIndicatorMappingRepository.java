package com.dure.imonitor.cases.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.MasterIndicatorMapping;

@Repository
public interface MasterIndicatorMappingRepository extends MongoRepository<MasterIndicatorMapping, Long>{

	List<MasterIndicatorMapping> findByIsActiveIsTrue();
	
	List<MasterIndicatorMapping> findByCommunityId(String communityId);


}
