package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.AutomatedRemainder;

@Repository
public interface AutomatedRemainderRepository extends MongoRepository<AutomatedRemainder, Long> {

	List<AutomatedRemainder> findByIdAndCommunityIdAndIsActiveIsTrue(Long id, String communityId);

	List<AutomatedRemainder> findByCommunityIdAndIsActiveIsTrue(String communityId);

	List<AutomatedRemainder> findByIsActiveTrue();

}
