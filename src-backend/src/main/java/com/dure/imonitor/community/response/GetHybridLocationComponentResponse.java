package com.dure.imonitor.community.response;

import java.util.List;

import com.dure.imonitor.community.model.HybridLocationComponent;

import lombok.Data;

@Data
public class GetHybridLocationComponentResponse {

	private List<HybridLocationComponent> hybridLocationComponentList;
}
