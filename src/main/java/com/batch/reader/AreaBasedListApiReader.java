package com.batch.reader;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.batch.client.MigrationClient;
import com.batch.dto.AreaBasedListResponse;
import com.batch.dto.AreaBasedListResponse.Item;
import com.batch.dto.ContentTypeId;
import com.batch.exception.TourApiException;
import com.batch.listener.ContentSyncStepListener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 1단계: 공공데이터 목록 API(areaBasedList2)에서 장소를 읽는다.
 * 요청할 날짜는 ContentSyncStepListener가 Step 시작 전에 정해서 ExecutionContext에 넣어 둔다.
 * 순서: 날짜 → 관광 타입 → 페이지
 */
@Component
@RequiredArgsConstructor
@Slf4j
@StepScope
public class AreaBasedListApiReader implements ItemReader<Item> {

	private final MigrationClient migrationClient;
	private final Queue<Item> itemQueue = new ConcurrentLinkedQueue<>();

	@Value("#{stepExecution}")
	private StepExecution stepExecution;

	private final int numOfRows = 100;
	private final List<String> contentTypeIds = List.of(
			String.valueOf(ContentTypeId.관광지.getContentTypeId()),
			String.valueOf(ContentTypeId.축제공연행사.getContentTypeId()),
			String.valueOf(ContentTypeId.숙박.getContentTypeId()),
			String.valueOf(ContentTypeId.음식점.getContentTypeId()),
			String.valueOf(ContentTypeId.문화시설.getContentTypeId()),
			String.valueOf(ContentTypeId.레포츠.getContentTypeId()),
			String.valueOf(ContentTypeId.쇼핑.getContentTypeId())
	);

	// 요청할 modifiedtime 목록. 전체 수집이면 null 한 개
	private List<String> dates;
	private int currentDateIndex = 0;
	private int currentContentTypeIndex = 0;
	private int currentPageNo = 1;
	private int totalPages = 1;

	@Override
	public Item read() throws Exception {
		if (!itemQueue.isEmpty()) {
			return itemQueue.poll();
		}

		boolean hasMore = fetchNextPage();
		if (!hasMore || itemQueue.isEmpty()) {
			return null;
		}

		return itemQueue.poll();
	}

	private void initDates() {
		String raw = stepExecution.getExecutionContext().getString(ContentSyncStepListener.CTX_DATES, "");
		dates = new ArrayList<>();
		if (ContentSyncStepListener.FULL_LOAD.equals(raw)) {
			dates.add(null);   // modifiedtime 없이 전체 수집
		} else if (!raw.isBlank()) {
			dates.addAll(Arrays.asList(raw.split(",")));
		}
		log.info("Content 데이터 처리 시작 :: {}", dates.contains(null) ? "전체 수집" : dates);
	}

	private boolean fetchNextPage() {
		if (dates == null) {
			initDates();
		}

		while (currentDateIndex < dates.size()) {
			String modifiedTime = dates.get(currentDateIndex);
			String contentTypeId = contentTypeIds.get(currentContentTypeIndex);
			log.info("처리 중인 날짜: {}, ContentType ID: {}, 페이지: {}/{}",
					modifiedTime, contentTypeId, currentPageNo, totalPages);

			AreaBasedListResponse response;
			try {
				response = migrationClient.getAreaBasedLists(currentPageNo, numOfRows, contentTypeId, modifiedTime);
			} catch (Exception e) {
				log.error("API 호출 중 오류 발생 (날짜: {}, contentTypeId: {}, pageNo: {})",
						modifiedTime, contentTypeId, currentPageNo, e);
				throw e;
			}

			if (response == null || response.response() == null || response.response().body() == null) {
				throw new TourApiException("응답 없음 - 날짜: " + modifiedTime
						+ ", contentTypeId: " + contentTypeId + ", pageNo: " + currentPageNo);
			}
			var body = response.response().body();
			var items = (body.items() == null) ? null : body.items().item();

			if (items == null || items.isEmpty()) {
				log.info("더 이상 데이터 없음 - 날짜: {}, contentTypeId: {}, pageNo: {}",
						modifiedTime, contentTypeId, currentPageNo);
				moveToNextContentType();
				continue;
			}

			itemQueue.addAll(items);

			if (currentPageNo == 1) {
				totalPages = (int) Math.ceil((double) body.totalCount() / numOfRows);
				log.info("총 건수: {}, 총 페이지: {}", body.totalCount(), totalPages);
			}

			currentPageNo++;

			if (currentPageNo > totalPages) {
				moveToNextContentType();
			}

			return true;
		}
		log.info("모든 날짜와 ContentType 처리 완료");
		return false;
	}

	// 다음 관광 타입으로. 마지막 타입이었으면 다음 날짜의 첫 타입으로
	private void moveToNextContentType() {
		currentContentTypeIndex++;
		currentPageNo = 1;
		totalPages = 1;
		if (currentContentTypeIndex >= contentTypeIds.size()) {
			currentContentTypeIndex = 0;
			currentDateIndex++;
		}
	}
}
