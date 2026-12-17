package com.example.parkingsystem.dto.setting;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PublicParkingLotDTO {
    private String prkplceNo; // 관리번호
    private String rdnmadr; // 도로명 주소
    private String lnmadr; // 지번 주소
    private String parkingchrgeInfo; // 유료 / 무료
    private Integer basicTime; // 기본 시간
    private Integer basicCharge; // 기본 요금
    private Integer addUnitTime; // 추가 시간
    private Integer addUnitCharge; // 추가 요금
    private Integer dayCmmtkt; // 일일 주차권
    private Integer monthCmmtkt; // 월간 주차권
    private String prkplceNm; // 이름
    private String prkplceSe; // 공영 / 민영
    private Integer prkcmprt; // 주차 면수
    private String referenceDate; // 데이터 기준일
}
