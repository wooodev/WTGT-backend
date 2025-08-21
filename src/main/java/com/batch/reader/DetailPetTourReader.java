package com.batch.reader;

import org.springframework.batch.item.database.JpaCursorItemReader;
import org.springframework.batch.item.database.builder.JpaCursorItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.batch.config.FetchCheckStep;
import com.swyp.catsgotogedog.content.domain.entity.Content;

import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class DetailPetTourReader {

	private final EntityManagerFactory entityManagerFactory;

	// 반려동물 정보가 없고, 최근에 "정보 없음/동반 불가"로 확인된 기록도 없는 장소
	// 처리 중에 조건 대상이 바뀌므로(정보 저장, 확인 기록) 페이징 대신 커서로 읽음
	@Bean
	public JpaCursorItemReader<Content> detailPetTourItemReader() {
		String jpqlQuery =
				"SELECT c FROM Content c "
						+ "WHERE NOT EXISTS (SELECT 1 FROM PetGuide pg WHERE pg.content = c) "
						+ "AND NOT EXISTS ("
						+ "    SELECT 1 FROM ContentFetchCheck f "
						+ "    WHERE f.id.contentId = c.contentId "
						+ "    AND f.id.stepName = '" + FetchCheckStep.PET_GUIDE + "' "
						+ "    AND f.nextCheckAt > CURRENT_TIMESTAMP"
						+ ") "
						+ "ORDER BY c.contentId ASC";

		return new JpaCursorItemReaderBuilder<Content>()
				.name("detailPetTourItemReader")
				.entityManagerFactory(entityManagerFactory)
				.queryString(jpqlQuery)
				.build();
	}
}
