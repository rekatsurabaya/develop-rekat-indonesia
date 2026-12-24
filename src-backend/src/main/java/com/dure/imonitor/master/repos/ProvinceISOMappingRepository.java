package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.ProvinceISOMapping;

@Repository
public interface ProvinceISOMappingRepository extends MongoRepository<ProvinceISOMapping, Integer>{

	ProvinceISOMapping findByCommunityIdAndProvinceId(String communityId, Long countryId);

	List<ProvinceISOMapping> findByCommunityIdAndCountryName(String communityId, String countryName);
	

}
