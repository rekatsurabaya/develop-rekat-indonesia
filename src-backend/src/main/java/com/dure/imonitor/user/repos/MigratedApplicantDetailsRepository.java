package com.dure.imonitor.user.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.MigratedApplicantDetails;

@Repository
public interface MigratedApplicantDetailsRepository extends MongoRepository<MigratedApplicantDetails,Long>{

}
