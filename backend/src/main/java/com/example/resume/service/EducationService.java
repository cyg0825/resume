package com.example.resume.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.resume.entity.Education;
import com.example.resume.mapper.EducationMapper;
import java.util.List;
import lombok.Generated;
import org.springframework.stereotype.Service;

@Service
public class EducationService {
   private final EducationMapper educationMapper;

   public List<Education> listByVersion(Long versionId) {
      return this.educationMapper
         .selectList(
            new LambdaQueryWrapper<Education>()
               .eq(Education::getVersionId, versionId)
               .orderByAsc(Education::getSort)
               .orderByDesc(Education::getStartDate)
         );
   }

   public void create(Education education) {
      education.setId(null);
      this.educationMapper.insert(education);
   }

   public void update(Education education) {
      this.educationMapper.updateById(education);
   }

   public void delete(Long id) {
      this.educationMapper.deleteById(id);
   }

   @Generated
   public EducationService(final EducationMapper educationMapper) {
      this.educationMapper = educationMapper;
   }
}
