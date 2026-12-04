# Jetpack Compose 05: Navigation과 BottomNavigationBar

`NavigationDemo`, `BottomBarDemo` 예제를 정리한 문서입니다.

---

## 1. 기본 화면 이동과 인자 전달 (`NavigationDemo`)

Jetpack Navigation Compose는 `NavHostController`와 `NavHost`로 화면 그래프를 선언형으로 정의합니다.

- **라우트 정의 (`NavRoutes.kt`)**: `sealed class NavRoutes(val route: String)`로 `Home`, `Welcome`, `Profile` 라우트를 타입 안전하게 관리합니다.
- **인자 전달**:
  ```kotlin
  NavHost(navController = navController, startDestination = NavRoutes.Home.route) {
      composable(NavRoutes.Home.route) { Home(navController) }
      composable(NavRoutes.Welcome.route + "/{userName}") { backStackEntry ->
          val userName = backStackEntry.arguments?.getString("userName")
          Welcome(navController = navController, userName = userName)
      }
      composable(NavRoutes.Profile.route) { Profile() }
  }
  ```
- **백스택 정리 (`popUpTo`)**: `Profile`로 이동할 때 `navController.navigate(NavRoutes.Profile.route) { popUpTo(NavRoutes.Home.route) }`를 설정해 중간 `Welcome` 화면을 백스택에서 제거할 수 있습니다.

---

## 2. 하단 탭 네비게이션 (`BottomBarDemo`)

`Scaffold(bottomBar = { BottomNavigationBar(navController) })` 구조로 하단 탭 바를 구성합니다.

- **탭 아이템 모델 (`BarItem.kt`, `NavBarItems.kt`)**: `BarItem(title, image: ImageVector, route)` 리스트로 탭 구성을 데이터화합니다.
- **현재 라우트 추적**:
  ```kotlin
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route
  ```
- **탭 전환 표준 옵션**:
  ```kotlin
  navController.navigate(navItem.route) {
      popUpTo(navController.graph.findStartDestination().id) {
          saveState = true
      }
      launchSingleTop = true
      restoreState = true
  }
  ```
  - `launchSingleTop = true`: 같은 탭을 여러 번 눌러도 화면이 중복 쌓이지 않게 합니다.
  - `saveState` / `restoreState`: 탭을 오갈 때 각 탭의 스크롤 위치나 상태를 보존합니다.
  - **최신 Compose 참고**: Navigation 2.8.0+부터는 문자열 라우트 대신 `@Serializable` data class/object 기반의 **Type-Safe Navigation**을 권장합니다.
