package com.dure.imonitor.legend.repo;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.legend.model.LegendModel;

public interface Legendrepo extends MongoRepository<LegendModel,Long>{

	@Override
	Optional<LegendModel> findById(Long id);
	
	

}
