package com.batch.reader;

import org.springframework.batch.item.database.JpaCursorItemReader;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaCursorItemReaderBuilder;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.batch.config.FetchCheckStep;
import com.swyp.catsgotogedog.content.domain.entity.Content;

import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DetailIntroReader {
	private final EntityManagerFactory entityManagerFactory;

	// 최근에 "소개 정보 없음"으로 확인된 장소 제외
	private static final String NOT_CHECKED =
			"AND NOT EXISTS ("
					+ "    SELECT 1 FROM ContentFetchCheck f "
					+ "    WHERE f.id.contentId = c.contentId "
					+ "    AND f.id.stepName = '" + FetchCheckStep.DETAIL_INTRO + "' "
					+ "    AND f.nextCheckAt > CURRENT_TIMESTAMP"
					+ ") ";

	@Bean
	public JpaCursorItemReader<Content> sightsInformationItemReader() {
		String jpqlQuery =
				"SELECT c "
						+ "FROM Content c "
						+ "WHERE c.contentTypeId = 12 "
						+ "AND NOT EXISTS (SELECT 1 FROM SightsInformation si WHERE si.content = c) "
						+ NOT_CHECKED
						+ "ORDER BY c.contentId";
		return new JpaCursorItemReaderBuilder<Content>()
				.name("sightsInformationItemReader")
				.entityManagerFactory(entityManagerFactory)
				.queryString(jpqlQuery)
				.build();
	}

	@Bean
	public JpaCursorItemReader<Content> lodgeInformationItemReader() {
		String jpqlQuery =
				"SELECT c "
						+ "FROM Content c "
						+ "WHERE c.contentTypeId = 32 "
						+ "AND NOT EXISTS (SELECT 1 FROM LodgeInformation li WHERE li.content = c) "
						+ NOT_CHECKED
						+ "ORDER BY c.contentId";
		log.info("JPA Query : {}",  jpqlQuery);
		return new JpaCursorItemReaderBuilder<Content>()
				.name("lodgeInformationItemReader")
				.entityManagerFactory(entityManagerFactory)
				.queryString(jpqlQuery)
				.build();
	}

	@Bean
	public JpaCursorItemReader<Content> festivalInformationItemReader() {
		String jpqlQuery =
				"SELECT c "
						+ "FROM Content c "
						+ "WHERE c.contentTypeId = 15 "
						+ "AND NOT EXISTS (SELECT 1 FROM FestivalInformation fi WHERE fi.content = c) "
						+ NOT_CHECKED
						+ "ORDER BY c.contentId";
		return new JpaCursorItemReaderBuilder<Content>()
				.name("festivalInformationItemReader")
				.entityManagerFactory(entityManagerFactory)
				.queryString(jpqlQuery)
				.build();
	}

	//
	@Bean
	public JpaCursorItemReader<Content> restaurantInformationItemReader() {
		String jpqlQuery =
				"SELECT c "
						+ "FROM Content c "
						+ "WHERE c.contentTypeId = 39 "
						+ "AND NOT EXISTS (SELECT 1 FROM RestaurantInformation ri WHERE ri.content = c) "
						+ NOT_CHECKED
						+ "ORDER BY c.contentId";
		return new JpaCursorItemReaderBuilder<Content>()
				.name("restaurantInformationItemReader")
				.entityManagerFactory(entityManagerFactory)
				.queryString(jpqlQuery)
				.build();
	}
	@Bean
	public JpaCursorItemReader<Content> cultureInformationItemReader() {
		String jpqlQuery =
				"SELECT c "
						+ "FROM Content c "
						+ "WHERE c.contentTypeId = 14 "
						+ "AND NOT EXISTS (SELECT 1 FROM CultureInformation ci WHERE ci.content = c) "
						+ NOT_CHECKED
						+ "ORDER BY c.contentId";
		return new JpaCursorItemReaderBuilder<Content>()
				.name("cultureInformationItemReader")
				.entityManagerFactory(entityManagerFactory)
				.queryString(jpqlQuery)
				.build();
	}

	@Bean
	public JpaCursorItemReader<Content> leportsInformationItemReader() {
		String jpqlQuery =
				"SELECT c "
						+ "FROM Content c "
						+ "WHERE c.contentTypeId = 28 "
						+ "AND NOT EXISTS (SELECT 1 FROM LeportsInformation lp WHERE lp.content = c) "
						+ NOT_CHECKED
						+ "ORDER BY c.contentId";
		return new JpaCursorItemReaderBuilder<Content>()
				.name("leportsInformationItemReader")
				.entityManagerFactory(entityManagerFactory)
				.queryString(jpqlQuery)
				.build();
	}

	@Bean
	public JpaCursorItemReader<Content> shoppingInformationItemReader() {
		String jpqlQuery =
				"SELECT c "
						+ "FROM Content c "
						+ "WHERE c.contentTypeId = 38 "
						+ "AND NOT EXISTS (SELECT 1 FROM ShoppingInformation sp WHERE sp.content = c) "
						+ NOT_CHECKED
						+ "ORDER BY c.contentId";
		return new JpaCursorItemReaderBuilder<Content>()
				.name("shoppingInformationItemReader")
				.entityManagerFactory(entityManagerFactory)
				.queryString(jpqlQuery)
				.build();
	}
}
