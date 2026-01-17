package com.ceva.eai.bwce.generic.cfw.resources;

public class DynamicBundleMediator {

	private String directoryPath = "";
	private String bundlePath = "";
	private String bundleName = "";
	private String bundleSymbolicName = "";
	private String bundleVersion = "";
	private String statusCode = "";
	private String statusText = "";
	
	public DynamicBundleMediator() {
	}
	
	public void invoke() throws Exception {
		DynamicBundleCreator creator = new DynamicBundleCreator.Builder()
				.withDirectoryPath(directoryPath)
				.withBundleName(bundleName)
				.withBundlePath(bundlePath)
				.withBundleSymbolicName(bundleSymbolicName)
				.withBundleVersion(bundleVersion)
				.build();
		creator.createBundleFromDirectory();
		this.statusCode = "DYN_BUNDLE_INSTALLED";
		this.statusText = "Bundle was installed";
	}

	public String getDirectoryPath() {
		return directoryPath;
	}

	public void setDirectoryPath(String val) {
		directoryPath = val;
	}

	public String getBundlePath() {
		return bundlePath;
	}

	public void setBundlePath(String val) {
		bundlePath = val;
	}

	public String getBundleName() {
		return bundleName;
	}

	public void setBundleName(String val) {
		bundleName = val;
	}

	public String getBundleSymbolicName() {
		return bundleSymbolicName;
	}

	public void setBundleSymbolicName(String val) {
		bundleSymbolicName = val;
	}

	public String getBundleVersion() {
		return bundleVersion;
	}

	public void setBundleVersion(String val) {
		bundleVersion = val;
	}

	public String getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(String val) {
		statusCode = val;
	}

	public String getStatusText() {
		return statusText;
	}

	public void setStatusText(String val) {
		statusText = val;
	}

}
