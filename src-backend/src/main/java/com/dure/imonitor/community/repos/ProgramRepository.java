package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.Program;


public interface ProgramRepository extends MongoRepository <Program,Long>{

	boolean existsByIdAndProgramName(Long id, String programName);

	boolean existsByProgramName(String programName);

	List<Program> findByIdAndIsactive(Long id, Boolean isactive);

}
