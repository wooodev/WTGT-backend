package com.batch.listener;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.stereotype.Component;

import com.batch.sync.SyncStateStore;
import com.swyp.catsgotogedog.content.repository.ContentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 1단계(contentDataFetchStep)가 요청할 날짜 범위를 정하고, 정상 종료되면 마지막으로 받은 날짜를 저장한다.
 * - 공공데이터 modifiedtime은 "그 날짜 하루"만 조회되므로, 마지막으로 받은 날짜 다음 날부터 어제까지 하루씩 요청
 * - 한 번에 최대 MAX_DAYS일까지만 요청하고, 나머지는 다음 실행에서 이어서 받음
 * - 마지막으로 받은 날짜 기록이 없으면 날짜 조건 없이 전체 수집.
 *   전체를 다시 받고 싶으면 batch_sync_state에서 SYNC_KEY 행을 지우면 다음 실행이 전체 수집으로 동작
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ContentSyncStepListener implements StepExecutionListener {

    public static final String SYNC_KEY = "content_area_based_list";
    public static final String CTX_DATES = "syncDates";         // 요청할 날짜 목록 (yyyyMMdd, 쉼표로 구분)
    public static final String CTX_END_DATE = "syncEndDate";    // 정상 종료 시 저장할 날짜 (yyyy-MM-dd)
    public static final String FULL_LOAD = "FULL";              // 수집 기록이나 장소가 없으면 날짜 조건 없이 전체 수집

    private static final int MAX_DAYS = 30;
    private static final DateTimeFormatter API_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final SyncStateStore syncStateStore;
    private final ContentRepository contentRepository;

    @Override
    public void beforeStep(StepExecution stepExecution) {
        ExecutionContext ctx = stepExecution.getExecutionContext();
        LocalDate yesterday = LocalDate.now().minusDays(1);

        Optional<LocalDate> savedDate = syncStateStore.getLastSyncedDate(SYNC_KEY);
        if (savedDate.isEmpty() || contentRepository.count() == 0) {
            ctx.putString(CTX_DATES, FULL_LOAD);
            ctx.putString(CTX_END_DATE, yesterday.toString());
            log.info("[동기화] 수집 기록이나 콘텐츠가 없어 전체 수집을 진행합니다. 완료 시 기준일: {}", yesterday);
            return;
        }

        LocalDate lastSynced = savedDate.get();
        LocalDate start = lastSynced.plusDays(1);

        if (start.isAfter(yesterday)) {
            ctx.putString(CTX_DATES, "");
            log.info("[동기화] 받을 날짜가 없습니다. 마지막으로 받은 날짜: {}", lastSynced);
            return;
        }

        LocalDate end = start.plusDays(MAX_DAYS - 1);
        if (end.isAfter(yesterday)) {
            end = yesterday;
        }

        List<String> dates = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            dates.add(d.format(API_FORMAT));
        }
        ctx.putString(CTX_DATES, String.join(",", dates));
        ctx.putString(CTX_END_DATE, end.toString());

        if (end.isBefore(yesterday)) {
            log.warn("[동기화] 받을 날짜가 {}일을 넘어 {} ~ {}만 받습니다. 나머지는 다음 실행에서 이어서 받습니다.",
                    MAX_DAYS, start, end);
        } else {
            log.info("[동기화] {} ~ {} ({}일) 변경분을 받습니다.", start, end, dates.size());
        }
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        String endDate = stepExecution.getExecutionContext().getString(CTX_END_DATE, null);

        // API 오류 등으로 Step이 중단되면 날짜를 옮기지 않음 → 다음 실행에서 같은 날짜부터 다시 받음
        if (stepExecution.getStatus() == BatchStatus.COMPLETED && endDate != null) {
            syncStateStore.saveLastSyncedDate(SYNC_KEY, LocalDate.parse(endDate));
            log.info("[동기화] 마지막으로 받은 날짜를 {}로 저장했습니다.", endDate);
        } else if (endDate != null) {
            log.warn("[동기화] 1단계가 {} 상태로 끝나 마지막으로 받은 날짜를 저장하지 않습니다.", stepExecution.getStatus());
        }
        return null;
    }
}
