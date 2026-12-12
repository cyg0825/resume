package com.example.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import lombok.Generated;

@TableName("share_link")
public class ShareLink {
   @TableId(
      type = IdType.AUTO
   )
   private Long id;
   private String token;
   private String remark;
   private Long versionId;
   @JsonFormat(
      pattern = "yyyy-MM-dd HH:mm:ss"
   )
   private LocalDateTime expireTime;
   private Integer maxViews;
   private Integer viewCount;
   private Integer enabled;
   @JsonFormat(
      pattern = "yyyy-MM-dd HH:mm:ss"
   )
   private LocalDateTime lastViewTime;
   private String lastViewIp;
   @JsonFormat(
      pattern = "yyyy-MM-dd HH:mm:ss"
   )
   private LocalDateTime createTime;

   @Generated
   public Long getId() {
      return this.id;
   }

   @Generated
   public String getToken() {
      return this.token;
   }

   @Generated
   public String getRemark() {
      return this.remark;
   }

   @Generated
   public Long getVersionId() {
      return this.versionId;
   }

   @Generated
   public LocalDateTime getExpireTime() {
      return this.expireTime;
   }

   @Generated
   public Integer getMaxViews() {
      return this.maxViews;
   }

   @Generated
   public Integer getViewCount() {
      return this.viewCount;
   }

   @Generated
   public Integer getEnabled() {
      return this.enabled;
   }

   @Generated
   public LocalDateTime getLastViewTime() {
      return this.lastViewTime;
   }

   @Generated
   public String getLastViewIp() {
      return this.lastViewIp;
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
   public void setToken(final String token) {
      this.token = token;
   }

   @Generated
   public void setRemark(final String remark) {
      this.remark = remark;
   }

   @Generated
   public void setVersionId(final Long versionId) {
      this.versionId = versionId;
   }

   @Generated
   public void setExpireTime(final LocalDateTime expireTime) {
      this.expireTime = expireTime;
   }

   @Generated
   public void setMaxViews(final Integer maxViews) {
      this.maxViews = maxViews;
   }

   @Generated
   public void setViewCount(final Integer viewCount) {
      this.viewCount = viewCount;
   }

   @Generated
   public void setEnabled(final Integer enabled) {
      this.enabled = enabled;
   }

   @Generated
   public void setLastViewTime(final LocalDateTime lastViewTime) {
      this.lastViewTime = lastViewTime;
   }

   @Generated
   public void setLastViewIp(final String lastViewIp) {
      this.lastViewIp = lastViewIp;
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
      } else if (!(o instanceof ShareLink other)) {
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
               Object this$maxViews = this.getMaxViews();
               Object other$maxViews = other.getMaxViews();
               if (this$maxViews == null ? other$maxViews == null : this$maxViews.equals(other$maxViews)) {
                  Object this$viewCount = this.getViewCount();
                  Object other$viewCount = other.getViewCount();
                  if (this$viewCount == null ? other$viewCount == null : this$viewCount.equals(other$viewCount)) {
                     Object this$enabled = this.getEnabled();
                     Object other$enabled = other.getEnabled();
                     if (this$enabled == null ? other$enabled == null : this$enabled.equals(other$enabled)) {
                        Object this$token = this.getToken();
                        Object other$token = other.getToken();
                        if (this$token == null ? other$token == null : this$token.equals(other$token)) {
                           Object this$remark = this.getRemark();
                           Object other$remark = other.getRemark();
                           if (this$remark == null ? other$remark == null : this$remark.equals(other$remark)) {
                              Object this$expireTime = this.getExpireTime();
                              Object other$expireTime = other.getExpireTime();
                              if (this$expireTime == null ? other$expireTime == null : this$expireTime.equals(other$expireTime)) {
                                 Object this$lastViewTime = this.getLastViewTime();
                                 Object other$lastViewTime = other.getLastViewTime();
                                 if (this$lastViewTime == null ? other$lastViewTime == null : this$lastViewTime.equals(other$lastViewTime)) {
                                    Object this$lastViewIp = this.getLastViewIp();
                                    Object other$lastViewIp = other.getLastViewIp();
                                    if (this$lastViewIp == null ? other$lastViewIp == null : this$lastViewIp.equals(other$lastViewIp)) {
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
      return other instanceof ShareLink;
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
      Object $maxViews = this.getMaxViews();
      result = result * 59 + ($maxViews == null ? 43 : $maxViews.hashCode());
      Object $viewCount = this.getViewCount();
      result = result * 59 + ($viewCount == null ? 43 : $viewCount.hashCode());
      Object $enabled = this.getEnabled();
      result = result * 59 + ($enabled == null ? 43 : $enabled.hashCode());
      Object $token = this.getToken();
      result = result * 59 + ($token == null ? 43 : $token.hashCode());
      Object $remark = this.getRemark();
      result = result * 59 + ($remark == null ? 43 : $remark.hashCode());
      Object $expireTime = this.getExpireTime();
      result = result * 59 + ($expireTime == null ? 43 : $expireTime.hashCode());
      Object $lastViewTime = this.getLastViewTime();
      result = result * 59 + ($lastViewTime == null ? 43 : $lastViewTime.hashCode());
      Object $lastViewIp = this.getLastViewIp();
      result = result * 59 + ($lastViewIp == null ? 43 : $lastViewIp.hashCode());
      Object $createTime = this.getCreateTime();
      return result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "ShareLink(id="
         + this.getId()
         + ", token="
         + this.getToken()
         + ", remark="
         + this.getRemark()
         + ", versionId="
         + this.getVersionId()
         + ", expireTime="
         + this.getExpireTime()
         + ", maxViews="
         + this.getMaxViews()
         + ", viewCount="
         + this.getViewCount()
         + ", enabled="
         + this.getEnabled()
         + ", lastViewTime="
         + this.getLastViewTime()
         + ", lastViewIp="
         + this.getLastViewIp()
         + ", createTime="
         + this.getCreateTime()
         + ")";
   }
}
