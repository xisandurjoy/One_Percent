package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.TimesheetEntry;
import com.onepercent.one_percent.utility.BaseService;

import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

public class TimesheetService extends BaseService {

    // -------- Create / Update / Delete --------
    public boolean quickAdd(int employeeId, int projectId, LocalDate date, double hours, String desc){
        final String sql = """
            INSERT INTO timesheets(employee_id, project_id, work_date, hours, description, status)
            VALUES (?,?,?,?,?,?)
        """;
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, employeeId);
            ps.setInt(2, projectId);
            ps.setDate(3, Date.valueOf(date));
            ps.setDouble(4, hours);
            ps.setString(5, desc==null? "" : desc.trim());
            ps.setString(6, "Draft"); // default
            return ps.executeUpdate()==1;
        } catch (SQLException ex){ throw new RuntimeException("TIMESHEET ADD ERROR: "+ex.getMessage(), ex); }
    }

    public boolean updateEntry(TimesheetEntry t){
        final String sql = """
            UPDATE timesheets
               SET project_id=?, work_date=?, hours=?, description=?, status=?
             WHERE id=? AND employee_id=?
        """;
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, t.getProjectId());
            ps.setDate(2, Date.valueOf(t.getWorkDate()));
            ps.setDouble(3, t.getHours());
            ps.setString(4, t.getDescription()==null? "" : t.getDescription().trim());
            ps.setString(5, t.getStatus()==null? "Draft" : t.getStatus());
            ps.setInt(6, t.getId());
            ps.setInt(7, t.getEmployeeId());
            return ps.executeUpdate()==1;
        } catch (SQLException ex){ throw new RuntimeException("TIMESHEET UPDATE ERROR: "+ex.getMessage(), ex); }
    }

    public boolean deleteEntry(int employeeId, int id){
        final String sql = "DELETE FROM timesheets WHERE id=? AND employee_id=?";
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, id);
            ps.setInt(2, employeeId);
            return ps.executeUpdate()==1;
        } catch (SQLException ex){ throw new RuntimeException("TIMESHEET DELETE ERROR: "+ex.getMessage(), ex); }
    }

    // -------- Reads --------
    private TimesheetEntry map(ResultSet rs) throws SQLException {
        TimesheetEntry t = new TimesheetEntry();
        t.setId(rs.getInt("id"));
        t.setEmployeeId(rs.getInt("employee_id"));
        t.setProjectId(rs.getInt("project_id"));
        t.setProjectName(rs.getString("project_name"));
        Date d = rs.getDate("work_date");
        t.setWorkDate(d==null? null : d.toLocalDate());
        t.setHours(rs.getDouble("hours"));
        t.setDescription(rs.getString("description"));
        try { t.setStatus(rs.getString("status")); } catch (SQLException ignore){}
        return t;
    }

    public List<TimesheetEntry> listThisWeek(int employeeId, LocalDate anyDayOfWeek){
        LocalDate mon = anyDayOfWeek.minusDays(anyDayOfWeek.getDayOfWeek().getValue()-1);
        LocalDate sun = mon.plusDays(6);
        final String sql = """
            SELECT t.*, p.name AS project_name
              FROM timesheets t
              LEFT JOIN projects p ON p.id=t.project_id
             WHERE t.employee_id=? AND t.work_date BETWEEN ? AND ?
             ORDER BY t.work_date DESC, t.id DESC
        """;
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, employeeId);
            ps.setDate(2, Date.valueOf(mon));
            ps.setDate(3, Date.valueOf(sun));
            try (ResultSet rs=ps.executeQuery()){
                List<TimesheetEntry> out=new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        } catch (SQLException ex){ throw new RuntimeException("TIMESHEET LIST ERROR: "+ex.getMessage(), ex); }
    }

    /** সপ্তাহভিত্তিক দিন->ঘন্টা (Mon..Sun), চার্টের জন্য সাজানো */
    public LinkedHashMap<String, Double> weekSummary(int employeeId, LocalDate anyDayOfWeek){
        LocalDate mon = anyDayOfWeek.minusDays(anyDayOfWeek.getDayOfWeek().getValue()-1);
        LocalDate sun = mon.plusDays(6);

        // Mon..Sun key প্রস্তুত
        LinkedHashMap<String, Double> map = new LinkedHashMap<>();
        String[] days = {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};
        for (String d: days) map.put(d, 0.0);

        final String sql = """
            SELECT DATE_FORMAT(work_date,'%a') AS d, SUM(hours) AS h
              FROM timesheets
             WHERE employee_id=? AND work_date BETWEEN ? AND ?
             GROUP BY work_date
             ORDER BY work_date
        """;
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, employeeId);
            ps.setDate(2, Date.valueOf(mon));
            ps.setDate(3, Date.valueOf(sun));
            try (ResultSet rs=ps.executeQuery()){
                while (rs.next()){
                    String k = rs.getString("d"); // e.g. Mon
                    double h = rs.getDouble("h");
                    if (map.containsKey(k)) map.put(k, h);
                }
            }
            return map;
        } catch (SQLException ex){ throw new RuntimeException("TIMESHEET WEEK ERROR: "+ex.getMessage(), ex); }
    }

    // KPI
    public double totalHoursInRange(int employeeId, LocalDate from, LocalDate to){
        final String sql = """
            SELECT COALESCE(SUM(hours),0)
              FROM timesheets
             WHERE employee_id=? AND work_date BETWEEN ? AND ?
        """;
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, employeeId);
            ps.setDate(2, Date.valueOf(from));
            ps.setDate(3, Date.valueOf(to));
            try (ResultSet rs=ps.executeQuery()){
                return rs.next()? rs.getDouble(1) : 0.0;
            }
        } catch (SQLException ex){ throw new RuntimeException("TIMESHEET KPI HOURS ERROR: "+ex.getMessage(), ex); }
    }

    public int entriesInRange(int employeeId, LocalDate from, LocalDate to){
        final String sql = """
            SELECT COUNT(*)
              FROM timesheets
             WHERE employee_id=? AND work_date BETWEEN ? AND ?
        """;
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, employeeId);
            ps.setDate(2, Date.valueOf(from));
            ps.setDate(3, Date.valueOf(to));
            try (ResultSet rs=ps.executeQuery()){
                return rs.next()? rs.getInt(1) : 0;
            }
        } catch (SQLException ex){ throw new RuntimeException("TIMESHEET KPI COUNT ERROR: "+ex.getMessage(), ex); }
    }
}