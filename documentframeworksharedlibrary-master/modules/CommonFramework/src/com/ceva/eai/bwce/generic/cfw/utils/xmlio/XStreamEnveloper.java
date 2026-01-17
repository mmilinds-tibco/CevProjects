package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Serializable;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.input.BOMInputStream;


public class XStreamEnveloper {
	
    public enum EnvelopeType {
        cdata, xmlfrag, xmlstr
    }

    static final public class SourceReferences implements Serializable {

        private final static long serialVersionUID = 1L;
        private List<SourceReference> sourceReferenceList = new ArrayList<>();

        public List<SourceReference> getSourceReferences() {
			return sourceReferenceList;
		}
        
        public void setSourceReferences(List<SourceReference> sourceReferences) {
			this.sourceReferenceList.addAll(sourceReferences);
		}
       
    }
    
    static final public class SourceReference implements Serializable {

        private final static long serialVersionUID = 1L;
        private String parentMergePath = "";
        private InputStream payloadStream;
        private String payload = "";
        private String payloadEncoding = "UTF-8";
        private boolean isFile = false;   
        private boolean isStream = false;
        private boolean replaceTag = false;
        private boolean skipRoot = false;
        private boolean isPCData = true;
        private boolean isCData = false;

        static public SourceReference createMergeReference() {
            return new SourceReference();
        }

        public SourceReference() {
        }

        public SourceReference withParentMergePath(String path) {
            this.parentMergePath = path;
            return this;
        }

        public SourceReference withPayload(String payload, boolean isReference) {
            this.payload = payload;
            this.isFile = isReference;
            this.isStream = false;
            return this;
        }
        
        public SourceReference withPayloadStream(InputStream stream, String encoding) {
            this.payloadStream = stream;
            this.payloadEncoding = encoding;
            this.isStream = true;            
            return this;
        }
        
        public SourceReference asPCData() {
            this.isPCData = true;
            this.isCData = false;
            return this;
        }

        public SourceReference asCData() {
            this.isCData = true;
            this.isPCData= false;
            return this;
        }

        public SourceReference addRootTag() {
            this.skipRoot = false;
            return this;
        }

        public SourceReference skipRootTag() {
            this.skipRoot = true;
            return this;
        }

        public SourceReference replaceTag() {
            this.replaceTag = true;
            return this;
        }

        public SourceReference asChildTag() {
            this.replaceTag = false;
            return this;
        }
        
        public String getParentMergePath() {
            return parentMergePath;
        }

        public String getPayload() {
            return payload;
        }

        protected Reader getPayloadReader() throws Exception {
            Reader reader;
            if (isStream && this.payloadStream!=null) {
                reader = new BufferedReader(new InputStreamReader(payloadStream));
            } else if (isFile) {
                reader = new BufferedReader(new InputStreamReader(new BOMInputStream(new FileInputStream(getPayload()), false), getPayloadEncoding()));
            } else {
                reader = new BufferedReader(new StringReader(getPayload()));
            }            
            return reader;
        }
                
        public boolean isSkipRoot() {
            return skipRoot;
        }

        public boolean isFile() {
            return isFile;
        }
        
        public boolean isCData() {
            return isCData;
        }
        
        public boolean isPCData() {
            return isPCData;
        }

        public boolean isReplaceTag() {
            return replaceTag;
        }

        public boolean isStream() {
            return isStream;
        }
                
        public String getPayloadEncoding() {
            return payloadEncoding;
        }
    }    
}
