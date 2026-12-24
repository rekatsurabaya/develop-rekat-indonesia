package com.dure.imonitor.poll.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.poll.model.PollResponse;
import com.mongodb.BasicDBObject;

@Repository
public interface PollReplyRepository extends MongoRepository<PollResponse, Long> {
	@Aggregation(pipeline=
		{
				"{ $match: { 'communityId': ?0,'forumId': ?1,'pollId':?2 }}",
				"{$group:{_id: '$selectedOption',count: {$sum: 1}}}"
			})
	List<BasicDBObject> getPollCounter(String communityId, Long froumId, Long pollId);
	
	Boolean existsByCommunityIdAndForumIdAndPollId(String communityId, long forumId, Long pollId);
	Boolean existsByCommunityIdAndForumIdAndUserId(String communityId, long forumId, Long userId);
	PollResponse findByCommunityIdAndForumIdAndUserId(String communityId, long forumId, Long userId);

}
