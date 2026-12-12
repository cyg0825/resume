package com.example.resume.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.resume.common.BusinessException;
import com.example.resume.dto.LoginRequest;
import com.example.resume.dto.PasswordChangeRequest;
import com.example.resume.entity.User;
import com.example.resume.mapper.UserMapper;
import com.example.resume.security.JwtUtil;
import com.example.resume.vo.LoginVO;
import lombok.Generated;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
   private final UserMapper userMapper;
   private final PasswordEncoder passwordEncoder;
   private final JwtUtil jwtUtil;

   public LoginVO login(LoginRequest request) {
      User user = (User)this.userMapper.selectOne((Wrapper)new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
      if (user != null && this.passwordEncoder.matches(request.getPassword(), user.getPassword())) {
         String token = this.jwtUtil.generateToken(user.getId(), user.getUsername());
         return new LoginVO(token, user.getUsername(), user.getNickname(), user.getAvatar());
      } else {
         throw new BusinessException(400, "用户名或密码错误");
      }
   }

   public void changePassword(String username, PasswordChangeRequest request) {
      User user = (User)this.userMapper.selectOne((Wrapper)new LambdaQueryWrapper<User>().eq(User::getUsername, username));
      if (user == null) {
         throw new BusinessException(400, "账号不存在");
      } else if (!this.passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
         throw new BusinessException(400, "原密码不正确");
      } else if (this.passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
         throw new BusinessException(400, "新密码与原密码相同");
      } else {
         User update = new User();
         update.setId(user.getId());
         update.setPassword(this.passwordEncoder.encode(request.getNewPassword()));
         this.userMapper.updateById(update);
      }
   }

   @Generated
   public AuthService(final UserMapper userMapper, final PasswordEncoder passwordEncoder, final JwtUtil jwtUtil) {
      this.userMapper = userMapper;
      this.passwordEncoder = passwordEncoder;
      this.jwtUtil = jwtUtil;
   }
}
