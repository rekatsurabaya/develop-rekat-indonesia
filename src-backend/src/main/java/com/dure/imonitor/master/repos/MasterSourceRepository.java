package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterSource;

@Repository
public interface MasterSourceRepository extends MongoRepository<MasterSource, String> {
    MasterSource findByMasterSource(String masterSource);
    List<MasterSource> findByCommunityIdAndMasterSourceAndIsActiveTrue(String communityId, String masterSource);
}
