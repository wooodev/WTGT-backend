package com.swyp.catsgotogedog.content.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.swyp.catsgotogedog.content.domain.entity.batch.information.LeportsInformation;

public interface LeportsInformationRepository extends JpaRepository<LeportsInformation, Integer> {
    LeportsInformation findByContent_ContentId(int contentId);
}
