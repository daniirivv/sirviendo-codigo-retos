static final int MONEDAS = 600;
static final int BONDAD_MINIMA = 5;
static final int CAMPOS_POR_LINEA = 3;

record CartaAPapaNoel(String nombre, int bondad, int costeRegalo){}

List<CartaAPapaNoel> parsearEntrada(Path path) throws IOException {
    List<CartaAPapaNoel> cartas = new ArrayList<>();

    try (BufferedReader reader = Files.newBufferedReader(path)) {
        String linea;
        int numeroLinea = 0;
        while ((linea = reader.readLine()) != null) {
            numeroLinea++;
            if (linea.isBlank()) continue;

            String[] campos = linea.split(";");
            if (campos.length != CAMPOS_POR_LINEA) {
                throw new IllegalArgumentException(
                    "Línea " + numeroLinea + ": se esperaban " + CAMPOS_POR_LINEA
                    + " campos y hay " + campos.length + " -> \"" + linea + "\"");
            }

            cartas.add(new CartaAPapaNoel(
                campos[0],
                Integer.parseInt(campos[1]),
                Integer.parseInt(campos[2])
            ));
        }
    }
    return cartas;
}

Stream<CartaAPapaNoel> filtrarYOrdenar(List<CartaAPapaNoel> cartas){
    return cartas.stream()
        .filter(peticion -> peticion.bondad() >= BONDAD_MINIMA)
        .sorted(Comparator.comparingInt(CartaAPapaNoel::bondad).reversed());
}

int calcularMaxCartasAtendidas(int monedas, Stream<CartaAPapaNoel> cartas){
    int cartasAtendidas = 0;

    Iterator<CartaAPapaNoel> cartasIterator = cartas.iterator();
    CartaAPapaNoel peticion;
    while(cartasIterator.hasNext() && monedas > 0){
        peticion = cartasIterator.next();
        if (peticion.costeRegalo() <= monedas){
            cartasAtendidas++;
            monedas -= peticion.costeRegalo();
        }
    }

    return cartasAtendidas;
}

void main(String[] args){
    if (args.length != 1) {
        System.err.println("Uso: java solution.java <fichero.csv>");
        System.exit(1);
    }

    try {
        List<CartaAPapaNoel> cartas = parsearEntrada(Path.of(args[0]));
        IO.println(calcularMaxCartasAtendidas(MONEDAS, filtrarYOrdenar(cartas)));
    } catch (IOException e) {
        System.err.println("No se pudo leer el fichero: " + e.getMessage());
        System.exit(2);
    } catch (IllegalArgumentException e) {
        System.err.println("Entrada inválida: " + e.getMessage());
        System.exit(3);
    }
}
