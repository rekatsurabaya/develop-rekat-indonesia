package com.dure.imonitor.community.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.CommunityPaymentGatewayLinking;

@Repository
public interface CommunityPaymentGatewayLinkingRepository
		extends MongoRepository<CommunityPaymentGatewayLinking, Long> {

	boolean existsByCommunityIdAndPaymentGatewayAndConfigurationType(String communityId, String paymentGateway,
			String configurationType);

	CommunityPaymentGatewayLinking findByCommunityIdAndPaymentGatewayAndConfigurationType(String communityId,
			String paymentGateway, String configurationType);
}
