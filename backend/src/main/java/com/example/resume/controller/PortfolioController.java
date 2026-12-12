package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.entity.Portfolio;
import com.example.resume.service.PortfolioService;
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
public class PortfolioController {
   private final PortfolioService portfolioService;
   private final VersionService versionService;

   @GetMapping({"/portfolios"})
   public Result<List<Portfolio>> list(@RequestParam(required = false) Long versionId) {
      return Result.success(this.portfolioService.listByVersion(this.versionService.resolveVersionId(versionId)));
   }

   @GetMapping({"/admin/portfolios/owners"})
   public Result<List<String>> owners() {
      return Result.success(this.portfolioService.listOwners());
   }

   @GetMapping({"/admin/portfolios"})
   public Result<List<Portfolio>> adminList(@RequestParam String ownerName) {
      return Result.success(this.portfolioService.listByOwner(ownerName));
   }

   @PostMapping({"/admin/portfolios"})
   public Result<Void> create(@RequestBody Portfolio portfolio) {
      this.portfolioService.create(portfolio);
      return Result.success();
   }

   @PutMapping({"/admin/portfolios"})
   public Result<Void> update(@RequestBody Portfolio portfolio) {
      this.portfolioService.update(portfolio);
      return Result.success();
   }

   @DeleteMapping({"/admin/portfolios/{id}"})
   public Result<Void> delete(@PathVariable Long id) {
      this.portfolioService.delete(id);
      return Result.success();
   }

   @Generated
   public PortfolioController(final PortfolioService portfolioService, final VersionService versionService) {
      this.portfolioService = portfolioService;
      this.versionService = versionService;
   }
}
