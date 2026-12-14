package com.tiembanh.repository;

import com.tiembanh.entity.HoaDon;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HoaDonRepository extends JpaRepository<HoaDon, Long> {
  List<HoaDon> findByKhachHangMaKHOrderByNgayLapDesc(Long maKH);
  List<HoaDon> findAllByOrderByNgayLapDesc();
}
