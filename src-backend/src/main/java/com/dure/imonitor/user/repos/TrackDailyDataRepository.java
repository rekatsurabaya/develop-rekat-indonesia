package com.dure.imonitor.user.repos;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.TrackDailyData;
@Repository
public interface TrackDailyDataRepository extends MongoRepository<TrackDailyData, Long>{
	
	Optional<TrackDailyData> findByCommunityId(String communityId);

}
