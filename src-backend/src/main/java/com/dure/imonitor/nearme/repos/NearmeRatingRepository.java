package com.dure.imonitor.nearme.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.nearme.model.NearmeRating;


public interface NearmeRatingRepository extends MongoRepository<NearmeRating, Integer> {
	
	List<NearmeRating> findByNearmeIdAndCommunityId(Long nearmeId,String communityId);

}
