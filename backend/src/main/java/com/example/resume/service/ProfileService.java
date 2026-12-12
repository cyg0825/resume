package com.example.resume.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.resume.entity.Profile;
import com.example.resume.mapper.ProfileMapper;
import lombok.Generated;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {
   private final ProfileMapper profileMapper;

   public Profile getByVersion(Long versionId) {
      Profile profile = (Profile)this.profileMapper
         .selectOne((Wrapper)((LambdaQueryWrapper)new LambdaQueryWrapper<Profile>().eq(Profile::getVersionId, versionId)).last("LIMIT 1"));
      return profile != null ? profile : this.emptyProfile(versionId);
   }

   public Profile saveByVersion(Profile param) {
      param.setAvatar(AssetVersionService.stripVersion(param.getAvatar()));
      Profile existing = (Profile)this.profileMapper
         .selectOne((Wrapper)((LambdaQueryWrapper)new LambdaQueryWrapper<Profile>().eq(Profile::getVersionId, param.getVersionId())).last("LIMIT 1"));
      if (existing == null) {
         param.setId(null);
         this.profileMapper.insert(param);
         return param;
      } else {
         param.setId(existing.getId());
         this.profileMapper.updateById(param);
         return param;
      }
   }

   private Profile emptyProfile(Long versionId) {
      Profile profile = new Profile();
      profile.setVersionId(versionId);
      return profile;
   }

   @Generated
   public ProfileService(final ProfileMapper profileMapper) {
      this.profileMapper = profileMapper;
   }
}
