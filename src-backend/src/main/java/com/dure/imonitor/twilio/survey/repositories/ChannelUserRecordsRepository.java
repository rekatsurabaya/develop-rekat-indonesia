
package com.dure.imonitor.twilio.survey.repositories;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.twilio.survey.models.ChannelUserRecords;

@Repository
public interface ChannelUserRecordsRepository extends MongoRepository<ChannelUserRecords, Long> {
	Optional<ChannelUserRecords> findByPhoneNumberAndCommunityId(String phoneNumber, String communityId);
}
