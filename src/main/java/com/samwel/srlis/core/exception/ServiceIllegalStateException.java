package com.samwel.srlis.core.exception;

import java.io.Serial;

public class ServiceIllegalStateException extends IllegalStateException {
        @Serial
        private static final long serialVersionUID = 1L;
        
        public ServiceIllegalStateException(String message) {
            super(message);
        }
    }