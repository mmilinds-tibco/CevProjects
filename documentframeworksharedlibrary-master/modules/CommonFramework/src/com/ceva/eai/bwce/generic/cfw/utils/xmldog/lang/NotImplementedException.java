package com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang;

public class NotImplementedException extends RuntimeException{
	private static final long serialVersionUID = 1L;

    public NotImplementedException(){
    }

    public NotImplementedException(String message){
        super(message);
    }
}
