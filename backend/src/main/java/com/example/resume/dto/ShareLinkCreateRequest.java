package com.example.resume.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Generated;

public class ShareLinkCreateRequest {
   @NotBlank(
      message = "请填写备注（发给谁）"
   )
   @Size(
      max = 100,
      message = "备注最多 100 字"
   )
   private String remark;
   private Long versionId;
   @JsonFormat(
      pattern = "yyyy-MM-dd HH:mm:ss"
   )
   private LocalDateTime expireTime;
   private Integer maxViews;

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
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ShareLinkCreateRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$versionId = this.getVersionId();
         Object other$versionId = other.getVersionId();
         if (this$versionId == null ? other$versionId == null : this$versionId.equals(other$versionId)) {
            Object this$maxViews = this.getMaxViews();
            Object other$maxViews = other.getMaxViews();
            if (this$maxViews == null ? other$maxViews == null : this$maxViews.equals(other$maxViews)) {
               Object this$remark = this.getRemark();
               Object other$remark = other.getRemark();
               if (this$remark == null ? other$remark == null : this$remark.equals(other$remark)) {
                  Object this$expireTime = this.getExpireTime();
                  Object other$expireTime = other.getExpireTime();
                  return this$expireTime == null ? other$expireTime == null : this$expireTime.equals(other$expireTime);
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
      return other instanceof ShareLinkCreateRequest;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $versionId = this.getVersionId();
      result = result * 59 + ($versionId == null ? 43 : $versionId.hashCode());
      Object $maxViews = this.getMaxViews();
      result = result * 59 + ($maxViews == null ? 43 : $maxViews.hashCode());
      Object $remark = this.getRemark();
      result = result * 59 + ($remark == null ? 43 : $remark.hashCode());
      Object $expireTime = this.getExpireTime();
      return result * 59 + ($expireTime == null ? 43 : $expireTime.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "ShareLinkCreateRequest(remark="
         + this.getRemark()
         + ", versionId="
         + this.getVersionId()
         + ", expireTime="
         + this.getExpireTime()
         + ", maxViews="
         + this.getMaxViews()
         + ")";
   }
}
