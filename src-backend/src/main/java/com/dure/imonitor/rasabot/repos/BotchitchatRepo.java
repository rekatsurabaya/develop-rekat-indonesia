package com.dure.imonitor.rasabot.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestBody;

import com.dure.imonitor.rasabot.model.Botchitchat;
import com.mongodb.BasicDBObject;


@Repository
public interface BotchitchatRepo extends MongoRepository<Botchitchat, Long> {
	@Aggregation(pipeline= {
			"{'$match':{'communityId':?0}}",
			"{'$group':{'_id':{'ChannelName':'$channel','chat':'$chat'},'count':{'$sum':1}}}",
			"{'$sort':{'channelName':-1}}"
	})
	List<BasicDBObject> getChannelWiseChatCount(@RequestBody String communityId );

	Boolean existsByCommunityId(String communityId);

	void deleteByCommunityId(String communityId);

}

