package com.example.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Generated;

@TableName("visit_log")
public class VisitLog {
   @TableId(
      type = IdType.AUTO
   )
   private Long id;
   private String ip;
   private String userAgent;
   private String referer;
   private String path;
   private String sessionId;
   private LocalDateTime visitTime;

   @Generated
   public Long getId() {
      return this.id;
   }

   @Generated
   public String getIp() {
      return this.ip;
   }

   @Generated
   public String getUserAgent() {
      return this.userAgent;
   }

   @Generated
   public String getReferer() {
      return this.referer;
   }

   @Generated
   public String getPath() {
      return this.path;
   }

   @Generated
   public String getSessionId() {
      return this.sessionId;
   }

   @Generated
   public LocalDateTime getVisitTime() {
      return this.visitTime;
   }

   @Generated
   public void setId(final Long id) {
      this.id = id;
   }

   @Generated
   public void setIp(final String ip) {
      this.ip = ip;
   }

   @Generated
   public void setUserAgent(final String userAgent) {
      this.userAgent = userAgent;
   }

   @Generated
   public void setReferer(final String referer) {
      this.referer = referer;
   }

   @Generated
   public void setPath(final String path) {
      this.path = path;
   }

   @Generated
   public void setSessionId(final String sessionId) {
      this.sessionId = sessionId;
   }

   @Generated
   public void setVisitTime(final LocalDateTime visitTime) {
      this.visitTime = visitTime;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof VisitLog other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$id = this.getId();
         Object other$id = other.getId();
         if (this$id == null ? other$id == null : this$id.equals(other$id)) {
            Object this$ip = this.getIp();
            Object other$ip = other.getIp();
            if (this$ip == null ? other$ip == null : this$ip.equals(other$ip)) {
               Object this$userAgent = this.getUserAgent();
               Object other$userAgent = other.getUserAgent();
               if (this$userAgent == null ? other$userAgent == null : this$userAgent.equals(other$userAgent)) {
                  Object this$referer = this.getReferer();
                  Object other$referer = other.getReferer();
                  if (this$referer == null ? other$referer == null : this$referer.equals(other$referer)) {
                     Object this$path = this.getPath();
                     Object other$path = other.getPath();
                     if (this$path == null ? other$path == null : this$path.equals(other$path)) {
                        Object this$sessionId = this.getSessionId();
                        Object other$sessionId = other.getSessionId();
                        if (this$sessionId == null ? other$sessionId == null : this$sessionId.equals(other$sessionId)) {
                           Object this$visitTime = this.getVisitTime();
                           Object other$visitTime = other.getVisitTime();
                           return this$visitTime == null ? other$visitTime == null : this$visitTime.equals(other$visitTime);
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
      return other instanceof VisitLog;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $id = this.getId();
      result = result * 59 + ($id == null ? 43 : $id.hashCode());
      Object $ip = this.getIp();
      result = result * 59 + ($ip == null ? 43 : $ip.hashCode());
      Object $userAgent = this.getUserAgent();
      result = result * 59 + ($userAgent == null ? 43 : $userAgent.hashCode());
      Object $referer = this.getReferer();
      result = result * 59 + ($referer == null ? 43 : $referer.hashCode());
      Object $path = this.getPath();
      result = result * 59 + ($path == null ? 43 : $path.hashCode());
      Object $sessionId = this.getSessionId();
      result = result * 59 + ($sessionId == null ? 43 : $sessionId.hashCode());
      Object $visitTime = this.getVisitTime();
      return result * 59 + ($visitTime == null ? 43 : $visitTime.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "VisitLog(id="
         + this.getId()
         + ", ip="
         + this.getIp()
         + ", userAgent="
         + this.getUserAgent()
         + ", referer="
         + this.getReferer()
         + ", path="
         + this.getPath()
         + ", sessionId="
         + this.getSessionId()
         + ", visitTime="
         + this.getVisitTime()
         + ")";
   }
}
