package com.example.resume.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.resume.common.AssetUrl;
import java.time.LocalDate;
import lombok.Generated;

@TableName("honor")
public class Honor {
   @TableId(
      type = IdType.AUTO
   )
   private Long id;
   private String ownerName;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String title;
   @AssetUrl
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String image;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String issuer;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String level;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private LocalDate honorDate;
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
   public String getOwnerName() {
      return this.ownerName;
   }

   @Generated
   public String getTitle() {
      return this.title;
   }

   @Generated
   public String getImage() {
      return this.image;
   }

   @Generated
   public String getIssuer() {
      return this.issuer;
   }

   @Generated
   public String getLevel() {
      return this.level;
   }

   @Generated
   public LocalDate getHonorDate() {
      return this.honorDate;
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
   public void setOwnerName(final String ownerName) {
      this.ownerName = ownerName;
   }

   @Generated
   public void setTitle(final String title) {
      this.title = title;
   }

   @Generated
   public void setImage(final String image) {
      this.image = image;
   }

   @Generated
   public void setIssuer(final String issuer) {
      this.issuer = issuer;
   }

   @Generated
   public void setLevel(final String level) {
      this.level = level;
   }

   @Generated
   public void setHonorDate(final LocalDate honorDate) {
      this.honorDate = honorDate;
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
      } else if (!(o instanceof Honor other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$id = this.getId();
         Object other$id = other.getId();
         if (this$id == null ? other$id == null : this$id.equals(other$id)) {
            Object this$sort = this.getSort();
            Object other$sort = other.getSort();
            if (this$sort == null ? other$sort == null : this$sort.equals(other$sort)) {
               Object this$ownerName = this.getOwnerName();
               Object other$ownerName = other.getOwnerName();
               if (this$ownerName == null ? other$ownerName == null : this$ownerName.equals(other$ownerName)) {
                  Object this$title = this.getTitle();
                  Object other$title = other.getTitle();
                  if (this$title == null ? other$title == null : this$title.equals(other$title)) {
                     Object this$image = this.getImage();
                     Object other$image = other.getImage();
                     if (this$image == null ? other$image == null : this$image.equals(other$image)) {
                        Object this$issuer = this.getIssuer();
                        Object other$issuer = other.getIssuer();
                        if (this$issuer == null ? other$issuer == null : this$issuer.equals(other$issuer)) {
                           Object this$level = this.getLevel();
                           Object other$level = other.getLevel();
                           if (this$level == null ? other$level == null : this$level.equals(other$level)) {
                              Object this$honorDate = this.getHonorDate();
                              Object other$honorDate = other.getHonorDate();
                              if (this$honorDate == null ? other$honorDate == null : this$honorDate.equals(other$honorDate)) {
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
      return other instanceof Honor;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $id = this.getId();
      result = result * 59 + ($id == null ? 43 : $id.hashCode());
      Object $sort = this.getSort();
      result = result * 59 + ($sort == null ? 43 : $sort.hashCode());
      Object $ownerName = this.getOwnerName();
      result = result * 59 + ($ownerName == null ? 43 : $ownerName.hashCode());
      Object $title = this.getTitle();
      result = result * 59 + ($title == null ? 43 : $title.hashCode());
      Object $image = this.getImage();
      result = result * 59 + ($image == null ? 43 : $image.hashCode());
      Object $issuer = this.getIssuer();
      result = result * 59 + ($issuer == null ? 43 : $issuer.hashCode());
      Object $level = this.getLevel();
      result = result * 59 + ($level == null ? 43 : $level.hashCode());
      Object $honorDate = this.getHonorDate();
      result = result * 59 + ($honorDate == null ? 43 : $honorDate.hashCode());
      Object $description = this.getDescription();
      return result * 59 + ($description == null ? 43 : $description.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "Honor(id="
         + this.getId()
         + ", ownerName="
         + this.getOwnerName()
         + ", title="
         + this.getTitle()
         + ", image="
         + this.getImage()
         + ", issuer="
         + this.getIssuer()
         + ", level="
         + this.getLevel()
         + ", honorDate="
         + this.getHonorDate()
         + ", description="
         + this.getDescription()
         + ", sort="
         + this.getSort()
         + ")";
   }
}
