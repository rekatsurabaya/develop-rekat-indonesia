package com.dure.imonitor.globaldiscussionforum.repository;

	import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.globaldiscussionforum.model.TagStructure;

	@Repository
	public interface TagRepository extends MongoRepository<TagStructure, Long> {
	//
//		ForumStructure findByCommunityIdAndForumName(String communityId, String ForumName);
	//
//		boolean existsByCommunityIdAndForumName(String communityId, String ForumName);
	//
		@Override
		boolean existsById(Long id);
	//
		boolean existsByCommunityIdAndTitle(String communityId, String title);
		
		List<TagStructure> findByCommunityId(String communityId);
		
}
