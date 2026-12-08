package com.tiembanh.repository;

import com.tiembanh.entity.TaiKhoan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, Long> {
  Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);
}
