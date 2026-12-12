package com.example.resume.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Generated;

@TableName("site_config")
public class SiteConfig {
   @TableId(
      type = IdType.INPUT
   )
   private Long id;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String siteTitle;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String defaultTheme;
   private Integer aiEnabled;
   @TableField(
      fill = FieldFill.INSERT_UPDATE
   )
   private LocalDateTime updateTime;

   @Generated
   public Long getId() {
      return this.id;
   }

   @Generated
   public String getSiteTitle() {
      return this.siteTitle;
   }

   @Generated
   public String getDefaultTheme() {
      return this.defaultTheme;
   }

   @Generated
   public Integer getAiEnabled() {
      return this.aiEnabled;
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
   public void setSiteTitle(final String siteTitle) {
      this.siteTitle = siteTitle;
   }

   @Generated
   public void setDefaultTheme(final String defaultTheme) {
      this.defaultTheme = defaultTheme;
   }

   @Generated
   public void setAiEnabled(final Integer aiEnabled) {
      this.aiEnabled = aiEnabled;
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
      } else if (!(o instanceof SiteConfig other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$id = this.getId();
         Object other$id = other.getId();
         if (this$id == null ? other$id == null : this$id.equals(other$id)) {
            Object this$aiEnabled = this.getAiEnabled();
            Object other$aiEnabled = other.getAiEnabled();
            if (this$aiEnabled == null ? other$aiEnabled == null : this$aiEnabled.equals(other$aiEnabled)) {
               Object this$siteTitle = this.getSiteTitle();
               Object other$siteTitle = other.getSiteTitle();
               if (this$siteTitle == null ? other$siteTitle == null : this$siteTitle.equals(other$siteTitle)) {
                  Object this$defaultTheme = this.getDefaultTheme();
                  Object other$defaultTheme = other.getDefaultTheme();
                  if (this$defaultTheme == null ? other$defaultTheme == null : this$defaultTheme.equals(other$defaultTheme)) {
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
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof SiteConfig;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $id = this.getId();
      result = result * 59 + ($id == null ? 43 : $id.hashCode());
      Object $aiEnabled = this.getAiEnabled();
      result = result * 59 + ($aiEnabled == null ? 43 : $aiEnabled.hashCode());
      Object $siteTitle = this.getSiteTitle();
      result = result * 59 + ($siteTitle == null ? 43 : $siteTitle.hashCode());
      Object $defaultTheme = this.getDefaultTheme();
      result = result * 59 + ($defaultTheme == null ? 43 : $defaultTheme.hashCode());
      Object $updateTime = this.getUpdateTime();
      return result * 59 + ($updateTime == null ? 43 : $updateTime.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "SiteConfig(id="
         + this.getId()
         + ", siteTitle="
         + this.getSiteTitle()
         + ", defaultTheme="
         + this.getDefaultTheme()
         + ", aiEnabled="
         + this.getAiEnabled()
         + ", updateTime="
         + this.getUpdateTime()
         + ")";
   }
}
