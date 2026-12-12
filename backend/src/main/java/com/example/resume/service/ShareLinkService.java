package com.example.resume.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.resume.common.BusinessException;
import com.example.resume.dto.ShareLinkCreateRequest;
import com.example.resume.entity.ShareLink;
import com.example.resume.mapper.ResumeVersionMapper;
import com.example.resume.mapper.ShareLinkMapper;
import com.example.resume.security.JwtUtil;
import com.example.resume.vo.ShareAccessVO;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import lombok.Generated;
import org.springframework.stereotype.Service;

@Service
public class ShareLinkService {
   private final ShareLinkMapper shareLinkMapper;
   private final ResumeVersionMapper resumeVersionMapper;
   private final JwtUtil jwtUtil;
   private final SecureRandom secureRandom = new SecureRandom();
   public static final int CODE_LINK_INVALID = 4030;
   public static final int CODE_LINK_EXPIRED = 4031;
   public static final int CODE_LINK_VIEWS_FULL = 4032;
   public static final int CODE_LINK_RACE_LOST = 4033;

   public ShareAccessVO accessByToken(String token, String ip) {
      if (token != null && !token.isBlank()) {
         ShareLink link = (ShareLink)this.shareLinkMapper.selectOne((Wrapper)new LambdaQueryWrapper<ShareLink>().eq(ShareLink::getToken, token.trim()));
         if (link == null || !Integer.valueOf(1).equals(link.getEnabled())) {
            throw new BusinessException(4030, "链接无效或已被吊销");
         } else if (link.getExpireTime() != null && link.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(4031, "链接已过期");
         } else if (link.getMaxViews() != null && link.getViewCount() != null && link.getViewCount() >= link.getMaxViews()) {
            throw new BusinessException(4032, "链接访问次数已达上限");
         } else {
            int rows = this.shareLinkMapper.incrViewIfValid(link.getId(), ip);
            if (rows == 0) {
               throw new BusinessException(4033, "链接已失效（过期、次数用尽或被吊销）");
            } else {
               String visitorToken = this.jwtUtil.generateShareToken(link.getId(), link.getVersionId());
               return ShareAccessVO.builder()
                  .visitorToken(visitorToken)
                  .linkId(link.getId())
                  .versionId(link.getVersionId())
                  .remark(link.getRemark())
                  .expireTime(link.getExpireTime())
                  .maxViews(link.getMaxViews())
                  .viewCount((link.getViewCount() == null ? 0 : link.getViewCount()) + 1)
                  .build();
            }
         }
      } else {
         throw new BusinessException(400, "链接无效");
      }
   }

   public ShareLink create(ShareLinkCreateRequest req) {
      if (req.getMaxViews() != null && req.getMaxViews() <= 0) {
         throw new BusinessException(400, "最大访问次数必须大于 0");
      } else if (req.getExpireTime() != null && req.getExpireTime().isBefore(LocalDateTime.now())) {
         throw new BusinessException(400, "过期时间不能早于当前时间");
      } else if (req.getVersionId() != null && this.resumeVersionMapper.selectById(req.getVersionId()) == null) {
         throw new BusinessException(400, "绑定的简历版本不存在");
      } else {
         ShareLink link = new ShareLink();
         link.setToken(this.generateToken());
         link.setRemark(req.getRemark().trim());
         link.setVersionId(req.getVersionId());
         link.setExpireTime(req.getExpireTime());
         link.setMaxViews(req.getMaxViews());
         link.setViewCount(0);
         link.setEnabled(1);
         this.shareLinkMapper.insert(link);
         return link;
      }
   }

   public List<ShareLink> list() {
      return this.shareLinkMapper.selectList((Wrapper)new LambdaQueryWrapper<ShareLink>().orderByDesc(ShareLink::getId));
   }

   public void disable(Long id) {
      ShareLink link = (ShareLink)this.shareLinkMapper.selectById(id);
      if (link == null) {
         throw new BusinessException(404, "链接不存在");
      } else {
         ShareLink update = new ShareLink();
         update.setId(id);
         update.setEnabled(0);
         this.shareLinkMapper.updateById(update);
      }
   }

   public ShareLink updateToken(Long id, String token) {
      ShareLink link = (ShareLink)this.shareLinkMapper.selectById(id);
      if (link == null) {
         throw new BusinessException(404, "链接不存在");
      } else {
         String normalized = token.trim().toLowerCase();
         if (normalized.equals(link.getToken())) {
            return link;
         } else {
            Long occupied = this.shareLinkMapper
               .selectCount(new LambdaQueryWrapper<ShareLink>()
                  .eq(ShareLink::getToken, normalized)
                  .ne(ShareLink::getId, id));
            if (occupied != null && occupied > 0L) {
               throw new BusinessException(409, "该 Token 已被其他链接占用");
            } else {
               ShareLink update = new ShareLink();
               update.setId(id);
               update.setToken(normalized);
               this.shareLinkMapper.updateById(update);
               return (ShareLink)this.shareLinkMapper.selectById(id);
            }
         }
      }
   }

   private String generateToken() {
      byte[] bytes = new byte[32];
      this.secureRandom.nextBytes(bytes);
      return HexFormat.of().formatHex(bytes);
   }

   @Generated
   public ShareLinkService(final ShareLinkMapper shareLinkMapper, final ResumeVersionMapper resumeVersionMapper, final JwtUtil jwtUtil) {
      this.shareLinkMapper = shareLinkMapper;
      this.resumeVersionMapper = resumeVersionMapper;
      this.jwtUtil = jwtUtil;
   }
}
