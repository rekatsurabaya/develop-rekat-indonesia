package com.dure.imonitor.core.security.jwt;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.dure.imonitor.core.exceptions.UnauthorizedException;
import com.dure.imonitor.user.dto.UserDTO;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.xml.bind.DatatypeConverter;

@Component
public class TokenManager {
	
	@Value("${dure.secretKey}")
	private String secretKey;

	@Value("${dure.tokenExpiryTime}")
	private long tokenExpiryTime;
	
	/**
	 * this function returns token
	 */
	public String issueToken(UserDTO userDTO) {

		// The JWT signature algorithm we will be using to sign the token
		SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;

		long nowMillis = System.currentTimeMillis();
		Date now = new Date(nowMillis);

		// We will sign our JWT with our ApiKey secret
		byte[] apiKeySecretBytes = DatatypeConverter.parseBase64Binary(secretKey);
		Key signingKey = new SecretKeySpec(apiKeySecretBytes, signatureAlgorithm.getJcaName());

		// Adding only the essential properties of UserDTO in JWT Token
		Map<String, Object> userDTOMap = new HashMap<>();
		userDTOMap.put("id", userDTO.getId());
		userDTOMap.put("userName", userDTO.getUserName());
		userDTOMap.put("name", userDTO.getProfile().getFirstName() + " " + userDTO.getProfile().getLastName());
		userDTOMap.put("communityId", userDTO.getCommunityId());
		userDTOMap.put("roleId", userDTO.getRoleId());
		userDTOMap.put("roleType", userDTO.getRoleType());
		userDTOMap.put("isRegistered", userDTO.getIsRegistered());

		// Let's set the JWT Claims
		JwtBuilder builder = Jwts.builder().claim("user", userDTOMap).setId(userDTO.getId().toString()).setIssuedAt(now)
				.signWith(signatureAlgorithm, signingKey);

		// if it has been specified, let's add the expiration
		if (tokenExpiryTime > 0) {
			long expMillis = nowMillis + tokenExpiryTime;
			Date exp = new Date(expMillis);
			builder.setExpiration(exp);
		}
		// Builds the JWT and serializes it to a compact, URL-safe string
		return builder.compact();
	}

	/**
	 * this function returns user if token is valid.
	 */
	public UserDTO getUser(String token) {

		try {

			Claims claims = Jwts.parser().setSigningKey(DatatypeConverter.parseBase64Binary(secretKey))
					.parseClaimsJws(token).getBody();

			UserDTO userDTO = null;

			if (claims.containsKey("user")) {

				ObjectMapper mapper = new ObjectMapper();
				userDTO = mapper.convertValue(claims.get("user", LinkedHashMap.class), UserDTO.class);
				
			} else
				throw new UnauthorizedException();

			return userDTO;

		} catch (Exception ex) {
			throw new UnauthorizedException();
		}
	}

}