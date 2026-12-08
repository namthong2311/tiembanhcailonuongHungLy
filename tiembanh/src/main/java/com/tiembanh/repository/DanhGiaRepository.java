package com.tiembanh.repository;

import com.tiembanh.entity.DanhGia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DanhGiaRepository extends JpaRepository<DanhGia, Long> {
  List<DanhGia> findAllByOrderByNgayTaoDesc();
}
