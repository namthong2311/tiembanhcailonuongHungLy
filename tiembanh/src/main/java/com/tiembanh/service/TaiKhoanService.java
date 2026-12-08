package com.tiembanh.service;

import com.tiembanh.entity.TaiKhoan;
import com.tiembanh.repository.TaiKhoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class TaiKhoanService implements UserDetailsService {
  private final TaiKhoanRepository repo;

  @Override
  public UserDetails loadUserByUsername(String u) {
    TaiKhoan t = repo.findByTenDangNhap(u).orElseThrow(() -> new UsernameNotFoundException(u));
    return User.withUsername(t.getTenDangNhap()).password(t.getMatKhau()).roles(t.getVaiTro()).build();
  }
}
