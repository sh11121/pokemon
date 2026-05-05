/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.poke.servidor;
import com.poke.PokeClient;
import com.poke.modelo.Pokemon;
import com.poke.modelo.PokemonList;
import com.poke.modelo.PokemonRef;
import java.util.ArrayList;
import java.util.List;

public class PokeService {

    private final PokeClient client = new PokeClient();
    private final List<Pokemon> cache = new ArrayList<>();

    public void cargarPokemones(int cantidad) throws Exception {
        PokemonList lista = client.fetchList(cantidad, 0);
        System.out.println("Total en la API: " + lista.count());
        System.out.println("Cargando " + lista.results().size() + " pokémons...\n");

        for (PokemonRef ref : lista.results()) {
            Pokemon p = client.fetchPokemon(ref.name());
            cache.add(p);
        }
    }

    public void mostrar() {
        System.out.printf("%-5s %-15s %-8s %-8s %-20s%n",
            "ID", "Nombre", "Altura", "Peso", "Tipos");
        System.out.println("-".repeat(60));

        for (Pokemon p : cache) {
            String tipos = p.types().stream()
                .map(t -> t.type().name())
                .reduce((a, b) -> a + ", " + b)
                .orElse("?");

            System.out.printf("%-5d %-15s %-8d %-8d %-20s%n",
                p.id(), p.name(), p.height(), p.weight(), tipos);
        }
    }
}