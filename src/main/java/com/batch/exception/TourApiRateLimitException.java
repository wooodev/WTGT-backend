package com.batch.exception;

// 공공데이터 API 호출 제한(429). TourApiException을 상속해서 재시도 후에도 실패하면 Step이 멈추도록 함
public class TourApiRateLimitException extends TourApiException {
    public TourApiRateLimitException(String message) {
        super(message);
    }
}
