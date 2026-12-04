# Kotlin 표준 범위 지정 함수 (`let`, `apply`, `run`, `with`, `also`, `takeIf`, `takeUnless`)

## 한눈에 보기
Kotlin 표준 라이브러리는 객체의 컨텍스트 안에서 코드 블록을 실행하는 **범위 지정 함수(Scope Functions)**와 조건 필터링 함수(`takeIf`, `takeUnless`)를 제공합니다.
핵심 구분 기준은 딱 두 가지입니다.
1. **컨텍스트 객체 참조 방식**: `this`(생략 가능) vs `it`(람다 인자)
2. **반환 값**: 컨텍스트 객체 자신 vs 람다의 마지막 줄 결과

| 함수 | 객체 참조 | 반환 값 | 확장 함수 여부 | 주된 용도 |
| --- | --- | --- | --- | --- |
| `let` | `it` | 람다 결과 | O | `?.let { ... }` null 체크 후 변환/실행 |
| `apply` | `this` | **객체 자신** | O | 객체 생성 직후 프로퍼티 초기화(빌더 대용) |
| `run` | `this` | 람다 결과 | O / X | 객체 초기화 + 결과 계산, 또는 지역 스코프 묶기 |
| `with` | `this` | 람다 결과 | X (인자로 전달) | 이미 생성된 객체의 메서드 여러 번 호출 |
| `also` | `it` | **객체 자신** | O | 체이닝 중간에 로깅·디버깅·부수 효과 실행 |
| `takeIf` | `it` | 조건 참이면 객체, 아니면 `null` | O | 조건부 필터링 후 `?.` 체이닝 |
| `takeUnless` | `it` | 조건 거짓이면 객체, 아니면 `null` | O | 부정 조건 필터링 (예: `index < 0` 제외) |

---

## 실무 사용 패턴 요약

### 1. `?.let` — Null이 아닐 때만 안전하게 변환·실행
```kotlin
val nullableValue: String? = "Kotlin"
val length = nullableValue?.let { value ->
    println("값 확인: $value")
    value.length
} ?: 0
```
- `if (x != null)` 대신 `?.let`을 쓰면 람다 내부에서 스마트 캐스트된 non-null `it`을 안전하게 다룰 수 있습니다.

### 2. `apply` — 객체 설정(초기화) 후 자기 자신 반환
```kotlin
val task = Task("Study").apply {
    priority = 4
}
```
- 생성자 이후 추가 프로퍼티를 세팅할 때 가장 직관적입니다. Android에서 `Intent().apply { putExtra(...) }` 등에 자주 쓰입니다.

### 3. `also` — 체이닝 중간에 부수 효과(로그 등) 끼워 넣기
```kotlin
val result = listOf(1, 2, 3)
    .filter { it > 1 }
    .also { println("필터링 결과: $it") }
    .map { it * 10 }
```
- 객체 자체를 그대로 다음 체인으로 넘기므로 로깅·검증에 적합합니다.

### 4. `takeIf` / `takeUnless` — 조건에 따라 `null`로 걸러내기
```kotlin
val input = "Kotlin"
val keyword = "in"

// indexOf 결과가 음수(< 0)가 아닐 때만 인덱스 반환, 아니면 예외
val index = input.indexOf(keyword).takeUnless { it < 0 }
    ?: error("keyword not found")

println("'$keyword' was found in '$input' at $index")
```
- `takeIf { ... }` / `takeUnless { ... }`는 `?.` 및 엘비스 연산자(`?:`)와 결합할 때 진가를 발휘합니다.
- **주의**: `?.` 체이닝이 너무 깊어지면 가독성이 떨어지므로, 복잡한 분기는 일반 `if`문으로 풀어쓰는 편이 좋습니다.
