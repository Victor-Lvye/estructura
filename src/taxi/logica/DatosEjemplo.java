package taxi.logica;

import java.time.LocalDate;
import taxi.modelo.ConductorTaxi;
import taxi.modelo.EstadoServicio;
import taxi.modelo.Pasajero;
import taxi.modelo.TaxiEjecutivoVIP;
import taxi.modelo.TaxiEstandar;
import taxi.modelo.TipoPasajero;
import taxi.modelo.UnidadServicioTaxi;

/** Carga datos de demostracion usando las mismas reglas del sistema (los duplicados se omiten). */
public final class DatosEjemplo {
    private DatosEjemplo() { }

    public static void cargar(Sistema s) {
        LocalDate hoy = LocalDate.now();
        String[][] cond = {
            {"PEGJ850312AB1", "Juan", "Pérez García", "3312345678", "juan.perez@taxis.mx", "LIC-JAL-0001", "Base Centro", "9500"},
            {"MOLR900720KT5", "Rosa", "Morales López", "3323456789", "rosa.morales@taxis.mx", "LIC-JAL-0002", "Base Zapopan", "10200"},
            {"RAHC780101QX3", "Carlos", "Ramírez Hernández", "3334567890", "carlos.ramirez@taxis.mx", "LIC-JAL-0003", "Base Tlaquepaque", "9800"},
            {"SOTM951130LP9", "María", "Soto Torres", "3345678901", "maria.soto@taxis.mx", "LIC-JAL-0004", "Base Aeropuerto", "11000"}
        };
        for (String[] c : cond) {
            intentar(() -> s.registrarConductor(new ConductorTaxi(c[0], c[1], c[2], c[3], c[4], c[5], c[6], Double.parseDouble(c[7]))));
        }

        Object[][] pas = {
            {"GOMA900515HJCRRL09", "Alberto", "Gómez Martínez", "3311112222", "alberto.gomez@mail.com", TipoPasajero.GENERAL, "Av. Vallarta 1234"},
            {"LOPE550302MJCPRS04", "Esperanza", "López Pérez", "3322223333", "esperanza.lopez@mail.com", TipoPasajero.ADULTO_MAYOR_MOVILIDAD, "Calle Hidalgo 45"},
            {"HEGJ800910HDFRNN07", "Jorge", "Hernández Gómez", "3333334444", "jorge.hernandez@empresa.com", TipoPasajero.CORPORATIVO_VIP, "Torre Corporativa Piso 8"},
            {"RUSA010625MNLZRN03", "Ana", "Ruiz Santos", "3344445555", "ana.ruiz@mail.com", TipoPasajero.GENERAL, "Col. Americana 220"},
            {"TOCM651212HJCRSG05", "Manuel", "Torres Cruz", "3355556666", "manuel.torres@mail.com", TipoPasajero.ADULTO_MAYOR_MOVILIDAD, "Calle Morelos 18"},
            {"VAGL881003MJCLRR08", "Laura", "Vargas Gil", "3366667777", "laura.vargas@corp.com", TipoPasajero.CORPORATIVO_VIP, "Av. López Mateos 900"}
        };
        for (Object[] p : pas) {
            intentar(() -> s.registrarPasajero(new Pasajero((String) p[0], (String) p[1], (String) p[2], (String) p[3],
                    (String) p[4], (TipoPasajero) p[5], (String) p[6], hoy)));
        }

        // Unidades (si ya existen pasajeros/conductores de ejemplo)
        agregarUnidad(s, false, "JAL-1234", "Nissan Versa 2022", "Centro", 500, EstadoServicio.DISPONIBLE, "GOMA900515HJCRRL09", "PEGJ850312AB1");
        agregarUnidad(s, false, "JAL-2345", "Chevrolet Aveo 2021", "Zapopan", 300, EstadoServicio.EN_VIAJE, "GOMA900515HJCRRL09", "MOLR900720KT5");
        agregarUnidad(s, true, "JAL-3456", "Toyota Camry 2023", "Aeropuerto", 1200, EstadoServicio.DISPONIBLE, "GOMA900515HJCRRL09", "SOTM951130LP9");
        agregarUnidad(s, false, "JAL-4567", "Nissan March 2020", "Tlaquepaque", 200, EstadoServicio.DISPONIBLE, "LOPE550302MJCPRS04", "RAHC780101QX3");
        agregarUnidad(s, true, "JAL-5678", "Honda Accord 2023", "Centro", 2500, EstadoServicio.DISPONIBLE, "HEGJ800910HDFRNN07", "MOLR900720KT5");
        agregarUnidad(s, false, "JAL-6789", "VW Vento 2021", "Zapopan", 150, EstadoServicio.DISPONIBLE, "RUSA010625MNLZRN03", "PEGJ850312AB1");
        agregarUnidad(s, true, "JAL-7890", "Mazda 6 2022", "Aeropuerto", 1800, EstadoServicio.DISPONIBLE, "VAGL881003MJCLRR08", "SOTM951130LP9");

        // Movimientos de ejemplo entre las unidades creadas
        final UnidadServicioTaxi[] u = new UnidadServicioTaxi[7];
        final int[] i = {0};
        s.unidades.recorrer(x -> { if (i[0] < 7) u[i[0]++] = x; });
        if (i[0] >= 3) {
            String a = folioDe(s, "JAL-1234"), b = folioDe(s, "JAL-2345"), c = folioDe(s, "JAL-3456"), d = folioDe(s, "JAL-5678");
            if (a != null && b != null && c != null && d != null && s.movimientos.estaVacia()) {
                intentar(() -> s.registrarMovimiento(Sistema.ABONO, 200, a, null, null));
                intentar(() -> s.registrarMovimiento(Sistema.TRANSFERENCIA, 300, c, a, null));
                intentar(() -> s.registrarMovimiento(Sistema.TRANSFERENCIA, 150, a, b, null));
                intentar(() -> s.registrarMovimiento(Sistema.TRANSFERENCIA, 100, c, d, null));
                intentar(() -> s.registrarMovimiento(Sistema.TRANSFERENCIA, 50, d, c, null));
                intentar(() -> s.registrarMovimiento(Sistema.COBRO, 80, b, null, null));
                intentar(() -> s.registrarMovimiento(Sistema.CONSULTA, 250, a, null, "Centro - Aeropuerto"));
            }
        }
        // Fila de despacho: entran en desorden y la fila las ordena por prioridad
        intentar(() -> s.solicitarTurno("RUSA010625MNLZRN03"));
        intentar(() -> s.solicitarTurno("HEGJ800910HDFRNN07"));
        intentar(() -> s.solicitarTurno("TOCM651212HJCRSG05"));
    }

    /**
     * Ejemplo GRANDE: 8 conductores, 12 pasajeros, 12 unidades, 17 movimientos (mas de 10, para ver
     * como la pila de desercion descarta los mas antiguos) y 8 turnos en la fila. No borra lo existente.
     */
    public static void cargarGrande(Sistema s) {
        LocalDate hoy = LocalDate.now();
        String[][] cond = {
            {"LOGA880214H12", "Arturo", "López Garza", "3311000001", "arturo.lopez@taxis.mx", "LIC-G-1001", "Base Centro", "9300"},
            {"VIRM910705K83", "Miguel", "Villa Rangel", "3311000002", "miguel.villa@taxis.mx", "LIC-G-1002", "Base Zapopan", "9600"},
            {"CAPE840930Q41", "Elena", "Campos Prieto", "3311000003", "elena.campos@taxis.mx", "LIC-G-1003", "Base Tlaquepaque", "9900"},
            {"NAHJ790122R56", "Javier", "Nava Huerta", "3311000004", "javier.nava@taxis.mx", "LIC-G-1004", "Base Aeropuerto", "10500"},
            {"ZAMO950418T27", "Omar", "Zamora Medina", "3311000005", "omar.zamora@taxis.mx", "LIC-G-1005", "Base Tonalá", "9100"},
            {"BEOL860611U39", "Lucía", "Bernal Ortega", "3311000006", "lucia.bernal@taxis.mx", "LIC-G-1006", "Base Centro", "9800"},
            {"GUSR820925V10", "Roberto", "Guzmán Soto", "3311000007", "roberto.guzman@taxis.mx", "LIC-G-1007", "Base Zapopan", "10200"},
            {"DIPM930302W64", "Mónica", "Díaz Peña", "3311000008", "monica.diaz@taxis.mx", "LIC-G-1008", "Base Aeropuerto", "10800"}
        };
        for (String[] c : cond) {
            intentar(() -> s.registrarConductor(new ConductorTaxi(c[0], c[1], c[2], c[3], c[4], c[5], c[6], Double.parseDouble(c[7]))));
        }
        TipoPasajero a = TipoPasajero.ADULTO_MAYOR_MOVILIDAD, v = TipoPasajero.CORPORATIVO_VIP, g = TipoPasajero.GENERAL;
        Object[][] pas = {
            {"RACS920214MJCMRF05", "Sofía", "Ramírez Cruz", "3322000001", "sofia.ramirez@mail.com", g, "Av. Chapultepec 120"},
            {"FELD870630HJCRNG02", "Diego", "Fernández Luna", "3322000002", "diego.fernandez@mail.com", v, "Col. Providencia 45"},
            {"OIVC950918MDFRZL07", "Camila", "Ortiz Vega", "3322000003", "camila.ortiz@mail.com", g, "Calle Colón 300"},
            {"SAMR780403HJCLRC08", "Ricardo", "Salas Mora", "3322000004", "ricardo.salas@mail.com", a, "Calle Juárez 77"},
            {"NURP000121MNLRYS04", "Paola", "Núñez Reyes", "3322000005", "paola.nunez@mail.com", g, "Av. Patria 890"},
            {"AUDH830827HJCGZR09", "Héctor", "Aguilar Díaz", "3322000006", "hector.aguilar@empresa.com", v, "Parque Industrial Nave 3"},
            {"COIV910505MJCRBR06", "Valeria", "Cortés Ibarra", "3322000007", "valeria.cortes@mail.com", g, "Col. Seattle 12"},
            {"JIPF690112HJCMNR03", "Fernando", "Jiménez Paz", "3322000008", "fernando.jimenez@mail.com", a, "Calle Libertad 5"},
            {"TORD020915MJCRJS01", "Daniela", "Torres Rojas", "3322000009", "daniela.torres@mail.com", g, "Av. Aviación 2000"},
            {"MEAL740820HJCDRS05", "Luis", "Medina Arias", "3322000010", "luis.medina@corp.com", v, "Torre Médica Piso 4"},
            {"DEPK960311MJCLNR08", "Karen", "Delgado Ponce", "3322000011", "karen.delgado@mail.com", g, "Col. Jardines 66"},
            {"CANR590706HJCSVL04", "Raúl", "Castillo Nava", "3322000012", "raul.castillo@mail.com", a, "Calle Allende 9"}
        };
        for (Object[] p : pas) {
            intentar(() -> s.registrarPasajero(new Pasajero((String) p[0], (String) p[1], (String) p[2], (String) p[3],
                    (String) p[4], (TipoPasajero) p[5], (String) p[6], hoy)));
        }
        // {placas, modelo, zona, estado, indice pasajero, indice conductor, vip}  (el primer pasajero tiene 3 unidades: arbol)
        Object[][] uni = {
            {"TX-1001", "Nissan Versa 2022", "Centro", EstadoServicio.DISPONIBLE, 0, 0, false},
            {"TX-1002", "Chevrolet Aveo 2021", "Zapopan", EstadoServicio.DISPONIBLE, 0, 1, false},
            {"TX-1003", "Toyota Camry 2023", "Aeropuerto", EstadoServicio.DISPONIBLE, 0, 3, true},
            {"TX-1004", "Honda Accord 2022", "Centro", EstadoServicio.DISPONIBLE, 1, 5, true},
            {"TX-1005", "VW Vento 2020", "Tlaquepaque", EstadoServicio.EN_VIAJE, 2, 2, false},
            {"TX-1006", "Nissan March 2021", "Tonalá", EstadoServicio.DISPONIBLE, 3, 4, false},
            {"TX-1007", "Mazda 6 2023", "Aeropuerto", EstadoServicio.DISPONIBLE, 4, 7, true},
            {"TX-1008", "Kia Rio 2022", "Zapopan", EstadoServicio.DISPONIBLE, 5, 6, false},
            {"TX-1009", "Audi A4 2023", "Centro", EstadoServicio.DISPONIBLE, 6, 0, true},
            {"TX-1010", "Hyundai Accent 2021", "Centro", EstadoServicio.EN_VIAJE, 7, 1, false},
            {"TX-1011", "Chevrolet Onix 2022", "Tlaquepaque", EstadoServicio.DISPONIBLE, 8, 2, false},
            {"TX-1012", "BMW 320i 2023", "Aeropuerto", EstadoServicio.DISPONIBLE, 9, 3, true}
        };
        for (Object[] u : uni) {
            agregarUnidad(s, (Boolean) u[6], (String) u[0], (String) u[1], (String) u[2], 1000, (EstadoServicio) u[3],
                    (String) pas[(Integer) u[4]][0], cond[(Integer) u[5]][0]);
        }
        if (s.movimientos.estaVacia()) {
            mov(s, Sistema.ABONO, 200, "TX-1001", null, null);
            mov(s, Sistema.ABONO, 300, "TX-1002", null, null);
            mov(s, Sistema.ABONO, 150, "TX-1003", null, null);
            mov(s, Sistema.TRANSFERENCIA, 100, "TX-1001", "TX-1002", null);
            mov(s, Sistema.TRANSFERENCIA, 150, "TX-1002", "TX-1003", null);
            mov(s, Sistema.TRANSFERENCIA, 80, "TX-1003", "TX-1004", null);
            mov(s, Sistema.TRANSFERENCIA, 60, "TX-1004", "TX-1001", null);
            mov(s, Sistema.TRANSFERENCIA, 120, "TX-1005", "TX-1006", null);
            mov(s, Sistema.TRANSFERENCIA, 90, "TX-1006", "TX-1007", null);
            mov(s, Sistema.TRANSFERENCIA, 40, "TX-1007", "TX-1005", null);
            mov(s, Sistema.TRANSFERENCIA, 70, "TX-1008", "TX-1009", null);
            mov(s, Sistema.TRANSFERENCIA, 110, "TX-1001", "TX-1005", null);
            mov(s, Sistema.COBRO, 100, "TX-1002", null, null);
            mov(s, Sistema.COBRO, 200, "TX-1005", null, null);
            mov(s, Sistema.CONSULTA, 85, "TX-1001", null, "Centro - Zapopan");
            mov(s, Sistema.CONSULTA, 190, "TX-1003", null, "Aeropuerto - Centro");
            mov(s, Sistema.ABONO, 500, "TX-1012", null, null);
        }
        // Fila: llegan mezclados; la fila los ordena por prioridad (1, 2, 3) y por llegada
        int[] quienes = {4, 1, 3, 8, 5, 7, 10, 9};
        for (int k : quienes) {
            final String curp = (String) pas[k][0];
            intentar(() -> s.solicitarTurno(curp));
        }
    }

    private static void mov(Sistema s, String tipo, double monto, String placasOrigen, String placasDestino, String ruta) {
        String o = folioDe(s, placasOrigen);
        String d = placasDestino == null ? null : folioDe(s, placasDestino);
        if (o == null) return;
        intentar(() -> s.registrarMovimiento(tipo, monto, o, d, ruta));
    }

    private static String folioDe(Sistema s, String placas) {
        final String[] r = {null};
        s.unidades.recorrer(x -> { if (x.getPlacas().equals(placas)) r[0] = x.getFolioUnidad(); });
        return r[0];
    }

    private static void agregarUnidad(Sistema s, boolean vip, String placas, String modelo, String zona, double saldo,
                                      EstadoServicio estado, String curp, String rfc) {
        if (folioDe(s, placas) != null) return;
        intentar(() -> {
            String folio = s.generarFolio();
            UnidadServicioTaxi u = vip
                    ? new TaxiEjecutivoVIP(folio, placas, modelo, zona, saldo, estado, curp, rfc, true, true, 35)
                    : new TaxiEstandar(folio, placas, modelo, zona, saldo, estado, curp, rfc, 18.5, 4);
            s.registrarUnidad(u);
        });
    }

    private static void intentar(Runnable r) {
        try {
            r.run();
        } catch (RuntimeException e) {
            // duplicado u otra regla: se omite en los datos de ejemplo
        }
    }
}
