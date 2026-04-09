package service;

import java.util.Scanner;
import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import dao.TopicoForumDAO;
import model.TopicoForum;
import spark.Request;
import spark.Response;

public class TopicoForumService {

    private TopicoForumDAO topicoDAO = new TopicoForumDAO();
    private String form;
    private final int FORM_INSERT = 1;
    private final int FORM_DETAIL = 2;
    private final int FORM_UPDATE = 3;
    private final int FORM_ORDERBY_ID = 1;
    private final int FORM_ORDERBY_TITULO = 2;
    private final int FORM_ORDERBY_DATAPUBLICACAO = 3;
    
    public TopicoForumService() {
        makeForm();
    }

    public void makeForm() {
        makeForm(FORM_INSERT, new TopicoForum(), FORM_ORDERBY_TITULO);
    }

    public void makeForm(int orderBy) {
        makeForm(FORM_INSERT, new TopicoForum(), orderBy);
    }

    public void makeForm(int tipo, TopicoForum topico, int orderBy) {
        String nomeArquivo = "form.html";
        form = "";
        try {
            Scanner entrada = new Scanner(new File(nomeArquivo));
            while(entrada.hasNext()){
                form += (entrada.nextLine() + "\n");
            }
            entrada.close();
        } catch (Exception e) { System.out.println(e.getMessage()); }
        
        String umTopico = "";
        if(tipo != FORM_INSERT) {
            umTopico += "\t<table width=\"80%\" bgcolor=\"#f3f3f3\" align=\"center\">";
            umTopico += "\t\t<tr>";
            umTopico += "\t\t\t<td align=\"left\"><font size=\"+2\"><b>&nbsp;&nbsp;&nbsp;<a href=\"/topico/list/1\">Novo Tópico</a></b></font></td>";
            umTopico += "\t\t</tr>";
            umTopico += "\t</table>";
            umTopico += "\t<br>";            
        }
        
        if(tipo == FORM_INSERT || tipo == FORM_UPDATE) {
            String action = "/topico/";
            String name, tituloDescricao, buttonLabel;
            if (tipo == FORM_INSERT){
                action += "insert";
                name = "Inserir Tópico";
                tituloDescricao = "Dúvida sobre Java...";
                buttonLabel = "Inserir";
            } else {
                action += "update/" + topico.getIdTopico();
                name = "Atualizar Tópico (ID " + topico.getIdTopico() + ")";
                tituloDescricao = topico.getTitulo();
                buttonLabel = "Atualizar";
            }
            umTopico += "\t<form class=\"form--register\" action=\"" + action + "\" method=\"post\" id=\"form-add\">";
            umTopico += "\t<table width=\"80%\" bgcolor=\"#f3f3f3\" align=\"center\">";
            umTopico += "\t\t<tr>";
            umTopico += "\t\t\t<td colspan=\"3\" align=\"left\"><font size=\"+2\"><b>&nbsp;&nbsp;&nbsp;" + name + "</b></font></td>";
            umTopico += "\t\t</tr>";
            umTopico += "\t\t<tr>";
            umTopico += "\t\t\t<td colspan=\"3\" align=\"left\">&nbsp;</td>";
            umTopico += "\t\t</tr>";
            umTopico += "\t\t<tr>";
            umTopico += "\t\t\t<td>&nbsp;Título: <input class=\"input--register\" type=\"text\" name=\"titulo\" value=\""+ tituloDescricao +"\"></td>";
            umTopico += "\t\t\t<td>ID Usuário: <input class=\"input--register\" type=\"text\" name=\"idUsuario\" value=\""+ (topico.getIdUsuario() == -1 ? "" : topico.getIdUsuario()) +"\"></td>";
            umTopico += "\t\t\t<td>Status (1=Ativo, 0=Inativo): <input class=\"input--register\" type=\"text\" name=\"status\" value=\""+ topico.getStatus() +"\"></td>";
            umTopico += "\t\t</tr>";
            umTopico += "\t\t<tr>";
            umTopico += "\t\t\t<td colspan=\"2\">&nbsp;Conteúdo: <input class=\"input--register\" style=\"width: 90%;\" type=\"text\" name=\"conteudo\" value=\""+ topico.getConteudo() +"\"></td>";
            umTopico += "\t\t\t<td>Data: <input class=\"input--register\" type=\"text\" name=\"dataPublicacao\" value=\""+ topico.getDataPublicacao().toString() + "\"></td>";
            umTopico += "\t\t</tr>";
            umTopico += "\t\t<tr>";
            umTopico += "\t\t\t<td colspan=\"3\" align=\"center\"><input type=\"submit\" value=\""+ buttonLabel +"\" class=\"input--main__style input--button\"></td>";
            umTopico += "\t\t</tr>";
            umTopico += "\t</table>";
            umTopico += "\t</form>";        
        } else if (tipo == FORM_DETAIL){
            umTopico += "\t<table width=\"80%\" bgcolor=\"#f3f3f3\" align=\"center\">";
            umTopico += "\t\t<tr>";
            umTopico += "\t\t\t<td colspan=\"3\" align=\"left\"><font size=\"+2\"><b>&nbsp;&nbsp;&nbsp;Detalhar Tópico (ID " + topico.getIdTopico() + ")</b></font></td>";
            umTopico += "\t\t</tr>";
            umTopico += "\t\t<tr>";
            umTopico += "\t\t\t<td colspan=\"3\" align=\"left\">&nbsp;</td>";
            umTopico += "\t\t</tr>";
            umTopico += "\t\t<tr>";
            umTopico += "\t\t\t<td>&nbsp;Título: "+ topico.getTitulo() +"</td>";
            umTopico += "\t\t\t<td>ID Usuário: "+ topico.getIdUsuario() +"</td>";
            umTopico += "\t\t\t<td>Status: "+ topico.getStatus() +"</td>";
            umTopico += "\t\t</tr>";
            umTopico += "\t\t<tr>";
            umTopico += "\t\t\t<td colspan=\"2\">&nbsp;Conteúdo: "+ topico.getConteudo() +"</td>";
            umTopico += "\t\t\t<td>Data: "+ topico.getDataPublicacao().toString() + "</td>";
            umTopico += "\t\t</tr>";
            umTopico += "\t</table>";        
        } else {
            System.out.println("ERRO! Tipo não identificado " + tipo);
        }
        form = form.replaceFirst("<UM-TOPICO>", umTopico);
        
        String list = new String("<table width=\"80%\" align=\"center\" bgcolor=\"#f3f3f3\">");
        list += "\n<tr><td colspan=\"6\" align=\"left\"><font size=\"+2\"><b>&nbsp;&nbsp;&nbsp;Relação de Tópicos</b></font></td></tr>\n" +
                "\n<tr><td colspan=\"6\">&nbsp;</td></tr>\n" +
                "\n<tr>\n" + 
                "\t<td><a href=\"/topico/list/" + FORM_ORDERBY_ID + "\"><b>ID</b></a></td>\n" +
                "\t<td><a href=\"/topico/list/" + FORM_ORDERBY_TITULO + "\"><b>Título</b></a></td>\n" +
                "\t<td><a href=\"/topico/list/" + FORM_ORDERBY_DATAPUBLICACAO + "\"><b>Data Pub.</b></a></td>\n" +
                "\t<td width=\"100\" align=\"center\"><b>Detalhar</b></td>\n" +
                "\t<td width=\"100\" align=\"center\"><b>Atualizar</b></td>\n" +
                "\t<td width=\"100\" align=\"center\"><b>Excluir</b></td>\n" +
                "</tr>\n";
        
        List<TopicoForum> topicos;
        if (orderBy == FORM_ORDERBY_ID) {                   topicos = topicoDAO.getOrderByID();
        } else if (orderBy == FORM_ORDERBY_TITULO) {        topicos = topicoDAO.getOrderByTitulo();
        } else if (orderBy == FORM_ORDERBY_DATAPUBLICACAO) {topicos = topicoDAO.getOrderByDataPublicacao();
        } else {                                            topicos = topicoDAO.get();
        }

        int i = 0;
        String bgcolor = "";
        for (TopicoForum t : topicos) {
            bgcolor = (i++ % 2 == 0) ? "#fff5dd" : "#dddddd";
            list += "\n<tr bgcolor=\""+ bgcolor +"\">\n" + 
                      "\t<td>" + t.getIdTopico() + "</td>\n" +
                      "\t<td>" + t.getTitulo() + "</td>\n" +
                      "\t<td>" + t.getDataPublicacao().toString() + "</td>\n" +
                      "\t<td align=\"center\" valign=\"middle\"><a href=\"/topico/" + t.getIdTopico() + "\"><img src=\"/image/detail.png\" width=\"20\" height=\"20\"/></a></td>\n" +
                      "\t<td align=\"center\" valign=\"middle\"><a href=\"/topico/update/" + t.getIdTopico() + "\"><img src=\"/image/update.png\" width=\"20\" height=\"20\"/></a></td>\n" +
                      "\t<td align=\"center\" valign=\"middle\"><a href=\"javascript:confirmarDeleteTopico('" + t.getIdTopico() + "', '" + t.getTitulo() + "');\"><img src=\"/image/delete.png\" width=\"20\" height=\"20\"/></a></td>\n" +
                      "</tr>\n";
        }
        list += "</table>";        
        form = form.replaceFirst("<LISTAR-TOPICO>", list);                
    }
    
    public Object insert(Request request, Response response) {
        int idUsuario = Integer.parseInt(request.queryParams("idUsuario"));
        String titulo = request.queryParams("titulo");
        String conteudo = request.queryParams("conteudo");
        LocalDateTime dataPublicacao = LocalDateTime.parse(request.queryParams("dataPublicacao"));
        int status = Integer.parseInt(request.queryParams("status"));
        
        String resp = "";
        
        TopicoForum topico = new TopicoForum(-1, idUsuario, titulo, conteudo, dataPublicacao, status);
        
        if(topicoDAO.insert(topico) == true) {
            resp = "Tópico (" + titulo + ") inserido!";
            response.status(201); // 201 Created
        } else {
            resp = "Tópico (" + titulo + ") não inserido!";
            response.status(404); // 404 Not found
        }
            
        makeForm();
        return form.replaceFirst("<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\"\">", "<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\""+ resp +"\">");
    }

    public Object get(Request request, Response response) {
        int id = Integer.parseInt(request.params(":id"));        
        TopicoForum topico = (TopicoForum) topicoDAO.get(id);
        
        if (topico != null) {
            response.status(200); // success
            makeForm(FORM_DETAIL, topico, FORM_ORDERBY_TITULO);
        } else {
            response.status(404); // 404 Not found
            String resp = "Tópico " + id + " não encontrado.";
            makeForm();
            form.replaceFirst("<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\"\">", "<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\""+ resp +"\">");     
        }

        return form;
    }

    public Object getToUpdate(Request request, Response response) {
        int id = Integer.parseInt(request.params(":id"));        
        TopicoForum topico = (TopicoForum) topicoDAO.get(id);
        
        if (topico != null) {
            response.status(200); // success
            makeForm(FORM_UPDATE, topico, FORM_ORDERBY_TITULO);
        } else {
            response.status(404); // 404 Not found
            String resp = "Tópico " + id + " não encontrado.";
            makeForm();
            form.replaceFirst("<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\"\">", "<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\""+ resp +"\">");     
        }

        return form;
    }
    
    public Object getAll(Request request, Response response) {
        int orderBy = Integer.parseInt(request.params(":orderby"));
        makeForm(orderBy);
        response.header("Content-Type", "text/html");
        response.header("Content-Encoding", "UTF-8");
        return form;
    }            
    
    public Object update(Request request, Response response) {
        int id = Integer.parseInt(request.params(":id"));
        TopicoForum topico = topicoDAO.get(id);
        String resp = "";       

        if (topico != null) {
            topico.setIdUsuario(Integer.parseInt(request.queryParams("idUsuario")));
            topico.setTitulo(request.queryParams("titulo"));
            topico.setConteudo(request.queryParams("conteudo"));
            topico.setDataPublicacao(LocalDateTime.parse(request.queryParams("dataPublicacao")));
            topico.setStatus(Integer.parseInt(request.queryParams("status")));
            topicoDAO.update(topico);
            response.status(200); // success
            resp = "Tópico (ID " + topico.getIdTopico() + ") atualizado!";
        } else {
            response.status(404); // 404 Not found
            resp = "Tópico (ID " + id + ") não encontrado!";
        }
        makeForm();
        return form.replaceFirst("<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\"\">", "<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\""+ resp +"\">");
    }

    public Object delete(Request request, Response response) {
        int id = Integer.parseInt(request.params(":id"));
        TopicoForum topico = topicoDAO.get(id);
        String resp = "";       

        if (topico != null) {
            topicoDAO.delete(id);
            response.status(200); // success
            resp = "Tópico (" + id + ") excluído!";
        } else {
            response.status(404); // 404 Not found
            resp = "Tópico (" + id + ") não encontrado!";
        }
        makeForm();
        return form.replaceFirst("<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\"\">", "<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\""+ resp +"\">");
    }
}