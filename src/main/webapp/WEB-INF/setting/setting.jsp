<%@ page import="com.example.parkingsystem.dto.setting.PaymentInfoDTO" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    PaymentInfoDTO paymentInfoDTO = (PaymentInfoDTO) request.getAttribute("paymentInfoDTO");
    Boolean noPolicy = (Boolean) request.getAttribute("noPolicy");
    if (noPolicy == null) noPolicy = false;
%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=1280">    <link rel="stylesheet" as="style" crossorigin
          href="https://cdn.jsdelivr.net/gh/orioncactus/pretendard@v1.3.9/dist/web/static/pretendard.css"/>
    <title>스마트 주차 관리 시스템 - 설정</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="<%=request.getContextPath()%>/web/static/css/setting.css">
    <link rel="stylesheet" href="<%=request.getContextPath()%>/web/static/css/fee_compare.css">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script src="<%=request.getContextPath()%>/web/static/js/setting/setting.js"></script>
    <% if (noPolicy) { %>
    <script>
        window.addEventListener('DOMContentLoaded', function () {
            showNoPolicyModal();
        });
    </script>
    <% } %>
</head>
<body>
<%@include file="/WEB-INF/common/header_main.jsp"%>
<div class="container" id="container">
    <form name="setting" action="/setting" method="post" class="setup-area" onsubmit="return prepareSubmit()">
        <div class="title-bar">
            설정 관리 - 요금 및 할인 정책
            <div class="d-flex gap-2">
                <button class="btn btn-outline-primary fc-open-btn" type="button"
                        data-bs-toggle="modal" data-bs-target="#feeCompareModal">주변 요금 비교</button>
                <button class="save-btn" type="button" onclick="clickSubmit()">저장하기</button>
            </div>
        </div>

        <div class="card">
            <span class="card-label">기본 요금 및 일일 최대 요금 설정</span>
            <div class="input-row">
                <div class="input-item">
                    <label>기본 주차 요금(원)</label>
                    <input type="text" id="in-base-fee" value="<%=paymentInfoDTO == null ? 0 : paymentInfoDTO.getBasicCharge()%>"
                           name="basicCharge">
                </div>
                <div class="input-item">
                    <label>기본 주차 시간(분)</label>
                    <input type="text" id="in-base-time" value="<%=paymentInfoDTO == null ? 0 : paymentInfoDTO.getBasicTime()%>" name="basicTime">
                </div>
                <div class="input-item">
                    <label>일일 최대 요금(원)</label>
                    <input type="text" id="in-day-max-fee" value="<%=paymentInfoDTO == null ? 0 : paymentInfoDTO.getMaxCharge()%>"
                           name="maxCharge">
                </div>
            </div>
        </div>

        <div class="card">
            <span class="card-label"> 무료 회차 시간 및 추가 요금 설정</span>
            <div class="input-row">
                <div class="input-item">
                    <label>무료 회차 시간(분)</label>
                    <input type="text" id="in-free-time" value="<%=paymentInfoDTO == null ? 0 : paymentInfoDTO.getFreeTime()%>" name="freeTime">
                </div>
                <div class="input-item">
                    <label>추가 요금(원)</label>
                    <input type="text" id="in-add-fee" value="<%=paymentInfoDTO == null ? 0 : paymentInfoDTO.getExtraCharge()%>"
                           name="extraCharge">
                </div>
                <div class="input-item">
                    <label>추가 요금 기준 시간(분)</label>
                    <input type="text" id="in-add-time" value="<%=paymentInfoDTO == null ? 0 : paymentInfoDTO.getExtraTime()%>" name="extraTime">
                </div>
            </div>
        </div>

        <div class="card">
            <span class="card-label">할인율 및 월 주차 요금 설정</span>
            <div class="input-row">
                <div class="input-item">
                    <label>경차 할인율</label>
                    <input type="text" id="in-light-dis" value="<%=paymentInfoDTO == null ? 0 : paymentInfoDTO.getSmallCarDiscount()%>"
                           name="smallCarDiscount">
                </div>
                <div class="input-item">
                    <label>장애인 할인율</label>
                    <input type="text" id="in-disabled-dis" value="<%=paymentInfoDTO == null ? 0 : paymentInfoDTO.getDisabledDiscount()%>"
                           name="disabledDiscount">
                </div>
                <div class="input-item">
                    <label>월 정액권(원)</label>
                    <input type="text" id="in-monthly-fee" value="<%=paymentInfoDTO == null ? 0 : paymentInfoDTO.getMemberCharge()%>"
                           name="memberCharge">
                </div>
            </div>
        </div>
    </form>
</div>
<footer>
    <%@ include file="/WEB-INF/common/footer.jsp" %>
</footer>

<!-- 정책 미설정 안내 모달 -->
<div class="modal fade" id="noPolicyModal" tabindex="-1" aria-labelledby="noPolicyModalLabel" aria-hidden="true"
     data-bs-backdrop="static" data-bs-keyboard="false">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-header bg-warning-subtle border-bottom-0 pb-0">
                <div class="d-flex align-items-center gap-2">
                    <span class="fs-4">⚠️</span>
                    <h5 class="modal-title fw-bold" id="noPolicyModalLabel">요금 정책 미설정 안내</h5>
                </div>
            </div>
            <div class="modal-body pt-2 pb-1">
                <p class="text-muted mb-2">현재 등록된 요금 및 할인 정책이 없습니다.</p>
                <p class="mb-0">주차 요금 계산 및 시스템 운영을 위해<br>
                    <strong>아래 양식을 작성하고 저장하기</strong>를 눌러주세요.
                </p>
            </div>
            <div class="modal-footer border-top-0 pt-1">
                <button type="button" class="btn btn-primary px-4" data-bs-dismiss="modal">
                    확인 후 설정하기
                </button>
            </div>
        </div>
    </div>
</div>

<!-- 주변 요금 비교 모달 (공공데이터 전국주차장정보표준데이터) -->
<div class="modal fade" id="feeCompareModal" tabindex="-1" aria-labelledby="feeCompareModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-xl modal-dialog-centered modal-dialog-scrollable modal-fullscreen-lg-down">
        <div class="modal-content">
            <div class="modal-header">
                <div>
                    <h5 class="modal-title fw-bold" id="feeCompareModalLabel">주변 주차장 요금 비교</h5>
                    <p class="fc-subtitle mb-0">지금 저장된 요금 정책을 같은 지역 유료 주차장과 비교해요.</p>
                </div>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>

            <div class="modal-body">
                <form class="mb-4" id="fc-search" novalidate>
                    <label for="fc-region" class="form-label fw-semibold">비교할 지역</label>
                    <div class="input-group">
                        <input type="text" class="form-control" id="fc-region" maxlength="50"
                               placeholder="예: 강남구 역삼동" aria-describedby="fc-region-help">
                        <button class="btn btn-primary px-4" type="submit">비교하기</button>
                    </div>
                    <div id="fc-region-help" class="form-text">
                        입력한 단어가 주소에 모두 들어간 주차장과 비교해요. 동까지 입력하면 더 가까운 곳끼리 비교돼요.
                    </div>
                </form>

                <!-- 상태 안내 (지역 미입력 / 결과 없음 / 키 없음 / 동기화 중 / API 오류) -->
                <div id="fc-alert"></div>

                <!-- 항목별 비교 -->
                <section id="fc-metrics-section" aria-labelledby="fc-metrics-title" hidden>
                    <h6 class="fw-bold mb-1" id="fc-metrics-title"></h6>
                    <p class="fc-legend mb-3">
                        <span class="fc-legend-item"><span class="fc-swatch fc-swatch-range"></span>지역 최저~최고</span>
                        <span class="fc-legend-item"><span class="fc-swatch fc-swatch-avg"></span>지역 평균</span>
                        <span class="fc-legend-item"><span class="fc-swatch fc-swatch-ours"></span>우리 주차장</span>
                    </p>
                    <ul class="list-unstyled fc-metrics mb-0" id="fc-metrics"></ul>
                </section>

                <!-- 주변 주차장 목록 -->
                <section class="mt-4" id="fc-lots-section" aria-labelledby="fc-lots-title" hidden>
                    <h6 class="fw-bold mb-2" id="fc-lots-title">주변 유료 주차장 (1시간 요금 낮은 순)</h6>
                    <div class="table-responsive fc-lots">
                        <table class="table table-sm table-hover align-middle mb-0">
                            <thead>
                            <tr>
                                <th scope="col">주차장</th>
                                <th scope="col">구분</th>
                                <th scope="col" class="text-end">면수</th>
                                <th scope="col">요금 기준</th>
                                <th scope="col" class="text-end">1시간</th>
                                <th scope="col" class="text-end">월 정기권</th>
                            </tr>
                            </thead>
                            <tbody id="fc-lots"></tbody>
                        </table>
                    </div>
                </section>
            </div>

            <div class="modal-footer justify-content-between">
                <div class="fc-source">
                    출처: 공공데이터포털 「전국주차장정보표준데이터」<br>
                    <span id="fc-source-meta"></span>
                </div>
                <button type="button" class="btn btn-sm btn-outline-secondary" id="fc-sync-btn" hidden>공공데이터 다시 받기</button>
            </div>
        </div>
    </div>
</div>

</body>
</html>