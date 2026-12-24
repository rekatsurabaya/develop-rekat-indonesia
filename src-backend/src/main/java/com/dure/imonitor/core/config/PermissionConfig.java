package com.dure.imonitor.core.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.HashSet;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PermissionConfig {
	
	private static final Logger logger = LogManager.getLogger(PermissionConfig.class);
	
    public PermissionConfig(String filePath) {
    	try {
    		Set<PosixFilePermission> perms = new HashSet<PosixFilePermission>();
    		// add owners permission
    		perms.add(PosixFilePermission.OWNER_READ);
    		perms.add(PosixFilePermission.OWNER_WRITE);
    		perms.add(PosixFilePermission.OWNER_EXECUTE);
    		// add group permissions
    		perms.add(PosixFilePermission.GROUP_READ);
    		// perms.add(PosixFilePermission.GROUP_WRITE);
    		perms.add(PosixFilePermission.GROUP_EXECUTE);
    		// add others permissions
    		perms.add(PosixFilePermission.OTHERS_READ);
    		// perms.add(PosixFilePermission.OTHERS_WRITE);
    		perms.add(PosixFilePermission.OTHERS_EXECUTE);

    		Files.setPosixFilePermissions(Path.of(filePath), perms);
    		
    		logger.info("Permission Set");
		} catch (Exception e) {
			e.printStackTrace();
		}
    }
	
}
