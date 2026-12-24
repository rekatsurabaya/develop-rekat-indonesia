package com.dure.imonitor.getinvolved.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getinvolved.model.OptionsLabel;

@Repository
public interface OptionLabelMapRepository extends MongoRepository<OptionsLabel, Integer>{

	public boolean existsByCommunityIdAndId(String communityId,Long lableId);

	public OptionsLabel findByCommunityId(String communityId);

	public boolean existsByCommunityId(String communityId);
	
	

}
