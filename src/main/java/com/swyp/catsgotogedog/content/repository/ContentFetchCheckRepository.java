package com.swyp.catsgotogedog.content.repository;

import com.swyp.catsgotogedog.content.domain.entity.batch.check.ContentFetchCheck;
import com.swyp.catsgotogedog.content.domain.entity.batch.check.ContentFetchCheckId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentFetchCheckRepository extends JpaRepository<ContentFetchCheck, ContentFetchCheckId> {}