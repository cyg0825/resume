package com.example.resume.service;

import com.example.resume.common.BusinessException;
import com.example.resume.dto.AiSettings;
import com.example.resume.entity.Education;
import com.example.resume.entity.Experience;
import com.example.resume.entity.Honor;
import com.example.resume.entity.Profile;
import com.example.resume.entity.ResumeVersion;
import com.example.resume.entity.Skill;
import com.example.resume.mapper.EducationMapper;
import com.example.resume.mapper.ExperienceMapper;
import com.example.resume.mapper.HonorMapper;
import com.example.resume.mapper.ProfileMapper;
import com.example.resume.mapper.ResumeVersionMapper;
import com.example.resume.mapper.SkillMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Generated;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResumeImportService {
   @Generated
   private static final Logger log = LoggerFactory.getLogger(ResumeImportService.class);
   private static final Pattern YEAR_MONTH = Pattern.compile("(\\d{4})\\D{0,2}(\\d{1,2})?");
   private final ResumeVersionMapper versionMapper;
   private final ProfileMapper profileMapper;
   private final EducationMapper educationMapper;
   private final ExperienceMapper experienceMapper;
   private final SkillMapper skillMapper;
   private final HonorMapper honorMapper;
   private final ObjectMapper objectMapper = new ObjectMapper();
   private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
   @Value("${app.ai.api-url}")
   private String apiUrl;
   @Value("${app.ai.api-key}")
   private String apiKey;
   @Value("${app.ai.import-model:}")
   private String model;

   public ResumeImportService(
      ResumeVersionMapper versionMapper,
      ProfileMapper profileMapper,
      EducationMapper educationMapper,
      ExperienceMapper experienceMapper,
      SkillMapper skillMapper,
      HonorMapper honorMapper
   ) {
      this.versionMapper = versionMapper;
      this.profileMapper = profileMapper;
      this.educationMapper = educationMapper;
      this.experienceMapper = experienceMapper;
      this.skillMapper = skillMapper;
      this.honorMapper = honorMapper;
   }

   /** 应用后台保存的 AI 配置（热生效） */
   public void applySettings(AiSettings settings) {
      if (settings == null) {
         return;
      }
      if (settings.getApiUrl() != null && !settings.getApiUrl().isBlank()) {
         this.apiUrl = settings.getApiUrl().trim();
      }
      if (settings.getApiKey() != null) {
         this.apiKey = settings.getApiKey().trim();
      }
      if (settings.getImportModel() != null && !settings.getImportModel().isBlank()) {
         this.model = settings.getImportModel().trim();
      }
   }

   /** 当前生效的 PDF 导入模型 */
   public String currentImportModel() {
      return this.model;
   }

   @Transactional
   public ResumeImportService.ImportResult importPdf(byte[] pdfBytes, String originalFilename) {
      if (pdfBytes != null && pdfBytes.length != 0) {
         String rawText = this.extractText(pdfBytes);
         if (rawText.isBlank()) {
            throw new BusinessException(400, "PDF 中未抽取到文本，可能是纯图片/扫描版简历，请先 OCR 或改用文字版 PDF");
         } else {
            log.info("PDF 导入：{} 抽取到 {} 字符", originalFilename, rawText.length());
            JsonNode root = this.parseStructuredJson(this.callLlm(rawText));
            LocalDateTime now = LocalDateTime.now();
            String stamp = now.format(DateTimeFormatter.ofPattern("MM-dd HH:mm"));
            ResumeVersion version = new ResumeVersion();
            version.setVersionName("PDF导入-" + stamp);
            version.setDescription("由 PDF 文件「" + originalFilename + "」导入，请校对内容");
            version.setIsDefault(null);
            this.versionMapper.insert(version);
            Long vid = version.getId();
            Map<String, Integer> counts = new LinkedHashMap<>();
            JsonNode profileNode = root.path("profile");
            Profile profile = new Profile();
            profile.setVersionId(vid);
            profile.setName(this.text(profileNode, "name"));
            profile.setJobTitle(this.text(profileNode, "jobTitle"));
            profile.setSlogan(this.text(profileNode, "slogan"));
            profile.setEmail(this.emptyToNull(this.text(profileNode, "email")));
            profile.setPhone(this.emptyToNull(this.text(profileNode, "phone")));
            profile.setGithub(this.emptyToNull(this.text(profileNode, "github")));
            profile.setGitee(this.emptyToNull(this.text(profileNode, "gitee")));
            profile.setCsdn(this.emptyToNull(this.text(profileNode, "csdn")));
            profile.setAddress(this.emptyToNull(this.text(profileNode, "address")));
            profile.setAbout(this.emptyToNull(this.text(profileNode, "about")));
            this.profileMapper.insert(profile);
            int eduSort = 0;

            for (JsonNode n : root.path("education")) {
               Education e = new Education();
               e.setVersionId(vid);
               e.setSchool(this.text(n, "school"));
               e.setMajor(this.text(n, "major"));
               e.setDegree(this.emptyToNull(this.text(n, "degree")));
               e.setStartDate(this.parseDate(this.text(n, "startDate")));
               e.setEndDate(this.parseDate(this.text(n, "endDate")));
               e.setDescription(this.emptyToNull(this.text(n, "description")));
               e.setSort(++eduSort);
               if (this.notBlank(e.getSchool()) || this.notBlank(e.getMajor())) {
                  this.educationMapper.insert(e);
               }
            }

            counts.put("education", eduSort);
            int workSort = 0;

            for (JsonNode nx : root.path("workExperiences")) {
               Experience e = new Experience();
               e.setVersionId(vid);
               e.setType(1);
               e.setCompany(this.text(nx, "company"));
               e.setPosition(this.emptyToNull(this.text(nx, "position")));
               e.setStartDate(this.parseDate(this.text(nx, "startDate")));
               e.setEndDate(this.parseDate(this.text(nx, "endDate")));
               e.setDescription(this.emptyToNull(this.joinBullets(nx)));
               e.setSort(++workSort);
               if (this.notBlank(e.getCompany()) || this.notBlank(e.getPosition())) {
                  this.experienceMapper.insert(e);
               }
            }

            counts.put("workExperience", workSort);
            int projSort = 0;

            for (JsonNode nxx : root.path("projects")) {
               Experience e = new Experience();
               e.setVersionId(vid);
               e.setType(2);
               e.setCompany(this.text(nxx, "name"));
               e.setPosition(this.emptyToNull(this.text(nxx, "role")));
               e.setStartDate(this.parseDate(this.text(nxx, "startDate")));
               e.setEndDate(this.parseDate(this.text(nxx, "endDate")));
               String desc = this.text(nxx, "description");
               String highlights = this.joinArray(nxx.path("highlights"));
               e.setDescription(this.emptyToNull(highlights.isBlank() ? desc : desc + "\n" + highlights));
               e.setTechStack(this.emptyToNull(this.joinArray(nxx.path("techStack"))));
               e.setSort(++projSort);
               if (this.notBlank(e.getCompany()) || this.notBlank(e.getDescription())) {
                  this.experienceMapper.insert(e);
               }
            }

            counts.put("projectExperience", projSort);
            int skillSort = 0;

            for (JsonNode nxxx : root.path("skills")) {
               Skill s = new Skill();
               s.setVersionId(vid);
               s.setCategory(this.emptyToNull(this.text(nxxx, "category")));
               s.setName(this.text(nxxx, "name"));
               int level = nxxx.path("level").asInt(75);
               s.setLevel(Math.max(0, Math.min(100, level)));
               s.setSort(++skillSort);
               if (this.notBlank(s.getName())) {
                  this.skillMapper.insert(s);
               }
            }

            counts.put("skill", skillSort);
            int honorSort = 0;
            String ownerName = profile.getName();
            if (this.notBlank(ownerName)) {
               for (JsonNode nxxxx : root.path("honors")) {
                  Honor h = new Honor();
                  h.setOwnerName(ownerName.trim());
                  h.setTitle(this.text(nxxxx, "title"));
                  h.setIssuer(this.emptyToNull(this.text(nxxxx, "issuer")));
                  h.setLevel(this.emptyToNull(this.text(nxxxx, "level")));
                  h.setHonorDate(this.parseDate(this.text(nxxxx, "honorDate")));
                  h.setDescription(this.emptyToNull(this.text(nxxxx, "description")));
                  h.setSort(++honorSort);
                  if (this.notBlank(h.getTitle())) {
                     this.honorMapper.insert(h);
                  }
               }
            }

            counts.put("honor", honorSort);
            log.info("PDF 导入完成，新版本 id={}，内容统计={}", vid, counts);
            return new ResumeImportService.ImportResult(vid, version.getVersionName(), counts);
         }
      } else {
         throw new BusinessException(400, "上传的 PDF 文件为空");
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private String extractText(byte[] bytes) {
      try {
         try (PDDocument doc = Loader.loadPDF(bytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(doc).trim();
         }
      }
      catch (Exception e) {
         log.warn("PDF 文本抽取失败", e);
         throw new BusinessException(400, "PDF 解析失败：" + e.getMessage());
      }
   }

   private String callLlm(String resumeText) {
      if (this.apiKey != null && !this.apiKey.isBlank()) {
         String systemPrompt = "你是简历结构化引擎。把用户提供的简历纯文本抽取为严格符合下面 JSON Schema 的对象，\n只输出 JSON，不要输出任何解释或 markdown 代码块。\n规则：\n1) 中文内容保持原文，不要翻译、不要补充简历中没有的信息；\n2) 所有日期统一为 \"YYYY-MM\" 格式（如 2024-09），结束时间为“至今/现在/present”时填 \"至今\"，无法判断则留空；\n3) workExperiences 只收录工作/实习经历，description 把职责与业绩整理为多条要点，每条一行；\n4) projects 收录软件/课程/竞赛项目，techStack 为技术名词数组，highlights 为亮点数组；\n5) skills 按类别分组（如 测试工具/编程语言/数据库/前端/后端），level 按简历描述推断 60-95；\n6) honors.level 取 国家级/省级/校级/其他 之一；\n7) 简历中没有的字段一律留空字符串，对应数组没有内容则给空数组；\n8) 链接字段只填完整 URL，不要填平台名称。\nSchema：\n{\n  \"profile\": {\"name\":\"\",\"jobTitle\":\"\",\"slogan\":\"\",\"email\":\"\",\"phone\":\"\",\"github\":\"\",\"gitee\":\"\",\"csdn\":\"\",\"address\":\"\",\"about\":\"\"},\n  \"education\": [{\"school\":\"\",\"major\":\"\",\"degree\":\"\",\"startDate\":\"\",\"endDate\":\"\",\"description\":\"\"}],\n  \"workExperiences\": [{\"company\":\"\",\"position\":\"\",\"startDate\":\"\",\"endDate\":\"\",\"description\":\"每行一条要点\"}],\n  \"projects\": [{\"name\":\"\",\"role\":\"\",\"startDate\":\"\",\"endDate\":\"\",\"description\":\"\",\"techStack\":[\"\"],\"highlights\":[\"\"]}],\n  \"skills\": [{\"category\":\"\",\"name\":\"\",\"level\":80}],\n  \"honors\": [{\"title\":\"\",\"issuer\":\"\",\"level\":\"\",\"honorDate\":\"\",\"description\":\"\"}]\n}";

         try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", this.model);
            body.put("temperature", 0.1);
            body.put("max_tokens", 8192);
            body.put("messages", List.of(Map.of("role", "system", "content", systemPrompt), Map.of("role", "user", "content", resumeText)));
            HttpRequest request = HttpRequest.newBuilder()
               .uri(URI.create(this.apiUrl))
               .timeout(Duration.ofSeconds(120L))
               .header("Content-Type", "application/json")
               .header("Authorization", "Bearer " + this.apiKey)
               .POST(BodyPublishers.ofString(this.objectMapper.writeValueAsString(body), StandardCharsets.UTF_8))
               .build();
            HttpResponse<String> response = this.httpClient.send(request, BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
               JsonNode resp = this.objectMapper.readTree(response.body());
               String content = resp.path("choices").path(0).path("message").path("content").asText("");
               if (content.isBlank()) {
                  throw new BusinessException(500, "大模型未返回结构化结果，请稍后重试");
               } else {
                  return content;
               }
            } else {
               throw new BusinessException(500, "大模型服务返回 " + response.statusCode() + "，请稍后重试");
            }
         } catch (BusinessException var8) {
            throw var8;
         } catch (Exception var9) {
            log.warn("PDF 结构化调用失败", var9);
            throw new BusinessException(500, "PDF 解析服务调用失败：" + var9.getMessage());
         }
      } else {
         throw new BusinessException(500, "尚未配置大模型 API Key，无法解析 PDF（请在后端配置 app.ai.api-key）");
      }
   }

   private JsonNode parseStructuredJson(String text) {
      String t = text.trim();
      if (t.startsWith("```")) {
         int first = t.indexOf(10);
         int last = t.lastIndexOf("```");
         if (first > 0 && last > first) {
            t = t.substring(first + 1, last).trim();
         }
      }

      int brace = t.indexOf(123);
      int close = t.lastIndexOf(125);
      if (brace >= 0 && close > brace) {
         t = t.substring(brace, close + 1);
      }

      try {
         JsonNode node = this.objectMapper.readTree(t);
         if (!node.path("profile").isObject()) {
            throw new BusinessException(500, "结构化结果缺少 profile 字段，请更换 PDF 后重试");
         } else {
            return node;
         }
      } catch (BusinessException var6) {
         throw var6;
      } catch (Exception var7) {
         log.warn("结构化 JSON 解析失败: {}\n原文片段: {}", var7.getMessage(), text.substring(0, Math.min(300, text.length())));
         throw new BusinessException(500, "大模型返回内容无法解析为简历数据，请重试或更换 PDF");
      }
   }

   private String text(JsonNode node, String field) {
      JsonNode v = node.path(field);
      return !v.isMissingNode() && !v.isNull() ? v.asText("").trim() : "";
   }

   private String emptyToNull(String s) {
      return s != null && !s.isBlank() ? s.trim() : null;
   }

   private boolean notBlank(String s) {
      return s != null && !s.isBlank();
   }

   private String joinArray(JsonNode array) {
      if (array != null && array.isArray() && !array.isEmpty()) {
         StringBuilder sb = new StringBuilder();

         for (JsonNode item : array) {
            String s = item.asText("").trim();
            if (!s.isEmpty()) {
               if (sb.length() > 0) {
                  sb.append('\n');
               }

               sb.append(s);
            }
         }

         return sb.toString();
      } else {
         return "";
      }
   }

   private String joinBullets(JsonNode node) {
      JsonNode desc = node.path("description");
      if (desc.isArray()) {
         StringBuilder sb = new StringBuilder();

         for (JsonNode item : desc) {
            String s = item.asText("").trim();
            if (!s.isEmpty()) {
               if (sb.length() > 0) {
                  sb.append('\n');
               }

               sb.append(s);
            }
         }

         return sb.toString();
      } else {
         return desc.asText("").trim();
      }
   }

   private LocalDate parseDate(String value) {
      if (value == null) {
         return null;
      } else {
         String v = value.trim().toLowerCase();
         if (!v.isEmpty()
            && !v.contains("至今")
            && !v.contains("现在")
            && !v.contains("目前")
            && !v.contains("present")
            && !v.contains("current")
            && !v.contains("now")) {
            Matcher m = YEAR_MONTH.matcher(v);
            if (m.find()) {
               int year = Integer.parseInt(m.group(1));
               int month = m.group(2) != null ? Integer.parseInt(m.group(2)) : 1;
               month = Math.max(1, Math.min(12, month));
               return LocalDate.of(year, month, 1);
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   public static record ImportResult(Long versionId, String versionName, Map<String, Integer> counts) {
   }
}
