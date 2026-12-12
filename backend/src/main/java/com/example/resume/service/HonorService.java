package com.example.resume.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.resume.common.BusinessException;
import com.example.resume.entity.Honor;
import com.example.resume.entity.Profile;
import com.example.resume.mapper.HonorMapper;
import com.example.resume.mapper.ProfileMapper;
import java.util.List;
import lombok.Generated;
import org.springframework.stereotype.Service;

@Service
public class HonorService {
   private final HonorMapper honorMapper;
   private final ProfileMapper profileMapper;

   public List<Honor> listByVersion(Long versionId) {
      String ownerName = this.resolveOwnerName(versionId);
      return ownerName != null && !ownerName.isBlank() ? this.listByOwner(ownerName) : List.of();
   }

   public List<Honor> listByOwner(String ownerName) {
      return ownerName != null && !ownerName.isBlank()
         ? this.honorMapper
            .selectList(
               new LambdaQueryWrapper<Honor>()
                  .eq(Honor::getOwnerName, ownerName.trim())
                  .orderByAsc(Honor::getSort)
                  .orderByAsc(Honor::getId)
            )
         : List.of();
   }

   public Honor create(Honor honor) {
      String ownerName = this.normalizeOwner(honor.getOwnerName());
      if (ownerName == null) {
         throw new BusinessException(400, "请先选择或填写荣誉归属人姓名");
      } else {
         honor.setId(null);
         honor.setOwnerName(ownerName);
         honor.setImage(AssetVersionService.stripVersion(honor.getImage()));
         this.honorMapper.insert(honor);
         return honor;
      }
   }

   public void update(Honor honor) {
      honor.setOwnerName(null);
      honor.setImage(AssetVersionService.stripVersion(honor.getImage()));
      this.honorMapper.updateById(honor);
   }

   public void delete(Long id) {
      this.honorMapper.deleteById(id);
   }

   private String normalizeOwner(String ownerName) {
      if (ownerName == null) {
         return null;
      } else {
         String trimmed = ownerName.trim();
         return trimmed.isEmpty() ? null : trimmed;
      }
   }

   private String resolveOwnerName(Long versionId) {
      if (versionId == null) {
         return null;
      } else {
         Profile profile = (Profile)this.profileMapper
            .selectOne((Wrapper)((LambdaQueryWrapper)new LambdaQueryWrapper<Profile>().eq(Profile::getVersionId, versionId)).last("LIMIT 1"));
         return profile == null ? null : profile.getName();
      }
   }

   @Generated
   public HonorService(final HonorMapper honorMapper, final ProfileMapper profileMapper) {
      this.honorMapper = honorMapper;
      this.profileMapper = profileMapper;
   }
}
