package com.poke;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.poke.modelo.Pokemon;
import com.poke.modelo.PokemonList;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;

public class PokeClient {

    private static final String BASE_URL = "https://pokeapi.co/api/v2";
    private final ObjectMapper mapper = new ObjectMapper();

    public PokemonList fetchList(int limit, int offset) throws Exception {
        String url = BASE_URL + "/pokemon?limit=" + limit + "&offset=" + offset;
        return get(url, PokemonList.class);
    }

    public Pokemon fetchPokemon(String nameOrId) throws Exception {
        String url = BASE_URL + "/pokemon/" + nameOrId;
        return get(url, Pokemon.class);
    }

    private <T> T get(String url, Class<T> clazz) throws Exception {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(url);
            return client.execute(request, response -> {
                String body = EntityUtils.toString(response.getEntity());
                return mapper.readValue(body, clazz);
            });
        }
    }
}