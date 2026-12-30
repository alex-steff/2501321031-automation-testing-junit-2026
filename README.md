# ***Основи на Unit тестването и въведение в Maven***

## Въведение

В това repository може да откриете материали от курса **„Автоматизирано тестване на уеб приложения с Java“**. 
Документът представлява практическо ръководство, чиято цел е да въведе основните концепции на Unit тестването
и тяхното приложение в реални Java проекти. Материалите комбинират теория, примери с код и добри практики
за създаване на надеждни и лесни за поддръжка автоматизирани тестове.

В съдържанието са разгледани ключови понятия като System Under Test (SUT), структурата на Unit тестовете
и разликите между Unit и Integration тестове, както и кога е подходящо използването на всеки от тези подходи.
Представено е въведение в Maven, включващо структура на проекта, управление на зависимости и основни елементи
на **`pom.xml`**.

Във втората част са разгледани библиотеката **AssertJ** за четими проверки и **Mockito** за тестване на един клас
в изолация от зависимостите му чрез test doubles (mock и spy обекти).

Третата част е посветена на **интеграционните тестове през уеб слоя**: основи на HTTP, REST и JSON,
Spring Boot, документиране на API със Swagger и автоматизирани тестове с **`MockMvcTester`**,
`@DirtiesContext` и `@MockitoBean`.

### Съдържание:

- [System Under Test (SUT)](#-какво-е-system-under-test-sut-)
- [Структура на Unit тест](#-структура-на-unit-тест)
- [Unit vs Integration тестове](#-unit-vs-integration)
- [Структура на Maven проект](#-структурата-на-eдин-maven-проект)
- [Maven конфигурация и структура на `pom.xml`](#-maven-конфигурация)
- [JUnit 5](#-junit-5)
  - **[Анотации](#junit-5-annotations)**
  	- **[1. `@Test`](#junit-5-test)**
  	- **[2. `@DisplayName`](#junit-5-display-name)**
  	- **[3. `@TestInstance`](#junit-5-test-instance)**
  	- **[4. `@BeforeAll`](#junit-5-before-all)**
  	- **[5. `@BeforeEach`](#junit-5-before-each)**
  	- **[6. `@AfterEach`](#junit-5-after-each)**
  	- **[7. `@AfterAll`](#junit-5-after-all)**
  	- **[8. `@ParameterizedTest`](#junit-5-param-test)**
     - **[9. `@Nested`](#junit-5-nested)**
- [AssertJ](#assertj)
  - **[1. Защо AssertJ](#assertj-why)**
  - **[2. Добавяне в `pom.xml`](#assertj-maven)**
  - **[3. Структура на една проверка](#assertj-structure)**
  - **[4. Числа и `BigDecimal`](#assertj-numbers)**
  - **[5. Колекции](#assertj-collections)**
  - **[6. Изключения](#assertj-exceptions)**
  - **[7. Често срещани грешки](#assertj-pitfalls)**
- [Test Doubles](#test-doubles)
- [Mockito](#mockito)
  - **[1. Добавяне в `pom.xml`](#mockito-maven)**
  - **[2. Създаване на mock обекти](#mockito-mock)**
  - **[3. Задаване на поведение (stub-ване)](#mockito-stubbing)**
  - **[4. Проверка на извиквания с `verify`](#mockito-verify)**
  - **[5. Argument matchers](#mockito-matchers)**
  - **[6. `@InjectMocks`](#mockito-inject-mocks)**
  - **[7. Spy обекти](#mockito-spy)**
  - **[8. Често срещани грешки](#mockito-pitfalls)**
- [Интеграционни тестове](#integration)
  - **[1. Кога mock-ът лъже](#integration-mock-lies)**
  - **[2. Нива на тестовете](#integration-levels)**
  - **[3. Грешки, които unit тестовете не откриват](#integration-web-layer)**
- [Основи на уеб: HTTP, JSON, REST](#web)
  - **[1. Адресът (URL)](#web-url)**
  - **[2. Клиент и сървър](#web-client-server)**
  - **[3. HTTP заявка и отговор](#web-http)**
  - **[4. HTTP методи](#web-methods)**
  - **[5. Статус кодове](#web-status-codes)**
  - **[6. Header-и](#web-headers)**
  - **[7. JSON и JsonPath](#web-json)**
  - **[8. REST](#web-rest)**
- [Spring Boot в ModelRent](#spring)
  - **[1. Пътят на една заявка](#spring-request-path)**
  - **[2. `ApiExceptionHandler`](#spring-exception-handler)**
  - **[3. JSON ↔ Java и DTO](#spring-dto)**
- [Swagger и OpenAPI](#swagger)
- [MockMvcTester](#mockmvc)
  - **[1. Добавяне в `pom.xml`](#mockmvc-maven)**
  - **[2. Вдигане на приложението в теста](#mockmvc-setup)**
  - **[3. GET заявка](#mockmvc-get)**
  - **[4. POST с тяло и `.exchange()`](#mockmvc-post)**
  - **[5. `BigDecimal` в JSON](#mockmvc-bigdecimal)**
  - **[6. Сценарий от няколко заявки](#mockmvc-scenario)**
  - **[7. Основни методи на `MockMvcTester`](#mockmvc-reference)**
- [Състояние между тестовете: `@DirtiesContext`](#dirties-context)
- [`@MockitoBean`: подмяна на външните системи](#mockito-bean)
- [Често срещани грешки при интеграционните тестове](#integration-pitfalls)
- [Изпълнение на JUnit тест](#-изпълнение-на-junit-тест)

---

## 1. Какво е System Under Test (SUT) ? 

**System Under Test** е обектът, класът или компонентът, който е директен фокус на даден тест, 
с други думи – това е отговорът на въпроса „какво точно тестваме“. Всеки тест трябва да има ясно дефиниран SUT, 
тъй като това улеснява разбирането на целта на теста и позволява по-лесно категоризиране на тестовете
според тяхното ниво – тестове на метод, клас, компонент или цяла система.

 - Накратко трябва да си отговорим на въпроса **„Какво точно тестваме“**?

>Например, ако имаме тестов клас `UserTest.java`, неговият System Under Test ще
>бъде класът `User.java`, тъй като именно неговото поведение се проверява в тестовете. 


## 2. Структура на Unit тест 
Най-често използваната и препоръчителна структура за писане на Unit тестове е т.нар. 
**3A (Arrange–Act–Assert)**. Тя разделя теста на ясно разграничени стъпки, което 
прави кода по-четим, по-разбираем и по-лесен за поддръжка.

### **The 3A структура**

#### 1. **`Arrange`**: 
Подготвяне на всички необходими тестови данни, обекти и зависимости, които ще бъдат използвани в теста.
#### 2. **`Act`**: 
Извършване на действието/процеса, който ще се тества.
#### 3. **`Assert`**:
Проверка дали полученият резултат отговаря на очакванията и дали поведението на System Under Test е коректно.

```java
@Test
void shouldAddTwoNumbers() {
  // Arrange
  Calculator calculator = new Calculator();
  int a = 5;
  int b = 3;

  // Act
  int result = calculator.add(a, b);

  // Assert
  assertEquals(8, result);
}
```

## 3. Unit vs Integration

| Unit     | Integration       |
|--------------------|----------------|
| Тест за един клас в изолация | Тестване на взаимодействието между много класове |
| Проверка на алгоритми, помощни функции или методи на класове | Уверяване, че комуникацията между услуги, API-та или слоеве е правилна  |
| Използва mock обекти, stub-ове или фалшиви данни | Може да използва реални или частично симулирани данни и процеси |
| Бързи          | Бавни          |

## 4. Maven проект

Maven е инструмент за управление на проекти и изграждане на софтуер, който се използва най-често за Java проекти.
Използва декларативен стил на описание на проектите в файл наречен pom.xml (от Project Object Model)

### 4.1. Основни функции на Maven:

### Артефакти
Артефакт е изходен файл, създаден в процеса на изграждане (build) на софтуерен проект. Това обикновено е:
- .jar (Java Archive) файл
- .war (Web Application Archive) файл

В Maven, всеки проект се описва чрез уникална комбинация от 3 ключови параметъра,
които заедно дефинират "артефакта" – т.е. какво ще бъде създадено и как ще бъде разпознавано от други проекти и инструменти::
#### 1. `groupId` – Идентификатор на организацията или проекта

- Уникално име, което често следва домейн-обратно-назоваване (например: `org.springframework.boot`, `com.google.guava`, `bg.uni.fmi`)
- Представлява организацията, екипа или автора на проекта
- Помага за разграничаване на вашия проект от други

🔹 **Аналогия**: Името на фирмата или организацията

#### 2. `artifactId` – Име на артефакта (модула, библиотеката или проекта)

- Името на самия артефакт (например: `spring-boot-starter-web`, `guava`, `hangman`)
- Това е името на `.jar`, `.war` или друг файл, който Maven ще генерира
- Уникално в рамките на даден `groupId`

🔹 **Аналогия**: Името на конкретния продукт или проект

#### 3. `version` – Версия на артефакта

- Определя коя версия на артефакта използваме или създаваме (например: `1.0.0`, `3.2.5`, `1.0.0-SNAPSHOT`)
- Версиите помагат за проследяване на промените и поддръжка на различни зависимости

🔸 `-SNAPSHOT` означава, че това е текуща версия в разработка
🔹 **Аналогия**: Версия на продукта – "v1.0", "beta", "final"

---- 

### 4.2. Управление на зависимостите

Повечето проекти използват външни библиотеки, било то за нуждите на компилацията, тестването или по време на изпълнението (run-time).
Тези библиотеки се наричат в Maven зависимости (dependencies). Те се описват в pom.xml-a и изглеждат така.
Maven автоматично изтегля и управлява външни библиотеки и зависимости
(като Spring, JUnit, H2, Hibernate и т.н.), които са необходими за проекта,
от централното Maven хранилище или от други източници.

### 4.3. Как работи Maven:

#### `* Project File (pom.xml)`
Това е основният конфигурационен файл на Maven, който съдържа всички настройки на проекта, включително зависимости, плъгини.

#### `* Хранилища`
Maven изтегля зависимостите от хранилища (repositories), които могат да бъдат локални, централизирани или външни. The Maven Central Repository съдържа хиляди библиотеки и артефакти, които можете да използвате в проектите си.

#### `* Цели и фази`
Maven има набор от "цели" (goals), които определят какви задачи да изпълни по време на build. Тези цели са свързани в "фази" (phases), които изпълняват поредица от стъпки (като компилиране, тестове, packaging и т.н.).

---

### 4.4. Защо да използваме Maven?
- **Управление на зависимости**: Спестява време, като автоматично управлява библиотеките, от които се нуждае проектът.
- **Build Automation**: Улеснява изграждането, тестването и разгръщането на софтуера.
- **Мащабируемост**: Лесно е да се добавят нови зависимости и конфигурации за по-големи проекти.

Maven е изключително популярен в Java екосистемата и е основен инструмент в разработката на Java приложения,
особено за големи проекти или такива, които изискват сложна конфигурация и управление на зависимости.

### 4.5 Структурата на един Maven проект

#### 1. **`pom.xml`**
   - Основният конфигурационен файл за Maven. Съдържа метаинформация за проекта (име, версия и т.н.), зависимости, плъгини и настройки за изграждане.

#### 2. **`src/main/java`**
   - Директорията, която съдържа Java сорс кода на приложението.

#### 3. **`src/main/resources`**
   - Съдържа ресурси като конфигурационни файлове и други
   - Тези ресурси се копират в изходната директория (`target/classes`) по време на изграждането.
  
#### 4. **`src/test/java`**
   - Директория за класове, които съдържат тестовете за приложението (JUnit тестове).
   - Например `UserTest.java` може да съдържа тестове за класa `User.java`.

#### 5. **`src/test/resources`**
   - Съдържа ресурси, необходими при тестването, като тестови данни или конфигурационни файлове за тестове.

#### 6. **`target/`**
   - Създава се автоматично от Maven по време на т.нар build процес.
   - Съдържа компилирани `.class` файлове.
   - Например, `target/classes/` съдържа компилирани класове от `src/main/java`.

## * Maven Конфигурация

Конфигурационният файл `pom.xml` с коментари, обясняващи структурата му:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!-- Root елемент, който определя този файл като Maven POM -->
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <!-- Версия на модела на POM -->
    <modelVersion>4.0.0</modelVersion>

    <!-- Group ID: Уникален идентификатор за проекта -->
    <groupId>pu.fmi</groupId>

    <!-- Artifact ID: Името на артефакта/проекта (например името на JAR файла) -->
    <artifactId>model-rent</artifactId>

    <!-- Version: Версия на артефакта/проекта. SNAPSHOT означава, че версията е в процес на разработка -->
    <version>1.0-SNAPSHOT</version>

    <!-- Name: Име на проекта (По избор) -->
    <name>ModelRent FMI</name>

    <properties>
        <!-- Версия на Java, с която се компилира и на която ще работи кодът (заменя source и target) -->
        <maven.compiler.release>17</maven.compiler.release>
        <!-- Кодиране на файловете, за да се четат правилно български букви -->
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <!-- Собствено свойство: версията на JUnit на едно място. Ползва се по-долу като ${junit.version} -->
        <junit.version>5.14.3</junit.version>
    </properties>

    <!-- Dependency Management: определя версиите на зависимостите, без да ги добавя към проекта -->
    <dependencyManagement>
        <dependencies>
            <!-- JUnit BOM (Bill of Materials): списък с подбрани съвместими версии на всички JUnit модули.
                 Така не пишем версия на всяка JUnit зависимост поотделно. -->
            <dependency>
                <groupId>org.junit</groupId>
                <artifactId>junit-bom</artifactId>
                <version>${junit.version}</version>
                <!-- type pom + scope import: внасяме списъка с версии от BOM-а -->
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <!-- Списък на зависимостите/библиотеките, които проектът изисква -->
    <dependencies>

        <!-- JUnit 5: пълният пакет за писане на unit тестове.
             junit-jupiter = API (@Test, @BeforeEach...) + engine (пуска тестовете)
             + params (@ParameterizedTest). Версията идва от BOM-а по-горе. -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <!-- scope test: библиотеката е нужна само за тестовете и не влиза в готовото приложение -->
            <scope>test</scope>
        </dependency>

    </dependencies>

    <!-- Build: настройки за изграждането на проекта -->
    <build>
        <plugins>
            <!-- Compiler plugin: компилира кода на проекта (src/main/java и src/test/java) -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
            </plugin>

            <!-- Surefire plugin: намира и пуска тестовете при mvn test.
                 Отчетите се записват в target/surefire-reports. -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.5.4</version>
            </plugin>
        </plugins>
    </build>
</project>
```

## 5. JUnit

JUnit 6 е най-новата версия на библиотека за писане и изпълнение на тестове за Java проекти.
Тя позволява писане на unit тестове с анотации като `@Test`, `@BeforeEach`, `@AfterEach` и
`@ParameterizedTest`. JUnit 5 се състои от няколко модула, като основният за писане на
тестове е `junit-jupiter-api`. Тази библиотека е основна за тестване и се използва само
в тестовата фаза (`scope=test`).

<a id="junit-5-annotations"></a>
### Основни Анотации

<a id="junit-5-test"></a>
#### 1. `@Test`
Анотацията `@Test` се използва за означаване на методите, които са тестови случаи. Тестовите методи трябва да бъдат публични, да връщат `void` и да не приемат аргументи.

```java
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import account.User;

public class UserTest {

	@Test
	void testCreateUser() {
		User user = new User("Ivan", "Petrov", "ivan.petrov@email.com");
		assertEquals("Ivan", user.getFirstName());
		assertEquals("Petrov", user.getLastName());
	}
}
```
<a id="junit-5-display-name"></a>
#### 2. `@DisplayName` 
Анотацията @DisplayName позволява да зададете по-разбираемо име на тестовия метод, което да бъде показано в резултатите от тестовете.

<a id="junit-5-test-instance"></a>
#### 3. `@TestInstance` и жизнения цикъл на тест класа

##### Сравнение между стойностите, които може да приема анотацията @TestInstance

| **Характеристика**                   | **`Lifecycle.PER_METHOD` (по подразбиране)**                             | **`Lifecycle.PER_CLASS`**                                        |
|--------------------------------------|---------------------------------------------------------------|-------------------------------------------------------|
| **Създаване на инстанции**           | Създаване на нова инстанция на тестовия клас за всеки тест метод        | Създаване на една инстанция за всички тест методи              |
| **Изолация между тестовете**         | Пълна изолация – всяка инстанция е независима                 | Полетата и състоянието се споделят между тестовете   |
| **`@BeforeAll` и `@AfterAll`**       | Трябва да бъдат `static`         | Могат да бъдат нестатични |
| **Подходящо за**                     | Тестове, които трябва да бъдат изолирани и независими един от друг.      | Тестове, в които искате да има споделяне на състояние между различните тестове |
| **Използване на `@TestInstance`**    | Не е необходимо (по подразбиране)                     |Изрично добавяне на  `@TestInstance(Lifecycle.PER_CLASS)`. |

<a id="junit-5-before-all"></a>
#### 4. `@BeforeAll`:
* изпълнява се преди всички тестове в класа 
* инициализация на глобални ресурси, които са споделени между тестовете

<a id="junit-5-before-each"></a>
#### 5. `@BeforeEach`:
* изпълнява се преди всеки тест

<a id="junit-5-after-each"></a>
#### 6. `@AfterEach`: 
* изпълнява се след всеки тест
* използва се за освобождаване на ресурси

<a id="junit-5-after-all"></a>
#### 7. `@AfterAll`:
* изпълнява след всички тестове в класа

<a id="junit-5-param-test"></a>
#### 8. `@ParameterizedTest`:
Тази анотацията се използва за изпълнение на тест методи с различни входни данни. 
Това позволява един и същ тест да бъде изпълнен многократно с различни стойности, като по този начин може да се провери
поведението на SUT-a при различни сценаии

Начини за предаване на параметри на теста:

##### 8.1 `@ValueSource`:
- тестът ще бъде изпълнен (3 пъти) за всяка стойност
- подаване на масив от различен тип (string, int, double)

```java
@ParameterizedTest
@ValueSource(strings = { "0.95", "1.22", "5.51" })
void testAddExchangeRateFromParams(String exchangeRate) {
	storage.addExchangeRate(
			"TEST_FROM", 
			"TEST_TO", 
			new BigDecimal(exchangeRate)
	);
		
	BigDecimal actualExchangeRate = storage.getExchangeRate("TEST_FROM", "TEST_TO");
	
	assertEquals(new BigDecimal(exchangeRate), actualExchangeRate);
}
```

##### 8.2 `@MethodSource`:
- подаване на данните от static метод, като връща Stream, колекция или масив
- тест метода трябва да приеме същите параметри като типовете, каквито метод-източника връща

```java
@ParameterizedTest
@MethodSource("getParam")
void testAddExchangeRateFromMethod(String param) {
	storage.addExchangeRate(
			"TEST_FROM", 
			"TEST_TO", 
			new BigDecimal(param)
	);
		
	BigDecimal actualExchangeRate = storage.getExchangeRate("TEST_FROM", "TEST_TO");
	
	assertEquals(new BigDecimal(param), actualExchangeRate);
}

static Stream<String> getParam(){
	return Stream.of("0.95", "1.22", "5.51");
}
```

##### 8.3 `@CsvSource`:
Анотацията позволява да подавате тестови данни директно в анотацията в CSV (Comma-Separated Values) формат. 
Използва се за тестове с множество аргументи или различни сценарии.

```java
@ParameterizedTest
@CsvSource({
    "TEST_FROM,        	TEST_TO,	   1.1",
    "CURRENCY_CODE_1,   CURRENCY_CODE_2,   0.2",
    "TEST_TO,         	TEST_FROM, 	   0.9",
    "CURRENCY_CODE_2,   CURRENCY_CODE_1,   2.2",
})
void testAddExchangeRateFromParams(String currencyCodeFrom, String currencyCodeTo, String exchangeRate) {
	storage.addExchangeRate(
			currencyCodeFrom, 
			currencyCodeTo, 
			new BigDecimal(exchangeRate)
	);
	
	BigDecimal actualExchangeRate = storage.getExchangeRate(currencyCodeFrom, currencyCodeTo);
	
	assertEquals(new BigDecimal(exchangeRate), actualExchangeRate);
}
```
<a id="junit-5-nested"></a>
#### 9. `@Nested`
Създаване на вложени тестови класове, организирайки тестовете в йерархия

```java
public class CurrencyFactoryTest {
	
	@Nested
	class CurrencyEUROTest {
	
		@Test 
		void testCreateValidEuro() {
			Currency usd = CurrencyFactory.createEUR();
			assertEquals(usd.getSymbol(), "€");
			assertEquals(usd.getCode(), "EUR");
		}
		
	}
}
```

<a id="assertj"></a>
## 6. AssertJ

AssertJ е библиотека за писане на проверки (assertions), които се четат като изречение на английски.
Тя не замества JUnit: JUnit продължава да намира и пуска тестовете, а AssertJ се използва само в частта **Assert**.

Документация: https://docs.assertj.dev/assertj-core/3.27/

<a id="assertj-why"></a>
### 6.1 Защо AssertJ

Една и съща проверка, написана с JUnit и с AssertJ:

```java
// JUnit
assertEquals(0, new BigDecimal("2.50").compareTo(price));

// AssertJ
assertThat(price).isEqualByComparingTo("2.50");
```

Когато проверката не мине, съобщенията са много различни:

| JUnit | AssertJ |
|-------|---------|
| `expected: <0> but was: <1>` | `expected: 2.50 but was: 2.00 (using compareTo)` |

От съобщението на AssertJ веднага се вижда какво сме очаквали и какво сме получили, без да отваряме кода на теста.

<a id="assertj-maven"></a>
### 6.2 Добавяне в `pom.xml`

```xml
<properties>
    <assertj.version>3.27.7</assertj.version>
</properties>

<dependency>
    <groupId>org.assertj</groupId>
    <artifactId>assertj-core</artifactId>
    <version>${assertj.version}</version>
    <!-- нужна е само за тестовете -->
    <scope>test</scope>
</dependency>
```

Всички методи идват от един клас:

```java
import static org.assertj.core.api.Assertions.*;
```

<a id="assertj-structure"></a>
### 6.3 Структура на една проверка

```java
assertThat(действителна_стойност).проверка(очаквана_стойност);
```

- В `assertThat(...)` винаги стои **действителната** стойност, тази, която е върнал SUT-ът.
- Очакваната стойност се подава на самата проверка.
- Всяка проверка връща същия обект, затова проверките могат да се свързват във **верига**.
- `assertThat` има много overload-и: според типа на аргумента IntelliJ предлага само смислените проверки
  (`assertThat(x).` + `Ctrl + Space`).

```java
@Test
void testFindByNameReturnsTheModel() {
    // Arrange
    ModelRepository modelRepository = new ModelRepository();

    // Act
    AiModel model = modelRepository.findByName("maritsa-small-1");

    // Assert
    assertThat(model).isNotNull();
    assertThat(model.getName())
            .startsWith("maritsa")
            .contains("small")
            .endsWith("-1");
    assertThat(model.getSize()).isEqualTo(ModelSize.SMALL);
    assertThat(model.isBusy()).isFalse();
}
```

Най-използваните проверки според типа:

| Тип | Проверки |
|-----|----------|
| Обекти | `isEqualTo`, `isNotEqualTo`, `isNull`, `isNotNull`, `isSameAs`, `isInstanceOf` |
| Числа | `isPositive`, `isNegative`, `isZero`, `isGreaterThan`, `isLessThan`, `isBetween` |
| Текст | `startsWith`, `endsWith`, `contains`, `containsIgnoringCase`, `isBlank`, `isNotBlank` |
| Boolean | `isTrue`, `isFalse` |
| Колекции | `hasSize`, `isEmpty`, `contains`, `containsExactly`, `extracting`, `filteredOn` |

<a id="assertj-numbers"></a>
### 6.4 Числа и `BigDecimal`

```java
@Test
void testPriceForStudent() {
    // Arrange
    PriceCalculator priceCalculator = new PriceCalculator();
    AiModel medium = new AiModel("trakia-medium-1", ModelSize.MEDIUM, new BigDecimal("0.40"));

    // Act
    BigDecimal price = priceCalculator.calculate(medium, 10_000, Role.STUDENT);

    // Assert
    assertThat(price)
            .isEqualByComparingTo("2.00")
            .isPositive()
            .isGreaterThan(new BigDecimal("1.99"))
            .isBetween(new BigDecimal("1.99"), new BigDecimal("2.01"));
}
```

⚠️ **За пари използвайте `isEqualByComparingTo`, а не `isEqualTo`.**

`BigDecimal.equals` сравнява и **броя на знаците след запетаята** (scale), затова `2.00`, `2.0` и `2` не са равни:

```java
assertThat(price).isEqualTo("2.00");    // минава
assertThat(price).isEqualTo("2.0");     // НЕ минава: друг scale

assertThat(price).isEqualByComparingTo("2.0");  // минава: сравнява само стойността
assertThat(price).isEqualByComparingTo("2");    // минава
```

<a id="assertj-collections"></a>
### 6.5 Колекции

Подавайте на AssertJ **целия списък**, а не `list.size()`. Така при провал съобщението показва и съдържанието му.

```java
@Test
void testFindAllReturnsAllModels() {
    List<AiModel> models = modelRepository.findAll();

    assertThat(models)
            .hasSize(4)
            .extracting(AiModel::getName)
            .containsExactly(
                    "maritsa-small-1",
                    "maritsa-small-2",
                    "trakia-medium-1",
                    "rodopi-large-1"
            );
}
```

- **`extracting`** превръща списъка от обекти в списък от стойности на едно поле.
  С няколко функции и `tuple(...)` може да се проверяват няколко полета наведнъж:

```java
assertThat(models)
        .extracting(AiModel::getName, AiModel::getSize)
        .contains(
                tuple("trakia-medium-1", ModelSize.MEDIUM),
                tuple("rodopi-large-1", ModelSize.LARGE)
        );
```

- **`filteredOn`** оставя само елементите, които отговарят на условие:

```java
assertThat(models)
        .filteredOn(model -> model.getSize() == ModelSize.SMALL)
        .extracting(AiModel::getName)
        .containsExactlyInAnyOrder("maritsa-small-2", "maritsa-small-1");
```

- **`allMatch` / `noneMatch`** проверяват условие за всички елементи:

```java
assertThat(models).noneMatch(AiModel::isBusy);
```

Разлика между `contains` проверките:

| Проверка | Може ли да има и други елементи? | Има ли значение редът? |
|----------|:---:|:---:|
| `contains` | да | не |
| `containsOnly` | не | не |
| `containsExactly` | не | да |
| `containsExactlyInAnyOrder` | не | не |

<a id="assertj-exceptions"></a>
### 6.6 Изключения

С AssertJ проверяваме **типа и съобщението** на изключението в една верига:

```java
@Test
void testWhenModelIsNullExceptionIsThrown() {
    assertThatThrownBy(() -> priceCalculator.calculate(null, 10_000, Role.PHD))
            .isExactlyInstanceOf(ModelRentException.class)
            .hasMessage("Model is required");
}
```

- `isInstanceOf` минава и за наследниците на класа (например `ModelRentException` е и `RuntimeException`).
- `isExactlyInstanceOf` минава само за точно този клас.

Други варианти за изключения:

```java
// Тип на изключението първо, после действието
assertThatExceptionOfType(ModelRentException.class)
        .isThrownBy(() -> priceCalculator.calculate(aiModel, 10_000, null))
        .withMessage("Role is required");

// Проверка, че НЕ се хвърля изключение
assertThatNoException()
        .isThrownBy(() -> priceCalculator.calculate(aiModel, 10_000, Role.PHD));
```

<a id="assertj-pitfalls"></a>
### 6.7 Често срещани грешки

| Грешка | Какво се случва |
|--------|-----------------|
| `assertThat(x);` без проверка след него | Нищо не се проверява, тестът винаги е зелен |
| `isEqualTo` за `BigDecimal` | Пада заради различен scale (`2.0` ≠ `2.00`) |
| `as("описание")` **след** проверката | Описанието не се показва; `as(...)` трябва да е преди проверката |
| `assertThat` импортиран от Hamcrest или JUnit | Друга библиотека, други методи: импортът трябва да е `org.assertj.core.api.Assertions` |

---

<a id="test-doubles"></a>
## 7. Test Doubles

Unit тестът проверява **един клас в изолация**. Ако `JobService` използва истинските `ModelRepository` и
`PriceCalculator`, грешка в калкулатора ще счупи и тестовете на `JobService`, макар в него да няма грешка.

Затова заменяме зависимостите на SUT-а с **test doubles**: обекти, които се представят за истинските
(като каскадьор, stunt double, в киното).

### 7.1 Кога ни трябват

- **Бавна зависимост**: база данни, мрежа, файлова система
- **Странични ефекти**: изпращане на имейл, плащане с карта
- **Недетерминиран резултат**: текущо време, случайни числа
- **Трудно постижимо състояние**: „картата е отказана“, „сървърът не отговаря“
- **Искаме да проверим разговора**: изпратен ли е имейл и колко пъти?

### 7.2 Видове (Gerard Meszaros, *xUnit Test Patterns*)

| Вид | Какво прави |
|-----|-------------|
| **Dummy** | Подава се само за да има стойност на параметъра, не се използва |
| **Stub** | Връща предварително зададени отговори |
| **Spy** | Истински обект, който освен това записва как е бил извикан |
| **Mock** | Проверява дали са направени очакваните извиквания |
| **Fake** | Работеща, но опростена реализация (например база данни в паметта) |

> **Stub дава отговори. Mock проверява разговора.**

---

<a id="mockito"></a>
## 8. Mockito

Mockito е библиотека за създаване на test doubles в Java. С нея пишем тестове по схемата:

```
mock  →  when(...).thenReturn(...)  →  act  →  assertThat(...) / verify(...)
```

Документация: https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html

<a id="mockito-maven"></a>
### 8.1 Добавяне в `pom.xml`

```xml
<properties>
    <mockito.version>5.25.0</mockito.version>
</properties>

<!-- Основната библиотека: mock, when, verify, spy -->
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <version>${mockito.version}</version>
    <scope>test</scope>
</dependency>

<!-- Интеграция с JUnit 5: @ExtendWith(MockitoExtension.class) -->
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-junit-jupiter</artifactId>
    <version>${mockito.version}</version>
    <scope>test</scope>
</dependency>
```

Двата артефакта трябва да са с **една и съща версия**, затова ползват общото свойство `${mockito.version}`.

```java
import static org.mockito.Mockito.*;
```

<a id="mockito-mock"></a>
### 8.2 Създаване на mock обекти

**Вариант 1: с метода `mock(...)`**

```java
@BeforeEach
void setUp() {
    modelRepository = mock(ModelRepository.class);
    priceCalculator = mock(PriceCalculator.class);
    jobService = new JobService(modelRepository, priceCalculator);
}
```

**Вариант 2: с анотации**

```java
@ExtendWith(MockitoExtension.class)
public class JobServiceMockTest {

    @Mock private ModelRepository modelRepository;
    @Mock private PriceCalculator priceCalculator;

    private JobService jobService;

    @BeforeEach
    void setUp() {
        jobService = new JobService(modelRepository, priceCalculator);
    }
}
```

`@ExtendWith(MockitoExtension.class)` казва на JUnit да извика Mockito преди всеки тест.
Mockito намира полетата с `@Mock` и ги попълва. **Без `@ExtendWith` полетата остават `null`.**

Mock обектът е „празна черупка“: методите, на които не сме задали поведение, връщат стойност по подразбиране:

| Тип на резултата | Стойност по подразбиране |
|------------------|--------------------------|
| обект | `null` |
| число | `0` |
| `boolean` | `false` |
| колекция | празна колекция |

<a id="mockito-stubbing"></a>
### 8.3 Задаване на поведение (stub-ване)

```java
@Test
void testSubmitJobWithMocks() {
    // Arrange
    Client client = new Client("Ivan", Role.STUDENT);

    when(modelRepository.findByName("maritsa-small-1"))
            .thenReturn(small);
    when(priceCalculator.calculate(small, 10_000, Role.STUDENT))
            .thenReturn(new BigDecimal("9.99"));

    // Act
    Job job = jobService.submitJob(client, "maritsa-small-1", 10_000);

    // Assert
    assertThat(job.getPrice()).isEqualByComparingTo("9.99");
    verify(priceCalculator).calculate(small, 10_000, Role.STUDENT);
}
```

> Защо цената е 9.99, а не истинската 0.50? За да е ясно, че тя идва от mock-а, а не от истинския калкулатор.

| Метод | Пример | Кога |
|-------|--------|------|
| `thenReturn(x)` | `when(repo.findByName("maritsa-small-1")).thenReturn(small);` | фиксиран отговор |
| `thenReturn(a, b)` | `when(repo.findFreeBySize(SMALL)).thenReturn(small, (AiModel) null);` | различен отговор при всяко извикване |
| `thenThrow(e)` | `when(calc.calculate(any(), anyLong(), any())).thenThrow(new ModelRentException("Tokens must be positive"));` | симулираме грешка |
| `doReturn(x).when(m)` | `doReturn(null).when(repo).findByName("rodopi-large-1");` | при spy обекти |
| `doThrow(e).when(m)` | `doThrow(new IllegalStateException()).when(spyClient).addUsedTokens(anyLong());` | при `void` методи |

Пример със симулирана грешка:

```java
@Test
void testThatCalculatorThrowsExceptionAndProcessIsStopped() {
    Client client = new Client("Ivan", Role.STUDENT);
    when(modelRepository.findByName(small.getName())).thenReturn(small);
    when(priceCalculator.calculate(any(), anyLong(), any()))
            .thenThrow(new ModelRentException("Tokens must be positive"));

    assertThatThrownBy(() -> jobService.submitJob(client, small.getName(), 0L))
            .isExactlyInstanceOf(ModelRentException.class)
            .hasMessage("Tokens must be positive");
}
```

**Strict stubs:** с `MockitoExtension`, ако зададем `when(...)`, който тестът изобщо не използва, тестът
пада с `UnnecessaryStubbingException`. Това е полезно: значи тестът не минава по пътя, който мислим.

<a id="mockito-verify"></a>
### 8.4 Проверка на извиквания с `verify`

`assertThat` проверява **резултата**. `verify` проверява **разговора**: дали SUT-ът е извикал даден метод на
зависимостта, колко пъти и с какви аргументи.

```java
@Test
void testThatMonthlyQuotaIsExceeded() {
    Client client = new Client("Ivan", Role.STUDENT);
    client.addUsedTokens(150_000);
    when(modelRepository.findByName(small.getName())).thenReturn(small);

    assertThatThrownBy(() -> jobService.submitJob(client, small.getName(), 50_001))
            .hasMessage("Monthly quota exceeded");

    verify(modelRepository).findByName("maritsa-small-1");
    // при надвишена квота цената изобщо не трябва да се смята
    verifyNoInteractions(priceCalculator);
}
```

| Метод | Пример | Какво проверява |
|-------|--------|-----------------|
| `verify(m)` | `verify(calc).calculate(small, 10_000L, STUDENT);` | извикан точно веднъж с тези аргументи |
| `times(n)` | `verify(repo, times(1)).findByName("maritsa-small-1");` | извикан точно n пъти |
| `never()` | `verify(calc, never()).calculate(any(), anyLong(), any());` | нито веднъж |
| `atLeastOnce()` / `atMost(n)` | `verify(repo, atLeastOnce()).findByName(anyString());` | поне веднъж / най-много n пъти |
| `verifyNoInteractions` | `verifyNoInteractions(calc);` | нито един метод на mock-а не е извикан |
| `verifyNoMoreInteractions` | `verifyNoMoreInteractions(repo, calc);` | няма извиквания освен вече проверените |

> `verify(m)` е същото като `verify(m, times(1))`.
> Не проверявайте всяко извикване: само тези, които са част от изискването. Иначе тестът се чупи при всяка промяна.

<a id="mockito-matchers"></a>
### 8.5 Argument matchers

Когато точната стойност на аргумента няма значение, използваме matcher-и:

| Matcher | Пример | Съвпада с |
|---------|--------|-----------|
| `any()` | `verify(calc).calculate(any(), anyLong(), any());` | всичко, включително `null` |
| `any(Class)` | `verify(calc).calculate(any(AiModel.class), anyLong(), any(Role.class));` | всичко от типа, без `null` |
| `anyLong()`, `anyInt()`, `anyString()` | `verify(repo).findByName(anyString());` | всяка стойност от примитивния тип / String |
| `eq(x)` | `verify(calc).calculate(eq(small), anyLong(), eq(Role.STUDENT));` | точно тази стойност |
| `argThat(...)` | `verify(calc).calculate(argThat(m -> m.getSize() == SMALL), anyLong(), any());` | собствено условие |

⚠️ **Правило: или всички аргументи са matcher-и, или нито един.**

```java
verify(priceCalculator).calculate(any(), 10_000L, Role.STUDENT);          // ✗ InvalidUseOfMatchersException
verify(priceCalculator).calculate(any(), eq(10_000L), eq(Role.STUDENT));  // ✓
```

⚠️ За примитивен параметър (`long tokens`) използвайте `anyLong()`, а не `any()`.
`any()` връща `null`, който не може да стане `long`, и тестът пада с `NullPointerException`.

<a id="mockito-inject-mocks"></a>
### 8.6 `@InjectMocks`

`@InjectMocks` създава SUT-а и сам подава mock обектите в конструктора му:

```java
@ExtendWith(MockitoExtension.class)
class JobServiceMockitoExtensionTest {

    @Mock ModelRepository modelRepository;
    @Mock PriceCalculator priceCalculator;

    @InjectMocks JobService jobService;   // = new JobService(modelRepository, priceCalculator, ...)

    @Test
    void testSubmitJob() {
        when(modelRepository.findByName("trakia-medium-1")).thenReturn(medium);
        ...
    }
}
```

Какво се случва преди всеки тест:

1. JUnit създава нов обект на тестовия клас.
2. JUnit вика `MockitoExtension`.
3. Mockito създава обектите за полетата с `@Mock`.
4. Mockito създава SUT-а от полето с `@InjectMocks` и му подава mock-овете.
5. JUnit вика тестовия метод.

<a id="mockito-spy"></a>
### 8.7 Spy обекти

Spy е **истински обект**, чиито извиквания Mockito записва. Методите работят наистина, но можем да
използваме `verify` и да подменим отделни методи.

| | Mock | Spy |
|---|------|-----|
| Създаване | `mock(PriceCalculator.class)` / `@Mock` | `spy(new ModelRepository())` / `@Spy` |
| Методи без зададено поведение | връщат `null`, `0`, `false` | изпълняват истинския код |
| `verify` | работи | работи |
| Подмяна на метод | `when(mock.m()).thenReturn(x)` | `doReturn(x).when(spy).m()` |

```java
@ExtendWith(MockitoExtension.class)
public class JobServiceSpyTest {

    @Spy private ModelRepository modelRepository;
    @Spy private PriceCalculator priceCalculator;

    private JobService jobService;

    @BeforeEach
    void setUp() {
        jobService = new JobService(modelRepository, priceCalculator);
    }

    @Test
    void testThatSpyCallsTheRealMethods() {
        Client client = new Client("Ivan", Role.STUDENT);

        Job job = jobService.submitJob(client, "trakia-medium-1", 10_000);

        // истинският калкулатор е сметнал цената: 10 000 / 1000 * 0.40 * 50%
        assertThat(job.getPrice()).isEqualByComparingTo("2.00");
        verify(modelRepository).findByName("trakia-medium-1");
        verify(priceCalculator).calculate(any(), eq(10_000L), any());
    }

    @Test
    void testThatLargeModelIsRemovedFromTheCatalog() {
        Client client = new Client("Ivan", Role.PARTNER);
        // подменяме само един метод, само за това име
        doReturn(null).when(modelRepository).findByName("rodopi-large-1");

        assertThatThrownBy(() -> jobService.submitJob(client, "rodopi-large-1", 10_000))
                .hasMessage("Model not found");

        // за всички други имена каталогът работи истински
        Job job = jobService.submitJob(client, "maritsa-small-1", 10_000);
        assertThat(job.getModel().getName()).isEqualTo("maritsa-small-1");
    }
}
```

⚠️ **При spy използвайте `doReturn(...).when(spy).метод()`, а не `when(spy.метод())`.**

В `when(spy.метод())` Java първо изпълнява `spy.метод()`, а при spy това е **истинският** метод:

```java
List<String> list = spy(new ArrayList<>());

when(list.get(0)).thenReturn("a");      // ✗ IndexOutOfBoundsException: истинският get(0) на празен списък
doReturn("a").when(list).get(0);        // ✓ истинският метод не се вика
```

<a id="mockito-pitfalls"></a>
### 8.8 Често срещани грешки

| Грешка | Какво се случва |
|--------|-----------------|
| `any()` за параметър от тип `long` | `NullPointerException` |
| Matcher-и само за част от аргументите | `InvalidUseOfMatchersException` |
| Липсва `@ExtendWith(MockitoExtension.class)` | Полетата с `@Mock` са `null` |
| `when(spy.метод())` | Вика се истинският метод |
| Mock на самия SUT | Тестваме mock-а, а не нашия код |
| Mock на прости обекти (`Client`, `AiModel`) | Излишно: създайте ги с `new` |
| `verify` на всяко извикване | Тестът се чупи при всяка промяна на кода |

---

<a id="integration"></a>
## 9. Интеграционни тестове

**Интеграционният тест проверява, че няколко компонента работят правилно заедно.** Целта му не е един клас,
а връзката между компонентите: дали единият разбира правилно това, което му подава другият.

Софтуерът почти никога не е един клас. Дори малкото приложение ModelRent се състои от каталог с модели,
калкулатор на цени, услуга за задачите, връзка с банка и имейл сървър, а сега и от уеб слой, който превръща
HTTP заявките в извиквания на Java методи и връща резултата като JSON. Всеки от тези компоненти може да е напълно
верен сам по себе си и да има зелени unit тестове. Грешките, които остават, обикновено живеят **между** компонентите:
в предположенията, които единият прави за другия, в имената на полетата, във формата на числата, в начина,
по който една грешка се превръща в отговор към клиента.

Unit тестът проверява един клас в изолация и затова по природа не открива тези грешки: зависимостите са заменени
с mock обекти, които се държат точно така, както сме им казали. Интеграционният тест използва истинските компоненти
и ги пуска да работят заедно, по същия път, по който минава истинската заявка на потребителя. Така той проверява
не само дали всеки компонент работи, а дали компонентите са **слепени** правилно.

Истинската интеграция започва там, където нашият код се среща с нещо, което не сме писали ние: HTTP протокола,
JSON формата, рамката (Spring), база данни, файловата система или друга програма. Колкото по-далеч е една
зависимост от нашия код, толкова по-вероятно е представата ни за нея да е грешна, и толкова по-важно е тази
граница да бъде проверена с истинското нещо, а не с mock.

<a id="integration-mock-lies"></a>
### 9.1 Кога mock-ът лъже

В unit тестовете на `JobService` каталогът беше mock:

```java
when(modelRepository.findByName("maritsa-small-1")).thenReturn(small);
```

Ако утре някой промени `ModelRepository` и имената станат с главни букви (`MARITSA-SMALL-1`), unit тестът
остава зелен: mock-ът продължава да отговаря на `"maritsa-small-1"`, защото така сме му казали.
Истинската система обаче вече не намира модела.

> **Mock-ът е договор, записан в теста.** Когато истинският клас промени поведението си, договорът в теста
> не се обновява сам. Затова ни трябва поне един тест, в който истинските компоненти говорят помежду си.

<a id="integration-levels"></a>
### 9.2 Нива на тестовете

| Ниво | Какво е истинско | Какво открива |
|---|---|---|
| Unit с mock | само тестваният клас | логиката в изолация |
| Sociable unit | няколко наши класа заедно | грешки в сътрудничеството между класовете |
| **Интеграционен през уеб слоя** | рамката, маршрутите, JSON, обработката на грешки и логиката | всичко горе **+** грешки във връзката между компонентите |

Интеграционните тестове се делят на два вида според това колко от приложението пускат наведнъж:

- **Тесен** (narrow) интеграционен тест проверява връзката само между два компонента, а всичко останало е
  заменено с mock. Например тест, който проверява само дали контролерът връща 404, когато бизнес логиката
  хвърли „Model not found“. Такъв тест е бърз и при провал ясно показва къде е проблемът.
- **Широк** (broad) интеграционен тест пуска цялото приложение с истинските компоненти и минава през много
  от тях в един сценарий. Например подаваме задача, стартираме я и през друг адрес проверяваме, че моделът
  е зает. Такъв тест открива повече грешки, но е по-бавен, а при провал трябва да се търси кой компонент е виновен.

Тестовете с `@SpringBootTest` в този курс са широки: те стартират цялото приложение.

<a id="integration-web-layer"></a>
### 9.3 Грешки, които unit тестовете не откриват

Unit тестът вика `jobService.submitJob(...)` директно, като обикновен Java метод. Потребителят обаче никога
не вика Java метод: той изпраща HTTP заявка и получава HTTP отговор. Между тези две точки и бизнес логиката
има още много работа: адресът трябва да стигне до правилния метод, текстът от заявката трябва да стане Java
обекти, резултатът трябва да стане JSON, а всяка грешка трябва да стане правилен статус код. Нищо от това
не се изпълнява в unit теста.

Затова има грешки, при които бизнес логиката е **напълно вярна**, unit тестовете са **зелени**, а потребителят
вижда проблем:

| Проблем | Какво вижда клиентът | Защо unit тестът е зелен |
|---|---|---|
| Изключението `Model not found` не се превръща в 404 | **500** Internal Server Error | `JobService` правилно хвърля изключението и тестът проверява точно това |
| Полето `status` в JSON-а е преименувано на `jobStatus` | празно поле в мобилното приложение | тестът чете `job.getStatus()`, а не JSON-а |
| Цената излиза като `0.5` вместо `0.50` | друг формат на сумата | тестът сравнява `BigDecimal`, а не текста в отговора |
| Адресът е обявен за `GET` вместо за `POST` | **405** Method Not Allowed | тестът вика метода директно, без адрес и HTTP метод |
| Клиентът изпраща `"client"` вместо `"clientName"` | **404** Client not found | тестът подава готов Java обект, а не JSON |
| Непозната роля в адреса (`role=KING`) | **400** в различен формат от нашите грешки | превръщането на текста в `Role` става извън `JobService` |

Тест през уеб слоя минава по същия път като истинския потребител, затова открива и тези грешки. Например
следният тест пада, ако някой изтрие класа, който превръща изключенията в статус кодове, въпреки че всички unit
тестове на `JobService` остават зелени:

```java
assertThat(mockMvcTester.get().uri("/api/models/{name}", "pirin-huge-1"))
        .hasStatus(404)
        .bodyJson().extractingPath("$.error").isEqualTo("Model not found");
```

> Unit тестът отговаря на въпроса „вярна ли е логиката?“. Тестът през уеб слоя отговаря на въпроса
> „получава ли потребителят верния отговор?“.

---

<a id="web"></a>
## 10. Основи на уеб: HTTP, JSON, REST

<a id="web-url"></a>
### 10.1 Адресът (URL)

```
http://localhost:8080/api/models/trakia-medium-1/price?tokens=100000&role=PHD
└┬─┘   └───┬───┘ └┬─┘└───────────────┬───────────────┘ └─────────┬──────────┘
протокол  хост   порт            път (path)               query параметри
```

- **Пътят** казва **кой** ресурс искаме. Променлива част от пътя е **path параметър** и в документацията се пише
  във фигурни скоби: `/api/models/{name}`.
- **Query параметрите** идват след `?`, разделени с `&`. Те **уточняват** заявката. Редът им няма значение.
- Някои символи се кодират (**URL encoding**): интервалът става `%20`, кирилицата става `%D0%B0...`.

<a id="web-client-server"></a>
### 10.2 Клиент и сървър

Във всяка комуникация в уеба има две страни: клиент и сървър.

- **Клиентът** изпраща **заявка** (request) и винаги започва разговора. Клиент може да бъде браузър,
  мобилно приложение, друг сървър или тест.
- **Сървърът** е **програма**, която слуша на определен порт, приема заявките и връща **отговор** (response).
  Той никога не пише пръв, а чака заявки. При нас сървърът е ModelRent на `localhost:8080`.

```
┌──────────────────────┐                                    ┌──────────────────────┐
│        Клиент        │          заявка (request)          │        Сървър        │
│       браузър,       │ ─────────────────────────────────▶ │      ModelRent       │
│ мобилно приложение,  │ ◀───────────────────────────────── │    localhost:8080    │
│         тест         │         отговор (response)         │                      │
└──────────────────────┘                                    └──────────────────────┘
```

- Един сървър обслужва **много клиенти** едновременно.
- HTTP е **stateless**: сървърът не помни клиента между две заявки, затова всяка заявка носи всичко, което е нужно.
- ⚠️ Stateless е **протоколът**, а не приложението. ModelRent не помни кой му е писал, но помни задачите, квотите
  и заетите модели в паметта си (виж [`@DirtiesContext`](#dirties-context)).
- В интеграционните тестове ролята на клиента играе `MockMvcTester`.

<a id="web-http"></a>
### 10.3 HTTP заявка и отговор

HTTP е **текстов** протокол. Заявката и отговорът имат еднакъв строеж: първи ред, header-и, празен ред, тяло.

**Заявка (request)**: съобщението, с което клиентът казва какво иска: кой ресурс (път), какво да се направи с него (метод) и, при нужда, данни (тяло).

```
GET /api/models/trakia-medium-1 HTTP/1.1        ← ред на заявката (request line): метод, път, версия
Host: localhost:8080                            ← header-и на заявката (request headers)
Accept: */*
                                                ← празен ред: край на header-ите
                                                ← тяло (request body): празно, защото GET само чете
```

**Отговор (response)**: съобщението, с което сървърът връща резултата: дали заявката е успешна (статус код) и самите данни или описание на грешката (тяло).

```
HTTP/1.1 200                                    ← ред на статуса (status line): версия и статус код
Content-Type: application/json                  ← header-и на отговора (response headers)
Content-Length: 81
                                                ← празен ред: край на header-ите
{"name":"trakia-medium-1","size":"MEDIUM","pricePer1000Tokens":0.40,"busy":false}
↑ тяло на отговора (response body): JSON
```

| Част | Заявка (request) | Отговор (response) |
|---|---|---|
| Първи ред | метод, път, версия: `GET /api/models/... HTTP/1.1` | версия и статус код: `HTTP/1.1 200` |
| Header-и | `Host`, `Accept`, `Content-Type` (при `POST`) | `Content-Type`, `Content-Length` |
| Празен ред | край на header-ите | край на header-ите |
| Тяло | празно при `GET`; JSON при `POST /api/jobs` | JSON с данните или с грешката |

<a id="web-methods"></a>
### 10.4 HTTP методи

| Метод | Значение | Безопасен | Идемпотентен | В ModelRent |
|---|---|:---:|:---:|---|
| `GET` | извличане на ресурс | ✅ | ✅ | `GET /api/models`, `GET /api/jobs/7` |
| `POST` | създай ресурс | ❌ | ❌ | `POST /api/jobs`, `POST /api/jobs/7/start` |
| `PUT` | промяна на ресурс (заменя го целия) | ❌ | ✅ | няма |
| `DELETE` | изтриване на ресурс | ❌ | ✅ | няма |

- **Безопасен** метод не променя нищо на сървъра.
- **Идемпотентен** метод има един и същ ефект, независимо дали е изпратен веднъж или няколко пъти.
  Два пъти `POST /api/jobs` създава **две** задачи. Това е важно в тестовете (виж [`.exchange()`](#mockmvc-post)).

<a id="web-status-codes"></a>
### 10.5 Статус кодове

Първата цифра казва какъв е резултатът и чия е вината: **2xx** успех, **3xx** пренасочване,
**4xx** грешка на клиента, **5xx** грешка на сървъра.

| Код | Значение | Кога в ModelRent |
|---|---|---|
| **200** OK | успех | четене, старт, отказ |
| **201** Created | създадено | нова задача |
| **400** Bad Request | заявката е грешна сама по себе си | отрицателни токени, `role=KING` |
| **404** Not Found | няма такъв ресурс | непознат модел, клиент, задача |
| **405** Method Not Allowed | адресът го има, но не с този метод | `GET /api/jobs/1/start` |
| **409** Conflict | заявката е правилна, но текущото състояние не я позволява | моделът е зает, студент и голям модел |
| **415** Unsupported Media Type | сървърът не може да прочете тялото | `POST` без `Content-Type` |
| **500** Internal Server Error | нещо гръмна при нас | никога не бива да се вижда |

Често бъркани двойки:

- **400 или 409?** Би ли минала заявката в друг момент? Отрицателните токени са грешни винаги → 400.
  Стартът на задача за зает модел ще мине, когато моделът се освободи → 409.
- **404 или 405?** При 404 адресът го няма. При 405 го има, но не приема този метод.
- **401 или 403?** При **401** Unauthorized сървърът не знае кой е клиентът: той не е влязъл в системата
  или не е изпратил валиден токен. При **403** Forbidden сървърът знае кой е клиентът, но той няма права
  за този ресурс.

⚠️ **500 в отговора почти винаги е бъг**: някое изключение е стигнало до клиента, без никой да го обработи.

<a id="web-headers"></a>
### 10.6 Header-и

Header-ите са двойки „име: стойност“ с информация **за** данните. Най-важният за нас е **`Content-Type`**:
форматът на тялото, при нас `application/json`. Ако `POST` заявка с JSON тяло не го изпрати, ModelRent
отговаря с **415**. Други често срещани header-и: `Accept`, `Content-Length`, `Host`, `Authorization`, `Location`.

<a id="web-json"></a>
### 10.7 JSON и JsonPath

```json
{
  "id": 1,
  "client": { "name": "ana", "role": "STUDENT", "usedTokensThisMonth": 0, "monthlyTokenQuota": 200000 },
  "model": { "name": "maritsa-small-1", "size": "SMALL", "pricePer1000Tokens": 0.10, "busy": false },
  "tokens": 10000,
  "price": 0.50,
  "status": "QUEUED"
}
```

- `{ }` е **обект** (двойки „име: стойност“), `[ ]` е **масив**.
- Стойностите са текст, число, `true`/`false`, `null` или вложен обект/масив.

⚠️ JSON **няма** тип за пари, отделни типове за цели и дробни числа, нито тип за дата. За JavaScript `0.50` и `0.5`
са едно и също число, а за Java `BigDecimal` не са (виж [`BigDecimal` в JSON](#mockmvc-bigdecimal)).

**JsonPath** е езикът, с който четем JSON в тестовете:

| Израз | Значение | Пример |
|---|---|---|
| `$` | целият отговор | масивът от `GET /api/models` |
| `$.status` | поле на обекта | `"QUEUED"` |
| `$.client.name` | вложено поле | `"ana"` |
| `$[0].name` | полето на първия елемент на масива | `"maritsa-small-1"` |
| `$[*].name` | полето от **всеки** елемент | `["maritsa-small-1", ...]` |
| `$.length()` | броят на елементите | `4` |
| `$[?(@.size == 'LARGE')].name` | филтър | имената на големите модели |

<a id="web-rest"></a>
### 10.8 REST

**REST** (Representational State Transfer) е стил за проектиране на уеб API (Рой Филдинг, 2000 г.):

1. **Ресурсите са съществителни в адреса**: `/api/jobs` е колекцията, `/api/jobs/7` е една задача.
2. **Действията са HTTP методите**, а не думи в адреса.
3. **Stateless**: всяка заявка носи всичко нужно.
4. **Ресурс и представяне**: задачата е Java обект `Job` в сървъра, а клиентът получава нейното JSON представяне.
5. **Статус кодовете значат нещо**: ако задачата я няма, отговорът е 404, а не 200 с `{"error": "not found"}`.

| Не спазва REST | Спазва REST |
|---|---|
| `GET /api/getAllModels` | `GET /api/models` |
| `POST /api/deleteJob?id=7` | `DELETE /api/jobs/7` |
| `200` и `{"success": false}` | `404` или `409` с обяснение |

Действия, които не са „създай, прочети, промени, изтрий“, се правят като под-адреси: `POST /api/jobs/7/start`.

---

<a id="spring"></a>
## 11. Spring Boot в ModelRent

Бизнес логиката (`JobService`, `ModelRepository`, `PriceCalculator`) е **същата** като преди и в нея няма нито една
Spring анотация. Затова всички unit тестове минават без промяна. Отгоре е добавен тънък уеб слой:

```
src/main/java/pu/fmi/modelrent
├── ModelRentApp      стартира Spring Boot (@SpringBootApplication)
├── AppConfig         сглобява обектите (@Bean): кой с кой работи
├── ...               model, service, repository: без промяна
└── web               ← НОВО
    ├── ModelController, ClientController, JobController
    ├── ApiExceptionHandler   изключение → HTTP статус код
    └── dto                   SubmitJobRequest: тялото на POST /api/jobs
```

- **Core логиката** в центъра е кодът от досегашните занятия. Тя не знае, че има уеб, и не зависи от Spring.
- **Web слоят** превръща HTTP заявката в извикване на `JobService` и връща резултата.
- **Spring Boot** е външният слой: приема заявката (Tomcat), намира кой контролер да я обслужи (`DispatcherServlet`),
  превръща JSON ↔ Java (Jackson) и сглобява всички обекти (контейнерът).
- **Unit тестовете** проверяват само core логиката, в изолация от уеб слоя и рамката. **Интеграционните тестове**
  минават през всички слоеве: от HTTP заявката, през бизнес логиката, до HTTP отговора.

<a id="spring-request-path"></a>
### 11.1 Пътят на една заявка

```
клиент
   │  HTTP заявка
   ▼
1. Уеб сървър            приема заявката по мрежата (порт 8080)
   ▼
2. Маршрутизиране        избира кой метод на контролера да обработи заявката (по HTTP метод и адрес)
   ▼
3. Обработка на входа    параметри и JSON тяло → Java обекти
   ▼
4. Контролер             вика бизнес логиката с тези обекти
   ▼
5. Бизнес логика         JobService: правилата на приложението
   ▼
6. Обработка на изхода   Java обект → JSON, или изключение → статус код
   │  HTTP отговор: статус код, header-и, тяло
   ▼
клиент
```

| Стъпка | Какво може да се счупи | Какво вижда клиентът |
|---|---|---|
| **1. Уеб сървър** | портът е зает, приложението не тръгва | няма отговор |
| **2. Маршрутизиране** | грешен адрес или грешен HTTP метод | 404, 405 |
| **3. Обработка на входа** | непозната стойност (`role=KING`), счупен JSON, липсващ `Content-Type` | 400, 415 |
| **4. Контролер** | грешен ред на аргументите, липсваща проверка | грешен резултат |
| **5. Бизнес логика** | (покрито от unit тестовете) | |
| **6. Обработка на изхода** | преименувано поле, друг формат на числото, необработено изключение | грешен JSON, 500 |

Unit тестовете проверяват само стъпка 5. Останалите стъпки свързват бизнес логиката с HTTP заявката
и отговора, и именно тях проверяват интеграционните тестове.
`MockMvcTester` прескача само стъпка 1 (сървъра и мрежата) и проверява всички останали.

<a id="spring-exception-handler"></a>
### 11.2 `ApiExceptionHandler`

`ApiExceptionHandler` е класът в web слоя, който превръща грешките от бизнес логиката в HTTP отговори.

**Какво прави.** Когато бизнес логиката (`JobService`) хвърли `ModelRentException`, изключението не стига до клиента.
`ApiExceptionHandler` го хваща, избира статус код според съобщението и връща JSON с описание на грешката,
например `{"status": 404, "error": "Model not found"}`.

| Съобщение на изключението | Статус код |
|---|---|
| `Model not found`, `Job not found`, `Client not found` | **404** Not Found |
| `Tokens must be positive`, `Client is required`, `Role is required`, `Model is required` | **400** Bad Request |
| всички останали (`Model is busy`, `Job is not queued`, `Monthly quota exceeded`...) | **409** Conflict |

**За какво е.**

- Бизнес логиката остава **без HTTP**: `JobService` хвърля изключение и не знае нищо за статус кодове.
- Обработката на грешките е **на едно място**, а не повторена с `try/catch` във всеки контролер.
- Клиентът получава **правилен статус код** и **еднакъв формат** на всяка грешка.

> Ако този клас бъде изтрит, всяка `ModelRentException` стига до клиента като **500**.
> Unit тестовете на `JobService` остават зелени. **Само** тест през уеб слоя ще открие проблема.

Грешките, които рамката открива сама (`role=KING`, 405, 415), **не** минават през `ApiExceptionHandler`
и се връщат в друг формат: `{"timestamp":"…","status":400,"error":"Bad Request","path":"…"}`.

<a id="spring-dto"></a>
### 11.3 JSON ↔ Java и DTO

- **Отговор (Java → JSON)**: контролерите връщат направо `AiModel`, `Client` и `Job`. Jackson ги превръща в JSON
  по **getter-ите**: `getName()` → `"name"`, `isBusy()` → `"busy"`, `getClient()` → вложен обект `"client": {...}`.
  Затова имената на getter-ите са част от договора с клиента.
- **Заявка (JSON → Java)**: за тялото на `POST /api/jobs` има отделен клас **DTO** (Data Transfer Object),
  който описва точно как изглеждат данните „по жицата“:

```java
public class SubmitJobRequest {

  private String clientName;
  private String modelName;
  private long tokens;

  public SubmitJobRequest() {
  }

  // конструктор с трите полета, getter-и и setter-и
}
```

```json
{"clientName": "ana", "modelName": "maritsa-small-1", "tokens": 10000}
```

Jackson създава обекта с празния конструктор и попълва полетата през setter-ите. Ако клиентът изпрати поле с друго
име (`"client"`), `clientName` остава `null`, и отговорът е 404 „Client not found“.

---

<a id="swagger"></a>
## 12. Swagger и OpenAPI

**OpenAPI** е стандарт за описание на REST API: всеки адрес, какво приема, какво връща. **Swagger** е името на
инструментите около него. В ModelRent спецификацията **се генерира от кода** (code-first) с библиотеката
`springdoc-openapi`:

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>${springdoc.version}</version>
</dependency>
```

| Адрес | Какво има там |
|---|---|
| `http://localhost:8080/swagger-ui.html` | Swagger UI: страница с всички адреси и бутон **Try it out** |
| `http://localhost:8080/v3/api-docs` | самата спецификация (OpenAPI 3.1, JSON) |

Swagger UI на ModelRent (`http://localhost:8080/swagger-ui.html`):

![Swagger UI на ModelRent](images/swagger-ui.png)

За тестера Swagger е **спецификацията на API-то**, от която се пишат тестовете:

- **списъкът с адреси** показва какво трябва да се тества: всеки адрес и метод е поне един тестов случай;
- **описанието на параметрите и тялото** показва кои данни са валидни, а оттам и какви невалидни данни да опитаме;
- **описаните отговори** (статус код и JSON) са очакваните резултати, с които сравняваме действителните.

⚠️ В ModelRent спецификацията описва само успешните отговори (200 и 201). Нито едно 400, 404 или 409 не е
документирано. Това е **бъг в документацията** и се оправя с `@ApiResponse(responseCode = "404", ...)`.

---

<a id="mockmvc"></a>
## 13. MockMvcTester

`MockMvcTester` (Spring 6.2+) изпраща HTTP заявки към приложението в теста и проверява отговора с **AssertJ**.
Всеки тест изпраща заявка (метод, адрес, тяло) и проверява статуса и JSON-а на отговора.

<a id="mockmvc-maven"></a>
### 13.1 Добавяне в `pom.xml`

```xml
<!-- Spring Boot parent: управлява версиите на Spring, JUnit, AssertJ и Mockito,
     затова зависимостите по-долу са без <version> -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.2.0</version>
    <relativePath/>
</parent>

<dependencies>
    <!-- Уеб слоят: Spring MVC + Tomcat + Jackson -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>

    <!-- @SpringBootTest, @DirtiesContext, @MockitoBean, JsonPath, AssertJ, Mockito -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>

    <!-- @AutoConfigureMockMvc и MockMvcTester -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

Нужните импорти:

```java
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static org.assertj.core.api.Assertions.*;
```

<a id="mockmvc-setup"></a>
### 13.2 Вдигане на приложението в теста

```java
@SpringBootTest
@AutoConfigureMockMvc
public class ModelControllerIT {

    @Autowired
    private MockMvcTester mockMvcTester;
}
```

| Анотация | Какво прави |
|---|---|
| `@SpringBootTest` | вдига **цялото** приложение, както `mvn spring-boot:run`, но **без сървър и мрежа** |
| `@AutoConfigureMockMvc` | добавя `MockMvcTester` в контейнера |
| `@Autowired` | „Spring, дай ми го“ (Dependency Injection); `new MockMvcTester()` не се прави |

Какво се случва, когато JUnit стигне до клас с `@SpringBootTest`:

1. Spring стартира приложението, както при нормално пускане (през `ModelRentApp`).
2. Създава всички обекти на приложението. Ако някой не може да се създаде, **всички** тестове в класа падат.
3. Подава `MockMvcTester` в полето с `@Autowired` и пуска тестовете.
4. Пази стартираното приложение и го преизползва в следващите тестови класове.

<a id="mockmvc-get"></a>
### 13.3 GET заявка

```java
@Test
void testModelIsNotFoundWhenItNotExistsInTheSystem() {
    var response = mockMvcTester.get()
            .uri("/api/models/{name}", "pirin-huge-1")
            .exchange();

    assertThat(response)
            .hasStatus(404)
            .hasStatus(HttpStatus.NOT_FOUND)
            .bodyJson()
            .extractingPath("$.error")
            .isEqualTo("Model not found");
}
```

| Код | 3A | Какво |
|---|---|---|
| `mockMvcTester.get().uri("/api/models/{name}", "pirin-huge-1")` | Arrange + Act | метод, адрес, path параметър |
| `.hasStatus(404)` | Assert | статусът |
| `.bodyJson().extractingPath("$.error")` | Assert | поле от JSON тялото |
| `.isEqualTo("Model not found")` | Assert | познатият AssertJ |

**Масив от отговора** с `$[*]` и `.asArray()`, който отключва проверките за колекции:

```java
@Test
void testGetAllModels() {
    var response = mockMvcTester.get().uri("/api/models").exchange();

    assertThat(response)
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .extractingPath("$[*].name")   // от всеки елемент взимаме само name
            .asArray()                     // превръщаме ги в списък
            .hasSize(4)
            .containsExactly(
                    "maritsa-small-1",
                    "maritsa-small-2",
                    "trakia-medium-1",
                    "rodopi-large-1"
            );
}
```

**Query параметри** с `.param(...)` или `.queryParam(...)`:

```java
@Test
void testPriceCalculationForModel() {
    // GET /api/models/trakia-medium-1/price?tokens=100000&role=PHD
    var response = mockMvcTester.get()
            .uri("/api/models/{name}/price", "trakia-medium-1")
            .queryParam("tokens", "100000")
            .queryParam("role", "PHD")
            .exchange();

    assertThat(response)
            .hasStatus(200)
            .bodyText()            // тялото като String
            .isEqualTo("28.00");
}
```

**Целият отговор като Java обект** с `.convertTo(...)`:

```java
assertThat(response)
        .bodyJson()
        .convertTo(AiModel.class)
        .extracting(AiModel::getSize, AiModel::getPricePer1000Tokens, AiModel::isBusy)
        .containsExactly(ModelSize.MEDIUM, new BigDecimal("0.40"), false);
```

Комбинация с `@ParameterizedTest`:

```java
@ParameterizedTest(name = "При {0} токена има грешка - Tokens must be positive")
@ValueSource(strings = {"-10000", "-1", "0"})
void testThatTokensMustBePositive(String tokens) {
    var response = mockMvcTester.get()
            .uri("/api/models/{name}/price", "maritsa-small-1")
            .param("tokens", tokens)
            .param("role", "STUDENT")
            .exchange();

    assertThat(response)
            .hasStatus(400)
            .bodyJson()
            .extractingPath("$.error")
            .isEqualTo("Tokens must be positive");
}
```

<a id="mockmvc-post"></a>
### 13.4 POST с тяло и `.exchange()`

Тялото на заявката се подава като Java обект (DTO), а `JsonMapper` (Jackson 3, пакет `tools.jackson.databind.json`)
го превръща в JSON. Spring Boot вече има `JsonMapper` като bean, затова го взимаме с `@Autowired`:

```java
@Autowired
private JsonMapper jsonMapper;

@Test
void testThatCreationOfJobIsSuccess() throws UnsupportedEncodingException {
    SubmitJobRequest request = new SubmitJobRequest();
    request.setClientName("ana");
    request.setModelName("maritsa-small-1");
    request.setTokens(10_000);

    var response = mockMvcTester.post().uri("/api/jobs")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonMapper.writeValueAsString(request))
            .exchange();

    assertThat(response)
            .hasStatus(HttpStatus.CREATED)
            .bodyJson()
            .convertTo(Job.class)
            .extracting(
                    job -> job.getClient().getName(),
                    job -> job.getModel().getName(),
                    Job::getTokens,
                    Job::getStatus,
                    Job::getPrice
            )
            .containsExactly("ana", "maritsa-small-1", 10000L, JobStatus.QUEUED, new BigDecimal("0.50"));

    // или: тялото на отговора (JSON като текст) се превръща в Java обект с jsonMapper
    Job actualJob = jsonMapper.readValue(response.getResponse().getContentAsString(), Job.class);
    assertThat(actualJob.getStatus()).isEqualTo(JobStatus.QUEUED);
}
```

⚠️ **`.exchange()` изпраща заявката веднъж** и връща отговора (`MvcTestResult`), върху който може да се правят
колкото искаме проверки. Ако подадем заявката направо на `assertThat(...)` без `.exchange()`, всяко
`assertThat(mockMvcTester.post()...)` я изпраща **наново** и подава нова задача (`POST` не е идемпотентен).

<a id="mockmvc-bigdecimal"></a>
### 13.5 `BigDecimal` в JSON

JSON няма тип „BigDecimal“. За JsonPath `0.50` е просто число и се чете като `Double` `0.5`:

```java
.extractingPath("$.price").isEqualTo(new BigDecimal("0.50"));   // ❌ expected: 0.50 but was: 0.5
.extractingPath("$.price").isEqualTo(0.50);                      // ✅ минава, но сравнява double
.extractingPath("$.price").convertTo(BIG_DECIMAL)
        .isEqualByComparingTo("0.50");                           // ✅ сравнява като пари
```

`BIG_DECIMAL` е от `org.assertj.core.api.InstanceOfAssertFactories`.

⚠️ `convertTo(...)` **не** работи за текст, превръщан в enum: `extractingPath("$.size").convertTo(ModelSize.class)`
пада с „JSON parse error“. За enum сравнявайте текста: `.isEqualTo(ModelSize.MEDIUM.name())`,
или превърнете целия обект с `.convertTo(AiModel.class)` и проверете `getSize()`.

<a id="mockmvc-scenario"></a>
### 13.6 Сценарий от няколко заявки

Сценарият е поредица от заявки, в която всяка следваща използва резултата от предишната: подаваме задача,
взимаме id-то ѝ от отговора и с него я стартираме. Последната проверка е през **друг** адрес (`/api/models/...`):
промяната, направена през задачите, трябва да се вижда и в каталога с модели. Така тестът проверява, че
компонентите на приложението работят заедно, нещо, което unit тест на отделен клас не може да покаже.

```java
@Test
@DisplayName("Сценарий: подаване → старт; задачата е RUNNING, а моделът е зает")
void submitAndStart() throws Exception {
    // Given: подадена задача. Взимаме id-то от отговора, за да продължим с него.
    SubmitJobRequest request = new SubmitJobRequest("boris", "trakia-medium-1", 50_000);

    MvcTestResult submitted = mockMvcTester.post().uri("/api/jobs")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonMapper.writeValueAsString(request))
            .exchange();
    assertThat(submitted).hasStatus(201);
    Integer id = JsonPath.read(submitted.getResponse().getContentAsString(), "$.id");

    // When: стартираме
    assertThat(mockMvcTester.post().uri("/api/jobs/{id}/start", id))
            .hasStatus(200)
            .bodyJson().extractingPath("$.status").isEqualTo("RUNNING");

    // Then: промяната се вижда и през другите адреси
    assertThat(mockMvcTester.get().uri("/api/jobs/{id}", id))
            .hasStatus(200)
            .bodyJson().extractingPath("$.status").isEqualTo("RUNNING");

    assertThat(mockMvcTester.get().uri("/api/models/trakia-medium-1"))
            .hasStatus(200)
            .bodyJson().extractingPath("$.busy").isEqualTo(true);
}
```

- `jsonMapper` е полето с `@Autowired` от [13.4](#mockmvc-post).
- `JsonPath.read(текст, "$.id")` (`com.jayway.jsonpath.JsonPath`, идва със `spring-boot-starter-test`) чете едно
  поле от JSON текста. **id никога не се пише като число в теста**: днес е 1, утре друг тест подаде задача преди вашия и е 2.
- `throws Exception`: `getContentAsString()` хвърля проверено изключение. В тест това е нормално.
- За дълги сценарии се ползва **Given / When / Then** вместо Arrange / Act / Assert.

Втори старт на същата задача трябва да върне **409** (бизнес правило, а не невалидни параметри):

```java
assertThat(mockMvcTester.post().uri("/api/jobs/{id}/start", id))
        .hasStatus(409)
        .bodyJson().extractingPath("$.error").isEqualTo("Job is not queued");
```

<a id="mockmvc-reference"></a>
### 13.7 Основни методи на `MockMvcTester`

Работата минава през четири стъпки: **изграждане на заявката → изпращане → проверка на отговора → (по желание)
четене на суровия резултат**.

**Заявката.** Методът: `mockMvcTester.get()`, `.post()`, `.put()`, `.patch()`, `.delete()`, `.head()`, `.options()`
или `.method(HttpMethod.X)`. После:

| Метод | Какво прави | Пример |
|---|---|---|
| `.uri(шаблон, стойности...)` | адрес; `{...}` се заместват по ред | `.uri("/api/jobs/{id}/start", id)` |
| `.param(име, стойности...)` | query параметър (или поле от форма) | `.param("tokens", "100000")` |
| `.queryParam(име, стойности...)` | само query параметър | `.queryParam("role", "PHD")` |
| `.contentType(...)` | header `Content-Type` | `.contentType(MediaType.APPLICATION_JSON)` |
| `.content(String или byte[])` | тялото | `.content(jsonMapper.writeValueAsString(request))` |
| `.accept(MediaType...)` | header `Accept` | `.accept(MediaType.APPLICATION_JSON)` |
| `.header(име, стойности...)` | произволен header | `.header("X-Request-Id", "42")` |
| `.characterEncoding("UTF-8")` | кодировка на тялото | |

**Изпращане.** Подаваме заявката направо на `assertThat(...)` (една верига проверки) или викаме `.exchange()`
и получаваме `MvcTestResult` (няколко проверки върху един отговор, четене на стойности).

**Проверки на отговора:**

| Метод | Какво проверява |
|---|---|
| `.hasStatus(201)` / `.hasStatus(HttpStatus.CREATED)` | точен статус код |
| `.hasStatusOk()` | 200 |
| `.hasStatus2xxSuccessful()`, `.hasStatus4xxClientError()`, `.hasStatus5xxServerError()` | цяло семейство кодове |
| `.hasContentType(MediaType.APPLICATION_JSON)` | точен `Content-Type` |
| `.hasContentTypeCompatibleWith(...)` | съвместим тип (например и с `;charset=UTF-8`) |
| `.hasHeader(име, стойност)`, `.containsHeader(име)`, `.doesNotContainHeader(име)` | header-и |
| `.bodyJson()` | JSON проверки (по-долу) |
| `.bodyText()` | тялото като String, с всички String проверки на AssertJ |
| `.hasBodyTextEqualTo("28.00")` | точен текст на тялото |
| `.doesNotHaveFailed()`, `.hasFailed()`, `.failure()` | необработено изключение |
| `.debug()` | отпечатва цялата заявка и целия отговор в конзолата |

> 💡 Когато тест пада и не е ясно защо, сложете `.debug()` след `assertThat(...)`.

**JSON проверки след `.bodyJson()`:**

| Метод | Какво прави |
|---|---|
| `.extractingPath("$.client.name")` | вади стойност по JsonPath |
| `.hasPath("$.id")`, `.doesNotHavePath("$.password")` | дали полето съществува |
| `.hasPathSatisfying("$.busy", v -> assertThat(v).asBoolean().isFalse())` | проверка с ламбда |
| `.isLenientlyEqualTo(jsonMapper.writeValueAsString(expectedModel))` | сравнение, което допуска допълнителни полета и друг ред |
| `.isStrictlyEqualTo("...")` | строго сравнение |
| `.convertTo(AiModel.class)` | целият JSON като Java обект |

| След `extractingPath(...)` | Какво прави |
|---|---|
| `.isEqualTo(...)`, `.isNull()`, `.isNotNull()` | основните проверки |
| `.asString()`, `.asNumber()`, `.asBoolean()` | стойността като текст, число или boolean |
| `.asArray()` | масив: `.hasSize(4)`, `.contains(...)`, `.containsExactly(...)` |
| `.asMap()` | обект: `.containsKey("busy")` |
| `.convertTo(BIG_DECIMAL)` | **пари**, следва `.isEqualByComparingTo("0.50")` |
| `.convertTo(Client.class)` | вложеният обект като Java обект |

**Резултатът от заявката (`MvcTestResult`):**

```java
String json = result.getResponse().getContentAsString();   // тялото на отговора като текст
Integer id = JsonPath.read(json, "$.id");                  // стойност за следващата заявка
int status = result.getResponse().getStatus();
String type = result.getResponse().getHeader("Content-Type");
Exception e = result.getUnresolvedException();             // необработеното изключение, ако има
```

<a id="dirties-context"></a>
## 14. Състояние между тестовете: `@DirtiesContext`

Вдигането на приложението е бавно, затова **Spring пази вдигнатото приложение в кеш**. Всеки следващ тестов клас
със същата конфигурация получава **същото** приложение, със същите обекти в паметта. А ModelRent помни:

- `JobService` пази задачите и брояча за id;
- `ModelRepository` пази кой модел е зает;
- `ClientRepository` пази изразходваните токени.

Ако един тест стартира задача за `trakia-medium-1`, а друг очаква `busy: false`, резултатът зависи от реда на
изпълнение. Тестът е **нестабилен** (flaky): всеки сам е верен, а заедно си пречат.

```java
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class JobControllerIT { ... }
```

„След всеки тест в този клас изхвърли приложението.“ Следващият тест вдига ново: четири свободни модела,
нула задачи, нула изразходвани токени.

| `classMode` | Кога се изхвърля приложението |
|---|---|
| `AFTER_CLASS` (по подразбиране) | веднъж, след всички тестове в класа |
| `AFTER_EACH_TEST_METHOD` | след всеки тест |
| `BEFORE_CLASS` / `BEFORE_EACH_TEST_METHOD` | преди, ако друг клас може да е оставил „мръсно“ приложение |

⚠️ **Цената**: всеки тест вдига приложението наново (около секунда). Затова `@DirtiesContext` се слага само
в класове, чиито тестове **променят** състоянието. Тестове, които само четат, не се нуждаят от него.

> **Всеки тест подготвя сам всичко, което му трябва, и не разчита на остатъци от друг тест.**

---

<a id="mockito-bean"></a>
## 15. `@MockitoBean`: подмяна на външните системи

`POST /api/jobs/{id}/complete` минава през банката (`BillingService`) и имейла (`NotificationService`).
Симулираната банка бави 1,5 s и отказва около 1 от 10 плащания. Тест, който понякога пада без промяна в кода,
е по-лош от липсващ тест.

Решението: **подменяме само външното**. `@MockitoBean` слага Mockito mock в контейнера на Spring на мястото на
истинския bean. `JobService` получава mock-а и не разбира разликата. Всичко останало (маршрутите, JSON-ът,
`ApiExceptionHandler`, `JobService`, каталогът, калкулаторът) остава истинско.

```java
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CompleteJobMockitoIT {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    JsonMapper jsonMapper;

    @MockitoBean
    BillingService billingService;            // банката: mock

    @MockitoBean
    NotificationService notificationService;  // имейлът: mock (иначе чака 2 s)

    @Test
    void declinedPaymentChangesNothing() throws Exception {
        SubmitJobRequest request = new SubmitJobRequest("boris", "trakia-medium-1", 50_000);

        MvcTestResult submitted = mvc.post().uri("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request))
                .exchange();
        Integer id = JsonPath.read(submitted.getResponse().getContentAsString(), "$.id");
        assertThat(mvc.post().uri("/api/jobs/{id}/start", id)).hasStatus(200);

        doThrow(new PaymentDeclinedException("Card declined"))
                .when(billingService).charge(any(Client.class), any(BigDecimal.class));

        assertThat(mvc.post().uri("/api/jobs/{id}/complete", id))
                .hasStatus(409)
                .bodyJson().extractingPath("$.error").isEqualTo("Payment declined");

        // нищо не се е променило: видяно през други адреси
        assertThat(mvc.get().uri("/api/jobs/{id}", id))
                .bodyJson().extractingPath("$.status").isEqualTo("RUNNING");
        assertThat(mvc.get().uri("/api/models/{name}", "trakia-medium-1"))
                .bodyJson().extractingPath("$.busy").isEqualTo(true);
        verifyNoInteractions(notificationService);
    }
}
```

Mock-ът по подразбиране не прави нищо (всяко плащане минава мигновено). Отказ се урежда с `doThrow`,
а какво е таксувано се проверява с `verify`, както при Mockito:

```java
verify(billingService).charge(
    argThat(client -> client.getName().equals("boris")),   // кой клиент
    eq(new BigDecimal("14.00")));                          // каква сума
```

⚠️ `eq` за `BigDecimal` сравнява и scale-а: `14.00` не е равно на `14.0`.

⚠️ Всеки различен набор от `@MockitoBean` е **отделно** приложение за кеша на Spring. Затова `@MockitoBean`
в много класове прави тестовете по-бавни.

> 🎯 **Подменяме само външното: банката и имейла. Всичко наше остава истинско.**

---

<a id="integration-pitfalls"></a>
## 16. Често срещани грешки при интеграционните тестове

**Кое на кое ниво:**

| Въпрос | Ниво |
|---|---|
| Правилна ли е цената за 12 комбинации роля/размер/токени? | unit (`PriceCalculatorTest`) |
| `JobService` вика ли банката преди имейла? | unit с mock |
| Контролерът връща ли 404, когато моделът го няма? | интеграционен (`MockMvcTester`) |
| Целият път `submit → start` през два контролера работи ли? | интеграционен (`MockMvcTester`) |
| Може ли студент да наеме модел от браузъра? | E2E (Selenium) |

**Капани:**

| Капан | Симптом | Решение |
|---|---|---|
| Липсва `spring-boot-starter-webmvc-test` | `AutoConfigureMockMvc` не се намира | добави зависимостта |
| `@SpringBootTest` без `@AutoConfigureMockMvc` | „No qualifying bean of type MockMvcTester“ | добави анотацията |
| `BigDecimal` срещу `Double` | `expected: 0.50 but was: 0.5` | `convertTo(BIG_DECIMAL).isEqualByComparingTo("0.50")` |
| Няколко `assertThat(mvc.post()...)` | заявката се праща няколко пъти | `.exchange()` веднъж, после проверки върху резултата |
| Състояние между тестовете | тестът минава сам, пада с другите | `@DirtiesContext(AFTER_EACH_TEST_METHOD)` |
| Истинска банка в теста | бавен, понякога червен | `@MockitoBean` само за банката |
| Проверка само на статуса | `409` по грешна причина | проверявай и съобщението (`$.error`) |
| `assertThat` от друг пакет | непознати методи | `import static org.assertj.core.api.Assertions.assertThat;` |

---

## * Изпълнение на JUnit тест
### Eclipse IDE: 

![3  How to run test - 1](https://github.com/user-attachments/assets/3f1dcce7-4d8f-41e7-8d4b-074e3695015c)

![4  How to run test 2](https://github.com/user-attachments/assets/92ccbe7d-04d1-4226-8cea-7c57521b0e39)

### IntelliJ IDEA: 

![4  How to run test Intelij](https://github.com/user-attachments/assets/2d19bcb5-9a9a-4495-aa35-a2e210770409)

