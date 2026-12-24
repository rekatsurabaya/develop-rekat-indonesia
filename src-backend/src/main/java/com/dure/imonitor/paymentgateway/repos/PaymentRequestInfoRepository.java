package com.dure.imonitor.paymentgateway.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.paymentgateway.model.PaymentRequestInfo;

@Repository
public interface PaymentRequestInfoRepository extends MongoRepository<PaymentRequestInfo, Long>{

}
