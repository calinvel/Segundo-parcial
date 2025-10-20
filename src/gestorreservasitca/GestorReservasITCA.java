/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


/**
 *
 * @author crvel
 */
package gestorreservasitca;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;
import java.io.FileWriter;
import java.io.PrintWriter;

public class GestorReservasITCA {
    private List<Aula> aulas = new ArrayList<>();
    private List<Reserva> reservas = new ArrayList<>();
    private Scanner scanner = new Scanner(System.in);
    private int contadorReservaId = 101;
    private int contadorAulaId = 1;

    public static void main(String[] args) {
        GestorReservasITCA gestor = new GestorReservasITCA();
        gestor.inicializarDatosEjemplo(); 
        gestor.mostrarMenuPrincipal();
    }

    private void inicializarDatosEjemplo() {
        // Inicialización de aulas de ejemplo
       
        aulas.add(new Aula("A" + contadorAulaId++, "Aula 101", TipoAula.TEORICA, 30));
        aulas.add(new Aula("A" + contadorAulaId++, "Lab. 3", TipoAula.LABORATORIO, 25));
        aulas.add(new Aula("A" + contadorAulaId++, "Auditorio Central", TipoAula.AUDITORIO, 100));
        aulas.add(new Aula("A" + contadorAulaId++, "Lab. 1", TipoAula.LABORATORIO, 20));
        System.out.println(">>> 4 Aulas de ejemplo cargadas. <<<");
    }

    // =======================================================
    // === 1. GESTIÓN DE AULAS (Registar, Listar)
    // =======================================================

    private void listarAulas() {
        if (aulas.isEmpty()) {
            System.out.println("🚫 No hay aulas registradas.");
            return;
        }
        System.out.println("\n--- LISTADO DE AULAS ---");
        aulas.forEach(a -> System.out.println(a.toString()));
    }

    private Aula seleccionarAula() throws DatoInvalidoException {
        listarAulas();
        String idBuscado = leerString("Ingrese el ID del aula a seleccionar (Ej: A1, A2): ").toUpperCase();
        
        // Uso de Streams para búsqueda
        return aulas.stream()
                .filter(a -> a.getIdAula().equals(idBuscado))
                .findFirst()
                .orElseThrow(() -> new DatoInvalidoException("Aula con ID " + idBuscado + " no encontrada."));
    }
    
    // =======================================================
    // === 2. REGISTRO DE RESERVAS
    // =======================================================

    public void registrarReserva() {
        System.out.println("\n--- REGISTRO DE RESERVA ---");
        try {
            // 1. SOLICITAR DATOS BASE Y AULA
            LocalDate fecha = leerFecha("Ingrese fecha (YYYY-MM-DD): ");
            LocalTime hInicio = leerHora("Ingrese hora de inicio (HH:MM): ");
            LocalTime hFin = leerHora("Ingrese hora de fin (HH:MM): ");
            String responsable = leerString("Ingrese nombre del responsable: ");
            Aula aulaSeleccionada = seleccionarAula();

            // 2. ELEGIR TIPO Y DATOS ESPECÍFICOS
            System.out.print("Tipo (1-Clase, 2-Practica, 3-Evento): ");
            int tipo = leerEntero();
            
            Reserva nuevaReserva = null;
            
            if (tipo == 1) { // ReservaClase
                String materia = leerString("Ingrese la materia: ");
                nuevaReserva = new ReservaClase(contadorReservaId, fecha, hInicio, hFin, aulaSeleccionada, responsable, materia);
            } else if (tipo == 2) { // ReservaPractica
                int numEstudiantes = leerEntero("Ingrese el número de estudiantes: ");
                nuevaReserva = new ReservaPractica(contadorReservaId, fecha, hInicio, hFin, aulaSeleccionada, responsable, numEstudiantes);
            } else if (tipo == 3) { // ReservaEvento
                TipoEvento evento = seleccionarTipoEvento();
                nuevaReserva = new ReservaEvento(contadorReservaId, fecha, hInicio, hFin, aulaSeleccionada, responsable, evento);
            } else {
                throw new DatoInvalidoException("Tipo de reserva no válido.");
            }

            // 3. VALIDACIONES
            nuevaReserva.validar(); 
            if (existeConflicto(nuevaReserva)) {
                 throw new ConflictoReservaException("Conflicto de horario con otra reserva activa en esta aula.");
            }

            // 4. ALMACENAMIENTO
            reservas.add(nuevaReserva); 
            contadorReservaId++;
            System.out.println("✅ Reserva registrada con ID: " + nuevaReserva.getIdReserva());

        } catch (DatoInvalidoException | ConflictoReservaException e) {
            System.err.println("❌ Error de registro: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Error inesperado. Reinicie la operación. " + e.getMessage());
            scanner.nextLine(); 
        }
    }
    
   
    private boolean existeConflicto(Reserva nuevaReserva) {
       
        return reservas.stream()
                .filter(r -> r.getEstado() == EstadoReserva.ACTIVA) 
                .filter(r -> r.getAula().getIdAula().equals(nuevaReserva.getAula().getIdAula())) 
                .filter(r -> r.getFecha().equals(nuevaReserva.getFecha())) 
                .anyMatch(r -> {
                    return r.getHoraInicio().isBefore(nuevaReserva.getHoraFin()) && 
                           r.getHoraFin().isAfter(nuevaReserva.getHoraInicio());
                });
    }

    // =======================================================
    // === 3. BÚSQUEDA Y CANCELACIÓN
    // =======================================================

    private void buscarYCancelarReserva() {
        try {
            int idBuscado = leerEntero("Ingrese el ID de la reserva a buscar/cancelar: ");
            
            // Uso de Streams para búsqueda
            Reserva reserva = reservas.stream()
                .filter(r -> r.getIdReserva() == idBuscado)
                .findFirst()
                .orElseThrow(() -> new DatoInvalidoException("Reserva con ID " + idBuscado + " no encontrada."));
            
            System.out.println("--- RESERVA ENCONTRADA ---");
            mostrarDetallesReserva(reserva);

            if (reserva.getEstado() != EstadoReserva.ACTIVA) {
                System.out.println("Estado: " + reserva.getEstado() + ". No se puede cancelar.");
                return;
            }

            String confirmar = leerString("¿Desea CANCELAR esta reserva? (S/N): ").toUpperCase();
            if (confirmar.equals("S")) {
                reserva.setEstado(EstadoReserva.CANCELADA);
                System.out.println("✅ Reserva " + idBuscado + " ha sido CANCELADA.");
            }
            
        } catch (DatoInvalidoException e) {
            System.err.println("❌ " + e.getMessage());
        }
    }
    
    private void buscarPorResponsable() {
        String texto = leerString("Ingrese texto para buscar en responsable: ");
        System.out.println("\n--- RESULTADOS DE BÚSQUEDA ---");

        
        List<Reserva> resultados = reservas.stream()
            .filter(r -> r.getResponsable().toUpperCase().contains(texto.toUpperCase()))
            .sorted(Comparator.comparing(Reserva::getFecha)) // Ordenamiento configurable por fecha
            .collect(Collectors.toList());

        if (resultados.isEmpty()) {
            System.out.println("🚫 No se encontraron reservas para el responsable.");
            return;
        }

        resultados.forEach(this::mostrarDetallesReserva);
    }
    
    private void mostrarDetallesReserva(Reserva r) {
        System.out.printf("ID: %d | Fecha: %s | Horario: %s-%s | Aula: %s | Responsable: %s | Estado: %s | Detalles: %s%n",
            r.getIdReserva(), r.getFecha(), r.getHoraInicio(), r.getHoraFin(), 
            r.getAula().getNombre(), r.getResponsable(), r.getEstado(), r.obtenerDetallesTipo()); 
    }

    // =======================================================
    // === 4. REPORTES Y EXPORTACIÓN (Streams y Grouping)
    // =======================================================

    public void generarReporteAulasTop() {
        System.out.println("\n--- REPORTE: TOP 3 AULAS CON MÁS HORAS RESERVADAS ---");
        
        
        Map<Aula, Long> horasPorAula = reservas.stream()
                .filter(r -> r.getEstado() == EstadoReserva.ACTIVA)
                .collect(Collectors.groupingBy(
                    Reserva::getAula, 
                    Collectors.summingLong(Reserva::calcularDuracionHoras) 
                ));

        
        List<Map.Entry<Aula, Long>> topAulas = horasPorAula.entrySet().stream()
                .sorted(Collections.reverseOrder(Map.Entry.comparingByValue()))
                .limit(3)
                .collect(Collectors.toList());

        if (topAulas.isEmpty()) {
            System.out.println("🚫 No hay datos de reservas activas para el reporte.");
            return;
        }

        topAulas.forEach(entry -> 
            System.out.println("Aula: " + entry.getKey().getNombre() + 
                               " (" + entry.getKey().getIdAula() + ") -> Horas Totales: " + entry.getValue())
        );
        
        exportarReporte(topAulas, "reporte_top_aulas.txt");
    }
    
    // Reporte de Ocupación por Tipo de Aula
    public void generarReporteOcupacion() {
        System.out.println("\n--- REPORTE: OCUPACIÓN POR TIPO DE AULA ---");
        
       
        Map<TipoAula, Long> ocupacion = reservas.stream()
                .filter(r -> r.getEstado() == EstadoReserva.ACTIVA)
                .collect(Collectors.groupingBy(
                    r -> r.getAula().getTipo(), 
                    Collectors.summingLong(Reserva::calcularDuracionHoras) 
                ));

        ocupacion.forEach((tipo, horas) -> 
            System.out.println("Tipo: " + tipo + " -> Horas Totales Reservadas: " + horas)
        );
    }

    // 5. PERSISTENCIA Y EXPORTACIÓN A ARCHIVO
    private <T> void exportarReporte(List<Map.Entry<T, Long>> datos, String nombreArchivo) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(nombreArchivo))) {
            writer.println("--- REPORTE EXPORTADO ---");
            writer.println("Fecha de exportación: " + LocalDate.now());
            writer.println("-------------------------");
            
            datos.forEach(entry -> writer.println(entry.getKey() + " -> Horas: " + entry.getValue()));
            
            System.out.println("✅ Reporte exportado a: " + nombreArchivo);
        } catch (IOException e) {
            System.err.println("❌ Error al escribir el archivo: " + e.getMessage());
        }
    }


    // =======================================================
    // === MÉTODOS AUXILIARES DE ENTRADA Y VALIDACIÓN
    // =======================================================
    
    private TipoEvento seleccionarTipoEvento() throws DatoInvalidoException {
        System.out.println("Seleccione Tipo de Evento:");
        TipoEvento[] tipos = TipoEvento.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + ". " + tipos[i]);
        }
        int opcion = leerEntero("Opción: ");
        if (opcion < 1 || opcion > tipos.length) {
            throw new DatoInvalidoException("Opción de evento no válida.");
        }
        return tipos[opcion - 1];
    }
    
    private LocalDate leerFecha(String prompt) throws DatoInvalidoException {
        String input = leerString(prompt);
        try {
            return LocalDate.parse(input, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new DatoInvalidoException("Formato de fecha inválido. Use YYYY-MM-DD.");
        }
    }

    private LocalTime leerHora(String prompt) throws DatoInvalidoException {
        String input = leerString(prompt);
        try {
            return LocalTime.parse(input, DateTimeFormatter.ofPattern("HH:mm"));
        } catch (DateTimeParseException e) {
            throw new DatoInvalidoException("Formato de hora inválido. Use HH:MM.");
        }
    }
    
    private int leerEntero(String prompt) throws DatoInvalidoException {
        System.out.print(prompt);
        if (scanner.hasNextInt()) {
            int valor = scanner.nextInt();
            scanner.nextLine();
            if (valor < 0) throw new DatoInvalidoException("El valor no puede ser negativo.");
            return valor;
        } else {
            scanner.nextLine(); 
            throw new DatoInvalidoException("Entrada inválida. Se esperaba un número entero.");
        }
    }
    
    private int leerEntero() throws DatoInvalidoException {
        return leerEntero("");
    }

    private String leerString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    // =======================================================
    // === MENÚ PRINCIPAL
    // =======================================================

    private void mostrarMenuPrincipal() {
        int opcion;
        do {
            System.out.println("\n=== GESTOR DE RESERVAS ITCA ===");
            System.out.println("1. Registrar Reserva");
            System.out.println("2. Buscar/Cancelar Reserva");
            System.out.println("3. Listar Aulas");
            System.out.println("4. Buscar por Responsable");
            System.out.println("5. Generar Reportes");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");
            
            try {
                opcion = leerEntero();
                switch (opcion) {
                    case 1: registrarReserva(); break;
                    case 2: buscarYCancelarReserva(); break;
                    case 3: listarAulas(); break;
                    case 4: buscarPorResponsable(); break;
                    case 5: mostrarMenuReportes(); break;
                    case 0: System.out.println("¡Gracias por usar el sistema! Saliendo..."); break;
                    default: System.err.println("Opción no válida. Intente de nuevo.");
                }
            } catch (DatoInvalidoException e) {
                System.err.println("Error de entrada: " + e.getMessage());
                opcion = -1; 
            }
        } while (opcion != 0);
    }
    
    private void mostrarMenuReportes() {
        int opcion;
        do {
            System.out.println("\n--- MENÚ DE REPORTES ---");
            System.out.println("1. Top 3 Aulas con más Horas Reservadas");
            System.out.println("2. Ocupación por Tipo de Aula");
            System.out.println("0. Volver al Menú Principal");
            System.out.print("Seleccione un reporte: ");

            try {
                opcion = leerEntero();
                switch (opcion) {
                    case 1: generarReporteAulasTop(); break;
                    case 2: generarReporteOcupacion(); break;
                    case 0: System.out.println("Volviendo..."); break;
                    default: System.err.println("Opción no válida.");
                }
            } catch (DatoInvalidoException e) {
                 System.err.println("Error de entrada: " + e.getMessage());
                 opcion = -1;
            }
        } while (opcion != 0);
    }
}