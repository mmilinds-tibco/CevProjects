package  com.ceva.eai.bwce.generic.cfw.http.uritemplate;

import java.io.Serializable;

/**
 *
 * @author nlou
 */
public class URINameValuePairs implements Serializable {

	private static final long serialVersionUID = 1L;
	private URINameValuePair[] nameValuePairs = new URINameValuePair[0];

    /**
     * @return the nameValuePairs
     */
    public URINameValuePair[] getNameValuePairs() {
        return nameValuePairs;
    }

    /**
     * @param nameValuePairs the nameValuePairs to set
     */
    public void setNameValuePairs(URINameValuePair[] nameValuePairs) {
        this.nameValuePairs = nameValuePairs;
    }
           
}
