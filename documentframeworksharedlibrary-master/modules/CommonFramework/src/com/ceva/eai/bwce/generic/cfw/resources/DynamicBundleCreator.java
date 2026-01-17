package com.ceva.eai.bwce.generic.cfw.resources;

import java.io.*;
import java.nio.file.*;
import java.util.zip.*;
import java.util.jar.*;
import java.util.concurrent.*;
import org.osgi.framework.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.tibco.bw.sharedresource.runtime.Activator;

public class DynamicBundleCreator {
	private static Logger logger = LoggerFactory.getLogger(DynamicBundleCreator.class);
	private String directoryPath;
	private String bundlePath;
	private String bundleName;
	private String bundleSymbolicName = "com.example.bundle";
	private String bundleVersion = "1.0.0";
	private BundleContext bundleContext;
	private ExecutorService monitorExecutor;
	private WatchService watchService;

	public static class Builder {
		private String directoryPath;
		private String bundlePath;
		private String bundleName;
		private String bundleSymbolicName;
		private String bundleVersion;

		public Builder withBundleName(String bundleName) {
			this.bundleName = bundleName;
			return this;
		}

		public Builder withDirectoryPath(String directoryPath) {
			this.directoryPath = directoryPath;
			return this;
		}

		public Builder withBundlePath(String bundlePath) {
			this.bundlePath = bundlePath;
			return this;
		}

		public Builder withBundleSymbolicName(String bundleSymbolicName) {
			this.bundleSymbolicName = bundleSymbolicName;
			return this;
		}

		public Builder withBundleVersion(String bundleVersion) {
			this.bundleVersion = bundleVersion;
			return this;
		}

		public DynamicBundleCreator build() {
			DynamicBundleCreator creator = new DynamicBundleCreator();
			creator.directoryPath = this.directoryPath;
			creator.bundlePath = this.bundlePath;
			creator.bundleName = this.bundleName;
			creator.bundleSymbolicName = this.bundleSymbolicName;
			creator.bundleVersion = this.bundleVersion;
			return creator;
		}

	}

	protected DynamicBundleCreator() {
		this.bundleContext = Activator.getBundleContext();
	}

	public void createBundleFromDirectory() throws IOException {
		Path directory = Paths.get(directoryPath);
		if (!Files.isDirectory(directory)) {
			throw new IllegalArgumentException("The specified path is not a directory: " + directoryPath);
		}

		createManifest(directoryPath, bundlePath);

		try (OutputStream fos = Files.newOutputStream(Paths.get(bundlePath)); ZipOutputStream zos = new ZipOutputStream(fos)) {
			addDirectoryToBundle(directory, directory, zos);
		}

		installBundle(bundlePath, bundleContext);
	}

	private void createManifest(String directoryPath, String bundlePath) throws IOException {
		Path manifestFile = Paths.get(directoryPath, "META-INF/MANIFEST.MF");
		Files.createDirectories(manifestFile.getParent());
		try (BufferedWriter writer = Files.newBufferedWriter(manifestFile)) {
			writer.write("Manifest-Version: 1.0\n");
			writer.write(String.format("Bundle-Name: %s\n", bundleName));
			writer.write(String.format("Bundle-SymbolicName: %s\n", bundleSymbolicName));
			writer.write(String.format("Bundle-Version: %s\n", bundleVersion));
			writer.write("Bundle-ManifestVersion: 2\n");
		}
	}

	private void addDirectoryToBundle(Path directory, Path basePath, ZipOutputStream zos) throws IOException {
		try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory)) {
			for (Path entry : stream) {
				if (Files.isDirectory(entry)) {
					addDirectoryToBundle(entry, basePath, zos);
				} else {
					addFileToBundle(entry, basePath, zos);
				}
			}
		}
	}

	private void addFileToBundle(Path file, Path basePath, ZipOutputStream zos) throws IOException {
		String entryName = basePath.relativize(file).toString().replace(File.separatorChar, '/');
		try (InputStream fis = Files.newInputStream(file)) {
			ZipEntry entry = new ZipEntry(entryName);
			zos.putNextEntry(entry);
			byte[] buffer = new byte[1024];
			int length;
			while ((length = fis.read(buffer)) > 0) {
				zos.write(buffer, 0, length);
			}
			zos.closeEntry();
		}
	}

	private void installBundle(String bundlePath, BundleContext bundleContext) throws IOException {
		try {
			Path bundleFile = Paths.get(bundlePath);
			String newBundleSymbolicName = null;

			// Extract the Bundle-SymbolicName from the manifest
			try (JarFile jar = new JarFile(bundleFile.toFile())) {
				Manifest manifest = jar.getManifest();
				if (manifest != null) {
					newBundleSymbolicName = manifest.getMainAttributes().getValue("Bundle-SymbolicName");
				}
			}

			if (newBundleSymbolicName == null) {
				throw new IOException("Bundle-SymbolicName is missing in the manifest file.");
			}

			// Check for existing bundles with the same symbolic name
			for (Bundle bundle : bundleContext.getBundles()) {
				String existingSymbolicName = bundle.getSymbolicName();
				if (newBundleSymbolicName.equals(existingSymbolicName)) {
					bundle.uninstall();
					logger.info("Uninstalled existing bundle: {}", existingSymbolicName);
					break;
				}
			}

			// Install the new bundle
			Bundle newBundle = bundleContext.installBundle("file:" + bundleFile.toAbsolutePath());
			logger.info("Bundle installed successfully: {}", newBundle.getSymbolicName());
		} catch (BundleException e) {
			logger.error("Failed to install bundle: {}", e.getMessage());
			throw new IOException("Failed to install bundle: " + e.getMessage(), e);
		}
	}

	public void startMonitoringDirectory() {

		Path dirPath = Paths.get(directoryPath);
		try {
			watchService = FileSystems.getDefault().newWatchService();
			dirPath.register(watchService, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_MODIFY, StandardWatchEventKinds.ENTRY_DELETE);

			logger.info("Monitoring directory for changes: {}", directoryPath);

			monitorExecutor = Executors.newSingleThreadExecutor(runnable -> {
				Thread thread = new Thread(runnable);
				thread.setName("DirectoryMonitorThread");
				return thread;
			});

			monitorExecutor.submit(() -> {
				while (!Thread.currentThread().isInterrupted()) {
					try {
						WatchKey key = watchService.take();
						for (WatchEvent<?> event : key.pollEvents()) {
							WatchEvent.Kind<?> kind = event.kind();
							if (kind == StandardWatchEventKinds.OVERFLOW) {
								continue;
							}

							Path changed = dirPath.resolve((Path) event.context());
							logger.info("Change detected: {} ({})", changed,kind);

							// Recreate and reinstall the bundle
							createBundleFromDirectory();
						}
						key.reset();
					} catch (Throwable e) {
						logger.error("Error while monitoring directory: {}", e.getMessage(),e );
					}
				}
			});
		} catch (IOException e) {
			logger.error("Failed to monitor directory: {}", e.getMessage(), e);
		}
	}

	public void stopMonitoringDirectory() {
		if (monitorExecutor != null && !monitorExecutor.isShutdown()) {
			monitorExecutor.shutdownNow();
			logger.info("Directory monitoring stopped.");
		}
		if (watchService != null) {
			try {
				watchService.close();
			} catch (IOException e) {
				logger.error("Failed to close WatchService: {}", e.getMessage(), e);
			}
		}
	}

}
