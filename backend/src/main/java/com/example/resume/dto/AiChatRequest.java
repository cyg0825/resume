package com.example.resume.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Generated;

public class AiChatRequest {
   private String sessionId;
   @NotBlank(
      message = "问题不能为空"
   )
   private String question;
   private Long versionId;

   @Generated
   public String getSessionId() {
      return this.sessionId;
   }

   @Generated
   public String getQuestion() {
      return this.question;
   }

   @Generated
   public Long getVersionId() {
      return this.versionId;
   }

   @Generated
   public void setSessionId(final String sessionId) {
      this.sessionId = sessionId;
   }

   @Generated
   public void setQuestion(final String question) {
      this.question = question;
   }

   @Generated
   public void setVersionId(final Long versionId) {
      this.versionId = versionId;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof AiChatRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$versionId = this.getVersionId();
         Object other$versionId = other.getVersionId();
         if (this$versionId == null ? other$versionId == null : this$versionId.equals(other$versionId)) {
            Object this$sessionId = this.getSessionId();
            Object other$sessionId = other.getSessionId();
            if (this$sessionId == null ? other$sessionId == null : this$sessionId.equals(other$sessionId)) {
               Object this$question = this.getQuestion();
               Object other$question = other.getQuestion();
               return this$question == null ? other$question == null : this$question.equals(other$question);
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
      return other instanceof AiChatRequest;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $versionId = this.getVersionId();
      result = result * 59 + ($versionId == null ? 43 : $versionId.hashCode());
      Object $sessionId = this.getSessionId();
      result = result * 59 + ($sessionId == null ? 43 : $sessionId.hashCode());
      Object $question = this.getQuestion();
      return result * 59 + ($question == null ? 43 : $question.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "AiChatRequest(sessionId=" + this.getSessionId() + ", question=" + this.getQuestion() + ", versionId=" + this.getVersionId() + ")";
   }
}
