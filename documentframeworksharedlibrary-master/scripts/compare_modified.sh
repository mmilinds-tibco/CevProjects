#!/bin/bash

# Replace this with your actual comparison utility
COMPARE_UTILITY="/local/ceva-git-repo-v3/eai/frameworkcomponents-ce/plugins/documentframeworksharedlibrary/scripts/compare_files.sh"

# Loop through all modified but unstaged files
git diff --name-only | while read -r file; do
    # Only process .bwp files
    if [[ "$file" == *.bwp ]]; then
        echo "Comparing $file ..."
        
        # Use git show to get the last committed version
        OLD_FILE=$(mktemp)
        git show HEAD:"$file" > "$OLD_FILE"
        
        # Run your comparison utility
        "$COMPARE_UTILITY" "$OLD_FILE" "$file"
        
        # Clean up temporary file
        rm "$OLD_FILE"
    fi
done

