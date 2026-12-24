package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.CommunitySupportLinking;


@Repository
public interface CommunitySupportRepository extends MongoRepository<CommunitySupportLinking,Long> {

	boolean existsByCommunityId(String communityId);

	void deleteByCommunityId(String communityId);

	List<CommunitySupportLinking> findByCommunityId(String communityId);


}