<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" 
    xmlns:tib="http://www.tibco.com/bw/xslt/custom-functions"
    xmlns:bw="http://www.tibco.com/bw/xpath/bw-custom-functions" 
    xmlns:strutils="urn:ceva:eai:bwce:cfw:doc:xpathfnc:strutils" 
	xmlns:secure="urn:ceva:eai:bwce:cfw:doc:xpathfnc:secureutil" 
	xmlns:rulesutil="urn:ceva:eai:bwce:cfw:doc:xpathfnc:rulesutil"
	xmlns:dateutil="urn:ceva:eai:bwce:cfw:doc:xpathfnc:dateutil" 
	exclude-result-prefixes="tib bw strutils secure rulesutil dateutil"  version="2.0">
    <xsl:output omit-xml-declaration="yes" indent="yes"/>
    
    <xsl:template match="text()[string-length(.)>0]">
        <xsl:value-of select="strutils:changeSysVars(.)"/>
    </xsl:template>
    
    <xsl:template match="@*[string-length(.)>0]">
        <xsl:attribute name="{name(.)}">
            <xsl:value-of select="strutils:changeSysVars(.)"/>
        </xsl:attribute>
    </xsl:template>
        
    <xsl:template match="@* |node()">
        <xsl:copy>
            <xsl:apply-templates select="@* | node()"/>
        </xsl:copy>
    </xsl:template>
    
</xsl:stylesheet>
