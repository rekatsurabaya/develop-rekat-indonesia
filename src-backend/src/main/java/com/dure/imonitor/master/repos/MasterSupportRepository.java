package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterSupport;

@Repository
public interface MasterSupportRepository extends MongoRepository<MasterSupport, Long>{

	List<MasterSupport> findByIsactive(Boolean true1);

}
