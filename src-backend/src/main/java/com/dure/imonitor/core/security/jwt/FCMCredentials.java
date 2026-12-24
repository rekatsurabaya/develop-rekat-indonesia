package com.dure.imonitor.core.security.jwt;


import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "fcm_credentials")
public class FCMCredentials {
	
	@Transient
    public static final String SEQUENCE_NAME = "fcm_credentials_sequence";
	
	
	@Id
    @Indexed(unique = true)
    private Long id;
	
	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;
	private String type;
	private String project_id;
	private String private_key_id;
	private String private_key;
	private String client_email;
	private String client_id;
	private String auth_uri;
	private String token_uri;
	private String auth_provider_x509_cert_url;
	private String client_x509_cert_url;
	private String universe_domain;

}
