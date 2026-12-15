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
}
