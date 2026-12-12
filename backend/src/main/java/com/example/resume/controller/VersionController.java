package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.dto.VersionCreateRequest;
import com.example.resume.entity.ResumeVersion;
import com.example.resume.service.VersionService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.Generated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/admin/versions"})
public class VersionController {
   private final VersionService versionService;

   @GetMapping
   public Result<List<ResumeVersion>> list() {
      return Result.success(this.versionService.list());
   }

   @PostMapping
   public Result<ResumeVersion> create(@Valid @RequestBody VersionCreateRequest request) {
      return Result.success(this.versionService.create(request));
   }

   @PutMapping
   public Result<Void> update(@RequestBody ResumeVersion version) {
      this.versionService.update(version);
      return Result.success();
   }

   @PutMapping({"/{id}/default"})
   public Result<Void> setDefault(@PathVariable Long id) {
      this.versionService.setDefault(id);
      return Result.success();
   }

   @DeleteMapping({"/{id}"})
   public Result<Void> delete(@PathVariable Long id) {
      this.versionService.delete(id);
      return Result.success();
   }

   @Generated
   public VersionController(final VersionService versionService) {
      this.versionService = versionService;
   }
}
