package com.dure.imonitor.core.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class DownloadInputStreamResource {
	
	@Autowired
	private FileToByteArray fileToByteArray;

	public ResponseEntity<InputStreamResource> downloadFile(String fileName,String extension) throws IOException{
		MediaType mediaType = null;
		byte[] excelContent = fileToByteArray.method(new File(fileName));
		if("xlsx".equalsIgnoreCase(extension) || "xls".equalsIgnoreCase(extension))
			mediaType = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
		else if("pdf".equalsIgnoreCase(extension))
			mediaType = MediaType.parseMediaType("application/pdf");
		
        File file = new File(fileName);
        FileUtils.writeByteArrayToFile(file, excelContent);
        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + file.getName())
                .contentType(mediaType)
                .contentLength(file.length()) 
                    .body(resource);
	}
}
