package com.example.resume.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Generated;

@TableName("resume_version")
public class ResumeVersion {
   @TableId(
      type = IdType.AUTO
   )
   private Long id;
   private String versionName;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String description;
   private Integer isDefault;
   private LocalDateTime createTime;
   @TableField(
      fill = FieldFill.INSERT_UPDATE
   )
   private LocalDateTime updateTime;

   @Generated
   public Long getId() {
      return this.id;
   }

   @Generated
   public String getVersionName() {
      return this.versionName;
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   @Generated
   public Integer getIsDefault() {
      return this.isDefault;
   }

   @Generated
   public LocalDateTime getCreateTime() {
      return this.createTime;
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
   public void setVersionName(final String versionName) {
      this.versionName = versionName;
   }

   @Generated
   public void setDescription(final String description) {
      this.description = description;
   }

   @Generated
   public void setIsDefault(final Integer isDefault) {
      this.isDefault = isDefault;
   }

   @Generated
   public void setCreateTime(final LocalDateTime createTime) {
      this.createTime = createTime;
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
      } else if (!(o instanceof ResumeVersion other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$id = this.getId();
         Object other$id = other.getId();
         if (this$id == null ? other$id == null : this$id.equals(other$id)) {
            Object this$isDefault = this.getIsDefault();
            Object other$isDefault = other.getIsDefault();
            if (this$isDefault == null ? other$isDefault == null : this$isDefault.equals(other$isDefault)) {
               Object this$versionName = this.getVersionName();
               Object other$versionName = other.getVersionName();
               if (this$versionName == null ? other$versionName == null : this$versionName.equals(other$versionName)) {
                  Object this$description = this.getDescription();
                  Object other$description = other.getDescription();
                  if (this$description == null ? other$description == null : this$description.equals(other$description)) {
                     Object this$createTime = this.getCreateTime();
                     Object other$createTime = other.getCreateTime();
                     if (this$createTime == null ? other$createTime == null : this$createTime.equals(other$createTime)) {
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
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof ResumeVersion;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $id = this.getId();
      result = result * 59 + ($id == null ? 43 : $id.hashCode());
      Object $isDefault = this.getIsDefault();
      result = result * 59 + ($isDefault == null ? 43 : $isDefault.hashCode());
      Object $versionName = this.getVersionName();
      result = result * 59 + ($versionName == null ? 43 : $versionName.hashCode());
      Object $description = this.getDescription();
      result = result * 59 + ($description == null ? 43 : $description.hashCode());
      Object $createTime = this.getCreateTime();
      result = result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
      Object $updateTime = this.getUpdateTime();
      return result * 59 + ($updateTime == null ? 43 : $updateTime.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "ResumeVersion(id="
         + this.getId()
         + ", versionName="
         + this.getVersionName()
         + ", description="
         + this.getDescription()
         + ", isDefault="
         + this.getIsDefault()
         + ", createTime="
         + this.getCreateTime()
         + ", updateTime="
         + this.getUpdateTime()
         + ")";
   }
}
