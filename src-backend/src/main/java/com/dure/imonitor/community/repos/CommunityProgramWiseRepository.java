package com.dure.imonitor.community.repos;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.CommunityProgramWise;

public interface CommunityProgramWiseRepository extends MongoRepository<CommunityProgramWise,Long> {
	
	@Override
	Optional<CommunityProgramWise> findById(Long id);
	
	CommunityProgramWise findByProgramName(String programName);
	

}
