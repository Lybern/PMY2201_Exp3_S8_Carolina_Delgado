# AppVeterinaria — Actividad Formativa Semana 7 (PMY2201)

Reestructuración de la aplicación **Clínica Veterinaria** aplicando el patrón arquitectónico **MVVM (Model–View–ViewModel)** y los principios de diseño **SOLID** y **KISS** con Kotlin y Jetpack Compose.

## Estructura modular MVVM

```text
AppVeterinaria/
├── core/                         # Utilidades puras reutilizables (SRP)
│   └── util/
│       ├── Formato.kt            # Formateo CLP
│       ├── Seguridad.kt          # Hash SHA-256 con salt
│       └── Validaciones.kt       # Validaciones de correo, teléfono, contraseña y mascota
├── datos/                        # Capa Model (Kotlin puro, sin Compose ni androidx)
│   ├── model/
│   │   ├── Cliente.kt
│   │   ├── Mascota.kt
│   │   ├── Consulta.kt
│   │   ├── Producto.kt           # + CategoriaProducto
│   │   ├── Pedido.kt             # + EstadoPedido, subtotal, IVA 19%, total, progreso y calcularTotalConIva
│   │   └── ResumenVeterinaria.kt
│   └── repository/               # Interfaces (DIP/ISP) + implementaciones locales singleton (object)
│       ├── ClienteRepository.kt  # interface ClienteRepository + object ClienteRepositoryLocal
│       ├── ProductoRepository.kt # interface ProductoRepository + object ProductoRepositoryLocal
│       └── PedidoRepository.kt   # interface PedidoRepository + object PedidoRepositoryLocal
└── app/                          # Capas ViewModel y View
    ├── MainActivity.kt
    ├── viewmodel/
    │   ├── MainViewModel.kt      # Pantalla de inicio, métricas y resumen asíncrono
    │   ├── RegistroViewModel.kt  # Formularios de Clientes/Mascotas y creación/seguimiento de Pedidos
    │   └── ConsultaViewModel.kt  # Búsqueda y filtrado del catálogo de Productos y Servicios
    └── view/
        ├── VeterinariaMainScreen.kt # NavHost + Scaffold + conexión de ViewModels con viewModel { }
        ├── MainScreen.kt
        ├── RegistroScreen.kt
        ├── ConsultaScreen.kt
        ├── PedidosScreen.kt
        ├── components/           # BarraSuperiorConMenu, IndicadorProgresoCard, AvisoEstadoAnimado, ResumenSistemaCard, AnimacionVeterinariaLottie
        ├── navigation/Rutas.kt
        └── theme/                # Color.kt, Theme.kt, Type.kt
```

## Principios aplicados

- **MVVM y flujo unidireccional:** `View → ViewModel → Model`. Los ViewModels exponen estado observable mediante `mutableStateOf` con `private set` y las vistas solo renderizan estado y envían eventos.
- **SOLID:**
  - **S (Single Responsibility):** separación del antiguo repositorio y ViewModel monolíticos en 3 repositorios y 3 ViewModels enfocados.
  - **O / L (Open-Closed y Liskov):** nuevas implementaciones de repositorio (ej. remoto o falso para tests) reemplazan a las locales sin modificar los ViewModels.
  - **I (Interface Segregation):** una interfaz específica por entidad (`ClienteRepository`, `ProductoRepository`, `PedidoRepository`).
  - **D (Dependency Inversion):** todos los ViewModels reciben interfaces por constructor; las implementaciones concretas se inyectan únicamente en `viewModel { ... }`.
- **KISS:** sin frameworks de inyección innecesarios ni capas redundantes; código directo, legible y testeable.

## Pruebas unitarias y de integración

Ejecutar toda la suite de pruebas (módulos `:core`, `:datos` y `:app`):

```bash
cd AppVeterinaria
./gradlew :core:testDebugUnitTest :datos:testDebugUnitTest :app:testDebugUnitTest
```
