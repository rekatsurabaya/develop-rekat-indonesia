package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.MasterRegimen;

public interface MasterRegimenRepository extends MongoRepository<MasterRegimen,Long>{

	List<MasterRegimen> findByIsactive(Boolean true1);

}
