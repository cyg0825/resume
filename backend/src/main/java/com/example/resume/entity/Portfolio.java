package com.example.resume.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.resume.common.AssetUrl;
import lombok.Generated;

@TableName("portfolio")
public class Portfolio {
   @TableId(
      type = IdType.AUTO
   )
   private Long id;
   private String ownerName;
   private String title;
   @AssetUrl
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String cover;
   @TableField(
      updateStrategy = FieldStrategy.IGNORED
   )
   private String url;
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
   public String getCover() {
      return this.cover;
   }

   @Generated
   public String getUrl() {
      return this.url;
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
   public void setCover(final String cover) {
      this.cover = cover;
   }

   @Generated
   public void setUrl(final String url) {
      this.url = url;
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
      } else if (!(o instanceof Portfolio other)) {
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
                     Object this$cover = this.getCover();
                     Object other$cover = other.getCover();
                     if (this$cover == null ? other$cover == null : this$cover.equals(other$cover)) {
                        Object this$url = this.getUrl();
                        Object other$url = other.getUrl();
                        if (this$url == null ? other$url == null : this$url.equals(other$url)) {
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
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof Portfolio;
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
      Object $cover = this.getCover();
      result = result * 59 + ($cover == null ? 43 : $cover.hashCode());
      Object $url = this.getUrl();
      result = result * 59 + ($url == null ? 43 : $url.hashCode());
      Object $description = this.getDescription();
      return result * 59 + ($description == null ? 43 : $description.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "Portfolio(id="
         + this.getId()
         + ", ownerName="
         + this.getOwnerName()
         + ", title="
         + this.getTitle()
         + ", cover="
         + this.getCover()
         + ", url="
         + this.getUrl()
         + ", description="
         + this.getDescription()
         + ", sort="
         + this.getSort()
         + ")";
   }
}
