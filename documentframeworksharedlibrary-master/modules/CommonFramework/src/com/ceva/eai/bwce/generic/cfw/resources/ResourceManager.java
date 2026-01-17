package com.ceva.eai.bwce.generic.cfw.resources;

import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.tibco.bw.sharedresource.runtime.Activator;

public class ResourceManager {
	static final String NAME = "[" + ResourceManager.class.getSimpleName() + "]";
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	private final BundleContext bundleContext;
	private final String rootPath;
	private final SimpleAntPathMatcher matcher = new SimpleAntPathMatcher();
	private static ConcurrentMap<String, Resource> resourceCache = new ConcurrentHashMap<>();

	public ResourceManager(String rootPath) {
		this.bundleContext = Activator.getBundleContext();
		this.rootPath = rootPath;
	}

	public static class ResourceParts {
		private final String bundle;
		private final String resource;

		public ResourceParts(String bundle, String resource) {
			this.bundle = bundle;
			this.resource = resource;
		}

		public String getBundle() {
			return bundle;
		}

		public String getResource() {
			return resource;
		}

		@Override
		public String toString() {
			return "Bundle: " + (bundle != null ? bundle : "<none>") + ", Resource: "
					+ (resource != null ? resource : "<none>");
		}
		
		public String toNormalizedString() {
		   return (bundle != null ? "//" + bundle +"//": "") + (resource != null ? resource : "");
		}
	}

	private ResourceParts parseResource(String input) {
		if (input == null || input.isBlank()) {
			return new ResourceParts(null, null);
		}

		// Normalize input
		String trimmed = input.trim();

		// Must start with "//" to have a bundle
		if (trimmed.startsWith("//")) {
			String withoutPrefix = trimmed.substring(2);
			String[] parts = withoutPrefix.split("//", 2);

			if (parts.length == 2) {
				// Case: //Bundle//Resource
				return new ResourceParts(parts[0], parts[1]);
			} else {
				// Case: //ResourceOnly (no bundle)
				return new ResourceParts(null, parts[0]);
			}
		} else {
			// No bundle markers at all — treat everything as resource
			return new ResourceParts(null, trimmed);
		}
	}


	private List<Resource> searchBundle(Bundle bundle, String folderPattern, String namePattern, boolean recursive) {
		List<Resource> resources = new ArrayList<>();
		Enumeration<URL> entries = bundle.findEntries(rootPath, namePattern, recursive);
		if (entries != null) {
			while (entries.hasMoreElements()) {
				URL entry = entries.nextElement();
				String entryPath = entry.getPath();
				if (entryPath.startsWith(rootPath)) {
					entryPath = entryPath.substring(rootPath.length());
				}
				if (matcher.match(folderPattern + namePattern, entryPath, false)) {
					URLResource resource = new URLResource(entry, bundle.getLastModified());
					resources.add(resource);
					logger.debug("Search bundle match for {}{} --> {}:{}:{}", folderPattern, namePattern,
							bundle.getSymbolicName(), bundle.getLocation(), entryPath);
				}
			}
		}
		return resources;
	}

	public List<Resource> findResources(String folderPattern, String namePattern, boolean recursive) {		
		logger.debug("{} Getting resources for folder pattern: {} and name pattern {}", NAME, folderPattern,namePattern);
		ResourceParts resourceParts = parseResource(folderPattern);
		String bundleName = resourceParts.getBundle();
		String fpattern = resourceParts.getResource();		
		List<Resource> resources = new ArrayList<>();
		for (Bundle bundle : bundleContext.getBundles()) {
			if (bundleName!=null && !bundleName.isEmpty()) {
				if (!bundleName.equals(bundle.getSymbolicName())) {
					continue;
				} else {
					logger.debug("{} bundle match on {} searching on name:{}", NAME, bundleName, fpattern);
				}
			}			
			resources.addAll(searchBundle(bundle, fpattern, namePattern, recursive));
		}
		return resources;
	}

	// Retrieve resource by name
	public Resource getResourceByName(String resourceName) throws Exception {
		ResourceParts resourceParts = parseResource(resourceName);
		String bundleName = resourceParts.getBundle();
		String name = resourceParts.getResource();
		String normalizedKey = resourceParts.toNormalizedString();
		Resource resource = resourceCache.computeIfAbsent(normalizedKey, key -> {			
			for (Bundle bundle : bundleContext.getBundles()) {
				if (bundleName!=null && !bundleName.isEmpty()) {
					if (!bundleName.equals(bundle.getSymbolicName())) {
						continue;
					} else {
						logger.debug("{} bundle match on {} searching on name: {}, key: {} ", NAME, bundleName, name, key);
					}
				}
				URL url = bundle.getEntry(name);
				if (url != null) {
					logger.debug("{} Found resource {} in bundle {} key {}: {}", NAME, name, bundle.getSymbolicName(), key, url );					
					return new URLResource(url, bundle.getLastModified(),bundle.getSymbolicName());
				}
			}
			// Return null to indicate not found (nothing is cached)
			return null;
		});

		if (resource == null) {
			throw new Exception("Resource not found: " + resourceName);
		}

		return resource;
	}

	public void shutdown() {
		resourceCache.clear();
	}

}
