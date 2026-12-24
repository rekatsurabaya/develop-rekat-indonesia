package com.dure.imonitor.master.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterCommunityType;

@Repository
public interface MasterCommunityTypeRepository extends MongoRepository <MasterCommunityType,Integer> {

	boolean existsByCommunityType(String communityType);
}