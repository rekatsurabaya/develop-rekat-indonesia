package com.dure.imonitor.nearme.repos;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.nearme.model.BookmarkedResource;

@Repository
public interface BookmarkedResourceRepository extends MongoRepository<BookmarkedResource, String> {
    
    List<BookmarkedResource> findByUserId(Long userId);

    Optional<BookmarkedResource> findByUserIdAndResourceId(Long userId, Long resourceId);

    void deleteByUserIdAndResourceId(Long userId, Long resourceId);
}
