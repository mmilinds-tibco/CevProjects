/*
 * FileTypeUtils.java
 *
 * Created on April 16, 2007, 3:02 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */
package com.ceva.eai.bwce.generic.cfw.xpathfnc.fileutil;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.LineNumberReader;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.text.Normalizer;
import java.util.Base64;
import java.util.HashSet;

import org.apache.commons.io.ByteOrderMark;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.input.BOMInputStream;

import com.tibco.xml.cxf.common.annotations.*;

@XPathFunctionGroup(category = "Ceva File Utils", prefix = "fileutil", namespace = "urn:ceva:eai:bwce:cfw:doc:xpathfnc:fileutil", helpText = "Ceva File functions")
public class FileTypeUtilsImpl {

	/**
	 * Creates a new instance of FileTypeUtils
	 */
	public FileTypeUtilsImpl() {
	}

	@XPathFunction(helpText = "This function helps to move file from source to destination", parameters = { @XPathFunctionParameter(name = "source", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "destination", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "overwrite", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "createDirs", optional = false, optionalValue = "") })
	public String moveFile(String source, String destination, boolean overwrite, boolean createDirs) {
		File srcFile = new File(source);
		if (!_fileExists(srcFile)) {
			throw new RuntimeException("File " + source + " does not exist.");
		}

		File destFile = new File(destination);
		if (destFile.exists()) {
			if (!overwrite) {
				throw new RuntimeException("Can not move file:" + source + ", file " + destination + " already exists.");
			} else {
				if (!destFile.delete()) {
					throw new RuntimeException("Can not remove existing destination file:" + destination);
				}
			}
		}

		File destFolder = destFile.getParentFile();
		if (destFolder != null && !destFolder.exists()) {
			if (createDirs) {
				if (!destFolder.mkdirs()) {
					throw new RuntimeException("Can not create destination directory:" + destFolder);
				}
			} else {
				throw new RuntimeException("Can not move file:" + source + " to " + destination + ", directory " + destFolder + " does not exist.");
			}
		}

		if (!srcFile.renameTo(destFile)) {
			try {
				FileUtils.copyFile(srcFile, destFile);
			} catch (Exception e) {
				throw new RuntimeException("Failed to move file " + source + " to " + destination + ":" + e);
			}

			if (!srcFile.delete()) {
				destFile.delete();
				throw new RuntimeException("Can not delete source :" + source);
			}

		}
		return destination;
	}

	@XPathFunction(helpText = "This function helps to convert copy file from source to destination", parameters = { @XPathFunctionParameter(name = "source", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "destination", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "overwrite", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "createDirs", optional = false, optionalValue = "") })
	public String copyFile(String source, String destination, boolean overwrite, boolean createDirs) {
		File srcFile = new File(source);
		if (!_fileExists(srcFile)) {
			throw new RuntimeException("File " + source + " does not exist.");
		}
		File destFile = new File(destination);
		if (destFile.exists()) {
			if (!overwrite) {
				throw new RuntimeException("Can not copy file:" + source + ", file " + destination + " already exists.");
			} else {
				if (!destFile.delete()) {
					throw new RuntimeException("Can not remove existing destination file:" + destination);
				}
			}
		}
		File destFolder = destFile.getParentFile();
		if (destFolder != null && !destFolder.exists()) {
			if (createDirs) {
				if (!destFolder.mkdirs()) {
					throw new RuntimeException("Can not create destination directory:" + destFolder);
				}
			} else {
				throw new RuntimeException("Can not copy file:" + source + " to " + destination + ", directory " + destFolder + " does not exist.");
			}
		}

		try {
			FileUtils.copyFile(srcFile, destFile);
		} catch (Exception e) {
			throw new RuntimeException("Failed to move file " + source + " to " + destination + ":" + e);
		}
		return destination;
	}

	private boolean _fileExists(final File file) {
		boolean result = false;
		if (file.exists()) {
			result = true;
		}
		return result;
	}

	@XPathFunction(helpText = "If file exists returns true else false", parameters = { @XPathFunctionParameter(name = "fileName", optional = false, optionalValue = "") })
	public String fileExists(String fileName) {
		String result = "false";
		if (fileName != null && fileName.length() > 0) {
			File file = new File(fileName);
			result = Boolean.toString(_fileExists(file));
		}
		return result;
	}

	@XPathFunction(helpText = "Helps to delete the specified file", parameters = { @XPathFunctionParameter(name = "fileName", optional = false, optionalValue = "") })
	public String fileDelete(String fileName) {
		String result = "false";
		if (fileName != null && fileName.length() > 0) {
			File file = new File(fileName);
			if (_fileExists(file) && file.delete()) {
				result = "true";
			} else {
				result = "false";
			}
		}
		return result;
	}

	@XPathFunction(helpText = "If directory retuns true else false", parameters = { @XPathFunctionParameter(name = "fileName", optional = false, optionalValue = "") })
	public String isDirectory(String fileName) {
		String result = "false";
		if (fileName != null && fileName.length() > 0) {
			File file = new File(fileName);
			if (file.isDirectory()) {
				result = "true";
			} else {
				result = "false";
			}
		}
		return result;
	}

	@XPathFunction(helpText = "Returns Absolute Path of the specified file name", parameters = { @XPathFunctionParameter(name = "fileName", optional = false, optionalValue = "") })
	public String getCleanFileFullName(String fileName) {
		String result = fileName;
		if (fileName != null && fileName.length() > 0) {
			File file = new File(fileName);
			result = file.getAbsolutePath();
		}
		return result;
	}

	@XPathFunction(helpText = "The abstract pathname of the parent directory named by this abstract pathname", parameters = { @XPathFunctionParameter(name = "fileName", optional = false, optionalValue = "") })
	public String getCleanFilePath(String fileName) {
		String result = fileName;
		if (fileName != null && fileName.length() > 0) {
			File file = new File(fileName);
			result = file.getParentFile().getAbsolutePath();
		}
		return result;
	}

	@XPathFunction(helpText = "Returns the absolute pathname string of this abstract pathname", parameters = { @XPathFunctionParameter(name = "path", optional = false, optionalValue = "") })
	public String getCleanPath(String path) {
		String result = path;
		if (path != null && path.length() > 0) {
			File file = new File(path);
			result = file.getAbsolutePath();
		}
		return result;
	}

	@XPathFunction(helpText = "The name of the file or directory denoted by this abstractpathname, or the empty string if this pathname's name sequenceis empty", parameters = { @XPathFunctionParameter(name = "fileName", optional = false, optionalValue = "") })
	public String getCleanFileName(String fileName) {
		String result = fileName;
		if (fileName != null && fileName.length() > 0) {
			File file = new File(fileName);
			result = file.getName();
		}
		return result;
	}

	@XPathFunction(helpText = "Returns the size of the file", parameters = { @XPathFunctionParameter(name = "fileName", optional = false, optionalValue = "") })
	public long fileSize(String fileName) {
		long result = -1;
		if (fileName != null && fileName.length() > 0) {
			File file = new File(fileName);
			if (_fileExists(file)) {
				result = file.length();
			} else {
				result = -1;
			}
		}
		return result;
	}

	@XPathFunction(helpText = "Returns the Absolute path of a file", parameters = { @XPathFunctionParameter(name = "filePath", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "isFile", optional = false, optionalValue = "") })
	public String checkPath(String filePath, boolean isFile) {
		if (filePath == null || filePath.length() == 0) {
			return "";
		}
		File file = new File(filePath);
		File parent;
		if (isFile) {
			parent = file.getParentFile();
		} else {
			parent = file;
		}
		if (parent != null && !parent.exists()) {
			parent.mkdirs();
		}
		return file.getAbsolutePath();
	}

	// File Content Utils
	@SuppressWarnings({ "resource" })
	private BufferedReader getInputReader(File file, String inputEncoding, boolean skipBOM) throws Exception {
		BufferedReader br;
		InputStream is = new FileInputStream(file);
		if (skipBOM) {
			//is = BOMInputStream.builder().setInputStream(is).get();
            is = new BOMInputStream(is, false, ByteOrderMark.UTF_16LE, ByteOrderMark.UTF_16BE, ByteOrderMark.UTF_32LE, ByteOrderMark.UTF_32BE);
		}
		if (inputEncoding == null || inputEncoding.length() == 0) {
			br = new BufferedReader(new InputStreamReader(is));
		} else {
			br = new BufferedReader(new InputStreamReader(is, inputEncoding));
		}

		return br;
	}

	private BufferedWriter getOutputWriter(File file, boolean append, String outputEncoding) throws Exception {
		BufferedWriter bw;
		if (outputEncoding == null || outputEncoding.length() == 0) {
			bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file, append)));
		} else {
			bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file, append), outputEncoding));
		}
		return bw;
	}

	@XPathFunction(helpText = "Returns the file content with specified encoding", parameters = { @XPathFunctionParameter(name = "fileName", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "encoding", optional = false, optionalValue = "") })
	public String getFileContent(String fileName, String encoding) {
		return getFileContentSkipBOM(fileName, encoding, true);
	}

	@XPathFunction(helpText = "Returns the file content with specified encoding with skip BOM", parameters = { @XPathFunctionParameter(name = "fileName", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "encoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "skipBOM", optional = false, optionalValue = "") })
	public String getFileContentSkipBOM(String fileName, String encoding, boolean skipBOM) {
		final int DEFAULT_BUFFER_SIZE = 1024 * 4;

		File file = new File(fileName);
		StringWriter output = new StringWriter();
		if (file.exists()) {
			try {
				BufferedReader input = getInputReader(file, encoding, skipBOM);
				try {
					char[] buffer = new char[DEFAULT_BUFFER_SIZE];
					int n = 0;
					while (-1 != (n = input.read(buffer))) {
						output.write(buffer, 0, n);
					}
					output.flush();
				} finally {
					input.close();
				}
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
		return output.toString();
	}

	@XPathFunction(helpText = "Returns the File Part with specified encoding", parameters = { @XPathFunctionParameter(name = "fileName", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "encoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "nrOfChars", optional = false, optionalValue = "") })
	public String getFilePart(String fileName, String encoding, int nrOfChars) {
		return getFilePartSkipBOM(fileName, encoding, nrOfChars, true);
	}

	@XPathFunction(helpText = "Returns the File Part with specified encoding with an option of skip BOM", parameters = { @XPathFunctionParameter(name = "fileName", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "encoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "nrOfChars", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "skipBOM", optional = false, optionalValue = "") })
	public String getFilePartSkipBOM(String fileName, String encoding, int nrOfChars, boolean skipBOM) {
		File file = new File(fileName);
		StringWriter output = new StringWriter();
		int sum = 0;
		if (file.exists()) {
			try {
				BufferedReader input = getInputReader(file, encoding, skipBOM);
				try {
					char[] buffer = new char[nrOfChars];
					int n = 0;
					while (-1 != (n = input.read(buffer))) {
						output.write(buffer, 0, n);
						sum = sum + n;
						if (sum >= nrOfChars) {
							break;
						}
					}
					output.flush();
				} finally {
					input.close();
				}
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
		return output.getBuffer().substring(0, sum);
	}

	@XPathFunction(helpText = "Returns the file content of binary in string format", parameters = { @XPathFunctionParameter(name = "fileName", optional = false, optionalValue = "") })
	public String getFileContentBinary(String fileName) {
		File file = new File(fileName);
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		if (file.exists()) {
			try {
				FileInputStream input = new FileInputStream(fileName);
				try {
					byte[] buffer = new byte[8 * 1024];
					int count = 0;
					do {
						output.write(buffer, 0, count);
						count = input.read(buffer, 0, buffer.length);
					} while (count != -1);
					output.flush();
				} finally {
					input.close();
				}
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
		String result = new String(Base64.getEncoder().encodeToString(output.toByteArray()));
		return result;
	}

	@XPathFunction(helpText = "Function helps to prepend content to file", parameters = { @XPathFunctionParameter(name = "outputName", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "data", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outputEncoding", optional = false, optionalValue = "") })
	public String prependToFile(String outputName, String data, String outputEncoding) {
		File outFile = new File(outputName);
		if (!outFile.exists()) {
			throw new RuntimeException("File " + outputName + " does not exist.");
		}
		try {
			// first write data..
			File tmpFile = new File(outputName + ".tmp");
			Writer fw = new FileWriter(tmpFile, Charset.forName(outputEncoding));
			try {

				StringReader rd = new StringReader(data);
				try {
					IOUtils.copy(rd, fw);
				} finally {
					rd.close();
				}
				// now copy the original file
				FileInputStream fis = new FileInputStream(outFile);
				try {
					IOUtils.copy(fis, fw, Charset.forName(outputEncoding));
				} finally {
					fis.close();
				}
			} finally {
				fw.close();
			}
			// now rename
			outFile.delete();
			tmpFile.renameTo(outFile);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return outFile.getAbsolutePath();
	}

	@XPathFunction(helpText = "This function helps to write content to the file", parameters = { @XPathFunctionParameter(name = "outputName", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "data", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outputEncoding", optional = false, optionalValue = "") })
	public String writeToFile(String outputName, String data, String outputEncoding) {
		File outFile = new File(outputName);
		// create folder is not exists
		File outDir = outFile.getParentFile();
		if (outDir != null && !outDir.exists()) {
			outDir.mkdirs();
		}
		// delete existing
		if (outFile.exists()) {
			outFile.delete();
		}
		try {
			// first write data..
			FileWriter fw = new FileWriter(outFile, Charset.forName(outputEncoding));
			try {
				StringReader sr = new StringReader(data);
				try {
					IOUtils.copy(sr, fw);
				} finally {
					sr.close();
				}
			} finally {
				fw.close();
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return outFile.getAbsolutePath();
	}

	@XPathFunction(helpText = "Returns the number of lines in the file", parameters = { @XPathFunctionParameter(name = "fullFile", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "ignoreEmpty", optional = false, optionalValue = "") })
	public String lineCount(String fullFile, String ignoreEmpty) {
		boolean iEmpty = "true".equalsIgnoreCase(ignoreEmpty);
		int lineCnt = 0;
		try {
			LineNumberReader lnr = new LineNumberReader(new FileReader(fullFile));
			try {
				String line = lnr.readLine();
				while (line != null) {
					if (!iEmpty || line.length() > 0) {
						lineCnt++;
					}
					line = lnr.readLine();
				}
			} finally {
				lnr.close();
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return Integer.toString(lineCnt);
	}

	@XPathFunction(helpText = "Returns the new file after removing the special character from the file ", parameters = { @XPathFunctionParameter(name = "fullFile", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inputEncoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outputEncoding", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "ignoreEmpty", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "nrOfChars", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "layout", optional = false, optionalValue = "") })
	public String ensureLineLength(String fullFile, String inputEncoding, String outputEncoding, boolean ignoreEmpty, int nrOfChars, String layout) {
		return ensureLineLengthSkipBom(fullFile, inputEncoding, outputEncoding, ignoreEmpty, nrOfChars, layout, true);
	}

	@XPathFunction(helpText = "Returns the new file after removing the special character from the file and skips BOM with skipBOM", parameters = { @XPathFunctionParameter(name = "fullFile", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inputEncoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outputEncoding", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "ignoreEmpty", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "nrOfChars", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "layout", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "skipBOM", optional = false, optionalValue = "") })
	public String ensureLineLengthSkipBom(String fullFile, String inputEncoding, String outputEncoding, boolean ignoreEmpty, int nrOfChars, String layout, boolean skipBOM) {
		try {
			File file = new File(fullFile);
			File tmpFile = new File(file.getAbsolutePath() + ".tmp");
			if (tmpFile.exists()) {
				tmpFile.delete();
			}
			BufferedReader br = getInputReader(file, inputEncoding, skipBOM);
			try {
				BufferedWriter bw = getOutputWriter(tmpFile, false, outputEncoding);
				try {
					String line = br.readLine();
					while (line != null) {
						if (!ignoreEmpty || line.length() > 0) {
							line = padRight(line, nrOfChars, " ");
							bw.write(line);
							if ("WIN".equalsIgnoreCase(layout)) {
								bw.write("\r\n");
							} else if ("UNIX".equalsIgnoreCase(layout)) {
								bw.write('\n');
							} else if ("STRIP".equalsIgnoreCase(layout)) {
							} else {
								bw.newLine();

							}
							line = br.readLine();
						}
					}
				} finally {
					bw.close();
				}
			} finally {
				br.close();
			}
			if (!file.delete() || !tmpFile.renameTo(file)) {
				throw new Exception("Unable to update record lengths");
			}
			return file.getAbsolutePath();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	private String padRight(final String str, final int newLength, final String paddingString) {
		if (paddingString == null || paddingString.length() == 0) {
			throw new RuntimeException("No paddingstring specified.");
		}
		if (str.length() >= newLength) {
			return str;
		}
		StringBuilder buff = new StringBuilder(newLength);
		buff.append(str);
		int diff = newLength - str.length();
		while (diff > 0) {
			// check to prevent over indexing
			if (diff > paddingString.length()) {
				diff = paddingString.length();
			}
			buff.append(paddingString.substring(0, diff));
			diff = newLength - buff.length();
		}
		return buff.toString();
	}

	@XPathFunction(helpText = "Get configurable number of lines from a file", parameters = { @XPathFunctionParameter(name = "fullFile", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "encoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "numberOfLines", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "ignoreEmpty", optional = false, optionalValue = "") })
	public String getLines(String fullFile, String encoding, int numberOfLines, boolean ignoreEmpty) {
		return getLinesBOM(fullFile, encoding, numberOfLines, ignoreEmpty, true);
	}

	@XPathFunction(helpText = "Get configurable number of lines from a file with option to skip UTF BOM", parameters = { @XPathFunctionParameter(name = "fullFile", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "encoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "numberOfLines", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "ignoreEmpty", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "skipBOM", optional = false, optionalValue = "") })
	public String getLinesBOM(String fullFile, String encoding, int numberOfLines, boolean ignoreEmpty, boolean skipBOM) {
		StringBuilder content = new StringBuilder();
		int lineCnt = 1;
		try {
			LineNumberReader lnr = new LineNumberReader(getInputReader(new File(fullFile), encoding, skipBOM));
			try {
				String EOL = System.getProperty("line.separator");
				String line;
				do {
					line = lnr.readLine();
					if (line != null && (!ignoreEmpty || line.length() > 0)) {
						lineCnt++;
						content.append(line).append(EOL);
					}
				} while (line != null && lineCnt < numberOfLines);
			} finally {
				lnr.close();
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return content.toString();
	}

	private void _changeEOL(Reader br, Writer bw, String format, boolean stripEmpty) {
		try {
			StringBuilder eolStr = new StringBuilder();

			int ch = br.read();
			boolean eolWritten = false;
			boolean charWritten = false;
			while (ch != -1) {
				if (ch != '\r' && ch != '\n') {
					bw.write(ch);
					charWritten = true;
					eolWritten = false;
				} else {
					switch ((char) ch) {
					case '\r':
						// Check for \r, \r\n and \r\r\n
						// Regard \r\r not followed by \n as two lines
						eolStr.append('\r');
						br.mark(2);
						ch = br.read();
						switch (ch) {
						case '\r':
							ch = br.read();
							if ((char) (ch) == '\n') {
								eolStr.append("\r\n");
							} else {
								br.reset();
							}
							break;
						case '\n':
							eolStr.append('\n');
							break;
						case -1:
							// don't reposition when we've reached the end
							// of the stream
							break;
						default:
							br.reset();
							break;
						} // end of switch ((char)(ch = reader.read()))
						break;

					case '\n':
						eolStr.append('\n');
						break;
					default:
						// Fall tru
					} // end of switch ((char) ch)
					if (!stripEmpty || (!eolWritten && charWritten)) {
						if ("WIN".equalsIgnoreCase(format)) {
							bw.write("\r\n");
						} else if ("UNIX".equalsIgnoreCase(format)) {
							bw.write('\n');
						} else if ("STRIP".equalsIgnoreCase(format)) {
						} else {
							bw.write(eolStr.toString());
						}
						eolWritten = true;
					}
				}
				ch = br.read();
			}
			bw.flush();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}

	}

	@XPathFunction(helpText = "Returns the string with specified outputEncoding", parameters = { @XPathFunctionParameter(name = "fullFile", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inputEncoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outputEncoding", optional = false, optionalValue = "") })
	public String changeEncoding(String fullFile, String inputEncoding, String outputEncoding) {
		try {
			File fFile = new File(fullFile);
			File tmpFile = new File(fFile.getAbsolutePath() + ".tmp");

			BufferedReader br = null;
			if (inputEncoding == null) {
				br = new BufferedReader(new InputStreamReader(new FileInputStream(fFile)));
			} else {
				br = new BufferedReader(new InputStreamReader(new FileInputStream(fFile), inputEncoding));
			}
			try {
				char[] buffer = new char[2048];
				int nrChars = br.read(buffer);
				BufferedWriter bw = null;
				if (outputEncoding == null) {
					bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(tmpFile)));
				} else {
					bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(tmpFile), outputEncoding));
				}
				try {
					// append contents of file
					while (nrChars >= 0) {
						bw.write(buffer, 0, nrChars);
						nrChars = br.read(buffer);
					}
					bw.flush();
				} finally {
					bw.close();
				}
			} finally {
				br.close();
			}
			if (!(fFile.delete() && tmpFile.renameTo(fFile))) {
				throw new Exception("Could not change encoding.");
			}
			return fFile.getAbsolutePath();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@XPathFunction(helpText = "", parameters = { @XPathFunctionParameter(name = "fullFile", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inputEncoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outputEncoding", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "format", optional = false, optionalValue = "") })
	public String changeEOL(String fullFile, String inputEncoding, String outputEncoding, String format) {
		return changeEOLX(fullFile, inputEncoding, outputEncoding, format, "false");
	}

	@XPathFunction(helpText = "", parameters = { @XPathFunctionParameter(name = "fullFile", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inputEncoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outputEncoding", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "format", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "stripEmpty", optional = false, optionalValue = "") })
	public String changeEOLX(String fullFile, String inputEncoding, String outputEncoding, String format, String stripEmpty) {
		return changeEOLXBOM(fullFile, inputEncoding, outputEncoding, format, stripEmpty, true);
	}

	@XPathFunction(helpText = "", parameters = { @XPathFunctionParameter(name = "fullFile", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inputEncoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outputEncoding", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "format", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "stripEmpty", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "skipBOM", optional = false, optionalValue = "") })
	public String changeEOLXBOM(String fullFile, String inputEncoding, String outputEncoding, String format, String stripEmpty, boolean skipBOM) {
		try {
			File file = new File(fullFile);
			File tmpFile = new File(file.getAbsolutePath() + ".tmp");
			if (tmpFile.exists()) {
				tmpFile.delete();
			}
			BufferedReader br = getInputReader(file, inputEncoding, skipBOM);
			try {
				BufferedWriter bw = getOutputWriter(tmpFile, false, outputEncoding);
				try {
					_changeEOL(br, bw, format, "true".equalsIgnoreCase(stripEmpty));
				} finally {
					bw.close();
				}
			} finally {
				br.close();
			}
			if (!file.delete() || !tmpFile.renameTo(file)) {
				throw new Exception("Could not remove EOL");
			}
			return file.getAbsolutePath();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@XPathFunction(helpText = "", parameters = { @XPathFunctionParameter(name = "data", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "format", optional = false, optionalValue = "") })
	public String changeStrEOL(String data, String format) {
		return changeStrEOLX(data, format, "false");
	}

	@XPathFunction(helpText = "", parameters = { @XPathFunctionParameter(name = "data", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "format", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "stripEmpty", optional = false, optionalValue = "") })
	public String changeStrEOLX(String data, String format, String stripEmpty) {
		StringWriter writer = new StringWriter();
		try {
			BufferedReader br = new BufferedReader(new StringReader(data));
			try {
				BufferedWriter bw = new BufferedWriter(writer);
				try {
					_changeEOL(br, bw, format, "true".equalsIgnoreCase(stripEmpty));
				} finally {
					bw.close();
				}
			} finally {
				br.close();
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return writer.toString();
	}

	@XPathFunction(helpText = "Returns the string after removing the duplicate lines", parameters = { @XPathFunctionParameter(name = "inputName", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inputEncoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outputName", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "outputEncoding", optional = false, optionalValue = "") })
	public String removeDuplicateLinesSkipBOM(String inputName, String inputEncoding, String outputName, String outputEncoding) {
		return removeDuplicateLines(inputName, inputEncoding, outputName, outputEncoding, true);
	}

	@XPathFunction(helpText = "Returns the string after removing the duplicate lines", parameters = { @XPathFunctionParameter(name = "inputName", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inputEncoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outputName", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "outputEncoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "skipBOM", optional = false, optionalValue = "") })
	public String removeDuplicateLines(String inputName, String inputEncoding, String outputName, String outputEncoding, boolean skipBOM) {
		String result = outputName;
		HashSet<String> set = new HashSet<>(10000);
		try {
			BufferedReader br = getInputReader(new File(inputName), inputEncoding, skipBOM);
			try {
				BufferedWriter bw = getOutputWriter(new File(outputName), false, outputEncoding);
				try {
					String line;
					while ((line = br.readLine()) != null) {
						if (!set.contains(line)) {
							set.add(line);
							bw.write(line);
							bw.newLine();
						}
					}
					bw.flush();
				} finally {
					bw.close();
				}
			} finally {
				br.close();
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return result;
	}

	@XPathFunction(helpText = "", parameters = { @XPathFunctionParameter(name = "string", optional = false, optionalValue = "") })
	public String flattenToAscii(String string) {
		StringBuilder sb = new StringBuilder(string.length());
		string = Normalizer.normalize(string, Normalizer.Form.NFD);
		for (char c : string.toCharArray()) {
			if (c >= '\u0020' && c <= '\u007A' && c != '\'' && c != '"' || (c == 10 || c == 9)) {
				sb.append(c);
			} else {
				sb.append(' ');
			}
		}
		return sb.toString();
	}

	@XPathFunction(helpText = "", parameters = { @XPathFunctionParameter(name = "inputName", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inputEncoding", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outputName", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "outputEncoding", optional = false, optionalValue = "") })
	public String filterNonPrintableNonAscii(String inputName, String inputEncoding, String outputName, String outputEncoding) {
		String result = outputName;
		try {
			BufferedReader br = getInputReader(new File(inputName), inputEncoding, false);
			try {
				BufferedWriter bw = getOutputWriter(new File(outputName), false, outputEncoding);
				try {
					String line;
					while ((line = br.readLine()) != null) {
						bw.write(flattenToAscii(line));
						bw.newLine();
					}
					bw.flush();
				} finally {
					bw.close();
				}
			} finally {
				br.close();
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return result;
	}

	@XPathFunction(helpText = "Returns the string after removing Last Line Terminator", parameters = { @XPathFunctionParameter(name = "fileName", optional = false, optionalValue = "") })
	public String removeLastLineTerminator(String fileName) {
		String result = fileName;
		try {
			RandomAccessFile f = new RandomAccessFile(fileName, "rw");
			try {
				long length = f.length();
				byte b;
				do {
					length -= 1;
					f.seek(length);
					b = f.readByte();
				} while (b != 10);
				f.setLength(length);
			} finally {
				f.close();
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return result;
	}

	@XPathFunction(helpText = "", parameters = { @XPathFunctionParameter(name = "inputStr", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "ignoreEmpty", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "system", optional = false, optionalValue = "") })
	public String ensureLinesEOLStr(String inputStr, boolean ignoreEmpty, String system) {
		String EOL;
		switch (system.toUpperCase()) {
		case "WIN":
			EOL = "\r\n";
			break;
		case "UNIX":
			EOL = "\n";
			break;
		default:
			EOL = System.getProperty("line.separator");
			break;
		}
		StringBuilder content = new StringBuilder();
		try {
			try (LineNumberReader lnr = new LineNumberReader(new StringReader(inputStr))) {
				String line;
				do {
					line = lnr.readLine();
					if (line != null && (!ignoreEmpty || line.length() > 0)) {
						content.append(line).append(EOL);
					}
				} while (line != null);
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		return content.toString();
	}
}
