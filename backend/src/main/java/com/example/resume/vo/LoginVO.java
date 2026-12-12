package com.example.resume.vo;

import lombok.Generated;

public class LoginVO {
   private String token;
   private String username;
   private String nickname;
   private String avatar;

   @Generated
   public String getToken() {
      return this.token;
   }

   @Generated
   public String getUsername() {
      return this.username;
   }

   @Generated
   public String getNickname() {
      return this.nickname;
   }

   @Generated
   public String getAvatar() {
      return this.avatar;
   }

   @Generated
   public void setToken(final String token) {
      this.token = token;
   }

   @Generated
   public void setUsername(final String username) {
      this.username = username;
   }

   @Generated
   public void setNickname(final String nickname) {
      this.nickname = nickname;
   }

   @Generated
   public void setAvatar(final String avatar) {
      this.avatar = avatar;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof LoginVO other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$token = this.getToken();
         Object other$token = other.getToken();
         if (this$token == null ? other$token == null : this$token.equals(other$token)) {
            Object this$username = this.getUsername();
            Object other$username = other.getUsername();
            if (this$username == null ? other$username == null : this$username.equals(other$username)) {
               Object this$nickname = this.getNickname();
               Object other$nickname = other.getNickname();
               if (this$nickname == null ? other$nickname == null : this$nickname.equals(other$nickname)) {
                  Object this$avatar = this.getAvatar();
                  Object other$avatar = other.getAvatar();
                  return this$avatar == null ? other$avatar == null : this$avatar.equals(other$avatar);
               } else {
                  return false;
               }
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
      return other instanceof LoginVO;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $token = this.getToken();
      result = result * 59 + ($token == null ? 43 : $token.hashCode());
      Object $username = this.getUsername();
      result = result * 59 + ($username == null ? 43 : $username.hashCode());
      Object $nickname = this.getNickname();
      result = result * 59 + ($nickname == null ? 43 : $nickname.hashCode());
      Object $avatar = this.getAvatar();
      return result * 59 + ($avatar == null ? 43 : $avatar.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "LoginVO(token="
         + this.getToken()
         + ", username="
         + this.getUsername()
         + ", nickname="
         + this.getNickname()
         + ", avatar="
         + this.getAvatar()
         + ")";
   }

   @Generated
   public LoginVO(final String token, final String username, final String nickname, final String avatar) {
      this.token = token;
      this.username = username;
      this.nickname = nickname;
      this.avatar = avatar;
   }
}
