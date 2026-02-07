package org.example.repository;

import org.example.entity.UserLimitEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserLimitRepository extends JpaRepository<UserLimitEntity, Long> {

}
