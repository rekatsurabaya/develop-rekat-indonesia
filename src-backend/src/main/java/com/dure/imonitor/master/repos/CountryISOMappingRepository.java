package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.CountryISOMapping;

@Repository
public interface CountryISOMappingRepository extends MongoRepository<CountryISOMapping, Integer> {

	 boolean existsByCommunityId(String communityId);

	 List<CountryISOMapping> findByCommunityId(String communityId);
	
	

	 CountryISOMapping findByCommunityIdAndId(String communityId, Long countryId);
	
	

}
