package com.ceva.eai.bwce.generic.cfw.http;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.output.DeferredFileOutputStream;
import org.eclipse.jetty.util.TypeUtil;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;

public class FormUrlEncodedInputStream {
	//private static final Logger LOG = LoggerFactory.getLogger(FormUrlEncodedInputStream.class);
	private final InputStream _in;
	private List<FormPart> parts = new ArrayList<>();
	private boolean parsed = false;
	private int overflowThreshold = 1000000;
	private String overflowPrefix = "formurl";
	private String overflowSuffix = ".dat";
	private File overflowDirectory = new File(System.getProperty("java.io.tmpdir"));

	public class FormPart {
		private String name;
		private File file;
		private byte[] data;

		public void setName(String name) {
			this.name = name;
		}

		public String getName() {
			return name;
		}

		public boolean isInMemory() {
			return file == null;
		}

		public byte[] getData() {
			return data;
		}

		public File getFile() {
			return file;
		}

		public void setData(byte[] data) {
			this.data = data;
		}

		public void setFile(File file) {
			this.file = file;
		}

		public InputStream getInputStream() throws IOException {
			InputStream is;
			if (isInMemory()) {
				is = new ByteArrayInputStream(data);
			} else {
				is = new FileInputStream(file);
			}
			return is;
		}

	}

	public int getOverflowThreshold() {
		return overflowThreshold;
	}

	public FormUrlEncodedInputStream withOverflowThreshold(int overflowThreshold) {
		this.overflowThreshold = overflowThreshold;
		return this;
	}

	public String getOverflowPrefix() {
		return overflowPrefix;
	}

	public FormUrlEncodedInputStream withOverflowPrefix(String overflowPrefix) {
		this.overflowPrefix = overflowPrefix;
		return this;
	}

	public String getOverflowSuffix() {
		return overflowSuffix;
	}

	public FormUrlEncodedInputStream withOverflowSuffix(String overflowSuffix) {
		this.overflowSuffix = overflowSuffix;
		return this;
	}

	public File getOverflowDirectory() {
		return overflowDirectory;
	}

	public FormUrlEncodedInputStream withOverflowDirectory(File overflowDirectory) {
		this.overflowDirectory = overflowDirectory;
		return this;
	}

	public FormUrlEncodedInputStream(InputStream in) {
		this._in = new BufferedInputStream(in);
	}

	public List<FormPart> getParts() throws IOException {
		parse();
		return this.parts;
	}

	private char decodeHexChar(int hi, int lo) {
		try {
			return (char) ((TypeUtil.convertHexDigit(hi) << 4) + TypeUtil.convertHexDigit(lo));
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Not valid encoding '%" + (char) hi + (char) lo + "'");
		}
	}

	protected DeferredFileOutputStream createOutput() throws IOException {
		DeferredFileOutputStream output = new DeferredFileOutputStream(overflowThreshold, overflowPrefix, overflowSuffix, overflowDirectory);
		return output;
	}

	protected void parse() throws IOException {
		if (!parsed) {
			String key = null;
			int c;
			DeferredFileOutputStream output = createOutput();
			long size;
			while ((c = _in.read()) > 0) {
				switch ((char) c) {
				case '&':
					size = output.getByteCount();
					output.flush();
					output.close();
					FormPart part = new FormPart();
					if (!output.isInMemory()) {
						part.setFile(output.getFile());
					} else {
						part.setData(output.getData());
					}
					if (key != null) {
						part.setName(key);
					} else {
						part.setName("");
					}
					parts.add(part);
					output = createOutput();
					key = null;
					break;
				case '=':
					if (key != null) {
						output.write(c);
						break;
					}
					size = output.getByteCount();
					output.flush();
					output.close();
					key = size == 0 ? "" : new String(output.getData());
					output = createOutput();
					break;
				case '+':
					output.write(' ');
					break;
				case '%':
					int code0 = _in.read();
					int code1 = _in.read();
					output.write(decodeHexChar(code0, code1));
					break;
				default:
					output.write(c);
					break;
				}
			}
			size = output.getByteCount();
			output.flush();
			output.close();
			FormPart part = new FormPart();
			if (!output.isInMemory()) {
				part.setFile(output.getFile());
			} else {
				part.setData(output.getData());
			}
			if (key != null) {
				part.setName(key);
			} else {
				part.setName("");
			}
			parts.add(part);
			parsed = true;
		}

	}

}
