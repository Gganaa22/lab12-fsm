# Лаборатори №12: Загварт суурилсан тест ба мини model checker

- Овог нэр: Д.Гантогтох
- Оюутны код: B242270139

## Орчин

```
java version "25.0.2" 2026-01-20 LTS
Java(TM) SE Runtime Environment (build 25.0.2+10-LTS-69)
Java HotSpot(TM) 64-Bit Server VM (build 25.0.2+10-LTS-69, mixed mode, sharing)
```

```
Apache Maven 3.9.12 (848fbb4bf2d427b72bdb2471c22fced7ebd9a7a1)
Maven home: C:\Program Files\apache-maven-3.9.12
Java version: 25.0.2, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-25.0.2
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## Хэсэг A: Бохь зарагч машины FSM

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n>0) / gumballs += n (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана (true)
    READY --> READY : refill(n>0) / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n>0) / gumballs += n (true)
```

Тэмдэглэл: `refill(n <= 0)` нь бүх төлөвт үл тоомсорлогдож `false` буцаана, төлөв өөрчлөгдөхгүй.

## Хэсэг B: Шилжилтийн хүснэгт ба тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| S1 | [*] | new(n) | n > 0 | IDLE | init_positiveGumballs_goesIdle |
| S2 | [*] | new(n) | n == 0 | SOLD_OUT | init_zeroGumballs_goesSoldOut |
| 1 | IDLE | insertCoin | — | READY | idle_insertCoin_goesReady |
| 2 | IDLE | ejectCoin | — | IDLE | idle_ejectCoin_ignored |
| 3 | IDLE | turnCrank | — | IDLE | idle_turnCrank_ignored |
| 4 | IDLE | refill(n>0) | — | IDLE | idle_refill_addsGumballsStaysIdle |
| 5 | READY | insertCoin | — | READY | ready_insertCoin_ignoredStaysReady |
| 6 | READY | ejectCoin | — | IDLE | ready_ejectCoin_goesIdle |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | ready_turnCrank_gumballsGreaterThan1_goesIdle |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | ready_turnCrank_gumballsEquals1_goesSoldOut |
| 9 | READY | refill(n>0) | — | READY | ready_refill_addsGumballsStaysReady |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT | soldOut_insertCoin_ignored |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | soldOut_ejectCoin_ignored |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT | soldOut_turnCrank_ignored |
| 13 | SOLD_OUT | refill(n>0) | — | IDLE | soldOut_refill_goesIdle |
| — | дурын | refill(n<=0) | n <= 0 | өөрчлөгдөхгүй | any_refillNonPositive_ignored |

### Тестүүд юуг БАТАЛЖ байна, юуг БАТАЛЖ ЧАДАХГҮЙ вэ

`results/mvn-test-B.txt`: Tests run: 16, Failures: 0, Errors: 0, Skipped: 0 (BUILD SUCCESS).

Бүх тест ногоон байгаа нь спецификацийн шилжилт бүр (13 шилжилт + 2 эхлэл + refill(n<=0)) богино бэлтгэлтэй, тусдаа нэг дуудалтаар зөв очих төлөв, буцаах утга, үлдэгдэл, dispensed өгч байгааг баталж байна, өөрөөр хэлбэл шилжилтийн 100% хамралт.
Харин тест нь миний сонгосон цөөн тооны эхлэл (n = 0, 1, 2, 3) болон нэг-хоёр алхамтай дараалал дээр, зөвхөн assert-д оруулсан утгуудыг л шалгадаг. Тиймээс урт дараалал дахь хослолуудад инвариант I1–I3 биелэх эсэх, assert-д ороогүй талбаруудын төлөв зөв эсэхийг баталж чадахгүй. 100% хамралт нь "алдаагүй" гэсэн үг биш.
