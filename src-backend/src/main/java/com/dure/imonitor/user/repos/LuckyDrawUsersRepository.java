package com.dure.imonitor.user.repos;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.LuckydrawUser;

@Repository
public interface LuckyDrawUsersRepository extends MongoRepository<LuckydrawUser,Long>{

	Optional<LuckydrawUser> findByCommunityId(String communityId);


}
