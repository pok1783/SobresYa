# SaboresYa — pedidos a domicilio con patrones de diseño y Spring Boot

Proyecto final (Caso C) del curso **Modelos de Programación**.
SaboresYa es una plataforma de domicilios (ficticia) que conecta restaurantes con clientes. Este servicio web permite consultar restaurantes y su carta, armar un pedido con adiciones, elegir cómo se entrega, calcular el valor con la tarifa que convenga al cliente, confirmar o cancelar, cobrar con una pasarela externa (simulada) y consultar un resumen. Todo se guarda **en memoria**.

## 1. Cómo ejecutarlo

Requisitos: **Java 17 o superior** y **Maven**.

```bash
# Servicio web (http://localhost:8080)
mvn spring-boot:run

# Recomendado para probar: congela la hora a las 15:00 (los restaurantes tienen horario)
mvn spring-boot:run -Dspring-boot.run.arguments=--saboresya.hora-fija=15:00

# Dominio en consola, sin Spring (escenarios con verificaciones; termina con código 1 si algo falla)
mvn compile
java -cp target/classes com.saboresya.App
```

- Las pruebas de cada ruta (incluidos los errores) están en [`pruebas.http`](pruebas.http).
- La salida real de la consola (42 verificaciones en OK) está en [`docs/salida-consola.txt`](docs/salida-consola.txt).
- Parámetros del negocio en `src/main/resources/application.properties`.

### Estructura

```
saboresya/
|-- README.md
|-- pruebas.http
|-- docs/salida-consola.txt
`-- src/main/java/com/saboresya/
    |-- SaboresyaApplication.java   arranque de Spring Boot
    |-- App.java                    escenarios en consola (sin Spring)
    |-- dominio/                    Java puro, SIN Spring: patrones y reglas de negocio
    |   |-- adicion/ entrega/ error/ fachada/ observador/ pago/
    |   `-- pedido/ restaurante/ tarifa/ validacion/
    |-- config/                     Ensamblador (datos de ejemplo) y SaboresyaConfig (@Configuration)
    `-- web/                        controladores, DTO, Mapeador y ManejadorErrores
```

Regla de arquitectura: `dominio` no importa nada de Spring (se puede comprobar con `grep -r springframework src/main/java/com/saboresya/dominio`, que no devuelve nada). La configuración ensambla los objetos y la capa web solo llama a la fachada.

## 2. Tabla de patrones (11 patrones: 3 creacionales, 4 estructurales, 4 de comportamiento)

| # | Problema del sistema | Patrón | Categoría | Clases | Archivos (`dominio/…`) |
|---|---|---|---|---|---|
| P1 | Un pedido tiene muchos datos y varios son opcionales (edad, propina, notas, dirección, tipo de cliente) | **Builder** | Creacional | `PedidoBuilder` → `SolicitudPedido` | `pedido/PedidoBuilder.java`, `pedido/SolicitudPedido.java` |
| P2 | Cada tipo de entrega tiene costo, tiempo y reglas propias, y se agregarán más (dron) | **Factory Method** (con registro de creadores) | Creacional | `FabricaEntregas`, `CreadorEntrega`, `Entrega`, `EntregaMoto`, `EntregaBicicleta`, `EntregaRecoger` | `entrega/*.java` |
| P3 | El número de pedido debe ser único en toda la aplicación | **Singleton** (enum) | Creacional | `ConsecutivoPedidos` | `pedido/ConsecutivoPedidos.java` |
| P4 | Las adiciones se combinan libremente y cada una cambia precio y descripción | **Decorator** | Estructural | `ItemPedido`, `PlatoBase`, `Adicion`, `AdicionQuesoExtra`, `AdicionPapas`, `AdicionSalsa`, `AdicionBebida` | `adicion/*.java` |
| P5 | La pasarela externa usa otro formato (centavos, divisa aparte, códigos de texto) | **Adapter** | Estructural | `PasarelaPago` (objetivo), `AdaptadorPasarela`, `PasarelaBancoExterna` (adaptado) | `pago/*.java` |
| P6 | El cliente de la API no debe conocer disponibilidad, tarifa, validación, pago ni avisos | **Facade** | Estructural | `ServicioPedidos` | `fachada/ServicioPedidos.java` |
| P7 | Consultar la carta al sistema externo del restaurante es lento y se repite | **Proxy** (cache) | Estructural | `ProveedorCarta`, `CartaExternaSimulada`, `CartaConCache` | `restaurante/Carta*.java` |
| P9 | La tarifa se cobra distinto según el caso y debe poder cambiarse | **Strategy** | Comportamiento | `Tarifa`, `TarifaNormal`, `TarifaEnvioGratis`, `TarifaPrimerPedido`, `TarifaPremium`, `SelectorTarifa` | `tarifa/*.java` |
| P10 | Antes de crear el pedido hay varias validaciones que pueden variar | **Chain of Responsibility** | Comportamiento | `Validador` y 6 eslabones (`ValidadorRestauranteAbierto`, `…Disponibilidad`, `…MaxPlatos`, `…MontoMinimo`, `…Edad`, `…Entrega`) | `validacion/*.java` |
| P11 | El pedido pasa por estados con transiciones permitidas distintas | **State** | Comportamiento | `EstadoPedido`, `EstadoPendiente`, `EstadoConfirmado`, `EstadoCancelado`, `EstadoEntregado`, `Pedido` | `pedido/Estado*.java`, `pedido/Pedido.java` |
| P12 | Varias partes deben enterarse cuando un pedido cambia | **Observer** | Comportamiento | `ObservadorPedido`, `Evento`, `ResumenVentas`, `AvisoRestaurante`, `AvisoRepartidor`, `CorreoSimulado` | `observador/*.java` |

**Qué pasaría sin cada uno** (pregunta típica de la sustentación):

- **Builder**: un constructor de 9 parámetros con `null` por todos lados; fácil pasar los datos en el orden equivocado.
- **Factory Method**: un `if/else` por tipo de entrega repetido en el servicio; agregar el dron obligaría a editar código que ya funciona.
- **Singleton**: dos contadores darían ids repetidos. Es lo **único** global: el monto mínimo y demás parámetros *no* son singleton, se pasan por constructor (así se pueden cambiar en pruebas).
- **Decorator**: una subclase por cada combinación de adiciones (`HamburguesaConQuesoYPapas`, …): explosión de clases.
- **Adapter**: el formato del banco (centavos, `"00"`) se filtraría por todo el dominio; cambiar de banco rompería todo.
- **Facade**: el controlador tendría que conocer y coordinar 8 colaboradores; la lógica de negocio acabaría en la capa web.
- **Proxy**: cada consulta de carta pagaría la latencia del sistema externo (150 ms simulados).
- **Strategy**: un `if (tipoCliente …)` creciente dentro del cálculo del valor.
- **Chain of Responsibility**: un método gigante con todas las validaciones; imposible reordenar o agregar una sin tocar las demás.
- **State**: `if (estado == …)` repetido en confirmar, cancelar, pagar y entregar.
- **Observer**: el servicio tendría que llamar a mano al resumen, al restaurante, al repartidor y al correo; agregar un aviso nuevo obligaría a editarlo.

### Cómo colaboran (el caso de uso F2, crear un pedido)

1. `PedidoController.crear` convierte el JSON en `DatosPedido` y llama **una sola vez** a la **Facade** (`ServicioPedidos.crearPedido`).
2. La fachada pide la carta al **Proxy** (`CartaConCache`) y crea la **Entrega** con la **Fábrica**.
3. Por cada plato envuelve el `PlatoBase` en **Decorators** según las adiciones pedidas y arma la `SolicitudPedido` con el **Builder**.
4. La **Cadena** valida: restaurante abierto → disponibilidad → máximo de platos → monto mínimo → edad → reglas de la entrega.
5. El **Strategy** (`SelectorTarifa`) calcula el cobro con cada tarifa que aplica y elige la más barata para el cliente.
6. Se crea el `Pedido` (estado **State** = PENDIENTE) con un id del **Singleton**, se guarda y se **notifica** a los **Observers**.

Luego F4 y F5 pasan por el **State** (qué transiciones se permiten) y F5 por el **Adapter** (cobro con el banco); cada cambio vuelve a notificar a los observadores, y F6 solo lee el `ResumenVentas`.

## 3. Tabla de rutas

| Método | Ruta | Qué hace | Códigos |
|---|---|---|---|
| GET | `/api/restaurantes` | F1. Lista restaurantes (con si están abiertos ahora) | 200 |
| GET | `/api/restaurantes/{id}/carta` | F1. Carta del restaurante | 200, 404 |
| POST | `/api/pedidos` | F2. Crea un pedido y calcula el valor | 201, 400, 404, 409 |
| GET | `/api/pedidos/{id}` | F3. Consulta un pedido | 200, 400, 404 |
| POST | `/api/pedidos/{id}/confirmar` | F4. PENDIENTE → CONFIRMADO | 200, 404, 409 |
| POST | `/api/pedidos/{id}/cancelar` | F4. PENDIENTE o CONFIRMADO → CANCELADO | 200, 404, 409 |
| POST | `/api/pedidos/{id}/entregar` | CONFIRMADO → ENTREGADO (necesaria para llegar a ese estado) | 200, 404, 409 |
| POST | `/api/pedidos/{id}/pago` | F5. Cobra con la pasarela (cuerpo opcional `{"medioPago": "…"}`) | 200, 402, 404, 409 |
| GET | `/api/resumen` | F6. Pedidos, platos vendidos, ingresos | 200 |

Todos los errores devuelven `{"error": "mensaje"}`: **400** datos inválidos (monto mínimo, edad, dirección, JSON malo…), **404** no existe el recurso, **409** choca con el estado (cerrado, no disponible, transición no permitida), **402** el banco rechazó el pago.

Cuerpo de `POST /api/pedidos`:

```json
{
  "restauranteId": 1,
  "items": [ { "platoId": 101, "cantidad": 2, "adiciones": ["queso", "papas"] } ],
  "entrega": "MOTO",
  "direccion": "Calle 53 # 10-20",
  "tipoCliente": "OCASIONAL",
  "primerPedido": true,
  "edad": 25,
  "propina": 2000,
  "notas": "Sin cebolla"
}
```

Solo `restauranteId`, `items` y `entrega` son obligatorios. Adiciones disponibles: `queso`, `papas`, `salsa`, `bebida`. Entregas: `MOTO`, `BICICLETA`, `RECOGER`.

## 4. Diagramas de clases del dominio (Mermaid)

Se dividen en tres partes para que se lean bien. Las flechas siguen el código: **composición** (`*--`) cuando la clase *crea* el objeto y lo guarda; **agregación** (`o--`) cuando lo *recibe* por constructor o por un método de registro; **dependencia** (`..>`) cuando solo lo usa o lo devuelve.

### 4.1 Creación, Decorator, Factory Method y Proxy

```mermaid
classDiagram
    class PedidoBuilder {
        +restaurante(r) PedidoBuilder
        +agregarLinea(l) PedidoBuilder
        +entrega(e) PedidoBuilder
        +build() SolicitudPedido
    }
    class SolicitudPedido {
        +subtotal() int
        +cantidadPlatos() int
        +tieneRestringidos() boolean
    }
    class LineaPedido {
        <<record>>
    }
    class Restaurante {
        <<record>>
        +estaAbierto(hora) boolean
    }
    class Plato {
        <<record>>
    }
    class ItemPedido {
        <<interface>>
        +descripcion() String
        +precio() int
    }
    class PlatoBase
    class Adicion {
        <<abstract>>
        #envuelto : ItemPedido
    }
    class AdicionQuesoExtra
    class AdicionPapas
    class AdicionSalsa
    class AdicionBebida
    class CatalogoAdiciones {
        +registrar(clave, envoltorio)
        +aplicar(clave, item) ItemPedido
    }
    class Entrega {
        <<interface>>
        +tipo() String
        +costo() int
        +minutosEstimados() int
        +validar(platos, direccion)
    }
    class EntregaADomicilio {
        <<abstract>>
    }
    class EntregaMoto
    class EntregaBicicleta
    class EntregaRecoger
    class CreadorEntrega {
        <<interface>>
        +crear() Entrega
    }
    class FabricaEntregas {
        +registrar(clave, creador)
        +crear(clave) Entrega
    }
    class ProveedorCarta {
        <<interface>>
        +carta(restauranteId) List~Plato~
    }
    class CartaExternaSimulada
    class CartaConCache
    class ConsecutivoPedidos {
        <<enumeration>>
        +siguiente() long
    }

    PedidoBuilder ..> SolicitudPedido : crea
    PedidoBuilder o-- LineaPedido
    PedidoBuilder o-- Entrega
    PedidoBuilder o-- Restaurante
    SolicitudPedido o-- LineaPedido
    SolicitudPedido o-- Entrega
    SolicitudPedido o-- Restaurante
    LineaPedido o-- Plato
    LineaPedido o-- ItemPedido

    ItemPedido <|.. PlatoBase
    ItemPedido <|.. Adicion
    Adicion o-- ItemPedido : envuelve
    Adicion <|-- AdicionQuesoExtra
    Adicion <|-- AdicionPapas
    Adicion <|-- AdicionSalsa
    Adicion <|-- AdicionBebida
    PlatoBase o-- Plato
    CatalogoAdiciones ..> ItemPedido : envuelve

    Entrega <|.. EntregaADomicilio
    Entrega <|.. EntregaRecoger
    EntregaADomicilio <|-- EntregaMoto
    EntregaADomicilio <|-- EntregaBicicleta
    FabricaEntregas o-- CreadorEntrega
    CreadorEntrega ..> Entrega : crea

    ProveedorCarta <|.. CartaExternaSimulada
    ProveedorCarta <|.. CartaConCache
    CartaConCache o-- ProveedorCarta : delega en el real
    ProveedorCarta ..> Plato : devuelve
```

### 4.2 Strategy y Chain of Responsibility

```mermaid
classDiagram
    class Tarifa {
        <<interface>>
        +nombre() String
        +aplica(s) boolean
        +calcular(s) Cobro
    }
    class TarifaNormal
    class TarifaEnvioGratis
    class TarifaPrimerPedido
    class TarifaPremium
    class SelectorTarifa {
        +calcularMejor(s) Cobro
    }
    class Cobro {
        <<record>>
    }
    class SolicitudPedido
    class Validador {
        <<abstract>>
        -siguiente : Validador
        +validar(s)
        #comprobar(s)*
        +cadena(primero, resto)$
    }
    class ValidadorRestauranteAbierto
    class ValidadorDisponibilidad
    class ValidadorMaxPlatos
    class ValidadorMontoMinimo
    class ValidadorEdad
    class ValidadorEntrega

    Tarifa <|.. TarifaNormal
    Tarifa <|.. TarifaEnvioGratis
    Tarifa <|.. TarifaPrimerPedido
    Tarifa <|.. TarifaPremium
    SelectorTarifa o-- Tarifa : recibe la lista
    SelectorTarifa ..> Cobro : devuelve
    Tarifa ..> Cobro : devuelve
    Tarifa ..> SolicitudPedido : lee

    Validador <|-- ValidadorRestauranteAbierto
    Validador <|-- ValidadorDisponibilidad
    Validador <|-- ValidadorMaxPlatos
    Validador <|-- ValidadorMontoMinimo
    Validador <|-- ValidadorEdad
    Validador <|-- ValidadorEntrega
    Validador o-- Validador : siguiente
    Validador ..> SolicitudPedido : revisa
```

### 4.3 State, Adapter, Observer y Facade

```mermaid
classDiagram
    class Pedido {
        +confirmar()
        +cancelar()
        +entregar()
        +pagar(pasarela, medio)
    }
    class EstadoPedido {
        <<interface>>
        +nombre() String
        +confirmar(p)
        +cancelar(p)
        +entregar(p)
        +pagar(p, pasarela, medio)
    }
    class EstadoPendiente
    class EstadoConfirmado
    class EstadoCancelado
    class EstadoEntregado
    class SolicitudPedido
    class Cobro {
        <<record>>
    }
    class PasarelaPago {
        <<interface>>
        +cobrar(idPedido, totalPesos, medio) ResultadoPago
    }
    class AdaptadorPasarela
    class PasarelaBancoExterna {
        +procesarTransaccion(orden, centavos, divisa, instrumento)
    }
    class ResultadoPago {
        <<record>>
    }
    class ObservadorPedido {
        <<interface>>
        +alOcurrir(evento, pedido)
    }
    class ResumenVentas
    class AvisoRestaurante
    class AvisoRepartidor
    class CorreoSimulado
    class Resumen {
        <<record>>
    }
    class Evento {
        <<enumeration>>
    }
    class RepositorioPedidos {
        <<interface>>
    }
    class RepositorioPedidosMemoria
    class ProveedorCarta {
        <<interface>>
    }
    class CatalogoAdiciones
    class FabricaEntregas
    class SelectorTarifa
    class Validador
    class PedidoBuilder
    class ConsecutivoPedidos {
        <<enumeration>>
    }
    class DatosPedido {
        <<record>>
    }
    class Restaurante {
        <<record>>
    }
    class ServicioPedidos {
        +restaurantes() List
        +carta(id) List
        +crearPedido(datos) Pedido
        +consultar(id) Pedido
        +confirmar(id) Pedido
        +cancelar(id) Pedido
        +entregar(id) Pedido
        +pagar(id, medio) Pedido
        +resumen() Resumen
        +suscribir(observador)
    }

    Pedido *-- EstadoPedido : crea y guarda el estado
    Pedido o-- SolicitudPedido
    Pedido o-- Cobro
    Pedido ..> PasarelaPago : cobra con
    EstadoPedido <|.. EstadoPendiente
    EstadoPedido <|.. EstadoConfirmado
    EstadoPedido <|.. EstadoCancelado
    EstadoPedido <|.. EstadoEntregado
    EstadoPendiente ..> EstadoConfirmado : crea
    EstadoPendiente ..> EstadoCancelado : crea
    EstadoConfirmado ..> EstadoCancelado : crea
    EstadoConfirmado ..> EstadoEntregado : crea

    PasarelaPago <|.. AdaptadorPasarela
    AdaptadorPasarela o-- PasarelaBancoExterna : adapta
    PasarelaPago ..> ResultadoPago : devuelve

    ObservadorPedido <|.. ResumenVentas
    ObservadorPedido <|.. AvisoRestaurante
    ObservadorPedido <|.. AvisoRepartidor
    ObservadorPedido <|.. CorreoSimulado
    ResumenVentas ..> Resumen : devuelve
    ObservadorPedido ..> Evento : recibe

    RepositorioPedidos <|.. RepositorioPedidosMemoria

    ServicioPedidos o-- Restaurante
    ServicioPedidos o-- ProveedorCarta
    ServicioPedidos o-- CatalogoAdiciones
    ServicioPedidos o-- FabricaEntregas
    ServicioPedidos o-- SelectorTarifa
    ServicioPedidos o-- Validador
    ServicioPedidos o-- PasarelaPago
    ServicioPedidos o-- RepositorioPedidos
    ServicioPedidos o-- ResumenVentas
    ServicioPedidos o-- ObservadorPedido : avisa a
    ServicioPedidos ..> PedidoBuilder : usa
    ServicioPedidos ..> Pedido : crea
    ServicioPedidos ..> ConsecutivoPedidos : pide el id
    ServicioPedidos ..> DatosPedido : recibe
```

## 5. Diagrama de componentes

```mermaid
flowchart LR
    CL["Cliente HTTP<br/>(curl, Postman, navegador)"]
    PR[("application.properties")]
    BANCO["Pasarela de pago externa<br/>PasarelaBancoExterna (simulada)"]
    CARTAEXT["Sistema externo de cartas<br/>CartaExternaSimulada (simulado)"]
    subgraph APP["Aplicación Spring Boot"]
        WEB["Componente web<br/>PedidoController, RestauranteController,<br/>ResumenController, ManejadorErrores,<br/>DTO y Mapeador"]
        CFG["Componente de configuración<br/>SaboresyaConfig + Ensamblador<br/>(datos de ejemplo)"]
        DOM["Componente de dominio (sin Spring)<br/>ServicioPedidos (fachada) y los 11 patrones"]
    end
    CL -->|"HTTP + JSON<br/>(interfaz ofrecida: API REST)"| WEB
    WEB -->|"usa: ServicioPedidos"| DOM
    CFG -.->|"crea y conecta los objetos"| DOM
    PR -.->|"saboresya.*"| CFG
    DOM -->|"necesita: PasarelaPago<br/>(vía AdaptadorPasarela)"| BANCO
    DOM -->|"necesita: ProveedorCarta<br/>(vía CartaConCache)"| CARTAEXT
```

| Componente | Interfaz que ofrece | Interfaz que necesita |
|---|---|---|
| Web | API REST (tabla de rutas) | `ServicioPedidos` del dominio |
| Dominio | `ServicioPedidos` | `PasarelaPago`, `ProveedorCarta`, `RepositorioPedidos` (puertos que otros implementan) |
| Configuración | Beans de Spring (`Clock`, `ServicioPedidos`) | Constructores del dominio y propiedades |
| Pasarela externa | `procesarTransaccion(orden, centavos, divisa, instrumento)` | — |
| Sistema externo de cartas | `ProveedorCarta.carta(id)` | — |

## 6. Reglas de negocio y decisiones de diseño

| Regla / decisión | Valor | Dónde |
|---|---|---|
| Solo platos de la carta del restaurante y disponibles | no está en la carta → 404; no disponible → 409 | `ServicioPedidos`, `ValidadorDisponibilidad` |
| Máximo de platos por pedido | **10** (suma de cantidades) | `ValidadorMaxPlatos` |
| Monto mínimo | **$15.000** sobre el valor de los platos con adiciones (sin envío) | `ValidadorMontoMinimo` |
| Horario | cada restaurante tiene el suyo (soporta cruzar la medianoche); fuera de horario → 409 | `Restaurante`, `ValidadorRestauranteAbierto` |
| Productos restringidos (licor) | exigen `edad` y que sea **≥ 18** → 400 | `ValidadorEdad` |
| Moto y bicicleta | exigen dirección; la bicicleta lleva **máximo 4 platos** | `EntregaADomicilio`, `EntregaBicicleta` |
| Costos de entrega | moto $5.000 (30 min), bicicleta $3.000 (45 min), recoger $0 (20 min) | clases `Entrega*` |
| Tarifas | normal; **envío gratis** desde $50.000; **primer pedido** 15 % sobre los platos; **Premium** envío gratis + 5 % | clases `Tarifa*` |
| ¿Qué tarifa se cobra? | de las que aplican, la **más barata para el cliente** (así no depende del orden de la lista) | `SelectorTarifa` |
| Tipo de cliente | texto libre (`OCASIONAL` por defecto); uno desconocido cae en tarifa normal | `SolicitudPedido`, `Tarifa.aplica` |
| Estados | PENDIENTE → (confirmar) CONFIRMADO; PENDIENTE/CONFIRMADO → (cancelar) CANCELADO; CONFIRMADO → (entregar) ENTREGADO | `Estado*` |
| Pagar | permitido en PENDIENTE (lo confirma) y en CONFIRMADO sin pagar; nunca en CANCELADO/ENTREGADO ni dos veces | `EstadoPendiente`, `EstadoConfirmado` |
| Pago rechazado | 402; el pedido no cambia de estado | `Pedido.cobrar` |
| Cancelar un pedido ya pagado | se simula el reembolso: el resumen descuenta ingresos y platos | `ResumenVentas` |
| Carta cacheada | si el restaurante cambia su carta hay que llamar `CartaConCache.invalidar(id)` | `CartaConCache` |
| Concurrencia | las operaciones que modifican pedidos son `synchronized` (el servidor atiende en paralelo) | `ServicioPedidos` |
| Datos de ejemplo | 4 restaurantes con 3-4 platos (uno no disponible, dos con licor) y 3 tipos de entrega, creados en `config/Ensamblador` | `Ensamblador` |
| Ids de pedido | empiezan en 1001 | `ConsecutivoPedidos` |
| Simulación de fondos | el medio de pago `TARJETA_SIN_FONDOS` hace que el banco simulado rechace | `PasarelaBancoExterna` |

## 7. Cómo se extiende (el "cambio en vivo" de la sustentación)

Una clase nueva y **una línea** en `config/Ensamblador.java`; la lógica existente no se toca.

**Tarifa del 20 % para estudiantes**

```java
package com.saboresya.dominio.tarifa;

public final class TarifaEstudiante implements Tarifa {
    @Override public String nombre() { return "ESTUDIANTE"; }
    @Override public boolean aplica(SolicitudPedido s) { return "ESTUDIANTE".equalsIgnoreCase(s.tipoCliente()); }
    @Override public Cobro calcular(SolicitudPedido s) {
        return Cobro.de(nombre(), s, s.entrega().costo(), s.subtotal() * 20 / 100);
    }
}
```
Línea nueva en la lista de `SelectorTarifa`: `new TarifaEstudiante()`. Se prueba con `"tipoCliente": "ESTUDIANTE"`.

**Adición "salsa extra"**: clase `AdicionSalsaExtra extends Adicion` (dos métodos: nombre y costo) y la línea `.registrar("salsa-extra", AdicionSalsaExtra::new)`.

**Entrega por dron**: clase `EntregaDron extends EntregaADomicilio` y la línea `.registrar("DRON", EntregaDron::new)`.

**Otra validación** (por ejemplo, zona de cobertura): un `Validador` nuevo y una línea más en `Validador.cadena(...)`.

## 8. Aporte de cada integrante

> Completar con los datos reales del grupo (el historial de commits debe coincidir).

| Integrante | Aportes principales | Patrones / partes que puede explicar |
|---|---|---|
| (nombre 1) | | |
| (nombre 2) | | |
| (nombre 3) | | |
| (nombre 4) | | |

## 9. Reflexión

Integrar once patrones de diseño en un dominio puro de Java antes de conectarlo con Spring Boot permitió comprobar cómo las decisiones estructurales facilitan la evolución del software sin romper lo ya construido.

**Patrón más útil:** **Strategy** (junto con **Chain of Responsibility** y **State**) aportó el mayor valor práctico al flujo principal. Encapsular cada regla de cobro en una clase independiente (`TarifaNormal`, `TarifaEnvioGratis`, `TarifaPrimerPedido`, `TarifaPremium`) y delegar la decisión en `SelectorTarifa` eliminó por completo las cadenas de condicionales por tipo de cliente o monto. De forma similar, separar cada validación en eslabones de una cadena y modelar el ciclo de vida del pedido con **State** hizo que reglas complejas —como permitir el pago tanto en estado `PENDIENTE` como `CONFIRMADO` sin duplicar cobros ni permitir transiciones sobre pedidos cancelados— quedaran aisladas y fáciles de extender.

**Patrón más difícil de justificar o implementar:** El **Singleton** (`ConsecutivoPedidos`) fue el más delicado de justificar. Aunque garantiza que los identificadores de pedido (desde `1001`) sean únicos en toda la aplicación, introduce estado global compartido. Por ello decidimos limitar su uso estrictamente al consecutivo e inyectar el resto de parámetros de negocio (como el monto mínimo o el máximo de platos) por constructor desde `Ensamblador`, evitando acoplamientos ocultos y facilitando las pruebas. En cuanto a implementación, coordinar la **Facade** (`ServicioPedidos`) con tantos colaboradores sin convertirla en un *God Object* exigió delegar estrictamente la construcción en `PedidoBuilder` y `CatalogoAdiciones`, y los efectos secundarios en los **Observers** (`ResumenVentas`, `AvisoRestaurante`, `AvisoRepartidor`, `CorreoSimulado`).

**Dónde fue tentador usar condicionales (`if`):** En tres puntos clave: al calcular el precio de un plato con múltiples adiciones (resuelto con **Decorator**), al verificar si un pedido podía confirmarse, cancelarse o pagarse según su estado actual (resuelto con **State**), y al notificar los cambios de estado o reembolsos al resumen de ventas (resuelto con **Observer**). Mantener esos casos en clases polimórficas permitió que agregar una tarifa nueva o una adición extra requiera únicamente crear una clase y registrarla en la configuración.

**Qué haríamos distinto:** En una siguiente iteración reemplazaríamos el almacenamiento en memoria (`RepositorioPedidosMemoria`) por una base de datos relacional (como PostgreSQL o H2) implementando la interfaz `RepositorioPedidos` en una capa de infraestructura externa, manteniendo intacto el paquete `dominio`. Además, complementaríamos las pruebas de consola (`App.java`) y peticiones HTTP (`pruebas.http`) con pruebas unitarias automatizadas en JUnit para verificar cada eslabón de validación y transición de estado de forma aislada.