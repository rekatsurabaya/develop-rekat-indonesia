package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.MandE;


public interface MandERepository extends MongoRepository<MandE,Long> {

	List<MandE> findByCommunityId(String communityId);

	boolean existsByCommunityId(String communityId);

}
