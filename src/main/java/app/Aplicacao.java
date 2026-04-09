package app;

import static spark.Spark.*;
import service.TopicoForumService;

public class Aplicacao {
    
    private static TopicoForumService topicoService = new TopicoForumService();
    
    public static void main(String[] args) {
        port(6789);
        
        staticFiles.location("/public");
        
        post("/topico/insert", (request, response) -> topicoService.insert(request, response));

        get("/topico/:id", (request, response) -> topicoService.get(request, response));
        
        get("/topico/list/:orderby", (request, response) -> topicoService.getAll(request, response));

        get("/topico/update/:id", (request, response) -> topicoService.getToUpdate(request, response));
        
        post("/topico/update/:id", (request, response) -> topicoService.update(request, response));
           
        get("/topico/delete/:id", (request, response) -> topicoService.delete(request, response));
    }
}