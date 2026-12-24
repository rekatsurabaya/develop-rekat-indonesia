package com.dure.imonitor.cases.service.impl;

import org.docx4j.convert.in.xhtml.XHTMLImporterImpl;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;

import com.dure.imonitor.core.config.PermissionConfig;

public class DocGenerator {

	public static void generate(String htmlStr, String out,String casePdfPath, Long l1)     
            throws Exception { 
	

    	// To docx, with content controls
		WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.createPackage();
		
        XHTMLImporterImpl XHTMLImporter = new XHTMLImporterImpl(wordMLPackage);
        //XHTMLImporter.setDivHandler(new DivToSdt());
		
		wordMLPackage.getMainDocumentPart().getContent().addAll( 
				XHTMLImporter.convert( htmlStr, null) );
//		 String fontFamily = "SimSun";
////		System.out.println(XmlUtils.marshaltoString(wordMLPackage
////				.getMainDocumentPart().getJaxbElement(), true, true));
//		  PhysicalFonts.addPhysicalFonts(fontFamily, new URL("file://"+casePdfPath.concat(File.separator)+"Pyidaungsu-2.5.3_Regular.ttf"));
//		    PhysicalFont simsunFont = PhysicalFonts.get(fontFamily);
//		    Mapper fontMapper = new IdentityPlusMapper();
//		  
//		    fontMapper.put(fontFamily, simsunFont);
//		    wordMLPackage.setFontMapper(fontMapper);
//		    RFonts rfonts = Context.getWmlObjectFactory().createRFonts();
//		    rfonts.setAsciiTheme(null);
//		    rfonts.setAscii(fontFamily);
		wordMLPackage.save(new java.io.File(out));
		    
		    new PermissionConfig(out);

        System.out.println("PDF generated successfully..");
    }
}
