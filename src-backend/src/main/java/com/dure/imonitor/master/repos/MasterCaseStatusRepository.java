package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterCaseStatus;


@Repository
public interface MasterCaseStatusRepository extends MongoRepository <MasterCaseStatus,Integer> {

	boolean existsByStatus(String status);

	List<MasterCaseStatus> findByIsactive(Boolean flag);
	
	MasterCaseStatus findByStatus(String status);

	

}
