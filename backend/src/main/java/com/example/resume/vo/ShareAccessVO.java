package com.example.resume.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import lombok.Generated;

public class ShareAccessVO {
   private String visitorToken;
   private Long linkId;
   private Long versionId;
   private String remark;
   @JsonFormat(
      pattern = "yyyy-MM-dd HH:mm:ss"
   )
   private LocalDateTime expireTime;
   private Integer maxViews;
   private Integer viewCount;

   @Generated
   ShareAccessVO(
      final String visitorToken,
      final Long linkId,
      final Long versionId,
      final String remark,
      final LocalDateTime expireTime,
      final Integer maxViews,
      final Integer viewCount
   ) {
      this.visitorToken = visitorToken;
      this.linkId = linkId;
      this.versionId = versionId;
      this.remark = remark;
      this.expireTime = expireTime;
      this.maxViews = maxViews;
      this.viewCount = viewCount;
   }

   @Generated
   public static ShareAccessVO.ShareAccessVOBuilder builder() {
      return new ShareAccessVO.ShareAccessVOBuilder();
   }

   @Generated
   public String getVisitorToken() {
      return this.visitorToken;
   }

   @Generated
   public Long getLinkId() {
      return this.linkId;
   }

   @Generated
   public Long getVersionId() {
      return this.versionId;
   }

   @Generated
   public String getRemark() {
      return this.remark;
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
   public void setVisitorToken(final String visitorToken) {
      this.visitorToken = visitorToken;
   }

   @Generated
   public void setLinkId(final Long linkId) {
      this.linkId = linkId;
   }

   @Generated
   public void setVersionId(final Long versionId) {
      this.versionId = versionId;
   }

   @Generated
   public void setRemark(final String remark) {
      this.remark = remark;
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
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ShareAccessVO other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$linkId = this.getLinkId();
         Object other$linkId = other.getLinkId();
         if (this$linkId == null ? other$linkId == null : this$linkId.equals(other$linkId)) {
            Object this$versionId = this.getVersionId();
            Object other$versionId = other.getVersionId();
            if (this$versionId == null ? other$versionId == null : this$versionId.equals(other$versionId)) {
               Object this$maxViews = this.getMaxViews();
               Object other$maxViews = other.getMaxViews();
               if (this$maxViews == null ? other$maxViews == null : this$maxViews.equals(other$maxViews)) {
                  Object this$viewCount = this.getViewCount();
                  Object other$viewCount = other.getViewCount();
                  if (this$viewCount == null ? other$viewCount == null : this$viewCount.equals(other$viewCount)) {
                     Object this$visitorToken = this.getVisitorToken();
                     Object other$visitorToken = other.getVisitorToken();
                     if (this$visitorToken == null ? other$visitorToken == null : this$visitorToken.equals(other$visitorToken)) {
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
      return other instanceof ShareAccessVO;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $linkId = this.getLinkId();
      result = result * 59 + ($linkId == null ? 43 : $linkId.hashCode());
      Object $versionId = this.getVersionId();
      result = result * 59 + ($versionId == null ? 43 : $versionId.hashCode());
      Object $maxViews = this.getMaxViews();
      result = result * 59 + ($maxViews == null ? 43 : $maxViews.hashCode());
      Object $viewCount = this.getViewCount();
      result = result * 59 + ($viewCount == null ? 43 : $viewCount.hashCode());
      Object $visitorToken = this.getVisitorToken();
      result = result * 59 + ($visitorToken == null ? 43 : $visitorToken.hashCode());
      Object $remark = this.getRemark();
      result = result * 59 + ($remark == null ? 43 : $remark.hashCode());
      Object $expireTime = this.getExpireTime();
      return result * 59 + ($expireTime == null ? 43 : $expireTime.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "ShareAccessVO(visitorToken="
         + this.getVisitorToken()
         + ", linkId="
         + this.getLinkId()
         + ", versionId="
         + this.getVersionId()
         + ", remark="
         + this.getRemark()
         + ", expireTime="
         + this.getExpireTime()
         + ", maxViews="
         + this.getMaxViews()
         + ", viewCount="
         + this.getViewCount()
         + ")";
   }

   @Generated
   public static class ShareAccessVOBuilder {
      @Generated
      private String visitorToken;
      @Generated
      private Long linkId;
      @Generated
      private Long versionId;
      @Generated
      private String remark;
      @Generated
      private LocalDateTime expireTime;
      @Generated
      private Integer maxViews;
      @Generated
      private Integer viewCount;

      @Generated
      ShareAccessVOBuilder() {
      }

      @Generated
      public ShareAccessVO.ShareAccessVOBuilder visitorToken(final String visitorToken) {
         this.visitorToken = visitorToken;
         return this;
      }

      @Generated
      public ShareAccessVO.ShareAccessVOBuilder linkId(final Long linkId) {
         this.linkId = linkId;
         return this;
      }

      @Generated
      public ShareAccessVO.ShareAccessVOBuilder versionId(final Long versionId) {
         this.versionId = versionId;
         return this;
      }

      @Generated
      public ShareAccessVO.ShareAccessVOBuilder remark(final String remark) {
         this.remark = remark;
         return this;
      }

      @JsonFormat(
         pattern = "yyyy-MM-dd HH:mm:ss"
      )
      @Generated
      public ShareAccessVO.ShareAccessVOBuilder expireTime(final LocalDateTime expireTime) {
         this.expireTime = expireTime;
         return this;
      }

      @Generated
      public ShareAccessVO.ShareAccessVOBuilder maxViews(final Integer maxViews) {
         this.maxViews = maxViews;
         return this;
      }

      @Generated
      public ShareAccessVO.ShareAccessVOBuilder viewCount(final Integer viewCount) {
         this.viewCount = viewCount;
         return this;
      }

      @Generated
      public ShareAccessVO build() {
         return new ShareAccessVO(this.visitorToken, this.linkId, this.versionId, this.remark, this.expireTime, this.maxViews, this.viewCount);
      }

      @Generated
      @Override
      public String toString() {
         return "ShareAccessVO.ShareAccessVOBuilder(visitorToken="
            + this.visitorToken
            + ", linkId="
            + this.linkId
            + ", versionId="
            + this.versionId
            + ", remark="
            + this.remark
            + ", expireTime="
            + this.expireTime
            + ", maxViews="
            + this.maxViews
            + ", viewCount="
            + this.viewCount
            + ")";
      }
   }
}
