/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.postapi;

/**
 *
 * @author emgallego
 */
import modelo.Post;
import servicio.ApiService;
import java.io.IOException;

public class PostApi {
    
    public static void main(String[] args) {
        System.out.println("consumiento api de post");
        ApiService apiService = new ApiService();
        try {
            Post post = apiService.getPost(3);
            if (post != null) {
                System.out.println("post recibido");
                System.out.println("ID: " + post.getId());
                System.out.println("titulo: " + post.getTitle());
                System.out.println("cuerpo: " + post.getBody());
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}
