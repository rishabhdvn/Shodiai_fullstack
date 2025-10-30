package com.shodhai.codecontest.repository;

import com.shodhai.codecontest.model.Contest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContestRepository extends JpaRepository<Contest, Long> {
    // Additional query methods can be added as needed
}
