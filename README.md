# E-commerce E2E – Selenium WebDriver + Cucumber + Serenity BDD

## 1. Resumen

Proyecto de automatización de pruebas del flujo de ventas de [automationexercise.com](https://automationexercise.com), desarrollado para el curso **Calidad de Software (IDAT)**.

Valida de punta a punta las etapas críticas del negocio (**registro de usuario, inicio de sesión, carrito y checkout**), comprueba que el sistema bloquee los **errores de usuario** (casos negativos) y se ejecuta en **dos navegadores: Google Chrome y Microsoft Edge**, en paralelo.

Los escenarios están escritos con **Cucumber** en lenguaje Gherkin: las palabras clave en inglés (`Feature`, `Scenario`, `Given`, `When`, `Then`…) y el resto en español. Al terminar la ejecución se genera automáticamente un **reporte HTML de Serenity BDD** con cada escenario en cada navegador, sus pasos y una captura de pantalla por paso.

## 2. Tecnologías

| Herramienta | Versión | Uso |
|---|---|---|
| Java (JDK) | 17 o superior | Lenguaje |
| Apache Maven | 3.8 o superior | Build y gestión de dependencias |
| Selenium WebDriver | 4.53.0 | Automatización del navegador |
| Selenium Manager | incluido en Selenium | Gestión automática de drivers (chromedriver / msedgedriver) |
| Cucumber | 8.0.4 | Escenarios en Gherkin (`.feature`) y step definitions en Java |
| TestNG | 7.12.0 | Ejecuta los runners de Cucumber (`cucumber-testng`) |
| Serenity BDD | 5.4.2 | Reporte HTML (`serenity-cucumber`), gestión del navegador por escenario y capturas por paso |
| Maven Failsafe | 3.5.6 | Lanza un proceso por navegador (Chrome y Edge en paralelo) y marca el build como fallido si alguna prueba falla |

## 3. Entornos soportados

| Sistema operativo | Navegadores | Modo |
|---|---|---|
| Windows 10 / 11 | Chrome y Edge (últimas versiones) | Con ventana (por defecto) o headless |
| Linux (Ubuntu / Debian) | Chrome y Edge (últimas versiones) | Con ventana si hay entorno gráfico; headless en servidores o CI |

No hace falta descargar drivers: Selenium Manager detecta la versión instalada de cada navegador y descarga el driver compatible en la primera ejecución.

## 4. Requisitos previos

| Requisito | Verificación | Descarga |
|---|---|---|
| JDK 17 o superior | `java -version` | https://adoptium.net |
| Maven 3.8 o superior | `mvn -v` | https://maven.apache.org/download.cgi |
| Google Chrome | `chrome://settings/help` | https://www.google.com/chrome |
| Microsoft Edge | `edge://settings/help` | https://www.microsoft.com/edge (ya viene incluido en Windows) |
| Conexión a internet | — | Para acceder al sitio y descargar dependencias y drivers |

`java` y `mvn` deben estar en la variable de entorno `PATH`. Para la ejecución completa deben estar instalados **los dos navegadores**.

## 5. Ejecución

Todos los comandos se ejecutan desde la carpeta raíz del proyecto (la que contiene `pom.xml`) y son iguales en Windows (CMD o PowerShell) y en Linux.

> Las pruebas se ejecutan con **`mvn clean verify`** (no con `mvn clean test`). Es la forma estándar de Serenity: primero corren las pruebas, luego se genera el reporte y al final se decide si el build pasa o falla.

### 5.1 Obtener el proyecto

```bash
git clone https://github.com/MaxVasquezR/ecommerce-e2e-selenium-java.git
cd ecommerce-e2e-selenium-java
```

### 5.2 Ejecutar en paralelo (Chrome y Edge al mismo tiempo)

La ejecución en paralelo es la **forma predeterminada**: no hace falta agregar ninguna opción.

```bash
mvn clean verify
```

Qué sucede:

1. Se inician **dos procesos a la vez**, uno con Chrome y otro con Edge.
2. Cada navegador ejecuta los 14 escenarios: **28 ejecuciones** en total.
3. Al terminar ambos, Serenity genera el reporte con los resultados de los dos navegadores.
4. Si algún escenario falló, el build termina en `BUILD FAILURE` (el reporte ya quedó generado).

En la consola, las líneas de los dos navegadores se intercalan porque corren al mismo tiempo; cada escenario indica a cuál pertenece:

```
========== Inicio: Google Chrome ==========
========== Inicio: Microsoft Edge ==========
[RUN ] [CHROME] Compra completa desde el registro hasta la confirmación del pedido
   -> Given el visitante está en la página de inicio
   -> When se registra con un correo nuevo y completa todos los datos de la cuenta
      Correo del nuevo usuario: qa.tester.1a2b3c4d@example.com
...
[PASS] [CHROME] Compra completa desde el registro hasta la confirmación del pedido (21.3 s)
...
========== Fin: Microsoft Edge | OK: 14 | Fallidas: 0 | Omitidas: 0 ==========
========== Fin: Google Chrome | OK: 14 | Fallidas: 0 | Omitidas: 0 ==========
Tests run: 28, Failures: 0, Errors: 0, Skipped: 0
Results: 28 tests | 28 passed | 0 failed | 0 errors ...
Interactive Report: file:///.../target/site/serenity/index.html
BUILD SUCCESS
```

Al terminar, abre el reporte de Serenity con el comando de tu sistema (desde la misma carpeta del proyecto):

```bash
# Windows (CMD)
start target\site\serenity\index.html

# Windows (PowerShell)
Invoke-Item target\site\serenity\index.html

# Linux
xdg-open target/site/serenity/index.html

# WSL (Linux dentro de Windows)
explorer.exe "$(wslpath -w target/site/serenity/index.html)"
```

Estos mismos comandos sirven después de cualquier ejecución de las secciones 5.3 y 5.4.

Cómo funciona el paralelismo y por qué los navegadores no interfieren entre sí: sección 8.2.

### 5.3 Ejecutar solo algunos escenarios (por etiquetas)

Sirve para no correr las 28 ejecuciones cuando solo se quiere revisar una parte, por ejemplo solo el login después de un cambio. Cada `.feature` y cada escenario tiene **etiquetas** (`@login`, `@negativo`…); se eligen con `-Dtags` y **se siguen ejecutando en paralelo** en Chrome y Edge:

| Qué ejecutar | Comando |
|---|---|
| Un módulo | `mvn clean verify -Dtags="@login"` |
| Varios módulos | `mvn clean verify -Dtags="@login or @carrito"` |
| Solo los casos negativos | `mvn clean verify -Dtags="@negativo"` |
| Casos negativos de un módulo | `mvn clean verify -Dtags="@login and @negativo"` |
| Todo menos el flujo E2E | `mvn clean verify -Dtags="not @e2e"` |

Etiquetas disponibles:

| Etiqueta | Escenarios | Ejecuciones por navegador |
|---|---|---|
| `@compra` / `@e2e` | Flujo de compra completo | 1 |
| `@registro` | Registro nuevo y registro con correo repetido | 2 |
| `@login` | Login válido, 4 credenciales inválidas y 3 validaciones del formulario | 8 |
| `@carrito` | Varios productos y cantidad personalizada | 2 |
| `@checkout` | Checkout sin sesión | 1 |
| `@positivo` | Todos los casos positivos | 4 |
| `@negativo` | Todos los casos negativos | 9 |

Por ejemplo, `-Dtags="@carrito or @checkout"` ejecuta 3 escenarios en Chrome y los mismos 3 en Edge: `Tests run: 6`.

### 5.4 Ejecutar en un solo navegador

Al agregar `-Dbrowser`, la ejecución se hace solo en ese navegador (sin paralelo). Se puede combinar con `-Dtags`:

| Qué ejecutar | Comando |
|---|---|
| Todos los escenarios solo en Chrome | `mvn clean verify -Dbrowser=chrome` |
| Todos los escenarios solo en Edge | `mvn clean verify -Dbrowser=edge` |
| Algunos escenarios solo en Edge | `mvn clean verify -Dtags="@login" -Dbrowser=edge` |

En un solo navegador, la ejecución completa da `Tests run: 14, Failures: 0`.

### 5.5 Opciones adicionales

Se agregan a cualquiera de los comandos anteriores:

| Opción | Efecto | Ejemplo |
|---|---|---|
| `-Dheadless=true` | Ejecuta sin abrir la ventana del navegador (servidores o CI) | `mvn clean verify -Dheadless=true` |
| `-Dexplicit.wait.seconds=<n>` | Cambia el tiempo máximo de espera de los elementos (por defecto 15) | `mvn clean verify "-Dexplicit.wait.seconds=30"` |
| `-D<clave>=<valor>` | Sobrescribe cualquier valor de `config.properties` | `mvn clean verify -Dblock.ads=false` |

### 5.6 Ver el reporte de Serenity

El reporte se genera solo al terminar cualquiera de los comandos anteriores, en `target/site/serenity/index.html`. Los comandos para abrirlo están al final de la sección 5.2. También se puede abrir con doble clic en el archivo o pegando en el navegador la ruta que muestra la consola (`Interactive Report: file:///...`). No necesita servidor.

Para regenerar el reporte sin volver a ejecutar las pruebas (usa los resultados guardados en `target/site/serenity`):

```bash
mvn serenity:aggregate
```

### 5.7 Notas

- `mvn clean test` **no** ejecuta los escenarios: las pruebas E2E corren en la fase `verify` (plugin Failsafe).
- Las comillas en `-Dtags="..."` son necesarias porque las expresiones llevan espacios (`@login or @carrito`). En PowerShell, las opciones con puntos van completas entre comillas (`"-Dexplicit.wait.seconds=30"`); sin ellas, Maven muestra `Unknown lifecycle phase`.
- La primera ejecución tarda más, porque se descargan las dependencias y los drivers.
- `clean` borra la carpeta `target`, incluido el reporte anterior de Serenity.
- Si un escenario falla, el reporte queda disponible con el detalle del error y la captura del paso que falló, y el build termina en `BUILD FAILURE`.

## 6. Escenarios incluidos

Los escenarios están en `src/test/resources/features`, un archivo `.feature` por módulo:

| Archivo | Etiquetas | Escenarios |
|---|---|---|
| `compra/flujo_de_compra.feature` | `@compra @e2e` | Registro → logout → login → 2 productos al carrito → checkout (dirección, ítems y total) → pago → orden confirmada → eliminación de la cuenta |
| `registro/registro_de_usuario.feature` | `@registro` | Registro de un usuario nuevo (`@positivo`); registro con un correo ya existente (`@negativo`) |
| `inicio_de_sesion/inicio_de_sesion.feature` | `@login` | Login y logout válidos (`@positivo`); `Scenario Outline` de credenciales inválidas: contraseña incorrecta, correo no registrado, mayúsculas, inyección SQL (`@negativo`); `Scenario Outline` de validación del formulario: correo vacío, contraseña vacía, correo sin formato (`@negativo`) |
| `carrito/carrito_de_compras.feature` | `@carrito` | Varios productos desde el catálogo; cantidad personalizada (precio × cantidad) (`@positivo`) |
| `checkout/checkout.feature` | `@checkout` | Checkout bloqueado para un usuario sin sesión (`@negativo`) |

Son **14 ejecuciones por navegador** (28 con Chrome y Edge). Los datos de prueba son ficticios, y las cuentas creadas se eliminan por API al terminar cada escenario, aunque falle.

Ejemplo de escenario (palabras clave en inglés, contenido en español):

```gherkin
@negativo
Scenario Outline: Login rechazado con credenciales inválidas: <caso>
  Given existe un usuario registrado en la tienda
  When intenta iniciar sesión con el correo "<correo>" y la contraseña "<contraseña>"
  Then el sistema muestra el error de login "Your email or password is incorrect!"
  And la sesión no se inicia
  And permanece en la página de login

  Examples:
    | caso                  | correo                 | contraseña          |
    | Contraseña incorrecta | {correo registrado}    | ClaveIncorrecta#123 |
    | Correo no registrado  | {correo no registrado} | Cualquier#123       |
```

Los valores entre llaves (`{correo registrado}`, `{correo no registrado}`, `{contraseña en mayúsculas}`) se reemplazan durante la ejecución por los datos del usuario que crea el escenario.

## 7. Reportes

| Ubicación | Contenido |
|---|---|
| `target/site/serenity/index.html` | **Reporte de Serenity BDD** (principal): resumen con gráficos, módulos (features) y escenarios, resultado en cada navegador, pasos en Gherkin con una captura por paso y detalle del error en los que fallan |
| Consola | Avance en vivo: `[RUN ]`, `[PASS]`, `[FAIL]` o `[SKIP]` con el navegador, los pasos (`-> Given ...`), los mensajes del sistema y el resumen por navegador |
| `target/failsafe-reports/` | Resultados de TestNG por runner (`ChromeCucumberIT`, `EdgeCucumberIT`) |
| `target/screenshots/` | Capturas adicionales de los escenarios que fallan, con el navegador en el nombre del archivo |

### Cómo leer el reporte de Serenity

- Se abre con cualquier navegador (comandos en la sección 5.2); no necesita servidor.
- La pestaña de **requisitos** muestra los módulos según las carpetas de `features` (compra, registro, inicio de sesión, carrito, checkout) y el avance de cada uno.
- Cada escenario aparece **dos veces**, una por navegador, cada una con el **ícono del navegador** (Chrome o Edge) en el que se ejecutó.
- La sección **Tags** agrupa los resultados por las etiquetas de los `.feature` (`@login`, `@negativo`…); el número de cada etiqueta cuenta las ejecuciones de ambos navegadores (por ejemplo, `Login 16` = 8 en Chrome + 8 en Edge).
- Los `Scenario Outline` se muestran con su tabla de ejemplos y el resultado de cada fila.
- Cada paso guarda una captura del navegador al terminar; el paso que falla muestra el error y la captura del momento de la falla. Los mensajes del sistema (por ejemplo, el texto del error de login) aparecen junto a los pasos.
- Estados posibles: **Passing** (correcto), **Failed** (falló una validación), **Broken** (error inesperado, por ejemplo un elemento que no apareció), **Skipped** y **Pending** (paso sin implementar).

## 8. Arquitectura técnica

```
src/test/java/com/idat/qa
├── api/          Cliente de la API del sitio (preparación y limpieza de datos)
├── components/   Componentes reutilizables de la UI (header, modal del carrito, tabla del carrito)
├── config/       Lectura de config.properties
├── driver/       Creación del navegador (DriverFactory), integración con Serenity (ProjectDriverSource) y acceso (DriverManager)
├── listeners/    ConsoleReporter: plugin de Cucumber que muestra el avance en consola
├── models/       Modelos de datos (User, Product, CartItem, PaymentCard)
├── pages/        Page Objects
├── runners/      Runners de Cucumber: ChromeCucumberIT y EdgeCucumberIT
├── steps/        Step definitions (AccountSteps, CartSteps, CheckoutSteps), Hooks y TestContext
└── utils/        Datos de prueba y capturas
src/test/resources
├── features/            Escenarios en Gherkin, una carpeta por módulo
├── config.properties    URL, navegador, headless, tiempos de espera
└── serenity.conf        Configuración de Serenity: proyecto, capturas y navegador del proyecto
```

### 8.1 Capas

| Capa | Responsabilidad |
|---|---|
| `.feature` (Gherkin) | Qué se prueba, en lenguaje de negocio. No contiene selectores ni código |
| Step definitions (`steps/`) | Traducen cada paso a acciones sobre los Page Objects y hacen las validaciones |
| Page Objects (`pages/`, `components/`) | Únicos que conocen los selectores; exponen métodos de negocio |
| `driver/` | Crean y entregan el navegador |

- **Estado del escenario:** `TestContext` guarda los datos que comparten los steps (usuario, productos agregados, páginas). PicoContainer (`cucumber-picocontainer`) crea uno nuevo por escenario y lo inyecta en el constructor de cada clase de steps.
- **Navegador:** Serenity crea un navegador nuevo por escenario usando `ProjectDriverSource` (que llama a `DriverFactory`), toma las capturas de cada paso y lo cierra al terminar.
- **Esperas dinámicas:** se usa `WebDriverWait` en todas las interacciones, sin `Thread.sleep` ni esperas implícitas.
- **Aislamiento:** cada escenario usa un navegador nuevo y un usuario con correo único; las cuentas creadas se eliminan por API en el hook `@After`.
- **Configuración externa:** cualquier valor de `config.properties` se puede sobrescribir con `-D<clave>=<valor>`.

### 8.2 Ejecución en paralelo

Hay un runner de Cucumber por navegador (`ChromeCucumberIT` y `EdgeCucumberIT`). Maven Failsafe los lanza **en dos procesos (JVM) a la vez** (`forkCount=2`, `reuseForks=false`):

```
mvn clean verify
 ├── Proceso 1: ChromeCucumberIT → los 14 escenarios en Chrome, uno después de otro
 └── Proceso 2: EdgeCucumberIT   → los 14 escenarios en Edge, uno después de otro
                 ↓ (cuando terminan ambos)
     serenity:aggregate → reporte con los resultados de los dos navegadores
                 ↓
     failsafe:verify    → BUILD SUCCESS o BUILD FAILURE
```

El paralelismo es **entre navegadores**: dentro de un mismo navegador los escenarios se ejecutan de forma secuencial. Como cada navegador corre en su propio proceso, no comparten memoria y no pueden interferir entre sí:

| Recurso | Cómo se aísla |
|---|---|
| Navegador (WebDriver) | Cada proceso crea sus propios navegadores; además, Serenity crea uno nuevo por escenario |
| Datos de prueba | Cada escenario genera un usuario con correo único y lo elimina al terminar |
| Estado de Serenity y de Cucumber | Separado por proceso |
| Resultados del reporte | Cada runner fija la propiedad `context` de Serenity (`chrome` o `edge`), que forma parte del identificador de cada resultado: los de Chrome y Edge no se sobrescriben |
| Reporte final | Se genera una sola vez, cuando terminan los dos procesos |

Consideraciones:

- En consola se intercalan las líneas de ambos navegadores porque corren al mismo tiempo; cada escenario indica `[CHROME]` o `[EDGE]` y cada navegador cierra con su propio resumen.
- Se abren dos navegadores a la vez, lo que consume más memoria y CPU. En equipos con pocos recursos conviene agregar `-Dheadless=true` o ejecutar un navegador a la vez con `-Dbrowser`.
- Con `-Dbrowser=chrome` o `-Dbrowser=edge`, un perfil de Maven deja solo el runner de ese navegador.
- El sitio bajo prueba es público: si responde lento, las esperas explícitas se pueden ampliar con `-Dexplicit.wait.seconds=<n>`.
