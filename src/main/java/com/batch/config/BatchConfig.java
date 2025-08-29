package com.batch.config;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.item.database.JpaCursorItemReader;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.batch.exception.TourApiException;
import com.batch.dto.AreaBasedListResponse;
import com.batch.dto.DetailInfoProcessResult;
import com.batch.dto.DetailIntroProcessResult;
import com.batch.listener.ContentSyncStepListener;
import com.batch.listener.CustomJobExecutionListener;
import com.batch.listener.CustomSkipListener;
import com.batch.listener.CustomStepExecutionListener;
import com.batch.processor.AreaBasedListItemProcessor;
import com.batch.processor.DetailCommonProcessor;
import com.batch.processor.DetailImageProcessor;
import com.batch.processor.DetailInfoProcessor;
import com.batch.processor.DetailIntroProcessor;
import com.batch.processor.DetailPetTourProcessor;
import com.batch.reader.AreaBasedListApiReader;
import com.batch.tasklet.CategoryFetchTasklet;
import com.batch.writer.ContentImageWriter;
import com.batch.writer.DetailCommonWriter;
import com.batch.writer.DetailInfoWriter;
import com.batch.writer.DetailIntroWriter;
import com.batch.writer.DetailPetTourWriter;
import com.batch.writer.ItemWriterConfig;
import com.swyp.catsgotogedog.content.domain.entity.Content;
import com.swyp.catsgotogedog.content.domain.entity.ContentImage;
import com.swyp.catsgotogedog.pet.domain.entity.PetGuide;

import jakarta.persistence.EntityManagerFactory;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class BatchConfig {

	private final EntityManagerFactory entityManagerFactory;
	private final PlatformTransactionManager transactionManager;
	private final JobRepository jobRepository;
	private final CategoryFetchTasklet categoryFetchTasklet;

	// Listener
	private final CustomJobExecutionListener customJobExecutionListener;
	private final CustomStepExecutionListener customStepExecutionListener;
	private final CustomSkipListener customSkipListener;
	private final ContentSyncStepListener contentSyncStepListener;

	// Reader
	private final JpaCursorItemReader<Content> detailImageContentReader;
	private final AreaBasedListApiReader contentReader;
	private final JpaCursorItemReader<Content> detailCommonItemReader;
	private final JpaCursorItemReader<Content> detailPetTourItemReader;
	private final JpaCursorItemReader<Content> detailInfoItemReader;
	private final JpaCursorItemReader<Content> sightsInformationItemReader;
	private final JpaCursorItemReader<Content> lodgeInformationItemReader;
	private final JpaCursorItemReader<Content> festivalInformationItemReader;
	private final JpaCursorItemReader<Content> restaurantInformationItemReader;
	private final JpaCursorItemReader<Content> cultureInformationItemReader;
	private final JpaCursorItemReader<Content> leportsInformationItemReader;
	private final JpaCursorItemReader<Content> shoppingInformationItemReader;

	// Writer
	private final ItemWriterConfig itemWriterConfig;
	private final ContentImageWriter contentImageWriter;
	private final DetailCommonWriter detailCommonWriter;
	private final DetailPetTourWriter detailPetTourWriter;
	private final DetailInfoWriter detailInfoWriter;
	private final DetailIntroWriter detailIntroWriter;

	// Processor
	private final DetailImageProcessor detailImageProcessor;
	private final AreaBasedListItemProcessor contentProcessor;
	private final DetailCommonProcessor detailCommonProcessor;
	private final DetailPetTourProcessor detailPetTourProcessor;
	private final DetailInfoProcessor detailInfoProcessor;
	private final DetailIntroProcessor detailIntroProcessor;

	private final int CHUNK_SIZE = 100;


	// 메인 JOB 컨텐츠 > 이미지 > 디테일
	// API 일일 한도는 API마다 따로 계산되므로, 한 상세 단계가 한도에 걸려 멈춰도 나머지 상세 단계는 계속 진행
	// 실패한 단계가 있으면 CustomJobExecutionListener가 Job 결과를 FAILED로 표시
	@Bean
	public Job contentBatchJob() {
		log.info("Configuring contentBatchJob...");
		return new JobBuilder("contentBatchJob", jobRepository)
				.incrementer(new RunIdIncrementer())
				.listener(customJobExecutionListener)
				// 목록 단계가 실패하면 Job 중단
				.start(contentDataFetchStep()).on("FAILED").fail()
				// 상세 단계는 앞 단계가 실패해도 다음 단계 진행
				.from(contentDataFetchStep()).on("*").to(detailCommonFetchStep())
				.from(detailCommonFetchStep()).on("*").to(detailImageFetchStep())
				.from(detailImageFetchStep()).on("*").to(petGuideFetchStep())
				.from(petGuideFetchStep()).on("*").to(detailInfoFetchStep())
				.from(detailInfoFetchStep()).on("*").to(detailIntroSightsFetchStep())
				.from(detailIntroSightsFetchStep()).on("*").to(detailIntroLodgeFetchStep())
				.from(detailIntroLodgeFetchStep()).on("*").to(detailIntroRestaurantFetchStep())
				.from(detailIntroRestaurantFetchStep()).on("*").to(detailIntroFestivalFetchStep())
				.from(detailIntroFestivalFetchStep()).on("*").to(detailIntroCultureFetchStep())
				.from(detailIntroCultureFetchStep()).on("*").to(detailIntroLeportsFetchStep())
				.from(detailIntroLeportsFetchStep()).on("*").to(detailIntroShoppingFetchStep())
				.from(detailIntroShoppingFetchStep()).on("*").end()
				.end()
				.build();
	}

	// content step
	@Bean
	public Step contentDataFetchStep() {
		log.info("Configuring contentDataFetchStep...");
		return new StepBuilder("contentDataFetchStep", jobRepository)
				.<AreaBasedListResponse.Item, Content>chunk(CHUNK_SIZE, transactionManager)
				.reader(contentReader)
				.processor(contentProcessor)
				.writer(itemWriterConfig.step1ContentWriter(entityManagerFactory))
				.listener(contentSyncStepListener)
				.listener(customStepExecutionListener)
				.faultTolerant()
				.skipLimit(2000)
				.skip(Exception.class)
				.noSkip(TourApiException.class)
				.noSkip(HttpClientErrorException.Unauthorized.class)
				.noSkip(HttpClientErrorException.Forbidden.class)
				.retry(ResourceAccessException.class)
				.listener(customSkipListener)
				.build();
	}

	// category Step
	@Bean
	public Step categoryCodeFetchStep() {
		log.info("Configuring categoryCodeFetchStep...");
		return new StepBuilder("categoryCodeFetchStep", jobRepository)
				.tasklet(categoryFetchTasklet, transactionManager)
				.listener(customStepExecutionListener)
				.build();
	}

	// category Job
	@Bean
	public Job categoryCodeBatchJob() {
		log.info("Configuring categoryCodeBatchJob...");
		return new JobBuilder("categoryCodeBatchJob", jobRepository)
				.incrementer(new RunIdIncrementer())
				.listener(customJobExecutionListener)
				.start(categoryCodeFetchStep())
				.build();
	}

	// 이미지 스텝
	@Bean
	public Step detailImageFetchStep() {
		return new StepBuilder("detailImageFetchStep", jobRepository)
				.<Content, List<ContentImage>>chunk(CHUNK_SIZE, transactionManager)
				.reader(detailImageContentReader)
				.processor(detailImageProcessor)
				.writer(contentImageWriter)
				.listener(customStepExecutionListener)
				.faultTolerant()
				.skipLimit(2000)
				.skip(Exception.class)
				.noSkip(TourApiException.class)
				.noSkip(HttpClientErrorException.Unauthorized.class)
				.noSkip(HttpClientErrorException.Forbidden.class)
				.noSkip(HttpClientErrorException.TooManyRequests.class)
				.retry(ResourceAccessException.class)
				.retry(HttpClientErrorException.TooManyRequests.class)
				.retryLimit(3)
				.backOffPolicy(backOffPolicy())
				.listener(customSkipListener)
				.build();
	}

	// content overview 스텝
	@Bean
	public Step detailCommonFetchStep() {
		return new StepBuilder("detailCommonFetchStep", jobRepository)
				.<Content, Content>chunk(CHUNK_SIZE, transactionManager)
				.reader(detailCommonItemReader)
				.processor(detailCommonProcessor)
				.writer(detailCommonWriter)
				.listener(customStepExecutionListener)
				.faultTolerant()
				.skipLimit(2000)
				.skip(Exception.class)
				.noSkip(TourApiException.class)
				.noSkip(HttpClientErrorException.Unauthorized.class)
				.noSkip(HttpClientErrorException.Forbidden.class)
				.noSkip(HttpClientErrorException.TooManyRequests.class)
				.retry(ResourceAccessException.class)
				.retry(HttpClientErrorException.TooManyRequests.class)
				.retryLimit(3)
				.backOffPolicy(backOffPolicy())
				.listener(customSkipListener)
				.build();
	}

	// PetGuide 스텝
	@Bean
	public Step petGuideFetchStep() {
		return new StepBuilder("petGuideFetchStep", jobRepository)
				.<Content, PetGuide>chunk(CHUNK_SIZE, transactionManager)
				.reader(detailPetTourItemReader)
				.processor(detailPetTourProcessor)
				.writer(detailPetTourWriter)
				.listener(customStepExecutionListener)
				.faultTolerant()
				.skipLimit(2000)
				.skip(Exception.class)
				.noSkip(TourApiException.class)
				.noSkip(HttpClientErrorException.Unauthorized.class)
				.noSkip(HttpClientErrorException.Forbidden.class)
				.noSkip(HttpClientErrorException.TooManyRequests.class)
				.retry(ResourceAccessException.class)
				.retry(HttpClientErrorException.TooManyRequests.class)
				.retryLimit(3)
				.backOffPolicy(backOffPolicy())
				.listener(customSkipListener)
				.build();
	}

	// detailInfo 스텝
	@Bean
	public Step detailInfoFetchStep() {
		return new StepBuilder("detailInfoFetchStep", jobRepository)
				.<Content, DetailInfoProcessResult>chunk(CHUNK_SIZE, transactionManager)
				.reader(detailInfoItemReader)
				.processor(detailInfoProcessor)
				.writer(detailInfoWriter)
				.listener(customStepExecutionListener)
				.faultTolerant()
				.skipLimit(2000)
				.skip(Exception.class)
				.noSkip(TourApiException.class)
				.noSkip(HttpClientErrorException.Unauthorized.class)
				.noSkip(HttpClientErrorException.Forbidden.class)
				.noSkip(HttpClientErrorException.TooManyRequests.class)
				.retry(ResourceAccessException.class)
				.retry(HttpClientErrorException.TooManyRequests.class)
				.retryLimit(3)
				.backOffPolicy(backOffPolicy())
				.listener(customSkipListener)
				.build();
	}

	// detailIntro 스텝
	@Bean
	public Step detailIntroSightsFetchStep() {
		return new StepBuilder("detailIntroSightsFetchStep", jobRepository)
				.<Content, DetailIntroProcessResult>chunk(CHUNK_SIZE, transactionManager)
				.reader(sightsInformationItemReader)
				.processor(detailIntroProcessor)
				.writer(detailIntroWriter)
				.listener(customStepExecutionListener)
				.faultTolerant()
				.skipLimit(2000)
				.skip(Exception.class)
				.noSkip(TourApiException.class)
				.noSkip(HttpClientErrorException.Unauthorized.class)
				.noSkip(HttpClientErrorException.Forbidden.class)
				.noSkip(HttpClientErrorException.TooManyRequests.class)
				.retry(ResourceAccessException.class)
				.retry(HttpClientErrorException.TooManyRequests.class)
				.retryLimit(3)
				.backOffPolicy(backOffPolicy())
				.listener(customSkipListener)
				.build();
	}
	// lodge 청크이슈로 1로 설정
	@Bean
	public Step detailIntroLodgeFetchStep() {
		return new StepBuilder("detailIntroLodgeFetchStep", jobRepository)
				.<Content, DetailIntroProcessResult>chunk(1, transactionManager)
				.reader(lodgeInformationItemReader)
				.processor(detailIntroProcessor)
				.writer(detailIntroWriter)
				.listener(customStepExecutionListener)
				.faultTolerant()
				.skipLimit(2000)
				.skip(Exception.class)
				.noSkip(TourApiException.class)
				.noSkip(HttpClientErrorException.Unauthorized.class)
				.noSkip(HttpClientErrorException.Forbidden.class)
				.noSkip(HttpClientErrorException.TooManyRequests.class)
				.retry(ResourceAccessException.class)
				.retry(HttpClientErrorException.TooManyRequests.class)
				.retryLimit(3)
				.backOffPolicy(backOffPolicy())
				.listener(customSkipListener)
				.build();
	}
	@Bean
	public Step detailIntroRestaurantFetchStep() {
		return new StepBuilder("detailIntroRestaurantFetchStep", jobRepository)
				.<Content, DetailIntroProcessResult>chunk(CHUNK_SIZE, transactionManager)
				.reader(restaurantInformationItemReader)
				.processor(detailIntroProcessor)
				.writer(detailIntroWriter)
				.listener(customStepExecutionListener)
				.faultTolerant()
				.skipLimit(2000)
				.skip(Exception.class)
				.noSkip(TourApiException.class)
				.noSkip(HttpClientErrorException.Unauthorized.class)
				.noSkip(HttpClientErrorException.Forbidden.class)
				.noSkip(HttpClientErrorException.TooManyRequests.class)
				.retry(ResourceAccessException.class)
				.retry(HttpClientErrorException.TooManyRequests.class)
				.retryLimit(3)
				.backOffPolicy(backOffPolicy())
				.listener(customSkipListener)
				.build();
	}
	@Bean
	public Step detailIntroFestivalFetchStep() {
		return new StepBuilder("detailIntroFestivalFetchStep", jobRepository)
				.<Content, DetailIntroProcessResult>chunk(CHUNK_SIZE, transactionManager)
				.reader(festivalInformationItemReader)
				.processor(detailIntroProcessor)
				.writer(detailIntroWriter)
				.listener(customStepExecutionListener)
				.faultTolerant()
				.skipLimit(2000)
				.skip(Exception.class)
				.noSkip(TourApiException.class)
				.noSkip(HttpClientErrorException.Unauthorized.class)
				.noSkip(HttpClientErrorException.Forbidden.class)
				.noSkip(HttpClientErrorException.TooManyRequests.class)
				.retry(ResourceAccessException.class)
				.retry(HttpClientErrorException.TooManyRequests.class)
				.retryLimit(3)
				.backOffPolicy(backOffPolicy())
				.listener(customSkipListener)
				.build();
	}

	@Bean
	public Step detailIntroCultureFetchStep() {
		return new StepBuilder("detailIntroCultureFetchStep", jobRepository)
				.<Content, DetailIntroProcessResult>chunk(CHUNK_SIZE, transactionManager)
				.reader(cultureInformationItemReader)
				.processor(detailIntroProcessor)
				.writer(detailIntroWriter)
				.listener(customStepExecutionListener)
				.faultTolerant()
				.skipLimit(2000)
				.skip(Exception.class)
				.noSkip(TourApiException.class)
				.noSkip(HttpClientErrorException.Unauthorized.class)
				.noSkip(HttpClientErrorException.Forbidden.class)
				.noSkip(HttpClientErrorException.TooManyRequests.class)
				.retry(ResourceAccessException.class)
				.retry(HttpClientErrorException.TooManyRequests.class)
				.retryLimit(3)
				.backOffPolicy(backOffPolicy())
				.listener(customSkipListener)
				.build();
	}

	@Bean
	public Step detailIntroLeportsFetchStep() {
		return new StepBuilder("detailIntroLeportsFetchStep", jobRepository)
				.<Content, DetailIntroProcessResult>chunk(CHUNK_SIZE, transactionManager)
				.reader(leportsInformationItemReader)
				.processor(detailIntroProcessor)
				.writer(detailIntroWriter)
				.listener(customStepExecutionListener)
				.faultTolerant()
				.skipLimit(2000)
				.skip(Exception.class)
				.noSkip(TourApiException.class)
				.noSkip(HttpClientErrorException.Unauthorized.class)
				.noSkip(HttpClientErrorException.Forbidden.class)
				.noSkip(HttpClientErrorException.TooManyRequests.class)
				.retry(ResourceAccessException.class)
				.retry(HttpClientErrorException.TooManyRequests.class)
				.retryLimit(3)
				.backOffPolicy(backOffPolicy())
				.listener(customSkipListener)
				.build();
	}

	@Bean
	public Step detailIntroShoppingFetchStep() {
		return new StepBuilder("detailIntroShoppingFetchStep", jobRepository)
				.<Content, DetailIntroProcessResult>chunk(CHUNK_SIZE, transactionManager)
				.reader(shoppingInformationItemReader)
				.processor(detailIntroProcessor)
				.writer(detailIntroWriter)
				.listener(customStepExecutionListener)
				.faultTolerant()
				.skipLimit(2000)
				.skip(Exception.class)
				.noSkip(TourApiException.class)
				.noSkip(HttpClientErrorException.Unauthorized.class)
				.noSkip(HttpClientErrorException.Forbidden.class)
				.noSkip(HttpClientErrorException.TooManyRequests.class)
				.retry(ResourceAccessException.class)
				.retry(HttpClientErrorException.TooManyRequests.class)
				.retryLimit(3)
				.backOffPolicy(backOffPolicy())
				.listener(customSkipListener)
				.build();
	}

	// 429(호출 제한) 재시도 간격: 1초 -> 2초 -> 4초
	private ExponentialBackOffPolicy backOffPolicy() {
		ExponentialBackOffPolicy policy = new ExponentialBackOffPolicy();
		policy.setInitialInterval(1000);
		policy.setMultiplier(2.0);
		policy.setMaxInterval(5000);
		return policy;
	}
}
