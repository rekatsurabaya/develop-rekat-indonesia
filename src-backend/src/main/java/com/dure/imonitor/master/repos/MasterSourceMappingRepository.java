package com.dure.imonitor.master.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterSourceMapping;

@Repository
public interface MasterSourceMappingRepository extends MongoRepository<MasterSourceMapping, String> {

    MasterSourceMapping findByCommunityIdAndType(String communityId, String type);
}