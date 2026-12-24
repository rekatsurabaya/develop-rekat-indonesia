package com.dure.imonitor;

import org.springframework.util.StopWatch;

public class Multithreading {

	public static void main(String[] args) {
		StopWatch watch = new StopWatch();
		watch.start();
		Integer dataSize = 20000;
		for(int i=0;i<dataSize;i++) {
			System.out.println(i);
		}
		watch.stop();
		System.out.println(
				"CommunityController - Inside getCommunityDetails method time taken " + watch.getTotalTimeMillis());
	}
}
