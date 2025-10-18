package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.Project;
import com.onepercent.one_percent.utility.BaseService;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProjectService extends BaseService {

    private static String nv(String s){ return s==null? "" : s.trim(); }

    private Project map(ResultSet rs) throws SQLException {
        Project p = new Project();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setClientId(rs.getInt("client_id"));
        p.setManagerEmployeeId(rs.getInt("manager_employee_id"));
        p.setBudget(rs.getDouble("budget"));
        p.setPriority(rs.getString("priority"));
        p.setStatus(rs.getString("status"));
        Date sd = rs.getDate("start_date");
        Date dd = rs.getDate("due_date");
        p.setStartDate(sd==null? null : sd.toLocalDate());
        p.setDueDate(dd==null? null : dd.toLocalDate());

        // joined display
        try {
            p.setClientName(rs.getString("client_name"));
            p.setClientCompany(rs.getString("client_company"));
        } catch (SQLException ignored) {}
        try {
            p.setManagerName(rs.getString("manager_name"));
            p.setManagerDesignation(rs.getString("manager_designation"));
        } catch (SQLException ignored) {}
        return p;
    }

    public boolean insert(Project p){
        final String sql = """
            INSERT INTO projects
            (name, client_id, manager_employee_id, budget, priority, status, start_date, due_date)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nv(p.getName()));
            ps.setInt(2, p.getClientId());
            ps.setInt(3, p.getManagerEmployeeId());
            ps.setDouble(4, p.getBudget());
            ps.setString(5, nv(p.getPriority()));
            ps.setString(6, nv(p.getStatus()));
            if (p.getStartDate()!=null) ps.setDate(7, Date.valueOf(p.getStartDate())); else ps.setNull(7, Types.DATE);
            if (p.getDueDate()!=null)   ps.setDate(8, Date.valueOf(p.getDueDate()));   else ps.setNull(8, Types.DATE);

            int rows = ps.executeUpdate();
            if (rows==1){
                try (ResultSet keys = ps.getGeneratedKeys()){
                    if (keys.next()) p.setId(keys.getInt(1));
                }
                new Services().log("PROJECT", p.getId(), "CREATE",
                        "Project created: "+p.getName());
                return true;
            }
            return false;
        } catch (SQLException ex){
            throw new RuntimeException("PROJECT INSERT ERROR: "+ex.getMessage(), ex);
        }
    }

    public boolean update(Project p){
        final String sql = """
            UPDATE projects SET
            name=?, client_id=?, manager_employee_id=?, budget=?, priority=?, status=?, start_date=?, due_date=?
            WHERE id=?
        """;
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nv(p.getName()));
            ps.setInt(2, p.getClientId());
            ps.setInt(3, p.getManagerEmployeeId());
            ps.setDouble(4, p.getBudget());
            ps.setString(5, nv(p.getPriority()));
            ps.setString(6, nv(p.getStatus()));
            if (p.getStartDate()!=null) ps.setDate(7, Date.valueOf(p.getStartDate())); else ps.setNull(7, Types.DATE);
            if (p.getDueDate()!=null)   ps.setDate(8, Date.valueOf(p.getDueDate()));   else ps.setNull(8, Types.DATE);
            ps.setInt(9, p.getId());

            boolean ok = ps.executeUpdate()==1;
            if (ok) new Services().log("PROJECT", p.getId(), "UPDATE",
                    "Project updated: "+p.getName());
            return ok;
        } catch (SQLException ex){
            throw new RuntimeException("PROJECT UPDATE ERROR: "+ex.getMessage(), ex);
        }
    }

    public boolean delete(int id){
        final String sql = "DELETE FROM projects WHERE id=?";
        try (Connection c=getConnection();
             PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, id);
            boolean ok = ps.executeUpdate()==1;
            if (ok) new Services().log("PROJECT", id, "DELETE", "Project removed");
            return ok;
        } catch (SQLException ex){
            throw new RuntimeException("PROJECT DELETE ERROR: "+ex.getMessage(), ex);
        }
    }

    public List<Project> listAll(){
        final String sql = """
            SELECT p.*,
                   c.name AS client_name, c.company AS client_company,
                   e.name AS manager_name, e.designation AS manager_designation
            FROM projects p
            LEFT JOIN clients c   ON c.id = p.client_id
            LEFT JOIN employees e ON e.id = p.manager_employee_id
            ORDER BY p.id DESC
        """;
        try (Connection c=getConnection();
             PreparedStatement ps=c.prepareStatement(sql);
             ResultSet rs=ps.executeQuery()){
            List<Project> list=new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException ex){
            throw new RuntimeException("PROJECT LIST ERROR: "+ex.getMessage(), ex);
        }
    }

    public List<Project> search(String keyword){
        final String like = "%"+keyword+"%";
        final String sql = """
            SELECT p.*,
                   c.name AS client_name, c.company AS client_company,
                   e.name AS manager_name, e.designation AS manager_designation
            FROM projects p
            LEFT JOIN clients c   ON c.id = p.client_id
            LEFT JOIN employees e ON e.id = p.manager_employee_id
            WHERE p.name LIKE ? OR c.name LIKE ? OR e.name LIKE ? OR p.status LIKE ? OR p.priority LIKE ?
            ORDER BY p.id DESC
        """;
        try (Connection c=getConnection();
             PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);
            ps.setString(5, like);
            try (ResultSet rs=ps.executeQuery()){
                List<Project> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException ex){
            throw new RuntimeException("PROJECT SEARCH ERROR: "+ex.getMessage(), ex);
        }
    }

    public int total(){ return scalar("SELECT COUNT(*) FROM projects"); }
    public int totalOngoing(){ return scalar("SELECT COUNT(*) FROM projects WHERE status='Ongoing'"); }
    public int totalCompleted(){ return scalar("SELECT COUNT(*) FROM projects WHERE status='Completed'"); }

    private int scalar(String sql){
        try (Connection c=getConnection();
             PreparedStatement ps=c.prepareStatement(sql);
             ResultSet rs=ps.executeQuery()){
            return rs.next()? rs.getInt(1):0;
        } catch (SQLException ex){ throw new RuntimeException(ex); }
    }

    public List<String> recentActivities(int projectId, int limit){
        return new Services().recentForProject(projectId, limit);
    }
    public List<Project> listForEmployee(int employeeId){
        final String sql = """
        SELECT p.*,
               c.name AS client_name, c.company AS client_company,
               e.name AS manager_name, e.designation AS manager_designation
        FROM projects p
        JOIN project_members pm ON pm.project_id = p.id
        LEFT JOIN clients c   ON c.id = p.client_id
        LEFT JOIN employees e ON e.id = p.manager_employee_id
        WHERE pm.employee_id = ?
        ORDER BY p.id DESC
    """;
        try (Connection c=getConnection();
             PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, employeeId);
            try (ResultSet rs=ps.executeQuery()){
                List<Project> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException ex){
            throw new RuntimeException("PROJECT LIST (ASSIGNED) ERROR: "+ex.getMessage(), ex);
        }
    }

}
