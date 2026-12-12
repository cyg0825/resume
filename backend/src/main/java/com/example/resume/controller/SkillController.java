package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.entity.Skill;
import com.example.resume.service.SkillService;
import com.example.resume.service.VersionService;
import java.util.List;
import lombok.Generated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api"})
public class SkillController {
   private final SkillService skillService;
   private final VersionService versionService;

   @GetMapping({"/skills"})
   public Result<List<Skill>> list(@RequestParam(required = false) Long versionId) {
      return Result.success(this.skillService.listByVersion(this.versionService.resolveVersionId(versionId)));
   }

   @PostMapping({"/admin/skills"})
   public Result<Void> create(@RequestBody Skill skill) {
      this.skillService.create(skill);
      return Result.success();
   }

   @PutMapping({"/admin/skills"})
   public Result<Void> update(@RequestBody Skill skill) {
      this.skillService.update(skill);
      return Result.success();
   }

   @DeleteMapping({"/admin/skills/{id}"})
   public Result<Void> delete(@PathVariable Long id) {
      this.skillService.delete(id);
      return Result.success();
   }

   @Generated
   public SkillController(final SkillService skillService, final VersionService versionService) {
      this.skillService = skillService;
      this.versionService = versionService;
   }
}
