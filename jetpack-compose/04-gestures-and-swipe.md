# Jetpack Compose 04: 제스처(Gesture)와 스와이프(Swipe)

`GestureDemo` (`ClickDemo`, `TapPressDemo`, `DragDemo`, `PointerInputDrag`, `MultiTouchDemo`, `ScrollModifiers`, `ScrollableModifier`)와 `SwipeDemo` 예제를 정리한 문서입니다.

---

## 1. 고수준 제스처 Modifier (`GestureDemo`)

Compose는 용도에 따라 고수준 Modifier부터 저수준 `pointerInput`까지 단계별로 제공합니다.

| 파일 | 사용 API | 설명 |
| --- | --- | --- |
| `ClickDemo.kt` | `Modifier.clickable { ... }` | 단순 클릭 처리 |
| `TapPressDemo.kt` | `pointerInput(Unit) { detectTapGestures(...) }` | `onPress`, `onDoubleTap`, `onLongPress`, `onTap` 세분화 처리 |
| `DragDemo.kt` | `Modifier.draggable(orientation, state)` | 가로 또는 세로 **단일 축** 드래그 |
| `PointerInputDrag.kt` | `pointerInput(Unit) { detectDragGestures { change, dragAmount -> ... } }` | X·Y **2차원 자유 드래그** (`IntOffset`으로 위치 이동) |
| `MultiTouchDemo.kt` | `Modifier.transformable(state = rememberTransformableState { zoomChange, panChange, rotationChange -> ... })` | 핀치 줌, 패닝, 회전 멀티터치 제스처 |
| `ScrollModifiers.kt` | `verticalScroll` / `horizontalScroll` | 일반 컨테이너 스크롤 |
| `ScrollableModifier.kt` | `Modifier.scrollable(orientation, state = rememberScrollableState { delta -> ... })` | 스크롤 델타 값만 직접 받아 커스텀 오프셋 계산 |

---

## 2. 스와이프 (`SwipeDemo`)

`SwipeDemo`는 `SwipeableState`와 `Modifier.swipeable`을 이용해 특정 앵커(`anchors = mapOf(0f to "A", widthPx / 2 to "B", widthPx to "C")`) 사이를 스냅(snap)하며 이동하는 스와이프 UI를 구현합니다.
- `thresholds = { _, _ -> FractionalThreshold(0.5f) }`로 다음 상태로 넘어가는 임계치를 지정합니다.
- **최신 Compose 참고**: `Modifier.swipeable`은 Material 2 기반 구형 API이며, 최신 Compose(Foundation 1.6+ / Material 3)에서는 `AnchoredDraggableState` + `Modifier.anchoredDraggable` 또는 `SwipeToDismissBox`로 대체되었습니다.
