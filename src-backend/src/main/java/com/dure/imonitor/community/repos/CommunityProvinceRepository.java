package com.dure.imonitor.community.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.CommunityProvince;

@Repository
public interface CommunityProvinceRepository extends MongoRepository<CommunityProvince,Long> {
	
	CommunityProvince findByCommunityId(String communityId);

}
