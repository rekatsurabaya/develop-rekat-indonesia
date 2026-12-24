package com.dure.imonitor.mongocharts.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.mongocharts.model.MongochartsConfiguration;

@Repository
public interface MongochartsConfigurationRepository extends MongoRepository<MongochartsConfiguration,Long>{

	boolean existsByCommunityIdAndBaseUrl(String communityId, String baseUrl);

	boolean existsByIdAndCommunityIdAndBaseUrl(long id, String communityId, String baseUrl);

	boolean existsByCommunityId(String communityId);

	boolean existsByIdAndCommunityId(long id, String communityId);

	MongochartsConfiguration findByIdAndCommunityId(long id, String communityId);

	MongochartsConfiguration findByCommunityId(String communityId);

}
