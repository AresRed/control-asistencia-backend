package com.agro.control_asistencia_backend.employee.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.agro.control_asistencia_backend.employee.model.entity.Employee;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query("SELECT e FROM Employee e JOIN e.user u JOIN u.role r WHERE r.name IN (SELECT r2.name FROM Role r2 WHERE FUNCTION('REPLACE', r2.name, 'ROLE_', '') IN :roleNames)")
    List<Employee> findEmployeesByRoleNames(@Param("roleNames") List<String> roleNames);

    Optional<Employee> findByBiometricHash(String biometricHash);

    Optional<Employee> findByEmployeeCode(String employeeCode);

    Optional<Employee> findByUserId(Long userId);

    Optional<Employee> findByEmail(String email);
}
