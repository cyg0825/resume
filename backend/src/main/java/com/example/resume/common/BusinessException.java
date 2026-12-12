package com.example.resume.common;

import lombok.Generated;

public class BusinessException extends RuntimeException {
   private final int code;

   public BusinessException(String message) {
      super(message);
      this.code = 500;
   }

   public BusinessException(int code, String message) {
      super(message);
      this.code = code;
   }

   @Generated
   public int getCode() {
      return this.code;
   }
}
