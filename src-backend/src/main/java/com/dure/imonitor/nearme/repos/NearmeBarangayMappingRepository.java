package com.dure.imonitor.nearme.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.nearme.model.NearmeBarangayMapping;

@Repository
public interface NearmeBarangayMappingRepository extends MongoRepository<NearmeBarangayMapping, Long> {

	boolean existsByCommunityIdAndNearmeId(String communityId, long id);

	NearmeBarangayMapping findByCommunityIdAndNearmeId(String communityId, long id);

}
