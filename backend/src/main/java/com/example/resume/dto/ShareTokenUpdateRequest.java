package com.example.resume.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Generated;

public class ShareTokenUpdateRequest {
   @NotBlank(
      message = "请填写 Token"
   )
   @Pattern(
      regexp = "^[0-9a-fA-F]{64}$",
      message = "Token 需为 64 位十六进制字符串"
   )
   private String token;

   @Generated
   public String getToken() {
      return this.token;
   }

   @Generated
   public void setToken(final String token) {
      this.token = token;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ShareTokenUpdateRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$token = this.getToken();
         Object other$token = other.getToken();
         return this$token == null ? other$token == null : this$token.equals(other$token);
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof ShareTokenUpdateRequest;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $token = this.getToken();
      return result * 59 + ($token == null ? 43 : $token.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "ShareTokenUpdateRequest(token=" + this.getToken() + ")";
   }
}
