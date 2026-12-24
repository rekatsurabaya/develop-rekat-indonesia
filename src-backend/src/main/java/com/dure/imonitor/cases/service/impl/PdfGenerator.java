package com.dure.imonitor.cases.service.impl;

import java.io.File;

import org.apache.commons.io.FileUtils;

import com.dure.imonitor.core.config.PermissionConfig;
import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.html2pdf.resolver.font.DefaultFontProvider;
import com.itextpdf.io.font.FontProgram;
import com.itextpdf.io.font.FontProgramFactory;
import com.itextpdf.layout.font.FontProvider;



public class PdfGenerator {

	public static void generate(String htmlStr, String out,String casePdfPath, Long l1)     
            throws Exception { 
		String[] FONTS = {
				casePdfPath.concat(File.separator) +"mmrtextb.ttf",
				casePdfPath.concat(File.separator) +"FreeSans.ttf",
				casePdfPath.concat(File.separator)+"Jameel Noori Nastaleeq.ttf",
				casePdfPath.concat(File.separator)+"Khmer 400.ttf"
			};
		File newHtmlFile = new File(casePdfPath.concat(File.separator).concat("case_") + l1 +".html");
		FileUtils.writeStringToFile(newHtmlFile, htmlStr);
        //Setting destination 
		 ConverterProperties properties = new ConverterProperties();
		    FontProvider fontProvider = new DefaultFontProvider(false, false, false);
		    for (String font : FONTS) {
		        FontProgram fontProgram = FontProgramFactory.createFont(font);
		        fontProvider.addFont(fontProgram);
		    }
		    properties.setFontProvider(fontProvider);
		    HtmlConverter.convertToPdf(newHtmlFile, new File(out), properties);
		 // using PosixFilePermission to set file permissions 777
//			Set<PosixFilePermission> perms = new HashSet<PosixFilePermission>();
//			// add owners permission
//			perms.add(PosixFilePermission.OWNER_READ);
//			perms.add(PosixFilePermission.OWNER_WRITE);
//			perms.add(PosixFilePermission.OWNER_EXECUTE);
//			// add group permissions
//			perms.add(PosixFilePermission.GROUP_READ);
//			// perms.add(PosixFilePermission.GROUP_WRITE);
//			perms.add(PosixFilePermission.GROUP_EXECUTE);
//			// add others permissions
//			perms.add(PosixFilePermission.OTHERS_READ);
//			// perms.add(PosixFilePermission.OTHERS_WRITE);
//			perms.add(PosixFilePermission.OTHERS_EXECUTE);
//
//			Files.setPosixFilePermissions(Paths.get(out.toString()), perms);
		    
		    new PermissionConfig(out);

        System.out.println("PDF generated successfully..");
    }
}
