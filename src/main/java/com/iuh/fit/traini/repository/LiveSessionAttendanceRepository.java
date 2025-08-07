package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.LiveSession;
import com.iuh.fit.traini.entity.LiveSessionAttendance;
import com.iuh.fit.traini.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LiveSessionAttendanceRepository extends JpaRepository<LiveSessionAttendance, Integer> {
    List<LiveSessionAttendance> findBySession(LiveSession session);

    List<LiveSessionAttendance> findByUser(User user);
}
