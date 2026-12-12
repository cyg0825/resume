package com.example.resume.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.example.resume.entity.Honor;
import com.example.resume.entity.Portfolio;
import com.example.resume.entity.Profile;
import com.example.resume.mapper.HonorMapper;
import com.example.resume.mapper.PortfolioMapper;
import com.example.resume.mapper.ProfileMapper;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import lombok.Generated;
import org.springframework.stereotype.Service;

@Service
public class OwnerService {
   private final ProfileMapper profileMapper;
   private final PortfolioMapper portfolioMapper;
   private final HonorMapper honorMapper;

   public List<String> listOwners() {
      Map<String, Long> latestActivity = new LinkedHashMap<>();
      this.portfolioMapper
         .selectMaps(new QueryWrapper<Portfolio>()
            .select("owner_name AS ownerName, MAX(id) AS latestId")
            .groupBy("owner_name"))
         .forEach(row -> this.mergeActivity(latestActivity, row.get("ownerName"), row.get("latestId")));
      this.honorMapper
         .selectMaps(new QueryWrapper<Honor>()
            .select("owner_name AS ownerName, MAX(id) AS latestId")
            .groupBy("owner_name"))
         .forEach(row -> this.mergeActivity(latestActivity, row.get("ownerName"), row.get("latestId")));
      Set<String> owners = new LinkedHashSet<>();
      latestActivity.entrySet().stream().sorted((a, b) -> Long.compare(b.getValue(), a.getValue())).forEach(e -> owners.add(e.getKey()));
      this.profileMapper
         .selectList(new LambdaQueryWrapper<Profile>().select(Profile::getName))
         .stream()
         .map(p -> p.getName() == null ? null : p.getName().trim())
         .filter(n -> n != null && !n.isBlank() && !owners.contains(n))
         .distinct()
         .sorted()
         .forEach(owners::add);
      return List.copyOf(owners);
   }

   private void mergeActivity(Map<String, Long> map, Object nameObj, Object latestIdObj) {
      if (nameObj != null && !nameObj.toString().isBlank()) {
         String name = nameObj.toString().trim();
         long latestId = latestIdObj instanceof Number n ? n.longValue() : 0L;
         map.merge(name, latestId, Math::max);
      }
   }

   @Generated
   public OwnerService(final ProfileMapper profileMapper, final PortfolioMapper portfolioMapper, final HonorMapper honorMapper) {
      this.profileMapper = profileMapper;
      this.portfolioMapper = portfolioMapper;
      this.honorMapper = honorMapper;
   }
}
