package com.dure.imonitor.rasabot.repos;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.rasabot.model.ModuleWiseUsage;

@Repository
public interface ModuleWiseUsageRepository extends MongoRepository<ModuleWiseUsage, Long> {

	void deleteByCommunityId(String communityId);

	Boolean existsByCommunityId(String communityId);

	List<ModuleWiseUsage> findByCommunityId(String communityId);

	List<ModuleWiseUsage> findByCommunityIdAndChannel(String communityId, String channelShortName);

	List<ModuleWiseUsage> findByCommunityIdAndChannelAndCreatedDateBetween(String communityId, String channelShortName,
			Date strDate, Date endDate);

	List<ModuleWiseUsage> findByCommunityIdAndModuleAndChannelAndCreatedDateBetween(String communityId,String moduleName,
			String channelShortName, Date strDate, Date endDate);
	
	 @Aggregation(pipeline = { "{ '$group': { '_id' : '$module' } }" })
	 List<String> findDistinctModule();

}
