package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.CommunityCategoryLinking;

@Repository
public interface CommunityCategoryRepository extends MongoRepository<CommunityCategoryLinking,Long> {

	boolean existsByCommunityId(String communityId);

	void deleteByCommunityId(String communityId);

	List<CommunityCategoryLinking> findByCommunityId(String communityId);

}
