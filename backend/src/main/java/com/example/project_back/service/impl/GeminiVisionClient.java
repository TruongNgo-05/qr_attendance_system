package com.example.project_back.service.impl;
import com.example.project_back.exception.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
@Component @RequiredArgsConstructor
public class GeminiVisionClient {
 private final ObjectMapper json;
 @Value("${gemini.api-key:}") private String key;
 @Value("${gemini.model:gemini-3.8-flash}") private String model;
 public boolean configured(){return key!=null&&!key.isBlank();}
 public String model(){return model;}
 public String generate(String mime,String base64,String prompt) {
  if(!configured())throw new AppException(ErrorCode.BAD_REQUEST,"Chưa cấu hình GEMINI_API_KEY ở backend. Thêm khóa Gemini rồi khởi động lại.");
  if(!model.matches("[A-Za-z0-9._-]+"))throw new AppException(ErrorCode.BAD_REQUEST,"Tên Gemini model không hợp lệ.");
  try{
   var properties=new LinkedHashMap<String,Object>();
   properties.put("dayOffset",Map.of("type","integer","minimum",0,"maximum",6));
   properties.put("userId",Map.of("type",List.of("integer","null")));
   properties.put("shiftTemplateId",Map.of("type",List.of("integer","null")));
   properties.put("sourceText",Map.of("type","string"));
   var row=Map.of("type","object","properties",properties,"required",List.of("dayOffset","userId","shiftTemplateId","sourceText"));
   var schema=Map.of("type","object","properties",Map.of("rows",Map.of("type","array","items",row),"warnings",Map.of("type","array","items",Map.of("type","string"))),"required",List.of("rows","warnings"));
   var body=Map.of("contents",List.of(Map.of("role","user","parts",List.of(Map.of("text",prompt),Map.of("inlineData",Map.of("mimeType",mime,"data",base64))))),
      "generationConfig",Map.of("responseMimeType","application/json","responseJsonSchema",schema,"maxOutputTokens",12000));
   var request=HttpRequest.newBuilder(URI.create("https://generativelanguage.googleapis.com/v1beta/models/"+model+":generateContent"))
     .timeout(Duration.ofSeconds(55)).header("x-goog-api-key",key).header("Content-Type","application/json")
     .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))).build();
   var response=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build().send(request,HttpResponse.BodyHandlers.ofString());
   int code=response.statusCode();
   if(code==401||code==403)throw new AppException(ErrorCode.BAD_REQUEST,"Gemini từ chối khóa API hoặc quyền model. Kiểm tra GEMINI_API_KEY.");
   if(code==429)throw new AppException(ErrorCode.BAD_REQUEST,"Gemini hết hạn mức hoặc đang giới hạn lượt gọi. Kiểm tra quota rồi thử lại.");
   if(code<200||code>=300)throw new AppException(ErrorCode.BAD_REQUEST,"Gemini trả HTTP "+code+". Kiểm tra model và thử lại.");
   var root=json.readTree(response.body());var candidate=root.path("candidates").path(0);
   if(!"STOP".equals(candidate.path("finishReason").asText()))throw new AppException(ErrorCode.BAD_REQUEST,"Gemini không trả kết quả đầy đủ. Chụp rõ hơn hoặc chia ảnh nhỏ rồi thử lại.");
   var text=new StringBuilder();for(var part:candidate.path("content").path("parts"))if(!part.path("thought").asBoolean(false))text.append(part.path("text").asText(""));
   return text.toString();
  }catch(AppException e){throw e;}catch(InterruptedException e){Thread.currentThread().interrupt();throw new AppException(ErrorCode.BAD_REQUEST,"Đã dừng nhận diện ảnh.");}
  catch(Exception e){throw new AppException(ErrorCode.BAD_REQUEST,"Không kết nối hoặc không đọc được kết quả Gemini. Kiểm tra mạng và cấu hình backend.");}
 }
}
