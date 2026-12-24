package com.dure.imonitor.user.request;

import java.util.List;

import lombok.Data;

@Data
public class AddOfflineAssistedUsersRequest {
	private List<AssistedUsersFromPayloadRequest> assistedUsersFromPayloadRequestList;
}
