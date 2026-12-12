package com.example.resume.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.resume.common.BusinessException;
import com.example.resume.entity.Portfolio;
import com.example.resume.entity.Profile;
import com.example.resume.mapper.PortfolioMapper;
import com.example.resume.mapper.ProfileMapper;
import java.util.List;
import lombok.Generated;
import org.springframework.stereotype.Service;

@Service
public class PortfolioService {
   private final PortfolioMapper portfolioMapper;
   private final ProfileMapper profileMapper;
   private final OwnerService ownerService;

   public List<Portfolio> listByVersion(Long versionId) {
      String ownerName = this.resolveOwnerName(versionId);
      return ownerName != null && !ownerName.isBlank() ? this.listByOwner(ownerName) : List.of();
   }

   public List<Portfolio> listByOwner(String ownerName) {
      return ownerName != null && !ownerName.isBlank()
         ? this.portfolioMapper
            .selectList(new LambdaQueryWrapper<Portfolio>()
               .eq(Portfolio::getOwnerName, ownerName.trim())
               .orderByAsc(Portfolio::getSort)
               .orderByAsc(Portfolio::getId))
         : List.of();
   }

   public List<String> listOwners() {
      return this.ownerService.listOwners();
   }

   public void create(Portfolio portfolio) {
      String ownerName = this.normalizeOwner(portfolio.getOwnerName());
      if (ownerName == null) {
         throw new BusinessException(400, "请先选择或填写作品归属人姓名");
      } else {
         portfolio.setId(null);
         portfolio.setOwnerName(ownerName);
         portfolio.setCover(AssetVersionService.stripVersion(portfolio.getCover()));
         this.portfolioMapper.insert(portfolio);
      }
   }

   public void update(Portfolio portfolio) {
      portfolio.setOwnerName(null);
      portfolio.setCover(AssetVersionService.stripVersion(portfolio.getCover()));
      this.portfolioMapper.updateById(portfolio);
   }

   public void delete(Long id) {
      this.portfolioMapper.deleteById(id);
   }

   private String normalizeOwner(String ownerName) {
      if (ownerName == null) {
         return null;
      } else {
         String trimmed = ownerName.trim();
         return trimmed.isEmpty() ? null : trimmed;
      }
   }

   private String resolveOwnerName(Long versionId) {
      if (versionId == null) {
         return null;
      } else {
         Profile profile = (Profile)this.profileMapper
            .selectOne(new LambdaQueryWrapper<Profile>().eq(Profile::getVersionId, versionId).last("LIMIT 1"));
         return profile == null ? null : profile.getName();
      }
   }

   @Generated
   public PortfolioService(final PortfolioMapper portfolioMapper, final ProfileMapper profileMapper, final OwnerService ownerService) {
      this.portfolioMapper = portfolioMapper;
      this.profileMapper = profileMapper;
      this.ownerService = ownerService;
   }
}
