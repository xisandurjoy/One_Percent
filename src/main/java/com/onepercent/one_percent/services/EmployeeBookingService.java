package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.EmployeeBooking;
import com.onepercent.one_percent.models.EmployeeBookingFilter;
import com.onepercent.one_percent.utility.BaseService;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class EmployeeBookingService extends BaseService {

    private static String nv(String s){ return s==null? "" : s.trim(); }
    private static boolean blank(String s){ return s==null || s.trim().isEmpty(); }

    private EmployeeBooking map(ResultSet rs) throws SQLException {
        EmployeeBooking b = new EmployeeBooking();
        b.setId(rs.getInt("id"));
        b.setEmployeeId(rs.getInt("employee_id"));
        b.setType(rs.getString("type"));
        b.setResource(rs.getString("resource"));
        b.setDate(rs.getDate("date").toLocalDate());
        Time tf = rs.getTime("time_from");
        Time tt = rs.getTime("time_to");
        b.setTimeFrom(tf == null ? null : tf.toLocalTime());
        b.setTimeTo(tt == null ? null : tt.toLocalTime());
        b.setStatus(rs.getString("status"));
        b.setPurpose(rs.getString("purpose"));
        return b;
    }

    public int count(EmployeeBookingFilter f){
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM employee_bookings WHERE employee_id=?");
        List<Object> args = new ArrayList<>();
        args.add(f.employeeId);

        if (!blank(f.type))    { sql.append(" AND type=?");    args.add(f.type); }
        if (!blank(f.status))  { sql.append(" AND status=?");  args.add(f.status); }
        if (!blank(f.resource)){ sql.append(" AND resource LIKE ?"); args.add("%"+f.resource+"%"); }
        if (f.from!=null)      { sql.append(" AND date>=?");   args.add(Date.valueOf(f.from)); }
        if (f.to!=null)        { sql.append(" AND date<=?");   args.add(Date.valueOf(f.to)); }
        if (!blank(f.search))  {
            sql.append(" AND (purpose LIKE ? OR resource LIKE ?)");
            args.add("%"+f.search+"%");
            args.add("%"+f.search+"%");
        }

        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql.toString())){
            for (int i=0;i<args.size();i++) ps.setObject(i+1, args.get(i));
            try (ResultSet rs=ps.executeQuery()){ return rs.next()? rs.getInt(1):0; }
        } catch (SQLException ex){ throw new RuntimeException("COUNT ERROR: "+ex.getMessage(), ex); }
    }

    public List<EmployeeBooking> list(EmployeeBookingFilter f){
        StringBuilder sql = new StringBuilder("""
            SELECT * FROM employee_bookings WHERE employee_id=?
        """);
        List<Object> args = new ArrayList<>();
        args.add(f.employeeId);

        if (!blank(f.type))    { sql.append(" AND type=?");    args.add(f.type); }
        if (!blank(f.status))  { sql.append(" AND status=?");  args.add(f.status); }
        if (!blank(f.resource)){ sql.append(" AND resource LIKE ?"); args.add("%"+f.resource+"%"); }
        if (f.from!=null)      { sql.append(" AND date>=?");   args.add(Date.valueOf(f.from)); }
        if (f.to!=null)        { sql.append(" AND date<=?");   args.add(Date.valueOf(f.to)); }
        if (!blank(f.search))  {
            sql.append(" AND (purpose LIKE ? OR resource LIKE ?)");
            args.add("%"+f.search+"%");
            args.add("%"+f.search+"%");
        }

        sql.append(" ORDER BY date DESC, time_from DESC LIMIT ? OFFSET ?");
        int limit = Math.max(1, f.pageSize);
        int offset = Math.max(0, (Math.max(1,f.page)-1) * limit);
        args.add(limit);
        args.add(offset);

        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql.toString())){
            for (int i=0;i<args.size();i++) ps.setObject(i+1, args.get(i));
            List<EmployeeBooking> list = new ArrayList<>();
            try (ResultSet rs=ps.executeQuery()){
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException ex){ throw new RuntimeException("LIST ERROR: "+ex.getMessage(), ex); }
    }

    public boolean insert(EmployeeBooking b){
        final String sql = """
            INSERT INTO employee_bookings
            (employee_id, type, resource, date, time_from, time_to, status, purpose)
            VALUES (?,?,?,?,?,?,?,?)
        """;
        try (Connection c=getConnection();
             PreparedStatement ps=c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setInt(1, b.getEmployeeId());
            ps.setString(2, nv(b.getType()));
            ps.setString(3, nv(b.getResource()));
            ps.setDate(4, Date.valueOf(b.getDate()));
            ps.setTime(5, b.getTimeFrom()==null? null : Time.valueOf(b.getTimeFrom()));
            ps.setTime(6, b.getTimeTo()==null? null : Time.valueOf(b.getTimeTo()));
            ps.setString(7, nv(b.getStatus()==null? "Pending" : b.getStatus()));
            ps.setString(8, nv(b.getPurpose()));
            boolean ok = ps.executeUpdate()==1;
            if (ok){
                try (ResultSet keys=ps.getGeneratedKeys()){
                    if (keys.next()) b.setId(keys.getInt(1));
                }
                addActivity(c, b.getId(), b.getEmployeeId(), "CREATE", "Booking created");
            }
            return ok;
        } catch (SQLException ex){ throw new RuntimeException("INSERT ERROR: "+ex.getMessage(), ex); }
    }

    public boolean update(EmployeeBooking b){
        final String sql = """
            UPDATE employee_bookings SET
            type=?, resource=?, date=?, time_from=?, time_to=?, status=?, purpose=?
            WHERE id=? AND employee_id=?
        """;
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1, nv(b.getType()));
            ps.setString(2, nv(b.getResource()));
            ps.setDate(3, Date.valueOf(b.getDate()));
            ps.setTime(4, b.getTimeFrom()==null? null : Time.valueOf(b.getTimeFrom()));
            ps.setTime(5, b.getTimeTo()==null? null : Time.valueOf(b.getTimeTo()));
            ps.setString(6, nv(b.getStatus()));
            ps.setString(7, nv(b.getPurpose()));
            ps.setInt(8, b.getId());
            ps.setInt(9, b.getEmployeeId());
            boolean ok = ps.executeUpdate()==1;
            if (ok) addActivity(c, b.getId(), b.getEmployeeId(), "UPDATE", "Booking updated");
            return ok;
        } catch (SQLException ex){ throw new RuntimeException("UPDATE ERROR: "+ex.getMessage(), ex); }
    }

    public boolean cancel(int id, int employeeId){
        final String sql = "UPDATE employee_bookings SET status='Cancelled' WHERE id=? AND employee_id=?";
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, id);
            ps.setInt(2, employeeId);
            boolean ok = ps.executeUpdate()==1;
            if (ok) addActivity(c, id, employeeId, "CANCEL", "Booking cancelled");
            return ok;
        } catch (SQLException ex){ throw new RuntimeException("CANCEL ERROR: "+ex.getMessage(), ex); }
    }

    public List<String> recentActivities(int bookingId, int limit){
        final String sql = """
            SELECT CONCAT(DATE_FORMAT(created_at,'%Y-%m-%d %H:%i'),' — ',action,': ',details) AS line
            FROM employee_booking_activity
            WHERE booking_id=?
            ORDER BY id DESC
            LIMIT ?
        """;
        List<String> out = new ArrayList<>();
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, bookingId);
            ps.setInt(2, Math.max(1,limit));
            try (ResultSet rs=ps.executeQuery()){
                while (rs.next()) out.add(rs.getString("line"));
            }
        } catch (SQLException ignored){}
        return out;
    }

    private void addActivity(Connection c, int bookingId, int employeeId, String action, String details){
        final String sql = """
            INSERT INTO employee_booking_activity(booking_id, employee_id, action, details)
            VALUES (?,?,?,?)
        """;
        try (PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, bookingId);
            ps.setInt(2, employeeId);
            ps.setString(3, action);
            ps.setString(4, details);
            ps.executeUpdate();
        } catch (SQLException ignored){}
    }

    // Convenience: unique lists for filters
    public List<String> distinctTypes(int employeeId){
        return distinct("type", employeeId);
    }
    public List<String> distinctStatuses(int employeeId){
        return distinct("status", employeeId);
    }
    public List<String> distinctResources(int employeeId){
        return distinct("resource", employeeId);
    }

    private List<String> distinct(String col, int employeeId){
        String sql = "SELECT DISTINCT "+col+" FROM employee_bookings WHERE employee_id=? ORDER BY "+col;
        List<String> list = new ArrayList<>();
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, employeeId);
            try (ResultSet rs=ps.executeQuery()){
                while (rs.next()){
                    String v = rs.getString(1);
                    if (v!=null && !v.isBlank()) list.add(v);
                }
            }
        } catch (SQLException ignored){}
        return list;
    }
}