# backend-settlement


판매자 지급과 구매자 환급만 다룬다. 구매 서비스의 거래 단계를 바꾸지 않는다.

`trade.events`의 `TradeConfirmed`를 한 번만 적용해 판매자 지급 행을 만든다. 수수료율은 `fee_policy` 시드가 정한다. 일반 10%, 멤버십 적용 6%. 지급 기한은 확정 시각으로부터 1시간이다. `TradeCanceled`이고 결제가 끝난 거래만 구매자 환급을 만들며, 환급액은 결제 금액 전체다.

정산 행과 `processed_event`, `outbox_event`는 한 트랜잭션이다. 금액 조회는 캐시하지 않는다. 수수료 기준정보만 `settlement:fee:{code}`로 10분 캐시한다. 인스턴스를 여러 대 두면 `RESPARK_CACHE=redis`로 그 캐시를 공유한다. 게이트웨이의 `lb://backend-settlement`가 부하를 나눈다.

