package com.hms.UserMS.repository;

import com.hms.UserMS.dto.MonthlyRoleCountDTO;
import com.hms.UserMS.dto.Roles;
import com.hms.UserMS.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    @Query("Select new com.hms.UserMS.dto.MonthlyRoleCountDTO( CAST(FUNCTION('MONTHNAME', a.createdAt) AS String), COUNT(a)) from User a " +
            "WHERE a.role = ?1 AND YEAR(a.createdAt)=YEAR(CURRENT_DATE) GROUP BY FUNCTION('MONTH', a.createdAt), CAST(FUNCTION('MONTHNAME', a.createdAt) AS String) " +
            "ORDER BY FUNCTION('MONTH', a.createdAt)")
    List<MonthlyRoleCountDTO> countRegistrationsByRoleGroupedByMonth(Roles role);

}
