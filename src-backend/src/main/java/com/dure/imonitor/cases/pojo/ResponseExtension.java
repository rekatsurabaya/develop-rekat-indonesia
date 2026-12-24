package com.dure.imonitor.cases.pojo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ResponseExtension implements Serializable{

	private String comments;
	private String reviews;
	private String summary;

	private List<String> imageURLs = new ArrayList<String>();
	private List<String> videoURLs = new ArrayList<String>();
	private List<String> audioURLs = new ArrayList<String>();
	private List<String> pdfURLs = new ArrayList<String>();


	public String getComments() {
		return comments;
	}
	public void setComments(String comments) {
		this.comments = comments;
	}
	public String getReviews() {
		return reviews;
	}
	public void setReviews(String reviews) {
		this.reviews = reviews;
	}
	public String getSummary() {
		return summary;
	}
	public void setSummary(String summary) {
		this.summary = summary;
	}
	public List<String> getImageURLs() {
		return imageURLs;
	}
	public void setImageURLs(List<String> imageURLs) {
		this.imageURLs = imageURLs;
	}
	public List<String> getVideoURLs() {
		return videoURLs;
	}
	public void setVideoURLs(List<String> videoURLs) {
		this.videoURLs = videoURLs;
	}
	public List<String> getAudioURLs() {
		return audioURLs;
	}
	public void setAudioURLs(List<String> audioURLs) {
		this.audioURLs = audioURLs;
	}
	
	public List<String> getPdfURLs() {
		return pdfURLs;
	}
	
	public void setPdfURLs(List<String> pdfURLs) {
		this.pdfURLs =pdfURLs;
	}
	
}
