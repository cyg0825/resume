package com.example.resume.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.resume.common.AssetUrl;
import java.time.LocalDateTime;
import lombok.Generated;

@TableName("profile")
public class Profile {
   @TableId(
      type = IdType.AUTO
   )
   private Long id;
   private Long versionId;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String name;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String jobTitle;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String slogan;
   @AssetUrl
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String avatar;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String email;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String phone;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String wechat;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String github;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String gitee;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String csdn;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String address;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String about;
   @TableField(
      fill = FieldFill.INSERT_UPDATE
   )
   private LocalDateTime updateTime;

   @Generated
   public Long getId() {
      return this.id;
   }

   @Generated
   public Long getVersionId() {
      return this.versionId;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public String getJobTitle() {
      return this.jobTitle;
   }

   @Generated
   public String getSlogan() {
      return this.slogan;
   }

   @Generated
   public String getAvatar() {
      return this.avatar;
   }

   @Generated
   public String getEmail() {
      return this.email;
   }

   @Generated
   public String getPhone() {
      return this.phone;
   }

   @Generated
   public String getWechat() {
      return this.wechat;
   }

   @Generated
   public String getGithub() {
      return this.github;
   }

   @Generated
   public String getGitee() {
      return this.gitee;
   }

   @Generated
   public String getCsdn() {
      return this.csdn;
   }

   @Generated
   public String getAddress() {
      return this.address;
   }

   @Generated
   public String getAbout() {
      return this.about;
   }

   @Generated
   public LocalDateTime getUpdateTime() {
      return this.updateTime;
   }

   @Generated
   public void setId(final Long id) {
      this.id = id;
   }

   @Generated
   public void setVersionId(final Long versionId) {
      this.versionId = versionId;
   }

   @Generated
   public void setName(final String name) {
      this.name = name;
   }

   @Generated
   public void setJobTitle(final String jobTitle) {
      this.jobTitle = jobTitle;
   }

   @Generated
   public void setSlogan(final String slogan) {
      this.slogan = slogan;
   }

   @Generated
   public void setAvatar(final String avatar) {
      this.avatar = avatar;
   }

   @Generated
   public void setEmail(final String email) {
      this.email = email;
   }

   @Generated
   public void setPhone(final String phone) {
      this.phone = phone;
   }

   @Generated
   public void setWechat(final String wechat) {
      this.wechat = wechat;
   }

   @Generated
   public void setGithub(final String github) {
      this.github = github;
   }

   @Generated
   public void setGitee(final String gitee) {
      this.gitee = gitee;
   }

   @Generated
   public void setCsdn(final String csdn) {
      this.csdn = csdn;
   }

   @Generated
   public void setAddress(final String address) {
      this.address = address;
   }

   @Generated
   public void setAbout(final String about) {
      this.about = about;
   }

   @Generated
   public void setUpdateTime(final LocalDateTime updateTime) {
      this.updateTime = updateTime;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof Profile other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$id = this.getId();
         Object other$id = other.getId();
         if (this$id == null ? other$id == null : this$id.equals(other$id)) {
            Object this$versionId = this.getVersionId();
            Object other$versionId = other.getVersionId();
            if (this$versionId == null ? other$versionId == null : this$versionId.equals(other$versionId)) {
               Object this$name = this.getName();
               Object other$name = other.getName();
               if (this$name == null ? other$name == null : this$name.equals(other$name)) {
                  Object this$jobTitle = this.getJobTitle();
                  Object other$jobTitle = other.getJobTitle();
                  if (this$jobTitle == null ? other$jobTitle == null : this$jobTitle.equals(other$jobTitle)) {
                     Object this$slogan = this.getSlogan();
                     Object other$slogan = other.getSlogan();
                     if (this$slogan == null ? other$slogan == null : this$slogan.equals(other$slogan)) {
                        Object this$avatar = this.getAvatar();
                        Object other$avatar = other.getAvatar();
                        if (this$avatar == null ? other$avatar == null : this$avatar.equals(other$avatar)) {
                           Object this$email = this.getEmail();
                           Object other$email = other.getEmail();
                           if (this$email == null ? other$email == null : this$email.equals(other$email)) {
                              Object this$phone = this.getPhone();
                              Object other$phone = other.getPhone();
                              if (this$phone == null ? other$phone == null : this$phone.equals(other$phone)) {
                                 Object this$wechat = this.getWechat();
                                 Object other$wechat = other.getWechat();
                                 if (this$wechat == null ? other$wechat == null : this$wechat.equals(other$wechat)) {
                                    Object this$github = this.getGithub();
                                    Object other$github = other.getGithub();
                                    if (this$github == null ? other$github == null : this$github.equals(other$github)) {
                                       Object this$gitee = this.getGitee();
                                       Object other$gitee = other.getGitee();
                                       if (this$gitee == null ? other$gitee == null : this$gitee.equals(other$gitee)) {
                                          Object this$csdn = this.getCsdn();
                                          Object other$csdn = other.getCsdn();
                                          if (this$csdn == null ? other$csdn == null : this$csdn.equals(other$csdn)) {
                                             Object this$address = this.getAddress();
                                             Object other$address = other.getAddress();
                                             if (this$address == null ? other$address == null : this$address.equals(other$address)) {
                                                Object this$about = this.getAbout();
                                                Object other$about = other.getAbout();
                                                if (this$about == null ? other$about == null : this$about.equals(other$about)) {
                                                   Object this$updateTime = this.getUpdateTime();
                                                   Object other$updateTime = other.getUpdateTime();
                                                   return this$updateTime == null ? other$updateTime == null : this$updateTime.equals(other$updateTime);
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
      return other instanceof Profile;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $id = this.getId();
      result = result * 59 + ($id == null ? 43 : $id.hashCode());
      Object $versionId = this.getVersionId();
      result = result * 59 + ($versionId == null ? 43 : $versionId.hashCode());
      Object $name = this.getName();
      result = result * 59 + ($name == null ? 43 : $name.hashCode());
      Object $jobTitle = this.getJobTitle();
      result = result * 59 + ($jobTitle == null ? 43 : $jobTitle.hashCode());
      Object $slogan = this.getSlogan();
      result = result * 59 + ($slogan == null ? 43 : $slogan.hashCode());
      Object $avatar = this.getAvatar();
      result = result * 59 + ($avatar == null ? 43 : $avatar.hashCode());
      Object $email = this.getEmail();
      result = result * 59 + ($email == null ? 43 : $email.hashCode());
      Object $phone = this.getPhone();
      result = result * 59 + ($phone == null ? 43 : $phone.hashCode());
      Object $wechat = this.getWechat();
      result = result * 59 + ($wechat == null ? 43 : $wechat.hashCode());
      Object $github = this.getGithub();
      result = result * 59 + ($github == null ? 43 : $github.hashCode());
      Object $gitee = this.getGitee();
      result = result * 59 + ($gitee == null ? 43 : $gitee.hashCode());
      Object $csdn = this.getCsdn();
      result = result * 59 + ($csdn == null ? 43 : $csdn.hashCode());
      Object $address = this.getAddress();
      result = result * 59 + ($address == null ? 43 : $address.hashCode());
      Object $about = this.getAbout();
      result = result * 59 + ($about == null ? 43 : $about.hashCode());
      Object $updateTime = this.getUpdateTime();
      return result * 59 + ($updateTime == null ? 43 : $updateTime.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "Profile(id="
         + this.getId()
         + ", versionId="
         + this.getVersionId()
         + ", name="
         + this.getName()
         + ", jobTitle="
         + this.getJobTitle()
         + ", slogan="
         + this.getSlogan()
         + ", avatar="
         + this.getAvatar()
         + ", email="
         + this.getEmail()
         + ", phone="
         + this.getPhone()
         + ", wechat="
         + this.getWechat()
         + ", github="
         + this.getGithub()
         + ", gitee="
         + this.getGitee()
         + ", csdn="
         + this.getCsdn()
         + ", address="
         + this.getAddress()
         + ", about="
         + this.getAbout()
         + ", updateTime="
         + this.getUpdateTime()
         + ")";
   }
}
