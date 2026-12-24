package com.dure.imonitor.nearme.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.nearme.model.Province_GeoJson;

public interface Province_GeoJSonRepository extends MongoRepository<Province_GeoJson,Long> {
	
	public Province_GeoJson findByCommunityIdAndCountryAndDistrictIsNull(String communityId,String country);
	
	public Province_GeoJson findByCommunityIdAndCountryAndDistrict(String communityId,String country,String district);
	
	
	public List<Province_GeoJson> findByCommunityId(String communityId);
	

	
	
}
