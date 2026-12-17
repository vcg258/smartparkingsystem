package com.example.parkingsystem.service.setting;

import com.example.parkingsystem.dto.setting.PublicParkingLotDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

public enum PublicParkingParserService {
    INSTANCE;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<PublicParkingLotDTO> parse(String json) {
        JsonNode jsonNode = null;
        try {
            jsonNode = objectMapper.readTree(json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        JsonNode header = jsonNode.path("header");
        String resultMsg = header.path("resultMsg").asText();
        String resultCode = header.path("resultCode").asText();
        if (resultCode.equals("03")) {
            return List.of();
        }
        if (!resultCode.equals("00")) {
            throw new IllegalStateException("공공데이터 API 오류 [" + resultCode + "] " + resultMsg);
        }

        JsonNode node = jsonNode.path("body").path("items").path("item");
        return objectMapper.convertValue(node, new TypeReference<List<PublicParkingLotDTO>>() {});

    }
}
