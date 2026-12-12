package com.example.resume.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.resume.entity.Experience;
import com.example.resume.mapper.ExperienceMapper;
import java.util.List;
import lombok.Generated;
import org.springframework.stereotype.Service;

@Service
public class ExperienceService {
   private final ExperienceMapper experienceMapper;

   public List<Experience> listByVersion(Long versionId, Integer type) {
      LambdaQueryWrapper<Experience> wrapper = new LambdaQueryWrapper<Experience>()
            .eq(Experience::getVersionId, versionId)
            .orderByAsc(Experience::getSort)
            .orderByDesc(Experience::getStartDate);
      if (type != null) {
         wrapper.eq(Experience::getType, type);
      }

      return this.experienceMapper.selectList(wrapper);
   }

   public void create(Experience experience) {
      experience.setId(null);
      this.experienceMapper.insert(experience);
   }

   public void update(Experience experience) {
      this.experienceMapper.updateById(experience);
   }

   public void delete(Long id) {
      this.experienceMapper.deleteById(id);
   }

   @Generated
   public ExperienceService(final ExperienceMapper experienceMapper) {
      this.experienceMapper = experienceMapper;
   }
}
