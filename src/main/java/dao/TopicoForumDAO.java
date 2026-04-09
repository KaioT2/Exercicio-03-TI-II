package dao;

import model.TopicoForum;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TopicoForumDAO extends DAO {    
    
    public TopicoForumDAO() {
        super();
        conectar();
    }
    
    public void finalize() {
        close();
    }
    
    public boolean insert(TopicoForum topico) {
        boolean status = false;
        try {
            String sql = "INSERT INTO topico_forum (id_usuario, titulo, conteudo, data_publicacao, status) "
                       + "VALUES (?, ?, ?, ?, ?);";
            PreparedStatement st = conexao.prepareStatement(sql);
            st.setInt(1, topico.getIdUsuario());
            st.setString(2, topico.getTitulo());
            st.setString(3, topico.getConteudo());
            st.setTimestamp(4, Timestamp.valueOf(topico.getDataPublicacao()));
            st.setInt(5, topico.getStatus());
            st.executeUpdate();
            st.close();
            status = true;
        } catch (SQLException u) {  
            throw new RuntimeException(u);
        }
        return status;
    }

    public TopicoForum get(int idTopico) {
        TopicoForum topico = null;
        
        try {
            Statement st = conexao.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY);
            String sql = "SELECT * FROM topico_forum WHERE id_topico=" + idTopico;
            ResultSet rs = st.executeQuery(sql);    
            if(rs.next()){            
                 topico = new TopicoForum(
                     rs.getInt("id_topico"), 
                     rs.getInt("id_usuario"), 
                     rs.getString("titulo"), 
                     rs.getString("conteudo"), 
                     rs.getTimestamp("data_publicacao").toLocalDateTime(),
                     rs.getInt("status")
                 );
            }
            st.close();
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
        return topico;
    }
    
    public List<TopicoForum> get() {
        return get("");
    }
    
    public List<TopicoForum> getOrderByID() {
        return get("id_topico");        
    }
    
    public List<TopicoForum> getOrderByTitulo() {
        return get("titulo");        
    }
    
    public List<TopicoForum> getOrderByDataPublicacao() {
        return get("data_publicacao");        
    }
    
    private List<TopicoForum> get(String orderBy) {
        List<TopicoForum> topicos = new ArrayList<TopicoForum>();
        
        try {
            Statement st = conexao.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY);
            String sql = "SELECT * FROM topico_forum" + ((orderBy.trim().length() == 0) ? "" : (" ORDER BY " + orderBy));
            ResultSet rs = st.executeQuery(sql);               
            while(rs.next()) {                    
                TopicoForum t = new TopicoForum(
                     rs.getInt("id_topico"), 
                     rs.getInt("id_usuario"), 
                     rs.getString("titulo"), 
                     rs.getString("conteudo"), 
                     rs.getTimestamp("data_publicacao").toLocalDateTime(),
                     rs.getInt("status")
                );
                topicos.add(t);
            }
            st.close();
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
        return topicos;
    }
    
    public boolean update(TopicoForum topico) {
        boolean status = false;
        try {  
            String sql = "UPDATE topico_forum SET id_usuario = ?, titulo = ?, conteudo = ?, data_publicacao = ?, status = ? WHERE id_topico = ?";
            PreparedStatement st = conexao.prepareStatement(sql);
            st.setInt(1, topico.getIdUsuario());
            st.setString(2, topico.getTitulo());
            st.setString(3, topico.getConteudo());
            st.setTimestamp(4, Timestamp.valueOf(topico.getDataPublicacao()));
            st.setInt(5, topico.getStatus());
            st.setInt(6, topico.getIdTopico());
            st.executeUpdate();
            st.close();
            status = true;
        } catch (SQLException u) {  
            throw new RuntimeException(u);
        }
        return status;
    }
    
    public boolean delete(int idTopico) {
        boolean status = false;
        try {  
            Statement st = conexao.createStatement();
            st.executeUpdate("DELETE FROM topico_forum WHERE id_topico = " + idTopico);
            st.close();
            status = true;
        } catch (SQLException u) {  
            throw new RuntimeException(u);
        }
        return status;
    }
}