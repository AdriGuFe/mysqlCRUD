import java.sql.*;
import alumnos.Alumno;
import connection.ConnectionPool;
import grupos.Grupo;
import CRUD.GenericService;
import java.util.ArrayList;
import java.util.Scanner;

public class App {

    public static void listarGrupos(GenericService<Grupo> service) {
        try {
            ArrayList<Grupo> grupos = service.requestAll();
            if (grupos.size() == 0) {
                System.out.println("No hay grupos de alumnos");
            } else {
                for (Grupo g : grupos) {
                    System.out.println(g);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar grupos: " + e.getMessage());
        }
    }

    public static void listarAlumnos(GenericService<Alumno> service) {
        try {
            ArrayList<Alumno> alumnos = service.requestAll();
            if (alumnos.size() == 0) {
                System.out.println("No hay alumnos");
            } else {
                for (Alumno a : alumnos) {
                    System.out.println(a);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar alumnos: " + e.getMessage());
        }
    }

    private static void menuGrupos(Scanner sc, GenericService<Grupo> gservice) {
        String nombre, profesor;
        long id;
        boolean volver = false;

        while (!volver) {
            try {
                System.out.println("\n--- GESTIÓN DE GRUPOS ---");
                System.out.println("1. Crear un grupo de alumnos");
                System.out.println("2. Editar un grupo de alumnos");
                System.out.println("3. Borrar un grupo de alumnos");
                System.out.println("4. Visualizar grupos de alumnos");
                System.out.println("5. Visualiza un grupo por ID");
                System.out.println("6. Volver al menú principal");

                System.out.print("Seleccione una opción: ");
                int opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1:
                        System.out.print("Introduzca el nombre del grupo: ");
                        nombre = sc.nextLine();
                        System.out.print("Introduzca el nombre del tutor: ");
                        profesor = sc.nextLine();
                        try {
                            id = gservice.create(new Grupo(0, nombre, profesor));
                            System.out.printf("Grupo creado correctamente (id: %d)\n", id);
                        } catch (SQLException e) {
                            if (e.getErrorCode() == 1062) {
                                System.out.println("El grupo ya existe con ese nombre");
                            } else {
                                System.out.println("Error: " + e.getMessage());
                            }
                        }
                        break;
                    case 2:
                        System.out.println("Elija el ID del grupo a editar:");
                        listarGrupos(gservice);
                        System.out.print("ID: ");
                        id = Long.parseLong(sc.nextLine());
                        System.out.print("Nuevo nombre del grupo: ");
                        nombre = sc.nextLine();
                        System.out.print("Nuevo tutor: ");
                        profesor = sc.nextLine();
                        try {
                            int rowAffected = gservice.update(new Grupo(id, nombre, profesor));
                            if (rowAffected == 1)
                                System.out.println("✅ Grupo actualizado correctamente");
                            else
                                System.out.println("⚠️ No se encontró el grupo.");
                        } catch (SQLException e) {
                            System.out.println("❌ Error al actualizar: " + e.getMessage());
                        }
                        break;
                    case 3:
                        System.out.println("Elija el ID del grupo a borrar:");
                        listarGrupos(gservice);
                        System.out.print("ID: ");
                        id = Long.parseLong(sc.nextLine());
                        try {
                            gservice.delete(id);
                            System.out.println("✅ Grupo eliminado correctamente.");
                        } catch (SQLException e) {
                            System.out.println("❌ Error al borrar: " + e.getMessage());
                        }
                        break;
                    case 4:
                        listarGrupos(gservice);
                        break;
                    case 5:
                        System.out.print("ID del grupo: ");
                        id = Long.parseLong(sc.nextLine());
                        Grupo grupo = gservice.requestById(id);
                        if (grupo != null)
                            System.out.println(grupo);
                        else
                            System.out.println("⚠️ Grupo no encontrado.");
                        break;
                    case 6:
                        volver = true;
                        break;
                    default:
                        System.out.println("Opción no válida.");
                        break;
                }
            } catch (NumberFormatException e) {
                System.out.println("⚠️ Error: Por favor, introduce un número válido.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static void menuAlumnos(Scanner sc, GenericService<Alumno> aservice, GenericService<Grupo> gservice) {
        String nombre, apellidos;
        Long grupoId;
        long id;
        boolean volver = false;

        while (!volver) {
            try {
                System.out.println("\n--- GESTIÓN DE ALUMNOS ---");
                System.out.println("1. Crear un alumno");
                System.out.println("2. Editar un alumno");
                System.out.println("3. Borrar un alumno");
                System.out.println("4. Visualizar alumnos");
                System.out.println("5. Visualiza un alumno por ID");
                System.out.println("6. Volver al menú principal");

                System.out.print("Seleccione una opción: ");
                int opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1:
                        System.out.print("Introduzca el nombre del alumno: ");
                        nombre = sc.nextLine();
                        System.out.print("Introduzca los apellidos del alumno: ");
                        apellidos = sc.nextLine();
                        System.out.println("Grupos disponibles:");
                        listarGrupos(gservice);
                        System.out.print("ID del grupo (pulse Enter para dejar vacío): ");
                        String grupoInput = sc.nextLine();
                        grupoId = grupoInput.isEmpty() ? null : Long.parseLong(grupoInput);
                        try {
                            id = aservice.create(new Alumno(0, nombre, apellidos, grupoId));
                            System.out.printf("Alumno creado correctamente (id: %d)\n", id);
                        } catch (SQLException e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                        break;
                    case 2:
                        System.out.println("Elija el ID del alumno a editar:");
                        listarAlumnos(aservice);
                        System.out.print("ID: ");
                        id = Long.parseLong(sc.nextLine());
                        System.out.print("Nuevo nombre: ");
                        nombre = sc.nextLine();
                        System.out.print("Nuevos apellidos: ");
                        apellidos = sc.nextLine();
                        System.out.println("Grupos disponibles:");
                        listarGrupos(gservice);
                        System.out.print("ID del grupo (pulse Enter para dejar vacío): ");
                        String grupoInputEdit = sc.nextLine();
                        grupoId = grupoInputEdit.isEmpty() ? null : Long.parseLong(grupoInputEdit);
                        try {
                            int rowAffected = aservice.update(new Alumno(id, nombre, apellidos, grupoId));
                            if (rowAffected == 1)
                                System.out.println("✅ Alumno actualizado correctamente");
                            else
                                System.out.println("⚠️ No se encontró el alumno.");
                        } catch (SQLException e) {
                            System.out.println("❌ Error al actualizar: " + e.getMessage());
                        }
                        break;
                    case 3:
                        System.out.println("Elija el ID del alumno a borrar:");
                        listarAlumnos(aservice);
                        System.out.print("ID: ");
                        id = Long.parseLong(sc.nextLine());
                        try {
                            boolean deleted = aservice.delete(id);
                            if (deleted) System.out.println("✅ Alumno eliminado correctamente.");
                            else System.out.println("⚠️ No se encontró el alumno.");
                        } catch (SQLException e) {
                            System.out.println("❌ Error al borrar: " + e.getMessage());
                        }
                        break;
                    case 4:
                        listarAlumnos(aservice);
                        break;
                    case 5:
                        System.out.print("ID del alumno: ");
                        id = Long.parseLong(sc.nextLine());
                        Alumno alumno = aservice.requestById(id);
                        if (alumno != null)
                            System.out.println(alumno);
                        else
                            System.out.println("⚠️ Alumno no encontrado.");
                        break;
                    case 6:
                        volver = true;
                        break;
                    default:
                        System.out.println("Opción no válida.");
                        break;
                }
            } catch (NumberFormatException e) {
                System.out.println("⚠️ Error: Por favor, introduce un número válido.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        String url = "jdbc:mysql://localhost:3306/alumnos";
        String usuario = "root";
        String clave = "";

        ConnectionPool pool = new ConnectionPool(url, usuario, clave);

        GenericService<Grupo> gservice = new GenericService<>(pool.getConnection(), Grupo.class, "grupos");
        GenericService<Alumno> aservice = new GenericService<>(pool.getConnection(), Alumno.class, "alumnos");

        boolean salir = false;

        while (!salir) {
            try {
                System.out.println("\n--- GESTIÓN ESCOLAR ---");
                System.out.println("1. Gestión de Grupos");
                System.out.println("2. Gestión de Alumnos");
                System.out.println("3. Salir");

                System.out.print("Seleccione una opción: ");
                int opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1:
                        menuGrupos(sc, gservice);
                        break;
                    case 2:
                        menuAlumnos(sc, aservice, gservice);
                        break;
                    case 3:
                        salir = true;
                        pool.closeAll();
                        System.out.println("Conexiones cerradas. Saliendo...");
                        break;
                    default:
                        System.out.println("Opción no válida.");
                        break;
                }
            } catch (NumberFormatException e) {
                System.out.println("⚠️ Error: Por favor, introduce un número válido.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}