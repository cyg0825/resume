package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.entity.Honor;
import com.example.resume.service.HonorService;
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
public class HonorController {
   private final HonorService honorService;
   private final VersionService versionService;

   @GetMapping({"/honors"})
   public Result<List<Honor>> list(@RequestParam(required = false) Long versionId) {
      return Result.success(this.honorService.listByVersion(this.versionService.resolveVersionId(versionId)));
   }

   @GetMapping({"/admin/honors"})
   public Result<List<Honor>> adminList(@RequestParam String ownerName) {
      return Result.success(this.honorService.listByOwner(ownerName));
   }

   @PostMapping({"/admin/honors"})
   public Result<Honor> create(@RequestBody Honor honor) {
      return Result.success(this.honorService.create(honor));
   }

   @PutMapping({"/admin/honors"})
   public Result<Void> update(@RequestBody Honor honor) {
      this.honorService.update(honor);
      return Result.success();
   }

   @DeleteMapping({"/admin/honors/{id}"})
   public Result<Void> delete(@PathVariable Long id) {
      this.honorService.delete(id);
      return Result.success();
   }

   @Generated
   public HonorController(final HonorService honorService, final VersionService versionService) {
      this.honorService = honorService;
      this.versionService = versionService;
   }
}
