package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.Task;
import com.onepercent.one_percent.utility.BaseService;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TaskService extends BaseService {
    public Map<String, List<Task>> kanbanByProject(int projectId) {
        final String sql = "SELECT * FROM tasks WHERE project_id=? ORDER BY id DESC";
        Map<String, List<Task>> board = new LinkedHashMap<>();
        board.put("To-Do", new ArrayList<>());
        board.put("In Progress", new ArrayList<>());
        board.put("Review", new ArrayList<>());
        board.put("Done", new ArrayList<>());
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, projectId);
            try (ResultSet rs=ps.executeQuery()){
                while (rs.next()){
                    Task t = map(rs);
                    board.getOrDefault(t.getStatus(), board.get("To-Do")).add(t);
                }
            }
        } catch(SQLException ex){
            throw new RuntimeException("KANBAN FETCH ERROR: "+ex.getMessage(), ex);
        }
        return board;
    }

    private Task map(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setId(rs.getInt("id"));
        t.setTitle(rs.getString("title"));
        t.setProjectId(rs.getInt("project_id"));
        t.setProjectName(rs.getString("project_name"));
        t.setAssigneeEmployeeId(rs.getInt("assignee_employee_id"));
        t.setStatus(rs.getString("status"));
        Date dd = rs.getDate("due_date");
        t.setDueDate(dd==null? null : dd.toLocalDate());
        Timestamp comp = rs.getTimestamp("completed_at");
        t.setCompletedAt(comp==null? null : comp.toLocalDateTime());
        return t;
    }

    public List<Task> listForAssignee(int employeeId, String status, Integer projectId, String dueRange) {
        StringBuilder sb = new StringBuilder("""
            SELECT t.*, p.name AS project_name
            FROM tasks t LEFT JOIN projects p ON p.id=t.project_id
            WHERE t.assignee_employee_id=?
        """);
        List<Object> args = new ArrayList<>();
        args.add(employeeId);

        if (status != null && !status.isBlank() && !"All".equalsIgnoreCase(status)) {
            sb.append(" AND t.status=?");
            args.add(status);
        }
        if (projectId != null && projectId > 0) {
            sb.append(" AND t.project_id=?");
            args.add(projectId);
        }
        LocalDate today = LocalDate.now();
        if (dueRange != null) {
            switch (dueRange) {
                case "Today" -> { sb.append(" AND t.due_date=?"); args.add(Date.valueOf(today)); }
                case "This Week" -> {
                    LocalDate start = today.minusDays(today.getDayOfWeek().getValue()-1);
                    LocalDate end = start.plusDays(6);
                    sb.append(" AND t.due_date BETWEEN ? AND ?");
                    args.add(Date.valueOf(start)); args.add(Date.valueOf(end));
                }
                case "Overdue" -> { sb.append(" AND t.due_date < ? AND t.status <> 'Done'"); args.add(Date.valueOf(today)); }
            }
        }
        sb.append(" ORDER BY t.due_date IS NULL, t.due_date ASC, t.id DESC");

        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sb.toString())){
            for (int i=0;i<args.size();i++) ps.setObject(i+1, args.get(i));
            try (ResultSet rs=ps.executeQuery()){
                List<Task> list=new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException ex){
            throw new RuntimeException("TASK LIST ERROR: "+ex.getMessage(), ex);
        }
    }

    public int countAll(int empId){ return scalar("SELECT COUNT(*) FROM tasks WHERE assignee_employee_id=?", empId); }
    public int countInProgress(int empId){ return scalar("SELECT COUNT(*) FROM tasks WHERE assignee_employee_id=? AND status='In Progress'", empId); }
    public int countDueToday(int empId){ return scalar("SELECT COUNT(*) FROM tasks WHERE assignee_employee_id=? AND due_date=CURRENT_DATE()", empId); }

    public int onTimePercent(int empId){
        String sqlDone = "SELECT COUNT(*) FROM tasks WHERE assignee_employee_id=? AND status='Done'";
        String sqlOnTime = "SELECT COUNT(*) FROM tasks WHERE assignee_employee_id=? AND status='Done' AND DATE(completed_at) <= IFNULL(due_date, DATE(completed_at))";
        int done = scalar(sqlDone, empId);
        if (done==0) return 0;
        int onTime = scalar(sqlOnTime, empId);
        return (int)Math.round(onTime*100.0/done);
    }

    private int scalar(String sql, int empId){
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, empId);
            try (ResultSet rs=ps.executeQuery()){ return rs.next()? rs.getInt(1):0; }
        } catch (SQLException ex){ throw new RuntimeException(ex); }
    }
}