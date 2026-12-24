package com.dure.imonitor.cases.service.impl;

import java.io.BufferedWriter;
import java.io.File;
import java.io.StringWriter;
import java.util.Map;

import freemarker.template.Configuration;
import freemarker.template.Template;

public class HtmlGenerator {

	public static String generate(String filePath,String template, Map<String,Object> variables) throws Exception{   
//      Configuration config = FreemarkerConfiguration.getConfiguation();   
//      Template tp = config.getTemplate(template);   
      
      Configuration config = new Configuration();
      config.setDirectoryForTemplateLoading(new File(filePath));
      
      config.setDefaultEncoding("UTF-8");
      Template tp = config.getTemplate(template);  
      
      
      
      StringWriter stringWriter = new StringWriter();     
      BufferedWriter writer = new BufferedWriter(stringWriter);     
      tp.setEncoding("UTF-8"); 
      
      tp.process(variables, writer);     
      String htmlStr = stringWriter.toString();   
      writer.flush();     
      writer.close();   
      return htmlStr;   
  }
}
