package com.ceva.eai.bwce.generic.cfw.oauth;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import javax.xml.bind.annotation.XmlValue;

@XmlRootElement(name = "OAuthToken", namespace = "urn:com.ceva.eai.bwce.generic.cfw.oauth.OAuthToken")
@XmlType(propOrder = { "id_token", "token_type", "access_token","refresh_token","scope","expires_in","expires_ts","error","error_description","meta_data" })
public class OAuthToken implements Serializable {
	private static final long serialVersionUID = 1L;
	private String access_token;
	private String token_type;
	private long expires_in;
	private long expires_ts;
	private String scope;
	private String id_token;
	private String refresh_token;
	private String error;
	private String error_description;
    private List<MetaDataType> meta_data;

	public String getAccess_token() {
		return access_token;
	}

	@XmlElement(name = "access_token", required = false)
	public void setAccess_token(String access_token) {
		this.access_token = access_token;
	}

	public String getScope() {
		return scope;
	}

	@XmlElement(name = "scope", required = false)	
	public void setScope(String scope) {
		this.scope = scope;
	}

	public String getToken_type() {
		return token_type;
	}

	@XmlElement(name = "token_type", required = false)	
    public void setToken_type(String token_type) {
		this.token_type = token_type;
	}

	public long getExpires_in() {
		return expires_in;
	}

	@XmlElement(name = "expires_in", required = false)	
	public void setExpires_in(long expires_in) {
		this.expires_in = expires_in;
	}

	public long getExpires_ts() {
		return expires_ts;
	}

	@XmlElement(name = "expires_ts", required = false)		
	public void setExpires_ts(long expires_ts) {
		this.expires_ts = expires_ts;
	}

	public String getError() {
		return error;
	}

	@XmlElement(name = "error", required = false)		
	public void setError(String error) {
		this.error = error;
	}

	@XmlElement(name = "error_description", required = false)		
	public void setError_description(String error_description) {
		this.error_description = error_description;
	}

	public String getError_description() {
		return error_description;
	}

	public String getId_token() {
		return id_token;
	}

	@XmlElement(name = "id_token", required = false)		
	public void setId_token(String id_token) {
		this.id_token = id_token;
	}

	public String getRefresh_token() {
		return refresh_token;
	}

	@XmlElement(name = "refresh_token", required = false)		
	public void setRefresh_token(String refresh_token) {
		this.refresh_token = refresh_token;
	}

	@XmlElement(name = "meta_data", required = false)
    public List<MetaDataType> getMeta_data() {
        if (meta_data == null) {
            meta_data = new ArrayList<>();
        }
        return meta_data;
    }

    public void setMeta_data(List<MetaDataType> meta_data) {
        this.meta_data = meta_data;
    }

    //Nested class representing <meta_data> elements
    @XmlType(name = "MetaDataType")
    public static class MetaDataType implements Serializable {
        private static final long serialVersionUID = 1L;

        private String name;
        private String value;

        @XmlAttribute(name = "name", required = true)
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        @XmlValue
        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }	
}
