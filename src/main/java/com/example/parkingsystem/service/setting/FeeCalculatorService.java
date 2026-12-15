package com.example.parkingsystem.service.setting;

public enum FeeCalculatorService {
    INSTANCE;

    /**
     * 주차 요금 계산
     *
     * @param seconds 초
     * @param freeTimeSec 회차시간
     * @param basicTimeSec 기본시간
     * @param basicCharge 기본요금
     * @param extraTimeSec 추가시간(초)
     * @param extraCharge 추가요금
     * @return 계산된 주차요금
     */
    public int calcBaseFeeOnly(long seconds,
                            int freeTimeSec,
                            int basicTimeSec,
                            int basicCharge,
                            int extraTimeSec,
                            int extraCharge
    ) {
        if (seconds < freeTimeSec) return 0;
        if (seconds <= basicTimeSec) return basicCharge;
        long extraSeconds = seconds - basicTimeSec;
        int extraUnits = (int) Math.ceil((double) extraSeconds / extraTimeSec);
        return basicCharge + extraUnits * extraCharge;
    }

    /**
     * 공공 데이터에서 받아온 값들을 기준으로 계산
     *
     * @param minutes 분
     * @param basicTime 기본 시간
     * @param basicCharge 기본 요금
     * @param addUnitTime 추가 시간
     * @param addUnitCharge 추가 요금
     * @return 공공 데이터값 기준 계산한 주차 요금
     */
    public Integer chargeFor(
            int minutes,
            Integer basicTime,
            Integer basicCharge,
            Integer addUnitTime,
            Integer addUnitCharge
    ) {
        if (basicCharge == null || basicTime == null) {
            return null;
        }
        if (minutes <= basicTime) {
            return basicCharge;
        }
        if (addUnitTime == null || addUnitCharge == null) {
            return null;
        }
        if (addUnitTime <= 0) {
            return null;
        }
        return calcBaseFeeOnly(
                minutes * 60L,
                0,
                basicTime * 60,
                basicCharge,
                addUnitTime * 60,
                addUnitCharge
        );
    }
}
