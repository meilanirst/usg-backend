package com.garmentqc.system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.garmentqc.system.model.Line;
import com.garmentqc.system.model.User;
import com.garmentqc.system.model.UserLine;

public interface UserLineRepository extends JpaRepository<UserLine, String> {

    List<UserLine> findByUserId(Long userId);

    List<UserLine> findByUser(User user);

    void deleteByUserId(Long userId);

    void deleteByUser(User user);

    boolean existsByLine(Line line);

    boolean existsByUser_IdAndLine_Id(String userId, String lineId);

    @Query("""
                SELECT ul
                FROM UserLine ul
                JOIN FETCH ul.line
                WHERE ul.user.id IN :userIds
            """)
    List<UserLine> findAllWithLineByUserIds(
            @Param("userIds") List<String> userIds);

}
