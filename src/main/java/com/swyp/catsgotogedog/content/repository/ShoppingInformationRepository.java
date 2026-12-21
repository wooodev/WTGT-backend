package com.swyp.catsgotogedog.content.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.swyp.catsgotogedog.content.domain.entity.batch.information.ShoppingInformation;

public interface ShoppingInformationRepository extends JpaRepository<ShoppingInformation, Integer> {
    ShoppingInformation findByContent_ContentId(int contentId);
}
