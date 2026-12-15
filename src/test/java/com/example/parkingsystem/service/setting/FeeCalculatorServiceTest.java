package com.example.parkingsystem.service.setting;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FeeCalculatorServiceTest {
    // 모든 테스트가 같은 요금 정책을 쓰고, 주차 시간(seconds)만 바꿔가며 확인한다
    private static final int FREE_TIME_SEC = 10 * 60;   // 무료 회차 10분
    private static final int BASIC_TIME_SEC = 30 * 60;  // 기본 30분
    private static final int BASIC_CHARGE = 1500;       // 기본요금 1,500원
    private static final int EXTRA_TIME_SEC = 10 * 60;  // 추가 단위 10분
    private static final int EXTRA_CHARGE = 500;        // 추가요금 500원

    private final FeeCalculatorService feeCalculatorService = FeeCalculatorService.INSTANCE;

    @Test
    @DisplayName("기본 30분 1,500원, 10분당 500원일 때 60분이면 3,000원")
    void calcBaseFeeOnlyTest() {
        int charge = feeCalculatorService.calcBaseFeeOnly(
                60 * 60, FREE_TIME_SEC, BASIC_TIME_SEC, BASIC_CHARGE, EXTRA_TIME_SEC, EXTRA_CHARGE);

        assertEquals(3000, charge);
    }

    @Test
    @DisplayName("무료 회차 이내면 0원")
    void calcBaseFeeOnlyTestIsOne() {
        int charge = feeCalculatorService.calcBaseFeeOnly(
                9 * 60, FREE_TIME_SEC, BASIC_TIME_SEC, BASIC_CHARGE, EXTRA_TIME_SEC, EXTRA_CHARGE);
        assertEquals(0, charge);
    }

    @Test
    @DisplayName("무료 회차 시간과 정확히 같으니 기본 요금")
    void calcBaseFeeOnlyTestIsTwo() {
        int charge = feeCalculatorService.calcBaseFeeOnly(
                10 * 60, FREE_TIME_SEC, BASIC_TIME_SEC, BASIC_CHARGE, EXTRA_TIME_SEC, EXTRA_CHARGE);
        assertEquals(1500, charge);
    }

    @Test
    @DisplayName("기본 시간과 정확히 같으니 기본 요금")
    void calcBaseFeeOnlyTestIsThree() {
        int charge = feeCalculatorService.calcBaseFeeOnly(
                30 * 60, FREE_TIME_SEC, BASIC_TIME_SEC, BASIC_CHARGE, EXTRA_TIME_SEC, EXTRA_CHARGE);
        assertEquals(1500, charge);
    }

    @Test
    @DisplayName("기본 시간을 1초 넘겨서 추가요금까지 더한 요금")
    void calcBaseFeeOnlyTestIsFour() {
        int charge = feeCalculatorService.calcBaseFeeOnly(
                30 * 60 + 1, FREE_TIME_SEC, BASIC_TIME_SEC, BASIC_CHARGE, EXTRA_TIME_SEC, EXTRA_CHARGE);
        assertEquals(2000, charge);
    }

    @Test
    @DisplayName("추가 단위 경계에 알맞으면 기본 요금 + 추가 요금, 1초 넘으면 기본 요금 + 추가 요금 * 2")
    void calcBaseFeeOnlyTestIsFive() {
        int charge = feeCalculatorService.calcBaseFeeOnly(
                40 * 60, FREE_TIME_SEC, BASIC_TIME_SEC, BASIC_CHARGE, EXTRA_TIME_SEC, EXTRA_CHARGE);
        int charge1 = feeCalculatorService.calcBaseFeeOnly(
                40 * 60 + 1, FREE_TIME_SEC, BASIC_TIME_SEC, BASIC_CHARGE, EXTRA_TIME_SEC, EXTRA_CHARGE);

        assertAll(
                () -> assertEquals(2000, charge),
                () -> assertEquals(2500, charge1)
        );
    }

    @Test
    @DisplayName("공공데이터: 기본 30분 1,000원 + 10분당 500원이면 1시간 2,500원")
    void chargeForTest() {
        Integer charge = feeCalculatorService.chargeFor(
                60,
                30,
                1000,
                10,
                500
        );

        assertEquals(2500, charge);
    }

    @Test
    @DisplayName("기본요금 없음 null 반환")
    void chargeForTestIsOne() {
        Integer charge = feeCalculatorService.chargeFor(
                60,
                30,
                null,
                10,
                500
        );

        assertNull(charge);
    }

    @Test
    @DisplayName("기본시간 없음 null 반환")
    void chargeForTestIsTwo() {
        Integer charge = feeCalculatorService.chargeFor(
                60,
                null,
                1000,
                10,
                500
        );

        assertNull(charge);
    }

    @Test
    @DisplayName("추가 정보 없음 + 기본시간으로 부족 null 반환")
    void chargeForTestIsThree() {
        Integer charge = feeCalculatorService.chargeFor(
                60,
                30,
                1000,
                null,
                null
        );

        assertNull(charge);
    }

    @Test
    @DisplayName("추가 정보 없음 + 기본시간으로 충분 기본 가격 반환")
    void chargeForTestIsFour() {
        Integer charge = feeCalculatorService.chargeFor(
                60,
                60,
                1000,
                null,
                null
        );

        assertEquals(1000, charge);
    }

    @Test
    @DisplayName("추가 단위 시간이 0이면 계산 불가 null")
    void chargeForTestIsFive() {
        Integer charge = feeCalculatorService.chargeFor(
                60,
                30,
                1000,
                0,
                500
        );

        assertNull(charge);
    }
}