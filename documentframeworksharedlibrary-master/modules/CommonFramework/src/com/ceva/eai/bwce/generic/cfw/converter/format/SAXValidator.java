package com.ceva.eai.bwce.generic.cfw.converter.format;

import java.io.PrintStream;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

public class SAXValidator implements ErrorHandler {
	private PrintStream out;

	public SAXValidator(PrintStream printstream) {
		out = null;

		if (printstream == null) {
			out = System.err;
		} else {
			out = printstream;
		}
	}

	public void warning(SAXParseException spe) throws SAXException {
		out.println("[Warning] " + getLocationString(spe) + ": " + spe.getMessage());
	}

	public void error(SAXParseException spe) throws SAXException {
		out.println("[Error] " + getLocationString(spe) + ": " + spe.getMessage());
		throw new SAXException(spe);
	}

	public void fatalError(SAXParseException spe) throws SAXException {
		out.println("[Fatal Error] " + getLocationString(spe) + ": " + spe.getMessage());
		throw new SAXException(spe);
	}

	private String getLocationString(SAXParseException spe) {
		StringBuilder buffer = new StringBuilder();
		String sysId = spe.getSystemId();

		if (sysId != null) {
			int pathidx = sysId.lastIndexOf('/');

			if (pathidx != -1) {
				buffer.append(sysId.substring(pathidx + 1));
			}
		}

		buffer.append(" line ");
		buffer.append(spe.getLineNumber());
		buffer.append(" col ");
		buffer.append(spe.getColumnNumber());

		return buffer.toString();
	}
}