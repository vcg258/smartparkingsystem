package com.example.parkingsystem.service.setting;

import com.example.parkingsystem.dto.setting.PublicParkingLotDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PublicParkingParserServiceTest {
    private final PublicParkingParserService publicParkingParserService = PublicParkingParserService.INSTANCE;
    private String response(String resultCode, String itemJson) {
        return """
            {
            "header":
                {"resultCode":"%s","resultMsg":"NORMAL SERVICE."},
            "body":
                {"items":
                    {"item":[%s]},
                "numOfRows":1,
                "pageNo":1,
                "totalCount":1
                }
            }
            """.formatted(resultCode, itemJson);
    }
    @Test
    @DisplayName("정상 응답 1건이면 숫자 문자열 \"1000\"을 Integer 1000")
    void parseTest() {
        String itemJson = response("00", """
                {
                    "prkplceNo":"123-4-000001",
                    "prkplceNm":"테스트주차장",
                    "basicTime":"30",
                    "basicCharge":"1000"
                }
                """);
        List<PublicParkingLotDTO> lots = publicParkingParserService.parse(itemJson);

        assertEquals(1, lots.size());
        PublicParkingLotDTO lot = lots.get(0);
        assertAll(
                () -> assertEquals(1000, lot.getBasicCharge()),
                () -> assertEquals("테스트주차장", lot.getPrkplceNm())
        );
    }

    @Test
    @DisplayName("빈 문자열 \"\"은 null로 읽는다")
    void parseTestIsOne() {
        String itemJson = response("00", """
                {
                    "prkplceNo":"123-4-000001",
                    "prkplceNm":"테스트주차장",
                    "basicTime":"30",
                    "basicCharge":"1000",
                    "addUnitTime":""
                }
                """);
        List<PublicParkingLotDTO> lots = publicParkingParserService.parse(itemJson);

        assertEquals(1, lots.size());
        PublicParkingLotDTO lot = lots.get(0);
        assertNull(lot.getAddUnitTime());
    }

    @Test
    @DisplayName("DTO에 없는 필드(latitude 등)가 있어도 예외 없이 읽음")
    void parseTestIsTwo() {
        String itemJson = response("00", """
                {
                    "prkplceNo":"123-4-000001",
                    "prkplceNm":"테스트주차장",
                    "basicTime":"30",
                    "basicCharge":"1000",
                    "latitude":"35.86",
                    "prkplceType":"노외"
                }
                """);
        List<PublicParkingLotDTO> lots = publicParkingParserService.parse(itemJson);

        assertEquals(1, lots.size());
        PublicParkingLotDTO lot = lots.get(0);
        assertEquals(1000, lot.getBasicCharge());
    }

    @Test
    @DisplayName("정상 응답이지만 주차장이 0건이면 빈 목록")
    void parseTestIsThree() {
        String itemJson = response("00", "");
        List<PublicParkingLotDTO> lots = publicParkingParserService.parse(itemJson);

        assertTrue(lots.isEmpty());
    }

    @Test
    @DisplayName("03 응답이지만 주차장이 0건이면 빈 목록")
    void parseTestIsFour() {
        String itemJson = response("03", "");
        List<PublicParkingLotDTO> lots = publicParkingParserService.parse(itemJson);

        assertTrue(lots.isEmpty());
    }

    @Test
    @DisplayName("resultCode가 오류(22: 호출 한도 초과)면 예외를 던진다")
    void parseTestIsFive() {
        String json = """
                {
                    "header":{
                        "resultCode":"22",
                        "resultMsg":"LIMITED_NUMBER_OF_SERVICE_REQUESTS_EXCEEDS_ERROR"
                    },
                        "body":null
                }
                """;

        assertThrows(IllegalStateException.class, () -> publicParkingParserService.parse(json));
    }
}