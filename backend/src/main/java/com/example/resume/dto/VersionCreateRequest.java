package com.example.resume.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Generated;

public class VersionCreateRequest {
   @NotBlank(
      message = "版本名称不能为空"
   )
   private String versionName;
   private String description;
   private Long sourceVersionId;

   @Generated
   public String getVersionName() {
      return this.versionName;
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   @Generated
   public Long getSourceVersionId() {
      return this.sourceVersionId;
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
   public void setSourceVersionId(final Long sourceVersionId) {
      this.sourceVersionId = sourceVersionId;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof VersionCreateRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$sourceVersionId = this.getSourceVersionId();
         Object other$sourceVersionId = other.getSourceVersionId();
         if (this$sourceVersionId == null ? other$sourceVersionId == null : this$sourceVersionId.equals(other$sourceVersionId)) {
            Object this$versionName = this.getVersionName();
            Object other$versionName = other.getVersionName();
            if (this$versionName == null ? other$versionName == null : this$versionName.equals(other$versionName)) {
               Object this$description = this.getDescription();
               Object other$description = other.getDescription();
               return this$description == null ? other$description == null : this$description.equals(other$description);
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
      return other instanceof VersionCreateRequest;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $sourceVersionId = this.getSourceVersionId();
      result = result * 59 + ($sourceVersionId == null ? 43 : $sourceVersionId.hashCode());
      Object $versionName = this.getVersionName();
      result = result * 59 + ($versionName == null ? 43 : $versionName.hashCode());
      Object $description = this.getDescription();
      return result * 59 + ($description == null ? 43 : $description.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "VersionCreateRequest(versionName="
         + this.getVersionName()
         + ", description="
         + this.getDescription()
         + ", sourceVersionId="
         + this.getSourceVersionId()
         + ")";
   }
}
