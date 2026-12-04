# TDD (Test-Driven Development By Example) — 다중 통화(Money) 예제

## 한눈에 보기
Kent Beck의 저서 *Test-Driven Development By Example* 1부 **다중 통화(Multi-Currency Money)** 실습 코드입니다.
단순한 덧셈·곱셈에서 시작해 **Red → Green → Refactor** 사이클을 반복하면서, 서로 다른 통화(`USD`, `CHF`)를 환율에 따라 환산·합산할 수 있는 **합성 패턴(Composite Pattern) + 인터프리터 구조**로 진화하는 과정을 보여줍니다.

---

## 설계 구조 (개발자 관점 핵심)
1. **값 객체(Value Object)로서의 `Money`**:
   - `times()`, `plus()` 등이 기존 객체를 변경(mutate)하지 않고 항상 새 `Money`나 `Sum`을 반환합니다(불변성).
   - `equals()`는 금액(`amount`)과 통화(`currency`)가 모두 같을 때만 참입니다.
2. **`Expression` 인터페이스와 `Sum` (Composite 패턴)**:
   - 단일 통화(`Money`)와 두 식의 합(`Sum`)을 모두 `Expression`으로 추상화해, `fiveBucks.plus(tenFrancs).times(2)`처럼 **다형적(polymorphic) 연산 조합**이 가능합니다.
3. **`Bank`와 `Pair`를 통한 환율 환산(`reduce`)**:
   - 연산 시점(`plus`)에는 환율을 적용하지 않고 `Sum` 트리로 표현식만 보존하다가, 최종적으로 `bank.reduce(expression, "USD")`를 호출할 때 환율을 조회해 단일 통화 `Money`로 축약합니다.
   - `Bank`는 `Hashtable<Pair, Integer>`로 `(from, to) -> rate` 환율표를 관리합니다. (동일 통화면 환율 `1` 반환)

---

## 핵심 코드

### `Expression.java`
```java
public interface Expression {
    Money reduce(Bank bank, String to);
    Expression plus(Expression addend);
    Expression times(int multiplier);
}
```

### `Money.java`
```java
class Money implements Expression {
    protected int amount;
    protected String currency;

    public Money(int amount, String currency) {
        this.amount = amount;
        this.currency = currency;
    }

    public Expression times(int multiplier) {
        return new Money(amount * multiplier, currency);
    }

    public Expression plus(Expression addend) {
        return new Sum(this, addend);
    }

    String currency() { return currency; }

    static Money dollar(int amount) { return new Money(amount, "USD"); }
    static Money franc(int amount) { return new Money(amount, "CHF"); }

    @Override
    public boolean equals(Object obj) {
        Money money = (Money) obj;
        return amount == money.amount && currency().equals(money.currency());
    }

    public Money reduce(Bank bank, String to) {
        int rate = bank.rate(currency, to);
        return new Money(amount / rate, to);
    }
}
```

### `Sum.java` & `Bank.java` & `Pair.java`
```java
public class Sum implements Expression {
    Expression augend;
    Expression addend;

    public Sum(Expression augend, Expression addend) {
        this.augend = augend;
        this.addend = addend;
    }

    public Money reduce(Bank bank, String to) {
        int amount = augend.reduce(bank, to).amount
                + addend.reduce(bank, to).amount;
        return new Money(amount, to);
    }

    public Expression plus(Expression addend) {
        return new Sum(this, addend);
    }

    public Expression times(int multiplier) {
        return new Sum(augend.times(multiplier), addend.times(multiplier));
    }
}
```

```java
public class Bank {
    private Hashtable rates = new Hashtable();

    Money reduce(Expression source, String to) {
        return source.reduce(this, to);
    }

    int rate(String from, String to) {
        if (from.equals(to)) return 1;
        Integer rate = (Integer) rates.get(new Pair(from, to));
        return rate.intValue();
    }

    public void addRate(String from, String to, int rate) {
        rates.put(new Pair(from, to), new Integer(rate));
    }
}
```

---

## 단위 테스트 (`MoneyTest.java` 주요 검증 항목)
- `testMultiplication`, `testEquality`, `testCurrency`: 값 객체 불변성·동등성·통화 구분
- `testReduceMoneyDifferentCurrency`: `2 CHF` → `1 USD` 환율 환산 검증
- `testMixedAddition`: `$5 + 10 CHF = $10` (2:1 환율 기준)
- `testSumPlusMoney`, `testSumTimes`: `Sum`의 `plus()`, `times()` 재귀 연산 검증

*(참고: `Pair.hashCode()`가 임시로 `0`을 반환하도록 되어 있는데, 실무에서는 `Objects.hash(from, to)`를 사용해야 `HashMap`/`Hashtable` 성능 저하를 막을 수 있습니다.)*
