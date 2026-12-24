package com.dure.imonitor.community.repos;


import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.Translations;


@Repository
public interface TranslationsRepository extends MongoRepository <Translations,Long> {

	Translations findByCommunityIdAndLanguageId(String communityId, Integer languageId);

	boolean existsByLanguageIdAndCommunityIdAndDomainAndPage(Integer languageId, String communityId, String domain,
			String page);
	
	boolean existsByLanguageIdAndCommunityId(Integer languageId, String communityId);
	
	List <Translations> findByCommunityId(String communityId);

	Translations findByCommunityIdAndLanguageIdAndLabelType(String communityId, Integer languageId, String labelType);

	List<Translations> findByCommunityIdAndLabelType(String communityId, String labelType);

	boolean existsByLanguageIdAndCommunityIdAndLabelType(Integer languageId, String communityId, String labelType);

	Translations findByCommunityIdAndLabelAndLabelType(String communityId, String string, String string2);
	
	List<Translations> findByCommunityIdAndLanguageIdAndLocale(String communityId, Long languageId, String locale);

	Translations findByCommunityIdAndLabelTypeAndLocale(String communityId, String labelType, String locale);

}
