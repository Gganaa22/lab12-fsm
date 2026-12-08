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

## Хэсэг C: Мини bounded model checker

`src/test/java/mn/edu/must/sqat/ExplorerTest.java` нь JUnit тест хэлбэртэй checker. Events: insertCoin, ejectCoin, turnCrank, refill(2). Гүнийг 0-ээс 5 хүртэл өсгөж (iterative deepening) хайсан, эхний бохь 0, 1, 3. Дараалал бүр дээр шинэ `GumballMachine` үүсгэж, event-үүдийг гүйцэтгээд I1, I2, I3 инвариантыг шалгасан. Зөрчил олдсон ч хайлтыг зогсоогоогүй.

`results/checker-bug.txt`:

```
Шалгасан дарааллын нийт тоо: 4095
Зөрчилтэй дарааллын тоо: 196
ХАМГИЙН БОГИНО СӨРӨГ ЖИШЭЭ: эхний бохь=1, дараалал=[INSERT_COIN, TURN_CRANK], зөрчигдсөн инвариант=I3 (төлөв=SOLD_OUT, gumballs=0, hasCoin=true)
```

Нийт 4095 = 1365 дараалал (гүн 0..5, хоосон дарааллыг оруулсан) × 3 эхлэл. Хоосон дарааллыг оруулахгүй бол 4092. Тест `BUILD FAILURE`-ээр унасан.

### Хамгийн богино сөрөг жишээ

Эхний бохь = 1, дараалал = `insertCoin → turnCrank` (2 алхам). Эцэст машин `SOLD_OUT` төлөвт, `gumballs == 0` (I2 биелнэ), харин `hasCoin == true` байна. I3 ёсоор `hasCoin == true` нь зөвхөн `READY` төлөвт л үнэн байх ёстой тул I3 зөрчигдсөн.

### Хэсэг B яагаад үүнийг алдсан бэ?

Энэ дарааллыг Хэсэг B-ийн `ready_turnCrank_gumballsEquals1_goesSoldOut` тест яг давтаж байна (эхний бохь 1, insertCoin, turnCrank). Гэвч тест нь зөвхөн `turnCrank()`-ийн буцаах утга, `getState()`, `getGumballs()`, `getDispensed()`-ийг assert хийсэн. `hasCoin()`-ийг энэ тест ч, Хэсэг B-ийн 16 тестийн аль ч нь assert хийгээгүй.. Тиймээс шилжилт нь зөв төлөвт хүрсэн ч `hasCoin` талбарын буруу утга тестэд харагдаагүй. 100% шилжилтийн хамралт нь шилжилт бүрийг дуудсан гэсэн үг боловч, шилжилтийн дараа **бүх инвариант** биелж байгааг шалгасан гэсэн үг биш. Харин checker нь дараалал бүрийн төгсгөлд I1–I3-ыг тестийн зохиогчийн сонголтоос үл хамааран автоматаар шалгадаг тул энэ зөрчлийг илрүүлсэн.


## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

### Алдаа
Сөрөг жишээ: new GumballMachine(1) → insertCoin → turnCrank. `turnCrank()` дотор `hasCoin = false` мөр зөвхөн `gumballs > 0` салаанд байсан тул сүүлийн бохь гарах үед (`else`, SOLD_OUT) `hasCoin` нь `true` хэвээр үлдэж I3 зөрчигдсөн. Өөрөөр хэлбэл `hasCoin` талбар SOLD_OUT руу шилжих замд "мартагдсан".

### D1: Регресс тест (улаан)
`GumballMachineTest.regression_lastGumballSold_soldOutHasNoCoin` нэмсэн. Засвартай өмнө `results/mvn-test-regression-red.txt`: Tests run: 17, Failures: 1 (`assertFalse(m.hasCoin())`: expected false but was true), BUILD FAILURE.

### D2: Засвар
```diff
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

Засварын дараа:
- `results/checker-clean.txt`: шалгасан дарааллын нийт тоо 4095, зөрчилтэй 0 («Гүн 5 хүртэл зөрчилгүй»), BUILD SUCCESS
- `results/mvn-test-final.txt`: Tests run: 18, Failures: 0, Errors: 0, BUILD SUCCESS (регресс тест ногоон болсон)

### «Гүн 5-д зөрчилгүй» нь баталгаа мөн үү?
Үгүй, энэ нь «алдаагүй» гэсэн баталгаа биш. Checker нь зөвхөн хязгаарлагдмал орон зайг шалгасан: 4 төрлийн event, `refill`-ийн ганц утга (n = 2), эхний бохь 0/1/3, дарааллын урт ≤ 5 (нийт 4095 гүйцэтгэл). Гүн 6 ба түүнээс дээш урттай дарааллын алдаа, `refill`-ийн бусад утга (том n, n ≤ 0), эхний бохь 2 эсвэл 100 гэх мэт тохиолдлууд шалгагдаагүй. Мөн зөвхөн I1–I3 инвариантыг шалгасан тул эдгээрт ороогүй шинж чанар (жишээ нь `dispensed`-ийн зөв байдал) алдаатай байсан ч checker олохгүй. Иймээс «гүн 5-д зөрчилгүй» нь зөвхөн «энэ хязгаарт сөрөг жишээ олдсонгүй» гэсэн үг.

## Дүгнэлт
Загвараас (FSM диаграмм) шилжилтийн хамралттай тест гаргах нь спецификацтай шууд холбогдсон, хэмжигдэхүйц хамралт (13 шилжилт + 2 эхлэл) өгсөн ба 16 тест бүгд ногоон болсон. Гэвч шилжилт бүр дээр би зөвхөн state, буцаах утга, gumballs, dispensed-ийг assert хийсэн тул `hasCoin` талбарт нуугдсан алдааг тэдгээр тест барьж чадаагүй, өөрөөр хэлбэл 100% хамралт нь алдаагүй гэсэн үг биш юм. Харин инвариант шалгалт нь тестийн зохиогчийн сонголтоос үл хамааран дараалал бүрийн төгсгөлд I1–I3-ыг автоматаар шалгаж, 4095 гүйцэтгэлийн 196-д нь зөрчил олж, `insertCoin → turnCrank` гэсэн 2 алхамтай хамгийн богино сөрөг жишээг гаргасан. Тиймээс загвараас тест нь «шилжилт бүр спецификацийн дагуу ажиллаж байна уу» гэсэн асуултад, инвариант шалгалт нь «ямар ч дарааллын дараа машин зөв төлөвт байна уу» гэсэн асуултад хариулдаг бөгөөд хоёр нь бие биенээ нөхдөг. Регресс тест улаан → засвар → ногоон гэсэн дараалал нь олдсон алдаа дахин гарахгүй байх хамгаалалт болсон. Миний 30 орчим мөр Java checker нь гараар бичсэн дарааллын үүсгэлттэй, гүн 5 ба 4 event-ээр хязгаарлагдсан, зөвхөн safety шинж чанар шалгадаг. TLA+ (TLC model checker) зэрэг багаж нь яг энэ Хэсэг C-г «том» болгодог: төлөвийн орон зайг давхардалгүйгээр бүрэн хайж, олон процесс/зэрэгцээ ажиллагааны хоорондын харилцан үйлдлийг, мөн liveness шинж чанарыг (жишээ нь «зоос хийсэн бол эцэст нь бохь гарна») шалгаж, сөрөг жишээг автоматаар гаргадаг. Хэмжээ нэмэгдэхэд (олон машин, том тоо) гараар бичсэн хайлт дэлбэрэх тул ийм багаж хэрэгтэй болно.