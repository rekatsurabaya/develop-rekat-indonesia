package com.dure.imonitor.core.utils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;

public class GZIPResponseStream extends ServletOutputStream {
	protected ByteArrayOutputStream baos = null;
	protected GZIPOutputStream gzipstream = null;
	protected boolean closed = false;
	protected HttpServletResponse response = null;
	protected ServletOutputStream output = null;

	public GZIPResponseStream(HttpServletResponse response) throws IOException {
		super();
		closed = false;
		this.response = response;
		this.output = response.getOutputStream();
		baos = new ByteArrayOutputStream();
		gzipstream = new GZIPOutputStream(baos);
	}

	@Override
	public  void close() throws IOException {
		/*if (closed) {
			throw new IOException("This output stream has already been closed");
		}*/
		if(!closed)
			gzipstream.finish();

		byte[] bytes = baos.toByteArray();

		response.addHeader("Content-Length", Integer.toString(bytes.length));
		response.addHeader("Content-Encoding", "gzip");
		output.write(bytes);
		output.flush();
		output.close();
		closed = true;
	}

	@Override
	public  void flush() throws IOException {
		/*if (closed) {
			throw new IOException("Cannot flush a closed output stream");
		}*/
		if(!closed)
			gzipstream.flush();
	}

	@Override
	public  void write(int b) throws IOException {
		/*if (closed) {
			throw new IOException("Cannot write to a closed output stream");
		}*/
		if(!closed)
			gzipstream.write((byte) b);
	}

	@Override
	public  void write(byte b[]) throws IOException {
		write(b, 0, b.length);
	}

	@Override
	public  void write(byte b[], int off, int len) throws IOException {
		/*if (closed) {
			throw new IOException("Cannot write to a closed output stream");
		}*/
		if(!closed)
			gzipstream.write(b, off, len);
	}

	public  boolean closed() {
		return (this.closed);
	}

	public  void reset() {
	}

	@Override
	public boolean isReady() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void setWriteListener(WriteListener listener) {
		// TODO Auto-generated method stub
		
	}
}
