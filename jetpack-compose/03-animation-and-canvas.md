# Jetpack Compose 03: 애니메이션과 Canvas 그래픽

`AnimateState`, `AnimationVisibility`, `CanvasDemo` 예제를 정리한 문서입니다.

---

## 1. 상태 기반 값 애니메이션 (`AnimateState`)

단일 값만 부드럽게 보간할 때는 `animateDpAsState`, `animateColorAsState`, `animateFloatAsState`를 사용하고, **여러 속성을 하나의 상태 전환에 맞춰 동시에 애니메이션**할 때는 `updateTransition`을 사용합니다.

```kotlin
val transition = updateTransition(targetState = boxState, label = "BoxTransition")

val color by transition.animateColor(
    transitionSpec = { tween(durationMillis = 1000) },
    label = "Color"
) { state ->
    when (state) {
        BoxPosition.Start -> Color.Red
        BoxPosition.End -> Color.Magenta
    }
}

val offset by transition.animateDp(
    transitionSpec = { tween(durationMillis = 1000) },
    label = "Offset"
) { state ->
    when (state) {
        BoxPosition.Start -> 0.dp
        BoxPosition.End -> screenWidth - 70.dp
    }
}
```
- `keyframes { ... }`, `spring(dampingRatio, stiffness)`, `repeatable(...)` 등 `AnimationSpec`을 바꿔 물리 기반 탄성이나 키프레임 곡선을 쉽게 적용할 수 있습니다.

---

## 2. 등장/퇴장 애니메이션 (`AnimationVisibility`)

컴포저블이 트리에 나타나고 사라질 때는 `AnimatedVisibility(visible = boxVisible, enter = ..., exit = ...)`를 사용합니다.
- `enter`: `fadeIn() + expandVertically()`, `slideInHorizontally()` 등을 `+`로 조합 가능
- `exit`: `fadeOut() + shrinkVertically()`, `slideOutHorizontally()` 조합 가능
- **부분 자식별 다른 애니메이션**: `AnimatedVisibility` 스코프 내부의 자식에게 `Modifier.animateEnterExit(enter = ..., exit = ...)`를 붙이면 부모와 다른 전환 효과를 줄 수 있습니다.
- 두 상태 간 콘텐츠를 부드럽게 교체할 때는 `Crossfade` 또는 `AnimatedContent`를 사용합니다.

---

## 3. `Canvas` 커스텀 드로잉 (`CanvasDemo`)

차트, 커스텀 도형, 그라데이션, 경로(Path) 등을 직접 그릴 때는 `Canvas(modifier = Modifier.size(...)) { ... }`를 사용합니다. `DrawScope` 내부에서는 `size.width`, `size.height`가 픽셀 단위로 제공되며 `dp.toPx()`로 변환할 수 있습니다.

- **선·사각형·원·타원**: `drawLine`, `drawRect`, `drawRoundRect`, `drawCircle`, `drawOval`, `drawArc`
- **점 찍기 (`DrawPoints`)**: `drawPoints(points = list, pointMode = PointMode.Points, ...)` — 사인 곡선 샘플링 예제 포함
- **복잡한 경로 (`DrawPath`)**: `Path().apply { moveTo(...); lineTo(...); quadraticBezierTo(...) }` 후 `drawPath(path, color)`
- **이미지 그리기 (`DrawImage`)**: `ImageBitmap.imageResource(id = ...)`를 불러와 `drawImage(image, colorFilter = ColorFilter.tint(...))`로 틴트·블렌딩 적용
- **변환**: `rotate(degrees) { ... }`, `inset(horizontal, vertical) { ... }` 스코프로 감싸면 좌표계를 안전하게 변환·복원할 수 있습니다.
