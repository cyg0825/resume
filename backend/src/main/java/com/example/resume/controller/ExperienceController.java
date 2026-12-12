package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.entity.Experience;
import com.example.resume.service.ExperienceService;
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
public class ExperienceController {
   private final ExperienceService experienceService;
   private final VersionService versionService;

   @GetMapping({"/experiences"})
   public Result<List<Experience>> list(@RequestParam(required = false) Long versionId, @RequestParam(required = false) Integer type) {
      return Result.success(this.experienceService.listByVersion(this.versionService.resolveVersionId(versionId), type));
   }

   @PostMapping({"/admin/experiences"})
   public Result<Void> create(@RequestBody Experience experience) {
      this.experienceService.create(experience);
      return Result.success();
   }

   @PutMapping({"/admin/experiences"})
   public Result<Void> update(@RequestBody Experience experience) {
      this.experienceService.update(experience);
      return Result.success();
   }

   @DeleteMapping({"/admin/experiences/{id}"})
   public Result<Void> delete(@PathVariable Long id) {
      this.experienceService.delete(id);
      return Result.success();
   }

   @Generated
   public ExperienceController(final ExperienceService experienceService, final VersionService versionService) {
      this.experienceService = experienceService;
      this.versionService = versionService;
   }
}
