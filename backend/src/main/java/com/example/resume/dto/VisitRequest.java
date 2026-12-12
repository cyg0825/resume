package com.example.resume.dto;

import lombok.Generated;

public class VisitRequest {
   private String path;
   private String sessionId;

   @Generated
   public String getPath() {
      return this.path;
   }

   @Generated
   public String getSessionId() {
      return this.sessionId;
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
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof VisitRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$path = this.getPath();
         Object other$path = other.getPath();
         if (this$path == null ? other$path == null : this$path.equals(other$path)) {
            Object this$sessionId = this.getSessionId();
            Object other$sessionId = other.getSessionId();
            return this$sessionId == null ? other$sessionId == null : this$sessionId.equals(other$sessionId);
         } else {
            return false;
         }
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof VisitRequest;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $path = this.getPath();
      result = result * 59 + ($path == null ? 43 : $path.hashCode());
      Object $sessionId = this.getSessionId();
      return result * 59 + ($sessionId == null ? 43 : $sessionId.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "VisitRequest(path=" + this.getPath() + ", sessionId=" + this.getSessionId() + ")";
   }
}
