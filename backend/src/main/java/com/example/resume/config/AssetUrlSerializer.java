package com.example.resume.config;

import com.example.resume.service.AssetVersionService;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;

public class AssetUrlSerializer extends JsonSerializer<String> {
   public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
      if (value == null) {
         gen.writeNull();
      } else {
         AssetVersionService service = SpringContextHolder.getBean(AssetVersionService.class);
         gen.writeString(service != null ? service.decorate(value) : value);
      }
   }
}
