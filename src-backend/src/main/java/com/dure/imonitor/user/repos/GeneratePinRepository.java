package com.dure.imonitor.user.repos;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.GeneratePin;


@Repository
public interface GeneratePinRepository extends MongoRepository<GeneratePin, Long> {

	Optional<GeneratePin> findByPhoneNumber(String phoneNumber);

   

}
