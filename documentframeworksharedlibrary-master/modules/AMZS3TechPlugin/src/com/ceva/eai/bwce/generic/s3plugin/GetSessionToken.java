package com.ceva.eai.bwce.generic.s3plugin;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;


import com.amazonaws.ClientConfiguration;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.services.securitytoken.AWSSecurityTokenService;
import com.amazonaws.services.securitytoken.AWSSecurityTokenServiceClient;
import com.amazonaws.services.securitytoken.model.GetSessionTokenRequest;
import com.amazonaws.services.securitytoken.model.GetSessionTokenResult;

public class GetSessionToken {

	@SuppressWarnings("deprecation")
	public static SessionDetails getSessionToken(S3ConnectionConfig s3config) {
		// Proxy configuration
        ClientConfiguration clientConfig = new ClientConfiguration();
        if (s3config.isUseProxy()) {
           clientConfig.setProxyHost(s3config.getProxyHost()); // e.g., "proxy.example.com"
           clientConfig.setProxyPort(s3config.getProxyPort());             // Replace with your proxy port
           clientConfig.setProxyUsername(s3config.getProxyUserName()); // Optional, if proxy requires authentication
           clientConfig.setProxyPassword(s3config.getProxyPassword()); // Optional, if proxy requires authentication
           clientConfig.setProxyDomain(s3config.getProxyDomain());
           clientConfig.setProxyWorkstation(s3config.getProxyWorkstation());
           clientConfig.setNonProxyHosts(s3config.getNonProxyHosts());           
        }
        // Create a basic credentials object
        BasicAWSCredentials awsCredentials = new BasicAWSCredentials(s3config.getAccessKey(), s3config.getSecretKey());

        // Create an STS client with proxy configuration
        AWSSecurityTokenService stsClient = new AWSSecurityTokenServiceClient(awsCredentials, clientConfig);

        // Create a GetSessionToken request
        GetSessionTokenRequest sessionTokenRequest = new GetSessionTokenRequest()
                .withDurationSeconds(3600); // Specify the duration in seconds

        // Call GetSessionToken
        GetSessionTokenResult sessionTokenResult = stsClient.getSessionToken(sessionTokenRequest);

        // Extract the temporary credentials
        String tempAccessKey = sessionTokenResult.getCredentials().getAccessKeyId();
        String tempSecretKey = sessionTokenResult.getCredentials().getSecretAccessKey();
        String sessionToken = sessionTokenResult.getCredentials().getSessionToken();

		SessionDetails sessionDetails = new SessionDetails();
		sessionDetails.setAccessKey(tempAccessKey);
		sessionDetails.setSecretKey(tempSecretKey);
		sessionDetails.setSessionToken(sessionToken);
		
		return sessionDetails;
	}

	@SuppressWarnings("deprecation")
	public static String[] getSessionToken(String accessKey, String secretKey, boolean useProxy, String proxyHost, int proxyPort) {
		// Proxy configuration
        ClientConfiguration clientConfig = new ClientConfiguration();
        if (useProxy) {
           clientConfig.setProxyHost(proxyHost);
           clientConfig.setProxyPort(proxyPort);           
           //clientConfig.setProxyUsername("your-username"); // Optional, if proxy requires authentication
           //clientConfig.setProxyPassword("your-password"); // Optional, if proxy requires authentication
        }
        // Create a basic credentials object
        BasicAWSCredentials awsCredentials = new BasicAWSCredentials(accessKey, secretKey);

        // Create an STS client with proxy configuration
        AWSSecurityTokenService stsClient = new AWSSecurityTokenServiceClient(awsCredentials, clientConfig);

        // Create a GetSessionToken request
        GetSessionTokenRequest sessionTokenRequest = new GetSessionTokenRequest()
                .withDurationSeconds(3600); // Specify the duration in seconds

        // Call GetSessionToken
        GetSessionTokenResult sessionTokenResult = stsClient.getSessionToken(sessionTokenRequest);

        // Extract the temporary credentials
        String tempAccessKey = sessionTokenResult.getCredentials().getAccessKeyId();
        String tempSecretKey = sessionTokenResult.getCredentials().getSecretAccessKey();
        String sessionToken = sessionTokenResult.getCredentials().getSessionToken();

		List<String> sessionDetails = Stream.of(tempAccessKey, tempSecretKey, sessionToken)
	              .collect(Collectors.toList());
		return sessionDetails.toArray(new String[0]);
	}
	
}
