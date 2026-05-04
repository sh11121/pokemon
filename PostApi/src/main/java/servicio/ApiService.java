/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

/**
 *
 * @author emgallego
 */
import  modelo.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import static one.xingyi.core.http.JavaHttpClient.httpClient;
import org.json.JSONObject;
public class ApiService {
    //crear ek cliente  http:  el cliente no cambia  , es una constante
    
    private static final  HttpClient httpclient = HttpClient.newBuilder().version(HttpClient.Version.HTTP_2).build();
    //la url no cambia
    private static final String API_URL = "https://jsonplaceholder.typicode.com/posts/";
    
    public Post getPost(int id) throws IOException, InterruptedException{
    // contruir la peticion
    HttpRequest request = HttpRequest.newBuilder()
                          .GET()
                          .uri(URI.create(API_URL +id))
                          .header("Accept","Application/json")
                          .build();
    
    //enviar la peticion
    HttpResponse <String> response = httpClient.send(request,HttpResponse.BodyHandlers.ofString());
    // verificar el estado
    if(response.statusCode()!=200){
        System.out.println("error : "+response.statusCode());
    }
    //mapeo
    String jsonString = response.body();
    
    //creamos un jsonObject
    
    JSONObject jsonObject = new JSONObject(jsonString);
    //usamos  ese  nuev contructor  para crear el post
    Post post=new Post (jsonObject);
    
    return post;
    }
}
