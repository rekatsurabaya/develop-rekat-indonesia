package com.dure.imonitor.master.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterPaymentGatewayType;

@Repository
public interface MasterPaymentGatewayTypeRepository extends MongoRepository<MasterPaymentGatewayType, Integer> {

	boolean existsByPaymentGatewayNameAndPaymentGatewayTypeAndIsActive(String paymentGatewayName,
			String paymentGatewayType, boolean isActive);

	MasterPaymentGatewayType findByPaymentGatewayNameAndPaymentGatewayTypeAndIsActive(String paymentGatewayName,
			String paymentGatewayType, boolean isActive);

}
