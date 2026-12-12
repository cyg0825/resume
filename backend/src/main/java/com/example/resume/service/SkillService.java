package com.example.resume.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.resume.entity.Skill;
import com.example.resume.mapper.SkillMapper;
import java.util.List;
import lombok.Generated;
import org.springframework.stereotype.Service;

@Service
public class SkillService {
   private final SkillMapper skillMapper;

   public List<Skill> listByVersion(Long versionId) {
      return this.skillMapper
         .selectList(
            new LambdaQueryWrapper<Skill>()
               .eq(Skill::getVersionId, versionId)
               .orderByAsc(Skill::getSort)
               .orderByAsc(Skill::getId)
         );
   }

   public void create(Skill skill) {
      skill.setId(null);
      this.skillMapper.insert(skill);
   }

   public void update(Skill skill) {
      this.skillMapper.updateById(skill);
   }

   public void delete(Long id) {
      this.skillMapper.deleteById(id);
   }

   @Generated
   public SkillService(final SkillMapper skillMapper) {
      this.skillMapper = skillMapper;
   }
}
