# Kotlin Cookbook 3장: 객체 지향 프로그래밍 (`const` vs `val`, 커스텀 Getter/Setter)

## 한눈에 보기
Kotlin에서 상수 선언(`const val` vs `val`)과 프로퍼티의 접근자(`get`)·변경자(`set`)를 다루는 핵심 개념입니다.

---

## 3.1 `const`와 `val`의 차이

| 구분 | `val` | `const val` |
| --- | --- | --- |
| 결정 시점 | **런타임 상수** (실행 시 값 결정 가능) | **컴파일 타임 상수** (컴파일 시 인라인 치환) |
| 선언 위치 | 함수 내부, 클래스 프로퍼티 등 어디서나 가능 | 최상위(top-level), `object`, `companion object` 내부만 가능 |
| 허용 타입 | 모든 타입 | `String` 및 기본 타입(Int, Long, Double 등)만 가능 |
| 커스텀 `get()` | 가능 | 불가능 |

- `const`는 `val`을 대체하는 키워드가 아니라 **수식어(modifier)**이므로 반드시 `const val` 형태로 함께 써야 합니다.
- 컴파일 타임에 값이 고정되는 상수(예: 최소/최대 범위, API 엔드포인트 상수)는 `const val`로 두면 런타임 오버헤드 없이 인라인됩니다.

---

## 3.2 사용자 정의 Getter / Setter와 지원 필드(`field`)

Kotlin 클래스는 Java처럼 필드를 직접 노출하지 않고 **프로퍼티(Property)**로 선언하며, 필요할 때 `get()` / `set(value)`를 붙입니다.
- `field` 키워드는 **지원 필드(Backing Field)**를 가리키며, 오직 커스텀 `get()` / `set()` 내부에서만 사용할 수 있습니다.
- 생성자 파라미터(예: `_priority`)에 `val`/`var`를 붙이지 않으면 프로퍼티가 아니라 초기화 전용 인자로만 동작합니다.
- `coerceIn(min, max)`는 값을 지정된 범위 안으로 안전하게 클램핑(clamping)할 때 매우 유용한 표준 라이브러리 함수입니다.

---

## 예제 코드 (`Task.kt`)

```kotlin
package ch03

class Task(val name: String, _priority: Int = DEFAULT_PRIORITY) {

    // 컴파일 타임 상수 (companion object 내부 선언)
    companion object {
        const val MIN_PRIORITY = 1
        const val MAX_PRIORITY = 5
        const val DEFAULT_PRIORITY = 3
    }

    // 생성자 인자 _priority 로 초기화하며, 이후 변경 시에도 범위(1..5)를 강제함
    var priority = validPriority(_priority)
        set(value) {
            field = validPriority(value)
        }

    // 파생 프로퍼티: 별도 저장 공간(backing field) 없이 매번 계산
    val isLowPriority: Boolean
        get() = priority < 3

    private fun validPriority(p: Int) =
        p.coerceIn(MIN_PRIORITY, MAX_PRIORITY)
}

fun main() {
    val myTask = Task("Kim").apply { priority = 4 }
    println("${myTask.name} ${myTask.priority} (low=${myTask.isLowPriority})")
}
```
