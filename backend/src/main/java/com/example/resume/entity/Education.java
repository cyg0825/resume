package com.example.resume.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import lombok.Generated;

@TableName("education")
public class Education {
   @TableId(
      type = IdType.AUTO
   )
   private Long id;
   private Long versionId;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String school;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String major;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String degree;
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
   public String getSchool() {
      return this.school;
   }

   @Generated
   public String getMajor() {
      return this.major;
   }

   @Generated
   public String getDegree() {
      return this.degree;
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
   public void setSchool(final String school) {
      this.school = school;
   }

   @Generated
   public void setMajor(final String major) {
      this.major = major;
   }

   @Generated
   public void setDegree(final String degree) {
      this.degree = degree;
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
   public void setSort(final Integer sort) {
      this.sort = sort;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof Education other)) {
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
               Object this$sort = this.getSort();
               Object other$sort = other.getSort();
               if (this$sort == null ? other$sort == null : this$sort.equals(other$sort)) {
                  Object this$school = this.getSchool();
                  Object other$school = other.getSchool();
                  if (this$school == null ? other$school == null : this$school.equals(other$school)) {
                     Object this$major = this.getMajor();
                     Object other$major = other.getMajor();
                     if (this$major == null ? other$major == null : this$major.equals(other$major)) {
                        Object this$degree = this.getDegree();
                        Object other$degree = other.getDegree();
                        if (this$degree == null ? other$degree == null : this$degree.equals(other$degree)) {
                           Object this$startDate = this.getStartDate();
                           Object other$startDate = other.getStartDate();
                           if (this$startDate == null ? other$startDate == null : this$startDate.equals(other$startDate)) {
                              Object this$endDate = this.getEndDate();
                              Object other$endDate = other.getEndDate();
                              if (this$endDate == null ? other$endDate == null : this$endDate.equals(other$endDate)) {
                                 Object this$description = this.getDescription();
                                 Object other$description = other.getDescription();
                                 return this$description == null ? other$description == null : this$description.equals(other$description);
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
      return other instanceof Education;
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
      Object $sort = this.getSort();
      result = result * 59 + ($sort == null ? 43 : $sort.hashCode());
      Object $school = this.getSchool();
      result = result * 59 + ($school == null ? 43 : $school.hashCode());
      Object $major = this.getMajor();
      result = result * 59 + ($major == null ? 43 : $major.hashCode());
      Object $degree = this.getDegree();
      result = result * 59 + ($degree == null ? 43 : $degree.hashCode());
      Object $startDate = this.getStartDate();
      result = result * 59 + ($startDate == null ? 43 : $startDate.hashCode());
      Object $endDate = this.getEndDate();
      result = result * 59 + ($endDate == null ? 43 : $endDate.hashCode());
      Object $description = this.getDescription();
      return result * 59 + ($description == null ? 43 : $description.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "Education(id="
         + this.getId()
         + ", versionId="
         + this.getVersionId()
         + ", school="
         + this.getSchool()
         + ", major="
         + this.getMajor()
         + ", degree="
         + this.getDegree()
         + ", startDate="
         + this.getStartDate()
         + ", endDate="
         + this.getEndDate()
         + ", description="
         + this.getDescription()
         + ", sort="
         + this.getSort()
         + ")";
   }
}
