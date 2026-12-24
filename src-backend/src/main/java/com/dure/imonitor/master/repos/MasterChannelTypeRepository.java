package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterChannelType;

@Repository
public interface MasterChannelTypeRepository extends MongoRepository <MasterChannelType,Integer> {

	List<MasterChannelType> findByIsactive(Boolean true1);

	MasterChannelType findByChannelShortName(String channelShortName);

	MasterChannelType findByChannelName(String channelName);

	boolean existsByChannelShortName(String channel);

	boolean existsByChannelName(String channel);

	MasterChannelType findByChannelNameIgnoreCase(String channel);


	List<MasterChannelType> findByIsactiveAndChannelType(boolean isactive, String channelType);

}
