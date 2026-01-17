#!/bin/bash
find . -name "pom.xml" -exec xsltproc --stringparam "pomname" "{}" tibco_version.xslt {} \;
