# Jetpack Compose 01: 기본 구조, 상태(State), Slot API, CompositionLocal, Theme, Modifier

`ComposeDemo`, `StateExample`, `SlotApiDemo`, `CompLocalDemo`, `ThemeDemo`, `ModifierDemo` 예제를 묶어 정리한 문서입니다.

---

## 1. 선언형 UI와 상태 끌어올리기 (`ComposeDemo`, `StateExample`)

Compose는 상태를 기반으로 UI를 **재구성(Recomposition)**하는 선언형 프레임워크입니다.
- `remember { mutableStateOf(...) }`: 리컴포지션이 일어나도 값을 기억하는 상태 홀더입니다. (화면 회전 등 Configuration Change까지 유지하려면 `rememberSaveable`을 사용합니다.)
- **상태 끌어올리기(State Hoisting)**: 하위 Composable이 직접 상태를 갖지 않고 `(value, onValueChange)` 콜백을 부모로부터 전달받는 패턴입니다. 이렇게 하면 컴포넌트가 **무상태(Stateless)**가 되어 재사용성과 테스트 용이성이 크게 올라갑니다.

```kotlin
@Composable
fun DemoScreen() {
    var sliderPosition by remember { mutableStateOf(20f) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        DemoText(message = "Welcome to Compose", fontSize = sliderPosition)
        DemoSlider(
            sliderPosition = sliderPosition,
            onPositionChange = { sliderPosition = it }
        )
    }
}

@Composable
fun DemoSlider(sliderPosition: Float, onPositionChange: (Float) -> Unit) {
    Slider(value = sliderPosition, onValueChange = onPositionChange, valueRange = 20f..40f)
}
```

- `StateExample`의 `FunctionA()` → `FunctionB(switchState, onSwitchChange)` 역시 동일한 단방향 데이터 흐름(UDF: State는 아래로, Event는 위로)을 보여줍니다.

---

## 2. Slot API 패턴 (`SlotApiDemo`)

Slot API는 Composable이 **특정 영역에 어떤 UI가 들어갈지 고정하지 않고 `content: @Composable () -> Unit` 람다(슬롯)로 비워 두는 패턴**입니다.
- 대표적으로 `Scaffold`, `TopAppBar`, `Button` 등이 모두 Slot API로 설계되어 있습니다.
- `ScreenContent(linearSelected, imageSelected, onLinearClick, onTitleClick, titleContent: @Composable () -> Unit)`처럼 UI 뼈대와 실제 들어갈 콘텐츠를 분리하면, 같은 레이아웃 껍데기에 체크박스·이미지·텍스트 등을 자유롭게 교체해 넣을 수 있습니다.

---

## 3. `CompositionLocal` (`CompLocalDemo`)

트리가 깊을 때(`Composable1` → `Composable2` → ... → `Composable7`) 모든 중간 함수에 파라미터를 일일이 넘기지 않고(Prop Drilling 방지) 암묵적으로 값을 내려보내는 메커니즘입니다.
- `staticCompositionLocalOf { ... }`: 거의 바뀌지 않는 값(예: 테마 컬러, `LocalContext`)에 사용. 값이 바뀌면 하위 전체가 리컴포지션됩니다.
- `compositionLocalOf { ... }`: 자주 바뀔 수 있는 값에 사용. 실제로 `LocalColor.current`를 읽는 Composable만 선택적으로 리컴포지션됩니다.
- 제공은 `CompositionLocalProvider(LocalColor provides Color.Red) { ... }` 블록으로 감싸서 수행합니다.
- **실무 팁**: 편리하지만 데이터 흐름이 암묵적이 되어 추적이 어려워지므로, 테마·로케일·전역 로거 등 **진짜 전역적인 컨텍스트**에만 제한적으로 쓰는 것이 좋습니다.

---

## 4. `MaterialTheme`과 다크 모드 (`ThemeDemo`)

`MaterialTheme`은 `colors`(M3에서는 `colorScheme`), `typography`, `shapes`를 `CompositionLocal`로 하위 트리에 공급합니다.
- `isSystemInDarkTheme()`으로 시스템 다크 모드를 감지해 `DarkColorPalette` / `LightColorPalette`를 분기합니다.
- 개별 색상을 하드코딩하지 않고 `MaterialTheme.colors.primary`처럼 참조하면 다크/라이트 테마 전환이 자동으로 동작합니다.

---

## 5. `Modifier` 체이닝 순서 (`ModifierDemo`)

`Modifier`는 **선언 순서가 곧 적용 순서**입니다.
```kotlin
Modifier
    .padding(all = 10.dp)       // 1. 바깥 여백
    .border(2.dp, Color.Black)  // 2. 테두리
    .padding(all = 10.dp)       // 3. 안쪽 여백
    .clip(RoundedCornerShape(16.dp))
```
- `padding` → `background` 순이면 배경 바깥에 여백이 생기고, `background` → `padding` 순이면 배경 안쪽에 여백이 생깁니다.
- 커스텀 Composable을 만들 때는 항상 `modifier: Modifier = Modifier`를 첫 번째 선택 파라미터로 두고 루트 레이아웃에 전달하는 것이 Compose API 가이드라인입니다.
