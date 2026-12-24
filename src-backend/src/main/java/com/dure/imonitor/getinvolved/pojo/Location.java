package com.dure.imonitor.getinvolved.pojo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


public class Location implements Serializable{

    private String type;

    private List<Double> coordinates = new ArrayList<Double>();

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public List<Double> getCoordinates() {

		List<Double> tempcoordinates = new ArrayList<Double>();
		for(Double d : coordinates) {
			if(d != null)
				tempcoordinates.add(d);
			
		}
		return tempcoordinates;
	}

	public void setCoordinates(List<Double> coordinates) {
		this.coordinates = coordinates;
	}

    
}
