package cl.duoc.inmobiliaria.repository;

import cl.duoc.inmobiliaria.model.Casa;
import cl.duoc.inmobiliaria.model.Departamento;
import cl.duoc.inmobiliaria.model.Vivienda;
import cl.duoc.inmobiliaria.utils.Conexion;

import java.sql.*;
import java.util.ArrayList;


public class ViviendaRepository {
    private Connection coneLocal;

    public ViviendaRepository() {
    }

    public boolean agregarVivienda(Vivienda v) throws SQLException {
        boolean inserto = false;
        try{
            coneLocal= new Conexion().getCone();
            String sql = "INSERT INTO vivienda (codigo, superficie, habitaciones, tipo, tiene_patio, piso, gastoComunAlDia, tieneEstacionamiento) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1,v.getCodigo());
            ps.setDouble(2,v.getSuperficie());
            ps.setInt(3,v.getHabitaciones());
            if(v instanceof Casa){
                Casa c = (Casa) v;
                ps.setString(4,"Casa");
                ps.setBoolean(5,c.isTienePatio());
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7,Types.BOOLEAN);
                ps.setNull(8,Types.BOOLEAN);

            }else if(v instanceof Departamento){
                Departamento d = (Departamento) v;
                ps.setString(4,"Departamento");
                ps.setNull(5,Types.BOOLEAN);
                ps.setInt(6,d.getPiso());
                ps.setBoolean(7,d.isGastoComunAlDia());
                ps.setBoolean(8,d.tieneEstacionamientoAsignado());
            }

            int res = ps.executeUpdate();
            if(res==1) {
                inserto = true;
            }

        } catch (Exception e) {
            System.err.println(e.getMessage());

        }finally {
            coneLocal.close();
        }
        return inserto;
    }

    public ArrayList<Vivienda>verViviendas() throws SQLException{
        ArrayList<Vivienda> viviendas = new ArrayList<>();
        try{
            coneLocal = new Conexion().getCone();
            String sql = "SELECT codigo,superficie,habitaciones From vivienda";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                String codigo = rs.getString(1);
                Double superficie = rs.getDouble(2);
                int habitaciones = rs.getInt(3);
                String tipo = rs.getString(4);
                Vivienda v;
                if(tipo.equalsIgnoreCase("Casa")){
                    boolean tienePatio = rs.getBoolean(5);
                    v = new Casa(codigo,superficie,habitaciones,tienePatio);
                }else{
                    int piso = rs.getInt(6);
                    boolean gastoComunAlDia = rs.getBoolean(7);
                    v = new Departamento(codigo,superficie,habitaciones,piso,gastoComunAlDia);
                }
            }

        } catch (Exception e) {
            System.err.println(e.getMessage());
        }finally{
            coneLocal.close();
        }
        return viviendas;
    }

    public boolean eliminarVivienda(String codigo) throws SQLException{
        boolean resp = false;
        try{
            coneLocal = new Conexion().getCone();
            String sql = "DELETE FROM vivienda WHERE codigo=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(codigo));
            int i = ps.executeUpdate();
            if(i==1){
                resp = true;
            }

        } catch (Exception e) {
            System.err.println(e.getMessage());
        }finally {
            coneLocal.close();
        }

        return resp;
    }

    public Vivienda verVivienda(String codigo) throws SQLException {
        Vivienda v = null;
        try {
            coneLocal = new Conexion().getCone();
            String sql = "SELECT codigo,superficie,habitaciones,tipo,tienePatio,piso,gastoComunAlDia FROM vivienda WHERE codigo=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1,codigo);
            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                double superficie = rs.getDouble(2);
                int habitaciones = rs.getInt(3);
                String tipo = rs.getString(4);

                if(tipo.equalsIgnoreCase("Casa")){
                    boolean tienePatio = rs.getBoolean(5);
                    v = new Casa(codigo,superficie,habitaciones,tienePatio);
                }else{
                    int piso = rs.getInt(6);
                    boolean gastoComunAlDia = rs.getBoolean(7);
                    Departamento d = new Departamento(codigo,superficie,habitaciones,piso,gastoComunAlDia);
                    if(rs.getBoolean(8)){
                        d.asignarEstacionamiento();
                    }
                    v = d;
                }
            }
        } catch (Exception e) {

        }finally {
            coneLocal.close();
        }
        return v;
    }

    public boolean modificarVivienda(Vivienda v) throws SQLException{
        boolean modifico = false;
        try{
            coneLocal = new Conexion().getCone();
            if(v instanceof Casa) {
                Casa c = (Casa) v;
                String sql = "UPDATE vivienda SET superficie=?,habitaciones=?,tipo='Casa', tiene_patio=?, piso=NULL, gastoComunAlDia=NULL, tieneEstacionamiento=null WHERE codigo=?";
                PreparedStatement ps = coneLocal.prepareStatement(sql);
                ps.setDouble(1,c.getSuperficie());
                ps.setInt(2,c.getHabitaciones());
                ps.setBoolean(3, c.isTienePatio());
                ps.setString(4, c.getCodigo());
            }else if(v instanceof Departamento){
                Departamento d = (Departamento) v;
                String sql = "UPDATE vivienda SET superficie=?,habitaciones=?,tipo='Departamento',tiene_patio=null,piso=?,gastoComunAlDia=?, tieneEstacionamiento=? WHERE codigo = ?";
                PreparedStatement ps = coneLocal.prepareStatement(sql);
                ps.setDouble(1,d.getSuperficie());
                ps.setInt(2,d.getHabitaciones());
                ps.setInt(3,d.getPiso());
                ps.setBoolean(4,d.isGastoComunAlDia());
                ps.setBoolean(5,d.tieneEstacionamientoAsignado());
                ps.setString(6,d.getCodigo());

                if(ps.executeUpdate()==1){
                    modifico = true;
                }

            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }finally {
            coneLocal.close();
        }
        return modifico;
    }
}

