package com.dure.imonitor.rasabot.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.rasabot.model.BotDatabaseDetails;

@Repository
public interface BotDatabaseDetailsRepository   extends MongoRepository<BotDatabaseDetails, Long>{

	BotDatabaseDetails findByCommunityId(String communityId);

	boolean existsByCommunityId(String communityId);

	boolean existsById(int id);

	List<BotDatabaseDetails> findByCommunityIdAndIsactiveIsTrue(String communityId);

	List<BotDatabaseDetails> findByBotTypeAndIsactiveIsTrue(String botType);

	List<BotDatabaseDetails> findByIsactive(Boolean true1);

}
