package com.swyp.catsgotogedog.content.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.swyp.catsgotogedog.content.domain.entity.batch.information.CultureInformation;

public interface CultureInformationRepository extends JpaRepository<CultureInformation, Integer> {
    CultureInformation findByContent_ContentId(int contentId);
}
