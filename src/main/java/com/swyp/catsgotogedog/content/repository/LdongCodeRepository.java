package com.swyp.catsgotogedog.content.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.swyp.catsgotogedog.content.domain.entity.LdongCode;
import com.swyp.catsgotogedog.content.domain.entity.LdongCodeId;

public interface LdongCodeRepository extends JpaRepository<LdongCode, LdongCodeId> {
    List<LdongCode> findAllByOrderByLdongRegnCdAscLdongSignguCdAsc();
}
