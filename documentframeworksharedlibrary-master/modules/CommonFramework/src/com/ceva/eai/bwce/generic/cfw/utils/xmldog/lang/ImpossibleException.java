package com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang;

public class ImpossibleException extends RuntimeException{
	private static final long serialVersionUID = 1L;

	public ImpossibleException(){
        this("this is impossible");
    }

    public ImpossibleException(String message){
        super(message);
    }

    public ImpossibleException(String message, Throwable cause){
        super(message, cause);
    }

    public ImpossibleException(Throwable cause){
        super(cause);
    }
}
