package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.entity.Profile;
import com.example.resume.service.ProfileService;
import com.example.resume.service.VersionService;
import lombok.Generated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api"})
public class ProfileController {
   private final ProfileService profileService;
   private final VersionService versionService;

   @GetMapping({"/profile"})
   public Result<Profile> getProfile(@RequestParam(required = false) Long versionId) {
      return Result.success(this.profileService.getByVersion(this.versionService.resolveVersionId(versionId)));
   }

   @PutMapping({"/admin/profile"})
   public Result<Profile> updateProfile(@RequestBody Profile profile) {
      if (profile.getVersionId() == null) {
         profile.setVersionId(this.versionService.resolveVersionId(null));
      }

      return Result.success(this.profileService.saveByVersion(profile));
   }

   @Generated
   public ProfileController(final ProfileService profileService, final VersionService versionService) {
      this.profileService = profileService;
      this.versionService = versionService;
   }
}
