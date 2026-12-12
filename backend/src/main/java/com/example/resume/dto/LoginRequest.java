package com.example.resume.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Generated;

public class LoginRequest {
   @NotBlank(
      message = "用户名不能为空"
   )
   private String username;
   @NotBlank(
      message = "密码不能为空"
   )
   private String password;

   @Generated
   public String getUsername() {
      return this.username;
   }

   @Generated
   public String getPassword() {
      return this.password;
   }

   @Generated
   public void setUsername(final String username) {
      this.username = username;
   }

   @Generated
   public void setPassword(final String password) {
      this.password = password;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof LoginRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$username = this.getUsername();
         Object other$username = other.getUsername();
         if (this$username == null ? other$username == null : this$username.equals(other$username)) {
            Object this$password = this.getPassword();
            Object other$password = other.getPassword();
            return this$password == null ? other$password == null : this$password.equals(other$password);
         } else {
            return false;
         }
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof LoginRequest;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $username = this.getUsername();
      result = result * 59 + ($username == null ? 43 : $username.hashCode());
      Object $password = this.getPassword();
      return result * 59 + ($password == null ? 43 : $password.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "LoginRequest(username=" + this.getUsername() + ", password=" + this.getPassword() + ")";
   }
}
