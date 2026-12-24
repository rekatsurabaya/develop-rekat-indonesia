package com.dure.imonitor.core.utils;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

public class GZIPResponseWrapper extends HttpServletResponseWrapper {
	protected HttpServletResponse origResponse = null;
	protected ServletOutputStream stream = null;
	protected PrintWriter writer = null;

	public  GZIPResponseWrapper(HttpServletResponse response) {
		super(response);
		origResponse = response;
	}

	public  ServletOutputStream createOutputStream() throws IOException {
		return (new GZIPResponseStream(origResponse));
	}

	public  void finishResponse() {
		try {
			if (writer != null) 
				writer.close();
			if (stream != null) 
				stream.close();
			
			
		} catch (IOException e) {
		}
	}

	@Override
	public  void flushBuffer() throws IOException {
		if (writer != null)
			writer.flush();

		if (stream != null)
			stream.flush();
	}

	@Override
	public  ServletOutputStream getOutputStream() throws IOException {
	/*	if (writer != null) {
			throw new IllegalStateException("getWriter() has already been called!");
		}*/

		if (stream == null)
			stream = createOutputStream();
		return (stream);
	}

	@Override
	public  PrintWriter getWriter() throws IOException {
		if (writer != null) {
			return (writer);
		}

		if (stream != null) {
			throw new IllegalStateException("getOutputStream() has already been called!");
		}

		stream = createOutputStream();
		writer = new PrintWriter(new OutputStreamWriter(stream, this.getCharacterEncoding()));
		return (writer);
	}

	@Override
	public  void setContentLength(int length) {
	}
}
