<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns="http://maven.apache.org/POM/4.0.0">
    <xsl:output method="text" encoding="UTF-8"/>
    <xsl:param name="pomname" select="''" />


    <xsl:template match="/">
        <xsl:for-each select="//m:dependency[m:groupId[starts-with(., 'com.ceva')]]" xmlns:m="http://maven.apache.org/POM/4.0.0">
            <xsl:value-of select="$pomname"/> <xsl:text>, </xsl:text>
            <xsl:value-of select="m:groupId"/> <xsl:text>, </xsl:text>
            <xsl:value-of select="m:artifactId"/> <xsl:text>, </xsl:text>
            <xsl:value-of select="m:version"/> <xsl:text>&#10;</xsl:text>
        </xsl:for-each>
    </xsl:template>
</xsl:stylesheet>
