package com.example.resume.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import lombok.Generated;

@TableName("experience")
public class Experience {
   @TableId(
      type = IdType.AUTO
   )
   private Long id;
   private Long versionId;
   private Integer type;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String company;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String position;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private LocalDate startDate;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private LocalDate endDate;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String description;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String techStack;
   private Integer sort;

   @Generated
   public Long getId() {
      return this.id;
   }

   @Generated
   public Long getVersionId() {
      return this.versionId;
   }

   @Generated
   public Integer getType() {
      return this.type;
   }

   @Generated
   public String getCompany() {
      return this.company;
   }

   @Generated
   public String getPosition() {
      return this.position;
   }

   @Generated
   public LocalDate getStartDate() {
      return this.startDate;
   }

   @Generated
   public LocalDate getEndDate() {
      return this.endDate;
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   @Generated
   public String getTechStack() {
      return this.techStack;
   }

   @Generated
   public Integer getSort() {
      return this.sort;
   }

   @Generated
   public void setId(final Long id) {
      this.id = id;
   }

   @Generated
   public void setVersionId(final Long versionId) {
      this.versionId = versionId;
   }

   @Generated
   public void setType(final Integer type) {
      this.type = type;
   }

   @Generated
   public void setCompany(final String company) {
      this.company = company;
   }

   @Generated
   public void setPosition(final String position) {
      this.position = position;
   }

   @Generated
   public void setStartDate(final LocalDate startDate) {
      this.startDate = startDate;
   }

   @Generated
   public void setEndDate(final LocalDate endDate) {
      this.endDate = endDate;
   }

   @Generated
   public void setDescription(final String description) {
      this.description = description;
   }

   @Generated
   public void setTechStack(final String techStack) {
      this.techStack = techStack;
   }

   @Generated
   public void setSort(final Integer sort) {
      this.sort = sort;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof Experience other)) {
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
               Object this$type = this.getType();
               Object other$type = other.getType();
               if (this$type == null ? other$type == null : this$type.equals(other$type)) {
                  Object this$sort = this.getSort();
                  Object other$sort = other.getSort();
                  if (this$sort == null ? other$sort == null : this$sort.equals(other$sort)) {
                     Object this$company = this.getCompany();
                     Object other$company = other.getCompany();
                     if (this$company == null ? other$company == null : this$company.equals(other$company)) {
                        Object this$position = this.getPosition();
                        Object other$position = other.getPosition();
                        if (this$position == null ? other$position == null : this$position.equals(other$position)) {
                           Object this$startDate = this.getStartDate();
                           Object other$startDate = other.getStartDate();
                           if (this$startDate == null ? other$startDate == null : this$startDate.equals(other$startDate)) {
                              Object this$endDate = this.getEndDate();
                              Object other$endDate = other.getEndDate();
                              if (this$endDate == null ? other$endDate == null : this$endDate.equals(other$endDate)) {
                                 Object this$description = this.getDescription();
                                 Object other$description = other.getDescription();
                                 if (this$description == null ? other$description == null : this$description.equals(other$description)) {
                                    Object this$techStack = this.getTechStack();
                                    Object other$techStack = other.getTechStack();
                                    return this$techStack == null ? other$techStack == null : this$techStack.equals(other$techStack);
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
      return other instanceof Experience;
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
      Object $type = this.getType();
      result = result * 59 + ($type == null ? 43 : $type.hashCode());
      Object $sort = this.getSort();
      result = result * 59 + ($sort == null ? 43 : $sort.hashCode());
      Object $company = this.getCompany();
      result = result * 59 + ($company == null ? 43 : $company.hashCode());
      Object $position = this.getPosition();
      result = result * 59 + ($position == null ? 43 : $position.hashCode());
      Object $startDate = this.getStartDate();
      result = result * 59 + ($startDate == null ? 43 : $startDate.hashCode());
      Object $endDate = this.getEndDate();
      result = result * 59 + ($endDate == null ? 43 : $endDate.hashCode());
      Object $description = this.getDescription();
      result = result * 59 + ($description == null ? 43 : $description.hashCode());
      Object $techStack = this.getTechStack();
      return result * 59 + ($techStack == null ? 43 : $techStack.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "Experience(id="
         + this.getId()
         + ", versionId="
         + this.getVersionId()
         + ", type="
         + this.getType()
         + ", company="
         + this.getCompany()
         + ", position="
         + this.getPosition()
         + ", startDate="
         + this.getStartDate()
         + ", endDate="
         + this.getEndDate()
         + ", description="
         + this.getDescription()
         + ", techStack="
         + this.getTechStack()
         + ", sort="
         + this.getSort()
         + ")";
   }
}
