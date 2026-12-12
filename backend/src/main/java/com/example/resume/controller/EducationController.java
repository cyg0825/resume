package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.entity.Education;
import com.example.resume.service.EducationService;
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
public class EducationController {
   private final EducationService educationService;
   private final VersionService versionService;

   @GetMapping({"/educations"})
   public Result<List<Education>> list(@RequestParam(required = false) Long versionId) {
      return Result.success(this.educationService.listByVersion(this.versionService.resolveVersionId(versionId)));
   }

   @PostMapping({"/admin/educations"})
   public Result<Void> create(@RequestBody Education education) {
      this.educationService.create(education);
      return Result.success();
   }

   @PutMapping({"/admin/educations"})
   public Result<Void> update(@RequestBody Education education) {
      this.educationService.update(education);
      return Result.success();
   }

   @DeleteMapping({"/admin/educations/{id}"})
   public Result<Void> delete(@PathVariable Long id) {
      this.educationService.delete(id);
      return Result.success();
   }

   @Generated
   public EducationController(final EducationService educationService, final VersionService versionService) {
      this.educationService = educationService;
      this.versionService = versionService;
   }
}
