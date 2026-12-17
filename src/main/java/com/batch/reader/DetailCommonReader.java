package com.batch.reader;

import org.springframework.batch.item.database.JpaCursorItemReader;
import org.springframework.batch.item.database.builder.JpaCursorItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.swyp.catsgotogedog.content.domain.entity.Content;

import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class DetailCommonReader {

	private final EntityManagerFactory entityManagerFactory;

	// 개요가 비어 있는 장소
	// 처리 중에 개요가 채워지면서 조건 대상이 바뀌므로 페이징 대신 커서로 읽음
	@Bean
	public JpaCursorItemReader<Content> detailCommonItemReader() {
		String jpqlQuery = "SELECT c FROM Content c WHERE c.overview IS NULL OR c.overview = '' ORDER BY c.contentId ASC";

		return new JpaCursorItemReaderBuilder<Content>()
				.name("detailCommonItemReader")
				.entityManagerFactory(entityManagerFactory)
				.queryString(jpqlQuery)
				.build();
	}
}
