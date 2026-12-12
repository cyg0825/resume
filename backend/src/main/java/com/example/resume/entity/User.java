package com.example.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Generated;

@TableName("`user`")
public class User {
   @TableId(
      type = IdType.AUTO
   )
   private Long id;
   private String username;
   private String password;
   private String nickname;
   private String avatar;
   private LocalDateTime createTime;

   @Generated
   public Long getId() {
      return this.id;
   }

   @Generated
   public String getUsername() {
      return this.username;
   }

   @Generated
   public String getPassword() {
      return this.password;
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
   public LocalDateTime getCreateTime() {
      return this.createTime;
   }

   @Generated
   public void setId(final Long id) {
      this.id = id;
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
   public void setNickname(final String nickname) {
      this.nickname = nickname;
   }

   @Generated
   public void setAvatar(final String avatar) {
      this.avatar = avatar;
   }

   @Generated
   public void setCreateTime(final LocalDateTime createTime) {
      this.createTime = createTime;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof User other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$id = this.getId();
         Object other$id = other.getId();
         if (this$id == null ? other$id == null : this$id.equals(other$id)) {
            Object this$username = this.getUsername();
            Object other$username = other.getUsername();
            if (this$username == null ? other$username == null : this$username.equals(other$username)) {
               Object this$password = this.getPassword();
               Object other$password = other.getPassword();
               if (this$password == null ? other$password == null : this$password.equals(other$password)) {
                  Object this$nickname = this.getNickname();
                  Object other$nickname = other.getNickname();
                  if (this$nickname == null ? other$nickname == null : this$nickname.equals(other$nickname)) {
                     Object this$avatar = this.getAvatar();
                     Object other$avatar = other.getAvatar();
                     if (this$avatar == null ? other$avatar == null : this$avatar.equals(other$avatar)) {
                        Object this$createTime = this.getCreateTime();
                        Object other$createTime = other.getCreateTime();
                        return this$createTime == null ? other$createTime == null : this$createTime.equals(other$createTime);
                     } else {
                        return false;
                     }
                  } else {
                     return false;
                  }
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
      return other instanceof User;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $id = this.getId();
      result = result * 59 + ($id == null ? 43 : $id.hashCode());
      Object $username = this.getUsername();
      result = result * 59 + ($username == null ? 43 : $username.hashCode());
      Object $password = this.getPassword();
      result = result * 59 + ($password == null ? 43 : $password.hashCode());
      Object $nickname = this.getNickname();
      result = result * 59 + ($nickname == null ? 43 : $nickname.hashCode());
      Object $avatar = this.getAvatar();
      result = result * 59 + ($avatar == null ? 43 : $avatar.hashCode());
      Object $createTime = this.getCreateTime();
      return result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "User(id="
         + this.getId()
         + ", username="
         + this.getUsername()
         + ", password="
         + this.getPassword()
         + ", nickname="
         + this.getNickname()
         + ", avatar="
         + this.getAvatar()
         + ", createTime="
         + this.getCreateTime()
         + ")";
   }
}
