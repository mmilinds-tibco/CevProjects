# DocumentFrameworkSharedLibrary
___ 
## **MonoRepo for Shared Libraries used in DocumentFramework.**
Components in this shared library are released as a single unit but as separate useable shared component. Each components has the same version as the version of this aggregate component.

___ 
## **Release Instructions**
### **1. Version Update**
Update the version of POM of the modules to the same version as that of the aggregator POM. This can be done using the Versions Maven Plugin. Commands are mentioned below:
  - # mvn versions:set -DnewVersion=[New Version] -DprocessAllModules -DgenerateBackupPoms=false
  - # find . -name "MANIFEST.MF" -exec sed -r -i 's|[Old Version]|[New Version]n|g' {} \;
The changes to the POM versions can now be commited in git.

### **2. Update CHANGELOG.md**
Update the CHANGELOG.md to reflect the features added, bugs fixed etc. clearly for each module. Make sure the version is mentioned correctly

