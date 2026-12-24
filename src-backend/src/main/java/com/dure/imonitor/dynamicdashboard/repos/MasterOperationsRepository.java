package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.MasterOperations;

@Repository
public interface MasterOperationsRepository extends MongoRepository<MasterOperations, Long> {

	List<MasterOperations> findAllByAndIsActiveIsTrue();

}
