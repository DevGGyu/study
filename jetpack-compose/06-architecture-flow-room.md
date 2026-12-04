# Jetpack Compose 06: ViewModel, Flow, SharedFlow, Room 아키텍처

`ViewModelDemo`, `FlowDemo`, `SharedFlowDemo`, `RoomDemo` 예제를 정리한 문서입니다.

---

## 1. ViewModel + Compose 상태 연동 (`ViewModelDemo`)

`DemoViewModel`은 `ViewModel()`을 상속해 화면 회전(Configuration Change)에도 살아남는 UI 상태(`isFahrenheit`, `result`)를 보유합니다.
- Compose에서는 `viewModel()` 함수로 `ViewModel` 인스턴스를 얻고, `DemoViewModel.result` 같은 `mutableStateOf`를 직접 구독하거나 `LiveData.observeAsState()` / `StateFlow.collectAsStateWithLifecycle()`로 관찰합니다.
- 비즈니스 로직(화씨↔섭씨 변환 `convertTemp`)은 `ViewModel`에 두고, `MainScreen` Composable은 상태와 이벤트 람다만 받아 그리는 역할에 집중합니다.

---

## 2. Cold Flow vs Hot SharedFlow (`FlowDemo`, `SharedFlowDemo`)

| 구분 | `Flow` (`FlowDemo`) | `SharedFlow` (`SharedFlowDemo`) |
| --- | --- | --- |
| 특성 | **Cold Stream**: `collect`가 시작될 때마다 새로 발행 | **Hot Stream**: 구독자 유무와 무관하게 이벤트 브로드캐스트 |
| Compose 구독 | `flow.collectAsState(initial = ...)` | `LaunchedEffect(Unit) { sharedFlow.collect { ... } }` |
| 주된 용도 | DB 쿼리, 단발성 비동기 스트림, 연산자(`map`, `filter`, `buffer`) 조합 | 일회성 UI 이벤트(Toast, Snackbar, Navigation 트리거) |

- `FlowDemo`: `DemoViewModel`에서 `flow { ... }`로 1초마다 값을 방출하고 `.map`, `.filter` 등을 거쳐 `collectAsState`로 UI에 표시합니다.
- `SharedFlowDemo`: `MutableSharedFlow<Int>()`를 `asSharedFlow()`로 노출하고, Compose 쪽에서는 `LaunchedEffect` 안에서 `sharedFlow.collect`로 이벤트를 받아 리스트에 누적합니다.
- **실무 팁**: UI 상태(State)는 `StateFlow` + `collectAsStateWithLifecycle()`로, 일회성 이벤트는 `SharedFlow` 또는 `Channel`로 분리하는 것이 현재 Android 권장 아키텍처입니다.

---

## 3. Room + Repository + ViewModel + Compose (`RoomDemo`)

전형적인 Android 로컬 DB 계층 구조(AAC 권장 아키텍처)를 Compose에 연결한 완성형 예제입니다.

```
MainScreen (Compose UI)
   ↓ 이벤트 호출 / LiveData.observeAsState() 구독
MainViewModel (viewModelScope 코루틴)
   ↓
ProductRepository (데이터 소스 추상화)
   ↓
ProductDao (@Insert, @Query, @Delete)
   ↓
ProductRoomDatabase (RoomDatabase 싱글턴)
```

- **`Product.kt`**: `@Entity(tableName = "products")` 테이블 정의 (`id`, `productName`, `quantity`)
- **`ProductDao.kt`**: `insertProduct`, `findProduct`, `deleteProduct`, `getAllProducts(): LiveData<List<Product>>`
- **`ProductRoomDatabase.kt`**: `@Database(entities = [Product::class], version = 1)` + `synchronized` 싱글턴 `getInstance(context)`
- **`MainViewModelFactory.kt`**: `Application` 인자를 `MainViewModel`에 주입하기 위한 `ViewModelProvider.Factory` 구현
- **실무 팁**: 규모가 커지면 `MainViewModelFactory`를 수동 작성하는 대신 **Hilt**(`@HiltViewModel`)로 의존성 주입을 자동화하고, `Dao` 반환 타입도 `LiveData` 대신 `Flow<List<Product>>`를 사용하는 것이 좋습니다.
