package com.dure.imonitor.community.repos;

import java.util.List;
import java.util.Set;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.Community;

@Repository
public interface CommunityRepository extends MongoRepository <Community,String> {

	List<Community> findByEmail(String userName);

	List<Community> findAllByOrderByIdAsc();
	List<Community> findByIsactiveIsTrueAndIdIn(Set<String> communityIds);

	List<Community> findByIdIn(Set<String> communityIds);
	
	List<Community> findAllByIsactiveIsTrue();

	List<Community> findAllByIsactiveIsFalse();

	List<Community> findAllBySchedulerFlagIsTrue();

	Community findByIsactiveTrueAndId(String id);
}
