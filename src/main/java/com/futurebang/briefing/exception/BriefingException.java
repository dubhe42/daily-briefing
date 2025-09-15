package com.futurebang.briefing.exception;

/**
 * 简报系统自定义异常
 * 
 * @author futurebang
 */
public class BriefingException extends RuntimeException {
    
    public BriefingException(String message) {
        super(message);
    }
    
    public BriefingException(String message, Throwable cause) {
        super(message, cause);
    }
}
