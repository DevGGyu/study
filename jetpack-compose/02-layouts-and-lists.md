# Jetpack Compose 02: 레이아웃, 커스텀 레이아웃, IntrinsicSize, 리스트

`RowColDemo`, `BoxLayout`, `ConstraintLayout`, `CustomLayout`, `LayoutModifier`, `IntrinsicSizeDemo`, `ListDemo`, `LazyListDemo` 예제를 정리한 문서입니다.

---

## 1. 기본 배치: `Row`, `Column`, `Box` (`RowColDemo`, `BoxLayout`)

- `Row` / `Column`: 각각 가로(`horizontalArrangement`, `verticalAlignment`)·세로(`verticalArrangement`, `horizontalAlignment`) 선형 배치. 자식 Modifier에 `.weight(1f)`를 주면 남은 공간을 비율로 나눕니다.
- `Box`: 자식들을 Z축으로 겹쳐서 배치할 때 사용합니다(`contentAlignment` 또는 자식 `.align(Alignment.BottomEnd)`).
- **팁**: XML의 `LinearLayout` + `FrameLayout` 역할을 `Row`, `Column`, `Box` 세 가지로 대부분 대체할 수 있으며, 중첩 비용이 XML보다 훨씬 낮습니다(단일 측정 패스).

---

## 2. `ConstraintLayout` (`ConstraintLayout`)

복잡한 상대 위치 제약이 필요할 때 `androidx.constraintlayout:constraintlayout-compose`를 사용합니다.
```kotlin
ConstraintLayout(Modifier.size(width = 200.dp, height = 200.dp)) {
    val (button1, button2, button3) = createRefs()
    MyButton(
        text = "Button1",
        modifier = Modifier.constrainAs(button1) {
            top.linkTo(parent.top, margin = 60.dp)
            linkTo(parent.start, parent.end)
        }
    )
    // createGuidelineFromStart(), createHorizontalChain(), createEndBarrier() 등 지원
}
```
- Compose에서는 `Row`/`Column`/`Box` 조합으로 충분히 표현 가능한 경우가 많아, 실제로는 겹치는 제약이나 가이드라인/배리어가 꼭 필요한 화면에만 선택적으로 사용합니다.

---

## 3. 커스텀 레이아웃과 `LayoutModifier` (`CustomLayout`, `LayoutModifier`)

Compose의 레이아웃 파이프라인은 **측정(Measure) → 배치(Place)** 2단계로 동작하며, 자식을 딱 한 번만 측정합니다(Single-pass measurement).

### `Layout` 컴포저블 (`CascadeLayout`)
여러 자식을 계단식으로 배치하는 커스텀 레이아웃:
```kotlin
@Composable
fun CascadeLayout(spacing: Int = 0, content: @Composable () -> Unit) {
    Layout(content = content) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints) }
        layout(constraints.maxWidth, constraints.maxHeight) {
            var yPosition = 0
            var indent = 0
            placeables.forEach { placeable ->
                placeable.placeRelative(x = indent, y = yPosition)
                indent += placeable.width + spacing
                yPosition += placeable.height
            }
        }
    }
}
```

### `Modifier.layout` 커스텀 모디파이어 (`LayoutModifier`)
단일 컴포저블의 측정/배치만 살짝 바꾸고 싶을 때는 `Layout` 대신 `Modifier.layout { measurable, constraints -> ... }`를 확장 함수(`Modifier.exampleLayout(x, y)`)로 만들면 재사용성이 높습니다.

---

## 4. `IntrinsicSize` (`IntrinsicSizeDemo`)

Compose는 자식을 두 번 측정하는 것을 금지하지만, 부모가 자식의 최소/최대 고유 크기를 미리 물어봐야 할 때(예: 여러 `Text` 중 가장 긴 폭에 맞춰 `Divider` 그리기) `Modifier.width(IntrinsicSize.Min)` 또는 `IntrinsicSize.Max`를 사용합니다.
- `MainScreen`에서 `Column(Modifier.width(IntrinsicSize.Min))` 안에 `Text`와 `Box(Modifier.fillMaxWidth().height(4.dp))`를 두면, `Box`가 화면 전체가 아니라 `Text`의 최소 폭만큼만 그려집니다.

---

## 5. 일반 리스트 vs 지연 리스트 (`ListDemo`, `LazyListDemo`)

| 구분 | `Column` + `verticalScroll` (`ListDemo`) | `LazyColumn` / `LazyRow` (`LazyListDemo`) |
| --- | --- | --- |
| 렌더링 방식 | 모든 아이템을 **한 번에 전부** 컴포지션 | 화면에 보이는 아이템만 **지연 생성·재사용** |
| 적합한 경우 | 아이템 수가 적고 고정된 화면(설정 메뉴 등) | 수십~수만 개의 동적 데이터 목록 (`RecyclerView` 대체) |

- `LazyListDemo`는 `items(itemArray)`로 목록을 렌더링하고, `rememberLazyListState()` + `coroutineScope.launch { listState.animateScrollToItem(...) }`로 스크롤 제어 및 `stickyHeader`를 구현하는 패턴을 보여줍니다.
- **실무 팁**: `items(list, key = { it.id })`처럼 항상 고유 `key`를 지정해야 리스트 추가/삭제/정렬 시 불필요한 리컴포지션을 방지할 수 있습니다.
