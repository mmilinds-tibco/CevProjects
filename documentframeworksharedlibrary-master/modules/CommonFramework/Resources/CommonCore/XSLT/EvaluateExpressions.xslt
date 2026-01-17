<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:bw="http://www.tibco.com/bw/xpath/bw-custom-functions" xmlns:tib="http://www.tibco.com/bw/xslt/custom-functions" xmlns:strutils="urn:ceva:eai:bwce:cfw:doc:xpathfnc:strutils" xmlns:secure="urn:ceva:eai:bwce:cfw:doc:xpathfnc:secureutil" xmlns:rulesutil="urn:ceva:eai:bwce:cfw:doc:xpathfnc:rulesutil" xmlns:dateutil="urn:ceva:eai:bwce:cfw:doc:xpathfnc:dateutil" exclude-result-prefixes="tib bw strutils secure rulesutil dateutil" version="2.0">
  <xsl:output omit-xml-declaration="yes" indent="yes"/>
  <xsl:param name="msg"/>
  <xsl:variable name="flattenedMsg">
    <!-- Only include elements that have one meaningful text node and no children -->
    <xsl:for-each select="$msg/descendant-or-self::*[count(text()[normalize-space()]) = 1 and not(*)]">
      <xsl:element name="{local-name()}">
        <xsl:value-of select="normalize-space(text())"/>
      </xsl:element>
    </xsl:for-each>
  </xsl:variable>
  <xsl:template match="text()[string-length(.)&gt;0]">
    <xsl:value-of select="strutils:changeSysVars(.)"/>
  </xsl:template>
  <xsl:template match="@*[string-length(.)&gt;0]">
    <xsl:attribute name="{name(.)}">
      <xsl:value-of select="strutils:changeSysVars(.)"/>
    </xsl:attribute>
  </xsl:template>
  <xsl:template match="*[@isXpath='true' or @isXPath='true']">
    <xsl:if test="string-length(.)&gt;0">
      <xsl:element name="{name(.)}" namespace="{namespace-uri(.)}">
        <xsl:apply-templates select="@*"/>
        <xsl:variable name="val" select="strutils:changeSysVars(.)"/>
        <xsl:variable name="eval" select="string(tib:evaluate-xpath($val,$msg)[1])"/>
        <xsl:value-of select="$eval"/>
      </xsl:element>
    </xsl:if>
  </xsl:template>
  <xsl:template match="*[@isTemplate='true']">
    <xsl:if test="string-length(.)&gt;0">
      <xsl:element name="{name(.)}" namespace="{namespace-uri(.)}">
        <xsl:apply-templates select="@*"/>
        <xsl:value-of select="strutils:applyTemplate(.,$flattenedMsg/*)"/>
      </xsl:element>
    </xsl:if>
  </xsl:template>
  <xsl:template match="@* |node()">
    <xsl:copy>
      <xsl:apply-templates select="@* | node()"/>
    </xsl:copy>
  </xsl:template>
</xsl:stylesheet>
