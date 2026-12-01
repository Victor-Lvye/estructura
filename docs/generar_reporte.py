# -*- coding: utf-8 -*-
"""
Genera el reporte PDF del Proyecto Final.
  1) Edite NUMERO_EQUIPO e INTEGRANTES (orden alfabetico por primer apellido).
  2) (Opcional) regenere las capturas:  java -cp out Capturas capturas
  3) Ejecute:  python docs/generar_reporte.py     (desde la carpeta ServicioTaxis)
Requiere:  pip install reportlab
"""
import os
from reportlab.lib import colors
from reportlab.lib.pagesizes import letter
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.lib.enums import TA_JUSTIFY, TA_CENTER
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (SimpleDocTemplate, Paragraph, Spacer, Image, PageBreak, Table,
                                TableStyle, Preformatted, KeepTogether, Flowable)

# ------------------------------------------------------------------ DATOS DEL EQUIPO (EDITAR)
NUMERO_EQUIPO = "XX"
NOMBRE_TEMA = "ServicioTaxis"
INTEGRANTES = [            # ordenados alfabeticamente por primer apellido
    "Geovani Gael Carmona Barbosa",
    "Manuel Ángel Espinoza López",
    "Victor Manuel Leyva Perez",
]
MATERIA = "Estructuras de Datos (IH060)"
INSTITUCION = "Universidad de Guadalajara - Centro Universitario de la Costa Norte"   # AJUSTAR si aplica
CICLO = "Ciclo 2026B"
# ------------------------------------------------------------------------------------------------

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SALIDA = os.path.join(RAIZ, "Equipo%s_ProyectoFinal_%s.pdf" % (NUMERO_EQUIPO, NOMBRE_TEMA))

def registrar_fuentes():
    base = r"C:\Windows\Fonts"
    pares = [("Arial", "arial.ttf"), ("Arial-Bold", "arialbd.ttf"), ("Arial-Italic", "ariali.ttf"),
             ("Consolas", "consola.ttf")]
    ok = True
    for nombre, archivo in pares:
        ruta = os.path.join(base, archivo)
        if os.path.exists(ruta):
            pdfmetrics.registerFont(TTFont(nombre, ruta))
        else:
            ok = False
    return ok

CON_ARIAL = registrar_fuentes()
F = "Arial" if CON_ARIAL else "Helvetica"
FB = "Arial-Bold" if CON_ARIAL else "Helvetica-Bold"
FI = "Arial-Italic" if CON_ARIAL else "Helvetica-Oblique"
FC = "Consolas" if CON_ARIAL else "Courier"

AZUL = colors.HexColor("#444444")
estilos = getSampleStyleSheet()
normal = ParagraphStyle("n", parent=estilos["Normal"], fontName=F, fontSize=10, leading=14, alignment=TA_JUSTIFY, spaceAfter=6)
h1 = ParagraphStyle("h1", parent=normal, fontName=FB, fontSize=16, leading=20, textColor=AZUL, spaceBefore=6, spaceAfter=10, alignment=0)
h2 = ParagraphStyle("h2", parent=normal, fontName=FB, fontSize=12, leading=16, textColor=AZUL, spaceBefore=8, spaceAfter=4, alignment=0)
peq = ParagraphStyle("p", parent=normal, fontSize=8.5, leading=11, alignment=0, textColor=colors.HexColor("#444444"))
cod = ParagraphStyle("c", fontName=FC, fontSize=7.2, leading=9, backColor=colors.HexColor("#f4f4ee"),
                     borderColor=colors.HexColor("#cccccc"), borderWidth=0.5, borderPadding=4, spaceAfter=8)
centro = ParagraphStyle("ce", parent=normal, alignment=TA_CENTER)
portada_t = ParagraphStyle("pt", parent=normal, fontName=FB, fontSize=24, leading=30, alignment=TA_CENTER, textColor=AZUL)


def p(t, e=normal):
    return Paragraph(t, e)


def extraer(ruta, firma):
    """Devuelve el metodo/clase que empieza en la linea con 'firma' hasta su llave de cierre."""
    with open(os.path.join(RAIZ, ruta), encoding="utf-8") as f:
        lineas = f.read().split("\n")
    for i, l in enumerate(lineas):
        if firma in l:
            sangria = len(l) - len(l.lstrip())
            salida = [l]
            for m in lineas[i + 1:]:
                salida.append(m)
                if m.startswith(" " * sangria + "}") and len(m) - len(m.lstrip()) == sangria:
                    break
            return "\n".join(salida)
    return "(fragmento no encontrado: %s)" % firma


class Diagrama(Flowable):
    """Diagrama de clases de las 3 jerarquias de herencia de Nivel 1."""
    W, H = 17.4 * cm, 10.2 * cm

    def wrap(self, aw, ah):
        return self.W, self.H

    def caja(self, c, x, y, w, titulo, atrib, abstracta=False):
        h = 14 + 10 * len(atrib) + 6
        c.setFillColor(colors.HexColor("#ffffff") if not abstracta else colors.HexColor("#eeeeee"))
        c.setStrokeColor(AZUL)
        c.setLineWidth(1)
        c.rect(x, y - h, w, h, fill=1, stroke=1)
        c.setFillColor(colors.black)
        c.setFont(FB if not abstracta else FB, 7.6)
        c.drawCentredString(x + w / 2, y - 10, ("<<abstract>> " if abstracta else "") + titulo)
        c.line(x, y - 14, x + w, y - 14)
        c.setFont(F, 6.4)
        for i, a in enumerate(atrib):
            c.drawString(x + 3, y - 23 - 10 * i, a)
        return h

    def flecha(self, c, x1, y1, x2, y2):
        c.setStrokeColor(AZUL)
        c.setFillColor(colors.white)
        c.line(x1, y1, x2, y2)
        # triangulo hueco (herencia) en el extremo superior (clase base)
        c.setLineWidth(1)
        p_ = c.beginPath()
        p_.moveTo(x2, y2)
        p_.lineTo(x2 - 4, y2 - 8)
        p_.lineTo(x2 + 4, y2 - 8)
        p_.close()
        c.drawPath(p_, fill=1, stroke=1)

    def draw(self):
        c = self.canv
        top = self.H - 4
        cols = [(0, 5.5 * cm), (5.9 * cm, 5.5 * cm), (11.8 * cm, 5.6 * cm)]
        # Jerarquia 1: Persona
        x, w = cols[0]
        hb = self.caja(c, x, top, w, "Persona", ["- nombre", "- apellidos", "- telefono", "- correo",
                                                 "+ getClave() : String", "+ aLinea() : String"], True)
        y2 = top - hb - 36
        self.caja(c, x, y2, w, "ConductorTaxi", ["- rfc  (clave)", "- numeroLicencia", "- baseAsignada", "- salario"])
        self.caja(c, x, y2 - 80, w, "Pasajero", ["- curp  (clave)", "- tipoPasajero : TipoPasajero",
                                                 "- direccionFrecuente", "- fechaRegistro"])
        self.flecha(c, x + w / 2, y2, x + w / 2, top - hb)
        # Jerarquia 2: Unidad
        x, w = cols[1]
        hb = self.caja(c, x, top, w, "UnidadServicioTaxi", ["- folioUnidad (10 digitos, clave)", "- placas", "- modeloVehiculo",
                                                            "- zonaBase", "- saldoMonedero", "- estado : EstadoServicio",
                                                            "- curpPasajero  - rfcConductor", "+ getModalidad()  + getTarifaReferencia()"], True)
        y2 = top - hb - 36
        self.caja(c, x, y2, w, "TaxiEstandar", ["- tarifaBanderazo", "- capacidadPasajeros"])
        self.caja(c, x, y2 - 52, w, "TaxiEjecutivoVIP", ["- aireAcondicionado", "- wifiABordo", "- tarifaPreferencial"])
        self.flecha(c, x + w / 2, y2, x + w / 2, top - hb)
        # Jerarquia 3: Movimiento
        x, w = cols[2]
        hb = self.caja(c, x, top, w, "MovimientoServicioTaxi", ["- idMovimiento", "- fechaHora", "- monto", "- folioUnidadOrigen",
                                                               "+ validarAplicacion() / aplicar() / revertir()"], True)
        y2 = top - hb - 36
        self.caja(c, x, y2, w, "AbonoSaldoViaje", [" (suma al monedero)"])
        self.caja(c, x, y2 - 38, w, "ConsultaTarifaRuta", ["- ruta"])
        self.caja(c, x, y2 - 76, w, "CobroViajeFinalizado", ["- estadoPrevio"])
        self.caja(c, x, y2 - 114, w, "TransferenciaReasignacionServicio", ["- folioUnidadDestino"])
        self.flecha(c, x + w / 2, y2, x + w / 2, top - hb)


def numerar(canvas, doc):
    canvas.saveState()
    canvas.setFont(F, 8)
    canvas.setFillColor(colors.gray)
    canvas.drawString(2 * cm, 1.2 * cm, "Equipo %s - Proyecto Final: Servicio de Taxis" % NUMERO_EQUIPO)
    canvas.drawRightString(letter[0] - 2 * cm, 1.2 * cm, "Pagina %d" % doc.page)
    canvas.restoreState()


def construir():
    d = SimpleDocTemplate(SALIDA, pagesize=letter, leftMargin=2 * cm, rightMargin=2 * cm, topMargin=2 * cm, bottomMargin=2 * cm,
                          title="Proyecto Final - Servicio de Taxis", author="Equipo " + NUMERO_EQUIPO)
    s = []
    # ---------------------------------------------------------------- portada
    s += [Spacer(1, 2 * cm), p(INSTITUCION, centro), p(CICLO, centro), Spacer(1, 1.2 * cm),
          p(MATERIA, ParagraphStyle("m", parent=centro, fontName=FB, fontSize=14, leading=18)), Spacer(1, 1.5 * cm),
          p("PROYECTO FINAL", portada_t), Spacer(1, 0.3 * cm),
          p("Sistema Integral de Gesti&oacute;n de Datos Mediante Estructuras Din&aacute;micas No Lineales y Lineales",
            ParagraphStyle("st", parent=centro, fontName=FB, fontSize=13, leading=17)),
          Spacer(1, 0.6 * cm),
          p("Tema: 13 - Servicio de Taxis", ParagraphStyle("t", parent=centro, fontName=FB, fontSize=14, textColor=AZUL)),
          Spacer(1, 1.5 * cm), p("<b>Equipo %s</b>" % NUMERO_EQUIPO, ParagraphStyle("e", parent=centro, fontSize=13)),
          Spacer(1, 0.4 * cm), p("Integrantes (orden alfab&eacute;tico por primer apellido):", centro)]
    for n in INTEGRANTES:
        s.append(p(n, ParagraphStyle("i", parent=centro, fontName=FB, fontSize=11)))
    s += [Spacer(1, 2 * cm), p("Fecha de entrega: 1 de diciembre de 2026", centro), PageBreak()]

    # ---------------------------------------------------------------- 1. dominio
    s += [p("1. Descripci&oacute;n del dominio", h1),
          p("El dominio elegido es el <b>servicio de taxis</b> de una central o sitio: se registran conductores, pasajeros, unidades/contratos "
            "de servicio y los movimientos de saldo y cobro de cada unidad; los pasajeros piden taxi en una fila con prioridad. "
            "Es un tema con relaciones naturales entre entidades (un pasajero tiene varias unidades; cada unidad tiene un conductor responsable; "
            "los movimientos transfieren saldo entre unidades), lo que permite justificar cada estructura: listas circulares ordenadas para los "
            "cat&aacute;logos (rondas de supervisi&oacute;n y navegaci&oacute;n continua), una fila de prioridad para la central, un &aacute;rbol "
            "BST para clasificar los servicios de cada pasajero, una pila acotada para deshacer movimientos y un grafo ponderado para las "
            "transferencias entre unidades."),
          p("Jerarqu&iacute;a de herencia de Nivel 1", h2),
          p("Se implementaron tres clases base abstractas, cada una con subclases que heredan directamente de ellas (un solo nivel). "
            "Las tres implementan <font name='%s'>ConClave</font> (su clave primaria como texto) y sobrescriben <font name='%s'>equals</font>, "
            "<font name='%s'>hashCode</font> y <font name='%s'>toString</font>." % (FC, FC, FC, FC)),
          Diagrama(), p("Figura 1. Diagrama de clases de las jerarqu&iacute;as de herencia (Nivel 1). Clases base abstractas en gris.", peq),
          Spacer(1, 6)]
    tabla = [["M&oacute;dulo", "Estructura", "Clave / criterio", "Clases"],
             ["1 Conductores", "Lista circular ordenada", "RFC", "ConductorTaxi"],
             ["2 Pasajeros", "Lista circular ordenada", "CURP", "Pasajero"],
             ["3 Unidades", "Lista circular ordenada + &Aacute;rbol BST", "Folio 10 d&iacute;gitos (BST por pasajero)", "TaxiEstandar, TaxiEjecutivoVIP"],
             ["4 Despacho", "Cola din&aacute;mica de prioridad", "Prioridad 1-3 y FIFO", "TurnoDespacho"],
             ["5 Movimientos", "Lista circular + Pila acotada (10) + Grafo", "Fecha-hora; folios (v&eacute;rtices)", "Abono, Consulta, Cobro, Transferencia"]]
    t = Table([[p(c, ParagraphStyle("tc", parent=normal, fontSize=8.5, leading=10.5, alignment=0)) for c in fila] for fila in tabla],
              colWidths=[3 * cm, 5.2 * cm, 4.6 * cm, 4.2 * cm])
    t.setStyle(TableStyle([("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#e8e8e8")), ("GRID", (0, 0), (-1, -1), 0.5, colors.gray),
                           ("VALIGN", (0, 0), (-1, -1), "TOP")]))
    s += [t, PageBreak()]

    # ---------------------------------------------------------------- 2. arquitectura
    s += [p("2. Arquitectura del sistema", h1),
          p("El proyecto se divide en cuatro paquetes para separar el almacenamiento din&aacute;mico de la presentaci&oacute;n:"),
          p("&bull; <b>taxi.estructuras</b>: estructuras gen&eacute;ricas propias (sin <font name='%s'>java.util</font>). "
            "&bull; <b>taxi.modelo</b>: jerarqu&iacute;as de herencia y reglas propias de cada clase. "
            "&bull; <b>taxi.logica</b>: <font name='%s'>Sistema</font> (integridad entre estructuras), <font name='%s'>Validador</font>, "
            "<font name='%s'>Persistencia</font> y datos de ejemplo. "
            "&bull; <b>taxi.gui</b>: ventana Swing con cinco m&oacute;dulos y los lienzos vectoriales." % (FC, FC, FC, FC)),
          p("Nodos y estructuras (todas gen&eacute;ricas)", h2),
          p("<b>Nodo&lt;T&gt;</b> guarda un dato y un puntero <i>siguiente</i>; todas las estructuras lineales se construyen con &eacute;l. "
            "<b>Pila&lt;T&gt;</b> (LIFO) mantiene el puntero <i>tope</i> y una capacidad opcional: con capacidad 10 el <i>push</i> n&uacute;mero 11 "
            "recorre hasta el pen&uacute;ltimo nodo y desconecta el de la base. <b>Cola&lt;T&gt;</b> (FIFO) usa punteros <i>frente</i> y <i>fin</i> "
            "(O(1) al encolar y desencolar). <b>ColaPrioridad&lt;T extends Prioritario&gt;</b> inserta ordenada por prioridad avanzando mientras el "
            "siguiente tenga prioridad menor o <i>igual</i>, lo que conserva FIFO dentro de cada nivel."),
          p("<b>ListaCircularOrdenada&lt;T extends ConClave&gt;</b> conserva solo el puntero <i>ultimo</i>; <i>ultimo.siguiente</i> es el primero, "
            "as&iacute; que insertar al inicio o al final no rompe la circularidad. Mantiene un <i>cursor</i> para la navegaci&oacute;n c&iacute;clica "
            "(siguiente/anterior), rechaza claves duplicadas y todos los recorridos usan el contador <i>tamano</i> para dar exactamente una vuelta. "
            "<b>ArbolBST&lt;T extends ConClave&gt;</b> usa <i>NodoArbol&lt;T&gt;</i> (hijos izquierdo y derecho) con inserci&oacute;n, b&uacute;squeda, "
            "eliminaci&oacute;n y recorridos Inorden, Preorden y Postorden. <b>Grafo&lt;T extends ConClave&gt;</b> es dirigido y ponderado con listas "
            "de adyacencia hechas con nodos (<i>Vertice</i> y <i>Arista</i>); BFS usa la Cola propia y DFS usa la Pila propia."),
          p("Integraci&oacute;n entre estructuras", h2),
          p("&bull; Las unidades exigen un pasajero (CURP) y un conductor (RFC) existentes; el folio de 10 d&iacute;gitos se genera con un "
            "generador propio y se verifica contra la lista circular.<br/>"
            "&bull; El &aacute;rbol BST de un pasajero se arma con sus unidades en el orden de alta, por lo que su forma depende de los folios.<br/>"
            "&bull; La fila de despacho valida la CURP contra la lista de pasajeros, bloquea turnos duplicados y, al despachar, pone EN_VIAJE una unidad "
            "disponible del contrato del pasajero.<br/>"
            "&bull; Cada movimiento se inserta en la lista circular por fecha y se apila en la pila acotada; la <i>deserci&oacute;n</i> (pop) "
            "valida que se pueda revertir, revierte saldos y estados, quita el movimiento de la pila y de la lista y regenera el grafo.<br/>"
            "&bull; Un pasajero no se elimina si tiene unidades o turnos pendientes; una unidad no se elimina en viaje, con saldo pendiente o con "
            "movimientos; un conductor no se elimina si tiene unidades.<br/>"
            "&bull; Despu&eacute;s de cada acci&oacute;n se refrescan todas las vistas y se guardan los archivos (<font name='%s'>java.io</font>); "
            "al abrir se reconstruyen los nodos y se validan los enlaces circulares." % FC),
          p("Polimorfismo", h2),
          p("Las estructuras reciben referencias de la clase base (por ejemplo <font name='%s'>ListaCircularOrdenada&lt;UnidadServicioTaxi&gt;</font>) "
            "y almacenan indistintamente <font name='%s'>TaxiEstandar</font> y <font name='%s'>TaxiEjecutivoVIP</font>; los movimientos redefinen "
            "<font name='%s'>validarAplicacion</font>, <font name='%s'>aplicar</font> y <font name='%s'>revertir</font>, por lo que "
            "<font name='%s'>Sistema</font> opera sin conocer el tipo concreto." % (FC, FC, FC, FC, FC, FC, FC)),
          PageBreak()]

    # ---------------------------------------------------------------- 3. evidencias
    s += [p("3. Evidencias gr&aacute;ficas", h1)]
    caps = [("01_conductores.png", "Figura 2. M&oacute;dulo 1: lista circular ordenada por RFC, con la flecha ultimo.siguiente -> primero y el recorrido de una vuelta."),
            ("02_pasajeros.png", "Figura 3. M&oacute;dulo 2: lista circular ordenada por CURP con la prioridad de cada pasajero."),
            ("03_unidades_arbol.png", "Figura 4. M&oacute;dulo 3: lista circular de unidades y &aacute;rbol BST de servicios del pasajero (recorrido Inorden)."),
            ("04_despacho.png", "Figura 5. M&oacute;dulo 4: fila de prioridad (frente: prioridad 1; al final prioridad 3)."),
            ("05_movimientos_pila_grafo.png", "Figura 6. M&oacute;dulo 5: lista circular por fecha, pila de deserci&oacute;n (tope #7) y grafo de transferencias con recorrido BFS."),
            ("06_validacion_campos_vacios.png", "Figura 7. Validaci&oacute;n de campos vac&iacute;os."),
            ("07_validacion_pila_vacia.png", "Figura 8. Protecci&oacute;n ante la pila vac&iacute;a (deserci&oacute;n sin movimientos)."),
            ("08_validacion_fila_vacia.png", "Figura 9. Protecci&oacute;n ante la fila vac&iacute;a (despacho sin pasajeros).")]
    for archivo, pie in caps:
        ruta = os.path.join(RAIZ, "capturas", archivo)
        if os.path.exists(ruta):
            ancho = 17 * cm
            alto = ancho * 820.0 / 1360.0
            s.append(KeepTogether([Image(ruta, width=ancho, height=alto), p(pie, peq), Spacer(1, 6)]))
    s.append(PageBreak())

    # ---------------------------------------------------------------- 4. codigo
    s += [p("4. C&oacute;digo representativo", h1),
          p("Autor&iacute;a: Equipo %s. Fragmentos del c&oacute;digo fuente propio del proyecto (no se utiliz&oacute; ninguna clase de "
            "<font name='%s'>java.util</font> ni bases de datos)." % (NUMERO_EQUIPO, FC)),
          p("Nodo gen&eacute;rico", h2),
          Preformatted(extraer("src/taxi/estructuras/Nodo.java", "public class Nodo<T>"), cod),
          p("Inserci&oacute;n ordenada en la lista circular", h2),
          Preformatted(extraer("src/taxi/estructuras/ListaCircularOrdenada.java", "public void insertar(T dato)"), cod),
          p("Inserci&oacute;n en la fila de prioridad (FIFO por nivel)", h2),
          Preformatted(extraer("src/taxi/estructuras/ColaPrioridad.java", "public void encolar(T dato)"), cod),
          p("Push de la pila acotada a 10", h2),
          Preformatted(extraer("src/taxi/estructuras/Pila.java", "public T push(T dato)"), cod),
          PageBreak()]

    # ---------------------------------------------------------------- 5. cuestionario
    s += [p("5. Cuestionario de evaluaci&oacute;n t&eacute;cnica", h1)]
    qa = [
        ("Pregunta 1. &iquest;Por qu&eacute; la gesti&oacute;n din&aacute;mica de memoria basada en nodos resulta m&aacute;s eficiente para estructuras como Pilas y Colas en comparaci&oacute;n con arreglos de tama&ntilde;o fijo?",
         "Con nodos, cada elemento se reserva solo cuando llega, por lo que la memoria usada es proporcional a los elementos reales y no hay un l&iacute;mite "
         "arbitrario ni espacio desperdiciado. Las operaciones fundamentales son O(1) y no mueven datos: en la pila, <i>push</i> y <i>pop</i> solo cambian el puntero "
         "<i>tope</i>; en la cola, <i>encolar</i> y <i>desencolar</i> solo cambian <i>fin</i> y <i>frente</i>. Con un arreglo fijo hay que decidir una capacidad de antemano "
         "(si es chica se desborda, si es grande se desperdicia), y una cola implementada sobre un arreglo obliga a desplazar elementos o a manejar &iacute;ndices circulares "
         "para no desperdiciar los huecos del inicio; agrandar el arreglo exige copiar todos los elementos (O(n)). Con nodos, adem&aacute;s, insertar o quitar en medio "
         "(como en la fila de prioridad o la lista circular ordenada) solo reasigna punteros, sin desplazar el resto. El costo es un puntero extra por nodo y menor "
         "localidad de cach&eacute;, que aqu&iacute; es irrelevante frente a la flexibilidad."),
        ("Pregunta 2. Explique c&oacute;mo se garantiza la circularidad en una Lista Circular Enlazada y cu&aacute;les son las precauciones necesarias para evitar ciclos infinitos durante los recorridos.",
         "La lista guarda un &uacute;nico puntero, <i>ultimo</i>, y se mantiene el invariante <i>ultimo.siguiente = primero</i>. Al insertar en una lista vac&iacute;a el nodo "
         "se apunta a s&iacute; mismo; al insertar antes del primero se hace <i>nuevo.siguiente = primero</i> y <i>ultimo.siguiente = nuevo</i>; al insertar despu&eacute;s del "
         "&uacute;ltimo se actualiza <i>ultimo = nuevo</i>, que hereda el enlace al primero. Al eliminar se reajusta <i>previo.siguiente</i> y, si se borra el &uacute;ltimo, "
         "<i>ultimo</i> pasa al previo; con un solo nodo la lista queda vac&iacute;a (<i>ultimo = null</i>). Como ning&uacute;n nodo apunta a null, un recorrido con "
         "<i>while (actual != null)</i> no terminar&iacute;a nunca; por eso todos los recorridos y b&uacute;squedas son <b>acotados</b>: se recorren exactamente "
         "<i>tamano</i> nodos con un <i>for</i> (o hasta volver al primero). Tambi&eacute;n se protege la lista vac&iacute;a antes de operar, la b&uacute;squeda corta "
         "cuando la clave ya es mayor (est&aacute; ordenada), y al cargar archivos <i>enlacesValidos()</i> comprueba que, tras una vuelta, se regresa al primero y que el orden es estricto."),
        ("Pregunta 3. En el &Aacute;rbol o Grafo implementado, &iquest;cu&aacute;l es la complejidad algor&iacute;tmica (O) de las operaciones de b&uacute;squeda e inserci&oacute;n y c&oacute;mo afecta la falta de balanceo al rendimiento?",
         "<b>&Aacute;rbol BST:</b> la b&uacute;squeda y la inserci&oacute;n cuestan O(h), con h la altura. Si est&aacute; razonablemente balanceado h &asymp; log2(n) y ambas son "
         "O(log n); sin balanceo, en el peor caso (claves insertadas ya ordenadas) el &aacute;rbol degenera en una lista y h = n, por lo que ambas pasan a O(n). Nuestro BST no se "
         "auto-balancea (como se pide), y la altura que se muestra en pantalla lo evidencia: un pasajero cuyas unidades se dieron de alta con folios crecientes produce una cadena. "
         "Un AVL o rojo-negro mantendr&iacute;a h = O(log n) a costa de rotaciones. <b>Grafo (listas de adyacencia):</b> buscar un v&eacute;rtice es O(V), agregar un v&eacute;rtice "
         "O(V) (se busca y se enlaza al final), agregar o acumular una arista O(grado), y BFS/DFS cuestan O(V + A)."),
        ("Pregunta 4. &iquest;C&oacute;mo se aplica el polimorfismo al almacenar objetos de diferentes subclases (Nivel 1) dentro de un mismo nodo gen&eacute;rico en la Pila, Cola, Lista Circular o &Aacute;rbol/Grafo?",
         "Los nodos y las estructuras son gen&eacute;ricos, y el par&aacute;metro de tipo se instancia con la <b>clase base</b>: <i>ListaCircularOrdenada&lt;UnidadServicioTaxi&gt;</i> "
         "o <i>Pila&lt;MovimientoServicioTaxi&gt;</i>. Por el principio de sustituci&oacute;n, un <i>TaxiEstandar</i> y un <i>TaxiEjecutivoVIP</i> (o un abono y una transferencia) "
         "pueden vivir en el mismo nodo <i>Nodo&lt;T&gt;</i>, y el compilador verifica los tipos sin <i>casts</i>. Al operar se usa despacho din&aacute;mico: el c&oacute;digo llama "
         "a <i>getModalidad()</i>, <i>aLinea()</i> o <i>m.aplicar(origen, destino)</i> y se ejecuta la versi&oacute;n de la subclase real (cada tipo de movimiento valida, aplica "
         "y revierte su propio efecto). La restricci&oacute;n <i>T extends ConClave</i> garantiza que cualquier subclase expone <i>getClave()</i> para ordenarse en la lista o el &aacute;rbol "
         "y para ser v&eacute;rtice del grafo, sin que la estructura conozca las subclases concretas."),
        ("Pregunta 5. &iquest;Qu&eacute; ventajas t&eacute;cnicas y operativas ofrece separar la l&oacute;gica de almacenamiento din&aacute;mico (estructuras de nodos) de la capa de presentaci&oacute;n gr&aacute;fica (Swing GUI)?",
         "La separaci&oacute;n (paquetes <i>estructuras</i>/<i>modelo</i>/<i>logica</i> frente a <i>gui</i>) permite: (1) <b>probar</b> las estructuras y las reglas sin interfaz "
         "(la clase <i>PruebaLogica</i> ejecuta 55 verificaciones por consola); (2) <b>reutilizar</b> las estructuras gen&eacute;ricas en otros proyectos o con otra interfaz "
         "(consola, web) sin cambios; (3) <b>mantener</b> el c&oacute;digo: cambiar el dibujo de un panel no afecta la l&oacute;gica y corregir una regla de integridad se hace en un solo lugar "
         "(<i>Sistema</i>), no en cada bot&oacute;n; (4) <b>consistencia</b>: la GUI solo consulta y recibe excepciones con mensajes comprensibles, y al terminar cada acci&oacute;n "
         "refresca todas las vistas desde la misma fuente de verdad, evitando datos desincronizados; (5) <b>trabajo en equipo</b>: unos integrantes pueden desarrollar la l&oacute;gica y otros la interfaz en paralelo; "
         "y (6) la persistencia queda desacoplada y se puede sustituir sin tocar las pantallas."),
    ]
    for q, r in qa:
        s += [p("<b>%s</b>" % q), p(r), Spacer(1, 4)]

    # ---------------------------------------------------------------- referencias
    s += [p("6. Referencias (APA)", h1)]
    refs = ["Cormen, T. H., Leiserson, C. E., Rivest, R. L., &amp; Stein, C. (2009). <i>Introduction to algorithms</i> (3rd ed.). MIT Press.",
            "Deitel, P. J., &amp; Deitel, H. M. (2016). <i>Java: How to program</i> (10th ed.). Pearson Education.",
            "Goodrich, M. T., Tamassia, R., &amp; Mount, D. M. (2014). <i>Data structures and algorithms in Java</i> (6th ed.). John Wiley &amp; Sons.",
            "Lewis, J. R., &amp; Chase, J. (2006). <i>Estructuras de datos con Java: Dise&ntilde;o de estructuras y algoritmos</i> (2.&ordf; ed.). Pearson Educaci&oacute;n.",
            "Oracle. (2025). <i>Creating a GUI with Swing</i>. The Java Tutorials. https://docs.oracle.com/javase/tutorial/uiswing/",
            "Weiss, M. A. (2013). <i>Data structures and algorithm analysis in Java</i> (3rd ed.). Pearson."]
    for r in refs:
        s.append(p(r, ParagraphStyle("r", parent=normal, leftIndent=18, firstLineIndent=-18, alignment=0)))
    d.build(s, onFirstPage=lambda c, dd: None, onLaterPages=numerar)
    print("PDF generado:", SALIDA)


if __name__ == "__main__":
    construir()
