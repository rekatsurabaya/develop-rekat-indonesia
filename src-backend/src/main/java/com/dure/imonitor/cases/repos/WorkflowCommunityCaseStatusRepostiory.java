package com.dure.imonitor.cases.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.WorkflowCommunityCaseStatus;

@Repository
public interface WorkflowCommunityCaseStatusRepostiory extends MongoRepository<WorkflowCommunityCaseStatus, Long> {

	boolean existsByCommunityIdAndCaseStatusId(String communityId, Integer caseStatusId);

	WorkflowCommunityCaseStatus findByCommunityIdAndCaseStatusId(String communityId, Integer caseStatusId);

}
