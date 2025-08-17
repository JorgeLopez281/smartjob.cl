package com.smartjob.repository;

import com.smartjob.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IUserRepository extends JpaRepository<UserEntity, Integer> {

    boolean existsByEmail(String email);

}
