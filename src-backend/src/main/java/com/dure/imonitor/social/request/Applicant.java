package com.dure.imonitor.social.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@SuppressWarnings("serial")
@JsonIgnoreProperties(ignoreUnknown = true, value = { "hibernateLazyInitializer", "handler" })
@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class Applicant {

	private String name;
	private String phone;
	private String latitude;
	private String longitude;
	private String country;
	private String createdAt;
	private String active;
	private String userType;
	private String socialMediaChannel;
	private int applicantId;
	private ListOfValuesByLanguage listOfValuesByLanguage;
	private Community community;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getLatitude() {
		return latitude;
	}

	public void setLatitude(String latitude) {
		this.latitude = latitude;
	}

	public String getLongitude() {
		return longitude;
	}

	public void setLongitude(String longitude) {
		this.longitude = longitude;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}

	public String getActive() {
		return active;
	}

	public void setActive(String active) {
		this.active = active;
	}

	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public String getSocialMediaChannel() {
		return socialMediaChannel;
	}

	public void setSocialMediaChannel(String socialMediaChannel) {
		this.socialMediaChannel = socialMediaChannel;
	}

	public int getApplicantId() {
		return applicantId;
	}

	public void setApplicantId(int applicantId) {
		this.applicantId = applicantId;
	}

	public ListOfValuesByLanguage getListOfValuesByLanguage() {
		return listOfValuesByLanguage;
	}

	public void setListOfValuesByLanguage(ListOfValuesByLanguage listOfValuesByLanguage) {
		this.listOfValuesByLanguage = listOfValuesByLanguage;
	}

	public Community getCommunity() {
		return community;
	}

	public void setCommunity(Community community) {
		this.community = community;
	}

}
