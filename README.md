# 🚕 Servicio de Taxis — Proyecto Final (Estructuras de Datos)

Sistema en **Java + Swing** con estructuras dinámicas **genéricas y propias** (sin `java.util.*` ni bases de datos):
Pila acotada, Cola, Cola de prioridad, Lista Circular Ordenada, Árbol BST y Grafo dirigido ponderado, más herencia de Nivel 1.

## Antes de grabar el video
Edite **`src/taxi/Equipo.java`** (número de equipo e integrantes): los nombres salen en la ventana y se imprimen en la
consola como **primera y última instrucción** del programa. Para el PDF edite el inicio de `docs/generar_reporte.py`.

## Compilar y ejecutar
Requiere JDK 8 o superior.

```bat
compilar.bat
ejecutar.bat
```

o a mano:

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out taxi.Main
```

### En NetBeans
1. *File → New Project → Java with Ant → Java Application* (sin crear clase principal).
2. Copie la carpeta `src/taxi` dentro del `src` del proyecto nuevo.
3. Clic derecho en `taxi.Main` → *Run File*. Si quiere usar el *GUI Builder*, cree un `JPanel Form` y reutilice los paneles de `taxi.gui`.

## Estructura
| Paquete | Contenido |
|---|---|
| `taxi.estructuras` | `Nodo<T>`, `Pila<T>`, `Cola<T>`, `ColaPrioridad<T>`, `ListaCircularOrdenada<T>`, `NodoArbol<T>`, `ArbolBST<T>`, `Grafo<T>` e interfaces propias (`ConClave`, `Visitante`, `Criterio`, `Etiquetador`, `Prioritario`) |
| `taxi.modelo` | Herencia Nivel 1: `Persona` → `ConductorTaxi`, `Pasajero` · `UnidadServicioTaxi` → `TaxiEstandar`, `TaxiEjecutivoVIP` · `MovimientoServicioTaxi` → `AbonoSaldoViaje`, `ConsultaTarifaRuta`, `CobroViajeFinalizado`, `TransferenciaReasignacionServicio` |
| `taxi.logica` | `Sistema` (reglas de integridad entre estructuras), `Validador`, `Persistencia` (java.io), `DatosEjemplo` |
| `taxi.gui` | `VentanaPrincipal` con 5 pestañas y lienzos vectoriales (`PanelCajas`, `PanelArbol`, `PanelGrafo`) |
| `pruebas/` | `PruebaLogica` (55 verificaciones por consola) y `Capturas` (genera las imágenes del reporte) |

## Módulos
1. **Conductores** — lista circular ordenada por RFC (insertar, buscar, modificar, eliminar, recorrer ciclo, navegar).
2. **Pasajeros** — lista circular ordenada por CURP; no se elimina con unidades ligadas ni turnos pendientes.
3. **Unidades** — lista circular por folio de 10 dígitos autogenerado (Estándar / VIP polimórficos) + **árbol BST** del pasajero (Inorden / Preorden / Postorden) dibujado.
4. **Despacho** — cola de prioridad (1 adulto mayor/movilidad, 2 corporativo/VIP, 3 general; FIFO por nivel), peek, contar, vacía.
5. **Movimientos** — lista circular por fecha, **pila de deserción (máx. 10)** con pop sincronizado y **grafo** de transferencias (BFS / DFS) dibujado.

## Persistencia
Los datos se guardan solos tras cada acción y al abrir se leen y se validan los enlaces circulares. Carpeta `datos/`:
`conductores_taxi.txt`, `pasajeros_taxi.txt`, `unidades_servicio.txt`, `movimientos_taxi.txt`, `fila_despacho.txt`, `pila_desercion.txt`.
El botón **Cargar datos de ejemplo** llena todo para la demostración y **Limpiar todo** lo vacía.

## Datos válidos para pruebas
- RFC: `PEGJ850312AB1` (4 letras + AAMMDD + 3 de homoclave) · CURP: `GOMA900515HJCRRL09` · Teléfono de 10 dígitos · Placas `JAL-1234`.

## Reglas de negocio destacadas
- Una unidad exige pasajero y conductor existentes; no se elimina si está **en viaje**, tiene **saldo ≠ 0** o tiene movimientos.
- Un conductor no se elimina si tiene unidades. Un pasajero no se elimina con unidades o turno en la fila.
- Cobro y transferencia exigen saldo suficiente; la transferencia exige folio destino existente y distinto del origen.
- Deserción (pop): valida que se pueda revertir, revierte saldos/estados y quita el movimiento de pila, lista y grafo.
- Despachar asigna (pone EN VIAJE) una unidad **DISPONIBLE** del contrato del pasajero; un *Cobro de viaje finalizado* la libera.

## Reporte
```bash
java -cp out Capturas capturas        # regenera las capturas (requiere pantalla)
python docs/generar_reporte.py        # genera EquipoXX_ProyectoFinal_ServicioTaxis.pdf (requiere: pip install reportlab)
```
