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
public class DetailInfoReader {

	private final EntityManagerFactory entityManagerFactory;

	// 반복 정보(일반/객실)가 없고, 최근에 "정보 없음"으로 확인된 기록도 없는 장소
	// 처리 중에 조건 대상이 바뀌므로(정보 저장, 확인 기록) 페이징 대신 커서로 읽음
	@Bean
	public JpaCursorItemReader<Content> detailInfoItemReader() {
		String jpqlQuery = "SELECT c FROM Content c "
				+ "WHERE NOT EXISTS (SELECT 1 FROM RecurInformation ri WHERE ri.content = c) "
				+ "AND NOT EXISTS (SELECT 1 FROM RecurInformationRoom rir WHERE rir.content = c) "
				+ "AND NOT EXISTS ("
				+ "    SELECT 1 FROM ContentFetchCheck f "
				+ "    WHERE f.id.contentId = c.contentId "
				+ "    AND f.id.stepName = '" + FetchCheckStep.DETAIL_INFO + "' "
				+ "    AND f.nextCheckAt > CURRENT_TIMESTAMP"
				+ ") "
				+ "ORDER BY c.contentId ASC";

		return new JpaCursorItemReaderBuilder<Content>()
				.name("detailInfoItemReader")
				.entityManagerFactory(entityManagerFactory)
				.queryString(jpqlQuery)
				.build();
	}
}
