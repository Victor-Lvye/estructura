# -*- coding: utf-8 -*-
"""Genera Guia_Personal.pdf (guia de captura de datos y guion del video). Ejecutar: python docs/generar_guia.py"""
import os
from reportlab.lib import colors
from reportlab.lib.pagesizes import letter
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import cm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SALIDA = os.path.join(RAIZ, "Guia_Personal.pdf")
F, FB = "Helvetica", "Helvetica-Bold"
try:
    pdfmetrics.registerFont(TTFont("Arial", r"C:\Windows\Fonts\arial.ttf"))
    pdfmetrics.registerFont(TTFont("Arial-Bold", r"C:\Windows\Fonts\arialbd.ttf"))
    F, FB = "Arial", "Arial-Bold"
except Exception:
    pass

n = ParagraphStyle("n", fontName=F, fontSize=10.5, leading=15, spaceAfter=5)
h1 = ParagraphStyle("h1", parent=n, fontName=FB, fontSize=15, leading=19, spaceBefore=10, spaceAfter=6)
h2 = ParagraphStyle("h2", parent=n, fontName=FB, fontSize=11.5, spaceBefore=8, spaceAfter=3)
b = ParagraphStyle("b", parent=n, leftIndent=14, firstLineIndent=-10, spaceAfter=3)
c = ParagraphStyle("c", parent=n, fontSize=9.5, leading=12, spaceAfter=0)


def P(t, e=n): return Paragraph(t, e)
def B(*items): return [P("&bull; " + i, b) for i in items]


def tabla(filas, anchos):
    t = Table([[P(x, c) for x in fila] for fila in filas], colWidths=anchos)
    t.setStyle(TableStyle([("GRID", (0, 0), (-1, -1), 0.5, colors.gray),
                           ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#e8e8e8")),
                           ("VALIGN", (0, 0), (-1, -1), "TOP")]))
    return t


def pie(canvas, doc):
    canvas.setFont(F, 8)
    canvas.setFillColor(colors.gray)
    canvas.drawString(2 * cm, 1.2 * cm, "Guia personal - Servicio de Taxis")
    canvas.drawRightString(letter[0] - 2 * cm, 1.2 * cm, "Pagina %d" % doc.page)


s = [P("Guía personal: cómo capturar los datos", ParagraphStyle("t", parent=h1, fontSize=20, leading=24)),
     P("Proyecto Final - Servicio de Taxis. Escrita para ti, para practicar y para tener a la mano cuando grabes el video."),

     P("1. Antes de empezar", h1)]
s += B("Abre <b>compilar.bat</b> (una sola vez) y luego <b>ejecutar.bat</b>. La ventana abre sola.",
       "Los nombres del equipo ya salen arriba y en la consola. Falta cambiar el número de equipo (<b>XX</b>) en <b>src/taxi/Equipo.java</b> y en <b>docs/generar_reporte.py</b>.",
       "Para practicar sin miedo usa <b>Limpiar todo</b> (arriba a la derecha): vacía todo y lo vuelves a llenar cuando quieras.",
       "Todo se guarda solo en la carpeta <b>datos</b>. Si cierras y vuelves a abrir, los datos siguen ahí.")

s += [P("2. El orden importa (de arriba hacia abajo)", h1),
      P("Cada registro depende del anterior, por eso el sistema no te deja saltarte pasos:")]
s += B("<b>1 Conductor</b> y <b>2 Pasajero</b> (los dos primeros, en cualquier orden).",
       "<b>3 Unidad</b>: necesita un pasajero y un conductor que ya existan.",
       "<b>4 Despacho</b>: necesita un pasajero registrado.",
       "<b>5 Movimientos</b>: necesita al menos una unidad (y dos para transferir).")

s += [P("3. Formatos que acepta el sistema", h1),
      tabla([["Campo", "Formato", "Ejemplo válido"],
             ["RFC", "4 letras + fecha AAMMDD + 3 de homoclave (13 en total)", "HEMJ850612KL3"],
             ["CURP", "18 caracteres con el formato oficial", "PEGA800312HJCRNN05"],
             ["Teléfono", "Exactamente 10 dígitos", "3312345670"],
             ["Correo", "usuario@dominio.com", "ana.perez@mail.com"],
             ["Placas", "5 a 8 caracteres: letras, números o guion", "JAL-1234"],
             ["Nombre y apellidos", "Solo letras y espacios (sin números)", "Ana María / Pérez Gómez"],
             ["Montos y salario", "Número, sin signo negativo; el monto de un movimiento debe ser mayor a 0", "150.50"],
             ["Folio de unidad", "No se escribe: se genera con el botón <b>Generar folio</b> (10 dígitos)", "5945162957"]],
            [3.2 * cm, 8.3 * cm, 5.5 * cm]),
      Spacer(1, 6),
      P("No uses el carácter <b>|</b> en ningún campo (se usa para separar los datos en los archivos)."),
      PageBreak()]

s += [P("4. Captura paso a paso desde cero", h1),
      P("Usa <b>Limpiar todo</b> primero. Escribe exactamente estos valores y verás cómo se va llenando cada estructura.")]
s += [P("Pestaña 1 - Conductores", h2),
      tabla([["Campo", "Escribe"], ["RFC", "HEMJ850612KL3"], ["Nombre(s)", "Jorge Luis"], ["Apellidos", "Hernández Mora"],
             ["Teléfono", "3312345670"], ["Correo", "jorge.hernandez@taxis.mx"], ["No. de licencia", "LIC-0001"],
             ["Base asignada", "Centro"], ["Salario", "9500"]], [5 * cm, 8 * cm]),
      P("Pulsa <b>Insertar (ordenado)</b>: aparece la primera caja con la flecha que regresa. Agrega otro RFC distinto y verás que se acomoda en orden alfabético.")]
s += [P("Pestaña 2 - Pasajeros", h2),
      tabla([["Campo", "Escribe"], ["CURP", "PEGA800312HJCRNN05"], ["Nombre(s)", "Ana María"], ["Apellidos", "Pérez Gómez"],
             ["Teléfono", "3398765432"], ["Correo", "ana.perez@mail.com"],
             ["Tipo de pasajero", "Adulto Mayor / Movilidad Reducida (prioridad 1)"], ["Dirección frecuente", "Calle Hidalgo 45"]],
            [5 * cm, 11 * cm]),
      P("Pulsa <b>Insertar (ordenado)</b>. Para tener variedad en la fila, agrega un segundo pasajero de tipo <i>Pasajero General</i> y un tercero <i>Corporativo / VIP</i>.")]
s += [P("Pestaña 3 - Unidades", h2),
      P("Primero pulsa <b>Generar folio</b>. Luego:"),
      tabla([["Campo", "Unidad 1 (Estándar)", "Unidad 2 (VIP)"],
             ["Modalidad", "Taxi Estándar", "Taxi Ejecutivo VIP"],
             ["Pasajero / Conductor", "los que acabas de crear (listas desplegables)", "los mismos"],
             ["Placas", "JAL-1234", "JAL-5678"], ["Modelo", "Nissan Versa 2022", "Toyota Camry 2023"],
             ["Zona base", "Centro", "Aeropuerto"], ["Saldo inicial", "500", "800"], ["Estado", "Disponible", "Disponible"],
             ["Campos propios", "Banderazo 18.5, capacidad 4", "Aire y WiFi marcados, tarifa preferencial 35"]],
            [4 * cm, 6.2 * cm, 6.2 * cm]),
      P("Pulsa <b>Insertar (ordenado)</b> y vuelve a pulsar <b>Generar folio</b> para la segunda. En la parte derecha se dibuja el <b>árbol</b> del pasajero; "
        "prueba los botones <b>Inorden</b>, <b>Preorden</b> y <b>Postorden</b>. Para que el árbol se vea más interesante agrega 4 o 5 unidades al mismo pasajero.")]
s += [P("Pestaña 4 - Despacho", h2)]
s += B("Elige un pasajero y pulsa <b>Solicitar taxi</b>. Repite con varios tipos y verás que el de prioridad 1 se coloca al frente, y los de igual prioridad quedan por orden de llegada.",
       "<b>Consultar siguiente (peek)</b>, <b>Contar en espera</b> y <b>¿Fila vacía?</b> no sacan a nadie.",
       "<b>Asignar unidad / despachar frente</b> saca al primero y pone EN VIAJE una unidad disponible de ese pasajero.")
s += [P("Pestaña 5 - Movimientos", h2),
      tabla([["Qué quieres ver", "Tipo", "Folio origen", "Destino", "Monto / dato"],
             ["Suma de saldo", "Abono de saldo", "Unidad 1", "-", "200"],
             ["Grafo (una flecha)", "Transferencia / reasignación", "Unidad 1", "Unidad 2", "150"],
             ["Cobro (libera la unidad)", "Cobro de viaje finalizado", "Unidad 1", "-", "80"],
             ["No cambia saldos", "Consulta de tarifa/ruta", "Unidad 1", "-", "120 y ruta: Centro - Aeropuerto"]],
            [4.1 * cm, 4.2 * cm, 2.6 * cm, 2.4 * cm, 3.7 * cm]),
      P("Cada movimiento aparece en la lista circular (por fecha) y en la pila. <b>Deserción (pop último)</b> revierte el último y lo quita de la pila, la lista y el grafo. "
        "Con más de 10 movimientos, la pila conserva solo los últimos 10: para verlo rápido pulsa <b>Ejemplo grande (+10)</b>."),
      P("5. Atajos con datos de ejemplo", h1)]
s += B("<b>Ejemplo pequeño</b>: 4 conductores, 6 pasajeros, 7 unidades, 7 movimientos y 3 turnos.",
       "<b>Ejemplo grande (+10)</b>: 8 conductores, 12 pasajeros, 12 unidades, <b>17 movimientos</b> (la pila se llena y descarta los más antiguos) y 8 turnos. "
       "El primer pasajero (Sofía Ramírez Cruz) tiene 3 unidades para mostrar el árbol.",
       "Los dos se pueden cargar juntos. Si repites la carga, lo que ya existe se omite.")

s += [P("6. Guion sugerido para el video (máximo 5 minutos)", h1),
      P("Graba a pantalla completa con la fecha y hora del sistema visibles. Los nombres salen en el encabezado y en la consola (primera y última línea).")]
s += B("<b>0:00</b> Muestra la consola con los nombres y abre la ventana. Pulsa <b>Limpiar todo</b>.",
       "<b>0:20</b> Conductores: inserta uno, otro con RFC menor (se acomoda primero), <b>Siguiente</b> hasta dar la vuelta, <b>Recorrer ciclo completo</b>, eliminar uno.",
       "<b>1:10</b> Pasajeros: inserta dos y muestra la lista circular ordenada por CURP.",
       "<b>1:40</b> Unidades: <b>Generar folio</b>, inserta una Estándar y una VIP; enseña el árbol y los tres recorridos.",
       "<b>2:30</b> Despacho: encola pasajeros de distinto tipo y muestra cómo se reacomoda; despacha el frente.",
       "<b>3:10</b> Movimientos: registra abono, transferencia, cobro y consulta; muestra el grafo y BFS/DFS; haz una <b>Deserción</b>.",
       "<b>4:00</b> Pulsa <b>Ejemplo grande (+10)</b> para mostrar la pila acotada a 10 y el grafo completo.",
       "<b>4:20</b> Validaciones: campo vacío, RFC mal escrito, monto negativo, RFC repetido, y <b>Deserción</b> / <b>Despachar</b> con la estructura vacía.",
       "<b>4:50</b> Cierra la ventana para que se imprima de nuevo la lista de nombres en la consola.")

s += [PageBreak(), P("7. Mensajes de error que vas a ver (y qué significan)", h1),
      tabla([["Mensaje", "Qué pasó / qué hacer"],
             ["El campo \"X\" es obligatorio...", "Dejaste un campo vacío."],
             ["RFC inválido / CURP inválida", "No cumple el formato; copia uno de la sección 3."],
             ["Ya existe un registro con la clave...", "La clave (RFC, CURP o folio) ya está en la lista."],
             ["No se puede eliminar: tiene unidades", "Elimina primero las unidades del conductor o pasajero."],
             ["...viaje en curso / saldo pendiente", "La unidad está EN VIAJE o su saldo no es 0: haz un cobro/transferencia o cámbiala a Disponible."],
             ["Saldo insuficiente", "El cobro o la transferencia es mayor que el saldo de la unidad."],
             ["El folio destino debe ser distinto...", "En una transferencia, origen y destino son la misma unidad."],
             ["...pila / fila / lista está vacía", "No hay elementos: registra algo antes de usar esa operación."],
             ["El pasajero ya tiene un turno pendiente", "No se permiten turnos duplicados en la fila."]],
            [6.5 * cm, 10.5 * cm]),
      P("8. Lista de verificación de entrega", h1)]
s += B("Número de equipo corregido en <b>Equipo.java</b> y en <b>generar_reporte.py</b>; vuelve a ejecutar <b>python docs/generar_reporte.py</b>.",
       "PDF con nombre exacto <b>EquipoNN_ProyectoFinal_ServicioTaxis.pdf</b> (NN = tu número).",
       "Video en vivo (máx. 5 min) subido a YouTube con enlace público; el enlace va <b>solo</b> en la plataforma, no en el PDF.",
       "Repositorio público en GitHub o GitLab con la carpeta del proyecto; el enlace también va solo en la plataforma.",
       "Cierre: martes 1 de diciembre de 2026, 13:59.")

SimpleDocTemplate(SALIDA, pagesize=letter, leftMargin=2 * cm, rightMargin=2 * cm, topMargin=2 * cm, bottomMargin=2 * cm,
                  title="Guia personal - Servicio de Taxis").build(s, onFirstPage=pie, onLaterPages=pie)
print("Generado:", SALIDA)
