package com.dure.imonitor.getconnected.response;

import java.util.List;

import lombok.Data;

@Data
public class UploadBlobFileResponse {
	//private String blobFileId;
	private List<String> filePath;
}
