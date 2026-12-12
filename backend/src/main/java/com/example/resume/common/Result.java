package com.example.resume.common;

import java.io.Serializable;
import lombok.Generated;

public class Result<T> implements Serializable {
   private Integer code;
   private String msg;
   private T data;

   public Result() {
   }

   public Result(Integer code, String msg, T data) {
      this.code = code;
      this.msg = msg;
      this.data = data;
   }

   public static <T> Result<T> success() {
      return new Result<>(200, "success", null);
   }

   public static <T> Result<T> success(T data) {
      return new Result<>(200, "success", data);
   }

   public static <T> Result<T> error(int code, String msg) {
      return new Result<>(code, msg, null);
   }

   public static <T> Result<T> error(String msg) {
      return new Result<>(500, msg, null);
   }

   @Generated
   public Integer getCode() {
      return this.code;
   }

   @Generated
   public String getMsg() {
      return this.msg;
   }

   @Generated
   public T getData() {
      return this.data;
   }

   @Generated
   public void setCode(final Integer code) {
      this.code = code;
   }

   @Generated
   public void setMsg(final String msg) {
      this.msg = msg;
   }

   @Generated
   public void setData(final T data) {
      this.data = data;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof Result<?> other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$code = this.getCode();
         Object other$code = other.getCode();
         if (this$code == null ? other$code == null : this$code.equals(other$code)) {
            Object this$msg = this.getMsg();
            Object other$msg = other.getMsg();
            if (this$msg == null ? other$msg == null : this$msg.equals(other$msg)) {
               Object this$data = this.getData();
               Object other$data = other.getData();
               return this$data == null ? other$data == null : this$data.equals(other$data);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof Result;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $code = this.getCode();
      result = result * 59 + ($code == null ? 43 : $code.hashCode());
      Object $msg = this.getMsg();
      result = result * 59 + ($msg == null ? 43 : $msg.hashCode());
      Object $data = this.getData();
      return result * 59 + ($data == null ? 43 : $data.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "Result(code=" + this.getCode() + ", msg=" + this.getMsg() + ", data=" + this.getData() + ")";
   }
}
