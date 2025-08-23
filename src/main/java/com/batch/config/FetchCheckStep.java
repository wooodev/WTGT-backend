package com.batch.config;

public final class FetchCheckStep {
    public static final String IMAGE = "image";
    public static final String PET_GUIDE = "pet_guide";
    public static final String DETAIL_INFO = "detail_info";
    // 소개 정보는 장소마다 관광 타입이 하나라 4개 단계(관광지/숙박/음식점/축제)가 같은 이름을 씀
    public static final String DETAIL_INTRO = "detail_intro";
    public static final int RECHECK_DAYS = 30;
}
