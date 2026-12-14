import java.util.Comparator;

static final int monedas = 600;

record PeticionASantaClaus(String nombre, int bondad, int costeRegalo){}

void main(String[] args){

    int niñosAtendidos = 0;
    try {
        List<String> lines = Files.readAllLines(Path.of(args[0]));
        List<PeticionASantaClaus> peticiones = new ArrayList<>(lines.size());
        for(var line : lines){
            String[] data = line.split(";");
            String nombre = data[0];
            int bondad = Integer.parseInt(data[1]);
            int costeRegalo = Integer.parseInt(data[2]);
            peticiones.add(new PeticionASantaClaus(nombre, bondad, costeRegalo));
        }

        peticiones = peticiones.stream()
            .filter(peticion -> peticion.bondad >= 5)
            .sorted(Comparator.comparingInt(PeticionASantaClaus::bondad).reversed())
            .toList();

        int monedasRestantes = monedas;
        Iterator<PeticionASantaClaus> peticionesIterator = peticiones.iterator();
        PeticionASantaClaus peticion;
        while(peticionesIterator.hasNext() && monedasRestantes > 0){
            peticion = peticionesIterator.next();
            if (peticion.costeRegalo() <= monedasRestantes){
                niñosAtendidos++;
                monedasRestantes -= peticion.costeRegalo();
            }
        }
    } catch (Exception e) {
	    e.getMessage();
    }

    IO.println(niñosAtendidos);

}
