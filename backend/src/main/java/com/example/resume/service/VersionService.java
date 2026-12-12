package com.example.resume.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.resume.common.BusinessException;
import com.example.resume.dto.VersionCreateRequest;
import com.example.resume.entity.Education;
import com.example.resume.entity.Experience;
import com.example.resume.entity.Profile;
import com.example.resume.entity.ResumeVersion;
import com.example.resume.entity.Skill;
import com.example.resume.mapper.EducationMapper;
import com.example.resume.mapper.ExperienceMapper;
import com.example.resume.mapper.ProfileMapper;
import com.example.resume.mapper.ResumeVersionMapper;
import com.example.resume.mapper.SkillMapper;
import com.example.resume.security.SharePrincipal;
import java.util.Comparator;
import java.util.List;
import lombok.Generated;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VersionService {
   private final ResumeVersionMapper versionMapper;
   private final ProfileMapper profileMapper;
   private final EducationMapper educationMapper;
   private final ExperienceMapper experienceMapper;
   private final SkillMapper skillMapper;

   public Long resolveVersionId(Long versionId) {
      SharePrincipal visitor = this.currentVisitor();
      if (visitor != null) {
         Long bound = visitor.versionId();
         if (bound == null) {
            return this.defaultVersionId();
         } else if (this.versionMapper.selectById(bound) == null) {
            throw new BusinessException(404, "该链接暂不可用，请联系站长更新");
         } else {
            return bound;
         }
      } else if (versionId != null) {
         if (this.versionMapper.selectById(versionId) == null) {
            throw new BusinessException(404, "指定的简历版本不存在");
         } else {
            return versionId;
         }
      } else {
         return this.defaultVersionId();
      }
   }

   private SharePrincipal currentVisitor() {
      Authentication auth = SecurityContextHolder.getContext().getAuthentication();
      Object var3;
      return auth != null && (var3 = auth.getPrincipal()) instanceof SharePrincipal ? (SharePrincipal)var3 : null;
   }

   private Long defaultVersionId() {
      List<ResumeVersion> defaults = this.versionMapper.selectList(new LambdaQueryWrapper<ResumeVersion>().eq(ResumeVersion::getIsDefault, 1));
      if (defaults.size() == 1) {
         return defaults.get(0).getId();
      } else if (defaults.size() > 1) {
         return defaults.stream()
            .max(Comparator.comparingLong(this::contentScore).thenComparing(ResumeVersion::getId))
            .map(ResumeVersion::getId)
            .orElse(defaults.get(0).getId());
      } else {
         ResumeVersion first = (ResumeVersion)this.versionMapper.selectById(1L);
         if (first == null) {
            throw new BusinessException(404, "尚未初始化任何简历版本");
         } else {
            return first.getId();
         }
      }
   }

   private long contentScore(ResumeVersion version) {
      Long id = version.getId();
      return this.safeCount(this.educationMapper.selectCount(new LambdaQueryWrapper<Education>().eq(Education::getVersionId, id)))
         + this.safeCount(this.experienceMapper.selectCount(new LambdaQueryWrapper<Experience>().eq(Experience::getVersionId, id)))
         + this.safeCount(this.skillMapper.selectCount(new LambdaQueryWrapper<Skill>().eq(Skill::getVersionId, id)));
   }

   private long safeCount(Long count) {
      return count == null ? 0L : count;
   }

   public List<ResumeVersion> list() {
      return this.versionMapper.selectList(new LambdaQueryWrapper<ResumeVersion>().orderByDesc(ResumeVersion::getCreateTime));
   }

   @Transactional(
      rollbackFor = {Exception.class}
   )
   public ResumeVersion create(VersionCreateRequest request) {
      ResumeVersion version = new ResumeVersion();
      version.setVersionName(request.getVersionName());
      version.setDescription(request.getDescription());
      version.setIsDefault(null);
      this.versionMapper.insert(version);
      Long sourceId = request.getSourceVersionId();
      if (sourceId != null) {
         this.copyContents(sourceId, version.getId());
      } else {
         Profile profile = new Profile();
         profile.setVersionId(version.getId());
         this.profileMapper.insert(profile);
      }

      if (this.versionMapper.selectCount(null) == 1L) {
         this.setDefault(version.getId());
      }

      return version;
   }

   private void copyContents(Long sourceId, Long targetId) {
      Profile sourceProfile = (Profile)this.profileMapper.selectOne(new LambdaQueryWrapper<Profile>().eq(Profile::getVersionId, sourceId));
      if (sourceProfile != null) {
         sourceProfile.setId(null);
         sourceProfile.setVersionId(targetId);
         this.profileMapper.insert(sourceProfile);
      } else {
         Profile profile = new Profile();
         profile.setVersionId(targetId);
         this.profileMapper.insert(profile);
      }

      for (Education item : this.educationMapper.selectList(new LambdaQueryWrapper<Education>().eq(Education::getVersionId, sourceId))) {
         item.setId(null);
         item.setVersionId(targetId);
         this.educationMapper.insert(item);
      }

      for (Experience item : this.experienceMapper.selectList(new LambdaQueryWrapper<Experience>().eq(Experience::getVersionId, sourceId))) {
         item.setId(null);
         item.setVersionId(targetId);
         this.experienceMapper.insert(item);
      }

      for (Skill item : this.skillMapper.selectList(new LambdaQueryWrapper<Skill>().eq(Skill::getVersionId, sourceId))) {
         item.setId(null);
         item.setVersionId(targetId);
         this.skillMapper.insert(item);
      }
   }

   @Transactional(
      rollbackFor = {Exception.class}
   )
   public void setDefault(Long id) {
      ResumeVersion version = (ResumeVersion)this.versionMapper.selectById(id);
      if (version == null) {
         throw new BusinessException(404, "版本不存在");
      } else {
         this.versionMapper
            .update(null, new LambdaUpdateWrapper<ResumeVersion>()
               .eq(ResumeVersion::getIsDefault, 1)
               .set(ResumeVersion::getIsDefault, (Object) null));
         version.setIsDefault(1);
         this.versionMapper.updateById(version);
      }
   }

   @Transactional(
      rollbackFor = {Exception.class}
   )
   public void delete(Long id) {
      ResumeVersion version = (ResumeVersion)this.versionMapper.selectById(id);
      if (version == null) {
         throw new BusinessException(404, "版本不存在");
      } else if (Integer.valueOf(1).equals(version.getIsDefault())) {
         throw new BusinessException(400, "默认展示版本不可删除，请先切换默认版本");
      } else {
         this.educationMapper.delete(new LambdaQueryWrapper<Education>().eq(Education::getVersionId, id));
         this.experienceMapper.delete(new LambdaQueryWrapper<Experience>().eq(Experience::getVersionId, id));
         this.skillMapper.delete(new LambdaQueryWrapper<Skill>().eq(Skill::getVersionId, id));
         this.profileMapper.delete(new LambdaQueryWrapper<Profile>().eq(Profile::getVersionId, id));
         this.versionMapper.deleteById(id);
      }
   }

   public void update(ResumeVersion version) {
      if (version.getId() != null && this.versionMapper.selectById(version.getId()) != null) {
         ResumeVersion update = new ResumeVersion();
         update.setId(version.getId());
         update.setVersionName(version.getVersionName());
         update.setDescription(version.getDescription());
         this.versionMapper.updateById(update);
      } else {
         throw new BusinessException(404, "版本不存在");
      }
   }

   @Generated
   public VersionService(
      final ResumeVersionMapper versionMapper,
      final ProfileMapper profileMapper,
      final EducationMapper educationMapper,
      final ExperienceMapper experienceMapper,
      final SkillMapper skillMapper
   ) {
      this.versionMapper = versionMapper;
      this.profileMapper = profileMapper;
      this.educationMapper = educationMapper;
      this.experienceMapper = experienceMapper;
      this.skillMapper = skillMapper;
   }
}
