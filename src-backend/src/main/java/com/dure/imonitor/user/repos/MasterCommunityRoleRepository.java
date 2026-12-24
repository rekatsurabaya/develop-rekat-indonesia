package com.dure.imonitor.user.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.pojo.MasterRoleType;

@Repository
public interface MasterCommunityRoleRepository extends MongoRepository<MasterCommunityRole,Long>{

	MasterCommunityRole findByCommunityIdAndMasterRoleType(String md5Hex, MasterRoleType masterRoleType);
	
	MasterCommunityRole findByCommunityIdAndRoleName(String communityId, String userType);

	MasterCommunityRole findByCommunityIdAndRoleNameAndMasterRoleType_RoleType(String communityId,
			String roleName,String roleType);

	boolean existsByCommunityIdAndRoleNameAndMasterRoleType_RoleType(String communityId, String roleName,
			String roleType);

	MasterCommunityRole findByIdAndCommunityId(Long roleId, String communityId);

	//List<MasterCommunityRole> findByCommunityId(String communityId);
	
	@Query(value = "{ 'communityId': ?0 }", fields = "{ '_id':1, 'communityId':1, 'roleName':1, 'masterRoleType':1, 'isactive':1 , 'componentList':1 }")
	List<MasterCommunityRole> findByCommunityId(String communityId);

	boolean existsByCommunityIdAndRoleName(String communityId, String roleName);

	boolean existsByCommunityIdAndId(String communityId, Long roleId);

	MasterCommunityRole findByCommunityIdAndMasterRoleType_Id(String string, long roleId);

	List<MasterCommunityRole> findByCommunityIdAndMasterRoleType_RoleType(String communityId, String roleType);

	MasterCommunityRole findByCommunityIdAndMasterRoleType_IdAndMasterRoleType_RoleType(String communityId, Long roleId,
			String roleType);

	boolean existsByCommunityId(String communityId);

	List<MasterCommunityRole> findByCommunityIdAndAdminRegRoleIsTrue(String communityId);

}
