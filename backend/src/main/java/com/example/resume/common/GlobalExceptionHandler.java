package com.example.resume.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.SocketTimeoutException;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
   @Generated
   private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

   @ExceptionHandler({BusinessException.class})
   public Result<Void> handleBusiness(BusinessException e) {
      log.warn("业务异常: {}", e.getMessage());
      return Result.error(e.getCode(), e.getMessage());
   }

   @ExceptionHandler({MethodArgumentNotValidException.class})
   public Result<Void> handleValid(MethodArgumentNotValidException e) {
      FieldError fieldError = e.getBindingResult().getFieldError();
      String msg = fieldError != null ? fieldError.getDefaultMessage() : "参数校验失败";
      return Result.error(400, msg);
   }

   @ExceptionHandler({AccessDeniedException.class})
   public Result<Void> handleAccessDenied(AccessDeniedException e) {
      return Result.error(403, "没有访问权限");
   }

   @ExceptionHandler({NoResourceFoundException.class})
   public Result<Void> handleNoResource(NoResourceFoundException e) {
      return Result.error(404, "接口或资源不存在");
   }

   @ExceptionHandler({MaxUploadSizeExceededException.class})
   public Result<Void> handleMaxUploadSize(MaxUploadSizeExceededException e) {
      log.warn("上传体积超出 multipart 限制: {}", e.getMessage());
      return Result.error(413, "文件体积超出上限，请压缩后重新上传");
   }

   @ExceptionHandler({Exception.class})
   public Result<Void> handleException(Exception e, HttpServletRequest request, HttpServletResponse response) {
      if (isClientAbort(e)) {
         log.warn("客户端提前断开，响应未写完: {} {}", request.getMethod(), request.getRequestURI());
         return null;
      } else {
         log.error("系统异常", e);
         return response.isCommitted() ? null : Result.error(500, "服务器内部错误");
      }
   }

   private static boolean isClientAbort(Throwable e) {
      for (Throwable t = e; t != null; t = t.getCause()) {
         if (t instanceof SocketTimeoutException) {
            return true;
         }

         if (t.getClass().getName().contains("ClientAbort")) {
            return true;
         }

         if (t instanceof IOException) {
            String message = t.getMessage();
            if (message != null && (message.contains("Broken pipe") || message.contains("Connection reset"))) {
               return true;
            }
         }
      }

      return false;
   }
}
