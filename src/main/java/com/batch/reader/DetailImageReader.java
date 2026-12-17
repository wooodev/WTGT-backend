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
public class DetailImageReader {

	private final EntityManagerFactory entityManagerFactory;

	// 이미지가 없고, 최근에 "이미지 없음"으로 확인된 기록도 없는 장소
	// 처리 중에 조건 대상이 바뀌므로(이미지 저장, 확인 기록) 페이징 대신 커서로 읽음
	@Bean
	public JpaCursorItemReader<Content> detailImageContentReader() {

		String jpqlQuery =
				"SELECT c FROM Content c "
						+ "WHERE NOT EXISTS (SELECT 1 FROM ContentImage ci WHERE ci.content.contentId = c.contentId) "
						+ "AND NOT EXISTS ("
						+ "    SELECT 1 FROM ContentFetchCheck f "
						+ "    WHERE f.id.contentId = c.contentId "
						+ "    AND f.id.stepName = '" + FetchCheckStep.IMAGE + "' "
						+ "    AND f.nextCheckAt > CURRENT_TIMESTAMP"
						+ ") "
						+ "ORDER BY c.contentId ASC";

		return new JpaCursorItemReaderBuilder<Content>()
				.name("detailImageContentReader")
				.entityManagerFactory(entityManagerFactory)
				.queryString(jpqlQuery)
				.build();
	}
}
