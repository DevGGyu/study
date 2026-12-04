# RecyclerView Sticky Header (`RecyclerView.ItemDecoration`)

## 한눈에 보기
`RecyclerView`에서 스크롤할 때 **현재 섹션의 헤더 뷰가 화면 상단에 고정(Sticky)되어 있다가, 다음 섹션 헤더가 올라오면 자연스럽게 밀려 올라가는(Push-up)** 효과를 `RecyclerView.ItemDecoration`으로 구현한 예제입니다.

---

## 동작 원리 (개발자 관점 핵심)
`ItemDecoration.onDrawOver()`는 `RecyclerView`의 모든 아이템 뷰가 그려진 **이후(최상단 레이어)**에 호출됩니다.

1. **현재 최상단 아이템 확인**: `parent.getChildAt(0)`의 어댑터 포지션을 구해, 이 포지션이 속한 섹션의 헤더 뷰(`currentHeader`)를 가져옵니다.
2. **오프스크린 측정(`fixLayoutSize`)**: `ItemDecoration`이 직접 그리는 뷰는 `RecyclerView` 레이아웃 트리에 붙어 있지 않으므로, `View.measure()`와 `View.layout()`을 수동 호출해 크기를 확정해야 합니다.
3. **밀어 올림 여부 판별(`getChildInContact`)**: `currentHeader.bottom` 위치에 맞닿아 있는 자식 뷰(`childInContact`)를 찾습니다.
   - 그 자식 뷰가 **다음 섹션 헤더(`isHeader == true`)**라면, `Canvas.translate(0f, nextHeader.top - currentHeader.height)`로 현재 헤더를 위로 밀어 올립니다(`moveHeader`).
   - 일반 아이템이라면 `(0, 0)` 위치에 고정해서 그립니다(`drawHeader`).

---

## 핵심 코드

### `StickyHeaderItemDecoration.kt`
```kotlin
class StickyHeaderItemDecoration(
    private val sectionCallback: SectionCallback
) : RecyclerView.ItemDecoration() {

    override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        super.onDrawOver(c, parent, state)

        val topChild = parent.getChildAt(0) ?: return
        val topChildPosition = parent.getChildAdapterPosition(topChild)
        if (topChildPosition == RecyclerView.NO_POSITION) return

        val currentHeader: View = sectionCallback.getHeaderLayoutView(parent, topChildPosition) ?: return
        fixLayoutSize(parent, currentHeader, topChild.measuredHeight)

        val contactPoint = currentHeader.bottom
        val childInContact: View = getChildInContact(parent, contactPoint) ?: return
        val childAdapterPosition = parent.getChildAdapterPosition(childInContact)
        if (childAdapterPosition == -1) return

        when {
            sectionCallback.isHeader(childAdapterPosition) ->
                moveHeader(c, currentHeader, childInContact)
            else ->
                drawHeader(c, currentHeader)
        }
    }

    private fun getChildInContact(parent: RecyclerView, contactPoint: Int): View? {
        for (i in 0 until parent.childCount) {
            val child = parent.getChildAt(i)
            if (child.bottom > contactPoint && child.top <= contactPoint) {
                return child
            }
        }
        return null
    }

    private fun moveHeader(c: Canvas, currentHeader: View, nextHeader: View) {
        c.save()
        c.translate(0f, nextHeader.top - currentHeader.height.toFloat())
        currentHeader.draw(c)
        c.restore()
    }

    private fun drawHeader(c: Canvas, header: View) {
        c.save()
        c.translate(0f, 0f)
        header.draw(c)
        c.restore()
    }

    private fun fixLayoutSize(parent: ViewGroup, view: View, height: Int) {
        val widthSpec = View.MeasureSpec.makeMeasureSpec(parent.width, View.MeasureSpec.EXACTLY)
        val heightSpec = View.MeasureSpec.makeMeasureSpec(parent.height, View.MeasureSpec.EXACTLY)
        val childWidth = ViewGroup.getChildMeasureSpec(
            widthSpec,
            parent.paddingLeft + parent.paddingRight,
            view.layoutParams.width
        )
        val childHeight = ViewGroup.getChildMeasureSpec(
            heightSpec,
            parent.paddingTop + parent.paddingBottom,
            height
        )
        view.measure(childWidth, childHeight)
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)
    }

    interface SectionCallback {
        fun isHeader(position: Int): Boolean
        fun getHeaderLayoutView(list: RecyclerView, position: Int): View?
    }
}
```

### 실무 참고 사항
- `onDrawOver`는 스크롤 프레임마다 호출되므로, `getHeaderLayoutView()` 안에서 매번 `LayoutInflater.inflate()`를 새로 호출하면 GC/성능 부담이 생길 수 있습니다. 실제 서비스에서는 헤더 뷰를 캐싱하거나 `ConcatAdapter` / Jetpack Compose `stickyHeader`를 쓰는 편이 훨씬 깔끔합니다.
- `ItemDecoration`으로 그린 헤더는 실제 뷰 트리에 있지 않아 클릭 이벤트가 바로 먹지 않으므로, 터치 처리가 필요하면 `RecyclerView.OnItemTouchListener`를 추가로 연결해야 합니다.
