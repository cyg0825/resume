package com.example.resume.service;

import com.example.resume.entity.SiteConfig;
import com.example.resume.mapper.SiteConfigMapper;
import lombok.Generated;
import org.springframework.stereotype.Service;

@Service
public class SiteConfigService {
   private static final Long CONFIG_ID = 1L;
   private final SiteConfigMapper siteConfigMapper;

   public SiteConfig getConfig() {
      SiteConfig config = (SiteConfig)this.siteConfigMapper.selectById(CONFIG_ID);
      if (config == null) {
         config = defaultConfig();
      }

      return config;
   }

   public void update(SiteConfig param) {
      SiteConfig exists = (SiteConfig)this.siteConfigMapper.selectById(CONFIG_ID);
      param.setId(CONFIG_ID);
      if (exists == null) {
         this.siteConfigMapper.insert(param);
      } else {
         this.siteConfigMapper.updateById(param);
      }
   }

   public static SiteConfig defaultConfig() {
      SiteConfig config = new SiteConfig();
      config.setId(CONFIG_ID);
      config.setSiteTitle("个人简历");
      config.setDefaultTheme("default");
      config.setAiEnabled(1);
      return config;
   }

   @Generated
   public SiteConfigService(final SiteConfigMapper siteConfigMapper) {
      this.siteConfigMapper = siteConfigMapper;
   }
}
