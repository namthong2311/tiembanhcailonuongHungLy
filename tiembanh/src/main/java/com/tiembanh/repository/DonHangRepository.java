package com.tiembanh.repository;

import com.tiembanh.entity.DonHang;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DonHangRepository extends JpaRepository<DonHang, Long> {
  List<DonHang> findByKhachTenDangNhapOrderByNgayDatDesc(String ten);
  List<DonHang> findAllByOrderByNgayDatDesc();
}
