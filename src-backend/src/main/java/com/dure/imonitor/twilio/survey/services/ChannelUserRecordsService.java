
package com.dure.imonitor.twilio.survey.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dure.imonitor.twilio.survey.models.ChannelUserRecords;
import com.dure.imonitor.twilio.survey.repositories.ChannelUserRecordsRepository;

@Service
public class ChannelUserRecordsService {
    private ChannelUserRecordsRepository ChannelUserRecordsRepository;

    public ChannelUserRecordsService(ChannelUserRecordsRepository questionRepository) {
        this.ChannelUserRecordsRepository = questionRepository;
    }

    public ChannelUserRecords save(ChannelUserRecords question) {
        ChannelUserRecordsRepository.save(question);
        return question;
    }

    public void delete(Long id) {
        ChannelUserRecordsRepository.deleteById(id);
    }

    public void deleteAll() {
        ChannelUserRecordsRepository.deleteAll();
    }

    public Long count() {
        return ChannelUserRecordsRepository.count();
    }

    public List<ChannelUserRecords> findAll() {
        return ChannelUserRecordsRepository.findAll();
    }

    public ChannelUserRecords find(Long id) {
        return ChannelUserRecordsRepository.findById(id).get();
    }

    public ChannelUserRecords findByPhoneNumber(String phoneNumber, String communityId) {
        return ChannelUserRecordsRepository.findByPhoneNumberAndCommunityId(phoneNumber,communityId).get();
    }

}
