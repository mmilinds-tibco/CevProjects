#!/bin/bash

# Check if filename is passed as argument
if [ $# -ne 1 ]; then
  echo "Usage: $0 <xml-file>"
  exit 1
fi

FILE=$1

# Step 1: Extract and de-escape all occurrences of the XPath
# Using xmlstarlet to extract the `expression` attributes and format them
xmlstarlet sel -N tibex='http://www.tibco.com/bpel/2007/extensions' -t -v "//tibex:inputBinding/@expression" -n "$FILE" | \
while IFS= read -r expression; do
  # Step 2: Pretty print the de-escaped expression
  echo "$expression" 
  # | xmlstarlet unesc 
  echo "-----" 
 # | xmllint --format - 
  # | xmlstarlet fo --recover
done

