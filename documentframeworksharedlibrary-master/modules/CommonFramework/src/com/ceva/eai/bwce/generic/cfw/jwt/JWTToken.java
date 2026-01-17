package com.ceva.eai.bwce.generic.cfw.jwt;

import io.fusionauth.jwt.domain.JWT;
import java.io.Serializable;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 *
 * @author nlou
 */

@XmlRootElement(name = "JWTToken", namespace = "urn:ceva:eai:bwce:cfw:doc:jwt:token")
@XmlType(propOrder = { "audience", "expiration", "issuedAt", "issuer", "notBefore", "allClaims", "subject", "uniqueId", "expired", "unavailableForProcessing" })
public class JWTToken implements Serializable {
	private static final long serialVersionUID = 1L;
	private String audience = "";
	private String expiration = "";
	private String issuedAt = "";
	private String issuer = "";
	private String notBefore = "";
	private Claim[] allClaims;
	private String subject = "";
	private String uniqueId = "";
	private boolean expired = false;
	private boolean unavailableForProcessing = false;

	public JWTToken() {
	}

	public static class Builder {

		private JWT jwt;

		static Builder getBuilder(JWT token) {
			Builder builder = new Builder();
			builder.jwt = token;
			return builder;
		}

		private String substringAfterLast(final String str, final String delimiter) {
			return str.substring(str.lastIndexOf(delimiter) + 1);
		}

		private String substringBeforeLast(final String str, final String delimiter) {
			return str.substring(0, str.lastIndexOf(delimiter) + 1);
		}

		@SuppressWarnings("unchecked")
		private List<String> mapValues(String baseName, Object val) {
			ArrayList<String> retvalues = new ArrayList<>();
			if (val instanceof List) {
				List<Object> valList = (List<Object>) val;
				for (int i = 0; i < valList.size(); i++) {
					retvalues.addAll(mapValues(baseName, valList.get(i)));
				}
			} else if (val instanceof Map) {
				Map<Object, Object> valMap = (Map<Object, Object>) val;
				for (Map.Entry<Object,Object> mapEntry : valMap.entrySet()) {
					retvalues.addAll(mapValues(mapEntry.getKey().toString(), mapEntry.getValue()));
				}
			} else if (val != null) {
				if (baseName != null && !baseName.isEmpty()) {
					retvalues.add(baseName + ":" + val.toString());
				} else {
					retvalues.add(val.toString());
				}
			}
			return retvalues;
		}

		public JWTToken build() {
			JWTToken token = new JWTToken();
			if (jwt.audience != null) {
				token.setAudience(jwt.audience.toString());
			}
			token.setIssuer(jwt.issuer);
			token.setSubject(jwt.subject);
			token.setUniqueId(jwt.uniqueId);
			token.setExpired(jwt.isExpired());
			token.setUnavailableForProcessing(jwt.isUnavailableForProcessing());
			if (jwt.expiration != null) {
				token.setExpiration(jwt.expiration.format(DateTimeFormatter.ISO_INSTANT));
			}
			if (jwt.issuedAt != null) {
				token.setIssuedAt(jwt.issuedAt.format(DateTimeFormatter.ISO_INSTANT));
			}
			if (jwt.notBefore != null) {
				token.setNotBefore(jwt.notBefore.format(DateTimeFormatter.ISO_INSTANT));
			}

			Map<String, Object> otherClaims = jwt.getAllClaims();
			List<Claim> claims = new ArrayList<>();
			otherClaims.entrySet().forEach(entry -> {
				String key = entry.getKey();
				Object val = entry.getValue();
				if (key != null && val != null) {
					Claim claim = new Claim();
					String nameStr = substringAfterLast(key, "/");
					String domainStr = substringBeforeLast(key, "/");
					claim.name = nameStr;
					claim.domain = domainStr;
					claim.values = mapValues("", val).toArray(new String[0]);
					claims.add(claim);
				}
			});
			token.setAllClaims(claims.toArray(new Claim[0]));
			return token;
		}

	}

//
	public static class Claim implements Serializable {

		private static final long serialVersionUID = 1L;
		private String name;
		private String domain;
		private String[] values;

		public String getName() {
			return name;
		}

		public String getDomain() {
			return domain;
		}

		public String[] getValues() {
			return values;
		}
		
		public void setName(String name) {
			this.name = name;
		}
		
		public void setDomain(String domain) {
			this.domain = domain;
		}
		
		public void setValues(String[] values) {
			this.values = values;
		}

	}

	public String getAudience() {
		return audience;
	}

	public String getExpiration() {
		return expiration;
	}

	public String getIssuedAt() {
		return issuedAt;
	}

	public String getIssuer() {
		return issuer;
	}

	public String getNotBefore() {
		return notBefore;
	}

	public Claim[] getAllClaims() {
		return allClaims;
	}

	public String getSubject() {
		return subject;
	}

	public String getUniqueId() {
		return uniqueId;
	}

	public boolean isExpired() {
		return expired;
	}

	public boolean isUnavailableForProcessing() {
		return unavailableForProcessing;
	}

	public void setAudience(String audience) {
		this.audience = audience;
	}

	public void setExpiration(String expiration) {
		this.expiration = expiration;
	}

	public void setIssuedAt(String issuedAt) {
		this.issuedAt = issuedAt;
	}

	public void setIssuer(String issuer) {
		this.issuer = issuer;
	}

	public void setNotBefore(String notBefore) {
		this.notBefore = notBefore;
	}

	public void setAllClaims(Claim[] allClaims) {
		this.allClaims = allClaims;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public void setUniqueId(String uniqueId) {
		this.uniqueId = uniqueId;
	}

	public void setExpired(boolean expired) {
		this.expired = expired;
	}

	public void setUnavailableForProcessing(boolean unavailableForProcessing) {
		this.unavailableForProcessing = unavailableForProcessing;
	}

}
