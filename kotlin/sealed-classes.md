# Kotlin Sealed Class (`sealed class`)

## 한눈에 보기
`sealed class`는 **"제한된 계층 구조를 표현하는 타입"**으로, 흔히 **"상태를 가질 수 있는 확장된 `enum`"**이라고 이해하면 됩니다.
- `enum`은 각 상수마다 단 하나의 싱글턴 인스턴스만 존재해 상태를 바꾸거나 서로 다른 프로퍼티를 갖기 어렵습니다.
- `sealed class`는 하위 타입을 `data class`, `class`, `object`로 자유롭게 정의할 수 있어 **각 분기마다 다른 데이터(상태)**를 담을 수 있습니다.
- 컴파일러가 모든 하위 타입을 알고 있으므로 `when` 식에서 `else` 없이도 **완전성 검사(exhaustive check)**가 가능합니다. (새로운 하위 타입을 추가했는데 `when`에서 빠뜨리면 컴파일 에러가 발생해 안전합니다.)

---

## 핵심 포인트
1. `sealed` 키워드를 붙이면 기본적으로 `abstract` 클래스이며 `private` 생성자만 가집니다.
2. 같은 파일(Kotlin 1.5 이후에는 같은 패키지·모듈) 내에 하위 클래스를 선언합니다.
3. 상태가 없는 단발성 케이스(예: `NotANumber`, `Loading`)는 `object`로, 데이터를 담아야 하는 케이스(예: `Const`, `Sum`, `Success`)는 `data class`로 선언하는 것이 실무 정석입니다.

---

## 예제 1: 수식 AST 표현 (`Expr`)

```kotlin
sealed class Expr
data class Const(val number: Double) : Expr()
data class Sum(val e1: Expr, val e2: Expr) : Expr()
object NotANumber : Expr()

fun eval(expr: Expr): Double = when (expr) {
    is Const -> expr.number
    is Sum -> eval(expr.e1) + eval(expr.e2)
    NotANumber -> Double.NaN
}
```

- `Sum`처럼 재귀적인 트리 구조도 `sealed class`로 깔끔하게 모델링할 수 있습니다.
- `NotANumber`는 추가 데이터가 필요 없으므로 `object`로 선언해 불필요한 객체 생성을 막았습니다.

---

## 예제 2: 케이스별 다른 속성을 갖는 `Month`

```kotlin
sealed class Month {
    data class January(val monthIndex: Int, val shortForm: String) : Month()
    data class February(val monthIndex: Int, val shortForm: String, val noOfDays: Int) : Month()
    data class March(val monthIndex: Int, val shortForm: String) : Month()
    data class April(val monthIndex: Int, val shortForm: String) : Month()
    data class May(val monthIndex: Int, val shortForm: String) : Month()
    data class June(val monthIndex: Int, val shortForm: String) : Month()
    data class July(val monthIndex: Int, val shortForm: String) : Month()
    data class August(val monthIndex: Int, val shortForm: String) : Month()
    data class September(val monthIndex: Int, val shortForm: String) : Month()
    data class October(val monthIndex: Int, val shortForm: String) : Month()
    data class November(val monthIndex: Int, val shortForm: String) : Month()
    data class December(val monthIndex: Int, val shortForm: String) : Month()
}

fun strMonth(month: Month): String = when (month) {
    is Month.January -> "1월"
    is Month.February -> "2월"
    is Month.March -> "3월"
    is Month.April -> "4월"
    is Month.May -> "5월"
    is Month.June -> "6월"
    is Month.July -> "7월"
    is Month.August -> "8월"
    is Month.September -> "9월"
    is Month.October -> "10월"
    is Month.November -> "11월"
    is Month.December -> "12월"
}
```

- `February`에만 `noOfDays: Int`(28일/29일)처럼 특정 케이스 전용 속성을 추가하거나 여러 인스턴스를 만들 수 있습니다.
- 실무에서는 Android UI 상태(`UiState.Loading`, `UiState.Success(data)`, `UiState.Error(throwable)`)나 API 결과(`Result`)를 모델링할 때 가장 많이 쓰입니다.
