package com.example.resume.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Generated;

public class PasswordChangeRequest {
   @NotBlank(
      message = "请填写原密码"
   )
   private String oldPassword;
   @NotBlank(
      message = "请填写新密码"
   )
   @Size(
      min = 8,
      max = 64,
      message = "新密码长度需为 8~64 位"
   )
   private String newPassword;

   @Generated
   public String getOldPassword() {
      return this.oldPassword;
   }

   @Generated
   public String getNewPassword() {
      return this.newPassword;
   }

   @Generated
   public void setOldPassword(final String oldPassword) {
      this.oldPassword = oldPassword;
   }

   @Generated
   public void setNewPassword(final String newPassword) {
      this.newPassword = newPassword;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof PasswordChangeRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$oldPassword = this.getOldPassword();
         Object other$oldPassword = other.getOldPassword();
         if (this$oldPassword == null ? other$oldPassword == null : this$oldPassword.equals(other$oldPassword)) {
            Object this$newPassword = this.getNewPassword();
            Object other$newPassword = other.getNewPassword();
            return this$newPassword == null ? other$newPassword == null : this$newPassword.equals(other$newPassword);
         } else {
            return false;
         }
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof PasswordChangeRequest;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $oldPassword = this.getOldPassword();
      result = result * 59 + ($oldPassword == null ? 43 : $oldPassword.hashCode());
      Object $newPassword = this.getNewPassword();
      return result * 59 + ($newPassword == null ? 43 : $newPassword.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "PasswordChangeRequest(oldPassword=" + this.getOldPassword() + ", newPassword=" + this.getNewPassword() + ")";
   }
}
