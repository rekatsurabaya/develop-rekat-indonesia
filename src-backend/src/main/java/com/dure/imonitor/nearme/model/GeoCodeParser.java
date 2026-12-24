package com.dure.imonitor.nearme.model;
import java.io.IOException;
import java.io.InputStream;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.HttpClients;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import com.dure.imonitor.community.model.ServerConfiguration;
import com.dure.imonitor.community.repos.ServerConfigurationRepo;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class GeoCodeParser {
	private static final Logger logger = LogManager.getLogger(GeoCodeParser.class);

	@Autowired
	ServerConfigurationRepo serverConfigurationRepository;

	@SuppressWarnings("deprecation")
	public LocationDetails getLocationInfo(String lat, String lng, String key, ServerConfiguration serverConfiguration)
			throws IOException {
		Long l1 = System.currentTimeMillis();
		HttpGet httpGet = new HttpGet();
		if (serverConfiguration.getBackendGoogleKey() != null) {

			httpGet = new HttpGet("https://maps.google.com/maps/api/geocode/json?latlng=" + lat + "," + lng + "&key="
					+ serverConfiguration.getBackendGoogleKey() + "");
		} else {
			httpGet = new HttpGet(
					"https://maps.google.com/maps/api/geocode/json?latlng=" + lat + "," + lng + "&key=" + key + "");
		}
		@SuppressWarnings("resource")
		HttpClient client = HttpClients.createDefault();
		HttpResponse response;
		StringBuilder stringBuilder = new StringBuilder();
		LocationDetails locationDeatils = new LocationDetails();
		try {
			response = client.execute(httpGet);
			HttpEntity entity = response.getEntity();
			InputStream stream = entity.getContent();
			int b;
			while ((b = stream.read()) != -1) {
				stringBuilder.append((char) b);
			}
		} catch (ClientProtocolException e) {
		} catch (IOException e) {
		}

		ObjectMapper mapper = new ObjectMapper();
		JsonNode array = mapper.readValue(stringBuilder.toString(), JsonNode.class);
		JsonNode object = array.get("results").get(0).get("address_components");
		String country;
		String province;
		String district;
		String city;
		String address;
		String postal;
		String formattedAddress = "";

		for (int i = 0; i < object.size(); i++) {
			if ("country".equals(object.get(i).get("types").get(0).asText())) {
				country = object.get(i).get("long_name").asText();
				locationDeatils.setCountry(country);
			}
			if ("administrative_area_level_1".equals(object.get(i).get("types").get(0).asText())) {
				province = object.get(i).get("long_name").asText();
				locationDeatils.setProvince(province);
			}
			if ("administrative_area_level_2".equals(object.get(i).get("types").get(0).asText())) {
				district = object.get(i).get("long_name").asText();
				locationDeatils.setDistrict(district);
			}
			if ("locality".equals(object.get(i).get("types").get(0).asText())) {
				city = object.get(i).get("long_name").asText();
				locationDeatils.setCity(city);
			}
			if ("sublocality".equals(object.get(i).get("types").get(0).asText())) {
				address = object.get(i).get("long_name").asText();
				locationDeatils.setAddress(address);
			}
			if ("postal_code".equals(object.get(i).get("types").get(0).asText())) {
				postal = object.get(i).get("long_name").asText();
				locationDeatils.setPostal(postal);
			}
		}
		formattedAddress = array.get("results").get(0).get("formatted_address").asText();
		locationDeatils.setFormattedAddress(formattedAddress);

		if (locationDeatils.getAddress() == null
				|| (locationDeatils.getAddress() != null && locationDeatils.getAddress().isEmpty()))
			locationDeatils.setAddress(formattedAddress);
		logger.info(locationDeatils);
		logger.info("Time Taken By service Calls :" + ((System.currentTimeMillis() - l1) / 1000f) + " Secs");
		return locationDeatils;
	}

	/*
	 * public static void main(String[] args) throws JsonProcessingException,
	 * IOException{ GeoCodeParser ref = new GeoCodeParser();
	 * ref.getLocationInfo("30.2767","-98.4120",
	 * "AIzaSyAnG5oSTa8QUz3zRTYv1plcUdNcVAVKf3Y"); }
	 */
}
