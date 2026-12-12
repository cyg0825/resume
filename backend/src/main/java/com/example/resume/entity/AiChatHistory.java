package com.example.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Generated;

@TableName("ai_chat_history")
public class AiChatHistory {
   @TableId(
      type = IdType.AUTO
   )
   private Long id;
   private String sessionId;
   private String question;
   private String answer;
   private String source;
   private LocalDateTime createTime;

   @Generated
   public Long getId() {
      return this.id;
   }

   @Generated
   public String getSessionId() {
      return this.sessionId;
   }

   @Generated
   public String getQuestion() {
      return this.question;
   }

   @Generated
   public String getAnswer() {
      return this.answer;
   }

   @Generated
   public String getSource() {
      return this.source;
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
   public void setSessionId(final String sessionId) {
      this.sessionId = sessionId;
   }

   @Generated
   public void setQuestion(final String question) {
      this.question = question;
   }

   @Generated
   public void setAnswer(final String answer) {
      this.answer = answer;
   }

   @Generated
   public void setSource(final String source) {
      this.source = source;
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
      } else if (!(o instanceof AiChatHistory other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$id = this.getId();
         Object other$id = other.getId();
         if (this$id == null ? other$id == null : this$id.equals(other$id)) {
            Object this$sessionId = this.getSessionId();
            Object other$sessionId = other.getSessionId();
            if (this$sessionId == null ? other$sessionId == null : this$sessionId.equals(other$sessionId)) {
               Object this$question = this.getQuestion();
               Object other$question = other.getQuestion();
               if (this$question == null ? other$question == null : this$question.equals(other$question)) {
                  Object this$answer = this.getAnswer();
                  Object other$answer = other.getAnswer();
                  if (this$answer == null ? other$answer == null : this$answer.equals(other$answer)) {
                     Object this$source = this.getSource();
                     Object other$source = other.getSource();
                     if (this$source == null ? other$source == null : this$source.equals(other$source)) {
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
      return other instanceof AiChatHistory;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $id = this.getId();
      result = result * 59 + ($id == null ? 43 : $id.hashCode());
      Object $sessionId = this.getSessionId();
      result = result * 59 + ($sessionId == null ? 43 : $sessionId.hashCode());
      Object $question = this.getQuestion();
      result = result * 59 + ($question == null ? 43 : $question.hashCode());
      Object $answer = this.getAnswer();
      result = result * 59 + ($answer == null ? 43 : $answer.hashCode());
      Object $source = this.getSource();
      result = result * 59 + ($source == null ? 43 : $source.hashCode());
      Object $createTime = this.getCreateTime();
      return result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "AiChatHistory(id="
         + this.getId()
         + ", sessionId="
         + this.getSessionId()
         + ", question="
         + this.getQuestion()
         + ", answer="
         + this.getAnswer()
         + ", source="
         + this.getSource()
         + ", createTime="
         + this.getCreateTime()
         + ")";
   }
}
