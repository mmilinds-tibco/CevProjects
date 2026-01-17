package com.ceva.eai.bwce.sftptechplugin.method;

import com.ceva.eai.bwce.sftptechplugin.sshftp.*;

public class Disconnect{
/****** START SET/GET METHOD, DO NOT MODIFY *****/
	protected Object SFTPConnection = null;
	protected String[] RemoteCommand = null;
	public Object getSFTPConnection() {
		return SFTPConnection;
	}
	public void setSFTPConnection(Object val) {
		SFTPConnection = val;
	}
	public String[] getRemoteCommand() {
		return RemoteCommand;
	}
	public void setRemoteCommand(String[] val) {
		RemoteCommand = val;
	}
/****** END SET/GET METHOD, DO NOT MODIFY *****/
	public Disconnect() {
	}
	public void invoke() throws Exception {
/* Available Variables: DO NOT MODIFY
	In  : Object SFTPConnection
	In  : String[] RemoteCommand
* Available Variables: DO NOT MODIFY *****/
        if (SFTPConnection instanceof SFtpConnection) try {
           SFtpConnection sftp = (SFtpConnection) SFTPConnection;
           try {
               if (RemoteCommand != null) {
                   for (int i = 0; i < RemoteCommand.length; i++) {
                       sftp.doRemoteCommand(RemoteCommand[i]);
                   }
               }
           } finally {
               try {
                   sftp.disconnect();
               } catch (Exception e) {
                   // ignore
               }
           } 
       }catch (Exception e) {
               // ignore
       } 
   }
}
