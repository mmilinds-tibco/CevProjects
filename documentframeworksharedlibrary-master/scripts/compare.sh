#!/bin/bash
BASE1=/local/ceva-git-repo-v3/eai/frameworkcomponents-ce/plugins/temp/documentframeworksharedlibrary/modules/MQTechPlugin/
BASE2=/local/ceva-git-repo-v3/eai/frameworkcomponents-ce/plugins/documentframeworksharedlibrary/modules/MQTechPlugin/
java -jar /home/local/java/projects-j/XPathDiffExtractor/target/XPathDiffExtractor-1.0.0-SNAPSHOT.jar -f1 "${BASE1}/$1" -f2 "${BASE2}/$1" -x "//tibex:inputBinding/@expression" -xk "//xsl:template/@name" -n "tibex=http://www.tibco.com/bpel/2007/extensions,xsl=http://www.w3.org/1999/XSL/Transform" -t "/usr/bin/meld"
