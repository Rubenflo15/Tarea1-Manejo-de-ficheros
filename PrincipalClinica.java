
package com.mycompany.mavenprojectruben;
import clases.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.NoSuchElementException;
import clases.TipoPerfil;


public class PrincipalClinica {

    static Scanner sc = new Scanner(System.in);
    static Sesion sesion = new Sesion();
    static File ficheroCredenciales = new File("credenciales.txt");
    static File carpetaAlergias = new File("alergias");
    static String[] ESPECIALIDADES = {"Odontología", "Fisioterapia", "Ginecología", "Cirugía plástica",
        "Digestivo", "Cirugía pediátrica", "Radiología", "Geriatría"};

    // ---------------- LEER DATOS DEL TECLADO ----------------

    static void mostrar(String texto) {
        System.out.println(texto);
    }

    static String preguntar(String mensaje) {
        mostrar(mensaje);
        return sc.nextLine();
    }

    static int leerNumero(String mensaje, int minimo, int maximo) {
        while (true) {
            try {
                int numero = Integer.parseInt(preguntar(mensaje).trim());
                if (numero >= minimo && numero <= maximo) {
                    return numero;
                }
                mostrar("El número debe estar entre " + minimo + " y " + maximo + ".");
            } catch (NumberFormatException e) {
                mostrar("Debes introducir un número.");
            }
        }
    }

    static int elegir(String menu, int minimo, int maximo) {
        mostrar(menu);
        return leerNumero("Elige una opción:", minimo, maximo);
    }

    // Si se pulsa Enter se queda el valor actual. No admite |
    static String leerOpcional(String mensaje, String actual) {
        while (true) {
            String texto = preguntar(mensaje).trim();
            if (!texto.contains("|")) {
                return texto.isEmpty() ? actual : texto;
            }
            mostrar("El carácter '|' no está permitido.");
        }
    }

    static String leerTexto(String mensaje) {
        String texto = leerOpcional(mensaje, "");
        while (texto.isEmpty()) {
            mostrar("El campo no puede estar vacío.");
            texto = leerOpcional(mensaje, "");
        }
        return texto;
    }

    static String leerConFormato(String mensaje, String formato, String error) {
        String texto = leerTexto(mensaje);
        while (!texto.matches(formato)) {
            mostrar(error);
            texto = leerTexto(mensaje);
        }
        return texto;
    }
    // Comprueba el DNI o NIE, incluida la letra
    static boolean nifValido(String nif) {
        if (!nif.matches("[0-9]{8}[A-Z]|[XYZ][0-9]{7}[A-Z]")) {
            return false;
        }
        String numero = nif.substring(0, 8).replace('X', '0').replace('Y', '1').replace('Z', '2');
        return nif.charAt(8) == "TRWAGMYFPDXBNJZSQVHLCKE".charAt(Integer.parseInt(numero) % 23);
    }
    static String leerNif() {
        String nif = leerTexto("NIF/NIE:").toUpperCase();
        while (!nifValido(nif)) {
            mostrar("NIF/NIE no válido (ej: 12345678Z o X1234567L).");
            nif = leerTexto("NIF/NIE:").toUpperCase();
        }
        return nif;
    }
    static List<Especialidad> leerEspecialidades() {
        List<Especialidad> lista = new ArrayList<>();
        Set<Integer> elegidas = new HashSet<>();
        for (int i = 0; i < ESPECIALIDADES.length; i++) {
            mostrar((i + 1) + ". " + ESPECIALIDADES[i]);
        }
        while (true) {
            int num = leerNumero("Número de especialidad (0 para terminar):", 0, ESPECIALIDADES.length);
            if (num == 0 && !lista.isEmpty()) {
                return lista;
            } else if (num == 0) {
                mostrar("Debes elegir al menos una especialidad.");
            } else if (!elegidas.add(num)) { // add devuelve false si ya estaba
                mostrar("Esa especialidad ya está elegida.");
            } else {
                lista.add(new Especialidad((long) num, ESPECIALIDADES[num - 1]));
                mostrar("Añadida: " + ESPECIALIDADES[num - 1]);
            }
        }
    }

    // Usuario o contraseña: devuelve null si no es válido
    static String leerCredencial(String mensaje, String campo, String vacio) {
        String texto = preguntar(mensaje);
        if (texto.isEmpty()) {
            mostrar(campo + " no puede estar " + vacio + ".");
        } else if (texto.matches(".*\\s.*")) {
            mostrar(campo + " no puede contener espacios.");
        } else if (texto.contains("|")) {
            mostrar("El carácter '|' no está permitido.");
        } else {
            return texto;
        }
        return null;
    }
    static int leerDosisOpcional(int actual) {
        while (true) {
            try {
                int dosis = Integer.parseInt(leerOpcional("Dosis máxima diaria (mg):", "" + actual));
                if (dosis >= 1 && dosis <= 100000) {
                    return dosis;
                }
                mostrar("La dosis debe estar entre 1 y 100000 mg.");
            } catch (NumberFormatException e) {
                mostrar("Debes introducir un número.");
            }
        }
    }

    static boolean confirmar(String mensaje) {
        while (true) {
            String respuesta = preguntar(mensaje + " (s/n)").trim().toLowerCase();
            if (respuesta.equals("s") || respuesta.equals("n")) {
                return respuesta.equals("s");
            }
            mostrar("Responde 's' o 'n'.");
        }
    }
    // ---------------- FICHEROS DE TEXTO Y PROPIEDADES ----------------
    static Properties cargarPropiedades() {
        Properties propiedades = new Properties();
        try (InputStream entrada = PrincipalClinica.class.getResourceAsStream("/application.properties")) {
            if (entrada == null) {
                mostrar("No se encuentra application.properties.");
            } else {
                propiedades.load(entrada);
            }
        } catch (IOException e) {
            mostrar("Error al leer las propiedades.");
        }
        return propiedades;
    }
    // Devuelve las líneas de credenciales.txt, o null si hay un error
    static List<String> leerCredenciales() {
        if (!ficheroCredenciales.exists()) {
            return new ArrayList<>();
        }
        try {
            List<String> lineas = Files.readAllLines(ficheroCredenciales.toPath(), StandardCharsets.UTF_8);
            lineas.removeIf(linea -> linea.isBlank());
            return lineas;
        } catch (IOException e) {
            mostrar("Error al leer credenciales.txt.");
            return null;
        }
    }
    static boolean guardarCredenciales(List<String> lineas) {
        try {
            Files.write(ficheroCredenciales.toPath(), lineas, StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
    //GESTIÓN DE EMPLEADOS
    static boolean usuarioRepetido(String usuario, List<String> lineas) {
        for (String linea : lineas) {
            if (usuario.equalsIgnoreCase(linea.split("\\|", -1)[0])) {
                return true;
            }
        }
        return usuario.equalsIgnoreCase(cargarPropiedades().getProperty("admin.usuario"));
    }
    static void gestionarEmpleados() {
        String menu = "--- GESTIÓN DE EMPLEADOS ---\n1.- Alta de secretario/a\n2.- Alta de enfermero/a\n"
                + "3.- Alta de cirujano/a\n0.- Volver";
        int opcion = elegir(menu, 0, 3);
        while (opcion != 0) {
            altaEmpleado(opcion);
            opcion = elegir(menu, 0, 3);
        }
    }
    // tipo: 1 = secretario, 2 = enfermero, 3 = cirujano
    static void altaEmpleado(int tipo) {
        List<String> lineas = leerCredenciales();
        if (lineas == null) {
            return;
        }
        mostrar("--- DATOS PERSONALES ---");
        String soloLetras = "[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+([ '-][a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+)*";
        String nombre = leerConFormato("Nombre:", soloLetras, "Solo se admiten letras.");
        String apellidos = leerConFormato("Apellidos:", soloLetras, "Solo se admiten letras.");
        String telefono = leerConFormato("Teléfono (9 dígitos):", "[0-9]{9}", "El teléfono debe tener 9 dígitos.");
        String email = leerConFormato("Email:", "[^@ ]+@[^@ ]+\\.[a-zA-Z]+", "Email no válido (ej: nombre@correo.com).");
        String nif = leerNif();
        String direccion = leerTexto("Dirección:");
        long id = lineas.size() + 1;
        mostrar("--- DATOS DEL PUESTO ---");
        Empleado empleado;
        String puesto;
        String datoPuesto;
        switch (tipo) {
            case 1:
                int anos = leerNumero("Años de experiencia en la clínica:", 0, 60);
                empleado = new Secretario(anos, id, nombre, apellidos, telefono, email, nif, direccion);
                puesto = "secretariado";
                datoPuesto = "Años de experiencia: " + anos;
                break;
            case 2:
                Tipocategoria categoria = Tipocategoria.valueOf(leerConFormato(
                        "Categoría (A, B o C):", "[ABCabc]", "Solo se admite A, B o C.").toUpperCase());
                empleado = new Enfermeria(categoria, id, nombre, apellidos, telefono, email, nif, direccion);
                puesto = "enfermeria";
                datoPuesto = "Categoría: " + categoria;
                break;
            default:
                Cirujano cirujano = new Cirujano(id, nombre, apellidos, telefono, email, nif, direccion);
                cirujano.setEspecialidades(leerEspecialidades());
                empleado = cirujano;
                puesto = "cirugia";
                datoPuesto = "Especialidades:";
                for (Especialidad esp : cirujano.getEspecialidades()) {
                    datoPuesto += " " + esp.getNombre();
                }   break;
        }
        mostrar("--- CREDENCIALES DE ACCESO ---");
        String usuario = leerCredencial("Nombre de usuario:", "El usuario", "vacío");
        if (usuario != null && usuarioRepetido(usuario, lineas)) {
            mostrar("Ese nombre de usuario ya existe.");
            usuario = null;
        }
        String password = usuario == null ? null : leerCredencial("Contraseña:", "La contraseña", "vacía");
        if (password == null) {
            mostrar("Registro cancelado.");
            return;
        }
        mostrar("--- RESUMEN DEL ALTA ---\nID: " + empleado.getIdEmpleado()
                + "\nNombre: " + nombre + " " + apellidos + "\nTeléfono: " + telefono
                + "\nEmail: " + email + "\nNIF/NIE: " + nif + "\nDirección: " + direccion
                + "\nPuesto: " + puesto + "\n" + datoPuesto + "\nUsuario: " + usuario);
        if (!confirmar("¿Confirmas el alta del empleado?")) {
            mostrar("Alta cancelada.");
            return;
        }
        // Los cirujanos se guardan con "cirugia", que no puede iniciar sesión
        lineas.add(usuario + "|" + password + "|" + nombre + " " + apellidos + "|" + puesto);
        mostrar(guardarCredenciales(lineas) ? "Empleado dado de alta correctamente."
                : "Error al escribir en credenciales.txt.");
    }
    //GESTIÓN DE ALERGIAS Y MEDICAMENTOS
    static void gestionarAlergias() {
        String menu = "--- GESTIÓN DE ALERGIAS Y MEDICAMENTOS ---\n1.- Ver alergias\n"
                + "2.- Nueva alergia a medicamento\n3.- Editar alergia\n0.- Volver";
        int opcion = elegir(menu, 0, 3);
        while (opcion != 0) {
            if (opcion == 1) {
                verAlergias();
            } else if (opcion == 2) {
                nuevaAlergia();
            } else {
                editarAlergia();
            }
            opcion = elegir(menu, 0, 3);
        }
    }
    // Lee los ficheros .dat de la carpeta y los ordena por id
    static List<Alergia> leerAlergias() {
        List<Alergia> lista = new ArrayList<>();
        File[] ficheros = carpetaAlergias.listFiles(); // null si la carpeta no existe
        if (ficheros == null) {
            return lista;
        }
        for (File fichero : ficheros) {
            if (fichero.getName().endsWith(".dat")) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero))) {
                    lista.add((Alergia) ois.readObject());
                } catch (IOException | ClassNotFoundException | ClassCastException e) {
                    mostrar("Fichero no válido: " + fichero.getName());
                }
            }
        }
        lista.sort((a, b) -> Long.compare(a.getId_alergia(), b.getId_alergia()));
        return lista;
    }
    static File ficheroAlergia(long id) {
        return new File(carpetaAlergias, "alergia_" + id + ".dat");
    }
    static boolean guardarAlergia(Alergia a) {
        carpetaAlergias.mkdirs();
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(ficheroAlergia(a.getId_alergia())))) {
            oos.writeObject(a);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
    static void mostrarAlergia(Alergia a) {
        Medicamento m = a.getMedicamento();
        mostrar("ID alergia: " + a.getId_alergia() + "\nAlergia: " + a.getNombre());
        if (m == null) {
            mostrar("Sin medicamento.");
        } else {
            mostrar("ID medicamento: " + m.getId()+ "\nMedicamento: " + m.getNombre()
                    + "\nPrincipio activo: " + m.getActivo() + "\nDosis máxima diaria: " + m.getMaxDosis() + " mg");
        }
    }
    static void verAlergias() {
        List<Alergia> lista = leerAlergias();
        if (lista.isEmpty()) {
            mostrar("No hay alergias registradas.");
            return;
        }
        mostrar("--- ALERGIAS REGISTRADAS ---");
        for (Alergia a : lista) {
            mostrarAlergia(a);
            mostrar("---------------------");
        }
    }
    static void nuevaAlergia() {
        long id = 1;
        for (Alergia a : leerAlergias()) {
            id = Math.max(id, a.getId_alergia() + 1);
        }
        while (ficheroAlergia(id).exists()) {
            id++;
        }
        mostrar("--- NUEVA ALERGIA ---");
        String nombre = leerTexto("Nombre de la alergia:");
        String nombreMed = leerTexto("Nombre del medicamento:");
        String activo = leerTexto("Principio activo:");
        int dosis = leerNumero("Dosis máxima diaria (mg):", 1, 100000);
        Alergia alergia = new Alergia(id, nombre, new Medicamento(id, nombreMed, activo, dosis));

        mostrar("--- RESUMEN ---");
        mostrarAlergia(alergia);
        if (!confirmar("¿Confirmas el alta de la alergia?")) {
            mostrar("Operación cancelada.");
            return;
        }
        mostrar(guardarAlergia(alergia) ? "Alergia guardada correctamente." : "Error al guardar el fichero.");
    }

    static void editarAlergia() {
        List<Alergia> lista = leerAlergias();
        if (lista.isEmpty()) {
            mostrar("No hay alergias registradas.");
            return;
        }
        mostrar("--- ALERGIAS DISPONIBLES ---");
        for (Alergia a : lista) {
            mostrar(a.getId_alergia() + ".- " + a.getNombre());
        }
        int id = leerNumero("ID de la alergia a editar (0 para cancelar):", Integer.MIN_VALUE, Integer.MAX_VALUE);
        if (id == 0) {
            return;
        }
        Alergia elegida = null;
        for (Alergia a : lista) {
            if (a.getId_alergia() == id) {
                elegida = a;
            }
        }
        if (elegida == null || elegida.getMedicamento() == null) {
            mostrar("No existe una alergia con ese ID.");
            return;
        }
        mostrar("--- DATOS ACTUALES ---");
        mostrarAlergia(elegida);

        Medicamento med = elegida.getMedicamento();
        mostrar("--- DATOS NUEVOS (Enter para no cambiar) ---");
        String nombre = leerOpcional("Nombre de la alergia:", elegida.getNombre());
        String nombreMed = leerOpcional("Nombre del medicamento:", med.getNombre());
        String activo = leerOpcional("Principio activo:", med.getActivo());
        int dosis = leerDosisOpcional(med.getMaxDosis());

        mostrar("--- RESUMEN DE LOS CAMBIOS ---\nAlergia: " + nombre + "\nMedicamento: " + nombreMed
                + "\nPrincipio activo: " + activo + "\nDosis máxima diaria: " + dosis + " mg");
        if (!confirmar("¿Confirmas los cambios?")) {
            mostrar("Edición cancelada.");
            return;
        }
        elegida.setNombre(nombre);
        med.setNombre(nombreMed);
        med.setActivo(activo);
        med.setMaxDosis(dosis);
        mostrar(guardarAlergia(elegida) ? "Alergia actualizada correctamente." : "Error al guardar el fichero.");
    }
    //LOGIN Y MENÚS
    static void iniciarSesion(String usuario, String nombre, TipoPerfil perfil) {
        sesion.setUsuario(usuario);
        sesion.setNombre(nombre);
        sesion.setTipoPerfil(perfil);
        sesion.setIniciada(true);
        mostrar("Bienvenido: " + nombre + ", tienes el rol de: " + perfil);
        mostrarMenuPerfil();
    }
    static void cerrarSesion() {
        sesion.setUsuario(null);
        sesion.setNombre(null);
        sesion.setTipoPerfil(TipoPerfil.INVITADO);
        sesion.setIniciada(false);
        mostrar("Sesión cerrada. Pasa a usuario invitado.");
    }
    static void hacerLogin() {
        if (sesion.isIniciada()) {
            mostrar("Ya hay una sesión iniciada.");
            return;
        }
        String usuario = preguntar("Nombre de usuario:");
        String password = preguntar("Contraseña:");
        if (usuario.isBlank() || password.isBlank()) {
            mostrar("El usuario y la contraseña no pueden estar vacíos.");
            return;
        }
        Properties propiedades = cargarPropiedades();
        if (usuario.equals(propiedades.getProperty("admin.usuario"))
                && password.equals(propiedades.getProperty("admin.password"))) {
            iniciarSesion(usuario, "Administrador General", TipoPerfil.ADMINISTRADOR);
            return;
        }
        List<String> lineas = leerCredenciales();
        if (lineas == null) {
            return;
        }
        for (String linea : lineas) {
            String[] datos = linea.split("\\|", -1);
            if (datos.length == 4 && usuario.equals(datos[0]) && password.equals(datos[1])) {
                String perfil = datos[3].trim().toLowerCase();
                if (perfil.equals("secretariado") || perfil.equals("enfermeria")) {
                    iniciarSesion(usuario, datos[2], TipoPerfil.valueOf(perfil.toUpperCase()));
                    return;
                }
            }
        }
        mostrar("Usuario o contraseña incorrectos.");
    }
    // El administrador ve las opciones de los dos perfiles
    static void mostrarMenuPerfil() {
        while (sesion.isIniciada()) {
            mostrar("--- MENÚ " + sesion.getTipoPerfil() + " ---");
            if (sesion.getTipoPerfil() == TipoPerfil.SECRETARIADO) {
                if (elegir("1.- Gestionar empleados\n2.- Cerrar sesión", 1, 2) == 1) {
                    gestionarEmpleados();
                } else {
                    cerrarSesion();
                }
            } else if (sesion.getTipoPerfil() == TipoPerfil.ENFERMERIA) {
                if (elegir("1.- Gestionar alergias y medicamentos\n2.- Cerrar sesión", 1, 2) == 1) {
                    gestionarAlergias();
                } else {
                    cerrarSesion();
                }
            } else {
                int opcion = elegir("1.- Gestionar empleados\n2.- Gestionar alergias y medicamentos\n"
                        + "3.- Cerrar sesión", 1, 3);
                if (opcion == 1) {
                    gestionarEmpleados();
                } else if (opcion == 2) {
                    gestionarAlergias();
                } else {
                    cerrarSesion();
                }
            }
        }
    }
    public static void main(String[] args) {
        try {
            while (elegir("--- MENÚ PRINCIPAL ---\n1.- Login\n0.- Salir", 0, 1) == 1) {
                hacerLogin();
            }
            mostrar("SALIENDO");
        } catch (NoSuchElementException e) {
            mostrar("Entrada cerrada. SALIENDO.");
        } catch (Exception e) {
            mostrar("Error inesperado: " + e.getMessage());
        }
    }
}