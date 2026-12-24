package com.dure.imonitor.project.repos;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.project.model.Project;

@Repository
public interface ProjectRepository extends MongoRepository<Project, Long> {

	List<Project> findByCommunityId(String communityId);

	Optional<Project> findByCommunityIdAndId(String communityId, Long id);

	boolean existsByCommunityIdAndProjectCodeIgnoreCase(String communityId, String projectCode);

	boolean existsByCommunityIdAndNameLower(String communityId, String nameLower);

	boolean existsByCommunityIdAndProjectCodeIgnoreCaseAndIdNot(String communityId, String projectCode, Long id);

	boolean existsByCommunityIdAndNameLowerAndIdNot(String communityId, String nameLower, Long id);

	Optional<Project> findByCommunityIdAndIsLegacyTrue(String communityId);

	List<Project> findByCommunityIdAndIsArchivedFalseAndEligibleForLiveTaggingTrue(String communityId);

	List<Project> findByCommunityIdAndIsArchived(String communityId, Boolean isArchived);
}
