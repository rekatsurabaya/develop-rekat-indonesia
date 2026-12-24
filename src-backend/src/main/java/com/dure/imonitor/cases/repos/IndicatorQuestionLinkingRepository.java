package com.dure.imonitor.cases.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.IndicatorQuestionLinking;

@Repository
public interface IndicatorQuestionLinkingRepository extends MongoRepository<IndicatorQuestionLinking, Long> {

	IndicatorQuestionLinking findByCommunityId(String communityId);

}
