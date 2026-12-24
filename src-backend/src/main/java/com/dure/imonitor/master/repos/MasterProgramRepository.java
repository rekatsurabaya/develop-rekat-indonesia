package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.master.model.MasterProgram;

public interface MasterProgramRepository extends MongoRepository<MasterProgram,Long>{
	
	List<MasterProgram> findByIdAndProgramNameAndIsActive(Long id, String programName, Boolean isActive);
	
	List<MasterProgram> findByIdAndIsActive(Long id, Boolean isActive);
	
	

}
